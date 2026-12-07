package io.eventbob.spring;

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
import io.eventbob.core.Event;
import io.eventbob.core.EventBob;
import io.eventbob.spring.adapter.RemoteCapability;
import io.eventbob.spring.handlers.HealthcheckHandler;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.support.RootBeanDefinition;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.core.ResolvableType;
import org.springframework.core.env.MapPropertySource;

class EventBobConfigTest {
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
    EventBobConfig config = new EventBobConfig(List.of(jar), remoteCapabilities, null);

    EventBob eventBob = eventBob(config);

    assertThat(process(eventBob, "jar-echo", "hi")).isEqualTo("jar:hi");
    assertThat(process(eventBob, "healthcheck", null)).isEqualTo(true);
    eventBob.close();
  }

  @Test
  void shouldAbortWhenBothSourcesAreNull() {
    EventBobConfig config = new EventBobConfig(null, null, null);

    assertThatThrownBy(() -> eventBob(config))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage(NO_CAPABILITIES_SUPPLIED);
  }

  @Test
  void shouldCreateHttpClientBean() {
    EventBobConfig config = new EventBobConfig(null, null, null);

    HttpClient httpClient = config.httpClient();

    assertThat(httpClient).isNotNull();
    assertThat(httpClient.version()).isEqualTo(HttpClient.Version.HTTP_1_1);
  }

  @Test
  void shouldCreateHealthcheckHandlerBean() {
    EventBobConfig config = new EventBobConfig(null, null, null);

    assertThat(config.healthcheckHandler()).isNotNull();
  }

  @Test
  void shouldAbortWhenBothSourcesAreEmpty() {
    EventBobConfig config = new EventBobConfig(List.of(), List.of(), null);

    assertThatThrownBy(() -> eventBob(config))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage(NO_CAPABILITIES_SUPPLIED);
  }

  @Test
  void shouldThrowWhenJarContributesNeitherCapabilityNorInterceptor() {
    Path emptyJar = jar(tempDir.resolve("empty.jar"), Map.of());
    List<RemoteCapability> remoteCapabilities = List.of(
        new RemoteCapability("remote-echo", URI.create("http://localhost:9000"))
    );
    EventBobConfig config = new EventBobConfig(List.of(emptyJar), remoteCapabilities, null);

    assertThatThrownBy(() -> eventBob(config))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining(
            "JAR contributes neither a capability nor an interceptor: " + emptyJar);
  }

  @Test
  void shouldStartWithInterceptorOnlyJarBesideCapabilityJar() throws Exception {
    Path interceptorJar = interceptorOnlyJar();
    Path jar = capabilityJar("jar-echo", "\"jar:\" + event.getPayload()");
    EventBobConfig config = new EventBobConfig(List.of(interceptorJar, jar), null, null);

    EventBob eventBob = eventBob(config);

    assertThat(process(eventBob, "jar-echo", "hi")).isEqualTo("jar:hi");
    assertThat(process(eventBob, "healthcheck", null)).isEqualTo(true);
    eventBob.close();
  }

  @Test
  void shouldThrowWhenOnlyInterceptorJarsAndNoRemote() {
    EventBobConfig config = new EventBobConfig(List.of(interceptorOnlyJar()), null, null);

    assertThatThrownBy(() -> eventBob(config))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage(NO_CAPABILITIES_SUPPLIED);
  }

  @Test
  void shouldRegisterRemoteHandlersInEventBob() {
    List<RemoteCapability> remoteCapabilities = List.of(
        new RemoteCapability("remote-echo", URI.create("http://localhost:9000")),
        new RemoteCapability("remote-upper", URI.create("http://localhost:9001"))
    );
    EventBobConfig config = new EventBobConfig(null, remoteCapabilities, null);

    EventBob eventBob = eventBob(config);

    assertThat(eventBob).isNotNull();
  }

  @Test
  void shouldThrowOnDuplicateCapabilityAcrossJarAndRemote() {
    Path jar = capabilityJar("dup", "\"jar\"");
    List<RemoteCapability> remoteCapabilities = List.of(
        new RemoteCapability("dup", URI.create("http://localhost:9000"))
    );
    EventBobConfig config = new EventBobConfig(List.of(jar), remoteCapabilities, null);

    assertThatThrownBy(() -> eventBob(config))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("Duplicate capability: dup");
  }

  @Test
  void shouldThrowWhenJarDeclaresHealthcheck() {
    Path jar = capabilityJar("healthcheck", "\"jar\"");
    EventBobConfig config = new EventBobConfig(List.of(jar), null, null);

    assertThatThrownBy(() -> eventBob(config))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("Duplicate capability: healthcheck");
  }

  @Test
  void shouldThrowWhenRemoteDeclaresHealthcheck() {
    List<RemoteCapability> remoteCapabilities = List.of(
        new RemoteCapability("healthcheck", URI.create("http://localhost:9000"))
    );
    EventBobConfig config = new EventBobConfig(null, remoteCapabilities, null);

    assertThatThrownBy(() -> eventBob(config))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("Duplicate capability: healthcheck");
  }

  @Test
  void shouldThrowOnDuplicateRemoteCapabilities() {
    List<RemoteCapability> remoteCapabilities = List.of(
        new RemoteCapability("dup", URI.create("http://localhost:9000")),
        new RemoteCapability("dup", URI.create("http://localhost:9001"))
    );
    EventBobConfig config = new EventBobConfig(null, remoteCapabilities, null);

    assertThatThrownBy(() -> eventBob(config))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("Duplicate capability: dup");
  }

  @Test
  void shouldThrowWhenCapabilityCannotBeCreated() {
    Path jar = capabilitiesJar(tempDir, "failing.jar", Map.of(
        "fxspfail.Failing", handlerSource("fxspfail.Failing",
            "@io.eventbob.core.Capability(\"failing\")",
            "  public Failing() { throw new RuntimeException(\"Simulated failure\"); }",
            "\"never\"")));
    EventBobConfig config = new EventBobConfig(List.of(jar), null, null);

    assertThatThrownBy(() -> eventBob(config))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("Cannot create capability class fxspfail.Failing")
        .hasRootCauseMessage("Simulated failure");
  }

  @Test
  void shouldInterceptHostedCapabilityMatchedByAspect() throws Exception {
    Path aspects = aspectsFile(
        """
        aspects:
          - capabilityNamePattern: jar-echo
            interceptorNames: [mark, other]
        """);
    EventBobConfig config = new EventBobConfig(
        List.of(interceptorsJar(), capabilityJar("jar-echo", "\"jar:\" + event.getPayload()")),
        null, aspects.toString());

    EventBob eventBob = eventBob(config);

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
    EventBobConfig config = new EventBobConfig(List.of(interceptorsJar(),
        capabilityJar("jar-echo", "\"jar:\" + event.getPayload()"),
        capabilityJar("jar-other", "\"jar:\" + event.getPayload()")), null, aspects.toString());

    EventBob eventBob = eventBob(config);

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
    EventBobConfig config = new EventBobConfig(
        List.of(interceptorsJar(), capabilityJar("jar-echo", "\"jar:\" + event.getPayload()")),
        remoteCapabilities, aspects.toString());

    EventBob eventBob = eventBob(config);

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
    EventBob first = eventBob(new EventBobConfig(jars, null, aspects.toString()));
    assertThat(process(first, "jar-echo", "hi")).isEqualTo("mark:jar:hi");

    aspectsFile(
        """
        aspects:
          - capabilityNamePattern: jar-echo
            interceptorNames: [other]
        """);

    assertThat(process(first, "jar-echo", "hi")).isEqualTo("mark:jar:hi");
    EventBob second = eventBob(new EventBobConfig(jars, null, aspects.toString()));
    assertThat(process(second, "jar-echo", "hi")).isEqualTo("other:jar:hi");
    first.close();
    second.close();
  }

  @Test
  void shouldStartWithoutAspectsConfiguration() throws Exception {
    List<Path> jars = List.of(
        interceptorsJar(), capabilityJar("jar-echo", "\"jar:\" + event.getPayload()"));

    for (String noLocation : Arrays.asList(null, "", "  ")) {
      EventBob eventBob = eventBob(new EventBobConfig(jars, null, noLocation));

      assertThat(process(eventBob, "jar-echo", "hi")).isEqualTo("jar:hi");
      assertThat(process(eventBob, "healthcheck", null)).isEqualTo(true);
      eventBob.close();
    }
  }

  @Test
  void shouldThrowWhenAspectsConfigurationCannotBeRead() {
    Path missing = tempDir.resolve("missing.yml");
    List<Path> jars = List.of(capabilityJar("jar-echo", "\"jar\""));

    assertThatThrownBy(() -> eventBob(new EventBobConfig(jars, null, missing.toString())))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("Cannot read aspects configuration: " + missing);
    assertThatThrownBy(() -> eventBob(new EventBobConfig(jars, null, "bad\u0000path")))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("Cannot read aspects configuration: bad\u0000path");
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
    EventBobConfig config = new EventBobConfig(
        List.of(capabilityJar("jar-echo", "\"jar\"")), null, aspects.toString());

    assertThatThrownBy(() -> eventBob(config))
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
    EventBobConfig config = new EventBobConfig(
        List.of(capabilityJar("jar-echo", "\"jar\"")), null, aspects.toString());

    assertThatThrownBy(() -> eventBob(config))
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
    EventBobConfig config = new EventBobConfig(
        List.of(interceptorsJar(), capabilityJar("jar-echo", "\"jar\"")), null,
        aspects.toString());

    assertThatThrownBy(() -> eventBob(config))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("Handler loading failed:Aspect 1 lists unknown interceptor name: nope");
  }

  @Test
  void shouldThrowWhenAspectListsInterceptorNameTwice() {
    Path aspects = aspectsFile(
        """
        aspects:
          - capabilityNamePattern: jar-echo
            interceptorNames: [mark, mark]
        """);
    EventBobConfig config = new EventBobConfig(
        List.of(interceptorsJar(), capabilityJar("jar-echo", "\"jar\"")), null,
        aspects.toString());

    assertThatThrownBy(() -> eventBob(config))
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
    EventBobConfig config = new EventBobConfig(
        List.of(interceptorsJar(), capabilityJar("jar-echo", "\"jar:\" + event.getPayload()")),
        null, aspects.toString());

    EventBob eventBob = eventBob(config);

    assertThat(process(eventBob, "healthcheck", null)).isEqualTo("mark:true");
    assertThat(process(eventBob, "jar-echo", "hi")).isEqualTo("jar:hi");
    eventBob.close();
  }

  @Test
  void shouldNotTreatAspectsLocationAsHandlerJarPath() throws Exception {
    Path aspects = aspectsFile(
        """
        aspects:
          - capabilityNamePattern: jar-echo
            interceptorNames: [mark]
        """);
    List<Path> jars = List.of(
        interceptorsJar(), capabilityJar("jar-echo", "\"jar:\" + event.getPayload()"));
    try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext()) {
      context.getEnvironment().getPropertySources().addFirst(new MapPropertySource("test",
          Map.of("eventbob.aspects.location", aspects.toString())));
      RootBeanDefinition jarPaths = new RootBeanDefinition(List.class, () -> jars);
      jarPaths.setTargetType(ResolvableType.forClassWithGenerics(List.class, Path.class));
      context.registerBeanDefinition("handlerJarPaths", jarPaths);
      context.register(EventBobConfig.class);
      context.refresh();

      assertThat(context.getBeansOfType(Path.class)).isEmpty();
      assertThat(process(context.getBean(EventBob.class), "jar-echo", "hi"))
          .isEqualTo("mark:jar:hi");
    }
  }

  @Test
  void contextClose_closesEventBobBeforeTheCapabilitiesJarLoader() throws Exception {
    Path jar = blockingJar();
    AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext();
    RootBeanDefinition jarPaths = new RootBeanDefinition(List.class, () -> List.of(jar));
    jarPaths.setTargetType(ResolvableType.forClassWithGenerics(List.class, Path.class));
    context.registerBeanDefinition("handlerJarPaths", jarPaths);
    context.register(EventBobConfig.class);
    context.refresh();
    EventBob eventBob = context.getBean(EventBob.class);
    CountDownLatch started = new CountDownLatch(1);
    CountDownLatch release = new CountDownLatch(1);
    Event request = Event
        .builder()
        .source("test")
        .target("blocking")
        .payload(List.of(started, release))
        .build();

    final CompletableFuture<Event> response =
        eventBob.processEvent(request, (error, event) -> null);
    assertThat(started.await(10, TimeUnit.SECONDS)).isTrue();
    AtomicReference<Throwable> closeFailure = new AtomicReference<>();
    Thread closer = new Thread(() -> {
      try {
        context.close();
      } catch (Throwable t) {
        closeFailure.set(t);
      }
    }, "closer");
    closer.start();
    awaitTimedWaitingInEventBobClose(closer);
    release.countDown();

    assertThat(response.get(10, TimeUnit.SECONDS).getPayload()).isEqualTo("lazy");
    closer.join(10_000);
    assertThat(closer.isAlive()).isFalse();
    assertThat(closeFailure.get()).isNull();
  }

  // --- helpers ---

  private static EventBob eventBob(EventBobConfig config) {
    HttpClient httpClient = config.httpClient();
    HealthcheckHandler healthcheckHandler = config.healthcheckHandler();
    return config.eventBob(httpClient, config.capabilitiesJarLoader(healthcheckHandler));
  }

  private Path capabilityJar(String capability, String payload) {
    return capabilitiesJar(tempDir, capability + ".jar", Map.of(
        "fxsp.JarCapability", handlerSource("fxsp.JarCapability",
            "@io.eventbob.core.Capability(\"" + capability + "\")", "", payload)));
  }

  /**
   * A JAR that contributes one interceptor and no capability.
   */
  private Path interceptorOnlyJar() {
    return capabilitiesJar(tempDir, "interceptors.jar", Map.of(
        "fxspi.Mark", interceptorSource("fxspi.Mark",
            "@io.eventbob.core.InterceptorName(\"mark\")", "",
            "\"mark:\" + next.proceed().getPayload()")));
  }

  /**
   * A JAR that contributes the interceptors "mark" and "other" and no capability; each prefixes
   * the next step's payload with its name.
   */
  private Path interceptorsJar() {
    return capabilitiesJar(tempDir, "marks.jar", Map.of(
        "fxspm.Mark", interceptorSource("fxspm.Mark",
            "@io.eventbob.core.InterceptorName(\"mark\")", "",
            "\"mark:\" + next.proceed().getPayload()"),
        "fxspm.Other", interceptorSource("fxspm.Other",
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
        "fxspblock.Lazy", "package fxspblock; public class Lazy { public String value() {"
            + " return \"lazy\"; } }",
        "fxspblock.Blocking", handlerSource("fxspblock.Blocking",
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
