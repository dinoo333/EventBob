# io.eventbob.parent Theory

Mechanical checks: `python3 scripts/check_theory.py <repo-root>`.

ASCII fallback for the formula symbols of every theory.md:

| Symbol | ASCII | Symbol | ASCII | Symbol | ASCII |
|---|---|---|---|---|---|
| `∀` | `forall` | `∃` | `exists` | `¬` | `~` |
| `∧` | `&` | `∨` | `\|` | `→` | `->` |
| `↔` | `<->` | `≠` | `!=` | `⊆` | `<:` (argument kinds) |
| `×` | `x` (declarations only) | `⊥` | `false` | `≡` | `<~>` (paired theories) |
| `↦` | `\|->` | `⊨` | `\|=` | `∪` | `\/` |
| `∖` | `\` | `⋀` | `AND` | `ℕ` | `Nat` |
| `∈` | `in` | `R⁺` | `R+` (transitive closure) | `R*` | `R*` (reflexive-transitive closure) |
| `P[m]` | `P[m]` | `–` | `--` (ID range) | `;` | `;` (sequential composition) |
| `≤` | `<=` | `..` | `..` (number range) | `x̄` | `xbar` (the other arguments) |

## Reading conventions

These conventions hold in every theory.md and in the Conclusions. They state the existing usage and change no formula.

- Precedence: comparison atoms (`=`, `≠`, `<`, `≤`, `∈`) bind tighter than every connective. Among the connectives,
  `¬` binds tightest, then `∧`, `∨`, `→` and `↔`. The files add parentheses wherever the order between `∧` and `∨`,
  or between `→` and `↔`, would decide the reading, and they never chain two `→` without parentheses. So
  `A ∧ B → C ∨ D` is `(A ∧ B) → (C ∨ D)`.
- Quantifier scope: `∀x.` and `∃x.` cover the rest of the formula, up to the closing parenthesis that encloses the
  quantifier. So `¬∃q. q < p ∧ A` is `¬(∃q. q < p ∧ A)` (prod.V70). Precedence applies within one parenthesis and
  quantifier level: `A ↔ ∀x. B → C` is `A ↔ (∀x. (B → C))` (prod.M28).
- In an Observation, `M_k ⊨ φ` takes the rest of the statement line as φ.
- `→` has three uses: implication in a formula; the result kind in a `func` declaration (`func f : A × B → C`); and,
  outside quotes in an `.origin`, "realized by": the use case before it is realized by the statements after it
  (prod.A21.origin). Inside quotes, `→` is the cited spec's own text.
- `≡` occurs only in Mappings, as `dw ≡ spring`, for the pairing of the dw and spring theories: prod.M8 and prod.M35
  list the paired symbols, prod.M36 the symbols without a twin. Between statement IDs in such a Mapping, `↔` means
  paired (prod.M8, prod.M35), not if-and-only-if.
- `⊆` occurs only in `pred` declarations: `pred P ⊆ A × B` gives the argument kinds of P. `×` occurs only in
  declarations.
- `|` inside set-builder braces, as in `{x : X | φ}`, reads "such that". It is not `∨`.
- Relativized: a quantifier relativized to R reads `∀x. R(x) → φ` for `∀x. φ`, and `∃x. R(x) ∧ φ` for `∃x. φ`
  (dw.M2, prod.M1).
- Ranges: `–` between two statement IDs is every ID from the first to the last (`core.X7–core.X18`). `..` in a
  formula is every natural number from the first to the last (`{8..17}`). Both ends are included.
- Scenario variables, such as `s0`, `j1` and `m1`, name the states and things of one example run; no quantifier binds
  them. prod.S3 continues prod.S1 and reuses its names.
- `ψ_k` in prod.G18: `ψ_k(x)` is Goal k holding at the one microlith x (prod.G18.gloss). Its microlith variable m is
  x; its other variables stay universally quantified.

| Tag | Use |
|---|---|
| `[FOL]` | A first-order axiom, Goal, Value claim or Conclusion claim carries it: no `R*` or `R⁺`, directly or through a definition. A `def` without a tag is first-order too. |
| `[TC]` | The formula uses `R*` or `R⁺`, directly or through a `def` tagged `[TC]`. |
| `[closed-world]` | The transition-closure axiom of a theory, `Step…(…,s,s') ↔ …`: a transition is one of the listed steps and nothing else. prod.A21 states it per host, guarded by `DwHosted(m)` or `SpringHosted(m)`, with indexed steps. `↔ ⊥` means the theory has no transition of its own. |
| `[ground]` | An Observation about named things, such as a run, a module, a JAR or a state `s0`, rather than a general `∀` statement over states. Its states are constants, such as `s0`, or ∃-bound inside a run fact `M_k ⊨ φ`; it never quantifies ∀ over states (§5). |
| `[∀ code-read]` | An Observation of a general fact read from the code, the configuration or a test. It starts with `∀` (§5). |
| `[evidence-only]` | An import or export read as evidence only: Observations and Mappings use its symbols; no axiom or Goal does (prod.U3, accp.U6, accp.X4). |
| `[test-scope, evidence-only]` | `[evidence-only]` for an import through a test-scope Maven dependency (acc.U1–acc.U6). |

An Observation carries only `[ground]` or `[∀ code-read]`, even when it uses `R*` or a `def` tagged `[TC]`.

## 0. Identity

```text
prod.I1  artifactId = io.eventbob.parent
prod.I1.origin  pom.xml <artifactId>

prod.I2  packaging = pom
prod.I2.origin  pom.xml <packaging>

prod.I3  kind = product theory (root pom)
prod.I3.origin  pom.xml <modules>
```

## 1. Imports

```text
prod.U1  core: io.eventbob.core/docs/theory.md, Export core.X1–core.X37, under the Mappings of §7
prod.U1.origin  pom.xml <module> io.eventbob.core

prod.U2  dw: io.eventbob.dropwizard/docs/theory.md, Export dw.X1–dw.X20 and dw.X23–dw.X28; dw.X21 under [HS1] only; dw.X22 under [HS2] only; under the Mappings of §7
prod.U2.origin  pom.xml <module> io.eventbob.dropwizard

prod.U3  accp: io.eventbob.acceptance.parent/docs/theory.md, Export accp.X1–accp.X4, the pass-through of its members' Exports; accp.X4, which is acc.X1–acc.X2, [evidence-only]; under the Mappings of §7
prod.U3.gloss  The root <modules> lists the aggregator io.eventbob.acceptance.parent, whose theory accp passes through the Exports of io.eventbob.acceptance and of the acceptance fixtures. The product reads acc.X1–acc.X2 as evidence only, as accp does. A <parent> link is not an import.
prod.U3.origin  pom.xml <module> io.eventbob.acceptance.parent

prod.U4  ex: io.eventbob.example/docs/theory.md, Export ex.X1–ex.X7, the pass-through of its members' Exports, under the Mappings of §7
prod.U4.origin  pom.xml <module> io.eventbob.example

prod.U5  spring: io.eventbob.spring/docs/theory.md, Export spring.X1–spring.X17 and spring.X20–spring.X25; spring.X18 under [HS1] only; spring.X19 under [HS2] only; under the Mappings of §7
prod.U5.origin  pom.xml <module> io.eventbob.spring
```

## 2. Signature

### Structure signature

```text
prod.V1  sort Module
prod.V1.gloss  a Maven module of this reactor
prod.V1.origin  docs/architecture.md §1 "The system is composed of Maven modules"

prod.V2  const mParent, mCore, mSpring, mDw, mExample, mAccParent, mAcc, mDwEcho, mSpringEcho, mEcho, mLower, mUpper, mDwUpper, mSpringUpper, mAccBrokenCommon, mAccBrokenDw, mAccBrokenSpring, mAccDecoyUpper, mAccCapabilities : Module
prod.V2.gloss  in order, io.eventbob.parent, io.eventbob.core, io.eventbob.spring, io.eventbob.dropwizard, io.eventbob.example, io.eventbob.acceptance.parent, io.eventbob.acceptance, io.eventbob.example.microlith.dw.echo, io.eventbob.example.microlith.spring.echo, io.eventbob.example.echo, io.eventbob.example.lower, io.eventbob.example.upper, io.eventbob.example.microlith.dw.upper, io.eventbob.example.microlith.spring.upper, io.eventbob.acceptance.broken.common, io.eventbob.acceptance.broken.dw, io.eventbob.acceptance.broken.spring, io.eventbob.acceptance.decoy.upper, io.eventbob.acceptance.capabilities: every module of the reactor
prod.V2.origin  method: one constant per module of the reactor, named by its pom.xml <artifactId>

prod.V3  sort Layer
prod.V3.gloss  an architectural layer
prod.V3.origin  docs/architecture.md §1 "a framework-agnostic domain core, reusable Spring Boot and Dropwizard infrastructure libraries, concrete deployable microlith applications, and capabilities JARs"

prod.V4  const Domain, InfraLib, App, CapJars : Layer
prod.V4.gloss  in order, the Domain Layer, the Infrastructure Library Layer, the Application Layer and the Capabilities JARs
prod.V4.origin  docs/architecture.md §3 "Layer: Domain Layer"; "Layer: Infrastructure Library Layer"; "Layer: Application Layer"; "Layer: Capabilities JARs"

prod.V5  func rank : Layer → ℕ
prod.V5.gloss  the depth of layer a; an inner layer has a lower rank
prod.V5.origin  docs/architecture.md §1 "a strict inward dependency direction"

prod.V6  pred Dep ⊆ Module × Module
prod.V6.gloss  module m has a non-test Maven dependency on module n (compile, provided or runtime scope)
prod.V6.origin  docs/architecture.md §1 "Maven modules with a strict inward dependency direction"

prod.V7  pred Member ⊆ Module × Module
prod.V7.gloss  aggregator m lists module n in its <modules>
prod.V7.origin  method: the aggregation relation along which the product imports theories

prod.V8  pred InLayer ⊆ Module × Layer
prod.V8.gloss  module m belongs to layer a
prod.V8.origin  docs/architecture.md §3 "Layer: Domain Layer — io.eventbob.core"

prod.V9  pred ShipsEntryPoint ⊆ Module
prod.V9.gloss  module m contains a main class or hard-coded handler configuration
prod.V9.origin  docs/architecture.md §5 "must not contain a main class or hard-coded handler configuration"

prod.V10  sort Microlith
prod.V10.gloss  a microlith; the structure signature and the business signature share this sort
prod.V10.origin  docs/domain_spec.md §2 "A deployment unit that bundles capabilities from capabilities JARs, remote capabilities, or both into a single process"; docs/business_use_cases.md "Operate a microlith as a running service"

prod.V11  pred HostedBy ⊆ Microlith × Module
prod.V11.gloss  microlith m runs as the host application built from module a
prod.V11.origin  docs/domain_spec.md §2 "The Dropwizard or Spring application that runs a microlith"

prod.V12  def ∀m. DwHosted(m) ↔ ∃a. HostedBy(m,a) ∧ Dep(a,mDw)
prod.V12.gloss  microlith m is Dropwizard-hosted: its host application depends on io.eventbob.dropwizard
prod.V12.origin  docs/architecture.md §3 "io.eventbob.spring or io.eventbob.dropwizard (per application)"

prod.V13  def P[m], for each symbol P of an imported core, dw or spring Export: P at microlith m, read under prod.M1, prod.M4 and prod.M32; a symbol that both the dw and the spring Export name is read in the theory of m's host (prod.M8); φ[m] is φ with each such P replaced by P[m]
prod.V13.gloss  the indexed import: the product holds one core ∪ dw structure per Dropwizard-hosted microlith and one core ∪ spring structure per Spring-hosted microlith
prod.V13.origin  method: the code is a family of structures, one per microlith configuration

prod.V14  sort Body
prod.V14.gloss  the body of one HTTP response of the events endpoint
prod.V14.origin  docs/architecture.md §2 "the handler result is serialised to wire format and returned in the HTTP response"

prod.V15  func wire : Event → Body
prod.V15.gloss  the wire format of event e, as a response body
prod.V15.origin  docs/architecture.md §2 "the handler result is serialised to wire format"

prod.V16  pred Responds ⊆ Microlith × Request × Body
prod.V16.gloss  microlith m answered HTTP request q with a response whose body is b; every HTTP response of the events endpoint counts, success or error
prod.V16.origin  docs/architecture.md §2 "caller sends HTTP POST to the events endpoint with a wire-format event body"

prod.V17  def ∀m,e,b. ErrorEvent(m,e,b) ↔ ∃s,r. b = wire(r) ∧ (ErrorEnvelope[m](e,r) ∨ CallbackReturns[m](s,e,r))
prod.V17.gloss  b is an error event for e: the wire form of an error envelope built from e, or of the error callback's output for e; for a hosted capability the failure it answers is its intercepted capability's, an interceptor's failure included (core.A50)
prod.V17.origin  docs/architecture.md §2 "if no handler is registered for the target then an error event is returned"; "the error callback is applied and the error event is returned"

prod.V18  def ∀m,e,b. HandlerResult(m,e,b) ↔ ∃s,r. b = wire(r) ∧ Routes[m](s,e,r) ∧ ¬Fails[m](s,e)
prod.V18.gloss  b is the wire form of the handler result for e; for a hosted capability, the result its intercepted capability returns
prod.V18.origin  docs/architecture.md §2 "the handler result is serialised to wire format and returned in the HTTP response"; §5 "the local handler, its result and its failure mean those of the intercepted capability"

prod.V19  def [TC]  ∀m,s,s'. LoadHandlers(m,s,s') ↔ StartMicrolith[m](s,s') ∨ (Hosted(m) ∧ RegisterRemoteCapabilities[m](s,s'))
prod.V19.gloss  capability handlers are discovered and instantiated from the capabilities JARs, or created from the remote capability declarations
prod.V19.origin  docs/domain_spec.md §2 "discover and instantiate all capability handlers from a set of capabilities JARs or remote capability"

prod.V20  def [TC]  ∀m,s,s',e1,e2,r. DispatchEvent(m,s,s',e1,e2,r) ↔ Delegate[m](s,s',e1,e2,r)
prod.V20.gloss  the running handler of e1 sends e2 to another capability and receives r
prod.V20.origin  docs/domain_spec.md §2 "send an outbound event from a running handler to another capability"

prod.V21  pred StepProd ⊆ Microlith × State × State
prod.V21.gloss  one transition of microlith m; fixed by prod.A21 for a Dropwizard-hosted or Spring-hosted m; distinct from core Step, StepDw and StepSpring
prod.V21.origin  method: the transition relation over which §4 is stated
```

### Business signature (Goals)

```text
prod.V22  sort HandlerSource
prod.V22.gloss  a handler source; uninterpreted in Goals; bridged only in the [HS1] and [HS2] blocks of §7
prod.V22.origin  docs/business_use_cases.md "Given two handler sources declare the same capability name"

prod.V23  sort Capability
prod.V23.gloss  a capability, identified by its capability name
prod.V23.origin  docs/business_use_cases.md "all local and remote capabilities are registered"

prod.V24  sort JAR
prod.V24.gloss  a JAR supplied to a microlith, the ubiquitous-language term JAR (supplied JAR); it may contribute capabilities, interceptors, both or neither; distinct from the core sort Jar, to which prod.M10 maps it
prod.V24.origin  docs/business_use_cases.md "a JAR supplied to the microlith"; docs/domain_spec.md §2 "The self-contained packaging in which capabilities, interceptors, or both are delivered to a microlith"

prod.V25  sort Execution
prod.V25.gloss  a handler execution
prod.V25.origin  docs/business_use_cases.md "in-flight handler executions"

prod.V26  const Healthcheck : Capability
prod.V26.gloss  the healthcheck capability
prod.V26.origin  docs/business_use_cases.md "the healthcheck is registered unconditionally"

prod.V27  pred Starts ⊆ Microlith
prod.V27.gloss  microlith m starts
prod.V27.origin  docs/business_use_cases.md "when the microlith starts"

prod.V28  pred SourcesAvailable ⊆ Microlith
prod.V28.gloss  the handler sources of microlith m are available
prod.V28.origin  docs/business_use_cases.md "Given handler sources are available"

prod.V29  pred SourceDeclares ⊆ Microlith × HandlerSource × Capability
prod.V29.gloss  in microlith m, handler source x declares capability c
prod.V29.origin  docs/business_use_cases.md "two handler sources declare the same capability name"

prod.V30  pred Serves ⊆ Microlith × Capability
prod.V30.gloss  capability c is available in microlith m
prod.V30.origin  docs/business_use_cases.md "capabilities become available/unavailable"; "all local and remote capabilities are registered"

prod.V31  pred AcceptsRequests ⊆ Microlith
prod.V31.gloss  microlith m accepts requests
prod.V31.origin  docs/business_use_cases.md "the server begins accepting requests"; "without accepting requests"

prod.V32  pred Aborts ⊆ Microlith
prod.V32.gloss  the startup of microlith m aborts
prod.V32.origin  docs/business_use_cases.md "startup aborts"

prod.V33  pred Exits ⊆ Microlith
prod.V33.gloss  the process of microlith m exits
prod.V33.origin  docs/business_use_cases.md "the process exits without accepting requests"

prod.V34  pred CannotLoadOrCreate ⊆ Microlith × Capability
prod.V34.gloss  c is a hosted capability of microlith m that cannot be loaded or created
prod.V34.origin  docs/business_use_cases.md "a hosted capability cannot be loaded or created"

prod.V35  pred JarSupplied ⊆ Microlith × JAR
prod.V35.gloss  JAR j is supplied to microlith m
prod.V35.origin  docs/business_use_cases.md "the microlith is supplied no JAR that contributes a capability and no remote capability"; "a JAR supplied to the microlith"

prod.V36  pred RemoteSupplied ⊆ Microlith × Capability
prod.V36.gloss  capability c is supplied to microlith m as a remote capability
prod.V36.origin  docs/business_use_cases.md "the microlith is supplied no JAR that contributes a capability and no remote capability"

prod.V37  pred JarContributes ⊆ Microlith × JAR × Capability
prod.V37.gloss  in microlith m, JAR j contributes capability c
prod.V37.origin  docs/business_use_cases.md "a JAR that contributes a capability"; "contributes neither a capability nor an interceptor"

prod.V38  pred DuplicateNames ⊆ Microlith
prod.V38.gloss  microlith m has duplicate capability names
prod.V38.origin  docs/business_use_cases.md "one with duplicate capability names"

prod.V39  pred Running ⊆ Microlith
prod.V39.gloss  microlith m is running
prod.V39.origin  docs/business_use_cases.md "Given a running microlith"

prod.V40  pred StopSignal ⊆ Microlith
prod.V40.gloss  microlith m receives a stop signal
prod.V40.origin  docs/business_use_cases.md "when it receives a stop signal"

prod.V41  pred Stops ⊆ Microlith
prod.V41.gloss  microlith m stops
prod.V41.origin  docs/business_use_cases.md "before the microlith stops"

prod.V42  pred InFlightAtStop ⊆ Microlith × Execution
prod.V42.gloss  handler execution x is in flight when microlith m receives the stop signal
prod.V42.origin  docs/business_use_cases.md "in-flight handler executions"; "in-flight work"

prod.V43  pred GivenGrace ⊆ Microlith × Execution
prod.V43.gloss  in-flight handler execution x is given the shutdown grace period to complete before microlith m stops
prod.V43.origin  docs/business_use_cases.md "are given the shutdown grace period to complete before the microlith stops"
```

### Request signature

```text
prod.V44  sort Request
prod.V44.gloss  an HTTP request to the events endpoint, carrying a wire-format event body
prod.V44.origin  docs/architecture.md §2 "caller sends HTTP POST to the events endpoint with a wire-format event body"

prod.V45  pred Decodes ⊆ Request × Event
prod.V45.gloss  the inbound adapter deserialises the body of request q into domain event e; a body may decode to no event
prod.V45.origin  docs/architecture.md §2 "the inbound adapter deserialises the body into a domain event"

prod.V46  pred BlankSource ⊆ Request
prod.V46.gloss  the body of request q has no non-blank source field: the field is absent, null or blank; no spec names a blank target, so no symbol states it
prod.V46.origin  io.eventbob.dropwizard/docs/architecture.md §4 "a request body that must include a non-blank"
```

### Start state

```text
prod.V47  def ∀m,s. FreshStart(m,s) ↔ ¬(∃c. Discovered[m](s,c)) ∧ ¬(∃h. Instantiated[m](s,h)) ∧ ¬(∃n,h. Bound[m](s,n,h)) ∧ ¬(∃l,j. CreatedFor[m](s,l,j)) ∧ ¬(∃l. Closed[m](s,l)) ∧ ¬(∃n,h. Registered[m](s,n,h)) ∧ ¬(∃e. InFlight[m](s,e)) ∧ ¬GraceElapsed[m](s) ∧ ¬RouterClosed[m](s) ∧ ¬LoaderClosed[m](s) ∧ ¬Aborted[m](s) ∧ ¬(∃n,h. Merged[m](s,n,h)) ∧ ¬RouterBuilt[m](s) ∧ ¬AssemblyAborted[m](s) ∧ (DwHosted(m) → ¬ServerStarted[m](s)) ∧ ¬(∃e,r. HttpReplied[m](s,e,r))
prod.V47.gloss  in s, microlith m holds no fact of any exported core, dw or spring fluent: nothing is discovered, instantiated, bound, created, closed, registered, in flight, aborted, merged, built, started or replied; ShutdownInterrupted is not exported (core.X3) and stays free
prod.V47.origin  method: a startup begins in a fresh run of the host process; docs/architecture.md §4 "The process starts"
```

### Capability version

```text
prod.V48  sort Version
prod.V48.gloss  a capability version
prod.V48.origin  docs/domain_spec.md §2 "identified by a string name and version"

prod.V49  pred DeclaresVersion ⊆ Microlith × Class × Name × Version
prod.V49.gloss  in microlith m, class c carries a capability declaration naming n at version v
prod.V49.origin  docs/domain_spec.md §5 "no two handlers may declare the same capability name and version"
```

### Spring hosting

```text
prod.V50  def ∀m. SpringHosted(m) ↔ ∃a. HostedBy(m,a) ∧ Dep(a,mSpring)
prod.V50.gloss  microlith m is Spring-hosted: its host application depends on io.eventbob.spring; for a host application module, prod.A15 makes it disjoint from DwHosted
prod.V50.origin  docs/architecture.md §3 "io.eventbob.spring or io.eventbob.dropwizard (per application)"

prod.V51  def ∀m. Hosted(m) ↔ DwHosted(m) ∨ SpringHosted(m)
prod.V51.gloss  microlith m is Dropwizard-hosted or Spring-hosted; a theory-only abbreviation for bridge guards, not the ubiquitous-language term "Host application"
prod.V51.origin  method: abbreviation for the guard of a bridge whose symbols both hosts image (prod.M8)

prod.V52  def ∀m,s. SpringFreshStart(m,s) ↔ ¬(∃c. Discovered[m](s,c)) ∧ ¬(∃h. Instantiated[m](s,h)) ∧ ¬(∃n,h. Bound[m](s,n,h)) ∧ ¬(∃l,j. CreatedFor[m](s,l,j)) ∧ ¬(∃l. Closed[m](s,l)) ∧ ¬(∃n,h. Registered[m](s,n,h)) ∧ ¬(∃e. InFlight[m](s,e)) ∧ ¬GraceElapsed[m](s) ∧ ¬RouterClosed[m](s) ∧ ¬LoaderClosed[m](s) ∧ ¬Aborted[m](s) ∧ ¬(∃n,h. Merged[m](s,n,h)) ∧ ¬RouterBuilt[m](s) ∧ ¬AssemblyAborted[m](s) ∧ ¬(∃e,r. HttpReplied[m](s,e,r))
prod.V52.gloss  in s, microlith m holds no fact of any exported core or spring fluent; prod.V47 without its ServerStarted clause, a dw-only fluent (prod.M36); at a Dropwizard-hosted m the two coincide, since ¬RouterBuilt excludes ServerStarted (dw.A14); ShutdownInterrupted is not exported (core.X3) and stays free
prod.V52.origin  method: a startup begins in a fresh run of the host process; docs/architecture.md §4 "The process starts"
```

### Business signature (Goals: interceptors)

Each symbol below is uninterpreted in Goals. prod.M47–prod.M51 and prod.M52–prod.M64 bridge them at a hosted microlith; prod.M65 lists the symbols no bridge names.

```text
prod.V53  sort Interceptor
prod.V53.gloss  an interceptor contributed by a JAR
prod.V53.origin  docs/business_use_cases.md "a JAR that contributes interceptors"

prod.V54  sort InterceptorName
prod.V54.gloss  an interceptor name
prod.V54.origin  docs/business_use_cases.md "under its interceptor name"

prod.V55  func iname : Interceptor → InterceptorName
prod.V55.gloss  the interceptor name of interceptor i; two interceptors may share one
prod.V55.origin  docs/business_use_cases.md "two contributed interceptors have the same interceptor name"

prod.V56  pred JarContributesInterceptor ⊆ Microlith × JAR × Interceptor
prod.V56.gloss  in microlith m, JAR j contributes interceptor i
prod.V56.origin  docs/business_use_cases.md "contributes neither a capability nor an interceptor"; "a supplied JAR contributes an interceptor"

prod.V57  def ∀m,i. HasInterceptor(m,i) ↔ ∃j. JarSupplied(m,j) ∧ JarContributesInterceptor(m,j,i)
prod.V57.gloss  interceptor i is contributed by a JAR supplied to microlith m
prod.V57.origin  docs/business_use_cases.md "an interceptor name that no supplied JAR contributes"; "two contributed interceptors have the same interceptor name"

prod.V58  pred AbortsForNoCapability ⊆ Microlith × JAR
prod.V58.gloss  the startup of microlith m aborts because JAR j contributes no capability; it names one reason, not whether startup aborts
prod.V58.origin  docs/business_use_cases.md "startup does not abort because that JAR contributes no capability"

prod.V59  pred AvailableUnder ⊆ Microlith × Interceptor × InterceptorName
prod.V59.gloss  interceptor i is available to the aspects configuration of microlith m under name n
prod.V59.origin  docs/business_use_cases.md "is available to the aspects configuration under its interceptor name"

prod.V60  sort Dependency
prod.V60.gloss  one copy of a library at one version, carried by a JAR or present in the host application
prod.V60.origin  docs/business_use_cases.md "carries its own dependencies"

prod.V61  pred Carries ⊆ JAR × Dependency
prod.V61.gloss  JAR j carries dependency d
prod.V61.origin  docs/business_use_cases.md "carries its own dependencies"

prod.V62  pred OtherVersion ⊆ Dependency × Dependency
prod.V62.gloss  d' is another version of the library of d
prod.V62.origin  docs/business_use_cases.md "other versions of them"

prod.V63  pred ResolvesTo ⊆ Microlith × Interceptor × Dependency
prod.V63.gloss  in microlith m, interceptor i uses dependency d for the library of d
prod.V63.origin  docs/business_use_cases.md "its interceptors use the dependencies it carries"

prod.V64  pred VisibleToCapability ⊆ Microlith × Dependency × Capability
prod.V64.gloss  in microlith m, dependency d is visible to capability c
prod.V64.origin  docs/business_use_cases.md "its dependencies are not visible to the capabilities and interceptors of other JARs"

prod.V65  pred VisibleToInterceptor ⊆ Microlith × Dependency × Interceptor
prod.V65.gloss  in microlith m, dependency d is visible to interceptor i
prod.V65.origin  docs/business_use_cases.md "its dependencies are not visible to the capabilities and interceptors of other JARs"; "theirs are not visible to its interceptors"

prod.V66  pred AspectAt ⊆ Microlith × ℕ
prod.V66.gloss  the aspects configuration of microlith m declares an aspect at position p; an aspect is identified by its position, so the declared order is < on ℕ, read as the standard naturals
prod.V66.origin  docs/business_use_cases.md "the first aspect, in declared order"

prod.V67  pred Matches ⊆ Microlith × ℕ × Capability
prod.V67.gloss  in microlith m, the capability-name pattern of the aspect at position p matches the whole name of capability c; the capability version plays no part
prod.V67.origin  docs/business_use_cases.md "whose capability-name pattern matches the capability's whole name"

prod.V68  pred Lists ⊆ Microlith × ℕ × InterceptorName
prod.V68.gloss  in microlith m, the aspect at position p lists interceptor name n
prod.V68.origin  docs/business_use_cases.md "an aspect lists an interceptor name"

prod.V69  pred ListedBefore ⊆ Microlith × ℕ × InterceptorName × InterceptorName
prod.V69.gloss  in microlith m, the aspect at position p lists n1 before n2
prod.V69.origin  docs/business_use_cases.md "act on the invocation in listed order"

prod.V70  def ∀m,p,c. FirstMatching(m,p,c) ↔ AspectAt(m,p) ∧ Matches(m,p,c) ∧ ¬∃q. q < p ∧ AspectAt(m,q) ∧ Matches(m,q,c)
prod.V70.gloss  the aspect at position p is the first aspect of microlith m, in declared order, whose capability-name pattern matches the whole name of c; at most one p satisfies it, and one does when some aspect matches c
prod.V70.origin  docs/business_use_cases.md "the first aspect, in declared order, whose capability-name pattern matches the capability's whole name"

prod.V71  def ∀m,p,i. AspectInterceptor(m,p,i) ↔ HasInterceptor(m,i) ∧ Lists(m,p,iname(i))
prod.V71.gloss  interceptor i of microlith m is one of those listed by the aspect at position p
prod.V71.origin  docs/business_use_cases.md "exactly those listed by the first aspect"

prod.V72  pred Hosts ⊆ Microlith × Capability
prod.V72.gloss  microlith m hosts capability c; the built-in healthcheck is a hosted capability
prod.V72.origin  docs/business_use_cases.md "Given a capability the microlith hosts"

prod.V73  sort Invocation
prod.V73.gloss  one invocation of a hosted capability; a forwarding to a remote capability is not an invocation (prod.V89)
prod.V73.origin  docs/business_use_cases.md "the interceptors that apply to that invocation"

prod.V74  pred Invokes ⊆ Microlith × Invocation × Capability
prod.V74.gloss  k is an invocation of capability c hosted by microlith m
prod.V74.origin  docs/business_use_cases.md "when it is invoked"

prod.V75  pred OverHttp ⊆ Invocation
prod.V75.gloss  the event of invocation k is received over HTTP
prod.V75.origin  docs/business_use_cases.md "invoked by an event received over HTTP"

prod.V76  pred ByHostedCapability ⊆ Microlith × Invocation
prod.V76.gloss  the event of invocation k is dispatched by another capability that microlith m hosts
prod.V76.origin  docs/business_use_cases.md "dispatched to it by another hosted capability"

prod.V77  pred Forwards ⊆ Microlith × Forwarding × Capability
prod.V77.gloss  in forwarding f, microlith m forwards an event to remote capability c
prod.V77.origin  docs/business_use_cases.md "when the microlith forwards an event to it"

prod.V78  pred Applies ⊆ Microlith × Interceptor × Invocation
prod.V78.gloss  in microlith m, interceptor i applies to invocation k: the aspects configuration selects it for k; whether i acts on k is prod.V90
prod.V78.origin  docs/business_use_cases.md "the interceptors that apply to that invocation"; "no interceptor applies to that invocation"

prod.V79  pred EventBefore ⊆ Microlith × Invocation × Interceptor × Interceptor
prod.V79.gloss  in invocation k of microlith m, i1 acts on the event before i2
prod.V79.origin  docs/business_use_cases.md "the first listed acts first on the event"

prod.V80  pred ResultBefore ⊆ Microlith × Invocation × Interceptor × Interceptor
prod.V80.gloss  in invocation k of microlith m, i1 acts on the result before i2
prod.V80.origin  docs/business_use_cases.md "last on the result"

prod.V81  pred ConfigEditedOnly ⊆ Microlith
prod.V81.gloss  since the previous start of microlith m, its aspects configuration was edited and nothing else changed: no Java code, no JAR, no host application
prod.V81.origin  docs/business_use_cases.md "whose aspects configuration was edited and nothing else was changed"

prod.V82  pred AbortNames ⊆ Microlith × InterceptorName
prod.V82.gloss  the startup of microlith m aborts with a message naming interceptor name n
prod.V82.origin  docs/business_use_cases.md "startup aborts with a message naming that interceptor name"

prod.V83  pred InterceptorCannotLoadOrCreate ⊆ Microlith × Interceptor
prod.V83.gloss  interceptor i of microlith m cannot be loaded or created
prod.V83.origin  docs/business_use_cases.md "an interceptor that cannot be loaded or created"

prod.V84  pred WarnsNaming ⊆ Microlith × InterceptorName
prod.V84.gloss  microlith m reports a warning naming interceptor name n
prod.V84.origin  docs/business_use_cases.md "a warning naming its interceptor name is reported"

prod.V85  pred AbortsForUnlisted ⊆ Microlith × Interceptor
prod.V85.gloss  the startup of microlith m aborts because no aspect lists interceptor i; it names one reason, not whether startup aborts
prod.V85.origin  docs/business_use_cases.md "startup does not abort because no aspect lists it"

prod.V86  pred DropwizardBased ⊆ Microlith
prod.V86.gloss  microlith m is Dropwizard-based
prod.V86.origin  docs/business_use_cases.md "a Dropwizard-based"

prod.V87  pred SpringBased ⊆ Microlith
prod.V87.gloss  microlith m is Spring-based
prod.V87.origin  docs/business_use_cases.md "a Spring-based microlith"

prod.V88  pred SameJarsAndConfig ⊆ Microlith × Microlith
prod.V88.gloss  microliths m and m' host the same unmodified JARs with the same aspects configuration
prod.V88.origin  docs/business_use_cases.md "the same unmodified JARs and the same aspects configuration"

prod.V89  sort Forwarding
prod.V89.gloss  one forwarding of an event by a microlith to a remote capability
prod.V89.origin  docs/business_use_cases.md "when the microlith forwards an event to it"

prod.V90  pred ActsOn ⊆ Microlith × Interceptor × Invocation
prod.V90.gloss  in microlith m, interceptor i acts on the event or on the result of invocation k
prod.V90.origin  docs/business_use_cases.md "those interceptors act on the invocation in listed order"

prod.V91  pred ActsOnForwarded ⊆ Microlith × Interceptor × Forwarding
prod.V91.gloss  in microlith m, interceptor i acts on the event of forwarding f or on its result
prod.V91.origin  docs/business_use_cases.md "acts on the forwarded event or on its result"

prod.V92  pred Ends ⊆ Microlith × Interceptor × Invocation
prod.V92.gloss  in microlith m, interceptor i ends invocation k without passing the event on
prod.V92.origin  docs/business_use_cases.md "If one of them ends the invocation without passing the event on"

prod.V93  pred CapabilityActs ⊆ Microlith × Invocation
prod.V93.gloss  in microlith m, the invoked capability acts on invocation k
prod.V93.origin  docs/business_use_cases.md "nor the capability acts on that invocation"; "when the capability acts on it"

prod.V94  pred IsFailure ⊆ Result
prod.V94.gloss  result r is a failure; a result that is not a failure is a success; no Goal uses it yet
prod.V94.origin  docs/business_use_cases.md "a success or a failure"

prod.V95  func reaching : Microlith × Invocation × Interceptor → Result
prod.V95.gloss  the result, a success or a failure, as it reaches interceptor i in invocation k of microlith m; as a function it is one result per interceptor and invocation
prod.V95.origin  docs/business_use_cases.md "each acts on the result as it reaches it"

prod.V96  pred InterceptorFails ⊆ Microlith × Interceptor × Invocation
prod.V96.gloss  in microlith m, interceptor i fails while acting on invocation k
prod.V96.origin  docs/business_use_cases.md "when one of them fails"

prod.V97  pred TreatedAsCapabilityFailure ⊆ Microlith × Invocation
prod.V97.gloss  in microlith m, the failure of an interceptor acting on invocation k is treated as a capability failure would be
prod.V97.origin  docs/business_use_cases.md "that failure is treated as a capability failure would be"

prod.V98  pred ConfigSupplied ⊆ Microlith
prod.V98.gloss  an aspects configuration is supplied to microlith m
prod.V98.origin  docs/business_use_cases.md "a microlith supplied no aspects configuration"

prod.V99  pred AbortsForNoConfig ⊆ Microlith
prod.V99.gloss  the startup of microlith m aborts because no aspects configuration is supplied; it names one reason, not whether startup aborts
prod.V99.origin  docs/business_use_cases.md "startup does not abort because no aspects configuration is supplied"

prod.V100  pred ConfigUnreadable ⊆ Microlith
prod.V100.gloss  the aspects configuration supplied to microlith m cannot be read
prod.V100.origin  docs/business_use_cases.md "an aspects configuration that cannot be read"

prod.V101  pred ConfigMalformed ⊆ Microlith
prod.V101.gloss  the aspects configuration supplied to microlith m is malformed
prod.V101.origin  docs/business_use_cases.md "is malformed"

prod.V102  pred HasInvalidPattern ⊆ Microlith
prod.V102.gloss  the aspects configuration supplied to microlith m has an invalid capability-name pattern
prod.V102.origin  docs/business_use_cases.md "has an invalid capability-name pattern"

prod.V103  pred AbortStatesReason ⊆ Microlith
prod.V103.gloss  the startup of microlith m aborts with a message stating the reason
prod.V103.origin  docs/business_use_cases.md "startup aborts with a message stating the reason"

prod.V104  pred ListsTwice ⊆ Microlith × ℕ × InterceptorName
prod.V104.gloss  in microlith m, the aspect at position p lists interceptor name n twice
prod.V104.origin  docs/business_use_cases.md "an aspect lists the same interceptor name twice"

prod.V105  pred FailsOnEvent ⊆ Microlith × Interceptor × Invocation
prod.V105.gloss  in microlith m, interceptor i fails while acting on the event of invocation k, before the event reaches the interceptors listed after it or the capability
prod.V105.origin  docs/business_use_cases.md "fails while acting on the event"

prod.V106  func returns : Microlith × Invocation × Interceptor → Result
prod.V106.gloss  the result interceptor i passes outward in invocation k of microlith m: the result of an i that ends k, the failure of an i that fails, the replacement of an i that replaces, else the result that reached it (prod.V107)
prod.V106.origin  docs/business_use_cases.md "the result it returns"; "as it reaches each of them"

prod.V107  def ∀m,i,k. Replaces(m,i,k) ↔ ActsOn(m,i,k) ∧ ¬Ends(m,i,k) ∧ ¬InterceptorFails(m,i,k) ∧ returns(m,k,i) ≠ reaching(m,k,i)
prod.V107.gloss  acting interceptor i replaces the result it acts on in invocation k, a failure or a success: without ending k or failing, it passes outward a result other than the one that reached it; an interceptor that neither ends, fails nor replaces passes on the result that reached it
prod.V107.origin  docs/business_use_cases.md "when one of them replaces the result it acts on, a failure or a success"

prod.V108  pred CallerGetsInterceptedResult ⊆ Microlith × Invocation
prod.V108.gloss  the caller of invocation k in microlith m receives the result as the intercepted capability returns it: the hosted capability together with the interceptors that apply to k
prod.V108.origin  docs/business_use_cases.md "the caller receives the result as the intercepted capability returns it"

prod.V109  sort Result
prod.V109.gloss  a result of an invocation as it moves along the interceptors: a success or a failure
prod.V109.origin  docs/business_use_cases.md "each acts on the result as it reaches it"

prod.V110  func capabilityResult : Microlith × Invocation → Result
prod.V110.gloss  the capability's result in invocation k of microlith m, a success or a failure, when the capability acts on k
prod.V110.origin  docs/business_use_cases.md "the capability's result, a success or a failure, is the result those interceptors act on, as it reaches each of them"

prod.V111  func failureOf : Microlith × Invocation × Interceptor → Result
prod.V111.gloss  the failure of interceptor i in invocation k of microlith m
prod.V111.origin  docs/business_use_cases.md "when one of them fails"; "that failure is treated as a capability failure would be"

prod.V112  def ∀m,p,k,i',i. NextOuter(m,p,k,i',i) ↔ AspectInterceptor(m,p,i') ∧ AspectInterceptor(m,p,i) ∧ ActsOn(m,i',k) ∧ ActsOn(m,i,k) ∧ ListedBefore(m,p,iname(i'),iname(i)) ∧ ¬∃i2. AspectInterceptor(m,p,i2) ∧ ActsOn(m,i2,k) ∧ ListedBefore(m,p,iname(i'),iname(i2)) ∧ ListedBefore(m,p,iname(i2),iname(i))
prod.V112.gloss  among the interceptors of aspect p acting on invocation k, i' is the nearest listed before i: the result i passes outward reaches i' next
prod.V112.origin  docs/business_use_cases.md "as it reaches each of them"

prod.V113  def ∀m,p,k,i. Innermost(m,p,k,i) ↔ AspectInterceptor(m,p,i) ∧ ActsOn(m,i,k) ∧ ¬∃i2. AspectInterceptor(m,p,i2) ∧ ActsOn(m,i2,k) ∧ ListedBefore(m,p,iname(i),iname(i2))
prod.V113.gloss  i is the last listed interceptor of aspect p acting on invocation k, the first to act on the result
prod.V113.origin  docs/business_use_cases.md "the first listed acts first on the event and last on the result"
```

## 3. Axioms

```text
prod.A1  [FOL]  ∀n. ¬Dep(mCore,n)
prod.A1.gloss  io.eventbob.core depends on no module.
prod.A1.origin  docs/domain_spec.md §5 "the event routing core depends only on the JDK"

prod.A2  [FOL]  ¬Dep(mCore,mSpring)
prod.A2.gloss  io.eventbob.core does not depend on io.eventbob.spring.
prod.A2.origin  docs/architecture.md §5 "io.eventbob.core must not depend on io.eventbob.spring"

prod.A3  [FOL]  ¬Dep(mCore,mDw)
prod.A3.gloss  io.eventbob.core does not depend on io.eventbob.dropwizard.
prod.A3.origin  docs/architecture.md §5 "io.eventbob.core must not depend on io.eventbob.spring, io.eventbob.dropwizard"

prod.A4  [FOL]  ∀n. InLayer(n,App) → ¬Dep(mCore,n)
prod.A4.gloss  io.eventbob.core depends on no microlith application module.
prod.A4.origin  docs/architecture.md §5 "io.eventbob.dropwizard, or any microlith application module"

prod.A5  [FOL]  ∀n. InLayer(n,App) → ¬Dep(mSpring,n)
prod.A5.gloss  io.eventbob.spring depends on no microlith application module.
prod.A5.origin  docs/architecture.md §5 "io.eventbob.spring and io.eventbob.dropwizard must not depend on any microlith application module"

prod.A6  [FOL]  ∀n. InLayer(n,App) → ¬Dep(mDw,n)
prod.A6.gloss  io.eventbob.dropwizard depends on no microlith application module.
prod.A6.origin  docs/architecture.md §5 "io.eventbob.spring and io.eventbob.dropwizard must not depend on any microlith application module"

prod.A7  [FOL]  ∀m,n,a,b. Dep(m,n) ∧ InLayer(m,a) ∧ InLayer(n,b) → rank(b) < rank(a)
prod.A7.gloss  Every dependency between layered modules points to an inner layer.
prod.A7.origin  docs/architecture.md §5 "Dependency arrows point inward toward core only"

prod.A8  [FOL]  rank(Domain) < rank(InfraLib)
prod.A8.gloss  The Domain Layer is inner to the Infrastructure Library Layer.
prod.A8.origin  docs/architecture.md §3 "The innermost layer"; "The middle layer"

prod.A9  [FOL]  rank(InfraLib) < rank(App)
prod.A9.gloss  The Infrastructure Library Layer is inner to the Application Layer.
prod.A9.origin  docs/architecture.md §3 "The middle layer"; "The outermost layer"

prod.A10  [FOL]  rank(Domain) < rank(CapJars)
prod.A10.gloss  The Domain Layer is inner to the Capabilities JARs.
prod.A10.origin  docs/domain_spec.md §5 "infrastructure modules and capabilities JARs depend on core"

prod.A11  [FOL]  ∀m. InLayer(m,InfraLib) → Dep(m,mCore)
prod.A11.gloss  Every infrastructure library module depends on io.eventbob.core.
prod.A11.origin  docs/domain_spec.md §5 "infrastructure modules and capabilities JARs depend on core"

prod.A12  [FOL]  ∀m. InLayer(m,CapJars) → Dep(m,mCore)
prod.A12.gloss  Every module of the Capabilities JARs layer depends on io.eventbob.core, whatever its JAR contributes.
prod.A12.origin  docs/domain_spec.md §5 "infrastructure modules and capabilities JARs depend on core"; "This holds for every JAR, whether it contributes capabilities, interceptors, or both"

prod.A13  [TC]  ∀n. InLayer(n,InfraLib) → ¬Dep⁺(mCore,n)
prod.A13.gloss  io.eventbob.core reaches no infrastructure library module through any dependency path.
prod.A13.origin  docs/domain_spec.md §5 "core never imports from infrastructure modules"

prod.A14  [FOL]  ∀m. InLayer(m,App) → Dep(m,mSpring) ∨ Dep(m,mDw)
prod.A14.gloss  Every application module depends on an infrastructure library.
prod.A14.origin  docs/architecture.md §5 "an application module imports and configures exactly one of"

prod.A15  [FOL]  ∀m. InLayer(m,App) → ¬(Dep(m,mSpring) ∧ Dep(m,mDw))
prod.A15.gloss  No application module depends on both infrastructure libraries.
prod.A15.origin  docs/architecture.md §5 "never both"

prod.A16  [FOL]  ∀m,n. InLayer(m,App) ∧ InLayer(n,CapJars) → ¬Dep(m,n)
prod.A16.gloss  No application module depends on a module of the Capabilities JARs layer.
prod.A16.origin  docs/architecture.md §5 "They never compile against a JAR"

prod.A17  [FOL]  ∀m,n. InLayer(m,CapJars) ∧ Dep(m,n) → n = mCore
prod.A17.gloss  A capabilities JAR module depends on no module except io.eventbob.core.
prod.A17.origin  docs/architecture.md §5 "a hosted capabilities JAR depends on nothing outside itself except EventBob's contracts and the JDK"

prod.A18  [FOL]  ∀m. InLayer(m,InfraLib) → ¬ShipsEntryPoint(m)
prod.A18.gloss  No infrastructure library module ships an entry point.
prod.A18.origin  docs/architecture.md §5 "must not contain a main class or hard-coded handler configuration"

prod.A19  [FOL]  (∀m,s,e,r. DwHosted(m) ∧ HttpReplied[m](s,e,r) → ∃q. Decodes(q,e) ∧ Responds(m,q,wire(r))) ∧ (∀m,s,e,r. SpringHosted(m) ∧ HttpReplied[m](s,e,r) → ∃q. Decodes(q,e) ∧ Responds(m,q,wire(r)))
prod.A19.gloss  A reply of a Dropwizard-hosted or Spring-hosted microlith's inbound endpoint to event e answers a request whose body decodes to e; the response body is the wire form of the routing result.
prod.A19.origin  docs/architecture.md §2 "the inbound adapter deserialises the body into a domain event"; "the handler result is serialised to wire format and returned in the HTTP response"

prod.A20  [FOL]  ∀q,e1,e2. Decodes(q,e1) ∧ Decodes(q,e2) → e1 = e2
prod.A20.gloss  A request body decodes to at most one event; no axiom states that it decodes to one, nor what a request that decodes to no event receives.
prod.A20.origin  docs/architecture.md §2 "the inbound adapter deserialises the body into a domain event"
```

## 4. Transformations

```text
prod.T0  none: the product defines no Step of its own; RouteEvent (core.T4, core.T5), ShutdownMicrolith (core.T6), the dw Steps (dw.X6) and the spring Steps (spring.X6) enter as indexed images under prod.M1, prod.M4 and prod.M32

prod.A21  [FOL][closed-world]  (∀m,s,s'. DwHosted(m) → (StepProd(m,s,s') ↔ StepDw[m](s,s'))) ∧ (∀m,s,s'. SpringHosted(m) → (StepProd(m,s,s') ↔ StepSpring[m](s,s')))
prod.A21.gloss  A transition of a Dropwizard-hosted microlith is a transition of its dw structure, and of a Spring-hosted microlith a transition of its spring structure, and nothing else; no transition of a microlith hosted otherwise is fixed.
prod.A21.origin  docs/architecture.md §4 "Use Case: Bootstrap Microlith" → LoadHandlers (prod.V19) and core.T7 within dw.T2–dw.T6 and dw.T9; "Use Case: Process Inbound Event" → core.T4, core.T5, core.T3, dw.T7; "Use Case: Forward Event to Remote Capability" → core.T4, core.T5 for a target registered to an adapterOf image; "Use Case: Dispatch Between Local Capabilities" → DispatchEvent (prod.V20); "Use Case: Shut Down Microlith" → ShutdownMicrolith (core.T6) within dw.T8; at a Spring-hosted m the same use cases → spring.T2–spring.T5 and spring.T8, spring.T6 and spring.T7 in place of dw.T2–dw.T6 and dw.T9, dw.T7 and dw.T8
```

## 5. Observations

[ground] fixes its states as constants, such as s0, or binds them by ∃ inside a run fact M_k ⊨ φ; it never binds a state by ∀, and it uses ∃ only inside a run fact. [∀ code-read] starts with ∀.

```text
prod.O1  [ground]  Member(mParent,mCore)
prod.O1.subject  io.eventbob.parent#modules
prod.O1.file  pom.xml
prod.O1.token  <module>io.eventbob.core</module>
prod.O1.check  config
prod.O1.gloss  The root <modules> lists io.eventbob.core.

prod.O2  [ground]  Member(mParent,mSpring)
prod.O2.subject  io.eventbob.parent#modules
prod.O2.file  pom.xml
prod.O2.token  <module>io.eventbob.spring</module>
prod.O2.check  config
prod.O2.gloss  The root <modules> lists io.eventbob.spring.

prod.O3  [ground]  Member(mParent,mDw)
prod.O3.subject  io.eventbob.parent#modules
prod.O3.file  pom.xml
prod.O3.token  <module>io.eventbob.dropwizard</module>
prod.O3.check  config
prod.O3.gloss  The root <modules> lists io.eventbob.dropwizard.

prod.O4  [ground]  Member(mParent,mExample)
prod.O4.subject  io.eventbob.parent#modules
prod.O4.file  pom.xml
prod.O4.token  <module>io.eventbob.example</module>
prod.O4.check  config
prod.O4.gloss  The root <modules> lists io.eventbob.example.

prod.O5  [ground]  Member(mParent,mAccParent)
prod.O5.subject  io.eventbob.parent#modules
prod.O5.file  pom.xml
prod.O5.token  <module>io.eventbob.acceptance.parent</module>
prod.O5.check  config
prod.O5.gloss  The root <modules> lists io.eventbob.acceptance.parent.

prod.O6  [ground]  Member(mAccParent,mAcc)
prod.O6.subject  io.eventbob.acceptance.parent#modules
prod.O6.file  io.eventbob.acceptance.parent/pom.xml
prod.O6.token  <module>io.eventbob.acceptance</module>
prod.O6.check  config
prod.O6.gloss  The <modules> of io.eventbob.acceptance.parent lists io.eventbob.acceptance.

prod.O7  [ground]  Dep(mDw,mCore)
prod.O7.subject  io.eventbob.dropwizard#dependencies
prod.O7.file  io.eventbob.dropwizard/pom.xml
prod.O7.token  <artifactId>io.eventbob.core</artifactId>
prod.O7.check  config
prod.O7.gloss  The dependency on io.eventbob.core has compile scope; the second, test-scope test-jar dependency on it is no Dep edge.

prod.O8  [ground]  Dep(mSpring,mCore)
prod.O8.subject  io.eventbob.spring#dependencies
prod.O8.file  io.eventbob.spring/pom.xml
prod.O8.token  <artifactId>io.eventbob.core</artifactId>
prod.O8.check  config
prod.O8.gloss  The dependency on io.eventbob.core has compile scope; the second, test-scope test-jar dependency on it is no Dep edge.

prod.O9  [∀ code-read]  ∀n. ¬Dep(mCore,n)
prod.O9.subject  io.eventbob.core#dependencies
prod.O9.file  io.eventbob.core/pom.xml
prod.O9.token  <artifactId>archunit-junit5</artifactId>
prod.O9.check  absence <artifactId>io\.eventbob\.(?!parent<|core<)
prod.O9.gloss  The only dependency is archunit-junit5 in test scope; the pom names no io.eventbob artifact other than its parent and itself.

prod.O10  [ground]  Dep(mDwEcho,mDw)
prod.O10.subject  io.eventbob.example.microlith.dw.echo#dependencies
prod.O10.file  io.eventbob.example/io.eventbob.example.microlith.dw.echo/pom.xml
prod.O10.token  <artifactId>io.eventbob.dropwizard</artifactId>
prod.O10.check  config
prod.O10.gloss  The dependency on io.eventbob.dropwizard has compile scope.

prod.O11  [ground]  Dep(mSpringEcho,mSpring)
prod.O11.subject  io.eventbob.example.microlith.spring.echo#dependencies
prod.O11.file  io.eventbob.example/io.eventbob.example.microlith.spring.echo/pom.xml
prod.O11.token  <artifactId>io.eventbob.spring</artifactId>
prod.O11.check  config
prod.O11.gloss  The dependency on io.eventbob.spring has compile scope.

prod.O12  [ground]  ¬Dep(mDwEcho,mSpring)
prod.O12.subject  io.eventbob.example.microlith.dw.echo#dependencies
prod.O12.file  io.eventbob.example/io.eventbob.example.microlith.dw.echo/pom.xml
prod.O12.token  <artifactId>io.eventbob.dropwizard</artifactId>
prod.O12.check  absence <artifactId>io\.eventbob\.spring<
prod.O12.gloss  The Dropwizard echo application names no io.eventbob.spring artifact.

prod.O13  [ground]  ¬Dep(mDwEcho,mEcho)
prod.O13.subject  io.eventbob.example.microlith.dw.echo#dependencies
prod.O13.file  io.eventbob.example/io.eventbob.example.microlith.dw.echo/pom.xml
prod.O13.token  <artifactId>io.eventbob.dropwizard</artifactId>
prod.O13.check  absence <artifactId>io\.eventbob\.example\.echo<
prod.O13.gloss  The Dropwizard echo application names no dependency on the echo capabilities JAR module.

prod.O14  [ground]  Dep(mEcho,mCore)
prod.O14.subject  io.eventbob.example.echo#dependencies
prod.O14.file  io.eventbob.example/io.eventbob.example.echo/pom.xml
prod.O14.token  <scope>provided</scope>
prod.O14.check  config
prod.O14.gloss  The only dependency is io.eventbob.core in provided scope.

prod.O15  [ground]  InLayer(mCore,Domain)
prod.O15.subject  io.eventbob.core#description
prod.O15.file  io.eventbob.core/pom.xml
prod.O15.token  <description>Core module</description>
prod.O15.check  config
prod.O15.gloss  The pom identifies the core module, which docs/architecture.md §3 places in the Domain Layer.

prod.O16  [ground]  InLayer(mSpring,InfraLib)
prod.O16.subject  io.eventbob.spring#description
prod.O16.file  io.eventbob.spring/pom.xml
prod.O16.token  <description>Spring Boot implementation of EventBob infrastructure
prod.O16.check  config
prod.O16.gloss  The pom describes the Spring infrastructure library, which docs/architecture.md §3 places in the Infrastructure Library Layer.

prod.O17  [ground]  InLayer(mDw,InfraLib)
prod.O17.subject  io.eventbob.dropwizard#description
prod.O17.file  io.eventbob.dropwizard/pom.xml
prod.O17.token  <description>Dropwizard implementation of EventBob infrastructure
prod.O17.check  config
prod.O17.gloss  The pom describes the Dropwizard infrastructure library, which docs/architecture.md §3 places in the Infrastructure Library Layer.

prod.O18  [ground]  InLayer(mDwEcho,App)
prod.O18.subject  io.eventbob.example.microlith.dw.echo#description
prod.O18.file  io.eventbob.example/io.eventbob.example.microlith.dw.echo/pom.xml
prod.O18.token  <description>Dropwizard microlith application
prod.O18.check  config
prod.O18.gloss  The pom describes a microlith application, which docs/architecture.md §3 places in the Application Layer.

prod.O19  [ground]  InLayer(mSpringEcho,App)
prod.O19.subject  io.eventbob.example.microlith.spring.echo#description
prod.O19.file  io.eventbob.example/io.eventbob.example.microlith.spring.echo/pom.xml
prod.O19.token  <description>Spring Boot microlith application
prod.O19.check  config
prod.O19.gloss  The pom describes a microlith application, which docs/architecture.md §3 places in the Application Layer.

prod.O20  [ground]  InLayer(mEcho,CapJars)
prod.O20.subject  io.eventbob.example.echo#artifactId
prod.O20.file  io.eventbob.example/io.eventbob.example.echo/pom.xml
prod.O20.token  <artifactId>io.eventbob.example.echo</artifactId>
prod.O20.check  config
prod.O20.gloss  docs/architecture.md §3 lists io.eventbob.example.echo among the Capabilities JARs.

prod.O21  [∀ code-read]  ∀q. BlankSource(q) → ¬∃e. Decodes(q,e)
prod.O21.subject  io.eventbob.dropwizard.adapter.EventDto#toEvent
prod.O21.file  io.eventbob.dropwizard/src/main/java/io/eventbob/dropwizard/adapter/EventDto.java
prod.O21.token  .build();
prod.O21.check  code-read
prod.O21.gloss  toEvent builds through Event.builder(); build() runs Event#reqNonBlank, which throws IllegalArgumentException for a null or blank source or target; EventResource#processEvent calls toEvent before the router and catches nothing. The blank-target case has no symbol.

prod.O22  [ground]  Dep(mAccBrokenDw,mDw)
prod.O22.subject  io.eventbob.acceptance.broken.dw#dependencies
prod.O22.file  io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.dw/pom.xml
prod.O22.token  <artifactId>io.eventbob.dropwizard</artifactId>
prod.O22.check  config
prod.O22.gloss  The dependency on io.eventbob.dropwizard has compile scope.

prod.O23  [ground]  Dep(mAccBrokenSpring,mSpring)
prod.O23.subject  io.eventbob.acceptance.broken.spring#dependencies
prod.O23.file  io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.spring/pom.xml
prod.O23.token  <artifactId>io.eventbob.spring</artifactId>
prod.O23.check  config
prod.O23.gloss  The dependency on io.eventbob.spring has compile scope.
```

## 6. Export

```text
prod.X0  none: no theory imports the product theory
```

## 7. Mappings

```text
prod.M1  core: indexed import; for each microlith m, each func, the const ga, each pred, def, Step and composite of core.X2–core.X6 has the image P[m], and ga the image ga[m] (prod.V13); the sorts of core.X1 are shared; at a Dropwizard-hosted m, quantifiers over Jar are relativized to SuppliedJar[m] as in dw.M2, and at a Spring-hosted m as in spring.M2

prod.M2  core sentences core.X7–core.X37 ↦ ∀m. φ[m]

prod.M3  core Declares and the product version: ∀m,c,n. Declares[m](c,n) ↔ ∃v. DeclaresVersion(m,c,n,v) (prod.V48, prod.V49); core exports no version symbol (core.X1–core.X6), so a core declaration is a versioned declaration without its version; core unmapped: none

prod.M4  dw: indexed import as in prod.M1 for the symbols of dw.X2–dw.X7; shared, not indexed: the sorts of dw.X1, the consts healthcheck, EventBobBundle and Managed, and the pred Implements, which denote code constants common to every Dropwizard-hosted microlith

prod.M5  dw sentences dw.X8–dw.X20 and dw.X23–dw.X28 ↦ ∀m. DwHosted(m) → φ[m]; dw.X21 likewise under [HS1] only; dw.X22 likewise under [HS2] only

prod.M6  dw unmapped: none

prod.M7  acc, through accp: each const M_k of acc.X1–acc.X2 ↦ the Microlith constant M_k, with HostedBy(M_k,a) for the host module a of its run: a = mDwEcho for M_boot, M_health, M_invert, M_echoUpper, M_decoy404, M_decoy500, M_decoyUnreachable, M_decoyDelayed and M_stop; a = mAccBrokenDw for M_capFail, M_unloadable, M_dup, M_noCaps, M_emptyJar, M_slow, M_intOnly, M_intBeside, M_dupInt, M_intFail, M_intUnloadable, M_icOrder, M_icDispatch, M_icFirst, M_icOther, M_icEnd, M_icFailEvent, M_icCapFail, M_icFailResult, M_icSyncFail, M_icHealth, M_icEditBefore, M_icEditAfter, M_icNoConfig, M_cfgUnreadable, M_cfgMalformed, M_cfgPattern, M_cfgUnknown and M_cfgTwice; a = mSpringEcho for M_boot_sp, M_health_sp, M_invert_sp, M_echoUpper_sp, M_decoy404_sp, M_decoy500_sp, M_decoyUnreachable_sp, M_decoyDelayed_sp and M_stop_sp; a = mAccBrokenSpring for M_capFail_sp, M_unloadable_sp, M_dup_sp, M_noCaps_sp, M_emptyJar_sp, M_slow_sp, M_intOnly_sp, M_intBeside_sp, M_dupInt_sp, M_intFail_sp, M_intUnloadable_sp, M_icOrder_sp, M_icDispatch_sp, M_icFirst_sp, M_icOther_sp, M_icEnd_sp, M_icFailEvent_sp, M_icCapFail_sp, M_icFailResult_sp, M_icSyncFail_sp, M_icHealth_sp, M_icEditBefore_sp, M_icEditAfter_sp, M_icNoConfig_sp, M_cfgUnreadable_sp, M_cfgMalformed_sp, M_cfgPattern_sp, M_cfgUnknown_sp and M_cfgTwice_sp; an acc Observation M_k ⊨ φ ↦ φ[M_k]; acc unmapped: none
prod.M7.gloss  Each run starts the application that its acceptance image names (acc.V1–acc.V76 origins); M_icEditBefore and M_icEditAfter, and their Spring twins, are two starts of one container. In a run beside an upper or decoy upper process, M_k is the structure of the echo application, which receives the requests. DwHosted(M_k) follows by prod.V12 from prod.O10 or prod.O22; SpringHosted(M_k) follows by prod.V50 from prod.O11 or prod.O23. The sentences of the dwecho and specho theories stay unmapped (prod.M42); the broken runs meet their brdw and brsp structures by prod.M43.

prod.M8  dw ≡ spring, interchangeable pairs, matched by ubiquitous-language term: remote capability declaration: RemoteCapability, remoteName, SuppliedRemote, DuplicateRemote; handler source: Source, sourceOf, jarSource, Offers, DuplicateAcrossSources; Remote Handler Adapter and Remote Loader: adapterOf; Wiring Configuration: SuppliedJar, Merged, RouterBuilt, AssemblyAborted, JarsLoaded, RegisterJarCapabilities, RegisterRemoteCapabilities, BuildRouter, AbortAssembly; Healthcheck Capability: healthcheck, hc; Inbound Endpoint: HttpReplied; ShutdownLibrary: StopLibrary; Aspects configuration location and reader: LocationGiven, AspectsUnreadable, AspectsMalformed, gd, ReadFails, AbortReadingAspects; sentences dw.X8–dw.X16 ↔ spring.X8–spring.X16, dw.X19 ↔ spring.X17, dw.X21 ↔ spring.X18 [HS1], dw.X22 ↔ spring.X19 [HS2], dw.X24 ↔ spring.X21, dw.X25 ↔ spring.X22, dw.X26 ↔ spring.X23, dw.X27 ↔ spring.X24, dw.X28 ↔ spring.X25
prod.M8.gloss  docs/domain_spec.md §3 names one HTTP Integration context with two interchangeable realizations. A pair is one symbol, read in the theory of m's host (prod.V13); each Step keeps its own host's fluents in its frame. Wire Transfer Object and Handling Failure name no dw or spring Export symbol. Pairs with different content are in prod.M35, symbols without a twin in prod.M36. A failed Mapping is a parity finding, not a split context.
prod.M8.origin  docs/domain_spec.md §3 "two interchangeable technology realizations, Spring and Dropwizard"
```

### Bridge definitions (business signature ↔ structure signature)

```text
prod.M9  bridge  sort Capability ↦ Name
prod.M9.gloss  A business AC names a capability by its name; the spec identity of a capability is its name and version (prod.V49, related to Declares by prod.M3).
prod.M9.origin  docs/architecture.md §4 "Use Case: Bootstrap Microlith"; "duplicate capability names across sources, including the healthcheck"

prod.M10  bridge  sort JAR ↦ Jar
prod.M10.gloss  A business JAR is a core Jar: the core loader loads every supplied JAR, whatever it contributes.
prod.M10.origin  docs/architecture.md §4 "Use Case: Bootstrap Microlith"; "the supplied JARs are loaded and their interceptors and capabilities created"

prod.M11  bridge  sort Execution ↦ Event
prod.M11.gloss  A handler execution is identified by the event it executes.
prod.M11.origin  docs/architecture.md §4 "Use Case: Shut Down Microlith"; "the host closes the router, which awaits in-flight handler executions"

prod.M12  bridge  Healthcheck = healthcheck
prod.M12.gloss  The business healthcheck is the healthcheck capability name of dw and of spring, one symbol under prod.M8. The router holds it as the intercepted capability of hc (core.A47), which Registered reads through (core.V19), so an aspect that selects it changes no bridge.
prod.M12.origin  docs/architecture.md §4 "Use Case: Bootstrap Microlith"; "the healthcheck is registered"

prod.M13  bridge  ∀m. DwHosted(m) → (Starts(m) ↔ ∃s,s'. StepDw[m](s,s') ∧ FreshStart(m,s))
prod.M13.gloss  A Dropwizard-hosted microlith starts when its startup begins: a dw transition leaves a fresh state (prod.V47). The bridge names no outcome and does not state that startup terminates.
prod.M13.origin  docs/architecture.md §4 "Use Case: Bootstrap Microlith"; "The process starts"

prod.M14  bridge  ∀m. DwHosted(m) → (SourcesAvailable(m) ↔ ∃x. Supplied[m](x))
prod.M14.gloss  The handler sources of a Dropwizard-hosted microlith are available when one supplies a capability: some supplied JAR contributes a capability, or a remote capability is supplied (dw.V21). A JAR that contributes only interceptors does not count.
prod.M14.origin  docs/architecture.md §4 "Use Case: Bootstrap Microlith"; "Scenario: all sources available then the framework runtime initialises"; "no supplied JAR contributes a capability and no remote capability is supplied, checked after the JARs are loaded, then startup aborts"

prod.M15  bridge  ∀m,x,c. Hosted(m) → (SourceDeclares(m,x,c) ↔ Offers[m](x,c))
prod.M15.gloss  A handler source declares a capability when it contributes that capability name; x is read by the [HS1] or [HS2] block.
prod.M15.origin  docs/architecture.md §4 "Use Case: Bootstrap Microlith"; "duplicate capability names across sources, including the healthcheck"

prod.M16  bridge  ∀m,c. DwHosted(m) → (Serves(m,c) ↔ ∃s,h. ServerStarted[m](s) ∧ Registered[m](s,c,h))
prod.M16.gloss  A capability is available when the server has started and the router holds a handler under its name; for a hosted capability that handler is its intercepted capability, read through to the capability's handler (core.V19).
prod.M16.origin  docs/architecture.md §4 "Use Case: Bootstrap Microlith"; "the router is built"; "the server starts accepting requests"

prod.M17  bridge  ∀m. DwHosted(m) → (AcceptsRequests(m) ↔ ∃s. ServerStarted[m](s))
prod.M17.gloss  A Dropwizard-hosted microlith accepts requests once its server has started.
prod.M17.origin  docs/architecture.md §4 "Use Case: Bootstrap Microlith"; "the server starts accepting requests"

prod.M18  bridge  ∀m. Hosted(m) → (Aborts(m) ↔ ∃s. AssemblyAborted[m](s))
prod.M18.gloss  The startup of a hosted microlith aborts when its assembly aborts.
prod.M18.origin  docs/architecture.md §4 "Use Case: Bootstrap Microlith"; "then startup aborts"

prod.M19  bridge  unbridged: Exits (prod.V33); no core, dw or spring Export names a process or its exit
prod.M19.gloss  No formula over exported structure symbols defines "the process exits"; a bridge from AssemblyAborted or from RouterClosed and LoaderClosed would state that startup or shutdown terminates, which no bridge states.
prod.M19.origin  docs/architecture.md §4 "Use Case: Bootstrap Microlith"; "the process exits without accepting requests"

prod.M20  bridge  ∀m,j. Hosted(m) → (JarSupplied(m,j) ↔ SuppliedJar[m](j))
prod.M20.gloss  A JAR is supplied when it is among the JAR locations given to the wiring configuration, whatever it contributes.
prod.M20.origin  docs/architecture.md §4 "Use Case: Bootstrap Microlith"; "no supplied JAR contributes a capability and no remote capability is supplied"

prod.M21  bridge  ∀m,c. Hosted(m) → (RemoteSupplied(m,c) ↔ ∃rc. SuppliedRemote[m](rc) ∧ remoteName[m](rc) = c)
prod.M21.gloss  A capability is supplied as remote when a supplied remote capability declaration names it.
prod.M21.origin  docs/architecture.md §4 "Use Case: Bootstrap Microlith"; "no supplied JAR contributes a capability and no remote capability is supplied"

prod.M22  bridge  ∀m,j,c. Hosted(m) → (JarContributes(m,j,c) ↔ ∃k. InJar[m](k,j) ∧ Declares[m](k,c))
prod.M22.gloss  A JAR contributes a capability when one of its classes declares that capability name.
prod.M22.origin  docs/architecture.md §4 "Use Case: Bootstrap Microlith"; "a supplied JAR contributes neither a capability nor an interceptor then startup aborts"

prod.M23  bridge  ∀m. Hosted(m) → (DuplicateNames(m) ↔ DuplicateAcrossSources[m] ∨ DuplicateRemote[m] ∨ (∃x. Offers[m](x,healthcheck)) ∨ ∃c1,c2,j1,j2,n. SuppliedJar[m](j1) ∧ SuppliedJar[m](j2) ∧ InJar[m](c1,j1) ∧ InJar[m](c2,j2) ∧ (c1 ≠ c2 ∨ j1 ≠ j2) ∧ Declares[m](c1,n) ∧ Declares[m](c2,n))
prod.M23.gloss  Duplicate capability names: two handler sources contribute one name, two remote capability declarations carry one name, a handler source contributes the healthcheck name, or two classes of supplied JARs declare one name; the JAR loader rejects a JAR capability with the healthcheck name (core.A45), the wiring configuration such a remote capability.
prod.M23.origin  docs/architecture.md §4 "Use Case: Bootstrap Microlith"; "duplicate capability names across sources, including the healthcheck"; docs/business_use_cases.md "one with duplicate capability names"

prod.M24  bridge  ∀m. DwHosted(m) → (Running(m) ↔ ∃s. ServerStarted[m](s))
prod.M24.gloss  A Dropwizard-hosted microlith is running once its server has started.
prod.M24.origin  docs/architecture.md §4 "Use Case: Bootstrap Microlith"; "the server starts accepting requests"

prod.M25  bridge  ∀m. Hosted(m) → (StopSignal(m) ↔ ∃s,s'. StopLibrary[m](s,s'))
prod.M25.gloss  A hosted microlith receives a stop signal when its shutdown begins: the registered Managed instance is stopped (Dropwizard) or the context closes (Spring).
prod.M25.origin  docs/architecture.md §4 "Use Case: Shut Down Microlith"; "The process is stopped"

prod.M26  bridge  ∀m. Hosted(m) → (Stops(m) ↔ ∃s. RouterClosed[m](s) ∧ LoaderClosed[m](s))
prod.M26.gloss  A hosted microlith stops once the router and the JAR loader are closed.
prod.M26.origin  docs/architecture.md §4 "Use Case: Shut Down Microlith"; "the host then closes the JARs' class loaders"

prod.M27  bridge  ∀m,x. Hosted(m) → (InFlightAtStop(m,x) ↔ ∃s,s'. StopLibrary[m](s,s') ∧ InFlight[m](s,x))
prod.M27.gloss  An execution is in flight at the stop signal when a handler is still executing its event as the stop begins.
prod.M27.origin  docs/architecture.md §4 "Use Case: Shut Down Microlith"; "the host closes the router, which awaits in-flight handler executions"

prod.M28  bridge  ∀m,x. Hosted(m) → (GivenGrace(m,x) ↔ ∀s. RouterClosed[m](s) ∧ InFlight[m](s,x) → GraceElapsed[m](s))
prod.M28.gloss  An execution is given the shutdown grace period when the router is closed while it still runs only after the grace period has elapsed.
prod.M28.origin  docs/architecture.md §4 "Use Case: Shut Down Microlith"; "which awaits in-flight handler executions within the shutdown grace period"; "in-flight work exceeds the shutdown grace period then the router stops waiting"

prod.M29  bridge  unbridged: CannotLoadOrCreate (prod.V34); the core Export names no Loadable, ImplementsHandler or Creatable (core.V12, core.V39, core.V40)
prod.M29.gloss  No formula over exported structure symbols defines "cannot be loaded or created".
prod.M29.origin  docs/architecture.md §4 "Use Case: Bootstrap Microlith"; "a hosted capability cannot be loaded or created"
```

### HS1 — one remote list is one handler source

```text
prod.M30  [HS1] bridge  sort HandlerSource ↦ Source, read at each Dropwizard-hosted m under dw.A17[m] and at each Spring-hosted m under spring.A14[m]
prod.M30.gloss  A handler source is the JAR locations, or the whole list of remote capability declarations.
prod.M30.origin  docs/architecture.md §4 "Use Case: Bootstrap Microlith"; "duplicate capability names across sources, including the healthcheck"
```

### HS2 — each remote declaration is one handler source

```text
prod.M31  [HS2] bridge  sort HandlerSource ↦ Source, read at each Dropwizard-hosted m under dw.A18[m] and at each Spring-hosted m under spring.A15[m]
prod.M31.gloss  A handler source is the JAR locations, or one remote capability declaration.
prod.M31.origin  docs/architecture.md §4 "Use Case: Bootstrap Microlith"; "duplicate capability names across sources, including the healthcheck"
```

### Spring realization

```text
prod.M32  spring: indexed import as in prod.M1 for the symbols of spring.X2–spring.X7; shared, not indexed: the sorts of spring.X1 and the const healthcheck, which denote code constants common to every Spring-hosted microlith and are one symbol with their dw pairs under prod.M8

prod.M33  spring sentences spring.X8–spring.X17 and spring.X20–spring.X25 ↦ ∀m. SpringHosted(m) → φ[m]; spring.X18 likewise under [HS1] only; spring.X19 likewise under [HS2] only

prod.M34  spring unmapped: none

prod.M35  dw ≡ spring, pairs with different content: Supplied (dw.V21, spring.V16; one formula: the JAR source supplies a capability when a supplied JAR contributes one; for the remote list dw counts a null or empty argument as not supplied, spring an absent bean or an empty list); StepDw and StepSpring, and dw.X23 ↔ spring.X20 (dw adds StartServer); F_dw and KeepsDw, F_spring and KeepsSpring (dw adds ServerStarted); AssembleMicrolith, ReplyOverHttp and ProcessInboundHttpEvent (dw needs a started server, spring a built router)

prod.M36  dw ≡ spring, no twin: dw Type, EventBobBundle, Managed, Implements, ServerStarted and StartServer, and dw.X17, dw.X18 and dw.X20; spring: none

prod.M37  bridge  unbridged at a Spring-hosted m: Serves, AcceptsRequests and Running (prod.M16, prod.M17 and prod.M24 need ServerStarted, prod.M36)
prod.M37.gloss  These bridges keep the guard DwHosted(m); a bridge takes Hosted(m) only when each symbol on its right-hand side is an interchangeable pair of prod.M8 or a core symbol. prod.M13 and prod.M14 keep DwHosted(m) as well, since StepDw and Supplied differ in content (prod.M35); their Spring twins are prod.M38 and prod.M39.
prod.M37.origin  method: the widening rule for bridges over dw ≡ spring

prod.M38  bridge  ∀m. SpringHosted(m) → (Starts(m) ↔ ∃s,s'. StepSpring[m](s,s') ∧ SpringFreshStart(m,s))
prod.M38.gloss  A Spring-hosted microlith starts when its startup begins: a spring transition leaves a fresh state (prod.V52). The bridge names no outcome and does not state that startup terminates.
prod.M38.origin  docs/architecture.md §4 "Use Case: Bootstrap Microlith"; "The process starts"

prod.M39  bridge  ∀m. SpringHosted(m) → (SourcesAvailable(m) ↔ ∃x. Supplied[m](x))
prod.M39.gloss  The handler sources of a Spring-hosted microlith are available when one supplies a capability: some supplied JAR contributes a capability, or a remote capability is supplied (spring.V16). A JAR that contributes only interceptors does not count.
prod.M39.origin  docs/architecture.md §4 "Use Case: Bootstrap Microlith"; "Scenario: all sources available then the framework runtime initialises"; "no supplied JAR contributes a capability and no remote capability is supplied, checked after the JARs are loaded, then startup aborts"; io.eventbob.spring/docs/architecture.md §1 "but the JARs must contribute a capability or a remote capability must be supplied"
```

### Example theories

```text
prod.M40  ex: the Name constants nEcho, nInvert, nLower and nUpper of echo.X1, lower.X1, upper.X1, specho.X1, spupper.X1, dwecho.X1 and dwupper.X1: constants of one name are one symbol, shared and not indexed, like healthcheck (prod.M4)
prod.M40.gloss  Each constant denotes one capability name literal, "echo", "invert", "lower" or "upper", in every theory that declares it.

prod.M41  ex: the Jar, Class and RemoteCapability constants of echo.X1, lower.X1, upper.X1, specho.X1, spupper.X1, dwecho.X1 and dwupper.X1, and HandledByEcho (echo.X2), are indexed per structure: each has the image c[m] at microlith m (prod.V13)
prod.M41.gloss  A capabilities JAR, a handler class or a remote capability declaration is an element of one microlith's structure; two theories that name the same path or class do not identify the elements.

prod.M42  ex unmapped: the sentences specho.X2–specho.X5, dwecho.X2–dwecho.X5 and dwupper.X2–dwupper.X4
```

### Acceptance theories

```text
prod.M43  accp: each run const of brdw.X1 ↦ the acc run of the same BrokenMode: M_brdDup ↦ M_dup, M_brdCapFail ↦ M_capFail, M_brdUnloadable ↦ M_unloadable, M_brdSlow ↦ M_slow, M_brdNoCaps ↦ M_noCaps, M_brdEmptyJar ↦ M_emptyJar, M_brdIntOnly ↦ M_intOnly, M_brdIntBeside ↦ M_intBeside, M_brdDupInt ↦ M_dupInt, M_brdIntFail ↦ M_intFail, M_brdIntUnloadable ↦ M_intUnloadable, M_brdIntercepted ↦ each of M_icOrder, M_icDispatch, M_icFirst, M_icOther, M_icEnd, M_icFailEvent, M_icCapFail, M_icFailResult, M_icSyncFail, M_icHealth, M_icEditBefore, M_icEditAfter, M_icNoConfig, M_cfgUnreadable, M_cfgMalformed, M_cfgPattern, M_cfgUnknown and M_cfgTwice; each run const of brsp.X1 ↦ its Spring twin: M_brsDup ↦ M_dup_sp, M_brsCapFail ↦ M_capFail_sp, M_brsUnloadable ↦ M_unloadable_sp, M_brsSlow ↦ M_slow_sp, M_brsNoCaps ↦ M_noCaps_sp, M_brsEmptyJar ↦ M_emptyJar_sp, M_brsIntOnly ↦ M_intOnly_sp, M_brsIntBeside ↦ M_intBeside_sp, M_brsDupInt ↦ M_dupInt_sp, M_brsIntFail ↦ M_intFail_sp, M_brsIntUnloadable ↦ M_intUnloadable_sp, M_brsIntercepted ↦ each of M_icOrder_sp, M_icDispatch_sp, M_icFirst_sp, M_icOther_sp, M_icEnd_sp, M_icFailEvent_sp, M_icCapFail_sp, M_icFailResult_sp, M_icSyncFail_sp, M_icHealth_sp, M_icEditBefore_sp, M_icEditAfter_sp, M_icNoConfig_sp, M_cfgUnreadable_sp, M_cfgMalformed_sp, M_cfgPattern_sp, M_cfgUnknown_sp and M_cfgTwice_sp; a brdw or brsp Observation M ⊨ φ ↦ φ[M_k] at each image M_k of M; a brdw or brsp Observation without a run constant ↦ φ[M_k] at each of those M_k
prod.M43.gloss  Each acc broken run starts the broken application under one BrokenMode (origins of acc.V2–acc.V6, acc.V15, acc.V17–acc.V21 and acc.V30–acc.V76), and each brdw or brsp run constant names a run under that mode. Their Observations state only what the mode fixes, so they hold at the acc run.

prod.M44  accp: the Name constants nFailing, nSlow, nUnloadable, nReply, nRaise and nRelay and the IName constants xPassOne, xPassTwo, xFailing, xUnloadable, xMarkA, xMarkB, xEnd, xFailOnEvent, xFailOnResult and xRecover of caps.X1 are shared and not indexed, as in prod.M40; the Jar and Class constants of brdw.X2, brsp.X2 and caps.X1 are indexed per structure, as in prod.M41
prod.M44.gloss  A path constant of brdw or brsp and a classifier JAR constant of caps are not identified: no Maven edge links the broken applications to io.eventbob.acceptance.capabilities.

prod.M45  accp unmapped: none

prod.M46  accp: acc.O39 ↦ φ[M_k] at each M_k with HostedBy(M_k,mAccBrokenDw); acc.O40 ↦ φ[M_k] at each M_k with HostedBy(M_k,mAccBrokenSpring) (prod.M7); each of caps.O1–caps.O27 ↦ φ[M_k] at each M_k with HostedBy(M_k,mAccBrokenDw) or HostedBy(M_k,mAccBrokenSpring)
prod.M46.gloss  acc.O39 and acc.O40 name no run: each broken image copies the classifier JARs of io.eventbob.acceptance.capabilities to the paths that brdw and brsp name. In each broken run, a path constant and the classifier JAR constant of one name thus denote one JAR; prod.M44 keeps them apart as symbols only. The caps Observations state the content of those JARs and the behaviour of their classes, so they hold in every broken run, whichever JARs its mode supplies.
```

### Interceptor bridges

```text
prod.M47  bridge  sort Interceptor ↦ Class
prod.M47.gloss  An interceptor is identified by its interceptor class, a class of a JAR that declares the interceptor's name; a class as loaded from one JAR is its own element (core.V3), so the copies of one class in two JARs are two interceptors.
prod.M47.origin  docs/domain_spec.md §2 "A unit of behavior, contributed by a JAR, that declares an interceptor name"; io.eventbob.core/docs/domain_spec.md §2 "The name an interceptor declares, by an annotation on its class"

prod.M48  bridge  sort InterceptorName ↦ IName
prod.M48.gloss  A business interceptor name is the core interceptor name; its namespace is separate from the capability names (Name).
prod.M48.origin  docs/domain_spec.md §2 "Its namespace is separate from capability names"

prod.M49  bridge  ∀m,i,x. Hosted(m) ∧ DeclaresIName[m](i,x) → iname(i) = x
prod.M49.gloss  The interceptor name of an interceptor is the name its class declares; core.A28 makes that name unique. iname stays free on a class that declares none. iname is not indexed, so the bridge reads a class's annotation as the same fact in every structure that loads the class.
prod.M49.origin  io.eventbob.core/docs/domain_spec.md §2 "so a class declares at most one interceptor name"; docs/domain_spec.md §2 "The name an interceptor declares"

prod.M50  bridge  ∀m,j,i. Hosted(m) → (JarContributesInterceptor(m,j,i) ↔ InJar[m](i,j) ∧ ∃x. DeclaresIName[m](i,x))
prod.M50.gloss  A JAR contributes an interceptor when one of its classes declares an interceptor name, whether or not that class can be loaded or created, as prod.M22 reads a capability by its declaration.
prod.M50.origin  docs/domain_spec.md §2 "it contributes each capability and each interceptor it declares"; docs/architecture.md §4 "a supplied JAR contributes neither a capability nor an interceptor then startup aborts"

prod.M51  bridge  ∀m,j. Hosted(m) → (AbortsForNoCapability(m,j) ↔ SuppliedJar[m](j) ∧ (∀c. InJar[m](c,j) → Skipped[m](c)) ∧ ∃s. AssemblyAborted[m](s))
prod.M51.gloss  Startup aborts for one JAR's lack of a capability only by the per-JAR check, which aborts for a supplied JAR whose classes are all skipped, so that it contributes neither a capability nor an interceptor. The other no-capability check (prod.M14, prod.M39) is about the microlith: no supplied JAR contributes a capability and no remote capability is supplied; it names no JAR. Loading reports the first fault it meets, and the bridge does not tell whether another fault was reported first.
prod.M51.origin  docs/architecture.md §4 "a supplied JAR contributes neither a capability nor an interceptor then startup aborts"; "no supplied JAR contributes a capability and no remote capability is supplied, checked after the JARs are loaded, then startup aborts"
prod.M52  bridge  ∀m,p,c,n,n2. Hosted(m) → (AspectAt(m,p) ↔ AspectAt[m](ga[m],p)) ∧ (Matches(m,p,c) ↔ Matches[m](ga[m],p,c)) ∧ (Lists(m,p,n) ↔ Lists[m](ga[m],p,n)) ∧ (ListedBefore(m,p,n,n2) ↔ ListedBefore[m](ga[m],p,n,n2))
prod.M52.gloss  The aspects configuration of a hosted microlith is the one its JAR loader is given, ga: created from the file read once at startup, or with no aspect when no location is given (dw.A23, spring.A20). An aspect is its position, and a pattern matches a capability through its name (prod.M9). Each structure m is one startup with its configuration (prod.V13), so the configuration a Goal speaks of is the one that startup read.
prod.M52.origin  docs/architecture.md §4 "an aspects configuration is supplied then it is read once"; §3 "Core selects each hosted capability's interceptors, the healthcheck's included, from the aspects configuration"

prod.M53  bridge  ∀m,p,n. Hosted(m) → (ConfigSupplied(m) ↔ LocationGiven[m]) ∧ (ConfigUnreadable(m) ↔ LocationGiven[m] ∧ AspectsUnreadable[m]) ∧ (ConfigMalformed(m) ↔ LocationGiven[m] ∧ AspectsMalformed[m]) ∧ (HasInvalidPattern(m) ↔ LocationGiven[m] ∧ ∃q. BadPattern[m](gd[m],q)) ∧ (ListsTwice(m,p,n) ↔ LocationGiven[m] ∧ ListsTwice[m](gd[m],p,n))
prod.M53.gloss  An aspects configuration is supplied when the wiring configuration is given its location. Unreadable and malformed are the reader's faults; an invalid pattern and a name listed twice are faults of the aspects the reader builds (gd), which core rejects (core.V64); a blank pattern counts as invalid, as core reports it.
prod.M53.origin  docs/architecture.md §2 "the wiring configuration also collects the aspects configuration location, if any"; §4 "the aspects configuration cannot be read, is malformed, or has an invalid capability-name"; "or lists one name twice, then startup aborts with a message naming it"

prod.M54  bridge  ∀m. Hosted(m) → (AbortsForNoConfig(m) ↔ ¬LocationGiven[m] ∧ ((∃s,s'. AbortReadingAspects[m](s,s')) ∨ ((∃p,x. Lists[m](ga[m],p,x) ∧ ¬∃c,j. InJar[m](c,j) ∧ DeclaresIName[m](c,x)) ∧ ∃s. AssemblyAborted[m](s))))
prod.M54.gloss  Startup aborts because of the aspects configuration only in two ways: by AbortReadingAspects (dw.T9, spring.T8), or by the loader's check that an aspect of ga lists an interceptor name no JAR declares (the last disjunct of core.V43, through core.T7 and dw.T5 or spring.T5). It aborts because none is supplied only if one of them occurs without a location. Without a location, AbortReadingAspects needs ReadFails, which needs a location (dw.V33, spring.V28), and ga has no aspect (dw.A23, spring.A20), so it lists no name (core.A29); the right-hand side never holds. As prod.M51 reads one JAR's lack of a capability, the bridge names one reason, not whether startup aborts or whether another fault was reported first.
prod.M54.origin  docs/architecture.md §4 "no aspects configuration is supplied then the microlith behaves as with an aspects"; "an aspect lists an interceptor name that no supplied JAR contributes, or lists one name"; docs/domain_spec.md §5 "A microlith supplied no aspects configuration behaves as if supplied one with no aspect"

prod.M55  bridge  sort Invocation ↦ Invocation; sort Result ↦ Result; sort Forwarding ↦ Event
prod.M55.gloss  A business invocation is a core invocation: one delivery of an event to the intercepted capability of a hosted capability, which is the capability itself when no interceptor applies (core.V70, core.A47). A result is a core result, an event returned or a failure thrown, as one instance (core.V55). A forwarding is identified by the event forwarded, as an execution is (prod.M11).
prod.M55.origin  docs/domain_spec.md §2 "One delivery of an event to a hosted capability, received over HTTP or dispatched to it by another hosted capability, together with its result"; "when none apply, the capability itself"

prod.M56  bridge  ∀m,k,c. Hosted(m) → (Invokes(m,k,c) ↔ target[m](ev[m](k)) = c ∧ InterceptedAs[m](c,cap[m](k)) ∧ ∃s,h. RouterBuilt[m](s) ∧ ¬RouterClosed[m](s) ∧ Registered[m](s,c,h) ∧ Intercepts[m](cap[m](k),h))
prod.M56.gloss  k invokes c when its event targets c and is delivered to the intercepted capability the loader returns under c, which a built and open router holds; Registered reads that intercepted capability through to h (core.V19).
prod.M56.origin  docs/architecture.md §5 "For a hosted capability, the handler the router holds and delivers events to is its intercepted capability"

prod.M57  bridge  ∀m,c. Hosted(m) → (Hosts(m,c) ↔ (∃j,k. SuppliedJar[m](j) ∧ InJar[m](k,j) ∧ Declares[m](k,c)) ∨ ∃h. BuiltIn[m](c,h))
prod.M57.gloss  A hosted capability is one a class of a supplied JAR declares, or a built-in one, the healthcheck (dw.A22, spring.A19).
prod.M57.origin  docs/domain_spec.md §2 "a capability contributed by a supplied JAR, or a built-in capability"

prod.M58  bridge  ∀m,i,k. Hosted(m) → (Applies(m,i,k) ↔ HasInterceptor(m,i) ∧ ∃c. Invokes(m,k,c) ∧ AppliesTo[m](ga[m],c,iname(i))) ∧ (ActsOn(m,i,k) ↔ ∃t. StepIs[m](cap[m](k),t,i) ∧ Acts[m](k,t,ev[m](k)))
prod.M58.gloss  An interceptor applies to an invocation when the aspect selected for the invoked capability's name lists its interceptor name (core.V63). It acts on the invocation when it is a step of the intercepted capability and that step acts on the event; it acts on a result only after it acted on the event (core.A36, core.A38).
prod.M58.origin  docs/domain_spec.md §2 "It applies to an invocation when the aspect selected for that invocation lists its interceptor name"; "It acts on the invocation when it runs on its event or result"

prod.M59  bridge  ∀m,k,i,i2. Hosted(m) → (EventBefore(m,k,i,i2) ↔ ∃t,t2. StepIs[m](cap[m](k),t,i) ∧ StepIs[m](cap[m](k),t2,i2) ∧ t < t2) ∧ (ResultBefore(m,k,i,i2) ↔ ∃t,t2. StepIs[m](cap[m](k),t,i) ∧ StepIs[m](cap[m](k),t2,i2) ∧ t2 < t) ∧ (Ends(m,i,k) ↔ ∃t. StepIs[m](cap[m](k),t,i) ∧ Ends[m](k,t)) ∧ (FailsOnEvent(m,i,k) ↔ ∃t. StepIs[m](cap[m](k),t,i) ∧ FailsOnEvent[m](k,t)) ∧ (CapabilityActs(m,k) ↔ Acts[m](k,size[m](cap[m](k))+1,ev[m](k))) ∧ (InterceptorFails(m,i,k) ↔ ∃t,r. StepIs[m](cap[m](k),t,i) ∧ Leaves[m](k,t,r) ∧ IsFailure[m](r) ∧ ¬NextGives[m](k,t,r))
prod.M59.gloss  Step order is the order of acting: a step acts on the event only after every earlier step passed it on (core.A35), and on the result only after the step after it left that result (core.A37), so EventBefore and ResultBefore read the step index. An interceptor fails when it leaves a failure other than the one its next step gave it; a misuse of its next step is its own failure (core.A40). A step that fails on the event never used its next step, so FailsOnEvent implies InterceptorFails (core.A37), as no axiom has to state.
prod.M59.origin  docs/domain_spec.md §5 "the first listed acts first on the event and last on the result"; §2 "An interceptor ends the invocation when it stops without passing the event on"; "When it fails while acting on the event"

prod.M60  bridge  ∀m,k,i,t,r. Hosted(m) → (IsFailure(r) ↔ IsFailure[m](r)) ∧ (StepIs[m](cap[m](k),t,i) ∧ NextGives[m](k,t,r) → reaching(m,k,i) = r) ∧ (StepIs[m](cap[m](k),t,i) ∧ Leaves[m](k,t,r) → returns(m,k,i) = r) ∧ (Leaves[m](k,size[m](cap[m](k))+1,r) → capabilityResult(m,k) = r) ∧ (StepIs[m](cap[m](k),t,i) ∧ Leaves[m](k,t,r) ∧ IsFailure[m](r) ∧ ¬NextGives[m](k,t,r) → failureOf(m,k,i) = r)
prod.M60.gloss  The result that reaches interceptor i is what its next step gives it (core.V79); the result it returns is what it leaves (core.V78); the capability's result is what the wrapped handler leaves; an interceptor's failure is a failure it leaves of its own. Where i never passes the event on, or a step never completes, the bridge leaves reaching or returns free.
prod.M60.origin  docs/domain_spec.md §5 "each acts on the result as it reaches it"; io.eventbob.core/docs/domain_spec.md §2 "It passes the same event on and returns the step's result, or throws the step's failure unchanged"

prod.M61  bridge  ∀m,k. Hosted(m) → (TreatedAsCapabilityFailure(m,k) ↔ ∀x. CallerGets[m](k,x) ∧ IsFailure[m](x) → ∃s,h. Registered[m](s,target[m](ev[m](k)),h) ∧ ¬RouterClosed[m](s) ∧ Intercepts[m](cap[m](k),h) ∧ Fails[m](s,ev[m](k))) ∧ (CallerGetsInterceptedResult(m,k) ↔ ∀x. CallerGets[m](k,x) → ∃s,h. Registered[m](s,target[m](ev[m](k)),h) ∧ ¬RouterClosed[m](s) ∧ Intercepts[m](cap[m](k),h) ∧ ((∃r. x = ret[m](r) ∧ Routes[m](s,ev[m](k),r) ∧ ¬Fails[m](s,ev[m](k))) ∨ (IsFailure[m](x) ∧ Fails[m](s,ev[m](k)))))
prod.M61.gloss  The caller of an intercepted capability is the router: it completes the routing with the event the intercepted capability returns, and takes the failure it throws as a handler failure of that routing, whatever its source, an interceptor included (core.A50). The bridge reads the router's future, not the return of a synchronous dispatch, which the error callback may replace (core.A27).
prod.M61.origin  docs/architecture.md §5 "so in §2 and §4 the local handler, its result and its failure mean those of the intercepted capability"; docs/domain_spec.md §2 "What it returns, success or failure, is the result of the invocation as the interceptors leave it, and the caller receives that result"

prod.M62  bridge  ∀m,f,c,i. Hosted(m) → (Forwards(m,f,c) ↔ ∃rc,s,t. RouterBuilt[m](s) ∧ SuppliedRemote[m](rc) ∧ remoteName[m](rc) = c ∧ target[m](f) = c ∧ Registered[m](s,c,adapterOf[m](rc)) ∧ RouteEvent.begin[m](s,t,f)) ∧ (ActsOnForwarded(m,i,f) ↔ ∃v,t. ev[m](v) = f ∧ InterceptedAs[m](target[m](f),cap[m](v)) ∧ StepIs[m](cap[m](v),t,i) ∧ Acts[m](v,t,f))
prod.M62.gloss  A forwarding is the routing of an event whose target a built router holds as a remote handler adapter. An interceptor acts on it only through routing: as a step of the intercepted capability the loader returns under the forwarded event's target; no equality of results is used.
prod.M62.origin  docs/architecture.md §4 "an aspect's capability-name pattern matches the remote capability's name then no"; "because remote handler adapters are never wrapped"

prod.M63  bridge  ∀m,i,x. Hosted(m) → (AvailableUnder(m,i,x) ↔ DeclaresIName[m](i,x) ∧ ∃s,h. Instantiated[m](s,h) ∧ classOf[m](h) = i) ∧ (WarnsNaming(m,x) ↔ Warned[m](x))
prod.M63.gloss  An interceptor is available under its name once the loader has created it from its class (core.V14), which it does only after every check made before creation passes (core.A6–core.A10, core.A44–core.A46). A warning naming an interceptor name is the loader's (core.V95).
prod.M63.origin  docs/architecture.md §4 "Alternate scenario: supplied JARs contribute interceptors then each interceptor is created in its JAR's class loader"; "a contributed interceptor is listed by no aspect then a warning naming its interceptor"

prod.M64  bridge  ∀m. (DropwizardBased(m) ↔ DwHosted(m)) ∧ (SpringBased(m) ↔ SpringHosted(m))
prod.M64.gloss  A Dropwizard-based microlith is a Dropwizard-hosted one (prod.V12), a Spring-based one Spring-hosted (prod.V50).
prod.M64.origin  docs/architecture.md §3 "io.eventbob.spring or io.eventbob.dropwizard (per application)"

prod.M65  bridge  unbridged: Dependency, Carries, OtherVersion, ResolvesTo, VisibleToCapability and VisibleToInterceptor (prod.V60–prod.V65); OverHttp and ByHostedCapability (prod.V75, prod.V76); ConfigEditedOnly (prod.V81); AbortNames and AbortStatesReason (prod.V82, prod.V103); InterceptorCannotLoadOrCreate (prod.V83); AbortsForUnlisted (prod.V85); SameJarsAndConfig (prod.V88)
prod.M65.gloss  No formula over exported structure symbols defines them. The core Export names no library copy, version or class visibility (core.V17 Sees is not exported), no transport of an invocation's event, no abort message and no Loadable or Creatable (as prod.M29). ConfigEditedOnly and SameJarsAndConfig relate two startups, which are two structures. AbortsForUnlisted names a reason for an abort: no check of the loader or of a host has a condition on an interceptor that no aspect lists, but no symbol carries the reason an abort has.
prod.M65.origin  method: the business symbols that no formula over exported structure symbols defines
```

## 8. Scenarios

```text
prod.S1  RouteEvent.begin[m1](s0,s1,e1) ; RouteEvent.begin[m3](t0,t1,e1) ; RouteEvent.end[m3](t1,t2,e1,r1) ; ReplyOverHttp[m3](t2,t3,e1,r1) ; RouteEvent.end[m1](s1,s2,e1,r1) ; ReplyOverHttp[m1](s2,s3,e1,r1)
prod.S1.gloss  Dropwizard-hosted m1 and m3, servers started in s0 and t0; m1 registers adapterOf[m1](rc1) under target(e1) and m3 hosts that capability locally; a client posts request q1 to m1 and the adapter posts request q3 to m3, with Decodes(q1,e1) and Decodes(q3,e1); Responds(m3,q3,wire(r1)) and Responds(m1,q1,wire(r1)).

prod.S2  ScanJarForHandlers[m2](s0,s1,j1) ; AbortStartup[m2](s1,s2) ; AbortAssembly[m2](s2,s3)
prod.S2.gloss  Dropwizard-hosted m2 is supplied JAR j1, whose discovered class c1 cannot be created; no server starts.

prod.S3  RouteEvent.begin[m1](s3,s4,e2) ; RouteEvent.begin[m1](s4,s5,e3) ; RouteEvent.end[m1](s5,s6,e3,r3) ; RouteEvent.end[m1](s6,s7,e2,r2) ; ReplyOverHttp[m1](s7,s8,e2,r2) ; StopLibrary[m1](s8,s9)
prod.S3.gloss  Continues prod.S1 in m1: the handler of e2 dispatches e3 to a local capability, DispatchEvent(m1,s4,s6,e2,e3,r3); the reply is sent; StopLibrary then closes the router and the JAR loader.
```

## 9. Goals

```text
prod.K1  Stakeholder: Operator
prod.K1.origin  docs/business_use_cases.md "As an Operator"

prod.G1  [FOL]  ∀m. SourcesAvailable(m) ∧ Starts(m) → (∀x,c. SourceDeclares(m,x,c) → Serves(m,c)) ∧ Serves(m,Healthcheck) ∧ AcceptsRequests(m)
prod.G1.gloss  A microlith with available handler sources that starts serves every capability its sources declare and the healthcheck, and accepts requests.
prod.G1.origin  docs/business_use_cases.md "Given handler sources are available, when the microlith starts, then all local and remote capabilities are registered, the healthcheck is registered unconditionally, and the server begins accepting requests."
prod.G1.omits  "are registered" and "is registered": the registry is mechanism; the formula states availability (Serves); "the server": the server is mechanism; the formula states AcceptsRequests

prod.G2  [FOL]  ∀m,c. CannotLoadOrCreate(m,c) ∧ Starts(m) → Aborts(m) ∧ Exits(m) ∧ ¬AcceptsRequests(m)
prod.G2.gloss  A microlith hosting a capability that cannot be loaded or created aborts at startup and exits without accepting requests.
prod.G2.origin  docs/business_use_cases.md "Given a hosted capability cannot be loaded or created, when the microlith starts, then startup aborts and the process exits without accepting requests."
prod.G2.omits  none

prod.G3  [FOL]  ∀m,x,y,c. x ≠ y ∧ SourceDeclares(m,x,c) ∧ SourceDeclares(m,y,c) ∧ Starts(m) → Aborts(m)
prod.G3.gloss  A microlith in which two handler sources declare the same capability aborts at startup.
prod.G3.origin  docs/business_use_cases.md "Given two handler sources declare the same capability name, when the microlith starts, then the conflict is detected before the router is built and startup aborts."
prod.G3.omits  "the conflict is detected before the router is built": detection and the router are mechanism

prod.G4  [FOL]  ∀m. ¬(∃j,c. JarSupplied(m,j) ∧ JarContributes(m,j,c)) ∧ ¬(∃c. RemoteSupplied(m,c)) ∧ Starts(m) → Aborts(m) ∧ Exits(m) ∧ ¬AcceptsRequests(m)
prod.G4.gloss  A microlith supplied no JAR that contributes a capability, and no remote capability, aborts at startup and exits without accepting requests; this includes a microlith whose supplied JARs contribute only interceptors.
prod.G4.origin  docs/business_use_cases.md "Given the microlith is supplied no JAR that contributes a capability and no remote capability, when the microlith starts, then startup aborts and the process exits without accepting requests."
prod.G4.omits  none

prod.G5  [FOL]  ∀m,j. JarSupplied(m,j) ∧ ¬(∃c. JarContributes(m,j,c)) ∧ ¬(∃i. JarContributesInterceptor(m,j,i)) ∧ Starts(m) → Aborts(m) ∧ Exits(m) ∧ ¬AcceptsRequests(m)
prod.G5.gloss  A microlith supplied a JAR that contributes neither a capability nor an interceptor aborts at startup and exits without accepting requests.
prod.G5.origin  docs/business_use_cases.md "Given a JAR supplied to the microlith contributes neither a capability nor an interceptor, when the microlith starts, then startup aborts and the process exits without accepting requests."
prod.G5.omits  none

prod.G6  [FOL]  ∀m. Running(m) ∧ StopSignal(m) → Stops(m) ∧ (∀x. InFlightAtStop(m,x) → GivenGrace(m,x))
prod.G6.gloss  A running microlith that receives a stop signal stops, and gives each in-flight handler execution the shutdown grace period to complete first.
prod.G6.origin  docs/business_use_cases.md "Given a running microlith, when it receives a stop signal, then in-flight handler executions are given the shutdown grace period to complete before the microlith stops."
prod.G6.omits  none

prod.G7  [FOL]  ∀m,j. JarSupplied(m,j) ∧ (∃i. JarContributesInterceptor(m,j,i)) ∧ ¬(∃c. JarContributes(m,j,c)) ∧ Starts(m) → ¬AbortsForNoCapability(m,j)
prod.G7.gloss  A JAR that contributes interceptors and no capability gives startup no reason to abort for its lack of a capability. The Goal says nothing about other reasons: prod.G4 still aborts a microlith whose supplied JARs contribute only interceptors and that has no remote capability.
prod.G7.origin  docs/business_use_cases.md "Given a JAR supplied to the microlith contributes interceptors and no capability, when the microlith starts, then startup does not abort because that JAR contributes no capability."
prod.G7.omits  none

prod.W1  Value: a misconfigured microlith fails fast at startup without accepting requests; capabilities become available or unavailable without half-initialized state; in-flight work gets the shutdown grace period when the microlith stops.
prod.W1.origin  docs/business_use_cases.md "so that a misconfigured microlith — one supplied neither a JAR that contributes a capability nor a remote capability, one supplied a JAR that contributes neither a capability nor an interceptor, one with duplicate capability names, or one with a capability that cannot be loaded or created — fails fast at startup without accepting requests; capabilities become available/unavailable without half-initialized state; and in-flight work is given the shutdown grace period to complete when the microlith stops."

prod.P1  [FOL]  ∀m. Starts(m) ∧ ((¬(∃j,c. JarSupplied(m,j) ∧ JarContributes(m,j,c)) ∧ ¬(∃c. RemoteSupplied(m,c))) ∨ (∃j. JarSupplied(m,j) ∧ ¬(∃c. JarContributes(m,j,c)) ∧ ¬(∃i. JarContributesInterceptor(m,j,i))) ∨ DuplicateNames(m) ∨ (∃c. CannotLoadOrCreate(m,c))) → Aborts(m) ∧ ¬AcceptsRequests(m)
prod.P1.gloss  A microlith misconfigured in any of the four listed ways aborts at startup and never accepts requests. "Fails fast" reads as: fails at startup, before accepting requests; it promises no latency.
prod.P1.origin  docs/business_use_cases.md "a misconfigured microlith — one supplied neither a JAR that contributes a capability nor a remote capability, one supplied a JAR that contributes neither a capability nor an interceptor, one with duplicate capability names, or one with a capability that cannot be loaded or created — fails fast at startup without accepting requests"

prod.P2  INEXPRESSIBLE  "capabilities become available/unavailable without half-initialized state"
prod.P2.gloss  The business signature has no state or time; a half-initialized state is an intermediate state, so no formula over the business signature names it.
prod.P2.origin  docs/business_use_cases.md "capabilities become available/unavailable without half-initialized state"

prod.P3  [FOL]  ∀m,x. Stops(m) ∧ InFlightAtStop(m,x) → GivenGrace(m,x)
prod.P3.gloss  When a microlith stops, each in-flight handler execution is given the shutdown grace period to complete.
prod.P3.origin  docs/business_use_cases.md "in-flight work is given the shutdown grace period to complete when the microlith stops"

prod.P4  UNSOURCED  "eliminate chatty calls"
prod.P4.gloss  Probe of the Compose use case Value, not a Goal; docs/business_use_cases.md gives no measure of when calls are chatty, so no business symbol for it has an origin.
prod.P4.origin  docs/business_use_cases.md "Compose a capability that is actually hosted by another microlith, transparently"; "eliminate chatty calls"
```

### Attach interceptors to capabilities by configuration

prod.K1 is its stakeholder. Each Goal has one microlith variable m; ψ_k(x) in prod.G18 is Goal k with m := x.

```text
prod.G8  [FOL]  ∀m,j,i. JarSupplied(m,j) ∧ JarContributesInterceptor(m,j,i) ∧ Starts(m) → AvailableUnder(m,i,iname(i))
prod.G8.gloss  When a microlith starts, each interceptor of each supplied JAR is available to its aspects configuration under its interceptor name. The Goal quantifies over every microlith, including one whose host application holds nothing for the interceptor; that carries "without any code, framework setup, or configuration … beyond the JAR's location".
prod.G8.origin  docs/business_use_cases.md "Given a microlith supplied a JAR that contributes interceptors, when the microlith starts, then each of those interceptors is available to the aspects configuration under its interceptor name, without any code, framework setup, or configuration for it in the host application beyond the JAR's location."
prod.G8.omits  none

prod.G9  [FOL]  ∀m,j,i,d. JarSupplied(m,j) ∧ JarContributesInterceptor(m,j,i) ∧ Carries(j,d) → ResolvesTo(m,i,d) ∧ (∀d'. OtherVersion(d',d) → ¬ResolvesTo(m,i,d')) ∧ (∀j',c. j' ≠ j ∧ JarSupplied(m,j') ∧ JarContributes(m,j',c) → ¬VisibleToCapability(m,d,c)) ∧ (∀j',i'. j' ≠ j ∧ JarSupplied(m,j') ∧ JarContributesInterceptor(m,j',i') → ¬VisibleToInterceptor(m,d,i')) ∧ (∀j',d'. j' ≠ j ∧ JarSupplied(m,j') ∧ Carries(j',d') → ¬VisibleToInterceptor(m,d',i))
prod.G9.gloss  An interceptor uses the dependencies its JAR carries and no other version of them; they are invisible to the capabilities and interceptors of every other supplied JAR, whose dependencies are invisible to it. The quantification over every microlith carries "even where the host application or another JAR has other versions of them".
prod.G9.origin  docs/business_use_cases.md "Given a JAR that contributes interceptors and carries its own dependencies, when a microlith hosts it alongside other JARs, then its interceptors use the dependencies it carries, even where the host application or another JAR has other versions of them; its dependencies are not visible to the capabilities and interceptors of other JARs, and theirs are not visible to its interceptors."
prod.G9.omits  "alongside other JARs": the formula does not require another JAR; without one, its isolation conjuncts hold vacuously

prod.G10  [FOL]  ∀m,c,k. Hosts(m,c) ∧ Invokes(m,k,c) ∧ (OverHttp(k) ∨ ByHostedCapability(m,k)) → (∀p. FirstMatching(m,p,c) → ∀i. Applies(m,i,k) ↔ AspectInterceptor(m,p,i)) ∧ (¬(∃p. AspectAt(m,p) ∧ Matches(m,p,c)) → ∀i. ¬Applies(m,i,k)) ∧ (∀i. ActsOn(m,i,k) → Applies(m,i,k))
prod.G10.gloss  The interceptors that apply to an invocation of a hosted capability, whose event is received over HTTP or dispatched by another hosted capability, are exactly those listed by the first aspect, in declared order, whose pattern matches the capability's whole name; none apply when no aspect's pattern matches it. Only interceptors that apply act on the invocation.
prod.G10.origin  docs/business_use_cases.md "Given a capability the microlith hosts, when it is invoked by an event received over HTTP or dispatched to it by another hosted capability, then the interceptors that apply to that invocation are exactly those listed by the first aspect, in declared order, whose capability-name pattern matches the capability's whole name; when no aspect's capability-name pattern matches its whole name, no interceptor applies to that invocation. Only the interceptors that apply to that invocation act on it."
prod.G10.omits  none

prod.G11  [FOL]  ∀m,c,f,i. RemoteSupplied(m,c) ∧ Forwards(m,f,c) ∧ HasInterceptor(m,i) → ¬ActsOnForwarded(m,i,f)
prod.G11.gloss  No interceptor of a microlith acts on an event it forwards to a remote capability, or on its result. The antecedent names no aspect, which carries "whether or not an aspect's capability-name pattern matches".
prod.G11.origin  docs/business_use_cases.md "Given a remote capability, when the microlith forwards an event to it, then no interceptor of the forwarding microlith acts on the forwarded event or on its result, whether or not an aspect's capability-name pattern matches the remote capability's name."
prod.G11.omits  none

prod.G12  [FOL]  ∀m,c,k,p. ConfigEditedOnly(m) ∧ Starts(m) ∧ Hosts(m,c) ∧ Invokes(m,k,c) ∧ FirstMatching(m,p,c) → ∀i. Applies(m,i,k) ↔ AspectInterceptor(m,p,i)
prod.G12.gloss  After an edit of the aspects configuration alone, the interceptors that apply to each invocation of a hosted capability are those listed by the first aspect of the edited configuration whose pattern matches the capability's whole name.
prod.G12.origin  docs/business_use_cases.md "Given a microlith whose aspects configuration was edited and nothing else was changed (no Java code, no JAR, and no host application), when the microlith starts, then the interceptors that apply to each invocation of a hosted capability are those listed by the first aspect, in declared order, of the edited aspects configuration whose capability-name pattern matches the capability's whole name."
prod.G12.omits  none

prod.G13  [FOL]  ∀m,c,p,k. Hosts(m,c) ∧ FirstMatching(m,p,c) ∧ Invokes(m,k,c) → (∀i. AspectInterceptor(m,p,i) → (ActsOn(m,i,k) ↔ ¬∃i0. AspectInterceptor(m,p,i0) ∧ ListedBefore(m,p,iname(i0),iname(i)) ∧ (Ends(m,i0,k) ∨ FailsOnEvent(m,i0,k)))) ∧ (∀i1,i2. AspectInterceptor(m,p,i1) ∧ AspectInterceptor(m,p,i2) ∧ ListedBefore(m,p,iname(i1),iname(i2)) ∧ ActsOn(m,i1,k) ∧ ActsOn(m,i2,k) → EventBefore(m,k,i1,i2) ∧ ResultBefore(m,k,i2,i1)) ∧ ((∃i. AspectInterceptor(m,p,i) ∧ (Ends(m,i,k) ∨ FailsOnEvent(m,i,k))) → ¬CapabilityActs(m,k)) ∧ (∀i',i. NextOuter(m,p,k,i',i) → reaching(m,k,i') = returns(m,k,i))
prod.G13.gloss  The interceptors listed by the first matching aspect act on an invocation in listed order: one listed earlier acts on the event earlier and on the result later. Each acts on one result, the one the next interceptor listed after it passes outward; so the result an ending interceptor returns reaches the interceptors listed before it as it reaches each of them. An interceptor that ends the invocation without passing the event on, or fails while acting on the event, stops every interceptor listed after it, and the capability, from acting on it.
prod.G13.origin  docs/business_use_cases.md "Given a capability the microlith hosts, and the first aspect, in declared order, whose capability-name pattern matches its whole name lists interceptors, when the capability is invoked, then those interceptors act on the invocation in listed order: the first listed acts first on the event and last on the result, and each acts on the result as it reaches it. If one of them ends the invocation without passing the event on, neither the interceptors listed after it nor the capability acts on that invocation, and the result it returns is the result that the interceptors listed before it act on, as it reaches each of them. If one of them fails while acting on the event, neither the interceptors listed after it nor the capability acts on that invocation."
prod.G13.omits  none

prod.G14  [FOL]  ∀m,i1,i2. HasInterceptor(m,i1) ∧ HasInterceptor(m,i2) ∧ i1 ≠ i2 ∧ iname(i1) = iname(i2) ∧ Starts(m) → Aborts(m) ∧ AbortNames(m,iname(i1)) ∧ Exits(m) ∧ ¬AcceptsRequests(m)
prod.G14.gloss  A microlith with two contributed interceptors of one interceptor name aborts at startup naming it, and exits without accepting requests.
prod.G14.origin  docs/business_use_cases.md "Given two contributed interceptors have the same interceptor name, when the microlith starts, then startup aborts with a message naming that interceptor name, and the process exits without accepting requests."
prod.G14.omits  none

prod.G15  [FOL]  ∀m,p,n. AspectAt(m,p) ∧ Lists(m,p,n) ∧ ¬(∃i. HasInterceptor(m,i) ∧ iname(i) = n) ∧ Starts(m) → Aborts(m) ∧ AbortNames(m,n) ∧ Exits(m) ∧ ¬AcceptsRequests(m)
prod.G15.gloss  A microlith with an aspect that lists an interceptor name no supplied JAR contributes aborts at startup naming it, and exits without accepting requests.
prod.G15.origin  docs/business_use_cases.md "Given an aspect lists an interceptor name that no supplied JAR contributes, when the microlith starts, then startup aborts with a message naming that interceptor name, and the process exits without accepting requests."
prod.G15.omits  none

prod.G16  [FOL]  ∀m,i. HasInterceptor(m,i) ∧ InterceptorCannotLoadOrCreate(m,i) ∧ Starts(m) → Aborts(m) ∧ AbortStatesReason(m) ∧ Exits(m) ∧ ¬AcceptsRequests(m)
prod.G16.gloss  A microlith with a contributed interceptor that cannot be loaded or created aborts at startup stating the reason, and exits without accepting requests.
prod.G16.origin  docs/business_use_cases.md "Given a supplied JAR contributes an interceptor that cannot be loaded or created, when the microlith starts, then startup aborts with a message stating the reason, and the process exits without accepting requests."
prod.G16.omits  none

prod.G17  [FOL]  ∀m,i. HasInterceptor(m,i) ∧ ¬(∃p. AspectAt(m,p) ∧ Lists(m,p,iname(i))) ∧ Starts(m) → WarnsNaming(m,iname(i)) ∧ ¬AbortsForUnlisted(m,i)
prod.G17.gloss  A contributed interceptor that no aspect lists is reported by a warning naming its interceptor name, and gives startup no reason to abort for being unlisted. The Goal says nothing about other reasons.
prod.G17.origin  docs/business_use_cases.md "Given a supplied JAR contributes an interceptor that no aspect lists, when the microlith starts, then a warning naming its interceptor name is reported, and startup does not abort because no aspect lists it."
prod.G17.omits  none

prod.G18  [FOL]  ∀m,m'. SameJarsAndConfig(m,m') ∧ DropwizardBased(m) ∧ SpringBased(m') → ⋀_{k ∈ {8..17, 19..24}} (ψ_k(m) ∧ ψ_k(m'))
prod.G18.gloss  Scheme reading: each of prod.G8–prod.G17 and prod.G19–prod.G24 holds at a Dropwizard-based and at a Spring-based microlith that host the same JARs and aspects configuration. Those Goals quantify over every microlith, so they entail this Goal; it adds the duty of evidence at both hosts.
prod.G18.origin  docs/business_use_cases.md "Given the same unmodified JARs and the same aspects configuration, when they are hosted by a Dropwizard-based or by a Spring-based microlith, then each criterion above holds in both."
prod.G18.omits  none

prod.G19  [FOL]  ∀m,c,k,p,i. Hosts(m,c) ∧ Invokes(m,k,c) ∧ FirstMatching(m,p,c) ∧ CapabilityActs(m,k) ∧ Innermost(m,p,k,i) → reaching(m,k,i) = capabilityResult(m,k)
prod.G19.gloss  When the capability acts on an invocation, its result, a success or a failure, is the result that reaches the first interceptor to act on the result; by the chain of prod.G13 it reaches each acting interceptor as passed on by the ones after it. "Those interceptors" are read as those of the first matching aspect, as in prod.G20.
prod.G19.origin  docs/business_use_cases.md "Given interceptors that act on an invocation of a hosted capability, when the capability acts on it, then the capability's result, a success or a failure, is the result those interceptors act on, as it reaches each of them."
prod.G19.omits  none

prod.G20  [FOL]  ∀m,c,k,p,i. Hosts(m,c) ∧ Invokes(m,k,c) ∧ FirstMatching(m,p,c) ∧ AspectInterceptor(m,p,i) ∧ ActsOn(m,i,k) ∧ InterceptorFails(m,i,k) → TreatedAsCapabilityFailure(m,k) ∧ returns(m,k,i) = failureOf(m,k,i) ∧ (∀i'. NextOuter(m,p,k,i',i) → reaching(m,k,i') = failureOf(m,k,i))
prod.G20.gloss  The failure of an acting interceptor is treated as a capability failure would be: it is the result the interceptor passes outward, so it reaches the nearest interceptor listed before it, and the others as it reaches each of them (prod.G13). "Listed before" is read in the first matching aspect, whose interceptors act by prod.G13.
prod.G20.origin  docs/business_use_cases.md "Given interceptors that act on an invocation of a hosted capability, when one of them fails, then that failure is treated as a capability failure would be: it is the result that the interceptors listed before it act on, as it reaches each of them."
prod.G20.omits  none

prod.G21  [FOL]  ∀m. ¬ConfigSupplied(m) ∧ Starts(m) → ¬AbortsForNoConfig(m) ∧ ¬(∃p. AspectAt(m,p))
prod.G21.gloss  A microlith supplied no aspects configuration gives startup no reason to abort for that, and has no aspect. Every other Goal reads the aspects configuration through AspectAt, so having no aspect is behaving as if supplied a configuration with no aspect.
prod.G21.origin  docs/business_use_cases.md "Given a microlith supplied no aspects configuration, when the microlith starts, then startup does not abort because no aspects configuration is supplied, and the microlith behaves as if supplied an aspects configuration with no aspect."
prod.G21.omits  none

prod.G22  [FOL]  ∀m. (ConfigUnreadable(m) ∨ ConfigMalformed(m) ∨ HasInvalidPattern(m)) ∧ Starts(m) → Aborts(m) ∧ AbortStatesReason(m) ∧ Exits(m) ∧ ¬AcceptsRequests(m)
prod.G22.gloss  A microlith whose aspects configuration cannot be read, is malformed or has an invalid capability-name pattern aborts at startup stating the reason, and exits without accepting requests.
prod.G22.origin  docs/business_use_cases.md "Given an aspects configuration that cannot be read, is malformed, or has an invalid capability-name pattern, when the microlith starts, then startup aborts with a message stating the reason, and the process exits without accepting requests."
prod.G22.omits  none

prod.G23  [FOL]  ∀m,p,n. AspectAt(m,p) ∧ ListsTwice(m,p,n) ∧ Starts(m) → Aborts(m) ∧ AbortNames(m,n) ∧ Exits(m) ∧ ¬AcceptsRequests(m)
prod.G23.gloss  A microlith with an aspect that lists one interceptor name twice aborts at startup naming it, and exits without accepting requests.
prod.G23.origin  docs/business_use_cases.md "Given an aspect lists the same interceptor name twice, when the microlith starts, then startup aborts with a message naming that interceptor name, and the process exits without accepting requests."
prod.G23.omits  none

prod.G24  [FOL]  ∀m,c,k,p,i. Hosts(m,c) ∧ Invokes(m,k,c) ∧ FirstMatching(m,p,c) ∧ AspectInterceptor(m,p,i) ∧ Replaces(m,i,k) → (∀i'. NextOuter(m,p,k,i',i) → reaching(m,k,i') = returns(m,k,i)) ∧ CallerGetsInterceptedResult(m,k)
prod.G24.gloss  When an acting interceptor replaces the result it acts on, a failure or a success, the replacement reaches the nearest interceptor listed before it, and the others as it reaches each of them (prod.G13); the caller receives the result as the intercepted capability returns it. "Listed before" is read in the first matching aspect, as in prod.G20.
prod.G24.origin  docs/business_use_cases.md "Given interceptors that act on an invocation of a hosted capability, when one of them replaces the result it acts on, a failure or a success, then the replacement is the result that the interceptors listed before it act on, as it reaches each of them, and the caller receives the result as the intercepted capability returns it."
prod.G24.omits  none

prod.W2  Value: interceptors become available by supplying their JAR; the aspects configuration chooses which hosted capabilities they apply to and in which order, and once supplied an edit of it alone changes that choice at the next startup; they apply alike whether the event arrives over HTTP or from a hosted caller, never to forwarding; they use their own JAR's isolated dependencies; an unreadable, malformed or invalid aspects configuration, a duplicate, unknown or twice-listed interceptor name, or an unloadable interceptor fails startup fast; an unlisted interceptor is reported.
prod.W2.origin  docs/business_use_cases.md "so that I can make interceptors available by supplying their JAR alone, and choose which hosted capabilities they apply to, and in which order, through the aspects configuration. Once an aspects configuration is supplied, editing it alone changes that choice at the next startup, with no change to Java code, to any JAR, or to the host application. Interceptors apply to a hosted capability whether its event arrives over HTTP or is dispatched to it by another hosted capability, so its interceptors do not depend on where its caller runs. Forwarding an event to a remote capability applies none of them. Interceptors use the dependencies their JAR carries, isolated from those of other JARs. Startup fails fast without accepting requests when the aspects configuration cannot be read, is malformed, or has an invalid capability-name pattern; when two interceptors share an interceptor name; when an aspect lists an unknown interceptor name or lists one twice; or when an interceptor cannot be loaded or created. An interceptor that no aspect lists is reported."

prod.P5  [FOL]  ∀m,j,i. JarSupplied(m,j) ∧ JarContributesInterceptor(m,j,i) ∧ Starts(m) → AvailableUnder(m,i,iname(i))
prod.P5.gloss  Supplying a JAR makes its interceptors available under their names when the microlith starts.
prod.P5.origin  docs/business_use_cases.md "make interceptors available by supplying their JAR alone"

prod.P6  [FOL]  ∀m,c,k. Hosts(m,c) ∧ Invokes(m,k,c) ∧ (OverHttp(k) ∨ ByHostedCapability(m,k)) → (∀p. FirstMatching(m,p,c) → (∀i. Applies(m,i,k) ↔ AspectInterceptor(m,p,i)) ∧ (∀i1,i2. AspectInterceptor(m,p,i1) ∧ AspectInterceptor(m,p,i2) ∧ ListedBefore(m,p,iname(i1),iname(i2)) ∧ ActsOn(m,i1,k) ∧ ActsOn(m,i2,k) → EventBefore(m,k,i1,i2) ∧ ResultBefore(m,k,i2,i1))) ∧ (¬(∃p. AspectAt(m,p) ∧ Matches(m,p,c)) → ∀i. ¬Applies(m,i,k)) ∧ (∀i. ActsOn(m,i,k) → Applies(m,i,k))
prod.P6.gloss  The aspects configuration decides which interceptors apply to each hosted capability, only those act, and in which order they act. The invocations are those whose event is received over HTTP or dispatched by another hosted capability, the two the Value names.
prod.P6.origin  docs/business_use_cases.md "choose which hosted capabilities they apply to, and in which order, through the aspects configuration"

prod.P7  [FOL]  ∀m,c,k1,k2,i. Hosts(m,c) ∧ Invokes(m,k1,c) ∧ Invokes(m,k2,c) ∧ (OverHttp(k1) ∨ ByHostedCapability(m,k1)) ∧ (OverHttp(k2) ∨ ByHostedCapability(m,k2)) → (Applies(m,i,k1) ↔ Applies(m,i,k2))
prod.P7.gloss  Two invocations of one hosted capability get the same interceptors, whether each event is received over HTTP or dispatched by another hosted capability.
prod.P7.origin  docs/business_use_cases.md "Interceptors apply to a hosted capability whether its event arrives over HTTP or is dispatched to it by another hosted capability, so its interceptors do not depend on where its caller runs."

prod.P8  [FOL]  ∀m,c,f,i. RemoteSupplied(m,c) ∧ Forwards(m,f,c) ∧ HasInterceptor(m,i) → ¬ActsOnForwarded(m,i,f)
prod.P8.gloss  No interceptor of a microlith acts on a forwarding to a remote capability. A forwarding is not an invocation (prod.V73), so "applies none" reads as "none acts on it".
prod.P8.origin  docs/business_use_cases.md "Forwarding an event to a remote capability applies none of them."

prod.P9  [FOL]  ∀m,j,i,d. JarSupplied(m,j) ∧ JarContributesInterceptor(m,j,i) ∧ Carries(j,d) → ResolvesTo(m,i,d) ∧ (∀d'. OtherVersion(d',d) → ¬ResolvesTo(m,i,d')) ∧ (∀j',c. j' ≠ j ∧ JarSupplied(m,j') ∧ JarContributes(m,j',c) → ¬VisibleToCapability(m,d,c)) ∧ (∀j',i'. j' ≠ j ∧ JarSupplied(m,j') ∧ JarContributesInterceptor(m,j',i') → ¬VisibleToInterceptor(m,d,i')) ∧ (∀j',d'. j' ≠ j ∧ JarSupplied(m,j') ∧ Carries(j',d') → ¬VisibleToInterceptor(m,d',i))
prod.P9.gloss  Interceptors use their own JAR's dependencies, isolated from the other JARs in both directions.
prod.P9.origin  docs/business_use_cases.md "Interceptors use the dependencies their JAR carries, isolated from those of other JARs."

prod.P10  [FOL]  ∀m. Starts(m) ∧ (ConfigUnreadable(m) ∨ ConfigMalformed(m) ∨ HasInvalidPattern(m) ∨ (∃i1,i2. HasInterceptor(m,i1) ∧ HasInterceptor(m,i2) ∧ i1 ≠ i2 ∧ iname(i1) = iname(i2)) ∨ (∃p,n. AspectAt(m,p) ∧ Lists(m,p,n) ∧ ¬∃i. HasInterceptor(m,i) ∧ iname(i) = n) ∨ (∃p,n. AspectAt(m,p) ∧ ListsTwice(m,p,n)) ∨ (∃i. HasInterceptor(m,i) ∧ InterceptorCannotLoadOrCreate(m,i))) → Aborts(m) ∧ ¬AcceptsRequests(m)
prod.P10.gloss  Each listed aspects-configuration or interceptor fault aborts startup before any request is accepted. "Fails fast" reads as in prod.P1.
prod.P10.origin  docs/business_use_cases.md "Startup fails fast without accepting requests when the aspects configuration cannot be read, is malformed, or has an invalid capability-name pattern; when two interceptors share an interceptor name; when an aspect lists an unknown interceptor name or lists one twice; or when an interceptor cannot be loaded or created."

prod.P11  [FOL]  ∀m,i. HasInterceptor(m,i) ∧ ¬(∃p. AspectAt(m,p) ∧ Lists(m,p,iname(i))) ∧ Starts(m) → WarnsNaming(m,iname(i))
prod.P11.gloss  An interceptor that no aspect lists is reported, by its interceptor name, when the microlith starts.
prod.P11.origin  docs/business_use_cases.md "An interceptor that no aspect lists is reported."

prod.P12  [FOL]  ∀m,c,k,p. ConfigSupplied(m) ∧ ConfigEditedOnly(m) ∧ Starts(m) ∧ Hosts(m,c) ∧ Invokes(m,k,c) ∧ FirstMatching(m,p,c) → ∀i. Applies(m,i,k) ↔ AspectInterceptor(m,p,i)
prod.P12.gloss  Once an aspects configuration is supplied, an edit of it alone decides the interceptors that apply from the next startup on.
prod.P12.origin  docs/business_use_cases.md "Once an aspects configuration is supplied, editing it alone changes that choice at the next startup, with no change to Java code, to any JAR, or to the host application."
```
