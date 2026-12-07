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

Structure per business use case: **Role → Business Use Case (+ value, linked to
`architecture.md`) → Acceptance Criteria → Sequence Diagram (code/test citations).**

> **Status:** Sequence diagrams (layer 4) are now built under `diagrams/businessUseCases/`,
> each with `alt`/`else` branches matching the acceptance criteria below one-for-one.

---

## As an Operator

### Operate a microlith as a running service

**Value:** so that a misconfigured microlith — one supplied neither a JAR that contributes a
capability nor a remote capability, one supplied a JAR that contributes neither a capability
nor an interceptor, one with duplicate capability names, or one with a capability that cannot
be loaded or created — fails fast at startup without accepting requests; capabilities become
available/unavailable without half-initialized state; and in-flight work is given the shutdown
grace period to complete when the microlith stops.

**System use cases:** [Bootstrap Microlith](../docs/architecture.md#use-case-bootstrap-microlith),
[Shut Down Microlith](../docs/architecture.md#use-case-shut-down-microlith) (top-level);
refined per-realization as Assemble Microlith / Shut Down Library in
[Dropwizard](../io.eventbob.dropwizard/docs/architecture.md#4-use-cases) and
[Spring](../io.eventbob.spring/docs/architecture.md#4-use-cases).

**Acceptance criteria:**
- Given handler sources are available, when the microlith starts, then all local and remote
  capabilities are registered, the healthcheck is registered unconditionally, and the server
  begins accepting requests.
- Given a hosted capability cannot be loaded or created, when the microlith starts, then
  startup aborts and the process exits without accepting requests.
- Given two handler sources declare the same capability name, when the microlith starts,
  then the conflict is detected before the router is built and startup aborts.
- Given the microlith is supplied no JAR that contributes a capability and no remote
  capability, when the microlith starts, then startup aborts and the process exits without
  accepting requests.
- Given a JAR supplied to the microlith contributes neither a capability nor an interceptor,
  when the microlith starts, then startup aborts and the process exits without accepting
  requests.
- Given a JAR supplied to the microlith contributes interceptors and no capability, when the
  microlith starts, then startup does not abort because that JAR contributes no capability.
- Given a running microlith, when it receives a stop signal, then in-flight handler
  executions are given the shutdown grace period to complete before the microlith stops.

**Sequence diagram:** [OperateMicrolith.mermaid](../diagrams/businessUseCases/OperateMicrolith.mermaid)

**Code:** `io.eventbob.core.HandlerLoader#jarLoader` and `io.eventbob.core.JarHandlerLoader`
(JAR loading; returns the built-in capabilities with the capabilities the JARs contribute;
aborts on a JAR that contributes neither a capability nor an interceptor, a capability that
cannot be loaded or created, or a duplicate capability across the JARs and the built-in
capabilities), `io.eventbob.core.EventBob` (build; `close` awaits in-flight executions),
`io.eventbob.dropwizard.EventBobBundle` / `io.eventbob.spring.EventBobConfig` (read the aspects
configuration before the JAR loader is created, and abort when it cannot be read; pass the
healthcheck to the JAR loader as a built-in capability; after loading, abort when the JARs
contribute no capability and no remote capability is supplied; source aggregation, duplicate
detection across sources; on stop, `EventBob` is closed before the JAR loader),
`io.eventbob.dropwizard.AspectsConfigurationReader` /
`io.eventbob.spring.AspectsConfigurationReader` (read and validate the aspects configuration
file).

**Existing test coverage:** `BootstrapMicrolithAcceptanceTest`, `ShutDownMicrolithAcceptanceTest`,
`InvertCapabilityAcceptanceTest` and `EchoCapabilityAcceptanceTest` (`io.eventbob.acceptance`)
are real-Docker Testcontainers acceptance tests, each run by a Dropwizard and a Spring subclass.
Their good images run the `io.eventbob.example.microlith.dw.echo` / `.spring.echo` microlith,
which hosts the echo and lower capabilities JARs. The abort and in-flight scenarios run a
test-only "broken" image with the same production `EventBobBundle` / `EventBobConfig` code; its
`BROKEN_MODE` environment variable selects the JARs it hosts, and the scenarios that need one
supply it an aspects configuration. Each abort scenario
asserts a non-zero exit code, the abort reason in the logs, and the absence of the host's
server-started log line.
- Handler sources available: `BootstrapMicrolithAcceptanceTest#normalStartup_acceptsRequests`
  (the healthcheck answers `true` and the server-started log line is present);
  `InvertCapabilityAcceptanceTest#knownCapability_returnsReversedPayload` (local capability);
  `EchoCapabilityAcceptanceTest#forwardsToRemoteUpperCapability_upperCasesPayload` (remote
  capability); `EventBobBundleTest#shouldLoadBothJarAndRemoteHandlers` and
  `EventBobConfigTest#shouldLoadBothJarAndRemoteHandlers` (a capability from a capabilities JAR
  and the healthcheck answer events).
- Capability cannot be loaded or created:
  `BootstrapMicrolithAcceptanceTest#capabilityCannotBeLoaded_abortsStartupWithoutAcceptingRequests`
  (the capability class needs a library absent at runtime) and
  `#capabilityCannotBeCreated_abortsStartupWithoutAcceptingRequests` (its constructor throws);
  `JarHandlerLoaderTest#loadHandlers_withUnloadableCapabilityClass_abortsBeforeAnyCapabilityIsCreated`,
  `#loadHandlers_whenConstructorThrows_abortsWithTheOriginalCause`,
  `#loadHandlers_whenStaticInitializerThrows_abortsWithTheOriginalCause`,
  `#loadHandlers_withoutNoArgConstructor_aborts`,
  `#loadHandlers_withCapabilityClassNotAnEventHandler_aborts`,
  `#loadHandlers_withEmptyCapabilitiesDeclaration_aborts`,
  `#loadHandlers_withBlankCapabilityName_abortsNamingJarAndClass`,
  `#loadHandlers_withMalformedJar_aborts`,
  `#loadHandlers_withUnparseableClassEntry_abortsNamingJarAndEntry`,
  `#loadHandlers_withMissingJar_throwsIoException` and
  `#loadHandlers_withNonReadableJar_throwsIoException`;
  `EventBobBundleTest#shouldThrowWhenCapabilityCannotBeCreated` and
  `EventBobConfigTest#shouldThrowWhenCapabilityCannotBeCreated`.
- Duplicate capability name:
  `BootstrapMicrolithAcceptanceTest#duplicateCapability_abortsStartupWithoutAcceptingRequests`
  (two paths to the same capabilities JAR);
  `JarHandlerLoaderTest#loadHandlers_withSameJarTwice_abortsBeforeAnyCapabilityIsCreated` and
  `#loadHandlers_withDuplicateAcrossJars_abortsBeforeAnyCapabilityIsCreated`;
  `EventBobBundleTest` and `EventBobConfigTest`, each
  `#shouldThrowOnDuplicateCapabilityAcrossJarAndRemote`,
  `#shouldThrowWhenJarDeclaresHealthcheck` and `#shouldThrowWhenRemoteDeclaresHealthcheck`.
- No JAR that contributes a capability and no remote capability supplied:
  `BootstrapMicrolithAcceptanceTest#noCapabilitiesSupplied_abortsStartupWithoutAcceptingRequests`;
  `EventBobBundleTest` and `EventBobConfigTest`, each `#shouldAbortWhenBothSourcesAreNull` and
  `#shouldAbortWhenBothSourcesAreEmpty` (no JAR supplied at all). Only JARs that contribute
  interceptors and no capability, with no remote capability:
  `BootstrapMicrolithAcceptanceTest#onlyInterceptorJars_abortsStartupWithoutAcceptingRequests`;
  `EventBobBundleTest` and `EventBobConfigTest`, each
  `#shouldThrowWhenOnlyInterceptorJarsAndNoRemote`.
- JAR contributes neither a capability nor an interceptor:
  `BootstrapMicrolithAcceptanceTest#capabilitiesJarContributesNoCapability_abortsStartupWithoutAcceptingRequests`
  (the JAR holds only a handler without a capability declaration);
  `JarHandlerLoaderTest#loadHandlers_withEmptyJar_aborts`,
  `#loadHandlers_withOnlyNonCapabilityClasses_aborts` and
  `#loadHandlers_withEmptyJarAfterCapabilityJar_abortsBeforeAnyCapabilityIsCreated`;
  `EventBobBundleTest#shouldThrowWhenJarContributesNeitherCapabilityNorInterceptor` and
  `EventBobConfigTest#shouldThrowWhenJarContributesNeitherCapabilityNorInterceptor` (an empty
  JAR aborts startup even with a remote capability supplied).
- JAR contributes interceptors and no capability:
  `BootstrapMicrolithAcceptanceTest#interceptorOnlyJarBesideCapabilityJar_startsAndWarnsForEveryInterceptor`
  (beside a capabilities JAR, the microlith starts and its capability answers an event);
  `EventBobBundleTest` and `EventBobConfigTest`, each
  `#shouldStartWithInterceptorOnlyJarBesideCapabilityJar`.
- Aspects configuration aborts: covered by the "Attach interceptors to capabilities by
  configuration" coverage.
- Stop signal: `ShutDownMicrolithAcceptanceTest#inFlightWork_completesWithinShutdownGracePeriod`
  (a request in flight when SIGTERM arrives returns its capability's result, and the process
  exits without being killed) and `#stopSignal_shutsDownCleanly` (the process exits on SIGTERM
  without being killed); `EventBobBundleTest#stop_closesEventBobBeforeTheCapabilitiesJarLoader`
  and `EventBobConfigTest#contextClose_closesEventBobBeforeTheCapabilitiesJarLoader` (a
  capability in flight when stop begins completes, loading a class from its capabilities JAR).

---

### Host capabilities that are self-contained in their capabilities JAR

**Value:** so that I can host capabilities by supplying their capabilities JAR alone: the host
application needs no code, framework setup, or configuration for them beyond the JAR's
location, and they use the dependencies they carry, not the host application's versions, while
other capabilities JARs do not see those dependencies.

**System use cases:** [Bootstrap Microlith](../docs/architecture.md#use-case-bootstrap-microlith)
(top-level), refined in core as
[Start Microlith](../io.eventbob.core/docs/architecture.md#use-case-start-microlith) (capabilities
JAR loading scenario). Realized as Assemble Microlith in
[Dropwizard](../io.eventbob.dropwizard/docs/architecture.md#4-use-cases) /
[Spring](../io.eventbob.spring/docs/architecture.md#4-use-cases).

**Acceptance criteria:**
- Given a capabilities JAR that integrates only through EventBob's contracts, when a microlith
  hosts it, then its capabilities are registered and process events without any code,
  framework setup, or configuration for them in the host application beyond the JAR's
  location.
- Given a capabilities JAR that carries its own dependencies, when a microlith hosts it
  alongside other capabilities JARs, then its capabilities use the dependencies it carries,
  even where the host application has other versions of them, and those dependencies are not
  visible to other hosted capabilities JARs.
- Given the same unmodified capabilities JAR, when it is hosted by a Dropwizard-based or by a
  Spring-based microlith, then its capabilities are registered and process events in both.

**Sequence diagram:** [HostSelfContainedCapabilities.mermaid](../diagrams/businessUseCases/HostSelfContainedCapabilities.mermaid)

**Code:** `io.eventbob.core.HandlerLoader#jarLoader` and `io.eventbob.core.JarHandlerLoader`
(one class loader per capabilities JAR; capability classes found and created from the JAR
alone), `io.eventbob.core.CapabilitiesJarClassLoader` (resolves classes and resources from its
JAR before the host classpath, and EventBob's contracts from the host),
`io.eventbob.core.ContextClassLoaderEventHandler` / `ContextClassLoaderDispatcher` (the JAR's
class loader is the thread context class loader while its capability handles an event),
`io.eventbob.dropwizard.EventBobBundle` / `io.eventbob.spring.EventBobConfig` (take capabilities
JAR locations only).

**Existing test coverage:** `InvertCapabilityAcceptanceTest` and `EchoCapabilityAcceptanceTest`
(`io.eventbob.acceptance`) are real-Docker Testcontainers acceptance tests, each run by a
Dropwizard and a Spring subclass. Their microliths name the echo, lower and upper capabilities
JARs only by location, and the microliths' own fat jars carry no capability class.
`JarHandlerLoaderTest` (`io.eventbob.core`) tests the capabilities JAR loader both hosts use.
- Integrates only through EventBob's contracts:
  `InvertCapabilityAcceptanceTest#knownCapability_returnsReversedPayload` and
  `EchoCapabilityAcceptanceTest#dispatchesToLocalLowerCapability_lowerCasesPayload`;
  `EventBobBundleTest#shouldLoadBothJarAndRemoteHandlers` and
  `EventBobConfigTest#shouldLoadBothJarAndRemoteHandlers` (the host is given only the JAR's
  path, and its capability answers an event);
  `JarHandlerLoaderTest#loadHandlers_withSeveralJarsAndCapabilities_registersEachCapability`.
- Carries its own dependencies:
  `JarHandlerLoaderTest#handle_resolvesEachJarsOwnLibraryCopyBeforeTheHosts` (two capabilities
  JARs each carry their own version of one library class and the host classpath holds a third;
  each capability uses its own JAR's version, and one JAR cannot load a class only the other
  carries); `#handle_afterLoad_loadsClassesAndReadsResourcesFromTheJar` (classes and resources
  the JAR carries stay usable while its capabilities handle events);
  `#contextClassLoader_isTheJarsDuringCreationAndHandleAndTheCallersOtherwise` (the JAR's class
  loader is the thread context class loader while its capability is created and handles events).
- Same JAR on Dropwizard and Spring: `DropwizardInvertCapabilityAcceptanceTest` and
  `SpringInvertCapabilityAcceptanceTest` (`#knownCapability_returnsReversedPayload`), and
  `DropwizardEchoCapabilityAcceptanceTest` and `SpringEchoCapabilityAcceptanceTest` (both
  methods); `support.Images` copies the same built capabilities JAR files into both hosts'
  images.

---

### Attach interceptors to capabilities by configuration

**Value:** so that I can make interceptors available by supplying their JAR alone, and choose
which hosted capabilities they apply to, and in which order, through the aspects configuration.
Once an aspects configuration is supplied, editing it alone changes that choice at the next
startup, with no change to Java code, to any JAR, or to the host application. Interceptors
apply to a hosted capability whether its event arrives over HTTP or is dispatched to it by
another hosted capability, so its interceptors do not depend on where its caller runs.
Forwarding an event to a remote capability applies none of them. Interceptors use the
dependencies their JAR carries, isolated from those of other JARs. Startup fails fast without
accepting requests when the aspects configuration cannot be read, is malformed, or has an
invalid capability-name pattern; when two interceptors share an interceptor name; when an
aspect lists an unknown interceptor name or lists one twice; or when an interceptor cannot be
loaded or created. An interceptor that no aspect lists is reported.

**System use cases:** [Bootstrap Microlith](../docs/architecture.md#use-case-bootstrap-microlith),
[Process Inbound Event](../docs/architecture.md#use-case-process-inbound-event),
[Dispatch Between Local Capabilities](../docs/architecture.md#use-case-dispatch-between-local-capabilities),
[Forward Event to Remote Capability](../docs/architecture.md#use-case-forward-event-to-remote-capability)
(top-level).

**Acceptance criteria:**
- Given a microlith supplied a JAR that contributes interceptors, when the microlith starts,
  then each of those interceptors is available to the aspects configuration under its
  interceptor name, without any code, framework setup, or configuration for it in the host
  application beyond the JAR's location.
- Given a JAR that contributes interceptors and carries its own dependencies, when a microlith
  hosts it alongside other JARs, then its interceptors use the dependencies it carries, even
  where the host application or another JAR has other versions of them; its dependencies are
  not visible to the capabilities and interceptors of other JARs, and theirs are not visible
  to its interceptors.
- Given a capability the microlith hosts, when it is invoked by an event received over HTTP or
  dispatched to it by another hosted capability, then the interceptors that apply to that
  invocation are exactly those listed by the first aspect, in declared order, whose
  capability-name pattern matches the capability's whole name; when no aspect's
  capability-name pattern matches its whole name, no interceptor applies to that invocation.
  Only the interceptors that apply to that invocation act on it.
- Given a remote capability, when the microlith forwards an event to it, then no interceptor of
  the forwarding microlith acts on the forwarded event or on its result, whether or not an
  aspect's capability-name pattern matches the remote capability's name.
- Given a microlith whose aspects configuration was edited and nothing else was changed (no
  Java code, no JAR, and no host application), when the microlith starts, then the
  interceptors that apply to each invocation of a hosted capability are those listed by the
  first aspect, in declared order, of the edited aspects configuration whose capability-name
  pattern matches the capability's whole name.
- Given a capability the microlith hosts, and the first aspect, in declared order, whose
  capability-name pattern matches its whole name lists interceptors, when the capability is
  invoked, then those interceptors act on the invocation in listed order: the first listed acts
  first on the event and last on the result, and each acts on the result as it reaches it. If
  one of them ends the invocation without passing the event on, neither the interceptors listed
  after it nor the capability acts on that invocation, and the result it returns is the result
  that the interceptors listed before it act on, as it reaches each of them. If one of them
  fails while acting on the event, neither the interceptors listed after it nor the capability
  acts on that invocation.
- Given interceptors that act on an invocation of a hosted capability, when the capability acts
  on it, then the capability's result, a success or a failure, is the result those interceptors
  act on, as it reaches each of them.
- Given interceptors that act on an invocation of a hosted capability, when one of them fails,
  then that failure is treated as a capability failure would be: it is the result that the
  interceptors listed before it act on, as it reaches each of them.
- Given interceptors that act on an invocation of a hosted capability, when one of them replaces
  the result it acts on, a failure or a success, then the replacement is the result that the
  interceptors listed before it act on, as it reaches each of them, and the caller receives the
  result as the intercepted capability returns it.
- Given a microlith supplied no aspects configuration, when the microlith starts, then startup
  does not abort because no aspects configuration is supplied, and the microlith behaves as if
  supplied an aspects configuration with no aspect.
- Given an aspects configuration that cannot be read, is malformed, or has an invalid
  capability-name pattern, when the microlith starts, then startup aborts with a message
  stating the reason, and the process exits without accepting requests.
- Given two contributed interceptors have the same interceptor name, when the microlith starts,
  then startup aborts with a message naming that interceptor name, and the process exits
  without accepting requests.
- Given an aspect lists an interceptor name that no supplied JAR contributes, when the
  microlith starts, then startup aborts with a message naming that interceptor name, and the
  process exits without accepting requests.
- Given an aspect lists the same interceptor name twice, when the microlith starts, then
  startup aborts with a message naming that interceptor name, and the process exits without
  accepting requests.
- Given a supplied JAR contributes an interceptor that cannot be loaded or created, when the
  microlith starts, then startup aborts with a message stating the reason, and the process
  exits without accepting requests.
- Given a supplied JAR contributes an interceptor that no aspect lists, when the microlith
  starts, then a warning naming its interceptor name is reported, and startup does not abort
  because no aspect lists it.
- Given the same unmodified JARs and the same aspects configuration, when they are hosted by a
  Dropwizard-based or by a Spring-based microlith, then each criterion above holds in both.

**Sequence diagram:** [AttachInterceptorsByConfiguration.mermaid](../diagrams/businessUseCases/AttachInterceptorsByConfiguration.mermaid)

**Code:** `io.eventbob.core.HandlerLoader#jarLoader` and `io.eventbob.core.JarHandlerLoader`
(interceptor loading: finds and creates the interceptors each JAR contributes, with that JAR's
own class loader; aborts on a duplicate interceptor name, an interceptor that cannot be
loaded or created, or an aspect that lists an unknown or a repeated interceptor name; wraps each
hosted capability, built-in capabilities included, with the interceptors of its aspect; warns of
each interceptor no aspect lists), `io.eventbob.core.AspectsConfiguration` (the aspects, first
whole-name match, invalid-pattern and repeated-name checks), `io.eventbob.core.InterceptedCapability`
(applies the interceptors in listed order on the event and in reverse on the result),
`io.eventbob.core.CapabilitiesJarClassLoader` (resolves classes from its JAR before the host
classpath, and EventBob's contracts from the host), `io.eventbob.core.Interceptor` and
`io.eventbob.core.InterceptorName` (the contract an interceptor implements and the annotation
that declares its interceptor name),
`io.eventbob.dropwizard.AspectsConfigurationReader` /
`io.eventbob.spring.AspectsConfigurationReader` (read the aspects configuration file once at
startup; abort when it cannot be read or is malformed),
`io.eventbob.dropwizard.EventBobBundle` (the third constructor argument is the aspects
configuration location) / `io.eventbob.spring.EventBobConfig` (the `eventbob.aspects.location`
property, or the `EVENTBOB_ASPECTS_LOCATION` environment variable; no location means no
aspect).

**Existing test coverage:** `JarHandlerLoaderTest` (`io.eventbob.core`) tests the JAR loader
both hosts use. `EventBobBundleTest` (`io.eventbob.dropwizard`) and `EventBobConfigTest`
(`io.eventbob.spring`) build each host's microlith from compiled JARs and an aspects
configuration file; `AspectsConfigurationReaderTest` in each host tests its reader.
`BootstrapMicrolithAcceptanceTest` and `InterceptCapabilityAcceptanceTest`
(`io.eventbob.acceptance`) are real-Docker Testcontainers acceptance tests, each run by a
Dropwizard and a Spring subclass (`DropwizardBootstrapMicrolithAcceptanceTest` /
`SpringBootstrapMicrolithAcceptanceTest`, `DropwizardInterceptCapabilityAcceptanceTest` /
`SpringInterceptCapabilityAcceptanceTest`). Their scenarios run the test-only "broken" image of
each host, which hosts the JARs its `BROKEN_MODE` environment variable selects and reads the
aspects configuration the scenario copies into the container. Each abort scenario asserts a
non-zero exit code, the abort reason in the logs, and the absence of the host's server-started
log line. In the list below, each host test is cited as `EventBobBundleTest` and
`EventBobConfigTest` with one method name, and each acceptance test runs in both subclasses.
- Interceptors available under their interceptor names:
  `EventBobBundleTest` and `EventBobConfigTest`, each
  `#shouldInterceptHostedCapabilityMatchedByAspect` (an interceptor from a compiled interceptor
  JAR acts on a hosted capability from another JAR); `InterceptCapabilityAcceptanceTest#interceptorsActInListedOrderOverHttp`
  (the interceptors of the `probe-interceptors` JAR act on a capability of the `probe` JAR over
  HTTP, with no code in the host application beyond the JAR locations).
- Carries its own dependencies:
  `JarHandlerLoaderTest#loadHandlers_interceptorUsesItsOwnLibraryVersion` (an interceptor JAR, a
  capabilities JAR and the host classpath each carry their own version of one library class;
  the interceptor uses its own JAR's version);
  `#loadHandlers_interceptorAndCapabilityJarsDoNotSeeEachOthersClasses` (an interceptor cannot
  load a class only a capabilities JAR carries, and that JAR's capability cannot load a class
  only the interceptor's JAR carries) and `#loadHandlers_interceptorJarsDoNotSeeEachOthersClasses`
  (two interceptor JARs cannot load each other's classes). Both hosts load JARs through this
  same loader, and `support.Images` copies the same built interceptor JAR files into both hosts'
  broken images.
- Selection by the first aspect whose pattern matches the whole name:
  `EventBobBundleTest` and `EventBobConfigTest`, each
  `#shouldInterceptHostedCapabilityMatchedByAspect` and `#shouldNotApplyInterceptorsOfAnotherAspect`
  (the other aspect's interceptor is active on its own capability and does not act on this one);
  `InterceptCapabilityAcceptanceTest#interceptorsActOnDispatchedInvocation` (a capability invoked
  by another hosted capability is intercepted), `#firstWholeNameMatchingAspectApplies` (a pattern
  matching only part of the name does not apply; the first of two matching aspects applies) and
  `#interceptorOfAnotherAspectDoesNotAct`; `JarHandlerLoaderTest#loadHandlers_withAspectListingNoInterceptor_registersHandlerUnchanged`
  (an aspect listing no interceptor shadows a later matching aspect, and its capability is
  registered unchanged); `AspectsConfigurationReaderTest#readsAspectsInDeclaredOrder` and
  `#emptyAspectListIsNoAspect` (in each host).
- Remote capability never intercepted:
  `EventBobBundleTest` and `EventBobConfigTest`, each
  `#shouldNotInterceptRemoteCapabilityMatchedByAspect` (an aspect matches both a remote
  capability served by WireMock and a local capability; the remote result is WireMock's payload
  unchanged, WireMock received exactly one request with the target and payload unchanged, and the
  local capability's result is marked by the interceptor).
- Edited aspects configuration applies at the next startup:
  `EventBobBundleTest` and `EventBobConfigTest`, each `#shouldApplyEditedAspectsConfigurationAtNextStart`
  (the file is rewritten between two builds; the running instance keeps the old aspects and the
  next build applies the new ones);
  `InterceptCapabilityAcceptanceTest#editedAspectsConfigurationAppliesAtNextStart` (an edit in
  the running container has no effect; after the same container is restarted, it applies).
- Order, ending an invocation, failing on the event:
  `InterceptCapabilityAcceptanceTest#interceptorsActInListedOrderOverHttp` (the result nests in
  listed order, and the logs show event, event, capability, then the results in reverse),
  `#endingInterceptorStopsCapability` and `#interceptorFailingOnEventStopsCapability` (each puts
  an interceptor before and one after the ending or failing interceptor; the one after and the
  capability do not act); `EventBobBundleTest` and `EventBobConfigTest`, each
  `#shouldInterceptHostedCapabilityMatchedByAspect` (host order).
- The capability's result, a success or a failure, reaches the interceptors:
  `InterceptCapabilityAcceptanceTest#interceptorsActInListedOrderOverHttp` (a success) and
  `#capabilityFailureReachesInterceptors` (a failing capability's failure reaches the
  interceptors listed before it).
- An interceptor's failure acts as a capability failure would:
  `InterceptCapabilityAcceptanceTest#interceptorFailingOnResultReturnsErrorEvent` (the caller
  receives an error event, and the interceptor listed before the failing one acts on the
  failure); `#syncDispatchToFailingInterceptedCapabilityReturnsErrorEvent` (a capability that
  dispatches synchronously to an intercepted capability with a failing interceptor has the error
  callback applied).
- An interceptor replaces the result:
  `InterceptCapabilityAcceptanceTest#capabilityFailureReachesInterceptors` (a failure replaced by
  a success reaches the interceptor listed before it and the caller) and
  `#interceptorFailingOnResultReturnsErrorEvent` (a success replaced by a failure).
- No aspects configuration supplied:
  `EventBobBundleTest` and `EventBobConfigTest`, each `#shouldStartWithoutAspectsConfiguration`
  (no or a blank location; the microlith starts without an aspect);
  `AspectsConfigurationReaderTest#emptyAspectListIsNoAspect` (in each host);
  `InterceptCapabilityAcceptanceTest#noAspectsConfigurationWarnsForEveryInterceptor` (the
  microlith starts and every interceptor is warned of).
- Aspects configuration cannot be read, is malformed, or has an invalid capability-name pattern:
  `AspectsConfigurationReaderTest` (in each host) `#missingFileCannotBeRead`,
  `#directoryCannotBeRead`, `#emptyDocumentIsMalformed`, `#nullDocumentIsMalformed`,
  `#missingKeyIsMalformed`, `#unknownKeyIsMalformed`, `#duplicateKeyIsMalformed`,
  `#secondDocumentIsMalformed`, `#nullAspectIsMalformed`, `#nullInterceptorNameIsMalformed`,
  `#nullAspectsIsMalformed`, `#nullPatternIsMalformed`, `#nullInterceptorNamesIsMalformed`,
  `#nonTextScalarIsMalformed` and `#invalidPatternReportsAspect`; `EventBobBundleTest` and
  `EventBobConfigTest`, each `#shouldThrowWhenAspectsConfigurationCannotBeRead`,
  `#shouldThrowWhenAspectsConfigurationIsMalformed` and
  `#shouldThrowWhenAspectsConfigurationHasInvalidPattern`;
  `BootstrapMicrolithAcceptanceTest#unreadableAspectsConfiguration_abortsStartup`,
  `#malformedAspectsConfiguration_abortsStartup` and `#invalidCapabilityNamePattern_abortsStartup`.
- Two interceptors share an interceptor name:
  `DropwizardBootstrapMicrolithAcceptanceTest` and `SpringBootstrapMicrolithAcceptanceTest`
  (`#duplicateInterceptorName_abortsStartup`; a JAR that contributes only interceptors and a copy of it; the
  logged reason names the interceptor name and both JARs);
  `JarHandlerLoaderTest#loadHandlers_withDuplicateInterceptorName_throws` (the message names the
  interceptor name and both JARs, for a duplicate within one JAR and across two JARs).
- An aspect lists an unknown interceptor name:
  `JarHandlerLoaderTest#loadHandlers_withAspectListingUnknownInterceptorName_throws`;
  `EventBobBundleTest` and `EventBobConfigTest`, each `#shouldThrowWhenAspectListsUnknownInterceptorName`;
  `BootstrapMicrolithAcceptanceTest#unknownInterceptorName_abortsStartup`.
- An aspect lists an interceptor name twice:
  `AspectsConfigurationTest#rejectsNameListedTwiceInOneAspect` (`io.eventbob.core`);
  `EventBobBundleTest` and `EventBobConfigTest`, each `#shouldThrowWhenAspectListsInterceptorNameTwice`;
  `BootstrapMicrolithAcceptanceTest#interceptorNameListedTwice_abortsStartup`.
- Interceptor cannot be loaded or created:
  `DropwizardBootstrapMicrolithAcceptanceTest` and `SpringBootstrapMicrolithAcceptanceTest`
  (`#interceptorFailingAtCreation_abortsStartup`, its constructor throws, and
  `#unloadableInterceptor_abortsStartup`, its class needs a class absent at runtime);
  `JarHandlerLoaderTest#loadHandlers_withUnloadableInterceptor_throws`,
  `#loadHandlers_withInterceptorFailingAtCreation_throws`,
  `#loadHandlers_withInterceptorFailingInStaticInitializer_throws`,
  `#loadHandlers_withUnlistedInterceptorFailingAtCreation_throws`,
  `#loadHandlers_withClassNotImplementingInterceptor_throws`,
  `#loadHandlers_withInterceptorWithoutName_throws`,
  `#loadHandlers_withBlankInterceptorName_throws` and
  `#loadHandlers_withClassDeclaringCapabilityAndInterceptor_throws`.
- Interceptor that no aspect lists:
  `DropwizardBootstrapMicrolithAcceptanceTest` and `SpringBootstrapMicrolithAcceptanceTest`
  (`#interceptorOnlyJarBesideCapabilityJar_startsAndWarnsForEveryInterceptor`; the microlith
  starts, its capability answers an event, and the logs name each interceptor);
  `InterceptCapabilityAcceptanceTest#noAspectsConfigurationWarnsForEveryInterceptor` (all six
  interceptors of the `probe-interceptors` JAR are warned of);
  `JarHandlerLoaderTest#loadHandlers_withUnlistedInterceptor_logsWarningNamingIt` (exactly one
  warning, naming the unlisted interceptor and its JAR, and none for the listed one).
- Same behavior in both hosts: every `InterceptCapabilityAcceptanceTest` and
  `BootstrapMicrolithAcceptanceTest` method above runs in a Dropwizard and a Spring subclass
  against images that receive the same built JAR files; the host tests, the readers and their
  tests are the same in both hosts; both hosts load JARs through the same core loader.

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
  the intercepted capability and its result is returned.
- Given an unknown capability, when an event is posted, then the error callback is applied
  and an error event is returned (HTTP 200 with an error-shaped payload — confirmed
  intended, not a gap).
- Given an intercepted capability fails, when processing the event, then the error callback is
  applied and the error event is returned.

**Sequence diagram:** [InvokeCapabilityOverHttp.mermaid](../diagrams/businessUseCases/InvokeCapabilityOverHttp.mermaid)

**Code:** `io.eventbob.core.EventBob#processEvent`, `io.eventbob.dropwizard.EventResource` /
`io.eventbob.spring` inbound controller, `EventDto`; the intercepted capability it routes to:
`io.eventbob.core.InterceptedCapability` (the interception chain), created by
`io.eventbob.core.HandlerLoader#jarLoader` for each hosted capability.

**Existing test coverage:** `EventBobTest` (`io.eventbob.core`, handler-level unit tests).
`InvertCapabilityAcceptanceTest` (`io.eventbob.acceptance`, with a Dropwizard and a Spring
subclass) — real-Docker Testcontainers acceptance test against the "invert" capability,
covering known-capability, unknown-capability, and handler-failure cases, against real
container images in which the `io.eventbob.example.microlith.dw.echo` / `.spring.echo`
microlith hosts the echo and lower capabilities JARs. When the capability has interceptors,
`InterceptCapabilityAcceptanceTest#interceptorsActInListedOrderOverHttp` (the result the caller
receives is the capability's result as the interceptors return it),
`#capabilityFailureReachesInterceptors` and `#interceptorFailingOnResultReturnsErrorEvent` (the
error event the caller receives when an interceptor fails) cover the intercepted-result and
intercepted-failure cases, and `EventBobBundleTest` and `EventBobConfigTest`, each
`#shouldInterceptHostedCapabilityMatchedByAspect`, cover them in the hosts. See "As a
Developer" below.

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
runs as a real second OS process (the `upper` microlith, hosting the upper capabilities JAR)
sharing one container with "echo", not a stub — the only way to satisfy each
`EchoApplication`'s hardcoded `localhost` remote-capability URI without changing it. See "As a
Developer" below.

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
  handling failure on timeout or interruption; when the called intercepted capability fails,
  the error callback is applied and the error event is returned.

**Sequence diagram:** [DispatchBetweenLocalCapabilities.mermaid](../diagrams/businessUseCases/DispatchBetweenLocalCapabilities.mermaid)

**Code:** `io.eventbob.core.Dispatcher` (`send` async/sync variants), `io.eventbob.core.EventBob`
(dispatcher exposure); `io.eventbob.core.InterceptedCapability` (the interception chain applied to
the called capability, as for an event received over HTTP).

**Existing test coverage:** `EventBobTest` (`io.eventbob.core`, handler-level unit tests),
including `#syncDispatchToFailingHandler_appliesErrorCallbackAndReturnsErrorEvent` for the
failure branch of synchronous dispatch: through the router, a hosted capability dispatches
synchronously to another that fails and has no interceptor; the error callback receives the
failure as its cause, and the calling capability receives the callback's error event.
`DispatcherTest#sendWithTimeoutThrowsEventHandlingExceptionOnTimeout` and
`#sendWithTimeoutRestoresInterruptFlagOnInterruptedException` (`io.eventbob.core`) cover the
timeout and interruption branches against a stub dispatcher.
`InterceptCapabilityAcceptanceTest#interceptorsActOnDispatchedInvocation` and
`#syncDispatchToFailingInterceptedCapabilityReturnsErrorEvent` (`io.eventbob.acceptance`, with a
Dropwizard and a Spring subclass) cover the intercepted capability: a hosted capability
dispatches to another that has interceptors, and, for the failure branch, synchronously to one
whose interceptor fails, so that the error callback is applied and the calling capability
receives its error event.
`EchoCapabilityAcceptanceTest` (`io.eventbob.acceptance`, with a Dropwizard and a
Spring subclass) — see "Compose a capability hosted by another microlith" above; the same test
exercises this use case's local "lower" dispatch as part of the same real code path. See "As a
Developer" below.

---

## As a Monitoring System / Load Balancer

### Check that the microlith is alive

**Value:** so that I can determine whether the microlith is available.

**System use cases:** [Process Inbound Event](../docs/architecture.md#use-case-process-inbound-event)
against the unconditional "healthcheck" capability, whose name no JAR or remote capability may
claim, realized as the "Provide Healthcheck" interactor documented under
[Dropwizard](../io.eventbob.dropwizard/docs/architecture.md#border-dropwizard-infrastructure-library) /
[Spring](../io.eventbob.spring/docs/architecture.md#border-spring-infrastructure-library).

**Acceptance criteria:**
- Given the microlith is running, when a healthcheck event is posted (payload omitted or
  explicit null), then the response payload is what the intercepted healthcheck capability
  returns; the healthcheck capability itself returns `true` (live-verified in the top-level
  README's Dropwizard walkthrough).

**Sequence diagram:** [CheckMicrolithAlive.mermaid](../diagrams/businessUseCases/CheckMicrolithAlive.mermaid)

**Code:** `io.eventbob.dropwizard.handlers.HealthcheckHandler` /
`io.eventbob.spring.handlers.HealthcheckHandler`, which each host passes to
`io.eventbob.core.HandlerLoader#jarLoader` as a built-in capability, so that the loader
wraps it in the interception chain (`io.eventbob.core.InterceptedCapability`) like any hosted
capability.

**Existing test coverage:** `HealthcheckHandlerTest` (both `io.eventbob.dropwizard` and
`io.eventbob.spring`, handler-level unit tests). `HealthcheckAcceptanceTest`
(`io.eventbob.acceptance`, with a Dropwizard and a Spring subclass) — real-Docker
Testcontainers acceptance test against a running echo microlith container of each realization,
covering both payload-omitted and explicit-null-payload cases per the acceptance criteria
above. The intercepted healthcheck is covered by
`InterceptCapabilityAcceptanceTest#healthcheckIsIntercepted` (`io.eventbob.acceptance`, with a
Dropwizard and a Spring subclass; an interceptor wraps the healthcheck's result) and by
`EventBobBundleTest` and `EventBobConfigTest`, each `#shouldInterceptHealthcheck`. See "As a
Developer" below.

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
  Dropwizard-realized acceptance proof, then normal startup and
  duplicate-capability-detection are proven, in both frameworks, by
  `BootstrapMicrolithAcceptanceTest` (`io.eventbob.acceptance`) — a real-Docker Testcontainers
  acceptance test, run against the real `EventBobBundle` / `EventBobConfig` production code
  (the duplicate scenario via a test-only "broken" image built from the same production
  bootstrap code and given two paths to the same capabilities JAR, never a reimplementation of
  it).
- Given "Invoke a capability over HTTP" (Process Inbound Event), when checked for
  Dropwizard-realized acceptance proof, then it is proven by `InvertCapabilityAcceptanceTest`
  (`io.eventbob.acceptance`), covering the known-capability, unknown-capability, and
  "intercepted capability fails" cases in both frameworks; in every case, no capability has an
  interceptor. Closed.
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
  below for why one test covers both use cases). Of this business use case's two acceptance
  criteria, the success and timeout branches of the synchronous-dispatch criterion are proven
  at acceptance level; the rest is proven at unit level. The timeout branch is proven by
  `RemoteCapabilityFailureAcceptanceTest`'s
  `syncDispatchTimeoutExpires_wholeResponseIsErrorShaped` test, using the same decoy process
  configured to delay its response past `EchoService`'s 1000ms dispatch timeout — asserting the
  whole "echo" response (not just the "upper" half) resolves as a top-level error event, since
  the timeout is thrown directly out of `EchoService#processEcho`'s uncaught outer
  `dispatcher.send(...)` call rather than being caught and concatenated like the HTTP-error
  cases above. The branch where the called intercepted capability fails is proven by
  `EventBobTest#syncDispatchToFailingHandler_appliesErrorCallbackAndReturnsErrorEvent`, where
  the failing capability has no interceptor. The async-dispatch-returns-a-future-immediately
  criterion is proven at unit level by
  `EventBobTest#processEventReturnsImmediatelyWithoutWaitingForHandlerToComplete`, exercising
  the real `EventBob#processEvent` with a `CountDownLatch`-blocked handler and asserting the
  returned future is not done immediately after the call returns.
- Given "Check that the microlith is alive" (Process Inbound Event), when checked for
  Dropwizard-realized acceptance proof, then it is proven by `HealthcheckAcceptanceTest`
  (`io.eventbob.acceptance`), covering payload-omitted and explicit-null-payload cases in both
  frameworks; in both cases, the healthcheck capability has no interceptor. Closed.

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

**Existing test coverage:** Real-Docker Testcontainers acceptance tests in
`io.eventbob.acceptance` cover all 5 use cases: "Operate a microlith"
(`BootstrapMicrolithAcceptanceTest`, `ShutDownMicrolithAcceptanceTest`), "Invoke a capability
over HTTP" (`InvertCapabilityAcceptanceTest`), "Check that the microlith is alive"
(`HealthcheckAcceptanceTest`), and "Compose a capability hosted by another microlith" / "Have
one hosted capability call another" (`EchoCapabilityAcceptanceTest`,
`RemoteCapabilityFailureAcceptanceTest`). Each has a Dropwizard and a Spring subclass sharing
one abstract base test class. Both subclasses run images that receive the same built
JAR files under `/capabilities/`: the `io.eventbob.example.microlith.dw.echo` /
`.spring.echo` microlith hosting the echo and lower capabilities JARs; for the bootstrap abort
and in-flight shutdown scenarios, a test-only "broken" image running the same production
`EventBobBundle` / `EventBobConfig` code with the JARs each scenario selects; for
`EchoCapabilityAcceptanceTest`, also the `dw.upper` / `spring.upper` microlith hosting the upper
capabilities JAR as a second OS process sharing the same container's loopback interface; for
`RemoteCapabilityFailureAcceptanceTest`, the `io.eventbob.acceptance.decoy.upper` process in
its place.
