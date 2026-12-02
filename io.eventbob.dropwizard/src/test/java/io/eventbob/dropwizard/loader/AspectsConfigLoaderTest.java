package io.eventbob.dropwizard.loader;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class AspectsConfigLoaderTest {

  private static List<CapabilityAspectDefinition> parse(String yaml) {
    InputStream input = new ByteArrayInputStream(yaml.getBytes(StandardCharsets.UTF_8));
    return AspectsConfigLoader.parse(input);
  }

  @Test
  void shouldLoadDeclaredAspectsInDeclarationOrder() {
    List<CapabilityAspectDefinition> definitions = parse(
        """
        aspects:
          capabilities:
            - name: "echo"
              interceptors:
              - capabilityLoggingInterceptor
            - name: ".*"
              interceptors:
              - auditInterceptor
              - capabilityLoggingInterceptor
        """);

    assertThat(definitions).hasSize(2);
    assertThat(definitions.get(0).namePattern()).isEqualTo("echo");
    assertThat(definitions.get(0).interceptorNames())
        .containsExactly("capabilityLoggingInterceptor");
    assertThat(definitions.get(1).namePattern()).isEqualTo(".*");
    assertThat(definitions.get(1).interceptorNames())
        .containsExactly("auditInterceptor", "capabilityLoggingInterceptor");
  }

  @Test
  void shouldKeepRepeatedInterceptorNameAsSeparateEntries() {
    List<CapabilityAspectDefinition> definitions = parse(
        """
        aspects:
          capabilities:
            - name: ".*"
              interceptors:
              - capabilityLoggingInterceptor
              - auditInterceptor
              - capabilityLoggingInterceptor
        """);

    assertThat(definitions.get(0).interceptorNames()).containsExactly(
        "capabilityLoggingInterceptor", "auditInterceptor", "capabilityLoggingInterceptor");
  }

  @Test
  void shouldKeepAspectDeclaringAnEmptyInterceptorList() {
    List<CapabilityAspectDefinition> definitions = parse(
        """
        aspects:
          capabilities:
            - name: "echo"
              interceptors: []
            - name: ".*"
              interceptors:
              - capabilityLoggingInterceptor
        """);

    assertThat(definitions).hasSize(2);
    assertThat(definitions.get(0).namePattern()).isEqualTo("echo");
    assertThat(definitions.get(0).interceptorNames()).isEmpty();
  }

  @Test
  void shouldKeepAspectOmittingTheInterceptorsKey() {
    List<CapabilityAspectDefinition> definitions = parse(
        """
        aspects:
          capabilities:
            - name: "echo"
            - name: ".*"
              interceptors:
              - capabilityLoggingInterceptor
        """);

    assertThat(definitions).hasSize(2);
    assertThat(definitions.get(0).interceptorNames()).isEmpty();
  }

  @Test
  void shouldIgnoreSectionsBelongingToOtherAspectKinds() {
    List<CapabilityAspectDefinition> definitions = parse(
        """
        aspects:
          capabilities:
            - name: ".*"
              interceptors:
              - capabilityLoggingInterceptor
          eventBuilder:
            - from: ".*"
              to: ".*"
              requestPolicies:
              - correlationPropagationPolicy
          remoteDispatchers:
            - from: ".*"
              to: ".*"
              transport: http
        unrelatedTopLevelKey: 42
        """);

    assertThat(definitions).hasSize(1);
    assertThat(definitions.get(0).namePattern()).isEqualTo(".*");
  }

  @Test
  void shouldLoadNoAspectsWhenAspectsKeyIsMissing() {
    assertThat(parse(
        """
        eventBuilder:
          - from: ".*"
            to: ".*"
        """)).isEmpty();
  }

  @Test
  void shouldLoadNoAspectsWhenCapabilitiesKeyIsAbsent() {
    assertThat(parse(
        """
        aspects:
          eventBuilder:
            - from: ".*"
              to: ".*"
        """)).isEmpty();
  }

  @Test
  void shouldLoadNoAspectsWhenCapabilitiesKeyIsNull() {
    assertThat(parse(
        """
        aspects:
          capabilities:
        """)).isEmpty();
  }

  @Test
  void shouldLoadNoAspectsWhenCapabilitiesListIsEmpty() {
    assertThat(parse(
        """
        aspects:
          capabilities: []
        """)).isEmpty();
  }

  @Test
  void shouldLoadNoAspectsFromAnEmptyDocument() {
    assertThat(parse("")).isEmpty();
  }

  @Test
  void shouldNotCompileTheCapabilityNamePattern() {
    List<CapabilityAspectDefinition> definitions = parse(
        """
        aspects:
          capabilities:
            - name: "[unclosed-character-class"
              interceptors: []
        """);

    assertThat(definitions.get(0).namePattern()).isEqualTo("[unclosed-character-class");
  }

  @Test
  void shouldRejectEntryMissingTheNameKey() {
    assertThatThrownBy(() -> parse(
        """
        aspects:
          capabilities:
            - interceptors:
              - capabilityLoggingInterceptor
        """))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("aspects.capabilities[0]")
        .hasMessageContaining("'name'");
  }

  @Test
  void shouldRejectNonStringName() {
    assertThatThrownBy(() -> parse(
        """
        aspects:
          capabilities:
            - name: 42
              interceptors: []
        """))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("aspects.capabilities[0]")
        .hasMessageContaining("'name'");
  }

  @Test
  void shouldRejectNonStringInterceptorListElement() {
    assertThatThrownBy(() -> parse(
        """
        aspects:
          capabilities:
            - name: ".*"
              interceptors:
              - capabilityLoggingInterceptor
              - 42
        """))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("aspects.capabilities[0]")
        .hasMessageContaining("'interceptors[1]'");
  }

  @Test
  void shouldRejectCapabilitiesThatIsNotList() {
    assertThatThrownBy(() -> parse(
        """
        aspects:
          capabilities:
            name: ".*"
        """))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("aspects.capabilities")
        .hasMessageContaining("must be a list");
  }

  @Test
  void shouldRejectEntryThatIsNotMapping() {
    assertThatThrownBy(() -> parse(
        """
        aspects:
          capabilities:
            - justAString
        """))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("aspects.capabilities[0]")
        .hasMessageContaining("must be a mapping");
  }

  @Test
  void shouldRejectInterceptorsThatIsNotList() {
    assertThatThrownBy(() -> parse(
        """
        aspects:
          capabilities:
            - name: ".*"
              interceptors: capabilityLoggingInterceptor
        """))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("'interceptors'")
        .hasMessageContaining("must be a list");
  }

  @Test
  void shouldRejectMalformedYamlWithoutLeakingTheYamlLibrarysException() {
    assertThatThrownBy(() -> parse(
        """
        aspects:
          capabilities: [ unclosed
        """))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("Malformed aspects configuration YAML");
  }

  @Test
  void shouldLoadAspectsFromFileOnDisk(@TempDir Path tempDir) throws Exception {
    Path aspectsFile = tempDir.resolve("aspects.yml");
    Files.writeString(aspectsFile,
        """
        aspects:
          capabilities:
            - name: ".*"
              interceptors:
              - capabilityLoggingInterceptor
        """);

    List<CapabilityAspectDefinition> definitions =
        AspectsConfigLoader.loadCapabilityAspects(aspectsFile);

    assertThat(definitions).hasSize(1);
    assertThat(definitions.get(0).interceptorNames())
        .containsExactly("capabilityLoggingInterceptor");
  }

  @Test
  void shouldFailWhenTheConfiguredFileDoesNotExist(@TempDir Path tempDir) {
    Path missing = tempDir.resolve("typo-in-the-filename.yml");

    assertThatThrownBy(() -> AspectsConfigLoader.loadCapabilityAspects(missing))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("typo-in-the-filename.yml")
        .hasCauseInstanceOf(NoSuchFileException.class);
  }
}
