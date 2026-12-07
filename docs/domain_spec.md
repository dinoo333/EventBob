# EventBob Domain Specification

## 1. Domain Purpose and Scope

### Business problem being modeled

Many distributed systems over-decompose their services, resulting in chatty architectures where microservices make
excessive network calls to each other. This saturates the network, degrades performance, and creates operational
complexity that outweighs the benefits of decomposition.

EventBob models the concept of a **microlith**: a deployment unit that bundles multiple microservice capabilities into a
single process, routing events between them in-process rather than over the network. The microlith remains
architecturally a microservice to the outside world but eliminates inter-service network overhead for its bundled
capabilities.

The core domain concern is **capability-based event routing**: discovering which capabilities exist, mapping events to
the correct capability handler, and maintaining location transparency so that routing logic is independent of whether a
capability is co-located or remote.

### Explicit non-goals

- Not a general-purpose messaging or event-streaming platform
- Not a solution for bidirectional deployment flexibility ("deploy together OR separately at will")
- Not a framework for domain event sourcing; the term "event" refers to a routing envelope, not a domain occurrence
- Not responsible for transport-level concerns such as HTTP, gRPC, or serialization format; those belong to
  infrastructure adapters
- Not a dependency injection container; handler wiring is the handler's own responsibility using whatever framework it
  chooses
- Not a guarantor of shared libraries on the host classpath; a capabilities JAR's own libraries take precedence over them, and EventBob promises nothing about a JAR that relies on them.

---

## 2. Ubiquitous Language

### Core Terms

| Term (synonyms)                            | Definition                                                                                                                   | Context                       | Canonical Definition                                                                                                            |
|--------------------------------------------|------------------------------------------------------------------------------------------------------------------------------|-------------------------------|---------------------------------------------------------------------------------------------------------------------------------|
| Microlith                                  | A deployment unit that bundles capabilities from capabilities JARs, remote capabilities, or both into a single process       | Deployment, routing           | A process hosting an EventBob router loaded with one or more capability handlers                                                |
| TODO: JAR (supplied JAR) | The self-contained packaging in which capabilities, interceptors, or both are delivered to a microlith | Integration, deployment | A JAR with no dependencies outside itself: it integrates only against EventBob's contracts; its third-party libraries travel inside it, shaded (flattened into the JAR itself; nested library JARs are not part of the meaning), take precedence over the host classpath's copies, and are invisible to the capabilities and interceptors of other JARs, as theirs are to its own; calling another capability through the Dispatcher is runtime collaboration, not a dependency; the host application's framework and configuration, and external systems it reaches itself, are outside it. It is supplied to a microlith when the operator gives its location to the host application, and it contributes each capability and each interceptor it declares. Which capabilities and interceptors it holds is its maintainer's choice; EventBob attaches no meaning to the grouping |
| Capabilities JAR | The packaging in which one or more capabilities and their handlers are delivered to a microlith | Integration, deployment | A JAR with no dependencies outside itself: it integrates only against EventBob's contracts; its third-party libraries travel inside it, shaded (flattened into the JAR itself; nested library JARs are not part of the meaning), take precedence over the host classpath's copies, and are invisible to other capabilities JARs; calling another capability through the Dispatcher is runtime collaboration, not a dependency; the host application's framework and configuration, and external systems it reaches itself, are outside it. Which capabilities it holds is its maintainer's choice; EventBob attaches no meaning to the grouping. "TODO: revised — a capabilities JAR is a JAR that contributes at least one capability, and it may also contribute interceptors; its self-containment, isolation and grouping are those of a JAR." |
| Host application (host)                    | The Dropwizard or Spring application that runs a microlith                                                                   | Deployment                    | The realization-specific application hosting a microlith; its framework and configuration are outside any capabilities JAR; its classpath may supply shared libraries that a capabilities JAR does not carry. "TODO: revised — its framework and configuration are outside every JAR, not only capabilities JARs; the aspects configuration is not part of the host application." |
| Operator                                   | The party who runs a microlith and supplies the capabilities JARs it hosts                                                   | Deployment                    | The role that supplies a capabilities JAR's location to the host application; may add shared libraries to the host classpath at its own risk. "TODO: revised — the operator supplies each JAR's location, whatever the JAR contributes, and may supply the aspects configuration." |
| Shutdown grace period                      | The bounded time a stopping microlith allows in-flight work to finish                                                        | Shutdown                      | In-flight handler executions that finish within it complete before the microlith stops; work exceeding it is not guaranteed |
| Capability (capability identifier)         | The named contract that a handler declares it can fulfill, identified by a string name and version                           | Routing, discovery            | A unique, versioned identifier binding an event target to a handler within a microlith                                          |
| TODO: Hosted capability (local capability) | A capability whose handler runs in the microlith: one contributed by a supplied JAR, or the built-in healthcheck | Routing, interception | Never a remote capability; a remote capability is hosted by another microlith. A microlith applies interceptors only to invocations of its hosted capabilities, the healthcheck included when an aspect's capability-name pattern matches it |
| EventHandler (handler)                     | The integration contract that a capability's handler class implements to process events for a declared capability                 | Integration, routing          | The single-method contract all handlers — local or remote — must satisfy                                                        |
| Event (routing envelope, message envelope) | An immutable transport envelope carrying routing information and a payload, passed between handlers                          | Routing                       | An immutable message with source, target, metadata, parameters, and an optional payload                                         |
| Dispatcher                                 | A facility provided to a handler at call time that allows it to send events to other capabilities                            | Handler execution             | The outbound-event facility enabling a handler to delegate to other capabilities, locally or remotely                           |
| Router                                     | The component that receives inbound events, resolves the target capability, and delivers the event to the registered handler | Routing                       | The single entry point for event processing within a microlith; owns the capability-to-handler registry                         |
| HandlerLoader (loader)                     | The mechanism for discovering and instantiating capability handlers from capabilities JARs or remote endpoints               | Startup                       | The loading abstraction that returns a capability-to-handler map; hides all concrete loading strategies                         |
| RemoteCapability                           | A mapping from capability name to a remote endpoint URI, representing a capability hosted in another process                 | Inter-microlith communication | A configuration record that declares a capability as remote and provides its network address. "TODO: delivering an event to a remote capability is forwarding; no interceptor of the forwarding microlith acts on the forwarded event or its result, and the microlith hosting the capability applies its own." |
| TODO: Forwarding | Delivering an event to a remote capability | Inter-microlith communication | The forwarding microlith sends the event to the microlith that hosts the capability and returns its result; none of the forwarding microlith's interceptors act on either |
| Location transparency                      | The property that routing logic treats local and remote handlers identically                                                 | Routing, architecture         | The guarantee that remote handlers implement the same handler contract as local handlers; location is an infrastructure concern |
| EventDto                                   | A data transfer object for serializing an event across an HTTP boundary                                                      | HTTP infrastructure           | The anti-corruption layer at the HTTP boundary; translates between domain events and JSON representations                       |
| Metadata                                   | Infrastructure-level routing and observability data carried in an event                                                      | Routing, observability        | Key-value pairs in an event used for correlation, tracing, and reply routing; not business data                                 |
| Parameters                                 | Business data carried in an event                                                                                            | Domain                        | Key-value pairs in an event representing the business inputs to a capability                                                    |
| TODO: Invocation | One delivery of an event to a hosted capability, received over HTTP or dispatched to it by another hosted capability, together with its result | Routing, interception | Its result is what the intercepted capability returns, success or failure. Forwarding an event to a remote capability is not an invocation of a hosted capability of the forwarding microlith |
| TODO: Interceptor | A unit of behavior, contributed by a JAR, that may act on the event of an invocation before the hosted capability does and on its result after | Interception | Not a handler: it declares no capability and is never a routing target. It applies to an invocation when the aspect selected for that invocation lists its interceptor name; it acts on the invocation when it runs on its event or result. An interceptor ends the invocation when it stops without passing the event on; neither the interceptors listed after it nor the capability then act on that invocation, the result that interceptor returns is the result that the interceptors listed before it act on, as it reaches each of them. An interceptor's failure is treated as a capability failure would be: it is the result that the interceptors listed before it act on, as it reaches each of them; when it fails while acting on the event, neither the interceptors listed after it nor the capability acts on that invocation; when it fails while acting on the result, the capability has already acted. An interceptor acts on the result as it reaches it, and may replace it with a failure or a success; the replacement is the result that the interceptors listed before it act on, as it reaches each of them |
| TODO: Intercepted capability | A hosted capability together with the interceptors that apply to its invocations; when none apply, the capability itself | Routing, interception | What it returns, success or failure, is the result of the invocation as the interceptors leave it, and the caller receives that result |
| TODO: Interceptor name | The name an interceptor declares | Interception | The only way an aspect refers to an interceptor; a namespace separate from capability names |
| TODO: Aspect | An entry of the aspects configuration that pairs one capability-name pattern with an ordered list of interceptor names | Interception | Identified by its position in the aspects configuration; it lists interceptor names, never interceptors directly |
| TODO: Aspect selection | Choosing, for an invocation of a hosted capability, the aspect whose interceptors apply to it | Interception | The selected aspect is the first aspect, in declared order, whose capability-name pattern matches the capability's whole name; when none matches, no aspect is selected |
| TODO: Capability-name pattern | The part of an aspect that selects hosted capabilities by name | Interception | Matched against the whole capability name; a match of part of the name does not count; the capability version plays no part. An invalid capability-name pattern is a misconfiguration of the aspects configuration |
| TODO: Aspects configuration | The operator-supplied, ordered list of the aspects of one microlith | Interception, deployment | Kept outside every JAR; editing it is not a change to any JAR, to Java code or to the host application |

### Commands

- RouteEvent: deliver an inbound event to the handler registered for the event's target capability within a microlith
- LoadHandlers: discover and instantiate all capability handlers from a set of capabilities JARs or remote capability
  declarations, returning a capability-to-handler registry
- ShutdownMicrolith: close the router, giving in-flight handler executions the shutdown grace period to complete, then
  close all loaders
- DispatchEvent: send an outbound event from a running handler to another capability, either asynchronously or
  synchronously

### Domain Events

- CapabilityRegistered: a capability handler was discovered and added to the router's capability registry during
  microlith startup
- EventRouted: an inbound event was matched to a registered capability and delivered to its handler
- EventRoutingFailed: no handler was registered for the event's target capability; the error path was taken
- CapabilityDuplicateDetected: two handlers declared the same capability identifier within a microlith; startup was
  aborted

### Queries

- ResolveCapability: look up the handler registered under a given capability name in the router's registry
- GetCapabilityMap: retrieve the full capability-to-handler map loaded by a HandlerLoader

---

## 3. Bounded Contexts

```mermaid
graph LR
    Core["Event Routing Core\n(io.eventbob.core)"]
    Spring["HTTP Integration\n(io.eventbob.spring)"]
    Dropwizard["HTTP Integration\n(io.eventbob.dropwizard)"]
    CapabilitiesJAR["Capabilities JAR\n(handler implementations)"]
    RemoteMicrolith["Remote Microlith\n(another EventBob process)"]
    Spring -->|depends on| Core
    CapabilitiesJAR -->|implements contracts from| Core
    Spring -->|adapts HTTP to/from| Core
    Spring -->|routes remote events to| RemoteMicrolith
    Dropwizard -->|depends on| Core
    Dropwizard -->|adapts HTTP to/from| Core
    Dropwizard -->|routes remote events to| RemoteMicrolith
```

### Context: Event Routing Core

Description: The innermost domain layer. Defines the routing envelope, capability declaration, handler contract, and
loader abstraction. Carries no framework dependencies. All other modules depend on this context; it depends on none of
them.

Business capability: capability-based in-process event routing and capability discovery from capabilities JARs

"TODO: this context also owns the meaning of interceptor, aspect and aspect selection, because they are defined over
invocations of hosted capabilities whatever the transport; every JAR, not only a capabilities JAR, implements contracts
from this context."

HTTP Integration is a single bounded context — shared business capability: exposing event routing over HTTP and bridging
inter-microlith communication — with two interchangeable technology realizations, Spring and Dropwizard, each documented
separately below for its concrete mechanics.

### Context: HTTP Integration (Spring)

Description: The Spring realization of the HTTP Integration context. Adapts inbound HTTP requests into domain events and
routes them through the core router. Adapts remote capability endpoints into handler implementations via the adapter
pattern, preserving location transparency. Handles this realization's HTTP, JSON, and Spring-specific wiring concerns.

Business capability: exposing event routing over HTTP and bridging inter-microlith communication

### Context: HTTP Integration (Dropwizard)

Description: The Dropwizard realization of the HTTP Integration context. Adapts inbound HTTP requests into domain events
via the JAX-RS EventResource and routes them through the core router. EventBobBundle, a ConfiguredBundle<Configuration>
and Managed implementation, wires handler sources into the router at startup and closes the router before the
capabilities JARs at shutdown. Adapts remote capability endpoints into handler implementations via HttpEventHandlerAdapter and
RemoteHandlerLoader, preserving location transparency. Handles this realization's HTTP, JSON, and Dropwizard-specific
wiring concerns.

Business capability: exposing event routing over HTTP and bridging inter-microlith communication

---

## 4. Domain Model

```mermaid
classDiagram
  Microlith "1" --> "1" Router : owns
  Microlith "1" --> "*" Capability : hosts
  Router "1" --> "*" Capability : resolves
  Capability "1" --> "1" EventHandler : routes to
  EventHandler ..> Event : handles
  EventHandler ..> Dispatcher : uses
  Dispatcher --> Router : delegates through
  HandlerLoader ..> Capability : discovers
  HandlerLoader ..> EventHandler : instantiates
  RemoteCapability ..> EventHandler : realized as adapter
  CapabilitiesJAR ..> EventHandler : packages
  CapabilitiesJAR ..> Capability : declares
```

"TODO: domain model additions — a microlith is supplied JARs; a JAR contributes capabilities and interceptors; a
microlith has at most one aspects configuration of ordered aspects; an aspect has one capability-name pattern and lists
interceptor names; an interceptor applies only to invocations of hosted capabilities."

---

## 5. AI Invariants: intention, purpose

- Capability identifiers are unique within a microlith: no two handlers may declare the same capability name and
  version; duplicate detection must cause a hard failure at load time, never at routing time
- Location transparency is unconditional: remote handlers must satisfy the same EventHandler contract as local handlers;
  routing logic must not contain any special cases for remote vs local execution. "TODO: applying interceptors only to
  hosted capabilities is not a routing special case: interceptors attach to a capability at the microlith that hosts
  it, and forwarding leaves them to that microlith."
- Core has zero external dependencies: the event routing core depends only on the JDK; no framework, library, or
  infrastructure import is permitted in the core module
- Dependency direction is inward only: infrastructure modules and capabilities JARs depend on core; core never imports
  from infrastructure modules. "TODO: this holds for every JAR, whether it contributes capabilities, interceptors, or
  both."
- Events are immutable: an event instance is immutable after construction; the only mutation path is copy-on-write via a
  builder
- Startup is all-or-nothing: a capabilities JAR that cannot be loaded (including one holding a class file that cannot
  be parsed), or a capability that cannot be created (including one declared on a class that does not implement
  EventHandler) or that duplicates another, aborts startup before accepting requests. "TODO: so do, each with a
  message stating the reason: a JAR of any kind that cannot be loaded; an interceptor that cannot be loaded or
  created; two interceptors with one interceptor name; an aspect that lists an interceptor name no supplied JAR
  contributes, or lists one interceptor name twice; and an aspects configuration that cannot be read, is malformed, or
  has an invalid capability-name pattern. An interceptor that no aspect lists is reported by a warning naming its
  interceptor name, and that is no reason to abort startup."
- Shutdown ordering is deterministic: in-flight handler executions complete within the shutdown grace period before
  the capabilities JARs' class loaders are closed. "TODO: this covers the interceptors acting on in-flight invocations,
  and the class loader of every supplied JAR, including one that contributes only interceptors."
- EventBob gives a handler no initialize or shutdown hook
- A microlith is supplied at least one capabilities JAR or at least one remote capability: a microlith supplied
  neither aborts startup before accepting requests. "TODO: a JAR that contributes only interceptors does not count: a
  microlith whose supplied JARs contribute no capability, and that is supplied no remote capability, aborts startup
  before accepting requests."
- Every supplied capabilities JAR contributes at least one capability: a supplied capabilities JAR that contributes
  none aborts startup before accepting requests, even when remote capabilities are supplied. "TODO: revised — every
  supplied JAR contributes at least one capability or at least one interceptor: a supplied JAR that contributes
  neither aborts startup before accepting requests, even when remote capabilities are supplied."
- "TODO: At most one aspect is selected for an invocation of a hosted capability: the first aspect, in declared order,
  whose capability-name pattern matches the capability's whole name. Exactly the interceptors it lists apply to that
  invocation; when no aspect matches, no interceptor applies."
- "TODO: Only the interceptors that apply to an invocation act on it, and no other interceptor acts on it. They act in
  listed order: the first listed acts first on the event and last on the result, and each acts on the result as it
  reaches it. If one of them ends the invocation without passing the event on, or fails while acting on the event,
  neither the interceptors listed after it nor the capability acts on that invocation. When one of them ends the
  invocation, the result that interceptor returns is the result that the interceptors listed before it act on, as it
  reaches each of them. When the capability acts on the invocation, the capability's result, a success or a failure,
  is the result the acting interceptors act on, as it reaches each of them. An interceptor's failure is treated as a capability
  failure would be: it is the result that the interceptors listed before it act on, as it reaches each of them. An
  interceptor may replace the result it acts on with a failure or a success; the replacement is the result that the
  interceptors listed before it act on, as it reaches each of them. The intercepted capability returns the result as
  the interceptors leave it, and the caller receives that result."
- "TODO: Interceptors apply where a capability is hosted: an invocation of a hosted capability gets the same
  interceptors whether its event is received over HTTP or dispatched to it by another hosted capability; forwarding an
  event to a remote capability applies none of the forwarding microlith's interceptors."
- "TODO: The aspects configuration is read at startup: an edit takes effect at the next startup and needs no change to
  any JAR, to Java code or to the host application. A microlith supplied no aspects configuration behaves as if
  supplied one with no aspect."
- Routing envelopes are not domain events: the term "event" in EventBob refers to a routing envelope (request/response
  wrapper), not to a domain occurrence in the event-sourcing sense; this distinction must be preserved in all
  documentation and code