# io.eventbob.example.lower Theory

## 0. Identity

```text
lower.I1  artifactId = io.eventbob.example.lower
lower.I1.origin  io.eventbob.example/io.eventbob.example.lower/pom.xml <artifactId>

lower.I2  packaging = jar
lower.I2.origin  io.eventbob.example/io.eventbob.example.lower/pom.xml (no <packaging>: the Maven default)

lower.I3  kind = capabilities JAR
lower.I3.origin  docs/architecture.md §3 "Layer: Capabilities JARs"
```

## 1. Imports

```text
lower.U1  core: io.eventbob.core/docs/theory.md, Export core.X1–core.X18, under the Mappings of §7
lower.U1.origin  io.eventbob.example/io.eventbob.example.lower/pom.xml <dependency> io.eventbob.core, provided scope
```

## 2. Signature

```text
lower.V1  const nLower : Name
lower.V1.gloss  the capability name lower, a code literal of this module
lower.V1.origin  io.eventbob.example/io.eventbob.example.lower/src/main/java/io/eventbob/example/lower/LowerHandler.java "Handler that provides lowercase transformation capability"

lower.V2  const cLower : Class
lower.V2.gloss  the handler class LowerHandler
lower.V2.origin  io.eventbob.example/io.eventbob.example.lower/src/main/java/io/eventbob/example/lower/LowerHandler.java "public class LowerHandler implements EventHandler"
```

## 3. Axioms

```text
lower.A0  none: lower has no spec document; its only axiom is the transition-closure axiom lower.A1 (§4)
```

## 4. Transformations

```text
lower.T0  none: lower defines no Transformation

lower.A1  [FOL][closed-world]  ∀s,s'. StepLower(s,s') ↔ ⊥
lower.A1.gloss  StepLower, the transition relation of lower, is empty; the lower handler runs inside the core Steps of the microlith that hosts it (core.A25).
lower.A1.origin  method: transition closure of a module without a use case of its own (lower.T0); io.eventbob.example/io.eventbob.example.lower/pom.xml "Example service implementing toLowerCase capability"
```

## 5. Observations

[ground] fixes its states as constants, such as s0, or binds them by ∃ inside a run fact M_k ⊨ φ; it never binds a state by ∀, and it uses ∃ only inside a run fact. [∀ code-read] starts with ∀. A subject <Class>#<Class> names the class declaration: its annotations, its header and its members.

```text
lower.O1  [ground]  Declares(cLower,nLower)
lower.O1.subject  io.eventbob.example.lower.LowerHandler#LowerHandler
lower.O1.file  io.eventbob.example/io.eventbob.example.lower/src/main/java/io/eventbob/example/lower/LowerHandler.java
lower.O1.token  @Capability("lower")
lower.O1.check  code-read
lower.O1.gloss  LowerHandler carries one capability declaration, lower.

lower.O2  [∀ code-read]  ∀n. Declares(cLower,n) → n = nLower
lower.O2.subject  io.eventbob.example.lower.LowerHandler#LowerHandler
lower.O2.file  io.eventbob.example/io.eventbob.example.lower/src/main/java/io/eventbob/example/lower/LowerHandler.java
lower.O2.token  @Capability("lower")
lower.O2.check  absence @Capability\("(?!lower"\))
lower.O2.gloss  LowerHandler declares no other capability name. It answers with the String payload lowercased and sends no event; a non-String payload raises ClassCastException and a null payload NullPointerException. No symbol carries the payload.
```

## 6. Export

```text
lower.X1  consts nLower, cLower
```

## 7. Mappings

```text
lower.M1  core: each symbol of core.X1–core.X18 keeps its name; core unmapped: none
```

## 8. Scenarios

```text
lower.S0  none: lower composes no Transformation
```
