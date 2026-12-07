package io.eventbob.acceptance.broken.common;

import java.nio.file.Path;
import java.util.List;

/**
 * Selects the JARs a "Broken" acceptance-test application hosts, via the
 * {@code BROKEN_MODE} environment variable set by the test that starts the container.
 *
 * <p>Both {@code BrokenEchoApplication} classes (Dropwizard and Spring) share this, so one
 * broken image per host covers every scenario. The image provides the JARs under
 * {@code /capabilities/}.
 * </p>
 *
 * <p>The {@value #ASPECTS_LOCATION_ENV} environment variable, if set, supplies the location of
 * the aspects configuration to both applications: the Dropwizard one reads it through
 * {@link #aspectsLocation()}, the Spring one as its {@code eventbob.aspects.location} property.
 * </p>
 */
public final class BrokenMode {

  /** Hosts the echo capabilities JAR through two paths, so its capabilities are duplicated. */
  public static final String DUPLICATE_CAPABILITY = "duplicate-capability";

  /** Hosts a capabilities JAR whose capability cannot be created. */
  public static final String CAPABILITY_FAILURE = "capability-failure";

  /** Hosts a capabilities JAR whose capability class cannot be loaded. */
  public static final String CAPABILITY_UNLOADABLE = "capability-unloadable";

  /** Hosts a capabilities JAR whose capability responds after a delay. */
  public static final String SLOW = "slow";

  /** Hosts no capabilities JAR; the application supplies no remote capability either. */
  public static final String NO_CAPABILITIES = "no-capabilities";

  /** Hosts a JAR that contributes neither a capability nor an interceptor. */
  public static final String EMPTY_JAR = "empty-jar";

  /** Hosts only a JAR that contributes interceptors and no capability. */
  public static final String INTERCEPTORS_ONLY = "interceptors-only";

  /** Hosts the echo capabilities JAR and the interceptors JAR through two paths. */
  public static final String DUPLICATE_INTERCEPTOR = "duplicate-interceptor";

  /** Hosts the echo capabilities JAR and a JAR whose interceptor cannot be created. */
  public static final String INTERCEPTOR_FAILURE = "interceptor-failure";

  /** Hosts the echo capabilities JAR and a JAR whose interceptor class cannot be loaded. */
  public static final String INTERCEPTOR_UNLOADABLE = "interceptor-unloadable";

  /** Hosts the echo capabilities JAR and the interceptors JAR, with no aspects configuration. */
  public static final String INTERCEPTED_WITHOUT_ASPECTS = "intercepted-without-aspects";

  /** Hosts the probe capabilities JAR and the probe interceptors JAR. */
  public static final String INTERCEPTED = "intercepted";

  /** Environment variable that holds the location of the aspects configuration, if any. */
  public static final String ASPECTS_LOCATION_ENV = "EVENTBOB_ASPECTS_LOCATION";

  private static final String ENV_VAR = "BROKEN_MODE";

  private BrokenMode() {
  }

  /**
   * The JARs to host for this process' {@code BROKEN_MODE}.
   *
   * @return the JAR paths, in loading order
   * @throws IllegalStateException if {@code BROKEN_MODE} is unset or unknown
   */
  public static List<Path> capabilitiesJars() {
    String mode = System.getenv(ENV_VAR);
    if (mode == null) {
      throw new IllegalStateException(ENV_VAR + " is not set");
    }
    return switch (mode) {
      case DUPLICATE_CAPABILITY -> List.of(
          Path.of("/capabilities/echo.jar"), Path.of("/capabilities/echo-copy.jar"));
      case CAPABILITY_FAILURE -> List.of(Path.of("/capabilities/failing.jar"));
      case CAPABILITY_UNLOADABLE -> List.of(Path.of("/capabilities/unloadable.jar"));
      case SLOW -> List.of(Path.of("/capabilities/slow.jar"));
      case NO_CAPABILITIES -> List.of();
      case EMPTY_JAR -> List.of(Path.of("/capabilities/empty.jar"));
      case INTERCEPTORS_ONLY -> List.of(Path.of("/capabilities/interceptors.jar"));
      case DUPLICATE_INTERCEPTOR -> List.of(Path.of("/capabilities/echo.jar"),
          Path.of("/capabilities/interceptors.jar"),
          Path.of("/capabilities/interceptors-copy.jar"));
      case INTERCEPTOR_FAILURE -> List.of(Path.of("/capabilities/echo.jar"),
          Path.of("/capabilities/failing-interceptor.jar"));
      case INTERCEPTOR_UNLOADABLE -> List.of(Path.of("/capabilities/echo.jar"),
          Path.of("/capabilities/unloadable-interceptor.jar"));
      case INTERCEPTED_WITHOUT_ASPECTS -> List.of(Path.of("/capabilities/echo.jar"),
          Path.of("/capabilities/interceptors.jar"));
      case INTERCEPTED -> List.of(Path.of("/capabilities/probe.jar"),
          Path.of("/capabilities/probe-interceptors.jar"));
      default -> throw new IllegalStateException("Unknown " + ENV_VAR + " value: " + mode);
    };
  }

  /**
   * The aspects configuration location for this process' {@value #ASPECTS_LOCATION_ENV}.
   *
   * @return the location, or {@code null} if the variable is unset or blank
   */
  public static Path aspectsLocation() {
    String location = System.getenv(ASPECTS_LOCATION_ENV);
    if (location == null || location.isBlank()) {
      return null;
    }
    return Path.of(location);
  }
}
