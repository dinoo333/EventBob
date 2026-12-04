package io.eventbob.acceptance.broken.common;

import java.nio.file.Path;
import java.util.List;

/**
 * Selects the capabilities JARs a "Broken" acceptance-test application hosts, via the
 * {@code BROKEN_MODE} environment variable set by the test that starts the container.
 *
 * <p>Both {@code BrokenEchoApplication} classes (Dropwizard and Spring) share this, so one
 * broken image per host covers every scenario. The image provides the JARs under
 * {@code /capabilities/}.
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

  /** Hosts a capabilities JAR that contributes no capability. */
  public static final String EMPTY_JAR = "empty-jar";

  private static final String ENV_VAR = "BROKEN_MODE";

  private BrokenMode() {
  }

  /**
   * The capabilities JARs to host for this process' {@code BROKEN_MODE}.
   *
   * @return the capabilities JAR paths, in loading order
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
      default -> throw new IllegalStateException("Unknown " + ENV_VAR + " value: " + mode);
    };
  }
}
