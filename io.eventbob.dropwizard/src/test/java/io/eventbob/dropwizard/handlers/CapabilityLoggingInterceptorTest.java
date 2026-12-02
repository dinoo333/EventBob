package io.eventbob.dropwizard.handlers;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.eventbob.core.Event;
import io.eventbob.core.EventBuilder;
import io.eventbob.core.EventHandler;
import io.eventbob.core.EventHandlingException;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CapabilityLoggingInterceptorTest {

  private static final EventBuilder EVENT_BUILDER = EventBuilder.builder().build();

  private CapabilityLoggingInterceptor interceptor;

  private static Event request() {
    return Event
        .builder()
        .source("client")
        .target("echo")
        .payload("hello")
        .build();
  }

  @BeforeEach
  void setUp() {
    interceptor = new CapabilityLoggingInterceptor();
  }

  @Test
  void shouldPassTheEventToTheRestOfTheChainUnchanged() {
    Event request = request();
    AtomicReference<Event> seenByNext = new AtomicReference<>();
    EventHandler next = (event, eventBuilder, dispatcher) -> {
      seenByNext.set(event);
      return event;
    };

    interceptor.intercept(request, EVENT_BUILDER, null, next);

    assertThat(seenByNext.get()).isSameAs(request);
  }

  @Test
  void shouldReturnTheChainsResponseUnchanged() {
    Event response = Event
        .builder()
        .source("echo")
        .target("client")
        .payload("hello")
        .build();
    EventHandler next = (event, eventBuilder, dispatcher) -> response;

    Event result = interceptor.intercept(request(), EVENT_BUILDER, null, next);

    assertThat(result).isSameAs(response);
  }

  @Test
  void shouldInvokeTheRestOfTheChainExactlyOnce() {
    AtomicReference<Integer> invocations = new AtomicReference<>(0);
    EventHandler next = (event, eventBuilder, dispatcher) -> {
      invocations.updateAndGet(count -> count + 1);
      return event;
    };

    interceptor.intercept(request(), EVENT_BUILDER, null, next);

    assertThat(invocations.get()).isEqualTo(1);
  }

  @Test
  void shouldRethrowFailureFromTheChainUnchanged() {
    EventHandlingException failure = new EventHandlingException("handler exploded");
    EventHandler next = (event, eventBuilder, dispatcher) -> {
      throw failure;
    };

    assertThatThrownBy(() -> interceptor.intercept(request(), EVENT_BUILDER, null, next))
        .isSameAs(failure);
  }

  @Test
  void shouldRethrowAnUncheckedFailureFromTheChainUnchanged() {
    IllegalArgumentException failure = new IllegalArgumentException("bad payload");
    EventHandler next = (event, eventBuilder, dispatcher) -> {
      throw failure;
    };

    assertThatThrownBy(() -> interceptor.intercept(request(), EVENT_BUILDER, null, next))
        .isSameAs(failure);
  }
}
