package io.eventbob.acceptance;

import static io.eventbob.acceptance.support.MicrolithContainers.logsEventuallyContain;
import static org.assertj.core.api.Assertions.assertThat;

import com.github.dockerjava.api.DockerClient;
import com.github.dockerjava.api.model.ExposedPort;
import com.github.dockerjava.api.model.Ports;
import io.eventbob.acceptance.broken.common.BrokenMode;
import io.eventbob.acceptance.support.EventClient;
import io.eventbob.acceptance.support.MicrolithContainers;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.images.builder.ImageFromDockerfile;
import org.testcontainers.images.builder.Transferable;
import org.testcontainers.junit.jupiter.Testcontainers;

/**
 * Acceptance test for the "Attach interceptors to capabilities by configuration" business use
 * case (see docs/business_use_cases.md), run against real Docker containers of each framework
 * realization.
 *
 * <p>Each test starts the "Broken" application image with {@code BROKEN_MODE=intercepted} (see
 * {@code io.eventbob.acceptance.broken.common.BrokenMode}), which hosts the probe capabilities
 * {@code reply}, {@code raise} and {@code relay} and the probe interceptors {@code mark-a},
 * {@code mark-b}, {@code end}, {@code fail-on-event}, {@code fail-on-result} and {@code recover}
 * from two JARs, with an aspects configuration copied into the container for that test. The
 * marking interceptors wrap a result's payload as {@code "a[...]"} or {@code "b[...]"}; every
 * probe prints what it did, so a test reads from the logs which steps acted on an invocation.
 * Each payload is unique within its test, so a log line belongs to one invocation.
 * </p>
 *
 * <p>An absence in the logs is asserted only after a line that the same invocation prints later
 * has appeared, so a log line that is still being written cannot make it pass.
 * </p>
 */
@Testcontainers
public abstract class InterceptCapabilityAcceptanceTest {

  private static final String PROBE_INTERCEPTORS_JAR = "/capabilities/probe-interceptors.jar";

  /**
   * The broken image for this framework realization (behavior selected by {@code BROKEN_MODE}).
   *
   * @return an image built from this framework's broken-image fat jar
   */
  protected abstract ImageFromDockerfile brokenImage();

  /**
   * The internal port the broken image's microlith listens on.
   *
   * @return the container-internal HTTP port
   */
  protected abstract int port();

  @Test
  void interceptorsActInListedOrderOverHttp() {
    try (GenericContainer<?> container = intercepted(
        """
        aspects:
          - capabilityNamePattern: reply
            interceptorNames: [mark-a, mark-b]
        """)) {
      container.start();

      assertThat(payload(container, "reply", "ordered")).isEqualTo("a[b[reply:ordered]]");
      assertThat(logsEventuallyContain(container, "mark-a finished: ordered")).isTrue();
      assertThat(container.getLogs()).containsSubsequence(
          "mark-a acted on event: ordered",
          "mark-b acted on event: ordered",
          "probe reply acted on event: ordered",
          "mark-b finished: ordered",
          "mark-a finished: ordered");
    }
  }

  @Test
  void interceptorsActOnDispatchedInvocation() {
    try (GenericContainer<?> container = intercepted(
        """
        aspects:
          - capabilityNamePattern: reply
            interceptorNames: [mark-a]
        """)) {
      container.start();

      assertThat(payload(container, "relay", "reply")).isEqualTo("a[reply:relayed]");
    }
  }

  @Test
  void firstWholeNameMatchingAspectApplies() {
    try (GenericContainer<?> container = intercepted(
        """
        aspects:
          - capabilityNamePattern: rep
            interceptorNames: [end]
          - capabilityNamePattern: "re.*"
            interceptorNames: [mark-a]
          - capabilityNamePattern: reply
            interceptorNames: [mark-b]
        """)) {
      container.start();

      assertThat(payload(container, "reply", "first")).isEqualTo("a[reply:first]");
    }
  }

  @Test
  void interceptorOfAnotherAspectDoesNotAct() {
    try (GenericContainer<?> container = intercepted(
        """
        aspects:
          - capabilityNamePattern: raise
            interceptorNames: [recover]
          - capabilityNamePattern: reply
            interceptorNames: [mark-a]
        """)) {
      container.start();

      assertThat(payload(container, "reply", "only-mark")).isEqualTo("a[reply:only-mark]");
      assertThat(payload(container, "raise", "only-recover")).isEqualTo("recovered:raised");
      assertThat(logsEventuallyContain(container, "probe raise acted on event: only-recover"))
          .isTrue();
      assertThat(container.getLogs())
          .contains("mark-a acted on event: only-mark")
          .contains("recover acted on event: only-recover")
          .doesNotContain("recover acted on event: only-mark")
          .doesNotContain("mark-a acted on event: only-recover");
    }
  }

  @Test
  void endingInterceptorStopsCapability() {
    try (GenericContainer<?> container = intercepted(
        """
        aspects:
          - capabilityNamePattern: reply
            interceptorNames: [mark-a, end, mark-b]
        """)) {
      container.start();

      assertThat(payload(container, "reply", "ending")).isEqualTo("a[ended]");
      assertThat(logsEventuallyContain(container, "mark-a finished: ending")).isTrue();
      assertThat(container.getLogs())
          .contains("end acted on event: ending")
          .doesNotContain("mark-b acted on event: ending")
          .doesNotContain("probe reply acted on event: ending");
    }
  }

  @Test
  void interceptorFailingOnEventStopsCapability() {
    try (GenericContainer<?> container = intercepted(
        """
        aspects:
          - capabilityNamePattern: reply
            interceptorNames: [mark-a, fail-on-event, mark-b]
        """)) {
      container.start();

      assertThat(errorMessage(container, "reply", "failing")).contains("failed on event");
      assertThat(logsEventuallyContain(container, "mark-a finished: failing")).isTrue();
      assertThat(container.getLogs())
          .contains("mark-a acted on event: failing")
          .contains("fail-on-event acted on event: failing")
          .doesNotContain("mark-b acted on event: failing")
          .doesNotContain("probe reply acted on event: failing");
    }
  }

  @Test
  void capabilityFailureReachesInterceptors() {
    try (GenericContainer<?> container = intercepted(
        """
        aspects:
          - capabilityNamePattern: raise
            interceptorNames: [mark-a, recover]
        """)) {
      container.start();

      assertThat(payload(container, "raise", "recovering")).isEqualTo("a[recovered:raised]");
    }
  }

  @Test
  void interceptorFailingOnResultReturnsErrorEvent() {
    try (GenericContainer<?> container = intercepted(
        """
        aspects:
          - capabilityNamePattern: reply
            interceptorNames: [mark-a, fail-on-result]
        """)) {
      container.start();

      assertThat(errorMessage(container, "reply", "late")).contains("failed on result");
      assertThat(logsEventuallyContain(container, "mark-a finished: late")).isTrue();
      assertThat(container.getLogs()).containsSubsequence(
          "probe reply acted on event: late",
          "fail-on-result acted on result: late",
          "mark-a finished: late");
    }
  }

  @Test
  void syncDispatchToFailingInterceptedCapabilityReturnsErrorEvent() {
    try (GenericContainer<?> container = intercepted(
        """
        aspects:
          - capabilityNamePattern: reply
            interceptorNames: [fail-on-result]
        """)) {
      container.start();

      assertThat(payload(container, "relay", "reply"))
          .isEqualTo("relay error callback: failed on result");
    }
  }

  @Test
  void healthcheckIsIntercepted() {
    try (GenericContainer<?> container = intercepted(
        """
        aspects:
          - capabilityNamePattern: healthcheck
            interceptorNames: [mark-a]
        """)) {
      container.start();

      EventClient.Response response = EventClient.post(
          eventsUrl(container, container.getMappedPort(port())),
          Map.of("source", "test", "target", "healthcheck"));

      assertThat(response.statusCode()).isEqualTo(200);
      assertThat(response.body().get("payload")).isEqualTo("a[true]");
    }
  }

  @Test
  void editedAspectsConfigurationAppliesAtNextStart() {
    try (GenericContainer<?> container = intercepted(
        """
        aspects:
          - capabilityNamePattern: reply
            interceptorNames: [mark-a]
        """)) {
      container.start();
      assertThat(payload(container, "reply", "before")).isEqualTo("a[reply:before]");

      container.copyFileToContainer(Transferable.of(
          """
          aspects:
            - capabilityNamePattern: reply
              interceptorNames: [mark-b]
          """), MicrolithContainers.ASPECTS_LOCATION);

      assertThat(payload(container, "reply", "running")).isEqualTo("a[reply:running]");
      String eventsUrl = restart(container);
      assertThat(post(eventsUrl, "reply", "after").body().get("payload"))
          .isEqualTo("b[reply:after]");
    }
  }

  @Test
  void noAspectsConfigurationWarnsForEveryInterceptor() {
    try (GenericContainer<?> container = intercepted(null)) {
      container.start();

      assertThat(payload(container, "reply", "plain")).isEqualTo("reply:plain");
      for (String name : new String[] {
          "mark-a", "mark-b", "end", "fail-on-event", "fail-on-result", "recover"}) {
        assertThat(logsEventuallyContain(container,
            "Interceptor listed by no aspect: " + name + " (" + PROBE_INTERCEPTORS_JAR + ")"))
            .as("warning for " + name)
            .isTrue();
      }
    }
  }

  /**
   * A container of the broken image hosting the probe JARs, with the given aspects configuration,
   * or none when {@code aspectsYaml} is {@code null}. It is ready once the server answers a
   * request: a 404, since no resource is mapped at the root.
   */
  private GenericContainer<?> intercepted(String aspectsYaml) {
    GenericContainer<?> container = new GenericContainer<>(brokenImage())
        .withEnv("BROKEN_MODE", BrokenMode.INTERCEPTED)
        .withExposedPorts(port())
        .waitingFor(Wait
            .forHttp("/")
            .forStatusCode(404));
    if (aspectsYaml != null) {
      MicrolithContainers.withAspectsConfiguration(container, aspectsYaml);
    }
    return container;
  }

  /**
   * Posts an event and returns the payload of the 200 response.
   */
  private Object payload(GenericContainer<?> container, String target, String payload) {
    EventClient.Response response =
        post(eventsUrl(container, container.getMappedPort(port())), target, payload);
    assertThat(response.statusCode()).isEqualTo(200);
    return response.body().get("payload");
  }

  /**
   * Posts an event, asserts that the 200 response is an error event, and returns its error
   * message.
   */
  private String errorMessage(GenericContainer<?> container, String target, String payload) {
    Object errorPayload = payload(container, target, payload);
    assertThat(errorPayload).isInstanceOf(Map.class);
    Object message = ((Map<?, ?>) errorPayload).get("errorMessage");
    assertThat(message).isInstanceOf(String.class);
    return (String) message;
  }

  private static EventClient.Response post(String eventsUrl, String target, String payload) {
    Map<String, Object> body = new HashMap<>();
    body.put("source", "test");
    body.put("target", target);
    body.put("payload", payload);
    return EventClient.post(eventsUrl, body);
  }

  private static String eventsUrl(GenericContainer<?> container, int hostPort) {
    return "http://" + container.getHost() + ":" + hostPort + "/events";
  }

  /**
   * Stops the microlith process with a stop signal and starts it again in the same container,
   * so it reads the aspects configuration file anew. Docker may publish the port on another host
   * port after the restart, so the port is read from a fresh inspection.
   *
   * @return the events URL of the restarted microlith, once it answers a healthcheck
   */
  private String restart(GenericContainer<?> container) {
    DockerClient docker = container.getDockerClient();
    docker
        .stopContainerCmd(container.getContainerId())
        .withTimeout(30)
        .exec();
    docker
        .startContainerCmd(container.getContainerId())
        .exec();
    long deadline = System.nanoTime() + Duration
        .ofSeconds(90)
        .toNanos();
    IllegalStateException lastFailure = null;
    while (System.nanoTime() < deadline) {
      try {
        Ports.Binding[] bindings = container
            .getCurrentContainerInfo()
            .getNetworkSettings()
            .getPorts()
            .getBindings()
            .get(ExposedPort.tcp(port()));
        if (bindings != null && bindings.length > 0) {
          String eventsUrl =
              eventsUrl(container, Integer.parseInt(bindings[0].getHostPortSpec()));
          Map<String, Object> healthcheck = Map.of("source", "test", "target", "healthcheck");
          if (EventClient.post(eventsUrl, healthcheck).statusCode() == 200) {
            return eventsUrl;
          }
        }
      } catch (IllegalStateException e) {
        lastFailure = e;
      }
      try {
        Thread.sleep(500);
      } catch (InterruptedException e) {
        Thread
            .currentThread()
            .interrupt();
        throw new IllegalStateException("Interrupted while waiting for the restart", e);
      }
    }
    throw new IllegalStateException("Microlith did not answer after the restart", lastFailure);
  }
}
