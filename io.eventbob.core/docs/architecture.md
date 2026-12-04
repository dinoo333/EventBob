# io.eventbob.core Architecture

## 1. High Level Architectural Purpose

This module is the innermost domain layer of EventBob. It defines the event routing abstractions and handler loading
contracts that every other module depends on, and loads capabilities JARs. It carries no framework dependencies and
establishes no outbound module references; all dependency arrows point inward toward this module.

---

## 2. Architectural Borders

```mermaid
graph TD
    subgraph core["io.eventbob.core"]
        Router["Router"]
        LoadHandlers["Load Handlers"]
        RouteEvent["Route Event to Handler"]
        DispatchEvent["Dispatch Event from Handler"]
    end

    Infrastructure["Infrastructure\n(io.eventbob.spring, adapters)"] -->|depends on| core
    CapabilitiesJar["Capabilities JAR\n(capabilities and their libraries)"] -->|fulfils contracts of| core
```

### Border: Domain Kernel

The core module is isolated from all infrastructure. It exposes contracts — handler integration interfaces and
capability declaration markers — and hides all implementations behind factory methods. Infrastructure modules and
capabilities JARs both depend on this boundary; the boundary never depends on them.

**Interactors:**

- Interactor: Load Handlers
    - Summary: Discovers and creates the capabilities declared in a set of capabilities JARs, each JAR in its own class
      loader.
    - Flow: loader receives JAR paths at construction; each JAR's class files are read to find capability classes, and
      a JAR holding none aborts loading; each JAR gets its own class loader; capability classes are loaded and checked,
      and duplicate capability names across JARs are detected, before any capability is created; each capability is
      created and registered under each name it declares; any failure aborts loading and closes the class loaders
      opened so far; the class loaders stay open until the loader is closed.

- Interactor: Route Event to Handler
    - Summary: Matches an inbound event's target field against the registered capability map and delivers the event to
      the matching handler on a virtual thread.
    - Flow: an event is received; the router looks up the handler registered under the event's target capability name;
      if no registration exists an error path is taken and a fallback error event is produced; the matched handler is
      executed on a virtual thread pool; any handler failure is passed to the error callback; the result is returned as
      an asynchronous future.

- Interactor: Dispatch Event from Handler
    - Summary: Allows a running handler to send an outbound event to another capability, either asynchronously or
      synchronously.
    - Flow: the handler submits an outbound event through the dispatcher; the async path returns a future immediately;
      the sync path blocks until the future resolves or the timeout expires; interruption restores the interrupt flag
      and surfaces as a handling failure; execution failure unwraps the underlying cause; timeout surfaces as a handling
      failure.

---

## 3. Layers

```mermaid
graph TD
    PublicContracts["Public Contracts"]
    Router["Router"]
    LoadingImplementations["Loading Implementations"]
    Router -->|depends on| PublicContracts
    LoadingImplementations -->|depends on| PublicContracts
```

### Layer: Public Contracts

**Description:** The stable surface exported to all dependents. Defines what the module provides without revealing how.

**Components:**

- Handler integration contract: the single-method contract that all capabilities — local or remote — must satisfy;
  receives a dispatcher for outbound delegation.
- Synchronous forwarding template: an abstract base implementation of the handler integration contract for handlers that
  synchronously forward a request to an external system and translate its response back into a routing envelope;
  delegates request-building, response-parsing, and forwarding to caller-supplied collaborators, and wraps any
  unanticipated failure as a handler error.
- Dispatcher: the outbound-event facility provided to handlers at call time; supports async and sync send semantics.
- Handler loader contract: the loading abstraction whose factory hides the capabilities JAR loader; manages its own
  resources via a close contract.
- Routing envelope: an immutable message carrying source, target, metadata, parameters, and payload.
- Capability marker: a repeatable declaration that binds a handler implementation to one or more capability identifiers.
- Standard metadata vocabulary: a vocabulary of well-known metadata key names for routing and observability.
- Failure types: a hierarchy of typed failures covering handler errors and routing misses.
- EventBuilder: a generic, route-keyed extension point invoked during event construction; handlers
  register callbacks per source/target route to customize outbound events for that route.

**Inbound dependencies:** none — this is the innermost layer.
**Outbound dependencies:** JDK only.

### Layer: Loading Implementations

**Description:** Hidden implementations that fulfil the handler loader contract. Not reachable by external callers
directly; accessed via factory methods on the public contracts.

**Components:**

- Capabilities JAR loader: finds capability classes by reading class files, rejects invalid JARs, capability classes and
  duplicate names, and creates capabilities only after every JAR passes these checks.
- Capabilities JAR class loader: one per JAR; resolves EventBob's contracts from the host and JDK classes from the
  platform; resolves every other class and resource from the JAR first, then from the host classpath.
- Context class loader decorator: runs each capability with its JAR's class loader as the thread context class loader;
  restores the caller's while the capability dispatches.

**Inbound dependencies:** Public Contracts layer.
**Outbound dependencies:** JDK only.

### Layer: Router

**Description:** The single public entry point for event processing. Holds the capability-to-handler map, owns the
virtual thread executor, and exposes itself as a dispatcher.

**Components:**

- Event router: routes events by exact capability-name match; shuts down cleanly by awaiting in-flight handler
  completion before releasing resources.

**Inbound dependencies:** Public Contracts layer.
**Outbound dependencies:** JDK only.

---

## 4. Use Cases

```mermaid
graph LR
    StartMicrolith["Start Microlith"]
    RouteInboundEvent["Route Inbound Event"]
    DelegateToCapability["Delegate to Capability"]
    ShutdownMicrolith["Shut Down Microlith"]
    StartMicrolith --> RouteInboundEvent
    RouteInboundEvent --> DelegateToCapability
    ShutdownMicrolith
```

### Use Case: Start Microlith

**Description:** Infrastructure creates a router instance, loads handlers from one or more sources, and registers them
before accepting events.

**Scenarios:**

- Scenario: capabilities JAR loading → infrastructure uses the JAR loader factory with JAR paths, obtains a capability
  map, registers each entry with the router builder, and completes startup.
- Alternate: invalid capabilities JAR → a JAR cannot be read or holds no capability; a capability class cannot be
  loaded, is not a handler, or declares no or a blank capability name; a capability cannot be created; or two
  capabilities share a name; loading aborts, naming the JAR, and closes the class loaders it opened.

### Use Case: Route Inbound Event

**Description:** The router receives an event, resolves the target capability, and delivers the event to the registered
handler.

**Scenarios:**

- Scenario: known target → handler found by capability name; executed on a virtual thread; result event returned
  asynchronously.
- Alternate: unknown target → no registration for the target name; error callback invoked; if callback returns a
  non-null event that becomes the result; otherwise a fallback error event is produced and returned.
- Alternate: handler fails → failure propagates; error callback invoked; error event returned.
- Alternate: capability from a capabilities JAR → handled with its JAR's class loader as the thread context class
  loader; the caller's is restored afterwards and while the capability dispatches.

### Use Case: Delegate to Capability

**Description:** A running handler dispatches an outbound event to another capability within the same microlith.

**Scenarios:**

- Scenario: async dispatch → outbound event submitted to dispatcher; future returned immediately; caller controls
  timeout via the future.
- Alternate: sync dispatch → outbound event submitted; caller blocks until result or timeout; handling failure raised on
  timeout, interruption, or handler failure.

### Use Case: Shut Down Microlith

**Description:** Infrastructure closes the router, then the handler loaders, so in-flight events complete before class
loaders are released.

**Scenarios:**

- Scenario: ordered shutdown → router close is called; the virtual thread executor is shut down and the caller blocks
  until in-flight handlers complete or the shutdown grace period elapses; the capabilities JAR loader is then closed,
  releasing its class loaders.
- Alternate: interrupted shutdown → the await is interrupted; the interrupt flag is restored; the caller proceeds.

---

## 5. AI Invariants: structure, boundaries, dependency direction

- Zero external dependencies: this module depends only on the JDK. No framework, library, or infrastructure import is
  permitted.
- Inward dependency direction only: no type in this module may import from io.eventbob.spring or any other module. All
  dependency arrows point into this module.
- Public API minimal and stable: only handler contracts, capability markers, and value objects are public. The loader
  implementation, its class loaders, and the context class loader decorator are hidden; the loader is reachable only
  through the factory.
- Immutable routing envelopes: event instances are immutable after construction. Copy-on-write via a builder is the only
  mutation path.
- Blocking close contract: the router's close operation awaits in-flight handlers that finish within the shutdown grace
  period before returning, so callers can release class loaders without use-after-free on handler classes.
- Capability uniqueness enforced at load time: duplicate capability names across capabilities JARs must cause a hard
  failure before any capability is created.
- Shutdown ordering: the router is closed before the capabilities JAR loader, so in-flight handlers can still load
  classes from their JARs.
- Shared contracts, isolated libraries: io.eventbob.core classes always resolve from the host, even when a capabilities
  JAR carries its own copy; every other class resolves from the JAR first, and no JAR sees another JAR's classes.
