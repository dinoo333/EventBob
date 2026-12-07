package io.eventbob.core;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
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
  void syncDispatchToFailingHandler_appliesErrorCallbackAndReturnsErrorEvent() throws Exception {
    EventHandlingException failure = new EventHandlingException("Simulated failure");
    AtomicReference<Throwable> callbackError = new AtomicReference<>();
    AtomicReference<Event> received = new AtomicReference<>();
    AtomicReference<Throwable> callerError = new AtomicReference<>();
    EventHandler failingHandler = (event, eventBuilder, dispatcher) -> {
      throw failure;
    };
    EventHandler callingHandler = (event, eventBuilder, dispatcher) -> {
      Event request = Event
          .builder()
          .source("caller")
          .target("fail")
          .build();
      received.set(dispatcher.send(request, (err, evt) -> {
        callbackError.set(err);
        return evt
            .toBuilder()
            .payload("error handled")
            .build();
      }, 1000));
      return received.get();
    };

    try (EventBob bob = EventBob
        .builder()
        .handler("fail", failingHandler)
        .handler("caller", callingHandler)
        .build()) {
      Event event = Event
          .builder()
          .source("test")
          .target("caller")
          .build();

      Event result = bob
          .processEvent(event, (err, evt) -> {
            callerError.set(err);
            return null;
          })
          .get(1, TimeUnit.SECONDS);

      assertThat(callbackError.get()).hasCause(failure);
      assertThat(callbackError
          .get()
          .getCause()).isSameAs(failure);
      assertThat(received
          .get()
          .getPayload()).isEqualTo("error handled");
      assertThat(result).isSameAs(received.get());
      assertThat(callerError.get()).isNull();
    }
  }

  @Test
  void syncDispatchWhenErrorCallbackThrows_raisesHandlingFailure() throws Exception {
    IllegalStateException callbackFailure = new IllegalStateException("Callback failure");
    AtomicReference<EventHandlingException> raised = new AtomicReference<>();
    EventHandler failingHandler = (event, eventBuilder, dispatcher) -> {
      throw new EventHandlingException("Simulated failure");
    };
    EventHandler callingHandler = (event, eventBuilder, dispatcher) -> {
      Event request = Event
          .builder()
          .source("caller")
          .target("fail")
          .build();
      try {
        return dispatcher.send(request, (err, evt) -> {
          throw callbackFailure;
        }, 1000);
      } catch (EventHandlingException e) {
        raised.set(e);
        return event;
      }
    };

    try (EventBob bob = EventBob
        .builder()
        .handler("fail", failingHandler)
        .handler("caller", callingHandler)
        .build()) {
      Event event = Event
          .builder()
          .source("test")
          .target("caller")
          .build();

      bob
          .processEvent(event, (err, evt) -> null)
          .get(1, TimeUnit.SECONDS);

      assertThat(raised.get()).hasMessage("Failed to send event");
      assertThat(raised
          .get()
          .getCause()).isSameAs(callbackFailure);
    }
  }
}
