package io.eventbob.spring;

import io.eventbob.core.AspectsConfiguration;
import io.eventbob.core.EventBob;
import io.eventbob.core.EventBuilder;
import io.eventbob.core.EventHandler;
import io.eventbob.core.HandlerLoader;
import io.eventbob.spring.adapter.RemoteCapability;
import io.eventbob.spring.handlers.HealthcheckHandler;
import io.eventbob.spring.loader.RemoteHandlerLoader;
import java.net.http.HttpClient;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.HashMap;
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
 * <p>This configuration registers the built-in healthcheck and two handler sources, each provided
 * by an application bean. Each source may be absent or empty, but the JARs must contribute a
 * capability or a remote capability must be supplied, or startup aborts; the healthcheck counts as
 * neither:
 * </p>
 *
 * <ul>
 *   <li>{@code List<Path> handlerJarPaths} bean — JARs that contribute capabilities,
 *       interceptors or both, each loaded by its own class loader</li>
 *   <li>{@code List<RemoteCapability>} bean — capabilities delegated to remote microliths via
 *       HTTP</li>
 * </ul>
 *
 * <p>The aspects configuration is read once, at startup, from the file at the
 * {@code eventbob.aspects.location} property (for example, the {@code EVENTBOB_ASPECTS_LOCATION}
 * environment variable); without it no aspect is configured. The JAR loader returns the
 * healthcheck with the JAR capabilities, each with the interceptors its name selects; remote
 * capabilities are never intercepted. A duplicate capability name across these sources, including
 * {@code healthcheck}, aborts startup. The EventBob bean depends on the JAR loader bean, so on
 * context close Spring closes EventBob first (in-flight events complete) and the loader
 * afterwards.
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
  private final String aspectsLocation;

  /**
   * Create EventBob configuration with specified handler sources and aspects configuration
   * location.
   *
   * <p>Each source may be {@code null} (bean omitted) or empty, but the JARs must contribute a
   * capability or a remote capability must be supplied, or the EventBob bean aborts startup. The
   * aspects location is a property, never a {@code Path} bean, so it is never taken for a JAR
   * path. A {@code null} or blank location means no aspects configuration: no capability is
   * intercepted.
   * </p>
   *
   * @param handlerJarPaths    paths to the JARs to load (may be null or empty)
   * @param remoteCapabilities remote capability endpoints (may be null or empty)
   * @param aspectsLocation    file path of the aspects configuration, from the
   *                           {@code eventbob.aspects.location} property (may be null or blank)
   */
  public EventBobConfig(
      @Autowired(required = false) List<Path> handlerJarPaths,
      @Autowired(required = false) List<RemoteCapability> remoteCapabilities,
      @Value("${eventbob.aspects.location:}") String aspectsLocation) {
    this.handlerJarPaths = handlerJarPaths != null ? handlerJarPaths : List.of();
    this.remoteCapabilities = remoteCapabilities != null ? remoteCapabilities : List.of();
    this.aspectsLocation = aspectsLocation;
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
   * Create the loader of the JARs.
   *
   * <p>It reads the aspects configuration, if a location is supplied, and returns the
   * healthcheck, a built-in capability, with the capabilities the JARs contribute, each with the
   * interceptors its name selects. A failure to read or check the aspects configuration fails this
   * bean unwrapped. Its class loaders stay open until Spring closes this bean, which happens after
   * the EventBob bean that depends on it is closed.
   * </p>
   *
   * @param healthcheckHandler the healthcheck handler bean
   * @return the JAR loader
   * @throws IllegalStateException    if the aspects configuration cannot be read or is malformed
   * @throws IllegalArgumentException if the aspects configuration has an invalid aspect
   */
  @Bean(destroyMethod = "close")
  public HandlerLoader capabilitiesJarLoader(HealthcheckHandler healthcheckHandler) {
    return HandlerLoader.jarLoader(handlerJarPaths, readAspects(),
        Map.of(HEALTHCHECK, healthcheckHandler));
  }

  /**
   * Reads the aspects configuration once; a {@code null} or blank location means none.
   */
  private AspectsConfiguration readAspects() {
    if (aspectsLocation == null || aspectsLocation.isBlank()) {
      return AspectsConfiguration.empty();
    }
    Path location;
    try {
      location = Path.of(aspectsLocation);
    } catch (InvalidPathException e) {
      throw new IllegalStateException("Cannot read aspects configuration: " + aspectsLocation, e);
    }
    return AspectsConfigurationReader.read(location);
  }

  /**
   * Create the EventBob instance with all registered handlers.
   *
   * <p>Loads the JARs, which also return the healthcheck, checks that a capability is supplied,
   * loads the remote handlers, rejects duplicate capability names, and registers everything with
   * EventBob.
   * </p>
   *
   * @param httpClient            the HTTP client for remote handlers
   * @param capabilitiesJarLoader the JAR loader bean
   * @return configured EventBob instance ready to process events
   * @throws IllegalStateException if the JARs contribute no capability and no remote capability
   *                               is supplied, or if handler loading fails
   */
  @Bean(destroyMethod = "close")
  public EventBob eventBob(HttpClient httpClient, HandlerLoader capabilitiesJarLoader) {
    EventBob.Builder builder = EventBob.builder();

    // TODO: load event builder from configuration
    builder.eventBuilder(EventBuilder.builder().build());

    Map<String, EventHandler> allHandlers = loadAllHandlers(capabilitiesJarLoader, httpClient);
    allHandlers.forEach(builder::handler);
    logger.info("Registered {} total handler(s)", allHandlers.size());
    return builder.build();
  }

  /**
   * Loads the JARs, checks that a capability is supplied, then adds the remote handlers. A
   * loading failure is wrapped; the no-capability failure is not, so its message matches the
   * Dropwizard host's.
   */
  private Map<String, EventHandler> loadAllHandlers(HandlerLoader jarLoader,
                                                    HttpClient httpClient) {
    Map<String, EventHandler> jarHandlers = wrapLoadFailure(jarLoader::loadHandlers);
    long jarCapabilities = jarHandlers
        .keySet()
        .stream()
        .filter(capability -> !HEALTHCHECK.equals(capability))
        .count();
    logger.info("Loaded {} capability(-ies) from JARs", jarCapabilities);
    if (jarCapabilities == 0 && remoteCapabilities.isEmpty()) {
      throw new IllegalStateException(NO_CAPABILITIES_SUPPLIED);
    }

    Map<String, EventHandler> allHandlers = new HashMap<>(jarHandlers);
    Map<String, EventHandler> remoteHandlers = wrapLoadFailure(() -> {
      HandlerLoader remoteLoader = new RemoteHandlerLoader(remoteCapabilities, httpClient);
      Map<String, EventHandler> loaded = remoteLoader.loadHandlers();
      register(allHandlers, loaded, "remote capabilities");
      return loaded;
    });
    logger.info("Loaded {} remote capability(-ies)", remoteHandlers.size());

    return allHandlers;
  }

  /**
   * Runs a loading step and wraps its failure, so that a failure fails the context refresh with
   * the original cause.
   */
  private static <T> T wrapLoadFailure(LoadingStep<T> step) {
    try {
      return step.run();
    } catch (Exception e) {
      logger.error("Failed to load handlers", e);
      throw new IllegalStateException("Handler loading failed:" + e.getMessage(), e);
    }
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

  /**
   * One step of handler loading.
   *
   * @param <T> the step's result
   */
  @FunctionalInterface
  private interface LoadingStep<T> {
    T run() throws Exception;
  }
}
