package io.eventbob.core;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * One Transformation of the theory, coded as typed Java and evaluated on recorded steps.
 *
 * <p>A coded Transformation is a declared weaker fragment of its theory statement. Quantifiers
 * range over what the run recorded, and only {@link Kind#EVALUATED} conjuncts are tested. No
 * conjunct is added or altered: each one carries the theory text and its kind.
 * </p>
 */
final class CodedTransformation {
  private final String id;
  private final String name;
  private final List<Conjunct> conjuncts;
  private final Set<Fluent> written;

  private CodedTransformation(String id, String name, List<Conjunct> conjuncts,
                              Set<Fluent> written) {
    this.id = id;
    this.name = name;
    this.conjuncts = List.copyOf(conjuncts);
    this.written = Set.copyOf(written);
  }

  /**
   * Starts a coded Transformation.
   *
   * @param id   the theory ID, for example {@code core.T2}
   * @param name the theory name, for example {@code InstantiateHandler}
   */
  static Builder named(String id, String name) {
    return new Builder(id, name);
  }

  String id() {
    return id;
  }

  String name() {
    return name;
  }

  /**
   * Returns every conjunct: the {@code .pre} conjuncts, the {@code .post} conjuncts, then one
   * {@code Keeps_P} conjunct per framed fluent.
   */
  List<Conjunct> conjuncts() {
    return conjuncts;
  }

  /**
   * Returns the fluents the {@code .post} writes; the frame keeps every other fluent.
   */
  Set<Fluent> written() {
    return written;
  }

  /**
   * Evaluates every conjunct on one recorded step.
   *
   * @param before the recorded state {@code s}
   * @param after  the recorded state {@code s'}
   * @param facts  the facts the step site passed
   */
  List<Outcome> evaluate(RecordedState before, RecordedState after, RecordedStep.Facts facts) {
    List<Outcome> outcomes = new ArrayList<>(conjuncts.size());
    for (Conjunct conjunct : conjuncts) {
      outcomes.add(new Outcome(conjunct, conjunct.formula().on(before, after, facts)));
    }
    return outcomes;
  }

  /**
   * Returns how many conjuncts have a kind.
   */
  long count(Kind kind) {
    return conjuncts.stream().filter(conjunct -> conjunct.kind() == kind).count();
  }

  /**
   * The kind of a conjunct.
   */
  enum Kind {
    /**
     * Decided on (s, s', facts). It can fail.
     */
    EVALUATED,
    /**
     * True because the code path was taken. It cannot fail.
     */
    WITNESSED,
    /**
     * A run cannot decide it.
     */
    NOT_EVALUATED
  }

  /**
   * The part of a Transformation a conjunct belongs to. The frame is part of the {@code .post}.
   */
  enum Part {
    PRE, POST
  }

  /**
   * The result of a conjunct on one recorded step.
   */
  enum Result {
    HELD, VIOLATED, WITNESSED, NOT_EVALUATED
  }

  /**
   * A conjunct's formula over a recorded step.
   */
  @FunctionalInterface
  interface Formula {
    Result on(RecordedState before, RecordedState after, RecordedStep.Facts facts);
  }

  /**
   * A {@code .pre} conjunct decided on the state before the step.
   */
  @FunctionalInterface
  interface Pre {
    boolean holds(RecordedState before, RecordedStep.Facts facts);
  }

  /**
   * A {@code .post} conjunct decided on the two states of the step.
   */
  @FunctionalInterface
  interface Post {
    boolean holds(RecordedState before, RecordedState after, RecordedStep.Facts facts);
  }

  /**
   * One conjunct of a coded Transformation.
   *
   * @param part    the part it belongs to
   * @param text    the conjunct as the theory writes it
   * @param kind    its kind
   * @param reason  why it is witnessed or not evaluated, or how its evaluation is restricted;
   *                empty when there is nothing to say
   * @param formula its formula
   */
  record Conjunct(Part part, String text, Kind kind, String reason, Formula formula) {
  }

  /**
   * The result of one conjunct on one recorded step.
   */
  record Outcome(Conjunct conjunct, Result result) {
  }

  /**
   * Collects the conjuncts of one coded Transformation.
   */
  static final class Builder {
    private final String id;
    private final String name;
    private final List<Conjunct> conjuncts = new ArrayList<>();
    private Set<Fluent> written = EnumSet.noneOf(Fluent.class);

    private Builder(String id, String name) {
      this.id = id;
      this.name = name;
    }

    Builder pre(String text, Pre pre) {
      return pre(text, "", pre);
    }

    Builder pre(String text, String restriction, Pre pre) {
      return decided(Part.PRE, text, restriction, (before, after, facts) ->
          pre.holds(before, facts) ? Result.HELD : Result.VIOLATED);
    }

    /**
     * Adds an evaluated {@code .pre} conjunct whose formula can also answer
     * {@link Result#NOT_EVALUATED} on a run that does not decide it.
     */
    Builder preDecided(String text, String restriction, Formula formula) {
      return decided(Part.PRE, text, restriction, formula);
    }

    Builder preWitnessed(String text, String reason) {
      return fixed(Part.PRE, text, Kind.WITNESSED, reason, Result.WITNESSED);
    }

    Builder preNotEvaluated(String text, String reason) {
      return fixed(Part.PRE, text, Kind.NOT_EVALUATED, reason, Result.NOT_EVALUATED);
    }

    Builder post(String text, Post post) {
      return post(text, "", post);
    }

    Builder post(String text, String restriction, Post post) {
      return decided(Part.POST, text, restriction, (before, after, facts) ->
          post.holds(before, after, facts) ? Result.HELD : Result.VIOLATED);
    }

    Builder postWitnessed(String text, String reason) {
      return fixed(Part.POST, text, Kind.WITNESSED, reason, Result.WITNESSED);
    }

    Builder postNotEvaluated(String text, String reason) {
      return fixed(Part.POST, text, Kind.NOT_EVALUATED, reason, Result.NOT_EVALUATED);
    }

    /**
     * Declares the fluents the {@code .post} writes: the S of {@code Keeps∖S(s,s')}.
     */
    Builder keepsExcept(Fluent first, Fluent... others) {
      written = EnumSet.of(first, others);
      return this;
    }

    private Builder decided(Part part, String text, String restriction, Formula formula) {
      conjuncts.add(new Conjunct(part, text, Kind.EVALUATED, restriction, formula));
      return this;
    }

    private Builder fixed(Part part, String text, Kind kind, String reason, Result result) {
      conjuncts.add(new Conjunct(part, text, kind, reason, (before, after, facts) -> result));
      return this;
    }

    /**
     * Builds the coded Transformation, adding one {@code Keeps_P} conjunct per framed fluent.
     */
    CodedTransformation build() {
      List<Conjunct> all = new ArrayList<>(conjuncts);
      for (Fluent fluent : EnumSet.complementOf(EnumSet.copyOf(written))) {
        all.add(new Conjunct(Part.POST, "Keeps_" + fluent.theoryName() + "(s,s')",
            Kind.EVALUATED, "", (before, after, facts) ->
            before.keeps(fluent, after) ? Result.HELD : Result.VIOLATED));
      }
      return new CodedTransformation(id, name, all, written);
    }
  }
}
