package io.eventbob.spring;

import io.eventbob.core.Event;
import io.eventbob.core.EventBob;
import io.eventbob.spring.adapter.EventDto;
import java.util.concurrent.CompletableFuture;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for event processing.
 *
 * <p>Exposes a single POST /events endpoint that accepts an Event as JSON,
 * processes it through EventBob, and returns the result Event as JSON.
 * It consumes and produces JSON only, as the Dropwizard host does, so another
 * registered message converter (YAML, for example) is never used for this endpoint.
 * Spring MVC handles the async suspension of the CompletableFuture return type,
 * making the endpoint non-blocking.
 *
 * <p>Uses EventDto as the request/response DTO to keep Jackson deserialization
 * concerns out of the domain Event class.
 */
@RestController
public class EventController {

  private final EventBob eventBob;

  /**
   * Constructor.
   *
   * @param eventBob The EventBob instance to use for event processing.
   */
  public EventController(EventBob eventBob) {
    this.eventBob = eventBob;
  }

  /**
   * Process an event through EventBob.
   *
   * <p>Accepts an EventDto as JSON in the request body, maps it to a domain Event,
   * routes it to the appropriate handler based on the event's target field,
   * and returns the result Event as EventDto.
   * The method returns CompletableFuture which Spring MVC suspends asynchronously.
   *
   * @param eventDto The input event DTO to process.
   * @return CompletableFuture containing the result event DTO from the handler.
   */
  @PostMapping(
      value = "/events",
      consumes = MediaType.APPLICATION_JSON_VALUE,
      produces = MediaType.APPLICATION_JSON_VALUE)
  public CompletableFuture<EventDto> processEvent(@RequestBody EventDto eventDto) {
    Event event = eventDto.toEvent();
    return eventBob
        .processEvent(event, (error, originalEvent) -> null)
        .thenApply(EventDto::fromEvent);
  }
}
