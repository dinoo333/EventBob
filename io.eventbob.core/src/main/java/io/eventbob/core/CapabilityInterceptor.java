package io.eventbob.core;

/**
 * Cross-cutting behavior invoked around a capability invocation.
 *
 * <p>An interceptor is attached to capability names by a configured aspect registered via
 * {@link EventBob.Builder#capabilityAspect(String, java.util.List)}. It receives the same
 * arguments the intercepted {@link EventHandler} receives, plus {@code next} — the remainder
 * of the chain, ending at the handler itself. An interceptor that wants the invocation to
 * proceed must call {@code next.handle(event, eventBuilder, dispatcher)}; one that does not
 * short-circuits the invocation and everything nested inside it.
 *
 * <p>Interceptors carry no name or identity: under first-match-wins only the single selected
 * aspect's own list is ever read, so there is nothing to identify an interceptor against.
 */
public interface CapabilityInterceptor {
  /**
   * Invokes behavior around the rest of the chain.
   *
   * @param event        The event being handled.
   * @param eventBuilder The event builder to use for creating response events.
   * @param dispatcher   The dispatcher to use for sending events if necessary.
   * @param next         The remainder of the chain; ends at the intercepted handler.
   * @return The response event, ordinarily the one {@code next} produced.
   * @throws EventHandlingException If an error occurs in this behavior or further down the chain.
   */
  Event intercept(Event event, EventBuilder eventBuilder, Dispatcher dispatcher, EventHandler next)
      throws EventHandlingException;
}
