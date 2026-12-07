# io.eventbob.acceptance.broken.dw Theory

## 0. Identity

```text
brdw.I1  artifactId = io.eventbob.acceptance.broken.dw
brdw.I1.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.dw/pom.xml <artifactId>

brdw.I2  packaging = jar
brdw.I2.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.dw/pom.xml <packaging>

brdw.I3  kind = acceptance fixture: microlith application, Dropwizard-hosted, whose capabilities JARs BROKEN_MODE selects
brdw.I3.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.dw/pom.xml <description>
```

## 1. Imports

```text
brdw.U1  dw: io.eventbob.dropwizard/docs/theory.md, Export dw.X1–dw.X20 and dw.X23–dw.X25; dw.X21 under [HS1] only; dw.X22 under [HS2] only; under the Mappings of §7
brdw.U1.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.dw/pom.xml <dependency> io.eventbob.dropwizard, compile scope

brdw.U2  core: io.eventbob.core/docs/theory.md, Export core.X1–core.X18, under the Mappings of §7
brdw.U2.gloss  brdw reaches core only through its dependency on io.eventbob.dropwizard, which depends on io.eventbob.core in compile scope.
brdw.U2.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.dw/pom.xml <dependency> io.eventbob.dropwizard, compile scope; io.eventbob.dropwizard/pom.xml <dependency> io.eventbob.core, compile scope

brdw.U3  brc: io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.common/docs/theory.md, no Export (brc.X0)
brdw.U3.gloss  brdw runs the BrokenMode code of brc; brc declares no symbol, so the capabilities JARs of each mode are Observations of brdw.
brdw.U3.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.dw/pom.xml <dependency> io.eventbob.acceptance.broken.common, compile scope
```

## 2. Signature

```text
brdw.V1  const M_brdDup : Mod(core ∪ dw)
brdw.V1.gloss  a run of the broken Dropwizard application with BROKEN_MODE duplicate-capability; each brdw run constant names one run, a structure for the imported signature, and brdw.O<n> states M ⊨ φ about it
brdw.V1.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.dw/src/main/java/io/eventbob/acceptance/broken/dw/BrokenEchoApplication.java "new EventBobBundle(BrokenMode.capabilitiesJars(), null)"; io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.common/src/main/java/io/eventbob/acceptance/broken/common/BrokenMode.java "public static final String DUPLICATE_CAPABILITY"

brdw.V2  const M_brdCapFail : Mod(core ∪ dw)
brdw.V2.gloss  a run of the broken Dropwizard application with BROKEN_MODE capability-failure
brdw.V2.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.dw/src/main/java/io/eventbob/acceptance/broken/dw/BrokenEchoApplication.java "new EventBobBundle(BrokenMode.capabilitiesJars(), null)"; io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.common/src/main/java/io/eventbob/acceptance/broken/common/BrokenMode.java "public static final String CAPABILITY_FAILURE"

brdw.V3  const M_brdUnloadable : Mod(core ∪ dw)
brdw.V3.gloss  a run of the broken Dropwizard application with BROKEN_MODE capability-unloadable
brdw.V3.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.dw/src/main/java/io/eventbob/acceptance/broken/dw/BrokenEchoApplication.java "new EventBobBundle(BrokenMode.capabilitiesJars(), null)"; io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.common/src/main/java/io/eventbob/acceptance/broken/common/BrokenMode.java "public static final String CAPABILITY_UNLOADABLE"

brdw.V4  const M_brdSlow : Mod(core ∪ dw)
brdw.V4.gloss  a run of the broken Dropwizard application with BROKEN_MODE slow
brdw.V4.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.dw/src/main/java/io/eventbob/acceptance/broken/dw/BrokenEchoApplication.java "new EventBobBundle(BrokenMode.capabilitiesJars(), null)"; io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.common/src/main/java/io/eventbob/acceptance/broken/common/BrokenMode.java "public static final String SLOW"

brdw.V5  const M_brdNoCaps : Mod(core ∪ dw)
brdw.V5.gloss  a run of the broken Dropwizard application with BROKEN_MODE no-capabilities
brdw.V5.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.dw/src/main/java/io/eventbob/acceptance/broken/dw/BrokenEchoApplication.java "new EventBobBundle(BrokenMode.capabilitiesJars(), null)"; io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.common/src/main/java/io/eventbob/acceptance/broken/common/BrokenMode.java "public static final String NO_CAPABILITIES"

brdw.V6  const M_brdEmptyJar : Mod(core ∪ dw)
brdw.V6.gloss  a run of the broken Dropwizard application with BROKEN_MODE empty-jar
brdw.V6.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.dw/src/main/java/io/eventbob/acceptance/broken/dw/BrokenEchoApplication.java "new EventBobBundle(BrokenMode.capabilitiesJars(), null)"; io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.common/src/main/java/io/eventbob/acceptance/broken/common/BrokenMode.java "public static final String EMPTY_JAR"

brdw.V7  const brdJarEcho : Jar
brdw.V7.gloss  the capabilities JAR at /capabilities/echo.jar, as this application supplies it
brdw.V7.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.common/src/main/java/io/eventbob/acceptance/broken/common/BrokenMode.java "/capabilities/echo.jar"

brdw.V8  const brdJarEchoCopy : Jar
brdw.V8.gloss  the capabilities JAR at /capabilities/echo-copy.jar, as this application supplies it
brdw.V8.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.common/src/main/java/io/eventbob/acceptance/broken/common/BrokenMode.java "/capabilities/echo-copy.jar"

brdw.V9  const brdJarFailing : Jar
brdw.V9.gloss  the capabilities JAR at /capabilities/failing.jar, as this application supplies it
brdw.V9.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.common/src/main/java/io/eventbob/acceptance/broken/common/BrokenMode.java "/capabilities/failing.jar"

brdw.V10  const brdJarUnloadable : Jar
brdw.V10.gloss  the capabilities JAR at /capabilities/unloadable.jar, as this application supplies it
brdw.V10.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.common/src/main/java/io/eventbob/acceptance/broken/common/BrokenMode.java "/capabilities/unloadable.jar"

brdw.V11  const brdJarSlow : Jar
brdw.V11.gloss  the capabilities JAR at /capabilities/slow.jar, as this application supplies it
brdw.V11.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.common/src/main/java/io/eventbob/acceptance/broken/common/BrokenMode.java "/capabilities/slow.jar"

brdw.V12  const brdJarEmpty : Jar
brdw.V12.gloss  the capabilities JAR at /capabilities/empty.jar, as this application supplies it
brdw.V12.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.common/src/main/java/io/eventbob/acceptance/broken/common/BrokenMode.java "/capabilities/empty.jar"
```

## 3. Axioms

```text
brdw.A0  none: brdw has no spec document; its only axiom is the transition-closure axiom brdw.A1 (§4)
```

## 4. Transformations

```text
brdw.T0  none: brdw defines no Transformation; its runs move by StepDw (dw.A19)

brdw.A1  [FOL][closed-world]  ∀s,s'. StepBrokenDw(s,s') ↔ ⊥
brdw.A1.gloss  StepBrokenDw, the transition relation of brdw, is empty; a run of this application moves by StepDw.
brdw.A1.origin  method: transition closure of a module without a use case of its own (brdw.T0); io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.dw/pom.xml "Dropwizard-only broken-image application"
```

## 5. Observations

[ground] fixes its states as constants, such as s0, or binds them by ∃ inside a run fact M_k ⊨ φ; it never binds a state by ∀, and it uses ∃ only inside a run fact. [∀ code-read] starts with ∀.

```text
brdw.O1  [ground]  ∀rc. ¬SuppliedRemote(rc)
brdw.O1.subject  io.eventbob.acceptance.broken.dw.BrokenEchoApplication#bundle
brdw.O1.file  io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.dw/src/main/java/io/eventbob/acceptance/broken/dw/BrokenEchoApplication.java
brdw.O1.token  new EventBobBundle(BrokenMode.capabilitiesJars(), null);
brdw.O1.check  code-read
brdw.O1.gloss  Under every BROKEN_MODE, the EventBobBundle receives BrokenMode.capabilitiesJars() as its capabilities JAR paths and null as its remote capability list, which dw counts as not supplied (dw.V21). An unset or unknown BROKEN_MODE makes capabilitiesJars throw IllegalStateException when the application object is created, before the bundle runs; no constant names such a run. The acceptance image starts the application with server and no configuration file.

brdw.O2  [ground]  M_brdDup ⊨ (∀j. SuppliedJar(j) ↔ j = brdJarEcho ∨ j = brdJarEchoCopy) ∧ brdJarEcho ≠ brdJarEchoCopy
brdw.O2.subject  io.eventbob.acceptance.broken.common.BrokenMode#capabilitiesJars
brdw.O2.file  io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.common/src/main/java/io/eventbob/acceptance/broken/common/BrokenMode.java
brdw.O2.token  Path.of("/capabilities/echo.jar"), Path.of("/capabilities/echo-copy.jar"));
brdw.O2.check  code-read
brdw.O2.gloss  The mode lists two distinct paths, /capabilities/echo.jar and /capabilities/echo-copy.jar, in that order. Which JAR each path holds is set by the acceptance image, not by this module.

brdw.O3  [ground]  M_brdCapFail ⊨ ∀j. SuppliedJar(j) ↔ j = brdJarFailing
brdw.O3.subject  io.eventbob.acceptance.broken.common.BrokenMode#capabilitiesJars
brdw.O3.file  io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.common/src/main/java/io/eventbob/acceptance/broken/common/BrokenMode.java
brdw.O3.token  case CAPABILITY_FAILURE -> List.of(Path.of("/capabilities/failing.jar"));
brdw.O3.check  code-read
brdw.O3.gloss  The mode lists one path, /capabilities/failing.jar.

brdw.O4  [ground]  M_brdUnloadable ⊨ ∀j. SuppliedJar(j) ↔ j = brdJarUnloadable
brdw.O4.subject  io.eventbob.acceptance.broken.common.BrokenMode#capabilitiesJars
brdw.O4.file  io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.common/src/main/java/io/eventbob/acceptance/broken/common/BrokenMode.java
brdw.O4.token  case CAPABILITY_UNLOADABLE -> List.of(Path.of("/capabilities/unloadable.jar"));
brdw.O4.check  code-read
brdw.O4.gloss  The mode lists one path, /capabilities/unloadable.jar.

brdw.O5  [ground]  M_brdSlow ⊨ ∀j. SuppliedJar(j) ↔ j = brdJarSlow
brdw.O5.subject  io.eventbob.acceptance.broken.common.BrokenMode#capabilitiesJars
brdw.O5.file  io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.common/src/main/java/io/eventbob/acceptance/broken/common/BrokenMode.java
brdw.O5.token  case SLOW -> List.of(Path.of("/capabilities/slow.jar"));
brdw.O5.check  code-read
brdw.O5.gloss  The mode lists one path, /capabilities/slow.jar.

brdw.O6  [ground]  M_brdNoCaps ⊨ ∀j. ¬SuppliedJar(j)
brdw.O6.subject  io.eventbob.acceptance.broken.common.BrokenMode#capabilitiesJars
brdw.O6.file  io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.common/src/main/java/io/eventbob/acceptance/broken/common/BrokenMode.java
brdw.O6.token  case NO_CAPABILITIES -> List.of();
brdw.O6.check  code-read
brdw.O6.gloss  The mode lists no path, which dw counts as not supplied (dw.V21); with brdw.O1, the run is supplied no handler source.

brdw.O7  [ground]  M_brdEmptyJar ⊨ ∀j. SuppliedJar(j) ↔ j = brdJarEmpty
brdw.O7.subject  io.eventbob.acceptance.broken.common.BrokenMode#capabilitiesJars
brdw.O7.file  io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.common/src/main/java/io/eventbob/acceptance/broken/common/BrokenMode.java
brdw.O7.token  case EMPTY_JAR -> List.of(Path.of("/capabilities/empty.jar"));
brdw.O7.check  code-read
brdw.O7.gloss  The mode lists one path, /capabilities/empty.jar.
```

## 6. Export

```text
brdw.X1  consts M_brdDup, M_brdCapFail, M_brdUnloadable, M_brdSlow, M_brdNoCaps, M_brdEmptyJar

brdw.X2  consts brdJarEcho, brdJarEchoCopy, brdJarFailing, brdJarUnloadable, brdJarSlow, brdJarEmpty
```

## 7. Mappings

```text
brdw.M1  core: as in dw.M1–dw.M5; core sort Jar ↦ {j : Jar | SuppliedJar(j)}

brdw.M2  dw: each symbol of the dw Export of brdw.U1 keeps its name; dw unmapped: none

brdw.M3  brc: none; brc exports no symbol
```

## 8. Scenarios

```text
brdw.S0  none: brdw composes no Transformation
```
