package io.eventbob.dropwizard.loader;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.eventbob.core.CapabilityInterceptor;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class CapabilityAspectResolverTest {

  private static CapabilityInterceptor stubInterceptor() {
    return (event, eventBuilder, dispatcher, next) -> next.handle(event, eventBuilder, dispatcher);
  }

  @Test
  void shouldResolveEachNameToItsRegisteredInstance() {
    CapabilityInterceptor logging = stubInterceptor();
    CapabilityInterceptor audit = stubInterceptor();
    Map<String, CapabilityInterceptor> registry = new LinkedHashMap<>();
    registry.put("loggingInterceptor", logging);
    registry.put("auditInterceptor", audit);

    List<ResolvedCapabilityAspect> resolved = CapabilityAspectResolver.resolve(
        List.of(new CapabilityAspectDefinition(".*",
            List.of("auditInterceptor", "loggingInterceptor"))),
        registry);

    assertThat(resolved).hasSize(1);
    assertThat(resolved.get(0).namePattern()).isEqualTo(".*");
    assertThat(resolved.get(0).interceptors()).containsExactly(audit, logging);
  }

  @Test
  void shouldPreserveAspectDeclarationOrder() {
    Map<String, CapabilityInterceptor> registry = Map.of("loggingInterceptor", stubInterceptor());

    List<ResolvedCapabilityAspect> resolved = CapabilityAspectResolver.resolve(
        List.of(
            new CapabilityAspectDefinition("echo", List.of("loggingInterceptor")),
            new CapabilityAspectDefinition("upper", List.of()),
            new CapabilityAspectDefinition(".*", List.of("loggingInterceptor"))),
        registry);

    assertThat(resolved)
        .extracting(ResolvedCapabilityAspect::namePattern)
        .containsExactly("echo", "upper", ".*");
  }

  @Test
  void shouldKeepRepeatedNameWithinOneAspectAsRepeatedInstances() {
    CapabilityInterceptor logging = stubInterceptor();
    Map<String, CapabilityInterceptor> registry = Map.of("loggingInterceptor", logging);

    List<ResolvedCapabilityAspect> resolved = CapabilityAspectResolver.resolve(
        List.of(new CapabilityAspectDefinition(".*",
            List.of("loggingInterceptor", "loggingInterceptor", "loggingInterceptor"))),
        registry);

    assertThat(resolved.get(0).interceptors()).containsExactly(logging, logging, logging);
  }

  @Test
  void shouldShareTheSameInstanceAcrossAspects() {
    CapabilityInterceptor logging = stubInterceptor();
    Map<String, CapabilityInterceptor> registry = Map.of("loggingInterceptor", logging);

    List<ResolvedCapabilityAspect> resolved = CapabilityAspectResolver.resolve(
        List.of(
            new CapabilityAspectDefinition("echo", List.of("loggingInterceptor")),
            new CapabilityAspectDefinition("upper", List.of("loggingInterceptor"))),
        registry);

    assertThat(resolved.get(0).interceptors().get(0))
        .isSameAs(resolved.get(1).interceptors().get(0));
  }

  @Test
  void shouldKeepAspectWithNoInterceptors() {
    List<ResolvedCapabilityAspect> resolved = CapabilityAspectResolver.resolve(
        List.of(new CapabilityAspectDefinition("echo", List.of())),
        Map.of());

    assertThat(resolved).hasSize(1);
    assertThat(resolved.get(0).interceptors()).isEmpty();
  }

  @Test
  void shouldResolveNoAspectsFromNoDefinitions() {
    assertThat(CapabilityAspectResolver.resolve(List.of(), Map.of())).isEmpty();
  }

  @Test
  void shouldRejectUnknownInterceptorNameNamingItAndTheKnownNames() {
    Map<String, CapabilityInterceptor> registry = new LinkedHashMap<>();
    registry.put("loggingInterceptor", stubInterceptor());
    registry.put("auditInterceptor", stubInterceptor());

    assertThatThrownBy(() -> CapabilityAspectResolver.resolve(
        List.of(new CapabilityAspectDefinition("echo", List.of("tracingInterceptor"))),
        registry))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("tracingInterceptor")
        .hasMessageContaining("echo")
        .hasMessageContaining("[auditInterceptor, loggingInterceptor]");
  }

  @Test
  void shouldRejectUnknownInterceptorNameAgainstAnEmptyRegistry() {
    assertThatThrownBy(() -> CapabilityAspectResolver.resolve(
        List.of(new CapabilityAspectDefinition(".*", List.of("loggingInterceptor"))),
        Map.of()))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("loggingInterceptor");
  }
}
