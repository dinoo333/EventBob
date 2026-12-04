package io.eventbob.core;

import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;
import java.util.Objects;

/**
 * Class loader for one capabilities JAR.
 *
 * <p>Classes in {@code io.eventbob.core} always resolve from the host, so a capability shares
 * EventBob's contracts with the host. JDK classes resolve from the platform class loader. Every
 * other class and resource resolves from the JAR first, then from the host classpath.
 * </p>
 *
 * <p>The JDK default delegates to the parent first; this loader overrides class and resource
 * lookup so that the JAR's own libraries take precedence over the host's copies.
 * </p>
 */
final class CapabilitiesJarClassLoader extends URLClassLoader {
  private static final String CORE_PACKAGE_PREFIX = "io.eventbob.core.";
  private static final ClassLoader PLATFORM = ClassLoader.getPlatformClassLoader();

  static {
    registerAsParallelCapable();
  }

  private final ClassLoader host;

  /**
   * Creates a class loader for one capabilities JAR.
   *
   * @param jarUrl the URL of the capabilities JAR
   * @param host   the host class loader, which defines {@code io.eventbob.core}
   */
  CapabilitiesJarClassLoader(URL jarUrl, ClassLoader host) {
    super(new URL[] {jarUrl}, Objects.requireNonNull(host, "host"));
    this.host = host;
  }

  @Override
  protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
    synchronized (getClassLoadingLock(name)) {
      Class<?> loaded = findLoadedClass(name);
      if (loaded == null) {
        loaded = name.startsWith(CORE_PACKAGE_PREFIX) ? host.loadClass(name) : loadJarFirst(name);
      }
      if (resolve) {
        resolveClass(loaded);
      }
      return loaded;
    }
  }

  private Class<?> loadJarFirst(String name) throws ClassNotFoundException {
    try {
      return PLATFORM.loadClass(name);
    } catch (ClassNotFoundException notJdk) {
      // Not a JDK class: look in the JAR next.
    }
    try {
      return findClass(name);
    } catch (ClassNotFoundException notInJar) {
      // Not in the JAR: fall back to the host classpath.
    }
    return host.loadClass(name);
  }

  @Override
  public URL getResource(String name) {
    URL url = findResource(name);
    return url != null ? url : host.getResource(name);
  }

  @Override
  public Enumeration<URL> getResources(String name) throws IOException {
    List<URL> urls = new ArrayList<>(Collections.list(findResources(name)));
    urls.addAll(Collections.list(host.getResources(name)));
    return Collections.enumeration(urls);
  }
}
