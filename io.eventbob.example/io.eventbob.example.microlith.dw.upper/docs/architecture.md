# io.eventbob.example.microlith.dw.upper Architecture

## 1. High Level Architectural Purpose

This module is the outermost application layer: a concrete, deployable microlith. It composes the io.eventbob.dropwizard
library with a single capabilities JAR (upper), producing a single runnable process. Its sole architectural role
is configuration and wiring — it contains no domain logic and no infrastructure code of its own.

---

## 2. Architectural Borders

```mermaid
graph TD
    subgraph dwupper["io.eventbob.example.microlith.dw.upper"]
        ConfigureHandlers["Configure Handler Sources"]
        HostUpper["Host Upper Capability"]
    end

    dwupper -->|imports| Dropwizard["io.eventbob.dropwizard"]
    Dropwizard -->|depends on| Core["io.eventbob.core"]
    dwupper -.->|loads at runtime| UpperJar["Upper Capabilities JAR\n(/capabilities/upper.jar)"]
    HTTPClient["HTTP Client"] -->|POST /events :8082| dwupper
```

### Border: Microlith Application

The module owns the boundary where abstract library configuration becomes concrete deployment decisions: which
capability is served locally, and on which port the service listens. Unlike the echo microlith, this module declares no
remote capability — `remoteCapabilities` is passed as `null` to EventBobBundle.

**Interactors:**

- Interactor: Configure Handler Sources
    - Summary: Declares the upper handler source as a constructor argument so EventBobBundle can assemble the router
      instance.
    - Flow: UpperApplication's `initialize(Bootstrap<Configuration>)` registers an EventBobBundle constructed with
      `handlerJarPaths` `/capabilities/upper.jar` and `remoteCapabilities=null`; Dropwizard's run phase invokes
      `EventBobBundle.run(configuration, environment)`, which loads the capabilities JAR, builds the router, and
      registers EventResource with Jersey; the embedded server starts on the configured port.

- Interactor: Host Upper Capability
    - Summary: Supplies the location of the upper capabilities JAR so EventBobBundle loads and registers its capability.
    - Flow: EventBobBundle loads `/capabilities/upper.jar` in its own class loader; the upper capability is created and
      registered under the "upper" name; its classes are never on this module's classpath.

---

## 3. Layers

```mermaid
graph TD
    AppConfig["Application Configuration"]
    DropwizardLib["io.eventbob.dropwizard"]
    Core["io.eventbob.core"]
    CapabilitiesJar["Capabilities JAR\n(upper)"]
    AppConfig -->|constructs| DropwizardLib
    DropwizardLib -->|depends on| Core
    CapabilitiesJar -->|integrates against| Core
    AppConfig -.->|supplies location of| CapabilitiesJar
```

### Layer: Application Configuration

**Description:** The single entry point of the process. Declares the upper handler source as a constructor argument;
delegates all wiring to the library.

**Components:**

- UpperApplication: an `Application<Configuration>` subclass; constructs EventBobBundle with the upper capabilities JAR
  location and no remote capabilities; registers the bundle in `initialize(Bootstrap<Configuration>)`; its
  `run(Configuration, Environment)` override is empty, since EventBobBundle performs all wiring.

**Inbound dependencies:** Dropwizard application runtime (startup).
**Outbound dependencies:** io.eventbob.dropwizard (EventBobBundle). No compile dependency on io.eventbob.example.upper.

---

## 4. Use Cases

```mermaid
graph LR
    Start["Start Upper Microlith"]
    ProcessLocal["Process Local Capability Event"]
    Shutdown["Shut Down Upper Microlith"]
    Start --> ProcessLocal
    Shutdown
```

### Use Case: Start Upper Microlith

**Description:** The process boots, wires the upper capability, and begins accepting HTTP events.

**Scenarios:**

- Scenario: successful startup → the Dropwizard runtime initialises; EventBobBundle loads the upper capabilities JAR in
  its own class loader and registers "upper" locally; the healthcheck is registered; the router is built; EventResource
  is registered with Jersey; the embedded server starts on app port 8082 (admin port 8083).
- Alternate: loading failure → the capabilities JAR is missing or cannot be loaded, or the capability cannot be created;
  EventBobBundle propagates the failure; Dropwizard startup fails; the process exits.

### Use Case: Process Local Capability Event

**Description:** An inbound HTTP event targets "upper"; the event is handled in-process by the wired handler.

**Scenarios:**

- Scenario: upper event → `POST http://localhost:8082/events` with
  `{"source": "client", "target": "upper", "payload": "hello"}`; EventResource routes to the router; router dispatches
  to the upper handler; response returned as
  `{"source": "upper", "target": "client", "parameters": {}, "metadata": {}, "payload": "HELLO"}` (verified directly
  against this port).
- Scenario: healthcheck event → POST to the events endpoint with target "healthcheck"; built-in HealthcheckHandler (from
  the library) responds with health status.

### Use Case: Shut Down Upper Microlith

**Description:** Dropwizard stops its managed objects; the router is closed, then the capabilities JAR's class loader.

**Scenarios:**

- Scenario: clean shutdown → in-flight requests finish within the shutdown grace period; `Managed.stop()` closes the
  router, then the capabilities JAR loader.

---

## 5. AI Invariants: structure, boundaries, dependency direction

- Configuration only: this module must contain no domain logic and no infrastructure code. Only Application/Bootstrap
  wiring and handler source declarations belong here.
- No direct core dependency for routing: this module does not interact with the router directly; all routing is managed
  by the imported io.eventbob.dropwizard library.
- Capability by location only: the upper capability reaches this process only as a capabilities JAR at
  `/capabilities/upper.jar`. This module never compiles against io.eventbob.example.upper.
- No remote delegation: this module hosts a single local capability; `remoteCapabilities` is passed as `null` to
  EventBobBundle.
- Dependency direction: this module depends on io.eventbob.dropwizard; io.eventbob.dropwizard must not depend on this
  module.
