package io.eventbob.core;

import static io.eventbob.core.TestCapabilitiesJars.capabilitiesJar;
import static io.eventbob.core.TestCapabilitiesJars.handlerSource;
import static io.eventbob.core.TestCapabilitiesJars.interceptorSource;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * The counterexample hunt over core.T1 to core.T7: a fixture plays the host inside a bound
 * recorded run, and each test asserts the outcome its run gave.
 *
 * <p>A test that expects a violation keeps a found counterexample; nothing here fixes one. "No
 * violation" on an input means no counterexample was found on that input, nothing more. State
 * axioms are not evaluated, so the last two tests record test outcomes only.
 * </p>
 */
class CounterexampleHuntTest {
  private static final String UNMODELLED_STEP = "UNMODELLED_STEP";
  private static final String NONCONFORMING_STEP = "NONCONFORMING_STEP";
  private static final String UNMODELLED_CALL = "UNMODELLED_CALL";
  private static final String NO_SECOND_CREATED_FOR = "¬(∃l. CreatedFor(s,l,j))";
  private static final String ONE_CLASS_PER_NAME = "(∀c,d,n. InJar(c,j) ∧ Declares(c,n) ∧"
      + " Declares(d,n) ∧ (InJar(d,j) ∨ Discovered(s,d)) → c = d)";
  private static final AspectsConfiguration NO_ASPECTS = new AspectsConfiguration(List.of());

  @TempDir
  Path tempDir;

  private final RecordedRun run = RecordedRun.start();

  @Test
  void baseline() throws Exception {
    Path jar = capabilitiesJar(tempDir, "echo.jar", Map.of(
        "fxbase.Echo", handlerSource("fxbase.Echo",
            "@io.eventbob.core.Capability(\"echo\")", "", "event.getPayload()"),
        "fxbase.Mark", interceptorSource("fxbase.Mark",
            "@io.eventbob.core.InterceptorName(\"mark\")", "",
            "\"mark:\" + next.proceed().getPayload()")));
    HandlerLoader loader = loader(List.of(jar), new AspectsConfiguration(List.of(
        new AspectsConfiguration.Aspect("echo", List.of("mark")))));
    EventBob router = router(loader.loadHandlers());
    Event answer = router.processEvent(event("echo", "hello"), (failure, event) -> null)
        .get(5, TimeUnit.SECONDS);
    assertThat(answer.getPayload()).isEqualTo("mark:hello");
    router.close();
    loader.close();
    run.end();

    assertThat(run.stepIds()).containsExactly(
        "core.T1", "core.T2", "core.T2", "core.T4", "core.T5", "core.T6");
    assertNoViolation();
  }

  @Test
  void miss() throws Exception {
    HandlerLoader loader = loader(List.of(), NO_ASPECTS);
    EventBob router = router(loader.loadHandlers());
    router.processEvent(event("nowhere", "one"), (failure, event) -> null)
        .get(5, TimeUnit.SECONDS);
    router.processEvent(event("nowhere", "two"), (failure, event) -> event)
        .get(5, TimeUnit.SECONDS);
    router.close();
    loader.close();
    run.end();

    assertThat(run.stepIds()).containsExactly("core.T3", "core.T5", "core.T6");
    assertNoViolation();
  }

  @Test
  void handlerFails() throws Exception {
    EventBob router = router(Map.of("fails", (event, eventBuilder, dispatcher) -> {
      throw new IllegalStateException("handler failed");
    }));
    final HandlerLoader loader = loader(List.of(), NO_ASPECTS);
    router.processEvent(event("fails", "one"), (failure, event) -> null)
        .get(5, TimeUnit.SECONDS);
    router.processEvent(event("fails", "two"), (failure, event) -> event)
        .get(5, TimeUnit.SECONDS);
    router.close();
    loader.close();
    run.end();

    assertThat(run.stepIds())
        .containsExactly("core.T4", "core.T3", "core.T4", "core.T5", "core.T6");
    assertNoViolation();
  }

  @Test
  void creationFailureAborts() throws Exception {
    Path jar = capabilitiesJar(tempDir, "refuses.jar", Map.of(
        "fxref.Refuses", handlerSource("fxref.Refuses",
            "@io.eventbob.core.Capability(\"refuses\")",
            "  public Refuses() { throw new RuntimeException(\"constructor ran\"); }",
            "\"refuses\"")));
    HandlerLoader loader = loader(List.of(jar), NO_ASPECTS);
    assertThatThrownBy(loader::loadHandlers).isInstanceOf(IllegalStateException.class);
    run.end();

    assertThat(run.stepIds()).containsExactly("core.T1", "core.T7");
    assertNoViolation();
  }

  @Test
  void loadHandlersTwice() throws Exception {
    Path jar = echoJar("twice.jar", "fxtwice");
    HandlerLoader loader = loader(List.of(jar), NO_ASPECTS);
    loader.loadHandlers();
    loader.loadHandlers();
    run.end();
    loader.close();

    assertThat(run.stepIds()).containsExactly("core.T1", "core.T2", "core.T1", "core.T2");
    assertViolations(
        violation("core.T1", UNMODELLED_STEP, NO_SECOND_CREATED_FOR),
        violation("core.T1", UNMODELLED_STEP, ONE_CLASS_PER_NAME),
        violation("core.T2", UNMODELLED_STEP, "¬InvalidJars"));
  }

  @Test
  void errorCallbackThrows() throws Exception {
    HandlerLoader loader = loader(List.of(), NO_ASPECTS);
    EventBob router = router(Map.of("fails", (event, eventBuilder, dispatcher) -> {
      throw new IllegalStateException("handler failed");
    }));
    CompletableFuture<Event> answer =
        router.processEvent(event("fails", "one"), (failure, event) -> {
          throw new IllegalArgumentException("callback failed");
        });
    assertThatThrownBy(() -> answer.get(5, TimeUnit.SECONDS))
        .hasRootCauseInstanceOf(IllegalArgumentException.class);
    router.close();
    loader.close();
    run.end();

    assertThat(run.stepIds()).containsExactly("core.T4", "core.T6");
    assertViolations(unclaimed("InFlight"));
  }

  @Test
  void missingJar() throws Exception {
    HandlerLoader loader = loader(List.of(tempDir.resolve("missing.jar")), NO_ASPECTS);
    assertThatThrownBy(loader::loadHandlers).isInstanceOf(IOException.class);
    run.end();

    assertThat(run.stepIds()).containsExactly("core.T7");
    assertNoViolation();
  }

  @Test
  void corruptJar() throws Exception {
    Path jar = Files.write(tempDir.resolve("corrupt.jar"),
        "not a jar".getBytes(StandardCharsets.UTF_8));
    HandlerLoader loader = loader(List.of(jar), NO_ASPECTS);
    assertThatThrownBy(loader::loadHandlers).isInstanceOf(IllegalStateException.class);
    run.end();

    assertThat(run.stepIds()).containsExactly("core.T7");
    assertNoViolation();
  }

  @Test
  void jarFailsAfterItsClassLoaderIsCreated_classIsNoHandler() throws Exception {
    Path jar = capabilitiesJar(tempDir, "plain.jar", Map.of(
        "fxplain.Plain", "package fxplain;\n@io.eventbob.core.Capability(\"plain\")\n"
            + "public class Plain {}"));
    HandlerLoader loader = loader(List.of(jar), NO_ASPECTS);
    assertThatThrownBy(loader::loadHandlers).isInstanceOf(IllegalStateException.class);
    run.end();

    assertThat(run.stepIds()).containsExactly("core.T7");
    assertViolations(unclaimed("CreatedFor"));
  }

  @Test
  void jarFailsAfterItsClassLoaderIsCreated_duplicateCapabilityName() throws Exception {
    Path first = echoJar("first.jar", "fxdupa");
    Path second = echoJar("second.jar", "fxdupb");
    HandlerLoader loader = loader(List.of(first, second), NO_ASPECTS);
    assertThatThrownBy(loader::loadHandlers).isInstanceOf(IllegalStateException.class);
    run.end();

    assertThat(run.stepIds()).containsExactly("core.T1", "core.T7");
    assertViolations(unclaimed("CreatedFor"), unclaimed("Discovered"));
  }

  @Test
  void loadHandlersAfterClose() throws Exception {
    Path jar = echoJar("afterclose.jar", "fxafter");
    HandlerLoader loader = loader(List.of(jar), NO_ASPECTS);
    EventBob router = router(loader.loadHandlers());
    router.close();
    loader.close();
    loader.loadHandlers();
    run.end();
    loader.close();

    assertThat(run.stepIds())
        .containsExactly("core.T1", "core.T2", "core.T6", "core.T1", "core.T2");
    assertViolations(
        violation("core.T1", UNMODELLED_STEP, "¬LoaderClosed(s)"),
        violation("core.T1", UNMODELLED_STEP, NO_SECOND_CREATED_FOR),
        violation("core.T1", UNMODELLED_STEP, ONE_CLASS_PER_NAME),
        violation("core.T2", UNMODELLED_STEP, "¬InvalidJars"));
  }

  @Test
  void loadHandlersAfterAbort() throws Exception {
    Path jar = capabilitiesJar(tempDir, "refuses.jar", Map.of(
        "fxagain.Refuses", handlerSource("fxagain.Refuses",
            "@io.eventbob.core.Capability(\"refuses\")",
            "  public Refuses() { throw new RuntimeException(\"constructor ran\"); }",
            "\"refuses\"")));
    HandlerLoader loader = loader(List.of(jar), NO_ASPECTS);
    assertThatThrownBy(loader::loadHandlers).isInstanceOf(IllegalStateException.class);
    assertThatThrownBy(loader::loadHandlers).isInstanceOf(IllegalStateException.class);
    run.end();

    assertThat(run.stepIds()).containsExactly("core.T1", "core.T7", "core.T1", "core.T7");
    assertViolations(
        violation("core.T1", UNMODELLED_STEP, "¬Aborted(s)"),
        violation("core.T1", UNMODELLED_STEP, NO_SECOND_CREATED_FOR),
        violation("core.T1", UNMODELLED_STEP, ONE_CLASS_PER_NAME),
        violation("core.T7", UNMODELLED_STEP, "¬Aborted(s)"));
  }

  @Test
  void routerClosedTwice() throws Exception {
    HandlerLoader loader = loader(List.of(echoJar("closetwice.jar", "fxclose")), NO_ASPECTS);
    EventBob router = router(loader.loadHandlers());
    router.close();
    router.close();
    loader.close();
    router.close();
    loader.close();
    run.end();

    assertThat(run.stepIds()).containsExactly("core.T1", "core.T2", "core.T6");
    assertViolations(
        violation("core.T6", UNMODELLED_CALL, "¬RouterClosed(s)"),
        violation("core.T6", UNMODELLED_CALL, "¬RouterClosed(s)"),
        violation("core.T6", UNMODELLED_CALL, "¬RouterClosed(s)"));
  }

  @Test
  void loaderClosedBeforeTheRouter() throws Exception {
    HandlerLoader loader = loader(List.of(echoJar("order.jar", "fxorder")), NO_ASPECTS);
    EventBob router = router(loader.loadHandlers());
    loader.close();
    router.close();
    run.end();

    assertThat(run.stepIds()).containsExactly("core.T1", "core.T2");
    assertThat(run.recorderFaults()).isEmpty();
    assertThat(summaries()).containsExactly(unclaimed("LoaderClosed"), unclaimed("RouterClosed"));
    assertThat(run.notEvaluated())
        .containsExactly("core.T6 NOT EVALUATED: the run ended with the router half only");
  }

  @Test
  void interruptedCloseWithHandlerInFlight() throws Exception {
    CountDownLatch started = new CountDownLatch(1);
    CountDownLatch release = new CountDownLatch(1);
    final HandlerLoader loader = loader(List.of(), NO_ASPECTS);
    EventBob router = router(Map.of("waits", (event, eventBuilder, dispatcher) -> {
      started.countDown();
      try {
        release.await();
      } catch (InterruptedException e) {
        throw new IllegalStateException(e);
      }
      return event;
    }));
    final CompletableFuture<Event> answer =
        router.processEvent(event("waits", "one"), (failure, event) -> null);
    assertThat(started.await(5, TimeUnit.SECONDS)).isTrue();
    Thread.currentThread().interrupt();
    try {
      router.close();
    } finally {
      assertThat(Thread.interrupted()).isTrue();
      release.countDown();
    }
    answer.get(5, TimeUnit.SECONDS);
    loader.close();
    run.end();

    assertThat(run.stepIds()).containsExactly("core.T4", "core.T5", "core.T6");
    assertViolations(
        violation("core.T6", NONCONFORMING_STEP, "Keeps_ShutdownInterrupted(s,s')"));
  }

  @Test
  void processEventAfterClose() throws Exception {
    HandlerLoader loader = loader(List.of(), NO_ASPECTS);
    EventBob router = router(Map.of("echo", (event, eventBuilder, dispatcher) -> event));
    router.close();
    loader.close();
    assertThatThrownBy(
        () -> router.processEvent(event("echo", "late"), (failure, event) -> null))
        .isInstanceOf(RejectedExecutionException.class);
    run.end();

    assertThat(run.stepIds()).containsExactly("core.T6");
    assertNoViolation();
  }

  @Test
  void handlerReturnsNull() throws Exception {
    HandlerLoader loader = loader(List.of(), NO_ASPECTS);
    EventBob router = router(Map.of("null", (event, eventBuilder, dispatcher) -> null));
    Event answer = router.processEvent(event("null", "one"), (failure, event) -> null)
        .get(5, TimeUnit.SECONDS);
    assertThat(answer).isNull();
    router.close();
    loader.close();
    run.end();

    assertThat(run.stepIds()).containsExactly("core.T4", "core.T5", "core.T6");
    assertNoViolation();
  }

  @Test
  void payloadMutatedInFlightIsRecorderFaultNotCounterexample() throws Exception {
    List<String> payload = new ArrayList<>(List.of("one"));
    final HandlerLoader loader = loader(List.of(), NO_ASPECTS);
    EventBob router = router(Map.of("grows", (event, eventBuilder, dispatcher) -> {
      payload.add("added");
      return event;
    }));
    router.processEvent(event("grows", payload), (failure, event) -> null)
        .get(5, TimeUnit.SECONDS);
    router.close();
    loader.close();
    run.end();

    assertThat(run.stepIds()).containsExactly("core.T4", "core.T6");
    assertThat(run.recorderFaults())
        .singleElement()
        .satisfies(fault -> assertThat(fault)
            .hasMessageContaining("its value changed while it was in flight"));
    // The stale InFlight entry makes the later core.T6 evaluate on a wrong recorded state. The
    // fault marks the run: its violations are not counterexamples.
    assertThat(summaries()).containsExactly(violation("core.T6", NONCONFORMING_STEP,
        "(GraceElapsed(s') ↔ GraceElapsed(s) ∨ ∃x. InFlight(s',x))"));
    assertThat(run.counterexamples()).isEmpty();
  }

  private void assertNoViolation() {
    assertViolations();
  }

  /**
   * Asserts the run's violations, in the order found, that no RECORDER FAULT occurred and that
   * every Transformation the run met was evaluated.
   */
  private void assertViolations(String... expected) {
    assertThat(run.recorderFaults()).isEmpty();
    assertThat(summaries()).containsExactly(expected);
    assertThat(run.counterexamples()).hasSameSizeAs(expected);
    assertThat(run.notEvaluated()).isEmpty();
  }

  private List<String> summaries() {
    return run
        .violations()
        .stream()
        .map(violation -> Violation.CLOSED_WORLD_STEP_AXIOM.equals(violation.statementId())
            ? unclaimed(changedFluent(violation))
            : violation(violation.statementId(), violation.kind().name(),
                violation.conjunctText()))
        .toList();
  }

  private static String changedFluent(Violation violation) {
    String text = violation.conjunctText();
    String tail = text.substring(text.lastIndexOf(": ") + 2);
    return tail.substring(0, tail.indexOf(' '));
  }

  private static String violation(String statementId, String kind, String conjunctText) {
    return statementId + " " + kind + " " + conjunctText;
  }

  /**
   * A fluent change that no recorded step claimed: an unmodelled step against core.A25.
   */
  private static String unclaimed(String fluent) {
    return violation(Violation.CLOSED_WORLD_STEP_AXIOM, UNMODELLED_STEP, fluent);
  }

  private Path echoJar(String fileName, String packageName) {
    return capabilitiesJar(tempDir, fileName, Map.of(
        packageName + ".Echo", handlerSource(packageName + ".Echo",
            "@io.eventbob.core.Capability(\"echo\")", "", "event.getPayload()")));
  }

  private HandlerLoader loader(List<Path> jars, AspectsConfiguration aspects) {
    return run.bind(() -> HandlerLoader.jarLoader(jars, aspects, Map.of()));
  }

  private EventBob router(Map<String, EventHandler> handlers) {
    return run.bind(() -> {
      EventBob.Builder builder = EventBob.builder().eventBuilder(EventBuilder.builder().build());
      handlers.forEach(builder::handler);
      return builder.build();
    });
  }

  private static Event event(String target, Object payload) {
    return Event
        .builder()
        .source("test")
        .target(target)
        .payload(payload)
        .build();
  }
}
