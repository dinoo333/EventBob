# io.eventbob.spring Architecture

## 1. High Level Architectural Purpose

This module is the infrastructure library layer of EventBob. It bridges the framework-agnostic core domain to the Spring
Boot runtime by providing an HTTP server adapter for inbound event processing, an HTTP client adapter for outbound
remote-capability delegation, a Spring-aware wiring configuration that aggregates multiple handler sources, and a
built-in healthcheck capability. It is a reusable library — it ships no entry point and hard-codes no configuration.
Concrete microlith applications import it and supply two handler sources as injectable beans: JAR paths and
remote capability declarations. Each may be absent or empty, but the JARs must contribute a capability or a remote
capability must be supplied, or startup aborts. They may also supply the location of an aspects configuration, as a
property; this module reads it once at startup and hands it to core, which applies the interceptors.

---

## 2. Architectural Borders

```mermaid
graph TD
    subgraph spring["io.eventbob.spring"]
        WireHandlers["Wire Handlers into Router"]
        AcceptInboundEvent["Accept Inbound HTTP Event"]
        DelegateToRemote["Delegate to Remote Capability"]
        ProvideHealthcheck["Provide Healthcheck"]
    end

    App["Microlith Application\n(io.eventbob.example.microlith.*)"] -->|imports| spring
    spring -->|depends on| Core["io.eventbob.core"]
    spring -->|HTTP| RemoteMicrolith["Remote Microlith"]
    HTTPClient["HTTP Client"] -->|POST /events| spring
```

### Border: Spring Infrastructure Library

The module sits between microlith applications — which configure it — and the core domain — which it adapts. It never
lets framework types, serialisation annotations, or HTTP client primitives cross into the core. Translation always
occurs at this layer's boundary via a dedicated transfer object.

**Interactors:**

- Interactor: Wire Handlers into Router
    - Summary: Collects the JARs and remote capability declarations, detects duplicates, and produces a
      fully configured router instance.
    - Flow: the wiring configuration receives JAR paths and remote capability declarations via constructor
      injection, and the aspects configuration location as the property `eventbob.aspects.location`; the capabilities
      JAR loader is its own bean, obtained from the core loader factory with the aspects configuration read from that
      location (empty when the property is absent or blank) and the built-in healthcheck; the router bean depends on
      it; building the router loads the
      capabilities from the JARs, the healthcheck among them, and aborts startup if they hold no capability other than
      the healthcheck and no remote capability is supplied; then the capabilities from the JARs are merged, then one
      HTTP adapter per remote capability declaration, and the remote loader causes a hard failure on a name repeated
      within the declarations; a name already registered, including the healthcheck, causes a hard failure before the
      router is built; the router is built and exposed; on a failed startup the framework closes the loader bean.

- Interactor: Accept Inbound HTTP Event
    - Summary: Translates an HTTP POST carrying a wire-format event into a domain event, routes it through the router,
      and maps the response back to wire format for the HTTP reply.
    - Flow: an HTTP POST arrives at the events endpoint; the wire-format body is deserialised; the wire representation
      is converted to a domain event; the router processes the event asynchronously; the framework suspends the
      response; when the future completes the domain event is converted back to wire format; the wire-format body is
      sent to the caller; the endpoint consumes and produces JSON only, so a request or an `Accept` header of another
      media type is rejected.

- Interactor: Delegate to Remote Capability
    - Summary: Wraps a remote microlith's events endpoint as a handler so the router treats it identically to a local
      handler.
    - Flow: the remote loader creates one HTTP adapter per remote capability declaration and causes a hard failure on a
      repeated capability name; each adapter is registered under the declared capability name; when the router delivers an event to that capability the adapter converts the
      domain event to wire format, posts it to the remote endpoint, deserialises the response from wire format back to a
      domain event, and returns the result; HTTP error status codes and network failures are surfaced as handling
      failures.

- Interactor: Provide Healthcheck
    - Summary: Built-in handler registered under the "healthcheck" capability, returning system health status.
    - Flow: an event targeting the healthcheck capability arrives; the built-in handler builds a reply event via
      EventBuilder, with source set to the handler's own capability ("healthcheck") and target set to the original
      caller (the inbound event's source), and payload set to `true`; the result is returned to the caller; core wraps
      the handler with the interceptors an aspect selects for "healthcheck", as for any hosted capability.

---

## 3. Layers

```mermaid
graph TD
    Config["Configuration"]
    ServerAdapter["Server Adapter"]
    ClientAdapter["Client Adapter"]
    Handlers["Built-in Handlers"]
    Core["io.eventbob.core"]

    Config -->|uses| ClientAdapter
    Config -->|uses| Handlers
    Config -->|depends on| Core
    ServerAdapter -->|depends on| Config
    ServerAdapter -->|depends on| Core
    ClientAdapter -->|depends on| Core
    Handlers -->|depends on| Core
```

### Layer: Configuration

**Description:** Aggregates all handler sources and produces the router bean. The single integration point that
microlith applications interact with through the framework's dependency injection mechanism.

**Components:**

- Wiring configuration: accepts the two handler sources via constructor injection and the aspects configuration
  location as the property `eventbob.aspects.location` (also settable as the environment variable
  `EVENTBOB_ASPECTS_LOCATION`), loads them, requires a capability from the JARs or a remote capability, rejects a
  capability name repeated across them or equal to the healthcheck's, wires the router, and declares the router and the
  capabilities JAR loader as beans closed on context close, the router first. The location is never a `Path` bean,
  which would be collected as a JAR path.
- Aspects configuration reader: reads the file at the location once, before the capabilities JAR loader is created,
  and builds core's aspects configuration from it. The file is one YAML document with the single key `aspects`: a
  list, possibly empty, of entries in declared order, each with exactly the keys `capabilityNamePattern` (a string,
  matched against the whole capability name) and `interceptorNames` (a list of strings, possibly empty). A file that
  cannot be read fails with `Cannot read aspects configuration: <path>`; a document of any other shape (empty, a key
  missing, unknown or duplicated, a null value or list element, a non-string scalar, a second document) fails with
  `Malformed aspects configuration: <path>: <reason>`. Core's checks of the aspects pass through unchanged.

**Inbound dependencies:** Spring Boot dependency injection; beans from the importing microlith application.
**Outbound dependencies:** io.eventbob.core (router, handler loader contract), Client Adapter layer, Built-in Handlers
layer.

### Layer: Server Adapter

**Description:** Accepts inbound HTTP events and translates between the HTTP wire representation and the domain model.

**Components:**

- Inbound endpoint: exposes the HTTP events endpoint, which consumes and produces JSON only; delegates to the router
  and returns the result asynchronously; contains no business logic.
- Wire transfer object: the anti-corruption DTO for the HTTP boundary; carries serialisation metadata; translates to and
  from the domain routing envelope; never crosses into the core.

**Inbound dependencies:** Spring Web (HTTP request handling); JSON deserialisation.
**Outbound dependencies:** io.eventbob.core (routing envelope, router).

### Layer: Client Adapter

**Description:** Enables outbound inter-microlith communication by representing remote capabilities as local handler
instances.

**Components:**

- Remote handler adapter: extends core's synchronous forwarding template (`SyncForwardingEventHandler`) to implement the
  handler integration contract; converts the domain routing envelope to wire format, posts to the remote endpoint,
  converts the wire-format response back to a domain routing envelope; surfaces all transport and protocol failures as
  handling failures.
- Remote loader: implements the handler loader contract; creates one remote handler adapter per remote capability
  declaration, causes a hard failure on a repeated capability name, and returns the capability-to-adapter map.
- Remote capability declaration: a configuration value object mapping a capability name to a remote endpoint URI.
- Wire transfer object: shared with the Server Adapter layer for JSON translation; the same DTO is used for both inbound
  and outbound wire format.

**Inbound dependencies:** JDK HTTP client; JSON serialisation.
**Outbound dependencies:** io.eventbob.core (handler integration contract, handler loader contract, routing envelope,
handling failure type).

### Layer: Built-in Handlers

**Description:** Infrastructure-owned capabilities that ship with the library.

**Components:**

- Healthcheck handler: implements the handler integration contract under the "healthcheck" capability; returns health
  status; a built-in capability that the wiring configuration hands to the capabilities JAR loader, which returns it
  with the JAR capabilities, intercepted like them; registered unconditionally, so a JAR or remote capability named
  "healthcheck" is a duplicate.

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

**Description:** A microlith application starts; the wiring configuration loads all handler sources and produces a ready
router instance.

**Scenarios:**

- Scenario: capabilities JARs only → application declares a JAR path list bean; wiring configuration invokes the
  capabilities JAR loader, receives a capability map, registers all entries.
- Scenario: remote capabilities only → application declares a remote capability declaration list bean; wiring
  configuration creates the remote loader, receives an adapter map, registers all entries; a repeated remote
  capability name makes the remote loader cause a hard failure.
- Alternate: both sources → wiring configuration merges both maps in the JAR → remote registration order and causes a
  hard failure on a remote capability name already registered, including the healthcheck, which the JAR map holds; a
  name repeated within one source, including a JAR capability named healthcheck, is already rejected by its loader.
- Alternate: aspects configuration → the property names a file; the wiring configuration reads it once, before the
  capabilities JAR loader is created, and hands it to the loader, which returns each capability, the healthcheck
  included, with the interceptors its name selects; a remote capability is not intercepted; editing the file takes
  effect at the next start only.
- Alternate: no aspects configuration → the property is absent or blank; the loader receives an aspects configuration
  without aspects; no capability is intercepted.
- Alternate: aspects configuration unreadable or malformed → the loader bean fails with `Cannot read aspects
  configuration: <path>` (including a location that is not a valid path) or `Malformed aspects configuration: <path>:
  <reason>`, outside the `Handler loading failed:` prefix; the context refresh fails; the process exits.
- Alternate: invalid aspect → core rejects the aspects with `Invalid capability-name pattern in aspect <n>:
  <pattern>` or `Aspect <n> lists interceptor name twice: <name>`; the loader bean fails with that message unwrapped;
  the process exits.
- Alternate: unknown interceptor name → the loader aborts with `Aspect <n> lists unknown interceptor name: <name>`,
  prefixed by `Handler loading failed:`; the framework closes the loader bean; the process exits.
- Alternate: no capability supplied → the JARs contribute no capability and no remote capability is supplied; building
  the router fails after loading the JARs; the context refresh fails; the framework closes the loader bean; the process
  exits.
- Alternate: loading fails → the capabilities JAR loader aborts; the context refresh fails; the framework closes the
  loader bean; the process exits.

### Use Case: Process Inbound HTTP Event

**Description:** An HTTP client sends a POST to the events endpoint; the inbound endpoint routes it through the router
and returns the response.

**Scenarios:**

- Scenario: handler found → wire-format body received; converted to domain event; router processes event and returns a
  future; framework suspends; handler completes; result converted to wire format; HTTP 200 response sent.
- Alternate: handler not found → router returns an error event; error wrapped in wire format; HTTP 200 with error
  payload returned to caller.
- Alternate: request or `Accept` of another media type, such as YAML → rejected before the router (HTTP 415 or 406).

### Use Case: Forward Event to Remote Capability

**Description:** The router delivers an event to a capability backed by the remote handler adapter, which transparently
delegates to a remote microlith.

**Scenarios:**

- Scenario: remote available → domain event converted to wire format; HTTP POST sent to remote endpoint; 2xx response
  body parsed as wire format; domain event returned to router.
- Alternate: remote HTTP error → 4xx or 5xx status received; handling failure raised; router applies the error callback.
- Alternate: network failure → transport exception raised; wrapped in a handling failure; interrupt flag restored on
  interruption.

### Use Case: Shut Down Library

**Description:** The framework context closes after in-flight requests finish within the shutdown grace period; the
router is closed, then the capabilities JAR loader.

**Scenarios:**

- Scenario: clean shutdown → the framework destroys the router bean first, because it depends on the loader bean; router
  close awaits in-flight handler executions within the shutdown grace period; the loader bean is then closed, releasing
  the class loaders.

---

## 5. AI Invariants: structure, boundaries, dependency direction

- Dependency direction: this module depends on io.eventbob.core; io.eventbob.core must never depend on this module.
- No framework leakage: framework types, serialisation annotations, and HTTP client types must never cross into
  io.eventbob.core. All translation occurs in the wire transfer object and adapters within this module.
- Thin adapters: the inbound endpoint and remote handler adapter perform protocol translation only. Business logic
  belongs in the core or in capabilities JARs.
- Library contract: this module ships no entry point and no hard-coded handler configuration. All handler sources are
  provided by the importing application via constructor injection.
- Wire transfer object boundary discipline: the wire transfer object is the anti-corruption layer for the HTTP wire
  format. It must not be used as a domain object or passed through to core routing logic.
- Location transparency preserved: the remote loader registers remote handler adapters under capability names
  indistinguishable from local handler registrations. The core router must not and cannot observe the difference.
- Duplicate capability detection: the remote loader must reject a capability name repeated within its remote capability
  declarations; the wiring configuration must reject a capability name repeated across both handler sources or equal to
  the built-in healthcheck's before building the router.
- JARs are loaded only by core: the loader bean comes from the core loader factory, which receives the built-in
  healthcheck; this module creates no class loader of its own.
- Interception belongs to core: this module only reads the aspects configuration, once at startup, from a file outside
  every JAR, and hands it to core; it selects, wraps and registers no interceptor.
- The aspects location is a property, never a `Path` bean, so it is never taken for a JAR path.
- The inbound endpoint consumes and produces JSON only, whatever other message converters are registered.
- Shutdown ordering: the router bean depends on the capabilities JAR loader bean, so the framework closes the router
  first.
