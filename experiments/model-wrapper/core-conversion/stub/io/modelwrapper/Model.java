package io.modelwrapper;

/**
 * Signature stub. It exists only so that CoreTheory.java can be compiled and its sorts type-checked.
 * No method does anything. It is not a design of the library.
 */
public final class Model {

  private Model() {}

  public interface Statement {}

  public interface Nat {}

  public interface Formula {
    default Formula and(Formula f) { return this; }
    default Formula or(Formula f) { return this; }
    default Formula implies(Formula f) { return this; }
    default Formula iff(Formula f) { return this; }
  }

  public interface Term<T> {
    default Formula eq(Term<T> t) { return FALSE; }
    default Formula ne(Term<T> t) { return FALSE; }
    default Formula lt(Term<T> t) { return FALSE; }
    default Formula le(Term<T> t) { return FALSE; }
    default Term<T> plus(int n) { return this; }
  }

  public abstract static class St<X extends St<X>> implements Statement {
    @SuppressWarnings("unchecked") public X gloss(String text) { return (X) this; }
    @SuppressWarnings("unchecked") public X origin(String text) { return (X) this; }
  }

  public static final class Tag {}
  public static final Tag FOL = new Tag(), CLOSED_WORLD = new Tag(), TC = new Tag(), GROUND = new Tag(),
      FORALL_CODE_READ = new Tag();

  public static final class Section {}
  public static final Section IDENTITY = new Section(), IMPORTS = new Section(), SIGNATURE = new Section(),
      AXIOMS = new Section(), TRANSFORMATIONS = new Section(), OBSERVATIONS = new Section(),
      EXPORT = new Section(), MAPPINGS = new Section(), SCENARIOS = new Section();

  public static final Formula FALSE = new Formula() {};

  // sorts, variables, terms
  public static final class Sort<T> extends St<Sort<T>> {
    public Var<T> var(String name) { return new Var<>(); }
  }
  public static final class Var<T> implements Term<T> {}
  public static final class Const<T> extends St<Const<T>> implements Term<T> {}
  public static final Sort<Nat> NATURAL = new Sort<>();
  public static <T> Sort<T> sort(String id, String name, Class<T> marker) { return new Sort<>(); }
  public static <T> Const<T> constant(String id, String name, Sort<T> s) { return new Const<>(); }
  public static Term<Nat> num(int n) { return new Var<>(); }

  // symbols
  public abstract static class Sym<X extends Sym<X>> extends St<X> {}
  public static final class Pred0 extends Sym<Pred0> implements Formula {}
  public static final class Pred1<A> extends Sym<Pred1<A>> {
    public Formula of(Term<A> a) { return FALSE; }
  }
  public static final class Pred2<A, B> extends Sym<Pred2<A, B>> {
    public Formula of(Term<A> a, Term<B> b) { return FALSE; }
    public Pred2<A, B> star() { return this; }
  }
  public static final class Pred3<A, B, C> extends Sym<Pred3<A, B, C>> {
    public Formula of(Term<A> a, Term<B> b, Term<C> c) { return FALSE; }
  }
  public static final class Pred4<A, B, C, D> extends Sym<Pred4<A, B, C, D>> {
    public Formula of(Term<A> a, Term<B> b, Term<C> c, Term<D> d) { return FALSE; }
  }
  public static final class Pred5<A, B, C, D, E> extends Sym<Pred5<A, B, C, D, E>> {
    public Formula of(Term<A> a, Term<B> b, Term<C> c, Term<D> d, Term<E> e) { return FALSE; }
  }
  public static final class Fn1<A, R> extends Sym<Fn1<A, R>> {
    public Term<R> of(Term<A> a) { return new Var<>(); }
  }
  public static final class Fn2<A, B, R> extends Sym<Fn2<A, B, R>> {
    public Term<R> of(Term<A> a, Term<B> b) { return new Var<>(); }
  }

  public static <A> Pred1<A> pred(String id, String n, Sort<A> a) { return new Pred1<>(); }
  public static <A, B> Pred2<A, B> pred(String id, String n, Sort<A> a, Sort<B> b) { return new Pred2<>(); }
  public static <A, B, C> Pred3<A, B, C> pred(String id, String n, Sort<A> a, Sort<B> b, Sort<C> c) {
    return new Pred3<>();
  }
  public static <A, B, C, D> Pred4<A, B, C, D> pred(String id, String n, Sort<A> a, Sort<B> b, Sort<C> c,
      Sort<D> d) {
    return new Pred4<>();
  }
  public static <A, R> Fn1<A, R> func(String id, String n, Sort<A> a, Sort<R> r) { return new Fn1<>(); }
  public static <A, B, R> Fn2<A, B, R> func(String id, String n, Sort<A> a, Sort<B> b, Sort<R> r) {
    return new Fn2<>();
  }

  public static Pred0 symbol(String n) { return new Pred0(); }
  public static <A> Pred1<A> symbol(String n, Sort<A> a) { return new Pred1<>(); }
  public static <A, B> Pred2<A, B> symbol(String n, Sort<A> a, Sort<B> b) { return new Pred2<>(); }
  public static <A, B, C> Pred3<A, B, C> symbol(String n, Sort<A> a, Sort<B> b, Sort<C> c) {
    return new Pred3<>();
  }
  public static <A, B, C, D> Pred4<A, B, C, D> symbol(String n, Sort<A> a, Sort<B> b, Sort<C> c, Sort<D> d) {
    return new Pred4<>();
  }
  public static <A, B, C, D, E> Pred5<A, B, C, D, E> symbol(String n, Sort<A> a, Sort<B> b, Sort<C> c,
      Sort<D> d, Sort<E> e) {
    return new Pred5<>();
  }
  public static <A, B> Pred2<A, B> union(Pred2<A, B> x, Pred2<A, B> y) { return x; }

  public static final class FluentScheme<T> extends St<FluentScheme<T>> {
    public FluentScheme<T> fluents(Sym<?>... fluents) { return this; }
    public Pred2<T, T> keepsExcept(Sym<?>... changed) { return new Pred2<>(); }
  }
  public static <T> FluentScheme<T> fluentScheme(String id, Sort<T> state, String text) {
    return new FluentScheme<>();
  }

  // formulas
  public static Formula not(Formula f) { return f; }
  public static final class Quant {
    public Formula that(Formula f) { return f; }
  }
  public static Quant forAll(Var<?>... vars) { return new Quant(); }
  public static Quant exists(Var<?>... vars) { return new Quant(); }

  // statements with a formula
  public abstract static class Sentence<X extends Sentence<X>> extends St<X> {
    @SuppressWarnings("unchecked") private X self() { return (X) this; }
    public X forAll(Var<?>... vars) { return self(); }
    public X given(Formula f) { return self(); }
    public X and(Formula f) { return self(); }
    public X then(Formula f) { return self(); }
    public X that(Formula f) { return self(); }
    public X subject(String s) { return self(); }
    public X file(String s) { return self(); }
    public X token(String s) { return self(); }
    public X check(String s) { return self(); }
  }
  public static final class Axiom extends Sentence<Axiom> {}
  public static final class Observation extends Sentence<Observation> {}
  public static final class Raw extends Sentence<Raw> {}
  public static Axiom axiom(String id, Tag... tags) { return new Axiom(); }
  public static Observation observation(String id, Tag... tags) { return new Observation(); }
  public static Raw raw(String id, String text) { return new Raw(); }
  public static Raw raw(String id, Tag tag, String text) { return new Raw(); }

  public static final class Def extends St<Def> {
    public Def forAll(Var<?>... vars) { return this; }
    public Def define(Formula head) { return this; }
    public Def as(Formula body) { return this; }
  }
  public static Def def(String id, Tag... tags) { return new Def(); }

  public static final class StepDef extends St<StepDef> {
    public StepDef pre(Formula f) { return this; }
    public StepDef post(Formula f) { return this; }
    public StepDef and(Formula f) { return this; }
  }
  public static StepDef step(String id, Formula head) { return new StepDef(); }

  public static final class Scenario extends St<Scenario> {
    public Scenario then(Formula step) { return this; }
  }
  public static Scenario scenario(String id) { return new Scenario(); }

  public static final class Identity extends St<Identity> {}
  public static Identity identity(String id, String key, String value) { return new Identity(); }

  public static final class None extends St<None> {}
  public static None none(String id) { return new None(); }
  public static None none(String id, String text) { return new None(); }

  public static final class Export extends St<Export> {
    public Export sorts(Sort<?>... s) { return this; }
    public Export funcs(Sym<?>... s) { return this; }
    public Export consts(Const<?>... s) { return this; }
    public Export preds(Sym<?>... s) { return this; }
    public Export defs(Statement... s) { return this; }
    public Export steps(StepDef... s) { return this; }
    public Export composites(Def... s) { return this; }
    public Export sentence(Axiom a) { return this; }
  }
  public static Export export(String id) { return new Export(); }

  public static final class Theory {
    public Theory section(Section section, Statement... statements) { return this; }
  }
  public static Theory theory(String context, String title) { return new Theory(); }
}
