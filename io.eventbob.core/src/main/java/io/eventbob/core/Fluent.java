package io.eventbob.core;

/**
 * The twelve fluents of core.V37, named as in the theory.
 */
enum Fluent {
  DISCOVERED("Discovered"),
  INSTANTIATED("Instantiated"),
  BOUND("Bound"),
  CREATED_FOR("CreatedFor"),
  CLOSED("Closed"),
  REGISTERED("Registered"),
  IN_FLIGHT("InFlight"),
  GRACE_ELAPSED("GraceElapsed"),
  ROUTER_CLOSED("RouterClosed"),
  LOADER_CLOSED("LoaderClosed"),
  ABORTED("Aborted"),
  SHUTDOWN_INTERRUPTED("ShutdownInterrupted");

  private final String theoryName;

  Fluent(String theoryName) {
    this.theoryName = theoryName;
  }

  /**
   * Returns the fluent's name as the theory writes it.
   */
  String theoryName() {
    return theoryName;
  }
}
