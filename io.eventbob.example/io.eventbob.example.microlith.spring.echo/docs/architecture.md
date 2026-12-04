# io.eventbob.example.microlith.spring.echo Architecture

## 1. High Level Architectural Purpose

This module is the outermost application layer: a concrete, deployable microlith. It composes the io.eventbob.spring
library with two capabilities JARs (echo and lower) and one remote capability delegation (upper), producing a single
runnable process. Its sole architectural role is configuration and wiring — it contains no domain logic and no
infrastructure code of its own.

---

## 2. Architectural Borders

```mermaid
graph TD
    subgraph echo["io.eventbob.example.microlith.spring.echo"]
        ConfigureHandlers["Configure Handler Sources"]
        HostEcho["Host Echo Capability"]
        HostLower["Host Lower Capability"]
        DelegateUpper["Delegate Upper Capability"]
    end

    echo -->|imports| Spring["io.eventbob.spring"]
    Spring -->|depends on| Core["io.eventbob.core"]
    echo -.->|loads at runtime| EchoJar["Echo Capabilities JAR\n(/capabilities/echo.jar)"]
    echo -.->|loads at runtime| LowerJar["Lower Capabilities JAR\n(/capabilities/lower.jar)"]
    echo -->|HTTP| UpperMicrolith["Upper Microlith\n(port 8081)"]
    HTTPClient["HTTP Client"] -->|POST /events :8080| echo
```

### Border: Microlith Application

The module owns the boundary where abstract library configuration becomes concrete deployment decisions: which
capabilities are served locally, which are delegated remotely, and on which port the service listens.

**Interactors:**

- Interactor: Configure Handler Sources
    - Summary: Declares all handler source beans so the library's wiring configuration can assemble the router instance.
    - Flow: the framework runtime starts; the application entry point's bean declarations produce the capabilities JAR
      path list (`/capabilities/echo.jar`, `/capabilities/lower.jar`) and the remote capability declaration list; the
      library's wiring configuration collects them via injection; it loads the capabilities JARs, creates HTTP adapters
      for remote capabilities, and builds the router; the embedded server starts on the configured port.

- Interactor: Host Echo Capability
    - Summary: Supplies the location of the echo capabilities JAR so the wiring configuration loads and registers its
      capability.
    - Flow: the wiring configuration loads `/capabilities/echo.jar` in its own class loader; the echo capability is
      created and registered under the "echo" name; its classes are never on this module's classpath.

- Interactor: Host Lower Capability
    - Summary: Supplies the location of the lower capabilities JAR so the wiring configuration loads and registers its
      capability.
    - Flow: identical pattern to Host Echo Capability, with `/capabilities/lower.jar` registered under the "lower" name.

- Interactor: Delegate Upper Capability
    - Summary: Declares "upper" as a remote capability pointing to the upper microlith so the router forwards "upper"
      events via HTTP.
    - Flow: the remote capability declaration list bean contains a declaration mapping "upper" to the upper microlith's
      endpoint; the wiring configuration's remote loader creates an HTTP adapter for this entry; the adapter is
      registered under "upper"; inbound events targeting "upper" are forwarded via HTTP to the upper microlith's events
      endpoint.

---

## 3. Layers

```mermaid
graph TD
    AppConfig["Application Configuration"]
    SpringLib["io.eventbob.spring"]
    Core["io.eventbob.core"]
    CapabilitiesJars["Capabilities JARs\n(echo, lower)"]
    AppConfig -->|declares beans for| SpringLib
    SpringLib -->|depends on| Core
    CapabilitiesJars -->|integrates against| Core
    AppConfig -.->|supplies locations of| CapabilitiesJars
```

### Layer: Application Configuration

**Description:** The single entry point of the process. Declares all handler source beans; delegates all wiring to the
library.

**Components:**

- Application entry point: declares the capabilities JAR path list bean and the remote capability declaration list
  bean; imports the library wiring configuration; provides the component scan scope that picks up the inbound endpoint.

**Inbound dependencies:** Spring Boot runtime (application startup).
**Outbound dependencies:** io.eventbob.spring (wiring configuration, remote capability declaration). No compile
dependency on io.eventbob.example.echo or io.eventbob.example.lower.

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

- Scenario: successful startup → the framework initialises; the wiring configuration loads the echo and lower
  capabilities JARs, each in its own class loader, and registers "echo" and "lower" locally; the remote capability
  declaration for "upper" is registered as an HTTP adapter; the healthcheck is registered; the router is built; the
  inbound endpoint is bound to the events path; the embedded server starts on port 8080.
- Alternate: loading failure → a capabilities JAR is missing or cannot be loaded, or a capability cannot be created; the
  wiring configuration propagates the failure; the framework startup fails; the process exits.

### Use Case: Process Local Capability Event

**Description:** An inbound HTTP event targets either "echo" or "lower"; the event is handled in-process by the wired
handler.

**Scenarios:**

- Scenario: echo event → POST to the events endpoint with target "echo"; inbound endpoint routes to router; router
  dispatches to echo handler; handler returns the event unchanged; wire-format response sent to caller.
- Scenario: lower event → POST to the events endpoint with target "lower"; inbound endpoint routes to router; router
  dispatches to lower handler; handler transforms the payload to lowercase; response returned.
- Scenario: healthcheck event → POST to the events endpoint with target "healthcheck"; built-in healthcheck handler (
  from library) responds with health status.

### Use Case: Forward Upper Capability Event

**Description:** An inbound HTTP event targets "upper"; the router delegates it to the upper microlith via the remote
handler adapter.

**Scenarios:**

- Scenario: remote available → POST to the events endpoint with target "upper"; router delivers to remote handler
  adapter; adapter posts to the upper microlith's events endpoint; upper microlith processes and responds; adapter
  translates response to domain event; wire-format response returned to original caller.
- Alternate: remote unavailable → transport exception raised; handling failure propagates; router applies error
  callback; error event returned to caller.

### Use Case: Shut Down Echo Microlith

**Description:** The framework context closes; the router is closed, then the capabilities JARs' class loaders.

**Scenarios:**

- Scenario: clean shutdown → in-flight requests finish within the shutdown grace period; the framework closes the router
  bean, then the capabilities JAR loader bean.

---

## 5. AI Invariants: structure, boundaries, dependency direction

- Configuration only: this module must contain no domain logic and no infrastructure code. Only framework bean
  declarations belong here.
- No direct core dependency for routing: this module does not interact with the router directly; all routing is managed
  by the imported io.eventbob.spring library.
- Capabilities by location only: the echo and lower capabilities reach this process only as capabilities JARs at
  `/capabilities/`. This module never compiles against io.eventbob.example.echo or io.eventbob.example.lower.
- Remote delegation is configuration, not code: the "upper" delegation is expressed as a remote capability declaration
  bean. No custom adapter code lives in this module.
- Dependency direction: this module depends on io.eventbob.spring; io.eventbob.spring must not depend on this module.
