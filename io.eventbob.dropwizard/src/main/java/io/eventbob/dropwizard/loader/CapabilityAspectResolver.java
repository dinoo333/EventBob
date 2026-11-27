package io.eventbob.dropwizard.loader;

import io.eventbob.core.CapabilityInterceptor;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeSet;

/**
 * Resolves the interceptor names declared by capability aspects against a name-to-instance
 * registry.
 *
 * <p>Resolution is a pure function: the declarations and the registry go in, resolved aspects
 * come out, and nothing else is read or written. The registry holds shared interceptor
 * instances, so an interceptor named by several aspects — or named twice by one aspect — is
 * the same object each time.
 *
 * <p>Order is preserved and nothing is de-duplicated, at either level. Aspects come out in
 * the order they were declared, which is the order first-match-wins evaluates them in, and
 * each aspect's interceptors come out in the order that aspect declared them, including any
 * repeated name, which core's weaving applies once per occurrence.
 *
 * <p>A name with no registry entry is a configuration error and fails here, before the router
 * is built. It is never skipped with a warning: skipping would leave a capability running
 * without behavior an operator declared for it, and the only evidence would be a log line.
 */
public final class CapabilityAspectResolver {

  private CapabilityAspectResolver() {
  }

  /**
   * Resolves each declared interceptor name to its registered instance.
   *
   * @param definitions the declared capability aspects, in declaration order (must not be
   *                    null)
   * @param registry    the name-to-instance interceptor registry (must not be null)
   * @return the resolved aspects, in declaration order, each holding its own interceptors in
   *         declared order
   * @throws IllegalStateException if any declared interceptor name has no registry entry
   */
  public static List<ResolvedCapabilityAspect> resolve(
      List<CapabilityAspectDefinition> definitions,
      Map<String, CapabilityInterceptor> registry) {
    Objects.requireNonNull(definitions, "definitions must not be null");
    Objects.requireNonNull(registry, "registry must not be null");

    List<ResolvedCapabilityAspect> resolved = new ArrayList<>(definitions.size());
    for (CapabilityAspectDefinition definition : definitions) {
      List<CapabilityInterceptor> interceptors =
          new ArrayList<>(definition.interceptorNames().size());
      for (String interceptorName : definition.interceptorNames()) {
        CapabilityInterceptor interceptor = registry.get(interceptorName);
        if (interceptor == null) {
          throw new IllegalStateException("Unknown interceptor '" + interceptorName
              + "' declared by aspect '" + definition.namePattern() + "'; known interceptors: "
              + new TreeSet<>(registry.keySet()));
        }
        interceptors.add(interceptor);
      }
      resolved.add(new ResolvedCapabilityAspect(definition.namePattern(), interceptors));
    }
    return List.copyOf(resolved);
  }
}
