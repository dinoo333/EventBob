# EventBob — Business Use Cases

This is a traceability index, not a specification. It does not redefine anything — every
term, **system** use-case description, and scenario below is a pointer into the existing
canonical docs (`docs/architecture.md`, `io.eventbob.core/docs/architecture.md`,
`io.eventbob.dropwizard/docs/architecture.md`, `io.eventbob.spring/docs/architecture.md`,
and their sibling `domain_spec.md` files). Editing a business use case's linked system use
case here should mean editing the linked use-case/scenario text in `architecture.md` first,
then updating the acceptance criteria and sequence diagram to match — never writing new
**system** use-case prose here.

A business use case itself is not a system use case: it may state a business-level
requirement — such as requiring the system to remain framework-agnostic across its
`io.eventbob.spring` and `io.eventbob.dropwizard` realizations — as its own Value and
Acceptance Criteria, without that requirement being new system behavior needing its own
architecture.md use case. Such an entry still may not invent or redefine system behavior;
it may only point at existing system use cases and assert business-level requirements about
them (e.g., that they hold identically across realizations).

Structure per business use case: **Role → Business Use Case (+ Value) → System Use Cases →
Acceptance Criteria → Sequence Diagram → Code → Existing Test Coverage.**

A cross-cutting entry (documenting a property that holds *across* other use cases rather than
being a use case of its own) uses **Applies to** in place of **Value**/**System use cases**,
since it has neither of its own — see "Cross-cutting: Capability Invocation, Event
Construction, and Remote Dispatch Behavior Compose Independently" below.

> **Status:** Sequence diagrams (layer 4) are now built under `diagrams/businessUseCases/`,
> each with `alt`/`else` branches matching the acceptance criteria below one-for-one.

---

## As an Operator

### Operate a microlith as a running service

**Value:** so that capabilities become available/unavailable without resource leaks or
half-initialized state.

**System use cases:** [Bootstrap Microlith](../docs/architecture.md#use-case-bootstrap-microlith),
[Shut Down Microlith](../docs/architecture.md#use-case-shut-down-microlith) (top-level);
refined per-realization as Assemble Microlith / Shut Down Library in
[Dropwizard](../io.eventbob.dropwizard/docs/architecture.md#4-use-cases) and
[Spring](../io.eventbob.spring/docs/architecture.md#4-use-cases).

**Acceptance criteria:**
- Given handler sources are available, when the microlith starts, then all local and remote
  capabilities are registered, the healthcheck is registered unconditionally, and the server
  begins accepting requests.
- Given a lifecycle holder fails to initialize, when the microlith starts, then startup
  aborts and the process exits without accepting requests.
- Given two handler sources declare the same capability name, when the microlith starts,
  then the conflict is detected before the router is built and startup aborts.
- Given a running microlith, when it receives a stop signal, then in-flight handler
  executions complete before lifecycle holders shut down in registration order and
  resources are released.
- Given one lifecycle holder's shutdown raises an error, when shutdown proceeds, then the
  error is logged and shutdown continues for the remaining holders.

**Sequence diagram:** [OperateMicrolith.mermaid](../diagrams/businessUseCases/OperateMicrolith.mermaid)

**Code:** `io.eventbob.core.EventBob` (build/close), `io.eventbob.core.HandlerLoader` and its
JAR/lifecycle implementations, `io.eventbob.dropwizard.EventBobBundle` /
`io.eventbob.spring.EventBobConfig` (source aggregation, duplicate detection).

**Existing test coverage:** `EventBobTest`, `JarHandlerLoaderTest`, `LifecycleHandlerLoaderTest`
(`io.eventbob.core`); `EventBobBundleTest` (`io.eventbob.dropwizard`); `EventBobConfigTest`
(`io.eventbob.spring`). `BootstrapMicrolithAcceptanceTest` and `ShutDownMicrolithAcceptanceTest`
(`io.eventbob.acceptance`, each with a Dropwizard and a Spring subclass) — real-Docker
Testcontainers acceptance tests covering normal startup, startup-abort-on-lifecycle-failure,
duplicate-capability-detection, ordered clean shutdown, and
shutdown-continues-after-one-holder's-error, against real container images built from the
already-packaged `io.eventbob.example.microlith.dw.echo` / `.spring.echo` fat jars (or, for the
three abort/error scenarios, a test-only "broken" image exercising the same
`EventBobBundle`/`EventBobConfig` production code with a deliberately-conflicting or
deliberately-failing lifecycle). See "As a Developer" below.

---

### Ensure a configured behavior is invoked for every matching capability invocation (Capability Invocation Behavior)

**Value:** so that operators can attach configured behavior to capability invocations,
matched by capability name, without modifying the capability's own handler code — and so
that turning a baseline behavior off for a subset of capabilities is done by declaring a
narrower aspect earlier in the same aspect set, there being no suppress/exclude construct in
the configuration at all.

**System use cases:** [Process Inbound Event](../docs/architecture.md#use-case-process-inbound-event)
(carries the "configured cross-cutting behavior... behavior configured for the matched
capability (by name)..." alternate scenario — this business use case draws only on its
capability-name-matched, around-invocation portion; the route-matched, request/response-
construction portion of the same scenario belongs to the business use case below),
[Dispatch Between Local Capabilities](../docs/architecture.md#use-case-dispatch-between-local-capabilities)
(carries the "configured cross-cutting behavior... behavior configured for the invoked
capability's name is invoked around the local invocation, the same as for an inbound HTTP
invocation" alternate scenario).

**Acceptance criteria:**
- Given a configured aspect matching a capability's name, when that capability is invoked,
  then the configured behavior is invoked as part of processing that invocation, regardless
  of which handler implements the capability.
- Given a configured aspect whose pattern is `echo` and a capability named `echo-service`,
  when that capability is invoked, then that aspect does not apply — a pattern applies only
  when it matches the capability's entire name, not a prefix or any other part of it.
- Given an interceptor is packaged in a JAR the microlith lists, and the aspects file
  (`aspects.yml`) names that interceptor for a capability-name pattern, when a capability
  matching the pattern is invoked, then the interceptor is invoked. The aspects file is the
  only thing the operator edits to choose which capabilities the interceptor applies to, and
  it is kept outside every JAR.
- Given more than one capability-invocation aspect's pattern matches a capability's name,
  when that capability is invoked, then exactly one of the capability-invocation aspects
  applies — the first matching aspect in declaration order — and the other matching aspects
  are ignored entirely: none of their behaviors or behavior settings take effect.
- Given the aspect that applies declares several behaviors, when that capability is invoked,
  then all of them are invoked, in the order that winning aspect's own behavior list declares
  them — including any behavior its list declares more than once, which is invoked once per
  occurrence; where a behavior wraps the invocation, the first-declared behavior is the
  outermost.
- Given an aspect intended to match broadly and an aspect intended to match narrowly both
  match a capability's name, and the narrowly-intended aspect is declared first, when that
  capability is invoked, then none of the broadly-intended aspect's behaviors are invoked —
  the earlier-declared aspect replaces it outright rather than adding to it.
- Given no aspect matches, when invoked, then no additional behavior is invoked.

> **Retired criterion (not dropped by accident):** an earlier acceptance criterion here read
> "Given a capability has multiple versions, when invocation-scoped behavior is matched, then
> matching is by name alone — all versions receive the same behavior." A capability is
> identified by name alone and carries no version (see `domain_spec.md`'s Capability entry and
> its capability-uniqueness invariant; `Capability.version()` was removed in commit
> `6122b1e`), so that criterion has nothing left to contrast name-only matching against.
> Routing, discovery, and duplicate detection are keyed on the capability's name alone. The
> criterion's surviving content is already guaranteed above: the first criterion keys matching
> on the capability's name and holds regardless of which handler implements it, and the second
> states the name-keyed selection rule among competing aspects. No guarantee was lost.

**Sequence diagram:** TODO — not yet created. The mechanism is now implemented (see Code
below), so this is an open documentation gap rather than a pending dependency.

**Code:** `io.eventbob.core.EventBob` (`Builder#capabilityAspect` registration,
`EventBob.CapabilityAspect` — a pattern plus that aspect's own ordered behavior list —
`selectInterceptors`, `weave`, `weaveAll`), `io.eventbob.core.CapabilityInterceptor`. The
configuration-driven path lives in the infrastructure library modules, duplicated per module:
`AspectsConfigLoader` (reads the `capabilities:` section), `CapabilityAspectResolver`
(resolves declared interceptor names against one flat name-to-instance registry),
`NamedInterceptor` (the name an application attaches to an interceptor it contributes), and
the wiring that calls them — `EventBobConfig` (`io.eventbob.spring`, path from the
`eventbob.aspects.config` property) and `EventBobBundle` (`io.eventbob.dropwizard`, path from
its `aspectsConfigPath` argument).
**Scope limit:** the Value's operator-facing half is delivered for the one interceptor the
framework ships, `capabilityLoggingInterceptor`: an operator attaches it to whichever
capability names they choose by editing the aspects file alone, with no Java change and no
redeployment of handler code. It is not delivered for a custom interceptor, which still needs
a one-time Java-side `NamedInterceptor` registration in the application's own wiring before
any name in the aspects file can resolve to it; once registered, which capabilities it applies
to is configuration alone again. Two further limits: only the `capabilities:` section is
implemented — `eventBuilder:` and `remoteDispatchers:` are read past in silence — and
`io.eventbob.example/release/aspects.yml` is read by no code today, since no example or
acceptance application names an aspects path, so every one of them runs with no aspects at
all. The loading mechanism, decided via `/bet`, is documented in
`io.eventbob.core/docs/implementation_notes.md` §3 (status: closed for the `capabilities:`
section).

**Existing test coverage:** unit level only — no acceptance-level (real-Docker) coverage yet.
Two registration paths are evidenced separately, and each citation below is labelled with the
one it belongs to. **Programmatic path** (Java-side `Builder#capabilityAspect`): `EventBobTest`
(`io.eventbob.core`). **Configuration-driven path** (aspects file): `AspectsConfigLoaderTest`,
`CapabilityAspectResolverTest`, and `EventBobBundleTest`/`EventBobConfigTest` — each existing
in both `io.eventbob.dropwizard` and `io.eventbob.spring`; the two loader/resolver test classes
are identical per module down to method names and bodies, so a single method name below names
both copies. Per acceptance criterion:
- "configured behavior is invoked... regardless of which handler implements the capability" —
  *programmatic:*
  `interceptorRunsAroundHandlerRegardlessOfWhichHandlerImplementsCapability`. Evidences the
  provable reading of this criterion: one aspect pattern spanning two capability names backed
  by two different handlers yields the same behavior for each. The stricter reading — one
  capability name, two different handlers — cannot be exercised, since a name maps to exactly
  one handler by construction. *Configuration-driven:*
  `shouldInvokeInterceptorConfiguredInTheAspectsFile`, the strongest evidence for this path —
  it writes a real aspects file to a temporary directory declaring one aspect for the
  capability name `stub`, registers no aspect programmatically at all, builds the real router
  through the production wiring method, dispatches a real event to `stub`, and asserts both
  that the behavior ran exactly once and that its effect reached the response payload. The
  interceptor it attaches is application-contributed, so this evidences attachment driven by
  configuration — not a Java-free path for a custom interceptor, which the Scope limit above
  states it is not.
- "applies only when it matches the capability's entire name" — *programmatic:*
  `aspectPatternRequiresFullMatchNotPrefixMatch`, which attaches a pattern `echo` and invokes
  `echo-service`. *Configuration-driven:* no separate evidence; matching is core's and is not
  re-proven here.
- "an interceptor packaged in a listed JAR is attached by the aspects file alone" — **not
  delivered yet, no coverage.** Today a custom interceptor needs a one-time Java-side
  registration before any name in the aspects file can resolve to it (see the Scope limit
  below). The criterion states the intended product behavior; the code is to change to meet it.
- "exactly one... the first matching aspect in declaration order... the other matching aspects
  are ignored entirely" — *programmatic:*
  `firstMatchingAspectWinsAndLaterMatchingAspectContributesNothing`.
  Evidences the "none of their behaviors take effect" half. The "or behavior settings" half has
  no evidence yet and cannot have any today: a behavior carries no settings to leak. The clause
  stands because it states what the selection guarantees, not what is currently observable.
  *Configuration-driven:* the selection rule itself is core's and is not re-proven here; what
  the configuration path adds is that the declared order first-match-wins depends on survives
  loading intact — `shouldLoadDeclaredAspectsInDeclarationOrder` (parsed aspects come out in
  file order) and `shouldPreserveAspectDeclarationOrder` (resolution preserves that order).
- "all of them are invoked, in the order that winning aspect's own behavior list declares
  them... invoked once per occurrence... the first-declared behavior is the outermost" —
  *programmatic:* `winningAspectBehaviorsNestOutermostFirstIncludingDuplicates`, asserting an
  exact enter/exit/handler trace for a list declaring one behavior twice.
  *Configuration-driven:* the per-occurrence invocation is core's, as above; the configuration
  path evidences that nothing is collapsed on the way in — `shouldResolveEachNameToItsRegisteredInstance`
  (within-aspect declared order preserved), `shouldKeepRepeatedInterceptorNameAsSeparateEntries`
  (a name declared twice inside one aspect stays two parsed entries, never deduped) and
  `shouldKeepRepeatedNameWithinOneAspectAsRepeatedInstances` (those entries resolve to the same
  shared instance, once per occurrence).
- "the earlier-declared aspect replaces it outright rather than adding to it" —
  *programmatic:* `broadAspectDeclaredAfterNarrowOneDoesNotApply`, which also evidences that the
  later-declared aspect is merely unselected rather than disabled, by showing it still applies
  to a capability no earlier aspect matches. *Configuration-driven:* no separate evidence; this
  criterion rests entirely on declaration order, whose survival through loading is cited under
  the second criterion above.
- "Given no aspect matches... no additional behavior is invoked" — *programmatic:*
  `noMatchingAspectInvokesNoAdditionalBehavior`. *Configuration-driven:*
  `shouldAttachNoAspectsWhenNoAspectsFileIsConfigured` evidences the adjacent — not identical —
  case of no aspects file being configured at all, asserting end-to-end that the response
  payload passes through unchanged. The declared-but-unmatched case is the programmatic
  citation's.

Proven behavior that no acceptance criterion above claims:
- The Value's second half — turning a baseline behavior off by declaring a narrower aspect
  earlier, with no suppress/exclude construct — is evidenced by
  `emptyInterceptorListStillWinsSelectionAndSuppressesTheBaseline`. This traces to the Value
  text, not to any criterion. That the idiom is expressible from configuration — an aspect
  declaring an empty interceptor list is kept rather than dropped, which is what makes it able
  to shadow a broader aspect declared after it — is evidenced by
  `shouldKeepAspectDeclaringAnEmptyInterceptorList`, `shouldKeepAspectOmittingTheInterceptorsKey`
  and `shouldKeepAspectWithNoInterceptors`.
- `interceptorFailureFlowsThroughOnErrorPath` evidences behavior that no criterion here
  states and no canonical doc yet defines. It is a known documentation gap owned elsewhere
  (`io.eventbob.core/docs/implementation_notes.md` §5) and is deliberately not defined
  here — this file points at canonical docs, it does not originate them.
- Configuration-time validation, programmatic path:
  `builderValidatesCapabilityAspectPatternNotBlank`,
  `builderValidatesCapabilityAspectInterceptorsNotNull`,
  `builderRejectsMalformedCapabilityAspectPatternAtConfigurationTime`.
- Configuration-time validation, configuration-driven path — every one of these fails before
  the router is built, never while an event is being routed, which no criterion above states:
  a configured file that cannot be read (`shouldFailWhenTheConfiguredAspectsFileDoesNotExist`,
  `shouldFailWhenTheConfiguredFileDoesNotExist`), malformed YAML
  (`shouldRejectMalformedYamlWithoutLeakingTheYamlLibrarysException`), a section not shaped as
  required (`shouldRejectEntryMissingTheNameKey`, `shouldRejectNonStringName`,
  `shouldRejectNonStringInterceptorListElement`, `shouldRejectCapabilitiesThatIsNotList`,
  `shouldRejectEntryThatIsNotMapping`, `shouldRejectInterceptorsThatIsNotList`), a declared
  interceptor name the registry does not hold (`shouldRejectUnknownInterceptorNameNamingItAndTheKnownNames`,
  `shouldRejectUnknownInterceptorNameAgainstAnEmptyRegistry`), an application-supplied name
  colliding with a shipped one (`shouldFailWhenApplicationInterceptorNameCollidesWithShippedOne`),
  and a malformed capability-name pattern reaching core's eager compilation
  (`shouldReportMalformedCapabilityNamePatternAsPatternSyntaxError`).
- Loader shape tolerance, also claimed by no criterion: `shouldLoadAspectsFromFileOnDisk`,
  `shouldIgnoreSectionsBelongingToOtherAspectKinds` (the unimplemented `eventBuilder:` and
  `remoteDispatchers:` sections load cleanly rather than failing),
  `shouldNotCompileTheCapabilityNamePattern` (pattern compilation stays core's, so the loader
  reports shape errors and core reports pattern errors), `shouldShareTheSameInstanceAcrossAspects`,
  and the no-aspects-declared family (`shouldLoadNoAspectsWhenAspectsKeyIsMissing`,
  `shouldLoadNoAspectsWhenCapabilitiesKeyIsAbsent`, `shouldLoadNoAspectsWhenCapabilitiesKeyIsNull`,
  `shouldLoadNoAspectsWhenCapabilitiesListIsEmpty`, `shouldLoadNoAspectsFromAnEmptyDocument`,
  `shouldResolveNoAspectsFromNoDefinitions`). These belong to the loading mechanism documented
  in `io.eventbob.core/docs/implementation_notes.md` §3, not to any criterion here.

---

### Ensure correlation, authorization context, validation, and transformation are applied consistently as events are built along a route (Event Construction Behavior)

**Value:** so a request and its response/downstream calls can be tied together,
authorization context flows and is cleaned up correctly, and events are
validated/transformed consistently — based on route, since these concerns depend on where
an event is going, not which capability it invokes.

**System use cases:** [Process Inbound Event](../docs/architecture.md#use-case-process-inbound-event)
(carries the "configured cross-cutting behavior... invoked around invocation and around
request/response construction" alternate scenario).

**Acceptance criteria:**
- Given an aspect matching an event's route, when the outbound request is constructed, then
  each behavior that aspect configures (correlation propagation, authorization propagation,
  validation, transformation) applies, each producing an effect observable in the constructed
  event.
- Given an aspect matching a route, when the response (or a downstream call it triggers) is
  constructed, then each behavior that aspect configures applies, including
  authorization-context cleanup.
- Given an authorization context was established for a request, when a later, unrelated
  request is constructed, then that later request does not carry the prior request's
  authorization context.
- Given a correlation id was established for a request, when its response or a downstream
  call is constructed along the same route, then the same correlation id is present.
- Given more than one event-construction aspect's pattern matches an event's route, when the
  event is constructed, then exactly one of the event-construction aspects applies — the
  first matching aspect in declaration order — and the other matching aspects are ignored
  entirely: none of their behaviors or behavior settings take effect.
- Given the event-construction aspect that applies declares behaviors for request
  construction, for response construction, or for only one of the two, when the event is
  constructed, then both construction phases draw on that same single aspect — one aspect is
  selected per route, not one per phase, and an empty list for a phase means no behavior
  applies in that phase rather than selection falling through to another aspect.
- Given an aspect intended to match broadly and an aspect intended to match narrowly both
  match a route, and the narrowly-intended aspect is declared first, when the event is
  constructed, then none of the broadly-intended aspect's behaviors apply — the same
  replacement rule as Capability Invocation Behavior.
- Given no aspect matches, then no route-scoped construction behavior applies.

**Sequence diagram:** TODO — not yet created; to be added once this mechanism is implemented.

**Code:** TODO — not yet implemented.

**Existing test coverage:** TODO — none yet; acceptance tests are the next step after this
business use case is documented, per the top-down TDD approach.

---

### Ensure calls to remote capabilities can have configured behavior attached (Remote Dispatch Behavior)

**Value:** so that operators can attach configured behavior to calls made to remote
capabilities, matched by route and transport, without modifying the calling or called
capability's own code.

**System use cases:** [Forward Event to Remote Capability](../docs/architecture.md#use-case-forward-event-to-remote-capability)
(carries the "configured behavior... invoked as part of making the call" alternate
scenario).

**Acceptance criteria:**
- Given an aspect matching a route over a transport, when a remote call is made, then the
  configured behavior is invoked as part of making that call.
- Given more than one remote-dispatch aspect's pattern matches a route over a transport, when
  a remote call is made, then exactly one of the remote-dispatch aspects applies — the first
  matching aspect in declaration order — and the other matching aspects are ignored entirely:
  none of their behaviors or behavior settings take effect.
- Given the aspect that applies declares several behaviors, when a remote call is made, then
  all of them are invoked, in the order that winning aspect's own behavior list declares them
  — including any behavior its list declares more than once, which is invoked once per
  occurrence; where a behavior wraps the call, the first-declared behavior is the outermost.
- Given an aspect intended to match broadly and an aspect intended to match narrowly both
  match a route over a transport, and the narrowly-intended aspect is declared first, when a
  remote call is made, then none of the broadly-intended aspect's behaviors are invoked — the
  same replacement rule as Capability Invocation Behavior.
- Given no aspect matches, then no additional behavior is invoked.

**Sequence diagram:** TODO — not yet created; to be added once this mechanism is implemented.

**Code:** TODO — not yet implemented.

**Existing test coverage:** TODO — none yet; acceptance tests are the next step after this
business use case is documented, per the top-down TDD approach.

---

### Cross-cutting: Capability Invocation, Event Construction, and Remote Dispatch Behavior Compose Independently

**Applies to:** [Capability Invocation Behavior](#ensure-a-configured-behavior-is-invoked-for-every-matching-capability-invocation-capability-invocation-behavior),
[Event Construction Behavior](#ensure-correlation-authorization-context-validation-and-transformation-are-applied-consistently-as-events-are-built-along-a-route-event-construction-behavior),
[Remote Dispatch Behavior](#ensure-calls-to-remote-capabilities-can-have-configured-behavior-attached-remote-dispatch-behavior)
above — this entry documents a property of those three use cases, not a business want of its
own; it has no Role or Value of its own.

**Acceptance criteria:**
- Given a single event's processing involves configured aspects organized under more than one
  of the three use cases above, when it is processed, then each of those use cases
  independently applies its own single winning aspect — first-match-wins selects one aspect
  within a single aspect set, never one aspect across the three.
- Given capability-invocation, event-construction, and remote-dispatch behavior attach at
  different stages of request processing (around a capability invocation, around
  request/response construction along a route, and around an eventual remote call,
  respectively), when a single real request passes through more than one of those stages, then
  all three kinds of configured behavior may legitimately apply to it — they are not mutually
  exclusive alternatives.

**Sequence diagram:** TODO — not yet created; to be added once this mechanism is implemented.

**Code:** TODO — not yet implemented.

**Existing test coverage:** TODO — none yet; acceptance tests are the next step after this
business use case is documented, per the top-down TDD approach.

---

## As an HTTP Client

### Invoke a capability over HTTP and get a result

**Value:** so that I can invoke business capabilities hosted by the microlith through one
consistent interface.

**System use cases:** [Process Inbound Event](../docs/architecture.md#use-case-process-inbound-event)
(top-level), [Route Inbound Event](../io.eventbob.core/docs/architecture.md#use-case-route-inbound-event)
(core), [Delegate to Capability](../io.eventbob.core/docs/architecture.md#use-case-delegate-to-capability),
realized as Process Inbound HTTP Event in
[Dropwizard](../io.eventbob.dropwizard/docs/architecture.md#4-use-cases) /
[Spring](../io.eventbob.spring/docs/architecture.md#4-use-cases).

**Acceptance criteria:**
- Given a known local capability, when an event is posted, then it is routed in-process to
  the handler and the result is returned.
- Given an unknown capability, when an event is posted, then the error callback is applied
  and an error event is returned (HTTP 200 with an error-shaped payload — confirmed
  intended, not a gap).
- Given a handler raises a failure, when processing the event, then the error callback is
  applied and the error event is returned.

**Sequence diagram:** [InvokeCapabilityOverHttp.mermaid](../diagrams/businessUseCases/InvokeCapabilityOverHttp.mermaid)

**Code:** `io.eventbob.core.EventBob#processEvent`, `io.eventbob.dropwizard.EventResource` /
`io.eventbob.spring` inbound controller, `EventDto`.

**Existing test coverage:** `EventBobTest` (`io.eventbob.core`, handler-level unit tests).
`InvertCapabilityAcceptanceTest` (`io.eventbob.acceptance`, with a Dropwizard and a Spring
subclass) — real-Docker Testcontainers acceptance test against the "invert" capability,
covering known-capability, unknown-capability, and handler-failure cases, against real
container images built from the already-packaged `io.eventbob.example.microlith.dw.echo` /
`.spring.echo` fat jars. See "As a Developer" below.

---

### Compose a capability that is actually hosted by another microlith, transparently

**Value:** so that a capability call is transparently forwarded when it's hosted elsewhere —
this is EventBob's core "eliminate chatty calls" value proposition.

**System use cases:** [Forward Event to Remote Capability](../docs/architecture.md#use-case-forward-event-to-remote-capability)
(top-level), realized identically in
[Dropwizard](../io.eventbob.dropwizard/docs/architecture.md#4-use-cases) and
[Spring](../io.eventbob.spring/docs/architecture.md#4-use-cases). Depends on Bootstrap/Assemble
having registered the remote capability first (see "Operate a microlith" above).

**Acceptance criteria:**
- Given the remote microlith is available, when an event targets a remote capability, then
  it is converted to wire format, posted to the remote endpoint, and the response is
  converted back and returned.
- Given the remote microlith returns an HTTP error, when forwarding, then a handling failure
  is surfaced and the error callback is applied.
- Given a network failure occurs, when forwarding, then the transport exception is wrapped
  as a handling failure, restoring the interrupt flag if interrupted.

**Sequence diagram:** [ComposeRemoteCapability.mermaid](../diagrams/businessUseCases/ComposeRemoteCapability.mermaid)

**Code:** `HttpEventHandlerAdapter` and `RemoteHandlerLoader` (`io.eventbob.dropwizard` and
`io.eventbob.spring`, each depending on core's `SyncForwardingEventHandler`), `RemoteCapability`.

**Existing test coverage:** `HttpEventHandlerAdapterTest`, `RemoteHandlerLoaderTest`
(both `io.eventbob.dropwizard` and `io.eventbob.spring`); `SyncForwardingEventHandlerTest`
(`io.eventbob.core`) — handler-level unit tests. `EchoCapabilityAcceptanceTest`
(`io.eventbob.acceptance`, with a Dropwizard and a Spring subclass) — real-Docker Testcontainers
acceptance test against the "echo" capability, which unconditionally dispatches to both this use
case's remote "upper" capability and the local "lower" capability (see "Have one hosted
capability call another" below) in one real code path, so one test covers both. The remote side
runs as a real second OS process (the already-packaged `upper` fat jar) sharing one container
with "echo", not a stub — the only way to satisfy each `EchoApplication`'s hardcoded
`localhost` remote-capability URI without changing it. See "As a Developer" below.

---

### Have one hosted capability call another hosted capability during its own processing

**Value:** so that a single request can produce a composed, multi-step response without the
client making multiple calls.

**System use cases:** [Dispatch Between Local Capabilities](../docs/architecture.md#use-case-dispatch-between-local-capabilities)
(top-level), [Delegate to Capability](../io.eventbob.core/docs/architecture.md#use-case-delegate-to-capability)
(core).

**Acceptance criteria:**
- Given a handler dispatches asynchronously, when it calls another capability, then a future
  is returned immediately and the caller controls the timeout.
- Given a handler dispatches synchronously with a timeout, when it calls another capability,
  then execution blocks until the result is available or the timeout expires, raising a
  handling failure on timeout, interruption, or handler failure.

**Sequence diagram:** [DispatchBetweenLocalCapabilities.mermaid](../diagrams/businessUseCases/DispatchBetweenLocalCapabilities.mermaid)

**Code:** `io.eventbob.core.Dispatcher` (`send` async/sync variants), `io.eventbob.core.EventBob`
(dispatcher exposure).

**Existing test coverage:** `DispatcherTest`, `EventBobTest` (`io.eventbob.core`, handler-level
unit tests). `EchoCapabilityAcceptanceTest` (`io.eventbob.acceptance`, with a Dropwizard and a
Spring subclass) — see "Compose a capability hosted by another microlith" above; the same test
exercises this use case's local "lower" dispatch as part of the same real code path. See "As a
Developer" below.

---

## As a Monitoring System / Load Balancer

### Check that the microlith is alive

**Value:** so that I can determine whether the microlith is available.

**System use cases:** [Process Inbound Event](../docs/architecture.md#use-case-process-inbound-event)
against the unconditional, un-overridable "healthcheck" capability, realized as the "Provide
Healthcheck" interactor documented under
[Dropwizard](../io.eventbob.dropwizard/docs/architecture.md#border-dropwizard-infrastructure-library) /
[Spring](../io.eventbob.spring/docs/architecture.md#border-spring-infrastructure-library).

**Acceptance criteria:**
- Given the microlith is running, when a healthcheck event is posted (payload omitted or
  explicit null), then the response payload is `true` (live-verified in the top-level
  README's Dropwizard walkthrough).

**Sequence diagram:** [CheckMicrolithAlive.mermaid](../diagrams/businessUseCases/CheckMicrolithAlive.mermaid)

**Code:** `io.eventbob.dropwizard.handlers.HealthcheckHandler` /
`io.eventbob.spring.handlers.HealthcheckHandler`.

**Existing test coverage:** `HealthcheckHandlerTest` (both `io.eventbob.dropwizard` and
`io.eventbob.spring`, handler-level unit tests). `HealthcheckAcceptanceTest`
(`io.eventbob.acceptance`, with a Dropwizard and a Spring subclass) — real-Docker
Testcontainers acceptance test against a running echo microlith container of each realization,
covering both payload-omitted and explicit-null-payload cases per the acceptance criteria
above. See "As a Developer" below.

---

## As a Developer

*Unlike the roles above, this is an internal actor verifying the system's own architectural
claims — not an external runtime interactor of the microlith's HTTP or process boundary.*

### Ensure business behavior is proven identical across framework realizations

**Value:** so that the "realized identically in Dropwizard and Spring" claim (already stated
above, in this document's own "Compose a capability that is actually hosted by another
microlith, transparently" entry) is backed by proof rather than assumed — business behavior
does not silently diverge between the two infrastructure realizations.

**System use cases:** [Bootstrap Microlith](../docs/architecture.md#use-case-bootstrap-microlith),
[Process Inbound Event](../docs/architecture.md#use-case-process-inbound-event),
[Forward Event to Remote Capability](../docs/architecture.md#use-case-forward-event-to-remote-capability),
[Dispatch Between Local Capabilities](../docs/architecture.md#use-case-dispatch-between-local-capabilities),
[Shut Down Microlith](../docs/architecture.md#use-case-shut-down-microlith) — all 5 existing
top-level system use cases, collectively.

**Acceptance criteria:**
- Given "Operate a microlith" (Bootstrap/Shut Down Microlith), when checked for
  Dropwizard-realized acceptance proof, then: normal startup,
  startup-abort-on-lifecycle-failure, duplicate-capability-detection, and ordered clean
  shutdown are proven, in both frameworks, by `BootstrapMicrolithAcceptanceTest` /
  `ShutDownMicrolithAcceptanceTest` (`io.eventbob.acceptance`) — real-Docker Testcontainers
  acceptance tests, run against the real `EventBobBundle` / `EventBobConfig` production code
  (the abort scenarios via a test-only "broken" image built from the same production
  bootstrap code with a deliberately-conflicting or deliberately-failing lifecycle, never a
  reimplementation of it). **Partially closed:** shutdown-continues-after-one-holder's-error
  is proven on Spring but currently fails on Dropwizard
  (`DropwizardShutDownMicrolithAcceptanceTest.oneHoldersShutdownError_shutdownContinuesForRemainingHolders`)
  — the application and Docker's own stop mechanism were independently confirmed correct via a
  standalone, non-Testcontainers diagnostic, but the same mechanism driven through
  Testcontainers/JUnit produces no shutdown-log output for unresolved reasons. Tracked as a
  known follow-up, not yet closed.
- Given "Invoke a capability over HTTP" (Process Inbound Event), when checked for
  Dropwizard-realized acceptance proof, then it is proven by `InvertCapabilityAcceptanceTest`
  (`io.eventbob.acceptance`), covering known-capability, unknown-capability, and
  handler-failure cases in both frameworks. Closed.
- Given "Compose a capability hosted by another microlith" (Forward Event to Remote
  Capability), when checked for Dropwizard-realized acceptance proof, then the happy-path
  scenario (successful forward, response converted back) is proven by
  `EchoCapabilityAcceptanceTest` (`io.eventbob.acceptance`), run against a real Docker container
  per framework in which "echo" and "upper" run as two OS processes sharing one container's
  loopback interface (the only way to satisfy each `EchoApplication`'s hardcoded `localhost`
  remote-capability URI without changing it). **Closed:** this business use case's other two
  acceptance criteria (remote-microlith-returns-an-HTTP-error, network-failure) are now proven
  at acceptance level too, by `RemoteCapabilityFailureAcceptanceTest`
  (`io.eventbob.acceptance`, with a Dropwizard and a Spring subclass) — a real-Docker
  Testcontainers acceptance test that replaces "upper" with a non-EventBob decoy process
  (`io.eventbob.acceptance.decoy.upper`, a bare JDK `HttpServer`), since the real EventBob-based
  "upper" app can never itself produce a non-2xx HTTP status or a network failure
  (`EventBob#processEvent`'s `exceptionally()` always resolves normally into an error-shaped
  200 response). Covers fixed-404, fixed-500, and connection-refused decoy responses, each
  asserting HTTP 200 with the "lower" half of the combined response unaffected and the "upper"
  half carrying independent `errorType`/`errorMessage` substrings.
- Given "Have one hosted capability call another" (Dispatch Between Local Capabilities), when
  checked for Dropwizard-realized acceptance proof, then the happy-path local "lower" dispatch
  leg is proven by the same `EchoCapabilityAcceptanceTest`'s second `@Test` method, asserting on
  the local-dispatch half of the same combined-response request (see "Existing test coverage"
  below for why one test covers both use cases). **Closed:** this business use case's two
  acceptance criteria are now proven at acceptance and unit level. The sync-dispatch-timeout
  criterion is proven by `RemoteCapabilityFailureAcceptanceTest`'s
  `syncDispatchTimeoutExpires_wholeResponseIsErrorShaped` test, using the same decoy process
  configured to delay its response past `EchoService`'s 1000ms dispatch timeout — asserting the
  whole "echo" response (not just the "upper" half) resolves as a top-level error event, since
  the timeout is thrown directly out of `EchoService#processEcho`'s uncaught outer
  `dispatcher.send(...)` call rather than being caught and concatenated like the HTTP-error
  cases above. The async-dispatch-returns-a-future-immediately criterion is **not yet proven**
  against `Dispatcher#send` directly, despite this business use case's own "Code:" field
  naming `Dispatcher` as the mechanism: the only test exercising this shape, a new `EventBobTest`
  test with a `CountDownLatch`-blocked handler asserting the returned future is not done
  immediately after the call returns, exercises `EventBob#processEvent` (the inbound-HTTP entry
  point) — a related but distinct entry point, not `Dispatcher#send`'s bare async variant. Open
  gap, not yet closed.
- Given "Check that the microlith is alive" (Process Inbound Event), when checked for
  Dropwizard-realized acceptance proof, then it is proven by `HealthcheckAcceptanceTest`
  (`io.eventbob.acceptance`), covering payload-omitted and explicit-null-payload cases in both
  frameworks. Closed.

**Sequence diagram:** none new. The business-level sequence for each of the 5 use cases above
is realization-agnostic by design (location transparency and mutual exclusivity of
infrastructure libraries — see `architecture.md` §5): the flow does not change based on which
framework implements it, only the acceptance-test evidence proving it does. See the existing
sequence diagrams cited under their respective entries above:
[OperateMicrolith.mermaid](../diagrams/businessUseCases/OperateMicrolith.mermaid),
[InvokeCapabilityOverHttp.mermaid](../diagrams/businessUseCases/InvokeCapabilityOverHttp.mermaid),
[ComposeRemoteCapability.mermaid](../diagrams/businessUseCases/ComposeRemoteCapability.mermaid),
[DispatchBetweenLocalCapabilities.mermaid](../diagrams/businessUseCases/DispatchBetweenLocalCapabilities.mermaid),
[CheckMicrolithAlive.mermaid](../diagrams/businessUseCases/CheckMicrolithAlive.mermaid).

**Code:** N/A — this use case is about proof/coverage, not new production code.

**Existing test coverage:** Dropwizard-realized acceptance-test coverage now exists, via
real-Docker Testcontainers tests in the new `io.eventbob.acceptance` module, for all 5 use
cases: "Operate a microlith" (`BootstrapMicrolithAcceptanceTest`,
`ShutDownMicrolithAcceptanceTest`), "Invoke a capability over HTTP"
(`InvertCapabilityAcceptanceTest`), "Check that the microlith is alive"
(`HealthcheckAcceptanceTest`), and "Compose a capability hosted by another microlith" /
"Have one hosted capability call another" (`EchoCapabilityAcceptanceTest`) — each with a
Dropwizard and a Spring subclass sharing one abstract base test class, run against real
containers built from the already-packaged `io.eventbob.example.microlith.dw.echo` /
`.spring.echo` fat jars (or, for the bootstrap/shutdown abort/error scenarios, a test-only
"broken" image exercising the same production `EventBobBundle` / `EventBobConfig` code with a
deliberately-conflicting or deliberately-failing lifecycle; or, for `EchoCapabilityAcceptanceTest`,
a container also running the already-packaged `dw.upper` / `spring.upper` fat jar as a second OS
process sharing the same container's loopback interface). The Spring-only originals of
`InvertCapabilityAcceptanceTest`, `HealthcheckAcceptanceTest`, and `EchoCapabilityAcceptanceTest`
(previously in `io.eventbob.example.microlith.spring.echo`) were ported into
`io.eventbob.acceptance` and removed from their old location once their Testcontainers
equivalents were confirmed passing on real Docker (see the "Partially closed" / "Open, not
closed" notes above for the specific scenarios still outstanding).
