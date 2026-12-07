package io.eventbob.acceptance;

import static io.eventbob.acceptance.support.MicrolithContainers.logsEventuallyContain;
import static org.assertj.core.api.Assertions.assertThat;

import io.eventbob.acceptance.broken.common.BrokenMode;
import io.eventbob.acceptance.support.EventClient;
import io.eventbob.acceptance.support.MicrolithContainers;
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
 * two JAR paths declare the same interceptor name, when an interceptor cannot be created or
 * loaded, or when the aspects configuration cannot be read, is malformed, has an invalid
 * capability-name pattern, or has an aspect that lists an unknown interceptor name or one name
 * twice. These scenarios run the same "Broken" application image with different
 * {@code BROKEN_MODE} values (see {@code io.eventbob.acceptance.broken.common.BrokenMode}); the
 * aspects configuration scenarios copy their aspects configuration into the container.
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
    String logs =
        assertAbortsStartup(BrokenMode.DUPLICATE_INTERCEPTOR, "Duplicate interceptor name: ",
            "(/capabilities/interceptors.jar, /capabilities/interceptors-copy.jar)");

    // Either duplicated name may be found first; the message names the one it found.
    assertThat(logs).containsPattern("Duplicate interceptor name: pass-(one|two) "
        + "\\(/capabilities/interceptors\\.jar, /capabilities/interceptors-copy\\.jar\\)");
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

  @Test
  void unreadableAspectsConfiguration_abortsStartup() {
    assertAbortsStartup(new GenericContainer<>(brokenImage())
            .withEnv("BROKEN_MODE", BrokenMode.INTERCEPTED)
            .withEnv(BrokenMode.ASPECTS_LOCATION_ENV, "/config/missing.yml"),
        "Cannot read aspects configuration: /config/missing.yml");
  }

  @Test
  void malformedAspectsConfiguration_abortsStartup() {
    assertAbortsStartupWithAspects(
        """
        aspects:
          - capabilityNamePattern: reply
            interceptorNames: [mark-a]
            pattern: reply
        """,
        "Malformed aspects configuration: " + MicrolithContainers.ASPECTS_LOCATION + ": ",
        "Unrecognized field \"pattern\"");
  }

  @Test
  void invalidCapabilityNamePattern_abortsStartup() {
    assertAbortsStartupWithAspects(
        """
        aspects:
          - capabilityNamePattern: reply
            interceptorNames: [mark-a]
          - capabilityNamePattern: "("
            interceptorNames: [mark-b]
        """,
        "Invalid capability-name pattern in aspect 2: (");
  }

  @Test
  void unknownInterceptorName_abortsStartup() {
    assertAbortsStartupWithAspects(
        """
        aspects:
          - capabilityNamePattern: reply
            interceptorNames: [mark-a, nope]
        """,
        "Aspect 1 lists unknown interceptor name: nope");
  }

  @Test
  void interceptorNameListedTwice_abortsStartup() {
    assertAbortsStartupWithAspects(
        """
        aspects:
          - capabilityNamePattern: reply
            interceptorNames: [mark-a, mark-b, mark-a]
        """,
        "Aspect 1 lists interceptor name twice: mark-a");
  }

  /**
   * Starts the broken image in {@code brokenMode} and asserts that startup aborts (see
   * {@link MicrolithContainers#assertAbortsStartup}).
   */
  private String assertAbortsStartup(String brokenMode, String... expectedLogFragments) {
    return assertAbortsStartup(new GenericContainer<>(brokenImage())
        .withEnv("BROKEN_MODE", brokenMode), expectedLogFragments);
  }

  private String assertAbortsStartup(GenericContainer<?> container,
                                     String... expectedLogFragments) {
    return MicrolithContainers.assertAbortsStartup(
        container, serverStartedMarker(), expectedLogFragments);
  }

  /**
   * Starts the broken image hosting the probe JARs with the given aspects configuration and
   * asserts that startup aborts.
   */
  private void assertAbortsStartupWithAspects(String aspectsYaml,
                                              String... expectedLogFragments) {
    GenericContainer<?> container = new GenericContainer<>(brokenImage())
        .withEnv("BROKEN_MODE", BrokenMode.INTERCEPTED);
    MicrolithContainers.withAspectsConfiguration(container, aspectsYaml);
    assertAbortsStartup(container, expectedLogFragments);
  }
}
