package io.eventbob.acceptance.capabilities.probeinterceptors;

import io.eventbob.core.Event;
import io.eventbob.core.EventBuilder;
import io.eventbob.core.Interceptor;
import io.eventbob.core.InterceptorName;

/**
 * Interceptor {@code fail-on-event}: fails while acting on the event, before it passes the event
 * on, with an {@link IllegalStateException} whose message is {@link #MESSAGE}.
 */
@InterceptorName("fail-on-event")
public class FailOnEventInterceptor implements Interceptor {

  /** Message of the failure it throws. */
  public static final String MESSAGE = "failed on event";

  @Override
  public Event intercept(Event event, EventBuilder eventBuilder, Next next) {
    Probes.print("fail-on-event acted on event: " + event.getPayload());
    throw new IllegalStateException(MESSAGE);
  }
}
