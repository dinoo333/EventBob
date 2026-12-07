package io.eventbob.acceptance.capabilities.failinginterceptor;

import io.eventbob.core.Event;
import io.eventbob.core.EventBuilder;
import io.eventbob.core.Interceptor;
import io.eventbob.core.InterceptorName;

/**
 * Interceptor that cannot be created: its constructor always throws.
 *
 * <p>Hosting its JAR proves that startup aborts when an interceptor cannot be created, even
 * though no aspect lists it.
 * </p>
 */
@InterceptorName("failing")
public class FailingInterceptor implements Interceptor {

  /**
   * Always fails.
   *
   * @throws IllegalStateException always
   */
  public FailingInterceptor() {
    throw new IllegalStateException("Simulated interceptor creation failure");
  }

  @Override
  public Event intercept(Event event, EventBuilder eventBuilder, Next next) {
    throw new IllegalStateException("An interceptor that cannot be created never acts");
  }
}
