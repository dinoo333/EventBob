package io.eventbob.core;

import static org.assertj.core.api.Assertions.assertThat;

import io.eventbob.core.CodedTransformation.Kind;
import io.eventbob.core.CodedTransformation.Result;
import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Path;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

/**
 * Evaluates the coded Transformations core.T1 to core.T7 on hand-built recorded states.
 *
 * <p>Each Transformation gets one satisfying input, one failing input per EVALUATED conjunct and
 * one failing input per framed fluent. A conjunct without a failing input fails its test, so no
 * EVALUATED conjunct can be one that cannot fail.
 * </p>
 */
class CoreTransformationsTest {
  private static final Path JAR = Path.of("first.jar");
  private static final Path OTHER_JAR = Path.of("second.jar");
  private final ClassLoader loader = new URLClassLoader(new URL[0]);
  private final ClassLoader otherLoader = new URLClassLoader(new URL[0]);
  private final Object instance = new Object();
  private final Event event = event("alpha", "one");
  private final Event result = event("caller", "result");

  @Test
  void catalogHoldsTheSevenCoreTransformations() {
    assertThat(CoreTransformations.all())
        .extracting(CodedTransformation::id)
        .containsExactlyInAnyOrder("core.T1", "core.T2", "core.T3", "core.T4", "core.T5",
            "core.T6", "core.T7");
    assertThat(CoreTransformations.all())
        .extracting(CodedTransformation::name)
        .containsExactlyInAnyOrder("ScanJarForHandlers", "InstantiateHandler",
            "ProduceErrorEnvelope", "RouteEvent.begin", "RouteEvent.end", "ShutdownMicrolith",
            "AbortStartup");
  }

  @Test
  void everyConjunctCarriesKindAndReasonWhenNotEvaluated() {
    for (CodedTransformation transformation : CoreTransformations.all()) {
      for (CodedTransformation.Conjunct conjunct : transformation.conjuncts()) {
        assertThat(conjunct.text()).isNotBlank();
        if (conjunct.kind() != Kind.EVALUATED) {
          assertThat(conjunct.reason()).as(conjunct.text()).isNotBlank();
        }
      }
    }
  }

  @Test
  void conjunctKindCountsPerTransformation() {
    Map<String, List<Long>> counts = new LinkedHashMap<>();
    for (CodedTransformation transformation : CoreTransformations.all()) {
      long framed = Fluent.values().length - transformation.written().size();
      counts.put(transformation.id(), List.of(
          transformation.count(Kind.EVALUATED) - framed, framed,
          transformation.count(Kind.WITNESSED), transformation.count(Kind.NOT_EVALUATED)));
    }

    // EVALUATED without the frame, framed fluents, WITNESSED, NOT EVALUATED.
    assertThat(counts).containsExactly(
        Map.entry("core.T1", List.of(10L, 10L, 2L, 1L)),
        Map.entry("core.T2", List.of(7L, 10L, 2L, 0L)),
        Map.entry("core.T3", List.of(2L, 11L, 4L, 0L)),
        Map.entry("core.T4", List.of(4L, 11L, 0L, 0L)),
        Map.entry("core.T5", List.of(2L, 11L, 2L, 0L)),
        Map.entry("core.T6", List.of(6L, 7L, 0L, 0L)),
        Map.entry("core.T7", List.of(4L, 10L, 0L, 0L)));
  }

  @Test
  void scanJarForHandlers() {
    RecordedState before = RecordedState
        .empty()
        .withJars(List.of(JAR))
        .withClass(Alpha.class, JAR, Set.of("alpha"), null)
        .withClass(Mark.class, JAR, Set.of(), "mark");
    RecordedState after = before
        .withCreatedFor(loader, JAR)
        .withDiscovered(Alpha.class)
        .withDiscovered(Mark.class);
    Input satisfying = new Input(before, after, RecordedStep.Facts.ofScan(JAR, loader));
    CodedTransformation transformation = CoreTransformations.SCAN_JAR_FOR_HANDLERS;

    assertEveryEvaluatedConjunctHolds(transformation, satisfying);
    Map<String, Input> failing = new LinkedHashMap<>();
    failing.put("¬Aborted(s)", satisfying.before(before.withAborted(true)));
    failing.put("¬LoaderClosed(s)", satisfying.before(before.withLoaderClosed(true)));
    failing.put("¬(∃l. CreatedFor(s,l,j))",
        satisfying.before(before.withCreatedFor(otherLoader, JAR)));
    failing.put("(∀c,n. InJar(c,j) ∧ Declares(c,n) → ImplementsHandler(c) ∧ ¬∃b. BuiltIn(n,b))",
        satisfying.before(before.withBuiltInNames(List.of("alpha"))));
    failing.put("(∀c,d,n. InJar(c,j) ∧ Declares(c,n) ∧ Declares(d,n) ∧ (InJar(d,j) ∨"
            + " Discovered(s,d)) → c = d)",
        satisfying.before(before
            .withClass(AlphaAgain.class, OTHER_JAR, Set.of("alpha"), null)
            .withDiscovered(AlphaAgain.class)));
    failing.put("(∀c,d,x. InJar(c,j) ∧ DeclaresIName(c,x) ∧ DeclaresIName(d,x) ∧ (InJar(d,j) ∨"
            + " Discovered(s,d)) → c = d)",
        satisfying.before(before.withClass(MarkAgain.class, JAR, Set.of(), "mark")));
    failing.put("∃l. ¬(∃k. CreatedFor(s,l,k))",
        satisfying.before(before.withCreatedFor(loader, OTHER_JAR)));
    failing.put("¬Closed(s,l)", satisfying.before(before.withClosed(loader)));
    failing.put("(∀l2,k. CreatedFor(s',l2,k) ↔ CreatedFor(s,l2,k) ∨ (l2 = l ∧ k = j))",
        satisfying.after(before.withDiscovered(Alpha.class).withDiscovered(Mark.class)));
    failing.put("(∀c. Discovered(s',c) ↔ Discovered(s,c) ∨ (InJar(c,j) ∧ ¬Skipped(c)))",
        satisfying.after(before.withCreatedFor(loader, JAR).withDiscovered(Alpha.class)));
    assertEachEvaluatedConjunctCanFail(transformation, failing);
    assertEachFramedFluentCanFail(transformation, satisfying);
  }

  @Test
  void scanJarForHandlers_rejectsCapabilityClassThatIsNoHandler() {
    RecordedState before = RecordedState
        .empty()
        .withClass(PlainClass.class, JAR, Set.of("plain"), null);
    Input input = new Input(before, before, RecordedStep.Facts.ofScan(JAR, loader));

    assertThat(resultOf(CoreTransformations.SCAN_JAR_FOR_HANDLERS, input,
        "(∀c,n. InJar(c,j) ∧ Declares(c,n) → ImplementsHandler(c) ∧ ¬∃b. BuiltIn(n,b))"))
        .isEqualTo(Result.VIOLATED);
  }

  @Test
  void instantiateHandler() {
    RecordedState before = RecordedState
        .empty()
        .withJars(List.of(JAR))
        .withClass(Alpha.class, JAR, Set.of("alpha"), null)
        .withCreatedFor(loader, JAR)
        .withDiscovered(Alpha.class);
    RecordedState after = before
        .withInstantiated(instance, Alpha.class)
        .withBound("alpha", instance);
    Input satisfying =
        new Input(before, after, RecordedStep.Facts.ofInstance(Alpha.class, instance));
    CodedTransformation transformation = CoreTransformations.INSTANTIATE_HANDLER;

    assertEveryEvaluatedConjunctHolds(transformation, satisfying);
    Map<String, Input> failing = new LinkedHashMap<>();
    failing.put("¬Aborted(s)", satisfying.before(before.withAborted(true)));
    failing.put("¬InvalidJars", satisfying.before(before.withBuiltInNames(List.of("alpha"))));
    failing.put("DiscoveryComplete(s)",
        satisfying.before(before.withClass(Mark.class, JAR, Set.of(), "mark")));
    failing.put("Discovered(s,c)", new Input(before, after,
        RecordedStep.Facts.ofInstance(Mark.class, instance)));
    failing.put("¬(∃x. Instantiated(s,x) ∧ classOf(x) = c)",
        satisfying.before(before.withInstantiated(new Object(), Alpha.class)));
    failing.put("(∀x. Instantiated(s',x) ↔ Instantiated(s,x) ∨ x = h)",
        satisfying.after(before.withBound("alpha", instance)));
    failing.put("(∀n,x. Bound(s',n,x) ↔ Bound(s,n,x) ∨ (x = h ∧ Declares(c,n)))",
        satisfying.after(before.withInstantiated(instance, Alpha.class)));
    assertEachEvaluatedConjunctCanFail(transformation, failing);
    assertEachFramedFluentCanFail(transformation, satisfying);
  }

  @Test
  void instantiateHandler_boundUnderUndeclaredNameFails() {
    RecordedState before = RecordedState
        .empty()
        .withClass(Alpha.class, JAR, Set.of("alpha"), null)
        .withDiscovered(Alpha.class);
    RecordedState after = before
        .withInstantiated(instance, Alpha.class)
        .withBound("alpha", instance)
        .withBound("undeclared", instance);
    Input input = new Input(before, after, RecordedStep.Facts.ofInstance(Alpha.class, instance));

    assertThat(resultOf(CoreTransformations.INSTANTIATE_HANDLER, input,
        "(∀n,x. Bound(s',n,x) ↔ Bound(s,n,x) ∨ (x = h ∧ Declares(c,n)))"))
        .isEqualTo(Result.VIOLATED);
  }

  @Test
  void produceErrorEnvelope() {
    RecordedState registered = RecordedState.empty().withRegistered(Map.of("alpha", instance));
    RecordedState before = registered.withInFlight(event);
    Input satisfying =
        new Input(before, registered, RecordedStep.Facts.ofRouting(event, result));
    CodedTransformation transformation = CoreTransformations.PRODUCE_ERROR_ENVELOPE;

    assertEveryEvaluatedConjunctHolds(transformation, satisfying);
    Map<String, Input> failing = new LinkedHashMap<>();
    failing.put("(InFlight(s,e) ∨ (Miss(s,e) ∧ ¬RouterClosed(s)))",
        satisfying.before(registered));
    failing.put("(∀x. InFlight(s',x) ↔ InFlight(s,x) ∧ x ≠ e)", satisfying.after(before));
    assertEachEvaluatedConjunctCanFail(transformation, failing);
    assertEachFramedFluentCanFail(transformation, satisfying);
  }

  @Test
  void produceErrorEnvelope_forMissHoldsWhileRouterIsOpenOnly() {
    RecordedState open = RecordedState.empty();
    RecordedStep.Facts facts = RecordedStep.Facts.ofRouting(event, result);
    String pre = "(InFlight(s,e) ∨ (Miss(s,e) ∧ ¬RouterClosed(s)))";

    assertThat(resultOf(CoreTransformations.PRODUCE_ERROR_ENVELOPE,
        new Input(open, open, facts), pre)).isEqualTo(Result.HELD);
    assertThat(resultOf(CoreTransformations.PRODUCE_ERROR_ENVELOPE,
        new Input(open.withRouterClosed(true), open, facts), pre)).isEqualTo(Result.VIOLATED);
  }

  @Test
  void routeEventBegin() {
    RecordedState before = RecordedState.empty().withRegistered(Map.of("alpha", instance));
    RecordedState after = before.withInFlight(event);
    Input satisfying = new Input(before, after, RecordedStep.Facts.ofRouting(event, null));
    CodedTransformation transformation = CoreTransformations.ROUTE_EVENT_BEGIN;

    assertEveryEvaluatedConjunctHolds(transformation, satisfying);
    Map<String, Input> failing = new LinkedHashMap<>();
    failing.put("¬RouterClosed(s)", satisfying.before(before.withRouterClosed(true)));
    failing.put("¬Miss(s,e)", satisfying.before(RecordedState.empty()));
    failing.put("¬InFlight(s,e)", satisfying.before(before.withInFlight(event("alpha", "one"))));
    failing.put("(∀x. InFlight(s',x) ↔ InFlight(s,x) ∨ x = e)", satisfying.after(before));
    assertEachEvaluatedConjunctCanFail(transformation, failing);
    assertEachFramedFluentCanFail(transformation, satisfying);
  }

  @Test
  void routeEventEnd() {
    RecordedState registered = RecordedState.empty().withRegistered(Map.of("alpha", instance));
    RecordedState before = registered.withInFlight(event);
    Input satisfying =
        new Input(before, registered, RecordedStep.Facts.ofRouting(event, result));
    CodedTransformation transformation = CoreTransformations.ROUTE_EVENT_END;

    assertEveryEvaluatedConjunctHolds(transformation, satisfying);
    Map<String, Input> failing = new LinkedHashMap<>();
    failing.put("(InFlight(s,e) ∨ (Miss(s,e) ∧ ¬RouterClosed(s)))",
        satisfying.before(registered));
    failing.put("(∀x. InFlight(s',x) ↔ InFlight(s,x) ∧ x ≠ e)", satisfying.after(before));
    assertEachEvaluatedConjunctCanFail(transformation, failing);
    assertEachFramedFluentCanFail(transformation, satisfying);
  }

  @Test
  void shutdownMicrolith() {
    RecordedState before = RecordedState.empty().withCreatedFor(loader, JAR);
    RecordedState after = before
        .withRouterClosed(true)
        .withLoaderClosed(true)
        .withClosed(loader);
    Input satisfying = new Input(before, after, RecordedStep.Facts.none());
    CodedTransformation transformation = CoreTransformations.SHUTDOWN_MICROLITH;

    assertEveryEvaluatedConjunctHolds(transformation, satisfying);
    Map<String, Input> failing = new LinkedHashMap<>();
    failing.put("¬RouterClosed(s)", satisfying.before(before.withRouterClosed(true)));
    failing.put("RouterClosed(s')", satisfying.after(after.withRouterClosed(false)));
    failing.put("LoaderClosed(s')", satisfying.after(after.withLoaderClosed(false)));
    failing.put("(∀x. InFlight(s',x) → InFlight(s,x))",
        satisfying.after(after.withInFlight(event)));
    failing.put("(GraceElapsed(s') ↔ GraceElapsed(s) ∨ ∃x. InFlight(s',x))",
        satisfying.after(after.withGraceElapsed(true)));
    failing.put("(∀l. Closed(s',l) ↔ Closed(s,l) ∨ ∃j. CreatedFor(s,l,j))",
        satisfying.after(before.withRouterClosed(true).withLoaderClosed(true)));
    assertEachEvaluatedConjunctCanFail(transformation, failing);
    assertEachFramedFluentCanFail(transformation, satisfying);
  }

  @Test
  void shutdownMicrolith_graceElapsesWhenHandlerIsStillInFlight() {
    RecordedState before = RecordedState.empty().withInFlight(event);
    RecordedState closed = before.withRouterClosed(true).withLoaderClosed(true);
    String post = "(GraceElapsed(s') ↔ GraceElapsed(s) ∨ ∃x. InFlight(s',x))";

    assertThat(resultOf(CoreTransformations.SHUTDOWN_MICROLITH,
        new Input(before, closed.withGraceElapsed(true), RecordedStep.Facts.none()), post))
        .isEqualTo(Result.HELD);
    assertThat(resultOf(CoreTransformations.SHUTDOWN_MICROLITH,
        new Input(before, closed, RecordedStep.Facts.none()), post))
        .isEqualTo(Result.VIOLATED);
  }

  @Test
  void abortStartup() {
    RecordedState before = RecordedState
        .empty()
        .withJars(List.of(JAR))
        .withCreatedFor(loader, JAR);
    RecordedState after = before.withAborted(true).withClosed(loader);
    Input satisfying =
        new Input(before, after, RecordedStep.Facts.ofFailure(new IOException("missing")));
    CodedTransformation transformation = CoreTransformations.ABORT_STARTUP;

    assertEveryEvaluatedConjunctHolds(transformation, satisfying);
    Map<String, Input> failing = new LinkedHashMap<>();
    failing.put("¬Aborted(s)", satisfying.before(before.withAborted(true)));
    failing.put("(InvalidJars ∨ ∃c. Discovered(s,c) ∧ ¬Creatable(c))",
        satisfying.before(everyClassCreated().withScanReturned(true)));
    failing.put("Aborted(s')", satisfying.after(before.withClosed(loader)));
    failing.put("(∀l. Closed(s',l) ↔ Closed(s,l) ∨ ∃j. CreatedFor(s,l,j))",
        satisfying.after(before.withAborted(true)));
    assertEachEvaluatedConjunctCanFail(transformation, failing);
    assertEachFramedFluentCanFail(transformation, satisfying);
  }

  @Test
  void abortStartup_secondPreConjunctFollowsThePhase() {
    String pre = "(InvalidJars ∨ ∃c. Discovered(s,c) ∧ ¬Creatable(c))";
    RecordedState created = everyClassCreated();
    RecordedState notCreated = RecordedState
        .empty()
        .withJars(List.of(JAR))
        .withClass(Alpha.class, JAR, Set.of("alpha"), null)
        .withDiscovered(Alpha.class)
        .withScanReturned(true);
    RecordedStep.Facts facts = RecordedStep.Facts.ofFailure(new IllegalStateException());

    assertThat(resultOf(CoreTransformations.ABORT_STARTUP,
        new Input(created, created, facts), pre)).isEqualTo(Result.NOT_EVALUATED);
    assertThat(resultOf(CoreTransformations.ABORT_STARTUP,
        new Input(notCreated, notCreated, facts), pre)).isEqualTo(Result.HELD);
  }

  @Test
  void invalidJars_holdsForEachRecordedDisjunct() {
    RecordedState valid = everyClassCreated();

    assertThat(CoreTransformations.invalidJars(valid)).isFalse();
    assertThat(CoreTransformations.invalidJars(
        valid.withClass(AlphaAgain.class, OTHER_JAR, Set.of("alpha"), null))).isTrue();
    assertThat(CoreTransformations.invalidJars(
        valid.withClass(PlainClass.class, JAR, Set.of("plain"), null))).isTrue();
    assertThat(CoreTransformations.invalidJars(valid.withJars(List.of(OTHER_JAR)))).isTrue();
    assertThat(CoreTransformations.invalidJars(valid
        .withClass(Mark.class, JAR, Set.of(), "mark")
        .withClass(MarkAgain.class, OTHER_JAR, Set.of(), "mark"))).isTrue();
    assertThat(CoreTransformations.invalidJars(
        valid.withBuiltInNames(List.of("alpha")))).isTrue();
    assertThat(CoreTransformations.invalidJars(
        valid.withListedInterceptorNames(List.of("unknown")))).isTrue();
  }

  @Test
  void loaderAndRouterBuiltWithNoRunBoundHoldTheNoOpRun() throws Exception {
    JarHandlerLoader unbound =
        new JarHandlerLoader(List.of(), new AspectsConfiguration(List.of()), Map.of());
    assertThat(unbound.recordedRun()).isSameAs(RecordedRun.NONE);
    assertThat(RecordedRun.NONE.recording()).isFalse();
    try (EventBob router = EventBob.builder().build()) {
      assertThat(router.recordedRun()).isSameAs(RecordedRun.NONE);
    }
    unbound.loadHandlers();
    unbound.close();
    RecordedRun.NONE.end();

    assertThat(RecordedRun.NONE.steps()).isEmpty();
    assertThat(RecordedRun.NONE.violations()).isEmpty();
    assertThat(RecordedRun.NONE.recorderFaults()).isEmpty();
  }

  @Test
  void loaderAndRouterBuiltInsideBindingHoldTheBoundRun() {
    RecordedRun run = RecordedRun.start();

    JarHandlerLoader bound = run.bind(() ->
        new JarHandlerLoader(List.of(), new AspectsConfiguration(List.of()), Map.of()));
    EventBob router = run.bind(() -> EventBob.builder().build());
    router.close();

    assertThat(run.recording()).isTrue();
    assertThat(bound.recordedRun()).isSameAs(run);
    assertThat(router.recordedRun()).isSameAs(run);
    assertThat(RecordedRun.bound()).isSameAs(RecordedRun.NONE);
  }

  @Test
  void nonconformingStepCarriesWhetherThePreWasDecided() {
    RecordedRun undecided = scannedRun();
    undecided.abortStartup(List.of(), new IllegalStateException("aborted"));
    RecordedRun decided = scannedRun();
    decided.scanReturned();
    decided.instantiateHandler(Alpha.class, instance, List.of("undeclared"));

    assertThat(undecided.recorderFaults()).isEmpty();
    assertThat(undecided.violations())
        .singleElement()
        .satisfies(violation -> {
          assertThat(violation.statementId()).isEqualTo("core.T7");
          assertThat(violation.kind()).isEqualTo(Violation.Kind.NONCONFORMING_STEP);
          assertThat(violation.conjunctText())
              .isEqualTo("(∀l. Closed(s',l) ↔ Closed(s,l) ∨ ∃j. CreatedFor(s,l,j))");
          assertThat(violation.preUndecided()).isTrue();
        });
    assertThat(decided.recorderFaults()).isEmpty();
    assertThat(decided.violations())
        .singleElement()
        .satisfies(violation -> {
          assertThat(violation.statementId()).isEqualTo("core.T2");
          assertThat(violation.kind()).isEqualTo(Violation.Kind.NONCONFORMING_STEP);
          assertThat(violation.conjunctText())
              .isEqualTo("(∀n,x. Bound(s',n,x) ↔ Bound(s,n,x) ∨ (x = h ∧ Declares(c,n)))");
          assertThat(violation.preUndecided()).isFalse();
        });
  }

  @Test
  void secondRouterCloseNamesTheFluentItChanged() {
    RecordedRun run = RecordedRun.start();
    run.routerClosed(true, false);
    run.routerClosed(true, true);
    run.end();

    assertThat(run.recorderFaults()).isEmpty();
    assertThat(run.violations())
        .extracting(Violation::conjunctText)
        .anySatisfy(text -> assertThat(text)
            .endsWith("ShutdownInterrupted changed outside every recorded step"));
  }

  private RecordedRun scannedRun() {
    RecordedRun run = RecordedRun.start();
    run.loader(List.of(JAR), new AspectsConfiguration(List.of()), Map.of());
    run.createdFor(loader, JAR);
    run.discovered(JAR, Alpha.class);
    run.scanJarForHandlers(JAR, loader);
    return run;
  }

  private RecordedState everyClassCreated() {
    return RecordedState
        .empty()
        .withJars(List.of(JAR))
        .withClass(Alpha.class, JAR, Set.of("alpha"), null)
        .withDiscovered(Alpha.class)
        .withInstantiated(instance, Alpha.class);
  }

  private static void assertEveryEvaluatedConjunctHolds(CodedTransformation transformation,
                                                        Input input) {
    for (CodedTransformation.Outcome outcome : input.evaluate(transformation)) {
      if (outcome.conjunct().kind() == Kind.EVALUATED) {
        assertThat(outcome.result())
            .as(transformation.id() + " " + outcome.conjunct().text())
            .isEqualTo(Result.HELD);
      } else {
        assertThat(outcome.result().name()).isEqualTo(outcome.conjunct().kind().name());
      }
    }
  }

  /**
   * Asserts that the failing inputs cover exactly the EVALUATED conjuncts outside the frame, and
   * that each input violates its conjunct.
   */
  private static void assertEachEvaluatedConjunctCanFail(CodedTransformation transformation,
                                                         Map<String, Input> failing) {
    List<String> evaluated = transformation
        .conjuncts()
        .stream()
        .filter(conjunct -> conjunct.kind() == Kind.EVALUATED)
        .map(CodedTransformation.Conjunct::text)
        .filter(text -> !text.startsWith("Keeps_"))
        .toList();
    assertThat(failing.keySet()).containsExactlyInAnyOrderElementsOf(evaluated);
    failing.forEach((text, input) -> assertThat(resultOf(transformation, input, text))
        .as(transformation.id() + " " + text)
        .isEqualTo(Result.VIOLATED));
  }

  private void assertEachFramedFluentCanFail(CodedTransformation transformation,
                                             Input satisfying) {
    Set<Fluent> framed = EnumSet.complementOf(EnumSet.copyOf(transformation.written()));
    assertThat(framed).isNotEmpty();
    for (Fluent fluent : framed) {
      Input changed = satisfying.after(perturbed(satisfying.after(), fluent));
      assertThat(resultOf(transformation, changed, "Keeps_" + fluent.theoryName() + "(s,s')"))
          .as(transformation.id() + " frame " + fluent)
          .isEqualTo(Result.VIOLATED);
    }
  }

  private static Result resultOf(CodedTransformation transformation, Input input, String text) {
    List<Result> results = input
        .evaluate(transformation)
        .stream()
        .filter(outcome -> outcome.conjunct().text().equals(text))
        .map(CodedTransformation.Outcome::result)
        .toList();
    assertThat(results).as("one conjunct with text " + text).hasSize(1);
    return results.get(0);
  }

  private RecordedState perturbed(RecordedState state, Fluent fluent) {
    ClassLoader fresh = new URLClassLoader(new URL[0]);
    return switch (fluent) {
      case DISCOVERED -> state.withDiscovered(PlainClass.class);
      case INSTANTIATED -> state.withInstantiated(new Object(), PlainClass.class);
      case BOUND -> state.withBound("perturbed", new Object());
      case CREATED_FOR -> state.withCreatedFor(fresh, Path.of("perturbed.jar"));
      case CLOSED -> state.withClosed(fresh);
      case REGISTERED -> state.withRegistered(Map.of("perturbed", new Object()));
      case IN_FLIGHT -> state.withInFlight(event("perturbed", "other"));
      case GRACE_ELAPSED -> state.withGraceElapsed(!state.graceElapsed());
      case ROUTER_CLOSED -> state.withRouterClosed(!state.routerClosed());
      case LOADER_CLOSED -> state.withLoaderClosed(!state.loaderClosed());
      case ABORTED -> state.withAborted(!state.aborted());
      case SHUTDOWN_INTERRUPTED -> state.withShutdownInterrupted(!state.shutdownInterrupted());
    };
  }

  private static Event event(String target, String payload) {
    return Event
        .builder()
        .source("test")
        .target(target)
        .payload(payload)
        .build();
  }

  private record Input(RecordedState before, RecordedState after, RecordedStep.Facts facts) {
    Input before(RecordedState changed) {
      return new Input(changed, after, facts);
    }

    Input after(RecordedState changed) {
      return new Input(before, changed, facts);
    }

    List<CodedTransformation.Outcome> evaluate(CodedTransformation transformation) {
      return transformation.evaluate(before, after, facts);
    }
  }

  @Capability("alpha")
  private static final class Alpha implements EventHandler {
    @Override
    public Event handle(Event event, EventBuilder eventBuilder, Dispatcher dispatcher) {
      return event;
    }
  }

  @Capability("alpha")
  private static final class AlphaAgain implements EventHandler {
    @Override
    public Event handle(Event event, EventBuilder eventBuilder, Dispatcher dispatcher) {
      return event;
    }
  }

  @Capability("plain")
  private static final class PlainClass {
  }

  @InterceptorName("mark")
  private static final class Mark implements Interceptor {
    @Override
    public Event intercept(Event event, EventBuilder eventBuilder, Next next) {
      return next.proceed();
    }
  }

  @InterceptorName("mark")
  private static final class MarkAgain implements Interceptor {
    @Override
    public Event intercept(Event event, EventBuilder eventBuilder, Next next) {
      return next.proceed();
    }
  }
}
