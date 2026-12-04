package io.eventbob.acceptance.capabilities.empty;

import io.eventbob.core.Dispatcher;
import io.eventbob.core.Event;
import io.eventbob.core.EventBuilder;
import io.eventbob.core.EventHandler;

/**
 * Handler without a capability declaration: the only class of the "empty" capabilities JAR.
 *
 * <p>Hosting that JAR proves that startup aborts when a capabilities JAR contributes no
 * capability.
 * </p>
 */
public class UndeclaredHandler implements EventHandler {

  @Override
  public Event handle(Event event, EventBuilder eventBuilder, Dispatcher dispatcher) {
    throw new IllegalStateException("A handler without a capability declaration is never hosted");
  }
}
