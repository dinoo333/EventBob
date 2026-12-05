# io.eventbob.core Theory

## 0. Identity

```text
core.I1  artifactId = io.eventbob.core
core.I1.origin  io.eventbob.core/pom.xml <artifactId>
core.I2  packaging = jar
core.I2.origin  io.eventbob.core/pom.xml <packaging>
core.I3  kind = Event Routing Core context
core.I3.origin  io.eventbob.core/docs/domain_spec.md §3 "Context: Event Routing Core"
```

## 1. Imports

```text
core.U0  none
```

## 2. Signature

```text
core.V1  sort State
core.V1.gloss  a state of one microlith's loader and router
core.V1.origin  method: the sort over which §4 Transformations are stated
core.V2  sort Jar
core.V2.gloss  a capabilities JAR given to the loader
core.V2.origin  io.eventbob.core/docs/architecture.md §2 "loader receives JAR paths at construction"
core.V3  sort Class
core.V3.gloss  a Java type of a capabilities JAR, of this module, or of the JDK; a type as loaded from a given JAR is its own element
core.V3.origin  io.eventbob.core/docs/architecture.md §5 "no type in this module may import"
core.V4  sort Name
core.V4.gloss  a capability name
core.V4.origin  io.eventbob.core/docs/domain_spec.md §2 "the capability identifiers it can serve"
core.V5  sort Handler
core.V5.gloss  a handler instance
core.V5.origin  io.eventbob.core/docs/domain_spec.md §2 "construct a single handler instance"
core.V6  sort ClassLoader
core.V6.gloss  an isolated class loader
core.V6.origin  io.eventbob.core/docs/domain_spec.md §2 "A dedicated class loader created for a single capabilities JAR"
core.V7  sort Event
core.V7.gloss  a routing envelope
core.V7.origin  io.eventbob.core/docs/architecture.md §3 "an immutable message carrying source, target, metadata, parameters, and payload"
core.V8  func classOf : Handler → Class
core.V8.gloss  the class from which handler instance h was constructed
core.V8.origin  io.eventbob.core/docs/domain_spec.md §2 "construct a single handler instance from a discovered handler class"
core.V9  func target : Event → Name
core.V9.gloss  the target capability name of event e
core.V9.origin  io.eventbob.core/docs/architecture.md §2 "Matches an inbound event's target field against the registered capability map"
core.V10  pred InJar ⊆ Class × Jar
core.V10.gloss  class c is a class file of JAR j
core.V10.origin  io.eventbob.core/docs/domain_spec.md §2 "traverse all class files in a capabilities JAR"
core.V11  pred Declares ⊆ Class × Name
core.V11.gloss  class c carries a capability declaration naming n
core.V11.origin  io.eventbob.core/docs/domain_spec.md §2 "binds that class to one or more capability names"
core.V12  pred Loadable ⊆ Class
core.V12.gloss  class c can be loaded
core.V12.origin  io.eventbob.core/docs/domain_spec.md §5 "capability-annotated classes that cannot be loaded"
core.V13  pred Discovered ⊆ State × Class
core.V13.gloss  by state s, class c was found during JAR scanning, loaded, and confirmed to implement the handler contract
core.V13.origin  io.eventbob.core/docs/domain_spec.md §2 "a class carrying at least one capability declaration was found during capabilities JAR scanning"
core.V14  pred Instantiated ⊆ State × Handler
core.V14.gloss  by state s, the loader has constructed handler instance h
core.V14.origin  io.eventbob.core/docs/domain_spec.md §2 "discovered handler classes are instantiated exactly once"
core.V15  pred Bound ⊆ State × Name × Handler
core.V15.gloss  in state s, the loader's capability-to-handler registry maps name n to handler h
core.V15.origin  io.eventbob.core/docs/domain_spec.md §2 "a handler instance was successfully mapped to a capability name in the capability-to-handler registry"
core.V16  pred CreatedFor ⊆ State × ClassLoader × Jar
core.V16.gloss  by state s, isolated class loader l has been created for JAR j
core.V16.origin  io.eventbob.core/docs/domain_spec.md §2 "an isolated class loader was created for a capabilities JAR during loading"
core.V17  pred Sees ⊆ ClassLoader × Class
core.V17.gloss  class c is visible to class loader l
core.V17.origin  io.eventbob.core/docs/architecture.md §5 "no JAR sees another JAR's classes"
core.V18  pred Closed ⊆ State × ClassLoader
core.V18.gloss  in state s, isolated class loader l is closed
core.V18.origin  io.eventbob.core/docs/domain_spec.md §2 "stays open until the loader is closed"
core.V19  pred Registered ⊆ State × Name × Handler
core.V19.gloss  in state s, the router's capability-to-handler map holds handler h under name n
core.V19.origin  io.eventbob.core/docs/architecture.md §3 "Holds the capability-to-handler map"
core.V20  pred Routes ⊆ State × Event × Event
core.V20.gloss  routing event e in state s completes with result event r, the value of the returned future
core.V20.origin  io.eventbob.core/docs/architecture.md §4 "result event returned"
core.V21  pred Fails ⊆ State × Event
core.V21.gloss  routing event e in state s raises a failure: a routing miss or a handler error
core.V21.origin  io.eventbob.core/docs/architecture.md §3 "a hierarchy of typed failures covering handler errors and routing misses"
core.V22  pred CallbackReturns ⊆ State × Event × Event
core.V22.gloss  the error callback, invoked for event e in state s, returns the non-null event r
core.V22.origin  io.eventbob.core/docs/architecture.md §4 "non-null event that becomes the result"
core.V23  pred ErrorEnvelope ⊆ Event × Event
core.V23.gloss  event r is an error envelope built from original event e
core.V23.origin  io.eventbob.core/docs/domain_spec.md §2 "construct a fallback routing envelope from the original event and the routing failure"
core.V24  pred InFlight ⊆ State × Event
core.V24.gloss  in state s, a handler is still executing event e
core.V24.origin  io.eventbob.core/docs/architecture.md §5 "awaits in-flight handlers"
core.V25  pred GraceElapsed ⊆ State
core.V25.gloss  by state s, the shutdown grace period has elapsed
core.V25.origin  io.eventbob.core/docs/architecture.md §4 "the shutdown grace period elapses"
core.V26  pred RouterClosed ⊆ State
core.V26.gloss  by state s, the router's close operation has returned
core.V26.origin  io.eventbob.core/docs/architecture.md §5 "the router's close operation"
core.V27  pred LoaderClosed ⊆ State
core.V27.gloss  by state s, the capabilities JAR loader's close operation has been called
core.V27.origin  io.eventbob.core/docs/architecture.md §4 "the capabilities JAR loader is then closed"
core.V28  pred InCore ⊆ Class
core.V28.gloss  type c is a type of this module as resolved from the host
core.V28.origin  io.eventbob.core/docs/architecture.md §5 "no type in this module may import"
core.V29  pred InJdk ⊆ Class
core.V29.gloss  type c is a JDK type
core.V29.origin  io.eventbob.core/docs/architecture.md §5 "this module depends only on the JDK"
core.V30  pred DependsOn ⊆ Class × Class
core.V30.gloss  type c imports type d
core.V30.origin  io.eventbob.core/docs/architecture.md §5 "No framework, library, or infrastructure import"
core.V31  pred Public ⊆ Class
core.V31.gloss  type c is public API of this module
core.V31.origin  io.eventbob.core/docs/architecture.md §5 "only handler contracts, capability markers, and value objects are public"
core.V32  pred InLoadingLayer ⊆ Class
core.V32.gloss  type c belongs to the Loading Implementations layer
core.V32.origin  io.eventbob.core/docs/architecture.md §3 "Hidden implementations that fulfil the handler loader contract"
core.V33  def ∀c. Skipped(c) ↔ ¬∃n. Declares(c,n)
core.V33.gloss  a class is skipped iff it carries no capability declaration
core.V33.origin  io.eventbob.core/docs/domain_spec.md §5 "a class without a capability declaration is skipped"
core.V34  def ∀s. DiscoveryComplete(s) ↔ ∀c,j. InJar(c,j) ∧ ¬Skipped(c) → Discovered(s,c)
core.V34.gloss  the discovery phase is complete in s iff every declaring class of every JAR is discovered in s
core.V34.origin  io.eventbob.core/docs/domain_spec.md §2 "capabilities JARs are scanned and their capability-annotated classes are identified"
core.V35  def ∀s,e. Miss(s,e) ↔ ¬∃h. Registered(s,target(e),h)
core.V35.gloss  a routing miss: in s the router holds no handler under the target of e
core.V35.origin  io.eventbob.core/docs/architecture.md §4 "no registration for the target name"
core.V36  pred Step ⊆ State × State
core.V36.gloss  one transition of a microlith's loader and router; fixed by core.A25
core.V36.origin  method: the transition relation over which §4 Transformations are stated
core.V37  def ∀s,s'. Keeps_P(s,s') ↔ ∀x̄. P(s,x̄) ↔ P(s',x̄), for each fluent P ∈ F = {Discovered, Instantiated, Bound, CreatedFor, Closed, Registered, InFlight, GraceElapsed, RouterClosed, LoaderClosed, Aborted, ShutdownInterrupted}
core.V37.gloss  Keeps∖S(s,s') abbreviates the conjunction of Keeps_P(s,s') over every P ∈ F∖S; it is the explicit frame of each post
core.V37.origin  method: frame abbreviation for §4 posts
core.V38  pred Aborted ⊆ State
core.V38.gloss  by state s, capabilities JAR loading has aborted
core.V38.origin  io.eventbob.core/docs/architecture.md §4 "loading aborts, naming the JAR, and closes the class loaders it opened"
core.V39  pred ImplementsHandler ⊆ Class
core.V39.gloss  class c implements the handler contract
core.V39.origin  io.eventbob.core/docs/domain_spec.md §2 "confirmed to implement the handler contract"
core.V40  pred Creatable ⊆ Class
core.V40.gloss  a capability can be created from class c
core.V40.origin  io.eventbob.core/docs/architecture.md §4 "a capability cannot be created"
core.V41  pred CallbackThrows ⊆ State × Event
core.V41.gloss  the error callback, invoked for event e in state s, throws
core.V41.origin  io.eventbob.core/docs/domain_spec.md §2 "the error callback returned null or itself threw"
core.V42  pred ShutdownInterrupted ⊆ State
core.V42.gloss  by state s, the router's await of in-flight handlers was interrupted
core.V42.origin  io.eventbob.core/docs/architecture.md §4 "the await is interrupted"
core.V43  def InvalidJars ↔ (∃c1,c2,j1,j2,n. InJar(c1,j1) ∧ InJar(c2,j2) ∧ (c1 ≠ c2 ∨ j1 ≠ j2) ∧ Declares(c1,n) ∧ Declares(c2,n)) ∨ (∃c,j. InJar(c,j) ∧ ¬Skipped(c) ∧ (¬Loadable(c) ∨ ¬ImplementsHandler(c))) ∨ (∃j. ∀c. InJar(c,j) → Skipped(c))
core.V43.gloss  some JAR set fails a check made before any capability is created: a duplicate name, a declaring class that cannot be loaded or is not a handler, or a JAR without a declaring class
core.V43.origin  io.eventbob.core/docs/architecture.md §4 "Alternate: invalid capabilities JAR"
core.V44  def ∀s,s'. ScanAny(s,s') ↔ ∃j. ScanJarForHandlers(s,s',j)
core.V44.gloss  a scan of some JAR
core.V44.origin  method: abbreviation over core.T1
core.V45  def ∀s,s'. InstantiateAny(s,s') ↔ ∃c,h. InstantiateHandler(s,s',c,h)
core.V45.gloss  an instantiation of some handler class
core.V45.origin  method: abbreviation over core.T2
core.V46  def ∀s,s',e,r. Finish(s,s',e,r) ↔ RouteEvent.end(s,s',e,r) ∨ ProduceErrorEnvelope(s,s',e,r)
core.V46.gloss  the routing of e completes with result r
core.V46.origin  method: abbreviation over core.T5 and core.T3
core.V47  def [TC]  ∀s,s'. StartMicrolith(s,s') ↔ ∃t. ScanAny*(s,t) ∧ DiscoveryComplete(t) ∧ InstantiateAny*(t,s') ∧ ∀c. Discovered(s',c) → ∃h. Instantiated(s',h) ∧ classOf(h) = c
core.V47.gloss  R* is the reflexive-transitive closure of R; every JAR is scanned, then every discovered class is instantiated once
core.V47.origin  io.eventbob.core/docs/architecture.md §4 "Infrastructure creates a router instance, loads handlers from one or more sources"
core.V48  def [TC]  ∀s,s'. StartupAborted(s,s') ↔ ∃t. (ScanAny ∪ InstantiateAny)*(s,t) ∧ AbortStartup(t,s')
core.V48.gloss  loading proceeds for some steps and then aborts
core.V48.origin  io.eventbob.core/docs/architecture.md §4 "loading aborts, naming the JAR, and closes the class loaders it opened"
core.V49  def [TC]  ∀s,s',e,r. RouteInbound(s,s',e,r) ↔ (∃t,u. RouteEvent.begin(s,t,e) ∧ Step*(t,u) ∧ Finish(u,s',e,r)) ∨ (Miss(s,e) ∧ Finish(s,s',e,r))
core.V49.gloss  a routed event either starts a handler and later completes, or misses and completes on the error path
core.V49.origin  io.eventbob.core/docs/architecture.md §4 "The router receives an event, resolves the target capability, and delivers the event to the registered"
core.V50  def [TC]  ∀s,s',e1,e2,r. Delegate(s,s',e1,e2,r) ↔ InFlight(s,e1) ∧ RouteInbound(s,s',e2,r) ∧ InFlight(s',e1)
core.V50.gloss  while the handler of e1 runs, its outbound event e2 is routed by the same router
core.V50.origin  io.eventbob.core/docs/architecture.md §4 "A running handler dispatches an outbound event to another capability within the same microlith"
```

## 3. Axioms

```text
core.A1  [FOL]  ∀s,n,h. Bound(s,n,h) → ¬Skipped(classOf(h))
core.A1.gloss  The loader maps a name only to a handler whose class carries a capability declaration.
core.A1.origin  io.eventbob.core/docs/domain_spec.md §5 "the loader must not register any handler that does not carry"
core.A2  [FOL]  ∀s,c. Skipped(c) → ¬Discovered(s,c)
core.A2.gloss  A class without a capability declaration is never discovered.
core.A2.origin  io.eventbob.core/docs/domain_spec.md §5 "a class without a capability declaration is skipped"
core.A3  [FOL]  ∀s,c,j. Discovered(s,c) ∧ InJar(c,j) → ∃l. CreatedFor(s,l,j) ∧ Sees(l,c)
core.A3.gloss  A discovered class is loaded by the isolated class loader of its JAR.
core.A3.origin  io.eventbob.core/docs/domain_spec.md §2 "loaded by the JAR's isolated class loader"
core.A4  [FOL]  ∀s,l1,l2,j. CreatedFor(s,l1,j) ∧ CreatedFor(s,l2,j) → l1 = l2
core.A4.gloss  At most one isolated class loader exists per JAR.
core.A4.origin  io.eventbob.core/docs/domain_spec.md §5 "the loader must create exactly one isolated class loader per capabilities JAR"
core.A5  [FOL]  ∀s,l,j1,j2. CreatedFor(s,l,j1) ∧ CreatedFor(s,l,j2) → j1 = j2
core.A5.gloss  No isolated class loader serves two JARs.
core.A5.origin  io.eventbob.core/docs/domain_spec.md §5 "sharing class loaders across JARs is forbidden"
core.A6  [FOL]  ∀s,h. Instantiated(s,h) → DiscoveryComplete(s)
core.A6.gloss  A handler is instantiated only in states where discovery is complete across all JARs.
core.A6.origin  io.eventbob.core/docs/domain_spec.md §5 "the discovery phase must complete across all capabilities JARs"
core.A7  [FOL]  ∀s,h,c1,c2,j1,j2,n. InJar(c1,j1) ∧ InJar(c2,j2) ∧ c1 ≠ c2 ∧ Declares(c1,n) ∧ Declares(c2,n) → ¬Instantiated(s,h)
core.A7.gloss  If two distinct JAR classes declare the same name, no handler is ever instantiated.
core.A7.origin  io.eventbob.core/docs/domain_spec.md §5 "duplicate capability names and capability-annotated classes"
core.A8  [FOL]  ∀s,h,c,j. InJar(c,j) ∧ ¬Skipped(c) ∧ ¬Loadable(c) → ¬Instantiated(s,h)
core.A8.gloss  If a declaring JAR class cannot be loaded, no handler is ever instantiated.
core.A8.origin  io.eventbob.core/docs/domain_spec.md §5 "capability-annotated classes that cannot be loaded"
core.A9  [FOL]  ∀s,h,j. (∀c. InJar(c,j) → Skipped(c)) → ¬Instantiated(s,h)
core.A9.gloss  If some JAR holds no declaring class, no handler is ever instantiated.
core.A9.origin  io.eventbob.core/docs/architecture.md §3 "creates capabilities only after every JAR passes these checks"
core.A10  [FOL]  ∀s,h,c1,c2,j1,j2,n. InJar(c1,j1) ∧ InJar(c2,j2) ∧ j1 ≠ j2 ∧ Declares(c1,n) ∧ Declares(c2,n) → ¬Instantiated(s,h)
core.A10.gloss  If classes in two different JARs declare the same name, no handler is ever instantiated.
core.A10.origin  io.eventbob.core/docs/architecture.md §5 "duplicate capability names across capabilities JARs must cause a hard"
core.A11  [FOL]  ∀s,h1,h2. Instantiated(s,h1) ∧ Instantiated(s,h2) ∧ classOf(h1) = classOf(h2) → h1 = h2
core.A11.gloss  The loader instantiates each handler class at most once.
core.A11.origin  io.eventbob.core/docs/domain_spec.md §2 "discovered handler classes are instantiated exactly once"
core.A12  [FOL]  ∀s,n1,n2,h1,h2. Bound(s,n1,h1) ∧ Bound(s,n2,h2) ∧ classOf(h1) = classOf(h2) → h1 = h2
core.A12.gloss  All names bound to handlers of one class share a single instance.
core.A12.origin  io.eventbob.core/docs/domain_spec.md §2 "instantiated once and shared across all its registrations"
core.A13  [FOL]  ∀s,l,j,n,h. Closed(s,l) ∧ CreatedFor(s,l,j) ∧ Registered(s,n,h) ∧ InJar(classOf(h),j) → RouterClosed(s)
core.A13.gloss  The class loader of a JAR whose handler the router holds is closed only when the router is closed.
core.A13.origin  io.eventbob.core/docs/domain_spec.md §5 "its isolated class loader is closed only after the router is closed"
core.A14  [FOL]  ∀s,e. ∃r. Routes(s,e,r)
core.A14.gloss  Routing any event in any state completes with an event.
core.A14.origin  io.eventbob.core/docs/domain_spec.md §2 "the router always returns a valid event"
core.A15  [FOL]  ∀s,e. Miss(s,e) → Fails(s,e)
core.A15.gloss  A routing miss is a routing failure.
core.A15.origin  io.eventbob.core/docs/architecture.md §2 "if no registration exists an error path is taken"
core.A16  [FOL]  ∀s,e,r. Miss(s,e) ∧ CallbackReturns(s,e,r) → Routes(s,e,r)
core.A16.gloss  On a routing miss, a non-null event returned by the error callback is the routing result.
core.A16.origin  io.eventbob.core/docs/architecture.md §4 "non-null event that becomes the result"
core.A17  [FOL]  ∀s,e. Fails(s,e) ∧ ¬(∃r. CallbackReturns(s,e,r)) → (∃r. Routes(s,e,r) ∧ ErrorEnvelope(e,r))
core.A17.gloss  On a routing failure whose error callback returns null or throws, the result is an error envelope built from the original event.
core.A17.origin  io.eventbob.core/docs/domain_spec.md §5 "an error envelope must be produced from the original event"
core.A18  [FOL]  ∀s,e. RouterClosed(s) ∧ InFlight(s,e) → GraceElapsed(s)
core.A18.gloss  Once the router's close has returned, a handler still in flight implies the grace period elapsed.
core.A18.origin  io.eventbob.core/docs/architecture.md §5 "awaits in-flight handlers that finish within the shutdown grace"
core.A19  [FOL]  ∀s,n,h. LoaderClosed(s) ∧ Registered(s,n,h) → RouterClosed(s)
core.A19.gloss  While the router holds a handler, the capabilities JAR loader is closed only after the router is closed, so in-flight handlers can still load classes from their JARs.
core.A19.origin  io.eventbob.core/docs/architecture.md §5 "the router is closed before the capabilities JAR loader, so in-flight handlers can still load classes from their JARs"
core.A20  [FOL]  ∀c,d. InCore(c) ∧ DependsOn(c,d) → InCore(d) ∨ InJdk(d)
core.A20.gloss  A type of this module imports only types of this module or of the JDK.
core.A20.origin  io.eventbob.core/docs/architecture.md §5 "this module depends only on the JDK"
core.A21  [FOL]  ∀c. InLoadingLayer(c) → ¬Public(c)
core.A21.gloss  No Loading Implementations type is public.
core.A21.origin  io.eventbob.core/docs/architecture.md §5 "the context class loader decorator are hidden"
core.A22  [FOL]  ∀s,l,j,c. CreatedFor(s,l,j) ∧ InCore(c) → Sees(l,c)
core.A22.gloss  Every isolated class loader sees this module's types as resolved from the host.
core.A22.origin  io.eventbob.core/docs/architecture.md §5 "io.eventbob.core classes always resolve from the host"
core.A23  [FOL]  ∀s,l,j,k,c. CreatedFor(s,l,j) ∧ Sees(l,c) ∧ InJar(c,k) → k = j
core.A23.gloss  The class loader of one JAR sees no class of another JAR.
core.A23.origin  io.eventbob.core/docs/architecture.md §5 "no JAR sees another JAR's classes"
core.A24  [FOL]  ∀s,e. CallbackThrows(s,e) → ¬∃r. CallbackReturns(s,e,r)
core.A24.gloss  An error callback that throws returns no event.
core.A24.origin  io.eventbob.core/docs/domain_spec.md §2 "the caller's error callback returns null or itself fails"
```

## 4. Transformations

```text
core.T1  ScanJarForHandlers(s,s',j) ↔ pre ∧ post
core.T1.pre  ¬Aborted(s) ∧ ¬LoaderClosed(s) ∧ ¬(∃l. CreatedFor(s,l,j)) ∧ (∃c. InJar(c,j) ∧ ¬Skipped(c)) ∧ (∀c. InJar(c,j) ∧ ¬Skipped(c) → Loadable(c) ∧ ImplementsHandler(c)) ∧ (∀c,d,n. InJar(c,j) ∧ Declares(c,n) ∧ Declares(d,n) ∧ (InJar(d,j) ∨ Discovered(s,d)) → c = d)
core.T1.post  ∃l. ¬(∃k. CreatedFor(s,l,k)) ∧ ¬Closed(s,l) ∧ (∀c. InJar(c,j) → Sees(l,c)) ∧ (∀l2,k. CreatedFor(s',l2,k) ↔ CreatedFor(s,l2,k) ∨ (l2 = l ∧ k = j)) ∧ (∀c. Discovered(s',c) ↔ Discovered(s,c) ∨ (InJar(c,j) ∧ ¬Skipped(c))) ∧ Keeps∖{CreatedFor, Discovered}(s,s')
core.T1.gloss  A valid JAR gets a fresh isolated class loader, and its declaring classes become discovered.
core.T1.origin  io.eventbob.core/docs/domain_spec.md §2 "traverse all class files in a capabilities JAR"
core.T2  InstantiateHandler(s,s',c,h) ↔ pre ∧ post
core.T2.pre  ¬Aborted(s) ∧ ¬InvalidJars ∧ DiscoveryComplete(s) ∧ Discovered(s,c) ∧ Creatable(c) ∧ classOf(h) = c ∧ ¬(∃x. Instantiated(s,x) ∧ classOf(x) = c)
core.T2.post  (∀x. Instantiated(s',x) ↔ Instantiated(s,x) ∨ x = h) ∧ (∀n,x. Bound(s',n,x) ↔ Bound(s,n,x) ∨ (x = h ∧ Declares(c,n))) ∧ Keeps∖{Instantiated, Bound}(s,s')
core.T2.gloss  One instance of a discovered class is created and bound under every name the class declares.
core.T2.origin  io.eventbob.core/docs/domain_spec.md §2 "construct a single handler instance from a discovered handler class"
core.T3  ProduceErrorEnvelope(s,s',e,r) ↔ pre ∧ post
core.T3.pre  (InFlight(s,e) ∨ (Miss(s,e) ∧ ¬RouterClosed(s))) ∧ Fails(s,e) ∧ ¬(∃x. CallbackReturns(s,e,x))
core.T3.post  ErrorEnvelope(e,r) ∧ Routes(s,e,r) ∧ (∀x. InFlight(s',x) ↔ InFlight(s,x) ∧ x ≠ e) ∧ Keeps∖{InFlight}(s,s')
core.T3.gloss  A routing failure whose callback returns no event completes with an error envelope built from the original event.
core.T3.origin  io.eventbob.core/docs/domain_spec.md §2 "construct a fallback routing envelope from the original event and the routing failure"
core.T4  RouteEvent.begin(s,s',e) ↔ pre ∧ post
core.T4.pre  ¬RouterClosed(s) ∧ ¬Miss(s,e) ∧ ¬InFlight(s,e)
core.T4.post  (∀x. InFlight(s',x) ↔ InFlight(s,x) ∨ x = e) ∧ Keeps∖{InFlight}(s,s')
core.T4.gloss  The router finds the handler registered under the target of e and starts it on a virtual thread.
core.T4.origin  io.eventbob.core/docs/architecture.md §4 "handler found by capability name; executed on a virtual thread"
core.T5  RouteEvent.end(s,s',e,r) ↔ pre ∧ post
core.T5.pre  (InFlight(s,e) ∨ (Miss(s,e) ∧ ¬RouterClosed(s))) ∧ Routes(s,e,r) ∧ ¬(Fails(s,e) ∧ ¬∃x. CallbackReturns(s,e,x))
core.T5.post  (∀x. InFlight(s',x) ↔ InFlight(s,x) ∧ x ≠ e) ∧ Keeps∖{InFlight}(s,s')
core.T5.gloss  The routing of e completes with a handler result or a callback result.
core.T5.origin  io.eventbob.core/docs/architecture.md §4 "result event returned asynchronously"
core.T6  ShutdownMicrolith(s,s') ↔ pre ∧ post
core.T6.pre  ¬RouterClosed(s)
core.T6.post  RouterClosed(s') ∧ LoaderClosed(s') ∧ (∀x. InFlight(s',x) → InFlight(s,x)) ∧ (GraceElapsed(s') ↔ GraceElapsed(s) ∨ ∃x. InFlight(s',x)) ∧ (∀l. Closed(s',l) ↔ Closed(s,l) ∨ ∃j. CreatedFor(s,l,j)) ∧ Keeps∖{RouterClosed, LoaderClosed, InFlight, GraceElapsed, Closed}(s,s')
core.T6.gloss  The router closes after its in-flight handlers complete or the grace period elapses; then the loader closes every class loader it created.
core.T6.origin  io.eventbob.core/docs/architecture.md §4 "router close is called; the virtual thread executor is shut down"; io.eventbob.core/docs/architecture.md §4 "the capabilities JAR loader is then closed, releasing its class loaders"
core.T7  AbortStartup(s,s') ↔ pre ∧ post
core.T7.pre  ¬Aborted(s) ∧ (InvalidJars ∨ ∃c. Discovered(s,c) ∧ ¬Creatable(c))
core.T7.post  Aborted(s') ∧ (∀l. Closed(s',l) ↔ Closed(s,l) ∨ ∃j. CreatedFor(s,l,j)) ∧ Keeps∖{Aborted, Closed}(s,s')
core.T7.gloss  Loading aborts and closes every class loader it created.
core.T7.origin  io.eventbob.core/docs/domain_spec.md §2 "does not implement the handler contract aborts startup"; io.eventbob.core/docs/architecture.md §4 "loading aborts, naming the JAR, and closes the class loaders it opened"
core.A25  [FOL][closed-world]  ∀s,s'. Step(s,s') ↔ (∃j. ScanJarForHandlers(s,s',j)) ∨ (∃c,h. InstantiateHandler(s,s',c,h)) ∨ AbortStartup(s,s') ∨ (∃e. RouteEvent.begin(s,s',e)) ∨ (∃e,r. RouteEvent.end(s,s',e,r)) ∨ (∃e,r. ProduceErrorEnvelope(s,s',e,r)) ∨ ShutdownMicrolith(s,s')
core.A25.gloss  A core transition is one of the seven Transformations and nothing else.
core.A25.origin  io.eventbob.core/docs/architecture.md §4 "Use Case: Start Microlith" → core.T1, core.T2, core.T7; "Use Case: Route Inbound Event" → core.T4, core.T5, core.T3; "Use Case: Delegate to Capability" → core.T4, core.T5 nested within an in-flight event (core.V50, core.O6); "Use Case: Shut Down Microlith" → core.T6
core.A26  [FOL]  ∀s,e,r1,r2. Routes(s,e,r1) ∧ Routes(s,e,r2) → r1 = r2
core.A26.gloss  Routing an event in a state completes with at most one result event.
core.A26.origin  io.eventbob.core/docs/architecture.md §2 "the result is returned as an asynchronous future"; io.eventbob.core/docs/domain_spec.md §2 "the router always returns a valid event"
core.A27  [FOL]  ∀s,e,r. Fails(s,e) ∧ ¬Miss(s,e) ∧ CallbackReturns(s,e,r) → Routes(s,e,r)
core.A27.gloss  When a handler fails, a non-null event returned by the error callback is the routing result; an error envelope is built only when the callback returns null or throws.
core.A27.origin  io.eventbob.core/docs/architecture.md §4 "handler fails → failure propagates"; "error event returned"; io.eventbob.core/docs/domain_spec.md §2 "because the error callback returned null or itself threw"
```

## 5. Observations

[ground] fixes its states as constants; it may quantify over any sort except State. [∀ code-read] starts with ∀.

```text
core.O1  [∀ code-read]  ∀s,h,c1,c2,j1,j2,n. InJar(c1,j1) ∧ InJar(c2,j2) ∧ (c1 ≠ c2 ∨ j1 ≠ j2) ∧ Declares(c1,n) ∧ Declares(c2,n) → ¬Instantiated(s,h)
core.O1.subject  io.eventbob.core.JarHandlerLoader#scanAndLoad
core.O1.file  io.eventbob.core/src/main/java/io/eventbob/core/JarHandlerLoader.java
core.O1.token  jarByCapability.putIfAbsent(declaration.capability(), jarPath);
core.O1.check  code-read
core.O1.gloss  scanAndLoad keys every declaration of every JAR by name and throws on a second occurrence; create runs only after scanAndLoad returns.
core.O2  [∀ code-read]  ∀s,s'. AbortStartup(s,s') → ∀l,j. CreatedFor(s,l,j) → Closed(s',l)
core.O2.subject  io.eventbob.core.JarHandlerLoader#loadHandlers
core.O2.file  io.eventbob.core/src/main/java/io/eventbob/core/JarHandlerLoader.java
core.O2.token  closeAll(opened, failure);
core.O2.check  code-read
core.O2.gloss  Any failure in scanAndLoad or create closes every class loader opened so far before it is rethrown.
core.O3  [∀ code-read]  ∀s,c1,c2,j1,j2,n. Discovered(s,c1) ∧ Discovered(s,c2) ∧ InJar(c1,j1) ∧ InJar(c2,j2) ∧ Declares(c1,n) ∧ Declares(c2,n) → c1 = c2 ∧ j1 = j2
core.O3.subject  io.eventbob.core.JarHandlerLoader#scanAndLoad
core.O3.file  io.eventbob.core/src/main/java/io/eventbob/core/JarHandlerLoader.java
core.O3.token  jarByCapability.putIfAbsent(declaration.capability(), jarPath);
core.O3.check  code-read
core.O3.gloss  scanAndLoad keys every declaration of every JAR by its capability name alone; two declarations with equal names collide whatever else differs between their classes, JARs or declared versions.
core.O4  [∀ code-read]  ∀s,n,h1,h2. Registered(s,n,h1) ∧ Registered(s,n,h2) → h1 = h2
core.O4.subject  io.eventbob.core.EventBob.Builder#handler
core.O4.file  io.eventbob.core/src/main/java/io/eventbob/core/EventBob.java
core.O4.token  this.handlers.put(target, handler);
core.O4.check  code-read
core.O4.gloss  Builder#handler stores the pair in a map; a second call with the same target replaces the earlier handler and raises nothing; the router copies the map.
core.O5  [ground]  Router^M = io.eventbob.core.EventBob
core.O5.subject  io.eventbob.core.EventBob#processEvent
core.O5.file  io.eventbob.core/src/main/java/io/eventbob/core/EventBob.java
core.O5.token  public class EventBob implements AutoCloseable
core.O5.check  code-read
core.O5.gloss  Registered, Routes, Fails, InFlight and RouterClosed are interpreted on an EventBob instance: Registered(s,n,h) iff its handlers map holds h under n; Routes(s,e,r) iff processEvent(e, onError) completes with r; RouterClosed(s) iff its close() has returned.
core.O6  [ground]  Dispatcher^M = this::processEvent of the routing EventBob instance
core.O6.subject  io.eventbob.core.EventBob#processEvent
core.O6.file  io.eventbob.core/src/main/java/io/eventbob/core/EventBob.java
core.O6.token  this.dispatcher = this::processEvent;
core.O6.check  test EventBobTest#reDispatchedEventsRouteToCorrectHandlers
core.O6.gloss  A handler's outbound event is routed by processEvent of the router that runs the handler.
core.O7  [ground]  ∀r. Registered(s0,n0,h0) ∧ target(e0) = n0 ∧ ¬Fails(s0,e0) ∧ ¬Routes(s0,e0,r)
core.O7.subject  io.eventbob.core.EventBob#processEvent
core.O7.file  io.eventbob.core/src/main/java/io/eventbob/core/EventBob.java
core.O7.token  return delegate.handle(event, eventBuilder, dispatcher);
core.O7.check  test EventBobTest#handlerReturningNullProducesNullResult
core.O7.gloss  s0: a router holding h0 = (event, eventBuilder, dispatcher) -> null under n0 = "null"; e0 targets "null"; the future completes normally with value null. The quantifier over r rests on code-read: null is no Event.
core.O8  [∀ code-read]  ∀s,e. Fails(s,e) ∧ CallbackThrows(s,e) → ¬∃r. Routes(s,e,r)
core.O8.subject  io.eventbob.core.EventBob#processEvent
core.O8.file  io.eventbob.core/src/main/java/io/eventbob/core/EventBob.java
core.O8.token  var errorEvent = onError.apply(e, event);
core.O8.check  code-read
core.O8.gloss  onError runs inside exceptionally; an exception it throws completes the future exceptionally, so neither a callback event nor DefaultErrorEvent.create is the result.
core.O9  [∀ code-read]  ∀s,e. RouterClosed(s) ∧ InFlight(s,e) → GraceElapsed(s) ∨ ShutdownInterrupted(s)
core.O9.subject  io.eventbob.core.EventBob#close
core.O9.file  io.eventbob.core/src/main/java/io/eventbob/core/EventBob.java
core.O9.token  backgroundExecutor.awaitTermination(30, TimeUnit.SECONDS);
core.O9.check  code-read
core.O9.gloss  close() calls backgroundExecutor.shutdown(), then awaits termination for 30 seconds (the grace period); an InterruptedException restores the interrupt flag and close() returns; close() closes no class loader.
```

## 6. Export

```text
core.X1  sorts State, Jar, Class, Name, Handler, ClassLoader, Event
core.X2  funcs classOf, target
core.X3  preds InJar, Declares, Discovered, Instantiated, Bound, CreatedFor, Closed, Registered, Routes, Fails, CallbackReturns, ErrorEnvelope, InFlight, GraceElapsed, RouterClosed, LoaderClosed, Aborted, Step
core.X4  defs Skipped (core.V33), DiscoveryComplete (core.V34), Miss (core.V35), Keeps_P and Keeps∖S over F (core.V37), InvalidJars (core.V43)
core.X5  Steps ScanJarForHandlers (core.T1), InstantiateHandler (core.T2), ProduceErrorEnvelope (core.T3), RouteEvent.begin (core.T4), RouteEvent.end (core.T5), ShutdownMicrolith (core.T6), AbortStartup (core.T7)
core.X6  composites Finish (core.V46), StartMicrolith (core.V47), StartupAborted (core.V48), RouteInbound (core.V49), Delegate (core.V50)
core.X7  sentence core.A7
core.X8  sentence core.A10
core.X9  sentence core.A13
core.X10  sentence core.A14
core.X11  sentence core.A15
core.X12  sentence core.A16
core.X13  sentence core.A17
core.X14  sentence core.A18
core.X15  sentence core.A19
core.X16  sentence core.A25
core.X17  sentence core.A26
core.X18  sentence core.A27
```

## 7. Mappings

```text
core.M0  none: core imports no theory (core.U0)
```

## 8. Scenarios

```text
core.S1  ScanJarForHandlers(s0,s1,j1) ; InstantiateHandler(s1,s2,c1,h1) ; RouteEvent.begin(s2,s3,e1) ; RouteEvent.end(s3,s4,e1,r1) ; ShutdownMicrolith(s4,s5)
core.S1.gloss  One JAR j1 whose class c1 declares n1; the router holds h1 under n1; e1 targets n1 and completes with r1; shutdown closes the class loader of j1.
core.S2  ScanJarForHandlers(s0,s1,j1) ; AbortStartup(s1,s2)
core.S2.gloss  JARs j1 and j2 hold distinct classes that both declare n1; the scan of j1 creates its class loader, and AbortStartup closes it.
```
