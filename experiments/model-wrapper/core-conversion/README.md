# Core theory converted to the Java model shape

An experiment for the Model Wrapper draft (`../business_use_cases.md`). Written on 2026-12-08.

## Files

| File | What it is |
|---|---|
| `theory.md` | Copy of `io.eventbob.core/docs/theory.md` as of commit `f319b7c`. The source. |
| `CoreTheory.java` | The same 231 statements in the Java shape. Generated; 2,388 lines. |
| `convert_theory.py` | The converter. Run: `python3 convert_theory.py theory.md CoreTheory.java report.txt`. |
| `report.txt` | The converter's counts. |
| `stub/io/modelwrapper/Model.java` | Method signatures only, so `CoreTheory.java` compiles. No method does anything. It is not a library design. |

## Why core

It is the theory every other theory imports. It has all the hard parts: twelve fluents, seven
Transformations with frame conditions, 54 axioms, transitive closure, a scheme, and 31 Observations.

## What was checked

- **Parse and print back.** The converter reads each formula into a tree and prints the tree. The
  output equals the source text for 126 of 129 formulas. This checks the tree, in Python. It does not
  check a Java printer; none exists.
- **Sorts.** Every variable's sort was inferred from the declared signatures. None is left without a
  sort, and no statement uses one variable with two sorts.
- **Compilation.** `CoreTheory.java` compiles against the stub with JDK 25, with no warning. The class
  initialises, so no field is used before it is set.
- **The compiler rejects a wrong sort.** Passing a `Name` variable where `InJar` takes a `Class`, in `core.A45`,
  gives: `incompatible types: Var<Name> cannot be converted to Term<Class>`.

Nothing was run against code. The stub evaluates nothing.

## How to compare

Search for an identifier in both files, for example `core.A45`, `core.T1` or `core.O24`. In the Java
the identifier is the string given to `axiom(...)`, `step(...)` and the like; the field has a name.

```text
core.A45  [FOL]  ∀s,h,c,j,n,b. InJar(c,j) ∧ Declares(c,n) ∧ BuiltIn(n,b) → ¬Instantiated(s,h)
```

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

## Shape decisions the conversion forced

1. **Pins and references stay strings** (developer's decision). `.gloss`, `.origin`, `.subject`,
   `.file`, `.token` and `.check` keep the text and the rules of the theory file. The model therefore
   refers to no class of the code under check. A renamed method is caught by the theory check, as
   today, not by the compiler.
2. **Variables are named for what they are** (developer's decision). Each variable is a typed field
   with a Java name that says its role and the theory's name in quotes:
   `Var<S.Class> javaClass = Class.var("c")`. The Java reads `javaClass`; the generated text prints
   `c`. The names come from a table in `convert_theory.py`, written by hand from the glosses: 30
   entries, keyed by sort and letter. The lambda form of the first illustration was dropped, because
   Java loses lambda parameter names.
3. **Statements and symbols have names too** (developer's decision). A statement field is named for
   what it says: `core.A45` is `builtInNameClaimedByJarBlocksInstantiation`, `core.O24` is
   `observedScanRejectsBuiltInName`, `core.T4` is `routeEventBeginStep`, `core.V33` is
   `skippedDefinition`, and the fluent scheme `core.V37` is `fluents`. The identifier stays as the
   string, so the generated text and the other theories still refer to `core.A45`. Terse symbols get
   words: `cap` is `interceptedCapabilityOf`, `ga` is `loaderAspectsConfiguration`, `IName` is
   `InterceptorName`. Other symbols keep the theory's name (`InJar`, `Skipped`). The 85 axiom and
   Observation names were written by hand from the glosses; definitions, Transformations and exported
   sentences are named by rule.
4. **`.of(...)` applies a symbol.** A Java field cannot be called. `InJar(c, j)` in the first
   illustration was not valid Java for a symbol declared as a field.
5. **One marker type per sort.** `Name` and `IName` are both strings in the code, and `ClassLoader`
   and `CtxLoader` are both class loaders. Marker types keep them apart for the compiler. A sort is
   not a Java class of the code: `Handler` covers handler instances and interceptor instances
   (`core.V5.gloss`).
6. **Symbols before statements.** Java cannot use a field before its declaration. The theory does:
   `core.V33` uses `core.V57`, and `core.V44` uses `core.T1`. So the file declares all symbols first,
   then the statements. The order of the theory file is restored by the `THEORY` list at the end,
   which names every statement by section.
7. **A prime becomes a word.** `s'` is `nextState` and `k'` is `earlierPosition`.

## What did not fit

- **Three statements are kept as text.**
  - `core.V37` is a scheme: one definition per fluent, with `x̄` and "for each fluent P ∈ F". The
    formula is a string. The fluent set is real data, and `fluents.keepsExcept(...)` builds each frame
    condition from it.
  - `core.O5` and `core.O6` are interpretation facts (`Router^M = ...`), not formulas.
- **Nine theory names carry more than one sort** across the file (`x` carries four). Meaningful Java
  names remove the clash: `x` is `interceptorName`, `anyEvent`, `anyHandler` or `anyResult`.
- **Some names are weak.** Where the theory uses a second variable of one sort with no stated role,
  the table can only say `otherClass`, `otherJar` or `midState`. Better names need the author.
- **Glosses still use the theory's letters.** `core.T4.gloss` says "the target of e", and the Java
  says `event`. A reader of the Java must map one to the other.
- **23 formulas have parentheses the grammar does not need**, for example the last conjunct of
  `core.A17`. A tree does not keep them. A generator would print these 23 without them, so the
  generated text would differ from today's unless the tree records each pair. `report.txt` lists them.
- **The file is about 2.4 times as long.** 2,388 lines against 986. Meaningful names add about 300
  lines, because more calls no longer fit on one line.
- **Names are a second thing to keep right.** A name can say something the formula does not. Nothing
  checks a name against its formula or its gloss. Glosses and origins are wrapped at 108
  columns, and each conjunct takes a line.
- **Deep formulas read worse in Java.** Compare `core.T1.post` or `core.A48` in both files.

## What the conversion showed

- **14 of 31 Observations repeat an axiom's formula word for word** (`report.txt` lists the pairs).
  The conversion writes each in full, as the theory does. A model could let an Observation name its
  axiom instead.
- **`.file` follows from `.subject`** in 31 of 31 Observations.
- **The model is self-contained.** With string pins, nothing in it binds a symbol to the code. What
  makes `Instantiated` true in a run is not in this file. That binding is the part of the product
  that is still undesigned.
