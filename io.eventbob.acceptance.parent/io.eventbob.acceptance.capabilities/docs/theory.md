# io.eventbob.acceptance.capabilities Theory

## 0. Identity

```text
caps.I1  artifactId = io.eventbob.acceptance.capabilities
caps.I1.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance.capabilities/pom.xml <artifactId>

caps.I2  packaging = jar
caps.I2.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance.capabilities/pom.xml <packaging>

caps.I3  kind = acceptance fixture: capabilities JARs, one per classifier
caps.I3.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance.capabilities/pom.xml <description>
```

## 1. Imports

```text
caps.U1  core: io.eventbob.core/docs/theory.md, Export core.X1–core.X18, under the Mappings of §7
caps.U1.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance.capabilities/pom.xml <dependency> io.eventbob.core, provided scope
```

## 2. Signature

```text
caps.V1  const nFailing : Name
caps.V1.gloss  the capability name failing, a code literal of this module
caps.V1.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance.capabilities/src/main/java/io/eventbob/acceptance/capabilities/failing/FailingCapability.java "Capability that cannot be created"

caps.V2  const nSlow : Name
caps.V2.gloss  the capability name slow, a code literal of this module
caps.V2.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance.capabilities/src/main/java/io/eventbob/acceptance/capabilities/slow/SlowCapability.java "Capability that responds after a fixed delay"

caps.V3  const nUnloadable : Name
caps.V3.gloss  the capability name unloadable, a code literal of this module
caps.V3.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance.capabilities/src/main/java/io/eventbob/acceptance/capabilities/unloadable/UnloadableCapability.java "Capability whose class cannot be loaded"

caps.V4  const cFailing : Class
caps.V4.gloss  the handler class FailingCapability
caps.V4.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance.capabilities/src/main/java/io/eventbob/acceptance/capabilities/failing/FailingCapability.java "public class FailingCapability implements EventHandler"

caps.V5  const cSlow : Class
caps.V5.gloss  the handler class SlowCapability
caps.V5.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance.capabilities/src/main/java/io/eventbob/acceptance/capabilities/slow/SlowCapability.java "public class SlowCapability implements EventHandler"

caps.V6  const cUnloadable : Class
caps.V6.gloss  the handler class UnloadableCapability
caps.V6.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance.capabilities/src/main/java/io/eventbob/acceptance/capabilities/unloadable/UnloadableCapability.java "public class UnloadableCapability extends AbsentBase implements EventHandler"

caps.V7  const cUndeclared : Class
caps.V7.gloss  the handler class UndeclaredHandler
caps.V7.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance.capabilities/src/main/java/io/eventbob/acceptance/capabilities/empty/UndeclaredHandler.java "public class UndeclaredHandler implements EventHandler"

caps.V8  const cAbsentBase : Class
caps.V8.gloss  the class AbsentBase, the superclass of UnloadableCapability
caps.V8.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance.capabilities/src/main/java/io/eventbob/acceptance/capabilities/absent/AbsentBase.java "public abstract class AbsentBase"

caps.V9  const capsJarFailing : Jar
caps.V9.gloss  the capabilities JAR of classifier failing
caps.V9.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance.capabilities/pom.xml "<classifier>failing</classifier>"

caps.V10  const capsJarSlow : Jar
caps.V10.gloss  the capabilities JAR of classifier slow
caps.V10.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance.capabilities/pom.xml "<classifier>slow</classifier>"

caps.V11  const capsJarUnloadable : Jar
caps.V11.gloss  the capabilities JAR of classifier unloadable
caps.V11.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance.capabilities/pom.xml "<classifier>unloadable</classifier>"

caps.V12  const capsJarEmpty : Jar
caps.V12.gloss  the capabilities JAR of classifier empty
caps.V12.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance.capabilities/pom.xml "<classifier>empty</classifier>"
```

## 3. Axioms

```text
caps.A0  none: caps has no spec document; its only axiom is the transition-closure axiom caps.A1 (§4)
```

## 4. Transformations

```text
caps.T0  none: caps defines no Transformation

caps.A1  [FOL][closed-world]  ∀s,s'. StepCaps(s,s') ↔ ⊥
caps.A1.gloss  StepCaps, the transition relation of caps, is empty; its handler classes run inside the core Steps of the microlith that hosts their JAR (core.A25).
caps.A1.origin  method: transition closure of a module without a use case of its own (caps.T0); io.eventbob.acceptance.parent/io.eventbob.acceptance.capabilities/pom.xml "Capabilities JARs used by the acceptance tests, one per classifier"
```

## 5. Observations

[ground] fixes its states as constants, such as s0, or binds them by ∃ inside a run fact M_k ⊨ φ; it never binds a state by ∀, and it uses ∃ only inside a run fact. [∀ code-read] starts with ∀. A subject <Class>#<Class> names the class declaration: its annotations, its header and its members.

```text
caps.O1  [∀ code-read]  ∀c. InJar(c,capsJarFailing) ↔ c = cFailing
caps.O1.subject  io.eventbob.acceptance.capabilities#includes
caps.O1.file  io.eventbob.acceptance.parent/io.eventbob.acceptance.capabilities/pom.xml
caps.O1.token  <include>io/eventbob/acceptance/capabilities/failing/**</include>
caps.O1.check  config
caps.O1.gloss  The failing classifier JAR includes only the failing package, whose one class is FailingCapability.

caps.O2  [∀ code-read]  ∀n. Declares(cFailing,n) ↔ n = nFailing
caps.O2.subject  io.eventbob.acceptance.capabilities.failing.FailingCapability#FailingCapability
caps.O2.file  io.eventbob.acceptance.parent/io.eventbob.acceptance.capabilities/src/main/java/io/eventbob/acceptance/capabilities/failing/FailingCapability.java
caps.O2.token  @Capability("failing")
caps.O2.check  code-read
caps.O2.gloss  FailingCapability carries one capability declaration, failing.

caps.O3  [∀ code-read]  ∀s,h. classOf(h) = cFailing → ¬Instantiated(s,h)
caps.O3.subject  io.eventbob.acceptance.capabilities.failing.FailingCapability#FailingCapability
caps.O3.file  io.eventbob.acceptance.parent/io.eventbob.acceptance.capabilities/src/main/java/io/eventbob/acceptance/capabilities/failing/FailingCapability.java
caps.O3.token  throw new IllegalStateException("Simulated capability creation failure");
caps.O3.check  code-read
caps.O3.gloss  The constructor always throws IllegalStateException, so no FailingCapability instance exists. The fault itself, that the class cannot be created, has no symbol in the core Export: core.V40 Creatable is not in core.X3.

caps.O4  [∀ code-read]  ∀c. InJar(c,capsJarSlow) ↔ c = cSlow
caps.O4.subject  io.eventbob.acceptance.capabilities#includes
caps.O4.file  io.eventbob.acceptance.parent/io.eventbob.acceptance.capabilities/pom.xml
caps.O4.token  <include>io/eventbob/acceptance/capabilities/slow/**</include>
caps.O4.check  config
caps.O4.gloss  The slow classifier JAR includes only the slow package, whose one class is SlowCapability.

caps.O5  [∀ code-read]  ∀n. Declares(cSlow,n) ↔ n = nSlow
caps.O5.subject  io.eventbob.acceptance.capabilities.slow.SlowCapability#SlowCapability
caps.O5.file  io.eventbob.acceptance.parent/io.eventbob.acceptance.capabilities/src/main/java/io/eventbob/acceptance/capabilities/slow/SlowCapability.java
caps.O5.token  @Capability("slow")
caps.O5.check  code-read
caps.O5.gloss  SlowCapability carries one capability declaration, slow. It prints "slow capability started", waits 5000 ms, then answers with payload "slow capability finished"; an interrupt during the wait raises EventHandlingException. No symbol carries the delay.

caps.O6  [∀ code-read]  ∀c. InJar(c,capsJarUnloadable) ↔ c = cUnloadable
caps.O6.subject  io.eventbob.acceptance.capabilities#includes
caps.O6.file  io.eventbob.acceptance.parent/io.eventbob.acceptance.capabilities/pom.xml
caps.O6.token  <include>io/eventbob/acceptance/capabilities/unloadable/**</include>
caps.O6.check  config
caps.O6.gloss  The unloadable classifier JAR includes only the unloadable package, whose one class is UnloadableCapability.

caps.O7  [∀ code-read]  ∀n. Declares(cUnloadable,n) ↔ n = nUnloadable
caps.O7.subject  io.eventbob.acceptance.capabilities.unloadable.UnloadableCapability#UnloadableCapability
caps.O7.file  io.eventbob.acceptance.parent/io.eventbob.acceptance.capabilities/src/main/java/io/eventbob/acceptance/capabilities/unloadable/UnloadableCapability.java
caps.O7.token  @Capability("unloadable")
caps.O7.check  code-read
caps.O7.gloss  UnloadableCapability carries one capability declaration, unloadable.

caps.O8  [ground]  ¬InJar(cAbsentBase,capsJarFailing) ∧ ¬InJar(cAbsentBase,capsJarSlow) ∧ ¬InJar(cAbsentBase,capsJarUnloadable) ∧ ¬InJar(cAbsentBase,capsJarEmpty)
caps.O8.subject  io.eventbob.acceptance.capabilities#includes
caps.O8.file  io.eventbob.acceptance.parent/io.eventbob.acceptance.capabilities/pom.xml
caps.O8.token  <include>io/eventbob/acceptance/capabilities/unloadable/**</include>
caps.O8.check  absence <include>.*/absent/
caps.O8.gloss  No classifier execution includes the absent package. UnloadableCapability extends AbsentBase, so loading it from its JAR fails with NoClassDefFoundError. The fault itself, that the class cannot be loaded, has no symbol in the core Export: core.V12 Loadable is not in core.X3.

caps.O9  [∀ code-read]  ∀c. InJar(c,capsJarEmpty) ↔ c = cUndeclared
caps.O9.subject  io.eventbob.acceptance.capabilities#includes
caps.O9.file  io.eventbob.acceptance.parent/io.eventbob.acceptance.capabilities/pom.xml
caps.O9.token  <include>io/eventbob/acceptance/capabilities/empty/**</include>
caps.O9.check  config
caps.O9.gloss  The empty classifier JAR includes only the empty package, whose one class is UndeclaredHandler.

caps.O10  [∀ code-read]  ∀n. ¬Declares(cUndeclared,n)
caps.O10.subject  io.eventbob.acceptance.capabilities.empty.UndeclaredHandler#UndeclaredHandler
caps.O10.file  io.eventbob.acceptance.parent/io.eventbob.acceptance.capabilities/src/main/java/io/eventbob/acceptance/capabilities/empty/UndeclaredHandler.java
caps.O10.token  public class UndeclaredHandler implements EventHandler
caps.O10.check  absence @Capability
caps.O10.gloss  UndeclaredHandler carries no capability declaration, so it is Skipped (core.V33); with caps.O9, every class of the empty classifier JAR is skipped.
```

## 6. Export

```text
caps.X1  consts nFailing, nSlow, nUnloadable, cFailing, cSlow, cUnloadable, cUndeclared, cAbsentBase, capsJarFailing, capsJarSlow, capsJarUnloadable, capsJarEmpty
```

## 7. Mappings

```text
caps.M1  core: each symbol of core.X1–core.X18 keeps its name; core unmapped: none
```

## 8. Scenarios

```text
caps.S0  none: caps composes no Transformation
```
