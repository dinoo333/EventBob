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
D10.G1.HS1.premises  prod.G1, prod.G2, prod.G3, prod.G4, prod.G5, prod.M20, prod.M5, prod.M12, prod.M13, prod.M14, prod.M15, prod.M16, prod.M17, prod.M23, prod.M30, prod.V47, dw.A1, dw.A2, dw.A6, dw.A9, dw.A10, dw.A14, dw.A17, dw.A19, dw.A21, dw.V20, dw.V28, dw.V23, dw.V25, dw.T1, dw.T4, dw.T5, core.T2, core.A19, core.V37, prod.A21, prod.V51, prod.M37, D29, D30
D10.G1.HS1.delta  Δ_dw; Δ_term
D10.G1.HS1.verdict  UNPROVEN
D10.G1.HS1.conformance  OPEN
D10.G1.HS1.delta_m  Δ_M = {Starts(M_dup)}. acc.O4, read at M_dup under prod.M7 with DwHosted(M_dup) from prod.V12 and prod.O22, gives SourcesAvailable(M_dup) (prod.M14) and ¬AcceptsRequests(M_dup) (prod.M17), so Obs ∪ Δ_M ∪ {φ} ⊢ ⊥. M_dup is misconfigured (prod.M23), so the failure is the gap of line 7, not a code fault.
D10.G1.HS1.evidence  acc.O1, acc.O4, acc.O9, acc.O12, prod.M7, prod.V12, prod.O10; BootstrapMicrolithAcceptanceTest#normalStartup_acceptsRequests, BootstrapMicrolithAcceptanceTest#duplicateCapability_abortsStartupWithoutAcceptingRequests (realized by DropwizardBootstrapMicrolithAcceptanceTest); InvertCapabilityAcceptanceTest#knownCapability_returnsReversedPayload, EchoCapabilityAcceptanceTest#forwardsToRemoteUpperCapability_upperCasesPayload (realized by DropwizardInvertCapabilityAcceptanceTest and DropwizardEchoCapabilityAcceptanceTest)
D10.G1.HS1.derivation  1. Δ_term is needed: without it, a run that stops after dw.T1 satisfies T and fails AcceptsRequests (prod.M17). Δ_dw stays, since Serves and AcceptsRequests are unbridged at a Spring-hosted m (prod.M37).
D10.G1.HS1.derivation  2. Valid case, where no dw.T5 step is reachable: prod.M13 gives a Pre start (prod.V47) whose StepDw step is a StepProd step (prod.A21), and prod.M14 a supplied source, so Δ_term reaches a state s* with ServerStarted and AcceptsRequests holds. dw.A14 and dw.A6 give Registered(s*,healthcheck,hc), so Serves(m,Healthcheck) (prod.M12, prod.M16).
D10.G1.HS1.derivation  3. SourceDeclares is Offers (prod.M15; Hosted(m) by prod.V51). A remote source offers c only through a SuppliedRemote rc with remoteName(rc) = c (dw.V20), and dw.A9 registers adapterOf(rc) under c at s*.
D10.G1.HS1.derivation  4. jarSource offers c through a declaring class k of a supplied JAR. Only dw.T4 sets RouterBuilt (D30), and its pre-state has JarsLoaded (dw.V23), so k has an instance h there. From prod.V47 only core.T2 adds an instance, and it binds h under every name k declares. No Step removes Bound, so dw.A10 gives Registered(s*,c,h) and Serves(m,c).
D10.G1.HS1.derivation  5. Under HS1 (dw.A17), two remote declarations with one name are one source, but DuplicateRemote holds (dw.V28) and dw.A21 blocks the router. prod.M23 counts such a microlith as misconfigured, and line 6 applies to it.
D10.G1.HS1.derivation  6. Countermodel to T ∪ Δ ⊢ φ: a supplied JAR whose class declares healthcheck. dw.A2 blocks the router, so AcceptsRequests fails, while the abort path of D29 gives Starts(m) and SourcesAvailable(m). core.A19 is idle there, so the case is not vacuous.
D10.G1.HS1.derivation  7. T ⊬ ¬φ: a model of T in which no microlith starts satisfies φ. Verdict UNPROVEN, also under Δ. Cause: the Given of the AC behind prod.G1 does not exclude the misconfigurations of prod.G2, prod.G3, prod.G4 and prod.G5. prod.G4 now reaches a microlith whose supplied JARs contribute no capability, and it has SourcesAvailable(m) (prod.M14, prod.M20).
D10.G1.HS1.derivation  8. Conformance: acc.O1, acc.O9 and acc.O12, read under prod.M7 with DwHosted from prod.V12 and prod.O10, show valid runs answering the healthcheck, a local capability and a delegation to a remote one without an error envelope. They agree with φ but give no Serves instance, which needs ServerStarted and Registered in one state, and no ∀ code-read Observation covers φ. OPEN.
```

## D10.G1.HS2

```text
D10.G1.HS2  [FOL]  ∀m. SourcesAvailable(m) ∧ Starts(m) → (∀x,c. SourceDeclares(m,x,c) → Serves(m,c)) ∧ Serves(m,Healthcheck) ∧ AcceptsRequests(m)
D10.G1.HS2.claim  Under HS2, T entails prod.G1.
D10.G1.HS2.premises  prod.G1, prod.G2, prod.G3, prod.G4, prod.G5, prod.M20, prod.M5, prod.M12, prod.M13, prod.M14, prod.M15, prod.M16, prod.M17, prod.M23, prod.M31, prod.V47, dw.A1, dw.A2, dw.A6, dw.A9, dw.A10, dw.A14, dw.A18, dw.A19, dw.A21, dw.V20, dw.V28, dw.V23, dw.V25, dw.T1, dw.T4, dw.T5, core.T2, core.A19, core.V37, prod.A21, prod.V51, prod.M37, D29, D30
D10.G1.HS2.delta  Δ_dw; Δ_term
D10.G1.HS2.verdict  UNPROVEN
D10.G1.HS2.conformance  OPEN
D10.G1.HS2.delta_m  Δ_M = {Starts(M_dup)}. acc.O4, read at M_dup under prod.M7 with DwHosted(M_dup) from prod.V12 and prod.O22, gives SourcesAvailable(M_dup) (prod.M14) and ¬AcceptsRequests(M_dup) (prod.M17), so Obs ∪ Δ_M ∪ {φ} ⊢ ⊥. M_dup is misconfigured (prod.M23), so the failure is the gap of line 7, not a code fault.
D10.G1.HS2.evidence  acc.O1, acc.O4, acc.O9, acc.O12, prod.M7, prod.V12, prod.O10; BootstrapMicrolithAcceptanceTest#normalStartup_acceptsRequests, BootstrapMicrolithAcceptanceTest#duplicateCapability_abortsStartupWithoutAcceptingRequests (realized by DropwizardBootstrapMicrolithAcceptanceTest); InvertCapabilityAcceptanceTest#knownCapability_returnsReversedPayload, EchoCapabilityAcceptanceTest#forwardsToRemoteUpperCapability_upperCasesPayload (realized by DropwizardInvertCapabilityAcceptanceTest and DropwizardEchoCapabilityAcceptanceTest)
D10.G1.HS2.derivation  1. Δ_term is needed: without it, a run that stops after dw.T1 satisfies T and fails AcceptsRequests (prod.M17). Δ_dw stays, since Serves and AcceptsRequests are unbridged at a Spring-hosted m (prod.M37).
D10.G1.HS2.derivation  2. Valid case, where no dw.T5 step is reachable: prod.M13 gives a Pre start (prod.V47) whose StepDw step is a StepProd step (prod.A21), and prod.M14 a supplied source, so Δ_term reaches a state s* with ServerStarted and AcceptsRequests holds. dw.A14 and dw.A6 give Registered(s*,healthcheck,hc), so Serves(m,Healthcheck) (prod.M12, prod.M16).
D10.G1.HS2.derivation  3. SourceDeclares is Offers (prod.M15; Hosted(m) by prod.V51). A remote source offers c only through a SuppliedRemote rc with remoteName(rc) = c (dw.V20), and dw.A9 registers adapterOf(rc) under c at s*.
D10.G1.HS2.derivation  4. jarSource offers c through a declaring class k of a supplied JAR. Only dw.T4 sets RouterBuilt (D30), and its pre-state has JarsLoaded (dw.V23), so k has an instance h there. From prod.V47 only core.T2 adds an instance, and it binds h under every name k declares. No Step removes Bound, so dw.A10 gives Registered(s*,c,h) and Serves(m,c).
D10.G1.HS2.derivation  5. Under HS2 (dw.A18), two remote declarations with one name are distinct sources. DuplicateAcrossSources holds and dw.A1 blocks the router; DuplicateRemote (dw.V28) and dw.A21 block it under either reading. Line 6 applies to such a microlith.
D10.G1.HS2.derivation  6. Countermodel to T ∪ Δ ⊢ φ: a supplied JAR whose class declares healthcheck. dw.A2 blocks the router, so AcceptsRequests fails, while the abort path of D29 gives Starts(m) and SourcesAvailable(m). core.A19 is idle there, so the case is not vacuous.
D10.G1.HS2.derivation  7. T ⊬ ¬φ: a model of T in which no microlith starts satisfies φ. Verdict UNPROVEN, also under Δ. Cause: the Given of the AC behind prod.G1 does not exclude the misconfigurations of prod.G2, prod.G3, prod.G4 and prod.G5. prod.G4 now reaches a microlith whose supplied JARs contribute no capability, and it has SourcesAvailable(m) (prod.M14, prod.M20).
D10.G1.HS2.derivation  8. Conformance: acc.O1, acc.O9 and acc.O12, read under prod.M7 with DwHosted from prod.V12 and prod.O10, show valid runs answering the healthcheck, a local capability and a delegation to a remote one without an error envelope. They agree with φ but give no Serves instance, which needs ServerStarted and Registered in one state, and no ∀ code-read Observation covers φ. OPEN.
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
D10.G3.HS1.premises  prod.G3, prod.V47, prod.V51, prod.A21, prod.M5, prod.M13, prod.M15, prod.M18, prod.M30, prod.M33, prod.M38, dw.A1, dw.A14, dw.A17, dw.A21, dw.V20, dw.V22, dw.T1, dw.T5, spring.A1, spring.A14, spring.A18, spring.V15, spring.V17, spring.T1, spring.T5, core.A19, D27, D29
D10.G3.HS1.delta  Δ_host; Δ_term
D10.G3.HS1.verdict  PROVEN UNDER ASSUMPTIONS
D10.G3.HS1.conformance  OPEN
D10.G3.HS1.delta_m  none; the two JARs of acc.O4 and acc.O23 belong to the one source jarSource (dw.V20, spring.V15), so no acc run meets the antecedent, and dw.O8 and spring.O7 show ¬RouterBuilt in unit-test structures, not AssemblyAborted
D10.G3.HS1.evidence  dw.O2, dw.O8, spring.O2, spring.O7; EventBobBundleTest#shouldThrowOnDuplicateCapabilityAcrossJarAndRemote, EventBobConfigTest#shouldThrowOnDuplicateCapabilityAcrossJarAndRemote
D10.G3.HS1.derivation  1. Starts(m) gives a Pre state with a StepProd step (prod.A21): by prod.M13 at a Dropwizard-hosted m, by prod.M38 and D27 at a Spring-hosted one (prod.V51).
D10.G3.HS1.derivation  2. prod.M15 and prod.M30 make x ≠ y distinct Sources offering c, so DuplicateAcrossSources[m] holds (dw.V22, spring.V17).
D10.G3.HS1.derivation  3. dw.A1 under prod.M5 or spring.A1 under prod.M33 gives ∀s. ¬RouterBuilt[m](s); at a Dropwizard-hosted m, dw.A14 excludes ServerStarted as well. Δ_term leaves AssemblyAborted, and prod.M18 gives Aborts(m).
D10.G3.HS1.derivation  4. Without Δ_term, a run that stops after RegisterHealthcheck (dw.T1, spring.T1) is a countermodel, so the proof needs Δ.
D10.G3.HS1.derivation  5. Under HS1 (dw.A17, spring.A14), two remote declarations with one name are one source and fall outside the antecedent. prod.G3 does not cover them, although dw.A21 and spring.A18 still block their router, and line 3 then gives Aborts(m) under Δ_term.
D10.G3.HS1.derivation  6. The proof is not vacuous: by D29, RegisterHealthcheck and then AbortAssembly (dw.T5, spring.T5) reach AssemblyAborted, and core.A19 is idle there.
```

## D10.G3.HS2

```text
D10.G3.HS2  [FOL]  ∀m,x,y,c. x ≠ y ∧ SourceDeclares(m,x,c) ∧ SourceDeclares(m,y,c) ∧ Starts(m) → Aborts(m)
D10.G3.HS2.claim  Under HS2, T entails prod.G3 at both hosts.
D10.G3.HS2.premises  prod.G3, prod.V47, prod.V51, prod.A21, prod.M5, prod.M13, prod.M15, prod.M18, prod.M31, prod.M33, prod.M38, dw.A1, dw.A14, dw.A18, dw.V20, dw.V22, dw.T1, dw.T5, spring.A1, spring.A15, spring.V15, spring.V17, spring.T1, spring.T5, core.A19, D27, D29
D10.G3.HS2.delta  Δ_host; Δ_term
D10.G3.HS2.verdict  PROVEN UNDER ASSUMPTIONS
D10.G3.HS2.conformance  OPEN
D10.G3.HS2.delta_m  none; dw.O10 and spring.O12 show ¬RouterBuilt for two remote declarations with one name in unit-test structures, not AssemblyAborted. dw.O2 and spring.O2 admit that AbortAssembly step, and no acc run supplies this configuration.
D10.G3.HS2.evidence  dw.O1, dw.O2, dw.O8, dw.O10, spring.O1, spring.O2, spring.O7, spring.O12; EventBobBundleTest#shouldThrowOnDuplicateCapabilityAcrossJarAndRemote, EventBobBundleTest#shouldThrowOnDuplicateRemoteCapabilities, EventBobConfigTest#shouldThrowOnDuplicateCapabilityAcrossJarAndRemote, EventBobConfigTest#shouldThrowOnDuplicateRemoteCapabilities
D10.G3.HS2.derivation  1. Starts(m) gives a Pre state with a StepProd step (prod.A21): by prod.M13 at a Dropwizard-hosted m, by prod.M38 and D27 at a Spring-hosted one (prod.V51).
D10.G3.HS2.derivation  2. prod.M15 and prod.M31 make x ≠ y distinct Sources offering c, so DuplicateAcrossSources[m] holds (dw.V22, spring.V17).
D10.G3.HS2.derivation  3. dw.A1 under prod.M5 or spring.A1 under prod.M33 gives ∀s. ¬RouterBuilt[m](s); at a Dropwizard-hosted m, dw.A14 excludes ServerStarted as well. Δ_term leaves AssemblyAborted, and prod.M18 gives Aborts(m).
D10.G3.HS2.derivation  4. Without Δ_term, a run that stops after RegisterHealthcheck (dw.T1, spring.T1) is a countermodel, so the proof needs Δ.
D10.G3.HS2.derivation  5. Under HS2 (dw.A18, spring.A15), two remote declarations with one name are distinct sources, so they meet the antecedent and line 2 applies.
D10.G3.HS2.derivation  6. The proof is not vacuous: by D29, RegisterHealthcheck and then AbortAssembly (dw.T5, spring.T5) reach AssemblyAborted, and core.A19 is idle there.
```

## D10.G4

```text
D10.G4  [FOL]  ∀m. ¬(∃j,c. JarSupplied(m,j) ∧ JarContributes(m,j,c)) ∧ ¬(∃c. RemoteSupplied(m,c)) ∧ Starts(m) → Aborts(m) ∧ Exits(m) ∧ ¬AcceptsRequests(m)
D10.G4.claim  T entails prod.G4.
D10.G4.premises  prod.M1, prod.M5, prod.M13, prod.M17, prod.M18, prod.M19, prod.M20, prod.M21, prod.M22, prod.M33, prod.V47, prod.A21, core.V33, core.V43, dw.V21, dw.A3, dw.A14, dw.A19, dw.A20, dw.T1, dw.T5, prod.V51, prod.V52, prod.M37, prod.M38, spring.V16, spring.A16, spring.A17, spring.T1, spring.T5, D27, D29
D10.G4.delta  Δ_dw; Δ_term
D10.G4.verdict  UNPROVEN
D10.G4.conformance  OPEN
D10.G4.delta_m  none; under Δ_M = {Starts(M_noCaps)}, acc.O5, read under prod.M7 with DwHosted(M_noCaps) from prod.V12 and prod.O22, gives Aborts and ¬AcceptsRequests at M_noCaps, and no Observation formula carries Exits
D10.G4.evidence  acc.O5; BootstrapMicrolithAcceptanceTest#noCapabilitiesSupplied_abortsStartupWithoutAcceptingRequests (realized by DropwizardBootstrapMicrolithAcceptanceTest); EventBobBundleTest#shouldAbortWhenBothSourcesAreNull, EventBobBundleTest#shouldAbortWhenBothSourcesAreEmpty, EventBobConfigTest#shouldAbortWhenBothSourcesAreNull, EventBobConfigTest#shouldAbortWhenBothSourcesAreEmpty
D10.G4.derivation  1. prod.M20, prod.M21 and prod.M22 turn the antecedent into: no SuppliedRemote[m], and no class of a supplied JAR declares a name. Case A: no SuppliedJar[m] either, so ¬∃x. Supplied[m](x) (dw.V21). Case B: some SuppliedJar[m](j); its classes are all skipped (core.V33), so InvalidJars[m] holds (core.V43 under prod.M1).
D10.G4.derivation  2. Case A: dw.A3 and dw.A14 under prod.M5 give ∀s. ¬ServerStarted[m](s), so ¬AcceptsRequests(m) (prod.M17). prod.M13 gives a Pre start (prod.V47); dw.T1 needs a supplied source, and every other disjunct of dw.A19 except dw.T5 needs Merged, RouterBuilt or ServerStarted. The step is dw.T5, so Aborts(m) (prod.M18) follows without Δ_term.
D10.G4.derivation  3. Case B: dw.A20 and dw.A14 give ∀s. ¬RouterBuilt[m](s) ∧ ¬ServerStarted[m](s), so ¬AcceptsRequests(m). dw.T1 is enabled, so line 2 does not apply; Δ_term with prod.A21 reaches ServerStarted or AssemblyAborted, only AssemblyAborted remains, and Aborts(m) follows. The abort path of D29 under InvalidJars shows that Case B is not vacuous.
D10.G4.derivation  4. prod.M19 leaves Exits unbridged, so a model of Case A or B with ¬Exits(m) fails φ. T ⊬ ¬φ: a model of T in which no microlith starts satisfies φ. Verdict UNPROVEN; the Aborts and ¬AcceptsRequests conjuncts are PROVEN UNDER ASSUMPTIONS, with Δ_dw alone in Case A and with Δ_term as well in Case B.
D10.G4.derivation  5. At a Spring-hosted m (prod.V51), prod.M38 gives a start state (prod.V52). In Case A the only enabled disjunct of spring.A16 is spring.T5, since spring.T1 needs a source (spring.V16). In Case B spring.A17 under prod.M33 blocks the router, and Δ_term with D27 gives Aborts(m). Δ_dw stays because AcceptsRequests is unbridged at a Spring-hosted m (prod.M37).
D10.G4.derivation  6. Conformance: acc.O5 is one Case A instance without Exits. No Observation gives a Case B run without a remote capability, and no ∀ code-read Observation covers φ. OPEN.
```

## D10.G5

```text
D10.G5  [FOL]  ∀m,j. JarSupplied(m,j) ∧ ¬(∃c. JarContributes(m,j,c)) ∧ ¬(∃i. JarContributesInterceptor(m,j,i)) ∧ Starts(m) → Aborts(m) ∧ Exits(m) ∧ ¬AcceptsRequests(m)
D10.G5.claim  T entails prod.G5.
D10.G5.premises  prod.V56, prod.M1, prod.M5, prod.M13, prod.M17, prod.M18, prod.M19, prod.M20, prod.M22, prod.V47, core.V33, core.V37, core.V43, core.A19, core.T7, dw.A14, dw.A19, dw.A20, dw.V23, dw.V25, dw.T1, dw.T5, prod.A21, prod.V51, prod.M33, prod.M37, prod.M38, spring.A17, D27, D29
D10.G5.delta  Δ_dw; Δ_term
D10.G5.verdict  UNPROVEN
D10.G5.conformance  OPEN
D10.G5.delta_m  none; under Δ_M = {Starts(M_emptyJar), ¬∃j,i. JarContributesInterceptor(M_emptyJar,j,i)}, acc.O6, read under prod.M7 with DwHosted(M_emptyJar) from prod.V12 and prod.O22, is an instance of the Aborts and ¬AcceptsRequests conjuncts, and no Observation formula carries Exits
D10.G5.evidence  acc.O6, brdw.O7, acc.O39, caps.O9, caps.O10, prod.M43, prod.M46; BootstrapMicrolithAcceptanceTest#capabilitiesJarContributesNoCapability_abortsStartupWithoutAcceptingRequests (realized by DropwizardBootstrapMicrolithAcceptanceTest); EventBobBundleTest#shouldAbortWhenJarContributesNoCapabilityEvenWithRemotes, EventBobConfigTest#shouldAbortWhenJarContributesNoCapabilityEvenWithRemotes
D10.G5.derivation  1. prod.M20 and prod.M22 give a supplied JAR j none of whose classes declares a name. Every class of j is skipped (core.V33), so InvalidJars[m] holds (core.V43 under prod.M1). The conjunct on JarContributesInterceptor (prod.V56) is unbridged and unused.
D10.G5.derivation  2. dw.A20 and dw.A14 under prod.M5 give ∀s. ¬RouterBuilt[m](s) ∧ ¬ServerStarted[m](s), so ¬AcceptsRequests(m) (prod.M17) follows with Δ_dw alone.
D10.G5.derivation  3. prod.M13 gives a Pre start (prod.V47) whose StepDw step is a StepProd step (prod.A21), and Hosted(m) holds (prod.V51). Δ_term reaches ServerStarted or AssemblyAborted, line 2 leaves AssemblyAborted, and prod.M18 gives Aborts(m).
D10.G5.derivation  4. The result is not vacuous: by D29, the abort path (dw.T1, core.T7, dw.T5) gives a model with Starts(m), and core.A19 is idle there.
D10.G5.derivation  5. prod.M19 leaves Exits unbridged, so that model with ¬Exits(m) and no JarContributesInterceptor fact fails φ. T ⊬ ¬φ: a model of T in which no microlith starts satisfies φ. Verdict UNPROVEN; the Aborts and ¬AcceptsRequests conjuncts are PROVEN UNDER ASSUMPTIONS.
D10.G5.derivation  6. dw.A20 carries the abort that io.eventbob.core/docs/domain_spec.md §5 states for such a JAR. It excludes the former countermodel, which built the router because JarsLoaded holds vacuously (dw.V23).
D10.G5.derivation  7. Conformance: acc.O6 shows the configuration of line 1 aborting without ServerStarted at M_emptyJar, consistent with lines 2–3. brdw.O7 (prod.M43), acc.O39, caps.O9 and caps.O10 (prod.M46) give that configuration from code. φ is universal and Exits has no Observation, so OPEN.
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

## D10.P1

```text
D10.P1  [FOL]  ∀m. Starts(m) ∧ ((¬(∃j,c. JarSupplied(m,j) ∧ JarContributes(m,j,c)) ∧ ¬(∃c. RemoteSupplied(m,c))) ∨ (∃j. JarSupplied(m,j) ∧ ¬(∃c. JarContributes(m,j,c)) ∧ ¬(∃i. JarContributesInterceptor(m,j,i))) ∨ DuplicateNames(m) ∨ (∃c. CannotLoadOrCreate(m,c))) → Aborts(m) ∧ ¬AcceptsRequests(m)
D10.P1.claim  The Goals prod.G1–prod.G7 of its business use case entail the Value clause prod.P1.
D10.P1.premises  prod.G1, prod.G2, prod.G3, prod.G4, prod.G5, prod.G6, prod.G7, prod.V38, prod.V56, prod.P1
D10.P1.delta  none
D10.P1.verdict  UNPROVEN
D10.P1.conformance  OPEN
D10.P1.delta_m  none; under Δ_M = {Starts(M_dup), Starts(M_noCaps), Starts(M_emptyJar)}, acc.O4, acc.O5 and acc.O6, read under prod.M7 with DwHosted from prod.V12 and prod.O22, are instances of ψ (prod.M20–prod.M23), and none refutes it
D10.P1.evidence  acc.O4, acc.O5, acc.O6; BootstrapMicrolithAcceptanceTest#duplicateCapability_abortsStartupWithoutAcceptingRequests, BootstrapMicrolithAcceptanceTest#noCapabilitiesSupplied_abortsStartupWithoutAcceptingRequests, BootstrapMicrolithAcceptanceTest#capabilitiesJarContributesNoCapability_abortsStartupWithoutAcceptingRequests (realized by DropwizardBootstrapMicrolithAcceptanceTest)
D10.P1.derivation  1. prod.G4, prod.G5 and prod.G2 give Aborts ∧ ¬AcceptsRequests for the disjuncts of ψ with no capability-contributing JAR and no remote, with a JAR that contributes neither a capability nor an interceptor (prod.V56), and with a capability that cannot be loaded or created.
D10.P1.derivation  2. No Goal mentions DuplicateNames (prod.V38). prod.G3 speaks of two distinct handler sources that declare one capability, and concludes Aborts only.
D10.P1.derivation  3. Countermodel over the business signature: DuplicateNames(m), Starts(m), AcceptsRequests(m), ¬Aborts(m), one supplied JAR that contributes a capability and no interceptor, no SourceDeclares, ¬SourcesAvailable(m). Every Goal holds, prod.G7 vacuously, and ψ fails.
D10.P1.derivation  4. ⋀G ⊬ ¬ψ: a structure in which every business atom is false satisfies every Goal and ψ. Verdict UNPROVEN.
D10.P1.derivation  5. Cause: no Goal entails the duplicate-names clause of the Value. This is a Value/AC gap of the business use case.
D10.P1.derivation  6. Conformance: ψ is universal, and no ∀ code-read Observation covers it. OPEN.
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
D19.claim  Parity: at both hosts, an aborted startup with a supplied handler source closes the capabilities JAR loader.
D19.premises  prod.V51, prod.M4, prod.M32, prod.M35, dw.T5, spring.T5
D19.delta  none
D19.verdict  PROVEN
D19.conformance  OPEN
D19.delta_m  none; spring.O10 gives the Spring half, context-driven only, and no Observation states the dw half
D19.evidence  spring.O10, dw.O2
D19.derivation  1. prod.V51 splits Hosted(m) into DwHosted(m) and SpringHosted(m); prod.M4 and prod.M32 read AbortAssembly[m] in the theory of m's host.
D19.derivation  2. DwHosted(m): dw.T5.post gives LoaderClosed(s') when a source is supplied. SpringHosted(m): spring.T5.post gives LoaderClosed(s') for every abort. T ⊢ φ. PROVEN.
D19.derivation  3. The pair differs in content (prod.M35): dw closes the loader inside eventBob, while spring leaves the close to the framework, which destroys the loader bean after the failed refresh.
D19.derivation  4. Conformance: spring.O10 gives the Spring half, but only when the container drives the code; a direct call of eventBob, as in the abort tests of EventBobConfigTest, leaves the loader open. dw.O2 states when dw aborts, not that it closes the loader. OPEN.
```

## D20

```text
D20  [FOL]  ∀m,s,s'. SpringHosted(m) ∧ AbortAssembly[m](s,s') ∧ ¬(∃x. Supplied[m](x)) → LoaderClosed[m](s')
D20.claim  Parity: an aborted Spring-hosted startup with no supplied source also closes the capabilities JAR loader.
D20.premises  prod.M32, prod.M35, spring.T5, spring.A11, dw.T5, dw.V25, core.V37
D20.delta  none
D20.verdict  PROVEN
D20.conformance  CONFIRMED
D20.delta_m  none
D20.evidence  spring.O10, acc.O24, prod.O23, prod.V50; BootstrapMicrolithAcceptanceTest#noCapabilitiesSupplied_abortsStartupWithoutAcceptingRequests (realized by SpringBootstrapMicrolithAcceptanceTest)
D20.derivation  1. spring.T5.post, read at m under prod.M32, sets LoaderClosed(s') for every abort. T ⊢ φ. PROVEN.
D20.derivation  2. Contrast, outside φ: dw.T5.post keeps LoaderClosed when no source is supplied (dw.V25, core.V37): the dw no-source check runs before the loader exists.
D20.derivation  3. At Spring the router bean depends on the loader bean, so the loader bean exists when the no-source check fails (spring.T5.origin). By spring.A11 it holds no class loader, so Closed is unchanged at both hosts.
D20.derivation  4. Conformance: spring.O10 carries over to every Spring-hosted m and gives φ. CONFIRMED. acc.O24 shows such an abort at M_noCaps_sp, which is Spring-hosted by prod.V50 and prod.O23.
D20.derivation  5. AbortAssembly is a pair with different content (prod.M35); by lines 1–3 the difference is confined to LoaderClosed.
```

## D25

```text
D25  [FOL]  ∀m. SpringHosted(m) → (SourcesAvailable(m) ↔ ∃x. Supplied[m](x))
D25.claim  Parity: at a Spring-hosted microlith, the handler sources are available exactly when one is supplied, as prod.M14 states for a Dropwizard-hosted one.
D25.premises  prod.M39, prod.M14, prod.V13, prod.M35, dw.V21, spring.V16
D25.delta  none
D25.verdict  PROVEN
D25.conformance  CONFIRMED
D25.delta_m  none
D25.evidence  acc.O24, prod.O23, prod.M7, prod.V50
D25.derivation  1. φ is prod.M39. T ⊢ φ. PROVEN.
D25.derivation  2. prod.M39 and prod.M14 have one right-hand side, ∃x. Supplied[m](x), and one business reading; prod.V13 reads Supplied[m] in the theory of m's host.
D25.derivation  3. Conformance: translated through prod.M39, φ is valid, so Obs ⊢ φ. CONFIRMED. acc.O24, read at M_noCaps_sp under prod.M7, gives the instance ¬SourcesAvailable(M_noCaps_sp); M_noCaps_sp is Spring-hosted by prod.V50 and prod.O23.
D25.derivation  4. dw.V21 and spring.V16 have one formula, but Supplied is a pair with different content; prod.M35 records the difference.
```

## D27

```text
D27  [FOL]  ∀m. SpringHosted(m) → (Starts(m) ↔ ∃s,s'. StepSpring[m](s,s') ∧ FreshStart(m,s))
D27.claim  Parity: a Spring-hosted microlith starts when a spring transition leaves a fresh state, as prod.M13 states for a Dropwizard-hosted one.
D27.premises  prod.M38, prod.M13, prod.M5, prod.A21, prod.V47, prod.V52, dw.A14, prod.M15, prod.M18, prod.M19, prod.M29, prod.M37, prod.M39, prod.G1, prod.G2, prod.G3, prod.G4, prod.G5, prod.G6, prod.G7, prod.V56, prod.V58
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
D27.derivation  7. prod.G5 and prod.G7 also use JarContributesInterceptor (prod.V56), and prod.G7 uses AbortsForNoCapability (prod.V58); no bridge names either at any host.
D27.derivation  8. prod.M38 names no outcome, and no bridge states that startup terminates. Deriving Aborts(m) at a Spring-hosted m needs Δ_term, whose Spring clause has RouterBuilt in place of ServerStarted.
```

## D29

```text
D29  [FOL]  ∀m,s0,s1,s2. Hosted(m) ∧ FreshStart(m,s0) ∧ (∃x. Supplied[m](x)) → (¬RouterBuilt[m](s0) ∧ ¬AssemblyAborted[m](s0) ∧ ¬(∃n,h. Merged[m](s0,n,h))) ∧ (RegisterHealthcheck[m](s0,s1) → ¬RouterBuilt[m](s1) ∧ ¬AssemblyAborted[m](s1) ∧ ¬Aborted[m](s1) ∧ Merged[m](s1,healthcheck,hc) ∧ ¬(∃n,h. Registered[m](s1,n,h))) ∧ (RegisterHealthcheck[m](s0,s1) ∧ StepProd(m,s1,s2) ∧ AbortStartup[m](s1,s2) → ¬RouterBuilt[m](s2) ∧ ¬AssemblyAborted[m](s2) ∧ Aborted[m](s2) ∧ ¬(∃n,h. Registered[m](s2,n,h)))
D29.claim  Abort path: at both hosts, after a fresh startup with a supplied source, RegisterHealthcheck and then an AbortStartup step leave the router unbuilt, the assembly not aborted and no Registered fact (φ). Lines 4–5 show, beyond φ, that such a startup can abort its assembly: after RegisterHealthcheck under a duplicate or a healthcheck offer, after AbortStartup under InvalidJars, and after core.T1 scans and AbortStartup for a class that is not creatable. core.A19 is idle on that path.
D29.premises  prod.V47, prod.V51, prod.A21, prod.M1, prod.M4, prod.M5, prod.M13, prod.M32, prod.M33, prod.M38, core.T1, core.T7, core.A19, dw.A19, dw.V25, dw.T1, dw.T4, dw.T5, spring.A16, spring.V20, spring.T1, spring.T4, spring.T5, D27, D30
D29.delta  none
D29.verdict  PROVEN
D29.conformance  OPEN
D29.delta_m  none; no Observation states the states between a fresh start and AssemblyAborted
D29.evidence  acc.O2, acc.O3, acc.O4, acc.O6, acc.O21, acc.O22, acc.O23, acc.O25
D29.derivation  1. prod.V47 excludes RouterBuilt, AssemblyAborted, Merged, Aborted and Registered at s0. With a supplied source, s0 meets the pre of RegisterHealthcheck at both hosts (dw.T1, spring.T1; prod.M4, prod.M32).
D29.derivation  2. Its post maps only the healthcheck in Merged and keeps every other fluent (dw.V25, spring.V20), so s1 meets the second conjunct.
D29.derivation  3. An AbortStartup step is neither BuildRouter nor AbortAssembly, whose posts keep Aborted (dw.T4, dw.T5, spring.T4, spring.T5). By D30 it keeps RouterBuilt, AssemblyAborted and Registered, and core.T7 sets Aborted. T ⊢ φ. PROVEN.
D29.derivation  4. So AbortAssembly (dw.T5, spring.T5) is enabled at s1 under DuplicateAcrossSources, DuplicateRemote or a healthcheck offer. Under InvalidJars, core.T7 is enabled at s1 within the loading guard of dw.A19 and spring.A16, and AbortAssembly at s2. A class that is not creatable needs core.T1 scans first, across which D30 keeps line 2.
D29.derivation  5. Each post can be met by a successor state, so the path gives a model of T ∪ Δ_term in which m starts (prod.M13; prod.M38 with D27) and its assembly aborts. core.A19 is idle there, as no Registered fact holds. This model argument is not part of φ; the Goal proofs cite it for non-vacuity.
D29.derivation  6. Conformance: acc.O2, acc.O3, acc.O4 and acc.O6, and their Spring twins acc.O21, acc.O22, acc.O23 and acc.O25, show runs with a supplied source that reach AssemblyAborted. No Observation states the states between, and φ is universal. OPEN.
```

## D30

```text
D30  [FOL]  ∀m,s,s'. Hosted(m) ∧ StepProd(m,s,s') → (RouterBuilt[m](s) → RouterBuilt[m](s')) ∧ (¬BuildRouter[m](s,s') → (RouterBuilt[m](s') → RouterBuilt[m](s)) ∧ ∀n,h. Registered[m](s,n,h) ↔ Registered[m](s',n,h)) ∧ (¬AbortAssembly[m](s,s') ∧ AssemblyAborted[m](s') → AssemblyAborted[m](s)) ∧ (¬StopLibrary[m](s,s') → (RouterClosed[m](s) ↔ RouterClosed[m](s'))) ∧ (StopLibrary[m](s,s') → RouterBuilt[m](s))
D30.claim  Frames: at both hosts, only BuildRouter builds the router or changes its map, and a built router stays built. Only AbortAssembly aborts the assembly. Only StopLibrary closes the router, and it needs a built router.
D30.premises  prod.V51, prod.A21, prod.M4, prod.M5, prod.M32, prod.M33, prod.M36, core.V37, core.T1, core.T2, core.T3, core.T4, core.T5, core.T6, core.T7, dw.V25, dw.A19, dw.T1, dw.T2, dw.T3, dw.T4, dw.T5, dw.T6, dw.T7, dw.T8, spring.V20, spring.A16, spring.T1, spring.T2, spring.T3, spring.T4, spring.T5, spring.T6, spring.T7
D30.delta  none
D30.verdict  PROVEN
D30.conformance  OPEN
D30.delta_m  none; no Observation states a frame of dw.A19 or spring.A16
D30.evidence  none
D30.derivation  1. prod.A21 makes a step of a hosted m (prod.V51) a StepDw[m] step under dw.A19 (prod.M5) or a StepSpring[m] step under spring.A16 (prod.M33).
D30.derivation  2. The core loading and routing disjuncts of dw.A19 and spring.A16 carry KeepsDw or KeepsSpring (dw.V25, spring.V20), so they keep RouterBuilt and AssemblyAborted. The posts of core.T1–core.T5 and core.T7 keep Registered and RouterClosed (core.V37).
D30.derivation  3. Each dw or spring Transformation keeps every fluent its post does not name. Only BuildRouter (dw.T4, spring.T4) names RouterBuilt and Registered, and it sets RouterBuilt.
D30.derivation  4. Only AbortAssembly (dw.T5, spring.T5) names AssemblyAborted. Only StopLibrary (dw.T8, spring.T7) changes RouterClosed, through core.T6 in its post, and its pre has RouterBuilt.
D30.derivation  5. The other Transformations, dw.T1–dw.T3, dw.T6, dw.T7, spring.T1–spring.T3 and spring.T6, name none of these fluents; StartServer has no Spring twin (prod.M36). T ⊢ φ. PROVEN.
D30.derivation  6. Conformance: φ is universal over steps, and no Observation states a frame. OPEN.
```
