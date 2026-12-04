package io.eventbob.spring;

import io.eventbob.core.EventBob;
import io.eventbob.core.EventBuilder;
import io.eventbob.core.EventHandler;
import io.eventbob.core.HandlerLoader;
import io.eventbob.spring.adapter.RemoteCapability;
import io.eventbob.spring.handlers.HealthcheckHandler;
import io.eventbob.spring.loader.RemoteHandlerLoader;
import java.net.http.HttpClient;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Spring configuration for EventBob and its handlers.
 *
 * <p>This configuration registers the healthcheck and two handler sources, each provided by an
 * application bean. Each source may be absent or empty, but at least one must be supplied or
 * startup aborts; the healthcheck counts as neither:
 * </p>
 *
 * <ul>
 *   <li>{@code List<Path> handlerJarPaths} bean — capabilities JARs, each loaded by its own
 *       class loader</li>
 *   <li>{@code List<RemoteCapability>} bean — capabilities delegated to remote microliths via
 *       HTTP</li>
 * </ul>
 *
 * <p>A duplicate capability name across these sources, including {@code healthcheck}, aborts
 * startup. The EventBob bean depends on the capabilities JAR loader bean, so on context close
 * Spring closes EventBob first (in-flight events complete) and the loader afterwards.
 * </p>
 */
@Configuration
public class EventBobConfig {
  private static final Logger logger = LoggerFactory.getLogger(EventBobConfig.class);
  private static final String HEALTHCHECK = "healthcheck";
  private static final String NO_CAPABILITIES_SUPPLIED =
      "No capabilities supplied: no capabilities JAR and no remote capability";

  private final List<Path> handlerJarPaths;
  private final List<RemoteCapability> remoteCapabilities;

  /**
   * Create EventBob configuration with specified handler sources.
   *
   * <p>Each source may be {@code null} (bean omitted) or empty, but at least one must be
   * supplied or the EventBob bean aborts startup.
   * </p>
   *
   * @param handlerJarPaths    paths to the capabilities JARs to load (may be null or empty)
   * @param remoteCapabilities remote capability endpoints (may be null or empty)
   */
  public EventBobConfig(
      @Autowired(required = false) List<Path> handlerJarPaths,
      @Autowired(required = false) List<RemoteCapability> remoteCapabilities) {
    this.handlerJarPaths = handlerJarPaths != null ? handlerJarPaths : List.of();
    this.remoteCapabilities = remoteCapabilities != null ? remoteCapabilities : List.of();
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
   * Create the loader of the capabilities JARs.
   *
   * <p>Its class loaders stay open until Spring closes this bean, which happens after the
   * EventBob bean that depends on it is closed.
   * </p>
   *
   * @return the capabilities JAR loader
   */
  @Bean(destroyMethod = "close")
  public HandlerLoader capabilitiesJarLoader() {
    return HandlerLoader.jarLoader(handlerJarPaths);
  }

  /**
   * Create the EventBob instance with all registered handlers.
   *
   * <p>Loads the healthcheck, the capabilities JARs and the remote handlers, rejects duplicate
   * capability names, and registers everything with EventBob.
   * </p>
   *
   * @param healthcheckHandler    the healthcheck handler bean
   * @param httpClient            the HTTP client for remote handlers
   * @param capabilitiesJarLoader the capabilities JAR loader bean
   * @return configured EventBob instance ready to process events
   * @throws IllegalStateException if no capabilities JAR and no remote capability is supplied,
   *                               or if handler loading fails
   */
  @Bean(destroyMethod = "close")
  public EventBob eventBob(HealthcheckHandler healthcheckHandler, HttpClient httpClient,
                           HandlerLoader capabilitiesJarLoader) {
    if (handlerJarPaths.isEmpty() && remoteCapabilities.isEmpty()) {
      throw new IllegalStateException(NO_CAPABILITIES_SUPPLIED);
    }
    EventBob.Builder builder = EventBob.builder();

    // TODO: load event builder from configuration
    builder.eventBuilder(EventBuilder.builder().build());

    try {
      Map<String, EventHandler> allHandlers =
          loadAllHandlers(healthcheckHandler, capabilitiesJarLoader, httpClient);
      allHandlers.forEach(builder::handler);
      logger.info("Registered {} total handler(s)", allHandlers.size());
    } catch (Exception e) {
      logger.error("Failed to load handlers", e);
      throw new IllegalStateException("Handler loading failed:" + e.getMessage(), e);
    }

    return builder.build();
  }

  private Map<String, EventHandler> loadAllHandlers(HealthcheckHandler healthcheckHandler,
                                                    HandlerLoader jarLoader,
                                                    HttpClient httpClient) throws Exception {
    Map<String, EventHandler> allHandlers = new HashMap<>();
    allHandlers.put(HEALTHCHECK, healthcheckHandler);

    Map<String, EventHandler> jarHandlers = jarLoader.loadHandlers();
    register(allHandlers, jarHandlers, "capabilities JARs");
    logger.info("Loaded {} capability(-ies) from capabilities JARs", jarHandlers.size());

    HandlerLoader remoteLoader = new RemoteHandlerLoader(remoteCapabilities, httpClient);
    Map<String, EventHandler> remoteHandlers = remoteLoader.loadHandlers();
    register(allHandlers, remoteHandlers, "remote capabilities");
    logger.info("Loaded {} remote capability(-ies)", remoteHandlers.size());

    return allHandlers;
  }

  private static void register(Map<String, EventHandler> allHandlers,
                               Map<String, EventHandler> sourceHandlers, String source) {
    for (Map.Entry<String, EventHandler> entry : sourceHandlers.entrySet()) {
      if (allHandlers.putIfAbsent(entry.getKey(), entry.getValue()) != null) {
        throw new IllegalStateException(
            "Duplicate capability: " + entry.getKey() + " (" + source + ")");
      }
    }
  }
}
