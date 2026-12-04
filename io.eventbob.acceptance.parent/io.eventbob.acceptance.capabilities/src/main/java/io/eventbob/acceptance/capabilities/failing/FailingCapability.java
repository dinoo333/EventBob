package io.eventbob.acceptance.capabilities.failing;

import io.eventbob.core.Capability;
import io.eventbob.core.Dispatcher;
import io.eventbob.core.Event;
import io.eventbob.core.EventBuilder;
import io.eventbob.core.EventHandler;

/**
 * Capability that cannot be created: its constructor always throws.
 *
 * <p>Hosting its capabilities JAR proves that startup aborts when a capability cannot be
 * created.
 * </p>
 */
@Capability("failing")
public class FailingCapability implements EventHandler {

  /**
   * Always fails.
   *
   * @throws IllegalStateException always
   */
  public FailingCapability() {
    throw new IllegalStateException("Simulated capability creation failure");
  }

  @Override
  public Event handle(Event event, EventBuilder eventBuilder, Dispatcher dispatcher) {
    throw new IllegalStateException("A capability that cannot be created never handles events");
  }
}
