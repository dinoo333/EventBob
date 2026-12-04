package io.eventbob.core;

import java.io.IOException;
import java.io.InputStream;
import java.lang.classfile.Annotation;
import java.lang.classfile.Attributes;
import java.lang.classfile.ClassFile;
import java.lang.classfile.attribute.RuntimeVisibleAnnotationsAttribute;
import java.lang.reflect.InvocationTargetException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.zip.ZipFile;

/**
 * Loads the capabilities declared in capabilities JARs.
 *
 * <p>Each JAR gets its own {@link CapabilitiesJarClassLoader}, which no other JAR can see. The
 * class loaders stay open until {@link #close()}, so a capability can load classes and read
 * resources from its JAR while it handles events.
 * </p>
 *
 * <p>Only capability classes are loaded: classes whose class file carries {@link Capability} or
 * {@link Capabilities}. They are found by reading class files, so other classes in the JAR are
 * never loaded. A capability class must implement {@link EventHandler} and have a no-arg
 * constructor. A class that declares several capabilities is created once and registered under
 * each name. Every JAR must contribute at least one capability class.
 * </p>
 *
 * <p>Loading is all-or-nothing. Every JAR is scanned, every capability class is loaded and
 * checked, and duplicate names are detected before any capability is created. Any failure aborts
 * loading, closes the class loaders opened so far, and names the JAR and, where applicable, the
 * entry or class; the original cause is chained.
 * </p>
 */
final class JarHandlerLoader implements HandlerLoader {
  private static final Logger logger = Logger.getLogger(JarHandlerLoader.class.getName());
  private static final String CLASS_SUFFIX = ".class";
  private static final String META_INF = "META-INF/";
  private static final Set<String> SKIPPED_CLASS_FILES =
      Set.of("module-info.class", "package-info.class");
  private static final Set<String> CAPABILITY_DESCRIPTORS = Set.of(
      Capability.class.descriptorString(), Capabilities.class.descriptorString());

  private final Collection<Path> jarPaths;
  private final List<CapabilitiesJarClassLoader> classLoaders = new ArrayList<>();

  /**
   * Creates a loader for the given capabilities JARs.
   *
   * @param jarPaths paths to the capabilities JARs
   */
  JarHandlerLoader(Collection<Path> jarPaths) {
    this.jarPaths = List.copyOf(jarPaths);
  }

  @Override
  public Map<String, EventHandler> loadHandlers() throws IOException {
    List<CapabilitiesJarClassLoader> opened = new ArrayList<>();
    try {
      List<CapabilityClass> capabilityClasses = scanAndLoad(opened);
      Map<String, EventHandler> handlers = create(capabilityClasses);
      classLoaders.addAll(opened);
      return handlers;
    } catch (Throwable failure) {
      closeAll(opened, failure);
      throw failure;
    }
  }

  /**
   * Closes the class loader of every capabilities JAR loaded by this loader.
   *
   * @throws IOException if a class loader fails to close; later failures are suppressed
   */
  @Override
  public void close() throws IOException {
    IOException failure = null;
    for (CapabilitiesJarClassLoader classLoader : classLoaders) {
      try {
        classLoader.close();
      } catch (IOException e) {
        if (failure == null) {
          failure = e;
        } else {
          failure.addSuppressed(e);
        }
      }
    }
    if (failure != null) {
      throw failure;
    }
  }

  private static void closeAll(List<CapabilitiesJarClassLoader> opened, Throwable failure) {
    for (CapabilitiesJarClassLoader classLoader : opened) {
      try {
        classLoader.close();
      } catch (IOException e) {
        failure.addSuppressed(e);
      }
    }
  }

  /**
   * Phase 1: scans every JAR, rejects a JAR that contributes no capability, loads and checks
   * every capability class, and rejects duplicate capability names across all JARs. No
   * capability is created.
   */
  private List<CapabilityClass> scanAndLoad(List<CapabilitiesJarClassLoader> opened)
      throws IOException {
    List<CapabilityClass> capabilityClasses = new ArrayList<>();
    Map<String, Path> jarByCapability = new HashMap<>();
    for (Path jarPath : jarPaths) {
      validateJarExists(jarPath);
      List<String> classNames = findCapabilityClassNames(jarPath);
      if (classNames.isEmpty()) {
        throw new IllegalStateException("Capabilities JAR contributes no capability: " + jarPath);
      }
      CapabilitiesJarClassLoader classLoader = new CapabilitiesJarClassLoader(
          jarPath.toUri().toURL(), EventHandler.class.getClassLoader());
      opened.add(classLoader);
      for (String className : classNames) {
        CapabilityClass capabilityClass = load(jarPath, classLoader, className);
        for (DiscoveredHandler declaration : capabilityClass.declarations()) {
          Path previousJar = jarByCapability.putIfAbsent(declaration.capability(), jarPath);
          if (previousJar != null) {
            throw new IllegalStateException("Duplicate capability: " + declaration.capability()
                + " (" + previousJar + ", " + jarPath + ")");
          }
        }
        capabilityClasses.add(capabilityClass);
      }
    }
    return capabilityClasses;
  }

  /**
   * Phase 2: creates each capability class once, under its JAR's class loader, and registers
   * the instance under every capability name the class declares.
   */
  private static Map<String, EventHandler> create(List<CapabilityClass> capabilityClasses) {
    Map<String, EventHandler> handlers = new HashMap<>();
    for (CapabilityClass capabilityClass : capabilityClasses) {
      EventHandler handler = capabilityClass.create();
      List<String> capabilities = new ArrayList<>();
      for (DiscoveredHandler declaration : capabilityClass.declarations()) {
        handlers.put(declaration.capability(), handler);
        capabilities.add(declaration.capability());
      }
      logger.log(Level.INFO, "Loaded capabilities " + capabilities + " ("
          + capabilityClass.handlerClass().getName() + ") from " + capabilityClass.jarPath());
    }
    return handlers;
  }

  private static void validateJarExists(Path jarPath) throws IOException {
    if (!Files.exists(jarPath)) {
      throw new IOException("JAR file not found: " + jarPath);
    }
    if (!Files.isReadable(jarPath)) {
      throw new IOException("JAR file not readable: " + jarPath);
    }
  }

  /**
   * Reads the class files of a JAR and returns the names of the classes whose class file
   * carries {@link Capability} or {@link Capabilities}. No class is loaded.
   *
   * <p>Entries are read through {@link JarFile#versionedStream()}, so a multi-release JAR
   * yields the same class files the class loader defines. Entries under {@code META-INF/},
   * {@code module-info.class} and {@code package-info.class} are skipped.
   * </p>
   */
  private static List<String> findCapabilityClassNames(Path jarPath) {
    List<String> classNames = new ArrayList<>();
    try (JarFile jarFile =
             new JarFile(jarPath.toFile(), true, ZipFile.OPEN_READ, Runtime.version())) {
      Iterator<JarEntry> entries = jarFile.versionedStream().iterator();
      while (entries.hasNext()) {
        JarEntry entry = entries.next();
        if (isScannedClassEntry(entry) && declaresCapability(jarPath, jarFile, entry)) {
          classNames.add(toClassName(entry.getName()));
        }
      }
    } catch (IOException | SecurityException e) {
      throw new IllegalStateException("Cannot read capabilities JAR: " + jarPath, e);
    }
    return classNames;
  }

  private static boolean isScannedClassEntry(JarEntry entry) {
    String name = entry.getName();
    String fileName = name.substring(name.lastIndexOf('/') + 1);
    return !entry.isDirectory()
        && name.endsWith(CLASS_SUFFIX)
        && !name.startsWith(META_INF)
        && !SKIPPED_CLASS_FILES.contains(fileName);
  }

  private static boolean declaresCapability(Path jarPath, JarFile jarFile, JarEntry entry) {
    byte[] bytes;
    try (InputStream in = jarFile.getInputStream(entry)) {
      bytes = in.readAllBytes();
    } catch (IOException | SecurityException e) {
      throw new IllegalStateException(
          "Cannot read class entry " + entry.getName() + " in capabilities JAR: " + jarPath, e);
    }
    try {
      return ClassFile
          .of()
          .parse(bytes)
          .findAttribute(Attributes.runtimeVisibleAnnotations())
          .map(RuntimeVisibleAnnotationsAttribute::annotations)
          .orElse(List.of())
          .stream()
          .map(Annotation::className)
          .anyMatch(descriptor -> CAPABILITY_DESCRIPTORS.contains(descriptor.stringValue()));
    } catch (IllegalArgumentException e) {
      throw new IllegalStateException(
          "Cannot parse class entry " + entry.getName() + " in capabilities JAR: " + jarPath, e);
    }
  }

  private static String toClassName(String entryName) {
    return entryName
        .substring(0, entryName.length() - CLASS_SUFFIX.length())
        .replace('/', '.');
  }

  /**
   * Loads a capability class without initializing it and reads its capability declarations.
   */
  private static CapabilityClass load(Path jarPath, CapabilitiesJarClassLoader classLoader,
                                      String className) {
    Class<?> loaded;
    try {
      loaded = classLoader.loadClass(className);
    } catch (ClassNotFoundException | LinkageError e) {
      throw new IllegalStateException(
          "Cannot load capability class " + className + " from " + jarPath, e);
    }
    if (!EventHandler.class.isAssignableFrom(loaded)) {
      throw new IllegalStateException("Capability class " + className + " from " + jarPath
          + " does not implement " + EventHandler.class.getName());
    }
    Class<? extends EventHandler> handlerClass = loaded.asSubclass(EventHandler.class);
    Capability[] annotations = handlerClass.getAnnotationsByType(Capability.class);
    if (annotations.length == 0) {
      throw new IllegalStateException(
          "Capability class " + className + " from " + jarPath + " declares no capability");
    }
    List<DiscoveredHandler> declarations = new ArrayList<>(annotations.length);
    for (Capability annotation : annotations) {
      try {
        declarations.add(new DiscoveredHandler(annotation.value(), handlerClass));
      } catch (IllegalArgumentException e) {
        throw new IllegalStateException("Capability class " + className + " from " + jarPath
            + " declares a blank capability name", e);
      }
    }
    return new CapabilityClass(jarPath, classLoader, handlerClass, declarations);
  }

  /**
   * A loaded capability class, its capabilities JAR and the capabilities it declares.
   */
  private record CapabilityClass(Path jarPath, CapabilitiesJarClassLoader classLoader,
                                 Class<? extends EventHandler> handlerClass,
                                 List<DiscoveredHandler> declarations) {

    /**
     * Creates the capability with its no-arg constructor, with the JAR's class loader as the
     * thread context class loader, and wraps it so that it also handles events under that
     * class loader.
     */
    EventHandler create() {
      Thread thread = Thread.currentThread();
      ClassLoader previous = thread.getContextClassLoader();
      thread.setContextClassLoader(classLoader);
      try {
        EventHandler instance = handlerClass.getDeclaredConstructor().newInstance();
        return new ContextClassLoaderEventHandler(instance, classLoader);
      } catch (InvocationTargetException e) {
        throw creationFailure(e.getCause());
      } catch (ExceptionInInitializerError e) {
        throw creationFailure(e.getCause() != null ? e.getCause() : e);
      } catch (ReflectiveOperationException | LinkageError e) {
        throw creationFailure(e);
      } finally {
        thread.setContextClassLoader(previous);
      }
    }

    private IllegalStateException creationFailure(Throwable cause) {
      return new IllegalStateException("Cannot create capability class "
          + handlerClass.getName() + " from " + jarPath, cause);
    }
  }
}
