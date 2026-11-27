package io.eventbob.spring;

import io.eventbob.core.Capability;
import io.eventbob.core.CapabilityInterceptor;
import io.eventbob.core.EventBob;
import io.eventbob.core.EventBuilder;
import io.eventbob.core.EventHandler;
import io.eventbob.core.HandlerLifecycle;
import io.eventbob.core.HandlerLoader;
import io.eventbob.core.LifecycleContext;
import io.eventbob.spring.adapter.NamedInterceptor;
import io.eventbob.spring.adapter.RemoteCapability;
import io.eventbob.spring.handlers.CapabilityLoggingInterceptor;
import io.eventbob.spring.handlers.HealthcheckHandler;
import io.eventbob.spring.loader.AspectsConfigLoader;
import io.eventbob.spring.loader.CapabilityAspectDefinition;
import io.eventbob.spring.loader.CapabilityAspectResolver;
import io.eventbob.spring.loader.RemoteHandlerLoader;
import io.eventbob.spring.loader.ResolvedCapabilityAspect;
import jakarta.annotation.PreDestroy;
import java.net.http.HttpClient;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Spring configuration for EventBob and its handlers.
 *
 * <p>This configuration supports three handler registration paths:
 * </p>
 *
 * <ul>
 *   <li><b>Inline lifecycles</b> — {@code HandlerLifecycle} beans declared in the
 *       application context; initialized directly without classloader isolation.
 *       Use this when the lifecycle class lives in the same JVM as the microlith.</li>
 *   <li><b>JAR-based lifecycles</b> — handler JARs loaded via {@code handlerJarPaths};
 *       each JAR is loaded in an isolated {@code URLClassLoader}. Use this when
 *       shipping handler JARs as separate deployment artifacts.</li>
 *   <li><b>Remote handlers</b> — capabilities delegated to remote microliths via HTTP.</li>
 * </ul>
 *
 * <p>All three paths are optional. Concrete applications provide whichever beans apply:
 * </p>
 *
 * <ul>
 *   <li>{@code List<HandlerLifecycle>} bean — inline lifecycle handlers</li>
 *   <li>{@code List<Path> handlerJarPaths} bean — JAR-based handlers</li>
 *   <li>{@code List<RemoteCapability>} bean — remote handlers</li>
 * </ul>
 *
 * <p>Independently of handlers, capability aspects can be attached from an aspects
 * configuration file named by the {@code eventbob.aspects.config} property. The interceptor
 * names that file declares resolve against a single flat registry, merged from the
 * interceptors this library ships and any {@code List<NamedInterceptor>} the application
 * contributes.
 * </p>
 */
@Configuration
public class EventBobConfig {
  private static final Logger logger = LoggerFactory.getLogger(EventBobConfig.class);
  private static final String LOGGING_INTERCEPTOR_NAME = "capabilityLoggingInterceptor";

  private final List<Path> handlerJarPaths;
  private final List<HandlerLifecycle> inlineLifecycles;
  private final List<RemoteCapability> remoteCapabilities;
  private final String aspectsConfigPath;
  private final List<NamedInterceptor> applicationInterceptors;

  /**
   * Create EventBob configuration with specified handler sources.
   *
   * <p>All parameters are optional. Pass {@code null} (or omit the bean) for any
   * source that does not apply to the current deployment.
   * </p>
   *
   * <p>{@code aspectsConfigPath} is taken from the {@code eventbob.aspects.config} property
   * and is blank when that property is not set. Blank means no aspects configuration was
   * requested at all, which is a different state from a path that was requested but cannot
   * be read — see {@link #eventBob(HealthcheckHandler, HttpClient)}.
   * </p>
   *
   * @param handlerJarPaths         paths to handler JAR files to load (optional)
   * @param inlineLifecycles        lifecycle beans declared in this application context
   *                                (optional)
   * @param remoteCapabilities      remote capability endpoints (optional)
   * @param aspectsConfigPath       path to the aspects configuration file; blank when none is
   *                                configured (optional)
   * @param applicationInterceptors interceptors the application makes referenceable by name
   *                                from the aspects configuration file (optional)
   */
  public EventBobConfig(
      @Autowired(required = false) List<Path> handlerJarPaths,
      @Autowired(required = false) List<HandlerLifecycle> inlineLifecycles,
      @Autowired(required = false) List<RemoteCapability> remoteCapabilities,
      @Value("${eventbob.aspects.config:}") String aspectsConfigPath,
      @Autowired(required = false) List<NamedInterceptor> applicationInterceptors) {
    this.handlerJarPaths = handlerJarPaths != null ? handlerJarPaths : List.of();
    this.inlineLifecycles = inlineLifecycles != null ? inlineLifecycles : List.of();
    this.remoteCapabilities = remoteCapabilities != null ? remoteCapabilities : List.of();
    this.aspectsConfigPath = aspectsConfigPath != null ? aspectsConfigPath : "";
    this.applicationInterceptors =
        applicationInterceptors != null ? applicationInterceptors : List.of();
  }

  /**
   * Create the HttpClient bean for remote handler communication.
   *
   * @return configured HTTP client instance
   */
  @Bean
  public HttpClient httpClient() {
    return HttpClient
        .newBuilder()
        .version(HttpClient.Version.HTTP_1_1)
        .build();
  }

  /**
   * Create the healthcheck handler bean.
   *
   * @return the healthcheck handler instance
   */
  @Bean
  public HealthcheckHandler healthcheckHandler() {
    return new HealthcheckHandler();
  }

  /**
   * Create the EventBob instance with all registered handlers.
   *
   * <p>Loads handlers from all configured sources (inline lifecycles, JARs, remote),
   * checks for duplicate capabilities, and registers everything with EventBob. Capability
   * aspects declared in the configured aspects file are attached as well, in the order that
   * file declares them, which is the order first-match-wins evaluates them in.
   * </p>
   *
   * @param healthcheckHandler the healthcheck handler bean
   * @param httpClient         the HTTP client for remote handlers
   * @return configured EventBob instance ready to process events
   * @throws IllegalStateException if handler loading fails, or if the configured aspects file
   *                               cannot be read, is malformed, or names an interceptor the
   *                               registry does not hold
   */
  @Bean
  public EventBob eventBob(HealthcheckHandler healthcheckHandler, HttpClient httpClient) {
    EventBob.Builder builder = EventBob.builder();

    // TODO: load event builder from configuration
    builder.eventBuilder(EventBuilder.builder().build());
    builder.handler("healthcheck", healthcheckHandler);

    // Deliberately registered before the handler-loading try/catch below, and never inside
    // it: capabilityAspect compiles each capability-name pattern, and the catch(Exception)
    // there would swallow a malformed pattern's PatternSyntaxException and re-report it as a
    // handler-loading failure, hiding both what failed and where.
    List<ResolvedCapabilityAspect> resolvedAspects = loadCapabilityAspects();
    resolvedAspects.forEach(aspect ->
        builder.capabilityAspect(aspect.namePattern(), aspect.interceptors()));

    try {
      Map<String, EventHandler> allHandlers = loadAllHandlers(httpClient);
      allHandlers.forEach(builder::handler);
      logger.info("Registered {} total handler(s)", allHandlers.size());
    } catch (Exception e) {
      logger.error("Failed to load handlers", e);
      throw new IllegalStateException("Handler loading failed:" + e.getMessage(), e);
    }

    return builder.build();
  }

  /**
   * Shuts down all inline lifecycle handlers when the application context closes.
   */
  @PreDestroy
  public void shutdownInlineLifecycles() {
    for (HandlerLifecycle lifecycle : inlineLifecycles) {
      try {
        lifecycle.shutdown();
      } catch (Exception e) {
        logger.warn("Error shutting down inline lifecycle {}", lifecycle
            .getClass()
            .getSimpleName(), e);
      }
    }
  }

  /**
   * Loads and resolves the capability aspects declared in the configured aspects file.
   *
   * <p>No aspects file configured and a configured file that cannot be read are two separate
   * states, handled separately on purpose. The first is a deployment that simply attaches no
   * aspects and loads nothing; the second is a deployment that asked for aspects and did not
   * get them, which fails startup. Collapsing them — by treating an unreadable path as "no
   * aspects" — would turn a mistyped path into a silently aspect-less microlith.
   */
  private List<ResolvedCapabilityAspect> loadCapabilityAspects() {
    if (aspectsConfigPath.isBlank()) {
      return List.of();
    }

    List<CapabilityAspectDefinition> definitions =
        AspectsConfigLoader.loadCapabilityAspects(Path.of(aspectsConfigPath));
    List<ResolvedCapabilityAspect> resolved =
        CapabilityAspectResolver.resolve(definitions, interceptorRegistry());
    logger.info("Loaded {} capability aspect(s) from {}", resolved.size(), aspectsConfigPath);
    return resolved;
  }

  /**
   * Builds the one flat name-to-instance interceptor registry that aspect configuration
   * resolves against.
   *
   * <p>Two sources populate it: the interceptors this library ships, and the interceptors the
   * application contributed. They share a single namespace, so a name declared by both is a
   * wiring error and fails here — the application does not get to shadow a shipped
   * interceptor, and the shipped one does not get to shadow the application's, because
   * either silent outcome would make the configuration file say one thing and the running
   * system do another. Two application-supplied interceptors sharing a name fail on the same
   * basis.
   */
  private Map<String, CapabilityInterceptor> interceptorRegistry() {
    Map<String, CapabilityInterceptor> registry = new LinkedHashMap<>();
    registry.put(LOGGING_INTERCEPTOR_NAME, new CapabilityLoggingInterceptor());

    for (NamedInterceptor supplied : applicationInterceptors) {
      CapabilityInterceptor existing =
          registry.putIfAbsent(supplied.name(), supplied.interceptor());
      if (existing != null) {
        throw new IllegalStateException("Duplicate interceptor name '" + supplied.name()
            + "'; an application-supplied interceptor name must not collide with a "
            + "framework-shipped name or with another application-supplied name");
      }
    }
    return registry;
  }

  private Map<String, EventHandler> loadAllHandlers(HttpClient httpClient) throws Exception {
    Map<String, EventHandler> allHandlers = new HashMap<>();

    // Register inline lifecycle-based handlers (same JVM, no classloader isolation)
    // Dispatcher is intentionally null: handlers receive it at event-processing time
    // via EventHandler.handle(Event, EventBuilder, Dispatcher).
    if (!inlineLifecycles.isEmpty()) {
      LifecycleContext lifecycleContext = LifecycleContext.of(Map.of(), null);
      int registeredCapabilities = 0;
      for (HandlerLifecycle lifecycle : inlineLifecycles) {
        lifecycle.initialize(lifecycleContext);
        EventHandler handler = lifecycle.getHandler();
        Capability[] capabilities = handler
            .getClass()
            .getAnnotationsByType(Capability.class);
        if (capabilities.length == 0) {
          logger.warn(
              "Inline lifecycle {} returned a handler with no @Capability annotations; skipping",
              lifecycle
                  .getClass()
                  .getSimpleName());
          continue;
        }
        for (Capability capability : capabilities) {
          if (allHandlers.containsKey(capability.value())) {
            throw new IllegalStateException(
                "Duplicate capability '" + capability.value() + "' from inline lifecycle "
                    + lifecycle
                    .getClass()
                    .getSimpleName());
          }
          allHandlers.put(capability.value(), handler);
          registeredCapabilities++;
        }
      }
      logger.info("Registered {} capability(-ies) from {} inline lifecycle(s)",
          registeredCapabilities, inlineLifecycles.size());
    }

    // Load lifecycle-based handlers from JARs (isolated URLClassLoader per JAR)
    if (!handlerJarPaths.isEmpty()) {
      HandlerLoader lifecycleLoader = HandlerLoader.lifecycleLoader(handlerJarPaths, null);
      Map<String, EventHandler> jarHandlers = lifecycleLoader.loadHandlers();
      for (Map.Entry<String, EventHandler> entry : jarHandlers.entrySet()) {
        if (allHandlers.containsKey(entry.getKey())) {
          throw new IllegalStateException(
              "Duplicate capability '" + entry.getKey()
                  + "' found in JAR handlers and inline lifecycles");
        }
      }
      allHandlers.putAll(jarHandlers);
      logger.info("Loaded {} capability(-ies) from JARs", jarHandlers.size());
    }

    // Load remote handlers
    HandlerLoader remoteLoader = new RemoteHandlerLoader(remoteCapabilities, httpClient);
    Map<String, EventHandler> remoteHandlers = remoteLoader.loadHandlers();
    for (String capability : remoteHandlers.keySet()) {
      if (allHandlers.containsKey(capability)) {
        throw new IllegalStateException(
            "Duplicate capability '"
                + capability
                + "' found in remote handlers and local handlers");
      }
    }
    allHandlers.putAll(remoteHandlers);
    logger.info("Loaded {} remote capability(-ies)", remoteHandlers.size());

    return allHandlers;
  }
}
