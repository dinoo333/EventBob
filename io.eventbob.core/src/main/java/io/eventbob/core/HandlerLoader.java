package io.eventbob.core;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Collection;
import java.util.Map;

/**
 * Loads and instantiates EventHandler implementations from various sources.
 *
 * <p>Implementations can load handlers from:
 * </p>
 * <ul>
 *   <li>Capabilities JARs (see {@link #jarLoader(Collection)})</li>
 *   <li>Remote endpoints via HTTP/gRPC/etc (adapter pattern)</li>
 *   <li>Any other source that provides EventHandler implementations</li>
 * </ul>
 *
 * <p>Implementations receive all dependencies via constructor. The parameterless
 * {@link #loadHandlers()} method uses those constructor-provided dependencies
 * to discover and instantiate handlers.
 * </p>
 *
 * <p><b>Resource Management:</b>
 * </p>
 *
 * <p>HandlerLoader extends {@link AutoCloseable} to support resource cleanup. Implementations
 * that manage resources (class loaders, HTTP clients) should release them in {@link #close()}.
 * Hosts close {@link EventBob} first, so in-flight events complete before a loader is closed.
 * </p>
 */
public interface HandlerLoader extends AutoCloseable {
  /**
   * Creates a loader for capabilities JARs.
   *
   * <p>Each JAR is loaded by its own class loader, which no other JAR can see. Classes in
   * {@code io.eventbob.core} resolve from the host and JDK classes from the platform; every
   * other class resolves from the JAR first, then from the host classpath. Only classes
   * annotated with {@link Capability} or {@link Capabilities} are loaded; each must implement
   * {@link EventHandler} and have a no-arg constructor.
   * </p>
   *
   * <p>{@link #loadHandlers()} aborts with an exception, and returns no handler, if a JAR cannot
   * be read, a JAR contributes no capability, a capability class cannot be loaded or created, or
   * a capability name is blank or duplicated. Every failure except a creation failure is detected
   * before any capability is created. An empty path list yields no handlers. The class loaders
   * stay open until {@link #close()}.
   * </p>
   *
   * @param jarPaths paths to the capabilities JARs
   * @return a new handler loader for the specified JARs
   */
  static HandlerLoader jarLoader(Collection<Path> jarPaths) {
    return new JarHandlerLoader(jarPaths);
  }

  /**
   * Loads and instantiates handlers using dependencies provided via constructor.
   *
   * <p>Implementations use constructor-injected configuration (JAR paths, remote endpoints,
   * etc.) to discover and instantiate handlers. Each discovered handler is returned
   * with its capability name.
   * </p>
   *
   * @return map of capability names to instantiated handler instances
   * @throws IOException           if handler loading fails due to I/O errors
   * @throws IllegalStateException if duplicate capability names are found or instantiation fails
   */
  Map<String, EventHandler> loadHandlers() throws IOException;

  /**
   * Releases resources held by this loader.
   *
   * <p>Implementations should release class loaders, close HTTP clients, and perform any other
   * cleanup necessary. Hosts call this method after {@link EventBob#close()}.
   * </p>
   *
   * <p>Implementations that don't hold resources can provide an empty implementation.
   * </p>
   *
   * @throws Exception if cleanup fails
   */
  void close() throws Exception;
}
