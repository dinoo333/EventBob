package io.eventbob.core;

import java.nio.file.Path;
import java.util.Collection;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.StringJoiner;
import java.util.function.Consumer;

/**
 * An immutable snapshot of the twelve fluents of core.V37, with the rigid facts a recorded run
 * found.
 *
 * <p>Instances and class loaders are compared by identity. Events are compared by value,
 * as {@link Event#equals} does. A rigid fact does not depend on the state; a snapshot carries the
 * rigid facts known when it was taken.
 * </p>
 */
final class RecordedState {
  private final Set<Class<?>> discovered = new LinkedHashSet<>();
  private final Set<Object> instantiated = identitySet();
  private final Set<Binding> bound = new LinkedHashSet<>();
  private final Set<Creation> createdFor = new LinkedHashSet<>();
  private final Set<ClassLoader> closed = identitySet();
  private final Set<Binding> registered = new LinkedHashSet<>();
  private final Set<Event> inFlight = new LinkedHashSet<>();
  private boolean graceElapsed;
  private boolean routerClosed;
  private boolean loaderClosed;
  private boolean aborted;
  private boolean shutdownInterrupted;

  private final Set<Path> jars = new LinkedHashSet<>();
  private final Map<Class<?>, Path> inJar = new LinkedHashMap<>();
  private final Map<Class<?>, Set<String>> declares = new LinkedHashMap<>();
  private final Map<Class<?>, String> interceptorNames = new LinkedHashMap<>();
  private final Map<Object, Class<?>> classOf = new IdentityHashMap<>();
  private final Set<String> builtInNames = new LinkedHashSet<>();
  private final Set<String> listedInterceptorNames = new LinkedHashSet<>();
  private boolean scanReturned;

  private RecordedState() {
  }

  /**
   * Returns the state in which no fluent holds and no rigid fact is known.
   */
  static RecordedState empty() {
    return new RecordedState();
  }

  private static <T> Set<T> identitySet() {
    return Collections.newSetFromMap(new IdentityHashMap<>());
  }

  private RecordedState copy() {
    RecordedState copy = new RecordedState();
    copy.discovered.addAll(discovered);
    copy.instantiated.addAll(instantiated);
    copy.bound.addAll(bound);
    copy.createdFor.addAll(createdFor);
    copy.closed.addAll(closed);
    copy.registered.addAll(registered);
    copy.inFlight.addAll(inFlight);
    copy.graceElapsed = graceElapsed;
    copy.routerClosed = routerClosed;
    copy.loaderClosed = loaderClosed;
    copy.aborted = aborted;
    copy.shutdownInterrupted = shutdownInterrupted;
    copy.copyRigidFactsOf(this);
    return copy;
  }

  private void copyRigidFactsOf(RecordedState other) {
    jars.clear();
    jars.addAll(other.jars);
    inJar.clear();
    inJar.putAll(other.inJar);
    declares.clear();
    declares.putAll(other.declares);
    interceptorNames.clear();
    interceptorNames.putAll(other.interceptorNames);
    classOf.clear();
    classOf.putAll(other.classOf);
    builtInNames.clear();
    builtInNames.addAll(other.builtInNames);
    listedInterceptorNames.clear();
    listedInterceptorNames.addAll(other.listedInterceptorNames);
    scanReturned = other.scanReturned;
  }

  private RecordedState changed(Consumer<RecordedState> change) {
    RecordedState copy = copy();
    change.accept(copy);
    return copy;
  }

  // Fluents.

  Set<Class<?>> discovered() {
    return Collections.unmodifiableSet(discovered);
  }

  Set<Object> instantiated() {
    return Collections.unmodifiableSet(instantiated);
  }

  Set<Binding> bound() {
    return Collections.unmodifiableSet(bound);
  }

  Set<Creation> createdFor() {
    return Collections.unmodifiableSet(createdFor);
  }

  Set<ClassLoader> closed() {
    return Collections.unmodifiableSet(closed);
  }

  Set<Binding> registered() {
    return Collections.unmodifiableSet(registered);
  }

  Set<Event> inFlight() {
    return Collections.unmodifiableSet(inFlight);
  }

  boolean graceElapsed() {
    return graceElapsed;
  }

  boolean routerClosed() {
    return routerClosed;
  }

  boolean loaderClosed() {
    return loaderClosed;
  }

  boolean aborted() {
    return aborted;
  }

  boolean shutdownInterrupted() {
    return shutdownInterrupted;
  }

  /**
   * Returns the extension of a fluent in this state: a set for a fluent with arguments, a
   * {@link Boolean} for a fluent of the state alone. Two states keep a fluent iff its extensions
   * are equal (core.V37).
   */
  Object extension(Fluent fluent) {
    return switch (fluent) {
      case DISCOVERED -> discovered();
      case INSTANTIATED -> instantiated();
      case BOUND -> bound();
      case CREATED_FOR -> createdFor();
      case CLOSED -> closed();
      case REGISTERED -> registered();
      case IN_FLIGHT -> inFlight();
      case GRACE_ELAPSED -> graceElapsed;
      case ROUTER_CLOSED -> routerClosed;
      case LOADER_CLOSED -> loaderClosed;
      case ABORTED -> aborted;
      case SHUTDOWN_INTERRUPTED -> shutdownInterrupted;
    };
  }

  /**
   * Returns whether this state and another keep a fluent (core.V37, Keeps_P).
   */
  boolean keeps(Fluent fluent, RecordedState other) {
    return Objects.equals(extension(fluent), other.extension(fluent));
  }

  /**
   * Returns whether this state and another keep every fluent except {@code Registered}, which
   * the router build, a host step, writes.
   */
  boolean keepsCoreFluents(RecordedState other) {
    for (Fluent fluent : Fluent.values()) {
      if (fluent != Fluent.REGISTERED && !keeps(fluent, other)) {
        return false;
      }
    }
    return true;
  }

  /**
   * Returns core.V35, Miss(s,e): no handler is registered under the target of the event.
   */
  boolean miss(Event event) {
    for (Binding binding : registered) {
      if (binding.name().equals(event.getTarget())) {
        return false;
      }
    }
    return true;
  }

  // Rigid facts.

  Set<Path> jars() {
    return Collections.unmodifiableSet(jars);
  }

  /**
   * Returns the classes the run recorded, each with its JAR (InJar). A recorded class is never
   * skipped: it carries a capability declaration or an interceptor name.
   */
  Map<Class<?>, Path> inJar() {
    return Collections.unmodifiableMap(inJar);
  }

  /**
   * Returns the capability names a recorded class declares (Declares), read from annotations.
   */
  Set<String> declares(Class<?> type) {
    return declares.getOrDefault(type, Set.of());
  }

  /**
   * Returns the interceptor name a recorded class declares (DeclaresIName), or null.
   */
  String interceptorName(Class<?> type) {
    return interceptorNames.get(type);
  }

  /**
   * Returns classOf(h) for a recorded instance, or null.
   */
  Class<?> classOf(Object instance) {
    return classOf.get(instance);
  }

  Set<String> builtInNames() {
    return Collections.unmodifiableSet(builtInNames);
  }

  Set<String> listedInterceptorNames() {
    return Collections.unmodifiableSet(listedInterceptorNames);
  }

  /**
   * Returns whether the scan of every JAR had returned: the loader is past every check made
   * before anything is created.
   */
  boolean scanReturned() {
    return scanReturned;
  }

  // Changed copies.

  RecordedState withDiscovered(Class<?> type) {
    return changed(state -> state.discovered.add(type));
  }

  RecordedState withInstantiated(Object instance, Class<?> type) {
    return changed(state -> {
      state.instantiated.add(instance);
      state.classOf.put(instance, type);
    });
  }

  RecordedState withBound(String name, Object instance) {
    return changed(state -> state.bound.add(new Binding(name, instance)));
  }

  RecordedState withCreatedFor(ClassLoader loader, Path jar) {
    return changed(state -> state.createdFor.add(new Creation(loader, jar)));
  }

  RecordedState withClosed(ClassLoader loader) {
    return changed(state -> state.closed.add(loader));
  }

  RecordedState withRegistered(Map<String, ?> handlers) {
    return changed(state -> {
      state.registered.clear();
      handlers.forEach((name, handler) -> state.registered.add(new Binding(name, handler)));
    });
  }

  RecordedState withInFlight(Event event) {
    return changed(state -> state.inFlight.add(event));
  }

  RecordedState withoutInFlight(Event event) {
    return changed(state -> state.inFlight.remove(event));
  }

  RecordedState withGraceElapsed(boolean value) {
    return changed(state -> state.graceElapsed = value);
  }

  RecordedState withRouterClosed(boolean value) {
    return changed(state -> state.routerClosed = value);
  }

  RecordedState withLoaderClosed(boolean value) {
    return changed(state -> state.loaderClosed = value);
  }

  RecordedState withAborted(boolean value) {
    return changed(state -> state.aborted = value);
  }

  RecordedState withShutdownInterrupted(boolean value) {
    return changed(state -> state.shutdownInterrupted = value);
  }

  RecordedState withJars(Collection<Path> paths) {
    return changed(state -> state.jars.addAll(paths));
  }

  RecordedState withBuiltInNames(Collection<String> names) {
    return changed(state -> state.builtInNames.addAll(names));
  }

  RecordedState withListedInterceptorNames(Collection<String> names) {
    return changed(state -> state.listedInterceptorNames.addAll(names));
  }

  /**
   * Returns a copy that knows a class, its JAR, the capability names it declares and its
   * interceptor name, which may be null.
   */
  RecordedState withClass(Class<?> type, Path jar, Set<String> declared, String interceptorName) {
    return changed(state -> {
      state.inJar.put(type, jar);
      state.declares.put(type, Set.copyOf(declared));
      if (interceptorName != null) {
        state.interceptorNames.put(type, interceptorName);
      }
    });
  }

  RecordedState withScanReturned(boolean value) {
    return changed(state -> state.scanReturned = value);
  }

  /**
   * Returns a copy of this state's fluents with the rigid facts of another state.
   */
  RecordedState withRigidFactsOf(RecordedState other) {
    return changed(state -> state.copyRigidFactsOf(other));
  }

  /**
   * Returns a copy of this state's fluents with the {@code Registered} extension of another
   * state.
   */
  RecordedState withRegisteredOf(RecordedState other) {
    return changed(state -> {
      state.registered.clear();
      state.registered.addAll(other.registered);
    });
  }

  /**
   * Describes each fluent whose extension differs between this state and a later one.
   */
  String diff(RecordedState later) {
    StringJoiner joiner = new StringJoiner("; ");
    for (Fluent fluent : Fluent.values()) {
      if (!keeps(fluent, later)) {
        joiner.add(fluent.theoryName() + ": " + describe(extension(fluent)) + " -> "
            + describe(later.extension(fluent)));
      }
    }
    return joiner.toString();
  }

  /**
   * Describes a value without calling a method of a class from a JAR.
   */
  static String describe(Object value) {
    if (value instanceof Collection<?> elements) {
      StringJoiner joiner = new StringJoiner(", ", "{", "}");
      for (Object element : elements) {
        joiner.add(describe(element));
      }
      return joiner.toString();
    }
    if (value instanceof Binding binding) {
      return binding.name() + "=" + describe(binding.instance());
    }
    if (value instanceof Creation creation) {
      return describe(creation.loader()) + " for " + creation.jar().getFileName();
    }
    if (value instanceof Class<?> type) {
      return type.getName() + "@" + Integer.toHexString(System.identityHashCode(type));
    }
    if (value == null || value instanceof Boolean || value instanceof String
        || value instanceof Path) {
      return String.valueOf(value);
    }
    if (value instanceof Event event) {
      return "Event[" + event.getSource() + "->" + event.getTarget() + "]";
    }
    return value.getClass().getName() + "@" + Integer.toHexString(System.identityHashCode(value));
  }

  /**
   * A capability name with the instance held under it, in the loader's registry (Bound) or the
   * router's map (Registered). The instance is compared by identity.
   */
  record Binding(String name, Object instance) {
    @Override
    public boolean equals(Object other) {
      return other instanceof Binding binding
          && name.equals(binding.name)
          && instance == binding.instance;
    }

    @Override
    public int hashCode() {
      return 31 * name.hashCode() + System.identityHashCode(instance);
    }
  }

  /**
   * A class loader with the JAR it was created for (CreatedFor). The class loader is compared by
   * identity.
   */
  record Creation(ClassLoader loader, Path jar) {
    @Override
    public boolean equals(Object other) {
      return other instanceof Creation creation
          && loader == creation.loader
          && jar.equals(creation.jar);
    }

    @Override
    public int hashCode() {
      return 31 * System.identityHashCode(loader) + jar.hashCode();
    }
  }
}
