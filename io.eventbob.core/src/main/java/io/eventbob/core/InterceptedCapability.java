package io.eventbob.core;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * A capability with the interceptors applied to it, in listed order.
 *
 * <p>The interceptors act in listed order on the event and in reverse order on the result. Each
 * interceptor runs with its own class loader as the thread context class loader. The next step,
 * an interceptor or the capability, starts with the context class loader the invocation started
 * with, so the capability and anything it dispatches never inherit an interceptor's class loader.
 * </p>
 *
 * <p>Nothing here catches: any {@link Throwable} passes unchanged, as the same instance, to the
 * next outer interceptor and finally to the caller of {@link #handle}.
 * </p>
 */
final class InterceptedCapability implements EventHandler {
  private final EventHandler capability;
  private final List<AppliedInterceptor> interceptors;

  /**
   * Applies interceptors to a capability.
   *
   * @param capability   the capability
   * @param interceptors the applied interceptors, in listed order
   */
  InterceptedCapability(EventHandler capability, List<AppliedInterceptor> interceptors) {
    this.capability = Objects.requireNonNull(capability, "capability");
    this.interceptors = List.copyOf(Objects.requireNonNull(interceptors, "interceptors"));
  }

  @Override
  public Event handle(Event event, EventBuilder eventBuilder, Dispatcher dispatcher)
      throws EventHandlingException {
    Invocation invocation = new Invocation(event, eventBuilder, dispatcher,
        Thread.currentThread().getContextClassLoader());
    return invoke(0, invocation);
  }

  private Event invoke(int index, Invocation invocation) {
    if (index == interceptors.size()) {
      return capability.handle(invocation.event(), invocation.eventBuilder(),
          invocation.dispatcher());
    }
    AppliedInterceptor applied = interceptors.get(index);
    Step next = new Step(index + 1, applied.name(), invocation);
    Thread thread = Thread.currentThread();
    ClassLoader previous = thread.getContextClassLoader();
    thread.setContextClassLoader(applied.classLoader());
    try {
      return applied.interceptor().intercept(invocation.event(), invocation.eventBuilder(), next);
    } finally {
      next.expire();
      thread.setContextClassLoader(previous);
    }
  }

  /**
   * An interceptor applied to a capability.
   *
   * @param name        the interceptor name, used in failure messages
   * @param interceptor the interceptor
   * @param classLoader the context class loader the interceptor runs with
   */
  record AppliedInterceptor(String name, Interceptor interceptor, ClassLoader classLoader) {
    AppliedInterceptor {
      Objects.requireNonNull(name, "name");
      Objects.requireNonNull(interceptor, "interceptor");
      Objects.requireNonNull(classLoader, "classLoader");
    }
  }

  private record Invocation(Event event, EventBuilder eventBuilder, Dispatcher dispatcher,
                            ClassLoader classLoader) {
  }

  /**
   * The next step given to one interceptor for one invocation; usable once, while that
   * interceptor runs.
   */
  private final class Step implements Interceptor.Next {
    private final int index;
    private final String interceptorName;
    private final Invocation invocation;
    private final AtomicBoolean used = new AtomicBoolean();

    private Step(int index, String interceptorName, Invocation invocation) {
      this.index = index;
      this.interceptorName = interceptorName;
      this.invocation = invocation;
    }

    @Override
    public Event proceed() {
      if (used.getAndSet(true)) {
        throw new IllegalStateException("Interceptor " + interceptorName
            + " called next twice or after its intercept method completed");
      }
      Thread thread = Thread.currentThread();
      ClassLoader previous = thread.getContextClassLoader();
      thread.setContextClassLoader(invocation.classLoader());
      try {
        return invoke(index, invocation);
      } finally {
        thread.setContextClassLoader(previous);
      }
    }

    private void expire() {
      used.set(true);
    }
  }
}
