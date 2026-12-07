package io.eventbob.core;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.jar.Attributes;
import java.util.jar.JarEntry;
import java.util.jar.JarOutputStream;
import java.util.jar.Manifest;
import java.util.stream.Stream;
import javax.tools.JavaCompiler;
import javax.tools.ToolProvider;

/**
 * Builds capabilities JARs for tests by compiling Java sources at test time.
 *
 * <p>Sources are compiled against the test JVM's {@code java.class.path}, so they can use
 * {@code io.eventbob.core}. A missing system Java compiler or a compile error fails the calling
 * test. Fixture sources must not declare classes in {@code io.eventbob.core}: that package
 * always resolves from the host.
 * </p>
 *
 * <p>Typical use:
 * </p>
 * <pre>
 * Path jar = TestCapabilitiesJars.capabilitiesJar(tempDir, "echo.jar", Map.of(
 *     "fixture.Echo", TestCapabilitiesJars.handlerSource("fixture.Echo",
 *         "&#64;io.eventbob.core.Capability(\"echo\")", "", "event.getPayload()")));
 * </pre>
 */
public final class TestCapabilitiesJars {

  private TestCapabilitiesJars() {
  }

  /**
   * Compiles sources and writes every resulting class file into a new JAR.
   *
   * @param dir      directory for the JAR and the compiler's work files
   * @param fileName file name of the JAR, for example {@code "echo.jar"}
   * @param sources  source text by fully qualified top-level class name
   * @return the path of the written JAR
   */
  public static Path capabilitiesJar(Path dir, String fileName, Map<String, String> sources) {
    return jar(dir.resolve(fileName), compile(dir, sources));
  }

  /**
   * Returns the source of a public {@link EventHandler} that responds with a payload.
   *
   * <p>The payload expression is evaluated inside {@code handle}, so it can use the parameters
   * {@code event}, {@code eventBuilder} and {@code dispatcher}.
   * </p>
   *
   * @param className   fully qualified class name, outside {@code io.eventbob.core}
   * @param annotations annotations placed on the class, for example
   *                    {@code "@io.eventbob.core.Capability(\"echo\")"}
   * @param members     extra members of the class (fields, constructors, methods)
   * @param payload     Java expression for the response payload
   * @return the source text
   */
  public static String handlerSource(String className, String annotations, String members,
                                     String payload) {
    int dot = className.lastIndexOf('.');
    return String.join("\n",
        "package " + className.substring(0, dot) + ";",
        annotations,
        "public class " + className.substring(dot + 1)
            + " implements io.eventbob.core.EventHandler {",
        members,
        "  @Override",
        "  public io.eventbob.core.Event handle(io.eventbob.core.Event event,",
        "      io.eventbob.core.EventBuilder eventBuilder,",
        "      io.eventbob.core.Dispatcher dispatcher) {",
        "    return eventBuilder.response(event).payload(" + payload + ").build();",
        "  }",
        "}");
  }

  /**
   * Returns the source of a public {@link Interceptor} that responds with a payload.
   *
   * <p>The payload expression is evaluated inside {@code intercept}, so it can use the parameters
   * {@code event}, {@code eventBuilder} and {@code next}, for example
   * {@code "\"mark:\" + next.proceed().getPayload()"}.
   * </p>
   *
   * @param className   fully qualified class name, outside {@code io.eventbob.core}
   * @param annotations annotations placed on the class, for example
   *                    {@code "@io.eventbob.core.InterceptorName(\"mark\")"}
   * @param members     extra members of the class (fields, constructors, methods)
   * @param payload     Java expression for the response payload
   * @return the source text
   */
  public static String interceptorSource(String className, String annotations, String members,
                                         String payload) {
    int dot = className.lastIndexOf('.');
    return String.join("\n",
        "package " + className.substring(0, dot) + ";",
        annotations,
        "public class " + className.substring(dot + 1)
            + " implements io.eventbob.core.Interceptor {",
        members,
        "  @Override",
        "  public io.eventbob.core.Event intercept(io.eventbob.core.Event event,",
        "      io.eventbob.core.EventBuilder eventBuilder,",
        "      io.eventbob.core.Interceptor.Next next) {",
        "    return eventBuilder.response(event).payload(" + payload + ").build();",
        "  }",
        "}");
  }

  /**
   * Compiles sources against the test classpath.
   *
   * @param workDir directory under which a fresh source and class directory is created
   * @param sources source text by fully qualified top-level class name
   * @return class file bytes by JAR entry name (for example {@code "fixture/Echo.class"})
   * @throws IllegalStateException if no system Java compiler exists or compilation fails
   */
  public static Map<String, byte[]> compile(Path workDir, Map<String, String> sources) {
    JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
    if (compiler == null) {
      throw new IllegalStateException("No system Java compiler: tests must run on a JDK");
    }
    try {
      Path root = Files.createTempDirectory(Files.createDirectories(workDir), "compile");
      Path sourceDir = Files.createDirectories(root.resolve("src"));
      Path classDir = Files.createDirectories(root.resolve("classes"));
      List<String> arguments = new ArrayList<>(List.of(
          "-proc:none",
          "-classpath", System.getProperty("java.class.path"),
          "-d", classDir.toString()));
      for (Map.Entry<String, String> source : sources.entrySet()) {
        Path file = sourceDir.resolve(source.getKey().replace('.', '/') + ".java");
        Files.createDirectories(file.getParent());
        Files.writeString(file, source.getValue());
        arguments.add(file.toString());
      }
      ByteArrayOutputStream diagnostics = new ByteArrayOutputStream();
      int status = compiler.run(null, diagnostics, diagnostics, arguments.toArray(String[]::new));
      if (status != 0) {
        throw new IllegalStateException("Fixture compilation failed (" + status + "): "
            + diagnostics.toString(StandardCharsets.UTF_8));
      }
      return readClassFiles(classDir);
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  /**
   * Writes a JAR with a default manifest.
   *
   * @param jarPath path of the JAR to write
   * @param entries entry bytes by entry name
   * @return {@code jarPath}
   */
  public static Path jar(Path jarPath, Map<String, byte[]> entries) {
    Manifest manifest = new Manifest();
    manifest.getMainAttributes().put(Attributes.Name.MANIFEST_VERSION, "1.0");
    return jar(jarPath, manifest, entries);
  }

  /**
   * Writes a JAR with the given manifest.
   *
   * @param jarPath  path of the JAR to write
   * @param manifest the JAR manifest
   * @param entries  entry bytes by entry name
   * @return {@code jarPath}
   */
  public static Path jar(Path jarPath, Manifest manifest, Map<String, byte[]> entries) {
    try (OutputStream file = Files.newOutputStream(jarPath);
         JarOutputStream jar = new JarOutputStream(file, manifest)) {
      for (Map.Entry<String, byte[]> entry : entries.entrySet()) {
        jar.putNextEntry(new JarEntry(entry.getKey()));
        jar.write(entry.getValue());
        jar.closeEntry();
      }
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
    return jarPath;
  }

  private static Map<String, byte[]> readClassFiles(Path classDir) throws IOException {
    Map<String, byte[]> classFiles = new TreeMap<>();
    try (Stream<Path> files = Files.walk(classDir)) {
      for (Path file : files.filter(Files::isRegularFile).toList()) {
        String entryName = classDir.relativize(file).toString().replace('\\', '/');
        classFiles.put(entryName, Files.readAllBytes(file));
      }
    }
    return classFiles;
  }
}
