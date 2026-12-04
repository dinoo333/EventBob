# io.eventbob.example.microlith.dw.echo Architecture

## 1. High Level Architectural Purpose

This module is the outermost application layer: a concrete, deployable microlith. It composes the io.eventbob.dropwizard
library with two capabilities JARs (echo and lower) and one remote capability delegation (upper), producing a single
runnable process. Its sole architectural role is configuration and wiring — it contains no domain logic and no
infrastructure code of its own.

---

## 2. Architectural Borders

```mermaid
graph TD
    subgraph dwecho["io.eventbob.example.microlith.dw.echo"]
        ConfigureHandlers["Configure Handler Sources"]
        HostEcho["Host Echo Capability"]
        HostLower["Host Lower Capability"]
        DelegateUpper["Delegate Upper Capability"]
    end

    dwecho -->|imports| Dropwizard["io.eventbob.dropwizard"]
    Dropwizard -->|depends on| Core["io.eventbob.core"]
    dwecho -.->|loads at runtime| EchoJar["Echo Capabilities JAR\n(/capabilities/echo.jar)"]
    dwecho -.->|loads at runtime| LowerJar["Lower Capabilities JAR\n(/capabilities/lower.jar)"]
    dwecho -->|HTTP| UpperMicrolith["Upper Microlith\n(port 8082)"]
    HTTPClient["HTTP Client"] -->|POST /events :8180| dwecho
```

### Border: Microlith Application

The module owns the boundary where abstract library configuration becomes concrete deployment decisions: which
capabilities are served locally, which are delegated remotely, and on which port the service listens.

**Interactors:**

- Interactor: Configure Handler Sources
    - Summary: Declares all handler sources as constructor arguments so EventBobBundle can assemble the router instance.
    - Flow: EchoApplication's `initialize(Bootstrap<Configuration>)` registers an EventBobBundle constructed with
      `handlerJarPaths` `/capabilities/echo.jar` and `/capabilities/lower.jar`, and `remoteCapabilities` mapping "upper"
      to `http://localhost:8082`; Dropwizard's run phase invokes `EventBobBundle.run(configuration, environment)`, which
      loads the capabilities JARs, creates an HTTP adapter for the remote capability, builds the router, and registers
      EventResource with Jersey; the embedded server starts on the configured port.

- Interactor: Host Echo Capability
    - Summary: Supplies the location of the echo capabilities JAR so EventBobBundle loads and registers its capability.
    - Flow: EventBobBundle loads `/capabilities/echo.jar` in its own class loader; the echo capability is created and
      registered under the "echo" name; its classes are never on this module's classpath.

- Interactor: Host Lower Capability
    - Summary: Supplies the location of the lower capabilities JAR so EventBobBundle loads and registers its capability.
    - Flow: identical pattern to Host Echo Capability, with `/capabilities/lower.jar` registered under the "lower" name.

- Interactor: Delegate Upper Capability
    - Summary: Declares "upper" as a remote capability pointing to the upper microlith so the router forwards "upper"
      events via HTTP.
    - Flow: EchoApplication's EventBobBundle constructor receives a `remoteCapabilities` list containing a
      RemoteCapability mapping "upper" to `http://localhost:8082`; EventBobBundle's RemoteHandlerLoader creates an
      HttpEventHandlerAdapter for this entry; the adapter is registered under "upper"; inbound events targeting "upper"
      are forwarded via HTTP to the upper microlith's `/events` endpoint.

---

## 3. Layers

```mermaid
graph TD
    AppConfig["Application Configuration"]
    DropwizardLib["io.eventbob.dropwizard"]
    Core["io.eventbob.core"]
    CapabilitiesJars["Capabilities JARs\n(echo, lower)"]
    AppConfig -->|constructs| DropwizardLib
    DropwizardLib -->|depends on| Core
    CapabilitiesJars -->|integrates against| Core
    AppConfig -.->|supplies locations of| CapabilitiesJars
```

### Layer: Application Configuration

**Description:** The single entry point of the process. Declares all handler sources as constructor arguments; delegates
all wiring to the library.

**Components:**

- EchoApplication: an `Application<Configuration>` subclass; constructs EventBobBundle with the echo and lower
  capabilities JAR locations and the upper remote capability declaration; registers the bundle in
  `initialize(Bootstrap<Configuration>)`; its `run(Configuration, Environment)` override is empty, since EventBobBundle
  performs all wiring.

**Inbound dependencies:** Dropwizard application runtime (startup).
**Outbound dependencies:** io.eventbob.dropwizard (EventBobBundle, RemoteCapability). No compile dependency on
io.eventbob.example.echo or io.eventbob.example.lower.

---

## 4. Use Cases

```mermaid
graph LR
    Start["Start Echo Microlith"]
    ProcessLocal["Process Local Capability Event"]
    ForwardRemote["Forward Upper Capability Event"]
    Shutdown["Shut Down Echo Microlith"]
    Start --> ProcessLocal
    Start --> ForwardRemote
    Shutdown
```

### Use Case: Start Echo Microlith

**Description:** The process boots, wires all capabilities, and begins accepting HTTP events.

**Scenarios:**

- Scenario: successful startup → the Dropwizard runtime initialises; EventBobBundle loads the echo and lower
  capabilities JARs, each in its own class loader, and registers "echo" and "lower" locally; the remote capability
  declaration for "upper" is registered as an HttpEventHandlerAdapter; the healthcheck is registered; the router is
  built; EventResource is registered with Jersey; the embedded server starts on app port 8180 (admin port 8181).
- Alternate: loading failure → a capabilities JAR is missing or cannot be loaded, or a capability cannot be created;
  EventBobBundle propagates the failure; Dropwizard startup fails; the process exits.

### Use Case: Process Local Capability Event

**Description:** An inbound HTTP event targets either "echo" or "lower"; the event is handled in-process by the wired
handler.

**Scenarios:**

- Scenario: echo event → `POST http://localhost:8180/events` with
  `{"source": "client", "target": "echo", "payload": "hello world"}`; EventResource routes to the router; router
  dispatches to the echo handler; response returned as
  `{"source": "echo", "target": "client", "parameters": {}, "metadata": {}, "payload": "hello world HELLO WORLD"}` (
  verified).
- Scenario: lower event → POST to the events endpoint with target "lower"; EventResource routes to router; router
  dispatches to lower handler; handler transforms the payload to lowercase; response returned.
- Scenario: healthcheck event → POST to the events endpoint with target "healthcheck"; built-in HealthcheckHandler (from
  the library) responds with health status.

### Use Case: Forward Upper Capability Event

**Description:** An inbound HTTP event targets "upper"; the router delegates it to the upper microlith via
HttpEventHandlerAdapter.

**Scenarios:**

- Scenario: remote available → `POST http://localhost:8180/events` with
  `{"source": "client", "target": "upper", "payload": "hello"}`; router delivers to HttpEventHandlerAdapter; adapter
  posts to `http://localhost:8082/events`; upper microlith processes and responds; adapter translates response to a
  domain event; response returned to the original caller as
  `{"source": "upper", "target": "client", "parameters": {}, "metadata": {}, "payload": "HELLO"}` (verified).
- Alternate: remote unavailable → transport exception raised; wrapped as `EventHandlingException`; router applies error
  callback; error event returned to caller.

### Use Case: Shut Down Echo Microlith

**Description:** Dropwizard stops its managed objects; the router is closed, then the capabilities JARs' class loaders.

**Scenarios:**

- Scenario: clean shutdown → in-flight requests finish within the shutdown grace period; `Managed.stop()` closes the
  router, then the capabilities JAR loader.

---

## 5. AI Invariants: structure, boundaries, dependency direction

- Configuration only: this module must contain no domain logic and no infrastructure code. Only Application/Bootstrap
  wiring and handler source declarations belong here.
- No direct core dependency for routing: this module does not interact with the router directly; all routing is managed
  by the imported io.eventbob.dropwizard library.
- Capabilities by location only: the echo and lower capabilities reach this process only as capabilities JARs at
  `/capabilities/`. This module never compiles against io.eventbob.example.echo or io.eventbob.example.lower.
- Remote delegation is configuration, not code: the "upper" delegation is expressed as a RemoteCapability list element
  passed to EventBobBundle's constructor. No custom adapter code lives in this module.
- Dependency direction: this module depends on io.eventbob.dropwizard; io.eventbob.dropwizard must not depend on this
  module.
