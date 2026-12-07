package io.eventbob.core;

/**
 * Acts on the invocations of the capabilities it is applied to.
 *
 * <p>An interceptor is not a handler and is never a routing target. It receives the invocation's
 * event, may end the invocation by returning without calling {@code next}, and otherwise calls
 * {@link Next#proceed()} to pass the same event on. It then acts on the one result that reaches
 * it: the next step's event, or the failure the next step threw. It reports a failure by
 * throwing. It replaces the result by returning another event or by throwing.
 * </p>
 *
 * <p>One instance serves concurrent invocations on several threads, so an implementation must be
 * thread-safe. {@code next} may be called at most once, and only while {@code intercept} runs;
 * handing it to another thread and returning without waiting for that thread is unsupported.
 * </p>
 */
public interface Interceptor {
  /**
   * Acts on one invocation.
   *
   * @param event        the invocation's event
   * @param eventBuilder the event builder, for building a result that ends the invocation
   * @param next         the next step: the next interceptor, or the capability itself
   * @return the result of the invocation as this interceptor returns it
   */
  Event intercept(Event event, EventBuilder eventBuilder, Next next);

  /**
   * The next step of one invocation, given to one interceptor.
   *
   * <p>EventBob implements this interface. It may gain methods later, only as {@code default}
   * methods.
   * </p>
   */
  interface Next {
    /**
     * Passes the invocation's event to the next step and returns that step's result.
     *
     * <p>Any failure of the next step is thrown unchanged, as the same instance.
     * </p>
     *
     * @return the next step's result
     * @throws IllegalStateException if called a second time, or after {@code intercept} returned
     *         or threw; this is a failure of the calling interceptor
     */
    Event proceed();
  }
}
