# io.eventbob.acceptance.broken.spring Theory

## 0. Identity

```text
brsp.I1  artifactId = io.eventbob.acceptance.broken.spring
brsp.I1.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.spring/pom.xml <artifactId>

brsp.I2  packaging = jar
brsp.I2.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.spring/pom.xml <packaging>

brsp.I3  kind = acceptance fixture: microlith application, Spring-hosted, whose JARs BROKEN_MODE selects
brsp.I3.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.spring/pom.xml <description>
```

## 1. Imports

```text
brsp.U1  spring: io.eventbob.spring/docs/theory.md, Export spring.X1–spring.X17 and spring.X20–spring.X25; spring.X18 under [HS1] only; spring.X19 under [HS2] only; under the Mappings of §7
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

brsp.V13  const M_brsIntOnly : Mod(core ∪ spring)
brsp.V13.gloss  a run of the broken Spring application with BROKEN_MODE interceptors-only
brsp.V13.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.spring/src/main/java/io/eventbob/acceptance/broken/spring/BrokenEchoApplication.java "return BrokenMode.capabilitiesJars();"; io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.common/src/main/java/io/eventbob/acceptance/broken/common/BrokenMode.java "public static final String INTERCEPTORS_ONLY"

brsp.V14  const M_brsDupInt : Mod(core ∪ spring)
brsp.V14.gloss  a run of the broken Spring application with BROKEN_MODE duplicate-interceptor
brsp.V14.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.spring/src/main/java/io/eventbob/acceptance/broken/spring/BrokenEchoApplication.java "return BrokenMode.capabilitiesJars();"; io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.common/src/main/java/io/eventbob/acceptance/broken/common/BrokenMode.java "public static final String DUPLICATE_INTERCEPTOR"

brsp.V15  const M_brsIntFail : Mod(core ∪ spring)
brsp.V15.gloss  a run of the broken Spring application with BROKEN_MODE interceptor-failure
brsp.V15.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.spring/src/main/java/io/eventbob/acceptance/broken/spring/BrokenEchoApplication.java "return BrokenMode.capabilitiesJars();"; io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.common/src/main/java/io/eventbob/acceptance/broken/common/BrokenMode.java "public static final String INTERCEPTOR_FAILURE"

brsp.V16  const M_brsIntUnloadable : Mod(core ∪ spring)
brsp.V16.gloss  a run of the broken Spring application with BROKEN_MODE interceptor-unloadable
brsp.V16.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.spring/src/main/java/io/eventbob/acceptance/broken/spring/BrokenEchoApplication.java "return BrokenMode.capabilitiesJars();"; io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.common/src/main/java/io/eventbob/acceptance/broken/common/BrokenMode.java "public static final String INTERCEPTOR_UNLOADABLE"

brsp.V17  const M_brsIntBeside : Mod(core ∪ spring)
brsp.V17.gloss  a run of the broken Spring application with BROKEN_MODE intercepted-without-aspects
brsp.V17.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.spring/src/main/java/io/eventbob/acceptance/broken/spring/BrokenEchoApplication.java "return BrokenMode.capabilitiesJars();"; io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.common/src/main/java/io/eventbob/acceptance/broken/common/BrokenMode.java "public static final String INTERCEPTED_WITHOUT_ASPECTS"

brsp.V18  const brsJarInterceptors : Jar
brsp.V18.gloss  the JAR at /capabilities/interceptors.jar, as this application supplies it
brsp.V18.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.common/src/main/java/io/eventbob/acceptance/broken/common/BrokenMode.java "/capabilities/interceptors.jar"

brsp.V19  const brsJarInterceptorsCopy : Jar
brsp.V19.gloss  the JAR at /capabilities/interceptors-copy.jar, as this application supplies it
brsp.V19.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.common/src/main/java/io/eventbob/acceptance/broken/common/BrokenMode.java "/capabilities/interceptors-copy.jar"

brsp.V20  const brsJarFailingInterceptor : Jar
brsp.V20.gloss  the JAR at /capabilities/failing-interceptor.jar, as this application supplies it
brsp.V20.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.common/src/main/java/io/eventbob/acceptance/broken/common/BrokenMode.java "/capabilities/failing-interceptor.jar"

brsp.V21  const brsJarUnloadableInterceptor : Jar
brsp.V21.gloss  the JAR at /capabilities/unloadable-interceptor.jar, as this application supplies it
brsp.V21.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.common/src/main/java/io/eventbob/acceptance/broken/common/BrokenMode.java "/capabilities/unloadable-interceptor.jar"
brsp.V22  const M_brsIntercepted : Mod(core ∪ spring)
brsp.V22.gloss  a run of the broken Spring application with BROKEN_MODE intercepted
brsp.V22.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.spring/src/main/java/io/eventbob/acceptance/broken/spring/BrokenEchoApplication.java "return BrokenMode.capabilitiesJars();"; io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.common/src/main/java/io/eventbob/acceptance/broken/common/BrokenMode.java "public static final String INTERCEPTED"

brsp.V23  const brsJarProbe : Jar
brsp.V23.gloss  the JAR at /capabilities/probe.jar, as this application supplies it
brsp.V23.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.common/src/main/java/io/eventbob/acceptance/broken/common/BrokenMode.java "/capabilities/probe.jar"

brsp.V24  const brsJarProbeInterceptors : Jar
brsp.V24.gloss  the JAR at /capabilities/probe-interceptors.jar, as this application supplies it
brsp.V24.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.common/src/main/java/io/eventbob/acceptance/broken/common/BrokenMode.java "/capabilities/probe-interceptors.jar"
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
brsp.O1.gloss  Under every BROKEN_MODE, the JAR path bean returns BrokenMode.capabilitiesJars(), and the application declares no remote capability declaration bean, which Spring counts as not supplied (spring.V16). The application sets no aspects location; Spring binds the EVENTBOB_ASPECTS_LOCATION environment variable to the property eventbob.aspects.location, so LocationGiven (spring.V24) holds exactly when the test that starts the run sets it. An unset or unknown BROKEN_MODE makes the bean method throw IllegalStateException while the context refreshes; no constant names such a run. application.properties excludes the DataSource and Flyway auto-configuration and sets no port.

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
brsp.O6.gloss  The mode lists no path, which Spring counts as not supplied (spring.V16); with brsp.O1, no handler source supplies a capability.

brsp.O7  [ground]  M_brsEmptyJar ⊨ ∀j. SuppliedJar(j) ↔ j = brsJarEmpty
brsp.O7.subject  io.eventbob.acceptance.broken.common.BrokenMode#capabilitiesJars
brsp.O7.file  io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.common/src/main/java/io/eventbob/acceptance/broken/common/BrokenMode.java
brsp.O7.token  case EMPTY_JAR -> List.of(Path.of("/capabilities/empty.jar"));
brsp.O7.check  code-read
brsp.O7.gloss  The mode lists one path, /capabilities/empty.jar.

brsp.O8  [ground]  M_brsIntOnly ⊨ ∀j. SuppliedJar(j) ↔ j = brsJarInterceptors
brsp.O8.subject  io.eventbob.acceptance.broken.common.BrokenMode#capabilitiesJars
brsp.O8.file  io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.common/src/main/java/io/eventbob/acceptance/broken/common/BrokenMode.java
brsp.O8.token  case INTERCEPTORS_ONLY -> List.of(Path.of("/capabilities/interceptors.jar"));
brsp.O8.check  code-read
brsp.O8.gloss  The mode lists one path, /capabilities/interceptors.jar.

brsp.O9  [ground]  M_brsDupInt ⊨ (∀j. SuppliedJar(j) ↔ j = brsJarEcho ∨ j = brsJarInterceptors ∨ j = brsJarInterceptorsCopy) ∧ brsJarInterceptors ≠ brsJarInterceptorsCopy
brsp.O9.subject  io.eventbob.acceptance.broken.common.BrokenMode#capabilitiesJars
brsp.O9.file  io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.common/src/main/java/io/eventbob/acceptance/broken/common/BrokenMode.java
brsp.O9.token  case DUPLICATE_INTERCEPTOR -> List.of(Path.of("/capabilities/echo.jar"),
brsp.O9.check  code-read
brsp.O9.gloss  The mode lists three distinct paths, /capabilities/echo.jar, /capabilities/interceptors.jar and /capabilities/interceptors-copy.jar, in that order. Which JAR each path holds is set by the acceptance image, not by this module.

brsp.O10  [ground]  M_brsIntFail ⊨ ∀j. SuppliedJar(j) ↔ j = brsJarEcho ∨ j = brsJarFailingInterceptor
brsp.O10.subject  io.eventbob.acceptance.broken.common.BrokenMode#capabilitiesJars
brsp.O10.file  io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.common/src/main/java/io/eventbob/acceptance/broken/common/BrokenMode.java
brsp.O10.token  Path.of("/capabilities/failing-interceptor.jar"));
brsp.O10.check  code-read
brsp.O10.gloss  The mode lists two paths, /capabilities/echo.jar and /capabilities/failing-interceptor.jar.

brsp.O11  [ground]  M_brsIntUnloadable ⊨ ∀j. SuppliedJar(j) ↔ j = brsJarEcho ∨ j = brsJarUnloadableInterceptor
brsp.O11.subject  io.eventbob.acceptance.broken.common.BrokenMode#capabilitiesJars
brsp.O11.file  io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.common/src/main/java/io/eventbob/acceptance/broken/common/BrokenMode.java
brsp.O11.token  Path.of("/capabilities/unloadable-interceptor.jar"));
brsp.O11.check  code-read
brsp.O11.gloss  The mode lists two paths, /capabilities/echo.jar and /capabilities/unloadable-interceptor.jar.

brsp.O12  [ground]  M_brsIntBeside ⊨ ∀j. SuppliedJar(j) ↔ j = brsJarEcho ∨ j = brsJarInterceptors
brsp.O12.subject  io.eventbob.acceptance.broken.common.BrokenMode#capabilitiesJars
brsp.O12.file  io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.common/src/main/java/io/eventbob/acceptance/broken/common/BrokenMode.java
brsp.O12.token  case INTERCEPTED_WITHOUT_ASPECTS -> List.of(Path.of("/capabilities/echo.jar"),
brsp.O12.check  code-read
brsp.O12.gloss  The mode lists two paths, /capabilities/echo.jar and /capabilities/interceptors.jar. The application supplies no aspects configuration.
brsp.O13  [ground]  M_brsIntercepted ⊨ ∀j. SuppliedJar(j) ↔ j = brsJarProbe ∨ j = brsJarProbeInterceptors
brsp.O13.subject  io.eventbob.acceptance.broken.common.BrokenMode#capabilitiesJars
brsp.O13.file  io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.common/src/main/java/io/eventbob/acceptance/broken/common/BrokenMode.java
brsp.O13.token  case INTERCEPTED -> List.of(Path.of("/capabilities/probe.jar"),
brsp.O13.check  code-read
brsp.O13.gloss  The mode lists two paths, /capabilities/probe.jar and /capabilities/probe-interceptors.jar. Each run of this mode gets its aspects configuration, or none, from the test that starts it (brsp.O1).
```

## 6. Export

```text
brsp.X1  consts M_brsDup, M_brsCapFail, M_brsUnloadable, M_brsSlow, M_brsNoCaps, M_brsEmptyJar, M_brsIntOnly, M_brsDupInt, M_brsIntFail, M_brsIntUnloadable, M_brsIntBeside, M_brsIntercepted

brsp.X2  consts brsJarEcho, brsJarEchoCopy, brsJarFailing, brsJarUnloadable, brsJarSlow, brsJarEmpty, brsJarInterceptors, brsJarInterceptorsCopy, brsJarFailingInterceptor, brsJarUnloadableInterceptor, brsJarProbe, brsJarProbeInterceptors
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
