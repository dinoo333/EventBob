package io.eventbob.core;

import java.nio.file.Path;
import java.util.List;

/**
 * One recorded occurrence of a coded Transformation.
 *
 * @param sequence         the position of the step in its recorded run, from 1
 * @param transformationId the theory ID of the Transformation, for example {@code core.T2}
 * @param facts            the facts the step site passed
 * @param before           the recorded state at the previous step boundary
 * @param after            the recorded state when the step site ran
 * @param outcomes         the result of each conjunct on this step
 */
record RecordedStep(long sequence, String transformationId, Facts facts, RecordedState before,
                    RecordedState after, List<CodedTransformation.Outcome> outcomes) {

  RecordedStep {
    outcomes = List.copyOf(outcomes);
  }

  /**
   * The facts a step site passed: the arguments of the Transformation and what the code did. A
   * component a Transformation does not use is null.
   *
   * @param jar      the JAR {@code j}
   * @param loader   the class loader {@code l}
   * @param type     the class {@code c}
   * @param instance the instance {@code h}
   * @param event    the event {@code e}
   * @param result   the result event {@code r}
   * @param failure  the failure that aborted loading
   */
  record Facts(Path jar, ClassLoader loader, Class<?> type, Object instance, Event event,
               Event result, Throwable failure) {

    /**
     * Returns facts with no component set.
     */
    static Facts none() {
      return new Facts(null, null, null, null, null, null, null);
    }

    static Facts ofScan(Path jar, ClassLoader loader) {
      return new Facts(jar, loader, null, null, null, null, null);
    }

    static Facts ofInstance(Class<?> type, Object instance) {
      return new Facts(null, null, type, instance, null, null, null);
    }

    static Facts ofRouting(Event event, Event result) {
      return new Facts(null, null, null, null, event, result, null);
    }

    static Facts ofFailure(Throwable failure) {
      return new Facts(null, null, null, null, null, null, failure);
    }

    @Override
    public String toString() {
      return "Facts[jar=" + jar + ", loader=" + RecordedState.describe(loader) + ", type="
          + RecordedState.describe(type) + ", instance=" + RecordedState.describe(instance)
          + ", event=" + RecordedState.describe(event) + ", result="
          + RecordedState.describe(result) + ", failure="
          + (failure == null ? null : failure.getClass().getName()) + "]";
    }
  }
}
