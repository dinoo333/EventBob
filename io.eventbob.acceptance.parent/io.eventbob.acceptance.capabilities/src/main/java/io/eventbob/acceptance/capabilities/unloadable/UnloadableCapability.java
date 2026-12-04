package io.eventbob.acceptance.capabilities.unloadable;

import io.eventbob.acceptance.capabilities.absent.AbsentBase;
import io.eventbob.core.Capability;
import io.eventbob.core.Dispatcher;
import io.eventbob.core.Event;
import io.eventbob.core.EventBuilder;
import io.eventbob.core.EventHandler;

/**
 * Capability whose class cannot be loaded: its superclass {@link AbsentBase} is in neither its
 * capabilities JAR nor the host.
 *
 * <p>Loading it fails with {@link NoClassDefFoundError}. Hosting its capabilities JAR proves
 * that startup aborts when a capability cannot be loaded.
 * </p>
 */
@Capability("unloadable")
public class UnloadableCapability extends AbsentBase implements EventHandler {

  @Override
  public Event handle(Event event, EventBuilder eventBuilder, Dispatcher dispatcher) {
    return eventBuilder
        .response(event)
        .build();
  }
}
