package io.eventbob.acceptance;

import static org.assertj.core.api.Assertions.assertThat;

import io.eventbob.acceptance.broken.common.BrokenMode;
import io.eventbob.acceptance.support.EventClient;
import java.time.Duration;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.images.builder.ImageFromDockerfile;
import org.testcontainers.junit.jupiter.Testcontainers;

/**
 * Acceptance test for the "Operate a microlith as a running service" business use case's
 * bootstrap half (see docs/business_use_cases.md, Bootstrap Microlith), run against real Docker
 * containers of each framework realization.
 *
 * <p>Covers: normal startup accepts requests; a JAR that contributes only interceptors, beside a
 * capabilities JAR, starts and is warned about for every interceptor no aspect lists; startup
 * aborts without accepting requests when a hosted capability cannot be created, when a hosted
 * capability's class cannot be loaded, when two capabilities JAR paths declare the same
 * capability, when the JARs contribute no capability and no remote capability is supplied (no JAR,
 * or only interceptor JARs), when a JAR contributes neither a capability nor an interceptor, when
 * two JAR paths declare the same interceptor name, or when an interceptor cannot be created or
 * loaded. These scenarios run the same "Broken" application image with different
 * {@code BROKEN_MODE} values (see {@code io.eventbob.acceptance.broken.common.BrokenMode}).
 *
 * <p>"Without accepting requests" is asserted, not inferred: an aborted startup's logs never
 * contain the host's server-started marker. {@link #normalStartup_acceptsRequests()} asserts
 * that the same marker is present, so a wrong marker cannot make that check vacuous.
 */
@Testcontainers
public abstract class BootstrapMicrolithAcceptanceTest {

  /**
   * The good (non-broken) image for this framework realization.
   *
   * @return an image built from the real, already-packaged fat jar
   */
  protected abstract ImageFromDockerfile goodImage();

  /**
   * The broken image for this framework realization (behavior selected by {@code BROKEN_MODE}).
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

  /**
   * The log fragment the host writes once its HTTP server has started accepting requests.
   *
   * @return the host's server-started log marker
   */
  protected abstract String serverStartedMarker();

  @Test
  void normalStartup_acceptsRequests() {
    try (GenericContainer<?> container = new GenericContainer<>(goodImage())
        .withExposedPorts(port())
        .waitingFor(Wait.forListeningPort())) {
      container.start();

      String eventsUrl = "http://" + container.getHost() + ":" + container.getMappedPort(port())
          + "/events";
      EventClient.Response response = EventClient.post(
          eventsUrl, Map.of("source", "test", "target", "healthcheck"));

      assertThat(response.statusCode()).isEqualTo(200);
      assertThat(response.body().get("payload")).isEqualTo(Boolean.TRUE);
      assertThat(logsEventuallyContain(container, serverStartedMarker())).isTrue();
    }
  }

  @Test
  void capabilityCannotBeCreated_abortsStartupWithoutAcceptingRequests() {
    assertAbortsStartup(BrokenMode.CAPABILITY_FAILURE,
        "Cannot create capability class "
            + "io.eventbob.acceptance.capabilities.failing.FailingCapability",
        "Simulated capability creation failure");
  }

  @Test
  void capabilityCannotBeLoaded_abortsStartupWithoutAcceptingRequests() {
    assertAbortsStartup(BrokenMode.CAPABILITY_UNLOADABLE,
        "Cannot load capability class "
            + "io.eventbob.acceptance.capabilities.unloadable.UnloadableCapability",
        "NoClassDefFoundError");
  }

  @Test
  void duplicateCapability_abortsStartupWithoutAcceptingRequests() {
    assertAbortsStartup(BrokenMode.DUPLICATE_CAPABILITY, "Duplicate capability",
        "/capabilities/echo-copy.jar");
  }

  @Test
  void noCapabilitiesSupplied_abortsStartupWithoutAcceptingRequests() {
    assertAbortsStartup(BrokenMode.NO_CAPABILITIES,
        "No capabilities supplied: no capabilities JAR and no remote capability");
  }

  @Test
  void capabilitiesJarContributesNoCapability_abortsStartupWithoutAcceptingRequests() {
    assertAbortsStartup(BrokenMode.EMPTY_JAR,
        "JAR contributes neither a capability nor an interceptor: /capabilities/empty.jar");
  }

  @Test
  void onlyInterceptorJars_abortsStartupWithoutAcceptingRequests() {
    assertAbortsStartup(BrokenMode.INTERCEPTORS_ONLY,
        "No capabilities supplied: no capabilities JAR and no remote capability");
  }

  @Test
  void interceptorOnlyJarBesideCapabilityJar_startsAndWarnsForEveryInterceptor() {
    try (GenericContainer<?> container = new GenericContainer<>(brokenImage())
        .withEnv("BROKEN_MODE", BrokenMode.INTERCEPTED_WITHOUT_ASPECTS)
        .withExposedPorts(port())
        .waitingFor(Wait.forListeningPort())) {
      container.start();

      assertThat(logsEventuallyContain(container, serverStartedMarker())).isTrue();
      String eventsUrl = "http://" + container.getHost() + ":" + container.getMappedPort(port())
          + "/events";
      EventClient.Response response = EventClient.post(
          eventsUrl, Map.of("source", "test", "target", "invert", "payload", "hello"));

      assertThat(response.statusCode()).isEqualTo(200);
      assertThat(response.body().get("payload")).isEqualTo("olleh");
      assertThat(container.getLogs()).contains(
          "Interceptor listed by no aspect: pass-one (/capabilities/interceptors.jar)",
          "Interceptor listed by no aspect: pass-two (/capabilities/interceptors.jar)");
    }
  }

  @Test
  void duplicateInterceptorName_abortsStartup() {
    assertAbortsStartup(BrokenMode.DUPLICATE_INTERCEPTOR, "Duplicate interceptor name: ",
        "(/capabilities/interceptors.jar, /capabilities/interceptors-copy.jar)");
  }

  @Test
  void interceptorFailingAtCreation_abortsStartup() {
    assertAbortsStartup(BrokenMode.INTERCEPTOR_FAILURE,
        "Cannot create interceptor class "
            + "io.eventbob.acceptance.capabilities.failinginterceptor.FailingInterceptor"
            + " from /capabilities/failing-interceptor.jar",
        "Simulated interceptor creation failure");
  }

  @Test
  void unloadableInterceptor_abortsStartup() {
    assertAbortsStartup(BrokenMode.INTERCEPTOR_UNLOADABLE,
        "Cannot load interceptor class "
            + "io.eventbob.acceptance.capabilities.unloadableinterceptor.UnloadableInterceptor"
            + " from /capabilities/unloadable-interceptor.jar",
        "NoClassDefFoundError");
  }

  /**
   * Starts the broken image in {@code brokenMode}, waits until the process has exited, and
   * asserts a non-zero exit code, every expected log fragment, and the absence of the
   * server-started marker. The logs are read only after the exit, so they are complete,
   * including the chained causes.
   */
  private void assertAbortsStartup(String brokenMode, String... expectedLogFragments) {
    try (GenericContainer<?> container = new GenericContainer<>(brokenImage())
        .withEnv("BROKEN_MODE", brokenMode)
        .waitingFor(Wait
            .forLogMessage(".*(Exception|error|Error).*", 1)
            .withStartupTimeout(Duration.ofSeconds(60)))) {
      container.start();

      assertThat(waitForExitCode(container)).isNotZero();
      String logs = container.getLogs();
      assertThat(logs).contains(expectedLogFragments);
      assertThat(logs).doesNotContain(serverStartedMarker());
    }
  }

  /**
   * Polls {@link GenericContainer#getLogs()} for up to 15 seconds: the server-started marker
   * may be written slightly after the port starts listening.
   */
  private boolean logsEventuallyContain(GenericContainer<?> container, String fragment) {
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
  private long waitForExitCode(GenericContainer<?> container) {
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
