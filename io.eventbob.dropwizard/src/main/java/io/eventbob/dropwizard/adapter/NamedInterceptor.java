package io.eventbob.dropwizard.adapter;

import io.eventbob.core.CapabilityInterceptor;
import java.util.Objects;

/**
 * An application-supplied interceptor together with the name an aspects configuration file
 * refers to it by.
 *
 * <p>Core interceptors carry no name or identity of their own — see
 * {@link CapabilityInterceptor} — because under first-match-wins only the selected aspect's
 * own list is ever read, so there is nothing to identify an interceptor against at
 * invocation time. A configuration file, however, can only refer to an interceptor by name,
 * so this record carries that name alongside the instance for exactly as long as it takes
 * the wiring configuration to build its name-to-instance registry. The name never travels
 * into {@code EventBob}.
 *
 * <p>A microlith application contributes one of these per interceptor it wants to make
 * referenceable from configuration. Names must be unique across all contributed
 * interceptors and must not collide with a framework-shipped name; a collision is a
 * configuration error, never a silent override.
 *
 * @param name        the name an aspects configuration file refers to this interceptor by
 *                    (must not be null or blank)
 * @param interceptor the interceptor instance (must not be null)
 */
public record NamedInterceptor(String name, CapabilityInterceptor interceptor) {
  /**
   * Creates a named interceptor with validation.
   *
   * @param name        the configuration-visible interceptor name
   * @param interceptor the interceptor instance
   * @throws IllegalArgumentException if the name is null or blank
   * @throws NullPointerException     if the interceptor is null
   */
  public NamedInterceptor {
    if (name == null || name.isBlank()) {
      throw new IllegalArgumentException("Interceptor name must not be null or blank");
    }
    Objects.requireNonNull(interceptor, "interceptor must not be null");
  }
}
