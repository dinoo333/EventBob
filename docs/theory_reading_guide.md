# Reading the Theory Files

This guide explains how to read EventBob's theory files. It assumes no background in formal methods.

## Where to find

| You need | Go to |
|---|---|
| The meaning of a term, such as Observation or REVIEW line | [Glossary](#glossary), at the end of this guide |
| Real statements translated into English | [Worked translations](theory_expression_manual.md#10-worked-translations) in the manual |
| Common misreadings of formulas | [Pitfalls](theory_expression_manual.md#11-pitfalls) in the manual |
| A formula symbol read aloud | [Quick reference](theory_expression_manual.md#12-quick-reference) in the manual |
| One Goal followed from its criterion to its Conclusion | [Worked example: prod.G4](#worked-example-prodg4) below |

## What the theory is for

EventBob states its intent in `docs/business_use_cases.md`, its meaning in the domain specs, its structure in the
architecture docs, and its behavior in code. The theory restates these sources as logic, so a script and a reviewer
can check that they agree.

The theory answers three questions:

- Do the specs contradict each other?
- Does each acceptance criterion follow from the specs?
- Does the code behave as the specs say?

The theory never decides which source is right. A disagreement is reported to the owner of the source that must change.

## The files

| File | Content |
|---|---|
| `docs/theory.md` | The product theory: the reactor's structure, the business vocabulary, and the Goals. |
| `<module>/docs/theory.md` | One theory per Maven module, for example `io.eventbob.core/docs/theory.md`. |
| `docs/theory_conclusions.md` | The results: for each cached claim, whether the theory proves it and whether the code conforms. |

Theory files hold statements only. Results (verdicts and conformance) live only in `docs/theory_conclusions.md`.

`docs/theory.md` starts with an ASCII fallback table for the formula symbols of every theory file (`∀` = `forall`,
`∧` = `&`, and so on).

To read the formulas themselves, see [Reading Theory Expressions](theory_expression_manual.md). It explains every
symbol with examples, the difference between truth in a run and proof, and walks through thirteen real statements.

## Sections of a theory file

Each theory file has these sections, in this order. Only the product theory has section 9.

| Section | What it holds |
|---|---|
| 0. Identity | What the module is: its `artifactId`, packaging and kind. |
| 1. Imports | The theories this one uses, following the Maven dependencies. |
| 2. Signature | The vocabulary: sorts (kinds of things), constants, predicates, functions and definitions. |
| 3. Axioms | Rules the specs state, written as formulas. |
| 4. Transformations | State changes (steps), each with a precondition and a postcondition. |
| 5. Observations | Facts read from code or tests. |
| 6. Export | The part of the vocabulary other theories may import. |
| 7. Mappings | How an imported vocabulary is renamed or linked to this one, including bridges. |
| 8. Scenarios | Example sequences of steps. |
| 9. Goals | The acceptance criteria and Value clauses, written as formulas (product theory only). |

The product theory's Signature and Mappings sections have subsections. For example, "Business signature (Goals)" holds
the business vocabulary, and "Bridge definitions" links that vocabulary to the structure vocabulary.

## Statement IDs

Every non-blank line inside a fenced `text` block is a statement or a sub-line of one. A blank line may separate two
statements, but not a statement from its sub-lines. Prose between blocks explains them.

A statement ID has the form `<ctx>.<kind><n>`, for example `core.A1`:

- `<ctx>` is the theory's prefix, one per file: `prod` (product), `core`, `dw` (Dropwizard), `spring`, `acc`
  (acceptance), `ex` (example), and others.
- `<kind>` is one letter (table below).
- `<n>` counts from 0 or 1 without gaps, per kind and file.

| Kind | Meaning | Example |
|---|---|---|
| `I` | Identity fact | `prod.I1  artifactId = io.eventbob.parent` |
| `U` | Import of another theory | `prod.U1  core: io.eventbob.core/docs/theory.md, Export core.X1–core.X18, …` |
| `V` | Signature symbol: `sort`, `const`, `pred`, `func` or `def` | `prod.V56  pred JarContributesInterceptor ⊆ Microlith × JAR × Interceptor` |
| `A` | Axiom | `core.A1  [FOL]  ∀s,n,h. Bound(s,n,h) → ∃n2. Declares(classOf(h),n2)` |
| `T` | Transformation (a step) | `core.T1  ScanJarForHandlers(s,s',j) ↔ pre ∧ post` |
| `O` | Observation of code or tests | `core.O1  [∀ code-read]  …` |
| `X` | Export | `core.X1  sorts State, Jar, Class, Name, Handler, ClassLoader, Event, IName` |
| `M` | Mapping or bridge | `prod.M14  bridge  ∀m. DwHosted(m) → (SourcesAvailable(m) ↔ ∃x. Supplied[m](x))` |
| `S` | Scenario | `core.S1  ScanJarForHandlers(s0,s1,j1) ; InstantiateHandler(s1,s2,c1,h1) ; …` |
| `K` | Stakeholder of the Goals | `prod.K1  Stakeholder: Operator` |
| `G` | Goal: one acceptance criterion as a formula | `prod.G4  [FOL]  ∀m. … → Aborts(m) ∧ Exits(m) ∧ ¬AcceptsRequests(m)` |
| `W` | Value statement of a business use case | `prod.W1  Value: a misconfigured microlith fails fast …` |
| `P` | One Value clause as a formula, or marked `INEXPRESSIBLE` / `UNSOURCED` | `prod.P1  [FOL]  ∀m. Starts(m) ∧ (…) → Aborts(m) ∧ ¬AcceptsRequests(m)` |

IDs are unique across all theory files.

A tag in brackets after the ID names the logic or the basis of the formula. `[FOL]` is first-order logic. `[TC]`
marks a formula that needs transitive closure. `[HS1]` and `[HS2]` mark a statement that holds only under that
host-specific assumption set. `[ground]` and `[∀ code-read]` mark Observations (see below).

## Sub-lines

A sub-line adds a field to the statement above it: `<ID>.<field>  <text>`. Each field appears at most once per
statement.

| Field | Used on | Meaning |
|---|---|---|
| `.gloss` | most statements | The statement in plain English. Read this first. |
| `.origin` | identity facts, imports, symbols, axioms, transformations, Mappings, the stakeholder, Goals, Value clauses | Where the statement comes from: a doc path and a quoted sentence, a `pom.xml` element, or a `method:` note. |
| `.omits` | Goals | Wording of the acceptance criterion the formula leaves out, and why (usually: it is mechanism). |
| `.pre`, `.post` | transformations | The precondition and postcondition of the step. |
| `.subject` | Observations | The code member observed, for example `io.eventbob.core.JarHandlerLoader#scanAndLoad`. |
| `.file` | Observations | The file that holds the subject. |
| `.token` | Observations | A literal code fragment that must occur in `.file`. |
| `.check` | Observations | How the fact is checked: `code-read` (read from code), `config` (read from a `pom.xml`), `test <Class>#<method>` (a test proves it), or `absence <regex>` (no line of `.file` matches). |

## Origins and REVIEW lines

An `.origin` ties a statement to the spec sentence it formalizes:

```text
core.V33.origin  io.eventbob.core/docs/domain_spec.md §5 "a class with neither is skipped, not a hard failure"
```

The path names the doc. The quoted text, the anchor, must occur in that doc. The script checks that it does. An anchor
that occurs only inside a `TODO` note fails: a provisional sentence cannot be the source of a theory statement.

When a change edits a sentence that an anchor sits in, `--since` prints a `REVIEW` line:

```text
REVIEW prod.P9 docs/business_use_cases.md:221
```

A `REVIEW` line does not fail the check. It asks the theory's owner to confirm that the statement still means what the
edited sentence now says.

## Observations

An Observation records a fact about code, so the theory can be compared with the implementation. Its basis tag says
how general the fact is:

- `[ground]`: a fact about fixed states or runs, for example one acceptance test run.
- `[∀ code-read]`: a general fact read from the code, starting with `∀`.

The script checks that `.file` exists, that `.token` occurs in it, and that a `.check test` names a real test method.

## Conclusions

`docs/theory_conclusions.md` caches results. Its header defines the values; each section below it is one Conclusion.

A Conclusion ID starts with `D`, for example `D10.G4`, the Conclusion about `prod.G4`. A suffix `.HS1` or `.HS2` names a
host-specific assumption set (for example, `HS1`: one remote list is one handler source).

Each Conclusion has these fields:

| Field | Meaning |
|---|---|
| `.claim` | What is claimed, for example "T entails prod.G4". |
| `.premises` | The theory statements and Conclusions the proof uses. |
| `.delta` | Extra assumptions the proof needs, if any. |
| `.verdict` | Whether the theory proves the claim. |
| `.conformance` | Whether the Observations agree with the claim. |
| `.delta_m` | The run assumptions (Δ_M) under which the Observations give the claim, if any. |
| `.evidence` | The Observations and tests the conformance uses, and the definitions and Mappings that carry the Observations to the claim. |
| `.derivation` | The proof, in 3 to 8 numbered lines. |
| `.core` | For a REFUTED claim: the claim itself plus the minimal set of Observations that contradict it. |

The verdict values are `PROVEN`, `DISPROVEN`, `UNPROVEN`, `PROVEN UNDER ASSUMPTIONS` and `CONTRADICTED`, plus the
pre-verdicts `INEXPRESSIBLE` and `UNSOURCED`. The conformance values are `CONFIRMED`, `REFUTED`, `OPEN`,
`CONFIRMED UNDER Δ_M` and `N/A`. The header of `docs/theory_conclusions.md` defines each one.

These words appear only in `docs/theory_conclusions.md`. The one exception: a Value clause (`P`) may be marked
`INEXPRESSIBLE` or `UNSOURCED` in the theory itself.

## Running the check

```bash
python3 scripts/check_theory.py . --since HEAD
python3 scripts/check_theory.py . --self-test
```

The first command checks every theory file and `docs/theory_conclusions.md`, and prints a `REVIEW` line for each anchor
whose sentence changed since `HEAD`. It ends with `PASS` or `FAIL` and one line per error.

The second command checks the real files, then applies one deliberate fault per rule and confirms the script catches
it. It ends with `SELF-TEST PASS`.

## Worked example: prod.G4

The "Operate a microlith as a running service" use case has this acceptance criterion:

> Given the microlith is supplied no JAR that contributes a capability and no remote capability, when the microlith
> starts, then startup aborts and the process exits without accepting requests.

**1. The Goal.** `docs/theory.md` §9 holds:

```text
prod.G4  [FOL]  ∀m. ¬(∃j,c. JarSupplied(m,j) ∧ JarContributes(m,j,c)) ∧ ¬(∃c. RemoteSupplied(m,c)) ∧ Starts(m) → Aborts(m) ∧ Exits(m) ∧ ¬AcceptsRequests(m)
```

Read it as: for every microlith `m`, if no supplied JAR contributes a capability, no remote capability is supplied,
and `m` starts, then `m` aborts, exits and never accepts requests. The `.gloss` says the same in English. The
`.origin` quotes the criterion word for word. `.omits none` says the formula drops no wording.

**2. The symbols.** Each predicate is a business-signature symbol in §2, with its own `.gloss` and `.origin`, for
example `prod.V35  pred JarSupplied ⊆ Microlith × JAR`. Bridges in §7 (`prod.M…  bridge`) link these business symbols to
the structure symbols of the core and host theories, where the axioms about loading live.

**3. The Conclusion.** `docs/theory_conclusions.md` § `D10.G4` gives the result:

- `.verdict UNPROVEN`: the theory proves "aborts" and "does not accept requests" under the listed assumptions, but no
  bridge carries "exits", so the whole Goal is not proven.
- `.conformance OPEN`: two acceptance test runs each show one instance, `acc.O5` of Case A and `acc.O41` of Case B, but
  no Observation carries "exits".
- `.derivation` walks through the two cases and the Spring host. Case A: no JAR is supplied. Case B: some JAR is
  supplied, and none contributes a capability; this includes JARs that hold only interceptors.

An `UNPROVEN` verdict is a finding, not an error in the file. It names a gap that the owner of a spec or a bridge can
close.

## Glossary

The terms of the theory files, `docs/theory_conclusions.md` and `scripts/check_theory.py`, in alphabetical order. Each
example quotes a real statement. The verdict and conformance values follow the terms. For formula symbols, see the
manual's [symbols, one by one](theory_expression_manual.md#4-the-symbols-one-by-one) and
[Quick reference](theory_expression_manual.md#12-quick-reference).

### Terms

These are the theory's own terms. The domain terms, such as microlith or capability, are defined in the Ubiquitous
Language tables of the domain specs: `docs/domain_spec.md` and the `docs/domain_spec.md` of the core, Dropwizard and
Spring modules.

**Acceptance criterion.** One bullet under "Acceptance criteria" of a business use case in
`docs/business_use_cases.md`. Each formalized criterion becomes one Goal. Today two use cases have Goals: "Operate a
microlith as a running service" (`prod.G1`–`prod.G7`) and "Attach interceptors to capabilities by configuration"
(`prod.G8`–`prod.G24`). Example: `prod.G4.origin` quotes "Given the microlith is
supplied no JAR that contributes a capability and no remote capability, when the microlith starts, …".

**Anchor.** The quoted text in an `.origin`. It must occur in the cited doc, outside a `TODO` note. Example: in
`core.V33.origin`, the anchor is "a class with neither is skipped, not a hard failure".

**Axiom.** An `A` statement: a rule a spec states, written as a formula. It needs a `.gloss` and an `.origin`.
Example: `core.A14  [FOL]  ∀s,e. ∃r. Routes(s,e,r)`, glossed "Routing any event in any state completes with an event."

**Basis tag.** The tag of an Observation: `[ground]` or `[∀ code-read]`. See Tag.

**Bridge.** A Mapping marked `bridge`. It links a business-signature symbol to structure symbols. Example:
`prod.M17  bridge  ∀m. DwHosted(m) → (AcceptsRequests(m) ↔ ∃s. ServerStarted[m](s))`.

**Caching rule.** The rule in the header of `docs/theory_conclusions.md` that limits what the file caches: Goal and
Value entailments, lemmas a Goal proof cites, Mapping obligations, and DISPROVEN or REFUTED claims that record a defect.
Other findings go to the change's checklist. Example: `D4` stays cached because it records a defect (`D4.derivation`
line 6).

**Carry over.** An Observation of a module theory carries over to a microlith when a Mapping reads the module's symbols
at that microlith. The header of `docs/theory_conclusions.md` lists which Observations carry over where. Example:
`D20.derivation` line 4, "spring.O10 carries over to every Spring-hosted m and gives φ".

**Check (`.check`).** The sub-line of an Observation that says how its fact is checked. It has four kinds:

- `code-read`: read from the code. Example: `core.O1.check  code-read`.
- `config`: read from a `pom.xml`. Example: `prod.O1.check  config`.
- `test <Class>#<method>`: the named test proves it. The script checks that the method exists. Example:
  `acc.O5.check  test BootstrapMicrolithAcceptanceTest#noCapabilitiesSupplied_abortsStartupWithoutAcceptingRequests`.
- `absence <regex>`: no line of `.file` matches the regex. The script checks this. Example:
  `prod.O12.check  absence <artifactId>io\.eventbob\.spring<`.

**Claim (`.claim`).** What a Conclusion states, in words. The Conclusion's first line holds its formula φ, or
`[none]  no formula: …` when the claim has none (`D10.P2`). Example:
`D10.G4.claim  T entails prod.G4.`

**Conclusion.** One cached result in `docs/theory_conclusions.md`: a claim with its verdict and its conformance. Its ID
is `D<n>`, optionally followed by a Goal or Value clause (`.G4`, `.P2`) and a host-specific set (`.HS1`). A removed
Conclusion ID is never reused. Example: `D10.G3.HS1` is the Conclusion about `prod.G3` under HS1.

**Conformance (`.conformance`).** Whether the Observations agree with a claim. It uses the Observations only, so it is
independent of the verdict. Example: `D6` has `.verdict PROVEN` and `.conformance REFUTED`: the specs prove that routing
always completes with an event, and `core.O7` observes a routing that does not.

**Context (`<ctx>`).** The lowercase prefix of a statement ID. Each theory file has its own, for example `core` for
`io.eventbob.core/docs/theory.md` and `brdw` for `io.eventbob.acceptance.broken.dw`. Example: `brdw.O2` is
Observation 2 of the `brdw` theory.

**Core (`.core`).** For a REFUTED claim: the claim φ and a minimal set of Observations that together contradict it.
Example: `D4.core  φ, core.O1`.

**Definition (`def`).** A `V` statement that names a longer formula. It adds no new fact. Example:
`prod.V51  def ∀m. Hosted(m) ↔ DwHosted(m) ∨ SpringHosted(m)`.

**Delta (`.delta`, Δ).** The extra assumptions a verdict needs beyond the spec theory, or `none`. The header of
`docs/theory_conclusions.md` names the shared sets: `Δ_dw` (every microlith the claim speaks about is
Dropwizard-hosted), `Δ_host` (every such microlith is Dropwizard-hosted or Spring-hosted) and `Δ_term` (a startup that
begins reaches an outcome: its assembly aborts, or the server starts at a Dropwizard-hosted m, or the router is built at
a microlith that is not Dropwizard-hosted). Example:
`D10.G3.HS1.delta  Δ_host; Δ_term`.

**Delta_M (`.delta_m`, Δ_M).** Assumptions that, added to the Observations, give the claim. A conformance that needs
them is CONFIRMED UNDER Δ_M. Under OPEN, `.delta_m` may record a Δ_M under which the Observations give an instance of
the claim or of its negation; in `D10.G4.delta_m` it gives only the Aborts and ¬AcceptsRequests conjuncts at two runs.
Example: `D27.delta_m  Δ_M = {∀m. SpringHosted(m) → ¬DwHosted(m)}: no microlith has both hosts. …`

**Derivation (`.derivation`).** The proof of a Conclusion, in 3 to 8 numbered lines. Every ID it cites must appear in
`.premises`, `.delta`, `.delta_m` or `.evidence`. Example: `D20.derivation  1. spring.T5.post, read at m under
prod.M32, sets LoaderClosed(s') for every abort. T ⊢ φ. PROVEN.`

**Evidence (`.evidence`).** The Observations and tests a conformance uses, with the definitions and Mappings that carry
them to the claim. Example: `D4.evidence  core.O1, core.O3;
JarHandlerLoaderTest#loadHandlers_withDuplicateAcrossJars_abortsBeforeAnyCapabilityIsCreated`.

**Export.** An `X` statement: symbols or sentences that other theories may import. Example:
`core.X1  sorts State, Jar, Class, Name, Handler, ClassLoader, Event, IName`.

**File (`.file`).** The sub-line of an Observation that names the file holding its subject. The script checks that it
exists. Example: `core.O1.file  io.eventbob.core/src/main/java/io/eventbob/core/JarHandlerLoader.java`.

**Fluent.** A fact that can change from one state to the next. `core.V37` lists the core fluents in its set `F`.
Example: `core.V37  def ∀s,s'. Keeps_P(s,s') ↔ …, for each fluent P ∈ F = {Discovered, Instantiated, Bound, …}`.

**Gloss (`.gloss`).** The statement in plain English. Read it first, then check it against the formula. Example:
`core.T4.gloss  The router finds the handler registered under the target of e and starts it on a virtual thread.`

**Goal.** A `G` statement of the product theory: one acceptance criterion as a formula over the business signature. It
needs `.gloss`, `.origin` (the full criterion bullet) and `.omits`. Example: `prod.G4  [FOL]  ∀m. ¬(∃j,c.
JarSupplied(m,j) ∧ JarContributes(m,j,c)) ∧ … → Aborts(m) ∧ Exits(m) ∧ ¬AcceptsRequests(m)`.

**Host-specific assumption set (HS1, HS2).** One of two alternative assumptions about what a handler source is. HS1:
one remote list is one handler source (`dw.A17`, `spring.A14`, bridge `prod.M30`). HS2: each remote declaration is one
handler source (`dw.A18`, `spring.A15`, bridge `prod.M31`). Each set is one axiom per host plus one bridge. A
statement tagged `[HS1]` or `[HS2]`, and a Conclusion suffixed `.HS1` or `.HS2`, holds only under that set. Example:
`dw.A17  [FOL][HS1]  ∀rc1,rc2. sourceOf(rc1) = sourceOf(rc2)`.

**Identity fact.** An `I` statement: what the module is, read from its `pom.xml`. Example:
`core.I1  artifactId = io.eventbob.core`.

**Image.** What a Mapping turns a symbol or sentence into in the importing theory. Example: under `prod.M1`, each func,
pred, def and Step of `core.X2–core.X6` "has the image P[m]", its copy at microlith m.

**Import.** A `U` statement: another theory's Export that this theory uses. Imports follow the Maven dependencies, or
the module list of an aggregator. An import through a test-scope dependency is evidence only. Example:
`prod.U1  core: io.eventbob.core/docs/theory.md, Export core.X1–core.X18, under the Mappings of §7`.

**Interchangeable pair.** A Dropwizard symbol and a Spring symbol that `prod.M8` pairs because they name the same
ubiquitous-language term. A parity Conclusion proves that a pair behaves alike. `prod.M35` pairs further symbols whose
content differs; only the parity theorems of `prod.M8` pairs are cached. Example: `D20.claim  Parity: an aborted
Spring-hosted startup in which no source supplies a capability also closes the JAR loader.`

**Lemma.** A Conclusion that a Goal proof cites in its `.premises`. Example: `D10.G4.premises` cites `D29`, whose claim
begins "Abort path".

**Mapping.** An `M` statement: how this theory reads an imported theory's symbols, sentences or runs. Example:
`prod.M2  core sentences core.X7–core.X18 ↦ ∀m. φ[m]`: each of those core sentences holds at every microlith.

**Mapping obligation.** A PROVEN parity theorem of an interchangeable pair of `prod.M8`. The caching rule keeps it.
Example: `D20`.

**Model, countermodel.** A model of the spec theory is a situation in which all its statements hold. A countermodel to
a claim is a model in which the claim fails; it shows that the theory does not prove the claim. Example:
`D10.G6.derivation` line 3, "Without Δ_host, a microlith hosted by neither host is a countermodel".

**None placeholder.** A statement whose body is `none`, or starts with `none:`, records an empty section. Example:
`prod.T0  none: the product defines no Step of its own; …`.

**Observation.** An `O` statement: a fact read from code, configuration or a test, so the theory can be compared with
the implementation. It needs a basis tag, `.subject`, `.file`, `.token`, `.check` and `.gloss`. Example:
`core.O1  [∀ code-read]  ∀s,h,c1,c2,j1,j2,n. … → ¬Instantiated(s,h)`.

**Omits (`.omits`).** The wording of the acceptance criterion that a Goal's formula leaves out, and why, or `none`.
Example: `prod.G3.omits  "the conflict is detected before the router is built": detection and the router are
mechanism`.

**Origin (`.origin`).** Where a statement comes from: a doc or code path with one or more quoted anchors, a `pom.xml`
element, or a `method:` note for a modelling choice. A code path occurs, for example, in `brdw.V5.origin`. Examples:
`core.I1.origin  io.eventbob.core/pom.xml <artifactId>`;
`prod.V13.origin  method: the code is a family of structures, one per microlith configuration`.

**Parity.** See Interchangeable pair.

**Pre-verdict.** INEXPRESSIBLE or UNSOURCED: a verdict given before any proof, because the claim cannot be stated or
has no source. These are the only verdict words a theory file may hold, and only on a Value clause. Example:
`prod.P4  UNSOURCED  "eliminate chatty calls"`.

**Premises (`.premises`).** The theory statements and Conclusions that the verdict uses. Example:
`D20.premises  prod.M32, prod.M8, spring.T5, dw.T5`.

**Relativized.** A quantifier relativized to R ranges only over the things for which R holds: "every JAR" becomes
"every supplied JAR". Example: `dw.M2  core sort Jar ↦ {j : Jar | SuppliedJar(j)}; every core quantifier over Jar is
relativized to SuppliedJar`.

**REVIEW line.** A line `REVIEW <ID> <doc>:<line>` that `--since` prints when a change edits the sentence an anchor sits
in. It does not fail the check. It asks the theory's owner to confirm the statement against the edited sentence.
Example: an edit of the criterion that `prod.G4` quotes, at line 53 of `docs/business_use_cases.md`, prints
`REVIEW prod.G4 docs/business_use_cases.md:53`.

**Run constant.** A constant that names one test run, written `M_<name>`. Example: `acc.O5  [ground]  M_noCaps ⊨ …` is
about the run `M_noCaps`, and `prod.M7` maps it to a Microlith constant.

**Scenario.** An `S` statement: an example sequence of steps, joined by `;`. Its variables name the states and things
of one run. Example: `core.S2  ScanJarForHandlers(s0,s1,j1) ; AbortStartup(s1,s2)`.

**Signature.** A theory's vocabulary, in its §2: the `V` statements that declare sorts, constants, predicates, functions
and definitions. The product theory splits it into subsections, among them the structure signature, the vocabulary
of the modules, and the business signature, the vocabulary of the Goals. Others include the request signature, the
start state and Spring hosting. Example: `prod.V35  pred JarSupplied ⊆ Microlith × JAR` is in the
business signature.

**Sort.** A kind of thing, like a type. Example: `prod.V10  sort Microlith`.

**Spec theory.** Every theory statement except Goals and Observations. A verdict is about the spec theory, except for
a Value clause (see Verdict). The manual
writes it `T` ([§4.19](theory_expression_manual.md#419-talking-about-formulas)). Example:
`D10.G4.claim  T entails prod.G4.`

**Stakeholder.** A `K` statement: the role the Goals serve. Example: `prod.K1  Stakeholder: Operator`.

**Statement.** A line in a fenced `text` block that starts with a statement ID, together with its sub-lines. Example:
`core.A7`, with its sub-lines `core.A7.gloss` and `core.A7.origin`.

**Statement ID.** `<ctx>.<kind><n>`: a context, one kind letter and a number. IDs are unique across all theory files.
Example: `spring.T5  AbortAssembly(s,s') ↔ pre ∧ post` is Transformation 5 of the `spring` theory.

**Sub-line.** A line `<ID>.<field>  <text>` that adds one field to the statement above it. No blank line may separate
it from its statement. In a theory, each field appears at most once; in a Conclusion, only `.derivation` repeats.
Example: `core.O1.gloss`.

**Subject (`.subject`).** The code member an Observation reads, as `<class>#<member>`, or as `<module>#<member>` for a
`pom.xml` (`prod.O22.subject  io.eventbob.acceptance.broken.dw#dependencies`). The script checks that the member occurs
in `.file`. Example: `core.O1.subject  io.eventbob.core.JarHandlerLoader#scanAndLoad`.

**Tag.** A bracketed word after the ID that names the logic or the basis of the statement. The manual's
[§8](theory_expression_manual.md#8-tags-in-brackets) and the [Reading conventions](theory.md#reading-conventions) of
`docs/theory.md` define each tag. Examples:

- `[FOL]`, first-order logic: `core.A7  [FOL]  …`.
- `[TC]`, transitive closure: `prod.A13  [TC]  ∀n. InLayer(n,InfraLib) → ¬Dep⁺(mCore,n)`.
- `[closed-world]`, the listed steps and nothing else: `accp.A1  [FOL][closed-world]  ∀s,s'. StepAccp(s,s') ↔ ⊥`.
- `[HS1]`, `[HS2]`: see Host-specific assumption set.
- `[ground]`, an Observation about named things: `prod.O22  [ground]  Dep(mAccBrokenDw,mDw)`.
- `[∀ code-read]`, an Observation of a general fact, starting with `∀`: `prod.O9  [∀ code-read]  ∀n. ¬Dep(mCore,n)`.
- `[evidence-only]`, an import or export that only Observations and Mappings use: `accp.X4  acc.X1–acc.X2
  [evidence-only]`.
- `[test-scope, evidence-only]`, the same through a test-scope dependency: `acc.U1  core: …, Export core.X1–core.X18
  [test-scope, evidence-only]`.

**Token (`.token`).** A literal code fragment that must occur in the Observation's `.file`. It pins the Observation to
the code that does the work. Example: `core.O1.token  jarByCapability.putIfAbsent(declaration.capability(), jarPath);`.

**Transformation.** A `T` statement: one step from state `s` to state `s'`, written `<Step>(s,s',…) ↔ pre ∧ post`.
`.pre` is the precondition in `s`; `.post` relates `s` to `s'`. Example: `core.T2  InstantiateHandler(s,s',c,h) ↔ pre ∧
post`, with `core.T2.pre  ¬Aborted(s) ∧ ¬InvalidJars ∧ DiscoveryComplete(s) ∧ …`.

**Vacuous truth.** An implication whose condition never holds is true. A Conclusion uses it to show that the theory
does not disprove a Goal. Example: `D10.G4.derivation` line 5, "a model of T in which no microlith starts satisfies
φ". See the manual's [§4.5](theory_expression_manual.md#45-if--then).

**Value clause.** A `P` statement: one clause of a Value statement as a formula, or marked INEXPRESSIBLE or UNSOURCED.
Example: `prod.P2  INEXPRESSIBLE  "capabilities become available/unavailable without half-initialized state"`.

**Value statement.** A `W` statement: the Value of a business use case. Example: `prod.W1  Value: a misconfigured
microlith fails fast at startup without accepting requests; …`.

**Verdict (`.verdict`).** Whether the spec theory proves a claim. For a Value clause (`D10.P1`–`D10.P3`), the claim is
that the Goals of its use case entail the clause, so the verdict is about those Goals. The values follow.

### Verdict and conformance values

The header of `docs/theory_conclusions.md` defines each value. The manual's
[§5.5](theory_expression_manual.md#55-the-verdicts-in-plain-words) gives their formulas. For a Value-clause Conclusion,
read "the spec theory" below as "the Goals of its use case".

| Value | Kind | Meaning | Example |
|---|---|---|---|
| `CONFIRMED` | conformance | The Observations prove the claim. | `D20.conformance  CONFIRMED`, through `spring.O10` |
| `CONFIRMED UNDER Δ_M` | conformance | The Observations prove the claim once the assumptions Δ_M in `.delta_m` are added. | `D27.conformance  CONFIRMED UNDER Δ_M` |
| `CONTRADICTED` | verdict | The spec theory proves a contradiction, so every verdict over it is void. | No Conclusion has it. |
| `DISPROVEN` | verdict | The spec theory proves the claim false. | `D4.verdict  DISPROVEN` |
| `INEXPRESSIBLE` | pre-verdict | The logic cannot state the claim. | `D10.P2.verdict  INEXPRESSIBLE`, for `prod.P2` |
| `N/A` | conformance | The claim is outside the Observations' vocabulary. The script also accepts it as a verdict; no Conclusion uses it so. | `D10.P2.conformance  N/A` |
| `OPEN` | conformance | Neither CONFIRMED, CONFIRMED UNDER Δ_M nor REFUTED. | `D10.G4.conformance  OPEN` |
| `PROVEN` | verdict | The spec theory proves the claim. | `D20.verdict  PROVEN` |
| `PROVEN UNDER ASSUMPTIONS` | verdict | The spec theory proves the claim once the assumptions in `.delta` are added. | `D10.G3.HS1.verdict  PROVEN UNDER ASSUMPTIONS`, with `.delta  Δ_host; Δ_term` |
| `REFUTED` | conformance | The Observations contradict the claim; `.core` names the contradicting set. | `D6.conformance  REFUTED`, with `D6.core  φ, core.O7` |
| `UNPROVEN` | verdict | The spec theory proves neither the claim nor its negation. | `D10.G4.verdict  UNPROVEN` |
| `UNSOURCED` | pre-verdict | No spec defines the claim's symbols. | `prod.P4  UNSOURCED  "eliminate chatty calls"`; no Conclusion has it. |
