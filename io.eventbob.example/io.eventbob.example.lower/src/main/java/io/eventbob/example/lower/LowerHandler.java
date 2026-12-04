package io.eventbob.example.lower;

import io.eventbob.core.Capability;
import io.eventbob.core.Dispatcher;
import io.eventbob.core.Event;
import io.eventbob.core.EventBuilder;
import io.eventbob.core.EventHandler;

/**
 * Handler that provides lowercase transformation capability.
 *
 * <p>The handler delegates to a {@link LowerService} it creates itself. EventBob creates the
 * handler with its no-arg constructor.
 * </p>
 */
@Capability("lower")
public class LowerHandler implements EventHandler {
  private final LowerService lowerService = new LowerService();

  /**
   * Handles an incoming event by converting its payload to lowercase.
   *
   * @param event      The incoming event to handle.
   * @param eventBuilder The event builder to use for creating response events.
   * @param dispatcher The dispatcher to use for sending events if necessary.
   * @return The lowercased event.
   */
  @Override
  public Event handle(Event event, EventBuilder eventBuilder, Dispatcher dispatcher) {
    return lowerService.processLowercase(event, eventBuilder, dispatcher);
  }
}
