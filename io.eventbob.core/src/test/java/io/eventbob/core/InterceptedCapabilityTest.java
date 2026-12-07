package io.eventbob.core;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.entry;

import io.eventbob.core.InterceptedCapability.AppliedInterceptor;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;

class InterceptedCapabilityTest {
  private static final ClassLoader TEST_LOADER = InterceptedCapabilityTest.class.getClassLoader();
  private static final EventBuilder EVENT_BUILDER = EventBuilder
      .builder()
      .responsePolicy("echo", "caller", builder -> builder
          .getMetadata()
          .put("policy", "applied"))
      .build();
  private static final Dispatcher DISPATCHER = (event, onError) ->
      CompletableFuture.completedFuture(event);
  private static final String PROCEED_MISUSE_B =
      "Interceptor b called next twice or after its intercept method completed";

  @Test
  void actsInListedOrderOnEventAndReverseOnResult() {
    List<String> log = new ArrayList<>();
    AtomicReference<Event> capabilityEvent = new AtomicReference<>();
    AtomicReference<Dispatcher> capabilityDispatcher = new AtomicReference<>();
    AtomicReference<EventBuilder> capabilityEventBuilder = new AtomicReference<>();
    EventHandler capability = (event, eventBuilder, dispatcher) -> {
      log.add("capability " + event.getPayload());
      capabilityEvent.set(event);
      capabilityDispatcher.set(dispatcher);
      capabilityEventBuilder.set(eventBuilder);
      return reply(event, eventBuilder, "reply");
    };
    Event request = request("hi");

    Event result = intercepted(capability,
        applied("a", recording("a", log)),
        applied("b", recording("b", log)))
        .handle(request, EVENT_BUILDER, DISPATCHER);

    assertThat(log).containsExactly(
        "a event hi", "b event hi", "capability hi", "b result reply", "a result reply+b");
    assertThat(result.getPayload()).isEqualTo("reply+b+a");
    assertThat(capabilityEvent.get()).isSameAs(request);
    assertThat(capabilityDispatcher.get()).isSameAs(DISPATCHER);
    assertThat(capabilityEventBuilder.get()).isSameAs(EVENT_BUILDER);
  }

  @Test
  void endingInterceptorStopsLaterInterceptorsAndCapability() {
    List<String> log = new ArrayList<>();
    Interceptor ending = (event, eventBuilder, next) -> {
      log.add("b ends");
      return reply(event, eventBuilder, "ended");
    };

    Event result = intercepted(loggingCapability(log),
        applied("a", recording("a", log)),
        applied("b", ending),
        applied("c", recording("c", log)))
        .handle(request("hi"), EVENT_BUILDER, DISPATCHER);

    assertThat(log).containsExactly("a event hi", "b ends", "a result ended");
    assertThat(result.getPayload()).isEqualTo("ended+a");
    assertThat(result.getMetadata()).containsEntry("policy", "applied");
  }

  @Test
  void endingResultReachesEarlierInterceptors() {
    List<Object> received = new ArrayList<>();
    AtomicReference<Event> ended = new AtomicReference<>();
    Interceptor ending = (event, eventBuilder, next) -> {
      ended.set(reply(event, eventBuilder, "ended"));
      return ended.get();
    };

    Event result = intercepted(loggingCapability(new ArrayList<>()),
        applied("a", observing(received)),
        applied("b", ending))
        .handle(request("hi"), EVENT_BUILDER, DISPATCHER);

    assertThat(received).singleElement().isSameAs(ended.get());
    assertThat(result).isSameAs(ended.get());
  }

  @Test
  void failingOnEventStopsLaterInterceptorsAndCapability() {
    List<String> log = new ArrayList<>();
    List<Object> received = new ArrayList<>();
    Error failure = new Error("b failed on event");
    Interceptor failing = (event, eventBuilder, next) -> {
      log.add("b event " + event.getPayload());
      throw failure;
    };
    InterceptedCapability intercepted = intercepted(loggingCapability(log),
        applied("a", observing(received)),
        applied("b", failing),
        applied("c", recording("c", log)));

    assertThatThrownBy(() -> intercepted.handle(request("hi"), EVENT_BUILDER, DISPATCHER))
        .isSameAs(failure);
    assertThat(log).containsExactly("b event hi");
    assertThat(received).singleElement().isSameAs(failure);
  }

  @Test
  void capabilitySuccessReachesEachInterceptor() {
    List<Object> receivedA = new ArrayList<>();
    List<Object> receivedB = new ArrayList<>();
    AtomicReference<Event> reply = new AtomicReference<>();
    EventHandler capability = (event, eventBuilder, dispatcher) -> {
      reply.set(reply(event, eventBuilder, "reply"));
      return reply.get();
    };

    Event result = intercepted(capability,
        applied("a", observing(receivedA)),
        applied("b", observing(receivedB)))
        .handle(request("hi"), EVENT_BUILDER, DISPATCHER);

    assertThat(receivedB).singleElement().isSameAs(reply.get());
    assertThat(receivedA).singleElement().isSameAs(reply.get());
    assertThat(result).isSameAs(reply.get());
  }

  @Test
  void capabilityFailureReachesEachInterceptorAsSameInstance() {
    List<Object> receivedA = new ArrayList<>();
    List<Object> receivedB = new ArrayList<>();
    EventHandlingException failure = new EventHandlingException("capability failed");
    EventHandler capability = (event, eventBuilder, dispatcher) -> {
      throw failure;
    };
    InterceptedCapability intercepted = intercepted(capability,
        applied("a", observing(receivedA)),
        applied("b", observing(receivedB)));

    assertThatThrownBy(() -> intercepted.handle(request("hi"), EVENT_BUILDER, DISPATCHER))
        .isSameAs(failure);
    assertThat(receivedB).singleElement().isSameAs(failure);
    assertThat(receivedA).singleElement().isSameAs(failure);
  }

  @Test
  void interceptorFailureOnResultReachesEarlierInterceptors() {
    List<String> log = new ArrayList<>();
    List<Object> received = new ArrayList<>();
    IllegalStateException failure = new IllegalStateException("b failed on result");
    Interceptor failing = (event, eventBuilder, next) -> {
      next.proceed();
      throw failure;
    };
    InterceptedCapability intercepted = intercepted(loggingCapability(log),
        applied("a", observing(received)),
        applied("b", failing));

    assertThatThrownBy(() -> intercepted.handle(request("hi"), EVENT_BUILDER, DISPATCHER))
        .isSameAs(failure);
    assertThat(log).containsExactly("capability hi");
    assertThat(received).singleElement().isSameAs(failure);
  }

  @Test
  void replacingFailureWithSuccessReachesEarlierInterceptors() {
    List<Object> received = new ArrayList<>();
    AtomicReference<Event> recovered = new AtomicReference<>();
    EventHandler capability = (event, eventBuilder, dispatcher) -> {
      throw new EventHandlingException("capability failed");
    };
    Interceptor recovering = (event, eventBuilder, next) -> {
      try {
        return next.proceed();
      } catch (EventHandlingException e) {
        recovered.set(reply(event, eventBuilder, "recovered: " + e.getMessage()));
        return recovered.get();
      }
    };

    Event result = intercepted(capability,
        applied("a", observing(received)),
        applied("b", recovering))
        .handle(request("hi"), EVENT_BUILDER, DISPATCHER);

    assertThat(received).singleElement().isSameAs(recovered.get());
    assertThat(result).isSameAs(recovered.get());
    assertThat(result.getPayload()).isEqualTo("recovered: capability failed");
  }

  @Test
  void replacingSuccessWithFailureReachesEarlierInterceptors() {
    List<Object> received = new ArrayList<>();
    AtomicReference<RuntimeException> rejection = new AtomicReference<>();
    Interceptor rejecting = (event, eventBuilder, next) -> {
      Event result = next.proceed();
      rejection.set(new IllegalStateException("rejected " + result.getPayload()));
      throw rejection.get();
    };
    InterceptedCapability intercepted = intercepted(loggingCapability(new ArrayList<>()),
        applied("a", observing(received)),
        applied("b", rejecting));

    assertThatThrownBy(() -> intercepted.handle(request("hi"), EVENT_BUILDER, DISPATCHER))
        .isSameAs(rejection.get())
        .hasMessage("rejected reply");
    assertThat(received).singleElement().isSameAs(rejection.get());
  }

  @Test
  void proceedTwiceFailsTheInterceptor() {
    List<String> log = new ArrayList<>();
    List<Object> received = new ArrayList<>();
    Interceptor proceedingTwice = (event, eventBuilder, next) -> {
      next.proceed();
      return next.proceed();
    };
    InterceptedCapability intercepted = intercepted(loggingCapability(log),
        applied("a", observing(received)),
        applied("b", proceedingTwice));

    assertThatThrownBy(() -> intercepted.handle(request("hi"), EVENT_BUILDER, DISPATCHER))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage(PROCEED_MISUSE_B);
    assertThat(log).containsExactly("capability hi");
    assertThat(received).singleElement().isInstanceOf(IllegalStateException.class);
  }

  @Test
  void proceedAfterReturnFailsTheInterceptor() {
    List<String> log = new ArrayList<>();
    AtomicReference<Interceptor.Next> kept = new AtomicReference<>();
    Interceptor keeping = (event, eventBuilder, next) -> {
      kept.set(next);
      return reply(event, eventBuilder, "ended");
    };
    intercepted(loggingCapability(log), applied("b", keeping))
        .handle(request("hi"), EVENT_BUILDER, DISPATCHER);

    assertThatThrownBy(() -> kept
        .get()
        .proceed())
        .isInstanceOf(IllegalStateException.class)
        .hasMessage(PROCEED_MISUSE_B);
    assertThat(log).isEmpty();
  }

  @Test
  void proceedAfterFailureFailsTheInterceptor() {
    List<String> log = new ArrayList<>();
    AtomicReference<Interceptor.Next> kept = new AtomicReference<>();
    Interceptor keeping = (event, eventBuilder, next) -> {
      kept.set(next);
      throw new IllegalStateException("b failed on event");
    };
    InterceptedCapability intercepted = intercepted(loggingCapability(log),
        applied("b", keeping));
    assertThatThrownBy(() -> intercepted.handle(request("hi"), EVENT_BUILDER, DISPATCHER))
        .hasMessage("b failed on event");

    assertThatThrownBy(() -> kept
        .get()
        .proceed())
        .isInstanceOf(IllegalStateException.class)
        .hasMessage(PROCEED_MISUSE_B);
    assertThat(log).isEmpty();
  }

  @Test
  void interceptorRunsWithItsClassLoaderAndCapabilityWithInvocationClassLoader() {
    ClassLoader invocationLoader = loader("invocation");
    ClassLoader loaderA = loader("a");
    ClassLoader loaderB = loader("b");
    ClassLoader jarLoader = loader("jar");
    Map<String, ClassLoader> seen = new LinkedHashMap<>();
    AtomicReference<ClassLoader> capabilityStep = new AtomicReference<>();
    EventHandler jarCapability = (event, eventBuilder, dispatcher) -> {
      seen.put("capability", contextClassLoader());
      dispatcher.send(event, (error, failed) -> null);
      return event;
    };
    Dispatcher recordingDispatcher = (event, onError) -> {
      seen.put("dispatched", contextClassLoader());
      return CompletableFuture.completedFuture(event);
    };
    EventHandler decorated = new ContextClassLoaderEventHandler(jarCapability, jarLoader);
    EventHandler undecoratedStep = (event, eventBuilder, dispatcher) -> {
      capabilityStep.set(contextClassLoader());
      return decorated.handle(event, eventBuilder, dispatcher);
    };
    InterceptedCapability intercepted = new InterceptedCapability(
        undecoratedStep,
        List.of(
            new AppliedInterceptor("a", recordingLoader("a", seen), loaderA),
            new AppliedInterceptor("b", recordingLoader("b", seen), loaderB)));

    withContextClassLoader(invocationLoader, () -> {
      intercepted.handle(request("hi"), EVENT_BUILDER, recordingDispatcher);
      seen.put("after", contextClassLoader());
    });

    assertThat(seen).containsExactly(
        entry("a before", loaderA),
        entry("b before", loaderB),
        entry("capability", jarLoader),
        entry("dispatched", invocationLoader),
        entry("b after", loaderB),
        entry("a after", loaderA),
        entry("after", invocationLoader));
    assertThat(capabilityStep.get()).isSameAs(invocationLoader);
  }

  @Test
  void proceedOnAnotherThreadRestoresThatThreadsClassLoader() {
    ClassLoader invocationLoader = loader("invocation");
    ClassLoader loaderA = loader("a");
    ClassLoader otherThreadLoader = loader("other thread");
    Map<String, ClassLoader> seen = new LinkedHashMap<>();
    EventHandler capability = (event, eventBuilder, dispatcher) -> {
      seen.put("capability", contextClassLoader());
      return reply(event, eventBuilder, "reply");
    };
    Interceptor proceedingElsewhere = (event, eventBuilder, next) -> {
      try (ExecutorService other = Executors.newSingleThreadExecutor()) {
        Event result = CompletableFuture
            .supplyAsync(() -> {
              Thread
                  .currentThread()
                  .setContextClassLoader(otherThreadLoader);
              Event proceeded = next.proceed();
              seen.put("other thread after", contextClassLoader());
              return proceeded;
            }, other)
            .join();
        seen.put("a after", contextClassLoader());
        return result;
      }
    };
    InterceptedCapability intercepted = new InterceptedCapability(capability, List.of(
        new AppliedInterceptor("a", proceedingElsewhere, loaderA)));

    withContextClassLoader(invocationLoader, () -> {
      assertThat(intercepted
          .handle(request("hi"), EVENT_BUILDER, DISPATCHER)
          .getPayload()).isEqualTo("reply");
      seen.put("after", contextClassLoader());
    });

    assertThat(seen).containsExactly(
        entry("capability", invocationLoader),
        entry("other thread after", otherThreadLoader),
        entry("a after", loaderA),
        entry("after", invocationLoader));
  }

  @Test
  void racingProceedCallsRunTheNextStepOnce() {
    int iterations = 200;
    AtomicInteger capabilityRuns = new AtomicInteger();
    EventHandler capability = (event, eventBuilder, dispatcher) -> {
      capabilityRuns.incrementAndGet();
      return reply(event, eventBuilder, "reply");
    };

    for (int i = 0; i < iterations; i++) {
      List<Object> outcomes = new ArrayList<>();
      Interceptor racing = (event, eventBuilder, next) -> {
        CyclicBarrier start = new CyclicBarrier(2);
        try (ExecutorService racers = Executors.newVirtualThreadPerTaskExecutor()) {
          Future<Object> first = racers.submit(() -> race(start, next));
          Future<Object> second = racers.submit(() -> race(start, next));
          outcomes.add(outcome(first));
          outcomes.add(outcome(second));
        }
        return reply(event, eventBuilder, "raced");
      };

      intercepted(capability, applied("b", racing))
          .handle(request("hi"), EVENT_BUILDER, DISPATCHER);

      assertThat(outcomes)
          .filteredOn(Event.class::isInstance)
          .hasSize(1);
      assertThat(outcomes)
          .filteredOn(IllegalStateException.class::isInstance)
          .singleElement()
          .extracting(failure -> ((Throwable) failure).getMessage())
          .isEqualTo(PROCEED_MISUSE_B);
    }
    assertThat(capabilityRuns.get()).isEqualTo(iterations);
  }

  @Test
  void restoresContextClassLoaderOnFailure() {
    ClassLoader invocationLoader = loader("invocation");
    ClassLoader loaderA = loader("a");
    ClassLoader loaderB = loader("b");
    Map<String, ClassLoader> seen = new LinkedHashMap<>();
    EventHandlingException failure = new EventHandlingException("capability failed");
    EventHandler capability = (event, eventBuilder, dispatcher) -> {
      throw failure;
    };
    Interceptor observingA = (event, eventBuilder, next) -> {
      try {
        return next.proceed();
      } catch (EventHandlingException e) {
        seen.put("a on failure", contextClassLoader());
        throw e;
      }
    };
    Interceptor passingB = (event, eventBuilder, next) -> next.proceed();
    InterceptedCapability intercepted = new InterceptedCapability(capability, List.of(
        new AppliedInterceptor("a", observingA, loaderA),
        new AppliedInterceptor("b", passingB, loaderB)));

    withContextClassLoader(invocationLoader, () -> {
      assertThatThrownBy(() -> intercepted.handle(request("hi"), EVENT_BUILDER, DISPATCHER))
          .isSameAs(failure);
      seen.put("after", contextClassLoader());
    });

    assertThat(seen).containsExactly(
        entry("a on failure", loaderA),
        entry("after", invocationLoader));
  }

  @Test
  void servesConcurrentInvocationsOnVirtualThreads() throws Exception {
    int invocations = 200;
    CountDownLatch allInside = new CountDownLatch(invocations);
    EventHandler capability = (event, eventBuilder, dispatcher) -> {
      allInside.countDown();
      awaitAll(allInside);
      return reply(event, eventBuilder, event.getPayload() + " reply");
    };
    InterceptedCapability intercepted = intercepted(capability,
        applied("a", appending("a")),
        applied("b", appending("b")));

    List<Future<Event>> results = new ArrayList<>();
    try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
      for (int i = 0; i < invocations; i++) {
        Event request = request(String.valueOf(i));
        results.add(executor.submit(() -> intercepted.handle(request, EVENT_BUILDER, DISPATCHER)));
      }
      for (int i = 0; i < invocations; i++) {
        assertThat(results
            .get(i)
            .get(10, TimeUnit.SECONDS)
            .getPayload()).isEqualTo(i + " reply+b+a");
      }
    }
  }

  @Test
  void routerConvertsInterceptorFailureIntoErrorEvent() throws Exception {
    IllegalStateException failure = new IllegalStateException("b failed on result");
    Interceptor failing = (event, eventBuilder, next) -> {
      next.proceed();
      throw failure;
    };
    AtomicReference<Throwable> received = new AtomicReference<>();
    try (EventBob bob = EventBob
        .builder()
        .handler("echo", intercepted(loggingCapability(new ArrayList<>()), applied("b", failing)))
        .eventBuilder(EVENT_BUILDER)
        .build()) {

      Event result = bob
          .processEvent(request("hi"), (error, event) -> {
            received.set(error);
            return null;
          })
          .get(1, TimeUnit.SECONDS);

      assertThat(received.get()).isInstanceOf(CompletionException.class);
      assertThat(received
          .get()
          .getCause()).isSameAs(failure);
      @SuppressWarnings("unchecked")
      Map<String, Object> errorPayload = (Map<String, Object>) result.getPayload();
      assertThat(errorPayload.get("errorMessage"))
          .asString()
          .contains("b failed on result");
    }
  }

  private static InterceptedCapability intercepted(EventHandler capability,
                                                   AppliedInterceptor... interceptors) {
    return new InterceptedCapability(capability, List.of(interceptors));
  }

  private static AppliedInterceptor applied(String name, Interceptor interceptor) {
    return new AppliedInterceptor(name, interceptor, TEST_LOADER);
  }

  private static Event request(String payload) {
    return Event
        .builder()
        .source("caller")
        .target("echo")
        .payload(payload)
        .build();
  }

  private static Event reply(Event event, EventBuilder eventBuilder, Object payload) {
    return eventBuilder
        .response(event)
        .payload(payload)
        .build();
  }

  private static EventHandler loggingCapability(List<String> log) {
    return (event, eventBuilder, dispatcher) -> {
      log.add("capability " + event.getPayload());
      return reply(event, eventBuilder, "reply");
    };
  }

  /**
   * Logs the event and the result or failure, and appends its name to the result's payload.
   */
  private static Interceptor recording(String name, List<String> log) {
    return (event, eventBuilder, next) -> {
      log.add(name + " event " + event.getPayload());
      Event result;
      try {
        result = next.proceed();
      } catch (Throwable t) {
        log.add(name + " failure " + t.getMessage());
        throw t;
      }
      log.add(name + " result " + result.getPayload());
      return result
          .toBuilder()
          .payload(result.getPayload() + "+" + name)
          .build();
    };
  }

  /**
   * Records the result or failure it receives and passes it on unchanged.
   */
  private static Interceptor observing(List<Object> received) {
    return (event, eventBuilder, next) -> {
      Event result;
      try {
        result = next.proceed();
      } catch (Throwable t) {
        received.add(t);
        throw t;
      }
      received.add(result);
      return result;
    };
  }

  private static Interceptor appending(String name) {
    return (event, eventBuilder, next) -> {
      Event result = next.proceed();
      return result
          .toBuilder()
          .payload(result.getPayload() + "+" + name)
          .build();
    };
  }

  private static Interceptor recordingLoader(String name, Map<String, ClassLoader> seen) {
    return (event, eventBuilder, next) -> {
      seen.put(name + " before", contextClassLoader());
      Event result = next.proceed();
      seen.put(name + " after", contextClassLoader());
      return result;
    };
  }

  private static ClassLoader loader(String name) {
    return new ClassLoader(name, TEST_LOADER) {
    };
  }

  private static ClassLoader contextClassLoader() {
    return Thread
        .currentThread()
        .getContextClassLoader();
  }

  private static void withContextClassLoader(ClassLoader classLoader, Runnable action) {
    Thread thread = Thread.currentThread();
    ClassLoader original = thread.getContextClassLoader();
    thread.setContextClassLoader(classLoader);
    try {
      action.run();
    } finally {
      thread.setContextClassLoader(original);
    }
  }

  private static Object race(CyclicBarrier start, Interceptor.Next next) throws Exception {
    start.await(5, TimeUnit.SECONDS);
    try {
      return next.proceed();
    } catch (IllegalStateException e) {
      return e;
    }
  }

  private static Object outcome(Future<Object> future) {
    try {
      return future.get(5, TimeUnit.SECONDS);
    } catch (Exception e) {
      throw new AssertionError("Racing proceed call did not complete", e);
    }
  }

  private static void awaitAll(CountDownLatch latch) {
    try {
      if (!latch.await(10, TimeUnit.SECONDS)) {
        throw new IllegalStateException("Invocations did not run concurrently");
      }
    } catch (InterruptedException e) {
      Thread
          .currentThread()
          .interrupt();
      throw new EventHandlingException("Interrupted while waiting for invocations", e);
    }
  }
}
