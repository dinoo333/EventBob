package io.eventbob.acceptance.capabilities.probeinterceptors;

import io.eventbob.core.InterceptorName;

/**
 * Marking interceptor {@code mark-b}: wraps the result's payload as {@code "b[...]"}.
 */
@InterceptorName("mark-b")
public class BetaMarkInterceptor extends Marking {

  /**
   * Creates the interceptor.
   */
  public BetaMarkInterceptor() {
    super("mark-b", "b");
  }
}
