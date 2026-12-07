# io.eventbob.dropwizard Theory

## 0. Identity

```text
dw.I1  artifactId = io.eventbob.dropwizard
dw.I1.origin  io.eventbob.dropwizard/pom.xml <artifactId>

dw.I2  packaging = jar
dw.I2.origin  io.eventbob.dropwizard/pom.xml <packaging>

dw.I3  kind = HTTP Integration context
dw.I3.origin  io.eventbob.dropwizard/docs/domain_spec.md §3 "Context: HTTP Integration"
```

## 1. Imports

```text
dw.U1  core: io.eventbob.core/docs/theory.md, Export core.X1–core.X37, under the Mappings of §7
dw.U1.origin  io.eventbob.dropwizard/pom.xml <dependency> io.eventbob.core, compile scope
```

## 2. Signature

```text
dw.V1  sort RemoteCapability
dw.V1.gloss  a remote capability declaration
dw.V1.origin  io.eventbob.dropwizard/docs/architecture.md §3 "a configuration value object mapping a capability name to a remote endpoint URI"

dw.V2  sort Source
dw.V2.gloss  a handler source
dw.V2.origin  io.eventbob.dropwizard/docs/domain_spec.md §1 "the assembly of a microlith from two handler sources"

dw.V3  sort Type
dw.V3.gloss  a Java type of this module or of Dropwizard
dw.V3.origin  io.eventbob.dropwizard/docs/domain_spec.md §2 "implemented as EventBobBundle"

dw.V4  func remoteName : RemoteCapability → Name
dw.V4.gloss  the capability name of remote capability declaration rc
dw.V4.origin  io.eventbob.dropwizard/docs/architecture.md §3 "mapping a capability name to a remote endpoint URI"

dw.V5  func adapterOf : RemoteCapability → Handler
dw.V5.gloss  the remote handler adapter created for declaration rc
dw.V5.origin  io.eventbob.dropwizard/docs/domain_spec.md §2 "creates one remote handler adapter per remote capability declaration"

dw.V6  func sourceOf : RemoteCapability → Source
dw.V6.gloss  the handler source that declaration rc belongs to
dw.V6.origin  io.eventbob.dropwizard/docs/domain_spec.md §1 "two handler sources — capabilities JARs and remote capability declarations"

dw.V7  const jarSource : Source
dw.V7.gloss  the JAR locations, as a handler source
dw.V7.origin  io.eventbob.dropwizard/docs/domain_spec.md §2 "receives JAR locations and remote capability declarations as constructor arguments"

dw.V8  const healthcheck : Name
dw.V8.gloss  the capability name of the healthcheck capability
dw.V8.origin  io.eventbob.dropwizard/docs/domain_spec.md §2 "The infrastructure-owned capability that returns system health status"

dw.V9  const hc : Handler
dw.V9.gloss  the healthcheck handler instance
dw.V9.origin  io.eventbob.dropwizard/docs/architecture.md §3 "HealthcheckHandler: implements the handler integration contract"

dw.V10  const EventBobBundle : Type
dw.V10.gloss  the wiring configuration type
dw.V10.origin  io.eventbob.dropwizard/docs/domain_spec.md §2 "implemented as EventBobBundle, a `ConfiguredBundle<Configuration>` and `Managed`"

dw.V11  const Managed : Type
dw.V11.gloss  the Dropwizard lifecycle contract io.dropwizard.lifecycle.Managed
dw.V11.origin  io.eventbob.dropwizard/docs/domain_spec.md §2 "implemented as EventBobBundle, a `ConfiguredBundle<Configuration>` and `Managed`"

dw.V12  pred SuppliedJar ⊆ Jar
dw.V12.gloss  JAR j is among the JAR locations given to the wiring configuration, whatever it contributes
dw.V12.origin  io.eventbob.dropwizard/docs/domain_spec.md §5 "JAR locations and remote capability declarations may each be"

dw.V13  pred SuppliedRemote ⊆ RemoteCapability
dw.V13.gloss  declaration rc is among the remote capability declarations given to the wiring configuration
dw.V13.origin  io.eventbob.dropwizard/docs/domain_spec.md §5 "JAR locations and remote capability declarations may each be"

dw.V14  pred Implements ⊆ Type × Type
dw.V14.gloss  type t implements type u
dw.V14.origin  io.eventbob.dropwizard/docs/architecture.md §1 "a `ConfiguredBundle<Configuration>` and `Managed` implementation"

dw.V15  pred Merged ⊆ State × Name × Handler
dw.V15.gloss  in state s, the wiring configuration's single capability registry maps name n to handler h
dw.V15.origin  io.eventbob.dropwizard/docs/domain_spec.md §2 "into a single capability registry before building the router"

dw.V16  pred RouterBuilt ⊆ State
dw.V16.gloss  by state s, the router has been built
dw.V16.origin  io.eventbob.dropwizard/docs/domain_spec.md §5 "must cause a hard failure before the router is built"

dw.V17  pred AssemblyAborted ⊆ State
dw.V17.gloss  by state s, startup has aborted
dw.V17.origin  io.eventbob.dropwizard/docs/architecture.md §1 "or a remote capability must be supplied, or startup aborts"

dw.V18  pred ServerStarted ⊆ State
dw.V18.gloss  by state s, the server has started
dw.V18.origin  io.eventbob.dropwizard/docs/architecture.md §4 "Dropwizard exits before the server starts"

dw.V19  pred HttpReplied ⊆ State × Event × Event
dw.V19.gloss  by state s, the inbound endpoint has replied to event e with the wire form of event r
dw.V19.origin  io.eventbob.dropwizard/docs/domain_spec.md §2 "invokes the router, and serialises the result back to wire format"

dw.V20  def ∀x,n. Offers(x,n) ↔ (x = jarSource ∧ ∃c,j. SuppliedJar(j) ∧ InJar(c,j) ∧ Declares(c,n)) ∨ (∃rc. SuppliedRemote(rc) ∧ sourceOf(rc) = x ∧ remoteName(rc) = n)
dw.V20.gloss  handler source x contributes a capability named n
dw.V20.origin  io.eventbob.dropwizard/docs/domain_spec.md §2 "collects all handler sources, loads them, rejects capability names repeated across handler sources"

dw.V21  def ∀x. Supplied(x) ↔ (x = jarSource ∧ ∃c,j,n. SuppliedJar(j) ∧ InJar(c,j) ∧ Declares(c,n)) ∨ (∃rc. SuppliedRemote(rc) ∧ sourceOf(rc) = x)
dw.V21.gloss  handler source x supplies a capability: for the JAR locations, some supplied JAR contributes a capability, so a JAR that contributes only interceptors does not count; for remote declarations, the list is neither null nor empty
dw.V21.origin  io.eventbob.dropwizard/docs/architecture.md §1 "but the JARs must contribute a capability or a remote capability must be supplied"; io.eventbob.dropwizard/docs/domain_spec.md §5 "a JAR that contributes only interceptors does not count"

dw.V22  def DuplicateAcrossSources ↔ ∃x,y,n. x ≠ y ∧ Offers(x,n) ∧ Offers(y,n)
dw.V22.gloss  two distinct handler sources contribute the same capability name
dw.V22.origin  io.eventbob.dropwizard/docs/domain_spec.md §5 "whether they come from one handler source or from different ones"

dw.V23  def JarsLoaded(s) ↔ DiscoveryComplete(s) ∧ ∀c. Discovered(s,c) → ∃h. Instantiated(s,h) ∧ classOf(h) = c
dw.V23.gloss  in state s, the JAR loader has returned its capability map: every discovered capability class and interceptor class is instantiated, and the map holds the bound capabilities with the built-in ones (core.V88)
dw.V23.origin  io.eventbob.dropwizard/docs/architecture.md §4 "invokes `HandlerLoader.jarLoader`, receives a capability map"

dw.V24  pred StepDw ⊆ State × State
dw.V24.gloss  one transition of a Dropwizard-hosted microlith; fixed by dw.A19; distinct from core Step
dw.V24.origin  method: the transition relation over which §4 Transformations are stated

dw.V25  def F_dw = {Merged, RouterBuilt, AssemblyAborted, ServerStarted, HttpReplied}; Keeps_P as in core.V37 for P ∈ F_dw; KeepsDw(s,s') ↔ ⋀_{P ∈ F_dw} Keeps_P(s,s'); Keeps∖S in a dw post ranges over F ∪ F_dw; in a core post it keeps its core.V37 meaning
dw.V25.gloss  frame abbreviations for dw posts and for core Steps run inside dw
dw.V25.origin  method: frame abbreviation for §4 posts

dw.V26  def [TC]  ∀s,s'. AssembleMicrolith(s,s') ↔ ∃t1,t2,t3,t4. StartMicrolith(s,t1) ∧ KeepsDw(s,t1) ∧ RegisterJarCapabilities(t1,t2) ∧ RegisterRemoteCapabilities(t2,t3) ∧ BuildRouter(t3,t4) ∧ StartServer(t4,s')
dw.V26.gloss  the successful startup: JAR loading, which returns the healthcheck with the JAR capabilities, each intercepted as the aspects configuration read before it selects (dw.A23), then their registration, remote registration, router, server
dw.V26.origin  io.eventbob.dropwizard/docs/architecture.md §4 "loads all handler sources and registers a ready EventBob router with Jersey"

dw.V27  def [TC]  ∀s,s',e,r. ProcessInboundHttpEvent(s,s',e,r) ↔ ServerStarted(s) ∧ ∃t. RouteInbound(s,t,e,r) ∧ KeepsDw(s,t) ∧ ReplyOverHttp(t,s',e,r)
dw.V27.gloss  an inbound event is routed and its result is returned as the reply
dw.V27.origin  io.eventbob.dropwizard/docs/architecture.md §4 "EventResource routes it through the router and returns the response"

dw.V28  def DuplicateRemote ↔ ∃rc1,rc2. rc1 ≠ rc2 ∧ SuppliedRemote(rc1) ∧ SuppliedRemote(rc2) ∧ remoteName(rc1) = remoteName(rc2)
dw.V28.gloss  two distinct supplied remote capability declarations carry the same capability name
dw.V28.origin  io.eventbob.dropwizard/docs/domain_spec.md §5 "The remote loader rejects a name repeated within its remote capability declarations"
dw.V29  pred LocationGiven
dw.V29.gloss  nullary: the wiring configuration is given an aspects configuration location that is neither null nor blank
dw.V29.origin  io.eventbob.dropwizard/docs/architecture.md §1 "It may also take the location of an aspects configuration as a third constructor argument"; §4 "the location is null or blank, or the two-argument constructor is used"

dw.V30  pred AspectsUnreadable
dw.V30.gloss  nullary: the file at the given aspects configuration location cannot be read
dw.V30.origin  io.eventbob.dropwizard/docs/architecture.md §3 "A file that cannot be read fails with"

dw.V31  pred AspectsMalformed
dw.V31.gloss  nullary: the file at the given location is read, but it is not one YAML document whose single key aspects holds a list of entries, each with exactly the keys capabilityNamePattern and interceptorNames, of string values
dw.V31.origin  io.eventbob.dropwizard/docs/architecture.md §3 "The file is one YAML document with the single key `aspects`"; "a document of any other shape"

dw.V32  const gd : AspectsDecl
dw.V32.gloss  the aspects the reader builds from a well-formed file, in declared order, before core checks them; core.V53
dw.V32.origin  io.eventbob.dropwizard/docs/architecture.md §3 "and builds core's aspects configuration from it"

dw.V33  def ReadFails ↔ LocationGiven ∧ (AspectsUnreadable ∨ AspectsMalformed ∨ ∃p. Faulty(gd,p))
dw.V33.gloss  the aspects configuration at the given location fails: it cannot be read, is malformed, or core rejects one of its aspects (core.V64, core.A31)
dw.V33.origin  io.eventbob.dropwizard/docs/architecture.md §4 "Alternate: aspects configuration unreadable or malformed"; "Alternate: invalid aspect"
```

## 3. Axioms

```text
dw.A1  [FOL]  ∀s. DuplicateAcrossSources → ¬RouterBuilt(s)
dw.A1.gloss  If two handler sources contribute the same name, the router is never built.
dw.A1.origin  io.eventbob.dropwizard/docs/domain_spec.md §5 "whether they come from one handler source or from different ones"; "a duplicate must cause a hard failure before the router is built"

dw.A2  [FOL]  ∀s,x. Offers(x,healthcheck) → ¬RouterBuilt(s)
dw.A2.gloss  If a handler source contributes the healthcheck name, the router is never built: the JAR loader rejects such a JAR capability (core.A45, dw.A22), and the wiring configuration such a remote capability.
dw.A2.origin  io.eventbob.dropwizard/docs/domain_spec.md §5 "no handler source may suppress or override it"

dw.A3  [FOL]  ∀s. ¬(∃x. Supplied(x)) → ¬RouterBuilt(s)
dw.A3.gloss  If the JARs contribute no capability and no remote capability is supplied, the router is never built; the check runs after the JARs are loaded.
dw.A3.origin  io.eventbob.dropwizard/docs/domain_spec.md §5 "if the JARs contribute no capability and no remote capability is supplied, startup aborts"; "after the JARs are loaded and before the router is built"

dw.A4  [FOL]  ∀x. x = jarSource ∨ ∃rc. x = sourceOf(rc)
dw.A4.gloss  A handler source is the JAR locations or a source of remote capability declarations; the healthcheck is none.
dw.A4.origin  io.eventbob.dropwizard/docs/domain_spec.md §5 "the built-in healthcheck does not count as a supplied handler source"

dw.A5  [FOL]  ∀rc. sourceOf(rc) ≠ jarSource
dw.A5.gloss  No remote capability declaration belongs to the JAR source.
dw.A5.origin  io.eventbob.dropwizard/docs/domain_spec.md §1 "two handler sources — capabilities JARs and remote capability declarations"

dw.A6  [FOL]  ∀s. RouterBuilt(s) → Registered(s,healthcheck,hc)
dw.A6.gloss  A built router holds the healthcheck handler under the healthcheck name.
dw.A6.origin  io.eventbob.dropwizard/docs/domain_spec.md §5 "The healthcheck capability is unconditional"

dw.A7  [FOL]  ∀s. RouterBuilt(s) → Merged(s,healthcheck,hc)
dw.A7.gloss  The healthcheck is in the registry whenever the router is built.
dw.A7.origin  io.eventbob.dropwizard/docs/domain_spec.md §5 "its registration must always precede router construction"

dw.A8  [FOL]  ∀s,n,h. RouterBuilt(s) → (Registered(s,n,h) ↔ Merged(s,n,h))
dw.A8.gloss  The built router holds exactly the merged registry.
dw.A8.origin  io.eventbob.dropwizard/docs/domain_spec.md §2 "merges them, with the healthcheck capability, into a single capability registry before building the router"

dw.A9  [FOL]  ∀s,rc. RouterBuilt(s) ∧ SuppliedRemote(rc) → Registered(s,remoteName(rc),adapterOf(rc))
dw.A9.gloss  Each supplied remote declaration's adapter is registered under its declared name.
dw.A9.origin  io.eventbob.dropwizard/docs/architecture.md §2 "each adapter is registered under the declared capability name"

dw.A10  [FOL]  ∀s,n,h. RouterBuilt(s) ∧ Bound(s,n,h) → Registered(s,n,h)
dw.A10.gloss  Every capability the JAR loader binds is registered; the built-in healthcheck of that map is dw.A6.
dw.A10.origin  io.eventbob.dropwizard/docs/architecture.md §4 "receives a capability map, registers all entries"

dw.A11  [FOL]  ∀s,l,j. CreatedFor(s,l,j) → SuppliedJar(j)
dw.A11.gloss  Every isolated class loader belongs to a supplied JAR.
dw.A11.origin  io.eventbob.dropwizard/docs/architecture.md §5 "creates no class loader of its own"

dw.A12  [FOL]  ∀s,l,j. RouterBuilt(s) ∧ CreatedFor(s,l,j) ∧ Closed(s,l) → RouterClosed(s)
dw.A12.gloss  Once the router is built, a JAR's class loader is closed only after the router is closed.
dw.A12.origin  io.eventbob.dropwizard/docs/domain_spec.md §5 "on teardown it closes the router first"

dw.A13  [FOL]  ∀s. AssemblyAborted(s) → ¬ServerStarted(s)
dw.A13.gloss  An aborted startup never starts the server.
dw.A13.origin  io.eventbob.dropwizard/docs/architecture.md §4 "Dropwizard exits before the server starts"

dw.A14  [FOL]  ∀s. ServerStarted(s) → RouterBuilt(s)
dw.A14.gloss  The server starts only with a built router.
dw.A14.origin  io.eventbob.dropwizard/docs/architecture.md §4 "registers a ready EventBob router with Jersey"

dw.A15  [FOL]  ∀s,e,r. HttpReplied(s,e,r) → ∃t. Routes(t,e,r)
dw.A15.gloss  The inbound endpoint replies with the routing result.
dw.A15.origin  io.eventbob.dropwizard/docs/domain_spec.md §2 "invokes the router, and serialises the result back to wire format"

dw.A16  [FOL]  Implements(EventBobBundle, Managed)
dw.A16.gloss  The wiring configuration type implements the Dropwizard lifecycle contract.
dw.A16.origin  io.eventbob.dropwizard/docs/architecture.md §1 "a `ConfiguredBundle<Configuration>` and `Managed` implementation"
```

### HS1 — one remote list is one handler source

```text
dw.A17  [FOL][HS1]  ∀rc1,rc2. sourceOf(rc1) = sourceOf(rc2)
dw.A17.gloss  All remote capability declarations form one handler source.
dw.A17.origin  io.eventbob.dropwizard/docs/architecture.md §1 "EventBobBundle takes two handler sources"; docs/business_use_cases.md "Given two handler sources declare the same capability name"
```

### HS2 — each remote declaration is one handler source

```text
dw.A18  [FOL][HS2]  ∀rc1,rc2. sourceOf(rc1) = sourceOf(rc2) → rc1 = rc2
dw.A18.gloss  Each remote capability declaration is its own handler source.
dw.A18.origin  docs/business_use_cases.md "Given two handler sources declare the same capability name"
```

## 4. Transformations

```text
dw.T1  none: retired; the wiring configuration no longer seeds its registry with the healthcheck, which reaches the registry through the JAR loader's map (dw.A22, dw.T2)

dw.T2  RegisterJarCapabilities(s,s') ↔ pre ∧ post
dw.T2.pre  ¬RouterBuilt(s) ∧ ¬AssemblyAborted(s) ∧ ¬Aborted(s) ∧ JarsLoaded(s) ∧ (∃x. Supplied(x)) ∧ ¬(∃n,h. Merged(s,n,h))
dw.T2.post  (∀n,h. Merged(s',n,h) ↔ Bound(s,n,h) ∨ BuiltIn(n,h)) ∧ Keeps∖{Merged}(s,s')
dw.T2.gloss  After the capability check passes, the JAR loader's map, the capabilities from the JARs with the built-in healthcheck, becomes the registry.
dw.T2.origin  io.eventbob.dropwizard/docs/architecture.md §2 "it loads the capabilities from the JARs, the healthcheck among them"; "it then registers the capabilities from the JARs"

dw.T3  RegisterRemoteCapabilities(s,s') ↔ pre ∧ post
dw.T3.pre  Merged(s,healthcheck,hc) ∧ ¬RouterBuilt(s) ∧ ¬AssemblyAborted(s) ∧ JarsLoaded(s) ∧ (∀n,h. Bound(s,n,h) → Merged(s,n,h)) ∧ (∀rc,x. SuppliedRemote(rc) → ¬Merged(s,remoteName(rc),x))
dw.T3.post  (∀n,h. Merged(s',n,h) ↔ Merged(s,n,h) ∨ ∃rc. SuppliedRemote(rc) ∧ n = remoteName(rc) ∧ h = adapterOf(rc)) ∧ Keeps∖{Merged}(s,s')
dw.T3.gloss  One remote handler adapter per supplied remote declaration joins the registry under its declared name.
dw.T3.origin  io.eventbob.dropwizard/docs/architecture.md §2 "then one HttpEventHandlerAdapter per remote capability via RemoteHandlerLoader"

dw.T4  BuildRouter(s,s') ↔ pre ∧ post
dw.T4.pre  ¬RouterBuilt(s) ∧ ¬AssemblyAborted(s) ∧ JarsLoaded(s) ∧ Merged(s,healthcheck,hc) ∧ (∀n,h. Bound(s,n,h) → Merged(s,n,h)) ∧ (∀rc. SuppliedRemote(rc) → Merged(s,remoteName(rc),adapterOf(rc))) ∧ ¬DuplicateAcrossSources ∧ ¬DuplicateRemote ∧ ¬(∃x. Offers(x,healthcheck))
dw.T4.post  RouterBuilt(s') ∧ (∀n,h. Registered(s',n,h) ↔ Merged(s,n,h)) ∧ Keeps∖{RouterBuilt, Registered}(s,s')
dw.T4.gloss  The router is built from the merged registry.
dw.T4.origin  io.eventbob.dropwizard/docs/domain_spec.md §2 "and produces a ready router"

dw.T5  AbortAssembly(s,s') ↔ pre ∧ post
dw.T5.pre  ¬RouterBuilt(s) ∧ ¬AssemblyAborted(s) ∧ ((JarsLoaded(s) ∧ ¬(∃x. Supplied(x))) ∨ Aborted(s) ∨ DuplicateAcrossSources ∨ DuplicateRemote ∨ ∃x. Offers(x,healthcheck))
dw.T5.post  AssemblyAborted(s') ∧ LoaderClosed(s') ∧ (∀l. Closed(s',l) ↔ Closed(s,l) ∨ ∃j. CreatedFor(s,l,j)) ∧ Keeps∖{AssemblyAborted, LoaderClosed, Closed}(s,s')
dw.T5.gloss  Startup aborts, the no-capability case only after the JARs are loaded; the JAR loader, created before every check, is closed before the failure is rethrown.
dw.T5.origin  io.eventbob.dropwizard/docs/architecture.md §2 "on any failure the loader is closed before the failure is rethrown"; io.eventbob.dropwizard/docs/architecture.md §4 "Alternate: no capability supplied"; "throws `IllegalStateException` after loading the JARs and closes the loader"

dw.T6  StartServer(s,s') ↔ pre ∧ post
dw.T6.pre  RouterBuilt(s) ∧ ¬ServerStarted(s) ∧ ¬RouterClosed(s)
dw.T6.post  ServerStarted(s') ∧ Keeps∖{ServerStarted}(s,s')
dw.T6.gloss  The server starts with the router registered.
dw.T6.origin  io.eventbob.dropwizard/docs/architecture.md §4 "registers a ready EventBob router with Jersey"

dw.T7  ReplyOverHttp(s,s',e,r) ↔ pre ∧ post
dw.T7.pre  ServerStarted(s) ∧ ¬RouterClosed(s) ∧ Routes(s,e,r)
dw.T7.post  (∀x,y. HttpReplied(s',x,y) ↔ HttpReplied(s,x,y) ∨ (x = e ∧ y = r)) ∧ Keeps∖{HttpReplied}(s,s')
dw.T7.gloss  The inbound endpoint returns the routing result of e as wire format.
dw.T7.origin  io.eventbob.dropwizard/docs/domain_spec.md §2 "invokes the router, and serialises the result back to wire format"

dw.T8  StopLibrary(s,s') ↔ pre ∧ post
dw.T8.pre  RouterBuilt(s) ∧ ¬RouterClosed(s)
dw.T8.post  ShutdownMicrolith(s,s') ∧ KeepsDw(s,s')
dw.T8.gloss  The registered Managed instance closes the router, then the capabilities JAR loader.
dw.T8.origin  io.eventbob.dropwizard/docs/architecture.md §4 "closes the router, then the capabilities JAR loader"

dw.T9  AbortReadingAspects(s,s') ↔ pre ∧ post
dw.T9.pre  ¬RouterBuilt(s) ∧ ¬AssemblyAborted(s) ∧ ReadFails ∧ ¬(∃l,j. CreatedFor(s,l,j))
dw.T9.post  AssemblyAborted(s') ∧ Keeps∖{AssemblyAborted}(s,s')
dw.T9.gloss  The aspects configuration fails to be read or created: eventBob throws before the JAR loader exists, so no class loader is opened or closed, the bundle is not used up, and Dropwizard exits before the server starts.
dw.T9.origin  io.eventbob.dropwizard/docs/architecture.md §4 "Alternate: aspects configuration unreadable or malformed"; "Alternate: invalid aspect"; §2 "a failure to read the aspects configuration comes first and does not use it up"

dw.A19  [FOL][closed-world]  ∀s,s'. StepDw(s,s') ↔ (¬ReadFails ∧ ((∃j. ScanJarForHandlers(s,s',j)) ∨ (∃c,h. InstantiateHandler(s,s',c,h)) ∨ AbortStartup(s,s')) ∧ ¬(∃n,h. Merged(s,n,h)) ∧ ¬RouterBuilt(s) ∧ ¬AssemblyAborted(s) ∧ KeepsDw(s,s')) ∨ (RouterBuilt(s) ∧ ((∃e. RouteEvent.begin(s,s',e)) ∨ (∃e,r. RouteEvent.end(s,s',e,r)) ∨ (∃e,r. ProduceErrorEnvelope(s,s',e,r))) ∧ KeepsDw(s,s')) ∨ (¬ReadFails ∧ (RegisterJarCapabilities(s,s') ∨ AbortAssembly(s,s'))) ∨ RegisterRemoteCapabilities(s,s') ∨ BuildRouter(s,s') ∨ AbortReadingAspects(s,s') ∨ StartServer(s,s') ∨ (∃e,r. ReplyOverHttp(s,s',e,r)) ∨ StopLibrary(s,s')
dw.A19.gloss  A dw transition is a guarded core loading or routing Step, or one of the eight dw Transformations, and nothing else. Core loading runs before the registry holds any entry. When the aspects configuration fails (dw.V33), eventBob stops before the loader exists: no core loading, registration of JAR capabilities or AbortAssembly step occurs, and AbortReadingAspects (dw.T9) aborts.
dw.A19.origin  io.eventbob.dropwizard/docs/architecture.md §4 "Use Case: Assemble Microlith" → core.T1, core.T2, core.T7, dw.T2–dw.T6, dw.T9; "Use Case: Process Inbound HTTP Event" → core.T3, core.T4, core.T5, dw.T7; "Use Case: Forward Event to Remote Capability" → core.T4, core.T5 for an event whose target is registered to adapterOf(rc); "Use Case: Shut Down Library" → dw.T8

dw.A20  [FOL]  ∀s. InvalidJars → ¬RouterBuilt(s)
dw.A20.gloss  If loading fails on an invalid set of supplied JARs (core.V43), including a JAR that contributes neither a capability nor an interceptor and a JAR capability named healthcheck (dw.A22), the router is never built; InvalidJars is read under dw.M2.
dw.A20.origin  io.eventbob.dropwizard/docs/architecture.md §4 "loading fails → the capabilities JAR loader aborts"; io.eventbob.dropwizard/docs/domain_spec.md §2 "loads them, rejects capability names repeated across handler sources, and produces a ready router"

dw.A21  [FOL]  ∀s. DuplicateRemote → ¬RouterBuilt(s)
dw.A21.gloss  If two remote capability declarations share a name, the router is never built.
dw.A21.origin  io.eventbob.dropwizard/docs/domain_spec.md §5 "No two capability declarations may carry the same capability name, whether they come from one handler source"; "The remote loader rejects a name repeated within its remote capability declarations"

dw.A22  [FOL]  ∀n,h. BuiltIn(n,h) ↔ n = healthcheck ∧ h = hc
dw.A22.gloss  The wiring configuration creates the JAR loader with one built-in capability, the healthcheck, so the loader returns it with the JAR capabilities, intercepted like them; the aspects configuration given with it is dw.A23.
dw.A22.origin  io.eventbob.dropwizard/docs/architecture.md §2 "with that aspects configuration and the built-in healthcheck"; io.eventbob.dropwizard/docs/domain_spec.md §2 "The wiring configuration passes it to the JAR loader, which returns it with the JAR capabilities"
dw.A23  [FOL]  (∀p. ¬LocationGiven → ¬AspectAt(ga,p)) ∧ (LocationGiven ∧ ¬ReadFails → CreatedFrom(ga,gd))
dw.A23.gloss  The wiring configuration gives the JAR loader the aspects configuration created from the file at its location, and, without a location, an aspects configuration with no aspect.
dw.A23.origin  io.eventbob.dropwizard/docs/architecture.md §2 "reads the aspects configuration from that location (empty when the location is null or blank)"; §4 "the loader receives an aspects configuration without aspects"; §3 "and builds core's aspects configuration from it"

dw.A24  [FOL]  ∀s. ReadFails → ¬RouterBuilt(s)
dw.A24.gloss  If the aspects configuration fails, the router is never built.
dw.A24.origin  io.eventbob.dropwizard/docs/architecture.md §4 "before any loader exists"; "Dropwizard exits before the server starts"
```

## 5. Observations

[ground] fixes its states as constants, such as s0, or binds them by ∃ inside a run fact M_k ⊨ φ; it never binds a state by ∀, and it uses ∃ only inside a run fact. [∀ code-read] starts with ∀.

```text
dw.O1  [∀ code-read]  ∀s. DuplicateRemote → ¬RouterBuilt(s)
dw.O1.subject  io.eventbob.dropwizard.loader.RemoteHandlerLoader#loadHandlers
dw.O1.file  io.eventbob.dropwizard/src/main/java/io/eventbob/dropwizard/loader/RemoteHandlerLoader.java
dw.O1.token  uris.putIfAbsent(capability.name(), capability.uri())
dw.O1.check  code-read
dw.O1.gloss  loadHandlers keeps the first URI per name; on a repeated name it throws IllegalStateException("Duplicate capability: <name> (<uri1>, <uri2>)") before it returns a map, so EventBobBundle never reaches the router build.

dw.O2  [∀ code-read]  ∀s,s'. AbortAssembly(s,s') → ¬(∃x. Supplied(x)) ∨ Aborted(s) ∨ (∃x. Offers(x,healthcheck)) ∨ (∃n,rc. Offers(jarSource,n) ∧ SuppliedRemote(rc) ∧ remoteName(rc) = n) ∨ DuplicateRemote ∨ RouterBuilt(s) ∨ AssemblyAborted(s)
dw.O2.subject  io.eventbob.dropwizard.EventBobBundle#eventBob
dw.O2.file  io.eventbob.dropwizard/src/main/java/io/eventbob/dropwizard/EventBobBundle.java
dw.O2.token  allHandlers.putIfAbsent(entry.getKey(), entry.getValue()) != null
dw.O2.check  code-read
dw.O2.gloss  eventBob throws when an earlier call has already created a loader (single-use IllegalStateException, which runs first), when JAR loading fails, when the JARs contribute no capability and no remote capability is supplied (dw.O13), when RemoteHandlerLoader rejects a repeated remote name, or when register rejects a remote name already in the JAR loader's map. The JAR loader rejects a repeated JAR name and a JAR capability named healthcheck, and the remote loader a repeated remote name, so only a remote name equal to a JAR capability or to healthcheck reaches register. Capability names are non-blank by construction, so EventBob.Builder#handler raises nothing here.

dw.O3  [∀ code-read]  ∀n,h. BuiltIn(n,h) ↔ n = healthcheck ∧ h = hc
dw.O3.subject  io.eventbob.dropwizard.EventBobBundle#eventBob
dw.O3.file  io.eventbob.dropwizard/src/main/java/io/eventbob/dropwizard/EventBobBundle.java
dw.O3.token  Map.of(HEALTHCHECK, healthcheckHandler));
dw.O3.check  code-read
dw.O3.gloss  eventBob creates the JAR loader with HandlerLoader.jarLoader(handlerJarPaths, aspects, Map.of("healthcheck", healthcheckHandler)), where aspects is what readAspects returns (dw.O14); the bundle registers the loader's map as it is (new HashMap<>(jarHandlers)) and never puts the healthcheck itself, so the healthcheck reaches the router intercepted like the JAR capabilities.

dw.O4  [ground]  ¬Implements(EventBobBundle, Managed)
dw.O4.subject  io.eventbob.dropwizard.EventBobBundle#run
dw.O4.file  io.eventbob.dropwizard/src/main/java/io/eventbob/dropwizard/EventBobBundle.java
dw.O4.token  .manage(new Managed() {
dw.O4.check  absence implements[^{]*Managed
dw.O4.gloss  EventBobBundle implements only ConfiguredBundle<Configuration>; run registers an anonymous Managed instance with the lifecycle.

dw.O5  [∀ code-read]  ∀s,e,r. HttpReplied(s,e,r) → ∃t. Routes(t,e,r) ∧ ¬∃x. CallbackReturns(t,e,x)
dw.O5.subject  io.eventbob.dropwizard.EventResource#processEvent
dw.O5.file  io.eventbob.dropwizard/src/main/java/io/eventbob/dropwizard/EventResource.java
dw.O5.token  .processEvent(event, (error, originalEvent) -> null)
dw.O5.check  code-read
dw.O5.gloss  The inbound endpoint routes every event with an error callback that returns null; the formula speaks of the routing state whose result the reply carries (dw.A15).

dw.O6  [∀ code-read]  ∀s,e,r. HttpReplied(s,e,r) → ∃t. Routes(t,e,r)
dw.O6.subject  io.eventbob.dropwizard.EventResource#processEvent
dw.O6.file  io.eventbob.dropwizard/src/main/java/io/eventbob/dropwizard/EventResource.java
dw.O6.token  .thenApply(EventDto::fromEvent)
dw.O6.check  code-read
dw.O6.gloss  The reply body is EventDto.fromEvent applied to the value of the router's future.

dw.O7  [∀ code-read]  ∀s,s',e. ServerStarted(s) ∧ ¬(∃t,r. Routes(t,e,r)) → ¬∃r. HttpReplied(s',e,r)
dw.O7.subject  io.eventbob.dropwizard.adapter.EventDto#fromEvent
dw.O7.file  io.eventbob.dropwizard/src/main/java/io/eventbob/dropwizard/adapter/EventDto.java
dw.O7.token  event.getSource(),
dw.O7.check  code-read
dw.O7.gloss  fromEvent dereferences its argument; a null routing result raises NullPointerException inside thenApply, the future completes exceptionally, and no wire-format event is written.

dw.O8  [ground]  Offers(jarSource,n0) ∧ SuppliedRemote(rc0) ∧ remoteName(rc0) = n0 ∧ ¬RouterBuilt(s1)
dw.O8.subject  io.eventbob.dropwizard.EventBobBundle#register
dw.O8.file  io.eventbob.dropwizard/src/main/java/io/eventbob/dropwizard/EventBobBundle.java
dw.O8.token  "Duplicate capability: " + entry.getKey()
dw.O8.check  test EventBobBundleTest#shouldThrowOnDuplicateCapabilityAcrossJarAndRemote
dw.O8.gloss  n0 = "dup": a capabilities JAR and a remote declaration rc0 both declare it; eventBob throws IllegalStateException; s1 is the state after that call.

dw.O9  [ground]  RouterClosed(s1) ∧ ¬LoaderClosed(s1) ∧ LoaderClosed(s2)
dw.O9.subject  io.eventbob.dropwizard.EventBobBundle#run
dw.O9.file  io.eventbob.dropwizard/src/main/java/io/eventbob/dropwizard/EventBobBundle.java
dw.O9.token  eb.close();
dw.O9.check  test EventBobBundleTest#stop_closesEventBobBeforeTheCapabilitiesJarLoader
dw.O9.gloss  s1, s2: successive states of one Managed.stop() call; EventBob.close() returns before the capabilities JAR loader is closed.

dw.O10  [ground]  SuppliedRemote(rc1) ∧ SuppliedRemote(rc2) ∧ rc1 ≠ rc2 ∧ remoteName(rc1) = remoteName(rc2) ∧ ¬RouterBuilt(s1)
dw.O10.subject  io.eventbob.dropwizard.loader.RemoteHandlerLoader#loadHandlers
dw.O10.file  io.eventbob.dropwizard/src/main/java/io/eventbob/dropwizard/loader/RemoteHandlerLoader.java
dw.O10.token  "Duplicate capability: " + capability.name()
dw.O10.check  test EventBobBundleTest#shouldThrowOnDuplicateRemoteCapabilities
dw.O10.gloss  rc1, rc2: two remote declarations named "dup" with different URIs and no capabilities JAR; eventBob throws IllegalStateException with a message containing "Duplicate capability: dup"; s1 is the state after that call.

dw.O11  [∀ code-read]  ∀s,t,u,e,rc. Registered(s,target(e),adapterOf(rc)) ∧ RouteEvent.begin(s,t,e) ∧ Step*(t,u) ∧ ¬InFlight(u,e) → Fails(s,e) ∨ ∃r. Routes(s,e,r)
dw.O11.subject  io.eventbob.dropwizard.adapter.HttpEventHandlerAdapter#parseResponse
dw.O11.file  io.eventbob.dropwizard/src/main/java/io/eventbob/dropwizard/adapter/HttpEventHandlerAdapter.java
dw.O11.token  if (status >= 400 && status < 500) {
dw.O11.check  test HttpEventHandlerAdapterTest#shouldThrowEventHandlingExceptionOn404
dw.O11.gloss  A routing to a remote handler adapter that ends fails or completes with an event; it never completes with no event. parseResponse throws EventHandlingException for HTTP status 400 and above, so the routing fails (Fails). For a status below 400 it returns the event decoded from the body, an error envelope included, and throws when the body does not decode; a body "null" decodes to no DTO, and the NullPointerException that follows is wrapped by SyncForwardingEventHandler#handle into an EventHandlingException. sendToTarget throws on a network error. The HttpClient of EventBobBundle#httpClient and the HttpRequest of buildRequest set no timeout, so a silent endpoint keeps the routing in flight. The routing may be delegated (core.V50). No symbol carries the HTTP status. The cited test drives a WireMock endpoint, not a router.

dw.O12  [∀ code-read]  ∀s,s'. AbortAssembly(s,s') ∧ ¬RouterBuilt(s) → LoaderClosed(s')
dw.O12.subject  io.eventbob.dropwizard.EventBobBundle#eventBob
dw.O12.file  io.eventbob.dropwizard/src/main/java/io/eventbob/dropwizard/EventBobBundle.java
dw.O12.token  capabilitiesJarLoader = jarLoader;
dw.O12.check  code-read
dw.O12.gloss  After the single-use guard, eventBob reads the aspects configuration (dw.O15), then creates the JAR loader before its try block; the catch closes that loader before it rethrows any failure, the no-capability failure (dw.O13) included. A second call throws at the guard, before a loader exists, and closes nothing; it fails from a state with RouterBuilt or AssemblyAborted (dw.O2), and when the first call aborted, LoaderClosed already holds.

dw.O13  [∀ code-read]  ∀s. ¬(∃x. Supplied(x)) → ¬RouterBuilt(s)
dw.O13.subject  io.eventbob.dropwizard.EventBobBundle#loadAllHandlers
dw.O13.file  io.eventbob.dropwizard/src/main/java/io/eventbob/dropwizard/EventBobBundle.java
dw.O13.token  if (jarCapabilities == 0 && remoteCapabilities.isEmpty()) {
dw.O13.check  test EventBobBundleTest#shouldThrowWhenOnlyInterceptorJarsAndNoRemote
dw.O13.gloss  After jarLoader.loadHandlers() returns, loadAllHandlers counts the names of its map other than healthcheck, which are the JAR capabilities, since the loader rejects a JAR capability named healthcheck (core.O24); with none and an empty remote list it throws IllegalStateException("No capabilities supplied: no capabilities JAR and no remote capability") before registering anything. A JAR that contributes only interceptors adds no name. EventBobBundleTest#shouldAbortWhenBothSourcesAreEmpty covers the case without a JAR.
dw.O14  [∀ code-read]  ∀p. (¬LocationGiven → ¬AspectAt(ga,p)) ∧ (LocationGiven ∧ ¬ReadFails → CreatedFrom(ga,gd))
dw.O14.subject  io.eventbob.dropwizard.EventBobBundle#readAspects
dw.O14.file  io.eventbob.dropwizard/src/main/java/io/eventbob/dropwizard/EventBobBundle.java
dw.O14.token  return AspectsConfigurationReader.read(aspectsLocation);
dw.O14.check  test EventBobBundleTest#shouldStartWithoutAspectsConfiguration
dw.O14.gloss  readAspects returns AspectsConfiguration.empty(), which has no aspect, for a null or blank location, and otherwise AspectsConfigurationReader.read(location), which reads the file once, maps the document to its aspects in declared order (gd) and returns new AspectsConfiguration(aspects); the result is the aspects configuration given to HandlerLoader.jarLoader (ga, core.O26).

dw.O15  [∀ code-read]  ∀s. ReadFails → ¬RouterBuilt(s)
dw.O15.subject  io.eventbob.dropwizard.EventBobBundle#eventBob
dw.O15.file  io.eventbob.dropwizard/src/main/java/io/eventbob/dropwizard/EventBobBundle.java
dw.O15.token  AspectsConfiguration aspects = readAspects();
dw.O15.check  test EventBobBundleTest#shouldThrowWhenAspectsConfigurationCannotBeRead
dw.O15.gloss  eventBob calls readAspects after the single-use guard and before HandlerLoader.jarLoader: AspectsConfigurationReader.read throws IllegalStateException "Cannot read aspects configuration: P" or "Malformed aspects configuration: P: R", and the AspectsConfiguration constructor it calls throws IllegalArgumentException for a faulty aspect (core.O13); each leaves eventBob before a loader exists and before the try block, so no router is built and capabilitiesJarLoader stays null. EventBobBundleTest#shouldThrowWhenAspectsConfigurationIsMalformed and #shouldThrowWhenAspectsConfigurationHasInvalidPattern cover the other two cases.
```

## 6. Export

```text
dw.X1  sorts RemoteCapability, Source, Type

dw.X2  funcs remoteName, adapterOf, sourceOf

dw.X3  consts jarSource, healthcheck, hc, gd, EventBobBundle, Managed

dw.X4  preds SuppliedJar, SuppliedRemote, Implements, Merged, RouterBuilt, AssemblyAborted, ServerStarted, HttpReplied, StepDw, LocationGiven, AspectsUnreadable, AspectsMalformed

dw.X5  defs Offers (dw.V20), Supplied (dw.V21), DuplicateAcrossSources (dw.V22), DuplicateRemote (dw.V28), JarsLoaded (dw.V23), F_dw and KeepsDw (dw.V25), ReadFails (dw.V33)

dw.X6  Steps RegisterJarCapabilities (dw.T2), RegisterRemoteCapabilities (dw.T3), BuildRouter (dw.T4), AbortAssembly (dw.T5), StartServer (dw.T6), ReplyOverHttp (dw.T7), StopLibrary (dw.T8), AbortReadingAspects (dw.T9)

dw.X7  composites AssembleMicrolith (dw.V26), ProcessInboundHttpEvent (dw.V27)

dw.X8  sentence dw.A1

dw.X9  sentence dw.A2

dw.X10  sentence dw.A3

dw.X11  sentence dw.A4

dw.X12  sentence dw.A5

dw.X13  sentence dw.A6

dw.X14  sentence dw.A8

dw.X15  sentence dw.A9

dw.X16  sentence dw.A12

dw.X17  sentence dw.A13

dw.X18  sentence dw.A14

dw.X19  sentence dw.A15

dw.X20  sentence dw.A16

dw.X21  sentence [HS1] dw.A17

dw.X22  sentence [HS2] dw.A18

dw.X23  sentence dw.A19

dw.X24  sentence dw.A20

dw.X25  sentence dw.A21

dw.X26  sentence dw.A22

dw.X27  sentence dw.A23

dw.X28  sentence dw.A24
```

## 7. Mappings

```text
dw.M1  core sorts State, Class, Name, Handler, ClassLoader, Event, IName, AspectsConfig, AspectsDecl, Invocation, Result ↦ the same-named sorts

dw.M2  core sort Jar ↦ {j : Jar | SuppliedJar(j)}; every core quantifier over Jar is relativized to SuppliedJar

dw.M3  core funcs, the const ga, preds and defs of core.X2–core.X4 ↦ the same-named symbols

dw.M4  core Steps and composites of core.X5–core.X6 ↦ the same-named relations; core Step ↦ core Step, not StepDw

dw.M5  core sentences of core.X7–core.X37 ↦ their images under dw.M1–dw.M4

dw.M6  unmapped: none
```

## 8. Scenarios

```text
dw.S1  ScanJarForHandlers(s0,s1,j1) ; InstantiateHandler(s1,s2,c1,h1) ; RegisterJarCapabilities(s2,s3) ; RegisterRemoteCapabilities(s3,s4) ; BuildRouter(s4,s5) ; StartServer(s5,s6) ; RouteEvent.begin(s6,s7,e1) ; RouteEvent.end(s7,s8,e1,r1) ; ReplyOverHttp(s8,s9,e1,r1) ; StopLibrary(s9,s10)
dw.S1.gloss  JAR j1 whose class c1 declares n1, and remote declaration rc1 named n2; RegisterJarCapabilities puts h1 under n1 and hc under healthcheck; e1 targets n1 over HTTP.

dw.S2  ScanJarForHandlers(s0,s1,j1) ; InstantiateHandler(s1,s2,c1,h1) ; RegisterJarCapabilities(s2,s3) ; AbortAssembly(s3,s4)
dw.S2.gloss  JAR j1 whose class c1 declares n1, and remote declaration rc1 also named n1.
```
