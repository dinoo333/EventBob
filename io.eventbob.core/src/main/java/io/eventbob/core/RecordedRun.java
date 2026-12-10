package io.eventbob.core;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.StringJoiner;
import java.util.function.UnaryOperator;

/**
 * The recorded run of one loader and one router: the step order, the current recorded state, the
 * recorded steps and the violations found on them.
 *
 * <p>A loader and a router capture the bound run when they are constructed. With no run bound
 * they capture {@link #NONE}, whose every call returns at once. A call never throws into its
 * site and returns nothing the site branches on, except {@link #recording()}, which
 * {@code EventBob#processEvent} reads once. A fault inside a call is kept as a RECORDER FAULT.
 * </p>
 *
 * <p>State boundaries. A fact call updates the current recorded state at once. A recorded step's
 * {@code s} is the recorded state at the previous step boundary; its {@code s'} is the current
 * recorded state when the step's site call runs. A pending fact is claimed by the next step of
 * the Transformation that writes its fluent. A pending fact that another step meets unclaimed,
 * or that is still pending when the run ends, is an unmodelled step; it then belongs to the
 * {@code s} of the step that met it. The router build writes {@code Registered} outside every
 * step.
 * </p>
 *
 * <p>core.T6 is one recorded step over the router's close call and the loader's close call that
 * follows it. Steps recorded between the two calls stay in the run and see the router as closed.
 * </p>
 */
final class RecordedRun {

  /**
   * The run of a loader or router that was constructed with no run bound. It records nothing.
   */
  static final RecordedRun NONE = new RecordedRun(false);

  private static final ScopedValue<RecordedRun> BOUND = ScopedValue.newInstance();
  private static final Object ROUTER_HALF = new Object();

  private final boolean recording;
  private final Object lock = new Object();
  private final List<RecordedStep> steps = new ArrayList<>();
  private final List<Violation> violations = new ArrayList<>();
  private final List<Throwable> recorderFaults = new ArrayList<>();
  private final List<String> notEvaluated = new ArrayList<>();
  private final List<PendingFact> pending = new ArrayList<>();
  private final Map<Event, Integer> openRoutings = new IdentityHashMap<>();
  private RecordedState current = RecordedState.empty();
  private RecordedState boundary = RecordedState.empty();
  private RecordedState beforeRouterHalf;
  private boolean ended;

  private RecordedRun(boolean recording) {
    this.recording = recording;
  }

  /**
   * Returns a new run that records.
   */
  static RecordedRun start() {
    return new RecordedRun(true);
  }

  /**
   * Runs an operation with this run bound: a loader or a router constructed inside the operation
   * captures this run.
   */
  <R, X extends Throwable> R bind(ScopedValue.CallableOp<R, X> operation) throws X {
    return ScopedValue.where(BOUND, this).call(operation);
  }

  /**
   * Returns the bound run, or {@link #NONE}.
   */
  static RecordedRun bound() {
    return BOUND.orElse(NONE);
  }

  /**
   * Returns whether this run records.
   */
  boolean recording() {
    return recording;
  }

  // Rigid facts handed over at construction.

  /**
   * Receives what a loader was constructed with.
   */
  void loader(Collection<Path> jarPaths, AspectsConfiguration aspects,
              Map<String, ?> builtInCapabilities) {
    if (!recording) {
      return;
    }
    record(() -> changeBoth(state -> state
        .withJars(jarPaths)
        .withBuiltInNames(builtInCapabilities.keySet())
        .withListedInterceptorNames(aspects.listedInterceptorNames())));
  }

  /**
   * Receives a router's handler map. The router build is a host step: it writes
   * {@code Registered} outside every recorded step.
   */
  void router(Map<String, ?> handlers) {
    if (!recording) {
      return;
    }
    record(() -> {
      changeBoth(state -> state.withRegistered(handlers));
      if (beforeRouterHalf != null) {
        beforeRouterHalf = beforeRouterHalf.withRegistered(handlers);
      }
    });
  }

  // Fact calls. None of them is a step.

  /**
   * Records that the loader created a class loader for a JAR (CreatedFor), when the code
   * creates it. A new scan has started, so the scan has not returned.
   */
  void createdFor(ClassLoader loader, Path jar) {
    if (!recording) {
      return;
    }
    record(() -> {
      current = current.withScanReturned(false);
      fact(jar, Fluent.CREATED_FOR,
          "CreatedFor(" + RecordedState.describe(loader) + ", " + jar.getFileName() + ")",
          state -> state.withCreatedFor(loader, jar));
    });
  }

  /**
   * Records that the loader loaded and checked a capability class or an interceptor class of a
   * JAR (Discovered), with the rigid facts read from its annotations.
   */
  void discovered(Path jar, Class<?> type) {
    if (!recording) {
      return;
    }
    record(() -> {
      Set<String> declared = new LinkedHashSet<>();
      for (Capability capability : type.getAnnotationsByType(Capability.class)) {
        declared.add(capability.value());
      }
      InterceptorName interceptorName = type.getAnnotation(InterceptorName.class);
      current = current.withClass(type, jar, declared,
          interceptorName == null ? null : interceptorName.value());
      fact(jar, Fluent.DISCOVERED, "Discovered(" + RecordedState.describe(type) + ")",
          state -> state.withDiscovered(type));
    });
  }

  /**
   * Records that the scan of every JAR returned: the phase changes from scan to create.
   */
  void scanReturned() {
    if (!recording) {
      return;
    }
    record(() -> current = current.withScanReturned(true));
  }

  /**
   * Records the router half of core.T6: the router's close call is about to return.
   *
   * @param terminated  whether every routing task had ended
   * @param interrupted whether the await of in-flight handlers was interrupted
   */
  void routerClosed(boolean terminated, boolean interrupted) {
    if (!recording) {
      return;
    }
    record(() -> {
      RecordedState before = current;
      UnaryOperator<RecordedState> effect = state -> state
          .withRouterClosed(true)
          .withGraceElapsed(state.graceElapsed() || (!terminated && !interrupted))
          .withShutdownInterrupted(state.shutdownInterrupted() || interrupted);
      RecordedState after = effect.apply(before);
      if (before.routerClosed()) {
        unpairedCloseCall(before, after, effect, "router close");
        return;
      }
      beforeRouterHalf = before;
      current = after;
      boundary = effect.apply(boundary);
      pending.add(new PendingFact(ROUTER_HALF, Fluent.ROUTER_CLOSED,
          "RouterClosed, by a router close that no loader close followed", effect));
    });
  }

  /**
   * Records the loader half of core.T6: the loader's close call closed these class loaders. A
   * pending router half makes the pair one {@code ShutdownMicrolith} step.
   */
  void loaderClosed(Collection<? extends ClassLoader> classLoaders) {
    if (!recording) {
      return;
    }
    record(() -> {
      List<ClassLoader> closedNow = List.copyOf(classLoaders);
      UnaryOperator<RecordedState> effect = state -> {
        RecordedState changed = state.withLoaderClosed(true);
        for (ClassLoader loader : closedNow) {
          changed = changed.withClosed(loader);
        }
        return changed;
      };
      if (beforeRouterHalf != null) {
        RecordedState start = beforeRouterHalf;
        beforeRouterHalf = null;
        step(CoreTransformations.SHUTDOWN_MICROLITH, RecordedStep.Facts.none(), ROUTER_HALF,
            start, effect);
        return;
      }
      RecordedState before = current;
      RecordedState after = effect.apply(before);
      if (before.keepsCoreFluents(after)) {
        unpairedCloseCall(before, after, effect, "loader close");
      } else {
        current = after;
        pending.add(new PendingFact(null, Fluent.LOADER_CLOSED,
            "LoaderClosed and Closed, by a loader close that no router close preceded", effect));
      }
    });
  }

  // Step sites.

  /**
   * Records core.T1 for a JAR whose scan completed. It claims the facts recorded for that JAR.
   */
  void scanJarForHandlers(Path jar, ClassLoader loader) {
    if (!recording) {
      return;
    }
    record(() -> step(CoreTransformations.SCAN_JAR_FOR_HANDLERS,
        RecordedStep.Facts.ofScan(jar, loader), jar, null, UnaryOperator.identity()));
  }

  /**
   * Records core.T2 for an instance the loader created and the names it bound the instance
   * under.
   */
  void instantiateHandler(Class<?> type, Object instance, Collection<String> boundNames) {
    if (!recording) {
      return;
    }
    record(() -> {
      List<String> names = List.copyOf(boundNames);
      step(CoreTransformations.INSTANTIATE_HANDLER, RecordedStep.Facts.ofInstance(type, instance),
          null, null, state -> {
            RecordedState changed = state.withInstantiated(instance, type);
            for (String name : names) {
              changed = changed.withBound(name, instance);
            }
            return changed;
          });
    });
  }

  /**
   * Records core.T7: loading aborted after closing these class loaders. The next load starts in
   * the scan phase.
   */
  void abortStartup(Collection<? extends ClassLoader> closedLoaders, Throwable failure) {
    if (!recording) {
      return;
    }
    record(() -> {
      List<ClassLoader> closedNow = List.copyOf(closedLoaders);
      step(CoreTransformations.ABORT_STARTUP, RecordedStep.Facts.ofFailure(failure), null, null,
          state -> {
            RecordedState changed = state.withAborted(true);
            for (ClassLoader loader : closedNow) {
              changed = changed.withClosed(loader);
            }
            return changed;
          });
      current = current.withScanReturned(false);
      boundary = boundary.withRigidFactsOf(current);
    });
  }

  /**
   * Records core.T4: the router found the handler of an event and is about to call it.
   */
  void routeEventBegin(Event event) {
    if (!recording) {
      return;
    }
    record(() -> {
      step(CoreTransformations.ROUTE_EVENT_BEGIN, RecordedStep.Facts.ofRouting(event, null),
          null, null, state -> state.withInFlight(event));
      openRoutings.merge(event, 1, Integer::sum);
    });
  }

  /**
   * Records core.T5: the routing of an event completed with a handler result or a callback
   * result.
   */
  void routeEventEnd(Event event, Event result) {
    if (!recording) {
      return;
    }
    record(() -> {
      requireStillFound(event, closeRouting(event));
      step(CoreTransformations.ROUTE_EVENT_END, RecordedStep.Facts.ofRouting(event, result),
          null, null, state -> state.withoutInFlight(event));
    });
  }

  /**
   * Records core.T3: the routing of an event completed with an error envelope.
   */
  void produceErrorEnvelope(Event event, Event envelope) {
    if (!recording) {
      return;
    }
    record(() -> {
      requireStillFound(event, closeRouting(event));
      step(CoreTransformations.PRODUCE_ERROR_ENVELOPE,
          RecordedStep.Facts.ofRouting(event, envelope), null, null,
          state -> state.withoutInFlight(event));
    });
  }

  /**
   * Receives the completion of a routing's returned future, from the stage that
   * {@code EventBob#processEvent} adds when its run records.
   *
   * <p>A routing whose begin was recorded and whose end was not is still open. A normal
   * completion of an open routing is the handler's result: core.T5. An exceptional completion of
   * an open routing, as when the error callback throws, ends the event's flight with no
   * Transformation: the change is a fact that no step claims. A completion after a callback
   * result, an error envelope or a miss finds no open routing and records nothing.
   * </p>
   *
   * <p>Events are compared by value. If the value of an event changed while it was in flight,
   * as when a handler mutates its payload, {@code InFlight} no longer finds it: the recorder
   * cannot end the flight and keeps a RECORDER FAULT in place of a step.
   * </p>
   */
  void routingCompleted(Event event, Event result, Throwable failure) {
    if (!recording) {
      return;
    }
    record(() -> {
      if (!closeRouting(event)) {
        return;
      }
      requireStillFound(event, true);
      if (failure == null) {
        step(CoreTransformations.ROUTE_EVENT_END, RecordedStep.Facts.ofRouting(event, result),
            null, null, state -> state.withoutInFlight(event));
      } else {
        fact(null, Fluent.IN_FLIGHT, "¬InFlight(" + RecordedState.describe(event)
            + "), by an exceptional completion of the returned future",
            state -> state.withoutInFlight(event));
      }
    });
  }

  /**
   * Closes one open routing of an event instance and returns whether there was one. The count
   * is the recorder's own bookkeeping, by identity; it is not a fluent.
   */
  private boolean closeRouting(Event event) {
    Integer open = openRoutings.get(event);
    if (open == null) {
      return false;
    }
    if (open == 1) {
      openRoutings.remove(event);
    } else {
      openRoutings.put(event, open - 1);
    }
    return true;
  }

  /**
   * Fails the recording call when a routing was open and {@code InFlight} does not find its
   * event: the event's value changed while it was in flight, and the recorded state is wrong.
   */
  private void requireStillFound(Event event, boolean wasOpen) {
    if (wasOpen && !current.inFlight().contains(event)) {
      throw new IllegalStateException("InFlight does not find " + RecordedState.describe(event)
          + ", whose begin was recorded: its value changed while it was in flight");
    }
  }

  // Results.

  /**
   * Ends the run: a fact still pending is reported as an unmodelled step, and a router close
   * that no loader close followed leaves core.T6 not evaluated. Ending twice changes nothing.
   */
  void end() {
    if (!recording) {
      return;
    }
    record(() -> {
      if (ended) {
        return;
      }
      ended = true;
      if (beforeRouterHalf != null) {
        notEvaluated.add(CoreTransformations.SHUTDOWN_MICROLITH.id()
            + " NOT EVALUATED: the run ended with the router half only");
        beforeRouterHalf = null;
      }
      for (PendingFact unclaimed : takeUnclaimed(null, true)) {
        reportUnmodelledStep(unclaimed, RecordedStep.Facts.none(), "", steps.size() + 1L);
      }
      boundary = current;
    });
  }

  /**
   * Returns the recorded steps, in step order.
   */
  List<RecordedStep> steps() {
    synchronized (lock) {
      return List.copyOf(steps);
    }
  }

  /**
   * Returns the theory IDs of the recorded steps, in step order.
   */
  List<String> stepIds() {
    synchronized (lock) {
      return steps.stream().map(RecordedStep::transformationId).toList();
    }
  }

  /**
   * Returns the violations found so far, in the order they were found.
   */
  List<Violation> violations() {
    synchronized (lock) {
      return List.copyOf(violations);
    }
  }

  /**
   * Returns the violations that count as counterexamples: none when a RECORDER FAULT occurred,
   * because the recorded state can then be wrong.
   */
  List<Violation> counterexamples() {
    synchronized (lock) {
      return recorderFaults.isEmpty() ? List.copyOf(violations) : List.of();
    }
  }

  /**
   * Returns the RECORDER FAULTs: failures inside recording calls. A fault says nothing about
   * the code or the theory and is never a violation.
   */
  List<Throwable> recorderFaults() {
    synchronized (lock) {
      return List.copyOf(recorderFaults);
    }
  }

  /**
   * Returns the Transformations the run could not evaluate, each with its reason.
   */
  List<String> notEvaluated() {
    synchronized (lock) {
      return List.copyOf(notEvaluated);
    }
  }

  /**
   * Returns the current recorded state.
   */
  RecordedState current() {
    synchronized (lock) {
      return current;
    }
  }

  // Recording.

  private void record(Runnable call) {
    synchronized (lock) {
      try {
        call.run();
      } catch (Throwable fault) {
        recorderFaults.add(fault);
      }
    }
  }

  private void changeBoth(UnaryOperator<RecordedState> change) {
    current = change.apply(current);
    boundary = change.apply(boundary);
  }

  /**
   * Applies a fact to the current recorded state. A fact that changes its fluent stays pending
   * until a step claims it.
   */
  private void fact(Object claimKey, Fluent fluent, String description,
                    UnaryOperator<RecordedState> effect) {
    RecordedState after = effect.apply(current);
    if (!current.keeps(fluent, after)) {
      pending.add(new PendingFact(claimKey, fluent, description, effect));
    }
    current = after;
  }

  /**
   * Records one step.
   *
   * @param claimKey the key of the pending facts this step claims, or null
   * @param start    the state the step starts from, or null for the previous step boundary
   * @param effect   what the code did at the step site, applied to the current recorded state
   */
  private void step(CodedTransformation transformation, RecordedStep.Facts facts, Object claimKey,
                    RecordedState start, UnaryOperator<RecordedState> effect) {
    final long sequence = steps.size() + 1L;
    RecordedState before = start != null ? start : boundary;
    for (PendingFact unclaimed : takeUnclaimed(claimKey, false)) {
      RecordedState changed = unclaimed.effect().apply(before);
      reportUnmodelledStep(unclaimed, facts, before.diff(changed), sequence);
      before = changed;
    }
    current = effect.apply(current);
    RecordedState after = current;
    before = before.withRigidFactsOf(after);
    List<CodedTransformation.Outcome> outcomes = transformation.evaluate(before, after, facts);
    steps.add(new RecordedStep(sequence, transformation.id(), facts, before, after, outcomes));
    report(transformation, facts, before, after, outcomes, sequence);
    boundary = after;
  }

  /**
   * Removes and returns the pending facts that the arriving step does not claim. The facts the
   * step claims are removed too. A pending router half stays, unless the run is ending: only
   * core.T6 claims it, and steps between the two close calls stay in the run.
   */
  private List<PendingFact> takeUnclaimed(Object claimKey, boolean ending) {
    List<PendingFact> unclaimed = new ArrayList<>();
    Iterator<PendingFact> iterator = pending.iterator();
    while (iterator.hasNext()) {
      PendingFact fact = iterator.next();
      if (claimKey != null && claimKey.equals(fact.claimKey())) {
        iterator.remove();
      } else if (ending || fact.claimKey() != ROUTER_HALF) {
        iterator.remove();
        unclaimed.add(fact);
      }
    }
    return unclaimed;
  }

  private void reportUnmodelledStep(PendingFact fact, RecordedStep.Facts facts, String diff,
                                    long sequence) {
    violations.add(new Violation(Violation.CLOSED_WORLD_STEP_AXIOM,
        fact.description() + ": " + fact.fluent().theoryName()
            + " changed outside every recorded step", null, Violation.Kind.UNMODELLED_STEP,
        false, facts, diff, sequence));
  }

  private void report(CodedTransformation transformation, RecordedStep.Facts facts,
                      RecordedState before, RecordedState after,
                      List<CodedTransformation.Outcome> outcomes, long sequence) {
    boolean preViolated = outcomes
        .stream()
        .anyMatch(outcome -> outcome.conjunct().part() == CodedTransformation.Part.PRE
            && outcome.result() == CodedTransformation.Result.VIOLATED);
    Violation.Kind kind;
    if (!preViolated) {
      kind = Violation.Kind.NONCONFORMING_STEP;
    } else if (before.keepsCoreFluents(after)) {
      kind = Violation.Kind.UNMODELLED_CALL;
    } else {
      kind = Violation.Kind.UNMODELLED_STEP;
    }
    CodedTransformation.Part reported =
        preViolated ? CodedTransformation.Part.PRE : CodedTransformation.Part.POST;
    boolean preUndecided = outcomes
        .stream()
        .anyMatch(outcome -> outcome.conjunct().part() == CodedTransformation.Part.PRE
            && outcome.conjunct().kind() == CodedTransformation.Kind.EVALUATED
            && outcome.result() == CodedTransformation.Result.NOT_EVALUATED);
    for (CodedTransformation.Outcome outcome : outcomes) {
      if (outcome.result() == CodedTransformation.Result.VIOLATED
          && outcome.conjunct().part() == reported) {
        violations.add(new Violation(transformation.id(), outcome.conjunct().text(), reported,
            kind, preUndecided, facts, before.diff(after), sequence));
      }
    }
  }

  /**
   * Handles a close call that completes no pair: a router close on a closed router, or a loader
   * close with no pending router half that changes no fluent. With no fluent changed and a
   * closed router it is an UNMODELLED CALL against the {@code .pre} of core.T6. A change it
   * makes stays pending, and no step claims it.
   */
  private void unpairedCloseCall(RecordedState before, RecordedState after,
                                 UnaryOperator<RecordedState> effect, String call) {
    CodedTransformation shutdown = CoreTransformations.SHUTDOWN_MICROLITH;
    if (!before.keepsCoreFluents(after)) {
      current = after;
      Fluent changed = null;
      StringJoiner names = new StringJoiner(", ");
      for (Fluent fluent : Fluent.values()) {
        if (fluent != Fluent.REGISTERED && !before.keeps(fluent, after)) {
          changed = changed == null ? fluent : changed;
          names.add(fluent.theoryName());
        }
      }
      pending.add(new PendingFact(null, changed, "a second " + call + " changed " + names,
          effect));
      return;
    }
    CodedTransformation.Conjunct pre = shutdown.conjuncts().get(0);
    if (pre.formula().on(before, after, RecordedStep.Facts.none())
        == CodedTransformation.Result.VIOLATED) {
      violations.add(new Violation(shutdown.id(), pre.text(), CodedTransformation.Part.PRE,
          Violation.Kind.UNMODELLED_CALL, false, RecordedStep.Facts.none(), "",
          steps.size() + 1L));
    } else {
      notEvaluated.add(shutdown.id() + " NOT EVALUATED: a " + call
          + " changed no fluent and no router close preceded it");
    }
  }

  /**
   * A fluent change made by a fact call, waiting for the step that claims it.
   *
   * @param claimKey    the key of the step that may claim it: the JAR for core.T1, the router
   *                    half for core.T6, or null when no step can claim it
   * @param fluent      the fluent it changed
   * @param description the change, for a violation
   * @param effect      the change, as applied to a recorded state
   */
  private record PendingFact(Object claimKey, Fluent fluent, String description,
                             UnaryOperator<RecordedState> effect) {
  }
}
