package io.eventbob.acceptance.capabilities.interceptors;

import io.eventbob.core.Event;
import io.eventbob.core.EventBuilder;
import io.eventbob.core.Interceptor;
import io.eventbob.core.InterceptorName;

/**
 * Interceptor that passes the event on and returns the next step's result unchanged.
 *
 * <p>One of the two interceptors of the "interceptors" JAR, which contributes no capability.
 * Hosting that JAR proves that a JAR may contribute only interceptors and that the microlith
 * warns about every interceptor that no aspect lists.
 * </p>
 */
@InterceptorName("pass-one")
public class PassOneInterceptor implements Interceptor {

  @Override
  public Event intercept(Event event, EventBuilder eventBuilder, Next next) {
    return next.proceed();
  }
}
