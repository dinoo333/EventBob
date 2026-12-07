package io.eventbob.acceptance.capabilities.unloadableinterceptor;

import io.eventbob.acceptance.capabilities.absent.AbsentBase;
import io.eventbob.core.Event;
import io.eventbob.core.EventBuilder;
import io.eventbob.core.Interceptor;
import io.eventbob.core.InterceptorName;

/**
 * Interceptor whose class cannot be loaded: its superclass {@link AbsentBase} is in neither its
 * JAR nor the host.
 *
 * <p>Loading it fails with {@link NoClassDefFoundError}. Hosting its JAR proves that startup
 * aborts when an interceptor cannot be loaded.
 * </p>
 */
@InterceptorName("unloadable")
public class UnloadableInterceptor extends AbsentBase implements Interceptor {

  @Override
  public Event intercept(Event event, EventBuilder eventBuilder, Next next) {
    return next.proceed();
  }
}
