# io.eventbob.core Architecture

## 1. High Level Architectural Purpose

This module is the innermost domain layer of EventBob. It defines the event routing abstractions and handler loading
contracts that every other module depends on, and loads JARs that contribute capabilities, interceptors, or both. It
also defines the interceptor contract and the aspects configuration, and implements the intercepted capability. It
carries no framework dependencies and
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
    SuppliedJar["JAR\n(capabilities, interceptors and their libraries)"] -->|fulfils contracts of| core
```

### Border: Domain Kernel

The core module is isolated from all infrastructure. It exposes contracts — handler integration interfaces, capability
declaration markers, the interceptor contract and its interceptor-name marker, and the aspects configuration — and
hides all implementations. Infrastructure modules and JARs both depend on this boundary; the boundary never depends on
them.

**Interactors:**

- Interactor: Load Handlers
    - Summary: Discovers and creates the capabilities and interceptors declared in a set of JARs, each JAR in its own
      class loader, and returns the capabilities with the host's built-in capabilities, each wrapped by the
      interceptors its aspect selects, if any.
    - Flow: loader receives JAR paths at construction, with an aspects configuration and the built-in capabilities;
      each JAR's class files are read to find capability and interceptor classes, and a JAR holding neither aborts
      loading; each JAR gets its own class loader; capability and interceptor classes are loaded and checked, duplicate
      capability names (built-in names included) and duplicate interceptor names across JARs are detected, and every
      interceptor name an aspect lists is checked, before anything is created; each interceptor that no aspect lists is
      logged as a warning; each interceptor is created once; each capability is created and registered under each name
      it declares; each name, built-in or from a JAR, gets the interceptors of the aspect it selects; any failure
      aborts loading and closes the class loaders opened so far; the class loaders stay open until the loader is
      closed.

- Interactor: Route Event to Handler
    - Summary: Matches an inbound event's target field against the registered capability map and delivers the event to
      the matching handler on a virtual thread.
    - Flow: an event is received; the router looks up the handler registered under the event's target capability name;
      if no registration exists an error path is taken and a fallback error event is produced; the matched handler is
      executed on a virtual thread pool; any handler failure is passed to the error callback and an error event becomes
      the result; the result is returned as an asynchronous future.

- Interactor: Dispatch Event from Handler
    - Summary: Allows a running handler to send an outbound event to another capability, either asynchronously or
      synchronously.
    - Flow: the handler submits an outbound event through the dispatcher; the async path returns a future immediately;
      the sync path blocks until the future resolves or the timeout expires; interruption restores the interrupt flag
      and surfaces as a handling failure; a future that completes exceptionally surfaces as a handling failure carrying
      its cause; timeout surfaces as a handling failure. Through the router, a failure of the called handler resolves
      the future with an error event, so the sync path returns that event.

---

## 3. Layers

```mermaid
graph TD
    PublicContracts["Public Contracts"]
    Router["Router"]
    LoadingImplementations["Loading Implementations"]
    Interception["Interception"]
    Router -->|depends on| PublicContracts
    LoadingImplementations -->|depends on| PublicContracts
    Interception -->|depends on| PublicContracts
    LoadingImplementations -->|wraps capabilities with| Interception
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
- Handler loader contract: the loading abstraction whose factory hides the capabilities JAR loader; the factory takes
  the JAR paths, an aspects configuration and the host's built-in capabilities; manages its own resources via a close
  contract.
- Routing envelope: an immutable message carrying source, target, metadata, parameters, and payload.
- Capability marker: a repeatable declaration that binds a handler implementation to one or more capability identifiers.
- Standard metadata vocabulary: a vocabulary of well-known metadata key names for routing and observability.
- Failure types: a hierarchy of typed failures covering handler errors and routing misses.
- EventBuilder: a generic, route-keyed extension point invoked during event construction; handlers
  register callbacks per source/target route to customize outbound events for that route.
- Interceptor contract: the single-method contract an interceptor satisfies; it receives the event, the event builder
  and its next step, and no dispatcher. An interceptor is not a handler. Core implements the next step.
- Interceptor-name marker: a non-repeatable declaration of an interceptor class's interceptor name.
- Aspects configuration: the ordered aspects of a microlith; each aspect pairs a capability-name pattern with an ordered
  list of interceptor names. It checks the aspects when created and performs aspect selection for a capability name.

**Inbound dependencies:** none — this is the innermost layer.
**Outbound dependencies:** JDK only.

### Layer: Loading Implementations

**Description:** Hidden implementations that fulfil the handler loader contract. Not reachable by external callers
directly; accessed via factory methods on the public contracts.

**Components:**

- Capabilities JAR loader: finds capability and interceptor classes by reading class files; rejects invalid JARs,
  classes and duplicate names, and an aspect that lists an unknown interceptor name; creates interceptors and
  capabilities only after every JAR passes these checks; returns the built-in and JAR capabilities, each wrapped by the
  interceptors its name selects, if any.
- Capabilities JAR class loader: one per JAR; resolves EventBob's contracts from the host and JDK classes from the
  platform; resolves every other class and resource from the JAR first, then from the host classpath.
- Context class loader decorator: runs each capability with its JAR's class loader as the thread context class loader;
  restores the caller's while the capability dispatches.

**Inbound dependencies:** Public Contracts layer, Interception layer.
**Outbound dependencies:** JDK only.

### Layer: Interception

**Description:** A hidden implementation of the intercepted capability. Not reachable by external callers.

**Components:**

- Intercepted capability: a handler that wraps one handler with the interceptors that apply to it, in listed order, and
  runs each interceptor with its own class loader as the thread context class loader. The capabilities JAR loader
  creates one per capability name it wraps, outside a JAR capability's context class loader decorator.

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
    SelectAspect["Select Aspect"]
    InterceptInvocation["Intercept Invocation"]
    StartMicrolith --> RouteInboundEvent
    RouteInboundEvent --> DelegateToCapability
    ShutdownMicrolith
    SelectAspect
    InterceptInvocation
```

### Use Case: Start Microlith

**Description:** Infrastructure creates a router instance, loads handlers from one or more sources, and registers them
before accepting events.

**Scenarios:**

- Scenario: JAR loading → infrastructure uses the JAR loader factory with JAR paths, an aspects configuration and its
  built-in capabilities, obtains a capability map holding the built-in and the JAR capabilities, registers each entry
  with the router builder, and completes startup.
- Alternate: interceptors → each interceptor is created once, with its JAR's class loader as the thread context class
  loader, whether an aspect lists it or not; one that no aspect lists is logged as a warning naming its interceptor
  name; each capability name, built-in or from a JAR, is registered as an intercepted capability with the interceptors
  of the aspect it selects; a name that selects no aspect, or an aspect listing no interceptor name, keeps its handler
  unchanged.
- Alternate: invalid JAR → a JAR cannot be read or holds neither a capability class nor an interceptor class; a
  capability class cannot be loaded, is not a handler, or declares no or a blank capability name; an interceptor class
  cannot be loaded, that is, it fails to load, is not an interceptor, declares no or a blank interceptor name, or also
  declares a capability; a capability cannot be created, or an interceptor cannot; two capabilities share a name, or a
  JAR capability takes a built-in capability's name; or two interceptors share an interceptor name; loading aborts,
  naming the JAR, and closes the class loaders it opened.
- Alternate: unknown interceptor name → an aspect lists an interceptor name that no JAR contributes; loading aborts
  with `Aspect <n> lists unknown interceptor name: <name>` and closes the class loaders it opened.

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
  timeout, interruption, or when the future completes exceptionally.
- Alternate: sync dispatch to a failing handler → the called handler fails, or no handler is registered for the target;
  the router applies the caller's error callback; the caller receives the error event; no handling failure is raised.

### Use Case: Select Aspect

**Description:** The aspects configuration checks a microlith's aspects and performs aspect selection for a capability
name.

**Scenarios:**

- Scenario: matching aspect → the first aspect, in declared order, whose capability-name pattern matches the whole
  capability name is selected; its interceptor names apply, in listed order. A pattern is a Java regular expression,
  case-sensitive unless the pattern sets its own flags; a match of part of the name does not count.
- Alternate: the selected aspect lists no interceptor name → no interceptor applies; later aspects are not consulted.
- Alternate: no aspect matches, or there is no aspect → no aspect is selected; no interceptor applies.
- Alternate: invalid aspect → creating the aspects configuration fails at the first fault, naming the aspect by its
  1-based position: `Aspect <n> is null`; `Invalid capability-name pattern in aspect <n>: <pattern>` for a missing,
  blank or invalid pattern; `Aspect <n> has no interceptor-name list`; `Aspect <n> lists a blank interceptor name` for
  a missing or blank name; `Aspect <n> lists interceptor name twice: <name>`. Two aspects may list the same
  interceptor name.

### Use Case: Intercept Invocation

**Description:** An intercepted capability is a handler that wraps one handler and runs the interceptors that apply to
it, in listed order. One intercepted capability serves concurrent invocations.

**Scenarios:**

- Scenario: every interceptor passes the event on to its next step → the interceptors act on the event in listed
  order; the handler acts on the same event with the same event builder and dispatcher; the interceptors act on the
  result in reverse order, each on the one result that reaches it; the caller receives the result as the interceptors
  leave it.
- Alternate: an interceptor ends the invocation → it returns without passing the event on; the interceptors listed
  after it and the handler do not act; its result reaches the interceptors listed before it.
- Alternate: an interceptor fails on the event → it throws before passing the event on; the interceptors listed after
  it and the handler do not act; its failure reaches the interceptors listed before it.
- Alternate: the handler or an interceptor fails → the failure, of any kind, reaches each interceptor listed before it
  and then the caller as the same instance; the intercepted capability never catches or wraps it. To the router it is a
  handler failure.
- Alternate: an interceptor replaces the result it acts on → it returns another event or throws; the replacement is
  the result that the interceptors listed before it act on.
- Alternate: an interceptor uses its next step twice, or after it returned or threw → that call fails with
  `Interceptor <name> called next twice or after its intercept method completed`; the failure is the interceptor's own.
- Alternate: class loading → each interceptor runs with its own class loader as the thread context class loader; the
  next step is entered with the one the invocation started with, so the handler runs with it; each is restored
  afterwards, on failure too.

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
- Public API minimal and stable: only handler contracts, capability markers, the interceptor contract, the
  interceptor-name marker, the aspects configuration, and value objects are public. The loader implementation, its
  class loaders, and the context class loader decorator are hidden; the loader is reachable only through the factory.
  The intercepted capability implementation is hidden.
- Immutable routing envelopes: event instances are immutable after construction. Copy-on-write via a builder is the only
  mutation path.
- Blocking close contract: the router's close operation awaits in-flight handlers that finish within the shutdown grace
  period before returning, so callers can release class loaders without use-after-free on handler classes.
- Capability uniqueness enforced at load time: duplicate capability names across capabilities JARs must cause a hard
  failure before any capability is created. So must a JAR capability that takes a built-in capability's name, and two
  interceptors that share an interceptor name; interceptor names are a namespace separate from capability names.
- Shutdown ordering: the router is closed before the capabilities JAR loader, so in-flight handlers can still load
  classes from their JARs.
- Shared contracts, isolated libraries: io.eventbob.core classes always resolve from the host, even when a JAR carries
  its own copy; every other class resolves from the JAR first, and no JAR sees another JAR's classes, whether it
  contributes capabilities, interceptors, or both.
