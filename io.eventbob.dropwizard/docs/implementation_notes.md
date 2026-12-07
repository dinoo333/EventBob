# io.eventbob.dropwizard — Implementation Notes

### 1 Frameworks used

- **Dropwizard (`io.dropwizard.core`)**: `EventBobBundle` is a `ConfiguredBundle`. It wires everything in
  `run(Configuration, Environment)`, registers `EventResource` with Jersey and its shutdown with
  `environment.lifecycle()`.
- **Jersey (JAX-RS)**: `EventResource` exposes `POST /events` with `@Consumes`/`@Produces(APPLICATION_JSON)` and returns
  a `CompletableFuture<EventDto>`, which Jersey suspends until the future completes.
- **Jackson (`com.fasterxml.jackson.databind`)**: used only in `EventDto` (`@JsonCreator`, `@JsonProperty`) and
  `HttpEventHandlerAdapter` (a bare `ObjectMapper`). No core class sees it.
- **WireMock**: stubs remote HTTP endpoints in `HttpEventHandlerAdapterTest`. Not present in production code.
- **SLF4J**: logging in `EventBobBundle`; Dropwizard provides the binding. Core logs through JUL. Its
  unlisted-interceptor warning appears in the process output, which
  `DropwizardBootstrapMicrolithAcceptanceTest#interceptorOnlyJarBesideCapabilityJar_startsAndWarnsForEveryInterceptor`
  asserts.

### 2 Coding patterns

- **No-capability check after loading**: `loadAllHandlers` loads the JARs first, then counts the names the JAR loader
  returned other than `healthcheck`. When that count is zero and no remote capability is supplied, it throws
  `IllegalStateException("No capabilities supplied: no capabilities JAR and no remote capability")`. It counts
  contributed capabilities, not supplied paths, because a JAR may contribute only interceptors. The Spring host runs the
  same check with the same message.

- **Built-in healthcheck through core**: `eventBob(...)` creates the JAR loader with
  `HandlerLoader.jarLoader(handlerJarPaths, AspectsConfiguration.empty(), Map.of("healthcheck", healthcheckHandler))`.
  The loader returns the healthcheck with the JAR capabilities, and core rejects a JAR that claims `healthcheck` with
  `Duplicate capability: healthcheck (built-in, <jar>)`. No aspects configuration is read yet, so nothing is
  intercepted.

- **Fail-fast duplicate detection across sources**: `loadAllHandlers` copies the JAR loader's map into a new `HashMap`
  and adds the remote capabilities. A remote name already present, `healthcheck` included, throws
  `IllegalStateException("Duplicate capability: <name> (remote capabilities)")`. `RemoteHandlerLoader` rejects a name
  repeated within the remote capability declarations. Dropwizard failures are rethrown unwrapped.

- **Single-use bundle that owns the JAR loader**: `eventBob(...)` stores the JAR loader in a field before loading and
  throws on a second call. On any failure it closes the loader, adding a close failure as suppressed, and rethrows.
  `run(...)` registers a `Managed` whose `stop()` closes `EventBob` first and the loader in a `finally`, so in-flight
  events complete before the JARs' class loaders close.

- **Boundary object (EventDto)**: `EventDto` is a record in `io.eventbob.dropwizard.adapter` that carries the Jackson
  annotations, so core `Event` stays framework-agnostic. Translation is `EventDto.fromEvent(Event)` and
  `eventDto.toEvent()`.

- **Location-transparent remote handler**: `HttpEventHandlerAdapter` implements `EventHandler` and performs a blocking
  HTTP POST inside `handle()`, which `EventBob` already runs on a virtual thread. `InterruptedException` restores the
  interrupt flag before it is rethrown as `EventHandlingException`.

### 3 Coding problems

- **`EventResource` uses a null-returning error callback**: `processEvent(event, (error, originalEvent) -> null)` makes
  EventBob fall back to `DefaultErrorEvent`, so an HTTP client receives 200 OK with an error event rather than a 4xx or
  5xx status. Status: open, known design gap.

- **No timeout on the `HttpClient`**: `httpClient()` sets only `HTTP_1_1`. A remote call can block indefinitely if the
  remote endpoint is unreachable. Status: open.

### 4 Release notes

- 2026-12-06 / dino: The JAR loader returns the built-in healthcheck: `eventBob(...)` passes it to
  `HandlerLoader.jarLoader(paths, AspectsConfiguration.empty(), builtIns)` and no longer seeds it. The no-capability
  check moved after loading and counts the capabilities the JARs contribute. A JAR may contribute only interceptors.

### 5 AI Invariants: correctness, precision, testability

- The no-capability check must count the names the JAR loader returned other than the built-ins, never the supplied
  paths: `EventBobBundleTest#shouldThrowWhenOnlyInterceptorJarsAndNoRemote` fails on a path count, and
  `#shouldAbortWhenBothSourcesAreNull` and `#shouldAbortWhenBothSourcesAreEmpty` fail if the built-ins are counted.
- `healthcheck` is a reserved capability name; a JAR or remote capability named `healthcheck` is a duplicate
  (`#shouldThrowWhenJarDeclaresHealthcheck`, `#shouldThrowWhenRemoteDeclaresHealthcheck`).
- Remote capabilities never reach the JAR loader, so no interceptor applies to them.
- `Managed.stop()` closes `EventBob` before the JAR loader; reversing the order would make lazy class loads of
  in-flight capabilities fail (`#stop_closesEventBobBeforeTheCapabilitiesJarLoader`).
