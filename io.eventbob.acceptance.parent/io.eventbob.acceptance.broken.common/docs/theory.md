# io.eventbob.acceptance.broken.common Theory

## 0. Identity

```text
brc.I1  artifactId = io.eventbob.acceptance.broken.common
brc.I1.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.common/pom.xml <artifactId>

brc.I2  packaging = jar
brc.I2.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.common/pom.xml <packaging>

brc.I3  kind = acceptance fixture: BROKEN_MODE selection of the capabilities JARs of the broken applications
brc.I3.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.common/pom.xml <description>
```

## 1. Imports

```text
brc.U0  none: brc has no io.eventbob dependency; its pom names no dependency
```

## 2. Signature

```text
brc.V0  none: brc declares no symbol
```

## 3. Axioms

```text
brc.A0  none: brc has no spec document; its only axiom is the transition-closure axiom brc.A1 (§4)
```

## 4. Transformations

```text
brc.T0  none: brc defines no Transformation

brc.A1  [FOL][closed-world]  ∀s,s'. StepBrokenCommon(s,s') ↔ ⊥
brc.A1.gloss  StepBrokenCommon, the transition relation of brc, is empty; BrokenMode runs inside the broken applications that call it.
brc.A1.origin  method: transition closure of a module without a use case of its own (brc.T0); io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.common/pom.xml "Depends on neither"
```

## 5. Observations

brc states no Observation. The capabilities JARs that each BROKEN_MODE selects are Observations of the applications that host them (brdw, brsp).

## 6. Export

```text
brc.X0  none: brc exports no symbol and claims no EventBob contract
```

## 7. Mappings

```text
brc.M0  none: brc imports no theory
```

## 8. Scenarios

```text
brc.S0  none: brc composes no Transformation
```
