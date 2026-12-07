# EventBob Theory Conclusions

Each Conclusion states a claim φ about the 19 theories: docs/theory.md and every <module>/docs/theory.md. T is the spec
theory without Goals and without Observations. Obs is the set of all Observations.

- Verdict (about T): PROVEN (T ⊢ φ), DISPROVEN (T ⊢ ¬φ), UNPROVEN (neither), PROVEN UNDER ASSUMPTIONS (T ∪ Δ ⊢ φ),
  CONTRADICTED (T ⊢ ⊥). The pre-verdicts are INEXPRESSIBLE (the logic cannot state φ) and UNSOURCED (no spec defines its symbols).
- Conformance (about Obs only): CONFIRMED (Obs ⊢ φ), REFUTED (Obs ∪ {φ} ⊢ ⊥, minimal `.core`), OPEN, CONFIRMED UNDER Δ_M
  (Obs ∪ Δ_M ⊢ φ, Δ_M in `.delta_m`), N/A (φ out of signature).
- Observations are translated into the signature of φ through definitions and Mappings only, in .derivation; no
  premise other than φ and Observations enters .core.
- core and dw Observations carry over to every Dropwizard-hosted microlith for the symbols prod.M1 and prod.M4 image.
- core and spring Observations carry over to every Spring-hosted microlith for the symbols prod.M1 and prod.M32 image.
- acc Observations hold at their runs (prod.M7); brdw, brsp, caps and run-free acc Observations hold at the runs that
  prod.M43 and prod.M46 name.
- .premises lists the theory statements, and the Conclusions, that the verdict uses. .evidence lists the Observations,
  the definitions and Mappings that carry them to φ, and the tests that the conformance uses. .delta_m holds Δ_M for
  CONFIRMED UNDER Δ_M; under OPEN it may record a Δ_M under which Obs gives an instance of φ or of ¬φ, which no
  conformance value names.

Caching rule: this file caches only Goal and Value entailments with their conformance, lemmas that a Goal proof cites,
Mapping obligations (the PROVEN parity theorems of prod.M8), and DISPROVEN or REFUTED claims that record a defect,
until it is fixed. Doc and business findings, UNSOURCED probes, method probes and one-off property answers are not
cached; they go to the change's checklist as owned issues, or to the pilot evaluation notes. A removed ID is never
reused; its text stays in git history (fbfb3f5).

Abbreviations used below (not theory symbols):

- Δ_dw: DwHosted(m) for each microlith m that φ quantifies over.
- Δ_host: Hosted(m) (prod.V51) for each microlith m that φ quantifies over.
- Pre[m](s) := FreshStart(m,s) (prod.V47), the start state of prod.M13; at a Spring-hosted m, D27 makes it the start
  state of prod.M38 as well.
- Δ_term [TC]: ∀m,s0,s1. Hosted(m) ∧ Pre[m](s0) ∧ StepProd(m,s0,s1) → ∃s. StepProd*(m,s0,s) ∧ (AssemblyAborted[m](s) ∨
  (DwHosted(m) ∧ ServerStarted[m](s)) ∨ (¬DwHosted(m) ∧ RouterBuilt[m](s))). A startup that begins reaches an
  outcome: its assembly aborts, or the server starts at a Dropwizard-hosted m, or the router is built at a microlith that
  is not Dropwizard-hosted. No bridge states this (prod.M13, prod.M38).
- Δ_halt: ∀m,v,k. Hosted(m) ∧ Acts[m](v,k,ev[m](v)) → ∃r. Leaves[m](v,k,r). Every acting step of an invocation, an
  interceptor or the wrapped handler, completes: it returns an event or throws. No spec states that an interceptor or a
  capability terminates. A handler may also return null (core.O7), which leaves no result under core.A49, so Δ_halt is
  false for such a step; it stays an explicit assumption.

Developer decision (a) on open question 4 of the slice plan of "Attach interceptors to capabilities by configuration":
prod.G8 and prod.G17 stay UNPROVEN as written. A check made before creation precedes availability (prod.G8) and the
warning (prod.G17), the Givens of their ACs do not exclude another fault, and fail-on-first checking reports one fault.
D10.G8 and D10.G17 record the countermodels.

## D4

```text
D4  [FOL]  ∃m,c1,c2,j1,j2,n,v1,v2,s,h1,h2. DwHosted(m) ∧ SuppliedJar[m](j1) ∧ SuppliedJar[m](j2) ∧ InJar[m](c1,j1) ∧ InJar[m](c2,j2) ∧ c1 ≠ c2 ∧ DeclaresVersion(m,c1,n,v1) ∧ DeclaresVersion(m,c2,n,v2) ∧ v1 ≠ v2 ∧ Instantiated[m](s,h1) ∧ classOf[m](h1) = c1 ∧ Instantiated[m](s,h2) ∧ classOf[m](h2) = c2
D4.claim  Two capabilities with one name and different versions can coexist in one microlith: both declaring classes get an instance.
D4.premises  prod.V48, prod.V49, prod.M1, prod.M2, prod.M3, prod.M9, core.V11, core.A7, core.A10
D4.delta  none
D4.verdict  DISPROVEN
D4.conformance  REFUTED
D4.core  φ, core.O1
D4.delta_m  none
D4.evidence  core.O1, core.O3; JarHandlerLoaderTest#loadHandlers_withDuplicateAcrossJars_abortsBeforeAnyCapabilityIsCreated
D4.derivation  1. prod.M3 turns DeclaresVersion(m,c1,n,v1) and DeclaresVersion(m,c2,n,v2) into Declares[m](c1,n) and Declares[m](c2,n) (core.V11). The versions drop out.
D4.derivation  2. core.A7 under prod.M2, relativized to SuppliedJar[m] (prod.M1), gives ∀s,h. ¬Instantiated[m](s,h) for the distinct classes c1 and c2. This contradicts Instantiated[m](s,h1), so T ⊢ ¬φ. Verdict DISPROVEN.
D4.derivation  3. When j1 ≠ j2, core.A10 gives the same result; core.A7 also covers two classes of one JAR.
D4.derivation  4. Conformance: core.O1, read at m under prod.M3, gives the same ¬Instantiated, so Obs ∪ {φ} ⊢ ⊥. φ alone and core.O1 alone are each satisfiable, so the core is minimal. REFUTED.
D4.derivation  5. core.O3: scanAndLoad keys every declaration by its name alone, so the declared version never reaches the duplicate check.
D4.derivation  6. Defect: docs/domain_spec.md §2 identifies a capability by name and version, and §5 forbids only an equal name and version. core.A7 and core.A10 abort on an equal name alone, and prod.M9 maps Capability to Name without the version.
```

## D6

```text
D6  [FOL]  ∀s,e. ∃r. Routes(s,e,r)
D6.claim  Routing any event in any state completes with an event: the router always returns a valid event.
D6.premises  core.A14, core.V7, prod.M2
D6.delta  none
D6.verdict  PROVEN
D6.conformance  REFUTED
D6.core  φ, core.O7
D6.delta_m  none
D6.evidence  core.O7, core.O8; EventBobTest#handlerReturningNullProducesNullResult
D6.derivation  1. φ is core.A14. prod.M2 carries it to every microlith as ∀m,s,e. ∃r. Routes[m](s,e,r).
D6.derivation  2. "Valid" has no symbol. Every element of sort Event is a routing envelope (core.V7), so φ states the claim as far as the signature reaches.
D6.derivation  3. core.O7: in state s0 the router holds h0 under target(e0), routing e0 does not fail, and no r has Routes(s0,e0,r). φ at s0 and e0 contradicts it.
D6.derivation  4. Minimality: φ alone and core.O7 alone are each satisfiable.
D6.derivation  5. core.O8 gives a second route, a throwing callback that leaves no result. It needs a ground state with Fails and CallbackThrows, and no Observation supplies one.
```

## D10.G1.HS1

```text
D10.G1.HS1  [FOL]  ∀m. SourcesAvailable(m) ∧ Starts(m) → (∀x,c. SourceDeclares(m,x,c) → Serves(m,c)) ∧ Serves(m,Healthcheck) ∧ AcceptsRequests(m)
D10.G1.HS1.claim  Under HS1, T entails prod.G1.
D10.G1.HS1.premises  prod.G1, prod.G2, prod.G3, prod.G4, prod.G5, prod.M20, dw.A24, dw.T9, dw.V33, prod.M5, prod.M12, prod.M13, prod.M14, prod.M15, prod.M16, prod.M17, prod.M23, prod.M30, prod.V47, dw.A1, dw.A2, dw.A6, dw.A9, dw.A10, dw.A14, dw.A17, dw.A19, dw.A20, dw.A21, dw.A22, dw.V20, dw.V21, dw.V28, dw.V23, dw.V25, dw.T2, dw.T4, dw.T5, core.T1, core.T2, core.V43, core.A19, core.V37, prod.A21, prod.V51, prod.M37, D29, D30
D10.G1.HS1.delta  Δ_dw; Δ_term
D10.G1.HS1.verdict  UNPROVEN
D10.G1.HS1.conformance  OPEN
D10.G1.HS1.delta_m  Δ_M = {Starts(M_dup)}. acc.O4, read at M_dup under prod.M7 with DwHosted(M_dup) from prod.V12 and prod.O22, gives SourcesAvailable(M_dup) (prod.M14) and ¬AcceptsRequests(M_dup) (prod.M17), so Obs ∪ Δ_M ∪ {φ} ⊢ ⊥. M_dup is misconfigured (prod.M23), so the failure is the gap of line 7, not a code fault.
D10.G1.HS1.evidence  acc.O1, acc.O4, acc.O9, acc.O12, acc.O41, acc.O42, prod.M7, prod.V12, prod.O10, prod.O22; BootstrapMicrolithAcceptanceTest#normalStartup_acceptsRequests, BootstrapMicrolithAcceptanceTest#duplicateCapability_abortsStartupWithoutAcceptingRequests, BootstrapMicrolithAcceptanceTest#onlyInterceptorJars_abortsStartupWithoutAcceptingRequests, BootstrapMicrolithAcceptanceTest#interceptorOnlyJarBesideCapabilityJar_startsAndWarnsForEveryInterceptor (realized by DropwizardBootstrapMicrolithAcceptanceTest); InvertCapabilityAcceptanceTest#knownCapability_returnsReversedPayload, EchoCapabilityAcceptanceTest#forwardsToRemoteUpperCapability_upperCasesPayload (realized by DropwizardInvertCapabilityAcceptanceTest and DropwizardEchoCapabilityAcceptanceTest)
D10.G1.HS1.derivation  1. Δ_term is needed: without it, a run that stops after one core.T1 scan satisfies T and fails AcceptsRequests (prod.M17). Δ_dw stays, since Serves and AcceptsRequests are unbridged at a Spring-hosted m (prod.M37).
D10.G1.HS1.derivation  2. Valid case, where no dw.T5 or dw.T9 step is reachable: prod.M13 gives a Pre start (prod.V47) whose StepDw step is a StepProd step (prod.A21), and prod.M14 a source that supplies a capability (dw.V21), so Δ_term reaches a state s* with ServerStarted and AcceptsRequests holds. dw.T2 put hc under healthcheck in Merged from the loader's built-ins (dw.A22), and dw.A14 and dw.A6 give Registered(s*,healthcheck,hc), so Serves(m,Healthcheck) (prod.M12, prod.M16).
D10.G1.HS1.derivation  3. SourceDeclares is Offers (prod.M15; Hosted(m) by prod.V51). A remote source offers c only through a SuppliedRemote rc with remoteName(rc) = c (dw.V20), and dw.A9 registers adapterOf(rc) under c at s*.
D10.G1.HS1.derivation  4. jarSource offers c through a declaring class k of a supplied JAR. Only dw.T4 sets RouterBuilt (D30), and its pre-state has JarsLoaded (dw.V23), so k has an instance h there. From prod.V47 only core.T2 adds an instance, and it binds h under every name k declares. No Step removes Bound, so dw.A10 gives Registered(s*,c,h) and Serves(m,c).
D10.G1.HS1.derivation  5. Under HS1 (dw.A17), two remote declarations with one name are one source, but DuplicateRemote holds (dw.V28) and dw.A21 blocks the router. prod.M23 counts such a microlith as misconfigured, and line 6 applies to it.
D10.G1.HS1.derivation  6. Countermodel to T ∪ Δ ⊢ φ: a supplied JAR whose class declares healthcheck. It makes InvalidJars (core.V43 with dw.A22), so dw.A20, and dw.A2 as well, block the router and AcceptsRequests fails, while the abort path of D29 gives Starts(m), and SourcesAvailable(m) holds because the JAR contributes a capability (dw.V21). core.A19 is idle there, so the case is not vacuous.
D10.G1.HS1.derivation  7. T ⊬ ¬φ: a model of T in which no microlith starts satisfies φ. Verdict UNPROVEN, also under Δ. Cause: the Given of the AC behind prod.G1 does not exclude the misconfigurations of prod.G2, prod.G3 and prod.G5, nor a faulty interceptor or aspects configuration (dw.V33, dw.A24). prod.G4's case no longer meets it: SourcesAvailable(m) needs a capability from a JAR or a remote (prod.M14, dw.V21), so a microlith whose JARs contribute only interceptors falls outside φ.
D10.G1.HS1.derivation  8. Conformance: acc.O1, acc.O9 and acc.O12, read under prod.M7 with DwHosted from prod.V12 and prod.O10, and acc.O42, with prod.O22, show valid runs answering without an error envelope, acc.O42 with an interceptor-only JAR beside a capability JAR. acc.O41 has ¬Supplied, so ¬SourcesAvailable, and does not meet φ. No Observation gives a Serves instance, which needs ServerStarted and Registered in one state, and no ∀ code-read Observation covers φ. OPEN.
```

## D10.G1.HS2

```text
D10.G1.HS2  [FOL]  ∀m. SourcesAvailable(m) ∧ Starts(m) → (∀x,c. SourceDeclares(m,x,c) → Serves(m,c)) ∧ Serves(m,Healthcheck) ∧ AcceptsRequests(m)
D10.G1.HS2.claim  Under HS2, T entails prod.G1.
D10.G1.HS2.premises  prod.G1, prod.G2, prod.G3, prod.G4, prod.G5, prod.M20, dw.A24, dw.T9, dw.V33, prod.M5, prod.M12, prod.M13, prod.M14, prod.M15, prod.M16, prod.M17, prod.M23, prod.M31, prod.V47, dw.A1, dw.A2, dw.A6, dw.A9, dw.A10, dw.A14, dw.A18, dw.A19, dw.A20, dw.A21, dw.A22, dw.V20, dw.V21, dw.V28, dw.V23, dw.V25, dw.T2, dw.T4, dw.T5, core.T1, core.T2, core.V43, core.A19, core.V37, prod.A21, prod.V51, prod.M37, D29, D30
D10.G1.HS2.delta  Δ_dw; Δ_term
D10.G1.HS2.verdict  UNPROVEN
D10.G1.HS2.conformance  OPEN
D10.G1.HS2.delta_m  Δ_M = {Starts(M_dup)}. acc.O4, read at M_dup under prod.M7 with DwHosted(M_dup) from prod.V12 and prod.O22, gives SourcesAvailable(M_dup) (prod.M14) and ¬AcceptsRequests(M_dup) (prod.M17), so Obs ∪ Δ_M ∪ {φ} ⊢ ⊥. M_dup is misconfigured (prod.M23), so the failure is the gap of line 7, not a code fault.
D10.G1.HS2.evidence  acc.O1, acc.O4, acc.O9, acc.O12, acc.O41, acc.O42, prod.M7, prod.V12, prod.O10, prod.O22; BootstrapMicrolithAcceptanceTest#normalStartup_acceptsRequests, BootstrapMicrolithAcceptanceTest#duplicateCapability_abortsStartupWithoutAcceptingRequests, BootstrapMicrolithAcceptanceTest#onlyInterceptorJars_abortsStartupWithoutAcceptingRequests, BootstrapMicrolithAcceptanceTest#interceptorOnlyJarBesideCapabilityJar_startsAndWarnsForEveryInterceptor (realized by DropwizardBootstrapMicrolithAcceptanceTest); InvertCapabilityAcceptanceTest#knownCapability_returnsReversedPayload, EchoCapabilityAcceptanceTest#forwardsToRemoteUpperCapability_upperCasesPayload (realized by DropwizardInvertCapabilityAcceptanceTest and DropwizardEchoCapabilityAcceptanceTest)
D10.G1.HS2.derivation  1. Δ_term is needed: without it, a run that stops after one core.T1 scan satisfies T and fails AcceptsRequests (prod.M17). Δ_dw stays, since Serves and AcceptsRequests are unbridged at a Spring-hosted m (prod.M37).
D10.G1.HS2.derivation  2. Valid case, where no dw.T5 or dw.T9 step is reachable: prod.M13 gives a Pre start (prod.V47) whose StepDw step is a StepProd step (prod.A21), and prod.M14 a source that supplies a capability (dw.V21), so Δ_term reaches a state s* with ServerStarted and AcceptsRequests holds. dw.T2 put hc under healthcheck in Merged from the loader's built-ins (dw.A22), and dw.A14 and dw.A6 give Registered(s*,healthcheck,hc), so Serves(m,Healthcheck) (prod.M12, prod.M16).
D10.G1.HS2.derivation  3. SourceDeclares is Offers (prod.M15; Hosted(m) by prod.V51). A remote source offers c only through a SuppliedRemote rc with remoteName(rc) = c (dw.V20), and dw.A9 registers adapterOf(rc) under c at s*.
D10.G1.HS2.derivation  4. jarSource offers c through a declaring class k of a supplied JAR. Only dw.T4 sets RouterBuilt (D30), and its pre-state has JarsLoaded (dw.V23), so k has an instance h there. From prod.V47 only core.T2 adds an instance, and it binds h under every name k declares. No Step removes Bound, so dw.A10 gives Registered(s*,c,h) and Serves(m,c).
D10.G1.HS2.derivation  5. Under HS2 (dw.A18), two remote declarations with one name are distinct sources. DuplicateAcrossSources holds and dw.A1 blocks the router; DuplicateRemote (dw.V28) and dw.A21 block it under either reading. Line 6 applies to such a microlith.
D10.G1.HS2.derivation  6. Countermodel to T ∪ Δ ⊢ φ: a supplied JAR whose class declares healthcheck. It makes InvalidJars (core.V43 with dw.A22), so dw.A20, and dw.A2 as well, block the router and AcceptsRequests fails, while the abort path of D29 gives Starts(m), and SourcesAvailable(m) holds because the JAR contributes a capability (dw.V21). core.A19 is idle there, so the case is not vacuous.
D10.G1.HS2.derivation  7. T ⊬ ¬φ: a model of T in which no microlith starts satisfies φ. Verdict UNPROVEN, also under Δ. Cause: the Given of the AC behind prod.G1 does not exclude the misconfigurations of prod.G2, prod.G3 and prod.G5, nor a faulty interceptor or aspects configuration (dw.V33, dw.A24). prod.G4's case no longer meets it: SourcesAvailable(m) needs a capability from a JAR or a remote (prod.M14, dw.V21), so a microlith whose JARs contribute only interceptors falls outside φ.
D10.G1.HS2.derivation  8. Conformance: acc.O1, acc.O9 and acc.O12, read under prod.M7 with DwHosted from prod.V12 and prod.O10, and acc.O42, with prod.O22, show valid runs answering without an error envelope, acc.O42 with an interceptor-only JAR beside a capability JAR. acc.O41 has ¬Supplied, so ¬SourcesAvailable, and does not meet φ. No Observation gives a Serves instance, which needs ServerStarted and Registered in one state, and no ∀ code-read Observation covers φ. OPEN.
```

## D10.G2

```text
D10.G2  [FOL]  ∀m,c. CannotLoadOrCreate(m,c) ∧ Starts(m) → Aborts(m) ∧ Exits(m) ∧ ¬AcceptsRequests(m)
D10.G2.claim  T entails prod.G2.
D10.G2.premises  prod.M17, prod.M18, prod.M19, prod.M29, prod.M37
D10.G2.delta  Δ_dw; Δ_term
D10.G2.verdict  UNPROVEN
D10.G2.conformance  OPEN
D10.G2.delta_m  none; under Δ_M = {Starts(M_capFail), Starts(M_unloadable)}, acc.O2 and acc.O3, read under prod.M7 with DwHosted from prod.V12 and prod.O22, give Aborts and ¬AcceptsRequests, but no Observation states CannotLoadOrCreate or Exits, which have no structure image
D10.G2.evidence  acc.O2, acc.O3, brdw.O3, brdw.O4, acc.O39, caps.O3, caps.O8, prod.M43, prod.M46; BootstrapMicrolithAcceptanceTest#capabilityCannotBeCreated_abortsStartupWithoutAcceptingRequests, BootstrapMicrolithAcceptanceTest#capabilityCannotBeLoaded_abortsStartupWithoutAcceptingRequests (realized by DropwizardBootstrapMicrolithAcceptanceTest)
D10.G2.derivation  1. prod.M29 leaves CannotLoadOrCreate unbridged, so T constrains it nowhere.
D10.G2.derivation  2. Countermodel: a valid Dropwizard-hosted microlith that reaches ServerStarted, with CannotLoadOrCreate(m,c) set true. T ∪ Δ holds and ¬AcceptsRequests fails.
D10.G2.derivation  3. prod.M19 leaves Exits unbridged as well, so the Exits conjunct is unconstrained even where Aborts follows.
D10.G2.derivation  4. T ⊬ ¬φ: a model of T in which no microlith starts satisfies φ. Verdict UNPROVEN, also under Δ.
D10.G2.derivation  5. Conformance: the glosses of acc.O2 and acc.O3 record a non-zero exit, but no Observation formula carries Exits. OPEN.
D10.G2.derivation  6. brdw.O3, brdw.O4 and acc.O39 (prod.M43, prod.M46) make the supplied JARs of M_capFail and M_unloadable the classifier JARs whose faults caps.O3 and caps.O8, read there under prod.M46, record. Those faults have no core Export symbol, so prod.M29 stays unbridged.
D10.G2.derivation  7. Δ_dw stays: AcceptsRequests is unbridged at a Spring-hosted m (prod.M37), and CannotLoadOrCreate at both hosts (prod.M29).
```

## D10.G3.HS1

```text
D10.G3.HS1  [FOL]  ∀m,x,y,c. x ≠ y ∧ SourceDeclares(m,x,c) ∧ SourceDeclares(m,y,c) ∧ Starts(m) → Aborts(m)
D10.G3.HS1.claim  Under HS1, T entails prod.G3 at both hosts.
D10.G3.HS1.premises  prod.G3, prod.V47, prod.V51, prod.A21, prod.M5, prod.M13, prod.M15, prod.M18, prod.M30, prod.M33, prod.M38, dw.A1, dw.A14, dw.A17, dw.A21, dw.V20, dw.V22, dw.T5, spring.A1, spring.A14, spring.A18, spring.V15, spring.V17, spring.T5, core.T1, core.A19, D27, D29
D10.G3.HS1.delta  Δ_host; Δ_term
D10.G3.HS1.verdict  PROVEN UNDER ASSUMPTIONS
D10.G3.HS1.conformance  OPEN
D10.G3.HS1.delta_m  none; the two JARs of acc.O4 and acc.O23 belong to the one source jarSource (dw.V20, spring.V15), so no acc run meets the antecedent, and dw.O8 and spring.O7 show ¬RouterBuilt in unit-test structures, not AssemblyAborted
D10.G3.HS1.evidence  dw.O2, dw.O8, spring.O2, spring.O7; EventBobBundleTest#shouldThrowOnDuplicateCapabilityAcrossJarAndRemote, EventBobConfigTest#shouldThrowOnDuplicateCapabilityAcrossJarAndRemote
D10.G3.HS1.derivation  1. Starts(m) gives a Pre state with a StepProd step (prod.A21): by prod.M13 at a Dropwizard-hosted m, by prod.M38 and D27 at a Spring-hosted one (prod.V51).
D10.G3.HS1.derivation  2. prod.M15 and prod.M30 make x ≠ y distinct Sources offering c, so DuplicateAcrossSources[m] holds (dw.V22, spring.V17).
D10.G3.HS1.derivation  3. dw.A1 under prod.M5 or spring.A1 under prod.M33 gives ∀s. ¬RouterBuilt[m](s); at a Dropwizard-hosted m, dw.A14 excludes ServerStarted as well. Δ_term leaves AssemblyAborted, and prod.M18 gives Aborts(m).
D10.G3.HS1.derivation  4. Without Δ_term, a run that stops after one step, such as a core.T1 scan of a valid supplied JAR, is a countermodel, so the proof needs Δ.
D10.G3.HS1.derivation  5. Under HS1 (dw.A17, spring.A14), two remote declarations with one name are one source and fall outside the antecedent. prod.G3 does not cover them, although dw.A21 and spring.A18 still block their router, and line 3 then gives Aborts(m) under Δ_term.
D10.G3.HS1.derivation  6. The proof is not vacuous: AbortAssembly (dw.T5, spring.T5) is enabled at the fresh start of D29 under DuplicateAcrossSources, with no failing aspects configuration, and reaches AssemblyAborted, and core.A19 is idle there.
```

## D10.G3.HS2

```text
D10.G3.HS2  [FOL]  ∀m,x,y,c. x ≠ y ∧ SourceDeclares(m,x,c) ∧ SourceDeclares(m,y,c) ∧ Starts(m) → Aborts(m)
D10.G3.HS2.claim  Under HS2, T entails prod.G3 at both hosts.
D10.G3.HS2.premises  prod.G3, prod.V47, prod.V51, prod.A21, prod.M5, prod.M13, prod.M15, prod.M18, prod.M31, prod.M33, prod.M38, dw.A1, dw.A14, dw.A18, dw.V20, dw.V22, dw.T5, spring.A1, spring.A15, spring.V15, spring.V17, spring.T5, core.T1, core.A19, D27, D29
D10.G3.HS2.delta  Δ_host; Δ_term
D10.G3.HS2.verdict  PROVEN UNDER ASSUMPTIONS
D10.G3.HS2.conformance  OPEN
D10.G3.HS2.delta_m  none; dw.O10 and spring.O12 show ¬RouterBuilt for two remote declarations with one name in unit-test structures, not AssemblyAborted. dw.O2 and spring.O2 admit that AbortAssembly step, and no acc run supplies this configuration.
D10.G3.HS2.evidence  dw.O1, dw.O2, dw.O8, dw.O10, spring.O1, spring.O2, spring.O7, spring.O12; EventBobBundleTest#shouldThrowOnDuplicateCapabilityAcrossJarAndRemote, EventBobBundleTest#shouldThrowOnDuplicateRemoteCapabilities, EventBobConfigTest#shouldThrowOnDuplicateCapabilityAcrossJarAndRemote, EventBobConfigTest#shouldThrowOnDuplicateRemoteCapabilities
D10.G3.HS2.derivation  1. Starts(m) gives a Pre state with a StepProd step (prod.A21): by prod.M13 at a Dropwizard-hosted m, by prod.M38 and D27 at a Spring-hosted one (prod.V51).
D10.G3.HS2.derivation  2. prod.M15 and prod.M31 make x ≠ y distinct Sources offering c, so DuplicateAcrossSources[m] holds (dw.V22, spring.V17).
D10.G3.HS2.derivation  3. dw.A1 under prod.M5 or spring.A1 under prod.M33 gives ∀s. ¬RouterBuilt[m](s); at a Dropwizard-hosted m, dw.A14 excludes ServerStarted as well. Δ_term leaves AssemblyAborted, and prod.M18 gives Aborts(m).
D10.G3.HS2.derivation  4. Without Δ_term, a run that stops after one step, such as a core.T1 scan of a valid supplied JAR, is a countermodel, so the proof needs Δ.
D10.G3.HS2.derivation  5. Under HS2 (dw.A18, spring.A15), two remote declarations with one name are distinct sources, so they meet the antecedent and line 2 applies.
D10.G3.HS2.derivation  6. The proof is not vacuous: AbortAssembly (dw.T5, spring.T5) is enabled at the fresh start of D29 under DuplicateAcrossSources, with no failing aspects configuration, and reaches AssemblyAborted, and core.A19 is idle there.
```

## D10.G4

```text
D10.G4  [FOL]  ∀m. ¬(∃j,c. JarSupplied(m,j) ∧ JarContributes(m,j,c)) ∧ ¬(∃c. RemoteSupplied(m,c)) ∧ Starts(m) → Aborts(m) ∧ Exits(m) ∧ ¬AcceptsRequests(m)
D10.G4.claim  T entails prod.G4.
D10.G4.premises  prod.M1, prod.M5, dw.A23, dw.V29, dw.V33, dw.T9, spring.A20, spring.T8, prod.M13, prod.M17, prod.M18, prod.M19, prod.M20, prod.M21, prod.M22, prod.M33, prod.V47, prod.A21, core.T1, core.T2, core.T7, core.V43, dw.V21, dw.V23, dw.A3, dw.A14, dw.A19, dw.T2, dw.T3, dw.T4, dw.T5, prod.V51, prod.V52, prod.M37, prod.M38, spring.V16, spring.A3, spring.A16, spring.T5, D27, D29
D10.G4.delta  Δ_dw; Δ_term
D10.G4.verdict  UNPROVEN
D10.G4.conformance  OPEN
D10.G4.delta_m  none; under Δ_M = {Starts(M_noCaps), Starts(M_intOnly)}, acc.O5 and acc.O41, read under prod.M7 with DwHosted from prod.V12 and prod.O22, give Aborts and ¬AcceptsRequests at M_noCaps (Case A) and at M_intOnly (Case B), and no Observation formula carries Exits
D10.G4.evidence  acc.O5, acc.O41, brdw.O8, acc.O39, caps.O11, caps.O12, caps.O13, dw.O13, spring.O14, prod.M43, prod.M46; BootstrapMicrolithAcceptanceTest#noCapabilitiesSupplied_abortsStartupWithoutAcceptingRequests, BootstrapMicrolithAcceptanceTest#onlyInterceptorJars_abortsStartupWithoutAcceptingRequests (realized by DropwizardBootstrapMicrolithAcceptanceTest); EventBobBundleTest#shouldAbortWhenBothSourcesAreNull, EventBobBundleTest#shouldAbortWhenBothSourcesAreEmpty, EventBobBundleTest#shouldThrowWhenOnlyInterceptorJarsAndNoRemote, EventBobConfigTest#shouldAbortWhenBothSourcesAreNull, EventBobConfigTest#shouldAbortWhenBothSourcesAreEmpty, EventBobConfigTest#shouldThrowWhenOnlyInterceptorJarsAndNoRemote
D10.G4.derivation  1. prod.M20, prod.M21 and prod.M22 turn the antecedent into: no SuppliedRemote[m], and no class of a supplied JAR declares a capability name; a supplied JAR may still contribute interceptors. By dw.V21, ¬∃x. Supplied[m](x).
D10.G4.derivation  2. dw.A3 and dw.A14 under prod.M5 give ∀s. ¬RouterBuilt[m](s) ∧ ¬ServerStarted[m](s), so ¬AcceptsRequests(m) (prod.M17), with Δ_dw alone.
D10.G4.derivation  3. Case A, no SuppliedJar[m]: prod.M13 gives a Pre start (prod.V47). core.T1 needs a supplied JAR, core.T2 a discovered class, dw.T2 a source that supplies a capability, dw.T3 and dw.T4 a merged healthcheck. Case A1, the aspects configuration fails (dw.V33): dw.T9 is the only enabled step (dw.A19). Case A2, it does not fail and no aspect lists a name, as without a location (dw.V29, dw.A23): the JAR disjuncts of InvalidJars are relativized (prod.M1) and its aspects disjunct (core.V43) fails, so core.T7 is disabled and dw.T5 is the only enabled step, since JarsLoaded holds vacuously (dw.V23). In both, the step Starts(m) gives sets AssemblyAborted, and Aborts(m) (prod.M18) follows with Δ_dw alone. Case A3, an aspect lists a name: InvalidJars holds through the aspects disjunct, core.T7 may come first, and Δ_term with prod.A21 is needed, as in Case B.
D10.G4.derivation  4. Case B, some SuppliedJar[m]: Δ_term with prod.A21 reaches ServerStarted or AssemblyAborted; line 2 leaves AssemblyAborted, so Aborts(m). Not vacuous: when a JAR contributes neither a capability nor an interceptor, the abort path of D29 under InvalidJars; when every JAR contributes interceptors only (Case B2), core.T1 scans and core.T2 instantiations reach JarsLoaded inside the loading guard of dw.A19, where dw.T5 is enabled.
D10.G4.derivation  5. prod.M19 leaves Exits unbridged, so a model of Case A or B with ¬Exits(m) fails φ. T ⊬ ¬φ: a model of T in which no microlith starts satisfies φ. Verdict UNPROVEN; the Aborts and ¬AcceptsRequests conjuncts are PROVEN UNDER ASSUMPTIONS, ¬AcceptsRequests with Δ_dw alone (line 2), and Aborts with Δ_dw alone in Cases A1 and A2 and with Δ_term as well in Cases A3 and B.
D10.G4.derivation  6. At a Spring-hosted m (prod.V51), prod.M38 gives a start state (prod.V52). spring.V16 and spring.A3 under prod.M33 block the router, and in both cases Δ_term with D27 gives Aborts(m); Case A splits as in line 3, with spring.A20, spring.T8 and spring.T5 (spring.A16). Δ_dw stays because AcceptsRequests is unbridged at a Spring-hosted m (prod.M37).
D10.G4.derivation  7. Conformance: acc.O5 is a Case A instance and acc.O41 a Case B2 instance, its JAR holding only interceptor classes (brdw.O8, acc.O39, caps.O11, caps.O12 and caps.O13 under prod.M43 and prod.M46); neither carries Exits. dw.O13 and spring.O14 give the ¬RouterBuilt half by code-read. No Observation carries Exits, so OPEN.
```

## D10.G5

```text
D10.G5  [FOL]  ∀m,j. JarSupplied(m,j) ∧ ¬(∃c. JarContributes(m,j,c)) ∧ ¬(∃i. JarContributesInterceptor(m,j,i)) ∧ Starts(m) → Aborts(m) ∧ Exits(m) ∧ ¬AcceptsRequests(m)
D10.G5.claim  T entails prod.G5.
D10.G5.premises  prod.V56, core.A52, dw.A24, prod.M1, prod.M5, prod.M13, prod.M17, prod.M18, prod.M19, prod.M20, prod.M22, prod.M50, prod.V47, core.V33, core.V43, core.A19, core.T7, dw.A14, dw.A19, dw.A20, dw.T5, prod.A21, prod.V51, prod.M33, prod.M37, prod.M38, spring.A17, D27, D29
D10.G5.delta  Δ_dw; Δ_term
D10.G5.verdict  UNPROVEN
D10.G5.conformance  OPEN
D10.G5.delta_m  none; under Δ_M = {Starts(M_emptyJar)}, acc.O6, read under prod.M7 with DwHosted(M_emptyJar) from prod.V12 and prod.O22, is an instance of the Aborts and ¬AcceptsRequests conjuncts, and no Observation formula carries Exits
D10.G5.evidence  acc.O6, brdw.O7, acc.O39, caps.O9, caps.O10, core.O25, prod.M43, prod.M46; BootstrapMicrolithAcceptanceTest#capabilitiesJarContributesNoCapability_abortsStartupWithoutAcceptingRequests (realized by DropwizardBootstrapMicrolithAcceptanceTest); JarHandlerLoaderTest#loadHandlers_withJarContributingNeither_throws, EventBobBundleTest#shouldThrowWhenJarContributesNeitherCapabilityNorInterceptor, EventBobConfigTest#shouldThrowWhenJarContributesNeitherCapabilityNorInterceptor
D10.G5.derivation  1. prod.M20, prod.M22 and prod.M50 give a supplied JAR j none of whose classes declares a capability name or an interceptor name. Each class of j is skipped (core.V33) or carries the interceptor-name marker without a usable name, which core.A52 makes unloadable; either way InvalidJars[m] holds (core.V43 under prod.M1). The conjunct on JarContributesInterceptor (prod.V56) is used: a JAR that contributes only interceptors is not invalid.
D10.G5.derivation  2. dw.A20 and dw.A14 under prod.M5 give ∀s. ¬RouterBuilt[m](s) ∧ ¬ServerStarted[m](s), so ¬AcceptsRequests(m) (prod.M17) follows with Δ_dw alone.
D10.G5.derivation  3. prod.M13 gives a Pre start (prod.V47) whose StepDw step is a StepProd step (prod.A21), and Hosted(m) holds (prod.V51). Δ_term reaches ServerStarted or AssemblyAborted, line 2 leaves AssemblyAborted, and prod.M18 gives Aborts(m).
D10.G5.derivation  4. The result is not vacuous: by D29, core.T7 at the fresh start under InvalidJars and then dw.T5 give a model with Starts(m), and core.A19 is idle there. A failing aspects configuration blocks the router as well (dw.A24), so line 2 holds in that case too.
D10.G5.derivation  5. prod.M19 leaves Exits unbridged, so that model with ¬Exits(m) fails φ. T ⊬ ¬φ: a model of T in which no microlith starts satisfies φ. Verdict UNPROVEN; the Aborts and ¬AcceptsRequests conjuncts are PROVEN UNDER ASSUMPTIONS.
D10.G5.derivation  6. dw.A20 carries the abort that io.eventbob.core/docs/domain_spec.md §5 states for a JAR in which every class is skipped; core.O25 reads that abort in JarHandlerLoader.
D10.G5.derivation  7. Conformance: acc.O6 shows the configuration of line 1 aborting without ServerStarted at M_emptyJar, consistent with lines 2–3. brdw.O7 (prod.M43), acc.O39, caps.O9 and caps.O10 (prod.M46) give that configuration from code; caps.O10 now excludes an interceptor name too. φ is universal and Exits has no Observation, so OPEN.
D10.G5.derivation  8. At a Spring-hosted m, spring.A17 under prod.M33 blocks the router, and Δ_term with prod.M38 and D27 gives Aborts(m) as in line 3. Δ_dw stays because AcceptsRequests is unbridged at a Spring-hosted m (prod.M37).
```

## D10.G6

```text
D10.G6  [FOL]  ∀m. Running(m) ∧ StopSignal(m) → Stops(m) ∧ (∀x. InFlightAtStop(m,x) → GivenGrace(m,x))
D10.G6.claim  T entails prod.G6.
D10.G6.premises  prod.M2, prod.M5, prod.M32, prod.M24, prod.M25, prod.M26, prod.M27, prod.M28, prod.V51, dw.T8, spring.T7, core.T6, core.A18, prod.M37
D10.G6.delta  Δ_host
D10.G6.verdict  PROVEN UNDER ASSUMPTIONS
D10.G6.conformance  OPEN
D10.G6.delta_m  none; core.O9 admits ShutdownInterrupted in place of GraceElapsed, and no run observes an interrupted stop
D10.G6.evidence  core.O9, dw.O9, spring.O11, acc.O18, acc.O19, acc.O38; ShutDownMicrolithAcceptanceTest#stopSignal_shutsDownCleanly, ShutDownMicrolithAcceptanceTest#inFlightWork_completesWithinShutdownGracePeriod (realized by DropwizardShutDownMicrolithAcceptanceTest and SpringShutDownMicrolithAcceptanceTest); EventBobBundleTest#stop_closesEventBobBeforeTheCapabilitiesJarLoader
D10.G6.derivation  1. prod.M25 turns StopSignal(m) into a StopLibrary[m](s,s') step. dw.T8.post at a Dropwizard-hosted m, or spring.T7.post at a Spring-hosted one (prod.M32), gives ShutdownMicrolith[m](s,s'), and core.T6.post gives RouterClosed[m](s') ∧ LoaderClosed[m](s'), so Stops(m) (prod.M26).
D10.G6.derivation  2. core.A18 under prod.M2 gives ∀s,x. RouterClosed[m](s) ∧ InFlight[m](s,x) → GraceElapsed[m](s). By prod.M28 that is GivenGrace(m,x) for every x.
D10.G6.derivation  3. Running(m) is not used, so it may stay unbridged at a Spring-hosted m (prod.M37). Without Δ_host, a microlith hosted by neither host is a countermodel, since prod.M25–prod.M28 need Hosted(m) (prod.V51).
D10.G6.derivation  4. Conformance: core.O9 weakens core.A18 to GraceElapsed ∨ ShutdownInterrupted, so Obs ⊬ GivenGrace. spring.O11 gives the Stops conjunct at a Spring-hosted m. acc.O19 and acc.O38 show a handler in flight and its reply at M_slow and M_slow_sp; no Observation formula carries the router close or the grace period.
D10.G6.derivation  5. acc.O18 shows only ServerStarted at M_stop. The clean exit within the stop timeout that both tests assert has no symbol, and dw.O9 is a unit-test structure. OPEN.
```

## D10.G7

```text
D10.G7  [FOL]  ∀m,j. JarSupplied(m,j) ∧ (∃i. JarContributesInterceptor(m,j,i)) ∧ ¬(∃c. JarContributes(m,j,c)) ∧ Starts(m) → ¬AbortsForNoCapability(m,j)
D10.G7.claim  T entails prod.G7.
D10.G7.premises  prod.G7, prod.G4, prod.V51, prod.M1, prod.M10, prod.M14, prod.M18, prod.M39, prod.M47, prod.M50, prod.M51, core.V33, D10.G4
D10.G7.delta  Δ_host
D10.G7.verdict  PROVEN UNDER ASSUMPTIONS
D10.G7.conformance  CONFIRMED UNDER Δ_M
D10.G7.delta_m  Δ_M = {∀m. Hosted(m)}: every microlith φ quantifies over is Dropwizard-hosted or Spring-hosted (prod.V51), as Δ_host states.
D10.G7.evidence  core.O25, acc.O41, acc.O42, acc.O46, acc.O47, brdw.O8, brdw.O12, acc.O39, caps.O11, caps.O12, caps.O13, prod.M7, prod.M43, prod.M46; JarHandlerLoaderTest#loadHandlers_withInterceptorOnlyJar_loadsCapabilitiesFromOtherJars, JarHandlerLoaderTest#loadHandlers_withJarContributingNeither_throws, EventBobBundleTest#shouldStartWithInterceptorOnlyJarBesideCapabilityJar, EventBobConfigTest#shouldStartWithInterceptorOnlyJarBesideCapabilityJar; BootstrapMicrolithAcceptanceTest#interceptorOnlyJarBesideCapabilityJar_startsAndWarnsForEveryInterceptor, BootstrapMicrolithAcceptanceTest#onlyInterceptorJars_abortsStartupWithoutAcceptingRequests (realized by DropwizardBootstrapMicrolithAcceptanceTest and SpringBootstrapMicrolithAcceptanceTest)
D10.G7.derivation  1. Fix a hosted m (Δ_host, prod.V51) and a JAR j with an interceptor i. prod.M50 gives InJar[m](i,j) and DeclaresIName[m](i,x) for some x, so ¬Skipped[m](i) (core.V33 under prod.M1).
D10.G7.derivation  2. prod.M51 makes AbortsForNoCapability(m,j) require every class of j to be skipped, and i is not. So ¬AbortsForNoCapability(m,j). JarContributes and Starts are not used. T ∪ Δ ⊢ φ. PROVEN UNDER ASSUMPTIONS.
D10.G7.derivation  3. Δ_host is needed: prod.M50 and prod.M51 bind only hosted microliths; at another m, AbortsForNoCapability is free.
D10.G7.derivation  4. No assumption carries φ: prod.M51 reads "aborts because that JAR contributes no capability" as the per-JAR check of docs/architecture.md §4, which aborts only for a JAR that contributes neither a capability nor an interceptor. The other no-capability check (prod.M14, prod.M39) is about the microlith and names no JAR.
D10.G7.derivation  5. Consistent with prod.G4: a microlith whose supplied JARs contribute only interceptors and that has no remote capability still aborts (D10.G4 line 4, Case B2), while prod.M51 gives ¬AbortsForNoCapability(m,j) for each of its JARs; prod.M18 reads Aborts(m) from AssemblyAborted alone, so both hold.
D10.G7.derivation  6. Conformance: translated through prod.M50, prod.M51 and core.V33, φ is valid at every hosted m, so Obs ∪ Δ_M ⊢ φ; the bridges carry it, and core.O25 reads in code the per-JAR check that prod.M51 names. CONFIRMED UNDER Δ_M. acc.O42 and acc.O47 show runs with an interceptor-only JAR beside a capability JAR that start. acc.O41 and acc.O46 show runs with only that JAR that abort for the microlith-wide reason (brdw.O8, brdw.O12, acc.O39, caps.O11, caps.O12 and caps.O13 under prod.M43 and prod.M46).
```

## D10.P1

```text
D10.P1  [FOL]  ∀m. Starts(m) ∧ ((¬(∃j,c. JarSupplied(m,j) ∧ JarContributes(m,j,c)) ∧ ¬(∃c. RemoteSupplied(m,c))) ∨ (∃j. JarSupplied(m,j) ∧ ¬(∃c. JarContributes(m,j,c)) ∧ ¬(∃i. JarContributesInterceptor(m,j,i))) ∨ DuplicateNames(m) ∨ (∃c. CannotLoadOrCreate(m,c))) → Aborts(m) ∧ ¬AcceptsRequests(m)
D10.P1.claim  The Goals prod.G1–prod.G7 of its business use case entail the Value clause prod.P1.
D10.P1.premises  prod.G1, prod.G2, prod.G3, prod.G4, prod.G5, prod.G6, prod.G7, prod.V38, prod.V56, prod.P1
D10.P1.delta  none
D10.P1.verdict  UNPROVEN
D10.P1.conformance  OPEN
D10.P1.delta_m  none; under Δ_M = {Starts(M_dup), Starts(M_noCaps), Starts(M_emptyJar), Starts(M_intOnly)}, acc.O4, acc.O5, acc.O6 and acc.O41, read under prod.M7 with DwHosted from prod.V12 and prod.O22, are instances of ψ (prod.M20–prod.M23, prod.M50), and none refutes it
D10.P1.evidence  acc.O4, acc.O5, acc.O6, acc.O41; BootstrapMicrolithAcceptanceTest#duplicateCapability_abortsStartupWithoutAcceptingRequests, BootstrapMicrolithAcceptanceTest#noCapabilitiesSupplied_abortsStartupWithoutAcceptingRequests, BootstrapMicrolithAcceptanceTest#capabilitiesJarContributesNoCapability_abortsStartupWithoutAcceptingRequests, BootstrapMicrolithAcceptanceTest#onlyInterceptorJars_abortsStartupWithoutAcceptingRequests (realized by DropwizardBootstrapMicrolithAcceptanceTest)
D10.P1.derivation  1. prod.G4, prod.G5 and prod.G2 give Aborts ∧ ¬AcceptsRequests for the disjuncts of ψ with no capability-contributing JAR and no remote, with a JAR that contributes neither a capability nor an interceptor (prod.V56), and with a capability that cannot be loaded or created.
D10.P1.derivation  2. No Goal mentions DuplicateNames (prod.V38). prod.G3 speaks of two distinct handler sources that declare one capability, and concludes Aborts only.
D10.P1.derivation  3. Countermodel over the business signature: DuplicateNames(m), Starts(m), AcceptsRequests(m), ¬Aborts(m), one supplied JAR that contributes a capability and no interceptor, no SourceDeclares, ¬SourcesAvailable(m). Every Goal holds, prod.G7 vacuously, and ψ fails.
D10.P1.derivation  4. ⋀G ⊬ ¬ψ: a structure in which every business atom is false satisfies every Goal and ψ. Verdict UNPROVEN.
D10.P1.derivation  5. Cause: no Goal entails the duplicate-names clause of the Value. This is a Value/AC gap of the business use case.
D10.P1.derivation  6. Conformance: ψ is universal, and no ∀ code-read Observation covers it. acc.O41 adds an instance of the no-capability disjunct whose JAR contributes only interceptors. OPEN.
```

## D10.P2

```text
D10.P2  [none]  no formula: "capabilities become available/unavailable without half-initialized state"
D10.P2.claim  The Goals prod.G1–prod.G7 of its business use case entail the Value clause prod.P2.
D10.P2.premises  prod.P2, prod.W1, prod.V22, prod.V43, prod.V56, prod.V58, core.V1
D10.P2.delta  none
D10.P2.verdict  INEXPRESSIBLE
D10.P2.conformance  N/A
D10.P2.delta_m  none
D10.P2.evidence  none
D10.P2.derivation  1. The business signature of these Goals (prod.V22–prod.V43, prod.V56, prod.V58) has no state or time, so no formula over it names an intermediate state.
D10.P2.derivation  2. Without a formula, ⋀G ⊢ ψ cannot be posed. The pre-verdict is INEXPRESSIBLE, as prod.P2 records.
D10.P2.derivation  3. The structure signature has states (core.V1), but no spec defines "half-initialized", so a structure reading would be UNSOURCED. Conformance N/A.
```

## D10.P3

```text
D10.P3  [FOL]  ∀m,x. Stops(m) ∧ InFlightAtStop(m,x) → GivenGrace(m,x)
D10.P3.claim  The Goals prod.G1–prod.G7 of its business use case entail the Value clause prod.P3.
D10.P3.premises  prod.G1, prod.G2, prod.G3, prod.G4, prod.G5, prod.G6, prod.G7, prod.P3, prod.M28, prod.V51, core.A18
D10.P3.delta  none
D10.P3.verdict  UNPROVEN
D10.P3.conformance  OPEN
D10.P3.delta_m  none; core.O9 admits ShutdownInterrupted in place of GraceElapsed, and no run observes an interrupted stop
D10.P3.evidence  core.O9, acc.O19, acc.O38; ShutDownMicrolithAcceptanceTest#inFlightWork_completesWithinShutdownGracePeriod (realized by DropwizardShutDownMicrolithAcceptanceTest and SpringShutDownMicrolithAcceptanceTest)
D10.P3.derivation  1. prod.G6 gives GivenGrace only for a microlith with Running(m) ∧ StopSignal(m). ψ needs it whenever Stops(m) ∧ InFlightAtStop(m,x).
D10.P3.derivation  2. No Goal links Stops or InFlightAtStop to Running or StopSignal. Countermodel: Stops(m), InFlightAtStop(m,x), ¬GivenGrace(m,x) and no other atom true. Every Goal holds, prod.G7 vacuously, and ψ fails.
D10.P3.derivation  3. ⋀G ⊬ ¬ψ: a structure in which every business atom is false satisfies every Goal and ψ. Verdict UNPROVEN.
D10.P3.derivation  4. Under the bridges, T ∪ Δ_host ⊢ ψ, because core.A18 and prod.M28 give GivenGrace for every execution of a hosted m (prod.V51). The gap lies between the Value and the ACs only.
D10.P3.derivation  5. Conformance: as for the grace conjunct of prod.G6, core.O9 admits ShutdownInterrupted. OPEN.
```

## D10.G8

```text
D10.G8  [FOL]  ∀m,j,i. JarSupplied(m,j) ∧ JarContributesInterceptor(m,j,i) ∧ Starts(m) → AvailableUnder(m,i,iname(i))
D10.G8.claim  T entails prod.G8.
D10.G8.premises  prod.G8, prod.M1, prod.M2, prod.M13, prod.M20, prod.M38, prod.M47, prod.M49, prod.M50, prod.M63, core.V37, core.V43, core.A7, core.A10, core.T2, core.T7, dw.V23, spring.V18, D27, D29
D10.G8.delta  Δ_host; Δ_term
D10.G8.verdict  UNPROVEN
D10.G8.conformance  OPEN
D10.G8.delta_m  Δ_M = {Starts(M_dupInt)}. acc.O43, read at M_dupInt under prod.M7, gives InvalidJars through a duplicate interceptor name, so core.O23 gives no instance and prod.M63 ¬AvailableUnder for each interceptor of interceptors.jar, while the antecedent holds (brdw.O9, acc.O39, caps.O11, caps.O12 under prod.M43 and prod.M46): Obs ∪ Δ_M ∪ {φ} ⊢ ⊥. This is the gap of line 4, recorded by decision (a), not a code fault.
D10.G8.evidence  acc.O43, acc.O51, acc.O63, acc.O69, acc.O81, brdw.O9, acc.O39, caps.O11, caps.O12, core.O23, prod.M7, prod.M43, prod.M46; InterceptCapabilityAcceptanceTest#interceptorsActInListedOrderOverHttp (realized by DropwizardInterceptCapabilityAcceptanceTest and SpringInterceptCapabilityAcceptanceTest); EventBobBundleTest#shouldInterceptHostedCapabilityMatchedByAspect, EventBobConfigTest#shouldInterceptHostedCapabilityMatchedByAspect, JarHandlerLoaderTest#loadHandlers_withInterceptorJar_createsInterceptors
D10.G8.derivation  1. At a hosted m (Δ_host), prod.M20, prod.M50 and prod.M47 make i a class of a supplied JAR that declares a name, and prod.M49 makes that name iname(i). prod.M63 reads AvailableUnder(m,i,iname(i)) as an instance of i created by the loader.
D10.G8.derivation  2. core.T2 is the only Step that adds an instance (core.V37). core.A7 and core.A10, under prod.M1 and prod.M2, forbid every instance when two supplied JAR classes declare one capability name; core.V43 lists the other checks made before creation.
D10.G8.derivation  3. Countermodel to T ∪ Δ ⊢ φ: an interceptor JAR beside two JARs that declare one capability name. By D29 the startup aborts through core.T7, so Starts(m) holds (prod.M13; prod.M38 with D27), and no instance exists, so φ fails. Δ_term holds there.
D10.G8.derivation  4. T ⊬ ¬φ: a model of T in which no microlith starts satisfies φ. Verdict UNPROVEN. Cause, recorded by decision (a): a check made before creation precedes availability, and the Given of the AC does not exclude another fault. In a startup that reaches JarsLoaded (dw.V23, spring.V18), every discovered interceptor class has an instance, so φ holds there.
D10.G8.derivation  5. Conformance: acc.O51 and acc.O63 at Dropwizard runs, acc.O69 and acc.O81 at Spring runs, show interceptors of a supplied JAR acting and warned of in valid startups. The instance of Δ_M refutes φ under Starts. OPEN.
```

## D10.G9

```text
D10.G9  [FOL]  ∀m,j,i,d. JarSupplied(m,j) ∧ JarContributesInterceptor(m,j,i) ∧ Carries(j,d) → ResolvesTo(m,i,d) ∧ (∀d'. OtherVersion(d',d) → ¬ResolvesTo(m,i,d')) ∧ (∀j',c. j' ≠ j ∧ JarSupplied(m,j') ∧ JarContributes(m,j',c) → ¬VisibleToCapability(m,d,c)) ∧ (∀j',i'. j' ≠ j ∧ JarSupplied(m,j') ∧ JarContributesInterceptor(m,j',i') → ¬VisibleToInterceptor(m,d,i')) ∧ (∀j',d'. j' ≠ j ∧ JarSupplied(m,j') ∧ Carries(j',d') → ¬VisibleToInterceptor(m,d',i))
D10.G9.claim  T entails prod.G9.
D10.G9.premises  prod.G9, prod.M65, prod.V60, prod.V61, prod.V62, prod.V63, prod.V64, prod.V65, core.A3, core.A23, core.V17
D10.G9.delta  none
D10.G9.verdict  UNPROVEN
D10.G9.conformance  OPEN
D10.G9.delta_m  none; the cited tests show class isolation in core structures, and no Observation carries a business dependency
D10.G9.evidence  JarHandlerLoaderTest#loadHandlers_interceptorAndCapabilityJarsDoNotSeeEachOthersClasses, JarHandlerLoaderTest#loadHandlers_interceptorJarsDoNotSeeEachOthersClasses, JarHandlerLoaderTest#loadHandlers_interceptorUsesItsOwnLibraryVersion
D10.G9.derivation  1. prod.M65 leaves Dependency, Carries, OtherVersion, ResolvesTo, VisibleToCapability and VisibleToInterceptor (prod.V60–prod.V65) unbridged: the core Export names no library copy, no version and no class visibility.
D10.G9.derivation  2. Countermodel: a microlith with a supplied JAR j, an interceptor i of j and a dependency d with Carries(j,d), and ResolvesTo(m,i,d) false. Every axiom and bridge holds, and φ fails.
D10.G9.derivation  3. T ⊬ ¬φ: let ResolvesTo hold exactly where Carries does and every visibility atom be false; φ holds. Verdict UNPROVEN.
D10.G9.derivation  4. core.A3 and core.A23 state the structure fact the AC rests on: a discovered class is loaded by its JAR's class loader, which sees no class of another JAR. A bridge would need Sees (core.V17) exported and a symbol for the version a class loader resolves; the core spec states the second in prose only.
D10.G9.derivation  5. Conformance: the cited JarHandlerLoaderTest methods show non-visibility both ways and the interceptor's own library version in core structures. No Observation carries a Dependency. OPEN.
```

## D10.G10

```text
D10.G10  [FOL]  ∀m,c,k. Hosts(m,c) ∧ Invokes(m,k,c) ∧ (OverHttp(k) ∨ ByHostedCapability(m,k)) → (∀p. FirstMatching(m,p,c) → ∀i. Applies(m,i,k) ↔ AspectInterceptor(m,p,i)) ∧ (¬(∃p. AspectAt(m,p) ∧ Matches(m,p,c)) → ∀i. ¬Applies(m,i,k)) ∧ (∀i. ActsOn(m,i,k) → Applies(m,i,k))
D10.G10.claim  T entails prod.G10.
D10.G10.premises  prod.G10, prod.V51, prod.V57, prod.V70, prod.V71, prod.M1, prod.M2, prod.M9, prod.M20, prod.M47, prod.M49, prod.M50, prod.M52, prod.M55, prod.M56, prod.M58, prod.M65, core.V5, core.V63, core.V70, core.A30, core.A47, core.A48
D10.G10.delta  Δ_host
D10.G10.verdict  PROVEN UNDER ASSUMPTIONS
D10.G10.conformance  CONFIRMED UNDER Δ_M
D10.G10.delta_m  Δ_M = {∀m. Hosted(m)}: every microlith φ quantifies over is Dropwizard-hosted or Spring-hosted (prod.V51), as Δ_host states.
D10.G10.evidence  core.O11, core.O27, acc.O51, acc.O52, acc.O53, acc.O54, acc.O69, acc.O70, acc.O71, acc.O72, prod.M7; AspectsConfigurationTest#firstWholeNameMatchSelectsAspect, AspectsConfigurationTest#patternMatchesWholeNameOnly, AspectsConfigurationTest#noMatchingAspectSelectsNone; InterceptCapabilityAcceptanceTest#interceptorsActOnDispatchedInvocation, InterceptCapabilityAcceptanceTest#firstWholeNameMatchingAspectApplies, InterceptCapabilityAcceptanceTest#interceptorOfAnotherAspectDoesNotAct (realized by DropwizardInterceptCapabilityAcceptanceTest and SpringInterceptCapabilityAcceptanceTest); EventBobBundleTest#shouldNotApplyInterceptorsOfAnotherAspect, EventBobConfigTest#shouldNotApplyInterceptorsOfAnotherAspect
D10.G10.derivation  1. Fix a hosted m (Δ_host) and k with Invokes(m,k,c): prod.M56 gives target(ev(k)) = c, so k invokes one capability, and InterceptedAs[m](c,cap(k)). prod.M52 with core.A30 (prod.M2, prod.M9) turns FirstMatching(m,p,c) (prod.V70) into Selected[m](ga,c,p), and core.A30 selects at most one aspect.
D10.G10.derivation  2. First conjunct: prod.M58 reads Applies(m,i,k) as HasInterceptor(m,i) ∧ AppliesTo[m](ga,c,iname(i)), which core.V63 and the unique selected aspect turn into HasInterceptor(m,i) ∧ Lists[m](ga,p,iname(i)), that is AspectInterceptor(m,p,i) (prod.V71, prod.M52).
D10.G10.derivation  3. Second conjunct: when no aspect's pattern matches c, core.A30 selects none, AppliesTo[m](ga,c,x) fails for every x, and no interceptor applies.
D10.G10.derivation  4. Third conjunct: ActsOn(m,i,k) (prod.M58) puts i at a step of cap(k). core.A48 makes i a class of a JAR, relativized to the supplied JARs (prod.M1), that declares a name x with AppliesTo[m](ga,c,x); prod.M20, prod.M47, prod.M50 and prod.M49 give HasInterceptor(m,i) (prod.V57) and iname(i) = x, so Applies(m,i,k).
D10.G10.derivation  5. Hosts, OverHttp and ByHostedCapability are not used; the last two stay unbridged (prod.M65), so the proof holds whatever the transport of the event, as the Value's "do not depend on where its caller runs" asks. T ∪ Δ ⊢ φ. PROVEN UNDER ASSUMPTIONS. Without Δ_host the bridges are idle at m and Applies is free.
D10.G10.derivation  6. Not vacuous: a startup with one aspect for c that passes its checks has the intercepted capability w under c (core.A47), and an invocation of it meets the antecedent. For a JAR capability, w wraps the context class loader decorator of the bound handler h, which denotes h (core.V5, core.V70), so Intercepts(w,h) and Registered(s,c,h) hold together (prod.M56), as they do for a built-in one.
D10.G10.derivation  7. Conformance: the proof uses core.A30 and core.A48 and the bridges; core.O11 and core.O27 state the two axioms by code-read, so Obs ∪ Δ_M ⊢ φ. CONFIRMED UNDER Δ_M. acc.O51–acc.O54 and acc.O69–acc.O72 are instances at both hosts.
```

## D10.G11

```text
D10.G11  [FOL]  ∀m,c,f,i. RemoteSupplied(m,c) ∧ Forwards(m,f,c) ∧ HasInterceptor(m,i) → ¬ActsOnForwarded(m,i,f)
D10.G11.claim  T entails prod.G11.
D10.G11.premises  prod.G11, prod.V51, prod.M1, prod.M2, prod.M5, prod.M33, prod.M62, core.A47, dw.A1, dw.A2, dw.A5, dw.A22, dw.V20, dw.V22, spring.A1, spring.A2, spring.A5, spring.A19, spring.V15, spring.V17
D10.G11.delta  Δ_host
D10.G11.verdict  PROVEN UNDER ASSUMPTIONS
D10.G11.conformance  OPEN
D10.G11.delta_m  none; core.O28 and dw.O3 give core.A47 and dw.A22 by code-read, but no ∀ code-read Observation states dw.A1, dw.A2, spring.A1 or spring.A2 for every state
D10.G11.evidence  core.O28, dw.O3, spring.O3; EventBobBundleTest#shouldNotInterceptRemoteCapabilityMatchedByAspect, EventBobConfigTest#shouldNotInterceptRemoteCapabilityMatchedByAspect
D10.G11.derivation  1. Fix a hosted m (Δ_host) with Forwards(m,f,c): prod.M62 gives a state s with RouterBuilt[m](s), a supplied remote declaration rc named c, and target(f) = c.
D10.G11.derivation  2. Suppose ActsOnForwarded(m,i,f): prod.M62 gives an intercepted capability w with InterceptedAs[m](c,w). core.A47 (prod.M2) makes c a name that a class of a supplied JAR declares (prod.M1), or a built-in name.
D10.G11.derivation  3. In the first case Offers(jarSource,c) and Offers(sourceOf(rc),c) hold (dw.V20, spring.V15) with sourceOf(rc) ≠ jarSource (dw.A5, spring.A5), so DuplicateAcrossSources (dw.V22, spring.V17), and dw.A1 or spring.A1 (prod.M5, prod.M33) contradicts RouterBuilt[m](s).
D10.G11.derivation  4. In the second case c = healthcheck (dw.A22, spring.A19), so the remote source offers healthcheck, and dw.A2 or spring.A2 contradicts RouterBuilt[m](s). So ¬ActsOnForwarded(m,i,f); RemoteSupplied and HasInterceptor are not used. T ∪ Δ ⊢ φ. PROVEN UNDER ASSUMPTIONS.
D10.G11.derivation  5. The bridge reads acting by routing, not by result identity: no interceptor is a step of a handler the router could deliver the forwarded event to. HS1 and HS2 make no difference, since jarSource is never a remote source; whether an aspect's pattern matches c plays no part.
D10.G11.derivation  6. Conformance: the host tests send an event to a WireMock remote that an aspect matches and assert the request and the response unchanged, with a local capability of the same aspect intercepted as a control; no Observation formula carries them. OPEN.
```

## D10.G12

```text
D10.G12  [FOL]  ∀m,c,k,p. ConfigEditedOnly(m) ∧ Starts(m) ∧ Hosts(m,c) ∧ Invokes(m,k,c) ∧ FirstMatching(m,p,c) → ∀i. Applies(m,i,k) ↔ AspectInterceptor(m,p,i)
D10.G12.claim  T entails prod.G12.
D10.G12.premises  prod.G12, prod.G10, prod.V13, prod.M52, prod.M56, prod.M58, prod.M65, dw.A23, spring.A20, D10.G10
D10.G12.delta  Δ_host
D10.G12.verdict  PROVEN UNDER ASSUMPTIONS
D10.G12.conformance  CONFIRMED UNDER Δ_M
D10.G12.delta_m  Δ_M = {∀m. Hosted(m)}, as for D10.G10.
D10.G12.evidence  core.O11, core.O27, dw.O14, spring.O15, acc.O61, acc.O62, acc.O79, acc.O80, prod.M7; InterceptCapabilityAcceptanceTest#editedAspectsConfigurationAppliesAtNextStart (realized by DropwizardInterceptCapabilityAcceptanceTest and SpringInterceptCapabilityAcceptanceTest); EventBobBundleTest#shouldApplyEditedAspectsConfigurationAtNextStart, EventBobConfigTest#shouldApplyEditedAspectsConfigurationAtNextStart
D10.G12.derivation  1. The consequent is the first conjunct of prod.G10 for one invocation; lines 1–2 of D10.G10 prove it for every k with Invokes(m,k,c), without the transport of the event (prod.M56, prod.M58).
D10.G12.derivation  2. ConfigEditedOnly and Starts are not used; ConfigEditedOnly is unbridged (prod.M65). T ∪ Δ ⊢ φ. PROVEN UNDER ASSUMPTIONS.
D10.G12.derivation  3. "The edited aspects configuration" is the one that startup reads: each structure m is one startup (prod.V13), and its ga is created from the file read at that startup (dw.A23, spring.A20), through prod.M52. No axiom carries one startup's configuration into another, so an edit takes effect at the next startup, and no change to code or JARs is needed.
D10.G12.derivation  4. Conformance: as D10.G10 line 7, with dw.O14 and spring.O15 for the configuration given to the loader. CONFIRMED UNDER Δ_M. acc.O61 and acc.O62, and acc.O79 and acc.O80, show a running microlith keeping its configuration after the file is edited, and the next start of the same container applying the edit.
```

## D10.G13

```text
D10.G13  [FOL]  ∀m,c,p,k. Hosts(m,c) ∧ FirstMatching(m,p,c) ∧ Invokes(m,k,c) → (∀i. AspectInterceptor(m,p,i) → (ActsOn(m,i,k) ↔ ¬∃i0. AspectInterceptor(m,p,i0) ∧ ListedBefore(m,p,iname(i0),iname(i)) ∧ (Ends(m,i0,k) ∨ FailsOnEvent(m,i0,k)))) ∧ (∀i1,i2. AspectInterceptor(m,p,i1) ∧ AspectInterceptor(m,p,i2) ∧ ListedBefore(m,p,iname(i1),iname(i2)) ∧ ActsOn(m,i1,k) ∧ ActsOn(m,i2,k) → EventBefore(m,k,i1,i2) ∧ ResultBefore(m,k,i2,i1)) ∧ ((∃i. AspectInterceptor(m,p,i) ∧ (Ends(m,i,k) ∨ FailsOnEvent(m,i,k))) → ¬CapabilityActs(m,k)) ∧ (∀i',i. NextOuter(m,p,k,i',i) → reaching(m,k,i') = returns(m,k,i))
D10.G13.claim  T entails prod.G13.
D10.G13.premises  prod.G13, prod.V57, prod.V71, prod.V112, prod.M1, prod.M2, prod.M5, prod.M20, prod.M33, prod.M47, prod.M49, prod.M50, prod.M52, prod.M56, prod.M58, prod.M59, prod.M60, core.V43, core.V86, core.V87, core.A35, core.A37, core.A48, dw.A20, spring.A17, D10.G10
D10.G13.delta  Δ_host; Δ_halt
D10.G13.verdict  PROVEN UNDER ASSUMPTIONS
D10.G13.conformance  OPEN
D10.G13.delta_m  none; core.O16, core.O17 and core.O27 give the chain by code-read, but no Observation states Δ_halt, and the one class per interceptor name at a built router rests on dw.A20 and spring.A17, which no ∀ code-read Observation states
D10.G13.evidence  core.O16, core.O17, core.O27, acc.O51, acc.O55, acc.O56, acc.O69, acc.O73, acc.O74, prod.M7; InterceptCapabilityAcceptanceTest#interceptorsActInListedOrderOverHttp, InterceptCapabilityAcceptanceTest#endingInterceptorStopsCapability, InterceptCapabilityAcceptanceTest#interceptorFailingOnEventStopsCapability (realized by DropwizardInterceptCapabilityAcceptanceTest and SpringInterceptCapabilityAcceptanceTest); InterceptedCapabilityTest#actsInListedOrderOnEventAndReverseOnResult, InterceptedCapabilityTest#endingInterceptorStopsLaterInterceptorsAndCapability, InterceptedCapabilityTest#failingOnEventStopsLaterInterceptorsAndCapability
D10.G13.derivation  1. Fix a hosted m (Δ_host), Invokes(m,k,c) and FirstMatching(m,p,c): as in D10.G10, p is the aspect selected for c, and prod.M56 gives w = cap(k) with InterceptedAs[m](c,w) and a state with RouterBuilt[m]. dw.A20 and spring.A17 (prod.M5, prod.M33) exclude InvalidJars there, so one supplied class declares each interceptor name (core.V43, prod.M1).
D10.G13.derivation  2. core.A48 maps the steps 1..size(w) one to one onto the classes i with AspectInterceptor(m,p,i) (prod.V71, prod.V57, prod.M20, prod.M47, prod.M49, prod.M50), in listed order. The second conjunct is then prod.M59 read on step indices.
D10.G13.derivation  3. First conjunct: by prod.M58 and core.A35, the interceptor at step t acts iff every earlier step passed the event on. Δ_halt makes an acting step that does not pass it on leave a result, so it Ends or FailsOnEvent (core.V86, core.V87, prod.M59); hence i acts iff no interceptor listed before it ends or fails on the event.
D10.G13.derivation  4. Third conjunct: Ends and FailsOnEvent need ¬PassesOn, so core.A35 at step size(w)+1 gives ¬CapabilityActs(m,k) (prod.M59).
D10.G13.derivation  5. Fourth conjunct: NextOuter(m,p,k,i',i) (prod.V112) puts i' at step t-1 when i is at step t, since every step before an acting step acts and is an interceptor of p. Δ_halt gives a result r that step t leaves; core.A37 gives NextGives(k,t-1,r); prod.M60 makes r both reaching(m,k,i') and returns(m,k,i).
D10.G13.derivation  6. T ∪ Δ ⊢ φ. PROVEN UNDER ASSUMPTIONS. Δ_halt is needed: an interceptor that never returns, throws or passes the event on stops the steps after it without Ends or FailsOnEvent, and the first conjunct fails.
D10.G13.derivation  7. Conformance: the code-read Observations cover core.A35, core.A37 and core.A48, but not Δ_halt or the uniqueness of line 1. acc.O51, acc.O55 and acc.O56, and acc.O69, acc.O73 and acc.O74, are instances of the first three conjuncts at both hosts. OPEN.
```
## D10.G14

```text
D10.G14  [FOL]  ∀m,i1,i2. HasInterceptor(m,i1) ∧ HasInterceptor(m,i2) ∧ i1 ≠ i2 ∧ iname(i1) = iname(i2) ∧ Starts(m) → Aborts(m) ∧ AbortNames(m,iname(i1)) ∧ Exits(m) ∧ ¬AcceptsRequests(m)
D10.G14.claim  T entails prod.G14.
D10.G14.premises  prod.G14, prod.V47, prod.V57, prod.A21, prod.M1, prod.M5, prod.M13, prod.M17, prod.M18, prod.M19, prod.M20, prod.M33, prod.M37, prod.M38, prod.M47, prod.M49, prod.M50, prod.M65, core.A28, core.V43, dw.A14, dw.A20, spring.A17, D27, D29
D10.G14.delta  Δ_dw; Δ_term
D10.G14.verdict  UNPROVEN
D10.G14.conformance  OPEN
D10.G14.delta_m  none; under Δ_M = {Starts(M_dupInt), Starts(M_dupInt_sp)}, acc.O43 and acc.O48, read under prod.M7, give Aborts and, at M_dupInt, ¬AcceptsRequests; no Observation formula carries AbortNames or Exits
D10.G14.evidence  acc.O43, acc.O48, core.O23, brdw.O9, acc.O39, caps.O11, caps.O12, caps.O13, prod.M7, prod.M43, prod.M46; BootstrapMicrolithAcceptanceTest#duplicateInterceptorName_abortsStartup (realized by DropwizardBootstrapMicrolithAcceptanceTest and SpringBootstrapMicrolithAcceptanceTest); JarHandlerLoaderTest#loadHandlers_withDuplicateInterceptorName_throws
D10.G14.derivation  1. At a hosted m, prod.V57, prod.M20, prod.M50 and prod.M47 give two distinct classes i1 and i2 of supplied JARs that declare names; prod.M49 with core.A28 makes them declare the one name iname(i1) = iname(i2). So InvalidJars[m] holds through its fourth disjunct (core.V43, prod.M1).
D10.G14.derivation  2. dw.A20 (prod.M5) gives ∀s. ¬RouterBuilt[m](s), so dw.A14 and prod.M17 give ¬AcceptsRequests(m) with Δ_dw. prod.M13 gives a fresh start (prod.V47) whose step is a StepProd step (prod.A21); Δ_term reaches AssemblyAborted, so Aborts(m) (prod.M18). Not vacuous: the abort path of D29 under InvalidJars.
D10.G14.derivation  3. AbortNames is unbridged (prod.M65) and Exits as well (prod.M19), so a model of the case with ¬Exits(m) fails φ. T ⊬ ¬φ: a model in which no microlith starts satisfies φ. Verdict UNPROVEN; the Aborts and ¬AcceptsRequests conjuncts are PROVEN UNDER ASSUMPTIONS.
D10.G14.derivation  4. At a Spring-hosted m, spring.A17 (prod.M33) blocks the router, and Δ_term with prod.M38 and D27 gives Aborts(m). Δ_dw stays because AcceptsRequests is unbridged at a Spring-hosted m (prod.M37).
D10.G14.derivation  5. Conformance: acc.O43 and acc.O48 are instances of the Aborts conjunct, the runs' JARs being two copies of one interceptors JAR (brdw.O9, acc.O39, caps.O11–caps.O13 under prod.M43 and prod.M46); their logs name the duplicated name, which no symbol carries. OPEN.
```

## D10.G15

```text
D10.G15  [FOL]  ∀m,p,n. AspectAt(m,p) ∧ Lists(m,p,n) ∧ ¬(∃i. HasInterceptor(m,i) ∧ iname(i) = n) ∧ Starts(m) → Aborts(m) ∧ AbortNames(m,n) ∧ Exits(m) ∧ ¬AcceptsRequests(m)
D10.G15.claim  T entails prod.G15.
D10.G15.premises  prod.G15, prod.V47, prod.V57, prod.A21, prod.M1, prod.M5, prod.M13, prod.M17, prod.M18, prod.M19, prod.M20, prod.M33, prod.M37, prod.M38, prod.M47, prod.M49, prod.M50, prod.M52, prod.M65, core.A29, core.V43, dw.A14, dw.A20, dw.A23, dw.A24, dw.V33, spring.A17, spring.A20, spring.A21, D27, D29
D10.G15.delta  Δ_dw; Δ_term
D10.G15.verdict  UNPROVEN
D10.G15.conformance  OPEN
D10.G15.delta_m  none; under Δ_M = {Starts(M_cfgUnknown), Starts(M_cfgUnknown_sp)}, acc.O67 and acc.O85, read under prod.M7, give Aborts and, at M_cfgUnknown, ¬AcceptsRequests; no Observation formula carries AbortNames or Exits
D10.G15.evidence  acc.O67, acc.O85, core.O26, brdw.O13, prod.M7, prod.M43; BootstrapMicrolithAcceptanceTest#unknownInterceptorName_abortsStartup (realized by DropwizardBootstrapMicrolithAcceptanceTest and SpringBootstrapMicrolithAcceptanceTest); EventBobBundleTest#shouldThrowWhenAspectListsUnknownInterceptorName, EventBobConfigTest#shouldThrowWhenAspectListsUnknownInterceptorName, JarHandlerLoaderTest#loadHandlers_withAspectListingUnknownInterceptorName_throws
D10.G15.derivation  1. If the aspects configuration fails (dw.V33), dw.A24 blocks the router. Otherwise a location is given: without one, ga has no aspect (dw.A23), so Lists[m](ga,p,n) fails (core.A29), against the antecedent read through prod.M52.
D10.G15.derivation  2. With ga created, the antecedent gives Lists[m](ga,p,n) and no class i of a supplied JAR with iname(i) = n (prod.V57, prod.M20, prod.M47, prod.M50, prod.M49), so no supplied class declares n. InvalidJars[m] holds through its last disjunct (core.V43, prod.M1), and dw.A20 (prod.M5) blocks the router.
D10.G15.derivation  3. In both cases ¬AcceptsRequests(m) with Δ_dw (dw.A14, prod.M17), and Δ_term after a fresh start (prod.M13, prod.V47, prod.A21) gives AssemblyAborted, so Aborts(m) (prod.M18). D29 shows the InvalidJars path non-vacuous.
D10.G15.derivation  4. AbortNames and Exits are unbridged (prod.M65, prod.M19), and T ⊬ ¬φ, as in D10.G14. Verdict UNPROVEN; the Aborts and ¬AcceptsRequests conjuncts are PROVEN UNDER ASSUMPTIONS.
D10.G15.derivation  5. At a Spring-hosted m, spring.A17, spring.A20 and spring.A21 (prod.M33) give the same, with prod.M38 and D27; Δ_dw stays for AcceptsRequests (prod.M37).
D10.G15.derivation  6. Conformance: acc.O67 and acc.O85 are instances of the Aborts conjunct, with InvalidJars and a listed name that no supplied class declares (brdw.O13 under prod.M43); core.O26 reads the check. OPEN.
```

## D10.G16

```text
D10.G16  [FOL]  ∀m,i. HasInterceptor(m,i) ∧ InterceptorCannotLoadOrCreate(m,i) ∧ Starts(m) → Aborts(m) ∧ AbortStatesReason(m) ∧ Exits(m) ∧ ¬AcceptsRequests(m)
D10.G16.claim  T entails prod.G16.
D10.G16.premises  prod.G16, prod.M17, prod.M19, prod.M29, prod.M37, prod.M65
D10.G16.delta  Δ_dw; Δ_term
D10.G16.verdict  UNPROVEN
D10.G16.conformance  OPEN
D10.G16.delta_m  none; under Δ_M = {Starts(M_intFail), Starts(M_intUnloadable)}, acc.O44 and acc.O45 give Aborts and ¬AcceptsRequests, but no Observation states InterceptorCannotLoadOrCreate, AbortStatesReason or Exits, which have no structure image
D10.G16.evidence  acc.O44, acc.O45, acc.O49, acc.O50, caps.O8, caps.O16, caps.O18, prod.M7, prod.M46; BootstrapMicrolithAcceptanceTest#interceptorFailingAtCreation_abortsStartup, BootstrapMicrolithAcceptanceTest#unloadableInterceptor_abortsStartup (realized by DropwizardBootstrapMicrolithAcceptanceTest and SpringBootstrapMicrolithAcceptanceTest); JarHandlerLoaderTest#loadHandlers_withUnloadableInterceptor_throws, JarHandlerLoaderTest#loadHandlers_withInterceptorFailingAtCreation_throws
D10.G16.derivation  1. prod.M65 leaves InterceptorCannotLoadOrCreate unbridged, as prod.M29 leaves its capability twin: the core Export names no Loadable or Creatable, so T constrains it nowhere.
D10.G16.derivation  2. Countermodel: a valid Dropwizard-hosted microlith that reaches ServerStarted, with InterceptorCannotLoadOrCreate set true for one of its interceptors. T ∪ Δ holds and ¬AcceptsRequests fails (prod.M17).
D10.G16.derivation  3. AbortStatesReason (prod.M65) and Exits (prod.M19) are unbridged as well. T ⊬ ¬φ: a model in which no microlith starts satisfies φ. Verdict UNPROVEN, also under Δ. Δ_dw stays: AcceptsRequests is unbridged at a Spring-hosted m (prod.M37).
D10.G16.derivation  4. Conformance: acc.O44, acc.O45, acc.O49 and acc.O50 show the aborts at both hosts; caps.O16, caps.O18 and caps.O8, under prod.M46, record the faults, which no core Export symbol carries. OPEN.
```

## D10.G17

```text
D10.G17  [FOL]  ∀m,i. HasInterceptor(m,i) ∧ ¬(∃p. AspectAt(m,p) ∧ Lists(m,p,iname(i))) ∧ Starts(m) → WarnsNaming(m,iname(i)) ∧ ¬AbortsForUnlisted(m,i)
D10.G17.claim  T entails prod.G17.
D10.G17.premises  prod.G17, prod.V57, prod.M1, prod.M2, prod.M13, prod.M20, prod.M47, prod.M49, prod.M50, prod.M52, prod.M63, prod.M65, core.V43, core.T7, core.A51, dw.V33, D29
D10.G17.delta  Δ_host; Δ_term
D10.G17.verdict  UNPROVEN
D10.G17.conformance  OPEN
D10.G17.delta_m  Δ_M = {Starts(M_dupInt)}. acc.O43 gives InvalidJars at M_dupInt, which has no aspects location (brdw.O1), so no aspect lists its interceptors; core.O30 makes Warned false there, so WarnsNaming fails (prod.M63) and Obs ∪ Δ_M ∪ {φ} ⊢ ⊥. This is the gap of line 4, recorded by decision (a), not a code fault.
D10.G17.evidence  acc.O42, acc.O43, acc.O47, acc.O63, acc.O81, core.O30, brdw.O1, prod.M7, prod.M43; BootstrapMicrolithAcceptanceTest#interceptorOnlyJarBesideCapabilityJar_startsAndWarnsForEveryInterceptor (realized by DropwizardBootstrapMicrolithAcceptanceTest and SpringBootstrapMicrolithAcceptanceTest); InterceptCapabilityAcceptanceTest#noAspectsConfigurationWarnsForEveryInterceptor (realized by DropwizardInterceptCapabilityAcceptanceTest and SpringInterceptCapabilityAcceptanceTest); JarHandlerLoaderTest#loadHandlers_withUnlistedInterceptor_logsWarningNamingIt
D10.G17.derivation  1. prod.M63 reads WarnsNaming(m,x) as the loader's warning Warned[m](x). core.A51 (prod.M2) gives it once every JAR is scanned and no check made before creation fails; no axiom gives it otherwise.
D10.G17.derivation  2. Countermodel: a hosted m with an interceptor i that no aspect lists (prod.V57, prod.M20, prod.M47, prod.M49, prod.M50, prod.M52), beside two supplied JARs that declare one capability name. InvalidJars holds (core.V43, prod.M1), D29 gives Starts(m) (prod.M13) through core.T7, and Warned[m](iname(i)) false satisfies T. Δ_term holds there.
D10.G17.derivation  3. AbortsForUnlisted is unbridged (prod.M65): no symbol carries the reason of an abort, although no check of the loader (core.V43) or of a host (dw.V33) has a condition on an interceptor that no aspect lists. So the second conjunct is unconstrained too.
D10.G17.derivation  4. T ⊬ ¬φ: a model in which no microlith starts satisfies φ. Verdict UNPROVEN. Cause, recorded by decision (a): another abort precedes the warning, the Given of the AC does not exclude one, and fail-on-first checking reports one fault.
D10.G17.derivation  5. In a startup that passes the checks made before creation, core.A51 gives the warning, so the first conjunct holds there under Δ_host.
D10.G17.derivation  6. Conformance: acc.O42 and acc.O47 show the warnings in runs without an aspects configuration, acc.O63 and acc.O81 for all six probe interceptors; core.O30 states by code-read that the loader warns only after the checks pass. The instance of Δ_M shows the gap. OPEN.
```

## D10.G18

```text
D10.G18  [FOL]  ∀m,m'. SameJarsAndConfig(m,m') ∧ DropwizardBased(m) ∧ SpringBased(m') → ⋀_{k ∈ {8..17, 19..24}} (ψ_k(m) ∧ ψ_k(m'))
D10.G18.claim  T entails prod.G18.
D10.G18.premises  prod.G18, prod.M8, prod.M64, prod.M65, prod.V51, D10.G8, D10.G10, D10.G13
D10.G18.delta  none
D10.G18.verdict  UNPROVEN
D10.G18.conformance  OPEN
D10.G18.delta_m  none; every acc Observation of the use case has a Dropwizard and a Spring run, and φ is universal
D10.G18.evidence  acc.O39, acc.O40, acc.O51–acc.O68, acc.O69–acc.O86, prod.M7; InterceptCapabilityAcceptanceTest#interceptorsActInListedOrderOverHttp (realized by DropwizardInterceptCapabilityAcceptanceTest and SpringInterceptCapabilityAcceptanceTest)
D10.G18.derivation  1. prod.M64 bridges DropwizardBased and SpringBased to DwHosted and SpringHosted. SameJarsAndConfig stays unbridged (prod.M65), since it relates two structures.
D10.G18.derivation  2. Each ψ_k is a Goal that quantifies over every microlith, so the Goals entail φ: prod.G18 adds the duty of evidence at both hosts, not a new guarantee.
D10.G18.derivation  3. Over T, ψ_8 is not provable (D10.G8): its countermodel at a Dropwizard-hosted m, beside a Spring-hosted m' with SameJarsAndConfig set true, fails φ. T ⊬ ¬φ: a model with no such pair satisfies φ. Verdict UNPROVEN.
D10.G18.derivation  4. The conjuncts proven under Δ_host, such as D10.G10 and D10.G13, hold at both hosts alike: each bridge is guarded by Hosted(m) (prod.V51), and each host symbol it uses is a pair of prod.M8.
D10.G18.derivation  5. Conformance: acc.O51–acc.O68 at Dropwizard runs and acc.O69–acc.O86 at Spring runs come in twins, one test method each, on the same JARs (acc.O39, acc.O40) and the same aspects configuration. OPEN.
```

## D10.G19

```text
D10.G19  [FOL]  ∀m,c,k,p,i. Hosts(m,c) ∧ Invokes(m,k,c) ∧ FirstMatching(m,p,c) ∧ CapabilityActs(m,k) ∧ Innermost(m,p,k,i) → reaching(m,k,i) = capabilityResult(m,k)
D10.G19.claim  T entails prod.G19.
D10.G19.premises  prod.G19, core.A49, prod.V113, prod.M56, prod.M58, prod.M59, prod.M60, core.V55, core.A35, core.A37, core.A48, D10.G13
D10.G19.delta  Δ_host; Δ_halt
D10.G19.verdict  PROVEN UNDER ASSUMPTIONS
D10.G19.conformance  CONFIRMED UNDER Δ_M
D10.G19.delta_m  Δ_M = {∀m. Hosted(m)} ∪ Δ_halt: Δ_halt has no Observation.
D10.G19.evidence  core.O16, core.O17, core.O27, acc.O51, acc.O57, acc.O69, acc.O75, prod.M7; InterceptCapabilityAcceptanceTest#capabilityFailureReachesInterceptors (realized by DropwizardInterceptCapabilityAcceptanceTest and SpringInterceptCapabilityAcceptanceTest); InterceptedCapabilityTest#capabilitySuccessReachesEachInterceptor, InterceptedCapabilityTest#capabilityFailureReachesEachInterceptorAsSameInstance
D10.G19.derivation  1. At a hosted m, prod.M56 gives w = cap(k) and core.A48 makes its steps 1..size(w) the interceptors of p in listed order. ActsOn (prod.M58) puts each acting interceptor at its step.
D10.G19.derivation  2. CapabilityActs(m,k) is Acts at step size(w)+1 (prod.M59), so by core.A35 every step 1..size(w) passed the event on and acts. Innermost(m,p,k,i) (prod.V113) is the last listed acting interceptor of p, so i is at step size(w) ≥ 1: an interceptor at a later step would act and be listed after i.
D10.G19.derivation  3. Δ_halt gives a result r that the wrapped handler leaves at step size(w)+1, and core.A37 gives NextGives(k,size(w),r). prod.M60 makes reaching(m,k,i) = r = capabilityResult(m,k).
D10.G19.derivation  4. The result then reaches the other interceptors as passed outward by those listed after them (D10.G13 line 5). T ∪ Δ ⊢ φ. PROVEN UNDER ASSUMPTIONS. Without Δ_halt, a handler that never completes leaves both terms free.
D10.G19.derivation  5. Results are core results (core.V55): an event returned or a failure thrown, one instance each, so "a success or a failure" needs no case split, and the Event to Result reading of core.A49 is not needed here.
D10.G19.derivation  6. Conformance: core.O16, core.O17 and core.O27 give core.A35, core.A37 and core.A48 by code-read, so Obs ∪ Δ_M ⊢ φ. CONFIRMED UNDER Δ_M. acc.O51 (a success) and acc.O57 (a failure reaching recover), and acc.O69 and acc.O75, are instances.
```

## D10.G20

```text
D10.G20  [FOL]  ∀m,c,k,p,i. Hosts(m,c) ∧ Invokes(m,k,c) ∧ FirstMatching(m,p,c) ∧ AspectInterceptor(m,p,i) ∧ ActsOn(m,i,k) ∧ InterceptorFails(m,i,k) → TreatedAsCapabilityFailure(m,k) ∧ returns(m,k,i) = failureOf(m,k,i) ∧ (∀i'. NextOuter(m,p,k,i',i) → reaching(m,k,i') = failureOf(m,k,i))
D10.G20.claim  T entails prod.G20.
D10.G20.premises  prod.G20, prod.G24, prod.V112, prod.M2, prod.M56, prod.M59, prod.M60, prod.M61, core.A35, core.A37, core.A38, core.A48, core.A50, D10.G13
D10.G20.delta  Δ_host
D10.G20.verdict  PROVEN UNDER ASSUMPTIONS
D10.G20.conformance  CONFIRMED UNDER Δ_M
D10.G20.delta_m  Δ_M = {∀m. Hosted(m)}, as for D10.G10.
D10.G20.evidence  core.O16, core.O17, core.O27, core.O29, acc.O56, acc.O58, acc.O59, acc.O74, acc.O76, acc.O77, prod.M7; InterceptCapabilityAcceptanceTest#interceptorFailingOnResultReturnsErrorEvent, InterceptCapabilityAcceptanceTest#syncDispatchToFailingInterceptedCapabilityReturnsErrorEvent (realized by DropwizardInterceptCapabilityAcceptanceTest and SpringInterceptCapabilityAcceptanceTest); InterceptedCapabilityTest#interceptorFailureOnResultReachesEarlierInterceptors
D10.G20.derivation  1. InterceptorFails(m,i,k) (prod.M59) gives a step t of w = cap(k) with class i that leaves a failure r of its own: IsFailure(r) ∧ ¬NextGives(k,t,r). prod.M60 gives failureOf(m,k,i) = r and returns(m,k,i) = r, unique by core.A38: the second conjunct.
D10.G20.derivation  2. Third conjunct: NextOuter(m,p,k,i',i) puts i' at step t-1 (D10.G13 line 5, with core.A35 and core.A48); core.A37 gives NextGives(k,t-1,r) from the result step t leaves, and prod.M60 gives reaching(m,k,i') = r. No Δ_halt is needed, since step t leaves r.
D10.G20.derivation  3. First conjunct: prod.M56 gives a state whose open router holds the handler h that w wraps, under the target of ev(k). core.A50 (prod.M2) makes every failure w throws to its caller a handler failure of that routing, so TreatedAsCapabilityFailure(m,k) (prod.M61).
D10.G20.derivation  4. Plan requirement: FailsOnEvent implies InterceptorFails, since a step that never passed the event on gets nothing from its next step (core.A37). With design decision D5, a replacement by a failure is an interceptor failure, carried here; prod.G24 carries replacements by a success.
D10.G20.derivation  5. T ∪ Δ ⊢ φ. PROVEN UNDER ASSUMPTIONS.
D10.G20.derivation  6. Conformance: core.O16, core.O17, core.O27 and core.O29 give core.A35, core.A37, core.A38, core.A48 and core.A50 by code-read, so Obs ∪ Δ_M ⊢ φ. CONFIRMED UNDER Δ_M. acc.O58 and acc.O56, acc.O76 and acc.O74 are instances, and acc.O59 and acc.O77 show a synchronous dispatch to an intercepted capability whose interceptor fails reaching the caller's error callback.
```

## D10.G21

```text
D10.G21  [FOL]  ∀m. ¬ConfigSupplied(m) ∧ Starts(m) → ¬AbortsForNoConfig(m) ∧ ¬(∃p. AspectAt(m,p))
D10.G21.claim  T entails prod.G21.
D10.G21.premises  prod.G21, prod.V51, prod.M2, prod.M5, prod.M33, prod.M52, prod.M53, prod.M54, core.V43, core.A29, dw.A23, dw.T9, dw.V33, spring.A20, spring.T8, spring.V28
D10.G21.delta  Δ_host
D10.G21.verdict  PROVEN UNDER ASSUMPTIONS
D10.G21.conformance  CONFIRMED UNDER Δ_M
D10.G21.delta_m  Δ_M = {∀m. Hosted(m)}, as for D10.G10.
D10.G21.evidence  core.O15, dw.O14, spring.O15, acc.O63, acc.O81, prod.M7; EventBobBundleTest#shouldStartWithoutAspectsConfiguration, EventBobConfigTest#shouldStartWithoutAspectsConfiguration; InterceptCapabilityAcceptanceTest#noAspectsConfigurationWarnsForEveryInterceptor (realized by DropwizardInterceptCapabilityAcceptanceTest and SpringInterceptCapabilityAcceptanceTest)
D10.G21.derivation  1. Fix a hosted m (Δ_host, prod.V51) with ¬ConfigSupplied(m): prod.M53 gives ¬LocationGiven[m].
D10.G21.derivation  2. dw.A23 or spring.A20 (prod.M5, prod.M33) gives ¬AspectAt[m](ga,p) for every p, so ¬∃p. AspectAt(m,p) (prod.M52). Every Goal reads the configuration through prod.M52, so the microlith behaves as if supplied an aspects configuration with no aspect.
D10.G21.derivation  3. First conjunct: prod.M54 offers two aspects reasons. AbortReadingAspects (dw.T9, spring.T8) needs ReadFails, which needs LocationGiven (dw.V33, spring.V28), so no such step exists. The loader's check needs Lists[m](ga,p,x), which gives AspectAt[m](ga,p) (core.A29, prod.M2), against line 2. So prod.M54 gives ¬AbortsForNoConfig(m). Starts is not used. T ∪ Δ ⊢ φ. PROVEN UNDER ASSUMPTIONS.
D10.G21.derivation  4. The first conjunct rests on prod.M54, which reads the reason "no aspects configuration is supplied" as an abort for an aspects reason without a location: the configuration step failing, or an aspect listing an interceptor name no JAR declares (core.V43). The other aborts concern JARs, interceptor classes, remotes and duplicates, whatever the configuration. The proof needs dw.A23 or spring.A20 and core.A29, not the definitions alone.
D10.G21.derivation  5. Conformance: dw.O14 and spring.O15 give dw.A23 and spring.A20, and core.O15 gives core.A29, by code-read; through prod.M52–prod.M54 and the definitions of dw.T9 and spring.T8, Obs ∪ Δ_M ⊢ φ. CONFIRMED UNDER Δ_M. acc.O63 and acc.O81 show runs without a location that start and serve a capability unintercepted.
```

## D10.G22

```text
D10.G22  [FOL]  ∀m. (ConfigUnreadable(m) ∨ ConfigMalformed(m) ∨ HasInvalidPattern(m)) ∧ Starts(m) → Aborts(m) ∧ AbortStatesReason(m) ∧ Exits(m) ∧ ¬AcceptsRequests(m)
D10.G22.claim  T entails prod.G22.
D10.G22.premises  prod.G22, dw.T2, dw.T5, prod.V47, prod.V52, prod.A21, prod.M5, prod.M13, prod.M17, prod.M18, prod.M19, prod.M33, prod.M37, prod.M38, prod.M53, prod.M65, core.V64, dw.A14, dw.A19, dw.A24, dw.T9, dw.V33, spring.A16, spring.A21, spring.T8, spring.V28, D27, D30
D10.G22.delta  Δ_dw
D10.G22.verdict  UNPROVEN
D10.G22.conformance  OPEN
D10.G22.delta_m  none; under Δ_M = {Starts(M_cfgUnreadable), Starts(M_cfgMalformed), Starts(M_cfgPattern)}, acc.O64, acc.O65 and acc.O66 give Aborts and ¬AcceptsRequests; no Observation formula carries AbortStatesReason or Exits
D10.G22.evidence  acc.O64, acc.O65, acc.O66, acc.O82, acc.O83, acc.O84, dw.O15, spring.O16, brdw.O13, prod.M7, prod.M43; BootstrapMicrolithAcceptanceTest#unreadableAspectsConfiguration_abortsStartup, BootstrapMicrolithAcceptanceTest#malformedAspectsConfiguration_abortsStartup, BootstrapMicrolithAcceptanceTest#invalidCapabilityNamePattern_abortsStartup (realized by DropwizardBootstrapMicrolithAcceptanceTest and SpringBootstrapMicrolithAcceptanceTest); EventBobBundleTest#shouldThrowWhenAspectsConfigurationCannotBeRead, EventBobBundleTest#shouldThrowWhenAspectsConfigurationIsMalformed, EventBobBundleTest#shouldThrowWhenAspectsConfigurationHasInvalidPattern, io.eventbob.dropwizard.AspectsConfigurationReaderTest#missingFileCannotBeRead, io.eventbob.spring.AspectsConfigurationReaderTest#missingFileCannotBeRead
D10.G22.derivation  1. prod.M53 turns each disjunct into LocationGiven[m] with AspectsUnreadable[m], AspectsMalformed[m], or BadPattern[m](gd,q) for some q, which core.V64 makes Faulty[m](gd,q). So ReadFails[m] (dw.V33, spring.V28).
D10.G22.derivation  2. dw.A24 (prod.M5) gives ∀s. ¬RouterBuilt[m](s), so dw.A14 and prod.M17 give ¬AcceptsRequests(m) with Δ_dw.
D10.G22.derivation  3. prod.M13 gives a fresh start (prod.V47) with a StepProd step (prod.A21). Under ReadFails the only step enabled there is dw.T9 (dw.A19): core loading, dw.T2 and dw.T5 are guarded off, and the other Steps need a merged registry, a router or a server. So the step sets AssemblyAborted and Aborts(m) follows (prod.M18) with Δ_dw alone; no Δ_term is needed. D30 keeps it.
D10.G22.derivation  4. AbortStatesReason (prod.M65) and Exits (prod.M19) are unbridged, so a model of the case with ¬Exits(m) fails φ. T ⊬ ¬φ: a model in which no microlith starts satisfies φ. Verdict UNPROVEN; the Aborts and ¬AcceptsRequests conjuncts are PROVEN UNDER ASSUMPTIONS, with Δ_dw alone.
D10.G22.derivation  5. At a Spring-hosted m, spring.A21, spring.T8 and spring.A16 (prod.M33) give Aborts(m) the same way from the start state of prod.M38 (prod.V52, D27); Δ_dw stays for AcceptsRequests (prod.M37).
D10.G22.derivation  6. Conformance: acc.O64–acc.O66 and acc.O82–acc.O84 are instances of the Aborts conjunct; dw.O15 and spring.O16 read the failure before the loader exists by code-read. No Observation carries Exits. OPEN.
```

## D10.G23

```text
D10.G23  [FOL]  ∀m,p,n. AspectAt(m,p) ∧ ListsTwice(m,p,n) ∧ Starts(m) → Aborts(m) ∧ AbortNames(m,n) ∧ Exits(m) ∧ ¬AcceptsRequests(m)
D10.G23.claim  T entails prod.G23.
D10.G23.premises  prod.G23, prod.M17, prod.M19, prod.M37, prod.M53, prod.M65, core.V64, dw.V33, spring.V28, D10.G22
D10.G23.delta  Δ_dw
D10.G23.verdict  UNPROVEN
D10.G23.conformance  OPEN
D10.G23.delta_m  none; under Δ_M = {Starts(M_cfgTwice), Starts(M_cfgTwice_sp)}, acc.O68 and acc.O86 give Aborts and, at M_cfgTwice, ¬AcceptsRequests; no Observation formula carries AbortNames or Exits
D10.G23.evidence  acc.O68, acc.O86, core.O13, core.O14, prod.M7; BootstrapMicrolithAcceptanceTest#interceptorNameListedTwice_abortsStartup (realized by DropwizardBootstrapMicrolithAcceptanceTest and SpringBootstrapMicrolithAcceptanceTest); EventBobBundleTest#shouldThrowWhenAspectListsInterceptorNameTwice, EventBobConfigTest#shouldThrowWhenAspectListsInterceptorNameTwice, AspectsConfigurationTest#rejectsNameListedTwiceInOneAspect
D10.G23.derivation  1. prod.M53 turns ListsTwice(m,p,n) into LocationGiven[m] ∧ ListsTwice[m](gd,p,n), which core.V64 makes Faulty[m](gd,p). So ReadFails[m] (dw.V33, spring.V28). AspectAt(m,p) is not used.
D10.G23.derivation  2. Lines 2, 3 and 5 of D10.G22 then give ¬AcceptsRequests(m) with Δ_dw (prod.M17) and Aborts(m) with Δ_dw alone, at both hosts.
D10.G23.derivation  3. AbortNames (prod.M65) and Exits (prod.M19) are unbridged, so a model with ¬Exits(m) fails φ. T ⊬ ¬φ: a model in which no microlith starts satisfies φ. Verdict UNPROVEN; the Aborts and ¬AcceptsRequests conjuncts are PROVEN UNDER ASSUMPTIONS. Δ_dw stays for AcceptsRequests (prod.M37).
D10.G23.derivation  4. Conformance: acc.O68 and acc.O86 are instances of the Aborts conjunct; core.O13 and core.O14 read the check that rejects a name listed twice in one aspect, naming the aspect and the name. No Observation carries Exits. OPEN.
```

## D10.G24

```text
D10.G24  [FOL]  ∀m,c,k,p,i. Hosts(m,c) ∧ Invokes(m,k,c) ∧ FirstMatching(m,p,c) ∧ AspectInterceptor(m,p,i) ∧ Replaces(m,i,k) → (∀i'. NextOuter(m,p,k,i',i) → reaching(m,k,i') = returns(m,k,i)) ∧ CallerGetsInterceptedResult(m,k)
D10.G24.claim  T entails prod.G24.
D10.G24.premises  prod.G24, prod.V107, prod.V112, prod.M2, prod.M56, prod.M58, prod.M60, prod.M61, core.A35, core.A37, core.A48, core.A49, core.A50, D10.G13, D10.G20
D10.G24.delta  Δ_host; Δ_halt
D10.G24.verdict  PROVEN UNDER ASSUMPTIONS
D10.G24.conformance  CONFIRMED UNDER Δ_M
D10.G24.delta_m  Δ_M = {∀m. Hosted(m)} ∪ Δ_halt ∪ {core.A49}: core.A49 reads a result as an event returned or a failure thrown, which no code-read states.
D10.G24.evidence  core.O16, core.O17, core.O27, core.O29, acc.O57, acc.O58, acc.O75, acc.O76, prod.M7; InterceptCapabilityAcceptanceTest#capabilityFailureReachesInterceptors, InterceptCapabilityAcceptanceTest#interceptorFailingOnResultReturnsErrorEvent (realized by DropwizardInterceptCapabilityAcceptanceTest and SpringInterceptCapabilityAcceptanceTest); InterceptedCapabilityTest#replacingFailureWithSuccessReachesEarlierInterceptors, InterceptedCapabilityTest#replacingSuccessWithFailureReachesEarlierInterceptors
D10.G24.derivation  1. Replaces(m,i,k) gives ActsOn(m,i,k) (prod.V107), so i is at a step t of w = cap(k) (prod.M58). NextOuter(m,p,k,i',i) (prod.V112) puts i' at step t-1, as in D10.G13 line 5, with core.A35 and core.A48.
D10.G24.derivation  2. Δ_halt gives a result r that step t leaves; core.A37 gives NextGives(k,t-1,r), and prod.M60 gives reaching(m,k,i') = r = returns(m,k,i). So the replacement reaches the nearest interceptor listed before i, and D10.G13 line 5 carries it on.
D10.G24.derivation  3. Second conjunct: prod.M56 gives a state whose open router holds the handler that w wraps. For a result x the intercepted capability gives its caller, a failure is a handler failure (core.A50); a success is x = ret(r) for an event r (core.A49), which core.A50 makes the routing result. So CallerGetsInterceptedResult(m,k) (prod.M61).
D10.G24.derivation  4. With design decision D5, a replacement by a failure is an interceptor failure; prod.V107 excludes InterceptorFails, so prod.G24 covers replacements by a success, and D10.G20 gives the same equation for a failure. The two readings agree.
D10.G24.derivation  5. T ∪ Δ ⊢ φ. PROVEN UNDER ASSUMPTIONS.
D10.G24.derivation  6. Conformance: core.O16, core.O17, core.O27 and core.O29 give core.A35, core.A37, core.A48 and core.A50 by code-read, so Obs ∪ Δ_M ⊢ φ. CONFIRMED UNDER Δ_M. acc.O57 and acc.O75 show a failure replaced by a success reaching mark-a and the caller; acc.O58 and acc.O76 a success replaced by a failure.
```
## D10.P5

```text
D10.P5  [FOL]  ∀m,j,i. JarSupplied(m,j) ∧ JarContributesInterceptor(m,j,i) ∧ Starts(m) → AvailableUnder(m,i,iname(i))
D10.P5.claim  The Goals prod.G8–prod.G24 of their business use case entail the Value clause prod.P5.
D10.P5.premises  prod.P5, prod.G8, D10.G8
D10.P5.delta  none
D10.P5.verdict  PROVEN
D10.P5.conformance  OPEN
D10.P5.delta_m  none; as for D10.G8, whose formula ψ is
D10.P5.evidence  acc.O51, acc.O69
D10.P5.derivation  1. ψ is prod.G8, so ⋀G ⊢ ψ. Verdict PROVEN.
D10.P5.derivation  2. "By supplying their JAR alone" is carried, as in prod.G8, by the quantification over every microlith, including one whose host application holds nothing for the interceptor.
D10.P5.derivation  3. Conformance: as D10.G8; acc.O51 and acc.O69 are instances, and the gap of D10.G8 line 4 applies. OPEN.
```

## D10.P6

```text
D10.P6  [FOL]  ∀m,c,k. Hosts(m,c) ∧ Invokes(m,k,c) ∧ (OverHttp(k) ∨ ByHostedCapability(m,k)) → (∀p. FirstMatching(m,p,c) → (∀i. Applies(m,i,k) ↔ AspectInterceptor(m,p,i)) ∧ (∀i1,i2. AspectInterceptor(m,p,i1) ∧ AspectInterceptor(m,p,i2) ∧ ListedBefore(m,p,iname(i1),iname(i2)) ∧ ActsOn(m,i1,k) ∧ ActsOn(m,i2,k) → EventBefore(m,k,i1,i2) ∧ ResultBefore(m,k,i2,i1))) ∧ (¬(∃p. AspectAt(m,p) ∧ Matches(m,p,c)) → ∀i. ¬Applies(m,i,k)) ∧ (∀i. ActsOn(m,i,k) → Applies(m,i,k))
D10.P6.claim  The Goals prod.G8–prod.G24 of their business use case entail the Value clause prod.P6.
D10.P6.premises  prod.P6, core.A48, prod.M59, prod.G10, prod.G13, D10.G10, D10.G13
D10.P6.delta  none
D10.P6.verdict  PROVEN
D10.P6.conformance  CONFIRMED UNDER Δ_M
D10.P6.delta_m  Δ_M = {∀m. Hosted(m)}, as for D10.G10.
D10.P6.evidence  core.O11, core.O27, acc.O51, acc.O53, acc.O69, acc.O71
D10.P6.derivation  1. The selection conjuncts and "only those act" are those of prod.G10, under the same antecedent.
D10.P6.derivation  2. The order conjunct is the second conjunct of prod.G13, whose antecedent Hosts ∧ FirstMatching ∧ Invokes the conjunct supplies. So ⋀G ⊢ ψ. Verdict PROVEN.
D10.P6.derivation  3. Conformance: D10.G10 line 7 covers the selection conjuncts. The order conjunct needs only core.A48 and the step reading of prod.M59, not the class uniqueness of D10.G13 line 1, since ActsOn puts each interceptor at its own step; core.O27 states core.A48. So Obs ∪ Δ_M ⊢ ψ. CONFIRMED UNDER Δ_M.
```

## D10.P7

```text
D10.P7  [FOL]  ∀m,c,k1,k2,i. Hosts(m,c) ∧ Invokes(m,k1,c) ∧ Invokes(m,k2,c) ∧ (OverHttp(k1) ∨ ByHostedCapability(m,k1)) ∧ (OverHttp(k2) ∨ ByHostedCapability(m,k2)) → (Applies(m,i,k1) ↔ Applies(m,i,k2))
D10.P7.claim  The Goals prod.G8–prod.G24 of their business use case entail the Value clause prod.P7.
D10.P7.premises  prod.P7, prod.G10, prod.V66, prod.V70, D10.G10
D10.P7.delta  none
D10.P7.verdict  PROVEN
D10.P7.conformance  CONFIRMED UNDER Δ_M
D10.P7.delta_m  Δ_M = {∀m. Hosted(m)}, as for D10.G10.
D10.P7.evidence  acc.O52, acc.O70, core.O11, core.O27
D10.P7.derivation  1. If some aspect's pattern matches c, the least such position p exists, since positions are the standard naturals (prod.V66), and FirstMatching(m,p,c) holds (prod.V70). prod.G10 then gives Applies(m,i,k) ↔ AspectInterceptor(m,p,i) for k1 and for k2.
D10.P7.derivation  2. Otherwise prod.G10 gives ¬Applies(m,i,k1) and ¬Applies(m,i,k2). In both cases the equivalence holds, so ⋀G ⊢ ψ. Verdict PROVEN.
D10.P7.derivation  3. Conformance: as D10.G10 line 7. CONFIRMED UNDER Δ_M. acc.O52 and acc.O70 show a capability dispatched to by another hosted capability intercepted as over HTTP.
```

## D10.P8

```text
D10.P8  [FOL]  ∀m,c,f,i. RemoteSupplied(m,c) ∧ Forwards(m,f,c) ∧ HasInterceptor(m,i) → ¬ActsOnForwarded(m,i,f)
D10.P8.claim  The Goals prod.G8–prod.G24 of their business use case entail the Value clause prod.P8.
D10.P8.premises  prod.P8, prod.G11, D10.G11
D10.P8.delta  none
D10.P8.verdict  PROVEN
D10.P8.conformance  OPEN
D10.P8.delta_m  none; as for D10.G11, whose formula ψ is
D10.P8.evidence  core.O28; EventBobBundleTest#shouldNotInterceptRemoteCapabilityMatchedByAspect, EventBobConfigTest#shouldNotInterceptRemoteCapabilityMatchedByAspect
D10.P8.derivation  1. ψ is prod.G11, so ⋀G ⊢ ψ. Verdict PROVEN.
D10.P8.derivation  2. "Applies none" is read as "none acts on it", since a forwarding is not an invocation (prod.P8.gloss).
D10.P8.derivation  3. Conformance: as D10.G11 line 6. OPEN.
```

## D10.P9

```text
D10.P9  [FOL]  ∀m,j,i,d. JarSupplied(m,j) ∧ JarContributesInterceptor(m,j,i) ∧ Carries(j,d) → ResolvesTo(m,i,d) ∧ (∀d'. OtherVersion(d',d) → ¬ResolvesTo(m,i,d')) ∧ (∀j',c. j' ≠ j ∧ JarSupplied(m,j') ∧ JarContributes(m,j',c) → ¬VisibleToCapability(m,d,c)) ∧ (∀j',i'. j' ≠ j ∧ JarSupplied(m,j') ∧ JarContributesInterceptor(m,j',i') → ¬VisibleToInterceptor(m,d,i')) ∧ (∀j',d'. j' ≠ j ∧ JarSupplied(m,j') ∧ Carries(j',d') → ¬VisibleToInterceptor(m,d',i))
D10.P9.claim  The Goals prod.G8–prod.G24 of their business use case entail the Value clause prod.P9.
D10.P9.premises  prod.P9, prod.G9, D10.G9
D10.P9.delta  none
D10.P9.verdict  PROVEN
D10.P9.conformance  OPEN
D10.P9.delta_m  none; as for D10.G9, whose formula ψ is
D10.P9.evidence  JarHandlerLoaderTest#loadHandlers_interceptorUsesItsOwnLibraryVersion
D10.P9.derivation  1. ψ is prod.G9, so ⋀G ⊢ ψ. Verdict PROVEN.
D10.P9.derivation  2. The Value promises no more than prod.G9: "isolated from those of other JARs" is its last three conjuncts.
D10.P9.derivation  3. Conformance: as D10.G9; the business dependency symbols stay unbridged. OPEN.
```

## D10.P10

```text
D10.P10  [FOL]  ∀m. Starts(m) ∧ (ConfigUnreadable(m) ∨ ConfigMalformed(m) ∨ HasInvalidPattern(m) ∨ (∃i1,i2. HasInterceptor(m,i1) ∧ HasInterceptor(m,i2) ∧ i1 ≠ i2 ∧ iname(i1) = iname(i2)) ∨ (∃p,n. AspectAt(m,p) ∧ Lists(m,p,n) ∧ ¬∃i. HasInterceptor(m,i) ∧ iname(i) = n) ∨ (∃p,n. AspectAt(m,p) ∧ ListsTwice(m,p,n)) ∨ (∃i. HasInterceptor(m,i) ∧ InterceptorCannotLoadOrCreate(m,i))) → Aborts(m) ∧ ¬AcceptsRequests(m)
D10.P10.claim  The Goals prod.G8–prod.G24 of their business use case entail the Value clause prod.P10.
D10.P10.premises  prod.P10, prod.P1, prod.G14, prod.G15, prod.G16, prod.G22, prod.G23, D10.G14, D10.G15, D10.G22, D10.G23
D10.P10.delta  none
D10.P10.verdict  PROVEN
D10.P10.conformance  OPEN
D10.P10.delta_m  none; under Δ_M = {Starts(M_dupInt), Starts(M_intFail), Starts(M_cfgUnreadable), Starts(M_cfgMalformed), Starts(M_cfgPattern), Starts(M_cfgUnknown), Starts(M_cfgTwice)}, acc.O43, acc.O44 and acc.O64–acc.O68 are instances of ψ, and none refutes it
D10.P10.evidence  acc.O43, acc.O44, acc.O64, acc.O68, acc.O82, acc.O86
D10.P10.derivation  1. Each disjunct of ψ is the antecedent of one Goal, with Starts: prod.G22 for the first three, prod.G14 for a duplicate name, prod.G15 for an unknown name, prod.G23 for a name listed twice, prod.G16 for an interceptor that cannot be loaded or created.
D10.P10.derivation  2. Each of those Goals concludes Aborts(m) ∧ ¬AcceptsRequests(m), among other conjuncts. So ⋀G ⊢ ψ. Verdict PROVEN. "Fails fast" reads as in prod.P1.
D10.P10.derivation  3. Over T, the Aborts and ¬AcceptsRequests conjuncts of prod.G14, prod.G15, prod.G22 and prod.G23 are proven under assumptions (D10.G14, D10.G15, D10.G22, D10.G23); the interceptor that cannot be loaded or created stays unbridged.
D10.P10.derivation  4. Conformance: ψ is universal, and no ∀ code-read Observation covers it. acc.O43, acc.O44, acc.O64–acc.O68 and acc.O82–acc.O86 add instances. OPEN.
```

## D10.P11

```text
D10.P11  [FOL]  ∀m,i. HasInterceptor(m,i) ∧ ¬(∃p. AspectAt(m,p) ∧ Lists(m,p,iname(i))) ∧ Starts(m) → WarnsNaming(m,iname(i))
D10.P11.claim  The Goals prod.G8–prod.G24 of their business use case entail the Value clause prod.P11.
D10.P11.premises  prod.P11, prod.G17, D10.G17
D10.P11.delta  none
D10.P11.verdict  PROVEN
D10.P11.conformance  OPEN
D10.P11.delta_m  none; as for the first conjunct of D10.G17, under whose Δ_M the instance at M_dupInt refutes ψ
D10.P11.evidence  acc.O42, acc.O47, acc.O63, acc.O81
D10.P11.derivation  1. ψ is the first conjunct of prod.G17, so ⋀G ⊢ ψ. Verdict PROVEN.
D10.P11.derivation  2. Over T, ψ inherits the gap of D10.G17 line 4: another abort precedes the warning.
D10.P11.derivation  3. Conformance: acc.O42, acc.O47, acc.O63 and acc.O81 show the warnings in valid runs; the instance of D10.G17's Δ_M shows the gap. OPEN.
```

## D10.P12

```text
D10.P12  [FOL]  ∀m,c,k,p. ConfigSupplied(m) ∧ ConfigEditedOnly(m) ∧ Starts(m) ∧ Hosts(m,c) ∧ Invokes(m,k,c) ∧ FirstMatching(m,p,c) → ∀i. Applies(m,i,k) ↔ AspectInterceptor(m,p,i)
D10.P12.claim  The Goals prod.G8–prod.G24 of their business use case entail the Value clause prod.P12.
D10.P12.premises  prod.P12, prod.M65, prod.G12, D10.G12
D10.P12.delta  none
D10.P12.verdict  PROVEN
D10.P12.conformance  CONFIRMED UNDER Δ_M
D10.P12.delta_m  Δ_M = {∀m. Hosted(m)}, as for D10.G12.
D10.P12.evidence  acc.O61, acc.O62, acc.O79, acc.O80
D10.P12.derivation  1. ψ is prod.G12 with the extra antecedent ConfigSupplied(m), so ⋀G ⊢ ψ. Verdict PROVEN.
D10.P12.derivation  2. "With no change to Java code, to any JAR, or to the host application" is carried by ConfigEditedOnly in the antecedent, unbridged (prod.M65); the proof does not use it.
D10.P12.derivation  3. Conformance: as D10.G12 line 4. CONFIRMED UNDER Δ_M. acc.O61, acc.O62, acc.O79 and acc.O80 are the instances.
```

## D13

```text
D13  [FOL]  Implements(EventBobBundle, Managed)
D13.claim  The wiring configuration type EventBobBundle implements the Dropwizard lifecycle contract Managed.
D13.premises  dw.A16, dw.T8, prod.M4, prod.M5
D13.delta  none
D13.verdict  PROVEN
D13.conformance  REFUTED
D13.core  φ, dw.O4
D13.delta_m  none
D13.evidence  dw.O4, dw.O9; EventBobBundleTest#stop_closesEventBobBeforeTheCapabilitiesJarLoader
D13.derivation  1. φ is dw.A16, an axiom of the dw theory, so T ⊢ φ there. Its product image under prod.M5 is ∀m. DwHosted(m) → φ, with no index, since prod.M4 shares EventBobBundle, Managed and Implements across microliths.
D13.derivation  2. dw.O4 is ¬φ, so Obs ∪ {φ} ⊢ ⊥. φ alone and dw.O4 alone are each satisfiable, so the core is minimal.
D13.derivation  3. Defect: io.eventbob.dropwizard/docs/architecture.md §1 and domain_spec.md §2 call EventBobBundle a Managed implementation. The code registers an anonymous Managed instance in run (dw.O4), and dw.T8 describes that instance.
```

## D19

```text
D19  [FOL]  ∀m,s,s'. Hosted(m) ∧ AbortAssembly[m](s,s') ∧ (∃x. Supplied[m](x)) → LoaderClosed[m](s')
D19.claim  Parity: at both hosts, an aborted startup with a source that supplies a capability closes the JAR loader.
D19.premises  prod.V51, prod.M4, prod.M8, prod.M32, dw.T5, spring.T5, dw.T9, spring.T8
D19.delta  none
D19.verdict  PROVEN
D19.conformance  CONFIRMED UNDER Δ_M
D19.delta_m  Δ_M = {∀m,s,s'. DwHosted(m) ∧ AbortAssembly[m](s,s') → ¬RouterBuilt[m](s)}: an aborted assembly starts from a state without a built router, as dw.T5.pre states; dw.O2 also admits the single-use failure of a second eventBob call after a built router, which closes no loader
D19.evidence  dw.O2, dw.O12, spring.O10
D19.derivation  1. prod.V51 splits Hosted(m) into DwHosted(m) and SpringHosted(m); prod.M4 and prod.M32 read AbortAssembly[m] in the theory of m's host.
D19.derivation  2. dw.T5.post and spring.T5.post each set LoaderClosed(s') for every AbortAssembly step: the JAR loader exists before every check it makes. AbortReadingAspects (dw.T9, spring.T8) aborts before a loader exists and is no AbortAssembly step. T ⊢ φ, also without the antecedent on Supplied. PROVEN.
D19.derivation  3. AbortAssembly is now an interchangeable pair (prod.M8): dw closes the loader inside eventBob, spring leaves the close to the framework, which destroys the loader bean after the failed refresh; the formulas agree.
D19.derivation  4. Conformance: spring.O10 gives the Spring half, context-driven; a direct call of eventBob, as in EventBobConfigTest, leaves the loader open, and no Observation names that structure. dw.O12 gives the dw half from a state without a built router; dw.O2 admits an AbortAssembly step from a built router, the single-use case, so the dw half needs Δ_M. CONFIRMED UNDER Δ_M.
```

## D20

```text
D20  [FOL]  ∀m,s,s'. SpringHosted(m) ∧ AbortAssembly[m](s,s') ∧ ¬(∃x. Supplied[m](x)) → LoaderClosed[m](s')
D20.claim  Parity: an aborted Spring-hosted startup in which no source supplies a capability also closes the JAR loader.
D20.premises  prod.M32, prod.M8, spring.T5, dw.T5
D20.delta  none
D20.verdict  PROVEN
D20.conformance  CONFIRMED
D20.delta_m  none
D20.evidence  spring.O10, acc.O24, acc.O46, prod.O23, prod.V50; BootstrapMicrolithAcceptanceTest#noCapabilitiesSupplied_abortsStartupWithoutAcceptingRequests, BootstrapMicrolithAcceptanceTest#onlyInterceptorJars_abortsStartupWithoutAcceptingRequests (realized by SpringBootstrapMicrolithAcceptanceTest)
D20.derivation  1. spring.T5.post, read at m under prod.M32, sets LoaderClosed(s') for every AbortAssembly step. T ⊢ φ. PROVEN.
D20.derivation  2. Contrast, outside φ: dw.T5.post sets LoaderClosed for every AbortAssembly step as well. The dw no-capability check formerly ran before the loader existed; both hosts now check after loading.
D20.derivation  3. With no source supplying a capability, spring.T5.pre needs JarsLoaded, so the loader may hold class loaders, for instance of JARs that contribute only interceptors; spring.T5.post closes them.
D20.derivation  4. Conformance: spring.O10 carries over to every Spring-hosted m and gives φ. CONFIRMED. acc.O24 and acc.O46 show such aborts at M_noCaps_sp and M_intOnly_sp, which are Spring-hosted by prod.V50 and prod.O23.
D20.derivation  5. AbortAssembly is now an interchangeable pair (prod.M8); D19 states the parity for a source that supplies a capability.
```

## D25

```text
D25  [FOL]  ∀m. SpringHosted(m) → (SourcesAvailable(m) ↔ ∃x. Supplied[m](x))
D25.claim  Parity: at a Spring-hosted microlith, the handler sources are available exactly when one supplies a capability, as prod.M14 states for a Dropwizard-hosted one.
D25.premises  prod.M39, prod.M14, prod.V13, prod.M35, dw.V21, spring.V16
D25.delta  none
D25.verdict  PROVEN
D25.conformance  CONFIRMED
D25.delta_m  none
D25.evidence  acc.O24, acc.O46, prod.O23, prod.M7, prod.V50
D25.derivation  1. φ is prod.M39. T ⊢ φ. PROVEN.
D25.derivation  2. prod.M39 and prod.M14 have one right-hand side, ∃x. Supplied[m](x), and one business reading; prod.V13 reads Supplied[m] in the theory of m's host.
D25.derivation  3. Conformance: translated through prod.M39, φ is valid, so Obs ⊢ φ. CONFIRMED. acc.O24 and acc.O46, read at M_noCaps_sp and M_intOnly_sp under prod.M7, give the instances ¬SourcesAvailable(M_noCaps_sp) and ¬SourcesAvailable(M_intOnly_sp); both are Spring-hosted by prod.V50 and prod.O23.
D25.derivation  4. dw.V21 and spring.V16 have one formula: the JAR source supplies a capability when a supplied JAR contributes one, so a JAR that contributes only interceptors does not count. Supplied stays a pair with different content for the remote list; prod.M35 records the difference.
```

## D27

```text
D27  [FOL]  ∀m. SpringHosted(m) → (Starts(m) ↔ ∃s,s'. StepSpring[m](s,s') ∧ FreshStart(m,s))
D27.claim  Parity: a Spring-hosted microlith starts when a spring transition leaves a fresh state, as prod.M13 states for a Dropwizard-hosted one.
D27.premises  prod.M38, prod.M8, prod.M52, prod.M64, prod.G8, prod.G24, prod.M13, prod.M5, prod.A21, prod.V47, prod.V52, dw.A14, prod.M15, prod.M18, prod.M19, prod.M29, prod.M37, prod.M39, prod.G1, prod.G2, prod.G3, prod.G4, prod.G5, prod.G6, prod.G7, prod.V56, prod.V58, prod.M50, prod.M51
D27.delta  none
D27.verdict  PROVEN
D27.conformance  CONFIRMED UNDER Δ_M
D27.delta_m  Δ_M = {∀m. SpringHosted(m) → ¬DwHosted(m)}: no microlith has both hosts. prod.A15 gives this for a host application module in the App layer, but no axiom makes the host of m unique or such a module.
D27.evidence  none
D27.derivation  1. Case ¬DwHosted(m): the clause DwHosted(m) → ¬ServerStarted[m](s) of prod.V47 holds vacuously, so FreshStart(m,s) ↔ SpringFreshStart(m,s) (prod.V52), and prod.M38 gives φ at m.
D27.derivation  2. Case DwHosted(m) as well: dw.A14 under prod.M5 gives ServerStarted[m](s) → RouterBuilt[m](s), and prod.V52 has ¬RouterBuilt[m](s), so the equivalence of line 1 holds again. T ⊢ φ. PROVEN.
D27.derivation  3. prod.M38 adds no constraint on structure symbols: at a microlith with both hosts, prod.A21 makes StepDw[m] and StepSpring[m] both StepProd(m), so by line 2 prod.M13 and prod.M38 define Starts(m) alike.
D27.derivation  4. Conformance: no Observation states dw.A14 or excludes a microlith with both hosts. Under Δ_M only line 1 applies, and φ, translated through prod.V47, prod.V52 and prod.M38, is valid. CONFIRMED UNDER Δ_M.
D27.derivation  5. Goals at a Spring-hosted m: prod.M38 bridges Starts and prod.M39 bridges SourcesAvailable. Every symbol of prod.G3 is now bridged there, with prod.M15 and prod.M18.
D27.derivation  6. prod.G4 and prod.G5 keep Exits (prod.M19) and AcceptsRequests (prod.M37) unbridged, and prod.G2 also CannotLoadOrCreate (prod.M29). prod.G1 keeps Serves and AcceptsRequests, and prod.G6 keeps Running (prod.M37).
D27.derivation  7. prod.G5 and prod.G7 also use JarContributesInterceptor (prod.V56), and prod.G7 uses AbortsForNoCapability (prod.V58); prod.M50 and prod.M51 bridge both at every hosted m, a Spring-hosted one included. So do prod.M52–prod.M64 for prod.G8–prod.G24: each is guarded by Hosted(m), and each host symbol it uses is a pair of prod.M8.
D27.derivation  8. prod.M38 names no outcome, and no bridge states that startup terminates. Deriving Aborts(m) at a Spring-hosted m needs Δ_term, whose Spring clause has RouterBuilt in place of ServerStarted.
```

## D29

```text
D29  [FOL]  ∀m,s0,s1. Hosted(m) ∧ FreshStart(m,s0) → (¬RouterBuilt[m](s0) ∧ ¬AssemblyAborted[m](s0) ∧ ¬Aborted[m](s0) ∧ ¬(∃n,h. Merged[m](s0,n,h)) ∧ ¬(∃n,h. Registered[m](s0,n,h))) ∧ (StepProd(m,s0,s1) ∧ AbortStartup[m](s0,s1) → ¬RouterBuilt[m](s1) ∧ ¬AssemblyAborted[m](s1) ∧ Aborted[m](s1) ∧ ¬(∃n,h. Registered[m](s1,n,h)))
D29.claim  Abort path: at both hosts, a fresh start has no router, no abort and no registry entry, and an AbortStartup step from it leaves the router unbuilt, the assembly not aborted and no Registered fact (φ). Lines 3–5 show, beyond φ, that such a startup can abort its assembly: at once under a duplicate, a healthcheck offer or, with no supplied JAR, no capability; after AbortStartup under InvalidJars; and after core.T1 scans and AbortStartup for a class that is not creatable. core.A19 is idle on that path.
D29.premises  prod.V47, prod.V51, dw.T9, spring.T8, dw.V33, spring.V28, prod.V52, prod.A21, prod.M1, prod.M4, prod.M5, prod.M13, prod.M32, prod.M33, prod.M38, core.T1, core.T7, core.A19, dw.A19, dw.V23, dw.V25, dw.T4, dw.T5, spring.A16, spring.V20, spring.T4, spring.T5, D27, D30
D29.delta  none
D29.verdict  PROVEN
D29.conformance  OPEN
D29.delta_m  none; no Observation states the states between a fresh start and AssemblyAborted
D29.evidence  acc.O2, acc.O3, acc.O4, acc.O6, acc.O21, acc.O22, acc.O23, acc.O25, acc.O43, acc.O44, acc.O45, acc.O48, acc.O49, acc.O50, acc.O64, acc.O68, acc.O82, acc.O86
D29.derivation  1. prod.V47 excludes RouterBuilt, AssemblyAborted, Aborted, Merged and Registered at s0; at a Spring-hosted m, D27 gives the same through prod.V52 (prod.M4, prod.M32).
D29.derivation  2. An AbortStartup step is neither BuildRouter nor AbortAssembly (dw.T4, dw.T5, spring.T4, spring.T5). By D30 it keeps RouterBuilt, AssemblyAborted and Registered, and core.T7 sets Aborted. T ⊢ φ. PROVEN.
D29.derivation  3. s0 meets the loading guard of dw.A19 and spring.A16 when the aspects configuration does not fail (dw.V33, spring.V28): no Merged entry, no router, no aborted assembly. When it fails, dw.T9 or spring.T8 is the only step enabled at s0, and it aborts the assembly at once. Under InvalidJars, core.T7 is enabled at s0 (prod.M1), and AbortAssembly (dw.T5, spring.T5) at s1, whose pre has Aborted. A class that is not creatable needs core.T1 scans first, across which D30 keeps line 1.
D29.derivation  4. AbortAssembly is also enabled at s0 itself under DuplicateAcrossSources, DuplicateRemote or a healthcheck offer, and, with no supplied JAR, when no source supplies a capability, since JarsLoaded (dw.V23) then holds vacuously.
D29.derivation  5. Each post can be met by a successor state, so the path gives a model of T ∪ Δ_term in which m starts (prod.M13; prod.M38 with D27) and its assembly aborts. core.A19 is idle there, as no Registered fact holds. This model argument is not part of φ; the Goal proofs cite it for non-vacuity.
D29.derivation  6. Conformance: acc.O2, acc.O3, acc.O4 and acc.O6, their Spring twins acc.O21, acc.O22, acc.O23 and acc.O25, acc.O43, acc.O44, acc.O45, acc.O48, acc.O49 and acc.O50, and acc.O64–acc.O68 and acc.O82–acc.O86 show runs that reach AssemblyAborted. No Observation states the states between, and φ is universal. OPEN.
```

## D30

```text
D30  [FOL]  ∀m,s,s'. Hosted(m) ∧ StepProd(m,s,s') → (RouterBuilt[m](s) → RouterBuilt[m](s')) ∧ (¬BuildRouter[m](s,s') → (RouterBuilt[m](s') → RouterBuilt[m](s)) ∧ ∀n,h. Registered[m](s,n,h) ↔ Registered[m](s',n,h)) ∧ (¬AbortAssembly[m](s,s') ∧ ¬AbortReadingAspects[m](s,s') ∧ AssemblyAborted[m](s') → AssemblyAborted[m](s)) ∧ (¬StopLibrary[m](s,s') → (RouterClosed[m](s) ↔ RouterClosed[m](s'))) ∧ (StopLibrary[m](s,s') → RouterBuilt[m](s))
D30.claim  Frames: at both hosts, only BuildRouter builds the router or changes its map, and a built router stays built. Only AbortAssembly and AbortReadingAspects abort the assembly. Only StopLibrary closes the router, and it needs a built router.
D30.premises  prod.V51, prod.A21, dw.T9, spring.T8, prod.M4, prod.M5, prod.M32, prod.M33, prod.M36, core.V37, core.T1, core.T2, core.T3, core.T4, core.T5, core.T6, core.T7, dw.V25, dw.A19, dw.T2, dw.T3, dw.T4, dw.T5, dw.T6, dw.T7, dw.T8, spring.V20, spring.A16, spring.T2, spring.T3, spring.T4, spring.T5, spring.T6, spring.T7
D30.delta  none
D30.verdict  PROVEN
D30.conformance  OPEN
D30.delta_m  none; no Observation states a frame of dw.A19 or spring.A16
D30.evidence  none
D30.derivation  1. prod.A21 makes a step of a hosted m (prod.V51) a StepDw[m] step under dw.A19 (prod.M5) or a StepSpring[m] step under spring.A16 (prod.M33).
D30.derivation  2. The core loading and routing disjuncts of dw.A19 and spring.A16 carry KeepsDw or KeepsSpring (dw.V25, spring.V20), so they keep RouterBuilt and AssemblyAborted. The posts of core.T1–core.T5 and core.T7 keep Registered and RouterClosed (core.V37).
D30.derivation  3. Each dw or spring Transformation keeps every fluent its post does not name. Only BuildRouter (dw.T4, spring.T4) names RouterBuilt and Registered, and it sets RouterBuilt.
D30.derivation  4. Only AbortAssembly (dw.T5, spring.T5) and AbortReadingAspects (dw.T9, spring.T8) name AssemblyAborted, and both set it. Only StopLibrary (dw.T8, spring.T7) changes RouterClosed, through core.T6 in its post, and its pre has RouterBuilt.
D30.derivation  5. The other Transformations, dw.T2, dw.T3, dw.T6, dw.T7, spring.T2, spring.T3 and spring.T6, name none of these fluents; StartServer has no Spring twin (prod.M36). T ⊢ φ. PROVEN.
D30.derivation  6. Conformance: φ is universal over steps, and no Observation states a frame. OPEN.
```
