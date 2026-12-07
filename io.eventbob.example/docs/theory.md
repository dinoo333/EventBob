# io.eventbob.example Theory

## 0. Identity

```text
ex.I1  artifactId = io.eventbob.example
ex.I1.origin  io.eventbob.example/pom.xml <artifactId>

ex.I2  packaging = pom
ex.I2.origin  io.eventbob.example/pom.xml <packaging>

ex.I3  kind = aggregator of the example modules
ex.I3.origin  io.eventbob.example/pom.xml <modules>
```

## 1. Imports

```text
ex.U1  lower: io.eventbob.example/io.eventbob.example.lower/docs/theory.md, Export lower.X1
ex.U1.origin  io.eventbob.example/pom.xml <module> io.eventbob.example.lower

ex.U2  upper: io.eventbob.example/io.eventbob.example.upper/docs/theory.md, Export upper.X1
ex.U2.origin  io.eventbob.example/pom.xml <module> io.eventbob.example.upper

ex.U3  echo: io.eventbob.example/io.eventbob.example.echo/docs/theory.md, Export echo.X1–echo.X2
ex.U3.origin  io.eventbob.example/pom.xml <module> io.eventbob.example.echo

ex.U4  specho: io.eventbob.example/io.eventbob.example.microlith.spring.echo/docs/theory.md, Export specho.X1–specho.X5
ex.U4.origin  io.eventbob.example/pom.xml <module> io.eventbob.example.microlith.spring.echo

ex.U5  spupper: io.eventbob.example/io.eventbob.example.microlith.spring.upper/docs/theory.md, Export spupper.X1
ex.U5.origin  io.eventbob.example/pom.xml <module> io.eventbob.example.microlith.spring.upper

ex.U6  dwecho: io.eventbob.example/io.eventbob.example.microlith.dw.echo/docs/theory.md, Export dwecho.X1–dwecho.X5
ex.U6.origin  io.eventbob.example/pom.xml <module> io.eventbob.example.microlith.dw.echo

ex.U7  dwupper: io.eventbob.example/io.eventbob.example.microlith.dw.upper/docs/theory.md, Export dwupper.X1–dwupper.X4
ex.U7.origin  io.eventbob.example/pom.xml <module> io.eventbob.example.microlith.dw.upper
```

## 2. Signature

```text
ex.V0  none: ex declares no symbol
```

## 3. Axioms

```text
ex.A0  none: ex states no axiom; its only axiom is the transition-closure axiom ex.A1 (§4)
```

## 4. Transformations

```text
ex.T0  none: ex defines no Transformation

ex.A1  [FOL][closed-world]  ∀s,s'. StepEx(s,s') ↔ ⊥
ex.A1.gloss  StepEx, the transition relation of ex, is empty; an aggregator has no run of its own.
ex.A1.origin  method: transition closure of a module without a use case of its own (ex.T0); io.eventbob.example/pom.xml "Parent POM for the examples"
```

## 5. Observations

ex states no Observation.

## 6. Export

```text
ex.X1  lower.X1

ex.X2  upper.X1

ex.X3  echo.X1–echo.X2

ex.X4  specho.X1–specho.X5

ex.X5  spupper.X1

ex.X6  dwecho.X1–dwecho.X5

ex.X7  dwupper.X1–dwupper.X4
```

## 7. Mappings

```text
ex.M0  none: ex passes each member Export through under its own names
```

## 8. Scenarios

```text
ex.S0  none: ex composes no Transformation
```
