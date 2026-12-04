package io.eventbob.core;

import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiFunction;

/**
 * Dispatcher passed to a capability from a capabilities JAR.
 *
 * <p>While an event is submitted, the thread context class loader is the one the capability's
 * caller had. A handler reached through this dispatcher (a remote adapter, the healthcheck, or
 * another capability) therefore does not inherit the calling capability's JAR class loader.
 * The timeout overload of {@link Dispatcher#send} delegates to
 * {@link #send(Event, BiFunction)} and is covered as well.
 * </p>
 */
final class ContextClassLoaderDispatcher implements Dispatcher {
  private final Dispatcher delegate;
  private final ClassLoader callerClassLoader;

  /**
   * Wraps the dispatcher given to a capability.
   *
   * @param delegate          the dispatcher given to the capability
   * @param callerClassLoader the context class loader of the capability's caller
   */
  ContextClassLoaderDispatcher(Dispatcher delegate, ClassLoader callerClassLoader) {
    this.delegate = Objects.requireNonNull(delegate, "delegate");
    this.callerClassLoader = callerClassLoader;
  }

  @Override
  public CompletableFuture<Event> send(Event event, BiFunction<Throwable, Event, Event> onError) {
    Thread thread = Thread.currentThread();
    ClassLoader capabilityClassLoader = thread.getContextClassLoader();
    thread.setContextClassLoader(callerClassLoader);
    try {
      return delegate.send(event, onError);
    } finally {
      thread.setContextClassLoader(capabilityClassLoader);
    }
  }
}
