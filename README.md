# <img src="images/eventbob.jpeg" alt="EventBob Logo" width="100"> EventBob

Event routing framework with clean architecture for building microliths with location transparency.

## What Is EventBob?

EventBob solves the chatty-application anti-pattern by bundling capabilities into a microlith. When too many network
calls between capabilities saturate the network, EventBob loads their capabilities JARs into a single process for
in-process communication.

**Location Transparency:** EventBob also supports remote handler loading via HTTP. Handlers can run in-process (loaded
from JARs) or remotely (accessed via HTTP endpoints). The routing layer treats both identically - clients cannot tell
the difference.

## Quick Start (Spring)

### 1. Add Dependencies

```xml

<dependency>
    <groupId>io.eventbob</groupId>
    <artifactId>io.eventbob.spring</artifactId>
    <version>1.0.0-SNAPSHOT</version>
</dependency>
```

### 2. Write a Handler

```java

@Capability("echo")
public class EchoHandler implements EventHandler {
  @Override
  public Event handle(Event event, EventBuilder eventBuilder, Dispatcher dispatcher)
      throws EventHandlingException {
    return eventBuilder.response(event).build();
  }
}
```

### 3. Configure and Run

```java

@SpringBootApplication
@ComponentScan(basePackages = {"io.eventbob.spring", "com.example.mymicrolith"})
@Import(EventBobConfig.class)
public class MyMicrolith {

  public static void main(String[] args) {
    SpringApplication.run(MyMicrolith.class, args);
  }

  @Bean
  public List<Path> handlerJarPaths() {
    return List.of(
        Paths.get("handlers/echo-handler.jar")
    );
  }
}
```

The component scan must include `io.eventbob.spring`, where the `POST /events` controller lives. To apply interceptors,
set the `eventbob.aspects.location` property (or the `EVENTBOB_ASPECTS_LOCATION` environment variable) to the file path
of the [aspects configuration](#aspects-configuration).

`io.eventbob.spring` brings Spring JDBC and Flyway onto the classpath. Exclude their auto-configuration in
`application.properties`, as the example microliths do:

```properties
server.port=8080
spring.autoconfigure.exclude=\
  org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration,\
  org.springframework.boot.autoconfigure.flyway.FlywayAutoConfiguration
```

### 4. Send Events

```bash
curl -X POST http://localhost:8080/events \
  -H "Content-Type: application/json" \
  -d '{
    "source": "client",
    "target": "echo",
    "payload": "hello world"
  }'
```

Response (the response swaps source and target):

```json
{
  "source": "echo",
  "target": "client",
  "parameters": {},
  "metadata": {},
  "payload": "hello world"
}
```

## Quick Start (Dropwizard)

### 1. Add Dependencies

```xml

<dependency>
    <groupId>io.eventbob</groupId>
    <artifactId>io.eventbob.dropwizard</artifactId>
    <version>1.0.0-SNAPSHOT</version>
</dependency>
```

### 2. Write a Handler

The handler contract is framework-agnostic, so the same handler works unmodified under Dropwizard:

```java

@Capability("echo")
public class EchoHandler implements EventHandler {
  @Override
  public Event handle(Event event, EventBuilder eventBuilder, Dispatcher dispatcher)
      throws EventHandlingException {
    return eventBuilder.response(event).build();
  }
}
```

### 3. Configure and Run

```java
public class MyMicrolith extends Application<Configuration> {

  @Override
  public void initialize(Bootstrap<Configuration> bootstrap) {
    List<Path> handlerJarPaths = List.of(Paths.get("handlers/echo-handler.jar"));
    bootstrap.addBundle(new EventBobBundle(handlerJarPaths, null));
  }

  @Override
  public void run(Configuration configuration, Environment environment) {
    // All wiring is handled by EventBobBundle.run()
  }

  public static void main(String[] args) throws Exception {
    new MyMicrolith().run(args);
  }
}
```

To apply interceptors, pass the file path of the [aspects configuration](#aspects-configuration) as a third argument:
`new EventBobBundle(handlerJarPaths, null, Path.of("/etc/microlith/aspects.yml"))`.

A minimal `config.yml`:

```yaml
server:
  applicationConnectors:
    - type: http
      port: 8180
  adminConnectors:
    - type: http
      port: 8181

logging:
  level: INFO
```

### 4. Send Events

```bash
curl -X POST http://localhost:8180/events \
  -H "Content-Type: application/json" \
  -d '{
    "source": "client",
    "target": "echo",
    "payload": "hello world"
  }'
```

Response (the response swaps source and target):

```json
{
  "source": "echo",
  "target": "client",
  "parameters": {},
  "metadata": {},
  "payload": "hello world"
}
```

## Architecture

EventBob follows Clean Architecture. The diagram shows the three layers a microlith is built from. Capabilities JARs
form a fourth layer: they are loaded at runtime from their location, integrate only against core, and no layer depends
on them.

```
                    Core (Domain Model)
                       io.eventbob.core
                - Event, EventHandler, EventBob
                - Zero external dependencies
                - Framework-agnostic
                            ↑
              ┌─────────────┴─────────────┐
              │                           │
Infrastructure Library          Infrastructure Library
  io.eventbob.spring              io.eventbob.dropwizard
  - Spring Boot wiring            - Dropwizard bundle wiring
  - HTTP adapters                 - HTTP adapters
  - EventController REST          - EventResource (JAX-RS)
    endpoint                        endpoint
              ↑                           ↑
              │    OR (choose exactly one) │
              ↑                           ↑
Application (Concrete Microlith)  Application (Concrete Microlith)
  io.eventbob.example.microlith.    io.eventbob.example.microlith.
    spring.echo                       dw.echo (or dw.upper)
  - Spring Boot main class          - Dropwizard Application main class
  - Capabilities JAR paths          - Capabilities JAR paths
  - Remote endpoint configuration   - Remote endpoint configuration
```

**Dependency Rule:** Each layer depends only on layers inside it. Core is pure domain logic with zero framework
dependencies.

## Module Structure

| Module                                       | Purpose                                     | Dependencies       |
|----------------------------------------------|---------------------------------------------|--------------------|
| `io.eventbob.core`                           | Domain model and routing logic              | JDK only           |
| `io.eventbob.spring`                         | Spring Boot infrastructure library          | core + Spring Boot |
| `io.eventbob.example.echo`                   | Echo capabilities JAR                       | core (provided)    |
| `io.eventbob.example.lower`                  | Lower capabilities JAR                      | core (provided)    |
| `io.eventbob.example.upper`                  | Upper capabilities JAR                      | core (provided)    |
| `io.eventbob.example.microlith.spring.echo`  | Echo microlith (Spring Boot app)            | spring             |
| `io.eventbob.example.microlith.spring.upper` | Upper microlith (Spring Boot app)           | spring             |
| `io.eventbob.dropwizard`                     | Dropwizard infrastructure library           | core + Dropwizard  |
| `io.eventbob.example.microlith.dw.echo`      | Echo microlith (Dropwizard app)             | dropwizard         |
| `io.eventbob.example.microlith.dw.upper`     | Upper microlith (Dropwizard app)            | dropwizard         |
| `io.eventbob.acceptance.parent`              | Docker acceptance tests and their fixtures  | fixtures: core (provided), spring, dropwizard; tests: built JARs, Testcontainers |

The example modules live under the `io.eventbob.example` aggregator directory. The microliths do not depend on the
handler modules. They load the handler modules' JARs as capabilities JARs from
`/capabilities/` at startup.

## Location Transparency

EventBob provides location transparency - remote and local handlers are indistinguishable to client code.

### Local Handler (In-Process)

```java

@Bean
public List<Path> handlerJarPaths() {
  return List.of(
      Paths.get("handlers/echo.jar"),
      Paths.get("handlers/lower.jar")
  );
}
```

Capabilities from capabilities JARs are loaded into the same JVM and called directly.

### Remote Handler (HTTP)

```java

@Bean
public List<RemoteCapability> remoteCapabilities() {
  return List.of(
      new RemoteCapability("upper", URI.create("http://localhost:8081"))
  );
}
```

The "upper" capability is proxied to a remote EventBob server via HTTP. Client code is unaware of the location.

### Example: Echo Microlith Calling Upper Microlith

The echo microlith loads `echo.jar` (capabilities `echo` and `invert`) and `lower.jar` locally, and delegates the
`upper` capability to a remote microlith:

```java

@SpringBootApplication
@Import(EventBobConfig.class)
public class EchoApplication {

  @Bean
  public List<Path> handlerJarPaths() {
    return List.of(Path.of("/capabilities/echo.jar"), Path.of("/capabilities/lower.jar"));
  }

  @Bean
  public List<RemoteCapability> remoteCapabilities() {
    return List.of(
        new RemoteCapability("upper", URI.create("http://localhost:8081"))
    );
  }
}
```

From the echo microlith, you can:

```bash
# Call local echo handler (in-process)
curl -X POST http://localhost:8080/events \
  -H "Content-Type: application/json" \
  -d '{"source": "client", "target": "echo", "payload": "hello"}'

# Call local lower handler (in-process)
curl -X POST http://localhost:8080/events \
  -H "Content-Type: application/json" \
  -d '{"source": "client", "target": "lower", "payload": "HELLO"}'

# Call remote upper handler (HTTP to port 8081)
curl -X POST http://localhost:8080/events \
  -H "Content-Type: application/json" \
  -d '{"source": "client", "target": "upper", "payload": "hello"}'
```

All three calls look identical from the client perspective. The routing layer handles location transparently.

## Key Concepts

### Event

Immutable domain object representing a message to be routed:

```java
Event event = Event
    .builder()
    .source("client")
    .target("echo")
    .payload("hello world")
    .build();
```

### EventHandler

Interface for implementing capabilities:

```java
public interface EventHandler {
  Event handle(Event event, EventBuilder eventBuilder, Dispatcher dispatcher)
      throws EventHandlingException;
}
```

### Capability

Annotation marking handlers with their capability name:

```java

@Capability("echo")
public class EchoHandler implements EventHandler {
  // implementation
}
```

### Dispatcher

Interface for dispatching events to other capabilities (used for chaining):

```java

@Capability("uppercase-and-reverse")
public class CompositeHandler implements EventHandler {
  @Override
  public Event handle(Event event, EventBuilder eventBuilder, Dispatcher dispatcher)
      throws EventHandlingException {
    Event uppercased = dispatcher
        .send(
            eventBuilder.request(event, "upper").payload(event.getPayload()).build(),
            (error, evt) -> null
        )
        .join();
    return dispatcher
        .send(
            eventBuilder.request(uppercased, "reverse")
                .payload(uppercased.getPayload())
                .build(),
            (error, evt) -> null
        )
        .join();
  }
}
```

### Capabilities JAR

A capabilities JAR carries one or more capability classes and every library they need. A capability class is annotated
with `@Capability`, implements `EventHandler` and has a no-arg constructor; EventBob creates one instance per class.

Each capabilities JAR is loaded by its own class loader, which no other JAR can see:

- `io.eventbob.core` classes resolve from the host and JDK classes from the platform.
- Every other class and resource resolves from the JAR first, then from the host classpath.
- While a capability is created and while it handles an event, the thread context class loader is its JAR's class
  loader.

Startup aborts if a JAR cannot be read or contributes neither a capability nor an interceptor, a capability class cannot
be loaded or created, an interceptor class cannot be loaded or created, a class does not implement `Interceptor`, a
class declares no interceptor name or a blank one, a class declares both a capability and an interceptor name, two
interceptors share a name, or two capabilities share a name across the JARs, the remote capabilities and the built-in
`healthcheck`. Each message names the JAR, the class, the capability or the interceptor. Startup also aborts when the
JARs contribute no capability and no remote capability is supplied. On shutdown, in-flight events complete before the
JARs' class loaders close.

### Aspects Configuration

A JAR may also contribute interceptors: classes annotated with `@InterceptorName("<name>")` that implement
`Interceptor` and have a no-arg constructor. The aspects configuration chooses which hosted capabilities they apply to,
and in which order. It is a YAML file outside every JAR and the application, read once at startup:

```yaml
aspects:
  - capabilityNamePattern: "echo|invert"   # a java.util.regex pattern; must match the whole capability name
    interceptorNames: [ audit, timing ]    # applied in this order: audit acts first on the event, last on the result
  - capabilityNamePattern: ".*"
    interceptorNames: [ ]                  # an empty list: matched capabilities are not intercepted
```

For each hosted capability, the healthcheck included, the first aspect whose pattern matches its whole name selects the
interceptors. Remote capabilities are never intercepted. Without an aspects configuration no capability is intercepted.
Startup aborts if the file cannot be read or is malformed, a pattern is invalid, or an aspect lists an unknown
interceptor name or one name twice. An interceptor that no aspect lists is logged as a warning.
Quote a pattern or interceptor name that YAML reads as a non-string, such as `on`, `off`, `yes`, `no` or a number;
unquoted, it is rejected as malformed.

### HandlerLoader

Interface for loading handlers from different sources:

```java
// Load from JARs (in-process), returned together with the host's built-in capabilities
HandlerLoader jarLoader = HandlerLoader.jarLoader(
    jarPaths, AspectsConfiguration.empty(), Map.of("healthcheck", healthcheckHandler));

// Load from remote endpoints (HTTP)
HandlerLoader remoteLoader = new RemoteHandlerLoader(remoteCapabilities, httpClient);
```

## Building and Testing

### Build All Modules

```bash
mvn clean install
```

### Run Tests

```bash
mvn test
```

### Run Acceptance Tests

The acceptance tests in `io.eventbob.acceptance.parent` run the real microliths in Docker containers (Testcontainers).
They need a running Docker daemon.

```bash
mvn verify
```

### Run the CI Build

The `ci` profile adds checkstyle to `verify`:

```bash
mvn -P ci verify -T 1C
```

### Provide the Capabilities JARs

The example microliths load their capabilities JARs from `/capabilities/`. Build them and copy them there:

```bash
mvn clean package
mkdir -p /capabilities
cp io.eventbob.example/io.eventbob.example.echo/target/io.eventbob.example.echo-1.0.0-SNAPSHOT.jar /capabilities/echo.jar
cp io.eventbob.example/io.eventbob.example.lower/target/io.eventbob.example.lower-1.0.0-SNAPSHOT.jar /capabilities/lower.jar
cp io.eventbob.example/io.eventbob.example.upper/target/io.eventbob.example.upper-1.0.0-SNAPSHOT.jar /capabilities/upper.jar
```

The echo microliths host `echo.jar` and `lower.jar`; the upper microliths host `upper.jar`.

### Run Example Microliths (Spring)

`mvn spring-boot:run` in a module resolves the sibling modules from the local Maven repository. Install them first,
from the repository root (`-DskipTests` also skips the Docker acceptance tests):

```bash
mvn install -DskipTests
```

Start the upper microlith (port 8081):

```bash
cd io.eventbob.example/io.eventbob.example.microlith.spring.upper
mvn spring-boot:run
```

In another terminal, start the echo microlith (port 8080):

```bash
cd io.eventbob.example/io.eventbob.example.microlith.spring.echo
mvn spring-boot:run
```

Test the setup:

```bash
# Local echo handler
curl -X POST http://localhost:8080/events \
  -H "Content-Type: application/json" \
  -d '{"source": "client", "target": "echo", "payload": "test"}'

# Remote upper handler (proxied to port 8081)
curl -X POST http://localhost:8080/events \
  -H "Content-Type: application/json" \
  -d '{"source": "client", "target": "upper", "payload": "test"}'
```

### Run Example Microliths (Dropwizard)

Provide the capabilities JARs first (see above). There is no Maven run-plugin for the Dropwizard modules. The only way to
run a Dropwizard microlith is:

```bash
java -jar target/<artifactId>-1.0.0-SNAPSHOT.jar server <path-to-config.yml>
```

Start the upper microlith first (app port 8082, admin port 8083) — the echo microlith delegates the "upper" capability
to it:

```bash
cd io.eventbob.example/io.eventbob.example.microlith.dw.upper
java -jar target/io.eventbob.example.microlith.dw.upper-1.0.0-SNAPSHOT.jar server src/main/resources/config.yml
```

In another terminal, start the echo microlith (app port 8180, admin port 8181):

```bash
cd io.eventbob.example/io.eventbob.example.microlith.dw.echo
java -jar target/io.eventbob.example.microlith.dw.echo-1.0.0-SNAPSHOT.jar server src/main/resources/config.yml
```

Test the setup (all transcripts below are live-verified):

```bash
# Local echo handler (dw.echo, port 8180)
curl -X POST http://localhost:8180/events \
  -H "Content-Type: application/json" \
  -d '{"source": "client", "target": "echo", "payload": "hello world"}'
```

Response:

```json
{
  "source": "echo",
  "target": "client",
  "parameters": {},
  "metadata": {},
  "payload": "hello world HELLO WORLD"
}
```

```bash
# Remote upper handler, proxied through echo (dw.echo, port 8180)
curl -X POST http://localhost:8180/events \
  -H "Content-Type: application/json" \
  -d '{"source": "client", "target": "upper", "payload": "hello"}'
```

Response:

```json
{
  "source": "upper",
  "target": "client",
  "parameters": {},
  "metadata": {},
  "payload": "HELLO"
}
```

```bash
# Upper handler called directly (dw.upper, port 8082) — same request/response as above,
# independently verified against port 8082 directly
curl -X POST http://localhost:8082/events \
  -H "Content-Type: application/json" \
  -d '{"source": "client", "target": "upper", "payload": "hello"}'
```

Response:

```json
{
  "source": "upper",
  "target": "client",
  "parameters": {},
  "metadata": {},
  "payload": "HELLO"
}
```

```bash
# Healthcheck (either microlith) — payload may be omitted or explicit null; both verified to
# behave identically
curl -X POST http://localhost:8180/events \
  -H "Content-Type: application/json" \
  -d '{"source": "client", "target": "healthcheck"}'
```

Response:

```json
{
  "source": "healthcheck",
  "target": "client",
  "parameters": {},
  "metadata": {},
  "payload": true
}
```

## Documentation

- [Business Use Cases](docs/business_use_cases.md) - Roles, business use cases and acceptance criteria
- [Domain Spec](docs/domain_spec.md) - Ubiquitous language and invariants
- [Architecture Details](docs/architecture.md) - Clean architecture layers, dependency rules, and location transparency
- [Deployment Refactoring Guide](docs/deployment_refactoring_guide.md) - Moving capabilities JARs between microliths
- [Reading the Theory Files](docs/theory_reading_guide.md) - How to read `theory.md` and `theory_conclusions.md`
- [Reading Theory Expressions](docs/theory_expression_manual.md) - The symbols and formulas of the theory files
- [Core Architecture](io.eventbob.core/docs/architecture.md) - Core module architecture
- [Spring Implementation](io.eventbob.spring/README.md) - Spring Boot infrastructure library documentation
- [Dropwizard Architecture](io.eventbob.dropwizard/docs/architecture.md) - Dropwizard infrastructure library
  architecture
- [Dropwizard Domain Spec](io.eventbob.dropwizard/docs/domain_spec.md) - Dropwizard infrastructure library domain
  specification

## Design Principles

EventBob follows these principles:

1. **Clean Architecture** - Core domain has zero framework dependencies
2. **Dependency Inversion** - Dependencies point inward toward the domain
3. **Location Transparency** - Remote and local handlers are indistinguishable
4. **Interface Segregation** - Small, focused interfaces (EventHandler, Dispatcher, HandlerLoader)
5. **Bridge Pattern** - Domain abstractions enable multiple infrastructure implementations

## Technology Stack

- Java 25
- Spring Boot 3.5.16 (infrastructure layer only)
- Dropwizard 5.0.1 (alternative infrastructure layer)
- Maven (multi-module build)
- JUnit 5 + AssertJ + Mockito + WireMock + ArchUnit (testing)
- Testcontainers (Docker acceptance tests)

## License

Licensed under the Apache License, Version 2.0. See [LICENSE](LICENSE) for details.
