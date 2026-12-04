package io.eventbob.acceptance.capabilities.slow;

import io.eventbob.core.Capability;
import io.eventbob.core.Dispatcher;
import io.eventbob.core.Event;
import io.eventbob.core.EventBuilder;
import io.eventbob.core.EventHandler;
import io.eventbob.core.EventHandlingException;

/**
 * Capability that responds after a fixed delay.
 *
 * <p>It prints {@link #STARTED_MARKER} to standard output when it starts handling an event, then
 * responds with {@link #PAYLOAD} after {@link #DELAY_MILLIS}. Stopping the microlith while it
 * runs proves that in-flight work completes within the shutdown grace period.
 * </p>
 */
@Capability("slow")
public class SlowCapability implements EventHandler {

  /** Printed to standard output when handling starts. */
  public static final String STARTED_MARKER = "slow capability started";

  /** Response payload. */
  public static final String PAYLOAD = "slow capability finished";

  /** Delay before the response. */
  public static final long DELAY_MILLIS = 5000L;

  @Override
  public Event handle(Event event, EventBuilder eventBuilder, Dispatcher dispatcher)
      throws EventHandlingException {
    System.out.println(STARTED_MARKER);
    System.out.flush();
    try {
      Thread.sleep(DELAY_MILLIS);
    } catch (InterruptedException e) {
      Thread
          .currentThread()
          .interrupt();
      throw new EventHandlingException("Interrupted before the slow capability finished", e);
    }
    return eventBuilder
        .response(event)
        .payload(PAYLOAD)
        .build();
  }
}
