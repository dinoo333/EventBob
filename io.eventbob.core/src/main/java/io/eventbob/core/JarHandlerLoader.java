package io.eventbob.core;

import java.io.IOException;
import java.io.InputStream;
import java.lang.annotation.AnnotationTypeMismatchException;
import java.lang.annotation.IncompleteAnnotationException;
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
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.zip.ZipFile;

/**
 * Loads the capabilities and interceptors declared in JARs, and registers them with the built-in
 * capabilities.
 *
 * <p>Each JAR gets its own {@link CapabilitiesJarClassLoader}, which no other JAR can see. The
 * class loaders stay open until {@link #close()}, so a capability or interceptor can load classes
 * and read resources from its JAR while it runs.
 * </p>
 *
 * <p>Only capability classes and interceptor classes are loaded. A capability class's class file
 * carries {@link Capability} or {@link Capabilities}; an interceptor class's carries
 * {@link InterceptorName}. They are found by reading class files, so other classes in the JAR are
 * never loaded. A capability class must implement {@link EventHandler}, an interceptor class
 * {@link Interceptor}; each must have a no-arg constructor. A class that declares several
 * capabilities is created once and registered under each name. Every JAR must contribute a
 * capability class or an interceptor class.
 * </p>
 *
 * <p>Each hosted capability name, built-in or from a JAR, is registered with the interceptors of
 * the aspect its name selects, in listed order. A name that selects no aspect, or an aspect with
 * no interceptor, is registered with its handler unchanged.
 * </p>
 *
 * <p>Loading is all-or-nothing. Every JAR is scanned, every capability and interceptor class is
 * loaded and checked, duplicate names are detected, and every interceptor name an aspect lists is
 * checked before any capability or interceptor is created. Any failure aborts loading, closes the
 * class loaders opened so far, and names the JAR and, where applicable, the entry or class; the
 * original cause is chained. An interceptor that no aspect lists is logged as a warning and still
 * created.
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
  private static final String INTERCEPTOR_NAME_DESCRIPTOR =
      InterceptorName.class.descriptorString();

  private final Collection<Path> jarPaths;
  private final AspectsConfiguration aspects;
  private final Map<String, EventHandler> builtInCapabilities;
  private final List<CapabilitiesJarClassLoader> classLoaders = new ArrayList<>();
  private final RecordedRun run = RecordedRun.bound();

  /**
   * Creates a loader for the given JARs, aspects and built-in capabilities.
   *
   * @param jarPaths            paths to the JARs
   * @param aspects             the aspects that select interceptors per capability name
   * @param builtInCapabilities the host's built-in capabilities by capability name
   */
  JarHandlerLoader(Collection<Path> jarPaths, AspectsConfiguration aspects,
                   Map<String, EventHandler> builtInCapabilities) {
    this.jarPaths = List.copyOf(jarPaths);
    this.aspects = Objects.requireNonNull(aspects, "aspects");
    this.builtInCapabilities = Map.copyOf(builtInCapabilities);
    run.loader(this.jarPaths, this.aspects, this.builtInCapabilities);
  }

  /**
   * Returns the recorded run captured at construction; the no-op run when none was bound.
   */
  RecordedRun recordedRun() {
    return run;
  }

  @Override
  public Map<String, EventHandler> loadHandlers() throws IOException {
    List<CapabilitiesJarClassLoader> opened = new ArrayList<>();
    try {
      LoadedClasses loaded = scanAndLoad(opened);
      run.scanReturned();
      Map<String, EventHandler> handlers = create(loaded);
      classLoaders.addAll(opened);
      return handlers;
    } catch (Throwable failure) {
      closeAll(opened, failure);
      run.abortStartup(opened, failure);
      throw failure;
    }
  }

  /**
   * Closes the class loader of every JAR loaded by this loader.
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
    run.loaderClosed(classLoaders);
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
   * Phase 1: scans every JAR, rejects a JAR that contributes neither a capability nor an
   * interceptor, loads and checks every capability and interceptor class, rejects duplicate
   * capability names (built-in names included) and duplicate interceptor names across all JARs,
   * and rejects an aspect that lists an unknown interceptor name. It then warns once per
   * interceptor that no aspect lists. Nothing is created.
   */
  private LoadedClasses scanAndLoad(List<CapabilitiesJarClassLoader> opened) throws IOException {
    List<CapabilityClass> capabilityClasses = new ArrayList<>();
    List<InterceptorClass> interceptorClasses = new ArrayList<>();
    Map<String, Path> jarByCapability = new HashMap<>();
    Map<String, Path> jarByInterceptorName = new HashMap<>();
    for (Path jarPath : jarPaths) {
      validateJarExists(jarPath);
      ScannedJar scanned = scan(jarPath);
      if (scanned.capabilityClassNames().isEmpty() && scanned.interceptorClassNames().isEmpty()) {
        throw new IllegalStateException(
            "JAR contributes neither a capability nor an interceptor: " + jarPath);
      }
      CapabilitiesJarClassLoader classLoader = new CapabilitiesJarClassLoader(
          jarPath.toUri().toURL(), EventHandler.class.getClassLoader());
      opened.add(classLoader);
      run.createdFor(classLoader, jarPath);
      for (String className : scanned.capabilityClassNames()) {
        CapabilityClass capabilityClass = load(jarPath, classLoader, className);
        run.discovered(jarPath, capabilityClass.handlerClass());
        for (DiscoveredHandler declaration : capabilityClass.declarations()) {
          if (builtInCapabilities.containsKey(declaration.capability())) {
            throw new IllegalStateException("Duplicate capability: " + declaration.capability()
                + " (built-in, " + jarPath + ")");
          }
          Path previousJar = jarByCapability.putIfAbsent(declaration.capability(), jarPath);
          if (previousJar != null) {
            throw new IllegalStateException("Duplicate capability: " + declaration.capability()
                + " (" + previousJar + ", " + jarPath + ")");
          }
        }
        capabilityClasses.add(capabilityClass);
      }
      for (String className : scanned.interceptorClassNames()) {
        InterceptorClass interceptorClass = loadInterceptor(jarPath, classLoader, className);
        run.discovered(jarPath, interceptorClass.interceptorClass());
        Path previousJar = jarByInterceptorName.putIfAbsent(interceptorClass.name(), jarPath);
        if (previousJar != null) {
          throw new IllegalStateException("Duplicate interceptor name: " + interceptorClass.name()
              + " (" + previousJar + ", " + jarPath + ")");
        }
        interceptorClasses.add(interceptorClass);
      }
      run.scanJarForHandlers(jarPath, classLoader);
    }
    aspects.requireKnownInterceptorNames(jarByInterceptorName.keySet());
    Set<String> listed = aspects.listedInterceptorNames();
    for (InterceptorClass interceptorClass : interceptorClasses) {
      if (!listed.contains(interceptorClass.name())) {
        logger.log(Level.WARNING, "Interceptor listed by no aspect: " + interceptorClass.name()
            + " (" + interceptorClass.jarPath() + ")");
      }
    }
    return new LoadedClasses(capabilityClasses, interceptorClasses);
  }

  /**
   * Phase 2: creates every interceptor and every capability class once, each under its JAR's
   * class loader, and registers the built-in and JAR capabilities by name, each with the
   * interceptors its name selects.
   */
  private Map<String, EventHandler> create(LoadedClasses loaded) {
    Map<String, InterceptedCapability.AppliedInterceptor> interceptors = new HashMap<>();
    for (InterceptorClass interceptorClass : loaded.interceptorClasses()) {
      InterceptedCapability.AppliedInterceptor applied = interceptorClass.create();
      interceptors.put(interceptorClass.name(), applied);
      run.instantiateHandler(interceptorClass.interceptorClass(), applied.interceptor(),
          List.of());
      logger.log(Level.INFO, "Loaded interceptor " + interceptorClass.name() + " ("
          + interceptorClass.interceptorClass().getName() + ") from " + interceptorClass.jarPath());
    }
    Map<String, EventHandler> handlers = new HashMap<>();
    builtInCapabilities.forEach((capability, handler) ->
        handlers.put(capability, intercept(capability, handler, interceptors)));
    for (CapabilityClass capabilityClass : loaded.capabilityClasses()) {
      EventHandler handler = capabilityClass.create();
      List<String> capabilities = new ArrayList<>();
      for (DiscoveredHandler declaration : capabilityClass.declarations()) {
        handlers.put(declaration.capability(),
            intercept(declaration.capability(), handler, interceptors));
        capabilities.add(declaration.capability());
      }
      run.instantiateHandler(capabilityClass.handlerClass(), handler, capabilities);
      logger.log(Level.INFO, "Loaded capabilities " + capabilities + " ("
          + capabilityClass.handlerClass().getName() + ") from " + capabilityClass.jarPath());
    }
    return handlers;
  }

  /**
   * Applies the interceptors that a capability name selects to that name's handler, or returns
   * the handler unchanged when the name selects no aspect or an aspect with no interceptor.
   */
  private EventHandler intercept(
      String capability, EventHandler handler,
      Map<String, InterceptedCapability.AppliedInterceptor> interceptors) {
    List<String> names = aspects.interceptorNamesFor(capability).orElse(List.of());
    if (names.isEmpty()) {
      return handler;
    }
    List<InterceptedCapability.AppliedInterceptor> applied = new ArrayList<>(names.size());
    for (String name : names) {
      applied.add(interceptors.get(name));
    }
    return new InterceptedCapability(handler, applied);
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
   * Reads the class files of a JAR and returns the names of its capability classes and its
   * interceptor classes. No class is loaded.
   *
   * <p>Entries are read through {@link JarFile#versionedStream()}, so a multi-release JAR
   * yields the same class files the class loader defines. Entries under {@code META-INF/},
   * {@code module-info.class} and {@code package-info.class} are skipped.
   * </p>
   *
   * @throws IllegalStateException if the JAR or a class entry cannot be read or parsed, or a
   *                               class declares both a capability and an interceptor name
   */
  private static ScannedJar scan(Path jarPath) {
    List<String> capabilityClassNames = new ArrayList<>();
    List<String> interceptorClassNames = new ArrayList<>();
    try (JarFile jarFile =
             new JarFile(jarPath.toFile(), true, ZipFile.OPEN_READ, Runtime.version())) {
      Iterator<JarEntry> entries = jarFile.versionedStream().iterator();
      while (entries.hasNext()) {
        JarEntry entry = entries.next();
        if (!isScannedClassEntry(entry)) {
          continue;
        }
        Set<String> descriptors = annotationDescriptors(jarPath, jarFile, entry);
        boolean capability = descriptors.stream().anyMatch(CAPABILITY_DESCRIPTORS::contains);
        boolean interceptor = descriptors.contains(INTERCEPTOR_NAME_DESCRIPTOR);
        String className = toClassName(entry.getName());
        if (capability && interceptor) {
          throw new IllegalStateException("Class " + className + " from " + jarPath
              + " declares both a capability and an interceptor name");
        }
        if (capability) {
          capabilityClassNames.add(className);
        } else if (interceptor) {
          interceptorClassNames.add(className);
        }
      }
    } catch (IOException | SecurityException e) {
      throw new IllegalStateException("Cannot read JAR: " + jarPath, e);
    }
    return new ScannedJar(capabilityClassNames, interceptorClassNames);
  }

  private static boolean isScannedClassEntry(JarEntry entry) {
    String name = entry.getName();
    String fileName = name.substring(name.lastIndexOf('/') + 1);
    return !entry.isDirectory()
        && name.endsWith(CLASS_SUFFIX)
        && !name.startsWith(META_INF)
        && !SKIPPED_CLASS_FILES.contains(fileName);
  }

  /**
   * Returns the descriptors of the runtime-visible annotations a class file carries.
   */
  private static Set<String> annotationDescriptors(Path jarPath, JarFile jarFile,
                                                   JarEntry entry) {
    byte[] bytes;
    try (InputStream in = jarFile.getInputStream(entry)) {
      bytes = in.readAllBytes();
    } catch (IOException | SecurityException e) {
      throw new IllegalStateException(
          "Cannot read class entry " + entry.getName() + " in JAR: " + jarPath, e);
    }
    try {
      Set<String> descriptors = new HashSet<>();
      ClassFile
          .of()
          .parse(bytes)
          .findAttribute(Attributes.runtimeVisibleAnnotations())
          .map(RuntimeVisibleAnnotationsAttribute::annotations)
          .orElse(List.of())
          .stream()
          .map(Annotation::className)
          .forEach(descriptor -> descriptors.add(descriptor.stringValue()));
      return descriptors;
    } catch (IllegalArgumentException e) {
      throw new IllegalStateException(
          "Cannot parse class entry " + entry.getName() + " in JAR: " + jarPath, e);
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
   * Loads an interceptor class without initializing it and reads its interceptor name.
   */
  private static InterceptorClass loadInterceptor(Path jarPath,
                                                  CapabilitiesJarClassLoader classLoader,
                                                  String className) {
    Class<?> loaded;
    try {
      loaded = classLoader.loadClass(className);
    } catch (ClassNotFoundException | LinkageError e) {
      throw new IllegalStateException(
          "Cannot load interceptor class " + className + " from " + jarPath, e);
    }
    if (!Interceptor.class.isAssignableFrom(loaded)) {
      throw new IllegalStateException("Interceptor class " + className + " from " + jarPath
          + " does not implement " + Interceptor.class.getName());
    }
    String name = interceptorName(jarPath, loaded);
    if (name.isBlank()) {
      throw new IllegalStateException("Interceptor class " + className + " from " + jarPath
          + " declares a blank interceptor name");
    }
    return new InterceptorClass(jarPath, classLoader, loaded.asSubclass(Interceptor.class), name);
  }

  /**
   * Reads the interceptor name of a loaded class. A class file that carries the annotation
   * without a usable {@code value} declares no interceptor name.
   */
  private static String interceptorName(Path jarPath, Class<?> loaded) {
    InterceptorName annotation = loaded.getAnnotation(InterceptorName.class);
    if (annotation == null) {
      throw noInterceptorName(jarPath, loaded, null);
    }
    try {
      return annotation.value();
    } catch (IncompleteAnnotationException | AnnotationTypeMismatchException e) {
      throw noInterceptorName(jarPath, loaded, e);
    }
  }

  private static IllegalStateException noInterceptorName(Path jarPath, Class<?> loaded,
                                                         Throwable cause) {
    return new IllegalStateException("Interceptor class " + loaded.getName() + " from " + jarPath
        + " declares no interceptor name", cause);
  }

  /**
   * Creates an instance with its no-arg constructor, with the JAR's class loader as the thread
   * context class loader. A static-initializer failure surfaces here, because loading does not
   * initialize the class.
   *
   * @param kind "capability" or "interceptor", for the failure message
   */
  private static <T> T instantiate(Class<? extends T> type, ClassLoader classLoader, String kind,
                                   Path jarPath) {
    Thread thread = Thread.currentThread();
    ClassLoader previous = thread.getContextClassLoader();
    thread.setContextClassLoader(classLoader);
    try {
      return type.getDeclaredConstructor().newInstance();
    } catch (InvocationTargetException e) {
      throw creationFailure(kind, type, jarPath, e.getCause());
    } catch (ExceptionInInitializerError e) {
      throw creationFailure(kind, type, jarPath, e.getCause() != null ? e.getCause() : e);
    } catch (ReflectiveOperationException | LinkageError e) {
      throw creationFailure(kind, type, jarPath, e);
    } finally {
      thread.setContextClassLoader(previous);
    }
  }

  private static IllegalStateException creationFailure(String kind, Class<?> type, Path jarPath,
                                                       Throwable cause) {
    return new IllegalStateException(
        "Cannot create " + kind + " class " + type.getName() + " from " + jarPath, cause);
  }

  /**
   * The capability class names and interceptor class names found in one JAR.
   */
  private record ScannedJar(List<String> capabilityClassNames,
                            List<String> interceptorClassNames) {
  }

  /**
   * Every capability and interceptor class loaded and checked in phase 1, in loading order.
   */
  private record LoadedClasses(List<CapabilityClass> capabilityClasses,
                               List<InterceptorClass> interceptorClasses) {
  }

  /**
   * A loaded capability class, its JAR and the capabilities it declares.
   */
  private record CapabilityClass(Path jarPath, CapabilitiesJarClassLoader classLoader,
                                 Class<? extends EventHandler> handlerClass,
                                 List<DiscoveredHandler> declarations) {

    /**
     * Creates the capability under its JAR's class loader and wraps it so that it also handles
     * events under that class loader.
     */
    EventHandler create() {
      EventHandler instance = instantiate(handlerClass, classLoader, "capability", jarPath);
      return new ContextClassLoaderEventHandler(instance, classLoader);
    }
  }

  /**
   * A loaded interceptor class, its JAR and its interceptor name.
   */
  private record InterceptorClass(Path jarPath, CapabilitiesJarClassLoader classLoader,
                                  Class<? extends Interceptor> interceptorClass, String name) {

    /**
     * Creates the interceptor under its JAR's class loader, which it also runs with.
     */
    InterceptedCapability.AppliedInterceptor create() {
      Interceptor instance = instantiate(interceptorClass, classLoader, "interceptor", jarPath);
      return new InterceptedCapability.AppliedInterceptor(name, instance, classLoader);
    }
  }
}
