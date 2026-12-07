package io.eventbob.acceptance.support;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.testcontainers.images.builder.ImageFromDockerfile;
import org.testcontainers.images.builder.dockerfile.DockerfileBuilder;

/**
 * Builds the six Testcontainers images this module's acceptance tests run against.
 *
 * <p>The good single-process images copy in an already-built fat jar (an opaque {@code COPY}
 * input, never a Java compile dependency) and run it with {@code java -jar}. The echo+upper
 * images copy in two fat jars (and, for Dropwizard, one already-existing config file) and run
 * both as OS processes sharing one container, to satisfy each {@code EchoApplication}'s
 * hardcoded {@code localhost} remote-capability URI. The broken images copy in one already-built,
 * single-framework fat jar (built by the dedicated {@code io.eventbob.acceptance.broken.dw} /
 * {@code .spring} modules - see those modules' pom.xml for why each framework needs its own
 * independently-shaded jar) and run it the same way the good images do.
 *
 * <p>No microlith fat jar contains a capability. Every image copies the capabilities JARs its
 * microliths host into {@code /capabilities/<name>.jar}, the absolute paths the microliths
 * load. Both hosts' images receive the same built capabilities JAR files. All file locations
 * are supplied as system properties by the {@code maven-failsafe-plugin} configuration in this
 * module's {@code pom.xml}. No image build step touches production source.
 */
public final class Images {

  /** Application port the good Dropwizard image listens on (Dropwizard's own default). */
  public static final int DW_ECHO_PORT = 8080;

  /** Application port the good Spring image listens on ({@code application.properties}). */
  public static final int SPRING_ECHO_PORT = 8080;

  /**
   * Port the "upper" remote capability listens on inside the Dropwizard echo+upper image,
   * matching the literal {@code http://localhost:8082} the Dropwizard {@code EchoApplication}
   * hardcodes for its {@code RemoteCapability}.
   */
  public static final int DW_UPPER_PORT = 8082;

  /**
   * Port the "upper" remote capability listens on inside the Spring echo+upper image, matching
   * the literal {@code http://localhost:8081} the Spring {@code EchoApplication} hardcodes for
   * its {@code RemoteCapability}.
   */
  public static final int SPRING_UPPER_PORT = 8081;

  /**
   * Marker label stamped on every image this class builds, so a host-level cleanup step (see
   * this module's {@code pom.xml}, {@code maven-antrun-plugin} bound to {@code
   * post-integration-test}) can find and remove them by {@code docker images --filter
   * label=io.eventbob.acceptance=true} regardless of whether the test JVM shuts down cleanly.
   * This is a supplement to, not a replacement for, Testcontainers' own Ryuk-based reaping (see
   * {@link ImageFromDockerfile}'s {@code deleteOnExit}, left at its default {@code true}): Ryuk's
   * cleanup depends on the Ryuk container being enabled and reachable, which this module does not
   * control, so a Maven-process-owned fallback closes that gap independently of the JVM.
   */
  private static final Map<String, String> CLEANUP_LABEL = Map.of("io.eventbob.acceptance",
      "true");

  private static final CapabilitiesJar ECHO =
      new CapabilitiesJar("echo", "eventbob.acceptance.echoCapabilitiesJar");
  private static final CapabilitiesJar ECHO_COPY =
      new CapabilitiesJar("echo-copy", "eventbob.acceptance.echoCapabilitiesJar");
  private static final CapabilitiesJar LOWER =
      new CapabilitiesJar("lower", "eventbob.acceptance.lowerCapabilitiesJar");
  private static final CapabilitiesJar UPPER =
      new CapabilitiesJar("upper", "eventbob.acceptance.upperCapabilitiesJar");
  private static final CapabilitiesJar FAILING =
      new CapabilitiesJar("failing", "eventbob.acceptance.failingCapabilitiesJar");
  private static final CapabilitiesJar SLOW =
      new CapabilitiesJar("slow", "eventbob.acceptance.slowCapabilitiesJar");
  private static final CapabilitiesJar UNLOADABLE =
      new CapabilitiesJar("unloadable", "eventbob.acceptance.unloadableCapabilitiesJar");
  private static final CapabilitiesJar EMPTY =
      new CapabilitiesJar("empty", "eventbob.acceptance.emptyCapabilitiesJar");
  private static final CapabilitiesJar INTERCEPTORS =
      new CapabilitiesJar("interceptors", "eventbob.acceptance.interceptorsJar");
  private static final CapabilitiesJar INTERCEPTORS_COPY =
      new CapabilitiesJar("interceptors-copy", "eventbob.acceptance.interceptorsJar");
  private static final CapabilitiesJar FAILING_INTERCEPTOR =
      new CapabilitiesJar("failing-interceptor", "eventbob.acceptance.failingInterceptorJar");
  private static final CapabilitiesJar UNLOADABLE_INTERCEPTOR = new CapabilitiesJar(
      "unloadable-interceptor", "eventbob.acceptance.unloadableInterceptorJar");
  private static final CapabilitiesJar PROBE =
      new CapabilitiesJar("probe", "eventbob.acceptance.probeCapabilitiesJar");
  private static final CapabilitiesJar PROBE_INTERCEPTORS =
      new CapabilitiesJar("probe-interceptors", "eventbob.acceptance.probeInterceptorsJar");

  /** Capabilities JARs of the echo microlith ({@code EchoApplication}). */
  private static final List<CapabilitiesJar> ECHO_MICROLITH_JARS = List.of(ECHO, LOWER);

  /** Capabilities JARs of the echo and upper microliths sharing one container. */
  private static final List<CapabilitiesJar> ECHO_AND_UPPER_MICROLITH_JARS =
      List.of(ECHO, LOWER, UPPER);

  /** JARs selectable by {@code BROKEN_MODE} in {@code BrokenEchoApplication}. */
  private static final List<CapabilitiesJar> BROKEN_MICROLITH_JARS =
      List.of(ECHO, ECHO_COPY, FAILING, UNLOADABLE, SLOW, EMPTY, INTERCEPTORS, INTERCEPTORS_COPY,
          FAILING_INTERCEPTOR, UNLOADABLE_INTERCEPTOR, PROBE, PROBE_INTERCEPTORS);

  private Images() {
  }

  /**
   * Good Dropwizard echo microlith image: echo/invert/lower/healthcheck capabilities,
   * listening on {@link #DW_ECHO_PORT} using Dropwizard's built-in default connector port.
   *
   * @return a lazily-built image
   */
  public static ImageFromDockerfile dwEcho() {
    return jarImage(path("eventbob.acceptance.dwEchoJar"), ECHO_MICROLITH_JARS, "server");
  }

  /**
   * Good Spring echo microlith image: echo/invert/lower/healthcheck capabilities, listening on
   * {@link #SPRING_ECHO_PORT} per {@code application.properties}.
   *
   * @return a lazily-built image
   */
  public static ImageFromDockerfile springEcho() {
    return jarImage(path("eventbob.acceptance.springEchoJar"), ECHO_MICROLITH_JARS);
  }

  /**
   * Dropwizard echo+upper image: runs the already-packaged {@code
   * io.eventbob.example.microlith.dw.echo} and {@code .dw.upper} fat jars as two real OS
   * processes sharing this one container's loopback interface, listening on {@link
   * #DW_ECHO_PORT} and {@link #DW_UPPER_PORT} respectively - the only way to satisfy the
   * Dropwizard {@code EchoApplication}'s hardcoded {@code http://localhost:8082} remote
   * capability URI without changing it. {@code upper} is started first, backgrounded with
   * {@code &}, then {@code echo} replaces the shell via {@code exec} so it becomes the
   * container's foreground process without killing the already-backgrounded {@code upper}.
   * {@code upper}'s own already-existing, unmodified {@code config.yml} is copied in as an
   * opaque input so its app/admin connector ports match what {@code EchoApplication} expects.
   *
   * @return a lazily-built image
   */
  public static ImageFromDockerfile dwEchoAndUpper() {
    return withCapabilitiesJars(new ImageFromDockerfile(), ECHO_AND_UPPER_MICROLITH_JARS)
        .withFileFromPath("echo.jar", path("eventbob.acceptance.dwEchoJar"))
        .withFileFromPath("upper.jar", path("eventbob.acceptance.dwUpperJar"))
        .withFileFromPath("upper-config.yml", path("eventbob.acceptance.dwUpperConfig"))
        .withDockerfileFromBuilder(builder -> copyCapabilitiesJars(builder
            .from("eclipse-temurin:25-jre"), ECHO_AND_UPPER_MICROLITH_JARS)
            .copy("echo.jar", "/echo.jar")
            .copy("upper.jar", "/upper.jar")
            .copy("upper-config.yml", "/upper-config.yml")
            .entryPoint("sh", "-c",
                "java -jar /upper.jar server /upper-config.yml & exec java -jar /echo.jar "
                    + "server"))
        .withBuildImageCmdModifier(cmd -> cmd.withLabels(CLEANUP_LABEL));
  }

  /**
   * Spring echo+upper image: runs the already-packaged {@code
   * io.eventbob.example.microlith.spring.echo} and {@code .spring.upper} fat jars as two real
   * OS processes sharing this one container's loopback interface, listening on {@link
   * #SPRING_ECHO_PORT} and {@link #SPRING_UPPER_PORT} respectively - the only way to satisfy the
   * Spring {@code EchoApplication}'s hardcoded {@code http://localhost:8081} remote capability
   * URI without changing it. {@code upper} needs no config copied in: Spring Boot auto-loads its
   * own bundled {@code application.properties} (port 8081) with zero CLI args.
   *
   * @return a lazily-built image
   */
  public static ImageFromDockerfile springEchoAndUpper() {
    return withCapabilitiesJars(new ImageFromDockerfile(), ECHO_AND_UPPER_MICROLITH_JARS)
        .withFileFromPath("echo.jar", path("eventbob.acceptance.springEchoJar"))
        .withFileFromPath("upper.jar", path("eventbob.acceptance.springUpperJar"))
        .withDockerfileFromBuilder(builder -> copyCapabilitiesJars(builder
            .from("eclipse-temurin:25-jre"), ECHO_AND_UPPER_MICROLITH_JARS)
            .copy("echo.jar", "/echo.jar")
            .copy("upper.jar", "/upper.jar")
            .entryPoint("sh", "-c", "java -jar /upper.jar & exec java -jar /echo.jar"))
        .withBuildImageCmdModifier(cmd -> cmd.withLabels(CLEANUP_LABEL));
  }

  /**
   * Dropwizard echo+decoy-upper image: runs the already-packaged {@code
   * io.eventbob.example.microlith.dw.echo} fat jar alongside this module's own non-EventBob
   * {@code io.eventbob.acceptance.decoy.upper} fat jar (instead of the real {@code dw.upper} jar)
   * as two OS processes sharing this one container's loopback interface, on the same {@link
   * #DW_UPPER_PORT} the Dropwizard {@code EchoApplication}'s hardcoded remote capability URI
   * expects. The decoy's {@code PORT} is baked in at image-build time (it is fixed by this
   * framework's hardcoded URI); its {@code MODE} is left unset here and must be supplied per
   * test via {@code GenericContainer#withEnv("MODE", ...)} before {@code container.start()} -
   * see {@code RemoteCapabilityFailureAcceptanceTest}, whose {@code @Test} methods each start
   * their own fresh container with its own {@code MODE}. One image build therefore serves all
   * four decoy modes, never one image per mode.
   *
   * @return a lazily-built image
   */
  public static ImageFromDockerfile dwEchoAndDecoyUpper() {
    return withCapabilitiesJars(new ImageFromDockerfile(), ECHO_MICROLITH_JARS)
        .withFileFromPath("echo.jar", path("eventbob.acceptance.dwEchoJar"))
        .withFileFromPath("decoy-upper.jar", path("eventbob.acceptance.decoyUpperJar"))
        .withDockerfileFromBuilder(builder -> copyCapabilitiesJars(builder
            .from("eclipse-temurin:25-jre"), ECHO_MICROLITH_JARS)
            .copy("echo.jar", "/echo.jar")
            .copy("decoy-upper.jar", "/decoy-upper.jar")
            .env("PORT", String.valueOf(DW_UPPER_PORT))
            .entryPoint("sh", "-c",
                "java -jar /decoy-upper.jar & exec java -jar /echo.jar server"))
        .withBuildImageCmdModifier(cmd -> cmd.withLabels(CLEANUP_LABEL));
  }

  /**
   * Spring echo+decoy-upper image: runs the already-packaged {@code
   * io.eventbob.example.microlith.spring.echo} fat jar alongside this module's own non-EventBob
   * {@code io.eventbob.acceptance.decoy.upper} fat jar (instead of the real {@code spring.upper}
   * jar) as two OS processes sharing this one container's loopback interface, on the same {@link
   * #SPRING_UPPER_PORT} the Spring {@code EchoApplication}'s hardcoded remote capability URI
   * expects. The decoy's {@code PORT} is baked in at image-build time; its {@code MODE} is left
   * unset here and must be supplied per test via {@code GenericContainer#withEnv("MODE", ...)} -
   * see {@code RemoteCapabilityFailureAcceptanceTest}.
   *
   * @return a lazily-built image
   */
  public static ImageFromDockerfile springEchoAndDecoyUpper() {
    return withCapabilitiesJars(new ImageFromDockerfile(), ECHO_MICROLITH_JARS)
        .withFileFromPath("echo.jar", path("eventbob.acceptance.springEchoJar"))
        .withFileFromPath("decoy-upper.jar", path("eventbob.acceptance.decoyUpperJar"))
        .withDockerfileFromBuilder(builder -> copyCapabilitiesJars(builder
            .from("eclipse-temurin:25-jre"), ECHO_MICROLITH_JARS)
            .copy("echo.jar", "/echo.jar")
            .copy("decoy-upper.jar", "/decoy-upper.jar")
            .env("PORT", String.valueOf(SPRING_UPPER_PORT))
            .entryPoint("sh", "-c",
                "java -jar /decoy-upper.jar & exec java -jar /echo.jar"))
        .withBuildImageCmdModifier(cmd -> cmd.withLabels(CLEANUP_LABEL));
  }

  /**
   * Broken Dropwizard image: carries the echo, echo-copy, failing, unloadable, slow, empty and
   * probe capabilities JARs and the interceptors, interceptors-copy, failing-interceptor,
   * unloadable-interceptor and probe-interceptors JARs; the {@code BROKEN_MODE} environment
   * variable selects at container start which of them the real {@code EventBobBundle} hosts.
   *
   * @return a lazily-built image
   */
  public static ImageFromDockerfile dwEchoBroken() {
    return jarImage(path("eventbob.acceptance.dwEchoBrokenJar"), BROKEN_MICROLITH_JARS,
        "server");
  }

  /**
   * Broken Spring image: carries the echo, echo-copy, failing, unloadable, slow, empty and probe
   * capabilities JARs and the interceptors, interceptors-copy, failing-interceptor,
   * unloadable-interceptor and probe-interceptors JARs; the {@code BROKEN_MODE} environment
   * variable selects at container start which of them the real {@code EventBobConfig} hosts.
   *
   * @return a lazily-built image
   */
  public static ImageFromDockerfile springEchoBroken() {
    return jarImage(path("eventbob.acceptance.springEchoBrokenJar"), BROKEN_MICROLITH_JARS);
  }

  private static Path path(String systemProperty) {
    String value = System.getProperty(systemProperty);
    if (value == null || value.isBlank()) {
      throw new IllegalStateException(
          "System property '" + systemProperty + "' is not set; expected to be supplied by "
              + "maven-failsafe-plugin's systemPropertyVariables in io.eventbob.acceptance's "
              + "pom.xml");
    }
    return Path.of(value);
  }

  private static ImageFromDockerfile jarImage(Path jarFile, List<CapabilitiesJar> capabilitiesJars,
                                              String... entryPointArgs) {
    String[] entryPoint = new String[entryPointArgs.length + 3];
    entryPoint[0] = "java";
    entryPoint[1] = "-jar";
    entryPoint[2] = "/app.jar";
    System.arraycopy(entryPointArgs, 0, entryPoint, 3, entryPointArgs.length);

    return withCapabilitiesJars(new ImageFromDockerfile(), capabilitiesJars)
        .withFileFromPath("app.jar", jarFile)
        .withDockerfileFromBuilder(builder -> copyCapabilitiesJars(builder
            .from("eclipse-temurin:25-jre"), capabilitiesJars)
            .copy("app.jar", "/app.jar")
            .entryPoint(entryPoint))
        .withBuildImageCmdModifier(cmd -> cmd.withLabels(CLEANUP_LABEL));
  }

  private static ImageFromDockerfile withCapabilitiesJars(ImageFromDockerfile image,
                                                          List<CapabilitiesJar> jars) {
    for (CapabilitiesJar jar : jars) {
      image.withFileFromPath(jar.contextPath(), path(jar.systemProperty()));
    }
    return image;
  }

  private static DockerfileBuilder copyCapabilitiesJars(DockerfileBuilder builder,
                                                        List<CapabilitiesJar> jars) {
    for (CapabilitiesJar jar : jars) {
      builder.copy(jar.contextPath(), "/" + jar.contextPath());
    }
    return builder;
  }

  /**
   * A JAR copied into an image as {@code /capabilities/<name>.jar}.
   *
   * @param name           the file name without {@code .jar}
   * @param systemProperty the system property holding the built file's location
   */
  private record CapabilitiesJar(String name, String systemProperty) {

    String contextPath() {
      return "capabilities/" + name + ".jar";
    }
  }
}
