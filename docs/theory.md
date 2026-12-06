# io.eventbob.parent Theory

Mechanical checks: `python3 scripts/check_theory.py <repo-root>`.

ASCII fallback for the formula symbols of every theory.md:

| Symbol | ASCII | Symbol | ASCII | Symbol | ASCII |
|---|---|---|---|---|---|
| `∀` | `forall` | `∃` | `exists` | `¬` | `~` |
| `∧` | `&` | `∨` | `\|` | `→` | `->` |
| `↔` | `<->` | `≠` | `!=` | `⊆` | `<=` |
| `×` | `x` | `⊥` | `false` | `≡` | `==` |
| `↦` | `\|->` | `⊨` | `\|=` | `∪` | `\/` |
| `∖` | `\` | `⋀` | `AND` | `ℕ` | `Nat` |
| `∈` | `in` | `R⁺` | `R+` (transitive closure) | `R*` | `R*` (reflexive-transitive closure) |
| `P[m]` | `P[m]` | `–` | `..` (ID range) | `;` | `;` (sequential composition) |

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
prod.U1  core: io.eventbob.core/docs/theory.md, Export core.X1–core.X18, under the Mappings of §7
prod.U1.origin  pom.xml <module> io.eventbob.core
prod.U2  dw: io.eventbob.dropwizard/docs/theory.md, Export dw.X1–dw.X20 and dw.X23–dw.X25; dw.X21 under [HS1] only; dw.X22 under [HS2] only; under the Mappings of §7
prod.U2.origin  pom.xml <module> io.eventbob.dropwizard
prod.U3  accp: io.eventbob.acceptance.parent/docs/theory.md, Export accp.X1–accp.X4, the pass-through of its members' Exports; accp.X4, which is acc.X1–acc.X2, [evidence-only]; under the Mappings of §7
prod.U3.gloss  The root <modules> lists the aggregator io.eventbob.acceptance.parent, whose theory accp passes through the Exports of io.eventbob.acceptance and of the acceptance fixtures. The product reads acc.X1–acc.X2 as evidence only, as accp does. A <parent> link is not an import.
prod.U3.origin  pom.xml <module> io.eventbob.acceptance.parent
prod.U4  ex: io.eventbob.example/docs/theory.md, Export ex.X1–ex.X7, the pass-through of its members' Exports, under the Mappings of §7
prod.U4.origin  pom.xml <module> io.eventbob.example
prod.U5  spring: io.eventbob.spring/docs/theory.md, Export spring.X1–spring.X17 and spring.X20–spring.X22; spring.X18 under [HS1] only; spring.X19 under [HS2] only; under the Mappings of §7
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
prod.V17.gloss  b is an error event for e: the wire form of an error envelope built from e, or of the error callback's output for e
prod.V17.origin  docs/architecture.md §2 "if no handler is registered for the target then an error event is returned"; "the error callback is applied and the error event is returned"
prod.V18  def ∀m,e,b. HandlerResult(m,e,b) ↔ ∃s,r. b = wire(r) ∧ Routes[m](s,e,r) ∧ ¬Fails[m](s,e)
prod.V18.gloss  b is the wire form of the handler result for e
prod.V18.origin  docs/architecture.md §2 "the handler result is serialised to wire format and returned in the HTTP response"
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
prod.V24  sort CapabilitiesJar
prod.V24.gloss  a capabilities JAR
prod.V24.origin  docs/business_use_cases.md "a capabilities JAR supplied to the microlith contributes no capability"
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
prod.V35  pred JarSupplied ⊆ Microlith × CapabilitiesJar
prod.V35.gloss  capabilities JAR j is supplied to microlith m
prod.V35.origin  docs/business_use_cases.md "the microlith is supplied no capabilities JAR and no remote capability"; "a capabilities JAR supplied to the microlith"
prod.V36  pred RemoteSupplied ⊆ Microlith × Capability
prod.V36.gloss  capability c is supplied to microlith m as a remote capability
prod.V36.origin  docs/business_use_cases.md "the microlith is supplied no capabilities JAR and no remote capability"
prod.V37  pred JarContributes ⊆ Microlith × CapabilitiesJar × Capability
prod.V37.gloss  in microlith m, capabilities JAR j contributes capability c
prod.V37.origin  docs/business_use_cases.md "contributes no capability"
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
prod.A12.gloss  Every capabilities JAR module depends on io.eventbob.core.
prod.A12.origin  docs/domain_spec.md §5 "infrastructure modules and capabilities JARs depend on core"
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
prod.A16.gloss  No application module depends on a capabilities JAR module.
prod.A16.origin  docs/architecture.md §5 "They never compile against a capabilities JAR"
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
prod.A21.origin  docs/architecture.md §4 "Use Case: Bootstrap Microlith" → LoadHandlers (prod.V19) and core.T7 within dw.T1–dw.T6; "Use Case: Process Inbound Event" → core.T4, core.T5, core.T3, dw.T7; "Use Case: Forward Event to Remote Capability" → core.T4, core.T5 for a target registered to an adapterOf image; "Use Case: Dispatch Between Local Capabilities" → DispatchEvent (prod.V20); "Use Case: Shut Down Microlith" → ShutdownMicrolith (core.T6) within dw.T8; at a Spring-hosted m the same use cases → spring.T1–spring.T5, spring.T6 and spring.T7 in place of dw.T1–dw.T6, dw.T7 and dw.T8
```

## 5. Observations

[ground] fixes its states as constants; it may quantify over any sort except State. [∀ code-read] starts with ∀.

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
prod.M1  core: indexed import; for each microlith m, each func, pred, def, Step and composite of core.X2–core.X6 has the image P[m] (prod.V13); the sorts of core.X1 are shared; at a Dropwizard-hosted m, quantifiers over Jar are relativized to SuppliedJar[m] as in dw.M2, and at a Spring-hosted m as in spring.M2
prod.M2  core sentences core.X7–core.X18 ↦ ∀m. φ[m]
prod.M3  core Declares and the product version: ∀m,c,n. Declares[m](c,n) ↔ ∃v. DeclaresVersion(m,c,n,v) (prod.V48, prod.V49); core exports no version symbol (core.X1–core.X6), so a core declaration is a versioned declaration without its version; core unmapped: none
prod.M4  dw: indexed import as in prod.M1 for the symbols of dw.X2–dw.X7; shared, not indexed: the sorts of dw.X1, the consts healthcheck, EventBobBundle and Managed, and the pred Implements, which denote code constants common to every Dropwizard-hosted microlith
prod.M5  dw sentences dw.X8–dw.X20 and dw.X23–dw.X25 ↦ ∀m. DwHosted(m) → φ[m]; dw.X21 likewise under [HS1] only; dw.X22 likewise under [HS2] only
prod.M6  dw unmapped: none
prod.M7  acc, through accp: each const M_k of acc.X1–acc.X2 ↦ the Microlith constant M_k, with HostedBy(M_k,a) for the host module a of its run: a = mDwEcho for M_boot, M_health, M_invert, M_echoUpper, M_decoy404, M_decoy500, M_decoyUnreachable, M_decoyDelayed and M_stop; a = mAccBrokenDw for M_capFail, M_unloadable, M_dup, M_noCaps, M_emptyJar and M_slow; a = mSpringEcho for M_boot_sp, M_health_sp, M_invert_sp, M_echoUpper_sp, M_decoy404_sp, M_decoy500_sp, M_decoyUnreachable_sp, M_decoyDelayed_sp and M_stop_sp; a = mAccBrokenSpring for M_capFail_sp, M_unloadable_sp, M_dup_sp, M_noCaps_sp, M_emptyJar_sp and M_slow_sp; an acc Observation M_k ⊨ φ ↦ φ[M_k]; acc unmapped: none
prod.M7.gloss  Each run starts the application that its acceptance image names (acc.V1–acc.V30 origins). In a run beside an upper or decoy upper process, M_k is the structure of the echo application, which receives the requests. DwHosted(M_k) follows by prod.V12 from prod.O10 or prod.O22; SpringHosted(M_k) follows by prod.V50 from prod.O11 or prod.O23. The sentences of the dwecho and specho theories stay unmapped (prod.M42); the broken runs meet their brdw and brsp structures by prod.M43.
prod.M8  dw ≡ spring, interchangeable pairs, matched by ubiquitous-language term: remote capability declaration: RemoteCapability, remoteName, SuppliedRemote, DuplicateRemote; handler source: Source, sourceOf, jarSource, Offers, DuplicateAcrossSources; Remote Handler Adapter and Remote Loader: adapterOf; Wiring Configuration: SuppliedJar, Merged, RouterBuilt, AssemblyAborted, JarsLoaded, RegisterHealthcheck, RegisterJarCapabilities, RegisterRemoteCapabilities, BuildRouter; Healthcheck Capability: healthcheck, hc; Inbound Endpoint: HttpReplied; ShutdownLibrary: StopLibrary; sentences dw.X8–dw.X16 ↔ spring.X8–spring.X16, dw.X19 ↔ spring.X17, dw.X21 ↔ spring.X18 [HS1], dw.X22 ↔ spring.X19 [HS2], dw.X24 ↔ spring.X21, dw.X25 ↔ spring.X22
prod.M8.gloss  docs/domain_spec.md §3 names one HTTP Integration context with two interchangeable realizations. A pair is one symbol, read in the theory of m's host (prod.V13); each Step keeps its own host's fluents in its frame. Wire Transfer Object and Handling Failure name no dw or spring Export symbol. Pairs with different content are in prod.M35, symbols without a twin in prod.M36. A failed Mapping is a parity finding, not a split context.
prod.M8.origin  docs/domain_spec.md §3 "two interchangeable technology realizations, Spring and Dropwizard"
```

### Bridge definitions (business signature ↔ structure signature)

```text
prod.M9  bridge  sort Capability ↦ Name
prod.M9.gloss  A business AC names a capability by its name; the spec identity of a capability is its name and version (prod.V49, related to Declares by prod.M3).
prod.M9.origin  docs/architecture.md §4 "Use Case: Bootstrap Microlith"; "duplicate capability names across sources, including the healthcheck"
prod.M10  bridge  sort CapabilitiesJar ↦ Jar
prod.M10.gloss  A business capabilities JAR is a core capabilities JAR.
prod.M10.origin  docs/architecture.md §4 "Use Case: Bootstrap Microlith"; "capabilities JARs are loaded and their capabilities created"
prod.M11  bridge  sort Execution ↦ Event
prod.M11.gloss  A handler execution is identified by the event it executes.
prod.M11.origin  docs/architecture.md §4 "Use Case: Shut Down Microlith"; "the host closes the router, which awaits in-flight handler executions"
prod.M12  bridge  Healthcheck = healthcheck
prod.M12.gloss  The business healthcheck is the healthcheck capability name of dw and of spring, one symbol under prod.M8.
prod.M12.origin  docs/architecture.md §4 "Use Case: Bootstrap Microlith"; "the healthcheck is registered"
prod.M13  bridge  ∀m. DwHosted(m) → (Starts(m) ↔ ∃s,s'. StepDw[m](s,s') ∧ FreshStart(m,s))
prod.M13.gloss  A Dropwizard-hosted microlith starts when its startup begins: a dw transition leaves a fresh state (prod.V47). The bridge names no outcome and does not state that startup terminates.
prod.M13.origin  docs/architecture.md §4 "Use Case: Bootstrap Microlith"; "The process starts"
prod.M14  bridge  ∀m. DwHosted(m) → (SourcesAvailable(m) ↔ ∃x. Supplied[m](x))
prod.M14.gloss  The handler sources of a Dropwizard-hosted microlith are available when at least one is supplied.
prod.M14.origin  docs/architecture.md §4 "Use Case: Bootstrap Microlith"; "Scenario: all sources available then the framework runtime initialises"
prod.M15  bridge  ∀m,x,c. Hosted(m) → (SourceDeclares(m,x,c) ↔ Offers[m](x,c))
prod.M15.gloss  A handler source declares a capability when it contributes that capability name; x is read by the [HS1] or [HS2] block.
prod.M15.origin  docs/architecture.md §4 "Use Case: Bootstrap Microlith"; "duplicate capability names across sources, including the healthcheck"
prod.M16  bridge  ∀m,c. DwHosted(m) → (Serves(m,c) ↔ ∃s,h. ServerStarted[m](s) ∧ Registered[m](s,c,h))
prod.M16.gloss  A capability is available when the server has started and the router holds a handler under its name.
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
prod.M20.gloss  A capabilities JAR is supplied when it is among the capabilities JAR locations given to the wiring configuration.
prod.M20.origin  docs/architecture.md §4 "Use Case: Bootstrap Microlith"; "the microlith is supplied no capabilities JAR and no remote capability then startup aborts"
prod.M21  bridge  ∀m,c. Hosted(m) → (RemoteSupplied(m,c) ↔ ∃rc. SuppliedRemote[m](rc) ∧ remoteName[m](rc) = c)
prod.M21.gloss  A capability is supplied as remote when a supplied remote capability declaration names it.
prod.M21.origin  docs/architecture.md §4 "Use Case: Bootstrap Microlith"; "the microlith is supplied no capabilities JAR and no remote capability then startup aborts"
prod.M22  bridge  ∀m,j,c. Hosted(m) → (JarContributes(m,j,c) ↔ ∃k. InJar[m](k,j) ∧ Declares[m](k,c))
prod.M22.gloss  A capabilities JAR contributes a capability when one of its classes declares that capability name.
prod.M22.origin  docs/architecture.md §4 "Use Case: Bootstrap Microlith"; "a supplied capabilities JAR contributes no capability then startup aborts"
prod.M23  bridge  ∀m. Hosted(m) → (DuplicateNames(m) ↔ DuplicateAcrossSources[m] ∨ DuplicateRemote[m] ∨ (∃x. Offers[m](x,healthcheck)) ∨ ∃c1,c2,j1,j2,n. SuppliedJar[m](j1) ∧ SuppliedJar[m](j2) ∧ InJar[m](c1,j1) ∧ InJar[m](c2,j2) ∧ (c1 ≠ c2 ∨ j1 ≠ j2) ∧ Declares[m](c1,n) ∧ Declares[m](c2,n))
prod.M23.gloss  Duplicate capability names: two handler sources contribute one name, two remote capability declarations carry one name, a handler source contributes the healthcheck name, or two supplied capabilities JAR classes declare one name.
prod.M23.origin  docs/architecture.md §4 "Use Case: Bootstrap Microlith"; "duplicate capability names across sources, including the healthcheck"; docs/business_use_cases.md "one with duplicate capability names"
prod.M24  bridge  ∀m. DwHosted(m) → (Running(m) ↔ ∃s. ServerStarted[m](s))
prod.M24.gloss  A Dropwizard-hosted microlith is running once its server has started.
prod.M24.origin  docs/architecture.md §4 "Use Case: Bootstrap Microlith"; "the server starts accepting requests"
prod.M25  bridge  ∀m. Hosted(m) → (StopSignal(m) ↔ ∃s,s'. StopLibrary[m](s,s'))
prod.M25.gloss  A hosted microlith receives a stop signal when its shutdown begins: the registered Managed instance is stopped (Dropwizard) or the context closes (Spring).
prod.M25.origin  docs/architecture.md §4 "Use Case: Shut Down Microlith"; "The process is stopped"
prod.M26  bridge  ∀m. Hosted(m) → (Stops(m) ↔ ∃s. RouterClosed[m](s) ∧ LoaderClosed[m](s))
prod.M26.gloss  A hosted microlith stops once the router and the capabilities JAR loader are closed.
prod.M26.origin  docs/architecture.md §4 "Use Case: Shut Down Microlith"; "the host then closes the capabilities JARs' class loaders"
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
prod.M30.gloss  A handler source is the capabilities JAR locations, or the whole list of remote capability declarations.
prod.M30.origin  docs/architecture.md §4 "Use Case: Bootstrap Microlith"; "duplicate capability names across sources, including the healthcheck"
```

### HS2 — each remote declaration is one handler source

```text
prod.M31  [HS2] bridge  sort HandlerSource ↦ Source, read at each Dropwizard-hosted m under dw.A18[m] and at each Spring-hosted m under spring.A15[m]
prod.M31.gloss  A handler source is the capabilities JAR locations, or one remote capability declaration.
prod.M31.origin  docs/architecture.md §4 "Use Case: Bootstrap Microlith"; "duplicate capability names across sources, including the healthcheck"
```

### Spring realization

```text
prod.M32  spring: indexed import as in prod.M1 for the symbols of spring.X2–spring.X7; shared, not indexed: the sorts of spring.X1 and the const healthcheck, which denote code constants common to every Spring-hosted microlith and are one symbol with their dw pairs under prod.M8
prod.M33  spring sentences spring.X8–spring.X17 and spring.X20–spring.X22 ↦ ∀m. SpringHosted(m) → φ[m]; spring.X18 likewise under [HS1] only; spring.X19 likewise under [HS2] only
prod.M34  spring unmapped: none
prod.M35  dw ≡ spring, pairs with different content: Supplied (dw.V21, spring.V16; supplied handler source: dw counts a null or empty argument as not supplied, spring an absent bean or an empty list); AbortAssembly (dw.T5 closes the loader inline only when a source is supplied; spring.T5 closes the loader bean on every failed startup); StepDw and StepSpring, and dw.X23 ↔ spring.X20 (dw adds StartServer); F_dw and KeepsDw, F_spring and KeepsSpring (dw adds ServerStarted); AssembleMicrolith, ReplyOverHttp and ProcessInboundHttpEvent (dw needs a started server, spring a built router)
prod.M36  dw ≡ spring, no twin: dw Type, EventBobBundle, Managed, Implements, ServerStarted and StartServer, and dw.X17, dw.X18 and dw.X20; spring: none
prod.M37  bridge  unbridged at a Spring-hosted m: Serves, AcceptsRequests and Running (prod.M16, prod.M17 and prod.M24 need ServerStarted, prod.M36)
prod.M37.gloss  These bridges keep the guard DwHosted(m); a bridge takes Hosted(m) only when each symbol on its right-hand side is an interchangeable pair of prod.M8 or a core symbol. prod.M13 and prod.M14 keep DwHosted(m) as well, since StepDw and Supplied differ in content (prod.M35); their Spring twins are prod.M38 and prod.M39.
prod.M37.origin  method: the widening rule for bridges over dw ≡ spring
prod.M38  bridge  ∀m. SpringHosted(m) → (Starts(m) ↔ ∃s,s'. StepSpring[m](s,s') ∧ SpringFreshStart(m,s))
prod.M38.gloss  A Spring-hosted microlith starts when its startup begins: a spring transition leaves a fresh state (prod.V52). The bridge names no outcome and does not state that startup terminates.
prod.M38.origin  docs/architecture.md §4 "Use Case: Bootstrap Microlith"; "The process starts"
prod.M39  bridge  ∀m. SpringHosted(m) → (SourcesAvailable(m) ↔ ∃x. Supplied[m](x))
prod.M39.gloss  The handler sources of a Spring-hosted microlith are available when at least one is supplied.
prod.M39.origin  docs/architecture.md §4 "Use Case: Bootstrap Microlith"; "Scenario: all sources available then the framework runtime initialises"; io.eventbob.spring/docs/architecture.md §1 "Each may be absent or empty, but at least one must be supplied"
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
prod.M43  accp: each run const of brdw.X1 ↦ the acc run of the same BrokenMode: M_brdDup ↦ M_dup, M_brdCapFail ↦ M_capFail, M_brdUnloadable ↦ M_unloadable, M_brdSlow ↦ M_slow, M_brdNoCaps ↦ M_noCaps, M_brdEmptyJar ↦ M_emptyJar; each run const of brsp.X1 ↦ its Spring twin: M_brsDup ↦ M_dup_sp, M_brsCapFail ↦ M_capFail_sp, M_brsUnloadable ↦ M_unloadable_sp, M_brsSlow ↦ M_slow_sp, M_brsNoCaps ↦ M_noCaps_sp, M_brsEmptyJar ↦ M_emptyJar_sp; a brdw or brsp Observation M ⊨ φ ↦ φ[M_k] for the image M_k of M; a brdw or brsp Observation without a run constant ↦ φ[M_k] at each of those M_k
prod.M43.gloss  Each acc broken run starts the broken application under one BrokenMode (origins of acc.V2–acc.V6, acc.V15, acc.V17–acc.V21 and acc.V30), and each brdw or brsp run constant names a run under that mode. Their Observations state only what the mode fixes, so they hold at the acc run.
prod.M44  accp: the Name constants nFailing, nSlow and nUnloadable of caps.X1 are shared and not indexed, as in prod.M40; the Jar and Class constants of brdw.X2, brsp.X2 and caps.X1 are indexed per structure, as in prod.M41
prod.M44.gloss  A path constant of brdw or brsp and a classifier JAR constant of caps are not identified: no Maven edge links the broken applications to io.eventbob.acceptance.capabilities.
prod.M45  accp unmapped: none
prod.M46  accp: acc.O39 ↦ φ[M_k] at each M_k with HostedBy(M_k,mAccBrokenDw); acc.O40 ↦ φ[M_k] at each M_k with HostedBy(M_k,mAccBrokenSpring) (prod.M7); each of caps.O1–caps.O10 ↦ φ[M_k] at each M_k with HostedBy(M_k,mAccBrokenDw) or HostedBy(M_k,mAccBrokenSpring)
prod.M46.gloss  acc.O39 and acc.O40 name no run: each broken image copies the classifier JARs of io.eventbob.acceptance.capabilities to the paths that brdw and brsp name. In each broken run, a path constant and the classifier JAR constant of one name thus denote one JAR; prod.M44 keeps them apart as symbols only. The caps Observations state the content of those JARs and the behaviour of their classes, so they hold in every broken run, whichever JARs its mode supplies.
```

## 8. Scenarios

```text
prod.S1  RouteEvent.begin[m1](s0,s1,e1) ; RouteEvent.begin[m3](t0,t1,e1) ; RouteEvent.end[m3](t1,t2,e1,r1) ; ReplyOverHttp[m3](t2,t3,e1,r1) ; RouteEvent.end[m1](s1,s2,e1,r1) ; ReplyOverHttp[m1](s2,s3,e1,r1)
prod.S1.gloss  Dropwizard-hosted m1 and m3, servers started in s0 and t0; m1 registers adapterOf[m1](rc1) under target(e1) and m3 hosts that capability locally; a client posts request q1 to m1 and the adapter posts request q3 to m3, with Decodes(q1,e1) and Decodes(q3,e1); Responds(m3,q3,wire(r1)) and Responds(m1,q1,wire(r1)).
prod.S2  RegisterHealthcheck[m2](s0,s1) ; ScanJarForHandlers[m2](s1,s2,j1) ; AbortStartup[m2](s2,s3) ; AbortAssembly[m2](s3,s4)
prod.S2.gloss  Dropwizard-hosted m2 is supplied JAR j1, whose discovered class c1 cannot be created; no server starts.
prod.S3  RouteEvent.begin[m1](s3,s4,e2) ; RouteEvent.begin[m1](s4,s5,e3) ; RouteEvent.end[m1](s5,s6,e3,r3) ; RouteEvent.end[m1](s6,s7,e2,r2) ; ReplyOverHttp[m1](s7,s8,e2,r2) ; StopLibrary[m1](s8,s9)
prod.S3.gloss  Continues prod.S1 in m1: the handler of e2 dispatches e3 to a local capability, DispatchEvent(m1,s4,s6,e2,e3,r3); the reply is sent; StopLibrary then closes the router and the capabilities JAR loader.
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
prod.G4  [FOL]  ∀m. ¬(∃j. JarSupplied(m,j)) ∧ ¬(∃c. RemoteSupplied(m,c)) ∧ Starts(m) → Aborts(m) ∧ Exits(m) ∧ ¬AcceptsRequests(m)
prod.G4.gloss  A microlith supplied no capabilities JAR and no remote capability aborts at startup and exits without accepting requests.
prod.G4.origin  docs/business_use_cases.md "Given the microlith is supplied no capabilities JAR and no remote capability, when the microlith starts, then startup aborts and the process exits without accepting requests."
prod.G4.omits  none
prod.G5  [FOL]  ∀m,j. JarSupplied(m,j) ∧ ¬(∃c. JarContributes(m,j,c)) ∧ Starts(m) → Aborts(m) ∧ Exits(m) ∧ ¬AcceptsRequests(m)
prod.G5.gloss  A microlith supplied a capabilities JAR that contributes no capability aborts at startup and exits without accepting requests.
prod.G5.origin  docs/business_use_cases.md "Given a capabilities JAR supplied to the microlith contributes no capability, when the microlith starts, then startup aborts and the process exits without accepting requests."
prod.G5.omits  none
prod.G6  [FOL]  ∀m. Running(m) ∧ StopSignal(m) → Stops(m) ∧ (∀x. InFlightAtStop(m,x) → GivenGrace(m,x))
prod.G6.gloss  A running microlith that receives a stop signal stops, and gives each in-flight handler execution the shutdown grace period to complete first.
prod.G6.origin  docs/business_use_cases.md "Given a running microlith, when it receives a stop signal, then in-flight handler executions are given the shutdown grace period to complete before the microlith stops."
prod.G6.omits  none
prod.W1  Value: a misconfigured microlith fails fast at startup without accepting requests; capabilities become available or unavailable without half-initialized state; in-flight work gets the shutdown grace period when the microlith stops.
prod.W1.origin  docs/business_use_cases.md "so that a misconfigured microlith — one supplied neither a capabilities JAR nor a remote capability, one supplied a capabilities JAR that contributes no capability, one with duplicate capability names, or one with a capability that cannot be loaded or created — fails fast at startup without accepting requests; capabilities become available/unavailable without half-initialized state; and in-flight work is given the shutdown grace period to complete when the microlith stops."
prod.P1  [FOL]  ∀m. Starts(m) ∧ ((¬(∃j. JarSupplied(m,j)) ∧ ¬(∃c. RemoteSupplied(m,c))) ∨ (∃j. JarSupplied(m,j) ∧ ¬∃c. JarContributes(m,j,c)) ∨ DuplicateNames(m) ∨ (∃c. CannotLoadOrCreate(m,c))) → Aborts(m) ∧ ¬AcceptsRequests(m)
prod.P1.gloss  A microlith misconfigured in any of the four listed ways aborts at startup and never accepts requests. "Fails fast" reads as: fails at startup, before accepting requests; it promises no latency.
prod.P1.origin  docs/business_use_cases.md "a misconfigured microlith — one supplied neither a capabilities JAR nor a remote capability, one supplied a capabilities JAR that contributes no capability, one with duplicate capability names, or one with a capability that cannot be loaded or created — fails fast at startup without accepting requests"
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
