package io.eventbob.core;

import java.util.Objects;

/**
 * Runs a capability loaded from a capabilities JAR with that JAR's class loader as the thread
 * context class loader.
 *
 * <p>Dynamic lookups made by the capability (for example {@code ServiceLoader}) thus follow the
 * same JAR-first rule as its direct class references. The caller's context class loader is
 * restored after {@code handle()} and while the capability dispatches, so a handler reached
 * through the dispatcher does not inherit this JAR's class loader.
 * </p>
 */
final class ContextClassLoaderEventHandler implements EventHandler {
  private final EventHandler delegate;
  private final ClassLoader jarClassLoader;

  /**
   * Wraps a capability created from a capabilities JAR.
   *
   * @param delegate       the capability instance
   * @param jarClassLoader the class loader of the capabilities JAR that defines the capability
   */
  ContextClassLoaderEventHandler(EventHandler delegate, ClassLoader jarClassLoader) {
    this.delegate = Objects.requireNonNull(delegate, "delegate");
    this.jarClassLoader = Objects.requireNonNull(jarClassLoader, "jarClassLoader");
  }

  @Override
  public Event handle(Event event, EventBuilder eventBuilder, Dispatcher dispatcher)
      throws EventHandlingException {
    Thread thread = Thread.currentThread();
    ClassLoader callerClassLoader = thread.getContextClassLoader();
    thread.setContextClassLoader(jarClassLoader);
    try {
      Dispatcher callerContextDispatcher = dispatcher == null
          ? null
          : new ContextClassLoaderDispatcher(dispatcher, callerClassLoader);
      return delegate.handle(event, eventBuilder, callerContextDispatcher);
    } finally {
      thread.setContextClassLoader(callerClassLoader);
    }
  }
}
