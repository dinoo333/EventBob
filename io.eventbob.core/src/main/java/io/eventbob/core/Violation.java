package io.eventbob.core;

/**
 * One violation found on a recorded run.
 *
 * <p>A violation of a conjunct names its coded Transformation and the conjunct's part. A fluent
 * change that no recorded step claimed stands against the closed-world step axiom, core.A25: its
 * {@code statementId} is {@code core.A25} and its {@code part} is null.
 * </p>
 *
 * @param statementId  the theory statement the violation stands against
 * @param conjunctText the conjunct, as the theory writes it, or the unclaimed change
 * @param part         the conjunct's part, or null for an unclaimed change
 * @param kind         the class of the violation
 * @param preUndecided whether a {@code .pre} conjunct answered NOT EVALUATED on the step; a
 *                     nonconforming step then says "no {@code .pre} conjunct was violated",
 *                     not "the {@code .pre} holds"
 * @param facts        the facts the step site passed
 * @param diff         the fluents that differ between the two recorded states
 * @param sequence     the sequence number of the recorded step that found it
 */
record Violation(String statementId, String conjunctText, CodedTransformation.Part part,
                 Kind kind, boolean preUndecided, RecordedStep.Facts facts, String diff,
                 long sequence) {

  /**
   * The statement an unclaimed fluent change stands against.
   */
  static final String CLOSED_WORLD_STEP_AXIOM = "core.A25";

  /**
   * The class of a violation.
   */
  enum Kind {
    /**
     * STEP VIOLATION, unmodelled step: a fluent changed and no coded Transformation instance
     * holds.
     */
    UNMODELLED_STEP,
    /**
     * STEP VIOLATION, nonconforming step: the {@code .pre} holds and the {@code .post} or the
     * frame does not. When {@code preUndecided} is set, the {@code .pre} was not fully
     * evaluated.
     */
    NONCONFORMING_STEP,
    /**
     * UNMODELLED CALL: a {@code .pre} is false and no fluent changed.
     */
    UNMODELLED_CALL;

    /**
     * Returns whether this class is one of the two sub-kinds of STEP VIOLATION.
     */
    boolean isStepViolation() {
      return this != UNMODELLED_CALL;
    }
  }
}
