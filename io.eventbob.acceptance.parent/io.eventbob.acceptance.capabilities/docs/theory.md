# io.eventbob.acceptance.capabilities Theory

## 0. Identity

```text
caps.I1  artifactId = io.eventbob.acceptance.capabilities
caps.I1.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance.capabilities/pom.xml <artifactId>

caps.I2  packaging = jar
caps.I2.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance.capabilities/pom.xml <packaging>

caps.I3  kind = acceptance fixture: JARs that contribute capabilities or interceptors, one per classifier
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

caps.V13  const xPassOne : IName
caps.V13.gloss  the interceptor name pass-one, a code literal of this module
caps.V13.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance.capabilities/src/main/java/io/eventbob/acceptance/capabilities/interceptors/PassOneInterceptor.java "One of the two interceptors of the"

caps.V14  const xPassTwo : IName
caps.V14.gloss  the interceptor name pass-two, a code literal of this module
caps.V14.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance.capabilities/src/main/java/io/eventbob/acceptance/capabilities/interceptors/PassTwoInterceptor.java "The second interceptor of the"

caps.V15  const xFailing : IName
caps.V15.gloss  the interceptor name failing, a code literal of this module; an IName, distinct in sort from the capability name nFailing
caps.V15.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance.capabilities/src/main/java/io/eventbob/acceptance/capabilities/failinginterceptor/FailingInterceptor.java "Interceptor that cannot be created"

caps.V16  const xUnloadable : IName
caps.V16.gloss  the interceptor name unloadable, a code literal of this module; an IName, distinct in sort from the capability name nUnloadable
caps.V16.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance.capabilities/src/main/java/io/eventbob/acceptance/capabilities/unloadableinterceptor/UnloadableInterceptor.java "Interceptor whose class cannot be loaded"

caps.V17  const cPassOne : Class
caps.V17.gloss  the interceptor class PassOneInterceptor
caps.V17.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance.capabilities/src/main/java/io/eventbob/acceptance/capabilities/interceptors/PassOneInterceptor.java "public class PassOneInterceptor implements Interceptor"

caps.V18  const cPassTwo : Class
caps.V18.gloss  the interceptor class PassTwoInterceptor
caps.V18.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance.capabilities/src/main/java/io/eventbob/acceptance/capabilities/interceptors/PassTwoInterceptor.java "public class PassTwoInterceptor implements Interceptor"

caps.V19  const cFailingInterceptor : Class
caps.V19.gloss  the interceptor class FailingInterceptor
caps.V19.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance.capabilities/src/main/java/io/eventbob/acceptance/capabilities/failinginterceptor/FailingInterceptor.java "public class FailingInterceptor implements Interceptor"

caps.V20  const cUnloadableInterceptor : Class
caps.V20.gloss  the interceptor class UnloadableInterceptor
caps.V20.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance.capabilities/src/main/java/io/eventbob/acceptance/capabilities/unloadableinterceptor/UnloadableInterceptor.java "public class UnloadableInterceptor extends AbsentBase implements Interceptor"

caps.V21  const capsJarInterceptors : Jar
caps.V21.gloss  the JAR of classifier interceptors
caps.V21.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance.capabilities/pom.xml "<classifier>interceptors</classifier>"

caps.V22  const capsJarFailingInterceptor : Jar
caps.V22.gloss  the JAR of classifier failing-interceptor
caps.V22.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance.capabilities/pom.xml "<classifier>failing-interceptor</classifier>"

caps.V23  const capsJarUnloadableInterceptor : Jar
caps.V23.gloss  the JAR of classifier unloadable-interceptor
caps.V23.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance.capabilities/pom.xml "<classifier>unloadable-interceptor</classifier>"
```

## 3. Axioms

```text
caps.A0  none: caps has no spec document; its only axiom is the transition-closure axiom caps.A1 (§4)
```

## 4. Transformations

```text
caps.T0  none: caps defines no Transformation

caps.A1  [FOL][closed-world]  ∀s,s'. StepCaps(s,s') ↔ ⊥
caps.A1.gloss  StepCaps, the transition relation of caps, is empty; its handler and interceptor classes run inside the core Steps of the microlith that hosts their JAR (core.A25).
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

caps.O8  [ground]  ¬InJar(cAbsentBase,capsJarFailing) ∧ ¬InJar(cAbsentBase,capsJarSlow) ∧ ¬InJar(cAbsentBase,capsJarUnloadable) ∧ ¬InJar(cAbsentBase,capsJarEmpty) ∧ ¬InJar(cAbsentBase,capsJarInterceptors) ∧ ¬InJar(cAbsentBase,capsJarFailingInterceptor) ∧ ¬InJar(cAbsentBase,capsJarUnloadableInterceptor)
caps.O8.subject  io.eventbob.acceptance.capabilities#includes
caps.O8.file  io.eventbob.acceptance.parent/io.eventbob.acceptance.capabilities/pom.xml
caps.O8.token  <include>io/eventbob/acceptance/capabilities/unloadable/**</include>
caps.O8.check  absence <include>.*/absent/
caps.O8.gloss  No classifier execution includes the absent package. UnloadableCapability and UnloadableInterceptor extend AbsentBase, so loading either from its JAR fails with NoClassDefFoundError. The fault itself, that the class cannot be loaded, has no symbol in the core Export: core.V12 Loadable is not in core.X3.

caps.O9  [∀ code-read]  ∀c. InJar(c,capsJarEmpty) ↔ c = cUndeclared
caps.O9.subject  io.eventbob.acceptance.capabilities#includes
caps.O9.file  io.eventbob.acceptance.parent/io.eventbob.acceptance.capabilities/pom.xml
caps.O9.token  <include>io/eventbob/acceptance/capabilities/empty/**</include>
caps.O9.check  config
caps.O9.gloss  The empty classifier JAR includes only the empty package, whose one class is UndeclaredHandler.

caps.O10  [∀ code-read]  ∀n,x. ¬Declares(cUndeclared,n) ∧ ¬DeclaresIName(cUndeclared,x)
caps.O10.subject  io.eventbob.acceptance.capabilities.empty.UndeclaredHandler#UndeclaredHandler
caps.O10.file  io.eventbob.acceptance.parent/io.eventbob.acceptance.capabilities/src/main/java/io/eventbob/acceptance/capabilities/empty/UndeclaredHandler.java
caps.O10.token  public class UndeclaredHandler implements EventHandler
caps.O10.check  absence @Capability|@InterceptorName
caps.O10.gloss  UndeclaredHandler carries no capability declaration and no interceptor-name annotation, so it is Skipped (core.V33); with caps.O9, every class of the empty classifier JAR is skipped.

caps.O11  [∀ code-read]  ∀c. InJar(c,capsJarInterceptors) ↔ c = cPassOne ∨ c = cPassTwo
caps.O11.subject  io.eventbob.acceptance.capabilities#includes
caps.O11.file  io.eventbob.acceptance.parent/io.eventbob.acceptance.capabilities/pom.xml
caps.O11.token  <include>io/eventbob/acceptance/capabilities/interceptors/**</include>
caps.O11.check  config
caps.O11.gloss  The interceptors classifier JAR includes only the interceptors package, whose classes are PassOneInterceptor and PassTwoInterceptor; it contributes no capability.

caps.O12  [∀ code-read]  ∀n,x. (DeclaresIName(cPassOne,x) ↔ x = xPassOne) ∧ ¬Declares(cPassOne,n)
caps.O12.subject  io.eventbob.acceptance.capabilities.interceptors.PassOneInterceptor#PassOneInterceptor
caps.O12.file  io.eventbob.acceptance.parent/io.eventbob.acceptance.capabilities/src/main/java/io/eventbob/acceptance/capabilities/interceptors/PassOneInterceptor.java
caps.O12.token  @InterceptorName("pass-one")
caps.O12.check  code-read
caps.O12.gloss  PassOneInterceptor declares the interceptor name pass-one and carries no capability declaration; it passes the event on and returns the next step's result.

caps.O13  [∀ code-read]  ∀n,x. (DeclaresIName(cPassTwo,x) ↔ x = xPassTwo) ∧ ¬Declares(cPassTwo,n)
caps.O13.subject  io.eventbob.acceptance.capabilities.interceptors.PassTwoInterceptor#PassTwoInterceptor
caps.O13.file  io.eventbob.acceptance.parent/io.eventbob.acceptance.capabilities/src/main/java/io/eventbob/acceptance/capabilities/interceptors/PassTwoInterceptor.java
caps.O13.token  @InterceptorName("pass-two")
caps.O13.check  code-read
caps.O13.gloss  PassTwoInterceptor declares the interceptor name pass-two and carries no capability declaration; it passes the event on and returns the next step's result.

caps.O14  [∀ code-read]  ∀c. InJar(c,capsJarFailingInterceptor) ↔ c = cFailingInterceptor
caps.O14.subject  io.eventbob.acceptance.capabilities#includes
caps.O14.file  io.eventbob.acceptance.parent/io.eventbob.acceptance.capabilities/pom.xml
caps.O14.token  <include>io/eventbob/acceptance/capabilities/failinginterceptor/**</include>
caps.O14.check  config
caps.O14.gloss  The failing-interceptor classifier JAR includes only the failinginterceptor package, whose one class is FailingInterceptor.

caps.O15  [∀ code-read]  ∀n,x. (DeclaresIName(cFailingInterceptor,x) ↔ x = xFailing) ∧ ¬Declares(cFailingInterceptor,n)
caps.O15.subject  io.eventbob.acceptance.capabilities.failinginterceptor.FailingInterceptor#FailingInterceptor
caps.O15.file  io.eventbob.acceptance.parent/io.eventbob.acceptance.capabilities/src/main/java/io/eventbob/acceptance/capabilities/failinginterceptor/FailingInterceptor.java
caps.O15.token  @InterceptorName("failing")
caps.O15.check  code-read
caps.O15.gloss  FailingInterceptor declares the interceptor name failing and carries no capability declaration.

caps.O16  [∀ code-read]  ∀s,h. classOf(h) = cFailingInterceptor → ¬Instantiated(s,h)
caps.O16.subject  io.eventbob.acceptance.capabilities.failinginterceptor.FailingInterceptor#FailingInterceptor
caps.O16.file  io.eventbob.acceptance.parent/io.eventbob.acceptance.capabilities/src/main/java/io/eventbob/acceptance/capabilities/failinginterceptor/FailingInterceptor.java
caps.O16.token  throw new IllegalStateException("Simulated interceptor creation failure");
caps.O16.check  code-read
caps.O16.gloss  The constructor always throws IllegalStateException, so no FailingInterceptor instance exists. The fault itself has no symbol in the core Export: core.V40 Creatable is not in core.X3.

caps.O17  [∀ code-read]  ∀c. InJar(c,capsJarUnloadableInterceptor) ↔ c = cUnloadableInterceptor
caps.O17.subject  io.eventbob.acceptance.capabilities#includes
caps.O17.file  io.eventbob.acceptance.parent/io.eventbob.acceptance.capabilities/pom.xml
caps.O17.token  <include>io/eventbob/acceptance/capabilities/unloadableinterceptor/**</include>
caps.O17.check  config
caps.O17.gloss  The unloadable-interceptor classifier JAR includes only the unloadableinterceptor package, whose one class is UnloadableInterceptor.

caps.O18  [∀ code-read]  ∀n,x. (DeclaresIName(cUnloadableInterceptor,x) ↔ x = xUnloadable) ∧ ¬Declares(cUnloadableInterceptor,n)
caps.O18.subject  io.eventbob.acceptance.capabilities.unloadableinterceptor.UnloadableInterceptor#UnloadableInterceptor
caps.O18.file  io.eventbob.acceptance.parent/io.eventbob.acceptance.capabilities/src/main/java/io/eventbob/acceptance/capabilities/unloadableinterceptor/UnloadableInterceptor.java
caps.O18.token  @InterceptorName("unloadable")
caps.O18.check  code-read
caps.O18.gloss  UnloadableInterceptor declares the interceptor name unloadable and carries no capability declaration; it extends AbsentBase, which caps.O8 keeps out of every classifier JAR, so its class cannot be loaded. That fault has no symbol in the core Export: core.V12 Loadable is not in core.X3.
```

## 6. Export

```text
caps.X1  consts nFailing, nSlow, nUnloadable, cFailing, cSlow, cUnloadable, cUndeclared, cAbsentBase, capsJarFailing, capsJarSlow, capsJarUnloadable, capsJarEmpty, xPassOne, xPassTwo, xFailing, xUnloadable, cPassOne, cPassTwo, cFailingInterceptor, cUnloadableInterceptor, capsJarInterceptors, capsJarFailingInterceptor, capsJarUnloadableInterceptor
```

## 7. Mappings

```text
caps.M1  core: each symbol of core.X1–core.X18 keeps its name; core unmapped: none
```

## 8. Scenarios

```text
caps.S0  none: caps composes no Transformation
```
