package io.eventbob.acceptance;

import static org.assertj.core.api.Assertions.assertThat;

import io.eventbob.acceptance.broken.common.BrokenMode;
import io.eventbob.acceptance.support.EventClient;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.containers.wait.strategy.WaitStrategy;
import org.testcontainers.images.builder.ImageFromDockerfile;
import org.testcontainers.junit.jupiter.Testcontainers;

/**
 * Acceptance test for the "Operate a microlith as a running service" business use case's
 * shutdown half (see docs/business_use_cases.md, Shut Down Microlith), run against real Docker
 * containers of each framework realization.
 *
 * <p>Covers: a running microlith shuts down on a stop signal without being killed; work in
 * flight when the stop signal arrives completes within the shutdown grace period. The second
 * scenario runs the "Broken" application image with {@code BROKEN_MODE=slow} (see
 * {@code io.eventbob.acceptance.broken.common.BrokenMode}), which hosts a capability that
 * responds after a delay.
 *
 * <p>The stop signal is a real SIGTERM, sent with {@code docker stop} and a timeout longer than
 * the hosts' 30-second shutdown grace period. {@code GenericContainer#stop()} is deliberately
 * not used: in Testcontainers 2.0.5 it kills and removes the container, so it would send no
 * stop signal and leave no exit code to read. Docker reports exit code 137 when it has to kill
 * the process, so an exit code other than 137 proves the microlith stopped on its own.
 */
@Testcontainers
public abstract class ShutDownMicrolithAcceptanceTest {

  /** Exit code Docker reports for a process killed with SIGKILL (128 + 9). */
  private static final long KILLED_EXIT_CODE = 137L;

  /** Seconds {@code docker stop} waits after SIGTERM before it kills the process. */
  private static final int STOP_TIMEOUT_SECONDS = 60;

  /** Printed by {@code SlowCapability} when it starts handling an event. */
  private static final String SLOW_STARTED_MARKER = "slow capability started";

  /** Payload {@code SlowCapability} responds with. */
  private static final String SLOW_PAYLOAD = "slow capability finished";

  /**
   * The good (non-broken) image for this framework realization.
   *
   * @return an image built from the real, already-packaged fat jar
   */
  protected abstract ImageFromDockerfile goodImage();

  /**
   * The broken image for this framework realization, run here with {@code BROKEN_MODE=slow} so
   * that it hosts the slow capability.
   *
   * @return an image built from this framework's broken-image fat jar
   */
  protected abstract ImageFromDockerfile brokenImage();

  /**
   * The internal port the good and broken images' microliths listen on.
   *
   * @return the container-internal HTTP port
   */
  protected abstract int port();

  @Test
  void stopSignal_shutsDownCleanly() {
    try (GenericContainer<?> container = new GenericContainer<>(goodImage())
        .withExposedPorts(port())
        .waitingFor(readyForRequests())) {
      container.start();

      sendStopSignal(container);

      assertThat(waitUntilStopped(container)).isTrue();
      assertThat(exitCode(container)).isNotEqualTo(KILLED_EXIT_CODE);
    }
  }

  @Test
  void inFlightWork_completesWithinShutdownGracePeriod() throws Exception {
    ExecutorService requestExecutor = Executors.newSingleThreadExecutor();
    try (GenericContainer<?> container = new GenericContainer<>(brokenImage())
        .withEnv("BROKEN_MODE", BrokenMode.SLOW)
        .withExposedPorts(port())
        .waitingFor(readyForRequests())) {
      container.start();
      String eventsUrl = "http://" + container.getHost() + ":" + container.getMappedPort(port())
          + "/events";

      CompletableFuture<EventClient.Response> inFlight = CompletableFuture.supplyAsync(
          () -> EventClient.post(eventsUrl, Map.of("source", "test", "target", "slow")),
          requestExecutor);
      assertThat(logsEventuallyContain(container, SLOW_STARTED_MARKER)).isTrue();
      assertThat(inFlight).isNotDone();

      sendStopSignal(container);

      EventClient.Response response = inFlight.get(STOP_TIMEOUT_SECONDS, TimeUnit.SECONDS);
      assertThat(response.statusCode()).isEqualTo(200);
      assertThat(response.body().get("payload")).isEqualTo(SLOW_PAYLOAD);
      assertThat(waitUntilStopped(container)).isTrue();
      assertThat(exitCode(container)).isNotEqualTo(KILLED_EXIT_CODE);
    } finally {
      requestExecutor.shutdownNow();
    }
  }

  /**
   * Waits for a real HTTP response (a 404, since no resource is mapped at the root), which only
   * succeeds once the whole server is up. A listening socket alone can appear before the host
   * has finished starting.
   */
  private static WaitStrategy readyForRequests() {
    return Wait
        .forHttp("/")
        .forStatusCode(404);
  }

  /**
   * Sends SIGTERM through {@code docker stop}, which kills the process only if it is still
   * running after {@link #STOP_TIMEOUT_SECONDS}. Unlike {@code GenericContainer#stop()}, it does
   * not remove the container, so its state and logs stay readable.
   */
  private static void sendStopSignal(GenericContainer<?> container) {
    container
        .getDockerClient()
        .stopContainerCmd(container.getContainerId())
        .withTimeout(STOP_TIMEOUT_SECONDS)
        .exec();
  }

  private static long exitCode(GenericContainer<?> container) {
    return container
        .getCurrentContainerInfo()
        .getState()
        .getExitCodeLong();
  }

  private static boolean logsEventuallyContain(GenericContainer<?> container, String fragment) {
    long deadline = System.nanoTime() + Duration
        .ofSeconds(15)
        .toNanos();
    while (System.nanoTime() < deadline) {
      if (container
          .getLogs()
          .contains(fragment)) {
        return true;
      }
      try {
        Thread.sleep(100);
      } catch (InterruptedException e) {
        Thread
            .currentThread()
            .interrupt();
        return false;
      }
    }
    return container
        .getLogs()
        .contains(fragment);
  }

  private static boolean waitUntilStopped(GenericContainer<?> container) {
    long deadline = System.nanoTime() + Duration
        .ofSeconds(STOP_TIMEOUT_SECONDS)
        .toNanos();
    while (System.nanoTime() < deadline) {
      if (!container.isRunning()) {
        return true;
      }
      try {
        Thread.sleep(200);
      } catch (InterruptedException e) {
        Thread
            .currentThread()
            .interrupt();
        return false;
      }
    }
    return !container.isRunning();
  }
}
