# io.eventbob.spring Theory

## 0. Identity

```text
spring.I1  artifactId = io.eventbob.spring
spring.I1.origin  io.eventbob.spring/pom.xml <artifactId>

spring.I2  packaging = jar
spring.I2.origin  io.eventbob.spring/pom.xml <packaging>

spring.I3  kind = HTTP Integration context
spring.I3.origin  io.eventbob.spring/docs/domain_spec.md §3 "Context: HTTP Integration"
```

## 1. Imports

```text
spring.U1  core: io.eventbob.core/docs/theory.md, Export core.X1–core.X37, under the Mappings of §7
spring.U1.origin  io.eventbob.spring/pom.xml <dependency> io.eventbob.core, compile scope
```

## 2. Signature

```text
spring.V1  sort RemoteCapability
spring.V1.gloss  a remote capability declaration
spring.V1.origin  io.eventbob.spring/docs/architecture.md §3 "a configuration value object mapping a capability name to a remote endpoint URI"

spring.V2  sort Source
spring.V2.gloss  a handler source
spring.V2.origin  io.eventbob.spring/docs/domain_spec.md §1 "the assembly of a microlith from two handler sources"

spring.V3  func remoteName : RemoteCapability → Name
spring.V3.gloss  the capability name of remote capability declaration rc
spring.V3.origin  io.eventbob.spring/docs/architecture.md §3 "mapping a capability name to a remote endpoint URI"

spring.V4  func adapterOf : RemoteCapability → Handler
spring.V4.gloss  the remote handler adapter created for declaration rc
spring.V4.origin  io.eventbob.spring/docs/domain_spec.md §2 "creates one remote handler adapter per remote capability declaration"

spring.V5  func sourceOf : RemoteCapability → Source
spring.V5.gloss  the handler source that declaration rc belongs to
spring.V5.origin  io.eventbob.spring/docs/domain_spec.md §1 "two handler sources — capabilities JARs and remote capability declarations"

spring.V6  const jarSource : Source
spring.V6.gloss  the JAR paths, as a handler source
spring.V6.origin  io.eventbob.spring/docs/architecture.md §2 "the wiring configuration receives JAR paths and remote capability declarations via constructor"

spring.V7  const healthcheck : Name
spring.V7.gloss  the capability name of the healthcheck capability
spring.V7.origin  io.eventbob.spring/docs/domain_spec.md §2 "The infrastructure-owned capability that returns system health status"

spring.V8  const hc : Handler
spring.V8.gloss  the healthcheck handler instance
spring.V8.origin  io.eventbob.spring/docs/architecture.md §3 "Healthcheck handler: implements the handler integration contract"

spring.V9  pred SuppliedJar ⊆ Jar
spring.V9.gloss  JAR j is among the JAR paths given to the wiring configuration, whatever it contributes
spring.V9.origin  io.eventbob.spring/docs/domain_spec.md §5 "JAR locations and remote capability declarations may each be"

spring.V10  pred SuppliedRemote ⊆ RemoteCapability
spring.V10.gloss  declaration rc is among the remote capability declarations given to the wiring configuration
spring.V10.origin  io.eventbob.spring/docs/domain_spec.md §5 "JAR locations and remote capability declarations may each be"

spring.V11  pred Merged ⊆ State × Name × Handler
spring.V11.gloss  in state s, the wiring configuration's single capability registry maps name n to handler h
spring.V11.origin  io.eventbob.spring/docs/domain_spec.md §2 "into a single capability registry and builds the router"

spring.V12  pred RouterBuilt ⊆ State
spring.V12.gloss  by state s, the router has been built
spring.V12.origin  io.eventbob.spring/docs/domain_spec.md §5 "must cause a hard failure before the router is built"

spring.V13  pred AssemblyAborted ⊆ State
spring.V13.gloss  by state s, startup has aborted
spring.V13.origin  io.eventbob.spring/docs/architecture.md §1 "or a remote capability must be supplied, or startup aborts"

spring.V14  pred HttpReplied ⊆ State × Event × Event
spring.V14.gloss  by state s, the inbound endpoint has replied to event e with the wire form of event r
spring.V14.origin  io.eventbob.spring/docs/domain_spec.md §2 "invokes the router, and serialises the result back to wire format"

spring.V15  def ∀x,n. Offers(x,n) ↔ (x = jarSource ∧ ∃c,j. SuppliedJar(j) ∧ InJar(c,j) ∧ Declares(c,n)) ∨ (∃rc. SuppliedRemote(rc) ∧ sourceOf(rc) = x ∧ remoteName(rc) = n)
spring.V15.gloss  handler source x contributes a capability named n
spring.V15.origin  io.eventbob.spring/docs/domain_spec.md §2 "collects all handler sources, loads them, rejects capability names repeated across handler sources"

spring.V16  def ∀x. Supplied(x) ↔ (x = jarSource ∧ ∃c,j,n. SuppliedJar(j) ∧ InJar(c,j) ∧ Declares(c,n)) ∨ (∃rc. SuppliedRemote(rc) ∧ sourceOf(rc) = x)
spring.V16.gloss  handler source x supplies a capability: for the JAR paths, some supplied JAR contributes a capability, so a JAR that contributes only interceptors does not count; for remote declarations, the bean is present and not empty
spring.V16.origin  io.eventbob.spring/docs/architecture.md §1 "but the JARs must contribute a capability or a remote capability must be supplied"; io.eventbob.spring/docs/domain_spec.md §5 "a JAR that contributes only interceptors does not count"

spring.V17  def DuplicateAcrossSources ↔ ∃x,y,n. x ≠ y ∧ Offers(x,n) ∧ Offers(y,n)
spring.V17.gloss  two distinct handler sources contribute the same capability name
spring.V17.origin  io.eventbob.spring/docs/domain_spec.md §5 "whether they come from one handler source or from different ones"

spring.V18  def JarsLoaded(s) ↔ DiscoveryComplete(s) ∧ ∀c. Discovered(s,c) → ∃h. Instantiated(s,h) ∧ classOf(h) = c
spring.V18.gloss  in state s, the JAR loader has returned its capability map: every discovered capability class and interceptor class is instantiated, and the map holds the bound capabilities with the built-in ones (core.V88)
spring.V18.origin  io.eventbob.spring/docs/architecture.md §4 "wiring configuration invokes the capabilities JAR loader, receives a capability map"

spring.V19  pred StepSpring ⊆ State × State
spring.V19.gloss  one transition of a Spring-hosted microlith; fixed by spring.A16; distinct from core Step
spring.V19.origin  method: the transition relation over which §4 Transformations are stated

spring.V20  def F_spring = {Merged, RouterBuilt, AssemblyAborted, HttpReplied}; Keeps_P as in core.V37 for P ∈ F_spring; KeepsSpring(s,s') ↔ ⋀_{P ∈ F_spring} Keeps_P(s,s'); Keeps∖S in a spring post ranges over F ∪ F_spring; in a core post it keeps its core.V37 meaning
spring.V20.gloss  frame abbreviations for spring posts and for core Steps run inside spring
spring.V20.origin  method: frame abbreviation for §4 posts

spring.V21  def [TC]  ∀s,s'. AssembleMicrolith(s,s') ↔ ∃t1,t2,t3. StartMicrolith(s,t1) ∧ KeepsSpring(s,t1) ∧ RegisterJarCapabilities(t1,t2) ∧ RegisterRemoteCapabilities(t2,t3) ∧ BuildRouter(t3,s')
spring.V21.gloss  the successful startup: JAR loading, which returns the healthcheck with the JAR capabilities, each intercepted as the aspects configuration read before it selects (spring.A20), then their registration, remote registration, then the router
spring.V21.origin  io.eventbob.spring/docs/domain_spec.md §2 "load the JARs with the built-in healthcheck, which the JAR loader returns with the JAR"; "load the remote capability map; detect duplicates; and build the router"

spring.V22  def [TC]  ∀s,s',e,r. ProcessInboundHttpEvent(s,s',e,r) ↔ RouterBuilt(s) ∧ ∃t. RouteInbound(s,t,e,r) ∧ KeepsSpring(s,t) ∧ ReplyOverHttp(t,s',e,r)
spring.V22.gloss  an inbound event is routed and its result is returned as the reply
spring.V22.origin  io.eventbob.spring/docs/architecture.md §4 "the inbound endpoint routes it through the router and returns the response"

spring.V23  def DuplicateRemote ↔ ∃rc1,rc2. rc1 ≠ rc2 ∧ SuppliedRemote(rc1) ∧ SuppliedRemote(rc2) ∧ remoteName(rc1) = remoteName(rc2)
spring.V23.gloss  two distinct supplied remote capability declarations carry the same capability name
spring.V23.origin  io.eventbob.spring/docs/domain_spec.md §5 "The remote loader rejects a name repeated within its remote capability declarations"
spring.V24  pred LocationGiven
spring.V24.gloss  nullary: the wiring configuration is given an aspects configuration location that is neither null nor blank
spring.V24.origin  io.eventbob.spring/docs/architecture.md §2 "and the aspects configuration location as the property `eventbob.aspects.location`"; §4 "the property is absent or blank"

spring.V25  pred AspectsUnreadable
spring.V25.gloss  nullary: the file at the given aspects configuration location cannot be read; a location that is not a valid path, which Path.of rejects, counts as unreadable (spring.O16)
spring.V25.origin  io.eventbob.spring/docs/architecture.md §3 "A file that cannot be read fails with"; §4 "including a location that is not a valid path"

spring.V26  pred AspectsMalformed
spring.V26.gloss  nullary: the file at the given location is read, but it is not one YAML document whose single key aspects holds a list of entries, each with exactly the keys capabilityNamePattern and interceptorNames, of string values
spring.V26.origin  io.eventbob.spring/docs/architecture.md §3 "The file is one YAML document with the single key `aspects`"; "a document of any other shape"

spring.V27  const gd : AspectsDecl
spring.V27.gloss  the aspects the reader builds from a well-formed file, in declared order, before core checks them; core.V53
spring.V27.origin  io.eventbob.spring/docs/architecture.md §3 "and builds core's aspects configuration from it"

spring.V28  def ReadFails ↔ LocationGiven ∧ (AspectsUnreadable ∨ AspectsMalformed ∨ ∃p. Faulty(gd,p))
spring.V28.gloss  the aspects configuration at the given location fails: it cannot be read, is malformed, or core rejects one of its aspects (core.V64, core.A31)
spring.V28.origin  io.eventbob.spring/docs/architecture.md §4 "Alternate: aspects configuration unreadable or malformed"; "Alternate: invalid aspect"
```

## 3. Axioms

```text
spring.A1  [FOL]  ∀s. DuplicateAcrossSources → ¬RouterBuilt(s)
spring.A1.gloss  If two handler sources contribute the same name, the router is never built.
spring.A1.origin  io.eventbob.spring/docs/domain_spec.md §5 "whether they come from one handler source or from different ones"; "a duplicate must cause a hard failure before the router is built"

spring.A2  [FOL]  ∀s,x. Offers(x,healthcheck) → ¬RouterBuilt(s)
spring.A2.gloss  If a handler source contributes the healthcheck name, the router is never built: the JAR loader rejects such a JAR capability (core.A45, spring.A19), and the wiring configuration such a remote capability.
spring.A2.origin  io.eventbob.spring/docs/domain_spec.md §5 "no handler source may suppress or override it"

spring.A3  [FOL]  ∀s. ¬(∃x. Supplied(x)) → ¬RouterBuilt(s)
spring.A3.gloss  If the JARs contribute no capability and no remote capability is supplied, the router is never built; the check runs after the JARs are loaded.
spring.A3.origin  io.eventbob.spring/docs/domain_spec.md §5 "if the JARs contribute no capability and no remote capability is supplied, startup aborts"; "after the JARs are loaded and before the router is built"

spring.A4  [FOL]  ∀x. x = jarSource ∨ ∃rc. x = sourceOf(rc)
spring.A4.gloss  A handler source is the JAR paths or a source of remote capability declarations; the healthcheck is none.
spring.A4.origin  io.eventbob.spring/docs/domain_spec.md §5 "the built-in healthcheck does not count as a supplied handler source"

spring.A5  [FOL]  ∀rc. sourceOf(rc) ≠ jarSource
spring.A5.gloss  No remote capability declaration belongs to the JAR source.
spring.A5.origin  io.eventbob.spring/docs/domain_spec.md §1 "two handler sources — capabilities JARs and remote capability declarations"

spring.A6  [FOL]  ∀s. RouterBuilt(s) → Registered(s,healthcheck,hc)
spring.A6.gloss  A built router holds the healthcheck handler under the healthcheck name.
spring.A6.origin  io.eventbob.spring/docs/domain_spec.md §5 "The healthcheck capability is unconditional"

spring.A7  [FOL]  ∀s. RouterBuilt(s) → Merged(s,healthcheck,hc)
spring.A7.gloss  The healthcheck is in the registry whenever the router is built.
spring.A7.origin  io.eventbob.spring/docs/domain_spec.md §5 "its registration must always precede router construction"

spring.A8  [FOL]  ∀s,n,h. RouterBuilt(s) → (Registered(s,n,h) ↔ Merged(s,n,h))
spring.A8.gloss  The built router holds exactly the merged registry.
spring.A8.origin  io.eventbob.spring/docs/domain_spec.md §2 "merges JAR and remote handler sources, with the healthcheck capability, into a single capability registry and builds the router"

spring.A9  [FOL]  ∀s,rc. RouterBuilt(s) ∧ SuppliedRemote(rc) → Registered(s,remoteName(rc),adapterOf(rc))
spring.A9.gloss  Each supplied remote declaration's adapter is registered under its declared name.
spring.A9.origin  io.eventbob.spring/docs/architecture.md §2 "each adapter is registered under the declared capability name"

spring.A10  [FOL]  ∀s,n,h. RouterBuilt(s) ∧ Bound(s,n,h) → Registered(s,n,h)
spring.A10.gloss  Every capability the JAR loader binds is registered; the built-in healthcheck of that map is spring.A6.
spring.A10.origin  io.eventbob.spring/docs/architecture.md §4 "receives a capability map, registers all entries"

spring.A11  [FOL]  ∀s,l,j. CreatedFor(s,l,j) → SuppliedJar(j)
spring.A11.gloss  Every isolated class loader belongs to a supplied JAR.
spring.A11.origin  io.eventbob.spring/docs/architecture.md §5 "this module creates no class loader of its own"

spring.A12  [FOL]  ∀s,l,j. RouterBuilt(s) ∧ CreatedFor(s,l,j) ∧ Closed(s,l) → RouterClosed(s)
spring.A12.gloss  Once the router is built, a JAR's class loader is closed only after the router is closed.
spring.A12.origin  io.eventbob.spring/docs/domain_spec.md §5 "on teardown it closes the router first"

spring.A13  [FOL]  ∀s,e,r. HttpReplied(s,e,r) → ∃t. Routes(t,e,r)
spring.A13.gloss  The inbound endpoint replies with the routing result.
spring.A13.origin  io.eventbob.spring/docs/domain_spec.md §2 "invokes the router, and serialises the result back to wire format"
```

### HS1 — one remote list is one handler source

```text
spring.A14  [FOL][HS1]  ∀rc1,rc2. sourceOf(rc1) = sourceOf(rc2)
spring.A14.gloss  All remote capability declarations form one handler source.
spring.A14.origin  io.eventbob.spring/docs/architecture.md §1 "supply two handler sources as injectable beans"
```

### HS2 — each remote declaration is one handler source

```text
spring.A15  [FOL][HS2]  ∀rc1,rc2. sourceOf(rc1) = sourceOf(rc2) → rc1 = rc2
spring.A15.gloss  Each remote capability declaration is its own handler source.
spring.A15.origin  docs/business_use_cases.md "Given two handler sources declare the same capability name"
```

## 4. Transformations

```text
spring.T1  none: retired; the wiring configuration no longer seeds its registry with the healthcheck, which reaches the registry through the JAR loader's map (spring.A19, spring.T2)

spring.T2  RegisterJarCapabilities(s,s') ↔ pre ∧ post
spring.T2.pre  ¬RouterBuilt(s) ∧ ¬AssemblyAborted(s) ∧ ¬Aborted(s) ∧ JarsLoaded(s) ∧ (∃x. Supplied(x)) ∧ ¬(∃n,h. Merged(s,n,h))
spring.T2.post  (∀n,h. Merged(s',n,h) ↔ Bound(s,n,h) ∨ BuiltIn(n,h)) ∧ Keeps∖{Merged}(s,s')
spring.T2.gloss  After the capability check passes, the JAR loader's map, the capabilities from the JARs with the built-in healthcheck, becomes the registry.
spring.T2.origin  io.eventbob.spring/docs/architecture.md §2 "building the router loads the capabilities from the JARs, the healthcheck among them"; "then the capabilities from the JARs are merged"

spring.T3  RegisterRemoteCapabilities(s,s') ↔ pre ∧ post
spring.T3.pre  Merged(s,healthcheck,hc) ∧ ¬RouterBuilt(s) ∧ ¬AssemblyAborted(s) ∧ JarsLoaded(s) ∧ (∀n,h. Bound(s,n,h) → Merged(s,n,h)) ∧ (∀rc,x. SuppliedRemote(rc) → ¬Merged(s,remoteName(rc),x))
spring.T3.post  (∀n,h. Merged(s',n,h) ↔ Merged(s,n,h) ∨ ∃rc. SuppliedRemote(rc) ∧ n = remoteName(rc) ∧ h = adapterOf(rc)) ∧ Keeps∖{Merged}(s,s')
spring.T3.gloss  One remote handler adapter per supplied remote declaration joins the registry under its declared name.
spring.T3.origin  io.eventbob.spring/docs/architecture.md §2 "then one HTTP adapter per remote capability declaration"

spring.T4  BuildRouter(s,s') ↔ pre ∧ post
spring.T4.pre  ¬RouterBuilt(s) ∧ ¬AssemblyAborted(s) ∧ JarsLoaded(s) ∧ Merged(s,healthcheck,hc) ∧ (∀n,h. Bound(s,n,h) → Merged(s,n,h)) ∧ (∀rc. SuppliedRemote(rc) → Merged(s,remoteName(rc),adapterOf(rc))) ∧ ¬DuplicateAcrossSources ∧ ¬DuplicateRemote ∧ ¬(∃x. Offers(x,healthcheck))
spring.T4.post  RouterBuilt(s') ∧ (∀n,h. Registered(s',n,h) ↔ Merged(s,n,h)) ∧ Keeps∖{RouterBuilt, Registered}(s,s')
spring.T4.gloss  The router is built from the merged registry and exposed.
spring.T4.origin  io.eventbob.spring/docs/architecture.md §2 "the router is built and exposed"

spring.T5  AbortAssembly(s,s') ↔ pre ∧ post
spring.T5.pre  ¬RouterBuilt(s) ∧ ¬AssemblyAborted(s) ∧ ((JarsLoaded(s) ∧ ¬(∃x. Supplied(x))) ∨ Aborted(s) ∨ DuplicateAcrossSources ∨ DuplicateRemote ∨ ∃x. Offers(x,healthcheck))
spring.T5.post  AssemblyAborted(s') ∧ LoaderClosed(s') ∧ (∀l. Closed(s',l) ↔ Closed(s,l) ∨ ∃j. CreatedFor(s,l,j)) ∧ Keeps∖{AssemblyAborted, LoaderClosed, Closed}(s,s')
spring.T5.gloss  Startup aborts, the no-capability case only after the JARs are loaded, and the framework closes the JAR loader bean, which the router bean depends on.
spring.T5.origin  io.eventbob.spring/docs/architecture.md §2 "aborts startup if they hold no capability other than the healthcheck and no remote capability is supplied"; io.eventbob.spring/docs/architecture.md §2 "on a failed startup the framework closes the loader bean"

spring.T6  ReplyOverHttp(s,s',e,r) ↔ pre ∧ post
spring.T6.pre  RouterBuilt(s) ∧ ¬RouterClosed(s) ∧ Routes(s,e,r)
spring.T6.post  (∀x,y. HttpReplied(s',x,y) ↔ HttpReplied(s,x,y) ∨ (x = e ∧ y = r)) ∧ Keeps∖{HttpReplied}(s,s')
spring.T6.gloss  The inbound endpoint returns the routing result of e as wire format.
spring.T6.origin  io.eventbob.spring/docs/domain_spec.md §2 "invokes the router, and serialises the result back to wire format"

spring.T7  StopLibrary(s,s') ↔ pre ∧ post
spring.T7.pre  RouterBuilt(s) ∧ ¬RouterClosed(s)
spring.T7.post  ShutdownMicrolith(s,s') ∧ KeepsSpring(s,s')
spring.T7.gloss  The context close destroys the router bean, then the capabilities JAR loader bean it depends on.
spring.T7.origin  io.eventbob.spring/docs/architecture.md §4 "the framework destroys the router bean first, because it depends on the loader bean"

spring.T8  AbortReadingAspects(s,s') ↔ pre ∧ post
spring.T8.pre  ¬RouterBuilt(s) ∧ ¬AssemblyAborted(s) ∧ ReadFails ∧ ¬(∃l,j. CreatedFor(s,l,j))
spring.T8.post  AssemblyAborted(s') ∧ Keeps∖{AssemblyAborted}(s,s')
spring.T8.gloss  The aspects configuration fails to be read or created: the loader bean fails before it exists, so no class loader is opened or closed, the context refresh fails and the process exits.
spring.T8.origin  io.eventbob.spring/docs/architecture.md §4 "Alternate: aspects configuration unreadable or malformed"; "Alternate: invalid aspect"

spring.A16  [FOL][closed-world]  ∀s,s'. StepSpring(s,s') ↔ (¬ReadFails ∧ ((∃j. ScanJarForHandlers(s,s',j)) ∨ (∃c,h. InstantiateHandler(s,s',c,h)) ∨ AbortStartup(s,s')) ∧ ¬(∃n,h. Merged(s,n,h)) ∧ ¬RouterBuilt(s) ∧ ¬AssemblyAborted(s) ∧ KeepsSpring(s,s')) ∨ (RouterBuilt(s) ∧ ((∃e. RouteEvent.begin(s,s',e)) ∨ (∃e,r. RouteEvent.end(s,s',e,r)) ∨ (∃e,r. ProduceErrorEnvelope(s,s',e,r))) ∧ KeepsSpring(s,s')) ∨ (¬ReadFails ∧ (RegisterJarCapabilities(s,s') ∨ AbortAssembly(s,s'))) ∨ RegisterRemoteCapabilities(s,s') ∨ BuildRouter(s,s') ∨ AbortReadingAspects(s,s') ∨ (∃e,r. ReplyOverHttp(s,s',e,r)) ∨ StopLibrary(s,s')
spring.A16.gloss  A spring transition is a guarded core loading or routing Step, or one of the seven spring Transformations, and nothing else. Core loading runs before the registry holds any entry. When the aspects configuration fails (spring.V28), the loader bean fails before it exists: no core loading, registration of JAR capabilities or AbortAssembly step occurs, and AbortReadingAspects (spring.T8) aborts.
spring.A16.origin  io.eventbob.spring/docs/architecture.md §4 "Use Case: Assemble Microlith" → core.T1, core.T2, core.T7, spring.T2–spring.T5, spring.T8; "Use Case: Process Inbound HTTP Event" → core.T3, core.T4, core.T5, spring.T6; "Use Case: Forward Event to Remote Capability" → core.T4, core.T5 for an event whose target is registered to adapterOf(rc); "Use Case: Shut Down Library" → spring.T7

spring.A17  [FOL]  ∀s. InvalidJars → ¬RouterBuilt(s)
spring.A17.gloss  If loading fails on an invalid set of supplied JARs (core.V43), including a JAR that contributes neither a capability nor an interceptor and a JAR capability named healthcheck (spring.A19), the router is never built; InvalidJars is read under spring.M2.
spring.A17.origin  io.eventbob.spring/docs/architecture.md §4 "loading fails → the capabilities JAR loader aborts"; io.eventbob.spring/docs/domain_spec.md §2 "collects all handler sources, loads them, rejects capability names repeated across handler sources"

spring.A18  [FOL]  ∀s. DuplicateRemote → ¬RouterBuilt(s)
spring.A18.gloss  If two remote capability declarations share a name, the router is never built.
spring.A18.origin  io.eventbob.spring/docs/domain_spec.md §5 "No two capability declarations may carry the same capability name, whether they come from one handler source"; "The remote loader rejects a name repeated within its remote capability declarations"

spring.A19  [FOL]  ∀n,h. BuiltIn(n,h) ↔ n = healthcheck ∧ h = hc
spring.A19.gloss  The wiring configuration creates the JAR loader bean with one built-in capability, the healthcheck, so the loader returns it with the JAR capabilities, intercepted like them; the aspects configuration given with it is spring.A20.
spring.A19.origin  io.eventbob.spring/docs/architecture.md §2 "obtained from the core loader factory with the aspects configuration read from that location"; io.eventbob.spring/docs/domain_spec.md §2 "The wiring configuration passes it to the JAR loader, which returns it with the JAR capabilities"
spring.A20  [FOL]  (∀p. ¬LocationGiven → ¬AspectAt(ga,p)) ∧ (LocationGiven ∧ ¬ReadFails → CreatedFrom(ga,gd))
spring.A20.gloss  The wiring configuration gives the JAR loader the aspects configuration created from the file at its location, and, without a location, an aspects configuration with no aspect.
spring.A20.origin  io.eventbob.spring/docs/architecture.md §2 "(empty when the property is absent or blank)"; §4 "the loader receives an aspects configuration without aspects"; §3 "and builds core's aspects configuration from it"

spring.A21  [FOL]  ∀s. ReadFails → ¬RouterBuilt(s)
spring.A21.gloss  If the aspects configuration fails, the router is never built.
spring.A21.origin  io.eventbob.spring/docs/architecture.md §4 "outside the `Handler loading failed:` prefix; the context refresh fails"; "the loader bean fails with that message unwrapped"
```

## 5. Observations

[ground] fixes its states as constants, such as s0, or binds them by ∃ inside a run fact M_k ⊨ φ; it never binds a state by ∀, and it uses ∃ only inside a run fact. [∀ code-read] starts with ∀.

```text
spring.O1  [∀ code-read]  ∀s. DuplicateRemote → ¬RouterBuilt(s)
spring.O1.subject  io.eventbob.spring.loader.RemoteHandlerLoader#loadHandlers
spring.O1.file  io.eventbob.spring/src/main/java/io/eventbob/spring/loader/RemoteHandlerLoader.java
spring.O1.token  uris.putIfAbsent(capability.name(), capability.uri())
spring.O1.check  code-read
spring.O1.gloss  loadHandlers keeps the first URI per name; on a repeated name it throws IllegalStateException("Duplicate capability: <name> (<uri1>, <uri2>)") before it returns a map, so EventBobConfig never reaches the router build.

spring.O2  [∀ code-read]  ∀s,s'. AbortAssembly(s,s') → ¬(∃x. Supplied(x)) ∨ Aborted(s) ∨ (∃x. Offers(x,healthcheck)) ∨ (∃n,rc. Offers(jarSource,n) ∧ SuppliedRemote(rc) ∧ remoteName(rc) = n) ∨ DuplicateRemote
spring.O2.subject  io.eventbob.spring.EventBobConfig#eventBob
spring.O2.file  io.eventbob.spring/src/main/java/io/eventbob/spring/EventBobConfig.java
spring.O2.token  allHandlers.putIfAbsent(entry.getKey(), entry.getValue()) != null
spring.O2.check  code-read
spring.O2.gloss  Context-driven: the container calls eventBob once per context; it has no single-use guard. eventBob throws when JAR loading fails, when the JARs contribute no capability and no remote capability is supplied (spring.O14), when the remote loader rejects a repeated remote name, or when register rejects a remote name already in the JAR loader's map. The JAR loader rejects a repeated JAR name and a JAR capability named healthcheck, and the remote loader a repeated remote name, so only a remote name equal to a JAR capability or to healthcheck reaches register. Capability names are non-blank by construction, so EventBob.Builder#handler raises nothing here.

spring.O3  [∀ code-read]  ∀n,h. BuiltIn(n,h) ↔ n = healthcheck ∧ h = hc
spring.O3.subject  io.eventbob.spring.EventBobConfig#capabilitiesJarLoader
spring.O3.file  io.eventbob.spring/src/main/java/io/eventbob/spring/EventBobConfig.java
spring.O3.token  Map.of(HEALTHCHECK, healthcheckHandler));
spring.O3.check  code-read
spring.O3.gloss  The capabilitiesJarLoader bean is HandlerLoader.jarLoader(handlerJarPaths, readAspects(), Map.of("healthcheck", healthcheckHandler)), with the healthcheckHandler bean as its parameter (spring.O15); loadAllHandlers registers the loader's map as it is (new HashMap<>(jarHandlers)) and never puts the healthcheck itself, so the healthcheck reaches the router intercepted like the JAR capabilities.

spring.O4  [∀ code-read]  ∀s,e,r. HttpReplied(s,e,r) → ∃t. Routes(t,e,r) ∧ ¬∃x. CallbackReturns(t,e,x)
spring.O4.subject  io.eventbob.spring.EventController#processEvent
spring.O4.file  io.eventbob.spring/src/main/java/io/eventbob/spring/EventController.java
spring.O4.token  .processEvent(event, (error, originalEvent) -> null)
spring.O4.check  code-read
spring.O4.gloss  The inbound endpoint routes every event with an error callback that returns null; the formula speaks of the routing state whose result the reply carries (spring.A13).

spring.O5  [∀ code-read]  ∀s,e,r. HttpReplied(s,e,r) → ∃t. Routes(t,e,r)
spring.O5.subject  io.eventbob.spring.EventController#processEvent
spring.O5.file  io.eventbob.spring/src/main/java/io/eventbob/spring/EventController.java
spring.O5.token  .thenApply(EventDto::fromEvent)
spring.O5.check  code-read
spring.O5.gloss  The reply body is EventDto.fromEvent applied to the value of the router's future.

spring.O6  [∀ code-read]  ∀s,s',e. RouterBuilt(s) ∧ ¬(∃t,r. Routes(t,e,r)) → ¬∃r. HttpReplied(s',e,r)
spring.O6.subject  io.eventbob.spring.adapter.EventDto#fromEvent
spring.O6.file  io.eventbob.spring/src/main/java/io/eventbob/spring/adapter/EventDto.java
spring.O6.token  event.getSource(),
spring.O6.check  code-read
spring.O6.gloss  fromEvent dereferences its argument; a null routing result raises NullPointerException inside thenApply, the future completes exceptionally, and no wire-format event is written.

spring.O7  [ground]  Offers(jarSource,n0) ∧ SuppliedRemote(rc0) ∧ remoteName(rc0) = n0 ∧ ¬RouterBuilt(s1)
spring.O7.subject  io.eventbob.spring.EventBobConfig#register
spring.O7.file  io.eventbob.spring/src/main/java/io/eventbob/spring/EventBobConfig.java
spring.O7.token  "Duplicate capability: " + entry.getKey()
spring.O7.check  test EventBobConfigTest#shouldThrowOnDuplicateCapabilityAcrossJarAndRemote
spring.O7.gloss  n0 = "dup": a capabilities JAR and a remote declaration rc0 both declare it; eventBob throws IllegalStateException; s1 is the state after that call.

spring.O8  [ground]  RouterClosed(s1) ∧ ¬LoaderClosed(s1) ∧ LoaderClosed(s2)
spring.O8.subject  io.eventbob.spring.EventBobConfig#capabilitiesJarLoader
spring.O8.file  io.eventbob.spring/src/main/java/io/eventbob/spring/EventBobConfig.java
spring.O8.token  @Bean(destroyMethod = "close")
spring.O8.check  test EventBobConfigTest#contextClose_closesEventBobBeforeTheCapabilitiesJarLoader
spring.O8.gloss  Context-driven: s1, s2 are successive states of one context close; the container destroys the EventBob bean, which takes the loader bean as a parameter, before the loader bean.

spring.O9  [∀ code-read]  ∀s,s'. AbortAssembly(s,s') → ¬RouterBuilt(s')
spring.O9.subject  io.eventbob.spring.EventBobConfig#wrapLoadFailure
spring.O9.file  io.eventbob.spring/src/main/java/io/eventbob/spring/EventBobConfig.java
spring.O9.token  throw new IllegalStateException("Handler loading failed:" + e.getMessage(), e);
spring.O9.check  code-read
spring.O9.gloss  loadAllHandlers runs JAR loading and the remote loading and registration through wrapLoadFailure, which wraps every such failure, including a duplicate, in IllegalStateException("Handler loading failed:..."), so eventBob returns no router; the "No capabilities supplied" failure, checked between the two, is thrown unwrapped. The exception type and message carry no symbol.

spring.O10  [∀ code-read]  ∀s,s'. AbortAssembly(s,s') → LoaderClosed(s')
spring.O10.subject  io.eventbob.spring.EventBobConfig#capabilitiesJarLoader
spring.O10.file  io.eventbob.spring/src/main/java/io/eventbob/spring/EventBobConfig.java
spring.O10.token  public HandlerLoader capabilitiesJarLoader(HealthcheckHandler healthcheckHandler) {
spring.O10.check  absence jarLoader\.close\(|capabilitiesJarLoader\.close\(
spring.O10.gloss  Context-driven: EventBobConfig closes no loader itself; the container destroys the already-created loader bean after the failed refresh, also when the JARs contribute no capability and no remote capability is supplied. A direct call of eventBob, as in EventBobConfigTest, leaves the loader open.

spring.O11  [∀ code-read]  ∀s,s'. StopLibrary(s,s') → RouterClosed(s') ∧ LoaderClosed(s')
spring.O11.subject  io.eventbob.spring.EventBobConfig#httpClient
spring.O11.file  io.eventbob.spring/src/main/java/io/eventbob/spring/EventBobConfig.java
spring.O11.token  public HttpClient httpClient() {
spring.O11.check  code-read
spring.O11.gloss  Context-driven: the context close destroys the EventBob bean, then the loader bean and the httpClient bean it depends on. The httpClient bean declares no destroyMethod, so the container infers HttpClient#close and closes it after EventBob; no symbol carries the HTTP client.

spring.O12  [ground]  SuppliedRemote(rc1) ∧ SuppliedRemote(rc2) ∧ rc1 ≠ rc2 ∧ remoteName(rc1) = remoteName(rc2) ∧ ¬RouterBuilt(s1)
spring.O12.subject  io.eventbob.spring.loader.RemoteHandlerLoader#loadHandlers
spring.O12.file  io.eventbob.spring/src/main/java/io/eventbob/spring/loader/RemoteHandlerLoader.java
spring.O12.token  "Duplicate capability: " + capability.name()
spring.O12.check  test EventBobConfigTest#shouldThrowOnDuplicateRemoteCapabilities
spring.O12.gloss  rc1, rc2: two remote declarations named "dup" with different URIs and no capabilities JAR; eventBob wraps the loader failure in IllegalStateException("Handler loading failed:..."), whose message contains "Duplicate capability: dup"; s1 is the state after that call.

spring.O13  [∀ code-read]  ∀s,t,u,e,rc. Registered(s,target(e),adapterOf(rc)) ∧ RouteEvent.begin(s,t,e) ∧ Step*(t,u) ∧ ¬InFlight(u,e) → Fails(s,e) ∨ ∃r. Routes(s,e,r)
spring.O13.subject  io.eventbob.spring.adapter.HttpEventHandlerAdapter#parseResponse
spring.O13.file  io.eventbob.spring/src/main/java/io/eventbob/spring/adapter/HttpEventHandlerAdapter.java
spring.O13.token  if (status >= 400 && status < 500) {
spring.O13.check  test HttpEventHandlerAdapterTest#shouldThrowEventHandlingExceptionOn404
spring.O13.gloss  A routing to a remote handler adapter that ends fails or completes with an event; it never completes with no event. parseResponse throws EventHandlingException for HTTP status 400 and above, so the routing fails (Fails). For a status below 400 it returns the event decoded from the body, an error envelope included, and throws when the body does not decode; a body "null" decodes to no DTO, and the NullPointerException that follows is wrapped by SyncForwardingEventHandler#handle into an EventHandlingException. sendToTarget throws on a network error. The httpClient bean of EventBobConfig and the HttpRequest of buildRequest set no timeout, so a silent endpoint keeps the routing in flight. The routing may be delegated (core.V50). No symbol carries the HTTP status. The cited test drives a WireMock endpoint, not a router.

spring.O14  [∀ code-read]  ∀s. ¬(∃x. Supplied(x)) → ¬RouterBuilt(s)
spring.O14.subject  io.eventbob.spring.EventBobConfig#loadAllHandlers
spring.O14.file  io.eventbob.spring/src/main/java/io/eventbob/spring/EventBobConfig.java
spring.O14.token  if (jarCapabilities == 0 && remoteCapabilities.isEmpty()) {
spring.O14.check  test EventBobConfigTest#shouldThrowWhenOnlyInterceptorJarsAndNoRemote
spring.O14.gloss  After the JAR loader's loadHandlers returns, loadAllHandlers counts the names of its map other than healthcheck, which are the JAR capabilities, since the loader rejects a JAR capability named healthcheck (core.O24); with none and an empty remote list it throws IllegalStateException("No capabilities supplied: no capabilities JAR and no remote capability"), outside the wrapLoadFailure wrapping, before registering anything. A JAR that contributes only interceptors adds no name. EventBobConfigTest#shouldAbortWhenBothSourcesAreEmpty covers the case without a JAR.
spring.O15  [∀ code-read]  ∀p. (¬LocationGiven → ¬AspectAt(ga,p)) ∧ (LocationGiven ∧ ¬ReadFails → CreatedFrom(ga,gd))
spring.O15.subject  io.eventbob.spring.EventBobConfig#readAspects
spring.O15.file  io.eventbob.spring/src/main/java/io/eventbob/spring/EventBobConfig.java
spring.O15.token  return AspectsConfigurationReader.read(location);
spring.O15.check  test EventBobConfigTest#shouldStartWithoutAspectsConfiguration
spring.O15.gloss  readAspects returns AspectsConfiguration.empty(), which has no aspect, for a null or blank location, and otherwise AspectsConfigurationReader.read(location), which reads the file once, maps the document to its aspects in declared order (gd) and returns new AspectsConfiguration(aspects); the result is the aspects configuration given to HandlerLoader.jarLoader (ga, core.O26).

spring.O16  [∀ code-read]  ∀s. ReadFails → ¬RouterBuilt(s)
spring.O16.subject  io.eventbob.spring.EventBobConfig#readAspects
spring.O16.file  io.eventbob.spring/src/main/java/io/eventbob/spring/EventBobConfig.java
spring.O16.token  throw new IllegalStateException("Cannot read aspects configuration: " + aspectsLocation, e);
spring.O16.check  test EventBobConfigTest#shouldThrowWhenAspectsConfigurationCannotBeRead
spring.O16.gloss  capabilitiesJarLoader calls readAspects before HandlerLoader.jarLoader, outside wrapLoadFailure: a location Path.of rejects throws "Cannot read aspects configuration: L", AspectsConfigurationReader.read throws IllegalStateException "Cannot read aspects configuration: P" or "Malformed aspects configuration: P: R", and the AspectsConfiguration constructor it calls throws IllegalArgumentException for a faulty aspect (core.O13); each fails the loader bean before it exists, so the EventBob bean, which depends on it, is never created. EventBobConfigTest#shouldThrowWhenAspectsConfigurationIsMalformed and #shouldThrowWhenAspectsConfigurationHasInvalidPattern cover the other two cases.
```

## 6. Export

```text
spring.X1  sorts RemoteCapability, Source

spring.X2  funcs remoteName, adapterOf, sourceOf

spring.X3  consts jarSource, healthcheck, hc, gd

spring.X4  preds SuppliedJar, SuppliedRemote, Merged, RouterBuilt, AssemblyAborted, HttpReplied, StepSpring, LocationGiven, AspectsUnreadable, AspectsMalformed

spring.X5  defs Offers (spring.V15), Supplied (spring.V16), DuplicateAcrossSources (spring.V17), DuplicateRemote (spring.V23), JarsLoaded (spring.V18), F_spring and KeepsSpring (spring.V20), ReadFails (spring.V28)

spring.X6  Steps RegisterJarCapabilities (spring.T2), RegisterRemoteCapabilities (spring.T3), BuildRouter (spring.T4), AbortAssembly (spring.T5), ReplyOverHttp (spring.T6), StopLibrary (spring.T7), AbortReadingAspects (spring.T8)

spring.X7  composites AssembleMicrolith (spring.V21), ProcessInboundHttpEvent (spring.V22)

spring.X8  sentence spring.A1

spring.X9  sentence spring.A2

spring.X10  sentence spring.A3

spring.X11  sentence spring.A4

spring.X12  sentence spring.A5

spring.X13  sentence spring.A6

spring.X14  sentence spring.A8

spring.X15  sentence spring.A9

spring.X16  sentence spring.A12

spring.X17  sentence spring.A13

spring.X18  sentence [HS1] spring.A14

spring.X19  sentence [HS2] spring.A15

spring.X20  sentence spring.A16

spring.X21  sentence spring.A17

spring.X22  sentence spring.A18

spring.X23  sentence spring.A19

spring.X24  sentence spring.A20

spring.X25  sentence spring.A21
```

## 7. Mappings

```text
spring.M1  core sorts State, Class, Name, Handler, ClassLoader, Event, IName, AspectsConfig, AspectsDecl, Invocation, Result ↦ the same-named sorts

spring.M2  core sort Jar ↦ {j : Jar | SuppliedJar(j)}; every core quantifier over Jar is relativized to SuppliedJar

spring.M3  core funcs, the const ga, preds and defs of core.X2–core.X4 ↦ the same-named symbols

spring.M4  core Steps and composites of core.X5–core.X6 ↦ the same-named relations; core Step ↦ core Step, not StepSpring

spring.M5  core sentences of core.X7–core.X37 ↦ their images under spring.M1–spring.M4

spring.M6  unmapped: none
```

## 8. Scenarios

```text
spring.S1  ScanJarForHandlers(s0,s1,j1) ; InstantiateHandler(s1,s2,c1,h1) ; RegisterJarCapabilities(s2,s3) ; RegisterRemoteCapabilities(s3,s4) ; BuildRouter(s4,s5) ; RouteEvent.begin(s5,s6,e1) ; RouteEvent.end(s6,s7,e1,r1) ; ReplyOverHttp(s7,s8,e1,r1) ; StopLibrary(s8,s9)
spring.S1.gloss  JAR j1 whose class c1 declares n1, and remote declaration rc1 named n2; RegisterJarCapabilities puts h1 under n1 and hc under healthcheck; e1 targets n1 over HTTP.

spring.S2  ScanJarForHandlers(s0,s1,j1) ; InstantiateHandler(s1,s2,c1,h1) ; RegisterJarCapabilities(s2,s3) ; AbortAssembly(s3,s4)
spring.S2.gloss  JAR j1 whose class c1 declares n1, and remote declaration rc1 also named n1.
```
