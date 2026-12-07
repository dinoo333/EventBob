package io.eventbob.core;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.BiFunction;

/**
 * Dispatcher is responsible for sending events while within event handlers.
 * It abstracts away the underlying transport mechanism (e.g., HTTP, gRPC, message queues)
 * and provides a simple API for event emission.
 */
public interface Dispatcher {
  /**
   * Sends an event and waits for a response.
   *
   * <p>This is used for request-response interactions where the sender expects a reply.
   *
   * @param event The event to send.
   * @return The result of processing the event, wrapped as a completable future.
   */
  CompletableFuture<Event> send(Event event, BiFunction<Throwable, Event, Event> onError);

  /**
   * Sends an event and waits for a response, with a timeout.
   *
   * <p>This is used for request-response interactions where the sender expects a reply, but
   * wants to
   * avoid waiting indefinitely.
   *
   * <p>Through the router, a failure of the called handler does not raise here: the router applies
   * {@code onError}, and this method returns the resulting error event.
   * </p>
   *
   * @param event         The event to send.
   * @param timeoutMillis The maximum time to wait for a response, in milliseconds.
   * @return The result of processing the event.
   * @throws EventHandlingException If the timeout is reached, with the {@code TimeoutException} as
   *         cause; if the waiting thread is interrupted, with the {@code InterruptedException} as
   *         cause; or if the future completes exceptionally, with that failure as cause, as
   *         through the router when {@code onError} itself throws.
   */
  default Event send(Event event, BiFunction<Throwable, Event, Event> onError, long timeoutMillis) {
    try {
      return send(event, onError).get(timeoutMillis, TimeUnit.MILLISECONDS);
    } catch (InterruptedException e) {
      Thread
          .currentThread()
          .interrupt();
      throw new EventHandlingException("Interrupted while sending event", e);
    } catch (java.util.concurrent.ExecutionException e) {
      throw new EventHandlingException("Failed to send event", e.getCause());
    } catch (java.util.concurrent.TimeoutException e) {
      throw new EventHandlingException("Timeout waiting for response", e);
    }
  }
}
