# io.eventbob.dropwizard — Implementation Notes

> **Scope of this document:** created alongside capability aspect loading (2026-11-27) and currently covers that
> slice only. The rest of this module's implementation history is not backfilled here; module structure and
> boundaries are in `architecture.md`, and the interceptor-loading decision itself is recorded once, in
> `io.eventbob.core/docs/implementation_notes.md`.

### 1 Frameworks used

- **SnakeYAML (`org.yaml:snakeyaml`)**: Used only in `AspectsConfigLoader`, via `new Yaml(new SafeConstructor(new
  LoaderOptions()))`. `SafeConstructor` restricts parsing to plain data, so a configuration file cannot name arbitrary
  types to instantiate. Pinned explicitly at `2.4` — the version the Dropwizard BOM already resolved transitively — so
  the module declares the dependency it actually compiles against rather than inheriting it by accident. The library's
  `YAMLException` is caught at the one `load` call and never crosses `AspectsConfigLoader`'s API.

### 2 Coding patterns

- **No ambient error handling around aspect registration**: `EventBobBundle.eventBob(...)` registers aspects by calling
  `resolvedAspects.forEach(aspect -> builder.capabilityAspect(...))` directly, with no enclosing `try`. The method
  already declares `throws Exception`, so every aspect-loading failure — including the `PatternSyntaxException` that
  `capabilityAspect` raises for a malformed capability-name pattern — propagates out of `run(Configuration,
  Environment)` as itself and aborts bootstrap. Unlike the Spring module, there is no handler-loading `catch` here for
  the call to accidentally fall inside, but none may be added around it either.

- **Aspect sources passed as plain constructor arguments**: `aspectsConfigPath` is a `String` and
  `applicationInterceptors` is a `List<NamedInterceptor>`; both are nullable and normalised in the constructor, exactly
  like the three pre-existing handler-source arguments. `NamedInterceptor` rather than a bare
  `Map<String, CapabilityInterceptor>` keeps this module structurally identical to the Spring module, whose
  framework forbids the map form for a different reason.

- **No backward-compatible constructor overload**: extending `EventBobBundle`'s constructor from three arguments to
  five was a breaking change applied to all sixteen call sites in the same commit (three production applications,
  thirteen tests) rather than shimmed behind an overload. A compatibility overload would be speculative
  generalisation: every caller is inside this repository.

- **Interceptor registry built only when an aspects path is configured**: `interceptorRegistry()` is called from
  `loadCapabilityAspects()` after the blank-path early return, so a deployment that contributes interceptors but
  configures no aspects file builds no registry and validates no names. Nothing can reference those interceptors
  without a configuration file, so there is no collision to report yet.

### 3 Coding problems

- **`aspects.yml` is not wired into the example Dropwizard applications**: `EchoApplication`, `UpperApplication`, and
  `BrokenEchoApplication` all pass `null` for `aspectsConfigPath`, so `io.eventbob.example/release/aspects.yml` is
  still read by no running application. The loading mechanism is covered by unit tests only; there is no
  acceptance-level (real-Docker) coverage proving an operator-edited file takes effect in a deployed microlith.
  Status: open, known coverage gap.

- **Interceptor name constant duplicated per module**: `capabilityLoggingInterceptor` is spelled as a private
  `LOGGING_INTERCEPTOR_NAME` constant in both `EventBobBundle` and the Spring module's `EventBobConfig`. The two must
  agree for a configuration file to be portable between the two infrastructure libraries, but nothing enforces it —
  the shared vocabulary lives in two places with no common owner, since the name must not be pushed into core.
  Status: accepted consequence of the per-module duplication strategy.

### 4 Release notes

- 2026-11-27 / dino: Added capability aspect loading from `aspects.yml` — `AspectsConfigLoader`,
  `CapabilityAspectDefinition`, `CapabilityAspectResolver`, `ResolvedCapabilityAspect`, `NamedInterceptor`, and the
  shipped `CapabilityLoggingInterceptor`. `EventBobBundle`'s constructor gained `aspectsConfigPath` and
  `applicationInterceptors` parameters, with all sixteen call sites updated; explicit `org.yaml:snakeyaml:2.4`
  dependency added.

### 5 AI Invariants: correctness, precision, testability

- `AspectsConfigLoader` must never compile a capability-name pattern. `Pattern.compile` belongs solely to
  `EventBob.Builder.capabilityAspect`, and the `PatternSyntaxException` it raises must reach the caller unchanged —
  neither pre-empted by the loader nor caught and rewrapped by `EventBobBundle`.
- "No aspects path configured" and "configured aspects path cannot be read" are distinct states with distinct code
  paths. The first is the blank-string early return in `EventBobBundle.loadCapabilityAspects()`; the second is the
  `IOException` catch in `AspectsConfigLoader.loadCapabilityAspects(Path)`, which wraps `NoSuchFileException` in
  `IllegalStateException`. A blanket `if (!Files.exists(path)) return List.of();` would collapse them and turn a
  mistyped path into a silently aspect-less microlith; it must not be introduced.
- Nothing in the aspect loading or resolution path may de-duplicate interceptor names. An interceptor name repeated
  within one aspect's list must survive as repeated entries all the way to `capabilityAspect`, because `EventBob.weave`
  produces one wrapper layer per occurrence. No `Set`, no `distinct()`, and no name-keyed `Map` may be introduced for
  the interceptor list itself — the registry is name-keyed, the resolved list is not.
- An aspect declaring an empty interceptor list is meaningful and must be preserved: under first-match-wins it is how a
  broader aspect declared later is shadowed. Skipping such an entry would silently change which aspect applies.
- A name claimed by both the framework-shipped and the application-supplied registry source must fail at configuration
  time. Neither source may silently win, in either direction.
- `AspectsConfigLoader.parse(InputStream)` is package-private so parsing can be tested on content alone, with no
  filesystem involved. It must stay package-private and must stay free of path handling: `@TempDir` belongs only to the
  tests that are genuinely about reading a file.
- A test asserting that a configured interceptor ran must use a stub with an observable side effect. The shipped
  `CapabilityLoggingInterceptor` is observably a no-op — it mutates nothing and returns the chain's own response — so a
  wiring test built on it would pass even if no interceptor had been attached at all.
