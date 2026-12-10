package io.eventbob.core;

import java.nio.file.Path;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * The catalog of coded Transformations: core.T1 to core.T7 of
 * {@code io.eventbob.core/docs/theory.md} §4, and nothing else.
 *
 * <p>The theory is the authority. Each constant copies the conjuncts of its statement and gives
 * each a kind. Universal quantifiers range over what the run recorded. A formula reads
 * {@code s} as the recorded state before the step, {@code s'} as the recorded state after it,
 * and the Transformation's arguments from the facts the step site passed.
 * </p>
 */
final class CoreTransformations {

  /**
   * Codes core.T1, ScanJarForHandlers(s,s',j).
   *
   * <p>Readings: {@code l} of the {@code .post} is the class loader the step site passed. A
   * class is an element of sort Class as a {@link Class} object, so a class loaded again by a
   * second class loader is another element. The recorded classes of a JAR are its capability
   * classes and interceptor classes; skipped classes are never recorded.
   * </p>
   */
  static final CodedTransformation SCAN_JAR_FOR_HANDLERS = CodedTransformation
      .named("core.T1", "ScanJarForHandlers")
      .pre("¬Aborted(s)", (s, facts) -> !s.aborted())
      .pre("¬LoaderClosed(s)", (s, facts) -> !s.loaderClosed())
      .pre("¬(∃l. CreatedFor(s,l,j))", (s, facts) -> s
          .createdFor()
          .stream()
          .noneMatch(creation -> creation.jar().equals(facts.jar())))
      .preWitnessed("(∃c. InJar(c,j) ∧ ¬Skipped(c))",
          "the loader rejects a JAR without such a class before the step site; the run does not"
              + " record skipped classes, so the range is not whole")
      .preWitnessed("(∀c. InJar(c,j) ∧ ¬Skipped(c) → Loadable(c))",
          "each such class was loaded and checked on the way to the step site")
      .pre("(∀c,n. InJar(c,j) ∧ Declares(c,n) → ImplementsHandler(c) ∧ ¬∃b. BuiltIn(n,b))",
          "over the recorded classes of j", (s, facts) -> {
            for (Class<?> type : classesOf(s, facts.jar())) {
              for (String name : s.declares(type)) {
                if (!EventHandler.class.isAssignableFrom(type)
                    || s.builtInNames().contains(name)) {
                  return false;
                }
              }
            }
            return true;
          })
      .pre("(∀c,d,n. InJar(c,j) ∧ Declares(c,n) ∧ Declares(d,n) ∧ (InJar(d,j) ∨ Discovered(s,d))"
          + " → c = d)", "over the recorded classes", (s, facts) -> {
            for (Class<?> type : classesOf(s, facts.jar())) {
              for (Class<?> other : s.inJar().keySet()) {
                if (type != other && inJarOrDiscovered(s, other, facts.jar())
                    && !Collections.disjoint(s.declares(type), s.declares(other))) {
                  return false;
                }
              }
            }
            return true;
          })
      .pre("(∀c,d,x. InJar(c,j) ∧ DeclaresIName(c,x) ∧ DeclaresIName(d,x) ∧ (InJar(d,j) ∨"
          + " Discovered(s,d)) → c = d)", "over the recorded classes", (s, facts) -> {
            for (Class<?> type : classesOf(s, facts.jar())) {
              for (Class<?> other : s.inJar().keySet()) {
                if (type != other && inJarOrDiscovered(s, other, facts.jar())
                    && s.interceptorName(type) != null
                    && s.interceptorName(type).equals(s.interceptorName(other))) {
                  return false;
                }
              }
            }
            return true;
          })
      .post("∃l. ¬(∃k. CreatedFor(s,l,k))", "l is the class loader the step site passed",
          (s, t, facts) -> s
              .createdFor()
              .stream()
              .noneMatch(creation -> creation.loader() == facts.loader()))
      .post("¬Closed(s,l)", (s, t, facts) -> !s.closed().contains(facts.loader()))
      .postNotEvaluated("(∀c. InJar(c,j) → Sees(l,c))",
          "the run records no visibility, and most classes of a JAR are never loaded")
      .post("(∀l2,k. CreatedFor(s',l2,k) ↔ CreatedFor(s,l2,k) ∨ (l2 = l ∧ k = j))",
          (s, t, facts) -> {
            Set<RecordedState.Creation> expected = new LinkedHashSet<>(s.createdFor());
            expected.add(new RecordedState.Creation(facts.loader(), facts.jar()));
            return t.createdFor().equals(expected);
          })
      .post("(∀c. Discovered(s',c) ↔ Discovered(s,c) ∨ (InJar(c,j) ∧ ¬Skipped(c)))",
          "over the recorded classes", (s, t, facts) -> {
            Set<Class<?>> expected = new LinkedHashSet<>(s.discovered());
            expected.addAll(classesOf(t, facts.jar()));
            return t.discovered().equals(expected);
          })
      .keepsExcept(Fluent.CREATED_FOR, Fluent.DISCOVERED)
      .build();

  /**
   * Codes core.T2, InstantiateHandler(s,s',c,h).
   *
   * <p>Readings: {@code h} is the shared instance the loader creates once per class, the
   * context class loader decorator for a capability and the interceptor instance for an
   * interceptor; the step site passes
   * {@code classOf(h)}. {@code Bound} is recorded from the names the loader's bind loop used;
   * {@code Declares(c,n)} is read from the annotations of {@code c}.
   * </p>
   */
  static final CodedTransformation INSTANTIATE_HANDLER = CodedTransformation
      .named("core.T2", "InstantiateHandler")
      .pre("¬Aborted(s)", (s, facts) -> !s.aborted())
      .pre("¬InvalidJars", "on the recorded rigid facts; the ¬Loadable disjunct of core.V43 is"
          + " not evaluated", (s, facts) -> !invalidJars(s))
      .pre("DiscoveryComplete(s)", "over the recorded classes",
          (s, facts) -> s.discovered().containsAll(s.inJar().keySet()))
      .pre("Discovered(s,c)", (s, facts) -> s.discovered().contains(facts.type()))
      .preWitnessed("Creatable(c)", "the constructor returned")
      .preWitnessed("classOf(h) = c", "the step site passes c with the instance it created")
      .pre("¬(∃x. Instantiated(s,x) ∧ classOf(x) = c)", (s, facts) -> s
          .instantiated()
          .stream()
          .noneMatch(instance -> s.classOf(instance) == facts.type()))
      .post("(∀x. Instantiated(s',x) ↔ Instantiated(s,x) ∨ x = h)", (s, t, facts) -> {
        Set<Object> expected = Collections.newSetFromMap(new IdentityHashMap<>());
        expected.addAll(s.instantiated());
        expected.add(facts.instance());
        return t.instantiated().equals(expected);
      })
      .post("(∀n,x. Bound(s',n,x) ↔ Bound(s,n,x) ∨ (x = h ∧ Declares(c,n)))", (s, t, facts) -> {
        Set<RecordedState.Binding> expected = new LinkedHashSet<>(s.bound());
        for (String name : t.declares(facts.type())) {
          expected.add(new RecordedState.Binding(name, facts.instance()));
        }
        return t.bound().equals(expected);
      })
      .keepsExcept(Fluent.INSTANTIATED, Fluent.BOUND)
      .build();

  /**
   * Codes core.T3, ProduceErrorEnvelope(s,s',e,r).
   */
  static final CodedTransformation PRODUCE_ERROR_ENVELOPE = CodedTransformation
      .named("core.T3", "ProduceErrorEnvelope")
      .pre("(InFlight(s,e) ∨ (Miss(s,e) ∧ ¬RouterClosed(s)))",
          (s, facts) -> inFlightOrOpenMiss(s, facts.event()))
      .preWitnessed("Fails(s,e)", "the step site is the failure path of the routing")
      .preWitnessed("¬(∃x. CallbackReturns(s,e,x))", "the error callback returned null")
      .postWitnessed("ErrorEnvelope(e,r)", "r is the envelope the router built from e")
      .postWitnessed("Routes(s,e,r)", "r is the value the step site returns to the future")
      .post("(∀x. InFlight(s',x) ↔ InFlight(s,x) ∧ x ≠ e)",
          (s, t, facts) -> t.inFlight().equals(without(s.inFlight(), facts.event())))
      .keepsExcept(Fluent.IN_FLIGHT)
      .build();

  /**
   * Codes core.T4, RouteEvent.begin(s,s',e).
   */
  static final CodedTransformation ROUTE_EVENT_BEGIN = CodedTransformation
      .named("core.T4", "RouteEvent.begin")
      .pre("¬RouterClosed(s)", (s, facts) -> !s.routerClosed())
      .pre("¬Miss(s,e)", (s, facts) -> !s.miss(facts.event()))
      .pre("¬InFlight(s,e)", (s, facts) -> !s.inFlight().contains(facts.event()))
      .post("(∀x. InFlight(s',x) ↔ InFlight(s,x) ∨ x = e)", (s, t, facts) -> {
        Set<Event> expected = new LinkedHashSet<>(s.inFlight());
        expected.add(facts.event());
        return t.inFlight().equals(expected);
      })
      .keepsExcept(Fluent.IN_FLIGHT)
      .build();

  /**
   * Codes core.T5, RouteEvent.end(s,s',e,r).
   */
  static final CodedTransformation ROUTE_EVENT_END = CodedTransformation
      .named("core.T5", "RouteEvent.end")
      .pre("(InFlight(s,e) ∨ (Miss(s,e) ∧ ¬RouterClosed(s)))",
          (s, facts) -> inFlightOrOpenMiss(s, facts.event()))
      .preWitnessed("Routes(s,e,r)", "r is the value the returned future completed with")
      .preWitnessed("¬(Fails(s,e) ∧ ¬∃x. CallbackReturns(s,e,x))",
          "the handler returned, or the error callback returned a non-null event")
      .post("(∀x. InFlight(s',x) ↔ InFlight(s,x) ∧ x ≠ e)",
          (s, t, facts) -> t.inFlight().equals(without(s.inFlight(), facts.event())))
      .keepsExcept(Fluent.IN_FLIGHT)
      .build();

  /**
   * Codes core.T6, ShutdownMicrolith(s,s').
   *
   * <p>Reading: one recorded step over the pair of close calls. {@code s} is the recorded state
   * before the router's close call returned, {@code s'} the recorded state after the loader's
   * close call. A violation is a failure under this pair reading, not between adjacent states.
   * </p>
   */
  static final CodedTransformation SHUTDOWN_MICROLITH = CodedTransformation
      .named("core.T6", "ShutdownMicrolith")
      .pre("¬RouterClosed(s)", (s, facts) -> !s.routerClosed())
      .post("RouterClosed(s')", (s, t, facts) -> t.routerClosed())
      .post("LoaderClosed(s')", (s, t, facts) -> t.loaderClosed())
      .post("(∀x. InFlight(s',x) → InFlight(s,x))",
          (s, t, facts) -> s.inFlight().containsAll(t.inFlight()))
      .post("(GraceElapsed(s') ↔ GraceElapsed(s) ∨ ∃x. InFlight(s',x))",
          (s, t, facts) -> t.graceElapsed() == (s.graceElapsed() || !t.inFlight().isEmpty()))
      .post("(∀l. Closed(s',l) ↔ Closed(s,l) ∨ ∃j. CreatedFor(s,l,j))",
          "over the recorded class loaders", (s, t, facts) -> closesWhatWasCreated(s, t))
      .keepsExcept(Fluent.ROUTER_CLOSED, Fluent.LOADER_CLOSED, Fluent.IN_FLIGHT,
          Fluent.GRACE_ELAPSED, Fluent.CLOSED)
      .build();

  /**
   * Codes core.T7, AbortStartup(s,s').
   *
   * <p>Reading of the second {@code .pre} conjunct, without parsing messages. InvalidJars is
   * evaluated on the recorded rigid facts; a JAR for which the run recorded no class satisfies
   * the third disjunct of core.V43. Before the scan returned, a false InvalidJars decides
   * nothing, because the ¬Loadable disjunct is not evaluated. After the scan returned, the
   * creation-failure disjunct holds iff some discovered class has no instance.
   * </p>
   */
  static final CodedTransformation ABORT_STARTUP = CodedTransformation
      .named("core.T7", "AbortStartup")
      .pre("¬Aborted(s)", (s, facts) -> !s.aborted())
      .preDecided("(InvalidJars ∨ ∃c. Discovered(s,c) ∧ ¬Creatable(c))",
          "InvalidJars on the recorded rigid facts, the creation failure from the phase; not"
              + " decided when the scan had not returned and no recorded disjunct holds",
          (s, t, facts) -> {
            if (invalidJars(s)) {
              return CodedTransformation.Result.HELD;
            }
            if (!s.scanReturned()) {
              return CodedTransformation.Result.NOT_EVALUATED;
            }
            return someDiscoveredClassHasNoInstance(s)
                ? CodedTransformation.Result.HELD : CodedTransformation.Result.VIOLATED;
          })
      .post("Aborted(s')", (s, t, facts) -> t.aborted())
      .post("(∀l. Closed(s',l) ↔ Closed(s,l) ∨ ∃j. CreatedFor(s,l,j))",
          "over the recorded class loaders", (s, t, facts) -> closesWhatWasCreated(s, t))
      .keepsExcept(Fluent.ABORTED, Fluent.CLOSED)
      .build();

  private static final List<CodedTransformation> ALL = List.of(
      SCAN_JAR_FOR_HANDLERS, INSTANTIATE_HANDLER, PRODUCE_ERROR_ENVELOPE, ROUTE_EVENT_BEGIN,
      ROUTE_EVENT_END, SHUTDOWN_MICROLITH, ABORT_STARTUP);

  private CoreTransformations() {
  }

  /**
   * Returns the seven coded Transformations, core.T1 to core.T7.
   */
  static List<CodedTransformation> all() {
    return ALL;
  }

  /**
   * Returns core.V43, InvalidJars, on the recorded rigid facts. The ¬Loadable part of its second
   * disjunct is not evaluated: a class that cannot be loaded is never recorded.
   */
  static boolean invalidJars(RecordedState s) {
    Set<Class<?>> types = s.inJar().keySet();
    for (Class<?> type : types) {
      if (!s.declares(type).isEmpty() && !EventHandler.class.isAssignableFrom(type)) {
        return true;
      }
      if (!Collections.disjoint(s.declares(type), s.builtInNames())) {
        return true;
      }
      for (Class<?> other : types) {
        if (type != other && (!Collections.disjoint(s.declares(type), s.declares(other))
            || (s.interceptorName(type) != null
            && s.interceptorName(type).equals(s.interceptorName(other))))) {
          return true;
        }
      }
    }
    for (Path jar : s.jars()) {
      if (!s.inJar().containsValue(jar)) {
        return true;
      }
    }
    for (String listed : s.listedInterceptorNames()) {
      if (types.stream().noneMatch(type -> listed.equals(s.interceptorName(type)))) {
        return true;
      }
    }
    return false;
  }

  private static Set<Class<?>> classesOf(RecordedState s, Path jar) {
    Set<Class<?>> types = new LinkedHashSet<>();
    s.inJar().forEach((type, itsJar) -> {
      if (itsJar.equals(jar)) {
        types.add(type);
      }
    });
    return types;
  }

  private static boolean inJarOrDiscovered(RecordedState s, Class<?> type, Path jar) {
    return Objects.equals(s.inJar().get(type), jar) || s.discovered().contains(type);
  }

  private static boolean inFlightOrOpenMiss(RecordedState s, Event event) {
    return s.inFlight().contains(event) || (s.miss(event) && !s.routerClosed());
  }

  private static Set<Event> without(Set<Event> events, Event event) {
    Set<Event> remaining = new LinkedHashSet<>(events);
    remaining.remove(event);
    return remaining;
  }

  private static boolean someDiscoveredClassHasNoInstance(RecordedState s) {
    for (Class<?> type : s.discovered()) {
      if (s.instantiated().stream().noneMatch(instance -> s.classOf(instance) == type)) {
        return true;
      }
    }
    return false;
  }

  private static boolean closesWhatWasCreated(RecordedState s, RecordedState t) {
    Set<ClassLoader> loaders = Collections.newSetFromMap(new IdentityHashMap<>());
    loaders.addAll(s.closed());
    loaders.addAll(t.closed());
    s.createdFor().forEach(creation -> loaders.add(creation.loader()));
    t.createdFor().forEach(creation -> loaders.add(creation.loader()));
    for (ClassLoader loader : loaders) {
      boolean created = s
          .createdFor()
          .stream()
          .anyMatch(creation -> creation.loader() == loader);
      if (t.closed().contains(loader) != (s.closed().contains(loader) || created)) {
        return false;
      }
    }
    return true;
  }
}
