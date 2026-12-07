package io.eventbob.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

/**
 * The aspects of a microlith, in declared order.
 *
 * <p>An aspect pairs a capability-name pattern with an ordered list of interceptor names. A
 * pattern is a {@link java.util.regex.Pattern} that must match the whole capability name. It is
 * case-sensitive unless the pattern sets its own flags, such as {@code (?i)}. For a capability
 * name, the first aspect whose pattern matches is selected, and exactly its interceptors apply.
 * An aspect with an empty list is still selected, so no interceptor applies to the names it
 * matches. When no aspect matches, the capability is not intercepted.
 * </p>
 *
 * <p>The constructor checks the aspects in order and fails at the first fault; its message names
 * that aspect by its 1-based position. It compiles every pattern once.
 * </p>
 */
public final class AspectsConfiguration {
  private static final AspectsConfiguration EMPTY = new AspectsConfiguration(List.of());

  private final List<CompiledAspect> aspects;

  /**
   * Checks the aspects in order, failing at the first fault, and keeps them in the given order.
   *
   * @param aspects the aspects, in declared order
   * @throws NullPointerException     if {@code aspects} is null
   * @throws IllegalArgumentException if an aspect is null, its capability-name pattern is null,
   *         blank or invalid, its interceptor-name list is null, it lists a null or blank
   *         interceptor name, or it lists an interceptor name twice
   */
  public AspectsConfiguration(List<Aspect> aspects) {
    Objects.requireNonNull(aspects, "aspects");
    List<CompiledAspect> compiled = new ArrayList<>(aspects.size());
    int number = 0;
    for (Aspect aspect : aspects) {
      number++;
      compiled.add(compile(number, aspect));
    }
    this.aspects = List.copyOf(compiled);
  }

  /**
   * The configuration with no aspect: no capability is intercepted.
   *
   * @return the empty configuration
   */
  public static AspectsConfiguration empty() {
    return EMPTY;
  }

  /**
   * Selects the interceptor names for a capability name.
   *
   * @param capabilityName the capability name
   * @return the selected aspect's interceptor names in listed order, possibly empty; or empty
   *         when no aspect matches the whole capability name
   */
  Optional<List<String>> interceptorNamesFor(String capabilityName) {
    Objects.requireNonNull(capabilityName, "capabilityName");
    for (CompiledAspect aspect : aspects) {
      if (aspect.pattern().matcher(capabilityName).matches()) {
        return Optional.of(aspect.interceptorNames());
      }
    }
    return Optional.empty();
  }

  /**
   * Checks that every interceptor name an aspect lists is known, in declared order.
   *
   * @param knownNames the names of the loaded interceptors
   * @throws IllegalStateException at the first aspect that lists an unknown interceptor name
   */
  void requireKnownInterceptorNames(Set<String> knownNames) {
    int number = 0;
    for (CompiledAspect aspect : aspects) {
      number++;
      for (String name : aspect.interceptorNames()) {
        if (!knownNames.contains(name)) {
          throw new IllegalStateException(
              "Aspect " + number + " lists unknown interceptor name: " + name);
        }
      }
    }
  }

  /**
   * Returns every interceptor name some aspect lists.
   *
   * @return the listed interceptor names
   */
  Set<String> listedInterceptorNames() {
    Set<String> listed = new HashSet<>();
    for (CompiledAspect aspect : aspects) {
      listed.addAll(aspect.interceptorNames());
    }
    return listed;
  }

  private static CompiledAspect compile(int number, Aspect aspect) {
    if (aspect == null) {
      throw new IllegalArgumentException("Aspect " + number + " is null");
    }
    Pattern pattern = compilePattern(number, aspect.capabilityNamePattern());
    List<String> names = aspect.interceptorNames();
    if (names == null) {
      throw new IllegalArgumentException("Aspect " + number + " has no interceptor-name list");
    }
    Set<String> seen = new HashSet<>();
    for (String name : names) {
      if (name == null || name.isBlank()) {
        throw new IllegalArgumentException(
            "Aspect " + number + " lists a blank interceptor name");
      }
      if (!seen.add(name)) {
        throw new IllegalArgumentException(
            "Aspect " + number + " lists interceptor name twice: " + name);
      }
    }
    return new CompiledAspect(pattern, List.copyOf(names));
  }

  private static Pattern compilePattern(int number, String capabilityNamePattern) {
    String message = "Invalid capability-name pattern in aspect " + number + ": "
        + capabilityNamePattern;
    if (capabilityNamePattern == null || capabilityNamePattern.isBlank()) {
      throw new IllegalArgumentException(message);
    }
    try {
      return Pattern.compile(capabilityNamePattern);
    } catch (PatternSyntaxException e) {
      throw new IllegalArgumentException(message, e);
    }
  }

  private record CompiledAspect(Pattern pattern, List<String> interceptorNames) {
  }

  /**
   * One aspect as declared: a capability-name pattern and the interceptor names it applies, in
   * listed order.
   *
   * <p>The record does not check its values; {@link AspectsConfiguration} does, so its messages
   * can name the aspect's position. The interceptor-name list is copied and cannot be modified.
   * </p>
   *
   * @param capabilityNamePattern the capability-name pattern
   * @param interceptorNames      the interceptor names, in listed order
   */
  public record Aspect(String capabilityNamePattern, List<String> interceptorNames) {
    /**
     * Copies the interceptor-name list.
     */
    public Aspect {
      if (interceptorNames != null) {
        interceptorNames = Collections.unmodifiableList(new ArrayList<>(interceptorNames));
      }
    }
  }
}
