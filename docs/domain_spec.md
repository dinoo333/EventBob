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

"TODO: reconciliation note — the non-goal above disclaims responsibility for how a transport is implemented (wire
format, protocol mechanics); it is a separate claim from the Ubiquitous Language term 'Transport' below, which names
which channel a remote dispatch happens over as a matching criterion for configured behavior. The system caring which
channel (for matching purposes) does not mean it cares how that channel works internally; this non-goal is unaffected
and stands as written."

---

## 2. Ubiquitous Language

### Core Terms

| Term (synonyms)                            | Definition                                                                                                                   | Context                       | Canonical Definition                                                                                                            |
|--------------------------------------------|------------------------------------------------------------------------------------------------------------------------------|-------------------------------|---------------------------------------------------------------------------------------------------------------------------------|
| Microlith                                  | A deployment unit that bundles multiple microservice capabilities into a single process                                      | Deployment, routing           | A process hosting an EventBob router loaded with one or more capability handlers                                                |
| Microservice                               | Code packaged in a JAR that integrates with EventBob by implementing one or more capability handlers                         | Integration                   | An independently developed and versioned unit of business capability, delivered as a JAR                                        |
| Capability (capability identifier)         | The named contract that a handler declares it can fulfill, identified by a string name                                       | Routing, discovery            | A unique identifier binding an event target to a handler within a microlith                                                     |
| EventHandler (handler)                     | The integration contract that a microservice implements to process events for a declared capability                          | Integration, routing          | The single-method contract all handlers — local or remote — must satisfy                                                        |
| Event (routing envelope, message envelope) | An immutable transport envelope carrying routing information and a payload, passed between handlers                          | Routing                       | An immutable message with source, target, metadata, parameters, and an optional payload                                         |
| Dispatcher                                 | A facility provided to a handler at call time that allows it to send events to other capabilities                            | Handler execution             | The outbound-event facility enabling a handler to delegate to other capabilities, locally or remotely                           |
| Router                                     | The component that receives inbound events, resolves the target capability, and delivers the event to the registered handler | Routing                       | The single entry point for event processing within a microlith; owns the capability-to-handler registry                         |
| HandlerLoader (loader)                     | The mechanism for discovering and instantiating capability handlers from JARs or remote endpoints                            | Startup                       | The loading abstraction that returns a capability-to-handler map; hides all concrete loading strategies                         |
| HandlerLifecycle (lifecycle holder)        | The container-side lifecycle contract for handlers that require initialization and cleanup                                   | Lifecycle                     | The three-phase contract (initialize, retrieve, shutdown) between the EventBob container and a handler                          |
| LifecycleContext (lifecycle context)       | The context carrier provided to a handler during initialization                                                              | Lifecycle                     | A value carrying configuration, an optional dispatcher, and an optional framework context                                       |
| RemoteCapability                           | A mapping from capability name to a remote endpoint URI, representing a capability hosted in another process                 | Inter-microlith communication | A configuration record that declares a capability as remote and provides its network address                                    |
| Location transparency                      | The property that routing logic treats local and remote handlers identically                                                 | Routing, architecture         | The guarantee that remote handlers implement the same handler contract as local handlers; location is an infrastructure concern |
| EventDto                                   | A data transfer object for serializing an event across an HTTP boundary                                                      | HTTP infrastructure           | The anti-corruption layer at the HTTP boundary; translates between domain events and JSON representations                       |
| Metadata                                   | Infrastructure-level routing and observability data carried in an event                                                      | Routing, observability        | Key-value pairs in an event used for correlation, tracing, and reply routing; not business data                                 |
| Parameters                                 | Business data carried in an event                                                                                            | Domain                        | Key-value pairs in an event representing the business inputs to a capability                                                    |
| Behavior (interceptor in configuration)   | What a configured aspect attaches to the element it matches: a unit of cross-cutting conduct invoked as part of processing that element, named in configuration and invoked in the order the aspect's own list declares it. "Behavior" is the business-level word and "interceptor" the mechanism/configuration word for the same thing — the same split as "aspect" (business) and "entry" (configuration), not a second concept. A behavior has no name or identity of its own in the model: only the selected aspect's list is ever read, so there is nothing to identify a behavior against. Where a behavior wraps an invocation, the first one its aspect declares is the outermost. | Cross-cutting behavior | The unit of conduct an aspect attaches to its matched element; realised for the capability-name-keyed aspect set as `CapabilityInterceptor`, which wraps the capability invocation and delegates to the remainder of the chain. |
| TODO: Route                                | An event's source/target pairing, used as a matching key for route-scoped configured behavior — distinct from matching by capability name. | Routing, cross-cutting behavior | Provisional (TODO) — pending confirmation via the acceptance tests and implementation that would justify settling this definition. |
| TODO: Transport                            | The channel a remote dispatch call happens over (e.g. which network/protocol path), used in combination with route as a matching key so behavior can be configured per-channel — not the same claim as the transport-level-concerns non-goal above (see reconciliation note), which is about not caring how a channel is implemented, not about not caring which channel is used for matching. | Cross-cutting behavior, remote dispatch | Provisional (TODO) — pending confirmation via the acceptance tests and implementation that would justify settling this definition. |
| TODO: Configured aspect (aspect)           | A single configured rule attaching an ordered list of behaviors to a matching key — invoked in declaration order, and not collapsed if the same behavior is listed twice (whether such a duplicate is a configuration error to be rejected is an implementation-validation concern, not a model one) — the matching key is either a capability name, a route, or a route+transport pair, depending on which use case the aspect belongs to; "aspect" is shorthand for the same concept, not a separate one. | Cross-cutting behavior | Provisional (TODO) — pending confirmation via the acceptance tests and implementation that would justify settling this definition; also provisional on whether one uniform aspect concept (vs. three distinct per-matching-key aspect concepts) turns out to hold once implemented. |
| TODO: Aspect selection (first-match-wins)  | Choosing, for one matched element within one aspect set, the single aspect whose behaviors apply: the first aspect in declaration order whose pattern matches. A capability-name pattern matches only the capability's whole name: `echo` matches `echo` and not `echo-service`. Selection is positional only — breadth or specificity of a pattern is never computed, compared, or detected, so writing entries most-specific-first is the config author's responsibility. The aspect so chosen is "the selected aspect"; aspects that matched but were not selected contribute nothing and are not a named concept. | Cross-cutting behavior | Provisional (TODO) — pending confirmation via the acceptance tests and implementation that would justify settling this definition. |
| TODO: Declaration order (evaluation order) | The order aspects appear in configuration. It governs two things at once: which aspect is selected within an aspect set (the first match), and the order in which the selected aspect's own behaviors are invoked. "Evaluation order" is a synonym for the same single ordering, not a second, separately configurable one — there is no priority or sort key apart from where an entry is written. | Cross-cutting behavior | Provisional (TODO) — pending confirmation via the acceptance tests and implementation that would justify settling this definition. |
| TODO: Aspect set                           | All aspects sharing one matching key kind — capability name, route, or route+transport — forming the scope within which aspect selection picks exactly one. There are exactly three aspect sets, never four: route-keyed request and response behavior belong to one single set, so the one aspect selected for a route supplies both its request behaviors and its response behaviors. Selection never crosses aspect sets: each set selects independently, so one request may have an aspect applied from each. | Cross-cutting behavior | Provisional (TODO) — pending confirmation via the acceptance tests and implementation that would justify settling this definition. |
| TODO: Baseline aspect                      | An aspect its author wrote to match broadly, intended as the default for everything no narrower aspect claims first, and conventionally declared last in its aspect set; "baseline" is authoring intent only — the system has no notion of baseline-ness, gives such an aspect no special standing, and will not apply it at all when any earlier-declared aspect in the same set also matches. | Cross-cutting behavior | Provisional (TODO) — pending confirmation via the acceptance tests and implementation that would justify settling this definition. |

### Commands

- RouteEvent: deliver an inbound event to the handler registered for the event's target capability within a microlith
- LoadHandlers: discover and instantiate all capability handlers from a set of JAR files or remote capability
  declarations, returning a capability-to-handler registry
- InitializeHandler: invoke the three-phase lifecycle on a handler that requires initialization, providing it with
  configuration, dispatcher, and optional framework context
- ShutdownMicrolith: close the router and all loaders, completing in-flight events and releasing handler resources in
  registration order
- DispatchEvent: send an outbound event from a running handler to another capability, either asynchronously or
  synchronously

### Domain Events

- CapabilityRegistered: a capability handler was discovered and added to the router's capability registry during
  microlith startup
- EventRouted: an inbound event was matched to a registered capability and delivered to its handler
- EventRoutingFailed: no handler was registered for the event's target capability; the error path was taken
- HandlerInitialized: a lifecycle handler completed its initialize phase and its handler instance was retrieved
- HandlerShutDown: a lifecycle handler completed its shutdown phase during microlith teardown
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
    HandlerJAR["Microservice JAR\n(handler implementation)"]
    RemoteMicrolith["Remote Microlith\n(another EventBob process)"]
    Spring -->|depends on| Core
    HandlerJAR -->|implements contracts from| Core
    Spring -->|adapts HTTP to/from| Core
    Spring -->|routes remote events to| RemoteMicrolith
    Dropwizard -->|depends on| Core
    Dropwizard -->|adapts HTTP to/from| Core
    Dropwizard -->|routes remote events to| RemoteMicrolith
```

### Context: Event Routing Core

Description: The innermost domain layer. Defines the routing envelope, capability declaration, handler contract, loader
abstraction, and lifecycle primitives. Carries no framework dependencies. All other modules depend on this context; it
depends on none of them.

Business capability: capability-based in-process event routing and handler lifecycle management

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
and Managed implementation, wires handler sources into the router at startup and tears down inline lifecycles at
shutdown. Adapts remote capability endpoints into handler implementations via HttpEventHandlerAdapter and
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
  HandlerLifecycle --> EventHandler : produces
  HandlerLifecycle ..> LifecycleContext : initialized with
  LifecycleContext ..> Dispatcher : carries
  RemoteCapability ..> EventHandler : realized as adapter
  Microservice ..> EventHandler : implements
  Microservice ..> Capability : declares
```

---

## 5. AI Invariants: intention, purpose

- Capability identifiers are unique within a microlith: no two handlers may declare the same capability name;
  duplicate detection must cause a hard failure at load time, never at routing time
- Location transparency is unconditional: remote handlers must satisfy the same EventHandler contract as local handlers;
  routing logic must not contain any special cases for remote vs local execution
- Core has zero external dependencies: the event routing core depends only on the JDK; no framework, library, or
  infrastructure import is permitted in the core module
- Dependency direction is inward only: infrastructure and handler JARs depend on core; core never imports from
  infrastructure modules
- Events are immutable: an event instance is immutable after construction; the only mutation path is copy-on-write via a
  builder
- The container controls lifecycle: the EventBob container is the sole authority on when a handler is initialized and
  when it is shut down; handlers do not self-initialize
- Shutdown ordering is deterministic: the router must complete all in-flight handler executions before handler loaders
  are closed; lifecycle shutdown must complete before the handler's class loader is released
- Routing envelopes are not domain events: the term "event" in EventBob refers to a routing envelope (request/response
  wrapper), not to a domain occurrence in the event-sourcing sense; this distinction must be preserved in all
  documentation and code
- "TODO: Exactly one aspect applies: for one matched element within one aspect set, exactly one aspect's behaviors are
  invoked — the first match in declaration order — and no other matching aspect contributes anything. Selection must
  remain positional: no code may compute, compare, or rank pattern specificity. A broadly-matching aspect declared
  after a narrower one is replaced outright, not added to, and there is no removal or suppression mechanism; silently
  shadowing a mandatory baseline aspect is a knowingly accepted consequence of this rule, not a defect to be guarded
  against in code."
- "TODO: Aspect selection does not cross aspect sets: capability-name-keyed, route-keyed, and route+transport-keyed
  aspects select independently, so first-match-wins never means one aspect wins across the three; a single request may
  legitimately have one selected aspect from each."