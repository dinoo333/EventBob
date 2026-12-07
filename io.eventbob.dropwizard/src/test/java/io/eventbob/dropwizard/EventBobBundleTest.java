package io.eventbob.dropwizard;

import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.matchingJsonPath;
import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;
import static io.eventbob.core.TestCapabilitiesJars.capabilitiesJar;
import static io.eventbob.core.TestCapabilitiesJars.handlerSource;
import static io.eventbob.core.TestCapabilitiesJars.interceptorSource;
import static io.eventbob.core.TestCapabilitiesJars.jar;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.fail;

import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import io.dropwizard.core.Configuration;
import io.dropwizard.core.setup.Environment;
import io.dropwizard.jersey.DropwizardResourceConfig;
import io.dropwizard.jersey.setup.JerseyContainerHolder;
import io.dropwizard.jersey.setup.JerseyEnvironment;
import io.dropwizard.lifecycle.JettyManaged;
import io.dropwizard.lifecycle.Managed;
import io.eventbob.core.Event;
import io.eventbob.core.EventBob;
import io.eventbob.dropwizard.adapter.EventDto;
import io.eventbob.dropwizard.adapter.RemoteCapability;
import io.eventbob.dropwizard.handlers.HealthcheckHandler;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import org.eclipse.jetty.util.component.LifeCycle;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.api.io.TempDir;

class EventBobBundleTest {
  private static final String NO_CAPABILITIES_SUPPLIED =
      "No capabilities supplied: no capabilities JAR and no remote capability";

  @RegisterExtension
  static WireMockExtension wireMock = WireMockExtension
      .newInstance()
      .options(wireMockConfig().dynamicPort())
      .build();

  @TempDir
  Path tempDir;

  @Test
  void shouldLoadBothJarAndRemoteHandlers() throws Exception {
    Path jar = capabilityJar("jar-echo", "\"jar:\" + event.getPayload()");
    List<RemoteCapability> remoteCapabilities = List.of(
        new RemoteCapability("remote-upper", URI.create("http://localhost:8080"))
    );
    EventBobBundle bundle = new EventBobBundle(List.of(jar), remoteCapabilities);

    EventBob eventBob = bundle.eventBob(bundle.healthcheckHandler(), bundle.httpClient());

    assertThat(process(eventBob, "jar-echo", "hi")).isEqualTo("jar:hi");
    assertThat(process(eventBob, "healthcheck", null)).isEqualTo(true);
    eventBob.close();
  }

  @Test
  void shouldAbortWhenBothSourcesAreNull() {
    EventBobBundle bundle = new EventBobBundle(null, null);

    assertThatThrownBy(() -> bundle.eventBob(bundle.healthcheckHandler(), bundle.httpClient()))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage(NO_CAPABILITIES_SUPPLIED);
  }

  @Test
  void shouldCreateHttpClient() {
    EventBobBundle bundle = new EventBobBundle(null, null);

    HttpClient httpClient = bundle.httpClient();

    assertThat(httpClient).isNotNull();
    assertThat(httpClient.version()).isEqualTo(HttpClient.Version.HTTP_1_1);
  }

  @Test
  void shouldCreateHealthcheckHandler() {
    EventBobBundle bundle = new EventBobBundle(null, null);

    assertThat(bundle.healthcheckHandler()).isNotNull();
  }

  @Test
  void shouldAbortWhenBothSourcesAreEmpty() {
    EventBobBundle bundle = new EventBobBundle(List.of(), List.of());

    assertThatThrownBy(() -> bundle.eventBob(bundle.healthcheckHandler(), bundle.httpClient()))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage(NO_CAPABILITIES_SUPPLIED);
  }

  @Test
  void shouldThrowWhenJarContributesNeitherCapabilityNorInterceptor() {
    Path emptyJar = jar(tempDir.resolve("empty.jar"), Map.of());
    List<RemoteCapability> remoteCapabilities = List.of(
        new RemoteCapability("remote-echo", URI.create("http://localhost:9000"))
    );
    EventBobBundle bundle = new EventBobBundle(List.of(emptyJar), remoteCapabilities);

    assertThatThrownBy(() -> bundle.eventBob(bundle.healthcheckHandler(), bundle.httpClient()))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("JAR contributes neither a capability nor an interceptor: " + emptyJar);
  }

  @Test
  void shouldStartWithInterceptorOnlyJarBesideCapabilityJar() throws Exception {
    Path interceptorJar = interceptorOnlyJar();
    Path jar = capabilityJar("jar-echo", "\"jar:\" + event.getPayload()");
    EventBobBundle bundle = new EventBobBundle(List.of(interceptorJar, jar), null);

    EventBob eventBob = bundle.eventBob(bundle.healthcheckHandler(), bundle.httpClient());

    assertThat(process(eventBob, "jar-echo", "hi")).isEqualTo("jar:hi");
    assertThat(process(eventBob, "healthcheck", null)).isEqualTo(true);
    eventBob.close();
  }

  @Test
  void shouldThrowWhenOnlyInterceptorJarsAndNoRemote() {
    EventBobBundle bundle = new EventBobBundle(List.of(interceptorOnlyJar()), null);

    assertThatThrownBy(() -> bundle.eventBob(bundle.healthcheckHandler(), bundle.httpClient()))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage(NO_CAPABILITIES_SUPPLIED);
  }

  @Test
  void shouldRegisterRemoteHandlersInEventBob() throws Exception {
    List<RemoteCapability> remoteCapabilities = List.of(
        new RemoteCapability("remote-echo", URI.create("http://localhost:9000")),
        new RemoteCapability("remote-upper", URI.create("http://localhost:9001"))
    );

    EventBobBundle bundle = new EventBobBundle(null, remoteCapabilities);
    HttpClient httpClient = bundle.httpClient();
    HealthcheckHandler healthcheckHandler = bundle.healthcheckHandler();

    EventBob eventBob = bundle.eventBob(healthcheckHandler, httpClient);

    assertThat(eventBob).isNotNull();
  }

  @Test
  void shouldThrowOnDuplicateCapabilityAcrossJarAndRemote() {
    Path jar = capabilityJar("dup", "\"jar\"");
    List<RemoteCapability> remoteCapabilities = List.of(
        new RemoteCapability("dup", URI.create("http://localhost:9000"))
    );
    EventBobBundle bundle = new EventBobBundle(List.of(jar), remoteCapabilities);

    assertThatThrownBy(() -> bundle.eventBob(bundle.healthcheckHandler(), bundle.httpClient()))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("Duplicate capability: dup");
  }

  @Test
  void shouldThrowWhenJarDeclaresHealthcheck() {
    Path jar = capabilityJar("healthcheck", "\"jar\"");
    EventBobBundle bundle = new EventBobBundle(List.of(jar), null);

    assertThatThrownBy(() -> bundle.eventBob(bundle.healthcheckHandler(), bundle.httpClient()))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("Duplicate capability: healthcheck");
  }

  @Test
  void shouldThrowWhenRemoteDeclaresHealthcheck() {
    List<RemoteCapability> remoteCapabilities = List.of(
        new RemoteCapability("healthcheck", URI.create("http://localhost:9000"))
    );
    EventBobBundle bundle = new EventBobBundle(null, remoteCapabilities);

    assertThatThrownBy(() -> bundle.eventBob(bundle.healthcheckHandler(), bundle.httpClient()))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("Duplicate capability: healthcheck");
  }

  @Test
  void shouldThrowOnDuplicateRemoteCapabilities() {
    List<RemoteCapability> remoteCapabilities = List.of(
        new RemoteCapability("dup", URI.create("http://localhost:9000")),
        new RemoteCapability("dup", URI.create("http://localhost:9001"))
    );
    EventBobBundle bundle = new EventBobBundle(null, remoteCapabilities);

    assertThatThrownBy(() -> bundle.eventBob(bundle.healthcheckHandler(), bundle.httpClient()))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("Duplicate capability: dup");
  }

  @Test
  void shouldThrowWhenCapabilityCannotBeCreated() {
    Path jar = capabilitiesJar(tempDir, "failing.jar", Map.of(
        "fxdwfail.Failing", handlerSource("fxdwfail.Failing",
            "@io.eventbob.core.Capability(\"failing\")",
            "  public Failing() { throw new RuntimeException(\"Simulated failure\"); }",
            "\"never\"")));
    EventBobBundle bundle = new EventBobBundle(List.of(jar), null);

    assertThatThrownBy(() -> bundle.eventBob(bundle.healthcheckHandler(), bundle.httpClient()))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("Cannot create capability class fxdwfail.Failing")
        .hasRootCauseMessage("Simulated failure");
  }

  @Test
  void shouldReportSingleUseAfterNoCapabilityAbort() {
    EventBobBundle bundle = new EventBobBundle(null, null);
    assertThatThrownBy(() -> bundle.eventBob(bundle.healthcheckHandler(), bundle.httpClient()))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage(NO_CAPABILITIES_SUPPLIED);

    assertThatThrownBy(() -> bundle.eventBob(bundle.healthcheckHandler(), bundle.httpClient()))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("EventBobBundle is single-use: EventBob already created");
  }

  @Test
  void shouldInterceptHostedCapabilityMatchedByAspect() throws Exception {
    Path aspects = aspectsFile(
        """
        aspects:
          - capabilityNamePattern: jar-echo
            interceptorNames: [mark, other]
        """);
    EventBobBundle bundle = new EventBobBundle(
        List.of(interceptorsJar(), capabilityJar("jar-echo", "\"jar:\" + event.getPayload()")),
        null, aspects);

    EventBob eventBob = bundle.eventBob(bundle.healthcheckHandler(), bundle.httpClient());

    assertThat(process(eventBob, "jar-echo", "hi")).isEqualTo("mark:other:jar:hi");
    eventBob.close();
  }

  @Test
  void shouldNotApplyInterceptorsOfAnotherAspect() throws Exception {
    Path aspects = aspectsFile(
        """
        aspects:
          - capabilityNamePattern: jar-other
            interceptorNames: [other]
          - capabilityNamePattern: jar-echo
            interceptorNames: [mark]
        """);
    EventBobBundle bundle = new EventBobBundle(List.of(interceptorsJar(),
        capabilityJar("jar-echo", "\"jar:\" + event.getPayload()"),
        capabilityJar("jar-other", "\"jar:\" + event.getPayload()")), null, aspects);

    EventBob eventBob = bundle.eventBob(bundle.healthcheckHandler(), bundle.httpClient());

    assertThat(process(eventBob, "jar-echo", "hi")).isEqualTo("mark:jar:hi");
    assertThat(process(eventBob, "jar-other", "hi")).isEqualTo("other:jar:hi");
    eventBob.close();
  }

  @Test
  void shouldNotInterceptRemoteCapabilityMatchedByAspect() throws Exception {
    wireMock.stubFor(post(urlEqualTo("/events")).willReturn(okJson(
        "{\"source\":\"remote-echo\",\"target\":\"test\",\"parameters\":{},"
            + "\"metadata\":{},\"payload\":\"remote:hi\"}")));
    Path aspects = aspectsFile(
        """
        aspects:
          - capabilityNamePattern: ".*-echo"
            interceptorNames: [mark]
        """);
    List<RemoteCapability> remoteCapabilities = List.of(new RemoteCapability(
        "remote-echo", URI.create("http://localhost:" + wireMock.getPort())));
    EventBobBundle bundle = new EventBobBundle(
        List.of(interceptorsJar(), capabilityJar("jar-echo", "\"jar:\" + event.getPayload()")),
        remoteCapabilities, aspects);

    EventBob eventBob = bundle.eventBob(bundle.healthcheckHandler(), bundle.httpClient());

    assertThat(process(eventBob, "remote-echo", "hi")).isEqualTo("remote:hi");
    wireMock.verify(1, postRequestedFor(urlEqualTo("/events"))
        .withRequestBody(matchingJsonPath("$.target", equalTo("remote-echo")))
        .withRequestBody(matchingJsonPath("$.payload", equalTo("hi"))));
    assertThat(process(eventBob, "jar-echo", "hi")).isEqualTo("mark:jar:hi");
    eventBob.close();
  }

  @Test
  void shouldApplyEditedAspectsConfigurationAtNextStart() throws Exception {
    Path aspects = aspectsFile(
        """
        aspects:
          - capabilityNamePattern: jar-echo
            interceptorNames: [mark]
        """);
    List<Path> jars = List.of(
        interceptorsJar(), capabilityJar("jar-echo", "\"jar:\" + event.getPayload()"));
    EventBobBundle firstBundle = new EventBobBundle(jars, null, aspects);
    EventBob first = firstBundle.eventBob(firstBundle.healthcheckHandler(),
        firstBundle.httpClient());
    assertThat(process(first, "jar-echo", "hi")).isEqualTo("mark:jar:hi");

    aspectsFile(
        """
        aspects:
          - capabilityNamePattern: jar-echo
            interceptorNames: [other]
        """);

    assertThat(process(first, "jar-echo", "hi")).isEqualTo("mark:jar:hi");
    EventBobBundle secondBundle = new EventBobBundle(jars, null, aspects);
    EventBob second = secondBundle.eventBob(secondBundle.healthcheckHandler(),
        secondBundle.httpClient());
    assertThat(process(second, "jar-echo", "hi")).isEqualTo("other:jar:hi");
    first.close();
    second.close();
  }

  @Test
  void shouldStartWithoutAspectsConfiguration() throws Exception {
    List<Path> jars = List.of(
        interceptorsJar(), capabilityJar("jar-echo", "\"jar:\" + event.getPayload()"));

    for (Path noLocation : Arrays.asList(null, Path.of(""), Path.of("  "))) {
      EventBobBundle bundle = new EventBobBundle(jars, null, noLocation);
      EventBob eventBob = bundle.eventBob(bundle.healthcheckHandler(), bundle.httpClient());

      assertThat(process(eventBob, "jar-echo", "hi")).isEqualTo("jar:hi");
      assertThat(process(eventBob, "healthcheck", null)).isEqualTo(true);
      eventBob.close();
    }
    EventBobBundle twoArgs = new EventBobBundle(jars, null);
    EventBob eventBob = twoArgs.eventBob(twoArgs.healthcheckHandler(), twoArgs.httpClient());
    assertThat(process(eventBob, "jar-echo", "hi")).isEqualTo("jar:hi");
    eventBob.close();
  }

  @Test
  void shouldThrowWhenAspectsConfigurationCannotBeRead() {
    Path missing = tempDir.resolve("missing.yml");
    EventBobBundle bundle = new EventBobBundle(
        List.of(capabilityJar("jar-echo", "\"jar\"")), null, missing);

    assertThatThrownBy(() -> bundle.eventBob(bundle.healthcheckHandler(), bundle.httpClient()))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("Cannot read aspects configuration: " + missing);
  }

  @Test
  void shouldThrowWhenAspectsConfigurationIsMalformed() {
    Path aspects = aspectsFile(
        """
        aspects:
          - pattern: jar-echo
            capabilityNamePattern: jar-echo
            interceptorNames: [mark]
        """);
    EventBobBundle bundle = new EventBobBundle(
        List.of(capabilityJar("jar-echo", "\"jar\"")), null, aspects);

    assertThatThrownBy(() -> bundle.eventBob(bundle.healthcheckHandler(), bundle.httpClient()))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageStartingWith("Malformed aspects configuration: " + aspects + ": ")
        .hasMessageContaining("Unrecognized field \"pattern\"");
  }

  @Test
  void shouldThrowWhenAspectsConfigurationHasInvalidPattern() {
    Path aspects = aspectsFile(
        """
        aspects:
          - capabilityNamePattern: "("
            interceptorNames: [mark]
        """);
    EventBobBundle bundle = new EventBobBundle(
        List.of(capabilityJar("jar-echo", "\"jar\"")), null, aspects);

    assertThatThrownBy(() -> bundle.eventBob(bundle.healthcheckHandler(), bundle.httpClient()))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("Invalid capability-name pattern in aspect 1: (");
  }

  @Test
  void shouldThrowWhenAspectListsUnknownInterceptorName() {
    Path aspects = aspectsFile(
        """
        aspects:
          - capabilityNamePattern: jar-echo
            interceptorNames: [mark, nope]
        """);
    EventBobBundle bundle = new EventBobBundle(
        List.of(interceptorsJar(), capabilityJar("jar-echo", "\"jar\"")), null, aspects);

    assertThatThrownBy(() -> bundle.eventBob(bundle.healthcheckHandler(), bundle.httpClient()))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("Aspect 1 lists unknown interceptor name: nope");
  }

  @Test
  void shouldThrowWhenAspectListsInterceptorNameTwice() {
    Path aspects = aspectsFile(
        """
        aspects:
          - capabilityNamePattern: jar-echo
            interceptorNames: [mark, mark]
        """);
    EventBobBundle bundle = new EventBobBundle(
        List.of(interceptorsJar(), capabilityJar("jar-echo", "\"jar\"")), null, aspects);

    assertThatThrownBy(() -> bundle.eventBob(bundle.healthcheckHandler(), bundle.httpClient()))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("Aspect 1 lists interceptor name twice: mark");
  }

  @Test
  void shouldInterceptHealthcheck() throws Exception {
    Path aspects = aspectsFile(
        """
        aspects:
          - capabilityNamePattern: healthcheck
            interceptorNames: [mark]
        """);
    EventBobBundle bundle = new EventBobBundle(
        List.of(interceptorsJar(), capabilityJar("jar-echo", "\"jar:\" + event.getPayload()")),
        null, aspects);

    EventBob eventBob = bundle.eventBob(bundle.healthcheckHandler(), bundle.httpClient());

    assertThat(process(eventBob, "healthcheck", null)).isEqualTo("mark:true");
    assertThat(process(eventBob, "jar-echo", "hi")).isEqualTo("jar:hi");
    eventBob.close();
  }

  @Test
  void stop_closesEventBobBeforeTheCapabilitiesJarLoader() throws Exception {
    EventBobBundle bundle = new EventBobBundle(List.of(blockingJar()), null);
    List<Object> registered = new ArrayList<>();
    JerseyEnvironment jersey = new JerseyEnvironment(new JerseyContainerHolder(null),
        DropwizardResourceConfig.forTesting()) {
      @Override
      public void register(Object component) {
        registered.add(component);
      }
    };
    Environment environment = new Environment("test") {
      @Override
      public JerseyEnvironment jersey() {
        return jersey;
      }
    };
    List<LifeCycle> before = List.copyOf(environment.lifecycle().getManagedObjects());
    bundle.run(new Configuration(), environment);
    List<LifeCycle> added = new ArrayList<>(environment.lifecycle().getManagedObjects());
    added.removeAll(before);
    assertThat(added).singleElement().isInstanceOf(JettyManaged.class);
    // The unstarted JettyManaged wrapper's stop() is a no-op, so the bundle's Managed is used.
    Managed managed = ((JettyManaged) added.get(0)).getManaged();
    EventResource resource = registered
        .stream()
        .filter(EventResource.class::isInstance)
        .map(EventResource.class::cast)
        .findFirst()
        .orElseThrow();
    CountDownLatch started = new CountDownLatch(1);
    CountDownLatch release = new CountDownLatch(1);

    final CompletableFuture<EventDto> response = resource.processEvent(
        new EventDto("test", "blocking", null, null, List.of(started, release)));
    assertThat(started.await(10, TimeUnit.SECONDS)).isTrue();
    AtomicReference<Throwable> stopFailure = new AtomicReference<>();
    Thread stopper = new Thread(() -> {
      try {
        managed.stop();
      } catch (Throwable t) {
        stopFailure.set(t);
      }
    }, "stopper");
    stopper.start();
    awaitTimedWaitingInEventBobClose(stopper);
    release.countDown();

    assertThat(response.get(10, TimeUnit.SECONDS).payload()).isEqualTo("lazy");
    stopper.join(10_000);
    assertThat(stopper.isAlive()).isFalse();
    assertThat(stopFailure.get()).isNull();
  }

  // --- helpers ---

  private Path capabilityJar(String capability, String payload) {
    return capabilitiesJar(tempDir, capability + ".jar", Map.of(
        "fxdw.JarCapability", handlerSource("fxdw.JarCapability",
            "@io.eventbob.core.Capability(\"" + capability + "\")", "", payload)));
  }

  /**
   * A JAR that contributes one interceptor and no capability.
   */
  private Path interceptorOnlyJar() {
    return capabilitiesJar(tempDir, "interceptors.jar", Map.of(
        "fxdwi.Mark", interceptorSource("fxdwi.Mark",
            "@io.eventbob.core.InterceptorName(\"mark\")", "",
            "\"mark:\" + next.proceed().getPayload()")));
  }

  /**
   * A JAR that contributes the interceptors "mark" and "other" and no capability; each prefixes
   * the next step's payload with its name.
   */
  private Path interceptorsJar() {
    return capabilitiesJar(tempDir, "marks.jar", Map.of(
        "fxdwm.Mark", interceptorSource("fxdwm.Mark",
            "@io.eventbob.core.InterceptorName(\"mark\")", "",
            "\"mark:\" + next.proceed().getPayload()"),
        "fxdwm.Other", interceptorSource("fxdwm.Other",
            "@io.eventbob.core.InterceptorName(\"other\")", "",
            "\"other:\" + next.proceed().getPayload()")));
  }

  /**
   * Writes the aspects configuration file, replacing an earlier one.
   */
  private Path aspectsFile(String yaml) {
    try {
      return Files.writeString(tempDir.resolve("aspects.yml"), yaml, StandardCharsets.UTF_8);
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  /**
   * A capability that signals the first latch of its payload, waits for the second, and then
   * loads a class of its JAR for the first time.
   */
  private Path blockingJar() {
    return capabilitiesJar(tempDir, "blocking.jar", Map.of(
        "fxblock.Lazy", "package fxblock; public class Lazy { public String value() {"
            + " return \"lazy\"; } }",
        "fxblock.Blocking", handlerSource("fxblock.Blocking",
            "@io.eventbob.core.Capability(\"blocking\")",
            String.join("\n",
                "  private static Object block(Object payload) {",
                "    java.util.List<?> latches = (java.util.List<?>) payload;",
                "    ((java.util.concurrent.CountDownLatch) latches.get(0)).countDown();",
                "    try {",
                "      if (!((java.util.concurrent.CountDownLatch) latches.get(1))",
                "          .await(30, java.util.concurrent.TimeUnit.SECONDS)) {",
                "        throw new IllegalStateException(\"not released\");",
                "      }",
                "    } catch (InterruptedException e) {",
                "      throw new IllegalStateException(e);",
                "    }",
                "    return new Lazy().value();",
                "  }"),
            "block(event.getPayload())")));
  }

  private static Object process(EventBob eventBob, String target, Object payload)
      throws Exception {
    Event request = Event.builder().source("test").target(target).payload(payload).build();
    return eventBob
        .processEvent(request, (error, event) -> null)
        .get(10, TimeUnit.SECONDS)
        .getPayload();
  }

  private static void awaitTimedWaitingInEventBobClose(Thread thread)
      throws InterruptedException {
    long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(10);
    while (!(thread.getState() == Thread.State.TIMED_WAITING && inEventBobClose(thread))) {
      if (System.nanoTime() > deadline) {
        fail("Thread did not wait inside EventBob.close(): " + thread.getState());
      }
      Thread.sleep(10);
    }
  }

  private static boolean inEventBobClose(Thread thread) {
    return Arrays
        .stream(thread.getStackTrace())
        .anyMatch(frame -> frame.getClassName().equals(EventBob.class.getName())
            && frame.getMethodName().equals("close"));
  }
}
