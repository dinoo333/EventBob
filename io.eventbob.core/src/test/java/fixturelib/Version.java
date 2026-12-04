package fixturelib;

/**
 * Host copy of a library class that capabilities JARs in tests also carry, each with its own
 * value; it proves that a capability resolves its JAR's copy before the host's.
 */
public final class Version {

  private Version() {
  }

  /**
   * Returns which copy of this class was loaded.
   *
   * @return {@code "host"} for the host copy
   */
  public static String value() {
    return "host";
  }
}
