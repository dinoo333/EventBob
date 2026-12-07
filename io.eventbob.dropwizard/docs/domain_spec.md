# HTTP Integration — Domain Specification

## 1. Domain Purpose and Scope

### Business problem being modeled

Microliths must accept events submitted over HTTP from external clients and from other microliths, and must be able to
delegate events to capabilities hosted in remote microliths. Neither of these concerns can be allowed to pollute the
framework-agnostic event routing core. This module models the translation work that occurs at the HTTP boundary:
receiving inbound requests and turning them into domain routing envelopes, and wrapping remote capability endpoints so
that they satisfy the same handler contract as locally loaded handlers.

The module also models the assembly of a microlith from two handler sources — capabilities JARs and remote capability
declarations — plus the built-in healthcheck capability, producing a single, fully configured router that serves as the
microlith's internal routing hub.

### Explicit non-goals

- Not responsible for event routing logic; that belongs to the Event Routing Core context
- Not a handler implementation; handler business logic ships in separate capabilities JARs
- Not a general HTTP proxy or API gateway; it exposes exactly one routing endpoint
- Not responsible for authentication, authorisation, or rate-limiting at the HTTP boundary
- Not a configuration system; all handler sources are provided by the importing microlith application

---

## 2. Ubiquitous Language

### Core Terms

| Term (synonyms)                            | Definition                                                                                                                                                          | Context                        | Canonical Definition                                                                                                                                                                                                                                                                                                                                    |
|--------------------------------------------|---------------------------------------------------------------------------------------------------------------------------------------------------------------------|--------------------------------|---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Wire Transfer Object (wire-format DTO)     | The anti-corruption translation object that carries an event's fields across the HTTP boundary in serialisable form                                                 | HTTP boundary                  | A value object that converts bidirectionally between the domain routing envelope and JSON wire format; it never crosses into the core and is never used as a domain object                                                                                                                                                                              |
| Inbound Endpoint (events endpoint)         | The single HTTP entry point that receives routing envelopes submitted by external callers and routes them through the local router                                  | Server adapter                 | The HTTP surface of a microlith; it deserialises the wire format, invokes the router, and serialises the result back to wire format                                                                                                                                                                                                                     |
| Remote Handler Adapter (HTTP adapter)      | An implementation of the handler contract that wraps a remote microlith's inbound endpoint and makes it indistinguishable from a local handler at the routing level | Client adapter                 | The adapter that converts domain routing envelopes to wire format, posts them to a remote inbound endpoint, and converts the response back to a domain routing envelope                                                                                                                                                                                 |
| Remote Loader                              | The handler loader implementation that creates one remote handler adapter per remote capability declaration and returns the resulting capability-to-adapter map     | Startup, client adapter        | The loading strategy for remote capabilities; it satisfies the HandlerLoader contract using RemoteCapability configuration records                                                                                                                                                                                                                      |
| Wiring Configuration (microlith assembler) | The integration point that collects all handler sources, loads them, rejects capability names repeated across handler sources, and produces a ready router                        | Startup, configuration         | The component — implemented as EventBobBundle, a `ConfiguredBundle<Configuration>` and `Managed` — that receives JAR locations and remote capability declarations as constructor arguments and merges them, with the healthcheck capability, into a single capability registry before building the router; each argument may be null or empty, but the JARs must contribute a capability or a remote capability must be supplied, or startup aborts |
| Healthcheck Capability                     | A built-in capability shipped with this library and registered unconditionally under the "healthcheck" capability name | Built-in capabilities          | The infrastructure-owned capability that returns system health status; it requires no configuration. The wiring configuration passes it to the JAR loader, which returns it with the JAR capabilities. It cannot be overridden: a JAR capability or remote capability named "healthcheck" is a duplicate. It is not a handler source, so it does not count as one supplied |
| Handling Failure                           | The domain-level error that surfaces transport problems, HTTP error responses, and wire-format parse errors back into the routing core as a uniform failure type    | Client adapter, error handling | The core's error type used to communicate handler-level failures; remote adapter failures are always reported through this type                                                                                                                                                                                                                         |

### Commands

- AssembleMicrolith: read the aspects configuration, when its location is supplied, before the JARs are loaded; load
  the JARs with the built-in healthcheck, which the JAR loader returns with the JAR capabilities; check that the JARs
  contribute a capability or a remote capability is supplied; load the remote capability map; detect duplicates; and
  build the router
- AcceptInboundEvent: receive an HTTP POST carrying a wire-format routing envelope, translate it to a domain routing
  envelope, route it through the local router, and return the result as wire format
- ForwardToRemoteCapability: translate a domain routing envelope to wire format, POST it to a remote inbound endpoint,
  parse the response, and return the resulting domain routing envelope
- ShutdownLibrary: close the router, giving in-flight handler executions the shutdown grace period to complete, then
  close the JARs' class loaders

### Domain Events

- MicrolithAssembled: the wiring configuration successfully merged all handler sources, registered the built-in
  healthcheck, and produced a ready router
- DuplicateCapabilityRejected: two capability declarations, from one handler source or from different ones, or a
  declaration and the built-in healthcheck, carried the same capability name; assembly was aborted before the router
  was built
- InboundEventAccepted: an HTTP POST arrived at the inbound endpoint and was successfully translated into a domain
  routing envelope for routing
- RemoteDelegationSucceeded: the remote handler adapter received a 2xx response and returned a domain routing envelope
  to the router
- RemoteDelegationFailed: the remote handler adapter encountered an HTTP error or network failure and surfaced a
  handling failure to the router

### Queries

- ResolveHandlerSources: retrieve the JAR locations and remote capability declarations supplied by the
  importing application
- GetRemoteAdapterMap: retrieve the capability-to-remote-handler-adapter map produced by the remote loader for a given
  set of remote capability declarations

---

## 3. Bounded Contexts

```mermaid
graph LR
    Core["Event Routing Core\n(io.eventbob.core)"]
    Dropwizard["HTTP Integration\n(io.eventbob.dropwizard)"]
    App["Microlith Application\n(io.eventbob.example.microlith.*)"]
    RemoteMicrolith["Remote Microlith\n(another EventBob process)"]
    HTTPClient["External HTTP Client"]
    Dropwizard -->|depends on| Core
    App -->|imports and configures| Dropwizard
    HTTPClient -->|POST events| Dropwizard
    Dropwizard -->|POST events| RemoteMicrolith
```

### Context: HTTP Integration

Description: The bounded context responsible for the HTTP surface of a microlith. It owns the translation between the
HTTP wire format and domain routing envelopes in both directions, the assembly of a router from heterogeneous handler
sources, and the structural guarantee that remote capabilities satisfy the same handler contract as local ones. It
carries no business logic and hard-codes no handler configuration; all domain knowledge lives in the core or in
capabilities JARs.

Business capability: exposing event routing over HTTP and making inter-microlith remote delegation transparent to the
routing core

### Context: Event Routing Core

Description: Defines the routing envelope, handler contract, loader abstraction, and the router.
This context is upstream of HTTP Integration; HTTP Integration depends on it. Referenced here as the upstream context
whose contracts this module adapts to and from the HTTP wire format.

Business capability: capability-based in-process event routing and capability discovery from capabilities JARs

---

## 4. Domain Model

```mermaid
classDiagram
    EventBobBundle "1" --> "1" Router: produces
    EventBobBundle "1" --> "*" CapabilitiesJAR: loads, and releases after the router
    EventBobBundle "1" --> "1" RemoteHandlerLoader: delegates to
    EventBobBundle "1" --> "1" HealthcheckHandler: registers unconditionally
    RemoteHandlerLoader "1" --> "*" RemoteCapability: reads
    RemoteHandlerLoader "1" --> "*" HttpEventHandlerAdapter: creates
    HttpEventHandlerAdapter ..> EventDto: translates through
    EventResource ..> EventDto: translates through
    EventResource ..> Router: routes through
    HttpEventHandlerAdapter ..> HandlingFailure["Handling Failure"]: surfaces on error
```

---

## 5. AI Invariants: intention, purpose

- EventDto is the sole crossing point between the HTTP wire format and the domain model; it must never be used as a
  domain object or passed through core routing logic
- HttpEventHandlerAdapter must implement the handler contract without modification; the core router must not and cannot
  distinguish a remote adapter from a local handler
- No two capability declarations may carry the same capability name, whether they come from one handler source or
  from different ones, and none may carry the name of the built-in healthcheck; a duplicate must cause a hard failure
  before the router is built. The remote loader rejects a name repeated within its remote capability declarations; the
  JAR loader rejects a name repeated across JARs or equal to a built-in capability's name; the wiring
  configuration rejects a name that both the JARs and the remote capability declarations carry, and a remote
  capability named "healthcheck"
- A capability is supplied: JAR locations and remote capability declarations may each be
  null or empty, but if the JARs contribute no capability and no remote capability is supplied, startup aborts
  after the JARs are loaded and before the router is built; a JAR that contributes only interceptors does not count,
  and the built-in healthcheck does not count as a supplied handler source
- The healthcheck capability is unconditional; no handler source may suppress or override it (a JAR capability or
  remote capability named "healthcheck" is a duplicate); it reaches the router through the JAR loader, and its
  registration must always precede router construction
- All transport failures, HTTP error responses, and wire-format parse errors that occur in HttpEventHandlerAdapter must
  be surfaced exclusively as EventHandlingException; no HTTP or transport type may cross into the core
- EventBobBundle owns the JARs' class loaders for the library's lifetime; on teardown it closes the router
  first, so in-flight handler executions complete within the shutdown grace period before those class loaders are
  closed
- This module ships no entry point and no hard-coded handler configuration; all handler sources are provided by the
  importing microlith application through EventBobBundle's constructor arguments
