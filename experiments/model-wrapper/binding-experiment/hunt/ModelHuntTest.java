package io.eventbob.core;

import static io.eventbob.core.TestCapabilitiesJars.capabilitiesJar;
import static io.eventbob.core.TestCapabilitiesJars.handlerSource;
import static io.eventbob.core.TestCapabilitiesJars.interceptorSource;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Hunt fixtures of the binding experiment. They assert nothing: the model judges the run.
 * Every class here can be created, so a loader that wrongly goes on does instantiate it.
 */
class ModelHuntTest {
  @TempDir
  Path tempDir;

  @Test
  void creatableClassClaimsBuiltInName() {
    Path jar = capabilitiesJar(tempDir, "claims.jar", Map.of(
        "hunt1.Claims", capability("hunt1.Claims", "healthcheck")));
    EventHandler healthcheck = (event, eventBuilder, dispatcher) -> event;
    run(Map.of("healthcheck", healthcheck), jar);
  }

  @Test
  void twoCreatableInterceptorsOfOneJarShareAName() {
    Path jar = capabilitiesJar(tempDir, "two-interceptors.jar", Map.of(
        "hunt2.First", interceptor("hunt2.First", "dup"),
        "hunt2.Second", interceptor("hunt2.Second", "dup")));
    run(Map.of(), jar);
  }

  @Test
  void twoCreatableClassesOfOneJarShareACapabilityName() {
    Path jar = capabilitiesJar(tempDir, "two-capabilities.jar", Map.of(
        "hunt3.First", capability("hunt3.First", "dup"),
        "hunt3.Second", capability("hunt3.Second", "dup")));
    run(Map.of(), jar);
  }

  @Test
  void sameJarOfACreatableClassListedTwice() {
    Path jar = capabilitiesJar(tempDir, "twice.jar", Map.of(
        "hunt4.Only", capability("hunt4.Only", "only")));
    run(Map.of(), jar, jar);
  }

  private static void run(Map<String, EventHandler> builtIns, Path... jars) {
    try (HandlerLoader loader =
             HandlerLoader.jarLoader(List.of(jars), AspectsConfiguration.empty(), builtIns)) {
      loader.loadHandlers();
    } catch (Exception expectedOrNot) {
      // The model judges the run, not this test.
    }
  }

  private static String capability(String className, String name) {
    return handlerSource(className, "@io.eventbob.core.Capability(\"" + name + "\")", "", "\"x\"");
  }

  private static String interceptor(String className, String name) {
    return interceptorSource(className, "@io.eventbob.core.InterceptorName(\"" + name + "\")", "",
        "\"x\"");
  }
}
