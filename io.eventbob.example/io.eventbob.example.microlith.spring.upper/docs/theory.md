# io.eventbob.example.microlith.spring.upper Theory

## 0. Identity

```text
spupper.I1  artifactId = io.eventbob.example.microlith.spring.upper
spupper.I1.origin  io.eventbob.example/io.eventbob.example.microlith.spring.upper/pom.xml <artifactId>

spupper.I2  packaging = jar
spupper.I2.origin  io.eventbob.example/io.eventbob.example.microlith.spring.upper/pom.xml <packaging>

spupper.I3  kind = microlith application, Spring-hosted
spupper.I3.origin  io.eventbob.example/io.eventbob.example.microlith.spring.upper/pom.xml "Spring Boot microlith application with upper capability"
```

## 1. Imports

```text
spupper.U1  spring: io.eventbob.spring/docs/theory.md, Export spring.X1–spring.X17 and spring.X20–spring.X22; spring.X18 under [HS1] only; spring.X19 under [HS2] only; under the Mappings of §7
spupper.U1.origin  io.eventbob.example/io.eventbob.example.microlith.spring.upper/pom.xml <dependency> io.eventbob.spring, compile scope

spupper.U2  core: io.eventbob.core/docs/theory.md, Export core.X1–core.X18, under the Mappings of §7
spupper.U2.gloss  spupper reaches core only through its dependency on io.eventbob.spring, which depends on io.eventbob.core in compile scope.
spupper.U2.origin  io.eventbob.example/io.eventbob.example.microlith.spring.upper/pom.xml <dependency> io.eventbob.spring, compile scope; io.eventbob.spring/pom.xml <dependency> io.eventbob.core, compile scope
```

## 2. Signature

```text
spupper.V1  const spuJarUpper : Jar
spupper.V1.gloss  the capabilities JAR at /capabilities/upper.jar, as this application supplies it
spupper.V1.origin  io.eventbob.example/io.eventbob.example.microlith.spring.upper/src/main/java/io/eventbob/example/microlith/spring/upper/UpperApplication.java "Define the capabilities JARs to load"

spupper.V2  const nUpper : Name
spupper.V2.gloss  the capability name upper, a code literal of the hosted capability
spupper.V2.origin  io.eventbob.example/io.eventbob.example.microlith.spring.upper/src/main/java/io/eventbob/example/microlith/spring/upper/UpperApplication.java "This Spring Boot microlith hosts the upper capability from the capabilities JAR"
```

## 3. Axioms

```text
spupper.A0  none: spupper has no spec document; its only axiom is the transition-closure axiom spupper.A1 (§4)
```

## 4. Transformations

```text
spupper.T0  none: spupper defines no Transformation; its runs move by StepSpring (spring.A16)

spupper.A1  [FOL][closed-world]  ∀s,s'. StepSpringUpper(s,s') ↔ ⊥
spupper.A1.gloss  StepSpringUpper, the transition relation of spupper, is empty; a run of this application moves by StepSpring.
spupper.A1.origin  method: transition closure of a module without a use case of its own (spupper.T0); io.eventbob.example/io.eventbob.example.microlith.spring.upper/pom.xml "Spring Boot microlith application with upper capability"
```

## 5. Observations

[ground] fixes its states as constants, such as s0, or binds them by ∃ inside a run fact M_k ⊨ φ; it never binds a state by ∀, and it uses ∃ only inside a run fact. [∀ code-read] starts with ∀.

```text
spupper.O1  [ground]  ∀j. SuppliedJar(j) ↔ j = spuJarUpper
spupper.O1.subject  io.eventbob.example.microlith.spring.upper.UpperApplication#handlerJarPaths
spupper.O1.file  io.eventbob.example/io.eventbob.example.microlith.spring.upper/src/main/java/io/eventbob/example/microlith/spring/upper/UpperApplication.java
spupper.O1.token  return List.of(Path.of("/capabilities/upper.jar"));
spupper.O1.check  code-read
spupper.O1.gloss  The capabilities JAR path bean holds one path. application.properties sets server.port=8081, the port that the Spring echo application's remote declaration names. No symbol carries a port.

spupper.O2  [ground]  ∀rc. ¬SuppliedRemote(rc)
spupper.O2.subject  io.eventbob.example.microlith.spring.upper.UpperApplication#handlerJarPaths
spupper.O2.file  io.eventbob.example/io.eventbob.example.microlith.spring.upper/src/main/java/io/eventbob/example/microlith/spring/upper/UpperApplication.java
spupper.O2.token  public List<Path> handlerJarPaths()
spupper.O2.check  absence RemoteCapability
spupper.O2.gloss  The application declares no remote capability declaration bean, which Spring counts as not supplied (spring.V16).
```

## 6. Export

```text
spupper.X1  consts spuJarUpper, nUpper
```

## 7. Mappings

```text
spupper.M1  core: as in spring.M1–spring.M5; core sort Jar ↦ {j : Jar | SuppliedJar(j)}

spupper.M2  spring: each symbol of the spring Export of spupper.U1 keeps its name; spring unmapped: none
```

## 8. Scenarios

```text
spupper.S0  none: spupper composes no Transformation
```
