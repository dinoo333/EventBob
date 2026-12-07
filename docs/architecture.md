# EventBob

## 1. High Level Architectural Purpose

EventBob is a container framework for bundling capabilities into a single deployable process (a microlith) to
eliminate the chatty-application anti-pattern caused by excessive network calls between capabilities. It loads
capabilities JARs in-process, discovers their declared capabilities, and routes events to them without network overhead.
It also supports location transparency: capabilities hosted in remote microliths are registered and routed identically
to local ones, so the routing layer is agnostic to handler location.
"TODO: It also discovers interceptors in those JARs and applies them to hosted capabilities as selected by an aspects
configuration kept outside every JAR."

The system is composed of Maven modules with a strict inward dependency direction: a framework-agnostic domain core,
reusable Spring Boot and Dropwizard infrastructure libraries, concrete deployable microlith applications, and
capabilities JARs that the microliths load at runtime.

---

## 2. Architectural Borders

```mermaid
graph TD
    subgraph EventBob["EventBob System"]
        Bootstrap["Bootstrap Microlith"]
        RouteEvent["Route Inbound Event"]
        DelegateRemote["Delegate to Remote Capability"]
        ShutdownMicrolith["Shut Down Microlith"]
    end

    HTTPClient["HTTP Client"] -->|POST /events| EventBob
    EventBob -->|HTTP POST /events| RemoteMicrolith["Remote Microlith"]
    OperatorOrOrchestrator["Operator / Orchestrator"] -->|starts / stops process| EventBob
```

### Border: Microlith Process

Description: The system boundary is the running microlith process. External actors interact with it over HTTP. The
system sends outbound HTTP calls only when delegating to remote capabilities.

Interactors:

- HTTP Client
    - Summary: Any caller that sends events to the microlith for processing.
    - Flow:
        - caller sends HTTP POST to the events endpoint with a wire-format event body
        - the inbound adapter deserialises the body into a domain event
        - the router resolves the target capability name from the event
        - if no handler is registered for the target then an error event is returned
        - if the target is a remote capability then the event is forwarded via HTTP to the remote microlith
        - otherwise the event is delivered to the local handler in-process
        - the handler result is serialised to wire format and returned in the HTTP response
        - on error: if the handler raises a failure the error callback is applied and the error event is returned

- Remote Microlith
    - Summary: A peer microlith that hosts capabilities declared as remote in this microlith's configuration.
    - Flow:
        - the router delivers an event to a remote handler adapter registered under a capability name
        - the adapter converts the domain event to wire format and posts it to the remote endpoint
        - the remote microlith processes the event and returns a wire-format response
        - the adapter converts the wire-format response back to a domain event and returns it to the router
        - on error: HTTP error status or transport exception is surfaced as a handling failure to the caller

- Operator / Orchestrator
    - Summary: Starts and stops the microlith process.
    - Flow:
        - operator starts the process; the application entry point bootstraps the framework runtime
        - the wiring configuration collects the capabilities JAR locations and remote capability declarations
        - "TODO: the wiring configuration also collects the aspects configuration location, if any, and loads
          interceptors from the same JARs."
        - each capabilities JAR is loaded in its own class loader and its capabilities are registered with the router;
          each remote capability is registered as an HTTP adapter
        - the inbound HTTP endpoint is bound and the embedded server starts
        - operator stops the process; in-flight work completes within the shutdown grace period
        - the host closes the router, then the capabilities JARs' class loaders
        - on error: if no capability source is supplied, or a capabilities JAR or capability cannot be loaded or created,
          startup aborts and the process exits
        - "TODO: on error: if no JAR contributes a capability and no remote capability is supplied, a JAR contributes
          neither a capability nor an interceptor, the aspects configuration cannot be read, is malformed or has an
          invalid capability-name pattern, an interceptor name is duplicated, unknown or listed twice by one aspect, or
          an interceptor cannot be loaded or created, startup aborts with a message and the process exits."

---

## 3. Layers

```mermaid
graph TD
    MicrolithApp["io.eventbob.example.microlith.*\n(Application Layer)"]
    SpringLib["io.eventbob.spring\n(Infrastructure Library Layer)"]
    DropwizardLib["io.eventbob.dropwizard\n(Infrastructure Library Layer)"]
    Core["io.eventbob.core\n(Domain Layer)"]
    CapabilitiesJars["io.eventbob.example.echo, lower, upper\n(Capabilities JARs)"]
    MicrolithApp -->|imports and configures| SpringLib
    SpringLib -->|depends on| Core
    MicrolithApp -->|imports and configures| DropwizardLib
    DropwizardLib -->|depends on| Core
    CapabilitiesJars -->|integrates against| Core
    MicrolithApp -.->|supplies location of| CapabilitiesJars
```

### Layer: Domain Layer — io.eventbob.core

Description: The innermost layer. Defines the domain model, routing abstractions, handler integration contracts, and the
capabilities JAR loader. Carries no framework dependencies. All other modules depend inward on this layer; this layer
depends on nothing outside the JDK.
"TODO: Core also defines the interceptor contract and its name marker, loads interceptors with the capabilities of the
same JAR, selects each hosted capability's interceptors, the healthcheck's included, from the aspects configuration it
is given, and wraps the capability with them; it never reads the aspects configuration file."

Components:

- Event router: holds the capability-to-handler map, routes events by capability name, executes handlers on virtual
  threads, exposes itself as a dispatcher.
- Handler integration contract: the single-method contract all capabilities must satisfy; receives a dispatcher for
  outbound delegation.
- Dispatcher: the outbound-event facility provided to handlers at call time; supports async and sync send semantics.
- Handler loader contract: the loading abstraction whose factory hides the capabilities JAR loader; manages resources
  via a close contract.
- Capability marker: a repeatable annotation that binds a handler to one or more capability identifiers.
- Capabilities JAR loader: loads each capabilities JAR in its own class loader and creates its capabilities; aborts
  startup on any invalid JAR or capability.

Inbound Layer Dependencies: io.eventbob.spring, io.eventbob.dropwizard, capabilities JARs
Outbound Layer Dependencies: JDK only

### Layer: Infrastructure Library Layer — io.eventbob.spring

Description: The middle layer. A reusable library that bridges the framework-agnostic core to the Spring Boot runtime.
Provides an HTTP server adapter for inbound event processing, an HTTP client adapter for outbound remote-capability
delegation, Spring-aware wiring that aggregates multiple handler sources, and a built-in healthcheck capability. Ships
no entry point and no hard-coded configuration; all handler sources are provided by the importing application.
"TODO: The wiring reads the aspects configuration from the location the application supplies, if any, and hands it to
core; it registers no interceptor of its own."

Components:

- Wiring configuration: collects capabilities JAR locations and remote capability declarations via constructor
  injection; loads them; detects duplicates; produces the router bean; on context close, closes the router before the
  capabilities JARs' class loaders.
- Inbound HTTP endpoint: exposes the events HTTP endpoint; translates wire-format bodies to domain events, delegates to
  the router, translates results back to wire format.
- Wire transfer object: the anti-corruption DTO for the HTTP boundary; carries serialisation metadata; translates to and
  from the domain routing envelope; never crosses into core.
- Remote handler adapter: implements the handler integration contract; converts domain events to wire format, posts to a
  remote endpoint, converts wire-format responses back to domain events.
- Remote loader: implements the handler loader contract; creates one remote handler adapter per remote capability
  declaration.
- Remote capability declaration: a configuration value object mapping a capability name to a remote endpoint URI.
- Healthcheck handler: a built-in capability registered unconditionally by the wiring configuration.

Inbound Layer Dependencies: io.eventbob.example.microlith.*
Outbound Layer Dependencies: io.eventbob.core

### Layer: Infrastructure Library Layer — io.eventbob.dropwizard

Description: The middle layer. A reusable library that bridges the framework-agnostic core to the Dropwizard runtime.
Provides an HTTP server adapter for inbound event processing, an HTTP client adapter for outbound remote-capability
delegation, Dropwizard-aware wiring that aggregates multiple handler sources, and a built-in healthcheck capability.
Ships no entry point and no hard-coded configuration; all handler sources are provided by the importing application.
"TODO: The wiring reads the aspects configuration from the location the application supplies, if any, and hands it to
core; it registers no interceptor of its own."

Components:

- EventBobBundle: a ConfiguredBundle<Configuration> plus Managed implementation that collects capabilities JAR locations
  and remote capability declarations via constructor arguments; loads them; detects duplicates; produces the router; on
  Managed.stop, closes the router before the capabilities JARs' class loaders.
- EventResource: exposes the JAX-RS events HTTP endpoint; translates wire-format bodies to domain events, delegates to
  the router, translates results back to wire format.
- EventDto: the anti-corruption DTO for the HTTP boundary; carries serialisation metadata; translates to and from the
  domain routing envelope; never crosses into core.
- HttpEventHandlerAdapter: implements the handler integration contract; converts domain events to wire format, posts to
  a remote endpoint, converts wire-format responses back to domain events.
- RemoteHandlerLoader: implements the handler loader contract; creates one HttpEventHandlerAdapter per remote capability
  declaration.
- RemoteCapability: a configuration value object mapping a capability name to a remote endpoint URI.
- HealthcheckHandler: a built-in capability registered unconditionally by EventBobBundle.

Inbound Layer Dependencies: io.eventbob.example.microlith.dw.*
Outbound Layer Dependencies: io.eventbob.core

### Layer: Application Layer — io.eventbob.example.microlith.*

Description: The outermost layer. Concrete deployable microlith processes. Each application declares which capabilities
JARs to host (by location), which capabilities to serve remotely, and on which port to listen. Contains no domain logic
and no infrastructure code — only framework configuration.
"TODO: Each application may also declare the location of an aspects configuration."

Components:

- Application entry point: declares the handler sources and imports the library wiring configuration; provides the
  component scan scope for the inbound endpoint.

Inbound Layer Dependencies: none — this is the outermost layer.
Outbound Layer Dependencies: io.eventbob.spring or io.eventbob.dropwizard (per application). No compile dependency on
any capabilities JAR.

### Layer: Capabilities JARs — io.eventbob.example.echo, io.eventbob.example.lower, io.eventbob.example.upper

Description: Closed leaves loaded at runtime from their location; each integrates only against EventBob's contracts and
carries its own libraries.
"TODO: A JAR in this layer may contribute capabilities, interceptors, or both; no layer depends on it."

---

## 4. Use Cases

```mermaid
graph LR
    Bootstrap["Bootstrap Microlith"]
    ProcessEvent["Process Inbound Event"]
    ForwardRemote["Forward Event to Remote Capability"]
    DispatchBetweenCapabilities["Dispatch Between Local Capabilities"]
    Shutdown["Shut Down Microlith"]
    Bootstrap --> ProcessEvent
    ProcessEvent --> ForwardRemote
    ProcessEvent --> DispatchBetweenCapabilities
    Shutdown
```

### Use Case: Bootstrap Microlith

Description: The process starts; all capability sources are loaded and the HTTP server begins accepting requests.

Scenarios:

- Scenario: all sources available then the framework runtime initialises; capabilities JARs are loaded and their
  capabilities created; remote capability HTTP adapters are created; the healthcheck is registered; the router is built;
  the inbound endpoint is bound; the server starts accepting requests.
- Alternate scenario: a self-contained capabilities JAR is hosted then the JAR is loaded in its own class loader that
  delegates child-first, except for EventBob's contracts and the JDK, which always resolve from the host; its
  capabilities are registered using only EventBob's contracts; its own libraries take precedence over the host's copies
  and are invisible to other capabilities JARs.
- "TODO: alternate scenario — supplied JARs contribute interceptors then each interceptor is created in its JAR's class
  loader and is available under its interceptor name; the aspects configuration is read once; each hosted capability,
  the healthcheck included, is wrapped by the interceptors of the first aspect whose capability-name pattern matches its
  whole name, in listed order, before the router is built; remote capability HTTP adapters are not wrapped."
- "TODO: alternate scenario — a supplied JAR contributes interceptors and no capability then it is loaded like any JAR;
  startup does not abort for its lack of a capability."
- "TODO: alternate scenario — no aspects configuration is supplied then the microlith behaves as with an aspects
  configuration that has no aspect, and core treats the two identically; each contributed interceptor is reported as
  listed by no aspect."
- Alternate scenario: duplicate capability names across sources, including the healthcheck, then the wiring
  configuration detects the conflict before building the router; startup aborts.
- Alternate scenario: the microlith is supplied no capabilities JAR and no remote capability then startup aborts; the
  process exits without accepting requests.
- "TODO: replaces the preceding scenario — no supplied JAR contributes a capability and no remote capability is
  supplied, checked after the JARs are loaded, then startup aborts; the process exits without accepting requests."
- Alternate scenario: a supplied capabilities JAR contributes no capability then startup aborts; the process exits
  without accepting requests.
- "TODO: replaces the preceding scenario — a supplied JAR contributes neither a capability nor an interceptor then
  startup aborts; the process exits without accepting requests."
- Alternate scenario: a supplied capabilities JAR cannot be read, or a hosted capability cannot be loaded or created,
  then startup aborts; the process exits without accepting requests.
- "TODO: alternate scenario — the aspects configuration cannot be read, is malformed, or has an invalid capability-name
  pattern then startup aborts with a message stating the reason; the process exits without accepting requests."
- "TODO: alternate scenario — two contributed interceptors share an interceptor name, or an aspect lists an interceptor
  name that no supplied JAR contributes or lists one name twice, then startup aborts with a message naming it; the
  process exits without accepting requests."
- "TODO: alternate scenario — a contributed interceptor cannot be loaded or created then startup aborts with a message
  stating the reason; the process exits without accepting requests."
- "TODO: alternate scenario — a contributed interceptor is listed by no aspect then a warning naming its interceptor
  name is logged; the warning is no reason to abort startup."
- "TODO: alternate scenario — the aspects configuration was edited since the previous start, and nothing else changed,
  then this startup applies the edited configuration."

### Use Case: Process Inbound Event

Description: An HTTP client sends an event to the microlith; the system routes it to the appropriate capability and
returns the result.

Scenarios:

- Scenario: known local capability then the inbound adapter translates the wire-format body to a domain event; the
  router resolves the capability and dispatches to the local handler in-process; the handler result is translated to
  wire format and returned as an HTTP response.
- "TODO: alternate scenario — known local capability whose whole name matches an aspect's capability-name pattern then
  only the interceptors of the first such aspect act on the invocation: on the event in listed order before the
  capability, and on the result in reverse order, each on the result as it reaches it; the caller receives the result
  as the intercepted capability returns it."
- "TODO: alternate scenario — an interceptor replaces the result it acts on, with a failure or a success, then the
  replacement is the result that the interceptors listed before it act on as it reaches each of them; the caller
  receives the result as the intercepted capability returns it."
- "TODO: alternate scenario — an interceptor ends the invocation without passing the event on then neither the
  interceptors listed after it nor the capability acts on that invocation; the result it returns is the result that
  the interceptors listed before it act on, as it reaches each of them."
- "TODO: alternate scenario — the capability acts then its result, a success or a failure, is the result its
  interceptors act on, as it reaches each of them; the caller receives the result as the intercepted capability returns
  it."
- "TODO: alternate scenario — an interceptor fails, while acting on the event or on the result, then that failure is
  treated as a capability failure would be: it is the result that the interceptors listed before it act on, as it
  reaches each of them; when it fails while acting on the event, neither the interceptors listed after it nor the
  capability acts on that invocation."
- Alternate scenario: known remote capability then the router delivers the event to the remote handler adapter, which
  forwards it via HTTP to the remote microlith; the remote result is returned to the original caller.
- Alternate scenario: unknown capability then the router applies the error callback; an error event is returned to the
  caller.
- Alternate scenario: handler raises a failure then the error callback is applied; the error event is serialised and
  returned.

### Use Case: Forward Event to Remote Capability

Description: The router transparently delegates an event to a capability hosted in a peer microlith.

Scenarios:

- Scenario: remote microlith available then the remote handler adapter converts the domain event to wire format; posts
  it to the remote endpoint; receives a 2xx response; converts the wire-format body back to a domain event; returns the
  result to the router.
- Alternate scenario: remote microlith returns HTTP error then the adapter surfaces a handling failure; the router
  applies the error callback; the error event is returned to the original caller.
- Alternate scenario: network failure then the transport exception is wrapped in a handling failure; if interrupted the
  interrupt flag is restored; the error is propagated to the caller.
- "TODO: alternate scenario — an aspect's capability-name pattern matches the remote capability's name then no
  interceptor of this microlith acts on the forwarded event or its result, because remote handler adapters are never
  wrapped."

### Use Case: Dispatch Between Local Capabilities

Description: A running handler sends an outbound event to another capability within the same microlith using the
dispatcher.

Scenarios:

- Scenario: async dispatch then the handler calls the dispatcher with an outbound event; the future is returned
  immediately; the caller controls the timeout via the future.
- Alternate scenario: sync dispatch then the handler calls the dispatcher with a timeout; execution blocks until the
  result is available or the timeout expires; on timeout a handling failure is raised.
- "TODO: alternate scenario — dispatch to a capability this microlith hosts then its intercepted capability behaves
  exactly as when its event arrives over HTTP, including when an interceptor ends the invocation without passing the
  event on and when one fails, because both paths enter the router and reach the same intercepted capability."

### Use Case: Shut Down Microlith

Description: The process is stopped; in-flight work completes before the capabilities JARs' class loaders are closed.

Scenarios:

- Scenario: clean shutdown then the server stops accepting requests; the host closes the router, which awaits in-flight
  handler executions within the shutdown grace period; the host then closes the capabilities JARs' class loaders.
- Alternate scenario: in-flight work exceeds the shutdown grace period then the router stops waiting; the class loaders
  are closed; that work is not guaranteed to complete.
- "TODO: alternate scenario — some JARs contribute only interceptors then their class loaders close with the others,
  after the router."

---

## 5. AI Invariants: structure, boundaries, dependency direction

- Inward dependency direction: io.eventbob.core must not depend on io.eventbob.spring, io.eventbob.dropwizard, or any
  microlith application module. io.eventbob.spring and io.eventbob.dropwizard must not depend on any microlith
  application module. Dependency arrows point inward toward core only.
- Core carries no framework dependencies: no Spring, Dropwizard, HTTP client, or serialisation library import is
  permitted in io.eventbob.core. Its only allowed dependency is the JDK.
- No framework leakage across the core boundary: framework types, serialisation annotations, and HTTP client types must
  never appear in io.eventbob.core. All translation between wire format and domain types occurs in the infrastructure
  library layer.
- Infrastructure library ships no entry point: io.eventbob.spring and io.eventbob.dropwizard must not contain a main
  class or hard-coded handler configuration. All handler sources are provided by the importing application via
  constructor injection.
- Application layer contains no domain logic and no infrastructure code: microlith application modules declare
  capabilities JAR locations, remote capabilities, and framework configuration only. They never compile against a
  capabilities JAR.
- "TODO: Microlith application modules may also declare an aspects configuration location; they never compile against
  a JAR that contributes interceptors."
- Mutual exclusivity of infrastructure libraries: an application module imports and configures exactly one of
  io.eventbob.spring or io.eventbob.dropwizard as its infrastructure library, never both.
- Location transparency: remote handler adapters are registered under capability names indistinguishable from local
  handler registrations. The router must not and cannot observe the difference between a local and a remote handler.
- Capability uniqueness enforced before router construction: duplicate capability names across all handler sources,
  including the built-in healthcheck, must cause a hard failure before the router is built, not at routing time.
- Blocking close contract: the router's close operation awaits in-flight handlers that finish within the shutdown grace
  period before returning, so callers can release class loaders without use-after-free on handler classes.
- Shutdown ordering: a host closes the router before the capabilities JARs' class loaders.
- Self-contained capabilities JARs: a hosted capabilities JAR depends on nothing outside itself except EventBob's
  contracts and the JDK; its own libraries take precedence over the host's copies and are invisible to other
  capabilities JARs, while EventBob's contracts and the JDK always resolve from the host.
- Capabilities JAR loading belongs to core: hosts load capabilities JARs only through the handler loader contract's
  factory; no host creates its own class loader for a capabilities JAR.
- "TODO: Every supplied JAR is self-contained under the rule above, whether it contributes capabilities, interceptors,
  or both."
- "TODO: Interceptors attach only to hosted capabilities, the healthcheck included, by wrapping their handlers before
  the router is built; the router never sees interceptors or aspects, and remote handler adapters are never wrapped."
- "TODO: For a hosted capability, the handler the router holds and delivers events to is its intercepted capability, so
  in §2 and §4 the local handler, its result and its failure mean those of the intercepted capability."
- "TODO: Interceptor loading and aspect selection belong to core; hosts only read the aspects configuration and pass it
  to core, and no host or application registers an interceptor in code."
