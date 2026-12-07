package io.eventbob.acceptance.support;

import static org.assertj.core.api.Assertions.assertThat;

import io.eventbob.acceptance.broken.common.BrokenMode;
import java.time.Duration;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.images.builder.Transferable;

/**
 * Helpers shared by the acceptance tests that start microlith containers: supplying an aspects
 * configuration, asserting an aborted startup, and waiting for a log fragment.
 */
public final class MicrolithContainers {

  /** Where {@link #withAspectsConfiguration} puts the aspects configuration in a container. */
  public static final String ASPECTS_LOCATION = "/config/aspects.yml";

  private MicrolithContainers() {
  }

  /**
   * Copies an aspects configuration into the container before it starts, and supplies its
   * location through {@link BrokenMode#ASPECTS_LOCATION_ENV}, which both broken applications
   * read.
   *
   * @param container the container, not yet started
   * @param yaml      the content of the aspects configuration
   */
  public static void withAspectsConfiguration(GenericContainer<?> container, String yaml) {
    container
        .withEnv(BrokenMode.ASPECTS_LOCATION_ENV, ASPECTS_LOCATION)
        .withCopyToContainer(Transferable.of(yaml), ASPECTS_LOCATION);
  }

  /**
   * Starts the container, waits until the process has exited, and asserts a non-zero exit code,
   * every expected log fragment, and the absence of the server-started marker. The logs are read
   * only after the exit, so they are complete, including the chained causes. The container is
   * closed afterwards.
   *
   * @param container            the container, configured but not yet started
   * @param serverStartedMarker  the host's server-started log marker
   * @param expectedLogFragments the fragments the logs must contain
   * @return the complete logs
   */
  public static String assertAbortsStartup(GenericContainer<?> container,
                                           String serverStartedMarker,
                                           String... expectedLogFragments) {
    try (container) {
      container.waitingFor(Wait
          .forLogMessage(".*(Exception|error|Error).*", 1)
          .withStartupTimeout(Duration.ofSeconds(60)));
      container.start();

      assertThat(waitForExitCode(container)).isNotZero();
      String logs = container.getLogs();
      assertThat(logs).contains(expectedLogFragments);
      assertThat(logs).doesNotContain(serverStartedMarker);
      return logs;
    }
  }

  /**
   * Polls {@link GenericContainer#getLogs()} for up to 15 seconds: a line may be written slightly
   * after the event that caused it is observed, such as the server-started marker after the port
   * starts listening.
   *
   * @param container the running container
   * @param fragment  the log fragment to wait for
   * @return whether the logs contain the fragment
   */
  public static boolean logsEventuallyContain(GenericContainer<?> container, String fragment) {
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
        break;
      }
    }
    return container
        .getLogs()
        .contains(fragment);
  }

  /**
   * Polls docker inspect until the container has actually exited, guarding against the race
   * between the log line matched by {@link Wait#forLogMessage} appearing and the JVM inside the
   * container finishing its shutdown.
   *
   * <p>Deliberately reads the exit code via {@link GenericContainer#getCurrentContainerInfo()},
   * never the plain {@code getContainerInfo()}: the latter returns a snapshot cached from
   * container start (confirmed via the real Testcontainers 2.0.5 bytecode - {@code isRunning()}
   * itself already correctly uses {@code getCurrentContainerInfo()}, but a naive exit-code read
   * via the stale cached snapshot would always see exit code 0, the value captured while the
   * container was still starting up - verified empirically: a real container run against this
   * exact scenario reported exit code 0 through this stale accessor despite the process having
   * genuinely exited 1, confirmed via a direct, non-Testcontainers {@code docker run}).
   */
  private static long waitForExitCode(GenericContainer<?> container) {
    long deadline = System.nanoTime() + Duration
        .ofSeconds(15)
        .toNanos();
    while (System.nanoTime() < deadline) {
      if (!container.isRunning()) {
        return container
            .getCurrentContainerInfo()
            .getState()
            .getExitCodeLong();
      }
      try {
        Thread.sleep(200);
      } catch (InterruptedException e) {
        Thread
            .currentThread()
            .interrupt();
        break;
      }
    }
    return container
        .getCurrentContainerInfo()
        .getState()
        .getExitCodeLong();
  }
}
