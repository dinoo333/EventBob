# io.eventbob.core Domain Specification

## 1. Domain Purpose and Scope

### Business problem being modeled

The `io.eventbob.core` module solves the problem of wiring multiple capability handlers into a single routing process
without introducing framework dependencies or coupling loading strategies to routing logic. It provides the stable
contracts that every handler and loader implementation must satisfy, plus the concrete loading and routing machinery that implements those contracts using only the JDK.

Within the EventBob system, this module is the Event Routing Core bounded context: the innermost layer that owns the
routing envelope, capability declaration mechanism, and handler loading strategies. All other modules depend inward on these contracts; this module depends on nothing outside the JDK.

### Explicit non-goals

- Not responsible for HTTP, JSON serialization, or any transport-layer concern
- Not a dependency injection container; EventBob only creates a capability's handler, and the handler builds its own
  collaborators inside its capabilities JAR
- Not a general-purpose class loader framework; the isolated class loader strategy is internal and not extensible from
  outside this module
- Not responsible for distributed tracing infrastructure; the standard metadata vocabulary defines key names only, not
  collection or propagation mechanics

---

## 2. Ubiquitous Language

### Core Terms

| Term (synonyms)                              | Definition                                                                                                                                                | Context                              | Canonical Definition                                                                                                                                                                                                                         |
|----------------------------------------------|-----------------------------------------------------------------------------------------------------------------------------------------------------------|--------------------------------------|----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Capability declaration (capability marker)   | A repeatable annotation placed on a handler implementation class that binds that class to one or more capability names                                    | Discovery, routing                   | The mechanism by which a handler class advertises the capability identifiers it can serve; a single class may carry multiple declarations, each naming a distinct capability                                                                 |
| Isolated class loader (per-JAR class loader) | A dedicated class loader created for a single capabilities JAR, scoped to that JAR's classes while sharing core contracts                                 | Class isolation, loading             | The mechanism that keeps each capabilities JAR's classes separate from other capabilities JARs while sharing core contracts; one isolated class loader is created per JAR and stays open until the loader is closed                          |
| Discovery phase                              | The first phase of handler loading, in which capabilities JARs are scanned and their capability-annotated classes are identified and loaded without instantiation | Loading                     | The separation of class scanning from object creation inside the loader; produces a list of discovered handler records                                                                                                                       |
| Instantiation phase                          | The second phase of handler loading, in which discovered handler classes are instantiated exactly once and mapped to their declared capabilities          | Loading                              | The object-creation step that follows the discovery phase; a handler class declaring multiple capabilities is instantiated once and shared across all its registrations                                                                      |
| Error envelope (default error event)         | A fallback routing envelope produced when no handler is registered for the target capability and the caller's error callback returns null or itself fails | Error handling                       | The guarantee that the router always returns a valid event; the error envelope carries the original event, the error message, and the error type in its payload                                                                              |
| Standard metadata vocabulary                 | The set of well-known metadata key names defined by the core module for routing, correlation, and observability                                           | Routing, observability               | Canonical string keys carried in an event's Metadata map: `correlation-id`, `reply-to`, `method`, `path`, `trace-id`, `span-id`                                                                                                              |
| Synchronous forwarding handler               | A handler integration contract implementation that forwards a request to an external system synchronously and translates the reply back into an event     | Handler integration, remote adapters | An abstract base class that sequences request-building, delegate invocation, and response-parsing, and normalizes any unexpected failure from those steps into a handler error; concrete adapters (e.g. HTTP) supply the three collaborators |
| EventBuilder                                 | A route-keyed extension point, split into independent request- and response-building operations, that lets registered handlers modify an event's parameters/metadata during construction, matched by source/target            | Routing, extensibility               | A configured registry of two independent source/target-keyed callback sets — one for `request` (source defaults from the template's target; target is supplied explicitly), one for `response` (source/target both default from a full swap of the template's target/source) — each invoked eagerly, once, against the returned builder before it is handed to the caller; unmatched routes build unmodified. `Event` itself carries no inherent request/response distinction — that distinction exists only in which `EventBuilder` operation and policy set produced it, not in the `Event` shape.                                                                                              |

### Commands

- DeclareCapability: bind a handler class to one or more capability names by placing capability declarations on the
  class at compile time
- ScanJarForHandlers: traverse all class files in a capabilities JAR, identifying the classes that carry capability
  declarations without loading any other class; a class that carries a capability declaration but does not implement
  the handler contract aborts startup
- InstantiateHandler: construct a single handler instance from a discovered handler class; share the instance across all
  capability registrations for that class
- ProduceErrorEnvelope: construct a fallback routing envelope from the original event and the routing failure when the
  error callback returns null or fails

### Domain Events

- HandlerDiscovered: a class carrying at least one capability declaration was found during capabilities JAR scanning,
  loaded by the JAR's isolated class loader, and confirmed to implement the handler contract
- CapabilityBound: a handler instance was successfully mapped to a capability name in the capability-to-handler registry
- IsolatedClassLoaderCreated: an isolated class loader was created for a capabilities JAR during loading
- IsolatedClassLoaderReleased: a per-JAR isolated class loader was closed during microlith shutdown after the router
  was closed
- ErrorEnvelopeProduced: a fallback routing envelope was constructed because the error callback returned null or itself
  threw

### Queries

- InspectCapabilityDeclarations: read all capability declarations from a handler class to determine its declared
  capability names

---

## 3. Bounded Contexts

```mermaid
graph LR
  Core["Event Routing Core\n(io.eventbob.core)"]
  Spring["HTTP Integration\n(io.eventbob.spring)"]
  CapabilitiesJAR["Capabilities JAR\n(handler implementations)"]
  RemoteMicrolith["Remote Microlith\n(another EventBob process)"]

  Spring -->|depends on contracts from| Core
  CapabilitiesJAR -->|implements contracts from| Core
  Spring -->|adapts HTTP to/from| Core
  Spring -->|routes remote events to| RemoteMicrolith
```

### Context: Event Routing Core

Description: The innermost domain layer. Defines the routing envelope, capability declaration mechanism, handler
integration contract, and loader abstraction. Carries no framework dependencies. Provides the concrete capabilities JAR
loading machinery hidden behind a factory method. All other modules depend on this context; it depends on none of them.

Business capability: capability-based in-process event routing and capability discovery from capabilities JARs

---

## 4. Domain Model

```mermaid
classDiagram
  Router "1" --> "*" Capability : resolves
  Capability "1" --> "1" EventHandler : routes to
  EventHandler ..> Event : handles
  EventHandler ..> Dispatcher : uses
  EventHandler ..> EventBuilder : uses
  EventBuilder ..> "Event.Builder" : configures
  SyncForwardingEventHandler ..|> EventHandler : implements
  Dispatcher --> Router : delegates through
  HandlerLoader ..> Capability : produces
  HandlerLoader ..> EventHandler : instantiates
  HandlerLoader ..> IsolatedClassLoader : creates per JAR
  EventHandler ..> CapabilityDeclaration : carries
  Router ..> ErrorEnvelope : produces on routing failure
```

---

## 5. AI Invariants: intention, purpose

- Capability declarations are the sole discovery mechanism: the loader must not register any handler that does not carry
  at least one capability declaration on its class; a class without a capability declaration is skipped, not a hard
  failure; a capabilities JAR in which every class is skipped contributes no capability and aborts startup
- One isolated class loader per JAR: the loader must create exactly one isolated class loader per capabilities JAR;
  sharing class loaders across JARs is forbidden
- Discovery precedes instantiation: the discovery phase must complete across all capabilities JARs before any handler is
  instantiated; duplicate capability names and capability-annotated classes that cannot be loaded must cause a hard
  failure before instantiation begins
- Error envelope is unconditional: the router must never propagate an unhandled exception to the caller; if the error
  callback returns null or itself throws, an error envelope must be produced from the original event
- Standard metadata vocabulary is additive and non-prescriptive: the core module defines key names as a shared
  vocabulary; handlers and infrastructure may add further metadata keys without violating any invariant; the core module
  must not validate metadata key presence
- Isolated class loaders outlive the router: a handler may load classes and read resources from its capabilities JAR
  while it handles events, so its isolated class loader is closed only after the router is closed
