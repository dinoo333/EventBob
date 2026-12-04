package io.eventbob.core;

import static io.eventbob.core.TestCapabilitiesJars.capabilitiesJar;
import static io.eventbob.core.TestCapabilitiesJars.compile;
import static io.eventbob.core.TestCapabilitiesJars.handlerSource;
import static io.eventbob.core.TestCapabilitiesJars.jar;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.io.IOException;
import java.io.InputStream;
import java.lang.classfile.ClassFile;
import java.lang.constant.ClassDesc;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicReference;
import java.util.jar.Attributes;
import java.util.jar.JarOutputStream;
import java.util.jar.Manifest;
import java.util.zip.ZipException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class JarHandlerLoaderTest {

  /** Constructor body of a capability that must never be created. */
  private static final String REFUSING_CONSTRUCTOR =
      "  public %s() { throw new RuntimeException(\"constructor ran\"); }";

  @TempDir
  Path tempDir;

  private HandlerLoader loader;

  @AfterEach
  void closeLoader() throws Exception {
    if (loader != null) {
      loader.close();
    }
  }

  // --- JAR access ---

  @Test
  void loadHandlers_withMissingJar_throwsIoException() {
    Path missingJar = tempDir.resolve("missing.jar");

    assertThatThrownBy(() -> load(missingJar))
        .isInstanceOf(IOException.class)
        .hasMessageContaining("JAR file not found")
        .hasMessageContaining(missingJar.toString());
  }

  @Test
  void loadHandlers_withNonReadableJar_throwsIoException() throws IOException {
    Path nonReadableJar = Files.createFile(tempDir.resolve("nonreadable.jar"));
    assumeTrue(nonReadableJar.toFile().setReadable(false) && !Files.isReadable(nonReadableJar),
        "the file system does not enforce read permissions for this user");

    assertThatThrownBy(() -> load(nonReadableJar))
        .isInstanceOf(IOException.class)
        .hasMessageContaining("not readable");
  }

  @Test
  void loadHandlers_withEmptyList_returnsEmptyMap() throws IOException {
    assertThat(load()).isEmpty();
  }

  @Test
  void loadHandlers_withEmptyJar_aborts() throws IOException {
    Path emptyJar = emptyJar();

    assertThatThrownBy(() -> load(emptyJar))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("Capabilities JAR contributes no capability: " + emptyJar);
  }

  @Test
  void loadHandlers_withOnlyNonCapabilityClasses_aborts() {
    Path jarPath = capabilitiesJar(tempDir, "no-capability.jar", Map.of(
        "fxnone.Undeclared", handlerSource("fxnone.Undeclared", "", "", "\"undeclared\"")));

    assertThatThrownBy(() -> load(jarPath))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("Capabilities JAR contributes no capability: " + jarPath);
  }

  @Test
  void loadHandlers_withEmptyJarAfterCapabilityJar_abortsBeforeAnyCapabilityIsCreated()
      throws IOException {
    Path capabilityJar = capabilitiesJar(tempDir, "refusing-first.jar", Map.of(
        "fxfirst.Refuses", refusing("fxfirst.Refuses", "first")));
    Path emptyJar = emptyJar();

    assertThatThrownBy(() -> load(capabilityJar, emptyJar))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("Capabilities JAR contributes no capability: " + emptyJar);
  }

  @Test
  void loadHandlers_withMalformedJar_aborts() throws IOException {
    Path malformedJar = Files.writeString(tempDir.resolve("malformed.jar"), "Not a JAR file");

    assertThatThrownBy(() -> load(malformedJar))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining(malformedJar.toString())
        .hasCauseInstanceOf(ZipException.class);
  }

  @Test
  void loadHandlers_withUnparseableClassEntry_abortsNamingJarAndEntry() {
    Map<String, byte[]> entries = new HashMap<>(compile(tempDir, Map.of(
        "fxparse.Valid", handlerSource("fxparse.Valid", "@io.eventbob.core.Capability(\"valid\")",
            "", "\"valid\""))));
    entries.put("fxparse/Broken.class", "not a class file".getBytes(StandardCharsets.UTF_8));
    Path jarPath = jar(tempDir.resolve("unparseable.jar"), entries);

    assertThatThrownBy(() -> load(jarPath))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("fxparse/Broken.class")
        .hasMessageContaining(jarPath.toString())
        .hasCauseInstanceOf(IllegalArgumentException.class);
  }

  // --- registration ---

  @Test
  void loadHandlers_withSeveralJarsAndCapabilities_registersEachCapability() throws IOException {
    Path jarA = capabilitiesJar(tempDir, "a.jar", Map.of(
        "fxa.First", handlerSource("fxa.First", "@io.eventbob.core.Capability(\"first\")", "",
            "\"first\""),
        "fxa.Second", handlerSource("fxa.Second", "@io.eventbob.core.Capability(\"second\")", "",
            "\"second\"")));
    Path jarB = capabilitiesJar(tempDir, "b.jar", Map.of(
        "fxb.Multi", handlerSource("fxb.Multi",
            "@io.eventbob.core.Capability(\"third\") @io.eventbob.core.Capability(\"fourth\")",
            "", "\"multi\"")));

    Map<String, EventHandler> handlers = load(jarA, jarB);

    assertThat(handlers).containsOnlyKeys("first", "second", "third", "fourth");
    assertThat(call(handlers.get("first"))).isEqualTo("first");
    assertThat(call(handlers.get("second"))).isEqualTo("second");
    assertThat(call(handlers.get("third"))).isEqualTo("multi");
    assertThat(handlers.get("first")).isNotSameAs(handlers.get("second"));
    assertThat(handlers.get("third")).isSameAs(handlers.get("fourth"));
  }

  @Test
  void loadHandlers_withMultiReleaseJar_usesTheVersionedClassFile() throws IOException {
    Map<String, byte[]> base = compile(tempDir, Map.of(
        "fxmr.Versioned", handlerSource("fxmr.Versioned", "", "", "\"base\"")));
    Map<String, byte[]> versioned = compile(tempDir, Map.of(
        "fxmr.Versioned", handlerSource("fxmr.Versioned", "@io.eventbob.core.Capability(\"mr\")",
            "", "\"versioned\"")));
    Map<String, byte[]> entries = new HashMap<>(base);
    entries.put("META-INF/versions/9/fxmr/Versioned.class",
        versioned.get("fxmr/Versioned.class"));
    Manifest manifest = manifest();
    manifest.getMainAttributes().put(Attributes.Name.MULTI_RELEASE, "true");
    Path jarPath = jar(tempDir.resolve("multi-release.jar"), manifest, entries);

    Map<String, EventHandler> handlers = load(jarPath);

    assertThat(handlers).containsOnlyKeys("mr");
    assertThat(call(handlers.get("mr"))).isEqualTo("versioned");
  }

  @Test
  void loadHandlers_withVersionsDirectoryInPlainJar_ignoresIt() throws IOException {
    Map<String, byte[]> entries = new HashMap<>(compile(tempDir, Map.of(
        "fxplain.Plain", handlerSource("fxplain.Plain", "@io.eventbob.core.Capability(\"plain\")",
            "", "\"plain\""))));
    entries.put("META-INF/versions/99/x/Y.class",
        "not a class file".getBytes(StandardCharsets.UTF_8));
    Path jarPath = jar(tempDir.resolve("plain.jar"), entries);

    Map<String, EventHandler> handlers = load(jarPath);

    assertThat(handlers).containsOnlyKeys("plain");
  }

  @Test
  void loadHandlers_withJarCarryingItsOwnCoreCopy_registersCapability() throws IOException {
    Map<String, byte[]> entries = new HashMap<>(compile(tempDir, Map.of(
        "fxcore.Own", handlerSource("fxcore.Own", "@io.eventbob.core.Capability(\"own\")", "",
            "\"own\""))));
    for (Class<?> coreClass : List.of(EventHandler.class, Capability.class, Capabilities.class,
        Event.class, EventBuilder.class, Dispatcher.class)) {
      entries.put(coreClass.getName().replace('.', '/') + ".class", classBytes(coreClass));
    }
    Path jarPath = jar(tempDir.resolve("own-core.jar"), entries);

    Map<String, EventHandler> handlers = load(jarPath);

    assertThat(handlers).containsOnlyKeys("own");
    assertThat(call(handlers.get("own"))).isEqualTo("own");
  }

  // --- startup aborts ---

  @Test
  void loadHandlers_withSameJarTwice_abortsBeforeAnyCapabilityIsCreated() {
    Path jarPath = capabilitiesJar(tempDir, "dup.jar", Map.of(
        "fxdup.Refuses", refusing("fxdup.Refuses", "dup")));

    assertThatThrownBy(() -> load(jarPath, jarPath))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("Duplicate capability: dup (" + jarPath + ", " + jarPath + ")");
  }

  @Test
  void loadHandlers_withDuplicateAcrossJars_abortsBeforeAnyCapabilityIsCreated() {
    Path jarA = capabilitiesJar(tempDir, "dup-a.jar", Map.of(
        "fxdupa.Refuses", refusing("fxdupa.Refuses", "dup")));
    Path jarB = capabilitiesJar(tempDir, "dup-b.jar", Map.of(
        "fxdupb.Other", handlerSource("fxdupb.Other", "@io.eventbob.core.Capability(\"dup\")", "",
            "\"other\"")));

    assertThatThrownBy(() -> load(jarA, jarB))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("Duplicate capability: dup (" + jarA + ", " + jarB + ")");
  }

  @Test
  void loadHandlers_withUnloadableCapabilityClass_abortsBeforeAnyCapabilityIsCreated() {
    Path refusingJar = capabilitiesJar(tempDir, "refusing.jar", Map.of(
        "fxref.Refuses", refusing("fxref.Refuses", "refuses")));
    Map<String, byte[]> entries = new HashMap<>(compile(tempDir, Map.of(
        "absent.AbsentBase", "package absent; public abstract class AbsentBase {}",
        "fxun.Unloadable", handlerSource("fxun.Unloadable",
            "@io.eventbob.core.Capability(\"unloadable\")", "", "\"unloadable\"")
            .replace("public class Unloadable", "public class Unloadable extends absent.AbsentBase")
    )));
    entries.remove("absent/AbsentBase.class");
    Path unloadableJar = jar(tempDir.resolve("unloadable.jar"), entries);

    assertThatThrownBy(() -> load(refusingJar, unloadableJar))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("Cannot load capability class fxun.Unloadable")
        .hasMessageContaining(unloadableJar.toString())
        .hasCauseInstanceOf(NoClassDefFoundError.class);
  }

  @Test
  void loadHandlers_withUnloadableNonCapabilityClass_loadsCapabilities() throws IOException {
    Map<String, byte[]> entries = new HashMap<>(compile(tempDir, Map.of(
        "absent.AbsentBase", "package absent; public abstract class AbsentBase {}",
        "fxok.Helper", "package fxok; public class Helper extends absent.AbsentBase {}",
        "fxok.Fine", handlerSource("fxok.Fine", "@io.eventbob.core.Capability(\"fine\")", "",
            "\"fine\""))));
    entries.remove("absent/AbsentBase.class");
    Path jarPath = jar(tempDir.resolve("tolerated.jar"), entries);

    Map<String, EventHandler> handlers = load(jarPath);

    assertThat(handlers).containsOnlyKeys("fine");
    assertThat(call(handlers.get("fine"))).isEqualTo("fine");
  }

  @Test
  void loadHandlers_withCapabilityClassNotAnEventHandler_aborts() {
    Path jarPath = capabilitiesJar(tempDir, "not-handler.jar", Map.of(
        "fxnh.NotHandler",
        "package fxnh; @io.eventbob.core.Capability(\"nh\") public class NotHandler {}"));

    assertThatThrownBy(() -> load(jarPath))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("fxnh.NotHandler")
        .hasMessageContaining(jarPath.toString())
        .hasMessageContaining("does not implement io.eventbob.core.EventHandler");
  }

  @Test
  void loadHandlers_withEmptyCapabilitiesDeclaration_aborts() {
    Path jarPath = capabilitiesJar(tempDir, "empty-declaration.jar", Map.of(
        "fxempty.Empty", handlerSource("fxempty.Empty", "@io.eventbob.core.Capabilities({})", "",
            "\"empty\"")));

    assertThatThrownBy(() -> load(jarPath))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("fxempty.Empty")
        .hasMessageContaining(jarPath.toString())
        .hasMessageContaining("declares no capability");
  }

  @Test
  void loadHandlers_withBlankCapabilityName_abortsNamingJarAndClass() {
    Path jarPath = capabilitiesJar(tempDir, "blank.jar", Map.of(
        "fxblank.Blank", handlerSource("fxblank.Blank", "@io.eventbob.core.Capability(\" \")", "",
            "\"blank\"")));

    assertThatThrownBy(() -> load(jarPath))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("fxblank.Blank")
        .hasMessageContaining(jarPath.toString())
        .hasMessageContaining("blank capability name")
        .hasCauseInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void loadHandlers_whenConstructorThrows_abortsWithTheOriginalCause() {
    Path jarPath = capabilitiesJar(tempDir, "failing.jar", Map.of(
        "fxfail.Refuses", refusing("fxfail.Refuses", "refuses")));

    assertThatThrownBy(() -> load(jarPath))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("Cannot create capability class fxfail.Refuses from " + jarPath)
        .cause()
        .isExactlyInstanceOf(RuntimeException.class)
        .hasMessage("constructor ran");
  }

  @Test
  void loadHandlers_withoutNoArgConstructor_aborts() {
    Path jarPath = capabilitiesJar(tempDir, "no-arg.jar", Map.of(
        "fxargs.NeedsArg", handlerSource("fxargs.NeedsArg",
            "@io.eventbob.core.Capability(\"args\")",
            "  public NeedsArg(String required) {}", "\"args\"")));

    assertThatThrownBy(() -> load(jarPath))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("Cannot create capability class fxargs.NeedsArg")
        .hasCauseInstanceOf(NoSuchMethodException.class);
  }

  @Test
  void loadHandlers_whenStaticInitializerThrows_abortsWithTheOriginalCause() {
    Path jarPath = capabilitiesJar(tempDir, "static.jar", Map.of(
        "fxstatic.Broken", handlerSource("fxstatic.Broken",
            "@io.eventbob.core.Capability(\"static\")",
            "  static { if (true) { throw new IllegalStateException(\"static failure\"); } }",
            "\"static\"")));

    assertThatThrownBy(() -> load(jarPath))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("Cannot create capability class fxstatic.Broken")
        .cause()
        .isExactlyInstanceOf(IllegalStateException.class)
        .hasMessage("static failure");
  }

  // --- class loaders held open ---

  @Test
  void handle_afterLoad_loadsClassesAndReadsResourcesFromTheJar() throws IOException {
    Path jarPath = lazyJar();

    Map<String, EventHandler> handlers = load(jarPath);

    assertThat(call(handlers.get("lazy-class"))).isEqualTo("lazy");
    assertThat(call(handlers.get("resource"))).isEqualTo("data");
  }

  @Test
  void handle_afterClose_cannotLoadClassesOrReadResourcesFromTheJar() throws Exception {
    Path jarPath = lazyJar();
    Map<String, EventHandler> handlers = load(jarPath);

    loader.close();

    assertThatThrownBy(() -> call(handlers.get("lazy-class")))
        .isInstanceOf(NoClassDefFoundError.class);
    assertThat(call(handlers.get("resource"))).isEqualTo("no resource");
  }

  // --- isolation and thread context class loader ---

  @Test
  void handle_resolvesEachJarsOwnLibraryCopyBeforeTheHosts() throws IOException {
    String version = "package fixturelib; public final class Version {"
        + " public static String value() { return \"%s\"; } }";
    Path jarA = capabilitiesJar(tempDir, "lib-a.jar", Map.of(
        "fixturelib.Version", version.formatted("A"),
        "fxisoa.OnlyInA", "package fxisoa; public class OnlyInA {}",
        "fxisoa.ReportA", handlerSource("fxisoa.ReportA",
            "@io.eventbob.core.Capability(\"report-a\")",
            "", "fixturelib.Version.value()")));
    Path jarB = capabilitiesJar(tempDir, "lib-b.jar", Map.of(
        "fixturelib.Version", version.formatted("B"),
        "fxisob.ReportB", handlerSource("fxisob.ReportB",
            "@io.eventbob.core.Capability(\"report-b\")",
            String.join("\n",
                "  private static String seesA() {",
                "    try {",
                "      Class.forName(\"fxisoa.OnlyInA\", false, ReportB.class.getClassLoader());",
                "      return \"sees A\";",
                "    } catch (ClassNotFoundException e) {",
                "      return \"isolated\";",
                "    }",
                "  }"),
            "fixturelib.Version.value() + \"|\" + seesA()")));

    Map<String, EventHandler> handlers = load(jarA, jarB);

    assertThat(fixturelib.Version.value()).isEqualTo("host");
    assertThat(call(handlers.get("report-a"))).isEqualTo("A");
    assertThat(call(handlers.get("report-b"))).isEqualTo("B|isolated");
  }

  @Test
  void handle_readsEachJarsOwnResourceCopyBeforeTheHosts() throws IOException {
    Map<String, byte[]> entries = new HashMap<>(compile(tempDir, Map.of(
        "fxres.ReadsVersion", handlerSource("fxres.ReadsVersion",
            "@io.eventbob.core.Capability(\"resource-version\")",
            String.join("\n",
                "  private static String read() {",
                "    ClassLoader loader = ReadsVersion.class.getClassLoader();",
                "    String name = \"fixturelib/version.txt\";",
                "    try (java.io.InputStream in = loader.getResourceAsStream(name)) {",
                "      java.util.List<java.net.URL> all =",
                "          java.util.Collections.list(loader.getResources(name));",
                "      return new String(in.readAllBytes()) + \"|\" + all.size() + \"|\"",
                "          + all.get(0).equals(loader.getResource(name));",
                "    } catch (java.io.IOException e) {",
                "      throw new java.io.UncheckedIOException(e);",
                "    }",
                "  }"),
            "read()"))));
    entries.put("fixturelib/version.txt", "jar".getBytes(StandardCharsets.UTF_8));
    Path jarPath = jar(tempDir.resolve("resource.jar"), entries);
    assertHostResource("fixturelib/version.txt");

    Map<String, EventHandler> handlers = load(jarPath);

    assertThat(call(handlers.get("resource-version"))).isEqualTo("jar|2|true");
  }

  @Test
  void handle_resolvesJdkClassesFromThePlatformBeforeTheJar() throws IOException {
    Map<String, byte[]> entries = new HashMap<>(compile(tempDir, Map.of(
        "fxjdk.SeesJdk", handlerSource("fxjdk.SeesJdk",
            "@io.eventbob.core.Capability(\"sees-jdk\")", "",
            "javax.sql.RowSet.class.isInterface()"))));
    entries.put("javax/sql/RowSet.class", ClassFile.of().build(
        ClassDesc.of("javax.sql.RowSet"),
        classBuilder -> classBuilder.withFlags(ClassFile.ACC_PUBLIC)));
    Path jarPath = jar(tempDir.resolve("fake-jdk.jar"), entries);

    Map<String, EventHandler> handlers = load(jarPath);

    assertThat(call(handlers.get("sees-jdk"))).isEqualTo(true);
  }

  @Test
  void contextClassLoader_isTheJarsDuringCreationAndHandleAndTheCallersOtherwise()
      throws IOException {
    Path jarPath = capabilitiesJar(tempDir, "tccl.jar", Map.of(
        "fxtccl.Probe", handlerSource("fxtccl.Probe", "@io.eventbob.core.Capability(\"tccl\")",
            String.join("\n",
                "  private final boolean createdUnderJar = underJar();",
                "  private static boolean underJar() {",
                "    return Thread.currentThread().getContextClassLoader()",
                "        == Probe.class.getClassLoader();",
                "  }",
                "  private Object probe(io.eventbob.core.Event event,",
                "      io.eventbob.core.EventBuilder eventBuilder,",
                "      io.eventbob.core.Dispatcher dispatcher) {",
                "    boolean handlingUnderJar = underJar();",
                "    Object sent = dispatcher.send(eventBuilder.request(event, \"other\").build(),",
                "        (error, failed) -> null, 5000).getPayload();",
                "    return java.util.List.of(",
                "        createdUnderJar, handlingUnderJar, sent, underJar());",
                "  }"),
            "probe(event, eventBuilder, dispatcher)")));
    Thread thread = Thread.currentThread();
    ClassLoader testClassLoader = thread.getContextClassLoader();

    Map<String, EventHandler> handlers = load(jarPath);

    assertThat(thread.getContextClassLoader()).isSameAs(testClassLoader);
    try (URLClassLoader callerClassLoader = new URLClassLoader(new URL[0], null)) {
      AtomicReference<ClassLoader> atSend = new AtomicReference<>();
      Dispatcher recording = (event, onError) -> {
        atSend.set(Thread.currentThread().getContextClassLoader());
        return CompletableFuture.completedFuture(
            Event.builder().source("other").target("tccl").payload("sent").build());
      };
      thread.setContextClassLoader(callerClassLoader);
      try {
        Object payload = handlers
            .get("tccl")
            .handle(request("tccl"), EventBuilder.builder().build(), recording)
            .getPayload();

        assertThat(payload).isEqualTo(List.of(true, true, "sent", true));
        assertThat(atSend.get()).isSameAs(callerClassLoader);
        assertThat(thread.getContextClassLoader()).isSameAs(callerClassLoader);
      } finally {
        thread.setContextClassLoader(testClassLoader);
      }
    }
  }

  // --- helpers ---

  private Map<String, EventHandler> load(Path... jarPaths) throws IOException {
    loader = HandlerLoader.jarLoader(List.of(jarPaths));
    return loader.loadHandlers();
  }

  /**
   * Fails the test unless the host test classpath carries the resource, so a JAR-first read is
   * not vacuous.
   */
  private static void assertHostResource(String name) {
    assertThat(JarHandlerLoaderTest.class.getClassLoader().getResource(name))
        .as("host test resource " + name)
        .isNotNull();
  }

  private Path emptyJar() throws IOException {
    Path emptyJar = tempDir.resolve("empty.jar");
    try (JarOutputStream ignored = new JarOutputStream(Files.newOutputStream(emptyJar))) {
      // An empty but valid JAR.
    }
    return emptyJar;
  }

  private Path lazyJar() {
    Map<String, byte[]> entries = new HashMap<>(compile(tempDir, Map.of(
        "fxlazy.Lazy", "package fxlazy; public class Lazy { public String value() {"
            + " return \"lazy\"; } }",
        "fxlazy.UsesLazy", handlerSource("fxlazy.UsesLazy",
            "@io.eventbob.core.Capability(\"lazy-class\")", "", "new Lazy().value()"),
        "fxlazy.ReadsResource", handlerSource("fxlazy.ReadsResource",
            "@io.eventbob.core.Capability(\"resource\")",
            String.join("\n",
                "  private static String read() {",
                "    try (java.io.InputStream in =",
                "        ReadsResource.class.getResourceAsStream(\"/fxlazy/data.txt\")) {",
                "      return in == null ? \"no resource\" : new String(in.readAllBytes());",
                "    } catch (java.io.IOException e) {",
                "      throw new java.io.UncheckedIOException(e);",
                "    }",
                "  }"),
            "read()"))));
    entries.put("fxlazy/data.txt", "data".getBytes(StandardCharsets.UTF_8));
    return jar(tempDir.resolve("lazy.jar"), entries);
  }

  private static Object call(EventHandler handler) {
    return handler.handle(request("test"), EventBuilder.builder().build(), null).getPayload();
  }

  private static Event request(String target) {
    return Event.builder().source("caller").target(target).build();
  }

  private static Manifest manifest() {
    Manifest manifest = new Manifest();
    manifest.getMainAttributes().put(Attributes.Name.MANIFEST_VERSION, "1.0");
    return manifest;
  }

  private static byte[] classBytes(Class<?> type) throws IOException {
    String resource = type.getSimpleName() + ".class";
    try (InputStream in = type.getResourceAsStream(resource)) {
      assertThat(in).as(resource).isNotNull();
      return in.readAllBytes();
    }
  }

  /**
   * Source of a capability class whose constructor throws "constructor ran".
   */
  private static String refusing(String className, String capability) {
    String simpleName = className.substring(className.lastIndexOf('.') + 1);
    return handlerSource(className, "@io.eventbob.core.Capability(\"" + capability + "\")",
        REFUSING_CONSTRUCTOR.formatted(simpleName), "\"refuses\"");
  }
}
