# Binding experiment: core axioms checked against recorded runs

An experiment for the Model Wrapper draft (`../business_use_cases.md`, section "Alternative"). Run on
2026-12-10 against `main` at commit `ec3ec4d`, in a temporary worktree. No project file was changed.

## Question

Can a small binding, with a Java agent and no change to the code, let the axioms of
`io.eventbob.core/docs/theory.md` judge the existing tests? Does it find a planted bug? Does it say what
it did not check?

## Parts

| File | What it is | Lines |
|---|---|---|
| `binding/.../CoreBinding.java` | The binding: 8 symbols, 9 probes. | 102 |
| `agent/.../Agent.java`, `Binding.java`, `Recorder.java` | The Java agent. It adds a call at the entry and return of each bound method and writes the facts to a trace file. JDK 25 only, no library. | 373 |
| `check_trace.py` | Reads the formulas from the theory file and evaluates each axiom over the trace. It reuses the parser of `../core-conversion/convert_theory.py`. | 438 |
| `hunt/ModelHuntTest.java` | Four fixtures written to break a statement. They assert nothing. | 69 |
| `planted/*.diff` | The four planted bugs. | |
| `runs/*.report.txt` | The verdicts of each run. The traces (`*.jsonl`) and Maven logs are not committed; `run.sh` writes them again. | |
| `build.sh`, `run.sh` | Build the agent; run core's tests under it and check the trace. | |

The formulas are not copied anywhere. The checker reads `theory.md`.

## What is bound

| Symbol | Event that makes it true |
|---|---|
| world (one per loader), sort `Jar`, `BuiltIn(n,b)` | return of the `JarHandlerLoader` constructor |
| `InJar(c,j)` | entry of `JarHandlerLoader.annotationDescriptors`, once per class entry the scan reads |
| `Declares(c,n)` | return of the `DiscoveredHandler` constructor |
| `DeclaresIName(c,x)`, `MarkedNameless(c)` | return of `JarHandlerLoader.interceptorName`; entry of `noInterceptorName` |
| `Instantiated(s,h)`, `classOf(h)` | return of `JarHandlerLoader.instantiate` |
| `CreatedFor(s,l,j)` | return of the `CapabilitiesJarClassLoader` constructor |

With these 8 symbols, 9 of the 54 axioms can be evaluated: `core.A4`, `A5`, `A7`, `A9`, `A10`, `A11`,
`A28`, `A44`, `A45`. The other 45 are reported `NOT BOUND` with the symbols they lack.

## Results

### 1. The existing tests, unchanged code

160 tests pass. 55 loaders were recorded. 8 statements held, each with its premise true in at least one
run. One was violated:

```text
core.A4   VIOLATED       in 1 of 55 worlds; first: JarHandlerLoaderTest#loadHandlers_withSameJarTwice_...
                         s=5  l1=CapabilitiesJarClassLoader#101  j=dup.jar  l2=CapabilitiesJarClassLoader#102
                         CreatedFor at io.eventbob.core.CapabilitiesJarClassLoader.<init>:43
```

`core.A4` says at most one isolated class loader exists per JAR. When the same JAR is listed twice,
`scanAndLoad` creates a second class loader for it, then finds the duplicate capability name, aborts and
closes both. No test asserts on the number of class loaders. This was not planted.

The Professor reviewed it on 2026-12-10 (read-only) and confirmed the behaviour from the source:

- `CreatedFor` means "constructed" (`core.V16.gloss`, `core.O2`), as the binding reads it.
- The theory has no exemption for an aborted startup.
- The verdict depends on what a `Jar` is. If it is a path, the code contradicts `core.A4`. If it is an
  entry of the configured list, there is no disagreement and the binding, which names a JAR by its
  path, merges two `Jar`s. No spec sentence said which.
- With a path, a second gap follows: `InvalidJars` (`core.V43`) is false for one class in one JAR, so
  the theory permits no abort where the code aborts.
- No Observation covers `core.A4`.

The developer decided on 2026-12-10: a `Jar` is a path, so two list entries with the same path refer
to the same JAR. Listing a JAR twice is a configuration error: startup must abort at once. The loader
does not deduplicate. The specs, the theory and the code do not yet say this.

### 2. Four planted bugs, existing tests only

| Planted bug | Statement it breaks | Unit tests | Model |
|---|---|---|---|
| 1. Built-in name check removed | `core.A45` | 1 failure | not found |
| 2. Capability class created once per name | `core.A11` | 1 failure | **found** |
| 3. Duplicate interceptor name accepted within one JAR | `core.A44` | 1 failure | not found |
| 4. Duplicate capability name accepted within one JAR | `core.A7` | 1 failure | not found |

The unit tests found all four. The model found one.

The cause: the existing fixtures for these cases use classes whose constructor throws ("constructor
ran"). That is how the tests prove nothing was created. With the bug, the loader goes on, the
constructor throws, and no handler instance exists. `Instantiated` stays false, so the statement holds
by its letter. The fixture was designed for an assertion on the error message, and it hides the event
the model needs.

### 3. The same four bugs, with hunt fixtures

`ModelHuntTest` repeats the four cases with classes that can be created. It asserts nothing.

| Planted bug | Model, with hunt fixtures |
|---|---|
| 1 | `core.A45` VIOLATED |
| 2 | `core.A11` VIOLATED |
| 3 | `core.A44` VIOLATED |
| 4 | `core.A7` VIOLATED, and `core.A11` VIOLATED |

On unchanged code the hunt fixtures break nothing new; `core.A4` is violated as before. A report names
the values and the code location of each fact:

```text
core.A45  VIOLATED       in 1 of 59 worlds; first: ModelHuntTest#creatableClassClaimsBuiltInName
                         c=hunt1.Claims@claims.jar  j=claims.jar  n=healthcheck  b=...Lambda#4  s=5  h=Claims#6
                         InJar at io.eventbob.core.JarHandlerLoader.annotationDescriptors
                         Declares at io.eventbob.core.DiscoveredHandler.<init>:36
                         BuiltIn at io.eventbob.core.JarHandlerLoader.<init>:88
                         Instantiated at io.eventbob.core.JarHandlerLoader.instantiate:434
```

## What the experiment showed

- **The mechanism works without touching the code.** A 102-line binding and an agent with no
  dependency were enough to evaluate 9 axioms. The tests ran with the agent attached and all passed.
- **It found a disagreement no test asserts** (`core.A4`), in the first run.
- **Existing fixtures are not enough.** Fixtures written for unit assertions can hide the events a
  statement is about. The model needed its own fixtures to find three of four bugs. The Verifier's hunt
  is a required part of the product, not an addition.
- **Hunt fixtures are cheap.** Four fixtures took 69 lines and carry no expected result.
- **The binding carries judgement.** Each of these was my choice, and each changes a verdict:
  - `Instantiated` is the return of `instantiate`, so a constructor that throws instantiates nothing.
  - A blank interceptor name is reported as `MarkedNameless`, from the wording of `core.V91.origin`.
  - `Declares` is what the loader read. If the loader fails to read a declaration, the fact is missing
    and no statement notices. A binding that reads the JAR itself would not have this weakness.
  - A class is named by its name and JAR, so two loads of one JAR give one class.
- **Sorts need a binding too.** `core.A9` quantifies over JARs. An empty JAR produces no event, so the
  JARs had to come from the constructor's argument.

## What it did not show

- **The `NOT EXERCISED` verdict never occurred.** Every evaluable statement had its premise true in
  some run. The code path exists and is untested.
- **The guard against a wrong binding was not tested.** "Bound symbol never true" printed "none" in
  every run. No wrong binding was planted.
- **Only loading is bound.** Routing, shutdown, interception and the Transformations are not. Their
  statements use state changes and transitive closure, which this checker does not evaluate.
- **Negation is read from absence.** `¬Instantiated(s,h)` means no such fact was recorded.
- **One thread.** A world is tied to the thread that used the loader last.
- **The checker is Python and the agent needs JDK 25.** Neither is a product decision.

## How to repeat

```sh
./build.sh
git worktree add --detach /tmp/eb-main main            # any checkout of EventBob
cp hunt/ModelHuntTest.java /tmp/eb-main/io.eventbob.core/src/test/java/io/eventbob/core/
./run.sh /tmp/eb-main hunt-baseline
(cd /tmp/eb-main && git apply "$OLDPWD/planted/planted-1-builtin-name-check-removed.diff")
./run.sh /tmp/eb-main hunt-planted-1
```

Maven runs offline and needs JDK 25; set `MODEL_WRAPPER_JDK` if it is not at the default path.
