package io.eventbob.core;

import static io.eventbob.core.TestCapabilitiesJars.capabilitiesJar;
import static io.eventbob.core.TestCapabilitiesJars.compile;
import static io.eventbob.core.TestCapabilitiesJars.handlerSource;
import static io.eventbob.core.TestCapabilitiesJars.interceptorSource;
import static io.eventbob.core.TestCapabilitiesJars.jar;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.io.IOException;
import java.io.InputStream;
import java.lang.classfile.ClassFile;
import java.lang.classfile.attribute.RuntimeVisibleAnnotationsAttribute;
import java.lang.constant.ClassDesc;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicReference;
import java.util.jar.Attributes;
import java.util.jar.JarOutputStream;
import java.util.jar.Manifest;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;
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
        .hasMessage("JAR contributes neither a capability nor an interceptor: " + emptyJar);
  }

  @Test
  void loadHandlers_withOnlyNonCapabilityClasses_aborts() {
    Path jarPath = capabilitiesJar(tempDir, "no-capability.jar", Map.of(
        "fxnone.Undeclared", handlerSource("fxnone.Undeclared", "", "", "\"undeclared\"")));

    assertThatThrownBy(() -> load(jarPath))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("JAR contributes neither a capability nor an interceptor: " + jarPath);
  }

  @Test
  void loadHandlers_withEmptyJarAfterCapabilityJar_abortsBeforeAnyCapabilityIsCreated()
      throws IOException {
    Path capabilityJar = capabilitiesJar(tempDir, "refusing-first.jar", Map.of(
        "fxfirst.Refuses", refusing("fxfirst.Refuses", "first")));
    Path emptyJar = emptyJar();

    assertThatThrownBy(() -> load(capabilityJar, emptyJar))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("JAR contributes neither a capability nor an interceptor: " + emptyJar);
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

  // --- interceptors ---

  @Test
  void loadHandlers_withInterceptorJar_createsInterceptors() throws IOException {
    Path interceptorJar = capabilitiesJar(tempDir, "mark.jar", Map.of(
        "fxmark.Mark", interceptorSource("fxmark.Mark",
            "@io.eventbob.core.InterceptorName(\"mark\")",
            String.join("\n",
                "  private final boolean createdUnderJar =",
                "      Thread.currentThread().getContextClassLoader()",
                "          == Mark.class.getClassLoader();"),
            "java.util.List.of(createdUnderJar, next.proceed().getPayload())")));
    Path capabilityJar = capabilitiesJar(tempDir, "cap.jar", Map.of(
        "fxcap.Cap", handlerSource("fxcap.Cap", "@io.eventbob.core.Capability(\"cap\")", "",
            "\"cap\"")));

    Map<String, EventHandler> handlers =
        load(aspect("cap", "mark"), Map.of(), interceptorJar, capabilityJar);

    assertThat(handlers).containsOnlyKeys("cap");
    assertThat(handlers.get("cap")).isInstanceOf(InterceptedCapability.class);
    assertThat(call(handlers.get("cap"))).isEqualTo(List.of(true, "cap"));
  }

  @Test
  void loadHandlers_withInterceptorOnlyJar_loadsCapabilitiesFromOtherJars() throws IOException {
    Path interceptorJar = capabilitiesJar(tempDir, "only-interceptors.jar", Map.of(
        "fxonly.Mark", markInterceptor("fxonly.Mark", "mark")));
    Path capabilityJar = capabilitiesJar(tempDir, "cap.jar", Map.of(
        "fxcap.Cap", handlerSource("fxcap.Cap", "@io.eventbob.core.Capability(\"cap\")", "",
            "\"cap\"")));

    Map<String, EventHandler> handlers = load(interceptorJar, capabilityJar);

    assertThat(handlers).containsOnlyKeys("cap");
    assertThat(call(handlers.get("cap"))).isEqualTo("cap");
  }

  @Test
  void loadHandlers_withJarContributingNeither_throws() {
    Path jarPath = capabilitiesJar(tempDir, "neither.jar", Map.of(
        "fxneither.Unnamed", interceptorSource("fxneither.Unnamed", "", "",
            "next.proceed().getPayload()"),
        "fxneither.Undeclared", handlerSource("fxneither.Undeclared", "", "",
            "\"undeclared\"")));

    assertThatThrownBy(() -> load(jarPath))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("JAR contributes neither a capability nor an interceptor: " + jarPath);
  }

  @Test
  void loadHandlers_interceptorAndCapabilityJarsDoNotSeeEachOthersClasses() throws IOException {
    Path interceptorJar = capabilitiesJar(tempDir, "probe-interceptor.jar", Map.of(
        "fxiso.OnlyInInterceptorJar", "package fxiso; public class OnlyInInterceptorJar {}",
        "fxiso.Probe", interceptorSource("fxiso.Probe",
            "@io.eventbob.core.InterceptorName(\"probe\")", seesMethod("Probe"),
            "\"interceptor sees own \" + sees(\"fxiso.OnlyInInterceptorJar\")"
                + " + \", other \" + sees(\"fxisc.OnlyInCapabilityJar\")"
                + " + \"|\" + next.proceed().getPayload()")));
    Path capabilityJar = capabilitiesJar(tempDir, "probe-capability.jar", Map.of(
        "fxisc.OnlyInCapabilityJar", "package fxisc; public class OnlyInCapabilityJar {}",
        "fxisc.Probed", handlerSource("fxisc.Probed",
            "@io.eventbob.core.Capability(\"probed\")", seesMethod("Probed"),
            "\"capability sees own \" + sees(\"fxisc.OnlyInCapabilityJar\")"
                + " + \", other \" + sees(\"fxiso.OnlyInInterceptorJar\")")));

    Map<String, EventHandler> handlers =
        load(aspect("probed", "probe"), Map.of(), interceptorJar, capabilityJar);

    assertThat(call(handlers.get("probed"))).isEqualTo(
        "interceptor sees own true, other false|capability sees own true, other false");
  }

  @Test
  void loadHandlers_interceptorJarsDoNotSeeEachOthersClasses() throws IOException {
    Path jarA = capabilitiesJar(tempDir, "probe-a.jar", Map.of(
        "fxia.OnlyInA", "package fxia; public class OnlyInA {}",
        "fxia.ProbeA", interceptorSource("fxia.ProbeA",
            "@io.eventbob.core.InterceptorName(\"probe-a\")", seesMethod("ProbeA"),
            "\"a sees own \" + sees(\"fxia.OnlyInA\") + \", other \" + sees(\"fxib.OnlyInB\")"
                + " + \"|\" + next.proceed().getPayload()")));
    Path jarB = capabilitiesJar(tempDir, "probe-b.jar", Map.of(
        "fxib.OnlyInB", "package fxib; public class OnlyInB {}",
        "fxib.ProbeB", interceptorSource("fxib.ProbeB",
            "@io.eventbob.core.InterceptorName(\"probe-b\")", seesMethod("ProbeB"),
            "\"b sees own \" + sees(\"fxib.OnlyInB\") + \", other \" + sees(\"fxia.OnlyInA\")"
                + " + \"|\" + next.proceed().getPayload()")));
    Path capabilityJar = capabilitiesJar(tempDir, "cap.jar", Map.of(
        "fxcap.Cap", handlerSource("fxcap.Cap", "@io.eventbob.core.Capability(\"cap\")", "",
            "\"cap\"")));

    Map<String, EventHandler> handlers =
        load(aspect("cap", "probe-a", "probe-b"), Map.of(), jarA, jarB, capabilityJar);

    assertThat(call(handlers.get("cap"))).isEqualTo(
        "a sees own true, other false|b sees own true, other false|cap");
  }

  @Test
  void loadHandlers_interceptorUsesItsOwnLibraryVersion() throws IOException {
    String version = "package fixturelib; public final class Version {"
        + " public static String value() { return \"%s\"; } }";
    Path interceptorJar = capabilitiesJar(tempDir, "version-interceptor.jar", Map.of(
        "fixturelib.Version", version.formatted("I"),
        "fxvi.Reports", interceptorSource("fxvi.Reports",
            "@io.eventbob.core.InterceptorName(\"reports\")", "",
            "fixturelib.Version.value() + \"|\" + next.proceed().getPayload()")));
    Path capabilityJar = capabilitiesJar(tempDir, "version-capability.jar", Map.of(
        "fixturelib.Version", version.formatted("C"),
        "fxvc.Reported", handlerSource("fxvc.Reported",
            "@io.eventbob.core.Capability(\"reported\")", "", "fixturelib.Version.value()")));

    Map<String, EventHandler> handlers =
        load(aspect("reported", "reports"), Map.of(), interceptorJar, capabilityJar);

    assertThat(fixturelib.Version.value()).isEqualTo("host");
    assertThat(call(handlers.get("reported"))).isEqualTo("I|C");
  }

  @Test
  void loadHandlers_withDuplicateInterceptorName_throws() throws IOException {
    Path withinJar = capabilitiesJar(tempDir, "dup-within.jar", Map.of(
        "fxdi.First", refusingInterceptor("fxdi.First", "dup"),
        "fxdi.Second", refusingInterceptor("fxdi.Second", "dup")));
    Path jarA = capabilitiesJar(tempDir, "dup-a.jar", Map.of(
        "fxdia.Dup", refusingInterceptor("fxdia.Dup", "dup")));
    Path jarB = capabilitiesJar(tempDir, "dup-b.jar", Map.of(
        "fxdib.Dup", refusingInterceptor("fxdib.Dup", "dup")));
    Path sameNameJar = capabilitiesJar(tempDir, "same-name.jar", Map.of(
        "fxsame.SameInterceptor", markInterceptor("fxsame.SameInterceptor", "same"),
        "fxsame.SameCapability", handlerSource("fxsame.SameCapability",
            "@io.eventbob.core.Capability(\"same\")", "", "\"same\"")));

    assertThatThrownBy(() -> load(withinJar))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("Duplicate interceptor name: dup (" + withinJar + ", " + withinJar + ")");
    assertThatThrownBy(() -> load(jarA, jarB))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("Duplicate interceptor name: dup (" + jarA + ", " + jarB + ")");
    assertThat(load(aspect("same", "same"), Map.of(), sameNameJar))
        .containsOnlyKeys("same");
  }

  @Test
  void loadHandlers_withAspectListingUnknownInterceptorName_throws() {
    Path interceptorJar = capabilitiesJar(tempDir, "known.jar", Map.of(
        "fxknown.Known", refusingInterceptor("fxknown.Known", "known")));
    AspectsConfiguration aspects = new AspectsConfiguration(List.of(
        new AspectsConfiguration.Aspect("other", List.of("known")),
        new AspectsConfiguration.Aspect("cap", List.of("known", "unknown"))));

    assertThatThrownBy(() -> load(aspects, Map.of(), interceptorJar))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("Aspect 2 lists unknown interceptor name: unknown");
  }

  @Test
  void loadHandlers_withUnloadableInterceptor_throws() {
    Path refusingJar = capabilitiesJar(tempDir, "refusing.jar", Map.of(
        "fxref.Refuses", refusing("fxref.Refuses", "refuses")));
    Map<String, byte[]> entries = new HashMap<>(compile(tempDir, Map.of(
        "absent.AbsentBase", "package absent; public abstract class AbsentBase {}",
        "fxuni.Unloadable", markInterceptor("fxuni.Unloadable", "unloadable")
            .replace("public class Unloadable", "public class Unloadable extends absent.AbsentBase")
    )));
    entries.remove("absent/AbsentBase.class");
    Path unloadableJar = jar(tempDir.resolve("unloadable-interceptor.jar"), entries);

    assertThatThrownBy(() -> load(refusingJar, unloadableJar))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("Cannot load interceptor class fxuni.Unloadable from " + unloadableJar)
        .hasCauseInstanceOf(NoClassDefFoundError.class);
  }

  @Test
  void loadHandlers_withInterceptorFailingAtCreation_throws() {
    Path interceptorJar = capabilitiesJar(tempDir, "failing-interceptor.jar", Map.of(
        "fxfi.Refuses", refusingInterceptor("fxfi.Refuses", "refuses")));
    Path capabilityJar = capabilitiesJar(tempDir, "cap.jar", Map.of(
        "fxcap.Cap", handlerSource("fxcap.Cap", "@io.eventbob.core.Capability(\"cap\")", "",
            "\"cap\"")));

    assertThatThrownBy(() -> load(aspect("cap", "refuses"), Map.of(), interceptorJar,
        capabilityJar))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("Cannot create interceptor class fxfi.Refuses from " + interceptorJar)
        .cause()
        .isExactlyInstanceOf(RuntimeException.class)
        .hasMessage("constructor ran");
  }

  @Test
  void loadHandlers_withInterceptorFailingInStaticInitializer_throws() {
    Path interceptorJar = capabilitiesJar(tempDir, "static-interceptor.jar", Map.of(
        "fxsi.Broken", interceptorSource("fxsi.Broken",
            "@io.eventbob.core.InterceptorName(\"broken\")",
            "  static { if (true) { throw new IllegalStateException(\"static failure\"); } }",
            "next.proceed().getPayload()")));

    assertThatThrownBy(() -> load(aspect("cap", "broken"), Map.of(), interceptorJar))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("Cannot create interceptor class fxsi.Broken from " + interceptorJar)
        .cause()
        .isExactlyInstanceOf(IllegalStateException.class)
        .hasMessage("static failure");
  }

  @Test
  void loadHandlers_withUnlistedInterceptorFailingAtCreation_throws() {
    Path interceptorJar = capabilitiesJar(tempDir, "unlisted-failing.jar", Map.of(
        "fxuf.Refuses", refusingInterceptor("fxuf.Refuses", "refuses")));

    assertThatThrownBy(() -> load(interceptorJar))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("Cannot create interceptor class fxuf.Refuses from " + interceptorJar)
        .hasRootCauseMessage("constructor ran");
  }

  @Test
  void loadHandlers_withClassNotImplementingInterceptor_throws() {
    Path jarPath = capabilitiesJar(tempDir, "not-interceptor.jar", Map.of(
        "fxni.NotInterceptor",
        "package fxni; @io.eventbob.core.InterceptorName(\"ni\") public class NotInterceptor {}"));

    assertThatThrownBy(() -> load(jarPath))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("Interceptor class fxni.NotInterceptor from " + jarPath
            + " does not implement io.eventbob.core.Interceptor");
  }

  @Test
  void loadHandlers_withInterceptorWithoutName_throws() {
    byte[] named = compile(tempDir, Map.of(
        "fxnoname.NoName", markInterceptor("fxnoname.NoName", "named")))
        .get("fxnoname/NoName.class");
    ClassFile classFile = ClassFile.of();
    byte[] withoutValue = classFile.transformClass(classFile.parse(named),
        (builder, element) -> {
          if (element instanceof RuntimeVisibleAnnotationsAttribute) {
            builder.with(RuntimeVisibleAnnotationsAttribute.of(java.lang.classfile.Annotation.of(
                ClassDesc.of(InterceptorName.class.getName()))));
          } else {
            builder.with(element);
          }
        });
    Path jarPath = jar(tempDir.resolve("no-name.jar"),
        Map.of("fxnoname/NoName.class", withoutValue));

    assertThatThrownBy(() -> load(jarPath))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("Interceptor class fxnoname.NoName from " + jarPath
            + " declares no interceptor name");
  }

  @Test
  void loadHandlers_withBlankInterceptorName_throws() {
    Path jarPath = capabilitiesJar(tempDir, "blank-interceptor.jar", Map.of(
        "fxbi.Blank", refusingInterceptor("fxbi.Blank", " ")));

    assertThatThrownBy(() -> load(jarPath))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("Interceptor class fxbi.Blank from " + jarPath
            + " declares a blank interceptor name");
  }

  @Test
  void loadHandlers_withClassDeclaringCapabilityAndInterceptor_throws() {
    Path jarPath = capabilitiesJar(tempDir, "both.jar", Map.of(
        "fxboth.Both", handlerSource("fxboth.Both",
            "@io.eventbob.core.Capability(\"both\") @io.eventbob.core.InterceptorName(\"both\")",
            REFUSING_CONSTRUCTOR.formatted("Both"), "\"both\"")));

    assertThatThrownBy(() -> load(jarPath))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("Class fxboth.Both from " + jarPath
            + " declares both a capability and an interceptor name");
  }

  @Test
  void loadHandlers_withUnlistedInterceptor_logsWarningNamingIt() throws IOException {
    Path interceptorJar = capabilitiesJar(tempDir, "listed-and-unlisted.jar", Map.of(
        "fxul.Listed", markInterceptor("fxul.Listed", "listed"),
        "fxul.Unlisted", markInterceptor("fxul.Unlisted", "unlisted")));
    Path capabilityJar = capabilitiesJar(tempDir, "cap.jar", Map.of(
        "fxcap.Cap", handlerSource("fxcap.Cap", "@io.eventbob.core.Capability(\"cap\")", "",
            "\"cap\"")));
    List<LogRecord> records = new ArrayList<>();
    Handler capture = new Handler() {
      @Override
      public void publish(LogRecord logRecord) {
        records.add(logRecord);
      }

      @Override
      public void flush() {
      }

      @Override
      public void close() {
      }
    };
    Logger logger = Logger.getLogger(JarHandlerLoader.class.getName());
    logger.addHandler(capture);
    try {
      load(aspect("cap", "listed"), Map.of(), interceptorJar, capabilityJar);
    } finally {
      logger.removeHandler(capture);
    }

    assertThat(records)
        .filteredOn(logRecord -> logRecord.getLevel() == Level.WARNING)
        .extracting(LogRecord::getMessage)
        .containsExactly("Interceptor listed by no aspect: unlisted (" + interceptorJar + ")");
  }

  @Test
  void loadHandlers_withJarClaimingBuiltInName_throws() {
    Path jarPath = capabilitiesJar(tempDir, "claims-healthcheck.jar", Map.of(
        "fxhc.Claims", refusing("fxhc.Claims", "healthcheck")));
    EventHandler healthcheck = (event, eventBuilder, dispatcher) -> event;

    assertThatThrownBy(() -> load(AspectsConfiguration.empty(),
        Map.of("healthcheck", healthcheck), jarPath))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("Duplicate capability: healthcheck (built-in, " + jarPath + ")");
  }

  @Test
  void loadHandlers_returnsBuiltInCapabilities() throws Exception {
    Path capabilityJar = capabilitiesJar(tempDir, "cap.jar", Map.of(
        "fxcap.Cap", handlerSource("fxcap.Cap", "@io.eventbob.core.Capability(\"cap\")", "",
            "\"cap\"")));
    EventHandler builtIn = (event, eventBuilder, dispatcher) -> event;

    Map<String, EventHandler> withJar =
        load(AspectsConfiguration.empty(), Map.of("built-in", builtIn), capabilityJar);
    assertThat(withJar).containsOnlyKeys("built-in", "cap");
    assertThat(withJar.get("built-in")).isSameAs(builtIn);
    loader.close();

    Map<String, EventHandler> withoutJar =
        load(AspectsConfiguration.empty(), Map.of("built-in", builtIn));
    assertThat(withoutJar).containsOnlyKeys("built-in");
    assertThat(withoutJar.get("built-in")).isSameAs(builtIn);
  }

  @Test
  void loadHandlers_appliesSelectedInterceptorsToBuiltInCapability() throws IOException {
    Path interceptorJar = capabilitiesJar(tempDir, "mark.jar", Map.of(
        "fxmark.Mark", markInterceptor("fxmark.Mark", "mark")));
    EventHandler builtIn = (event, eventBuilder, dispatcher) ->
        eventBuilder.response(event).payload("built-in").build();

    Map<String, EventHandler> handlers =
        load(aspect("built-in", "mark"), Map.of("built-in", builtIn), interceptorJar);

    assertThat(call(handlers.get("built-in"))).isEqualTo("mark:built-in");
  }

  @Test
  void loadHandlers_appliesInterceptorsPerCapabilityName() throws IOException {
    Path interceptorJar = capabilitiesJar(tempDir, "mark.jar", Map.of(
        "fxmark.Mark", markInterceptor("fxmark.Mark", "mark")));
    Path capabilityJar = capabilitiesJar(tempDir, "multi.jar", Map.of(
        "fxmulti.Multi", handlerSource("fxmulti.Multi",
            "@io.eventbob.core.Capability(\"marked\") @io.eventbob.core.Capability(\"plain\")",
            "", "\"multi\"")));

    Map<String, EventHandler> handlers =
        load(aspect("marked", "mark"), Map.of(), interceptorJar, capabilityJar);

    assertThat(call(handlers.get("marked"))).isEqualTo("mark:multi");
    assertThat(call(handlers.get("plain"))).isEqualTo("multi");
    assertThat(handlers.get("plain")).isInstanceOf(ContextClassLoaderEventHandler.class);
  }

  @Test
  void loadHandlers_closesInterceptorOnlyClassLoaders() throws Exception {
    Path interceptorJar = jar(tempDir.resolve("lazy-interceptor.jar"), compile(tempDir, Map.of(
        "fxli.Lazy", "package fxli; public class Lazy { public String value() {"
            + " return \"lazy\"; } }",
        "fxli.UsesLazy", interceptorSource("fxli.UsesLazy",
            "@io.eventbob.core.InterceptorName(\"lazy\")", "",
            "new Lazy().value() + \"|\" + next.proceed().getPayload()"))));
    Path capabilityJar = capabilitiesJar(tempDir, "cap.jar", Map.of(
        "fxcap.Cap", handlerSource("fxcap.Cap", "@io.eventbob.core.Capability(\"cap\")", "",
            "\"cap\"")));
    Map<String, EventHandler> handlers =
        load(aspect("cap", "lazy"), Map.of(), interceptorJar, capabilityJar);

    loader.close();

    assertThatThrownBy(() -> call(handlers.get("cap")))
        .isInstanceOf(NoClassDefFoundError.class)
        .hasMessageContaining("fxli/Lazy");
  }

  @Test
  void loadHandlers_withAspectListingNoInterceptor_registersHandlerUnchanged() throws IOException {
    Path interceptorJar = capabilitiesJar(tempDir, "mark.jar", Map.of(
        "fxmark.Mark", markInterceptor("fxmark.Mark", "mark")));
    Path capabilityJar = capabilitiesJar(tempDir, "multi.jar", Map.of(
        "fxmulti.Multi", handlerSource("fxmulti.Multi",
            "@io.eventbob.core.Capability(\"plain\") @io.eventbob.core.Capability(\"marked\")",
            "", "\"multi\"")));
    EventHandler builtIn = (event, eventBuilder, dispatcher) ->
        eventBuilder.response(event).payload("built-in").build();
    AspectsConfiguration aspects = new AspectsConfiguration(List.of(
        new AspectsConfiguration.Aspect("plain|built-in", List.of()),
        new AspectsConfiguration.Aspect(".*", List.of("mark"))));

    Map<String, EventHandler> handlers =
        load(aspects, Map.of("built-in", builtIn), interceptorJar, capabilityJar);

    assertThat(handlers.get("plain")).isInstanceOf(ContextClassLoaderEventHandler.class);
    assertThat(call(handlers.get("plain"))).isEqualTo("multi");
    assertThat(handlers.get("built-in")).isSameAs(builtIn);
    assertThat(call(handlers.get("marked"))).isEqualTo("mark:multi");
  }

  @Test
  void loadHandlers_whenLoadFails_closesClassLoaders() throws Exception {
    String interceptorKey = "eventbob.test.loader." + System.nanoTime() + ".interceptor";
    String capabilityKey = "eventbob.test.loader." + System.nanoTime() + ".capability";
    Map<String, byte[]> interceptorEntries = new HashMap<>(compile(tempDir, Map.of(
        "fxpubi.Unused", "package fxpubi; public class Unused {}",
        "fxpubi.Publish", interceptorSource("fxpubi.Publish",
            "@io.eventbob.core.InterceptorName(\"publish\")",
            "  public Publish() { System.getProperties().put(\"" + interceptorKey
                + "\", Publish.class.getClassLoader()); }",
            "next.proceed().getPayload()"))));
    interceptorEntries.put("fxpubi/data.txt", "data".getBytes(StandardCharsets.UTF_8));
    Path interceptorJar = jar(tempDir.resolve("publish.jar"), interceptorEntries);
    Map<String, byte[]> capabilityEntries = new HashMap<>(compile(tempDir, Map.of(
        "fxpubc.Unused", "package fxpubc; public class Unused {}",
        "fxpubc.Refuses", handlerSource("fxpubc.Refuses",
            "@io.eventbob.core.Capability(\"refuses\")",
            String.join("\n",
                "  public Refuses() {",
                "    System.getProperties().put(\"" + capabilityKey
                    + "\", Refuses.class.getClassLoader());",
                "    throw new RuntimeException(\"constructor ran\");",
                "  }"),
            "\"refuses\""))));
    capabilityEntries.put("fxpubc/data.txt", "data".getBytes(StandardCharsets.UTF_8));
    Path capabilityJar = jar(tempDir.resolve("refuses.jar"), capabilityEntries);
    try {
      assertThatThrownBy(() -> load(interceptorJar, capabilityJar))
          .isInstanceOf(IllegalStateException.class)
          .hasMessageStartingWith("Cannot create capability class fxpubc.Refuses");

      assertClosed(System.getProperties().get(interceptorKey), interceptorJar, "fxpubi");
      assertClosed(System.getProperties().get(capabilityKey), capabilityJar, "fxpubc");
    } finally {
      System.getProperties().remove(interceptorKey);
      System.getProperties().remove(capabilityKey);
    }
  }

  // --- helpers ---

  private Map<String, EventHandler> load(Path... jarPaths) throws IOException {
    return load(AspectsConfiguration.empty(), Map.of(), jarPaths);
  }

  private Map<String, EventHandler> load(AspectsConfiguration aspects,
                                         Map<String, EventHandler> builtInCapabilities,
                                         Path... jarPaths) throws IOException {
    loader = HandlerLoader.jarLoader(List.of(jarPaths), aspects, builtInCapabilities);
    return loader.loadHandlers();
  }

  /**
   * One aspect applying the named interceptors, in this order, to capability names matching the
   * pattern.
   */
  private static AspectsConfiguration aspect(String capabilityNamePattern,
                                             String... interceptorNames) {
    return new AspectsConfiguration(List.of(
        new AspectsConfiguration.Aspect(capabilityNamePattern, List.of(interceptorNames))));
  }

  /**
   * Asserts that a published class loader is the given JAR's and is closed: a class of the JAR
   * that was never loaded cannot be loaded, and a resource of the JAR cannot be found.
   */
  private static void assertClosed(Object published, Path jarPath, String packageName)
      throws Exception {
    assertThat(published).isInstanceOf(URLClassLoader.class);
    URLClassLoader classLoader = (URLClassLoader) published;
    assertThat(classLoader.getURLs()).containsExactly(jarPath.toUri().toURL());
    assertThatThrownBy(() -> Class.forName(packageName + ".Unused", false, classLoader))
        .isInstanceOf(ClassNotFoundException.class);
    assertThat(classLoader.getResource(packageName + "/data.txt")).isNull();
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

  /**
   * Source of an interceptor class whose constructor throws "constructor ran".
   */
  private static String refusingInterceptor(String className, String interceptorName) {
    String simpleName = className.substring(className.lastIndexOf('.') + 1);
    return interceptorSource(className,
        "@io.eventbob.core.InterceptorName(\"" + interceptorName + "\")",
        REFUSING_CONSTRUCTOR.formatted(simpleName), "next.proceed().getPayload()");
  }

  /**
   * Source of an interceptor class that prefixes the next step's payload with its name.
   */
  private static String markInterceptor(String className, String interceptorName) {
    return interceptorSource(className,
        "@io.eventbob.core.InterceptorName(\"" + interceptorName + "\")", "",
        "\"" + interceptorName + ":\" + next.proceed().getPayload()");
  }

  /**
   * A static method {@code sees(String)} that reports whether the declaring class's own class
   * loader can load the named class.
   */
  private static String seesMethod(String simpleName) {
    return String.join("\n",
        "  private static boolean sees(String className) {",
        "    try {",
        "      Class.forName(className, false, " + simpleName + ".class.getClassLoader());",
        "      return true;",
        "    } catch (ClassNotFoundException e) {",
        "      return false;",
        "    }",
        "  }");
  }
}
