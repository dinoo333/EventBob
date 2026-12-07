package io.eventbob.acceptance.capabilities.probeinterceptors;

import io.eventbob.core.Event;
import io.eventbob.core.EventBuilder;
import io.eventbob.core.Interceptor;
import io.eventbob.core.InterceptorName;

/**
 * Interceptor {@code fail-on-result}: passes the event on, then fails while acting on the result,
 * with an {@link IllegalStateException} whose message is {@link #MESSAGE}.
 */
@InterceptorName("fail-on-result")
public class FailOnResultInterceptor implements Interceptor {

  /** Message of the failure it throws. */
  public static final String MESSAGE = "failed on result";

  @Override
  public Event intercept(Event event, EventBuilder eventBuilder, Next next) {
    next.proceed();
    Probes.print("fail-on-result acted on result: " + event.getPayload());
    throw new IllegalStateException(MESSAGE);
  }
}
