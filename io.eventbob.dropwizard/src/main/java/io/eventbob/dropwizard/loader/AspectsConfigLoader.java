package io.eventbob.dropwizard.loader;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.SafeConstructor;
import org.yaml.snakeyaml.error.YAMLException;

/**
 * Reads the {@code capabilities:} section of an aspects configuration file.
 *
 * <p>Only {@code aspects:} → {@code capabilities:} is navigated. Every other top-level key —
 * notably {@code eventBuilder:} and {@code remoteDispatchers:} — is ignored in silence rather
 * than rejected: those sections belong to their own, separately specified behavior and a file
 * declaring them must keep loading cleanly here.
 *
 * <p>Every failure this loader reports is a configuration-time failure, raised before the
 * router is built and therefore before any event can be processed:
 *
 * <ul>
 *   <li>the file cannot be read (including a declared path that does not exist) — reported as
 *       {@link IllegalStateException} wrapping the {@link IOException};</li>
 *   <li>the file is not well-formed YAML — reported as {@link IllegalStateException} wrapping
 *       the YAML library's own exception, which never crosses this class's API;</li>
 *   <li>the YAML parses but is not shaped as this section requires — reported as
 *       {@link IllegalStateException} naming the exact location of the offending value.</li>
 * </ul>
 *
 * <p>Two shapes that might look like errors are deliberately valid. A missing or null
 * {@code capabilities:} key loads as no aspects at all, so a file carrying only other
 * sections is accepted. An aspect declaring an empty interceptor list is kept as declared: it
 * means "nothing runs here", which under first-match-wins is the way to shadow a broader
 * aspect declared after it, and dropping it would silently change which aspect applies.
 *
 * <p>Interceptor names are never de-duplicated. A name declared twice within one aspect stays
 * two entries, because core's weaving applies a repeated interceptor once per occurrence.
 */
public final class AspectsConfigLoader {
  private static final String CAPABILITIES_PATH = "aspects.capabilities";

  private AspectsConfigLoader() {
  }

  /**
   * Loads the capability aspects declared in the aspects configuration file at the given path.
   *
   * <p>The path must already have been established as configured by the caller. This method
   * makes no allowance for an absent file: a path that does not exist is a configuration
   * error and fails here, which is what distinguishes it from the separate state of no path
   * having been configured at all.
   *
   * @param path the aspects configuration file to read (must not be null)
   * @return the declared capability aspects, in declaration order; empty if the file declares
   *         no {@code capabilities:} section
   * @throws IllegalStateException if the file cannot be read, is not well-formed YAML, or its
   *                               {@code capabilities:} section is not shaped as required
   */
  public static List<CapabilityAspectDefinition> loadCapabilityAspects(Path path) {
    Objects.requireNonNull(path, "path must not be null");
    try (InputStream input = Files.newInputStream(path)) {
      return parse(input);
    } catch (IOException e) {
      throw new IllegalStateException(
          "Failed to read aspects configuration '" + path + "': " + e, e);
    }
  }

  /**
   * Parses capability aspects from an already-opened aspects configuration stream.
   *
   * <p>Package-private so parsing can be tested on its own, independently of where the
   * content came from.
   *
   * @param input the aspects configuration content
   * @return the declared capability aspects, in declaration order
   */
  static List<CapabilityAspectDefinition> parse(InputStream input) {
    Object root;
    try {
      root = new Yaml(new SafeConstructor(new LoaderOptions())).load(input);
    } catch (YAMLException e) {
      throw new IllegalStateException("Malformed aspects configuration YAML: " + e.getMessage(), e);
    }

    if (root == null) {
      return List.of();
    }
    Object aspects = asMapping(root, "aspects configuration root").get("aspects");
    if (aspects == null) {
      return List.of();
    }
    Object capabilities = asMapping(aspects, "'aspects'").get("capabilities");
    if (capabilities == null) {
      return List.of();
    }
    if (!(capabilities instanceof List<?> entries)) {
      throw new IllegalStateException("'" + CAPABILITIES_PATH + "' must be a list, but was "
          + describe(capabilities));
    }

    List<CapabilityAspectDefinition> definitions = new ArrayList<>(entries.size());
    for (int index = 0; index < entries.size(); index++) {
      definitions.add(toDefinition(entries.get(index), index));
    }
    return List.copyOf(definitions);
  }

  private static CapabilityAspectDefinition toDefinition(Object entry, int index) {
    String location = "'" + CAPABILITIES_PATH + "[" + index + "]'";
    Map<?, ?> entryMapping = asMapping(entry, location);

    Object name = entryMapping.get("name");
    if (name == null) {
      throw new IllegalStateException(location + " is missing the required 'name' key");
    }
    if (!(name instanceof String namePattern) || namePattern.isBlank()) {
      throw new IllegalStateException(location + " 'name' must be a non-blank string, but was "
          + describe(name));
    }

    Object interceptors = entryMapping.get("interceptors");
    if (interceptors == null) {
      return new CapabilityAspectDefinition(namePattern, List.of());
    }
    if (!(interceptors instanceof List<?> declaredNames)) {
      throw new IllegalStateException(location + " 'interceptors' must be a list, but was "
          + describe(interceptors));
    }

    List<String> interceptorNames = new ArrayList<>(declaredNames.size());
    for (int position = 0; position < declaredNames.size(); position++) {
      Object declaredName = declaredNames.get(position);
      if (!(declaredName instanceof String interceptorName) || interceptorName.isBlank()) {
        throw new IllegalStateException(location + " 'interceptors[" + position
            + "]' must be a non-blank string, but was " + describe(declaredName));
      }
      interceptorNames.add(interceptorName);
    }
    return new CapabilityAspectDefinition(namePattern, interceptorNames);
  }

  private static Map<?, ?> asMapping(Object value, String location) {
    if (!(value instanceof Map<?, ?> mapping)) {
      throw new IllegalStateException(location + " must be a mapping, but was " + describe(value));
    }
    return mapping;
  }

  private static String describe(Object value) {
    if (value == null) {
      return "null";
    }
    return value.getClass().getSimpleName() + " (" + value + ")";
  }
}
