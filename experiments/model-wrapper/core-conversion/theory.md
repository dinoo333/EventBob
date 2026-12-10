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
core.V2.gloss  a JAR given to the loader; it may contribute capabilities, interceptors, both or neither
core.V2.origin  io.eventbob.core/docs/architecture.md §2 "loader receives JAR paths at construction"; §1 "loads JARs that contribute capabilities, interceptors, or both"

core.V3  sort Class
core.V3.gloss  a Java type of a JAR, of this module, of a host, or of the JDK; a type as loaded from a given JAR is its own element
core.V3.origin  io.eventbob.core/docs/architecture.md §5 "no type in this module may import"

core.V4  sort Name
core.V4.gloss  a capability name
core.V4.origin  io.eventbob.core/docs/domain_spec.md §2 "the capability identifiers it can serve"

core.V5  sort Handler
core.V5.gloss  a handler instance, or an interceptor instance that the loader creates (core.V14); an interceptor instance is never bound or registered (core.A1). The context class loader decorator that the loader wraps around a JAR capability's instance denotes that instance: every symbol over Handler, equality included, reads through it
core.V5.origin  io.eventbob.core/docs/domain_spec.md §2 "construct a single handler instance"; io.eventbob.core/docs/architecture.md §3 "outside a JAR capability's context class loader decorator"

core.V6  sort ClassLoader
core.V6.gloss  an isolated class loader
core.V6.origin  io.eventbob.core/docs/domain_spec.md §2 "A dedicated class loader created for a single JAR"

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
core.V10.origin  io.eventbob.core/docs/domain_spec.md §2 "traverse all class files in a JAR"

core.V11  pred Declares ⊆ Class × Name
core.V11.gloss  class c carries a capability declaration naming n
core.V11.origin  io.eventbob.core/docs/domain_spec.md §2 "binds that class to one or more capability names"

core.V12  pred Loadable ⊆ Class
core.V12.gloss  class c can be loaded and passes the checks made when it is loaded; for a class that carries the interceptor-name marker, it also implements the interceptor contract, declares a non-blank interceptor name, and declares no capability (core.A52, core.A53)
core.V12.origin  io.eventbob.core/docs/domain_spec.md §5 "capability-annotated classes that cannot be loaded"; "classes that declare an interceptor name and cannot be loaded"; io.eventbob.core/docs/architecture.md §4 "an interceptor class cannot be loaded, that is, it fails to load, is not an interceptor, declares no or a blank interceptor name, or also declares a capability"

core.V13  pred Discovered ⊆ State × Class
core.V13.gloss  by state s, class c was found during JAR scanning and loaded: a capability class confirmed to implement the handler contract, or an interceptor class that passed the checks of core.V12
core.V13.origin  io.eventbob.core/docs/domain_spec.md §2 "their capability-annotated classes and the classes that declare an interceptor name are identified and loaded without instantiation"; "a class carrying at least one capability declaration was found during JAR scanning"

core.V14  pred Instantiated ⊆ State × Handler
core.V14.gloss  by state s, the loader has constructed instance h of a discovered class, a handler or an interceptor; the loader never constructs a built-in capability (core.V88)
core.V14.origin  io.eventbob.core/docs/domain_spec.md §2 "discovered interceptor classes and discovered handler classes are instantiated exactly once"; "the loader does not create them"

core.V15  pred Bound ⊆ State × Name × Handler
core.V15.gloss  in state s, the loader's registry maps name n, declared by a class of a JAR, to handler h created from that class; the built-in capabilities, which the loader returns with these entries, are core.V88. When interceptors apply to n, the loader registers an intercepted capability that wraps h (core.V70), one per name; Bound reads through it, and through the context class loader decorator (core.V5), to h
core.V15.origin  io.eventbob.core/docs/domain_spec.md §2 "a handler instance was successfully mapped to a capability name in the capability-to-handler registry"

core.V16  pred CreatedFor ⊆ State × ClassLoader × Jar
core.V16.gloss  by state s, isolated class loader l has been created for JAR j
core.V16.origin  io.eventbob.core/docs/domain_spec.md §2 "an isolated class loader was created for a JAR during loading"

core.V17  pred Sees ⊆ ClassLoader × Class
core.V17.gloss  class c is visible to class loader l
core.V17.origin  io.eventbob.core/docs/architecture.md §5 "no JAR sees another JAR's classes"

core.V18  pred Closed ⊆ State × ClassLoader
core.V18.gloss  in state s, isolated class loader l is closed
core.V18.origin  io.eventbob.core/docs/domain_spec.md §2 "stays open until the loader is closed"

core.V19  pred Registered ⊆ State × Name × Handler
core.V19.gloss  in state s, the router's capability-to-handler map holds handler h under name n; an intercepted capability that wraps h, or the context class loader decorator (core.V5), is read through to h, as in core.V15
core.V19.origin  io.eventbob.core/docs/architecture.md §3 "Holds the capability-to-handler map"

core.V20  pred Routes ⊆ State × Event × Event
core.V20.gloss  routing event e in state s completes with result event r, the value of the returned future
core.V20.origin  io.eventbob.core/docs/architecture.md §4 "result event returned"

core.V21  pred Fails ⊆ State × Event
core.V21.gloss  routing event e in state s raises a failure: a routing miss or a failure of the registered handler; for a capability the loader returns, that handler is its intercepted capability, so an interceptor's failure counts (core.A50)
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
core.V31.origin  io.eventbob.core/docs/architecture.md §5 "only handler contracts, capability markers, the interceptor contract, the interceptor-name marker, the aspects configuration, and value objects are public"

core.V32  pred InLoadingLayer ⊆ Class
core.V32.gloss  type c belongs to the Loading Implementations layer
core.V32.origin  io.eventbob.core/docs/architecture.md §3 "Hidden implementations that fulfil the handler loader contract"

core.V33  def ∀c. Skipped(c) ↔ ¬(∃n. Declares(c,n)) ∧ ¬(∃x. DeclaresIName(c,x)) ∧ ¬MarkedNameless(c)
core.V33.gloss  a class is skipped iff it carries no capability declaration and no interceptor-name marker, usable or not (core.V91)
core.V33.origin  io.eventbob.core/docs/domain_spec.md §5 "a class with neither is skipped, not a hard failure"

core.V34  def ∀s. DiscoveryComplete(s) ↔ ∀c,j. InJar(c,j) ∧ ¬Skipped(c) → Discovered(s,c)
core.V34.gloss  the discovery phase is complete in s iff every capability class and every interceptor class of every JAR is discovered in s
core.V34.origin  io.eventbob.core/docs/domain_spec.md §2 "JARs are scanned and their capability-annotated classes and the classes that declare an interceptor name are identified"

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
core.V38.gloss  by state s, JAR loading has aborted
core.V38.origin  io.eventbob.core/docs/architecture.md §4 "loading aborts, naming the JAR, and closes the class loaders it opened"

core.V39  pred ImplementsHandler ⊆ Class
core.V39.gloss  class c implements the handler contract
core.V39.origin  io.eventbob.core/docs/domain_spec.md §2 "confirmed to implement the handler contract"

core.V40  pred Creatable ⊆ Class
core.V40.gloss  a capability or an interceptor can be created from class c
core.V40.origin  io.eventbob.core/docs/architecture.md §4 "a capability cannot be created"

core.V41  pred CallbackThrows ⊆ State × Event
core.V41.gloss  the error callback, invoked for event e in state s, throws
core.V41.origin  io.eventbob.core/docs/domain_spec.md §2 "the error callback returned null or itself threw"

core.V42  pred ShutdownInterrupted ⊆ State
core.V42.gloss  by state s, the router's await of in-flight handlers was interrupted
core.V42.origin  io.eventbob.core/docs/architecture.md §4 "the await is interrupted"

core.V43  def InvalidJars ↔ (∃c1,c2,j1,j2,n. InJar(c1,j1) ∧ InJar(c2,j2) ∧ (c1 ≠ c2 ∨ j1 ≠ j2) ∧ Declares(c1,n) ∧ Declares(c2,n)) ∨ (∃c,j. InJar(c,j) ∧ ¬Skipped(c) ∧ (¬Loadable(c) ∨ ((∃n. Declares(c,n)) ∧ ¬ImplementsHandler(c)))) ∨ (∃j. ∀c. InJar(c,j) → Skipped(c)) ∨ (∃c1,c2,j1,j2,x. InJar(c1,j1) ∧ InJar(c2,j2) ∧ (c1 ≠ c2 ∨ j1 ≠ j2) ∧ DeclaresIName(c1,x) ∧ DeclaresIName(c2,x)) ∨ (∃c,j,n,b. InJar(c,j) ∧ Declares(c,n) ∧ BuiltIn(n,b)) ∨ (∃p,x. Lists(ga,p,x) ∧ ¬∃c,j. InJar(c,j) ∧ DeclaresIName(c,x))
core.V43.gloss  some JAR set fails a check made before anything is created: a duplicate capability name; a capability class or an interceptor class that cannot be loaded (core.V12), or a capability class that is not a handler; a JAR with neither a capability class nor an interceptor class; a duplicate interceptor name; a JAR capability with a built-in capability's name; or an aspect of the loader's aspects configuration that lists an interceptor name no JAR contributes
core.V43.origin  io.eventbob.core/docs/architecture.md §4 "Alternate: invalid JAR"; "Alternate: unknown interceptor name"

core.V44  def ∀s,s'. ScanAny(s,s') ↔ ∃j. ScanJarForHandlers(s,s',j)
core.V44.gloss  a scan of some JAR
core.V44.origin  method: abbreviation over core.T1

core.V45  def ∀s,s'. InstantiateAny(s,s') ↔ ∃c,h. InstantiateHandler(s,s',c,h)
core.V45.gloss  an instantiation of some discovered class
core.V45.origin  method: abbreviation over core.T2

core.V46  def ∀s,s',e,r. Finish(s,s',e,r) ↔ RouteEvent.end(s,s',e,r) ∨ ProduceErrorEnvelope(s,s',e,r)
core.V46.gloss  the routing of e completes with result r
core.V46.origin  method: abbreviation over core.T5 and core.T3

core.V47  def [TC]  ∀s,s'. StartMicrolith(s,s') ↔ ∃t. ScanAny*(s,t) ∧ DiscoveryComplete(t) ∧ InstantiateAny*(t,s') ∧ ∀c. Discovered(s',c) → ∃h. Instantiated(s',h) ∧ classOf(h) = c
core.V47.gloss  R* is the reflexive-transitive closure of R; every JAR is scanned, then every discovered class, interceptor class or capability class, is instantiated once; the loader then returns the bound capabilities with the built-in ones (core.V88)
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

core.V51  sort IName
core.V51.gloss  an interceptor name
core.V51.origin  io.eventbob.core/docs/domain_spec.md §2 "The name an interceptor declares, by an annotation on its class"

core.V52  sort AspectsConfig
core.V52.gloss  a created aspects configuration: the aspects of one microlith, in declared order
core.V52.origin  io.eventbob.core/docs/domain_spec.md §2 "The ordered list of the aspects of one microlith"

core.V53  sort AspectsDecl
core.V53.gloss  the aspects given to the creation of an aspects configuration, in declared order, before any check
core.V53.origin  io.eventbob.core/docs/domain_spec.md §5 "An aspects configuration is checked when it is created"

core.V54  sort Invocation
core.V54.gloss  one delivery of an event to an intercepted capability, together with its result; independent of State
core.V54.origin  io.eventbob.core/docs/domain_spec.md §2 "One delivery of an event to an intercepted capability, together with its result"

core.V55  sort Result
core.V55.gloss  an event that a step returns or a failure that it throws, as an instance; two results are equal only when they are the same instance
core.V55.origin  io.eventbob.core/docs/domain_spec.md §2 "Its result is the event returned or the failure thrown, as the interceptors leave it"

core.V56  sort CtxLoader
core.V56.gloss  a class loader held as a thread's context class loader; any class loader, isolated or not
core.V56.origin  io.eventbob.core/docs/architecture.md §4 "each interceptor runs with its own class loader as the thread context class loader"

core.V57  pred DeclaresIName ⊆ Class × IName
core.V57.gloss  class c declares interceptor name x by the interceptor-name marker
core.V57.origin  io.eventbob.core/docs/architecture.md §3 "a non-repeatable declaration of an interceptor class's interceptor name"

core.V58  pred AspectAt ⊆ AspectsConfig × ℕ
core.V58.gloss  g has an aspect at position p; an aspect is identified by its position, counted from 1, so the declared order is < on ℕ, read as the standard naturals
core.V58.origin  io.eventbob.core/docs/domain_spec.md §2 "Identified by its position in the aspects configuration, counted from 1"

core.V59  pred Matches ⊆ AspectsConfig × ℕ × Name
core.V59.gloss  the capability-name pattern of the aspect at position p of g, a java.util.regex pattern, matches the whole capability name n; a match of part of n does not count; matching is case-sensitive unless the pattern sets an inline flag
core.V59.origin  io.eventbob.core/docs/domain_spec.md §2 "matched against the whole capability name; a match of part of the name does not count"

core.V60  pred Lists ⊆ AspectsConfig × ℕ × IName
core.V60.gloss  the aspect at position p of g lists interceptor name x
core.V60.origin  io.eventbob.core/docs/domain_spec.md §2 "pairs one capability-name pattern with an ordered list of interceptor names"

core.V61  pred ListedBefore ⊆ AspectsConfig × ℕ × IName × IName
core.V61.gloss  the aspect at position p of g lists x before y
core.V61.origin  io.eventbob.core/docs/domain_spec.md §2 "pairs one capability-name pattern with an ordered list of interceptor names"

core.V62  pred Selected ⊆ AspectsConfig × Name × ℕ
core.V62.gloss  aspect selection in g for capability name n selects the aspect at position p
core.V62.origin  io.eventbob.core/docs/domain_spec.md §2 "Choosing, for a capability name, the aspect whose interceptors apply to that capability"

core.V63  def ∀g,n,x. AppliesTo(g,n,x) ↔ ∃p. Selected(g,n,p) ∧ Lists(g,p,x)
core.V63.gloss  under g, interceptor name x applies to capability name n iff the selected aspect lists x; an aspect with an empty list, or no selected aspect, applies none
core.V63.origin  io.eventbob.core/docs/domain_spec.md §2 "exactly the interceptors it lists apply, in listed order"

core.V64  def ∀d,p. Faulty(d,p) ↔ BadPattern(d,p) ∨ BadEntry(d,p) ∨ ∃x. ListsTwice(d,p,x)
core.V64.gloss  the aspect at position p of d is absent, has an absent, blank or invalid capability-name pattern, has no interceptor-name list, lists an absent or blank interceptor name, or lists one interceptor name twice; one name listed by two aspects is no fault
core.V64.origin  io.eventbob.core/docs/domain_spec.md §5 "an absent aspect, an absent, blank or invalid capability-name pattern, an absent interceptor-name list, an absent or blank interceptor name, or an interceptor name listed twice in one aspect fails its creation"

core.V65  pred BadPattern ⊆ AspectsDecl × ℕ
core.V65.gloss  the aspect at position p of d has an absent, blank or invalid capability-name pattern
core.V65.origin  io.eventbob.core/docs/domain_spec.md §5 "an absent, blank or invalid capability-name pattern"

core.V66  pred ListsTwice ⊆ AspectsDecl × ℕ × IName
core.V66.gloss  the aspect at position p of d lists interceptor name x twice
core.V66.origin  io.eventbob.core/docs/domain_spec.md §5 "an interceptor name listed twice in one aspect"

core.V67  pred CreatedFrom ⊆ AspectsConfig × AspectsDecl
core.V67.gloss  g was created from d and holds the aspects of d in their declared order
core.V67.origin  io.eventbob.core/docs/architecture.md §3 "It checks the aspects when created and performs aspect selection for a capability name"

core.V68  pred CreationFails ⊆ AspectsDecl × ℕ
core.V68.gloss  creating an aspects configuration from d fails with a message naming the aspect at position p
core.V68.origin  io.eventbob.core/docs/architecture.md §4 "creating the aspects configuration fails at the first fault, naming the aspect by its 1-based position"

core.V69  pred InInterceptionLayer ⊆ Class
core.V69.gloss  type c belongs to the Interception layer
core.V69.origin  io.eventbob.core/docs/architecture.md §3 "A hidden implementation of the intercepted capability"

core.V70  pred Intercepts ⊆ Handler × Handler
core.V70.gloss  handler w is the intercepted capability of handler h: a handler that wraps h with the interceptors that apply to it, or h itself when the loader keeps it unchanged, which applies no interceptor (size(w) = 0, core.A47). For a JAR capability, w wraps, or is, the context class loader decorator of h, which denotes h (core.V5)
core.V70.origin  io.eventbob.core/docs/architecture.md §3 "a handler that wraps one handler with the interceptors that apply to it, in listed order"; §4 "keeps its handler unchanged"

core.V71  func size : Handler → ℕ
core.V71.gloss  the number of interceptors that intercepted capability w applies; they are its steps 1 to size(w) in listed order, and step size(w)+1 is the handler w wraps
core.V71.origin  io.eventbob.core/docs/domain_spec.md §2 "A handler together with the interceptors that apply to it, in listed order"

core.V72  func iloader : Handler × ℕ → CtxLoader
core.V72.gloss  the class loader that intercepted capability w gives the interceptor at step k
core.V72.origin  io.eventbob.core/docs/architecture.md §3 "runs each interceptor with its own class loader as the thread context class loader"

core.V73  func cap : Invocation → Handler
core.V73.gloss  the intercepted capability that invocation v delivers its event to
core.V73.origin  io.eventbob.core/docs/domain_spec.md §2 "One delivery of an event to an intercepted capability"

core.V74  func ev : Invocation → Event
core.V74.gloss  the event of invocation v, the one its caller hands to the intercepted capability
core.V74.origin  io.eventbob.core/docs/domain_spec.md §2 "One delivery of an event to an intercepted capability"

core.V75  pred Acts ⊆ Invocation × ℕ × Event
core.V75.gloss  in v, step k acts on event e: for 1 ≤ k ≤ size(cap(v)) the interceptor at step k is called on e; for k = size(cap(v))+1 the wrapped handler is called on e
core.V75.origin  io.eventbob.core/docs/architecture.md §4 "the interceptors act on the event in listed order"; "the handler acts on the same event with the same event builder and dispatcher"

core.V76  pred PassesOn ⊆ Invocation × ℕ
core.V76.gloss  in v, the interceptor at step k uses its next step for the first time while it runs
core.V76.origin  io.eventbob.core/docs/domain_spec.md §2 "or passes the same event to its next step"

core.V77  pred IsFailure ⊆ Result
core.V77.gloss  result r is a failure, a thrown instance of any kind; otherwise r is an event
core.V77.origin  io.eventbob.core/docs/architecture.md §4 "the failure, of any kind"

core.V78  pred Leaves ⊆ Invocation × ℕ × Result
core.V78.gloss  in v, step k completes with result r: it returns the event r or throws the failure r
core.V78.origin  io.eventbob.core/docs/architecture.md §4 "the caller receives the result as the interceptors leave it"

core.V79  pred NextGives ⊆ Invocation × ℕ × Result
core.V79.gloss  in v, the first use of the next step of the interceptor at step k returns the event r to it or throws the failure r to it
core.V79.origin  io.eventbob.core/docs/domain_spec.md §2 "It passes the same event on and returns the step's result, or throws the step's failure unchanged"

core.V80  pred CallerGets ⊆ Invocation × Result
core.V80.gloss  the intercepted capability cap(v), called for v, returns the event r or throws the failure r to its caller
core.V80.origin  io.eventbob.core/docs/architecture.md §4 "and then the caller as the same instance"

core.V81  pred Misuse ⊆ Invocation × ℕ × Result
core.V81.gloss  in v, a use of the next step of the interceptor at step k other than the first use while it runs, a second use or one after it returned or threw, throws the failure r
core.V81.origin  io.eventbob.core/docs/architecture.md §4 "an interceptor uses its next step twice, or after it returned or threw"

core.V82  pred ActsAgain ⊆ Invocation × ℕ
core.V82.gloss  in v, step k is called a second time
core.V82.origin  io.eventbob.core/docs/domain_spec.md §2 "The interceptor may use it at most once"

core.V83  pred StartsWith ⊆ Invocation × CtxLoader
core.V83.gloss  the context class loader of the calling thread when cap(v) is called for v
core.V83.origin  io.eventbob.core/docs/architecture.md §4 "the one the invocation started with"

core.V84  pred RunsWith ⊆ Invocation × ℕ × CtxLoader
core.V84.gloss  in v, the intercepted capability enters step k with context class loader l on the thread that calls it; an interceptor that calls its next step resumes with the loader it held at that call (core.O19); RunsWith fixes neither a loader a step sets itself nor the loader a library of the step resolves classes with, so no Goal on class isolation rests on it
core.V84.origin  io.eventbob.core/docs/architecture.md §4 "each interceptor runs with its own class loader as the thread context class loader"

core.V85  pred FinishesWith ⊆ Invocation × CtxLoader
core.V85.gloss  the context class loader of the calling thread when cap(v), called for v, returns or throws
core.V85.origin  io.eventbob.core/docs/architecture.md §4 "each is restored afterwards, on failure too"

core.V86  def ∀v,k. Ends(v,k) ↔ 1 ≤ k ∧ k ≤ size(cap(v)) ∧ ¬PassesOn(v,k) ∧ ∃r. Leaves(v,k,r) ∧ ¬IsFailure(r)
core.V86.gloss  in v, the interceptor at step k ends the invocation: it returns without passing the event on
core.V86.origin  io.eventbob.core/docs/architecture.md §4 "it returns without passing the event on"

core.V87  def ∀v,k. FailsOnEvent(v,k) ↔ 1 ≤ k ∧ k ≤ size(cap(v)) ∧ ¬PassesOn(v,k) ∧ ∃r. Leaves(v,k,r) ∧ IsFailure(r)
core.V87.gloss  in v, the interceptor at step k fails on the event: it throws before passing the event on
core.V87.origin  io.eventbob.core/docs/architecture.md §4 "it throws before passing the event on"

core.V88  pred BuiltIn ⊆ Name × Handler
core.V88.gloss  the loader was created with built-in capability h under name n; it returns h under n with the capabilities it binds, wrapped by the interceptors that apply to n as in core.V15, and it never creates h; not a fluent
core.V88.origin  io.eventbob.core/docs/architecture.md §2 "with an aspects configuration and the built-in capabilities"; io.eventbob.core/docs/domain_spec.md §2 "Built-in capabilities are registered in this phase too, with the interceptors that apply to them; the loader does not create them"

core.V89  const ga : AspectsConfig
core.V89.gloss  the aspects configuration the loader was created with; not a fluent
core.V89.origin  io.eventbob.core/docs/architecture.md §2 "loader receives JAR paths at construction, with an aspects configuration and the built-in capabilities"
core.V90  pred BadEntry ⊆ AspectsDecl × ℕ
core.V90.gloss  the aspect at position p of d is absent, has no interceptor-name list, or lists an absent or blank interceptor name
core.V90.origin  io.eventbob.core/docs/domain_spec.md §5 "an absent aspect"; "an absent interceptor-name list, an absent or blank interceptor name"

core.V91  pred MarkedNameless ⊆ Class
core.V91.gloss  class c carries the interceptor-name marker without a usable value, so it declares no interceptor name (core.V57); it is not skipped (core.V33) and cannot be loaded (core.A52)
core.V91.origin  io.eventbob.core/docs/architecture.md §4 "declares no or a blank interceptor name"

core.V92  pred InterceptedAs ⊆ Name × Handler
core.V92.gloss  the loader returns intercepted capability w under capability name n, a name it binds (core.V15) or a built-in one (core.V88); for a name it binds, w wraps, or is, the context class loader decorator of the bound handler (core.V5, core.V70); not a fluent
core.V92.origin  io.eventbob.core/docs/architecture.md §4 "each capability name, built-in or from a JAR, is registered as an intercepted capability with the interceptors"

core.V93  pred StepIs ⊆ Handler × ℕ × Class
core.V93.gloss  the interceptor at step k of intercepted capability w is the instance the loader created from interceptor class c
core.V93.origin  io.eventbob.core/docs/architecture.md §3 "a handler that wraps one handler with the interceptors that apply to it, in listed order"

core.V94  func ret : Event → Result
core.V94.gloss  the result that a step's returning event e is; a result is an event returned or a failure thrown (core.A49)
core.V94.origin  io.eventbob.core/docs/domain_spec.md §2 "Its result is the event returned or the failure thrown"

core.V95  pred Warned ⊆ IName
core.V95.gloss  the loader has logged a warning naming interceptor name x; not a fluent
core.V95.origin  io.eventbob.core/docs/architecture.md §4 "one that no aspect lists is logged as a warning naming its interceptor name"
```

## 3. Axioms

```text
core.A1  [FOL]  ∀s,n,h. Bound(s,n,h) → ∃n2. Declares(classOf(h),n2)
core.A1.gloss  The loader maps a name only to a handler whose class carries a capability declaration; an interceptor instance is never bound.
core.A1.origin  io.eventbob.core/docs/domain_spec.md §5 "the loader must not register any handler that does not carry"; "this rule covers handlers discovered from JARs, not built-in capabilities"

core.A2  [FOL]  ∀s,c. Skipped(c) → ¬Discovered(s,c)
core.A2.gloss  A class that carries no capability declaration and declares no interceptor name is never discovered.
core.A2.origin  io.eventbob.core/docs/domain_spec.md §5 "a class with neither is skipped, not a hard failure"

core.A3  [FOL]  ∀s,c,j. Discovered(s,c) ∧ InJar(c,j) → ∃l. CreatedFor(s,l,j) ∧ Sees(l,c)
core.A3.gloss  A discovered class, a capability class or an interceptor class, is loaded by the isolated class loader of its JAR.
core.A3.origin  io.eventbob.core/docs/domain_spec.md §2 "loaded by the JAR's isolated class loader"

core.A4  [FOL]  ∀s,l1,l2,j. CreatedFor(s,l1,j) ∧ CreatedFor(s,l2,j) → l1 = l2
core.A4.gloss  At most one isolated class loader exists per JAR, whatever the JAR contributes.
core.A4.origin  io.eventbob.core/docs/domain_spec.md §5 "the loader must create exactly one isolated class loader per JAR"

core.A5  [FOL]  ∀s,l,j1,j2. CreatedFor(s,l,j1) ∧ CreatedFor(s,l,j2) → j1 = j2
core.A5.gloss  No isolated class loader serves two JARs.
core.A5.origin  io.eventbob.core/docs/domain_spec.md §5 "sharing class loaders across JARs is forbidden"

core.A6  [FOL]  ∀s,h. Instantiated(s,h) → DiscoveryComplete(s)
core.A6.gloss  A handler or an interceptor is instantiated only in states where discovery is complete across all JARs.
core.A6.origin  io.eventbob.core/docs/domain_spec.md §5 "the discovery phase must complete across all JARs before any handler or"

core.A7  [FOL]  ∀s,h,c1,c2,j1,j2,n. InJar(c1,j1) ∧ InJar(c2,j2) ∧ c1 ≠ c2 ∧ Declares(c1,n) ∧ Declares(c2,n) → ¬Instantiated(s,h)
core.A7.gloss  If two distinct JAR classes declare the same capability name, nothing is ever instantiated.
core.A7.origin  io.eventbob.core/docs/domain_spec.md §5 "duplicate capability names and capability-annotated classes"

core.A8  [FOL]  ∀s,h,c,j. InJar(c,j) ∧ ¬Skipped(c) ∧ ¬Loadable(c) → ¬Instantiated(s,h)
core.A8.gloss  If a capability class or an interceptor class of a JAR cannot be loaded (core.V12), nothing is ever instantiated.
core.A8.origin  io.eventbob.core/docs/domain_spec.md §5 "capability-annotated classes that cannot be loaded"; "classes that declare an interceptor name and cannot be loaded"

core.A9  [FOL]  ∀s,h,j. (∀c. InJar(c,j) → Skipped(c)) → ¬Instantiated(s,h)
core.A9.gloss  If some JAR holds neither a capability class nor an interceptor class, nothing is ever instantiated.
core.A9.origin  io.eventbob.core/docs/architecture.md §3 "creates interceptors and capabilities only after every JAR passes these checks"; io.eventbob.core/docs/domain_spec.md §5 "a JAR in which every class is skipped contributes neither a capability nor an interceptor and aborts startup"

core.A10  [FOL]  ∀s,h,c1,c2,j1,j2,n. InJar(c1,j1) ∧ InJar(c2,j2) ∧ j1 ≠ j2 ∧ Declares(c1,n) ∧ Declares(c2,n) → ¬Instantiated(s,h)
core.A10.gloss  If classes in two different JARs declare the same capability name, nothing is ever instantiated.
core.A10.origin  io.eventbob.core/docs/architecture.md §5 "duplicate capability names across capabilities JARs must cause a hard"

core.A11  [FOL]  ∀s,h1,h2. Instantiated(s,h1) ∧ Instantiated(s,h2) ∧ classOf(h1) = classOf(h2) → h1 = h2
core.A11.gloss  The loader instantiates each discovered class, handler or interceptor, at most once.
core.A11.origin  io.eventbob.core/docs/domain_spec.md §2 "discovered interceptor classes and discovered handler classes are instantiated exactly once"

core.A12  [FOL]  ∀s,n1,n2,h1,h2. Bound(s,n1,h1) ∧ Bound(s,n2,h2) ∧ classOf(h1) = classOf(h2) → h1 = h2
core.A12.gloss  All names bound to handlers of one class share a single instance; the intercepted capability the loader registers per name around it is read through (core.V15).
core.A12.origin  io.eventbob.core/docs/domain_spec.md §2 "instantiated once and shared across all its registrations"; "is registered as an intercepted capability around that shared instance"

core.A13  [FOL]  ∀s,l,j,n,h. Closed(s,l) ∧ CreatedFor(s,l,j) ∧ Registered(s,n,h) ∧ InJar(classOf(h),j) → RouterClosed(s)
core.A13.gloss  The class loader of a JAR whose handler the router holds is closed only when the router is closed. core.A54 states the same for the JAR of an interceptor that applies to a capability the router holds.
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
core.T1.pre  ¬Aborted(s) ∧ ¬LoaderClosed(s) ∧ ¬(∃l. CreatedFor(s,l,j)) ∧ (∃c. InJar(c,j) ∧ ¬Skipped(c)) ∧ (∀c. InJar(c,j) ∧ ¬Skipped(c) → Loadable(c)) ∧ (∀c,n. InJar(c,j) ∧ Declares(c,n) → ImplementsHandler(c) ∧ ¬∃b. BuiltIn(n,b)) ∧ (∀c,d,n. InJar(c,j) ∧ Declares(c,n) ∧ Declares(d,n) ∧ (InJar(d,j) ∨ Discovered(s,d)) → c = d) ∧ (∀c,d,x. InJar(c,j) ∧ DeclaresIName(c,x) ∧ DeclaresIName(d,x) ∧ (InJar(d,j) ∨ Discovered(s,d)) → c = d)
core.T1.post  ∃l. ¬(∃k. CreatedFor(s,l,k)) ∧ ¬Closed(s,l) ∧ (∀c. InJar(c,j) → Sees(l,c)) ∧ (∀l2,k. CreatedFor(s',l2,k) ↔ CreatedFor(s,l2,k) ∨ (l2 = l ∧ k = j)) ∧ (∀c. Discovered(s',c) ↔ Discovered(s,c) ∨ (InJar(c,j) ∧ ¬Skipped(c))) ∧ Keeps∖{CreatedFor, Discovered}(s,s')
core.T1.gloss  A valid JAR gets a fresh isolated class loader, and its capability classes and interceptor classes become discovered; a JAR that contributes only interceptors is scanned like any other.
core.T1.origin  io.eventbob.core/docs/domain_spec.md §2 "traverse all class files in a JAR"; "and the classes that carry the interceptor-name annotation"

core.T2  InstantiateHandler(s,s',c,h) ↔ pre ∧ post
core.T2.pre  ¬Aborted(s) ∧ ¬InvalidJars ∧ DiscoveryComplete(s) ∧ Discovered(s,c) ∧ Creatable(c) ∧ classOf(h) = c ∧ ¬(∃x. Instantiated(s,x) ∧ classOf(x) = c)
core.T2.post  (∀x. Instantiated(s',x) ↔ Instantiated(s,x) ∨ x = h) ∧ (∀n,x. Bound(s',n,x) ↔ Bound(s,n,x) ∨ (x = h ∧ Declares(c,n))) ∧ Keeps∖{Instantiated, Bound}(s,s')
core.T2.gloss  One instance of a discovered class is created and bound under every capability name the class declares; an interceptor class declares none, so its instance is bound under no name.
core.T2.origin  io.eventbob.core/docs/domain_spec.md §2 "construct a single handler instance from a discovered handler class"; "discovered interceptor classes and discovered handler classes are instantiated exactly once"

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
core.A27.gloss  When a handler fails, a non-null event returned by the error callback is the routing result; an error envelope is built only when the callback returns null or throws. For a capability the loader returns, the failing handler is its intercepted capability, an interceptor's failure included (core.A50).
core.A27.origin  io.eventbob.core/docs/architecture.md §4 "handler fails → failure propagates"; "error event returned"; io.eventbob.core/docs/domain_spec.md §2 "because the error callback returned null or itself threw"

core.A28  [FOL]  ∀c,x,y. DeclaresIName(c,x) ∧ DeclaresIName(c,y) → x = y
core.A28.gloss  A class declares at most one interceptor name.
core.A28.origin  io.eventbob.core/docs/domain_spec.md §2 "so a class declares at most one interceptor name"

core.A29  [FOL]  ∀g,p,x,y,z. (Lists(g,p,x) → AspectAt(g,p)) ∧ (ListedBefore(g,p,x,y) → Lists(g,p,x) ∧ Lists(g,p,y) ∧ ¬ListedBefore(g,p,y,x)) ∧ (ListedBefore(g,p,x,y) ∧ ListedBefore(g,p,y,z) → ListedBefore(g,p,x,z)) ∧ (Lists(g,p,x) ∧ Lists(g,p,y) ∧ x ≠ y → ListedBefore(g,p,x,y) ∨ ListedBefore(g,p,y,x))
core.A29.gloss  The listed order of an aspect is a strict total order on the names it lists, so the list holds each name once; the list may be empty.
core.A29.origin  io.eventbob.core/docs/domain_spec.md §2 "the list may be empty and holds each name at most once"

core.A30  [FOL]  ∀g,n,p. Selected(g,n,p) ↔ AspectAt(g,p) ∧ Matches(g,p,n) ∧ ¬∃q. q < p ∧ AspectAt(g,q) ∧ Matches(g,q,n)
core.A30.gloss  Aspect selection selects the first aspect, in declared order, whose pattern matches the whole capability name, so at most one; an aspect with an empty list is still selected and shadows later aspects; with no matching aspect none is selected.
core.A30.origin  io.eventbob.core/docs/domain_spec.md §2 "The selected aspect is the first aspect, in declared order, whose capability-name pattern matches the whole capability name"; "An aspect with an empty list is still selected, so it shadows later aspects"

core.A31  [FOL]  ∀d. ((∃g. CreatedFrom(g,d)) ↔ ¬∃p. Faulty(d,p)) ∧ ∀p. (CreationFails(d,p) ↔ Faulty(d,p) ∧ ¬∃q. q < p ∧ Faulty(d,q))
core.A31.gloss  An aspects configuration is created from the given aspects iff no aspect is faulty; otherwise its creation fails naming the first faulty aspect by its position.
core.A31.origin  io.eventbob.core/docs/domain_spec.md §5 "An aspects configuration is checked when it is created"; "the message names the first faulty aspect by its position"

core.A32  [FOL]  ∀d,p,x. BadPattern(d,p) ∨ ListsTwice(d,p,x) → Faulty(d,p)
core.A32.gloss  An aspect with an absent, blank or invalid pattern, or one that lists a name twice, is faulty.
core.A32.origin  io.eventbob.core/docs/domain_spec.md §5 "an absent, blank or invalid capability-name pattern"; "an interceptor name listed twice in one aspect fails its creation"

core.A33  [FOL]  ∀c. InInterceptionLayer(c) → ¬Public(c)
core.A33.gloss  No Interception type is public.
core.A33.origin  io.eventbob.core/docs/architecture.md §5 "The intercepted capability implementation is hidden"

core.A34  [FOL]  (∀w,h1,h2. Intercepts(w,h1) ∧ Intercepts(w,h2) → h1 = h2) ∧ ∀v. ∃h. Intercepts(cap(v),h)
core.A34.gloss  An intercepted capability wraps exactly one handler.
core.A34.origin  io.eventbob.core/docs/architecture.md §3 "a handler that wraps one handler with the interceptors that apply to it, in listed order"

core.A35  [FOL]  ∀v,k. 1 ≤ k ∧ k ≤ size(cap(v))+1 → (Acts(v,k,ev(v)) ↔ ∀k'. 1 ≤ k' ∧ k' < k → PassesOn(v,k'))
core.A35.gloss  A step acts on the invocation's event iff every interceptor listed before it passed the event on: the first step always acts, the interceptors act in listed order, an interceptor that ends the invocation or fails on the event stops the interceptors listed after it and the handler, and when every interceptor passes the event on the handler acts.
core.A35.origin  io.eventbob.core/docs/domain_spec.md §5 "that ends the invocation or fails while acting on the event stops the interceptors listed after it and the handler from acting on that invocation"; io.eventbob.core/docs/domain_spec.md §2 "When every interceptor passes the event on, the handler acts on that same event"

core.A36  [FOL]  (∀v,k,e. Acts(v,k,e) → e = ev(v) ∧ 1 ≤ k ∧ k ≤ size(cap(v))+1) ∧ (∀v,k. PassesOn(v,k) → 1 ≤ k ∧ k ≤ size(cap(v)) ∧ Acts(v,k,ev(v)))
core.A36.gloss  Every step acts only on the invocation's event, and only an acting interceptor passes the event on.
core.A36.origin  io.eventbob.core/docs/domain_spec.md §5 "The next step passes on the event the interceptor received"

core.A37  [FOL]  ∀v,k,r. NextGives(v,k,r) ↔ PassesOn(v,k) ∧ Leaves(v,k+1,r)
core.A37.gloss  The next step gives an interceptor exactly the result of the step listed after it, success or failure, as the same instance; nothing between the steps catches, wraps or unwraps it.
core.A37.origin  io.eventbob.core/docs/domain_spec.md §2 "returns the step's result, or throws the step's failure unchanged"; io.eventbob.core/docs/domain_spec.md §5 "it never catches, wraps or unwraps a failure"

core.A38  [FOL]  ∀v,k,r1,r2. (Leaves(v,k,r1) ∧ Leaves(v,k,r2) → r1 = r2) ∧ (Leaves(v,k,r1) → Acts(v,k,ev(v)))
core.A38.gloss  Only an acting step completes, with at most one result; with core.A37 each interceptor acts on at most one result.
core.A38.origin  io.eventbob.core/docs/architecture.md §4 "each on the one result that reaches it"

core.A39  [FOL]  ∀v,r. CallerGets(v,r) ↔ Leaves(v,1,r)
core.A39.gloss  The caller of an intercepted capability receives the result the first step leaves, as the same instance.
core.A39.origin  io.eventbob.core/docs/architecture.md §4 "the caller receives the result as the interceptors leave it"; "and then the caller as the same instance"

core.A40  [FOL]  ∀v,k,r. ¬ActsAgain(v,k) ∧ (Misuse(v,k,r) → IsFailure(r) ∧ 1 ≤ k ∧ k ≤ size(cap(v)) ∧ ¬NextGives(v,k,r))
core.A40.gloss  No step is called twice in one invocation; any other use of a next step fails, and its failure is never the next step's result, so an interceptor that lets it through fails with a failure of its own.
core.A40.origin  io.eventbob.core/docs/domain_spec.md §2 "The interceptor may use it at most once, and only before it returns or throws; any other use is a failure of that interceptor"

core.A41  [FOL]  ∀v,k,l. RunsWith(v,k,l) ∧ 1 ≤ k ∧ k ≤ size(cap(v)) → l = iloader(cap(v),k)
core.A41.gloss  Each interceptor is entered with its own class loader as the thread context class loader.
core.A41.origin  io.eventbob.core/docs/architecture.md §4 "each interceptor runs with its own class loader as the thread context class loader"

core.A42  [FOL]  ∀v,l1,l2. RunsWith(v,size(cap(v))+1,l1) ∧ StartsWith(v,l2) → l1 = l2
core.A42.gloss  The wrapped handler is entered with the context class loader the invocation started with, never an interceptor's.
core.A42.origin  io.eventbob.core/docs/architecture.md §4 "the next step is entered with the one the invocation started with, so the handler runs with it"

core.A43  [FOL]  ∀v,l1,l2. 1 ≤ size(cap(v)) ∧ StartsWith(v,l1) ∧ FinishesWith(v,l2) → l1 = l2
core.A43.gloss  An intercepted capability that applies an interceptor leaves the caller's context class loader as it found it, on failure too.
core.A43.origin  io.eventbob.core/docs/architecture.md §4 "each is restored afterwards, on failure too"

core.A44  [FOL]  ∀s,h,c1,c2,j1,j2,x. InJar(c1,j1) ∧ InJar(c2,j2) ∧ (c1 ≠ c2 ∨ j1 ≠ j2) ∧ DeclaresIName(c1,x) ∧ DeclaresIName(c2,x) → ¬Instantiated(s,h)
core.A44.gloss  If two JAR classes declare the same interceptor name, within one JAR or across two, nothing is ever instantiated.
core.A44.origin  io.eventbob.core/docs/domain_spec.md §5 "duplicate interceptor names"; io.eventbob.core/docs/architecture.md §5 "two interceptors that share an interceptor name"

core.A45  [FOL]  ∀s,h,c,j,n,b. InJar(c,j) ∧ Declares(c,n) ∧ BuiltIn(n,b) → ¬Instantiated(s,h)
core.A45.gloss  If a JAR class declares a built-in capability's name, nothing is ever instantiated.
core.A45.origin  io.eventbob.core/docs/domain_spec.md §5 "a JAR capability that claims a built-in capability's name"

core.A46  [FOL]  ∀s,h,p,x. Lists(ga,p,x) ∧ ¬(∃c,j. InJar(c,j) ∧ DeclaresIName(c,x)) → ¬Instantiated(s,h)
core.A46.gloss  If an aspect of the loader's aspects configuration lists an interceptor name that no JAR contributes, nothing is ever instantiated.
core.A46.origin  io.eventbob.core/docs/domain_spec.md §5 "an aspect that lists an interceptor name no JAR contributes"

core.A47  [FOL]  (∀s,n,h. ¬InvalidJars ∧ (Bound(s,n,h) ∨ BuiltIn(n,h)) → ∃w. InterceptedAs(n,w)) ∧ (∀n,w1,w2. InterceptedAs(n,w1) ∧ InterceptedAs(n,w2) → w1 = w2) ∧ (∀n,w. InterceptedAs(n,w) → (∃c,j. InJar(c,j) ∧ Declares(c,n)) ∨ ∃h. BuiltIn(n,h)) ∧ (∀s,n,w,h. InterceptedAs(n,w) ∧ (Bound(s,n,h) ∨ BuiltIn(n,h)) → Intercepts(w,h) ∧ (size(w) = 0 → w = h))
core.A47.gloss  When loading passes its checks, the loader returns one intercepted capability under each capability name it binds or is given as built-in, and under no other name; it wraps the handler of that name, and it is that handler itself when no interceptor applies.
core.A47.origin  io.eventbob.core/docs/architecture.md §4 "each capability name, built-in or from a JAR, is registered as an intercepted capability with the interceptors"; "keeps its handler unchanged"

core.A48  [FOL]  ∀n,w. InterceptedAs(n,w) → (∀k. 1 ≤ k ∧ k ≤ size(w) → ∃c. StepIs(w,k,c)) ∧ (∀k,c1,c2. StepIs(w,k,c1) ∧ StepIs(w,k,c2) → c1 = c2) ∧ (∀k,c. StepIs(w,k,c) → 1 ≤ k ∧ k ≤ size(w) ∧ (∃j. InJar(c,j)) ∧ ∃x. DeclaresIName(c,x) ∧ AppliesTo(ga,n,x)) ∧ (∀x. AppliesTo(ga,n,x) → ∃k,c. StepIs(w,k,c) ∧ DeclaresIName(c,x)) ∧ (∀p,k1,k2,c1,c2,x1,x2. Selected(ga,n,p) ∧ StepIs(w,k1,c1) ∧ StepIs(w,k2,c2) ∧ DeclaresIName(c1,x1) ∧ DeclaresIName(c2,x2) → (k1 < k2 ↔ ListedBefore(ga,p,x1,x2)))
core.A48.gloss  The steps of the intercepted capability under name n are the interceptors whose names the aspect selected for n lists, one step per name, each an instance of a JAR class that declares that name, in listed order.
core.A48.origin  io.eventbob.core/docs/architecture.md §4 "is registered as an intercepted capability with the interceptors of the aspect it selects"; io.eventbob.core/docs/domain_spec.md §2 "exactly the interceptors it lists apply, in listed order"

core.A49  [FOL]  ∀e1,e2,r. (ret(e1) = ret(e2) → e1 = e2) ∧ ¬IsFailure(ret(e1)) ∧ (¬IsFailure(r) → ∃e. r = ret(e))
core.A49.gloss  A returned event is a result that is no failure, distinct events are distinct results, and every result that is no failure is a returned event.
core.A49.origin  io.eventbob.core/docs/domain_spec.md §2 "Its result is the event returned or the failure thrown, as the interceptors leave it"

core.A50  [FOL]  ∀s,e,v,h,r,x. Registered(s,target(e),h) ∧ ¬RouterClosed(s) ∧ Intercepts(cap(v),h) ∧ ev(v) = e → (CallerGets(v,ret(r)) → Routes(s,e,r) ∧ ¬Fails(s,e)) ∧ (CallerGets(v,x) ∧ IsFailure(x) → Fails(s,e))
core.A50.gloss  When the open router holds handler h under the target of e, an invocation that delivers e to the intercepted capability of h is that routing: the event the intercepted capability returns is the routing result, and the failure it throws is a handler failure of that routing.
core.A50.origin  io.eventbob.core/docs/architecture.md §4 "handler found by capability name; executed on a virtual thread"; "To the router it is a handler failure"

core.A51  [FOL]  ∀s,x. DiscoveryComplete(s) ∧ ¬InvalidJars ∧ (∃c,j. InJar(c,j) ∧ DeclaresIName(c,x)) ∧ ¬(∃p. Lists(ga,p,x)) → Warned(x)
core.A51.gloss  Once every JAR is scanned and passes the checks made before anything is created, the loader warns of each contributed interceptor name that no aspect lists. No axiom states that it warns in no other case.
core.A51.origin  io.eventbob.core/docs/architecture.md §4 "one that no aspect lists is logged as a warning naming its interceptor name"

core.A52  [FOL]  ∀c. MarkedNameless(c) → ¬Loadable(c)
core.A52.gloss  A class that carries the interceptor-name marker without a usable name cannot be loaded, so its JAR set is invalid (core.V43).
core.A52.origin  io.eventbob.core/docs/architecture.md §4 "declares no or a blank interceptor name"

core.A53  [FOL]  ∀c,n,x. Declares(c,n) ∧ DeclaresIName(c,x) → ¬Loadable(c)
core.A53.gloss  A class that declares both a capability and an interceptor name cannot be loaded.
core.A53.origin  io.eventbob.core/docs/architecture.md §4 "or also declares a capability"

core.A54  [FOL]  ∀s,l,j,n,h,w,k,c. Closed(s,l) ∧ CreatedFor(s,l,j) ∧ Registered(s,n,h) ∧ InterceptedAs(n,w) ∧ StepIs(w,k,c) ∧ InJar(c,j) → RouterClosed(s)
core.A54.gloss  The class loader of the JAR of an interceptor that applies to a capability the router holds is closed only when the router is closed.
core.A54.origin  io.eventbob.core/docs/domain_spec.md §5 "a handler or an interceptor may load classes and read resources from its JAR while it runs"
```

## 5. Observations

[ground] fixes its states as constants, such as s0, or binds them by ∃ inside a run fact M_k ⊨ φ; it never binds a state by ∀, and it uses ∃ only inside a run fact. [∀ code-read] starts with ∀.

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

core.O10  [∀ code-read]  ∀c,x,y. DeclaresIName(c,x) ∧ DeclaresIName(c,y) → x = y
core.O10.subject  io.eventbob.core.InterceptorName#value
core.O10.file  io.eventbob.core/src/main/java/io/eventbob/core/InterceptorName.java
core.O10.token  public @interface InterceptorName {
core.O10.check  absence @Repeatable
core.O10.gloss  DeclaresIName(c,x) iff class c is annotated @InterceptorName with value x. The annotation targets types, has one String value and is not @Repeatable, so a class carries it at most once.

core.O11  [∀ code-read]  ∀g,n,p. Selected(g,n,p) ↔ AspectAt(g,p) ∧ Matches(g,p,n) ∧ ¬∃q. q < p ∧ AspectAt(g,q) ∧ Matches(g,q,n)
core.O11.subject  io.eventbob.core.AspectsConfiguration#interceptorNamesFor
core.O11.file  io.eventbob.core/src/main/java/io/eventbob/core/AspectsConfiguration.java
core.O11.token  .matcher(capabilityName).matches()
core.O11.check  test AspectsConfigurationTest#emptyInterceptorListShadowsLaterAspects
core.O11.gloss  Selected(g,n,p) iff interceptorNamesFor(n) on g returns the list of the aspect at 1-based position p; it returns Optional.empty() when no aspect matches. Matches(g,p,n) iff the aspect's Pattern, compiled once by the constructor without flags, gives matcher(n).matches(), a whole-name match; find() is not used. The loop returns at the first match, whether or not its list is empty.

core.O12  [ground]  AspectAt(g0,1) ∧ AspectAt(g0,2) ∧ Selected(g0,n0,3)
core.O12.subject  io.eventbob.core.AspectsConfiguration#interceptorNamesFor
core.O12.file  io.eventbob.core/src/main/java/io/eventbob/core/AspectsConfiguration.java
core.O12.token  .matcher(capabilityName).matches()
core.O12.check  test AspectsConfigurationTest#patternMatchesWholeNameOnly
core.O12.gloss  g0 holds the aspects ("ech", [a]), ("echo2", [b]) and ("echo", [c]); n0 = "echo"; interceptorNamesFor("echo") returns [c]. With core.O11, neither "ech" nor "echo2" matches "echo".

core.O13  [∀ code-read]  ∀d. ((∃g. CreatedFrom(g,d)) ↔ ¬∃p. Faulty(d,p)) ∧ ∀p. (CreationFails(d,p) ↔ Faulty(d,p) ∧ ¬∃q. q < p ∧ Faulty(d,q))
core.O13.subject  io.eventbob.core.AspectsConfiguration#compile
core.O13.file  io.eventbob.core/src/main/java/io/eventbob/core/AspectsConfiguration.java
core.O13.token  compiled.add(compile(number, aspect));
core.O13.check  test AspectsConfigurationTest#reportsFirstOfTwoFaultyAspects
core.O13.gloss  The constructor numbers the aspects from 1 in list order and compiles each; compile throws IllegalArgumentException with the aspect's number at its first fault: a null aspect, a null, blank or invalid pattern, a null name list, a null or blank name, or a name seen twice in the aspect. It makes no other check, so a name listed by two aspects passes. A null list of aspects throws NullPointerException; it is no AspectsDecl.

core.O14  [∀ code-read]  ∀d,p,x. BadPattern(d,p) ∨ ListsTwice(d,p,x) → Faulty(d,p)
core.O14.subject  io.eventbob.core.AspectsConfiguration#compile
core.O14.file  io.eventbob.core/src/main/java/io/eventbob/core/AspectsConfiguration.java
core.O14.token  if (!seen.add(name)) {
core.O14.check  test AspectsConfigurationTest#rejectsNameListedTwiceInOneAspect
core.O14.gloss  compilePattern throws for a null or blank pattern and for a PatternSyntaxException; compile throws when its HashSet already holds a listed name.

core.O15  [∀ code-read]  ∀g,p,x,y,z. (Lists(g,p,x) → AspectAt(g,p)) ∧ (ListedBefore(g,p,x,y) → Lists(g,p,x) ∧ Lists(g,p,y) ∧ ¬ListedBefore(g,p,y,x)) ∧ (ListedBefore(g,p,x,y) ∧ ListedBefore(g,p,y,z) → ListedBefore(g,p,x,z)) ∧ (Lists(g,p,x) ∧ Lists(g,p,y) ∧ x ≠ y → ListedBefore(g,p,x,y) ∨ ListedBefore(g,p,y,x))
core.O15.subject  io.eventbob.core.AspectsConfiguration#compile
core.O15.file  io.eventbob.core/src/main/java/io/eventbob/core/AspectsConfiguration.java
core.O15.token  return new CompiledAspect(pattern, List.copyOf(names));
core.O15.check  test AspectsConfigurationTest#firstWholeNameMatchSelectsAspect
core.O15.gloss  A compiled aspect keeps an immutable copy of its checked name list, free of duplicates, in the given order. ListedBefore(g,p,x,y) iff x has a lower index than y in that list.

core.O16  [∀ code-read]  ∀v,k. (1 ≤ k ∧ k ≤ size(cap(v))+1 → (Acts(v,k,ev(v)) ↔ ∀k'. 1 ≤ k' ∧ k' < k → PassesOn(v,k'))) ∧ ∀e. (Acts(v,k,e) → e = ev(v) ∧ 1 ≤ k ∧ k ≤ size(cap(v))+1) ∧ (PassesOn(v,k) → 1 ≤ k ∧ k ≤ size(cap(v)) ∧ Acts(v,k,ev(v)))
core.O16.subject  io.eventbob.core.InterceptedCapability#invoke
core.O16.file  io.eventbob.core/src/main/java/io/eventbob/core/InterceptedCapability.java
core.O16.token  return applied.interceptor().intercept(invocation.event(), invocation.eventBuilder(), next);
core.O16.check  test InterceptedCapabilityTest#endingInterceptorStopsLaterInterceptorsAndCapability
core.O16.gloss  handle calls invoke(0); invoke(i) calls interceptor i+1, or the capability once i equals the list size, always with the invocation's event, event builder and dispatcher. Only Step.proceed() of interceptor i calls invoke(i+1), and Interceptor.Next has no method that takes an event. Step k of the formula is list index k-1.

core.O17  [∀ code-read]  ∀v,k,r,r2. (NextGives(v,k,r) ↔ PassesOn(v,k) ∧ Leaves(v,k+1,r)) ∧ (Leaves(v,k,r) ∧ Leaves(v,k,r2) → r = r2) ∧ (Leaves(v,k,r) → Acts(v,k,ev(v))) ∧ (CallerGets(v,r) ↔ Leaves(v,1,r))
core.O17.subject  io.eventbob.core.InterceptedCapability#proceed
core.O17.file  io.eventbob.core/src/main/java/io/eventbob/core/InterceptedCapability.java
core.O17.token  return invoke(index, invocation);
core.O17.check  absence catch\s*\(
core.O17.gloss  proceed() returns what invoke returns, and handle returns invoke(0); the class has no catch clause, only finally blocks that restore the context class loader and expire the step, so any Throwable passes unchanged, as the same instance. The cited tests InterceptedCapabilityTest#capabilityFailureReachesEachInterceptorAsSameInstance and #interceptorFailureOnResultReachesEarlierInterceptors exercise it.

core.O18  [∀ code-read]  ∀v,k,r. ¬ActsAgain(v,k) ∧ (Misuse(v,k,r) → IsFailure(r) ∧ 1 ≤ k ∧ k ≤ size(cap(v)) ∧ ¬NextGives(v,k,r))
core.O18.subject  io.eventbob.core.InterceptedCapability#proceed
core.O18.file  io.eventbob.core/src/main/java/io/eventbob/core/InterceptedCapability.java
core.O18.token  if (used.getAndSet(true)) {
core.O18.check  test InterceptedCapabilityTest#racingProceedCallsRunTheNextStepOnce
core.O18.gloss  Each interceptor call gets a new Step. Its AtomicBoolean is set by the first proceed() and by expire() in the finally of invoke; any later proceed() throws a new IllegalStateException naming the interceptor before it calls the next step. So the next step runs at most once, even when two threads call proceed() at once, and the thrown failure is a fresh instance, never the next step's result. InterceptedCapabilityTest#proceedTwiceFailsTheInterceptor covers the sequential case.

core.O19  [∀ code-read]  ∀v,k,l,l2. (RunsWith(v,k,l) ∧ 1 ≤ k ∧ k ≤ size(cap(v)) → l = iloader(cap(v),k)) ∧ (RunsWith(v,size(cap(v))+1,l) ∧ StartsWith(v,l2) → l = l2)
core.O19.subject  io.eventbob.core.InterceptedCapability#invoke
core.O19.file  io.eventbob.core/src/main/java/io/eventbob/core/InterceptedCapability.java
core.O19.token  thread.setContextClassLoader(applied.classLoader());
core.O19.check  test InterceptedCapabilityTest#interceptorRunsWithItsClassLoaderAndCapabilityWithInvocationClassLoader
core.O19.gloss  invoke sets the interceptor's class loader before calling it; proceed() sets the loader captured by handle before calling the next step, and restores that thread's previous loader afterwards, so the interceptor resumes with the loader it held when it called proceed(); an interceptor that sets the loader itself is not constrained. The capability is called within the last proceed(), or directly by handle when the list is empty, so with the captured loader, on whichever thread calls proceed(); InterceptedCapabilityTest#proceedOnAnotherThreadRestoresThatThreadsClassLoader shows this, and that the other thread gets its own loader back.

core.O20  [∀ code-read]  ∀v,l1,l2. 1 ≤ size(cap(v)) ∧ StartsWith(v,l1) ∧ FinishesWith(v,l2) → l1 = l2
core.O20.subject  io.eventbob.core.InterceptedCapability#handle
core.O20.file  io.eventbob.core/src/main/java/io/eventbob/core/InterceptedCapability.java
core.O20.token  thread.setContextClassLoader(previous);
core.O20.check  test InterceptedCapabilityTest#restoresContextClassLoaderOnFailure
core.O20.gloss  invoke(0) restores the loader it found in a finally block, so handle leaves the caller's loader on return and on throw. With an empty list, handle calls the capability directly and restores nothing, so the formula requires one interceptor.

core.O21  [∀ code-read]  ∀c. InInterceptionLayer(c) → ¬Public(c)
core.O21.subject  io.eventbob.core.InterceptedCapability#handle
core.O21.file  io.eventbob.core/src/main/java/io/eventbob/core/InterceptedCapability.java
core.O21.token  final class InterceptedCapability implements EventHandler {
core.O21.check  code-read
core.O21.gloss  InInterceptionLayer holds InterceptedCapability and its nested types. InterceptedCapability and its record AppliedInterceptor are package-private; Invocation and Step are private.

core.O22  [∀ code-read]  ∀w,h1,h2,v. (Intercepts(w,h1) ∧ Intercepts(w,h2) → h1 = h2) ∧ ∃h. Intercepts(cap(v),h)
core.O22.subject  io.eventbob.core.InterceptedCapability#capability
core.O22.file  io.eventbob.core/src/main/java/io/eventbob/core/InterceptedCapability.java
core.O22.token  private final EventHandler capability;
core.O22.check  code-read
core.O22.gloss  Intercepts(w,h) iff w is an InterceptedCapability whose final field capability holds h, or w = h is a handler that JarHandlerLoader#intercept returns unchanged (core.V70). For a JAR capability, that field, or the handler returned unchanged, is the ContextClassLoaderEventHandler that JarHandlerLoader.CapabilityClass#create wraps around h, which denotes h (core.V5). The constructor sets that field once, rejecting null, and no other code assigns it; intercept never wraps an InterceptedCapability.

core.O23  [∀ code-read]  ∀s,h,c1,c2,j1,j2,x. InJar(c1,j1) ∧ InJar(c2,j2) ∧ (c1 ≠ c2 ∨ j1 ≠ j2) ∧ DeclaresIName(c1,x) ∧ DeclaresIName(c2,x) → ¬Instantiated(s,h)
core.O23.subject  io.eventbob.core.JarHandlerLoader#scanAndLoad
core.O23.file  io.eventbob.core/src/main/java/io/eventbob/core/JarHandlerLoader.java
core.O23.token  Path previousJar = jarByInterceptorName.putIfAbsent(interceptorClass.name(), jarPath);
core.O23.check  test JarHandlerLoaderTest#loadHandlers_withDuplicateInterceptorName_throws
core.O23.gloss  scanAndLoad keys every loaded interceptor class of every JAR by its interceptor name, in a map separate from the capability names, and throws "Duplicate interceptor name: N (P1, P2)" on a second occurrence, within one JAR or across two; create, which instantiates, runs only after scanAndLoad returns.

core.O24  [∀ code-read]  ∀s,h,c,j,n,b. InJar(c,j) ∧ Declares(c,n) ∧ BuiltIn(n,b) → ¬Instantiated(s,h)
core.O24.subject  io.eventbob.core.JarHandlerLoader#scanAndLoad
core.O24.file  io.eventbob.core/src/main/java/io/eventbob/core/JarHandlerLoader.java
core.O24.token  if (builtInCapabilities.containsKey(declaration.capability())) {
core.O24.check  test JarHandlerLoaderTest#loadHandlers_withJarClaimingBuiltInName_throws
core.O24.gloss  BuiltIn(n,b) iff the builtInCapabilities map given to the constructor holds b under n. scanAndLoad throws "Duplicate capability: N (built-in, P)" when a loaded capability class declares such a name, before create runs.

core.O25  [∀ code-read]  ∀s,h,j. (∀c. InJar(c,j) → Skipped(c)) → ¬Instantiated(s,h)
core.O25.subject  io.eventbob.core.JarHandlerLoader#scanAndLoad
core.O25.file  io.eventbob.core/src/main/java/io/eventbob/core/JarHandlerLoader.java
core.O25.token  "JAR contributes neither a capability nor an interceptor: " + jarPath);
core.O25.check  test JarHandlerLoaderTest#loadHandlers_withJarContributingNeither_throws
core.O25.gloss  scan classifies each class file by its annotation descriptors; scanAndLoad throws for a JAR in which no class file carries a capability declaration or the interceptor-name annotation, before that JAR's class loader exists and before create runs.

core.O26  [∀ code-read]  ∀s,h,p,x. Lists(ga,p,x) ∧ ¬(∃c,j. InJar(c,j) ∧ DeclaresIName(c,x)) → ¬Instantiated(s,h)
core.O26.subject  io.eventbob.core.JarHandlerLoader#scanAndLoad
core.O26.file  io.eventbob.core/src/main/java/io/eventbob/core/JarHandlerLoader.java
core.O26.token  aspects.requireKnownInterceptorNames(jarByInterceptorName.keySet());
core.O26.check  test JarHandlerLoaderTest#loadHandlers_withAspectListingUnknownInterceptorName_throws
core.O26.gloss  ga is the AspectsConfiguration given to the JarHandlerLoader constructor. After every JAR is scanned, scanAndLoad passes the loaded interceptor names to requireKnownInterceptorNames, which throws "Aspect <n> lists unknown interceptor name: N" at the first aspect, in declared order, that lists another name; create runs only after scanAndLoad returns.
core.O27  [∀ code-read]  ∀n,w. InterceptedAs(n,w) → (∀k. 1 ≤ k ∧ k ≤ size(w) → ∃c. StepIs(w,k,c)) ∧ (∀k,c1,c2. StepIs(w,k,c1) ∧ StepIs(w,k,c2) → c1 = c2) ∧ (∀k,c. StepIs(w,k,c) → 1 ≤ k ∧ k ≤ size(w) ∧ (∃j. InJar(c,j)) ∧ ∃x. DeclaresIName(c,x) ∧ AppliesTo(ga,n,x)) ∧ (∀x. AppliesTo(ga,n,x) → ∃k,c. StepIs(w,k,c) ∧ DeclaresIName(c,x)) ∧ (∀p,k1,k2,c1,c2,x1,x2. Selected(ga,n,p) ∧ StepIs(w,k1,c1) ∧ StepIs(w,k2,c2) ∧ DeclaresIName(c1,x1) ∧ DeclaresIName(c2,x2) → (k1 < k2 ↔ ListedBefore(ga,p,x1,x2)))
core.O27.subject  io.eventbob.core.JarHandlerLoader#intercept
core.O27.file  io.eventbob.core/src/main/java/io/eventbob/core/JarHandlerLoader.java
core.O27.token  applied.add(interceptors.get(name));
core.O27.check  test JarHandlerLoaderTest#loadHandlers_appliesInterceptorsPerCapabilityName
core.O27.gloss  intercept takes the list aspects.interceptorNamesFor(n) returns, the selected aspect's names in listed order (core.O11, core.O15), and builds one InterceptedCapability whose k-th AppliedInterceptor is the instance created from the one loaded class declaring the k-th name; scanAndLoad has already rejected a duplicate and an unknown name (core.O23, core.O26), so interceptors.get(name) finds that class. size(w) is the list size.

core.O28  [∀ code-read]  ∀n. (∀s,h. ¬InvalidJars ∧ (Bound(s,n,h) ∨ BuiltIn(n,h)) → ∃w. InterceptedAs(n,w)) ∧ (∀w1,w2. InterceptedAs(n,w1) ∧ InterceptedAs(n,w2) → w1 = w2) ∧ (∀w. InterceptedAs(n,w) → (∃c,j. InJar(c,j) ∧ Declares(c,n)) ∨ ∃h. BuiltIn(n,h)) ∧ (∀s,w,h. InterceptedAs(n,w) ∧ (Bound(s,n,h) ∨ BuiltIn(n,h)) → Intercepts(w,h) ∧ (size(w) = 0 → w = h))
core.O28.subject  io.eventbob.core.JarHandlerLoader#create
core.O28.file  io.eventbob.core/src/main/java/io/eventbob/core/JarHandlerLoader.java
core.O28.token  handlers.put(capability, intercept(capability, handler, interceptors)));
core.O28.check  test JarHandlerLoaderTest#loadHandlers_withAspectListingNoInterceptor_registersHandlerUnchanged
core.O28.gloss  InterceptedAs(n,w) iff the map loadHandlers returns holds w under n. create puts, under each built-in name and each name a loaded capability class declares, intercept(n, handler, interceptors), and no other entry; intercept returns the handler itself when the name selects no aspect or an aspect with an empty list. create runs only after scanAndLoad passes every check. JarHandlerLoaderTest#loadHandlers_appliesSelectedInterceptorsToBuiltInCapability covers a built-in. For a JAR capability, the handler create passes to intercept is the ContextClassLoaderEventHandler that CapabilityClass#create wraps around the instance h that Bound reads; it denotes h (core.V5), so Intercepts(w,h) holds and, when size(w) = 0, w = h. The check test asserts that the handler registered unchanged is that decorator.

core.O29  [∀ code-read]  ∀s,e,v,h,r,x. Registered(s,target(e),h) ∧ ¬RouterClosed(s) ∧ Intercepts(cap(v),h) ∧ ev(v) = e → (CallerGets(v,ret(r)) → Routes(s,e,r) ∧ ¬Fails(s,e)) ∧ (CallerGets(v,x) ∧ IsFailure(x) → Fails(s,e))
core.O29.subject  io.eventbob.core.EventBob#processEvent
core.O29.file  io.eventbob.core/src/main/java/io/eventbob/core/EventBob.java
core.O29.token  return delegate.handle(event, eventBuilder, dispatcher);
core.O29.check  test EventBobTest#invokesOnErrorCallbackWhenHandlerThrows
core.O29.gloss  processEvent calls handle on the handler its map holds under the target, the intercepted capability for a capability the loader returns (core.O28); the event it returns completes the future, and any Throwable it throws enters exceptionally, the handler failure path. A null return completes the future with null, which is no Event (core.O7).

core.O30  [∀ code-read]  ∀x. Warned(x) → (∃s. DiscoveryComplete(s)) ∧ ¬InvalidJars ∧ (∃c,j. InJar(c,j) ∧ DeclaresIName(c,x)) ∧ ¬(∃p. Lists(ga,p,x))
core.O30.subject  io.eventbob.core.JarHandlerLoader#scanAndLoad
core.O30.file  io.eventbob.core/src/main/java/io/eventbob/core/JarHandlerLoader.java
core.O30.token  logger.log(Level.WARNING, "Interceptor listed by no aspect: " + interceptorClass.name()
core.O30.check  test JarHandlerLoaderTest#loadHandlers_withUnlistedInterceptor_logsWarningNamingIt
core.O30.gloss  scanAndLoad logs one WARNING "Interceptor listed by no aspect: N (P)" per loaded interceptor class whose name no aspect lists, after the loop over every JAR and after requireKnownInterceptorNames, so only when every check made before anything is created has passed; a check that fails throws first and no warning is logged. Creation, which may still abort, runs later. Only this direction is read: a JAR that is missing or cannot be read, a class entry that cannot be parsed, or a capability class whose descriptor carries no usable declaration also throws before the warning, and the condition does not carry each of these faults, so the converse (core.A51) is stronger than the code.

core.O31  [∀ code-read]  ∀c,n,x. (MarkedNameless(c) → ¬Loadable(c)) ∧ (Declares(c,n) ∧ DeclaresIName(c,x) → ¬Loadable(c))
core.O31.subject  io.eventbob.core.JarHandlerLoader#interceptorName
core.O31.file  io.eventbob.core/src/main/java/io/eventbob/core/JarHandlerLoader.java
core.O31.token  + " declares no interceptor name", cause);
core.O31.check  test JarHandlerLoaderTest#loadHandlers_withInterceptorWithoutName_throws
core.O31.gloss  scan classifies a class file by its annotation descriptors, so a class file that carries @InterceptorName is an interceptor class even when its value is unusable; interceptorName then throws "declares no interceptor name". A class file with both descriptors throws "declares both a capability and an interceptor name" (JarHandlerLoaderTest#loadHandlers_withClassDeclaringCapabilityAndInterceptor_throws). Both throw in scanAndLoad, before create runs.
```

## 6. Export

```text
core.X1  sorts State, Jar, Class, Name, Handler, ClassLoader, Event, IName, AspectsConfig, AspectsDecl, Invocation, Result

core.X2  funcs classOf, target, size, cap, ev, ret; const ga

core.X3  preds InJar, Declares, Discovered, Instantiated, Bound, CreatedFor, Closed, Registered, Routes, Fails, CallbackReturns, ErrorEnvelope, InFlight, GraceElapsed, RouterClosed, LoaderClosed, Aborted, Step, DeclaresIName, BuiltIn, MarkedNameless, AspectAt, Matches, Lists, ListedBefore, Selected, BadPattern, BadEntry, ListsTwice, CreatedFrom, Intercepts, InterceptedAs, StepIs, Acts, PassesOn, IsFailure, Leaves, NextGives, CallerGets, Warned

core.X4  defs Skipped (core.V33), DiscoveryComplete (core.V34), Miss (core.V35), Keeps_P and Keeps∖S over F (core.V37), InvalidJars (core.V43), AppliesTo (core.V63), Faulty (core.V64), Ends (core.V86), FailsOnEvent (core.V87)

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

core.X19  sentence core.A28

core.X20  sentence core.A29

core.X21  sentence core.A30

core.X22  sentence core.A31

core.X23  sentence core.A32

core.X24  sentence core.A34

core.X25  sentence core.A35

core.X26  sentence core.A36

core.X27  sentence core.A37

core.X28  sentence core.A38

core.X29  sentence core.A39

core.X30  sentence core.A47

core.X31  sentence core.A48

core.X32  sentence core.A49

core.X33  sentence core.A50

core.X34  sentence core.A51

core.X35  sentence core.A52

core.X36  sentence core.A53

core.X37  sentence core.A54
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
