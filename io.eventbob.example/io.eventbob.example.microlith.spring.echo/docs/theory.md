# io.eventbob.example.microlith.spring.echo Theory

## 0. Identity

```text
specho.I1  artifactId = io.eventbob.example.microlith.spring.echo
specho.I1.origin  io.eventbob.example/io.eventbob.example.microlith.spring.echo/pom.xml <artifactId>

specho.I2  packaging = jar
specho.I2.origin  io.eventbob.example/io.eventbob.example.microlith.spring.echo/pom.xml <packaging>

specho.I3  kind = microlith application, Spring-hosted
specho.I3.origin  io.eventbob.example/io.eventbob.example.microlith.spring.echo/docs/architecture.md §1 "a concrete, deployable microlith"
```

## 1. Imports

```text
specho.U1  spring: io.eventbob.spring/docs/theory.md, Export spring.X1–spring.X17 and spring.X20–spring.X22; spring.X18 under [HS1] only; spring.X19 under [HS2] only; under the Mappings of §7
specho.U1.origin  io.eventbob.example/io.eventbob.example.microlith.spring.echo/pom.xml <dependency> io.eventbob.spring, compile scope

specho.U2  core: io.eventbob.core/docs/theory.md, Export core.X1–core.X18, under the Mappings of §7
specho.U2.gloss  specho reaches core only through its dependency on io.eventbob.spring, which depends on io.eventbob.core in compile scope.
specho.U2.origin  io.eventbob.example/io.eventbob.example.microlith.spring.echo/pom.xml <dependency> io.eventbob.spring, compile scope; io.eventbob.spring/pom.xml <dependency> io.eventbob.core, compile scope
```

## 2. Signature

```text
specho.V1  const speJarEcho : Jar
specho.V1.gloss  the capabilities JAR at /capabilities/echo.jar, as this application supplies it
specho.V1.origin  io.eventbob.example/io.eventbob.example.microlith.spring.echo/docs/architecture.md §2 "the wiring configuration loads `/capabilities/echo.jar` in its own class loader"

specho.V2  const speJarLower : Jar
specho.V2.gloss  the capabilities JAR at /capabilities/lower.jar, as this application supplies it
specho.V2.origin  io.eventbob.example/io.eventbob.example.microlith.spring.echo/docs/architecture.md §2 "with `/capabilities/lower.jar` registered under the"

specho.V3  const speRcUpper : RemoteCapability
specho.V3.gloss  the remote capability declaration of upper that this application supplies
specho.V3.origin  io.eventbob.example/io.eventbob.example.microlith.spring.echo/docs/architecture.md §2 "the remote capability declaration list bean contains a declaration mapping"

specho.V4  const nEcho : Name
specho.V4.gloss  the capability name echo
specho.V4.origin  io.eventbob.example/io.eventbob.example.microlith.spring.echo/docs/architecture.md §2 "the echo capability is created and registered under the"

specho.V5  const nLower : Name
specho.V5.gloss  the capability name lower
specho.V5.origin  io.eventbob.example/io.eventbob.example.microlith.spring.echo/docs/architecture.md §2 "with `/capabilities/lower.jar` registered under the"

specho.V6  const nUpper : Name
specho.V6.gloss  the capability name upper
specho.V6.origin  io.eventbob.example/io.eventbob.example.microlith.spring.echo/docs/architecture.md §2 "the adapter is registered under"
```

## 3. Axioms

```text
specho.A1  [FOL]  ∀j. SuppliedJar(j) ↔ j = speJarEcho ∨ j = speJarLower
specho.A1.gloss  The application supplies exactly the echo and lower capabilities JARs.
specho.A1.origin  io.eventbob.example/io.eventbob.example.microlith.spring.echo/docs/architecture.md §2 "path list (`/capabilities/echo.jar`, `/capabilities/lower.jar`)"

specho.A2  [FOL]  ∀rc. SuppliedRemote(rc) ↔ rc = speRcUpper
specho.A2.gloss  The application supplies exactly one remote capability declaration.
specho.A2.origin  io.eventbob.example/io.eventbob.example.microlith.spring.echo/docs/architecture.md §1 "one remote capability delegation (upper)"

specho.A3  [FOL]  remoteName(speRcUpper) = nUpper
specho.A3.gloss  The remote capability declaration names upper.
specho.A3.origin  io.eventbob.example/io.eventbob.example.microlith.spring.echo/docs/architecture.md §2 "the remote capability declaration list bean contains a declaration mapping"

specho.A4  [FOL]  ∀s. RouterBuilt(s) → (∃h. Registered(s,nEcho,h)) ∧ (∃h. Registered(s,nLower,h))
specho.A4.gloss  A built router holds a handler under echo and one under lower.
specho.A4.origin  io.eventbob.example/io.eventbob.example.microlith.spring.echo/docs/architecture.md §4 "capabilities JARs, each in its own class loader, and registers"
```

## 4. Transformations

```text
specho.T0  none: specho defines no Transformation; its runs move by StepSpring (spring.A16)

specho.A5  [FOL][closed-world]  ∀s,s'. StepSpringEcho(s,s') ↔ ⊥
specho.A5.gloss  StepSpringEcho, the transition relation of specho, is empty; a run of this application moves by StepSpring.
specho.A5.origin  specho.T0; io.eventbob.example/io.eventbob.example.microlith.spring.echo/docs/architecture.md §1 "Its sole architectural role is configuration and wiring"
```

## 5. Observations

[ground] fixes its states as constants, such as s0, or binds them by ∃ inside a run fact M_k ⊨ φ; it never binds a state by ∀, and it uses ∃ only inside a run fact. [∀ code-read] starts with ∀.

```text
specho.O1  [ground]  ∀j. SuppliedJar(j) ↔ j = speJarEcho ∨ j = speJarLower
specho.O1.subject  io.eventbob.example.microlith.spring.echo.EchoApplication#handlerJarPaths
specho.O1.file  io.eventbob.example/io.eventbob.example.microlith.spring.echo/src/main/java/io/eventbob/example/microlith/spring/echo/EchoApplication.java
specho.O1.token  return List.of(Path.of("/capabilities/echo.jar"), Path.of("/capabilities/lower.jar"));
specho.O1.check  code-read
specho.O1.gloss  The capabilities JAR path bean holds the two paths; the paths are hard-coded (implementation notes). application.properties sets server.port=8080, the port of the acceptance runs too. No symbol carries a port.

specho.O2  [ground]  (∀rc. SuppliedRemote(rc) ↔ rc = speRcUpper) ∧ remoteName(speRcUpper) = nUpper
specho.O2.subject  io.eventbob.example.microlith.spring.echo.EchoApplication#remoteCapabilities
specho.O2.file  io.eventbob.example/io.eventbob.example.microlith.spring.echo/src/main/java/io/eventbob/example/microlith/spring/echo/EchoApplication.java
specho.O2.token  new RemoteCapability("upper", URI.create("http://localhost:8081"))
specho.O2.check  code-read
specho.O2.gloss  The remote capability declaration bean holds one declaration, upper at http://localhost:8081, the port that io.eventbob.example.microlith.spring.upper configures; the endpoint is hard-coded, and an unreachable upper fails at invocation, not at startup (implementation notes). No symbol carries the endpoint.
```

## 6. Export

```text
specho.X1  consts speJarEcho, speJarLower, speRcUpper, nEcho, nLower, nUpper

specho.X2  sentence specho.A1

specho.X3  sentence specho.A2

specho.X4  sentence specho.A3

specho.X5  sentence specho.A4
```

## 7. Mappings

```text
specho.M1  core: as in spring.M1–spring.M5; core sort Jar ↦ {j : Jar | SuppliedJar(j)}

specho.M2  spring: each symbol of the spring Export of specho.U1 keeps its name; spring unmapped: none
```

## 8. Scenarios

```text
specho.S0  none: specho composes no Transformation
```
