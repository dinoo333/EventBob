# io.eventbob.example.microlith.dw.upper Theory

## 0. Identity

```text
dwupper.I1  artifactId = io.eventbob.example.microlith.dw.upper
dwupper.I1.origin  io.eventbob.example/io.eventbob.example.microlith.dw.upper/pom.xml <artifactId>

dwupper.I2  packaging = jar
dwupper.I2.origin  io.eventbob.example/io.eventbob.example.microlith.dw.upper/pom.xml <packaging>

dwupper.I3  kind = microlith application, Dropwizard-hosted
dwupper.I3.origin  io.eventbob.example/io.eventbob.example.microlith.dw.upper/docs/architecture.md §1 "a concrete, deployable microlith"
```

## 1. Imports

```text
dwupper.U1  dw: io.eventbob.dropwizard/docs/theory.md, Export dw.X1–dw.X20 and dw.X23–dw.X25; dw.X21 under [HS1] only; dw.X22 under [HS2] only; under the Mappings of §7
dwupper.U1.origin  io.eventbob.example/io.eventbob.example.microlith.dw.upper/pom.xml <dependency> io.eventbob.dropwizard, compile scope

dwupper.U2  core: io.eventbob.core/docs/theory.md, Export core.X1–core.X18, under the Mappings of §7
dwupper.U2.gloss  dwupper reaches core only through its dependency on io.eventbob.dropwizard, which depends on io.eventbob.core in compile scope.
dwupper.U2.origin  io.eventbob.example/io.eventbob.example.microlith.dw.upper/pom.xml <dependency> io.eventbob.dropwizard, compile scope; io.eventbob.dropwizard/pom.xml <dependency> io.eventbob.core, compile scope
```

## 2. Signature

```text
dwupper.V1  const dwuJarUpper : Jar
dwupper.V1.gloss  the capabilities JAR at /capabilities/upper.jar, as this application supplies it
dwupper.V1.origin  io.eventbob.example/io.eventbob.example.microlith.dw.upper/docs/architecture.md §2 "EventBobBundle loads `/capabilities/upper.jar` in its own class loader"

dwupper.V2  const nUpper : Name
dwupper.V2.gloss  the capability name upper
dwupper.V2.origin  io.eventbob.example/io.eventbob.example.microlith.dw.upper/docs/architecture.md §2 "the upper capability is created and registered under the"
```

## 3. Axioms

```text
dwupper.A1  [FOL]  ∀j. SuppliedJar(j) ↔ j = dwuJarUpper
dwupper.A1.gloss  The application supplies exactly the upper capabilities JAR.
dwupper.A1.origin  io.eventbob.example/io.eventbob.example.microlith.dw.upper/docs/architecture.md §2 "`handlerJarPaths` `/capabilities/upper.jar`"

dwupper.A2  [FOL]  ∀rc. ¬SuppliedRemote(rc)
dwupper.A2.gloss  The application supplies no remote capability declaration.
dwupper.A2.origin  io.eventbob.example/io.eventbob.example.microlith.dw.upper/docs/architecture.md §2 "this module declares no remote capability"

dwupper.A3  [FOL]  ∀s. RouterBuilt(s) → ∃h. Registered(s,nUpper,h)
dwupper.A3.gloss  A built router holds a handler under upper.
dwupper.A3.origin  io.eventbob.example/io.eventbob.example.microlith.dw.upper/docs/architecture.md §4 "capabilities JAR in its own class loader and registers"
```

## 4. Transformations

```text
dwupper.T0  none: dwupper defines no Transformation; its runs move by StepDw (dw.A19)

dwupper.A4  [FOL][closed-world]  ∀s,s'. StepDwUpper(s,s') ↔ ⊥
dwupper.A4.gloss  StepDwUpper, the transition relation of dwupper, is empty; a run of this application moves by StepDw.
dwupper.A4.origin  dwupper.T0; io.eventbob.example/io.eventbob.example.microlith.dw.upper/docs/architecture.md §1 "Its sole architectural role is configuration and wiring"
```

## 5. Observations

[ground] fixes its states as constants, such as s0, or binds them by ∃ inside a run fact M_k ⊨ φ; it never binds a state by ∀, and it uses ∃ only inside a run fact. [∀ code-read] starts with ∀.

```text
dwupper.O1  [ground]  ∀j. SuppliedJar(j) ↔ j = dwuJarUpper
dwupper.O1.subject  io.eventbob.example.microlith.dw.upper.UpperApplication#bundle
dwupper.O1.file  io.eventbob.example/io.eventbob.example.microlith.dw.upper/src/main/java/io/eventbob/example/microlith/dw/upper/UpperApplication.java
dwupper.O1.token  List.of(Path.of("/capabilities/upper.jar")),
dwupper.O1.check  code-read
dwupper.O1.gloss  The EventBobBundle receives one capabilities JAR path. config.yml sets application port 8082 and admin port 8083; the acceptance image that runs it beside the echo application passes that configuration file. No symbol carries a port.

dwupper.O2  [ground]  ∀rc. ¬SuppliedRemote(rc)
dwupper.O2.subject  io.eventbob.example.microlith.dw.upper.UpperApplication#bundle
dwupper.O2.file  io.eventbob.example/io.eventbob.example.microlith.dw.upper/src/main/java/io/eventbob/example/microlith/dw/upper/UpperApplication.java
dwupper.O2.token  null
dwupper.O2.check  absence new RemoteCapability\(
dwupper.O2.gloss  The EventBobBundle receives null as its remote capability declarations, the only null of the file, which dw counts as not supplied (dw.V21); the file constructs no RemoteCapability.
```

## 6. Export

```text
dwupper.X1  consts dwuJarUpper, nUpper

dwupper.X2  sentence dwupper.A1

dwupper.X3  sentence dwupper.A2

dwupper.X4  sentence dwupper.A3
```

## 7. Mappings

```text
dwupper.M1  core: as in dw.M1–dw.M5; core sort Jar ↦ {j : Jar | SuppliedJar(j)}

dwupper.M2  dw: each symbol of the dw Export of dwupper.U1 keeps its name; dw unmapped: none
```

## 8. Scenarios

```text
dwupper.S0  none: dwupper composes no Transformation
```
