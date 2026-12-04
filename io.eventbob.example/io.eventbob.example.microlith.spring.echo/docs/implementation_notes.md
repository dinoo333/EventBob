# io.eventbob.example.microlith.spring.echo — Implementation Notes

### 1 Frameworks used

No frameworks beyond those of `io.eventbob.spring`.

### 2 Coding patterns

- **Capabilities JARs at fixed absolute paths**: the `handlerJarPaths()` bean returns `/capabilities/echo.jar` and
  `/capabilities/lower.jar`. The module has no dependency on the handler modules (`io.eventbob.example.echo`,
  `io.eventbob.example.lower`), so no capability class is on the microlith's classpath. The deployment provides the
  JARs at those paths.

- **`upper` kept remote to demonstrate mixed topology**: The `remoteCapabilities()` bean deliberately delegates `upper`
  to `http://localhost:8081` rather than hosting its capabilities JAR. This is not accidental; the module exists to
  demonstrate that capabilities JARs and remote capabilities coexist in a single `EventBobConfig`.

### 3 Coding problems

- **Remote endpoint is hard-coded**: `URI.create("http://localhost:8081")` in `EchoApplication.remoteCapabilities()` is
  a hard-coded constant. There is no property-based externalisation. Running more than one microlith instance on the
  same machine requires source changes. Status: open.

- **Capabilities JAR paths are hard-coded**: `EchoApplication.handlerJarPaths()` returns absolute paths under
  `/capabilities/`. Running the microlith requires the JARs at those paths. Status: known limitation.

- **No automated tests**: The module has no test sources. Integration tests that start the application and verify
  capability responses have not been written. Status: open.

- **`upper` remote endpoint assumed to be running**: If the remote microlith at `http://localhost:8081` is not
  available, any request targeting `upper` fails at invocation time with a network error, not at startup. There is no
  connection pre-check or fail-fast validation. Status: open.

### 4 Release notes

- 2026-12-03 / dino: Replaced inline wiring with the capabilities JARs `/capabilities/echo.jar` and
  `/capabilities/lower.jar`, declared by the `handlerJarPaths()` bean; dropped the handler-module dependencies.
- 2026-03-24 / dino: Module renamed and restructured after collapse of `-spring` handler modules into microliths.
- 2026-02-17 / dino: Initial microlith with JAR-based handler loading for `echo` and `lower`; `upper` remote.

### 5 AI Invariants: correctness, precision, testability

- No handler module is a dependency of this module; its capabilities reach the microlith only as capabilities JARs.
- `handlerJarPaths()` returns a `List<Path>` bean; `EventBobConfig` receives it by type.
