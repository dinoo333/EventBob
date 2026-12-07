package io.eventbob.acceptance.capabilities.probe;

import io.eventbob.core.Capability;
import io.eventbob.core.Dispatcher;
import io.eventbob.core.Event;
import io.eventbob.core.EventBuilder;
import io.eventbob.core.EventHandler;

/**
 * Capabilities that interceptors act on in the acceptance tests: {@code reply}, {@code raise}
 * and {@code relay}.
 *
 * <p>Each prints {@code "probe <capability> acted on event: <payload>"} to standard output when it
 * acts, so a test can tell from the logs whether it acted.
 * </p>
 *
 * <ul>
 *   <li>{@code reply} responds with {@code "reply:" + payload}.</li>
 *   <li>{@code raise} fails with an {@link IllegalStateException} whose message is
 *       {@link #RAISED}.</li>
 *   <li>{@code relay} dispatches synchronously, to the capability its payload names, an event
 *       with the payload {@code "relayed"}, and responds with the payload of the result. Its error
 *       callback turns a failure into an event with the payload
 *       {@code "relay error callback: " + message}, where message is that of the failure's
 *       cause.</li>
 * </ul>
 */
@Capability("reply")
@Capability("raise")
@Capability("relay")
public class ProbeCapability implements EventHandler {

  /** Message of the failure {@code raise} throws. */
  public static final String RAISED = "raised";

  /** Timeout of the dispatch {@code relay} makes. */
  private static final long DISPATCH_TIMEOUT_MILLIS = 10_000L;

  @Override
  public Event handle(Event event, EventBuilder eventBuilder, Dispatcher dispatcher) {
    System.out.println("probe " + event.getTarget() + " acted on event: " + event.getPayload());
    System.out.flush();
    return switch (event.getTarget()) {
      case "raise" -> throw new IllegalStateException(RAISED);
      case "relay" -> relay(event, eventBuilder, dispatcher);
      default -> eventBuilder
          .response(event)
          .payload("reply:" + event.getPayload())
          .build();
    };
  }

  private static Event relay(Event event, EventBuilder eventBuilder, Dispatcher dispatcher) {
    Event request = eventBuilder
        .request(event, String.valueOf(event.getPayload()))
        .payload("relayed")
        .build();
    Event result = dispatcher.send(request, (error, original) -> eventBuilder
        .response(original)
        .payload("relay error callback: " + causeOf(error).getMessage())
        .build(), DISPATCH_TIMEOUT_MILLIS);
    return eventBuilder
        .response(event)
        .payload(result.getPayload())
        .build();
  }

  private static Throwable causeOf(Throwable error) {
    return error.getCause() != null ? error.getCause() : error;
  }
}
