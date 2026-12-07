package io.eventbob.acceptance.capabilities.probeinterceptors;

/**
 * Prints the lines by which the probe interceptors report what they did.
 */
final class Probes {

  private Probes() {
  }

  static void print(String line) {
    System.out.println(line);
    System.out.flush();
  }
}
