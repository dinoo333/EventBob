package io.eventbob.acceptance.capabilities.probeinterceptors;

import io.eventbob.core.Event;
import io.eventbob.core.EventBuilder;
import io.eventbob.core.Interceptor;
import io.eventbob.core.InterceptorName;

/**
 * Interceptor {@code recover}: passes the event on and replaces a failing result with a success
 * whose payload is {@code "recovered:" + message}; a successful result passes through unchanged.
 */
@InterceptorName("recover")
public class RecoverInterceptor implements Interceptor {

  @Override
  public Event intercept(Event event, EventBuilder eventBuilder, Next next) {
    Probes.print("recover acted on event: " + event.getPayload());
    try {
      return next.proceed();
    } catch (RuntimeException failure) {
      return eventBuilder
          .response(event)
          .payload("recovered:" + failure.getMessage())
          .build();
    }
  }
}
