# io.eventbob.example.upper Theory

## 0. Identity

```text
upper.I1  artifactId = io.eventbob.example.upper
upper.I1.origin  io.eventbob.example/io.eventbob.example.upper/pom.xml <artifactId>

upper.I2  packaging = jar
upper.I2.origin  io.eventbob.example/io.eventbob.example.upper/pom.xml (no <packaging>: the Maven default)

upper.I3  kind = capabilities JAR
upper.I3.origin  docs/architecture.md §3 "Layer: Capabilities JARs"
```

## 1. Imports

```text
upper.U1  core: io.eventbob.core/docs/theory.md, Export core.X1–core.X18, under the Mappings of §7
upper.U1.origin  io.eventbob.example/io.eventbob.example.upper/pom.xml <dependency> io.eventbob.core, provided scope
```

## 2. Signature

```text
upper.V1  const nUpper : Name
upper.V1.gloss  the capability name upper, a code literal of this module
upper.V1.origin  io.eventbob.example/io.eventbob.example.upper/src/main/java/io/eventbob/example/upper/UpperHandler.java "Handler that provides uppercase transformation capability"

upper.V2  const cUpper : Class
upper.V2.gloss  the handler class UpperHandler
upper.V2.origin  io.eventbob.example/io.eventbob.example.upper/src/main/java/io/eventbob/example/upper/UpperHandler.java "public class UpperHandler implements EventHandler"
```

## 3. Axioms

```text
upper.A0  none: upper has no spec document; its only axiom is the transition-closure axiom upper.A1 (§4)
```

## 4. Transformations

```text
upper.T0  none: upper defines no Transformation

upper.A1  [FOL][closed-world]  ∀s,s'. StepUpper(s,s') ↔ ⊥
upper.A1.gloss  StepUpper, the transition relation of upper, is empty; the upper handler runs inside the core Steps of the microlith that hosts it (core.A25).
upper.A1.origin  method: transition closure of a module without a use case of its own (upper.T0); io.eventbob.example/io.eventbob.example.upper/pom.xml "Example service implementing toUpperCase capability"
```

## 5. Observations

[ground] fixes its states as constants, such as s0, or binds them by ∃ inside a run fact M_k ⊨ φ; it never binds a state by ∀, and it uses ∃ only inside a run fact. [∀ code-read] starts with ∀. A subject <Class>#<Class> names the class declaration: its annotations, its header and its members.

```text
upper.O1  [ground]  Declares(cUpper,nUpper)
upper.O1.subject  io.eventbob.example.upper.UpperHandler#UpperHandler
upper.O1.file  io.eventbob.example/io.eventbob.example.upper/src/main/java/io/eventbob/example/upper/UpperHandler.java
upper.O1.token  @Capability("upper")
upper.O1.check  code-read
upper.O1.gloss  UpperHandler carries one capability declaration, upper.

upper.O2  [∀ code-read]  ∀n. Declares(cUpper,n) → n = nUpper
upper.O2.subject  io.eventbob.example.upper.UpperHandler#UpperHandler
upper.O2.file  io.eventbob.example/io.eventbob.example.upper/src/main/java/io/eventbob/example/upper/UpperHandler.java
upper.O2.token  @Capability("upper")
upper.O2.check  absence @Capability\("(?!upper"\))
upper.O2.gloss  UpperHandler declares no other capability name. It answers with the String payload uppercased and sends no event; a non-String payload raises ClassCastException and a null payload NullPointerException. No symbol carries the payload.
```

## 6. Export

```text
upper.X1  consts nUpper, cUpper
```

## 7. Mappings

```text
upper.M1  core: each symbol of core.X1–core.X18 keeps its name; core unmapped: none
```

## 8. Scenarios

```text
upper.S0  none: upper composes no Transformation
```
