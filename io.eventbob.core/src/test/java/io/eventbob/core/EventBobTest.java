package io.eventbob.core;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.regex.PatternSyntaxException;
import org.junit.jupiter.api.Test;

class EventBobTest {

  @Test
  void routesToCorrectHandlerByTarget() throws Exception {
    EventHandler echoHandler = (event, eventBuilder, dispatcher) ->
        event
            .toBuilder()
            .payload("echo: " + event.getPayload())
            .build();

    EventHandler upperHandler = (event, eventBuilder, dispatcher) ->
        event
            .toBuilder()
            .payload(event
                .getPayload()
                .toString()
                .toUpperCase())
            .build();

    EventBob bob = EventBob
        .builder()
        .handler("echo", echoHandler)
        .handler("upper", upperHandler)
        .build();

    Event echoRequest = Event
        .builder()
        .source("test")
        .target("echo")
        .payload("hello")
        .build();

    Event upperRequest = Event
        .builder()
        .source("test")
        .target("upper")
        .payload("hello")
        .build();

    CompletableFuture<Event> echoResult = bob.processEvent(echoRequest, (err, evt) -> null);
    CompletableFuture<Event> upperResult = bob.processEvent(upperRequest, (err, evt) -> null);

    assertThat(echoResult
        .get(1, TimeUnit.SECONDS)
        .getPayload()).isEqualTo("echo: hello");
    assertThat(upperResult
        .get(1, TimeUnit.SECONDS)
        .getPayload()).isEqualTo("HELLO");
  }

  @Test
  void throwsHandlerNotFoundExceptionWhenTargetUnknown() throws Exception {
    EventBob bob = EventBob
        .builder()
        .handler("known", (event, eventBuilder, dispatcher) -> event)
        .build();

    Event unknownTargetEvent = Event
        .builder()
        .source("test")
        .target("unknown")
        .build();

    CompletableFuture<Event> result = bob.processEvent(unknownTargetEvent, (err, evt) -> null);

    Event errorResult = result.get(1, TimeUnit.SECONDS);

    assertThat(errorResult).isNotNull();
    @SuppressWarnings("unchecked")
    Map<String, Object> errorPayload = (Map<String, Object>) errorResult.getPayload();
    assertThat(errorPayload.get("errorType"))
        .asString()
        .contains("CompletionException");
    assertThat(errorPayload.get("errorMessage"))
        .asString()
        .contains("HandlerNotFoundException");
  }

  @Test
  void processEventReturnsCompletableFuture() {
    EventBob bob = EventBob
        .builder()
        .handler("test", (event, eventBuilder, dispatcher) -> event)
        .build();

    Event event = Event
        .builder()
        .source("s")
        .target("test")
        .build();

    CompletableFuture<Event> result = bob.processEvent(event, (err, evt) -> null);

    assertThat(result).isNotNull();
    assertThat(result).isInstanceOf(CompletableFuture.class);
  }

  @Test
  void executesAsynchronouslyOnBackgroundThread() throws Exception {
    AtomicReference<String> executingThreadName = new AtomicReference<>();

    EventHandler captureThreadHandler = (event, eventBuilder, dispatcher) -> {
      executingThreadName.set(Thread
          .currentThread()
          .getName());
      return event;
    };

    EventBob bob = EventBob
        .builder()
        .handler("test", captureThreadHandler)
        .build();

    Event event = Event
        .builder()
        .source("s")
        .target("test")
        .build();

    CompletableFuture<Event> result = bob.processEvent(event, (err, evt) -> null);
    result.get(1, TimeUnit.SECONDS);

    String testThreadName = Thread
        .currentThread()
        .getName();
    assertThat(executingThreadName.get()).isNotNull();
    assertThat(executingThreadName.get()).isNotEqualTo(testThreadName);
  }

  @Test
  void invokesOnErrorCallbackWhenHandlerThrows() throws Exception {
    EventHandler failingHandler = (event, eventBuilder, dispatcher) -> {
      throw new EventHandlingException("Simulated failure");
    };

    EventBob bob = EventBob
        .builder()
        .handler("fail", failingHandler)
        .build();

    Event event = Event
        .builder()
        .source("s")
        .target("fail")
        .build();

    AtomicReference<Throwable> capturedError = new AtomicReference<>();
    AtomicReference<Event> capturedEvent = new AtomicReference<>();

    CompletableFuture<Event> result = bob.processEvent(event, (err, evt) -> {
      capturedError.set(err);
      capturedEvent.set(evt);
      return evt
          .toBuilder()
          .payload("error handled")
          .build();
    });

    Event errorResult = result.get(1, TimeUnit.SECONDS);

    assertThat(capturedError.get()).isNotNull();
    assertThat(capturedError.get()).hasCauseInstanceOf(EventHandlingException.class);
    assertThat(capturedEvent.get()).isEqualTo(event);
    assertThat(errorResult.getPayload()).isEqualTo("error handled");
  }

  @Test
  void usesOnErrorReturnValueAsResult() throws Exception {
    EventHandler failingHandler = (event, eventBuilder, dispatcher) -> {
      throw new EventHandlingException("Simulated failure");
    };

    EventBob bob = EventBob
        .builder()
        .handler("fail", failingHandler)
        .build();

    Event event = Event
        .builder()
        .source("s")
        .target("fail")
        .build();

    Event customErrorEvent = Event
        .builder()
        .source("error-handler")
        .target("custom-error")
        .payload("custom error response")
        .build();

    CompletableFuture<Event> result = bob.processEvent(event, (err, evt) -> customErrorEvent);

    Event errorResult = result.get(1, TimeUnit.SECONDS);

    assertThat(errorResult).isEqualTo(customErrorEvent);
    assertThat(errorResult.getPayload()).isEqualTo("custom error response");
  }

  @Test
  void usesDefaultErrorEventWhenOnErrorReturnsNull() throws Exception {
    EventHandler failingHandler = (event, eventBuilder, dispatcher) -> {
      throw new EventHandlingException("Simulated failure");
    };

    EventBob bob = EventBob
        .builder()
        .handler("fail", failingHandler)
        .build();

    Event originalEvent = Event
        .builder()
        .source("s")
        .target("fail")
        .payload("original payload")
        .build();

    CompletableFuture<Event> result = bob.processEvent(originalEvent, (err, evt) -> null);

    Event errorResult = result.get(1, TimeUnit.SECONDS);

    assertThat(errorResult).isNotNull();
    assertThat(errorResult.getSource()).isEqualTo("s");
    assertThat(errorResult.getTarget()).isEqualTo("fail");

    @SuppressWarnings("unchecked")
    Map<String, Object> errorPayload = (Map<String, Object>) errorResult.getPayload();

    assertThat(errorPayload).containsKeys("errorMessage", "errorType", "originalEvent");
    assertThat(errorPayload.get("errorMessage"))
        .asString()
        .contains("EventHandlingException")
        .contains("Simulated failure");
    assertThat(errorPayload.get("errorType"))
        .asString()
        .contains("CompletionException");
    assertThat(errorPayload.get("originalEvent")).isEqualTo(originalEvent);
  }

  @Test
  void passesNonNullDispatcherToHandler() throws Exception {
    AtomicReference<Dispatcher> capturedDispatcher = new AtomicReference<>();

    EventHandler captureDispatcherHandler = (event, eventBuilder, dispatcher) -> {
      capturedDispatcher.set(dispatcher);
      return event;
    };

    EventBob bob = EventBob
        .builder()
        .handler("test", captureDispatcherHandler)
        .build();

    Event event = Event
        .builder()
        .source("s")
        .target("test")
        .build();

    CompletableFuture<Event> result = bob.processEvent(event, (err, evt) -> null);
    result.get(1, TimeUnit.SECONDS);

    assertThat(capturedDispatcher.get()).isNotNull();
  }

  @Test
  void handlerCanReDispatchEventsViaDispatcher() throws Exception {
    EventHandler upperHandler = (event, eventBuilder, dispatcher) ->
        event
            .toBuilder()
            .payload(event
                .getPayload()
                .toString()
                .toUpperCase())
            .build();

    EventHandler delegatingHandler = (event, eventBuilder, dispatcher) -> {
      Event delegatedEvent = Event
          .builder()
          .source("delegating-handler")
          .target("upper")
          .payload(event.getPayload())
          .build();

      try {
        Event upperResult = dispatcher
            .send(delegatedEvent, (err, evt) -> null)
            .get(1, TimeUnit.SECONDS);
        return event
            .toBuilder()
            .payload("delegated: " + upperResult.getPayload())
            .build();
      } catch (Exception e) {
        throw new EventHandlingException("Re-dispatch failed", e);
      }
    };

    EventBob bob = EventBob
        .builder()
        .handler("upper", upperHandler)
        .handler("delegating", delegatingHandler)
        .build();

    Event request = Event
        .builder()
        .source("test")
        .target("delegating")
        .payload("hello")
        .build();

    CompletableFuture<Event> result = bob.processEvent(request, (err, evt) -> null);

    Event finalResult = result.get(1, TimeUnit.SECONDS);

    assertThat(finalResult.getPayload()).isEqualTo("delegated: HELLO");
  }

  @Test
  void reDispatchedEventsRouteToCorrectHandlers() throws Exception {
    EventHandler echoHandler = (event, eventBuilder, dispatcher) ->
        event
            .toBuilder()
            .payload("echo: " + event.getPayload())
            .build();

    EventHandler chainHandler = (event, eventBuilder, dispatcher) -> {
      Event echoRequest = Event
          .builder()
          .source("chain")
          .target("echo")
          .payload("chained")
          .build();

      try {
        Event echoResult = dispatcher
            .send(echoRequest, (err, evt) -> null)
            .get(1, TimeUnit.SECONDS);
        return event
            .toBuilder()
            .payload("chain result: " + echoResult.getPayload())
            .build();
      } catch (Exception e) {
        throw new EventHandlingException("Chain failed", e);
      }
    };

    EventBob bob = EventBob
        .builder()
        .handler("echo", echoHandler)
        .handler("chain", chainHandler)
        .build();

    Event request = Event
        .builder()
        .source("test")
        .target("chain")
        .build();

    CompletableFuture<Event> result = bob.processEvent(request, (err, evt) -> null);

    assertThat(result
        .get(1, TimeUnit.SECONDS)
        .getPayload()).isEqualTo("chain result: echo: chained");
  }

  @Test
  void builderValidatesTargetNotBlank() {
    EventBob.Builder builder = EventBob.builder();
    EventHandler dummyHandler = (event, eventBuilder, dispatcher) -> event;

    assertThatThrownBy(() -> builder.handler(null, dummyHandler))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("target");

    assertThatThrownBy(() -> builder.handler("", dummyHandler))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("target");

    assertThatThrownBy(() -> builder.handler("   ", dummyHandler))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("target");
  }

  @Test
  void builderValidatesHandlerNotNull() {
    EventBob.Builder builder = EventBob.builder();

    assertThatThrownBy(() -> builder.handler("test", null))
        .isInstanceOf(NullPointerException.class)
        .hasMessageContaining("handler");
  }

  @Test
  void builderSupportsFluentChaining() {
    EventHandler handler = (event, eventBuilder, dispatcher) -> event;

    EventBob.Builder builder = EventBob
        .builder()
        .handler("h1", handler)
        .handler("h2", handler)
        .handler("h3", handler);

    EventBob bob = builder.build();

    assertThat(bob).isNotNull();
  }

  @Test
  void multipleHandlersRoutedCorrectly() throws Exception {
    Map<String, AtomicReference<String>> executionLog = new LinkedHashMap<>();
    executionLog.put("h1", new AtomicReference<>());
    executionLog.put("h2", new AtomicReference<>());
    executionLog.put("h3", new AtomicReference<>());

    EventHandler h1 = (event, eventBuilder, dispatcher) -> {
      executionLog
          .get("h1")
          .set("executed");
      return event
          .toBuilder()
          .payload("h1 result")
          .build();
    };

    EventHandler h2 = (event, eventBuilder, dispatcher) -> {
      executionLog
          .get("h2")
          .set("executed");
      return event
          .toBuilder()
          .payload("h2 result")
          .build();
    };

    EventHandler h3 = (event, eventBuilder, dispatcher) -> {
      executionLog
          .get("h3")
          .set("executed");
      return event
          .toBuilder()
          .payload("h3 result")
          .build();
    };

    EventBob bob = EventBob
        .builder()
        .handler("h1", h1)
        .handler("h2", h2)
        .handler("h3", h3)
        .build();

    Event e1 = Event
        .builder()
        .source("t")
        .target("h1")
        .build();
    Event e2 = Event
        .builder()
        .source("t")
        .target("h2")
        .build();
    Event e3 = Event
        .builder()
        .source("t")
        .target("h3")
        .build();

    assertThat(bob
        .processEvent(e1, (err, evt) -> null)
        .get(1, TimeUnit.SECONDS)
        .getPayload()).isEqualTo("h1 result");
    assertThat(bob
        .processEvent(e2, (err, evt) -> null)
        .get(1, TimeUnit.SECONDS)
        .getPayload()).isEqualTo("h2 result");
    assertThat(bob
        .processEvent(e3, (err, evt) -> null)
        .get(1, TimeUnit.SECONDS)
        .getPayload()).isEqualTo("h3 result");

    assertThat(executionLog
        .get("h1")
        .get()).isEqualTo("executed");
    assertThat(executionLog
        .get("h2")
        .get()).isEqualTo("executed");
    assertThat(executionLog
        .get("h3")
        .get()).isEqualTo("executed");
  }

  @Test
  void handlerReturningNullProducesNullResult() throws Exception {
    EventHandler nullReturningHandler = (event, eventBuilder, dispatcher) -> null;

    EventBob bob = EventBob
        .builder()
        .handler("null", nullReturningHandler)
        .build();

    Event event = Event
        .builder()
        .source("s")
        .target("null")
        .build();

    CompletableFuture<Event> result = bob.processEvent(event, (err, evt) -> null);

    assertThat(result.get(1, TimeUnit.SECONDS)).isNull();
  }

  @Test
  void emptyEventBobThrowsHandlerNotFoundException() throws Exception {
    EventBob bob = EventBob
        .builder()
        .build();

    Event event = Event
        .builder()
        .source("s")
        .target("any")
        .build();

    CompletableFuture<Event> result = bob.processEvent(event, (err, evt) -> null);

    Event errorResult = result.get(1, TimeUnit.SECONDS);

    assertThat(errorResult).isNotNull();
    @SuppressWarnings("unchecked")
    Map<String, Object> errorPayload = (Map<String, Object>) errorResult.getPayload();
    assertThat(errorPayload.get("errorType"))
        .asString()
        .contains("CompletionException");
    assertThat(errorPayload.get("errorMessage"))
        .asString()
        .contains("HandlerNotFoundException");
  }

  @Test
  void processEventReturnsImmediatelyWithoutWaitingForHandlerToComplete() throws Exception {
    CountDownLatch handlerReleaseLatch = new CountDownLatch(1);

    EventHandler blockingHandler = (event, eventBuilder, dispatcher) -> {
      try {
        handlerReleaseLatch.await();
      } catch (InterruptedException e) {
        Thread
            .currentThread()
            .interrupt();
        throw new EventHandlingException("Interrupted while waiting on latch", e);
      }
      return event
          .toBuilder()
          .payload("released")
          .build();
    };

    EventBob bob = EventBob
        .builder()
        .handler("blocking", blockingHandler)
        .build();

    Event event = Event
        .builder()
        .source("s")
        .target("blocking")
        .build();

    CompletableFuture<Event> result = bob.processEvent(event, (err, evt) -> null);

    // Primary proof, latch-based and timing-independent: the handler cannot have completed yet
    // because it is still parked on the latch, so the future it feeds must still be incomplete.
    assertThat(result.isDone()).isFalse();

    handlerReleaseLatch.countDown();

    Event finalResult = result.get(1, TimeUnit.SECONDS);
    assertThat(finalResult.getPayload()).isEqualTo("released");
  }

  @Test
  void handlerNotFoundExceptionTriggersErrorPath() throws Exception {
    EventBob bob = EventBob
        .builder()
        .handler("exists", (event, eventBuilder, dispatcher) -> event)
        .build();

    Event unknownTargetEvent = Event
        .builder()
        .source("test")
        .target("does-not-exist")
        .build();

    AtomicReference<Throwable> capturedError = new AtomicReference<>();

    CompletableFuture<Event> result = bob.processEvent(unknownTargetEvent, (err, evt) -> {
      capturedError.set(err);
      return evt
          .toBuilder()
          .payload("handler not found error handled")
          .build();
    });

    Event errorResult = result.get(1, TimeUnit.SECONDS);

    assertThat(capturedError.get()).isNotNull();
    assertThat(capturedError.get()).hasCauseInstanceOf(HandlerNotFoundException.class);
    assertThat(errorResult.getPayload()).isEqualTo("handler not found error handled");
  }

  @Test
  void interceptorRunsAroundHandlerRegardlessOfWhichHandlerImplementsCapability() throws Exception {
    List<String> trace = Collections.synchronizedList(new ArrayList<>());

    EventHandler oneHandler = (event, eventBuilder, dispatcher) -> event
        .toBuilder()
        .payload("one")
        .build();
    EventHandler twoHandler = (event, eventBuilder, dispatcher) -> event
        .toBuilder()
        .payload("two")
        .build();

    EventBob bob = EventBob
        .builder()
        .handler("cap-one", oneHandler)
        .handler("cap-two", twoHandler)
        .capabilityAspect("cap-.*", List.of(tracingInterceptor(trace, "A")))
        .build();

    assertThat(invoke(bob, "cap-one").getPayload()).isEqualTo("one");
    assertThat(trace).containsExactly("A-in", "A-out");

    trace.clear();

    assertThat(invoke(bob, "cap-two").getPayload()).isEqualTo("two");
    assertThat(trace).containsExactly("A-in", "A-out");
  }

  @Test
  void firstMatchingAspectWinsAndLaterMatchingAspectContributesNothing() throws Exception {
    List<String> trace = Collections.synchronizedList(new ArrayList<>());

    EventBob bob = EventBob
        .builder()
        .handler("echo", (event, eventBuilder, dispatcher) -> event)
        .capabilityAspect("echo", List.of(tracingInterceptor(trace, "first")))
        .capabilityAspect("e.*", List.of(tracingInterceptor(trace, "second")))
        .build();

    invoke(bob, "echo");

    assertThat(trace).containsExactly("first-in", "first-out");
  }

  @Test
  void winningAspectBehaviorsNestOutermostFirstIncludingDuplicates() throws Exception {
    List<String> trace = Collections.synchronizedList(new ArrayList<>());
    CapabilityInterceptor interceptorA = tracingInterceptor(trace, "A");
    CapabilityInterceptor interceptorB = tracingInterceptor(trace, "B");

    EventHandler tracingHandler = (event, eventBuilder, dispatcher) -> {
      trace.add("handler");
      return event;
    };

    EventBob bob = EventBob
        .builder()
        .handler("echo", tracingHandler)
        .capabilityAspect("echo", List.of(interceptorA, interceptorB, interceptorA))
        .build();

    invoke(bob, "echo");

    assertThat(trace).containsExactly(
        "A-in", "B-in", "A-in", "handler", "A-out", "B-out", "A-out");
  }

  @Test
  void broadAspectDeclaredAfterNarrowOneDoesNotApply() throws Exception {
    List<String> trace = Collections.synchronizedList(new ArrayList<>());

    EventBob bob = EventBob
        .builder()
        .handler("echo", (event, eventBuilder, dispatcher) -> event)
        .handler("other", (event, eventBuilder, dispatcher) -> event)
        .capabilityAspect("echo", List.of(tracingInterceptor(trace, "narrow")))
        .capabilityAspect(".*", List.of(tracingInterceptor(trace, "baseline")))
        .build();

    invoke(bob, "echo");

    assertThat(trace).containsExactly("narrow-in", "narrow-out");

    trace.clear();

    // The baseline aspect is not deprioritised, only unselected: it still applies wherever no
    // earlier-declared aspect matches, which proves the narrow aspect replaced it rather than
    // the baseline having been disabled outright.
    invoke(bob, "other");

    assertThat(trace).containsExactly("baseline-in", "baseline-out");
  }

  @Test
  void emptyInterceptorListStillWinsSelectionAndSuppressesTheBaseline() throws Exception {
    List<String> trace = Collections.synchronizedList(new ArrayList<>());

    EventBob bob = EventBob
        .builder()
        .handler("echo", (event, eventBuilder, dispatcher) -> event)
        .capabilityAspect("echo", List.of())
        .capabilityAspect(".*", List.of(tracingInterceptor(trace, "baseline")))
        .build();

    invoke(bob, "echo");

    // An aspect with no configured interceptors still wins first-match-wins selection: this is
    // the mechanism an operator uses to turn a baseline behavior off for one capability, with no
    // separate suppress/exclude construct required.
    assertThat(trace).isEmpty();
  }

  @Test
  void noMatchingAspectInvokesNoAdditionalBehavior() throws Exception {
    List<String> trace = Collections.synchronizedList(new ArrayList<>());

    EventHandler echoHandler = (event, eventBuilder, dispatcher) -> event
        .toBuilder()
        .payload("echo: " + event.getPayload())
        .build();

    EventBob bob = EventBob
        .builder()
        .handler("echo", echoHandler)
        .capabilityAspect("something-else", List.of(tracingInterceptor(trace, "A")))
        .build();

    Event result = invoke(bob, "echo");

    assertThat(trace).isEmpty();
    assertThat(result.getPayload()).isEqualTo("echo: hello");
  }

  @Test
  void aspectPatternRequiresFullMatchNotPrefixMatch() throws Exception {
    List<String> trace = Collections.synchronizedList(new ArrayList<>());

    EventHandler echoHandler = (event, eventBuilder, dispatcher) -> event
        .toBuilder()
        .payload("echo: " + event.getPayload())
        .build();

    EventBob bob = EventBob
        .builder()
        .handler("echo-service", echoHandler)
        .capabilityAspect("echo", List.of(tracingInterceptor(trace, "A")))
        .build();

    Event result = invoke(bob, "echo-service");

    assertThat(trace).isEmpty();
    assertThat(result.getPayload()).isEqualTo("echo: hello");
  }

  @Test
  void interceptorFailureFlowsThroughOnErrorPath() throws Exception {
    AtomicReference<Boolean> handlerRan = new AtomicReference<>(false);

    EventHandler handler = (event, eventBuilder, dispatcher) -> {
      handlerRan.set(true);
      return event;
    };

    CapabilityInterceptor failingInterceptor = (event, eventBuilder, dispatcher, next) -> {
      throw new EventHandlingException("Simulated interceptor failure");
    };

    EventBob bob = EventBob
        .builder()
        .handler("echo", handler)
        .capabilityAspect("echo", List.of(failingInterceptor))
        .build();

    Event event = Event
        .builder()
        .source("s")
        .target("echo")
        .build();

    AtomicReference<Throwable> capturedError = new AtomicReference<>();
    AtomicReference<Event> capturedEvent = new AtomicReference<>();

    CompletableFuture<Event> result = bob.processEvent(event, (err, evt) -> {
      capturedError.set(err);
      capturedEvent.set(evt);
      return evt
          .toBuilder()
          .payload("error handled")
          .build();
    });

    Event errorResult = result.get(1, TimeUnit.SECONDS);

    assertThat(capturedError.get()).isNotNull();
    assertThat(capturedError.get()).hasCauseInstanceOf(EventHandlingException.class);
    assertThat(capturedError
        .get()
        .getCause())
        .hasMessage("Simulated interceptor failure");
    assertThat(capturedEvent.get()).isEqualTo(event);
    assertThat(errorResult.getPayload()).isEqualTo("error handled");
    assertThat(handlerRan.get()).isFalse();
  }

  @Test
  void builderValidatesCapabilityAspectPatternNotBlank() {
    EventBob.Builder builder = EventBob.builder();
    List<CapabilityInterceptor> interceptors =
        List.of((event, eventBuilder, dispatcher, next) -> event);

    assertThatThrownBy(() -> builder.capabilityAspect(null, interceptors))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("namePattern");

    assertThatThrownBy(() -> builder.capabilityAspect("", interceptors))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("namePattern");

    assertThatThrownBy(() -> builder.capabilityAspect("   ", interceptors))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("namePattern");
  }

  @Test
  void builderValidatesCapabilityAspectInterceptorsNotNull() {
    EventBob.Builder builder = EventBob.builder();
    CapabilityInterceptor passThrough =
        (event, eventBuilder, dispatcher, next) -> next.handle(event, eventBuilder, dispatcher);

    assertThatThrownBy(() -> builder.capabilityAspect("echo", null))
        .isInstanceOf(NullPointerException.class)
        .hasMessageContaining("interceptors");

    assertThatThrownBy(() -> builder.capabilityAspect("echo", Arrays.asList(passThrough, null)))
        .isInstanceOf(NullPointerException.class);
  }

  @Test
  void builderRejectsMalformedCapabilityAspectPatternAtConfigurationTime() {
    List<CapabilityInterceptor> interceptors =
        List.of((event, eventBuilder, dispatcher, next) -> event);

    assertThatThrownBy(() -> EventBob
        .builder()
        .handler("echo", (event, eventBuilder, dispatcher) -> event)
        .capabilityAspect("[unclosed", interceptors)
        .build())
        .isInstanceOf(PatternSyntaxException.class);
  }

  private static CapabilityInterceptor tracingInterceptor(List<String> trace, String label) {
    return (event, eventBuilder, dispatcher, next) -> {
      trace.add(label + "-in");
      try {
        return next.handle(event, eventBuilder, dispatcher);
      } finally {
        trace.add(label + "-out");
      }
    };
  }

  private static Event invoke(EventBob bob, String target) throws Exception {
    Event event = Event
        .builder()
        .source("test")
        .target(target)
        .payload("hello")
        .build();

    return bob
        .processEvent(event, (err, evt) -> {
          throw new AssertionError("unexpected failure", err);
        })
        .get(1, TimeUnit.SECONDS);
  }
}
