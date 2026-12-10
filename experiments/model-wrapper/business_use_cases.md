# Model Wrapper (working title) — Business Use Cases

**Draft.** Written by the orchestrator on 2026-12-08 as input for a possible `/manage`. The PO has not
reviewed it. The Professor has formalized none of it. Nothing here is delivered.

Structure per business use case: **Role → Business Use Case (+ Value) → Acceptance Criteria.**
There are no system use cases and no sequence diagrams yet, because no architecture exists.

## Chosen direction (developer, 2026-12-10)

This section records the developer's conclusion after the experiments. The rest of the draft was
written before it and is not yet rewritten to match. Where they differ, this section holds.

1. **Lean proves the integrity of the theory.** The signature, the axioms and the Goals move to Lean.
   A Goal is a theorem checked by the Lean kernel.
2. **A simple Java test library and agent test the code against the theory.** The agent records events
   of the code in a verification run. A binding says which event makes which symbol true.
3. **Fixtures are the working method.** Each statement is tested by fixtures written to break it.
4. **Proof about the code itself is not a goal.** A tool that proves a property for every possible run
   of the Java costs more than most projects need. The few invariants that deserve it go into types.

The developer's reason: this is cost effective. It keeps the current AI setup of roles and gates, and
it combines with testing.

### What the results may say

- A Goal with a checked Lean proof is proven from the axioms.
- A run under the agent with no violation is evidence. It says "no violation found in these runs". It
  never says the code is proven or conforms.

### Next step: a slice, before the full switch

The Lean half is untested on this project. The switch is gated on one slice: the loading part of core
in Lean (the sorts, `core.A4` to `core.A11`, `core.T1`, `core.T7`), with one Goal proved (`D10.G3`),
and the same axioms run through the binding. The slice must answer:

- how Transformations, frame conditions and transitive closure read in Lean;
- how much of the proof work an agent completes unaided;
- where identifiers, glosses, origins and pins live, since `scripts/check_theory.py`, `/manage` and
  `/verify` read today's file format.

### Carried into the design

- **The binding is reviewed like a theory statement.** It holds judgements that change verdicts. In the
  binding experiment, "a JAR is its path" decided the `core.A4` verdict.
- **Fixtures must be able to show the violation.** A fixture whose constructor throws hides
  `Instantiated`. With the existing fixtures the model found one of four planted bugs.
- **Lean does not check that the axioms are consistent.** That needs a model in which every axiom is
  proved to hold.
- **An axiom with no fixture is reported.** `core.A4` has no Observation today.

### What this changes in the draft below

- Assumption 3 and the Reviewer use case expect a generated theory file with today's structure. With
  Lean as the source, that becomes a question for the slice.
- The first Developer use case ("Write the model as typed Java beside the tests") is replaced: the
  developer writes a binding, not a model.
- "Export of the model to a prover" leaves the out-of-scope list.
- Open question 6 is answered: Lean plus a binding.

## Product in one paragraph

A Java library for checking that code behaves as its formal model says. The developer writes the model
as typed Java in test scope, in the style of Mockito: statements name the methods and constructors of
plain Java classes. In a verification run a Java agent watches the classes the model names. It records
their public calls and their internal events, and checks each one against the model. Production runs
start without the agent. Production code holds no model statement and no call to the product. An AI or
a person then hunts for a counterexample: a sequence of calls under which a model statement fails.
The product also generates the theory file from the Java model, in the structure the theory files have
today.

## Terms used in this draft

| Term | Meaning |
|---|---|
| Model | The typed Java statements that say what the wrapped objects may do: states, steps and rules. |
| Step | One modelled change of state, with a precondition and a postcondition. The theory calls it a Transformation. |
| Rule | A statement that must hold in every recorded state. The theory calls it an axiom. |
| Watched class | A class the model names. The agent records events of its instances, however they were created. |
| Internal event | A call, an object creation or a field write that happens inside a method of a watched class. |
| Verification run | A JVM started with the agent. Every other JVM is a normal run. |
| Run | One recorded sequence of events on watched classes, from start to end. |
| Violation | A recorded call that the model does not allow, or a step whose condition is false. |
| Counterexample | A run with at least one violation, kept as a test that repeats it. |
| Recorder fault | A failure of the product itself during a run. It is never a violation. |

## Assumptions behind this draft

Items 1 to 4 are the developer's decisions of 2026-12-08. Items 5 to 9 are my reading. Correct any that
is wrong.

1. Internal events are captured, provided the API stays very simple and costs nothing in production.
2. A Java agent does all the watching. There is no second mechanism such as proxies.
3. The generated theory text has the structure of the current theory files.
4. References and pins keep the shapes of the theory files: `.gloss`, `.origin`, `.subject`, `.file`,
   `.token` and `.check`, as strings, under the same rules. The author, AI or human, uses these strings
   as they see fit, for example with grep.
5. "Costs nothing in production" is met by not attaching the agent. Production classes are unchanged.
6. The model lives in test scope, outside the production classes. The spike put recorder calls inside
   `EventBob` and `JarHandlerLoader`; this product removes them.
7. The product is separate from EventBob. EventBob core is its first user, not its home.
8. The product checks runs. It does not prove a statement for all runs. Proof stays with the Professor
   or with a prover.
9. The users are Java developers and an AI verifier. Operators never see the product.

---

## As a Developer

### Write the model as typed Java beside the tests

**Value:** so that the compiler checks every symbol and sort the model uses, and the references to
specs and code stay in the form authors and tools already read.

**Acceptance criteria:**
- Given a step of the model, when the developer writes it, then its precondition, its postcondition
  and the state it may change are each written as typed Java over the symbols of the model.
- Given a model statement applies a symbol to a variable of the wrong sort, when the project is
  compiled, then compilation fails at that statement.
- Given a model statement, when the developer writes its gloss, origin, subject, file, token or check,
  then each is a string with the text and the rules it has in a theory file today.
- Given a pin names a code fragment that no longer exists, when the theory check runs, then the check
  fails as it does today.
- Given a model, when production code is compiled, then no production class refers to the model or to
  the product.
- Given a rule of the model, when the developer writes it, then it is written once and the product
  checks it in every recorded state.

### Check code against the model in a verification run

**Value:** so that existing tests become checks of the model without a change to the tests or to the
code, and the model can speak about what happens inside a method.

**Acceptance criteria:**
- Given a model and a verification run, when code calls a public method of a watched class, then the
  call is recorded and checked against the model.
- Given a model statement names an internal event of a watched class, when that event happens in a
  verification run, then it is recorded and checked, with no statement added to the watched class.
- Given a watched class creates an object itself, when the model names that creation, then the new
  object is recorded without the test handing it to the product.
- Given a watched class is final or is a record, when it runs in a verification run, then it is
  watched like any other class.
- Given a model, when the developer starts a run, then one statement in the test names the model and
  starts recording.
- Given a watched class, when it runs in a verification run, then every call returns or throws exactly
  what it would in a normal run.
- Given a step's condition is false, when the step is recorded, then the product records a violation
  and does not throw into the code under test.
- Given a call that no step of the model describes, when it is recorded, then the product reports it
  as an unmodelled call.
- Given several threads call watched classes, when the run ends, then the product reports one order of
  the recorded steps and checks the model against that order.
- Given a run has ended, when the developer asks for its result, then the test can fail on any
  violation with one assertion.

### Ship production code that carries no model

**Value:** so that adopting the product adds no cost, no dependency and no risk to the running service.

**Acceptance criteria:**
- Given a project that uses the product, when its production artifact is built, then the artifact
  contains no class of the product and no class of the model.
- Given a normal run, when a watched class is loaded, then its bytecode is the bytecode the compiler
  produced, and no model statement is evaluated.
- Given a watched class, when its source is read, then it holds no statement that exists for the
  product.

## As a Verifier (an AI or a person)

### Hunt for a counterexample

**Value:** so that a disagreement between the model and the code is found as a run that fails, not as an
opinion from reading.

**Acceptance criteria:**
- Given watched classes and a model, when the verifier drives a sequence of calls, then the product
  reports each violation with the statement that failed, the call that caused it and the recorded
  state before and after.
- Given a run with a violation, when the verifier keeps it, then it is an ordinary test that repeats
  the violation on every execution.
- Given the product itself fails during a run, when the result is reported, then the failure is listed
  as a recorder fault and not as a violation.
- Given a hunt finds no violation, when the result is reported, then it says "no counterexample found"
  and names the runs tried. It does not say the model is proven or the code conforms.

### Know what a run did not check

**Value:** so that a clean result is not read as wider than it is.

**Acceptance criteria:**
- Given a model statement the product could not evaluate in a run, when the result is reported, then
  the statement is listed as not evaluated, with the reason.
- Given a model statement that quantifies over all objects of a kind, when it is evaluated, then the
  result says it was checked only over the objects the run observed.
- Given a step of the model that no run exercised, when the result is reported, then the step is
  listed as not exercised.

## As a Reviewer of the model

### Read the model as a theory file

**Value:** so that the person who owns the meaning of the model reviews it as logic, in the form already
in use, and the Java model replaces the hand-written theory file as the single source.

**Acceptance criteria:**
- Given a model, when its text is generated, then the result is a theory file with the sections of the
  current theory files, in the same order: Identity, Imports, Signature, Axioms, Transformations,
  Observations, Export, Mappings, Scenarios, Goals.
- Given a model statement, when it is generated, then it carries an identifier of the current form
  `<context>.<kind><number>`, and the identifier is the same in every build.
- Given a generated theory file, when `scripts/check_theory.py` checks it, then the check passes.
- Given an existing hand-written theory file and the Java model made from it, when the text is
  generated, then every statement of the hand-written file appears with the same identifier and the
  same formula.
- Given a model statement changes, when the text is generated again, then the changed statement is
  visible as a difference in the file.

---

## Illustration: one axiom in the Java model

This section is an example, not a specification. No API here is decided.

The statement, from `io.eventbob.core/docs/theory.md`:

```
core.A45  [FOL]  ∀s,h,c,j,n,b. InJar(c,j) ∧ Declares(c,n) ∧ BuiltIn(n,b) → ¬Instantiated(s,h)
core.A45.gloss  If a JAR class declares a built-in capability's name, nothing is ever instantiated.
core.A45.origin  io.eventbob.core/docs/domain_spec.md §5 "a JAR capability that claims a built-in capability's name"
```

The developer's first sketch:

```java
any(Defs.State, EventHandler.class, Class.class, Defs.Jar, Microlith.class)
    .where(Defs.InJar(Class.class, Defs.Jar))
    .and(Defs.JarDeclares(Capability.class))
    .and(JarAlreadyHas(Capability.class))
```

The same statement as converted (see `core-conversion/CoreTheory.java`):

```java
static final Axiom builtInNameClaimedByJarBlocksInstantiation = axiom("core.A45", FOL)
    .forAll(state, handler, javaClass, jar, capabilityName, builtInHandler)
    .given(InJar.of(javaClass, jar))
    .and(Declares.of(javaClass, capabilityName))
    .and(BuiltIn.of(capabilityName, builtInHandler))
    .then(not(Instantiated.of(state, handler)))
    .gloss("If a JAR class declares a built-in capability's name, nothing is ever instantiated.")
    .origin("io.eventbob.core/docs/domain_spec.md §5 \"a JAR capability that claims a built-in "
        + "capability's name\"");
```

What changed from the sketch:

- **Variables, not types.** The statement depends on the same `n` in `Declares(c,n)` and `BuiltIn(n,b)`,
  and the same `c` in `InJar(c,j)` and `Declares(c,n)`. A bare type cannot say that. `core.A44` has two
  classes and two JARs, which bare types cannot tell apart.
- **A conclusion and an identifier.** The sketch held only the conditions.
- **Sorts.** `b` is a handler, not a microlith. The name `n` needs a variable.

The declarations it rests on:

```java
static final Sort<S.Class> Class = sort("core.V3", "Class", S.Class.class);
static final Var<S.Class> javaClass = Class.var("c"), javaClass1 = Class.var("c1");
static final Pred2<S.Class, S.Jar> InJar = pred("core.V10", "InJar", Class, Jar);
```

How it works:

- `InJar.of(javaClass, jar)` returns a node of an expression tree, not a boolean. The tree can be
  printed and evaluated.
- The compiler checks the sorts. `InJar.of(capabilityName, jar)` does not compile: `Var<Name> cannot be
  converted to Term<Class>`. This was tried.
- Each sort has its own marker type. A sort is not a class of the code: `Handler` covers handler
  instances and interceptor instances.
- A statement has an identifier and a name. The identifier (`"core.A45"`) is what the generated text
  and other theories refer to. The field name says what the statement claims.
- A variable has two names. The Java name says what it is (`javaClass`). The name in quotes (`"c"`)
  is the one the generated theory text prints.

The binding of a symbol to code is not shown, because it is not designed. With string pins the model
refers to no class of the code under check.

What this statement shows about checking:

- `InJar`, `Declares` and `BuiltIn` do not change during a run. The statement is not a rule checked in
  each state alone. A run checks it by observing a JAR class that declares a built-in name, then
  confirming that no handler is created in that run.
- `core.O24` states the same formula as an Observation, pinned to a line of
  `JarHandlerLoader#scanAndLoad`. The pin stays a string.

## Experiment: the core theory converted

`core-conversion/` holds `io.eventbob.core/docs/theory.md` and its conversion, side by side, with a
README of what fitted and what did not. All 231 statements are converted; three are kept as text.

## Alternative: the theory file stays the source, Java holds only the binding

Proposed by the AI on 2026-12-10 as its preference as a reader and writer of the model. It is not a
finding: nothing was built or run. It reverses assumption 3 and changes the first Developer use case
and the Reviewer use case. The verification run, the hunt and the production use case are unchanged.

### What changes

1. **The theory file is the only copy of each formula.** No Java statement repeats it, and no theory
   file is generated. The product parses `theory.md` when a verification run starts. It rejects an
   unknown symbol or a wrong sort before any check runs.
2. **The Java holds the binding only.** One line per symbol says which event of a run makes the
   symbol true. This is the Mockito-like part. A sketch, not a design:

   ```java
   bind("Instantiated").toReturnOf(JarHandlerLoader.class, "instantiate");
   bind("InJar").toCallOf(JarScanner.class, "visitClass").args("javaClass", "jar");
   ```

3. **The run reports one line per statement**, keyed by identifier, in a fixed order:

   ```text
   core.A45  VIOLATED       c=com.x.Fake j=fake.jar n=healthcheck h=EchoHandler
             Declares at JarHandlerLoader.java:88, Instantiated at JarHandlerLoader.java:131
   core.A17  NOT EXERCISED  premise never true: no run made Skipped(c) true
   core.A9   NOT RUNNABLE   closed-world
   ```

   A violation gives the variable values and the code locations. `NOT EXERCISED` names the fact no
   run produced, which is the fixture to write next. The class names, line numbers and verdicts above
   are invented for the sketch.
4. **Two guards.**
   - A symbol that no run of the suite ever made true is reported. This catches a wrong binding, which
     otherwise lets every check pass.
   - The agent that writes the code under check edits neither the theory nor the binding.

### Compared with the typed Java model

| | Typed Java model | Theory file plus binding |
|---|---|---|
| Copies of a formula | Two: the Java and the generated text. | One: the theory file. |
| Size for core | 2,388 lines of Java against 986 of theory. | 986 lines of theory, plus one binding line per bound symbol. |
| Wrong symbol or sort | Compile error. | Error when the run starts. |
| Renamed predicate | Compile error at every use. | Error when the binding loads. |
| Names beside formulas | 85 hand-written statement names and 30 variable names; none checked. | None. Glosses and formulas use the same letters. |
| Generator | Needed; 23 formulas would print differently from today. | Not needed. |
| IDE support for a person | Completion and navigation on symbols. | None for formulas. |
| Who edits formulas | Open question 2. | The Professor, as today. |

### What it leaves open

- The binding is still undesigned in both forms (open question 1). The sketch shows a shape only.
- A parser for the theory file's formula grammar becomes part of the product. The experiment's
  converter parses 126 of 129 core formulas; the other three are a scheme and two interpretation
  facts.
- Whether a person finds formulas in mathematical notation acceptable to write is the developer's
  call. The request for meaningful names suggests a cost here.

### Experiment: nine core axioms bound and run

`binding-experiment/` holds a Java agent, a binding of 8 symbols, a checker that reads the theory file,
and the results, with a README. Run on 2026-12-10 against `main`, with no change to the code.

- 9 of 54 axioms were evaluated over the existing tests. 8 held. `core.A4` was violated by an existing
  test: the same JAR listed twice gets two class loaders before startup aborts.
- Of four planted bugs, the model found one with the existing fixtures and all four with four hunt
  fixtures. The existing fixtures use constructors that throw, which hides `Instantiated`.
- The binding is 102 lines and holds several judgements that change verdicts.

## Alternative: Lean holds the theory, each language has a binding

Raised by the developer on 2026-12-10. Nothing was built or run in Lean. It extends the alternative
above: the formulas live in one place and the code is reached through a binding. Here that place is a
Lean file, not `theory.md`.

### The three parts

1. **Lean holds the signature, the axioms and the Goals.** A Goal is a `theorem`, and its proof is
   checked by the Lean kernel. This replaces the derivations an agent writes by hand today in
   `docs/theory_conclusions.md`.
2. **A binding per language reports facts.** A Java agent, or the equivalent for Go or Rust, writes a
   trace of facts such as `Instantiated(h)`. The trace format is the contract between the languages
   and the checker. The binding experiment already works this way: its checker is outside Java and
   reads only the trace.
3. **A checker evaluates the axioms over a trace.** It reports a violation, or what was not exercised.

### Who does what

| Work | Today | With this option |
|---|---|---|
| Decide that a Goal follows from the axioms | An agent derives it and another reviews it. | The Lean kernel checks the proof. |
| Find the proof | An agent. | An agent or a person. The kernel rejects a wrong one. |
| Decide that the code obeys an axiom | An agent reads the code and writes an Observation. | The checker evaluates recorded runs. |
| Write the axioms, the binding and the hunt fixtures | An agent or a person. | The same. |

The AI coordinates the theory. It is no longer the engine that verifies.

### What Lean does not give

- **No verdict on the code.** Lean never sees a run. Conformance still rests on the binding and the
  runs. A run that finds no violation is evidence, not proof.
- **No consistency check.** Lean accepts contradictory axioms, and then every theorem is provable.
  Consistency needs a model: a concrete structure in which every axiom is proved to hold.
- **No trust in the binding.** A binding that reports a fact at the wrong event makes every check
  pass. This is the same weak link as in the other forms.

### Costs and open points

- **Evaluating an axiom over a trace** needs every predicate to be decidable on that finite trace.
  Either Lean evaluates it, or the formulas are exported to a separate checker, which is then a second
  reader of the formulas that must agree with Lean.
- **The statement structure must be carried.** Identifiers, `.gloss`, `.origin` and the pins have no
  native place in Lean. They would be attributes or structured comments, and the theory check would
  read them from there. Assumption 3 (a theory file with the current structure) would need a
  generator from Lean, or would be dropped.
- **Fluents and Transformations need an encoding.** The theory uses states, frame conditions and
  transitive closure. Each has a standard Lean form, and none was tried here.
- **Readers and authors need Lean.** Today a reviewer reads first-order formulas with glosses. A Lean
  file asks more of a person, and the Professor would write Lean.
- **A second toolchain.** Lean and its build join Maven and Python in the build and the commit gate.
- **Unverified:** the size of the core theory in Lean, and how much of the proof work an agent can do
  unaided.

## Out of scope for this draft

- Proof that a statement holds for all runs.
- Export of the model to a prover.
- `docs/theory_conclusions.md`: verdicts and conformance stay with the Professor.
- Languages other than Java.

## Consequences of the decisions

- **Statements are expression trees, not lambdas.** A lambda can run but cannot be printed. Generating
  a theory file needs each formula as data. The Java of the model is therefore less direct than the
  spike's.
- **An agent sees events, not local variables.** It can record a method call, a return, a throw, an
  object creation and a field write. It cannot record the value of a local variable that is never
  passed to a call. A fact that exists only in a local needs a coarser model or a small change to the
  code.
- **The agent runs only where it is attached.** Tests run through Maven get it from the build. A test
  started another way runs unwatched unless the product attaches itself, as Mockito's inline mock
  maker does. Java 21 and later print a warning on self-attachment.
- **The agent needs a bytecode library.** That is a dependency of the product in test scope only.

## Open questions for the developer

1. **How a symbol is bound to code.** The model says what `Instantiated` means in logic. Nothing yet
   says which event of a run makes it true. Where is that written, and in what shape?
2. **Who owns the Java model.** Today only the Professor edits theory files. If the Java model is the
   source, does the Professor edit Java, or review the generated file while developers edit the model?
3. **Statements the product cannot run.** Many axioms and all Goals are not checkable in a run. Must
   the Java model still hold them, so the generated file is complete?
4. **Product boundary.** A separate repository and artifact, or a module of EventBob?
5. **Name.** "Model Wrapper" is a placeholder.
6. **Which form.** The typed Java model, the theory file plus a binding, or Lean plus a binding per
   language (see the two "Alternative" sections)? The answer settles open question 2 and changes
   assumption 3. With Lean, "Export of the model to a prover" leaves the out-of-scope list.
   **Answered on 2026-12-10: Lean plus a binding. See "Chosen direction".**
