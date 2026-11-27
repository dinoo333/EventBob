package io.eventbob.dropwizard.handlers;

import io.eventbob.core.CapabilityInterceptor;
import io.eventbob.core.Dispatcher;
import io.eventbob.core.Event;
import io.eventbob.core.EventBuilder;
import io.eventbob.core.EventHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Built-in interceptor that logs the capability invocations it is attached to.
 *
 * <p>Logs once on entry, naming the capability the event targets, and once on the way out,
 * reporting whether the invocation completed or failed. It is the one interceptor this
 * library ships, so an aspects configuration file can name a real interceptor and the whole
 * configuration-to-invocation path is exercised end to end without the application supplying
 * anything of its own.
 *
 * <p>It is purely observational. The event it receives is passed to the rest of the chain
 * unchanged, the event the chain returns is handed back unchanged, and a failure is rethrown
 * exactly as it was raised — so attaching it to a capability cannot alter what that
 * capability does.
 */
public class CapabilityLoggingInterceptor implements CapabilityInterceptor {
  private static final Logger logger =
      LoggerFactory.getLogger(CapabilityLoggingInterceptor.class);

  @Override
  public Event intercept(Event event, EventBuilder eventBuilder, Dispatcher dispatcher,
                         EventHandler next) {
    String capability = event.getTarget();
    logger.info("Invoking capability '{}'", capability);
    try {
      Event response = next.handle(event, eventBuilder, dispatcher);
      logger.info("Capability '{}' completed", capability);
      return response;
    } catch (RuntimeException e) {
      logger.warn("Capability '{}' failed", capability, e);
      throw e;
    }
  }
}
