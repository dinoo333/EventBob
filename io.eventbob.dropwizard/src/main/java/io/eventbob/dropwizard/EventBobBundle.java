package io.eventbob.dropwizard;

import io.dropwizard.core.Configuration;
import io.dropwizard.core.ConfiguredBundle;
import io.dropwizard.core.setup.Bootstrap;
import io.dropwizard.core.setup.Environment;
import io.dropwizard.lifecycle.Managed;
import io.eventbob.core.AspectsConfiguration;
import io.eventbob.core.EventBob;
import io.eventbob.core.EventBuilder;
import io.eventbob.core.EventHandler;
import io.eventbob.core.HandlerLoader;
import io.eventbob.dropwizard.adapter.RemoteCapability;
import io.eventbob.dropwizard.handlers.HealthcheckHandler;
import io.eventbob.dropwizard.loader.RemoteHandlerLoader;
import java.net.http.HttpClient;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Dropwizard Bundle for EventBob and its handlers.
 *
 * <p>This bundle registers the built-in healthcheck and two handler sources. Each source may be
 * null or empty, but the JARs must contribute a capability or a remote capability must be
 * supplied, or startup aborts; the healthcheck counts as neither:
 * </p>
 *
 * <ul>
 *   <li><b>JARs</b> — loaded from {@code handlerJarPaths}, each by its own class loader; each
 *       contributes capabilities, interceptors or both.</li>
 *   <li><b>Remote handlers</b> — capabilities delegated to remote microliths via HTTP.</li>
 * </ul>
 *
 * <p>The JAR loader returns the healthcheck with the JAR capabilities. A duplicate capability name
 * across these sources, including {@code healthcheck}, aborts startup. On stop, EventBob is closed
 * first, so in-flight events complete; the JARs' class loaders are closed afterwards. The bundle
 * is single-use.
 * </p>
 */
public class EventBobBundle implements ConfiguredBundle<Configuration> {
  private static final Logger logger = LoggerFactory.getLogger(EventBobBundle.class);
  private static final String HEALTHCHECK = "healthcheck";
  private static final String NO_CAPABILITIES_SUPPLIED =
      "No capabilities supplied: no capabilities JAR and no remote capability";

  private final List<Path> handlerJarPaths;
  private final List<RemoteCapability> remoteCapabilities;
  private HandlerLoader capabilitiesJarLoader;

  /**
   * Create EventBob bundle with specified handler sources.
   *
   * <p>Each source may be {@code null} or empty, but the JARs must contribute a capability or a
   * remote capability must be supplied, or {@link #eventBob(HealthcheckHandler, HttpClient)}
   * aborts startup.
   * </p>
   *
   * @param handlerJarPaths    paths to the JARs to load (may be null or empty)
   * @param remoteCapabilities remote capability endpoints (may be null or empty)
   */
  public EventBobBundle(List<Path> handlerJarPaths, List<RemoteCapability> remoteCapabilities) {
    this.handlerJarPaths = handlerJarPaths != null ? handlerJarPaths : List.of();
    this.remoteCapabilities = remoteCapabilities != null ? remoteCapabilities : List.of();
  }

  /**
   * Create the HttpClient for remote handler communication.
   *
   * @return configured HTTP client instance
   */
  public HttpClient httpClient() {
    return HttpClient
        .newBuilder()
        .version(HttpClient.Version.HTTP_1_1)
        .build();
  }

  /**
   * Create the healthcheck handler.
   *
   * @return the healthcheck handler instance
   */
  public HealthcheckHandler healthcheckHandler() {
    return new HealthcheckHandler();
  }

  /**
   * Create the EventBob instance with all registered handlers.
   *
   * <p>Loads the JARs, which also return the healthcheck, a built-in capability, checks that a
   * capability is supplied, loads the remote handlers, rejects duplicate capability names, and
   * registers everything with EventBob. No aspect is configured, so no capability is intercepted.
   * The bundle keeps the JAR loader open until stop; if loading fails, the loader is closed before
   * the failure is rethrown.
   * </p>
   *
   * @param healthcheckHandler the healthcheck handler
   * @param httpClient         the HTTP client for remote handlers
   * @return configured EventBob instance ready to process events
   * @throws IllegalStateException if the JARs contribute no capability and no remote capability
   *                               is supplied
   * @throws Exception             if handler loading fails
   */
  public EventBob eventBob(HealthcheckHandler healthcheckHandler, HttpClient httpClient)
      throws Exception {
    if (capabilitiesJarLoader != null) {
      throw new IllegalStateException("EventBobBundle is single-use: EventBob already created");
    }
    HandlerLoader jarLoader = HandlerLoader.jarLoader(handlerJarPaths,
        AspectsConfiguration.empty(), Map.of(HEALTHCHECK, healthcheckHandler));
    capabilitiesJarLoader = jarLoader;
    try {
      EventBob.Builder builder = EventBob.builder();

      // TODO: load event builder from configuration
      builder.eventBuilder(EventBuilder.builder().build());

      Map<String, EventHandler> allHandlers = loadAllHandlers(jarLoader, httpClient);
      allHandlers.forEach(builder::handler);
      logger.info("Registered {} total handler(s)", allHandlers.size());

      return builder.build();
    } catch (Throwable failure) {
      try {
        jarLoader.close();
      } catch (Exception closeFailure) {
        failure.addSuppressed(closeFailure);
      }
      throw failure;
    }
  }

  private Map<String, EventHandler> loadAllHandlers(HandlerLoader jarLoader,
                                                    HttpClient httpClient) throws Exception {
    Map<String, EventHandler> jarHandlers = jarLoader.loadHandlers();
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

  @Override
  public void initialize(Bootstrap<?> bootstrap) {
    // No bootstrap-time initialization required
  }

  @Override
  public void run(Configuration configuration, Environment environment) throws Exception {
    HttpClient client = httpClient();
    HealthcheckHandler hc = healthcheckHandler();
    EventBob eb = eventBob(hc, client);
    HandlerLoader jarLoader = capabilitiesJarLoader;
    environment
        .jersey()
        .register(new EventResource(eb));
    environment
        .lifecycle()
        .manage(new Managed() {
          @Override
          public void start() {
          }

          @Override
          public void stop() throws Exception {
            try {
              eb.close();
            } finally {
              jarLoader.close();
            }
          }
        });
  }
}
