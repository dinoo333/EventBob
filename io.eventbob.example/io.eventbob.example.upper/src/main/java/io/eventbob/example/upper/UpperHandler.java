package io.eventbob.example.upper;

import io.eventbob.core.Capability;
import io.eventbob.core.Dispatcher;
import io.eventbob.core.Event;
import io.eventbob.core.EventBuilder;
import io.eventbob.core.EventHandler;
import io.eventbob.core.EventHandlingException;

/**
 * Handler that provides uppercase transformation capability.
 *
 * <p>The handler delegates to an {@link UpperService} it creates itself. EventBob creates the
 * handler with its no-arg constructor.
 * </p>
 */
@Capability("upper")
public class UpperHandler implements EventHandler {
  private final UpperService upperService = new UpperService();

  @Override
  public Event handle(Event event, EventBuilder eventBuilder, Dispatcher dispatcher)
      throws EventHandlingException {
    String input = (String) event.getPayload();
    String uppercased = upperService.processUppercase(input, dispatcher);
    return eventBuilder.response(event).payload(uppercased).build();
  }
}
