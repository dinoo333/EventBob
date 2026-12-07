package io.eventbob.acceptance.capabilities.probeinterceptors;

import io.eventbob.core.InterceptorName;

/**
 * Marking interceptor {@code mark-a}: wraps the result's payload as {@code "a[...]"}.
 */
@InterceptorName("mark-a")
public class AlphaMarkInterceptor extends Marking {

  /**
   * Creates the interceptor.
   */
  public AlphaMarkInterceptor() {
    super("mark-a", "a");
  }
}
