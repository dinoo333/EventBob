# Reading the Theory Files

This guide explains how to read EventBob's theory files. It assumes no background in formal methods.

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
| `V` | Signature symbol: `sort`, `const`, `pred`, `func` or `def` | `prod.V56  pred JarContributesInterceptor ⊆ Microlith × CapabilitiesJar × Interceptor` |
| `A` | Axiom | `core.A1  [FOL]  ∀s,n,h. Bound(s,n,h) → ¬Skipped(classOf(h))` |
| `T` | Transformation (a step) | `core.T1  ScanJarForHandlers(s,s',j) ↔ pre ∧ post` |
| `O` | Observation of code or tests | `core.O1  [∀ code-read]  …` |
| `X` | Export | `core.X1  sorts State, Jar, Class, Name, Handler, ClassLoader, Event` |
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
core.V33.origin  io.eventbob.core/docs/domain_spec.md §5 "a class without a capability declaration is skipped"
```

The path names the doc. The quoted text, the anchor, must occur in that doc. The script checks that it does. An anchor
that occurs only inside a `TODO` note fails: a provisional sentence cannot be the source of a theory statement.

When a change edits a sentence that an anchor sits in, `--since` prints a `REVIEW` line:

```text
REVIEW prod.P9 docs/business_use_cases.md:212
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
example `prod.V35  pred JarSupplied ⊆ Microlith × CapabilitiesJar`. Bridges in §7 (`prod.M…  bridge`) link these business symbols to
the structure symbols of the core and host theories, where the axioms about loading live.

**3. The Conclusion.** `docs/theory_conclusions.md` § `D10.G4` gives the result:

- `.verdict UNPROVEN`: the theory proves "aborts" and "does not accept requests" under the listed assumptions, but no
  bridge carries "exits", so the whole Goal is not proven.
- `.conformance OPEN`: an acceptance test run (`acc.O5`) shows one instance, but no Observation covers every case.
- `.derivation` walks through the two cases (no JAR at all; JARs that contribute nothing) and the Spring host.

An `UNPROVEN` verdict is a finding, not an error in the file. It names a gap that the owner of a spec or a bridge can
close.
