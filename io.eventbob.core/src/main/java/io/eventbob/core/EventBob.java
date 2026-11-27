package io.eventbob.core;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.function.BiFunction;
import java.util.regex.Pattern;

/**
 * Delegating event handler that routes events to a target-specific {@link EventHandler}.
 */
public class EventBob implements AutoCloseable {
  private final ExecutorService backgroundExecutor;
  private final Dispatcher dispatcher;
  private final EventBuilder eventBuilder;
  private final Map<String, EventHandler> handlers;

  /**
   * Direct constructor (map is defensively copied and made unmodifiable).
   *
   * <p>Each registered handler is woven, once and for all, against the interceptors of the
   * single capability aspect selected for its capability name. Weaving at build time keeps
   * routing itself untouched: {@code handlers} holds ready-to-invoke chains, so no aspect is
   * looked up, matched, or composed while an event is being processed.
   */
  private EventBob(Builder builder) {
    this.handlers = Map.copyOf(
        weaveAll(Objects.requireNonNull(builder.handlers, "handlers"), builder.aspects));
    this.eventBuilder = builder.eventBuilder;
    this.backgroundExecutor = Executors.newVirtualThreadPerTaskExecutor();
    this.dispatcher = this::processEvent;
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
    return CompletableFuture
        .supplyAsync(() -> {
          EventHandler delegate = findHandler(event);
          return delegate.handle(event, eventBuilder, dispatcher);
        }, backgroundExecutor)
        .exceptionally(e -> {
          var errorEvent = onError.apply(e, event);
          if (errorEvent == null) {
            return DefaultErrorEvent.create(e, event);
          }
          return errorEvent;
        });
  }

  private EventHandler findHandler(Event event) {
    String target = event.getTarget();
    EventHandler delegate = handlers.get(target);
    if (delegate == null) {
      throw new HandlerNotFoundException(target, event);
    }
    return delegate;
  }

  private static Map<String, EventHandler> weaveAll(Map<String, EventHandler> handlers,
                                                    List<CapabilityAspect> aspects) {
    Map<String, EventHandler> woven = new LinkedHashMap<>();
    handlers.forEach((capabilityName, handler) ->
        woven.put(capabilityName, weave(handler, selectInterceptors(aspects, capabilityName))));
    return woven;
  }

  /**
   * Selects the interceptors of the one aspect that applies to the given capability name.
   *
   * <p>First-match-wins: the aspects are scanned in declaration order and the first whose
   * pattern matches the whole capability name is the only one that applies. Later matching
   * aspects contribute nothing — there is no merging and no cross-aspect de-duplication.
   * Selection is positional only; pattern breadth or specificity is never computed, compared
   * or ranked. Matching is a full match, so the pattern {@code "echo"} does not apply to the
   * capability {@code "echo-service"}.
   *
   * @param aspects        The registered aspects, in declaration order.
   * @param capabilityName The capability name to select for.
   * @return The selected aspect's own interceptor list, or an empty list if none matches.
   */
  static List<CapabilityInterceptor> selectInterceptors(List<CapabilityAspect> aspects,
                                                        String capabilityName) {
    for (CapabilityAspect aspect : aspects) {
      if (aspect
          .pattern()
          .matcher(capabilityName)
          .matches()) {
        return aspect.interceptors();
      }
    }
    return List.of();
  }

  /**
   * Weaves the interceptors around a handler, first-declared outermost.
   *
   * <p>Folded in reverse so that index 0 ends up the outermost layer: it is entered first and
   * left last. The list is used exactly as declared — an interceptor appearing more than once
   * produces one wrapper layer per occurrence and is therefore invoked once per occurrence;
   * duplicates are never collapsed. An empty list returns the handler unchanged.
   *
   * @param handler      The handler to wrap.
   * @param interceptors The selected aspect's interceptors, in declaration order.
   * @return The woven chain, ending at {@code handler}.
   */
  static EventHandler weave(EventHandler handler, List<CapabilityInterceptor> interceptors) {
    EventHandler woven = handler;
    for (int i = interceptors.size() - 1; i >= 0; i--) {
      CapabilityInterceptor interceptor = interceptors.get(i);
      EventHandler next = woven;
      woven = (event, eventBuilder, dispatcher) ->
          interceptor.intercept(event, eventBuilder, dispatcher, next);
    }
    return woven;
  }

  /**
   * Shuts down EventBob and waits for in-flight events to complete.
   *
   * <p>Blocks until all currently executing handlers finish or a 30-second
   * timeout elapses. This ensures that handler lifecycles can be safely
   * torn down after this method returns.
   * </p>
   */
  @Override
  public void close() {
    backgroundExecutor.shutdown();
    try {
      backgroundExecutor.awaitTermination(30, TimeUnit.SECONDS);
    } catch (InterruptedException e) {
      Thread
          .currentThread()
          .interrupt();
    }
  }

  /**
   * One configured aspect: an ordered interceptor list attached to matching capability names.
   *
   * @param pattern      The capability-name pattern, compiled at registration time.
   * @param interceptors This aspect's own interceptors, in declaration order.
   */
  record CapabilityAspect(Pattern pattern, List<CapabilityInterceptor> interceptors) {
  }

  /**
   * Builder for {@link EventBob}.
   */
  public static final class Builder {
    private final List<CapabilityAspect> aspects = new ArrayList<>();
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
     * Register an aspect attaching interceptors to the capability names its pattern matches.
     *
     * <p>Aspects are kept in registration order, which is the order they are evaluated in:
     * for a given capability name the first aspect whose pattern matches the whole name is
     * the only one that applies, and the rest are ignored entirely. Ordering entries
     * narrowest-first is therefore the caller's responsibility — nothing here ranks patterns
     * by breadth. The pattern is compiled now, so a malformed pattern fails at configuration
     * time rather than while an event is being routed.
     *
     * @param namePattern  The capability-name pattern (must be non-blank, full-match semantics).
     * @param interceptors The interceptors to invoke, outermost first (must be non-null, with
     *                     no null elements; duplicates are kept and invoked once each).
     * @return This builder for fluent chaining.
     * @throws java.util.regex.PatternSyntaxException If {@code namePattern} is not a valid regex.
     */
    public Builder capabilityAspect(String namePattern, List<CapabilityInterceptor> interceptors) {
      if (namePattern == null || namePattern.isBlank()) {
        throw new IllegalArgumentException("namePattern must not be blank");
      }
      Objects.requireNonNull(interceptors, "interceptors");
      this.aspects.add(new CapabilityAspect(Pattern.compile(namePattern),
          List.copyOf(interceptors)));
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
