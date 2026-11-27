package io.eventbob.dropwizard;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.eventbob.core.Capability;
import io.eventbob.core.CapabilityInterceptor;
import io.eventbob.core.Dispatcher;
import io.eventbob.core.Event;
import io.eventbob.core.EventBob;
import io.eventbob.core.EventBuilder;
import io.eventbob.core.EventHandler;
import io.eventbob.core.HandlerLifecycle;
import io.eventbob.core.LifecycleContext;
import io.eventbob.dropwizard.adapter.NamedInterceptor;
import io.eventbob.dropwizard.adapter.RemoteCapability;
import io.eventbob.dropwizard.handlers.HealthcheckHandler;
import java.net.URI;
import java.net.http.HttpClient;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.PatternSyntaxException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class EventBobBundleTest {

  @Test
  void shouldLoadBothJarAndRemoteHandlers() throws Exception {
    List<RemoteCapability> remoteCapabilities = List.of(
        new RemoteCapability("remote-upper", URI.create("http://localhost:8080"))
    );

    EventBobBundle bundle = new EventBobBundle(null, null, remoteCapabilities, null, null);
    HttpClient httpClient = bundle.httpClient();
    HealthcheckHandler healthcheckHandler = bundle.healthcheckHandler();

    EventBob eventBob = bundle.eventBob(healthcheckHandler, httpClient);

    assertThat(eventBob).isNotNull();
  }

  @Test
  void shouldHandleNullRemoteCapabilities() throws Exception {
    EventBobBundle bundle = new EventBobBundle(null, null, null, null, null);

    HttpClient httpClient = bundle.httpClient();
    HealthcheckHandler healthcheckHandler = bundle.healthcheckHandler();
    EventBob eventBob = bundle.eventBob(healthcheckHandler, httpClient);

    assertThat(eventBob).isNotNull();
  }

  @Test
  void shouldCreateHttpClient() {
    EventBobBundle bundle = new EventBobBundle(null, null, null, null, null);

    HttpClient httpClient = bundle.httpClient();

    assertThat(httpClient).isNotNull();
    assertThat(httpClient.version()).isEqualTo(HttpClient.Version.HTTP_1_1);
  }

  @Test
  void shouldCreateHealthcheckHandler() {
    EventBobBundle bundle = new EventBobBundle(null, null, null, null, null);

    assertThat(bundle.healthcheckHandler()).isNotNull();
  }

  @Test
  void shouldHandleEmptyHandlerJarPaths() throws Exception {
    EventBobBundle bundle = new EventBobBundle(List.of(), null, List.of(), null, null);
    HttpClient httpClient = bundle.httpClient();
    HealthcheckHandler healthcheckHandler = bundle.healthcheckHandler();

    EventBob eventBob = bundle.eventBob(healthcheckHandler, httpClient);

    assertThat(eventBob).isNotNull();
  }

  @Test
  void shouldRegisterRemoteHandlersInEventBob() throws Exception {
    List<RemoteCapability> remoteCapabilities = List.of(
        new RemoteCapability("remote-echo", URI.create("http://localhost:9000")),
        new RemoteCapability("remote-upper", URI.create("http://localhost:9001"))
    );

    EventBobBundle bundle = new EventBobBundle(null, null, remoteCapabilities, null, null);
    HttpClient httpClient = bundle.httpClient();
    HealthcheckHandler healthcheckHandler = bundle.healthcheckHandler();

    EventBob eventBob = bundle.eventBob(healthcheckHandler, httpClient);

    assertThat(eventBob).isNotNull();
  }

  @Test
  void shouldRegisterInlineLifecycleHandlers() throws Exception {
    EventBobBundle bundle =
        new EventBobBundle(null, List.of(new StubLifecycle()), null, null, null);
    HttpClient httpClient = bundle.httpClient();
    HealthcheckHandler healthcheckHandler = bundle.healthcheckHandler();

    EventBob eventBob = bundle.eventBob(healthcheckHandler, httpClient);

    assertThat(eventBob).isNotNull();
  }

  @Test
  void shouldThrowOnDuplicateCapabilityAcrossInlineAndRemote() {
    List<RemoteCapability> remoteCapabilities = List.of(
        new RemoteCapability("stub", URI.create("http://localhost:9000"))
    );
    EventBobBundle bundle =
        new EventBobBundle(null, List.of(new StubLifecycle()), remoteCapabilities,
            null, null);
    HttpClient httpClient = bundle.httpClient();
    HealthcheckHandler healthcheckHandler = bundle.healthcheckHandler();

    assertThatThrownBy(() -> bundle.eventBob(healthcheckHandler, httpClient))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("stub");
  }

  @Test
  void shouldInvokeInterceptorConfiguredInTheAspectsFile(@TempDir Path tempDir) throws Exception {
    Path aspectsFile = tempDir.resolve("aspects.yml");
    Files.writeString(aspectsFile,
        """
        aspects:
          capabilities:
            - name: "stub"
              interceptors:
              - recordingInterceptor
        """);
    RecordingInterceptor recording = new RecordingInterceptor();
    EventBobBundle bundle = new EventBobBundle(null, List.of(new StubLifecycle()), null,
        aspectsFile.toString(),
        List.of(new NamedInterceptor("recordingInterceptor", recording)));

    try (EventBob eventBob = bundle.eventBob(bundle.healthcheckHandler(), bundle.httpClient())) {
      Event response = eventBob
          .processEvent(Event
              .builder()
              .source("client")
              .target("stub")
              .payload("hello")
              .build(), (error, original) -> null)
          .get(5, TimeUnit.SECONDS);

      assertThat(recording.invocations).hasValue(1);
      assertThat(response.getPayload()).isEqualTo("intercepted:hello");
    }
  }

  @Test
  void shouldAttachNoAspectsWhenNoAspectsFileIsConfigured() throws Exception {
    EventBobBundle bundle =
        new EventBobBundle(null, List.of(new StubLifecycle()), null, "   ", null);

    try (EventBob eventBob = bundle.eventBob(bundle.healthcheckHandler(), bundle.httpClient())) {
      Event response = eventBob
          .processEvent(Event
              .builder()
              .source("client")
              .target("stub")
              .payload("hello")
              .build(), (error, original) -> null)
          .get(5, TimeUnit.SECONDS);

      assertThat(response.getPayload()).isEqualTo("hello");
    }
  }

  @Test
  void shouldFailWhenTheConfiguredAspectsFileDoesNotExist(@TempDir Path tempDir) {
    EventBobBundle bundle = new EventBobBundle(null, null, null,
        tempDir
            .resolve("typo-in-the-filename.yml")
            .toString(), null);
    HttpClient httpClient = bundle.httpClient();
    HealthcheckHandler healthcheckHandler = bundle.healthcheckHandler();

    assertThatThrownBy(() -> bundle.eventBob(healthcheckHandler, httpClient))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("typo-in-the-filename.yml")
        .hasCauseInstanceOf(NoSuchFileException.class);
  }

  @Test
  void shouldFailWhenApplicationInterceptorNameCollidesWithShippedOne(@TempDir Path tempDir)
      throws Exception {
    Path aspectsFile = tempDir.resolve("aspects.yml");
    Files.writeString(aspectsFile,
        """
        aspects:
          capabilities:
            - name: "stub"
              interceptors:
              - capabilityLoggingInterceptor
        """);
    EventBobBundle bundle = new EventBobBundle(null, null, null, aspectsFile.toString(),
        List.of(new NamedInterceptor("capabilityLoggingInterceptor", new RecordingInterceptor())));
    HttpClient httpClient = bundle.httpClient();
    HealthcheckHandler healthcheckHandler = bundle.healthcheckHandler();

    assertThatThrownBy(() -> bundle.eventBob(healthcheckHandler, httpClient))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("capabilityLoggingInterceptor");
  }

  @Test
  void shouldReportMalformedCapabilityNamePatternAsPatternSyntaxError(@TempDir Path tempDir)
      throws Exception {
    Path aspectsFile = tempDir.resolve("aspects.yml");
    Files.writeString(aspectsFile,
        """
        aspects:
          capabilities:
            - name: "[unclosed-character-class"
              interceptors:
              - capabilityLoggingInterceptor
        """);
    EventBobBundle bundle = new EventBobBundle(null, null, null, aspectsFile.toString(), null);
    HttpClient httpClient = bundle.httpClient();
    HealthcheckHandler healthcheckHandler = bundle.healthcheckHandler();

    assertThatThrownBy(() -> bundle.eventBob(healthcheckHandler, httpClient))
        .isInstanceOf(PatternSyntaxException.class);
  }

  // --- stubs ---

  static class RecordingInterceptor implements CapabilityInterceptor {
    private final AtomicInteger invocations = new AtomicInteger();

    @Override
    public Event intercept(Event event, EventBuilder eventBuilder, Dispatcher dispatcher,
                           EventHandler next) {
      invocations.incrementAndGet();
      Event response = next.handle(event, eventBuilder, dispatcher);
      return Event
          .builder()
          .source(response.getSource())
          .target(response.getTarget())
          .payload("intercepted:" + response.getPayload())
          .build();
    }
  }

  @Capability("stub")
  static class StubHandler implements EventHandler {
    @Override
    public Event handle(Event event, EventBuilder eventBuilder, Dispatcher dispatcher) {
      return event;
    }
  }

  static class StubLifecycle extends HandlerLifecycle {
    private final StubHandler handler = new StubHandler();

    @Override
    public void initialize(LifecycleContext context) {
    }

    @Override
    public EventHandler getHandler() {
      return handler;
    }

    @Override
    public void shutdown() {
    }
  }
}
