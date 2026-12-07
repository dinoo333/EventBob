# io.eventbob.spring — Implementation Notes

### 1 Frameworks used

- **Jackson (`com.fasterxml.jackson.databind`)**: Used only in `EventDto` (Jackson annotations `@JsonCreator`,
  `@JsonProperty`) and `HttpEventHandlerAdapter` (bare `ObjectMapper` for serialisation/deserialisation). Not present in
  any core or domain class — contained entirely within the infrastructure adapter layer.
- **WireMock**: Used in integration tests for `HttpEventHandlerAdapter` to stub remote HTTP endpoints. Not present in
  production code.
- **SLF4J**: Used for structured logging in `EventBobConfig` (`LoggerFactory.getLogger`). Concrete binding is provided
  by the consuming Spring Boot application.

### 2 Coding patterns

- **Library configuration with optional autowiring**: `EventBobConfig` is a `@Configuration` class with no
  `@SpringBootApplication`. Both constructor parameters (`List<Path> handlerJarPaths`,
  `List<RemoteCapability> remoteCapabilities`) are annotated `@Autowired(required = false)` and default to `List.of()`
  when absent. A concrete application supplies only the beans its deployment needs, but a capability must be supplied:
  after loading the JARs, `loadAllHandlers` counts the names the JAR loader returned other than `healthcheck` and throws
  `IllegalStateException("No capabilities supplied: no capabilities JAR and no remote capability")` when that count is
  zero and no remote capability is supplied. It counts contributed capabilities, not supplied paths, because a JAR may
  contribute only interceptors. The check sits outside the `Handler loading failed:` wrapping, so its message matches
  the Dropwizard host's and the exact `hasMessage` checks of `EventBobConfigTest#shouldAbortWhenBothSourcesAreNull`,
  `#shouldAbortWhenBothSourcesAreEmpty` and `#shouldThrowWhenOnlyInterceptorJarsAndNoRemote`.

- **Loader bean destroyed after EventBob**: `capabilitiesJarLoader(HealthcheckHandler)` is its own
  `@Bean(destroyMethod = "close")`. It passes the healthcheck to core as a built-in capability:
  `HandlerLoader.jarLoader(handlerJarPaths, AspectsConfiguration.empty(), Map.of("healthcheck", healthcheckHandler))`.
  The `@Bean(destroyMethod = "close") eventBob(HttpClient, HandlerLoader)` factory method takes the loader as a
  parameter, so Spring records the dependency and destroys EventBob first: in-flight events complete before the JARs'
  class loaders close. On a failed refresh Spring destroys the already-created loader bean.

- **Boundary object (EventDto)**: `EventDto` is a Java record in `io.eventbob.spring.adapter`. It carries `@JsonCreator`
  and `@JsonProperty` so the core `Event` class remains framework-agnostic. `null` parameters and metadata maps in the
  JSON are normalised to `Collections.emptyMap()` in the explicit canonical constructor. Translation is
  `EventDto.fromEvent(Event)` and `eventDto.toEvent()`.

- **Location-transparent remote handler**: `HttpEventHandlerAdapter` implements `EventHandler`. From `EventBob`'s
  perspective it is indistinguishable from a local handler. It performs a synchronous blocking HTTP POST inside
  `handle()`, which is already called on a virtual thread by `EventBob`. `InterruptedException` during the HTTP call
  restores the interrupt flag before re-throwing as `EventHandlingException`.

- **Fail-fast duplicate capability detection across sources**: the JAR loader returns the healthcheck with the JAR
  capabilities, and core rejects a JAR that claims `healthcheck` with
  `Duplicate capability: healthcheck (built-in, <jar>)`. `loadAllHandlers` copies that map into a new `HashMap` and adds
  the remote capabilities; a remote name already present, `healthcheck` included, throws
  `IllegalStateException("Duplicate capability: <name> (remote capabilities)")`. `wrapLoadFailure` wraps every load
  failure in `IllegalStateException("Handler loading failed:...")` with the original cause, which fails the context
  refresh and prevents application startup. "TODO: `healthcheck` is a hosted capability that no JAR contributes, so an
  aspect that matches `healthcheck` must apply its interceptors to the built-in healthcheck passed to the JAR loader as
  well."

### 3 Coding problems

- **`EventController` uses null error callback**: `eventBob.processEvent(event, (error, originalEvent) -> null)` passes
  a null-returning lambda as the error handler. EventBob falls back to `DefaultErrorEvent.create()` on any error. HTTP
  clients therefore always receive a 200 OK with an error event payload rather than an HTTP error status code. This may
  be surprising to HTTP clients expecting 4xx or 5xx responses for handler errors. Status: open, known design gap.

- **`HttpEventHandlerAdapter.objectMapper` is a private instance field**: Each `HttpEventHandlerAdapter` instance
  creates its own `ObjectMapper`. For the current number of remote capabilities this is harmless, but `ObjectMapper`
  creation is moderately expensive and the instances are not shared. Status: known minor inefficiency.

- **No timeout configured on `HttpClient` bean**: The default `HttpClient` bean in `EventBobConfig` specifies only
  `HTTP_1_1` version; no connect timeout or request timeout is set. Remote calls can block indefinitely if the remote
  endpoint is unreachable. Applications can override the bean to add timeouts. Status: open, requires application-level
  override.


### 4 Release notes

- 2026-12-06 / dino: `capabilitiesJarLoader(HealthcheckHandler)` passes the healthcheck to
  `HandlerLoader.jarLoader(paths, AspectsConfiguration.empty(), builtIns)`; `eventBob(HttpClient, HandlerLoader)` no
  longer seeds it. The no-capability check moved after loading and counts the capabilities the JARs contribute. A JAR
  may contribute only interceptors.
- 2026-12-04 / dino: `RemoteHandlerLoader#loadHandlers` throws `IllegalStateException("Duplicate capability: <name>
  (<uri1>, <uri2>)")` on a capability name repeated within the remote capability declarations, instead of keeping the
  last one.
- 2026-12-03 / dino: `EventBobConfig(List<Path>, List<RemoteCapability>)`; inline wiring removed. The capabilities JAR
  loader is its own bean, destroyed after the EventBob bean. `healthcheck` takes part in duplicate detection.
- 2026-03-24 / dino: Moved Dispatcher to call-time injection.
- 2026-02-18 / dino: Added `HttpEventHandlerAdapter`, `RemoteCapability`, `RemoteHandlerLoader`; remote capabilities
  registered in `EventBobConfig` alongside local handlers with duplicate detection.
- 2026-02-16 / dino: Added `EventDto` record with `@JsonCreator`/`@JsonProperty` to isolate Jackson annotations from
  core `Event`; added `EventController` with `CompletableFuture<EventDto>` return type.
- 2026-02-15 / dino: Initial module — `EventBobConfig`, `EventController`, `HealthcheckHandler`.

### 5 AI Invariants: correctness, precision, testability

- `HttpEventHandlerAdapter.handle()` is synchronous and blocking; it must only be called from within an `EventBob`
  handler invocation (i.e. on a virtual thread). Calling it on the Spring MVC request thread would block that thread.
- Duplicate capability names across the healthcheck, the JARs and the remote capabilities cause
  `IllegalStateException` at startup: the JAR loader detects those among the healthcheck and the JARs,
  `loadAllHandlers()` those of the remote capabilities. No partial registration occurs — the `EventBob` bean is not
  returned if any duplicate is found.
- `healthcheck` is a reserved capability name; a JAR capability or remote capability named `healthcheck` is a
  duplicate.
- The loader reaches `eventBob(...)` as a factory-method parameter. Calling `HandlerLoader.jarLoader(...)` inside
  `eventBob(...)` instead would leave the loader unmanaged and break the close order.
- `EventDto` normalises null maps to `Collections.emptyMap()` at record construction time; downstream `toEvent()` passes
  these directly to `Event.Builder.parameters()` and `Event.Builder.metadata()`, which accept empty maps without error.
