# io.eventbob.acceptance.decoy.upper Theory

## 0. Identity

```text
decoy.I1  artifactId = io.eventbob.acceptance.decoy.upper
decoy.I1.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance.decoy.upper/pom.xml <artifactId>

decoy.I2  packaging = jar
decoy.I2.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance.decoy.upper/pom.xml <packaging>

decoy.I3  kind = acceptance fixture: a non-EventBob HTTP application that stands in for the remote microlith that serves the upper capability
decoy.I3.gloss  It runs no EventBob code. The MODE environment variable selects HTTP 404, HTTP 500, a port that is never opened, or HTTP 200 after 1500 ms.
decoy.I3.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance.decoy.upper/pom.xml <description>
```

## 1. Imports

```text
decoy.U0  none: decoy depends on the JDK only; its pom names no io.eventbob dependency
```

## 2. Signature

```text
decoy.V0  none: decoy declares no symbol
```

## 3. Axioms

```text
decoy.A0  none: decoy has no spec document; its only axiom is the transition-closure axiom decoy.A1 (§4)
```

## 4. Transformations

```text
decoy.T0  none: decoy defines no Transformation

decoy.A1  [FOL][closed-world]  ∀s,s'. StepDecoy(s,s') ↔ ⊥
decoy.A1.gloss  StepDecoy, the transition relation of decoy, is empty; decoy runs no EventBob Step.
decoy.A1.origin  method: transition closure of a module without a use case of its own (decoy.T0); io.eventbob.acceptance.parent/io.eventbob.acceptance.decoy.upper/pom.xml "this module runs no EventBob code whatsoever"
```

## 5. Observations

decoy states no Observation. The replies that the echo microlith builds from the decoy's answers are Observations of acc.

## 6. Export

```text
decoy.X0  none: decoy exports no symbol and claims no EventBob contract
```

## 7. Mappings

```text
decoy.M0  none: decoy imports no theory
```

## 8. Scenarios

```text
decoy.S0  none: decoy composes no Transformation
```
