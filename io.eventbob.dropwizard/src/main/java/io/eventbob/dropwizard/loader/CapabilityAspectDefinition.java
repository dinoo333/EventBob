package io.eventbob.dropwizard.loader;

import java.util.List;
import java.util.Objects;

/**
 * One capability aspect exactly as declared in the {@code capabilities:} section of an
 * aspects configuration file, before any interceptor name has been resolved.
 *
 * <p>The capability-name pattern is kept as the raw string it was written as and is
 * deliberately never compiled here: compilation belongs to
 * {@code EventBob.Builder#capabilityAspect}, so a malformed pattern surfaces as the
 * {@link java.util.regex.PatternSyntaxException} it is, at the one place that registers it.
 *
 * <p>The interceptor name list is kept exactly as declared, in order, with no
 * de-duplication: a name declared twice stays two entries and is therefore applied twice,
 * which is the behavior core's weaving already specifies for repeated interceptors.
 *
 * @param namePattern      the raw, uncompiled capability-name pattern (must not be blank)
 * @param interceptorNames the declared interceptor names, in order; may be empty, must not
 *                         contain null or blank entries
 */
public record CapabilityAspectDefinition(String namePattern, List<String> interceptorNames) {
  /**
   * Creates a capability aspect definition with validation.
   *
   * @param namePattern      the raw capability-name pattern
   * @param interceptorNames the declared interceptor names, in order
   * @throws IllegalArgumentException if the pattern is null/blank, the name list is null, or
   *                                  any name is null or blank
   */
  public CapabilityAspectDefinition {
    if (namePattern == null || namePattern.isBlank()) {
      throw new IllegalArgumentException("Aspect name pattern must not be null or blank");
    }
    Objects.requireNonNull(interceptorNames, "interceptorNames must not be null");
    for (String interceptorName : interceptorNames) {
      if (interceptorName == null || interceptorName.isBlank()) {
        throw new IllegalArgumentException("Interceptor name must not be null or blank "
            + "(aspect '" + namePattern + "')");
      }
    }
    interceptorNames = List.copyOf(interceptorNames);
  }
}
