package io.eventbob.dropwizard;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.StreamReadFeature;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.cfg.CoercionAction;
import com.fasterxml.jackson.databind.cfg.CoercionInputShape;
import com.fasterxml.jackson.databind.type.LogicalType;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import io.eventbob.core.AspectsConfiguration;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads the aspects configuration from a YAML file.
 *
 * <p>The file holds one document with one key, {@code aspects}: a list, possibly empty, of
 * aspects in declared order. Each aspect has exactly the keys {@code capabilityNamePattern} (a
 * string) and {@code interceptorNames} (a list of strings, possibly empty):
 * </p>
 *
 * <pre>
 * aspects:
 *   - capabilityNamePattern: "echo|invert"
 *     interceptorNames: [audit, timing]
 * </pre>
 *
 * <p>Reading and parsing are two steps. A file that cannot be read fails with "Cannot read aspects
 * configuration". A document that does not have this shape fails with "Malformed aspects
 * configuration": an empty or null document, a missing, unknown or duplicate key, a null value or
 * list element, a scalar that is not a string where a string is expected, or a second document.
 * {@link AspectsConfiguration} then checks the aspects themselves, such as an invalid
 * capability-name pattern; its exceptions pass through unwrapped.
 * </p>
 */
final class AspectsConfigurationReader {
  private static final ObjectMapper MAPPER = createMapper();

  private AspectsConfigurationReader() {
  }

  /**
   * Reads and checks the aspects configuration at a location.
   *
   * @param location the file path of the aspects configuration
   * @return the aspects configuration
   * @throws IllegalStateException    if the file cannot be read or is malformed
   * @throws IllegalArgumentException if {@link AspectsConfiguration} rejects an aspect
   */
  static AspectsConfiguration read(Path location) {
    byte[] content;
    try {
      content = Files.readAllBytes(location);
    } catch (IOException | SecurityException e) {
      throw new IllegalStateException("Cannot read aspects configuration: " + location, e);
    }
    AspectsDocument document;
    try {
      document = MAPPER.readValue(content, AspectsDocument.class);
    } catch (JsonProcessingException e) {
      throw malformed(location, e.getOriginalMessage(), e);
    } catch (IOException e) {
      throw malformed(location, e.getMessage(), e);
    }
    if (document == null) {
      throw malformed(location, "the document is empty", null);
    }
    List<AspectsConfiguration.Aspect> aspects = new ArrayList<>(document.aspects().size());
    for (AspectEntry entry : document.aspects()) {
      aspects.add(new AspectsConfiguration.Aspect(
          entry.capabilityNamePattern(), entry.interceptorNames()));
    }
    return new AspectsConfiguration(aspects);
  }

  private static IllegalStateException malformed(Path location, String reason, Throwable cause) {
    return new IllegalStateException(
        "Malformed aspects configuration: " + location + ": " + reason, cause);
  }

  /**
   * A strict YAML mapper: unknown, duplicate, missing and null keys, null list elements,
   * non-string scalars where strings are expected, and trailing documents all fail.
   */
  private static ObjectMapper createMapper() {
    YAMLFactory factory = YAMLFactory
        .builder()
        .enable(StreamReadFeature.STRICT_DUPLICATE_DETECTION)
        .build();
    ObjectMapper mapper = new ObjectMapper(factory)
        .enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
        .enable(DeserializationFeature.FAIL_ON_NULL_CREATOR_PROPERTIES)
        .enable(DeserializationFeature.FAIL_ON_MISSING_CREATOR_PROPERTIES)
        .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS);
    mapper.setDefaultSetterInfo(JsonSetter.Value.forContentNulls(Nulls.FAIL));
    mapper
        .coercionConfigFor(LogicalType.Textual)
        .setCoercion(CoercionInputShape.Integer, CoercionAction.Fail)
        .setCoercion(CoercionInputShape.Float, CoercionAction.Fail)
        .setCoercion(CoercionInputShape.Boolean, CoercionAction.Fail);
    return mapper;
  }

  /**
   * The YAML document: the aspects in declared order.
   *
   * @param aspects the aspects
   */
  private record AspectsDocument(List<AspectEntry> aspects) {
  }

  /**
   * One aspect as the YAML document declares it.
   *
   * @param capabilityNamePattern the capability-name pattern
   * @param interceptorNames      the interceptor names, in listed order
   */
  private record AspectEntry(String capabilityNamePattern, List<String> interceptorNames) {
  }
}
