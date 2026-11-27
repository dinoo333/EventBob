package io.eventbob.dropwizard.loader;

import io.eventbob.core.CapabilityInterceptor;
import java.util.List;
import java.util.Objects;

/**
 * A capability aspect whose declared interceptor names have been resolved to instances,
 * ready to be registered with the router.
 *
 * <p>This type exists so resolution can be expressed as a pure function with a value type
 * on both sides — a list of definitions and a registry in, a list of resolved aspects out —
 * and therefore unit-tested against a plain registry map with no builder involved. It is not
 * a stand-in for core's own aspect record: {@code EventBob.Builder#capabilityAspect} already
 * accepts a pattern and an interceptor list directly, so nothing about core's visibility
 * required a type here.
 *
 * <p>The pattern is still the raw, uncompiled string, and the interceptor list is still in
 * declared order with repeated entries intact.
 *
 * @param namePattern  the raw, uncompiled capability-name pattern (must not be blank)
 * @param interceptors the resolved interceptors, in declared order; may be empty, must not
 *                     contain null entries
 */
public record ResolvedCapabilityAspect(String namePattern,
                                       List<CapabilityInterceptor> interceptors) {
  /**
   * Creates a resolved capability aspect with validation.
   *
   * @param namePattern  the raw capability-name pattern
   * @param interceptors the resolved interceptors, in declared order
   * @throws IllegalArgumentException if the pattern is null/blank, the interceptor list is
   *                                  null, or any interceptor is null
   */
  public ResolvedCapabilityAspect {
    if (namePattern == null || namePattern.isBlank()) {
      throw new IllegalArgumentException("Aspect name pattern must not be null or blank");
    }
    Objects.requireNonNull(interceptors, "interceptors must not be null");
    for (CapabilityInterceptor interceptor : interceptors) {
      if (interceptor == null) {
        throw new IllegalArgumentException("Interceptor must not be null "
            + "(aspect '" + namePattern + "')");
      }
    }
    interceptors = List.copyOf(interceptors);
  }
}
