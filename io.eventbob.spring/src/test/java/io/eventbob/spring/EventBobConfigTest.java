package io.eventbob.spring;

import static io.eventbob.core.TestCapabilitiesJars.capabilitiesJar;
import static io.eventbob.core.TestCapabilitiesJars.handlerSource;
import static io.eventbob.core.TestCapabilitiesJars.interceptorSource;
import static io.eventbob.core.TestCapabilitiesJars.jar;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.fail;

import io.eventbob.core.Event;
import io.eventbob.core.EventBob;
import io.eventbob.spring.adapter.RemoteCapability;
import io.eventbob.spring.handlers.HealthcheckHandler;
import java.net.URI;
import java.net.http.HttpClient;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.support.RootBeanDefinition;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.core.ResolvableType;

class EventBobConfigTest {
  private static final String NO_CAPABILITIES_SUPPLIED =
      "No capabilities supplied: no capabilities JAR and no remote capability";

  @TempDir
  Path tempDir;

  @Test
  void shouldLoadBothJarAndRemoteHandlers() throws Exception {
    Path jar = capabilityJar("jar-echo", "\"jar:\" + event.getPayload()");
    List<RemoteCapability> remoteCapabilities = List.of(
        new RemoteCapability("remote-upper", URI.create("http://localhost:8080"))
    );
    EventBobConfig config = new EventBobConfig(List.of(jar), remoteCapabilities);

    EventBob eventBob = eventBob(config);

    assertThat(process(eventBob, "jar-echo", "hi")).isEqualTo("jar:hi");
    assertThat(process(eventBob, "healthcheck", null)).isEqualTo(true);
    eventBob.close();
  }

  @Test
  void shouldAbortWhenBothSourcesAreNull() {
    EventBobConfig config = new EventBobConfig(null, null);

    assertThatThrownBy(() -> eventBob(config))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage(NO_CAPABILITIES_SUPPLIED);
  }

  @Test
  void shouldCreateHttpClientBean() {
    EventBobConfig config = new EventBobConfig(null, null);

    HttpClient httpClient = config.httpClient();

    assertThat(httpClient).isNotNull();
    assertThat(httpClient.version()).isEqualTo(HttpClient.Version.HTTP_1_1);
  }

  @Test
  void shouldCreateHealthcheckHandlerBean() {
    EventBobConfig config = new EventBobConfig(null, null);

    assertThat(config.healthcheckHandler()).isNotNull();
  }

  @Test
  void shouldAbortWhenBothSourcesAreEmpty() {
    EventBobConfig config = new EventBobConfig(List.of(), List.of());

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
    EventBobConfig config = new EventBobConfig(List.of(emptyJar), remoteCapabilities);

    assertThatThrownBy(() -> eventBob(config))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining(
            "JAR contributes neither a capability nor an interceptor: " + emptyJar);
  }

  @Test
  void shouldStartWithInterceptorOnlyJarBesideCapabilityJar() throws Exception {
    Path interceptorJar = interceptorOnlyJar();
    Path jar = capabilityJar("jar-echo", "\"jar:\" + event.getPayload()");
    EventBobConfig config = new EventBobConfig(List.of(interceptorJar, jar), null);

    EventBob eventBob = eventBob(config);

    assertThat(process(eventBob, "jar-echo", "hi")).isEqualTo("jar:hi");
    assertThat(process(eventBob, "healthcheck", null)).isEqualTo(true);
    eventBob.close();
  }

  @Test
  void shouldThrowWhenOnlyInterceptorJarsAndNoRemote() {
    EventBobConfig config = new EventBobConfig(List.of(interceptorOnlyJar()), null);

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
    EventBobConfig config = new EventBobConfig(null, remoteCapabilities);

    EventBob eventBob = eventBob(config);

    assertThat(eventBob).isNotNull();
  }

  @Test
  void shouldThrowOnDuplicateCapabilityAcrossJarAndRemote() {
    Path jar = capabilityJar("dup", "\"jar\"");
    List<RemoteCapability> remoteCapabilities = List.of(
        new RemoteCapability("dup", URI.create("http://localhost:9000"))
    );
    EventBobConfig config = new EventBobConfig(List.of(jar), remoteCapabilities);

    assertThatThrownBy(() -> eventBob(config))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("Duplicate capability: dup");
  }

  @Test
  void shouldThrowWhenJarDeclaresHealthcheck() {
    Path jar = capabilityJar("healthcheck", "\"jar\"");
    EventBobConfig config = new EventBobConfig(List.of(jar), null);

    assertThatThrownBy(() -> eventBob(config))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("Duplicate capability: healthcheck");
  }

  @Test
  void shouldThrowWhenRemoteDeclaresHealthcheck() {
    List<RemoteCapability> remoteCapabilities = List.of(
        new RemoteCapability("healthcheck", URI.create("http://localhost:9000"))
    );
    EventBobConfig config = new EventBobConfig(null, remoteCapabilities);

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
    EventBobConfig config = new EventBobConfig(null, remoteCapabilities);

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
    EventBobConfig config = new EventBobConfig(List.of(jar), null);

    assertThatThrownBy(() -> eventBob(config))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("Cannot create capability class fxspfail.Failing")
        .hasRootCauseMessage("Simulated failure");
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
