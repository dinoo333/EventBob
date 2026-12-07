package io.eventbob.dropwizard;

import static io.eventbob.core.TestCapabilitiesJars.capabilitiesJar;
import static io.eventbob.core.TestCapabilitiesJars.interceptorSource;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.eventbob.core.AspectsConfiguration;
import io.eventbob.core.Event;
import io.eventbob.core.EventBuilder;
import io.eventbob.core.EventHandler;
import io.eventbob.core.HandlerLoader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class AspectsConfigurationReaderTest {

  /** A built-in capability that responds with its capability name. */
  private static final EventHandler NAMED =
      (event, eventBuilder, dispatcher) -> eventBuilder.response(event)
          .payload(event.getTarget())
          .build();

  @TempDir
  Path tempDir;

  private HandlerLoader loader;

  @AfterEach
  void closeLoader() throws Exception {
    if (loader != null) {
      loader.close();
    }
  }

  @Test
  void readsAspectsInDeclaredOrder() throws Exception {
    Path file = write(
        """
        aspects:
          - capabilityNamePattern: alpha
            interceptorNames: [mark-a, mark-b]
          - capabilityNamePattern: "alpha|beta"
            interceptorNames: [mark-b]
        """);

    Map<String, EventHandler> handlers = load(AspectsConfigurationReader.read(file));

    assertThat(call(handlers, "alpha")).isEqualTo("a:b:alpha");
    assertThat(call(handlers, "beta")).isEqualTo("b:beta");
    assertThat(call(handlers, "gamma")).isEqualTo("gamma");
  }

  @Test
  void emptyAspectListIsNoAspect() throws Exception {
    Path file = write("aspects: []\n");

    Map<String, EventHandler> handlers = load(AspectsConfigurationReader.read(file));

    assertThat(handlers.get("alpha")).isSameAs(NAMED);
    assertThat(handlers.get("beta")).isSameAs(NAMED);
  }

  @Test
  void missingFileCannotBeRead() {
    Path file = tempDir.resolve("missing.yml");

    assertThatThrownBy(() -> AspectsConfigurationReader.read(file))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("Cannot read aspects configuration: " + file)
        .hasCauseInstanceOf(NoSuchFileException.class);
  }

  @Test
  void directoryCannotBeRead() {
    assertThatThrownBy(() -> AspectsConfigurationReader.read(tempDir))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("Cannot read aspects configuration: " + tempDir)
        .hasCauseInstanceOf(IOException.class);
  }

  @Test
  void emptyDocumentIsMalformed() {
    assertMalformed("", "No content to map due to end-of-input");
    assertMalformed("# only a comment\n", "No content to map due to end-of-input");
  }

  @Test
  void nullDocumentIsMalformed() {
    assertMalformed("---\n", "Cannot coerce empty String");
    assertMalformed("~\n", "the document is empty");
  }

  @Test
  void missingKeyIsMalformed() {
    assertMalformed("{}\n", "Missing creator property 'aspects'");
    assertMalformed(
        """
        aspects:
          - capabilityNamePattern: alpha
        """, "Missing creator property 'interceptorNames'");
  }

  @Test
  void unknownKeyIsMalformed() {
    assertMalformed(
        """
        aspects:
          - capabilityNamePattern: alpha
            interceptorNames: [mark-a]
            pattern: alpha
        """, "Unrecognized field \"pattern\"");
    assertMalformed(
        """
        aspects: []
        interceptors: []
        """, "Unrecognized field \"interceptors\"");
  }

  @Test
  void duplicateKeyIsMalformed() {
    assertMalformed(
        """
        aspects:
          - capabilityNamePattern: alpha
            capabilityNamePattern: beta
            interceptorNames: [mark-a]
        """, "Duplicate field 'capabilityNamePattern'");
  }

  @Test
  void secondDocumentIsMalformed() {
    assertMalformed(
        """
        aspects: []
        ---
        aspects: []
        """, "Trailing token");
  }

  @Test
  void nullAspectIsMalformed() {
    assertMalformed("aspects: [~]\n", "Invalid `null` value");
  }

  @Test
  void nullInterceptorNameIsMalformed() {
    assertMalformed(
        """
        aspects:
          - capabilityNamePattern: alpha
            interceptorNames: [mark-a, ~]
        """, "Invalid `null` value");
  }

  @Test
  void nullAspectsIsMalformed() {
    assertMalformed("aspects: ~\n", "Null value for creator property 'aspects'");
  }

  @Test
  void nullPatternIsMalformed() {
    assertMalformed(
        """
        aspects:
          - capabilityNamePattern: ~
            interceptorNames: [mark-a]
        """, "Null value for creator property 'capabilityNamePattern'");
  }

  @Test
  void nullInterceptorNamesIsMalformed() {
    assertMalformed(
        """
        aspects:
          - capabilityNamePattern: alpha
            interceptorNames: ~
        """, "Null value for creator property 'interceptorNames'");
  }

  @Test
  void nonTextScalarIsMalformed() {
    assertMalformed(
        """
        aspects:
          - capabilityNamePattern: 1
            interceptorNames: []
        """, "Cannot coerce Integer value");
    assertMalformed(
        """
        aspects:
          - capabilityNamePattern: alpha
            interceptorNames: [2]
        """, "Cannot coerce Integer value");
    assertMalformed(
        """
        aspects:
          - capabilityNamePattern: alpha
            interceptorNames: [true]
        """, "Cannot coerce Boolean value");
    assertMalformed(
        """
        aspects:
          - capabilityNamePattern: 1.5
            interceptorNames: []
        """, "Cannot coerce Float value");
  }

  @Test
  void invalidPatternReportsAspect() {
    Path file = write(
        """
        aspects:
          - capabilityNamePattern: alpha
            interceptorNames: []
          - capabilityNamePattern: "("
            interceptorNames: []
        """);

    assertThatThrownBy(() -> AspectsConfigurationReader.read(file))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("Invalid capability-name pattern in aspect 2: (");
  }

  // --- helpers ---

  private void assertMalformed(String yaml, String reason) {
    Path file = write(yaml);

    assertThatThrownBy(() -> AspectsConfigurationReader.read(file))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageStartingWith("Malformed aspects configuration: " + file + ": ")
        .hasMessageContaining(reason);
  }

  private Path write(String yaml) {
    try {
      Path file = Files.createTempFile(tempDir, "aspects", ".yml");
      return Files.writeString(file, yaml, StandardCharsets.UTF_8);
    } catch (IOException e) {
      throw new IllegalStateException(e);
    }
  }

  /**
   * Loads the built-in capabilities alpha, beta and gamma with a JAR of the interceptors mark-a
   * and mark-b, each of which prefixes the next step's payload with its letter.
   */
  private Map<String, EventHandler> load(AspectsConfiguration aspects) throws Exception {
    Path interceptorJar = capabilitiesJar(tempDir, "marks.jar", Map.of(
        "fxrdw.MarkA", interceptorSource("fxrdw.MarkA",
            "@io.eventbob.core.InterceptorName(\"mark-a\")", "",
            "\"a:\" + next.proceed().getPayload()"),
        "fxrdw.MarkB", interceptorSource("fxrdw.MarkB",
            "@io.eventbob.core.InterceptorName(\"mark-b\")", "",
            "\"b:\" + next.proceed().getPayload()")));
    loader = HandlerLoader.jarLoader(List.of(interceptorJar), aspects,
        Map.of("alpha", NAMED, "beta", NAMED, "gamma", NAMED));
    return loader.loadHandlers();
  }

  private static Object call(Map<String, EventHandler> handlers, String capability) {
    Event request = Event.builder().source("test").target(capability).build();
    return handlers
        .get(capability)
        .handle(request, EventBuilder.builder().build(), null)
        .getPayload();
  }
}
