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
| Isolated class loader (per-JAR class loader) | A dedicated class loader created for a single JAR, scoped to that JAR's classes while sharing core contracts | Class isolation, loading | The mechanism that keeps each JAR's classes separate from other JARs while sharing core contracts; one isolated class loader is created per JAR, whatever the JAR contributes, and stays open until the loader is closed |
| Discovery phase | The first phase of handler loading, in which JARs are scanned and their capability-annotated classes and the classes that declare an interceptor name are identified and loaded without instantiation | Loading | The separation of class scanning from object creation inside the loader; produces the discovered handler classes and interceptor classes |
| Instantiation phase | The second phase of handler loading, in which discovered interceptor classes and discovered handler classes are instantiated exactly once, and each capability is registered with its handler | Loading | The object-creation step that follows the discovery phase; a handler class declaring multiple capabilities is instantiated once and shared across all its registrations. A capability name to which interceptors apply is registered as an intercepted capability around that shared instance. Built-in capabilities are registered in this phase too, with the interceptors that apply to them; the loader does not create them |
| Error envelope (default error event)         | A fallback routing envelope produced when no handler is registered for the target capability and the caller's error callback returns null or itself fails | Error handling                       | The guarantee that the router always returns a valid event; the error envelope carries the original event, the error message, and the error type in its payload                                                                              |
| Standard metadata vocabulary                 | The set of well-known metadata key names defined by the core module for routing, correlation, and observability                                           | Routing, observability               | Canonical string keys carried in an event's Metadata map: `correlation-id`, `reply-to`, `method`, `path`, `trace-id`, `span-id`                                                                                                              |
| Synchronous forwarding handler               | A handler integration contract implementation that forwards a request to an external system synchronously and translates the reply back into an event     | Handler integration, remote adapters | An abstract base class that sequences request-building, delegate invocation, and response-parsing, and normalizes any unexpected failure from those steps into a handler error; concrete adapters (e.g. HTTP) supply the three collaborators |
| EventBuilder                                 | A route-keyed extension point, split into independent request- and response-building operations, that lets registered handlers modify an event's parameters/metadata during construction, matched by source/target            | Routing, extensibility               | A configured registry of two independent source/target-keyed callback sets — one for `request` (source defaults from the template's target; target is supplied explicitly), one for `response` (source/target both default from a full swap of the template's target/source) — each invoked eagerly, once, against the returned builder before it is handed to the caller; unmatched routes build unmodified. `Event` itself carries no inherent request/response distinction — that distinction exists only in which `EventBuilder` operation and policy set produced it, not in the `Event` shape.                                                                                              |
| Interceptor (interceptor contract)           | A unit of behavior that may act on the event of an invocation before the handler does, and on its result after                                            | Interception                         | Not a handler, and never a routing target. It acts on the invocation's event, then ends the invocation by returning without passing the event on, fails by throwing, or passes the same event to its next step. When it passes the event on, it acts on the one result that reaches it, the next step's event or failure, and may replace that result by returning another event or by throwing. One interceptor serves concurrent invocations, so it must be thread-safe |
| Interceptor name                             | The name an interceptor declares, by an annotation on its class                                                                                           | Interception                         | The only way an aspect refers to an interceptor. The annotation is not repeatable, so a class declares at most one interceptor name                                                                                                         |
| Next step (next)                             | What an interceptor passes the event on to: the interceptor listed after it, or the handler after the last interceptor                                    | Interception                         | Given to one interceptor for one invocation. It passes the same event on and returns the step's result, or throws the step's failure unchanged. The interceptor may use it at most once, and only before it returns or throws; any other use is a failure of that interceptor |
| Invocation                                   | One delivery of an event to an intercepted capability, together with its result                                                                           | Interception                         | Its result is the event returned or the failure thrown, as the interceptors leave it                                                                                                                                                        |
| Intercepted capability                       | A handler together with the interceptors that apply to it, in listed order                                                                                | Interception                         | It is itself a handler. The first listed interceptor acts first on the event and last on the result. When an interceptor ends the invocation or fails while acting on the event, neither the interceptors listed after it nor the handler act on that invocation. When every interceptor passes the event on, the handler acts on that same event. A result, a success or a failure, reaches the interceptors listed before the interceptor or handler that produced it, in reverse order, and each acts on it as it reaches it. The caller receives the result as the interceptors leave it |
| Aspects configuration                        | The ordered list of the aspects of one microlith                                                                                                          | Interception                         | Its order is the declared order that aspect selection follows. With no aspect, no interceptor applies to any capability                                                                                                                     |
| Aspect                                       | An entry of the aspects configuration that pairs one capability-name pattern with an ordered list of interceptor names                                   | Interception                         | Identified by its position in the aspects configuration, counted from 1. It lists interceptor names, never interceptors directly; the list may be empty and holds each name at most once                                                    |
| Capability-name pattern                      | The part of an aspect that selects capabilities by name                                                                                                   | Interception                         | A regular expression in the java.util.regex dialect, matched against the whole capability name; a match of part of the name does not count. Matching is case-sensitive unless the pattern sets an inline flag such as `(?i)`. An absent, blank or invalid pattern is a misconfiguration of the aspects configuration |
| Aspect selection                             | Choosing, for a capability name, the aspect whose interceptors apply to that capability                                                                   | Interception                         | The selected aspect is the first aspect, in declared order, whose capability-name pattern matches the whole capability name; exactly the interceptors it lists apply, in listed order. An aspect with an empty list is still selected, so it shadows later aspects and no interceptor applies. When no aspect matches, no aspect is selected and no interceptor applies |

### Commands

- DeclareCapability: bind a handler class to one or more capability names by placing capability declarations on the
  class at compile time
- ScanJarForHandlers: traverse all class files in a JAR, identifying the classes that carry capability declarations
  and the classes that carry the interceptor-name annotation, without loading any other class; a class that carries a
  capability declaration but does not implement the handler contract aborts startup, and so does a class that carries
  the interceptor-name annotation but does not implement the interceptor contract, or whose annotation gives no
  interceptor name or a blank one
- InstantiateHandler: construct a single handler instance from a discovered handler class; share the instance across all
  capability registrations for that class
- ProduceErrorEnvelope: construct a fallback routing envelope from the original event and the routing failure when the
  error callback returns null or fails

### Domain Events

- HandlerDiscovered: a class carrying at least one capability declaration was found during JAR scanning,
  loaded by the JAR's isolated class loader, and confirmed to implement the handler contract
- CapabilityBound: a handler instance was successfully mapped to a capability name in the capability-to-handler registry
- IsolatedClassLoaderCreated: an isolated class loader was created for a JAR during loading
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
  InterceptedCapability ..|> EventHandler : is a
  InterceptedCapability "1" --> "1" EventHandler : wraps
  InterceptedCapability "1" --> "*" Interceptor : applies in listed order
  Interceptor ..> Event : acts on
  Interceptor ..> InterceptorName : declares
  AspectsConfiguration "1" --> "*" Aspect : orders
  Aspect ..> InterceptorName : lists
```

---

## 5. AI Invariants: intention, purpose

- Capability declarations and interceptor names are the sole discovery mechanism: the loader must not register any
  handler that does not carry at least one capability declaration on its class, and must not create any interceptor
  whose class does not declare an interceptor name; a class with neither is skipped, not a hard failure; a class with
  both aborts startup; a JAR in which every class is skipped contributes neither a capability nor an interceptor and
  aborts startup; this rule covers handlers discovered from JARs, not built-in capabilities, which are given to the
  loader rather than discovered
- One isolated class loader per JAR: the loader must create exactly one isolated class loader per JAR, whatever the
  JAR contributes; sharing class loaders across JARs is forbidden
- Discovery precedes instantiation: the discovery phase must complete across all JARs before any handler or
  interceptor is instantiated; duplicate capability names and capability-annotated classes that cannot be loaded must
  cause a hard failure before instantiation begins, and so must a JAR capability that claims a built-in capability's
  name, duplicate interceptor names, classes that declare an interceptor name and cannot be loaded, and an aspect
  that lists an interceptor name no JAR contributes
- Error envelope is unconditional: the router must never propagate an unhandled exception to the caller; if the error
  callback returns null or itself throws, an error envelope must be produced from the original event
- Standard metadata vocabulary is additive and non-prescriptive: the core module defines key names as a shared
  vocabulary; handlers and infrastructure may add further metadata keys without violating any invariant; the core module
  must not validate metadata key presence
- Isolated class loaders outlive the router: a handler or an interceptor may load classes and read resources from its
  JAR while it runs, so its isolated class loader is closed only after the router is closed
- An aspects configuration is checked when it is created: an absent aspect, an absent, blank or invalid capability-name
  pattern, an absent interceptor-name list, an absent or blank interceptor name, or an interceptor name listed twice in
  one aspect fails its creation; the message names the first faulty aspect by its position. One interceptor name may
  appear in several aspects
- At most one aspect is selected for a capability name: the first, in declared order, whose capability-name pattern
  matches the whole name; a match of part of the name never selects an aspect
- Interceptors act in listed order: the first listed acts first on the event and last on the result; an interceptor
  that ends the invocation or fails while acting on the event stops the interceptors listed after it and the handler
  from acting on that invocation
- An intercepted capability adds no failure handling of its own: it never catches, wraps or unwraps a failure, so a
  failure reaches each interceptor listed before its source, and then the caller, as the same instance, unless an
  interceptor replaces it
- An interceptor uses its next step at most once per invocation, and only before it returns or throws; any other use
  is a failure of that interceptor. The next step passes on the event the interceptor received
