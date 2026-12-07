# io.eventbob.dropwizard Architecture

## 1. High Level Architectural Purpose

This module is the infrastructure library layer of EventBob. It bridges the framework-agnostic core domain to the
Dropwizard runtime by providing EventResource, a JAX-RS `POST /events` endpoint for inbound event processing,
HttpEventHandlerAdapter and RemoteHandlerLoader for outbound remote-capability delegation, EventBobBundle — a
`ConfiguredBundle<Configuration>` and `Managed` implementation — that aggregates multiple handler sources, and a
built-in healthcheck capability via HealthcheckHandler. It is a reusable library — it ships no entry point and
hard-codes no configuration. EventBobBundle takes two handler sources, `handlerJarPaths` and `remoteCapabilities`. Each
may be null or empty, but the JARs must contribute a capability or a remote capability must be supplied, or startup
aborts. It may also take the location of an aspects configuration as a third constructor argument; the bundle reads it
once at startup and hands it to core, which applies the interceptors.

---

## 2. Architectural Borders

```mermaid
graph TD
    subgraph dropwizard["io.eventbob.dropwizard"]
        WireHandlers["Wire Handlers into Router"]
        AcceptInboundEvent["Accept Inbound HTTP Event"]
        DelegateToRemote["Delegate to Remote Capability"]
        ProvideHealthcheck["Provide Healthcheck"]
    end

    App["Microlith Application\n(io.eventbob.example.microlith.dw.*)"] -->|imports| dropwizard
    dropwizard -->|depends on| Core["io.eventbob.core"]
    dropwizard -->|HTTP| RemoteMicrolith["Remote Microlith"]
    HTTPClient["HTTP Client"] -->|POST /events| dropwizard
```

### Border: Dropwizard Infrastructure Library

The module sits between microlith applications — which configure it — and the core domain — which it adapts. It never
lets framework types, serialisation annotations, or HTTP client primitives cross into the core. Translation always
occurs at this layer's boundary via a dedicated transfer object.

**Interactors:**

- Interactor: Wire Handlers into Router
    - Summary: Collects the JARs and remote capability declarations, detects duplicates, and produces a
      fully configured router instance.
    - Flow: EventBobBundle receives JAR paths and remote capability declarations, and optionally the aspects
      configuration location, as constructor arguments; at Dropwizard's `run(Configuration, Environment)` phase,
      `EventBobBundle.eventBob(...)` reads the aspects configuration from that location (empty when the location is
      null or blank), creates the capabilities JAR loader via `HandlerLoader.jarLoader`, with that aspects
      configuration and the built-in healthcheck, and holds it until stop; it loads the capabilities from the JARs,
      the healthcheck among them, and aborts startup if they hold no capability other than the healthcheck and no
      remote capability is supplied; it then registers the
      capabilities from the JARs, then one HttpEventHandlerAdapter per remote capability via RemoteHandlerLoader, which
      throws `IllegalStateException` on a name repeated within the remote capability declarations; a name already
      registered, including `healthcheck`, throws `IllegalStateException` before `EventBob.Builder.build()` constructs
      the router; on any failure the loader is closed before the failure is rethrown; the bundle is single-use once the
      loader exists, even after a failed call; a failure to read the aspects configuration comes first and does not
      use it up.

- Interactor: Accept Inbound HTTP Event
    - Summary: Translates an HTTP POST carrying a wire-format event into a domain event, routes it through the router,
      and maps the response back to wire format for the HTTP reply.
    - Flow: an HTTP POST arrives at EventResource's `/events` endpoint; Jersey deserialises the body into an EventDto;
      `EventDto.toEvent()` converts it to a domain event; `EventBob.processEvent(event, errorCallback)` routes it
      through the router and returns a `CompletableFuture<Event>`; Jersey suspends the response pending the future; when
      the future completes, `EventDto.fromEvent(...)` converts the result back to wire format; the wire-format body is
      returned to the caller.

- Interactor: Delegate to Remote Capability
    - Summary: Wraps a remote microlith's events endpoint as a handler so the router treats it identically to a local
      handler.
    - Flow: RemoteHandlerLoader creates one HttpEventHandlerAdapter per RemoteCapability declaration and throws
      `IllegalStateException` on a repeated capability name; each adapter is registered under the declared capability
      name; when the router delivers an event to that capability, the adapter
      converts the domain event to wire format via `EventDto.fromEvent`, POSTs it to `remoteEndpoint.resolve("/events")`
      using the JDK `HttpClient`, and on a 2xx response parses the body back into an EventDto and returns the resulting
      domain event; HTTP 4xx/5xx responses and network failures are wrapped as `EventHandlingException` and surfaced as
      handling failures.

- Interactor: Provide Healthcheck
    - Summary: Built-in handler registered unconditionally under the "healthcheck" capability, returning system health
      status.
    - Flow: an event targeting the healthcheck capability arrives; HealthcheckHandler builds a reply event via
      EventBuilder, with source set to the handler's own capability ("healthcheck") and target set to the original
      caller (the inbound event's source), and payload set to `true`; the result is returned to the caller; core wraps
      the handler with the interceptors an aspect selects for "healthcheck", as for any hosted capability.

---

## 3. Layers

```mermaid
graph TD
    Bundle["Bundle"]
    ServerAdapter["Server Adapter"]
    ClientAdapter["Client Adapter"]
    Handlers["Built-in Handlers"]
    Core["io.eventbob.core"]
    Bundle -->|uses| ClientAdapter
    Bundle -->|uses| Handlers
    Bundle -->|depends on| Core
    ServerAdapter -->|depends on| Bundle
    ServerAdapter -->|depends on| Core
    ClientAdapter -->|depends on| Core
    Handlers -->|depends on| Core
```

### Layer: Bundle

**Description:** Aggregates all handler sources and produces the router. The single integration point that microlith
applications interact with by passing constructor arguments and registering the bundle with Dropwizard's `Bootstrap`.

**Components:**

- EventBobBundle: accepts the two handler sources and, as a third constructor argument, the aspects configuration
  location, loads them, requires a capability from the JARs or a remote capability, rejects a capability name repeated
  across them or equal to `healthcheck`, wires the router, and via a registered `Managed` instance closes the router
  before the capabilities JAR loader. The two-argument constructor means no aspects configuration.
- Aspects configuration reader: reads the file at the location once, before the capabilities JAR loader is created,
  and builds core's aspects configuration from it. The file is one YAML document with the single key `aspects`: a
  list, possibly empty, of entries in declared order, each with exactly the keys `capabilityNamePattern` (a string,
  matched against the whole capability name) and `interceptorNames` (a list of strings, possibly empty). A file that
  cannot be read fails with `Cannot read aspects configuration: <path>`; a document of any other shape (empty, a key
  missing, unknown or duplicated, a null value or list element, a non-string scalar, a second document) fails with
  `Malformed aspects configuration: <path>: <reason>`. Both are `IllegalStateException`s. Core's checks of the aspects
  pass through unchanged.

**Inbound dependencies:** Dropwizard bootstrap/run lifecycle; constructor arguments from the importing microlith
application.
**Outbound dependencies:** io.eventbob.core (router, handler loader contract), Client Adapter layer, Built-in Handlers
layer.

### Layer: Server Adapter

**Description:** Accepts inbound HTTP events and translates between the HTTP wire representation and the domain model.

**Components:**

- EventResource: exposes the JAX-RS `/events` endpoint; delegates to the router and returns the result asynchronously
  via `CompletableFuture`; contains no business logic.
- EventDto: the anti-corruption DTO for the HTTP boundary; carries serialisation metadata; translates to and from the
  domain routing envelope; never crosses into the core.

**Inbound dependencies:** Jersey/JAX-RS (HTTP request handling); Jackson JSON deserialisation.
**Outbound dependencies:** io.eventbob.core (routing envelope, router).

### Layer: Client Adapter

**Description:** Enables outbound inter-microlith communication by representing remote capabilities as local handler
instances.

**Components:**

- HttpEventHandlerAdapter: extends core's synchronous forwarding template (`SyncForwardingEventHandler`) to implement
  the handler integration contract; converts the domain routing envelope to wire format, posts to the remote endpoint,
  converts the wire-format response back to a domain routing envelope; surfaces all transport and protocol failures as
  handling failures.
- RemoteHandlerLoader: implements the handler loader contract; creates one HttpEventHandlerAdapter per remote capability
  declaration, throws `IllegalStateException` on a repeated capability name, and returns the capability-to-adapter map.
- RemoteCapability: a configuration value object mapping a capability name to a remote endpoint URI.
- EventDto: shared with the Server Adapter layer for JSON translation; the same DTO is used for both inbound and
  outbound wire format.

**Inbound dependencies:** JDK HTTP client; Jackson JSON serialisation.
**Outbound dependencies:** io.eventbob.core (handler integration contract, handler loader contract, routing envelope,
handling failure type).

### Layer: Built-in Handlers

**Description:** Infrastructure-owned capabilities that ship with the library.

**Components:**

- HealthcheckHandler: implements the handler integration contract under the "healthcheck" capability; returns health
  status; a built-in capability that EventBobBundle hands to the capabilities JAR loader, which returns it with the JAR
  capabilities, intercepted like them; registered unconditionally, so a JAR or remote capability named "healthcheck" is
  a duplicate.

**Inbound dependencies:** none beyond core contracts.
**Outbound dependencies:** io.eventbob.core (handler integration contract, routing envelope).

---

## 4. Use Cases

```mermaid
graph LR
    AssembleMicrolith["Assemble Microlith"]
    ProcessInboundHTTP["Process Inbound HTTP Event"]
    ForwardToRemote["Forward Event to Remote Capability"]
    ShutdownLibrary["Shut Down Library"]
    AssembleMicrolith --> ProcessInboundHTTP
    ProcessInboundHTTP --> ForwardToRemote
    ShutdownLibrary
```

### Use Case: Assemble Microlith

**Description:** A microlith application starts; `EventBobBundle.run(Configuration, Environment)` loads all handler
sources and registers a ready EventBob router with Jersey.

**Scenarios:**

- Scenario: capabilities JARs only → application constructs EventBobBundle with a non-empty `handlerJarPaths` list;
  EventBobBundle invokes `HandlerLoader.jarLoader`, receives a capability map, registers all entries.
- Scenario: remote capabilities only → application constructs EventBobBundle with a non-empty `remoteCapabilities` list;
  EventBobBundle creates RemoteHandlerLoader, receives an adapter map, registers all entries; a repeated remote
  capability name makes RemoteHandlerLoader throw `IllegalStateException`.
- Alternate: both sources → EventBobBundle merges both maps in the JAR → remote registration order and throws
  `IllegalStateException` on a remote capability name already registered, including `healthcheck`, which the JAR map
  holds; a name repeated within one source, including a JAR capability named `healthcheck`, is already rejected by its
  loader.
- Alternate: aspects configuration → application constructs EventBobBundle with an aspects location; `eventBob(...)`
  reads the file once, before the capabilities JAR loader is created, and hands it to the loader, which returns each
  capability, the healthcheck included, with the interceptors its name selects; a remote capability is not
  intercepted; editing the file takes effect at the next start only.
- Alternate: no aspects configuration → the location is null or blank, or the two-argument constructor is used; the
  loader receives an aspects configuration without aspects; no capability is intercepted.
- Alternate: aspects configuration unreadable or malformed → `eventBob(...)` throws `IllegalStateException` with
  `Cannot read aspects configuration: <path>` or `Malformed aspects configuration: <path>: <reason>`, before any loader
  exists; Dropwizard exits before the server starts.
- Alternate: invalid aspect → core rejects the aspects with `Invalid capability-name pattern in aspect <n>:
  <pattern>` or `Aspect <n> lists interceptor name twice: <name>`, thrown as `IllegalArgumentException`; Dropwizard exits
  before the server starts.
- Alternate: unknown interceptor name → the capabilities JAR loader aborts with `Aspect <n> lists unknown interceptor
  name: <name>`; EventBobBundle closes it and rethrows it unwrapped; Dropwizard exits before the server starts.
- Alternate: no capability supplied → the JARs contribute no capability and no remote capability is supplied;
  `eventBob(...)` throws `IllegalStateException` after loading the JARs and closes the loader; Dropwizard exits before
  the server starts.
- Alternate: loading fails → the capabilities JAR loader aborts; EventBobBundle closes it and rethrows; Dropwizard exits
  before the server starts.

### Use Case: Process Inbound HTTP Event

**Description:** An HTTP client sends a POST to `/events` with a request body that must include a non-blank `"source"`
field; EventResource routes it through the router and returns the response.

**Scenarios:**

- Scenario: handler found → wire-format body received as EventDto; converted to a domain Event; `EventBob.processEvent`
  returns a `CompletableFuture`; Jersey suspends; handler completes; result converted back to EventDto; HTTP 200
  response sent. For example, `{"source":"client","target":"echo","payload":"hello world"}` is routed to the echo
  capability.
- Alternate: handler not found → router applies the error callback and returns an error event; error wrapped in
  EventDto; HTTP 200 with error payload returned to caller.

### Use Case: Forward Event to Remote Capability

**Description:** The router delivers an event to a capability backed by HttpEventHandlerAdapter, which transparently
delegates to a remote microlith.

**Scenarios:**

- Scenario: remote available → domain event converted to EventDto; HTTP POST sent to
  `remoteEndpoint.resolve("/events")`; 2xx response body parsed as EventDto; domain event returned to router.
- Alternate: remote HTTP error → 4xx or 5xx status received; `EventHandlingException` raised; router applies the error
  callback.
- Alternate: network failure → `IOException` wrapped in `EventHandlingException`; interrupt flag restored on
  `InterruptedException`.

### Use Case: Shut Down Library

**Description:** Dropwizard stops its managed objects after in-flight requests finish within the shutdown grace period;
the `Managed` instance registered by `EventBobBundle.run` closes the router, then the capabilities JAR loader.

**Scenarios:**

- Scenario: clean shutdown → `Managed.stop()` calls `eb.close()`, which awaits in-flight handler executions within the
  shutdown grace period; it then closes the capabilities JAR loader in `finally`, releasing the class loaders.

---

## 5. AI Invariants: structure, boundaries, dependency direction

- Dependency direction: this module depends on io.eventbob.core; io.eventbob.core must never depend on this module.
- No framework leakage: framework types, serialisation annotations, and HTTP client types must never cross into
  io.eventbob.core. All translation occurs in EventDto and the adapters within this module.
- Thin adapters: EventResource and HttpEventHandlerAdapter perform protocol translation only. Business logic belongs in
  the core or in capabilities JARs.
- Library contract: this module ships no entry point and no hard-coded handler configuration. All handler sources are
  provided by the importing application via EventBobBundle's constructor arguments.
- Wire transfer object boundary discipline: EventDto is the anti-corruption layer for the HTTP wire format. It must not
  be used as a domain object or passed through to core routing logic.
- Location transparency preserved: RemoteHandlerLoader registers HttpEventHandlerAdapter instances under capability
  names indistinguishable from local handler registrations. The core router must not and cannot observe the difference.
- Duplicate capability detection: RemoteHandlerLoader must reject a capability name repeated within its remote
  capability declarations; EventBobBundle must reject a capability name repeated across both handler sources or equal
  to the built-in healthcheck's before building the router.
- JARs are loaded only by core: EventBobBundle obtains the loader from `HandlerLoader.jarLoader`, hands it the built-in
  healthcheck, and creates no class loader of its own.
- Interception belongs to core: this module only reads the aspects configuration, once at startup, from a file outside
  every JAR, and hands it to core; it selects, wraps and registers no interceptor.
- Shutdown ordering: `Managed.stop()` closes the router before the capabilities JAR loader, even when closing the router
  fails.
