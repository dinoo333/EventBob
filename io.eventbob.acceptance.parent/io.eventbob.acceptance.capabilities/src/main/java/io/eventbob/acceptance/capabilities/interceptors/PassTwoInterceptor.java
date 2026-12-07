package io.eventbob.acceptance.capabilities.interceptors;

import io.eventbob.core.Event;
import io.eventbob.core.EventBuilder;
import io.eventbob.core.Interceptor;
import io.eventbob.core.InterceptorName;

/**
 * Interceptor that passes the event on and returns the next step's result unchanged.
 *
 * <p>The second interceptor of the "interceptors" JAR (see {@link PassOneInterceptor}).
 * </p>
 */
@InterceptorName("pass-two")
public class PassTwoInterceptor implements Interceptor {

  @Override
  public Event intercept(Event event, EventBuilder eventBuilder, Next next) {
    return next.proceed();
  }
}
