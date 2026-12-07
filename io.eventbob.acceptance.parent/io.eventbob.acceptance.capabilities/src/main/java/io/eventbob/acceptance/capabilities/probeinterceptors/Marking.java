package io.eventbob.acceptance.capabilities.probeinterceptors;

import io.eventbob.core.Event;
import io.eventbob.core.EventBuilder;
import io.eventbob.core.Interceptor;

/**
 * Base of the marking interceptors: passes the event on and wraps the payload of the result it
 * receives as {@code letter + "[" + payload + "]"}.
 *
 * <p>It prints {@code "<name> acted on event: <payload>"} before it passes the event on and
 * {@code "<name> finished: <payload>"} when it returns or fails, so a test can read the order in
 * which interceptors act from the logs. A failure of the next step passes through unchanged. Not
 * annotated, so it is no interceptor itself.
 * </p>
 */
public abstract class Marking implements Interceptor {
  private final String name;
  private final String letter;

  /**
   * Creates a marking interceptor.
   *
   * @param name   the interceptor name, for the printed lines
   * @param letter the letter that wraps the result's payload
   */
  protected Marking(String name, String letter) {
    this.name = name;
    this.letter = letter;
  }

  @Override
  public Event intercept(Event event, EventBuilder eventBuilder, Next next) {
    Probes.print(name + " acted on event: " + event.getPayload());
    try {
      Event result = next.proceed();
      return eventBuilder
          .response(event)
          .payload(letter + "[" + result.getPayload() + "]")
          .build();
    } finally {
      Probes.print(name + " finished: " + event.getPayload());
    }
  }
}
