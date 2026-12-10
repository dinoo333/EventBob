package io.eventbob.core;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.function.BiFunction;

/**
 * Delegating event handler that routes events to a target-specific {@link EventHandler}.
 */
public class EventBob implements AutoCloseable {
  private final ExecutorService backgroundExecutor;
  private final Dispatcher dispatcher;
  private final EventBuilder eventBuilder;
  private final Map<String, EventHandler> handlers;
  private final RecordedRun run = RecordedRun.bound();

  /**
   * Direct constructor (map is defensively copied and made unmodifiable).
   */
  private EventBob(Builder builder) {
    this.handlers = Map.copyOf(Objects.requireNonNull(builder.handlers, "handlers"));
    this.eventBuilder = builder.eventBuilder;
    this.backgroundExecutor = Executors.newVirtualThreadPerTaskExecutor();
    this.dispatcher = this::processEvent;
    run.router(this.handlers);
  }

  /**
   * Returns the recorded run captured at construction; the no-op run when none was bound.
   */
  RecordedRun recordedRun() {
    return run;
  }

  /**
   * Fluent builder entry point.
   */
  public static Builder builder() {
    return new Builder();
  }

  /**
   * Process an incoming event by routing it to the appropriate handler based on the event's target.
   */
  public CompletableFuture<Event> processEvent(Event event,
                                               BiFunction<Throwable, Event, Event> onError) {
    CompletableFuture<Event> answered = CompletableFuture
        .supplyAsync(() -> {
          EventHandler delegate = findHandler(event);
          run.routeEventBegin(event);
          return delegate.handle(event, eventBuilder, dispatcher);
        }, backgroundExecutor)
        .exceptionally(e -> {
          var errorEvent = onError.apply(e, event);
          if (errorEvent == null) {
            Event envelope = DefaultErrorEvent.create(e, event);
            run.produceErrorEnvelope(event, envelope);
            return envelope;
          }
          run.routeEventEnd(event, errorEvent);
          return errorEvent;
        });
    if (run.recording()) {
      return answered.whenComplete(
          (result, failure) -> run.routingCompleted(event, result, failure));
    }
    return answered;
  }

  private EventHandler findHandler(Event event) {
    String target = event.getTarget();
    EventHandler delegate = handlers.get(target);
    if (delegate == null) {
      throw new HandlerNotFoundException(target, event);
    }
    return delegate;
  }

  /**
   * Shuts down EventBob and waits for in-flight events to complete.
   *
   * <p>Blocks until all currently executing handlers finish or a 30-second
   * timeout elapses. Hosts close the capabilities JARs' class loaders only after this
   * method returns, so in-flight handlers can still load classes from their JARs.
   * </p>
   */
  @Override
  public void close() {
    backgroundExecutor.shutdown();
    boolean interrupted = false;
    try {
      backgroundExecutor.awaitTermination(30, TimeUnit.SECONDS);
    } catch (InterruptedException e) {
      interrupted = true;
      Thread
          .currentThread()
          .interrupt();
    }
    run.routerClosed(backgroundExecutor.isTerminated(), interrupted);
  }

  /**
   * Builder for {@link EventBob}.
   */
  public static final class Builder {
    private final Map<String, EventHandler> handlers = new LinkedHashMap<>();
    private EventBuilder eventBuilder;

    /**
     * Register a handler for the given target string.
     *
     * @param target  The target identifier (must be non-blank).
     * @param handler The handler to register (must be non-null).
     * @return This builder for fluent chaining.
     */
    public Builder handler(String target, EventHandler handler) {
      if (target == null || target.isBlank()) {
        throw new IllegalArgumentException("target must not be blank");
      }
      Objects.requireNonNull(handler, "handler");
      this.handlers.put(target, handler);
      return this;
    }

    /**
     * Set the event builder used to construct outbound events for registered handlers.
     *
     * @param eventBuilder The event builder.
     * @return This builder.
     */
    public Builder eventBuilder(EventBuilder eventBuilder) {
      this.eventBuilder = eventBuilder;
      return this;
    }

    /**
     * Build the EventRouter with an unmodifiable handler map.
     */
    public EventBob build() {
      return new EventBob(this);
    }
  }
}
