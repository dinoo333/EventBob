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
 *   <li>JARs (see {@link #jarLoader(Collection, AspectsConfiguration, Map)})</li>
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
   * Creates a loader for JARs that contribute capabilities, interceptors or both.
   *
   * <p>Each JAR is loaded by its own class loader, which no other JAR can see. Classes in
   * {@code io.eventbob.core} resolve from the host and JDK classes from the platform; every
   * other class resolves from the JAR first, then from the host classpath. Only classes
   * annotated with {@link Capability} or {@link Capabilities}, which must implement
   * {@link EventHandler}, and classes annotated with {@link InterceptorName}, which must implement
   * {@link Interceptor}, are loaded; each must have a no-arg constructor.
   * </p>
   *
   * <p>{@link #loadHandlers()} returns the built-in capabilities plus the capabilities the JARs
   * contribute. Each is registered with the interceptors of the aspect its name selects, in
   * listed order; a name that selects no aspect keeps its handler unchanged. Every interceptor is
   * created, whether an aspect lists it or not; an interceptor that no aspect lists is logged as a
   * warning.
   * </p>
   *
   * <p>{@link #loadHandlers()} aborts with an exception, and returns no handler, if a JAR cannot
   * be read, a JAR contributes neither a capability nor an interceptor, a capability or
   * interceptor class cannot be loaded or created, a class declares both a capability and an
   * interceptor name, a capability name is blank or duplicated (a JAR claiming a built-in name
   * included), an interceptor name is missing, blank or duplicated, or an aspect lists an unknown
   * interceptor name. Every failure except a creation failure is detected before any capability
   * or interceptor is created. An empty path list yields only the built-in capabilities. The
   * class loaders stay open until {@link #close()}.
   * </p>
   *
   * @param jarPaths            paths to the JARs
   * @param aspects             the aspects that select interceptors per capability name
   * @param builtInCapabilities the host's built-in capabilities by capability name
   * @return a new handler loader for the specified JARs
   */
  static HandlerLoader jarLoader(Collection<Path> jarPaths, AspectsConfiguration aspects,
                                 Map<String, EventHandler> builtInCapabilities) {
    return new JarHandlerLoader(jarPaths, aspects, builtInCapabilities);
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
