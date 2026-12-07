package io.eventbob.acceptance.capabilities.probeinterceptors;

import io.eventbob.core.Event;
import io.eventbob.core.EventBuilder;
import io.eventbob.core.Interceptor;
import io.eventbob.core.InterceptorName;

/**
 * Interceptor {@code end}: ends the invocation without passing the event on, with the result
 * payload {@link #PAYLOAD}.
 */
@InterceptorName("end")
public class EndInterceptor implements Interceptor {

  /** Payload of the result it returns. */
  public static final String PAYLOAD = "ended";

  @Override
  public Event intercept(Event event, EventBuilder eventBuilder, Next next) {
    Probes.print("end acted on event: " + event.getPayload());
    return eventBuilder
        .response(event)
        .payload(PAYLOAD)
        .build();
  }
}
