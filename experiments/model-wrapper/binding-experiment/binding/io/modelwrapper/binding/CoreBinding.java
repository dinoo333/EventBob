package io.modelwrapper.binding;

import io.modelwrapper.agent.Binding;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Path;
import java.util.Collection;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.jar.JarEntry;

/**
 * Binds eight symbols of the core theory to events of io.eventbob.core. Experiment code.
 *
 * <p>A world is one JarHandlerLoader. A fluent's state argument is left out: the recorder numbers
 * the facts, and a fluent holds from its fact onward.
 */
public final class CoreBinding implements Consumer<Binding> {
  private static final String LOADER = "io.eventbob.core.JarHandlerLoader";
  private static final Map<Object, String> NAMES = new IdentityHashMap<>();

  @Override
  public void accept(Binding binding) {
    binding.symbols("BuiltIn", "InJar", "Declares", "DeclaresIName", "MarkedNameless", "Instantiated",
        "classOf", "CreatedFor");

    // World, sort Jar, core.V88 BuiltIn(n,b)
    binding.onReturn(LOADER, "<init>", (call, facts) -> {
      facts.world(call.self());
      Collection<Path> jars = call.arg(0);
      for (Path jar : jars) {
        facts.element("Jar", jar(jar));
      }
      Map<String, Object> builtIns = call.arg(2);
      builtIns.forEach((name, handler) -> facts.fact("BuiltIn", name, object(handler)));
    });
    binding.onEnter(LOADER, "loadHandlers", (call, facts) -> facts.world(call.self()));
    binding.onEnter(LOADER, "close", (call, facts) -> facts.world(call.self()));

    // core.V10 InJar(c,j): every class entry the scan reads
    binding.onEnter(LOADER, "annotationDescriptors", (call, facts) -> {
      Path jar = call.arg(0);
      JarEntry entry = call.arg(2);
      String name = entry.getName();
      String className = name.substring(0, name.length() - ".class".length()).replace('/', '.');
      facts.fact("InJar", className + "@" + jar(jar), jar(jar));
    });

    // core.V11 Declares(c,n): every capability declaration read from a loaded class
    binding.onReturn("io.eventbob.core.DiscoveredHandler", "<init>", (call, facts) -> {
      String capability = call.arg(0);
      Class<?> handlerClass = call.arg(1);
      facts.fact("Declares", type(handlerClass), capability);
    });

    // core.V57 DeclaresIName(c,x), and core.V91 MarkedNameless(c) for a blank or unusable name
    binding.onReturn(LOADER, "interceptorName", (call, facts) -> {
      Class<?> loaded = call.arg(1);
      String name = (String) call.result();
      if (name.isBlank()) {
        facts.fact("MarkedNameless", type(loaded));
      } else {
        facts.fact("DeclaresIName", type(loaded), name);
      }
    });
    binding.onEnter(LOADER, "noInterceptorName", (call, facts) -> {
      Class<?> loaded = call.arg(1);
      facts.fact("MarkedNameless", type(loaded));
    });

    // core.V14 Instantiated(s,h) and core.V8 classOf(h)
    binding.onReturn(LOADER, "instantiate", (call, facts) -> {
      Class<?> type = call.arg(0);
      facts.fact("Instantiated", object(call.result()));
      facts.fact("classOf", object(call.result()), type(type));
    });

    // core.V16 CreatedFor(s,l,j)
    binding.onReturn("io.eventbob.core.CapabilitiesJarClassLoader", "<init>", (call, facts) -> {
      URL url = call.arg(0);
      facts.fact("CreatedFor", object(call.self()), jar(Path.of(url.toURI())));
    });
  }

  private static String jar(Path path) {
    return path.toAbsolutePath().normalize().toString();
  }

  /** A class is named by its name and the JAR its class loader reads. */
  private static String type(Class<?> type) throws Exception {
    if (type.getClassLoader() instanceof URLClassLoader loader && loader.getURLs().length == 1) {
      return type.getName() + "@" + jar(Path.of(loader.getURLs()[0].toURI()));
    }
    return type.getName() + "@";
  }

  private static synchronized String object(Object object) {
    return NAMES.computeIfAbsent(object,
        o -> o.getClass().getSimpleName() + "#" + (NAMES.size() + 1));
  }
}
