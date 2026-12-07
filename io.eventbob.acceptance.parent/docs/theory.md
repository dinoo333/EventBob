# io.eventbob.acceptance.parent Theory

## 0. Identity

```text
accp.I1  artifactId = io.eventbob.acceptance.parent
accp.I1.origin  io.eventbob.acceptance.parent/pom.xml <artifactId>

accp.I2  packaging = pom
accp.I2.origin  io.eventbob.acceptance.parent/pom.xml <packaging>

accp.I3  kind = aggregator of the acceptance modules
accp.I3.origin  io.eventbob.acceptance.parent/pom.xml <modules>
```

## 1. Imports

```text
accp.U1  brc: io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.common/docs/theory.md, no Export (brc.X0); membership only
accp.U1.origin  io.eventbob.acceptance.parent/pom.xml <module> io.eventbob.acceptance.broken.common

accp.U2  brdw: io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.dw/docs/theory.md, Export brdw.X1–brdw.X2
accp.U2.origin  io.eventbob.acceptance.parent/pom.xml <module> io.eventbob.acceptance.broken.dw

accp.U3  brsp: io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.spring/docs/theory.md, Export brsp.X1–brsp.X2
accp.U3.origin  io.eventbob.acceptance.parent/pom.xml <module> io.eventbob.acceptance.broken.spring

accp.U4  decoy: io.eventbob.acceptance.parent/io.eventbob.acceptance.decoy.upper/docs/theory.md, no Export (decoy.X0); membership only
accp.U4.origin  io.eventbob.acceptance.parent/pom.xml <module> io.eventbob.acceptance.decoy.upper

accp.U5  caps: io.eventbob.acceptance.parent/io.eventbob.acceptance.capabilities/docs/theory.md, Export caps.X1
accp.U5.origin  io.eventbob.acceptance.parent/pom.xml <module> io.eventbob.acceptance.capabilities

accp.U6  acc: io.eventbob.acceptance.parent/io.eventbob.acceptance/docs/theory.md, Export acc.X1–acc.X2 [evidence-only]
accp.U6.gloss  acc imports core, dw and spring through test-scope dependencies only (acc.U1–acc.U3); its Export stays evidence-only through accp.
accp.U6.origin  io.eventbob.acceptance.parent/pom.xml <module> io.eventbob.acceptance
```

## 2. Signature

```text
accp.V0  none: accp declares no symbol
```

## 3. Axioms

```text
accp.A0  none: accp states no axiom; its only axiom is the transition-closure axiom accp.A1 (§4)
```

## 4. Transformations

```text
accp.T0  none: accp defines no Transformation

accp.A1  [FOL][closed-world]  ∀s,s'. StepAccp(s,s') ↔ ⊥
accp.A1.gloss  StepAccp, the transition relation of accp, is empty; an aggregator has no run of its own.
accp.A1.origin  method: transition closure of a module without a use case of its own (accp.T0); io.eventbob.acceptance.parent/pom.xml "Parent POM for the acceptance tests"
```

## 5. Observations

accp states no Observation.

## 6. Export

```text
accp.X1  brdw.X1–brdw.X2

accp.X2  brsp.X1–brsp.X2

accp.X3  caps.X1

accp.X4  acc.X1–acc.X2 [evidence-only]
```

## 7. Mappings

```text
accp.M0  none: accp passes each member Export through under its own names
```

## 8. Scenarios

```text
accp.S0  none: accp composes no Transformation
```
