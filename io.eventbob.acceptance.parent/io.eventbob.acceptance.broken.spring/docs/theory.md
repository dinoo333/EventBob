# io.eventbob.acceptance.broken.spring Theory

## 0. Identity

```text
brsp.I1  artifactId = io.eventbob.acceptance.broken.spring
brsp.I1.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.spring/pom.xml <artifactId>

brsp.I2  packaging = jar
brsp.I2.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.spring/pom.xml <packaging>

brsp.I3  kind = acceptance fixture: microlith application, Spring-hosted, whose capabilities JARs BROKEN_MODE selects
brsp.I3.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.spring/pom.xml <description>
```

## 1. Imports

```text
brsp.U1  spring: io.eventbob.spring/docs/theory.md, Export spring.X1–spring.X17 and spring.X20–spring.X22; spring.X18 under [HS1] only; spring.X19 under [HS2] only; under the Mappings of §7
brsp.U1.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.spring/pom.xml <dependency> io.eventbob.spring, compile scope

brsp.U2  core: io.eventbob.core/docs/theory.md, Export core.X1–core.X18, under the Mappings of §7
brsp.U2.gloss  brsp reaches core only through its dependency on io.eventbob.spring, which depends on io.eventbob.core in compile scope.
brsp.U2.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.spring/pom.xml <dependency> io.eventbob.spring, compile scope; io.eventbob.spring/pom.xml <dependency> io.eventbob.core, compile scope

brsp.U3  brc: io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.common/docs/theory.md, no Export (brc.X0)
brsp.U3.gloss  brsp runs the BrokenMode code of brc; brc declares no symbol, so the capabilities JARs of each mode are Observations of brsp.
brsp.U3.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.spring/pom.xml <dependency> io.eventbob.acceptance.broken.common, compile scope
```

## 2. Signature

```text
brsp.V1  const M_brsDup : Mod(core ∪ spring)
brsp.V1.gloss  a run of the broken Spring application with BROKEN_MODE duplicate-capability; each brsp run constant names one run, a structure for the imported signature, and brsp.O<n> states M ⊨ φ about it
brsp.V1.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.spring/src/main/java/io/eventbob/acceptance/broken/spring/BrokenEchoApplication.java "return BrokenMode.capabilitiesJars();"; io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.common/src/main/java/io/eventbob/acceptance/broken/common/BrokenMode.java "public static final String DUPLICATE_CAPABILITY"

brsp.V2  const M_brsCapFail : Mod(core ∪ spring)
brsp.V2.gloss  a run of the broken Spring application with BROKEN_MODE capability-failure
brsp.V2.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.spring/src/main/java/io/eventbob/acceptance/broken/spring/BrokenEchoApplication.java "return BrokenMode.capabilitiesJars();"; io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.common/src/main/java/io/eventbob/acceptance/broken/common/BrokenMode.java "public static final String CAPABILITY_FAILURE"

brsp.V3  const M_brsUnloadable : Mod(core ∪ spring)
brsp.V3.gloss  a run of the broken Spring application with BROKEN_MODE capability-unloadable
brsp.V3.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.spring/src/main/java/io/eventbob/acceptance/broken/spring/BrokenEchoApplication.java "return BrokenMode.capabilitiesJars();"; io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.common/src/main/java/io/eventbob/acceptance/broken/common/BrokenMode.java "public static final String CAPABILITY_UNLOADABLE"

brsp.V4  const M_brsSlow : Mod(core ∪ spring)
brsp.V4.gloss  a run of the broken Spring application with BROKEN_MODE slow
brsp.V4.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.spring/src/main/java/io/eventbob/acceptance/broken/spring/BrokenEchoApplication.java "return BrokenMode.capabilitiesJars();"; io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.common/src/main/java/io/eventbob/acceptance/broken/common/BrokenMode.java "public static final String SLOW"

brsp.V5  const M_brsNoCaps : Mod(core ∪ spring)
brsp.V5.gloss  a run of the broken Spring application with BROKEN_MODE no-capabilities
brsp.V5.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.spring/src/main/java/io/eventbob/acceptance/broken/spring/BrokenEchoApplication.java "return BrokenMode.capabilitiesJars();"; io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.common/src/main/java/io/eventbob/acceptance/broken/common/BrokenMode.java "public static final String NO_CAPABILITIES"

brsp.V6  const M_brsEmptyJar : Mod(core ∪ spring)
brsp.V6.gloss  a run of the broken Spring application with BROKEN_MODE empty-jar
brsp.V6.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.spring/src/main/java/io/eventbob/acceptance/broken/spring/BrokenEchoApplication.java "return BrokenMode.capabilitiesJars();"; io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.common/src/main/java/io/eventbob/acceptance/broken/common/BrokenMode.java "public static final String EMPTY_JAR"

brsp.V7  const brsJarEcho : Jar
brsp.V7.gloss  the capabilities JAR at /capabilities/echo.jar, as this application supplies it
brsp.V7.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.common/src/main/java/io/eventbob/acceptance/broken/common/BrokenMode.java "/capabilities/echo.jar"

brsp.V8  const brsJarEchoCopy : Jar
brsp.V8.gloss  the capabilities JAR at /capabilities/echo-copy.jar, as this application supplies it
brsp.V8.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.common/src/main/java/io/eventbob/acceptance/broken/common/BrokenMode.java "/capabilities/echo-copy.jar"

brsp.V9  const brsJarFailing : Jar
brsp.V9.gloss  the capabilities JAR at /capabilities/failing.jar, as this application supplies it
brsp.V9.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.common/src/main/java/io/eventbob/acceptance/broken/common/BrokenMode.java "/capabilities/failing.jar"

brsp.V10  const brsJarUnloadable : Jar
brsp.V10.gloss  the capabilities JAR at /capabilities/unloadable.jar, as this application supplies it
brsp.V10.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.common/src/main/java/io/eventbob/acceptance/broken/common/BrokenMode.java "/capabilities/unloadable.jar"

brsp.V11  const brsJarSlow : Jar
brsp.V11.gloss  the capabilities JAR at /capabilities/slow.jar, as this application supplies it
brsp.V11.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.common/src/main/java/io/eventbob/acceptance/broken/common/BrokenMode.java "/capabilities/slow.jar"

brsp.V12  const brsJarEmpty : Jar
brsp.V12.gloss  the capabilities JAR at /capabilities/empty.jar, as this application supplies it
brsp.V12.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.common/src/main/java/io/eventbob/acceptance/broken/common/BrokenMode.java "/capabilities/empty.jar"
```

## 3. Axioms

```text
brsp.A0  none: brsp has no spec document; its only axiom is the transition-closure axiom brsp.A1 (§4)
```

## 4. Transformations

```text
brsp.T0  none: brsp defines no Transformation; its runs move by StepSpring (spring.A16)

brsp.A1  [FOL][closed-world]  ∀s,s'. StepBrokenSpring(s,s') ↔ ⊥
brsp.A1.gloss  StepBrokenSpring, the transition relation of brsp, is empty; a run of this application moves by StepSpring.
brsp.A1.origin  method: transition closure of a module without a use case of its own (brsp.T0); io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.spring/pom.xml "Spring-only broken-image application"
```

## 5. Observations

[ground] fixes its states as constants, such as s0, or binds them by ∃ inside a run fact M_k ⊨ φ; it never binds a state by ∀, and it uses ∃ only inside a run fact. [∀ code-read] starts with ∀.

```text
brsp.O1  [ground]  ∀rc. ¬SuppliedRemote(rc)
brsp.O1.subject  io.eventbob.acceptance.broken.spring.BrokenEchoApplication#handlerJarPaths
brsp.O1.file  io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.spring/src/main/java/io/eventbob/acceptance/broken/spring/BrokenEchoApplication.java
brsp.O1.token  return BrokenMode.capabilitiesJars();
brsp.O1.check  absence RemoteCapability
brsp.O1.gloss  Under every BROKEN_MODE, the capabilities JAR path bean returns BrokenMode.capabilitiesJars(), and the application declares no remote capability declaration bean, which Spring counts as not supplied (spring.V16). An unset or unknown BROKEN_MODE makes the bean method throw IllegalStateException while the context refreshes; no constant names such a run. application.properties excludes the DataSource and Flyway auto-configuration and sets no port.

brsp.O2  [ground]  M_brsDup ⊨ (∀j. SuppliedJar(j) ↔ j = brsJarEcho ∨ j = brsJarEchoCopy) ∧ brsJarEcho ≠ brsJarEchoCopy
brsp.O2.subject  io.eventbob.acceptance.broken.common.BrokenMode#capabilitiesJars
brsp.O2.file  io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.common/src/main/java/io/eventbob/acceptance/broken/common/BrokenMode.java
brsp.O2.token  Path.of("/capabilities/echo.jar"), Path.of("/capabilities/echo-copy.jar"));
brsp.O2.check  code-read
brsp.O2.gloss  The mode lists two distinct paths, /capabilities/echo.jar and /capabilities/echo-copy.jar, in that order. Which JAR each path holds is set by the acceptance image, not by this module.

brsp.O3  [ground]  M_brsCapFail ⊨ ∀j. SuppliedJar(j) ↔ j = brsJarFailing
brsp.O3.subject  io.eventbob.acceptance.broken.common.BrokenMode#capabilitiesJars
brsp.O3.file  io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.common/src/main/java/io/eventbob/acceptance/broken/common/BrokenMode.java
brsp.O3.token  case CAPABILITY_FAILURE -> List.of(Path.of("/capabilities/failing.jar"));
brsp.O3.check  code-read
brsp.O3.gloss  The mode lists one path, /capabilities/failing.jar.

brsp.O4  [ground]  M_brsUnloadable ⊨ ∀j. SuppliedJar(j) ↔ j = brsJarUnloadable
brsp.O4.subject  io.eventbob.acceptance.broken.common.BrokenMode#capabilitiesJars
brsp.O4.file  io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.common/src/main/java/io/eventbob/acceptance/broken/common/BrokenMode.java
brsp.O4.token  case CAPABILITY_UNLOADABLE -> List.of(Path.of("/capabilities/unloadable.jar"));
brsp.O4.check  code-read
brsp.O4.gloss  The mode lists one path, /capabilities/unloadable.jar.

brsp.O5  [ground]  M_brsSlow ⊨ ∀j. SuppliedJar(j) ↔ j = brsJarSlow
brsp.O5.subject  io.eventbob.acceptance.broken.common.BrokenMode#capabilitiesJars
brsp.O5.file  io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.common/src/main/java/io/eventbob/acceptance/broken/common/BrokenMode.java
brsp.O5.token  case SLOW -> List.of(Path.of("/capabilities/slow.jar"));
brsp.O5.check  code-read
brsp.O5.gloss  The mode lists one path, /capabilities/slow.jar.

brsp.O6  [ground]  M_brsNoCaps ⊨ ∀j. ¬SuppliedJar(j)
brsp.O6.subject  io.eventbob.acceptance.broken.common.BrokenMode#capabilitiesJars
brsp.O6.file  io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.common/src/main/java/io/eventbob/acceptance/broken/common/BrokenMode.java
brsp.O6.token  case NO_CAPABILITIES -> List.of();
brsp.O6.check  code-read
brsp.O6.gloss  The mode lists no path, which Spring counts as not supplied (spring.V16); with brsp.O1, the run is supplied no handler source.

brsp.O7  [ground]  M_brsEmptyJar ⊨ ∀j. SuppliedJar(j) ↔ j = brsJarEmpty
brsp.O7.subject  io.eventbob.acceptance.broken.common.BrokenMode#capabilitiesJars
brsp.O7.file  io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.common/src/main/java/io/eventbob/acceptance/broken/common/BrokenMode.java
brsp.O7.token  case EMPTY_JAR -> List.of(Path.of("/capabilities/empty.jar"));
brsp.O7.check  code-read
brsp.O7.gloss  The mode lists one path, /capabilities/empty.jar.
```

## 6. Export

```text
brsp.X1  consts M_brsDup, M_brsCapFail, M_brsUnloadable, M_brsSlow, M_brsNoCaps, M_brsEmptyJar

brsp.X2  consts brsJarEcho, brsJarEchoCopy, brsJarFailing, brsJarUnloadable, brsJarSlow, brsJarEmpty
```

## 7. Mappings

```text
brsp.M1  core: as in spring.M1–spring.M5; core sort Jar ↦ {j : Jar | SuppliedJar(j)}

brsp.M2  spring: each symbol of the spring Export of brsp.U1 keeps its name; spring unmapped: none

brsp.M3  brc: none; brc exports no symbol
```

## 8. Scenarios

```text
brsp.S0  none: brsp composes no Transformation
```
