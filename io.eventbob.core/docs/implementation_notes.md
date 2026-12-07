# io.eventbob.core — Implementation Notes

### 1 Frameworks used

No external frameworks. Zero runtime dependencies. JUL (`java.util.logging`) logs loader diagnostics: each loaded
capability or interceptor class and its JAR at `INFO`, and each interceptor that no aspect lists at `WARNING`. JUL is
part of the JDK, so core needs no logging library.

### 2 Coding patterns

- **Immutable value object with copy builder**: `Event` uses a private constructor that accepts a `Builder`, copies all
  mutable fields defensively via `Collections.unmodifiableMap(new LinkedHashMap<>(...))`, and exposes `toBuilder()` for
  copy-on-write modification. `payload` is `Object` rather than a constrained type; serialisation concerns are deferred
  to infrastructure boundaries.

- **Virtual-thread executor**: `EventBob` creates `Executors.newVirtualThreadPerTaskExecutor()` at construction time.
  All handler invocations run on virtual threads, providing high concurrency without explicit pool tuning. Errors are
  caught via `CompletableFuture.exceptionally()` and converted to error events. `InterceptedCapability` runs inside
  this conversion, so its interceptors see a capability's failure as thrown, and a failure an interceptor throws
  reaches the same conversion as a capability's failure.

- **Blocking close with interrupt preservation**: `EventBob.close()` calls `shutdown()` then
  `awaitTermination(30, TimeUnit.SECONDS)`. `InterruptedException` restores the interrupt flag via
  `Thread.currentThread().interrupt()` before returning. This ensures caller interrupt semantics are not swallowed and
  that hosts close the JARs' class loaders only after all in-flight threads have exited.

- **Default method as synchronous wrapper**: `Dispatcher.send(Event, BiFunction, long)` is a default interface method
  that wraps the async `send(Event, BiFunction)`. Each of the three checked exception types (`InterruptedException`,
  `ExecutionException`, `TimeoutException`) is handled distinctly: interrupt restores the flag, execution exception
  unwraps the cause to avoid double-wrapping, timeout carries a timeout-specific message. No catch-all `Exception` block
  is used. Through the router, a failure of the called handler, including one thrown inside `InterceptedCapability`,
  applies the error callback and returns the error event, because `processEvent` converts it in `exceptionally()`.
  A handling failure is raised on timeout, on interruption, or when the future completes exceptionally, as when the
  error callback itself throws.
  `EventBobTest#syncDispatchToFailingHandler_appliesErrorCallbackAndReturnsErrorEvent` and
  `#syncDispatchWhenErrorCallbackThrows_raisesHandlingFailure` exercise the router path;
  `DispatcherTest#sendWithTimeoutHandlesEventHandlingExceptionFromHandler` and
  `#sendWithTimeoutUnwrapsCauseFromExecutionException` use stub dispatchers.

- **Interceptor chain as nested steps with a single-use continuation**: `InterceptedCapability` (package-private)
  calls interceptor i with a fresh `Interceptor.Next` whose `proceed()` calls step i+1, the last step being the
  capability. Per-invocation state lives in that `Next` and an `Invocation` record, so one instance serves concurrent
  invocations. One `AtomicBoolean` per `Next` guards it: `proceed()` uses `getAndSet(true)` and throws
  `IllegalStateException` naming the interceptor on a second call; a `finally` around `intercept` sets it, so a call
  after `intercept` returned or threw fails the same way. `proceed()` saves the current thread's context class loader,
  not the one `intercept` started with, so restoring stays correct when an interceptor proceeds on another thread.
  There is no `catch`. `InterceptedCapabilityTest#proceedOnAnotherThreadRestoresThatThreadsClassLoader` and
  `#racingProceedCallsRunTheNextStepOnce` pin the cross-thread restore and the guard under a race.

- **Aspect selection returns `Optional<List<String>>`**: `AspectsConfiguration.interceptorNamesFor` returns empty when
  no aspect matches and a possibly empty list when one does, so "not intercepted" and "selected with no interceptor"
  stay distinct without a null. The `Aspect` record only copies its list (tolerating nulls); the configuration
  constructor checks each aspect, so its messages can name the aspect's 1-based position, and compiles each pattern
  once.

- **Two-phase, all-or-nothing JAR loading**: `JarHandlerLoader.loadHandlers()` first scans every JAR, loads and checks
  every capability and interceptor class, rejects duplicate capability names (a built-in name included) and duplicate
  interceptor names, and checks every interceptor name an aspect lists. Only then does it create the interceptors and
  the capabilities, so no constructor runs before every check has passed. Every interceptor is created, listed or not.
  A class that declares several capabilities is created once. On any failure the loader closes the class loaders it
  opened, interceptor-only JARs' included, and rethrows
  (`JarHandlerLoaderTest#loadHandlers_whenLoadFails_closesClassLoaders`). Capability names and interceptor names are
  separate namespaces, held in two maps.

- **Interception per registered capability name**: aspects select interceptors per name, not per instance, because
  different aspects may match different names of one class. `create` registers each name, built-in or from a JAR,
  through `intercept`: a name that selects interceptors gets its own `InterceptedCapability` around the shared
  instance; a name that selects no aspect, or an aspect with an empty list, keeps its handler unchanged
  (`JarHandlerLoaderTest#loadHandlers_withAspectListingNoInterceptor_registersHandlerUnchanged`).
  `InterceptedCapability` wraps outside `ContextClassLoaderEventHandler`; a built-in capability is not loader-wrapped.
  Only the JAR loader applies interceptors, and hosts never pass it remote adapters, so remote capabilities are never
  intercepted. `EventBob.processEvent` cannot tell remote adapters from hosted capabilities, so interceptors cannot be
  applied there without breaking location transparency.

- **Per-JAR child-first class loader**: `CapabilitiesJarClassLoader` (package-private, parallel-capable) extends
  `URLClassLoader` with `EventHandler.class.getClassLoader()` as parent. `loadClass` resolves `io.eventbob.core.*` from
  the parent, JDK classes from the platform class loader, and every other class from the JAR first, then from the
  parent. `getResource` and `getResources` also search the JAR first, overriding the JDK's parent-first default. The
  loaders stay open until `JarHandlerLoader.close()`, so a capability or interceptor can load classes and read
  resources from its JAR while it runs. A JAR's interceptor classes load in the same `CapabilitiesJarClassLoader` as its
  capability classes; `Interceptor` and `InterceptorName` resolve from the host, as `EventHandler` does.

- **Class-file scan instead of class loading**: `JarHandlerLoader` opens each JAR as a multi-release-aware `JarFile`
  (`Runtime.version()`) and iterates `versionedStream()`, so it reads the class files the class loader defines. Each
  `.class` entry is parsed with `java.lang.classfile.ClassFile`. A class is a capability class iff its
  `RuntimeVisibleAnnotations` contain `Capability` or `Capabilities`, and an interceptor class iff they contain
  `InterceptorName`; a class that carries both aborts loading. Entries under `META-INF/`, `module-info.class` and
  `package-info.class` are skipped. Only capability and interceptor classes are loaded, so an unloadable other class,
  such as an optional feature of a bundled library, cannot abort loading.

- **Thread context class loader decorators**: each capability from a JAR is created with that JAR's class loader as the
  thread context class loader and is wrapped in `ContextClassLoaderEventHandler`, which sets the same context class
  loader around `handle()`. Dynamic lookups such as `ServiceLoader` thus follow the JAR-first rule. The dispatcher passed
  to the capability is wrapped in `ContextClassLoaderDispatcher`, which restores the caller's context class loader while
  it submits an event, so a handler reached by dispatch does not inherit the JAR's class loader. `EventBob` routes by
  capability name and never inspects these package-private wrappers. Each interceptor is created under its JAR's class
  loader, the same way, and `InterceptedCapability.AppliedInterceptor` carries that loader for the chain. Because the
  chain restores the invocation's context class loader before the capability's `ContextClassLoaderEventHandler` runs,
  that handler captures the invocation's loader, not an interceptor's, and its dispatcher restores that loader: a
  handler dispatched from the capability never inherits an interceptor's JAR class loader.

- **Route-keyed extension point with a dedicated key record**: `EventBuilder` keys its per-route
  callback lists with a private `RouteKey(String source, String target)` record rather than a
  concatenated string (`source + "/" + target`), which avoided a collision hazard: distinct routes
  such as `("a/b", "c")` and `("a", "b/c")` would otherwise concatenate to the same string key.
  Callbacks for a route accumulate via `computeIfAbsent(routeKey, k -> new ArrayList<>()).add(...)`
  and run in registration order when `request(...)`/`response(...)` matches that route;
  an unmatched route is a no-op. `Event.Builder`'s new `getParameters()`/`getMetadata()` return the
  live, mutable internal maps directly — a scratch/in-progress contract intended for use only
  before `.build()` by callbacks mutating an in-flight event. This is deliberately different from
  `Event`'s own `getParameters()`/`getMetadata()`, which return unmodifiable defensive copies of a
  finished value; the two getter pairs share a name but not a contract.

- **Split request/response policy sets, eager resolution**: `EventBuilder` maintains two
  independent `RouteKey`-keyed maps, `requestPolicies` and `responsePolicies`, populated via
  `Builder.requestPolicy(...)`/`Builder.responsePolicy(...)`. `request(template, target)`
  defaults `source` from `template.getTarget()` (no template default exists for `target`, so it is
  a required argument); `response(template)` defaults both `source` and `target` via a full
  swap of the template's target/source. Both methods resolve and run their route's policies
  **eagerly, exactly once**, against the returned `Event.Builder`, before returning it — a caller
  that subsequently calls `.source(...)`/`.target(...)` on that builder changes only the final
  `Event`'s fields, not which policies already ran. The old combined `build(Event, String, String,
  Object)` method was removed entirely (not deprecated) since it could not express two independent
  policy sets for the same route pair.

### 3 Coding problems

- **JAR paths have no resolution strategy**: `JarHandlerLoader` accepts `Collection<Path>` directly. Callers are
  responsible for resolving absolute vs relative paths. No built-in classpath-relative or home-directory-relative
  resolution. Status: known limitation.

### 4 Release notes

- 2026-12-06 / dino: `JarHandlerLoader` loads interceptor classes (`@InterceptorName`) beside capability classes and
  creates every interceptor under its JAR's class loader. `HandlerLoader.jarLoader(Collection<Path>,
  AspectsConfiguration, Map<String, EventHandler>)` replaces the one-argument factory: the returned map holds the
  built-in capabilities plus the JAR capabilities, each with the interceptors its name selects. A JAR may contribute
  only interceptors; one that contributes neither aborts. New aborts cover a class declaring both, interceptor classes
  that cannot be loaded or created, missing, blank or duplicate interceptor names, unknown listed names and a JAR
  claiming a built-in name. An unlisted interceptor is logged as a warning.
- 2026-12-06 / dino: Added the `Interceptor` contract with `Interceptor.Next`, `@InterceptorName`,
  `AspectsConfiguration` with its `Aspect` record, and the package-private `InterceptedCapability` chain. Nothing
  loads or applies interceptors yet. Corrected the `@throws` javadoc of `Dispatcher.send(Event, BiFunction, long)`.
- 2026-12-03 / dino: Capabilities JARs are self-contained. Each JAR gets a child-first `CapabilitiesJarClassLoader`,
  held open until `close()`. Capability classes are found by a class-file scan and created with their no-arg
  constructors under the JAR's thread context class loader. Every load, creation or duplicate failure aborts loading,
  and so does a JAR that contributes no capability.
  Lifecycle loading and inline wiring are removed; `HandlerLoader.jarLoader(Collection<Path>)` is the only JAR factory.
- 2026-03-24 / dino: Moved `Dispatcher` to call-time injection: handlers receive it as a parameter of `handle()`.
- 2026-02-18 / dino: Added multi-capability handler support via `@Capabilities` container annotation and
  `getAnnotationsByType`; single instance shared across all capability registrations for the same class.
- 2026-02-18 / dino: Added `Dispatcher.send(Event, BiFunction, long)` default method as synchronous convenience wrapper
  with distinct exception handling per failure mode.
- 2026-02-16 / dino: Removed `Serializable` constraint from `Event.payload`; field is now `Object` to accept
  JSON-compatible values without artificial serialisation requirement.
- 2026-02-16 / dino: Added `JarHandlerLoader` with per-JAR `URLClassLoader` isolation and two-phase
  discovery/instantiation.

### 5 AI Invariants: correctness, precision, testability

- `EventBob.close()` must be called only after the caller is done dispatching; calling `processEvent` after `close()`
  submits to a shutdown executor and the returned `CompletableFuture` may never complete normally.
- `JarHandlerLoader.loadHandlers()` aborts on a missing or unreadable JAR with `IOException` and on every other failure
  with `IllegalStateException`. Each message names the JAR and, where applicable, the entry or class; the original
  cause is chained. Failures cover a malformed JAR, an unparseable class entry, a class that declares both a capability
  and an interceptor name, a capability class that cannot be loaded, does not implement `EventHandler`, declares no or
  a blank capability name, or cannot be created, an interceptor class that cannot be loaded, does not implement
  `Interceptor`, declares no or a blank interceptor name, or cannot be created, a capability name declared twice across
  the JARs or claimed from a built-in (`Duplicate capability: <name> (built-in, <jar>)`), an interceptor name declared
  twice within or across the JARs, an aspect that lists an unknown interceptor name, and a JAR that contributes neither
  a capability nor an interceptor.
- The "contributes neither" check runs per JAR in `scanAndLoad`, right after the class-file scan and before that JAR's
  class loader is created. It counts capability-declaring and interceptor-declaring class files, not loaded handlers,
  so it never depends on another JAR, and a JAR that contributes only interceptors passes it. An empty path list returns
  only the built-in capabilities: requiring at least one capability source is a host rule. Each host checks it after
  loading, counting the names the JAR loader returned other than the built-ins, because a non-empty path list may
  yield no capability.
- `intercept` looks up every listed interceptor name without a null check. This relies on `scanAndLoad` calling
  `AspectsConfiguration.requireKnownInterceptorNames` and on `create` creating every interceptor before it registers
  any capability.
- The unlisted-interceptor warning is logged in phase 1, after every check passed; it never aborts.
  `JarHandlerLoaderTest#loadHandlers_withUnlistedInterceptor_logsWarningNamingIt` captures it through a JUL handler.
- A class whose class file carries `Capability` or `Capabilities` but whose reflection finds no `Capability` aborts
  loading. This guards annotation identity and rejects `@Capabilities({})`.
- Only `io.eventbob.core.*` must resolve from the host. A JAR that carries its own copy of core still shares the host's
  `EventHandler`, `Interceptor` and annotations, so the type checks and the class-file scan stay valid.
- Hosts close `EventBob` before the loader returned by `HandlerLoader.jarLoader(...)`. Reversing this order would make
  lazy class loads and resource reads of in-flight capabilities fail once their JAR's class loader is closed.
- `EventBob.dispatcher` is a method reference (`this::processEvent`) created at construction; it is safe to share across
  threads because `processEvent` is stateless with respect to the dispatcher reference.
- `InterceptedCapability` must not catch, wrap or unwrap: a test asserts each failure by identity (`isSameAs`), so
  the same instance reaches every outer interceptor and the router.
- `AspectsConfiguration` matches with `Matcher.matches()`, never `find()`: a pattern must match the whole capability
  name. `AspectsConfigurationTest#patternMatchesWholeNameOnly` fails on `find()`.
- Test stubs for `EventHandler` should record the received `Event` and `Dispatcher` rather than using mocking
  frameworks; state-recording stubs are simpler and reveal exactly what the router passed.
