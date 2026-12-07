# io.eventbob.example.microlith.dw.echo Theory

## 0. Identity

```text
dwecho.I1  artifactId = io.eventbob.example.microlith.dw.echo
dwecho.I1.origin  io.eventbob.example/io.eventbob.example.microlith.dw.echo/pom.xml <artifactId>

dwecho.I2  packaging = jar
dwecho.I2.origin  io.eventbob.example/io.eventbob.example.microlith.dw.echo/pom.xml <packaging>

dwecho.I3  kind = microlith application, Dropwizard-hosted
dwecho.I3.origin  io.eventbob.example/io.eventbob.example.microlith.dw.echo/docs/architecture.md §1 "a concrete, deployable microlith"
```

## 1. Imports

```text
dwecho.U1  dw: io.eventbob.dropwizard/docs/theory.md, Export dw.X1–dw.X20 and dw.X23–dw.X25; dw.X21 under [HS1] only; dw.X22 under [HS2] only; under the Mappings of §7
dwecho.U1.origin  io.eventbob.example/io.eventbob.example.microlith.dw.echo/pom.xml <dependency> io.eventbob.dropwizard, compile scope

dwecho.U2  core: io.eventbob.core/docs/theory.md, Export core.X1–core.X18, under the Mappings of §7
dwecho.U2.gloss  dwecho reaches core only through its dependency on io.eventbob.dropwizard, which depends on io.eventbob.core in compile scope.
dwecho.U2.origin  io.eventbob.example/io.eventbob.example.microlith.dw.echo/pom.xml <dependency> io.eventbob.dropwizard, compile scope; io.eventbob.dropwizard/pom.xml <dependency> io.eventbob.core, compile scope
```

## 2. Signature

```text
dwecho.V1  const dweJarEcho : Jar
dwecho.V1.gloss  the capabilities JAR at /capabilities/echo.jar, as this application supplies it
dwecho.V1.origin  io.eventbob.example/io.eventbob.example.microlith.dw.echo/docs/architecture.md §2 "EventBobBundle loads `/capabilities/echo.jar` in its own class loader"

dwecho.V2  const dweJarLower : Jar
dwecho.V2.gloss  the capabilities JAR at /capabilities/lower.jar, as this application supplies it
dwecho.V2.origin  io.eventbob.example/io.eventbob.example.microlith.dw.echo/docs/architecture.md §2 "with `/capabilities/lower.jar` registered under the"

dwecho.V3  const dweRcUpper : RemoteCapability
dwecho.V3.gloss  the remote capability declaration of upper that this application supplies
dwecho.V3.origin  io.eventbob.example/io.eventbob.example.microlith.dw.echo/docs/architecture.md §2 "list containing a RemoteCapability mapping"

dwecho.V4  const nEcho : Name
dwecho.V4.gloss  the capability name echo
dwecho.V4.origin  io.eventbob.example/io.eventbob.example.microlith.dw.echo/docs/architecture.md §2 "the echo capability is created and registered under the"

dwecho.V5  const nLower : Name
dwecho.V5.gloss  the capability name lower
dwecho.V5.origin  io.eventbob.example/io.eventbob.example.microlith.dw.echo/docs/architecture.md §2 "with `/capabilities/lower.jar` registered under the"

dwecho.V6  const nUpper : Name
dwecho.V6.gloss  the capability name upper
dwecho.V6.origin  io.eventbob.example/io.eventbob.example.microlith.dw.echo/docs/architecture.md §2 "the adapter is registered under"
```

## 3. Axioms

```text
dwecho.A1  [FOL]  ∀j. SuppliedJar(j) ↔ j = dweJarEcho ∨ j = dweJarLower
dwecho.A1.gloss  The application supplies exactly the echo and lower capabilities JARs.
dwecho.A1.origin  io.eventbob.example/io.eventbob.example.microlith.dw.echo/docs/architecture.md §2 "`handlerJarPaths` `/capabilities/echo.jar` and `/capabilities/lower.jar`"

dwecho.A2  [FOL]  ∀rc. SuppliedRemote(rc) ↔ rc = dweRcUpper
dwecho.A2.gloss  The application supplies exactly one remote capability declaration.
dwecho.A2.origin  io.eventbob.example/io.eventbob.example.microlith.dw.echo/docs/architecture.md §1 "and one remote capability delegation (upper)"

dwecho.A3  [FOL]  remoteName(dweRcUpper) = nUpper
dwecho.A3.gloss  The remote capability declaration names upper.
dwecho.A3.origin  io.eventbob.example/io.eventbob.example.microlith.dw.echo/docs/architecture.md §2 "list containing a RemoteCapability mapping"

dwecho.A4  [FOL]  ∀s. RouterBuilt(s) → (∃h. Registered(s,nEcho,h)) ∧ (∃h. Registered(s,nLower,h))
dwecho.A4.gloss  A built router holds a handler under echo and one under lower.
dwecho.A4.origin  io.eventbob.example/io.eventbob.example.microlith.dw.echo/docs/architecture.md §4 "capabilities JARs, each in its own class loader, and registers"
```

## 4. Transformations

```text
dwecho.T0  none: dwecho defines no Transformation; its runs move by StepDw (dw.A19)

dwecho.A5  [FOL][closed-world]  ∀s,s'. StepDwEcho(s,s') ↔ ⊥
dwecho.A5.gloss  StepDwEcho, the transition relation of dwecho, is empty; a run of this application moves by StepDw.
dwecho.A5.origin  dwecho.T0; io.eventbob.example/io.eventbob.example.microlith.dw.echo/docs/architecture.md §1 "Its sole architectural role is configuration and wiring"
```

## 5. Observations

[ground] fixes its states as constants, such as s0, or binds them by ∃ inside a run fact M_k ⊨ φ; it never binds a state by ∀, and it uses ∃ only inside a run fact. [∀ code-read] starts with ∀.

```text
dwecho.O1  [ground]  ∀j. SuppliedJar(j) ↔ j = dweJarEcho ∨ j = dweJarLower
dwecho.O1.subject  io.eventbob.example.microlith.dw.echo.EchoApplication#bundle
dwecho.O1.file  io.eventbob.example/io.eventbob.example.microlith.dw.echo/src/main/java/io/eventbob/example/microlith/dw/echo/EchoApplication.java
dwecho.O1.token  List.of(Path.of("/capabilities/echo.jar"), Path.of("/capabilities/lower.jar")),
dwecho.O1.check  code-read
dwecho.O1.gloss  The EventBobBundle receives the two capabilities JAR paths. config.yml sets application port 8180 and admin port 8181; the acceptance images start the application with "server" and no configuration file, so their runs listen on the Dropwizard default port 8080. No symbol carries a port.

dwecho.O2  [ground]  (∀rc. SuppliedRemote(rc) ↔ rc = dweRcUpper) ∧ remoteName(dweRcUpper) = nUpper
dwecho.O2.subject  io.eventbob.example.microlith.dw.echo.EchoApplication#bundle
dwecho.O2.file  io.eventbob.example/io.eventbob.example.microlith.dw.echo/src/main/java/io/eventbob/example/microlith/dw/echo/EchoApplication.java
dwecho.O2.token  List.of(new RemoteCapability("upper", URI.create("http://localhost:8082")))
dwecho.O2.check  code-read
dwecho.O2.gloss  The EventBobBundle receives one remote capability declaration, upper at http://localhost:8082, the application port of io.eventbob.example.microlith.dw.upper; the endpoint is hard-coded. No symbol carries the endpoint.
```

## 6. Export

```text
dwecho.X1  consts dweJarEcho, dweJarLower, dweRcUpper, nEcho, nLower, nUpper

dwecho.X2  sentence dwecho.A1

dwecho.X3  sentence dwecho.A2

dwecho.X4  sentence dwecho.A3

dwecho.X5  sentence dwecho.A4
```

## 7. Mappings

```text
dwecho.M1  core: as in dw.M1–dw.M5; core sort Jar ↦ {j : Jar | SuppliedJar(j)}

dwecho.M2  dw: each symbol of the dw Export of dwecho.U1 keeps its name; dw unmapped: none
```

## 8. Scenarios

```text
dwecho.S0  none: dwecho composes no Transformation
```
