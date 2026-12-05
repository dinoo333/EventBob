# EventBob Theory Conclusions

Each Conclusion states a claim φ about the theories io.eventbob.core/docs/theory.md, io.eventbob.dropwizard/docs/theory.md,
io.eventbob.spring/docs/theory.md, io.eventbob.acceptance.parent/io.eventbob.acceptance/docs/theory.md and docs/theory.md. T is the spec theory without
Goals and without Observations. Obs is the set of all Observations.

- Verdict (about T): PROVEN (T ⊢ φ), DISPROVEN (T ⊢ ¬φ), UNPROVEN (neither), PROVEN UNDER ASSUMPTIONS (T ∪ Δ ⊢ φ),
  CONTRADICTED (T ⊢ ⊥). The pre-verdicts are INEXPRESSIBLE (the logic cannot state φ) and UNSOURCED (no spec defines its symbols).
  Verdict N/A marks a doc-internal finding about the spec documents, not about T (D9, D14.a–D14.c, D15, D17, D18, D28).
- Conformance (about Obs only): CONFIRMED (Obs ⊢ φ), REFUTED (Obs ∪ {φ} ⊢ ⊥, minimal `.core`), OPEN, CONFIRMED UNDER Δ_M,
  N/A (φ out of signature, or a doc-internal finding).
- Observations are translated into the signature of φ through definitions and Mappings only, in .derivation; no
  premise other than φ and Observations enters .core.
- core and dw Observations carry over to every Dropwizard-hosted microlith for the symbols prod.M1 and prod.M4 image.
- core and spring Observations carry over to every Spring-hosted microlith for the symbols prod.M1 and prod.M32 image.

Abbreviations used below (not theory symbols):

- Δ_dw: DwHosted(m) for each microlith m that φ quantifies over.
- Pre[m](s) := FreshStart(m,s) (prod.V47), the start state of prod.M13.
- Fresh[m](s) := Pre[m](s) ∧ ¬RouterClosed[m](s). prod.V47 includes ¬RouterClosed, so Fresh and Pre coincide.
- Δ_term [TC]: ∀m,s0,s1. DwHosted(m) ∧ Pre[m](s0) ∧ StepDw[m](s0,s1) → ∃s. StepDw*[m](s0,s) ∧ (ServerStarted[m](s) ∨
  AssemblyAborted[m](s)). A startup that begins reaches an outcome. No bridge states this (prod.M13).
- Frames (from dw.A19, dw.V25, core.V37 and the posts of dw.T1–dw.T8 and core.T1–core.T7): RouterBuilt is set only by
  dw.T4 and never unset. Registered changes only by dw.T4. AssemblyAborted is set only by dw.T5. RouterClosed changes
  only by core.T6 inside dw.T8, whose pre needs RouterBuilt.
- Abort path: from a Pre state with a supplied source, dw.T1 and then dw.T5 reach AssemblyAborted when
  DuplicateAcrossSources or DuplicateRemote holds or a source offers healthcheck. For InvalidJars, or a discovered class that is not
  creatable, core.T7 (after core.T1 scans, inside dw.A19) sets Aborted between them. core.A19 is idle on this path,
  because by the frames no Registered fact holds before dw.T4.

## D1

```text
D1  [TC]  ∀m,j1,j2,c. Starts(m) ∧ JarSupplied(m,j1) ∧ JarSupplied(m,j2) ∧ j1 ≠ j2 ∧ JarContributes(m,j1,c) ∧ JarContributes(m,j2,c) → Aborts(m) ∧ ∀s,h. ¬Instantiated[m](s,h)
D1.claim  Duplicate capability names across capabilities JARs abort startup before any capability is created.
D1.premises  prod.M1, prod.M2, prod.M5, prod.M9, prod.M10, prod.M13, prod.M18, prod.M20, prod.M22, prod.V47, core.A10, core.V43, core.A19, core.V37, core.T7, dw.A20, dw.A14, dw.A19, dw.V25, dw.T1, dw.T4, dw.T5
D1.delta  Δ_dw; Δ_term
D1.verdict  PROVEN UNDER ASSUMPTIONS
D1.conformance  OPEN
D1.delta_m  none; acc.O4 with core.O1 gives the instance φ[M_dup] only, and no ∀ code-read Observation gives Aborts(m) for every m
D1.evidence  core.O1, acc.O4; JarHandlerLoaderTest#loadHandlers_withDuplicateAcrossJars_abortsBeforeAnyCapabilityIsCreated; BootstrapMicrolithAcceptanceTest#duplicateCapability_abortsStartupWithoutAcceptingRequests (realized by DropwizardBootstrapMicrolithAcceptanceTest)
D1.derivation  1. prod.M9, prod.M10, prod.M20, prod.M22: classes k1 ∈ j1 and k2 ∈ j2 of supplied JARs, j1 ≠ j2, both declare c.
D1.derivation  2. core.A10 under prod.M2, relativized to SuppliedJar (prod.M1): ∀s,h. ¬Instantiated[m](s,h). This is the second conjunct.
D1.derivation  3. Line 1 meets the duplicate disjunct of InvalidJars[m] (core.V43). dw.A20 and dw.A14 under prod.M5 give ∀s. ¬RouterBuilt[m](s) ∧ ¬ServerStarted[m](s).
D1.derivation  4. prod.M13 gives a Pre start (prod.V47) with a StepDw step. Δ_term reaches ServerStarted or AssemblyAborted, line 3 leaves AssemblyAborted, and prod.M18 gives Aborts(m).
D1.derivation  5. Without Δ_term, a run that stops after dw.T1 satisfies T and ¬Aborts(m). T ⊢ ¬φ fails because T asserts no microlith.
D1.derivation  6. The proof is not vacuous: the abort path (dw.T1, core.T7, dw.T5) gives a model of T ∪ Δ with Starts(m) and the antecedent. core.A19 is idle there, as no Registered fact holds before dw.T4.
```

## D2.HS1

```text
D2.HS1  [FOL]  (∀m,x,y,c. x ≠ y ∧ SourceDeclares(m,x,c) ∧ SourceDeclares(m,y,c) ∧ Starts(m) → Aborts(m)) ∧ (∀m,rc1,rc2. rc1 ≠ rc2 ∧ SuppliedRemote[m](rc1) ∧ SuppliedRemote[m](rc2) ∧ remoteName[m](rc1) = remoteName[m](rc2) ∧ Starts(m) → Aborts(m))
D2.HS1.claim  Under HS1, any two handler sources that declare one capability name abort startup, including two remote capability declarations.
D2.HS1.premises  prod.M5, prod.M13, prod.M15, prod.M18, prod.M30, prod.V47, dw.A17, dw.V20, dw.V22, dw.V28, dw.A1, dw.A21, dw.A14, dw.A19, dw.V25, dw.T1, dw.T5, core.A19, core.V37
D2.HS1.delta  Δ_dw; Δ_term
D2.HS1.verdict  PROVEN UNDER ASSUMPTIONS
D2.HS1.conformance  OPEN
D2.HS1.delta_m  none; dw.O8 and dw.O10 are unit-test structures that show ¬RouterBuilt, not AssemblyAborted, and no run supplies two remote declarations with one name
D2.HS1.evidence  dw.O1, dw.O2, dw.O8, dw.O10; EventBobBundleTest#shouldThrowOnDuplicateCapabilityAcrossJarAndRemote, EventBobBundleTest#shouldThrowOnDuplicateRemoteCapabilities
D2.HS1.derivation  1. First conjunct: by prod.M15 and prod.M30, x ≠ y are distinct Sources offering c, so DuplicateAcrossSources[m] holds (dw.V22).
D2.HS1.derivation  2. dw.A1 and dw.A14 under prod.M5 give ∀s. ¬ServerStarted[m](s). prod.M13 gives a Pre start (prod.V47), Δ_term gives AssemblyAborted, and prod.M18 gives Aborts(m).
D2.HS1.derivation  3. Line 2 is not vacuous: the abort path (dw.T1, then dw.T5) reaches AssemblyAborted, and core.A19 is idle there.
D2.HS1.derivation  4. Second conjunct: dw.A17 puts rc1 and rc2 in one Source, so dw.V22 does not follow from them. They meet dw.V28, so DuplicateRemote[m] holds.
D2.HS1.derivation  5. dw.A21 and dw.A14 under prod.M5 give ∀s. ¬ServerStarted[m](s). As in line 2, Δ_term gives AssemblyAborted and prod.M18 gives Aborts(m). The abort path reaches it, because dw.T5.pre admits DuplicateRemote.
D2.HS1.derivation  6. Without Δ_term, a run that stops after dw.T1 is a countermodel, so the proof needs Δ. Verdict PROVEN UNDER ASSUMPTIONS.
D2.HS1.derivation  7. Conformance: dw.O1 matches dw.A21, and dw.O10 shows ¬RouterBuilt in a unit-test structure. No Observation shows AssemblyAborted for two remote declarations with one name. OPEN.
```

## D2.HS2

```text
D2.HS2  [FOL]  (∀m,x,y,c. x ≠ y ∧ SourceDeclares(m,x,c) ∧ SourceDeclares(m,y,c) ∧ Starts(m) → Aborts(m)) ∧ (∀m,rc1,rc2. rc1 ≠ rc2 ∧ SuppliedRemote[m](rc1) ∧ SuppliedRemote[m](rc2) ∧ remoteName[m](rc1) = remoteName[m](rc2) ∧ Starts(m) → Aborts(m))
D2.HS2.claim  Under HS2, any two handler sources that declare one capability name abort startup, including two remote capability declarations.
D2.HS2.premises  prod.M5, prod.M13, prod.M15, prod.M18, prod.M31, prod.V47, dw.A18, dw.V20, dw.V22, dw.V28, dw.A1, dw.A21, dw.A14, dw.A19, dw.V25, dw.T1, dw.T5, core.A19, core.V37
D2.HS2.delta  Δ_dw; Δ_term
D2.HS2.verdict  PROVEN UNDER ASSUMPTIONS
D2.HS2.conformance  OPEN
D2.HS2.delta_m  none; dw.O10 shows ¬RouterBuilt for two remote declarations with one name in a unit-test structure, not AssemblyAborted. dw.O2 now admits that dw.T5 step, and no acc run supplies this configuration.
D2.HS2.evidence  dw.O1, dw.O2, dw.O8, dw.O10; EventBobBundleTest#shouldThrowOnDuplicateCapabilityAcrossJarAndRemote, EventBobBundleTest#shouldThrowOnDuplicateRemoteCapabilities
D2.HS2.derivation  1. First conjunct: as under HS1, prod.M15 and prod.M31 make x ≠ y distinct Sources offering c, so DuplicateAcrossSources[m] holds (dw.V22).
D2.HS2.derivation  2. Second conjunct: dw.A18 gives sourceOf(rc1) ≠ sourceOf(rc2). Both offer the shared name (dw.V20), so DuplicateAcrossSources[m] holds.
D2.HS2.derivation  3. dw.A1 and dw.A14 under prod.M5 give ∀s. ¬ServerStarted[m](s). prod.M13 gives a Pre start (prod.V47), Δ_term gives AssemblyAborted, and prod.M18 gives Aborts(m).
D2.HS2.derivation  4. Without Δ_term, a run that stops after dw.T1 is a countermodel, so the proof needs Δ.
D2.HS2.derivation  5. The proof is not vacuous: the abort path (dw.T1, then dw.T5) gives a model of T ∪ Δ with Starts(m) and the antecedent, and core.A19 is idle there.
D2.HS2.derivation  6. The second conjunct also follows from dw.V28 and dw.A21 without dw.A18, so it no longer depends on the HS2 reading.
```

## D3

```text
D3  [none]  no formula: "the router builder rejects a duplicate registration"
D3.claim  The router builder rejects a second registration under one capability name.
D3.premises  core.X3, core.X5, core.V19, dw.T4, core.A10, dw.A1, dw.A21
D3.delta  none
D3.verdict  UNSOURCED
D3.conformance  N/A
D3.delta_m  none
D3.evidence  core.O4
D3.derivation  1. No theory names the router builder or a registration attempt. core.X5 has no registration Step, and Registered (core.V19) changes only in dw.T4, which copies the merged registry.
D3.derivation  2. No spec sentence states the builder's behaviour on a repeated name. The origins of core.A10, dw.A1 and dw.A21 place duplicate detection at load time, before the router is built.
D3.derivation  3. The nearest sentence in the signature is ∀s,n,h1,h2. Registered(s,n,h1) ∧ Registered(s,n,h2) → h1 = h2. Replacement also satisfies it, so it does not state rejection.
D3.derivation  4. core.O4: Builder#handler replaces the earlier handler and raises nothing. The English claim fails in code, but no formula carries it.
```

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
D4.derivation  6. Finding: docs/domain_spec.md §2 identifies a capability by name and version, and §5 forbids only an equal name and version. core.A7 and core.A10 abort on an equal name alone, and prod.M9 maps Capability to Name without the version.
```

## D15

```text
D15  [none]  no formula: "the router is closed before the capabilities JAR loader" holds in every state
D15.claim  Spec ambiguity: io.eventbob.core/docs/architecture.md §5 states the shutdown ordering without a scope. Read literally, it dead-ends every misconfigured startup with a supplied source; read as scoped to an existing router, it does not.
D15.premises  core.A19, core.T6, core.V37, dw.T4, dw.T5, dw.T8, dw.A19, dw.V25, prod.M13, prod.V47
D15.delta  none
D15.verdict  N/A
D15.conformance  N/A
D15.delta_m  none
D15.evidence  acc.O3, acc.O4, acc.O6; BootstrapMicrolithAcceptanceTest#capabilityCannotBeLoaded_abortsStartupWithoutAcceptingRequests, BootstrapMicrolithAcceptanceTest#duplicateCapability_abortsStartupWithoutAcceptingRequests, BootstrapMicrolithAcceptanceTest#capabilitiesJarContributesNoCapability_abortsStartupWithoutAcceptingRequests (realized by DropwizardBootstrapMicrolithAcceptanceTest)
D15.derivation  1. Literal reading: ∀s. LoaderClosed(s) → RouterClosed(s). With a supplied source, dw.T5.post sets LoaderClosed and keeps RouterClosed (dw.V25, core.V37), so every such dw.T5 step needs RouterClosed beforehand.
D15.derivation  2. By the frames, RouterClosed changes only in core.T6 inside dw.T8, whose pre needs RouterBuilt. Only dw.T4 sets RouterBuilt, and dw.T5.pre excludes it.
D15.derivation  3. So under the literal reading no StepDw* successor of a Pre state (prod.V47) with a supplied source reaches AssemblyAborted. With Δ_term, such a microlith never starts (prod.M13), and every Goal about its start holds only vacuously.
D15.derivation  4. Scoped reading, adopted as core.A19: the rule binds only while the router holds a handler. The abort path then reaches AssemblyAborted, as acc.O3, acc.O4 and acc.O6 observe.
D15.derivation  5. The reason clause "so in-flight handlers can still load classes from their JARs" presupposes a router with handlers, which supports the scoped reading.
D15.derivation  6. Finding: the sentence should say that it applies once the router exists. The finding concerns the spec text, not T or the code, so Verdict and Conformance are N/A.
```

## D16.a

```text
D16.a  [none]  no formula: "a well-formed echo request with an empty payload gets a handler result"
D16.a.claim  A well-formed request to the echo capability with an empty payload gets a handler result.
D16.a.premises  core.V7, prod.V18, prod.V45
D16.a.delta  none
D16.a.verdict  UNSOURCED
D16.a.conformance  N/A
D16.a.delta_m  none
D16.a.evidence  none for echo; acc.O7, acc.O8 cover an omitted or null payload for the healthcheck only
D16.a.derivation  1. No theory signature has a payload symbol. core.V7 names the payload in its gloss only.
D16.a.derivation  2. No theory names the echo capability. HandlerResult (prod.V18) speaks of routing the decoded event (prod.V45), not of its payload.
D16.a.derivation  3. docs/domain_spec.md calls the payload optional, but no spec states what the echo capability returns for an empty payload. Its symbols are therefore unsourced. FOL could state φ, so the pre-verdict is not INEXPRESSIBLE.
```

## D16.b

```text
D16.b  [FOL]  ∀m,q,b. BlankSource(q) ∧ Responds(m,q,b) → ∃e. ErrorEvent(m,e,b)
D16.b.claim  A request whose body has a blank source gets an error event. The blank-target half has no symbol.
D16.b.premises  prod.V16, prod.V17, prod.V44, prod.V45, prod.V46, prod.A19, prod.A20
D16.b.delta  none
D16.b.verdict  UNPROVEN
D16.b.conformance  OPEN
D16.b.delta_m  Δ_M = {a Dropwizard-hosted run answers a request q0 with BlankSource(q0) by body b0; Dropwizard answers a request that decodes to no event, through the exception escaping the resource method, with HTTP 500 and a body that is wire(r) for no event r}. Obs ∪ Δ_M ∪ {φ} ⊢ ⊥ with minimal set {φ, prod.O21, Δ_M}.
D16.b.evidence  prod.O21; EventTest#requiredFieldsValidation
D16.b.derivation  1. prod.A19 yields Responds only for a request that decodes to the replied event (prod.V45), and prod.A20 makes decoding functional. No axiom states what a request that decodes to no event receives.
D16.b.derivation  2. T ⊬ φ: a model with BlankSource(q0), Responds(m,q0,b0) and b0 outside the image of wire satisfies T, because ErrorEvent (prod.V17) needs b0 = wire(r).
D16.b.derivation  3. T ⊬ ¬φ: a model with no Responds for any blank-source request satisfies T. Verdict UNPROVEN.
D16.b.derivation  4. Finding: no spec sentence states the response to a request whose body decodes to no event. io.eventbob.dropwizard/docs/architecture.md only requires a non-blank source (prod.V46), and no spec requires a non-blank target.
D16.b.derivation  5. Conformance: prod.O21 says a blank-source request decodes to no event. No Observation fixes the response body, which is framework behaviour, so it is left to Δ_M. OPEN.
```

## D5

```text
D5  [FOL]  ∀m,s,e,r. DwHosted(m) ∧ HttpReplied[m](s,e,r) ∧ (∀t. Miss[m](t,e)) → ErrorEvent(m,e,wire(r))
D5.claim  When a Dropwizard-hosted microlith replies over HTTP to an event whose target capability is unknown, the reply body is an error event.
D5.premises  prod.M2, prod.M5, prod.V17, dw.A15, core.V35, core.A15, core.A16, core.A17, core.A26
D5.delta  none
D5.verdict  PROVEN
D5.conformance  OPEN
D5.delta_m  none; acc.O10 gives one instance at M_invert, and no ∀ code-read Observation fixes the result of a miss
D5.evidence  acc.O10, dw.O5, dw.O6; InvertCapabilityAcceptanceTest#unknownCapability_returnsErrorEvent (realized by DropwizardInvertCapabilityAcceptanceTest)
D5.derivation  1. dw.A15 under prod.M5 gives a state t with Routes[m](t,e,r). The antecedent gives Miss[m](t,e), and core.A15 under prod.M2 gives Fails[m](t,e).
D5.derivation  2. If the callback returns r1 at t, core.A16 gives Routes[m](t,e,r1), and core.A26 gives r = r1. So CallbackReturns[m](t,e,r) holds.
D5.derivation  3. Otherwise core.A17 gives some r2 with Routes[m](t,e,r2) and ErrorEnvelope[m](e,r2), and core.A26 gives r = r2.
D5.derivation  4. Either way wire(r) is an error event for e (prod.V17), so T ⊢ φ. DwHosted(m) is in the antecedent, so no Δ is needed.
D5.derivation  5. Conformance: dw.O5 gives a routing state of the reply in which the callback returns no event, so only line 3 applies there in code. φ is universal, acc.O10 is one instance, and no Observation states core.A17 or core.A26. OPEN.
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

## D7

```text
D7  [TC]  ∀s,s'. StartupAborted(s,s') → ∃t. AbortStartup(t,s') ∧ ∀l,j. CreatedFor(t,l,j) → Closed(s',l)
D7.claim  After loading aborts, every class loader created before the abort is closed.
D7.premises  core.V37, core.V48, core.T7, dw.T5, dw.A11
D7.delta  none
D7.verdict  PROVEN
D7.conformance  CONFIRMED
D7.delta_m  none
D7.evidence  core.O2, core.S2; no test asserts the closing
D7.derivation  1. core.V48 gives a state t with (ScanAny ∪ InstantiateAny)*(s,t) and AbortStartup(t,s').
D7.derivation  2. core.T7.post: Closed(s',l) ↔ Closed(t,l) ∨ ∃j. CreatedFor(t,l,j). So each l with CreatedFor(t,l,j) is closed in s', and T ⊢ φ.
D7.derivation  3. core.T7.post keeps CreatedFor (core.V37), so T also proves the form with CreatedFor(s',l,j). Obs does not, because no Observation states that an abort creates no class loader.
D7.derivation  4. Conformance: core.V48 is a definition, and core.O2 gives ∀l,j. CreatedFor(t,l,j) → Closed(s',l) for each AbortStartup(t,s'). Obs ⊢ φ.
D7.derivation  5. In a Dropwizard-hosted microlith, dw.T5 with a supplied source also closes every created class loader. Without a supplied source, dw.A11 leaves no class loader to close.
```

## D8

```text
D8  [none]  no formula: "a microlith passes through lifecycle states from NEW to RUNNING"
D8.claim  The pitch lifecycle: a microlith moves from a NEW state through intermediate states to a RUNNING state.
D8.premises  prod.V39, prod.M13, prod.M24, prod.V47
D8.delta  none
D8.verdict  UNSOURCED
D8.conformance  N/A
D8.delta_m  none
D8.evidence  none
D8.derivation  1. No spec names a lifecycle sort or a state NEW. The pitch example is illustrative, and no axiom copies it.
D8.derivation  2. Running (prod.V39) is a business predicate that prod.M24 bridges to ∃s. ServerStarted[m](s). It is not a lifecycle state. Starts (prod.M13) names its start state by the definition prod.V47, which holds no lifecycle constant either.
D8.derivation  3. FOL could state the claim over a lifecycle fluent, so the pre-verdict is UNSOURCED, not INEXPRESSIBLE. D8.r states the in-signature reformulation.
```

## D8.r

```text
D8.r  [FOL]  ∀m. SourcesAvailable(m) ∧ Starts(m) ∧ ¬DuplicateNames(m) ∧ ¬(∃j. JarSupplied(m,j) ∧ ¬∃c. JarContributes(m,j,c)) ∧ ¬(∃c. CannotLoadOrCreate(m,c)) → AcceptsRequests(m)
D8.r.claim  A microlith that starts with valid handler sources eventually accepts requests.
D8.r.premises  prod.P1, prod.M5, prod.M13, prod.M14, prod.M17, prod.M20, prod.M22, prod.M23, prod.M29, prod.V47, dw.A14, dw.A19, dw.A20, dw.V25, dw.T1, dw.T4, dw.T5, core.A19, core.T7, core.V37, core.V43
D8.r.delta  Δ_dw; Δ_term
D8.r.verdict  UNPROVEN
D8.r.conformance  OPEN
D8.r.delta_m  none; acc.O1 shows ServerStarted at M_boot, but no Observation states Starts or the validity of any run
D8.r.evidence  acc.O1; BootstrapMicrolithAcceptanceTest#normalStartup_acceptsRequests (realized by DropwizardBootstrapMicrolithAcceptanceTest)
D8.r.derivation  1. "Valid" reads as none of the four misconfigurations of prod.P1. "Eventually" reads as ∃s. ServerStarted[m](s), through prod.M17.
D8.r.derivation  2. prod.M13 gives a Pre start (prod.V47) with a StepDw step. Under Δ_dw and Δ_term, the run reaches ServerStarted or AssemblyAborted, and AssemblyAborted needs a dw.T5 step.
D8.r.derivation  3. prod.M14 excludes the no-source disjunct of dw.T5. ¬DuplicateNames (prod.M23) excludes DuplicateAcrossSources, DuplicateRemote, a healthcheck offer and a duplicate JAR name. The empty-JAR conjunct (prod.M20, prod.M22) excludes a JAR without a declaring class.
D8.r.derivation  4. Aborted (core.T7) still follows from a declaring class that cannot be loaded or is not a handler (core.V43), or from a class that cannot be created. ¬CannotLoadOrCreate excludes none of them, because prod.M29 leaves it unbridged.
D8.r.derivation  5. Countermodel to T ∪ Δ ⊢ φ: a supplied JAR whose only declaring class cannot be loaded, with CannotLoadOrCreate false. The abort path (dw.T1, core.T7, dw.T5) reaches AssemblyAborted, core.A19 is idle there, and InvalidJars[m] with dw.A20 and dw.A14 leaves no state with ServerStarted, so AcceptsRequests fails.
D8.r.derivation  6. T ⊬ ¬φ, because T asserts no microlith. Verdict UNPROVEN, also under Δ. Without the causes of line 4, lines 2–3 leave only ServerStarted, so the gap is the unbridged prod.M29.
D8.r.derivation  7. Without Δ_term, a run that stops after dw.T1 satisfies T and fails AcceptsRequests.
```

## D9

```text
D9  [none]  no formula: "core domain_spec.md §2 Commands name the routing and close commands that core architecture.md names"
D9.claim  Doc-internal finding: core domain_spec.md §2 Commands name no routing or router close, while core architecture.md §4 names both.
D9.premises  core.T1, core.T2, core.T3, core.T4, core.T5, core.T6, core.T7, core.A25, core.A13, core.A14, core.V18, core.V41
D9.delta  none
D9.verdict  N/A
D9.conformance  N/A
D9.delta_m  none
D9.evidence  none
D9.derivation  1. The origins of core.T1, core.T2 and core.T3 quote the domain_spec.md §2 Commands ScanJarForHandlers, InstantiateHandler and ProduceErrorEnvelope. core.T7 quotes the ScanJarForHandlers command and architecture.md §4.
D9.derivation  2. The origins of core.T4, core.T5 and core.T6 quote only the architecture.md §4 use cases Route Inbound Event and Shut Down Microlith. core.A25 maps those use cases to them.
D9.derivation  3. No domain_spec.md §2 Command names routing or router close.
D9.derivation  4. domain_spec.md still presupposes both. core.A14 quotes its §2 "the router always returns a valid event", and core.A13 quotes its §5 rule that a class loader is closed only after the router.
D9.derivation  5. Its Domain Events presuppose them too. IsolatedClassLoaderReleased names a class loader closed "after the router was closed", which no theory ID cites; core.V18 is the nearest. core.V41 quotes ErrorEnvelopeProduced, which presupposes routing.
D9.derivation  6. The finding concerns the spec documents, not T or the code, so Verdict and Conformance are N/A. The pilot keeps the routing and close Steps with architecture.md origins.
```

## D10.G1.HS1

```text
D10.G1.HS1  [FOL]  ∀m. SourcesAvailable(m) ∧ Starts(m) → (∀x,c. SourceDeclares(m,x,c) → Serves(m,c)) ∧ Serves(m,Healthcheck) ∧ AcceptsRequests(m)
D10.G1.HS1.claim  Under HS1, T entails prod.G1.
D10.G1.HS1.premises  prod.G1, prod.G2, prod.G3, prod.G5, prod.M5, prod.M12, prod.M13, prod.M14, prod.M15, prod.M16, prod.M17, prod.M23, prod.M30, prod.V47, dw.A1, dw.A2, dw.A6, dw.A9, dw.A10, dw.A14, dw.A17, dw.A19, dw.A21, dw.V20, dw.V28, dw.V23, dw.V25, dw.T1, dw.T4, dw.T5, core.T2, core.A19, core.V37
D10.G1.HS1.delta  Δ_dw; Δ_term
D10.G1.HS1.verdict  UNPROVEN
D10.G1.HS1.conformance  OPEN
D10.G1.HS1.delta_m  Δ_M = {Starts(M_dup)}. acc.O4 gives SourcesAvailable(M_dup) (prod.M14) and ¬AcceptsRequests(M_dup) (prod.M17), so Obs ∪ Δ_M ∪ {φ} ⊢ ⊥. M_dup is misconfigured (prod.M23), so the failure is the business finding of line 7, not a code fault.
D10.G1.HS1.evidence  acc.O1, acc.O4; BootstrapMicrolithAcceptanceTest#normalStartup_acceptsRequests, BootstrapMicrolithAcceptanceTest#duplicateCapability_abortsStartupWithoutAcceptingRequests (realized by DropwizardBootstrapMicrolithAcceptanceTest)
D10.G1.HS1.derivation  1. Δ_term is needed: without it, a run that stops after dw.T1 satisfies T and fails AcceptsRequests (prod.M17).
D10.G1.HS1.derivation  2. Valid case, where no dw.T5 step is reachable: prod.M13 gives a Pre start (prod.V47) and prod.M14 a supplied source, so Δ_term reaches a state s* with ServerStarted and AcceptsRequests holds. dw.A14 and dw.A6 give Registered(s*,healthcheck,hc), so Serves(m,Healthcheck) (prod.M12, prod.M16).
D10.G1.HS1.derivation  3. A remote source offers c only through a SuppliedRemote rc with remoteName(rc) = c (dw.V20), and dw.A9 registers adapterOf(rc) under c at s*.
D10.G1.HS1.derivation  4. jarSource offers c through a declaring class k of a supplied JAR. Only dw.T4 sets RouterBuilt, and its pre-state has JarsLoaded (dw.V23), so k has an instance h there. From prod.V47 only core.T2 adds an instance, and it binds h under every name k declares. No Step removes Bound, so dw.A10 gives Registered(s*,c,h) and Serves(m,c).
D10.G1.HS1.derivation  5. Under HS1 (dw.A17), two remote declarations with one name are one source, but DuplicateRemote holds (dw.V28) and dw.A21 blocks the router. prod.M23 counts such a microlith as misconfigured, and line 6 applies to it.
D10.G1.HS1.derivation  6. Countermodel to T ∪ Δ ⊢ φ: a supplied JAR whose class declares healthcheck. dw.A2 blocks the router, so AcceptsRequests fails, while the abort path (dw.T1, dw.T5) gives Starts(m) and SourcesAvailable(m). core.A19 is idle there, so the case is not vacuous.
D10.G1.HS1.derivation  7. T ⊬ ¬φ, because T asserts no microlith. Verdict UNPROVEN, also under Δ. Cause: the Given of the AC behind prod.G1 does not exclude the misconfigurations of prod.G2, prod.G3 and prod.G5 (D17).
```

## D10.G1.HS2

```text
D10.G1.HS2  [FOL]  ∀m. SourcesAvailable(m) ∧ Starts(m) → (∀x,c. SourceDeclares(m,x,c) → Serves(m,c)) ∧ Serves(m,Healthcheck) ∧ AcceptsRequests(m)
D10.G1.HS2.claim  Under HS2, T entails prod.G1.
D10.G1.HS2.premises  prod.G1, prod.G2, prod.G3, prod.G5, prod.M5, prod.M12, prod.M13, prod.M14, prod.M15, prod.M16, prod.M17, prod.M23, prod.M31, prod.V47, dw.A1, dw.A2, dw.A6, dw.A9, dw.A10, dw.A14, dw.A18, dw.A19, dw.A21, dw.V20, dw.V28, dw.V23, dw.V25, dw.T1, dw.T4, dw.T5, core.T2, core.A19, core.V37
D10.G1.HS2.delta  Δ_dw; Δ_term
D10.G1.HS2.verdict  UNPROVEN
D10.G1.HS2.conformance  OPEN
D10.G1.HS2.delta_m  Δ_M = {Starts(M_dup)}. acc.O4 gives SourcesAvailable(M_dup) (prod.M14) and ¬AcceptsRequests(M_dup) (prod.M17), so Obs ∪ Δ_M ∪ {φ} ⊢ ⊥. M_dup is misconfigured (prod.M23), so the failure is the business finding of line 7, not a code fault.
D10.G1.HS2.evidence  acc.O1, acc.O4; BootstrapMicrolithAcceptanceTest#normalStartup_acceptsRequests, BootstrapMicrolithAcceptanceTest#duplicateCapability_abortsStartupWithoutAcceptingRequests (realized by DropwizardBootstrapMicrolithAcceptanceTest)
D10.G1.HS2.derivation  1. Δ_term is needed: without it, a run that stops after dw.T1 satisfies T and fails AcceptsRequests (prod.M17).
D10.G1.HS2.derivation  2. Valid case, where no dw.T5 step is reachable: prod.M13 gives a Pre start (prod.V47) and prod.M14 a supplied source, so Δ_term reaches a state s* with ServerStarted and AcceptsRequests holds. dw.A14 and dw.A6 give Registered(s*,healthcheck,hc), so Serves(m,Healthcheck) (prod.M12, prod.M16).
D10.G1.HS2.derivation  3. A remote source offers c only through a SuppliedRemote rc with remoteName(rc) = c (dw.V20), and dw.A9 registers adapterOf(rc) under c at s*.
D10.G1.HS2.derivation  4. jarSource offers c through a declaring class k of a supplied JAR. Only dw.T4 sets RouterBuilt, and its pre-state has JarsLoaded (dw.V23), so k has an instance h there. From prod.V47 only core.T2 adds an instance, and it binds h under every name k declares. No Step removes Bound, so dw.A10 gives Registered(s*,c,h) and Serves(m,c).
D10.G1.HS2.derivation  5. Under HS2 (dw.A18), two remote declarations with one name are distinct sources. DuplicateAcrossSources holds and dw.A1 blocks the router; DuplicateRemote (dw.V28) and dw.A21 block it under either reading. Line 6 applies to such a microlith.
D10.G1.HS2.derivation  6. Countermodel to T ∪ Δ ⊢ φ: a supplied JAR whose class declares healthcheck. dw.A2 blocks the router, so AcceptsRequests fails, while the abort path (dw.T1, dw.T5) gives Starts(m) and SourcesAvailable(m). core.A19 is idle there, so the case is not vacuous.
D10.G1.HS2.derivation  7. T ⊬ ¬φ, because T asserts no microlith. Verdict UNPROVEN, also under Δ. Cause: the Given of the AC behind prod.G1 does not exclude the misconfigurations of prod.G2, prod.G3 and prod.G5 (D17).
```

## D10.G2

```text
D10.G2  [FOL]  ∀m,c. CannotLoadOrCreate(m,c) ∧ Starts(m) → Aborts(m) ∧ Exits(m) ∧ ¬AcceptsRequests(m)
D10.G2.claim  T entails prod.G2.
D10.G2.premises  prod.M17, prod.M18, prod.M19, prod.M29
D10.G2.delta  Δ_dw; Δ_term
D10.G2.verdict  UNPROVEN
D10.G2.conformance  OPEN
D10.G2.delta_m  none; under Δ_M = {Starts(M_capFail), Starts(M_unloadable)}, acc.O2 and acc.O3 give Aborts and ¬AcceptsRequests, but no Observation states CannotLoadOrCreate or Exits, which have no structure image
D10.G2.evidence  acc.O2, acc.O3; BootstrapMicrolithAcceptanceTest#capabilityCannotBeCreated_abortsStartupWithoutAcceptingRequests, BootstrapMicrolithAcceptanceTest#capabilityCannotBeLoaded_abortsStartupWithoutAcceptingRequests (realized by DropwizardBootstrapMicrolithAcceptanceTest)
D10.G2.derivation  1. prod.M29 leaves CannotLoadOrCreate unbridged, so T constrains it nowhere.
D10.G2.derivation  2. Countermodel: a valid Dropwizard-hosted microlith that reaches ServerStarted, with CannotLoadOrCreate(m,c) set true. T ∪ Δ holds and ¬AcceptsRequests fails.
D10.G2.derivation  3. prod.M19 leaves Exits unbridged as well, so the Exits conjunct is unconstrained even where Aborts follows.
D10.G2.derivation  4. T ⊬ ¬φ, because T asserts no microlith. Verdict UNPROVEN, also under Δ.
D10.G2.derivation  5. Conformance: the glosses of acc.O2 and acc.O3 record a non-zero exit, but no Observation formula carries Exits. OPEN.
```

## D10.G3.HS1

```text
D10.G3.HS1  [FOL]  ∀m,x,y,c. x ≠ y ∧ SourceDeclares(m,x,c) ∧ SourceDeclares(m,y,c) ∧ Starts(m) → Aborts(m)
D10.G3.HS1.claim  Under HS1, T entails prod.G3.
D10.G3.HS1.premises  prod.G3, prod.M5, prod.M13, prod.M15, prod.M18, prod.M30, prod.V47, dw.A1, dw.A14, dw.A17, dw.A21, dw.A19, dw.V20, dw.V22, dw.V25, dw.T1, dw.T5, core.A19, core.V37
D10.G3.HS1.delta  Δ_dw; Δ_term
D10.G3.HS1.verdict  PROVEN UNDER ASSUMPTIONS
D10.G3.HS1.conformance  OPEN
D10.G3.HS1.delta_m  none; the two JARs of acc.O4 belong to the one source jarSource (dw.V20), so no acc run meets the antecedent, and dw.O8 shows ¬RouterBuilt in a unit-test structure, not AssemblyAborted
D10.G3.HS1.evidence  dw.O2, dw.O8; EventBobBundleTest#shouldThrowOnDuplicateCapabilityAcrossJarAndRemote
D10.G3.HS1.derivation  1. prod.M15 and prod.M30 make x ≠ y distinct Sources offering c, so DuplicateAcrossSources[m] holds (dw.V22).
D10.G3.HS1.derivation  2. dw.A1 and dw.A14 under prod.M5 give ∀s. ¬ServerStarted[m](s). prod.M13 gives a Pre start (prod.V47), Δ_term gives AssemblyAborted, and prod.M18 gives Aborts(m).
D10.G3.HS1.derivation  3. Without Δ_term, a run that stops after dw.T1 is a countermodel, so the proof needs Δ.
D10.G3.HS1.derivation  4. Under HS1 (dw.A17), two remote declarations with one name are one source and fall outside the antecedent. prod.G3 does not cover them, although dw.A21 still aborts them (D2.HS1).
D10.G3.HS1.derivation  5. The proof is not vacuous: the abort path (dw.T1, then dw.T5) gives a model of T ∪ Δ with Starts(m) and the antecedent, and core.A19 is idle there.
```

## D10.G3.HS2

```text
D10.G3.HS2  [FOL]  ∀m,x,y,c. x ≠ y ∧ SourceDeclares(m,x,c) ∧ SourceDeclares(m,y,c) ∧ Starts(m) → Aborts(m)
D10.G3.HS2.claim  Under HS2, T entails prod.G3.
D10.G3.HS2.premises  prod.G3, prod.M5, prod.M13, prod.M15, prod.M18, prod.M31, prod.V47, dw.A1, dw.A14, dw.A18, dw.A19, dw.V20, dw.V22, dw.V25, dw.T1, dw.T5, core.A19, core.V37
D10.G3.HS2.delta  Δ_dw; Δ_term
D10.G3.HS2.verdict  PROVEN UNDER ASSUMPTIONS
D10.G3.HS2.conformance  OPEN
D10.G3.HS2.delta_m  none; dw.O10 shows ¬RouterBuilt for two remote declarations with one name in a unit-test structure, not AssemblyAborted. dw.O2 now admits that dw.T5 step, and no acc run supplies this configuration.
D10.G3.HS2.evidence  dw.O1, dw.O2, dw.O8, dw.O10; EventBobBundleTest#shouldThrowOnDuplicateCapabilityAcrossJarAndRemote, EventBobBundleTest#shouldThrowOnDuplicateRemoteCapabilities
D10.G3.HS2.derivation  1. prod.M15 and prod.M31 make x ≠ y distinct Sources offering c, so DuplicateAcrossSources[m] holds (dw.V22).
D10.G3.HS2.derivation  2. dw.A1 and dw.A14 under prod.M5 give ∀s. ¬ServerStarted[m](s). prod.M13 gives a Pre start (prod.V47), Δ_term gives AssemblyAborted, and prod.M18 gives Aborts(m).
D10.G3.HS2.derivation  3. Without Δ_term, a run that stops after dw.T1 is a countermodel, so the proof needs Δ.
D10.G3.HS2.derivation  4. Under HS2 (dw.A18), two remote declarations with one name are distinct sources, so they meet the antecedent and line 1 applies.
D10.G3.HS2.derivation  5. The proof is not vacuous: the abort path (dw.T1, then dw.T5) gives a model of T ∪ Δ with Starts(m) and the antecedent, and core.A19 is idle there.
```

## D10.G4

```text
D10.G4  [FOL]  ∀m. ¬(∃j. JarSupplied(m,j)) ∧ ¬(∃c. RemoteSupplied(m,c)) ∧ Starts(m) → Aborts(m) ∧ Exits(m) ∧ ¬AcceptsRequests(m)
D10.G4.claim  T entails prod.G4.
D10.G4.premises  prod.M5, prod.M13, prod.M17, prod.M18, prod.M19, prod.M20, prod.M21, prod.V47, dw.V21, dw.A3, dw.A14, dw.A19, dw.T1, dw.T5
D10.G4.delta  Δ_dw
D10.G4.verdict  UNPROVEN
D10.G4.conformance  OPEN
D10.G4.delta_m  none; under Δ_M = {Starts(M_noCaps)}, acc.O5 gives Aborts and ¬AcceptsRequests at M_noCaps, and no Observation formula carries Exits
D10.G4.evidence  acc.O5; BootstrapMicrolithAcceptanceTest#noCapabilitiesSupplied_abortsStartupWithoutAcceptingRequests (realized by DropwizardBootstrapMicrolithAcceptanceTest); EventBobBundleTest#shouldAbortWhenBothSourcesAreNull, EventBobBundleTest#shouldAbortWhenBothSourcesAreEmpty
D10.G4.derivation  1. prod.M20 and prod.M21 turn the antecedent into no SuppliedJar[m] and no SuppliedRemote[m], so ¬∃x. Supplied[m](x) (dw.V21).
D10.G4.derivation  2. dw.A3 and dw.A14 under prod.M5 give ∀s. ¬ServerStarted[m](s), so ¬AcceptsRequests(m) (prod.M17).
D10.G4.derivation  3. prod.M13 gives a Pre start (prod.V47) with a StepDw step. dw.T1 needs a supplied source, and every other disjunct of dw.A19 except dw.T5 needs Merged, RouterBuilt or ServerStarted, which prod.V47 excludes. The step is dw.T5, which sets AssemblyAborted, so Aborts(m) (prod.M18) follows without Δ_term.
D10.G4.derivation  4. prod.M19 leaves Exits unbridged, so the Exits conjunct is unconstrained. Verdict UNPROVEN; the Aborts and ¬AcceptsRequests conjuncts are PROVEN UNDER ASSUMPTIONS with Δ_dw alone.
D10.G4.derivation  5. Conformance: acc.O5 is one instance without Exits, and no ∀ code-read Observation covers every start without a source. OPEN.
```

## D10.G5

```text
D10.G5  [FOL]  ∀m,j. JarSupplied(m,j) ∧ ¬(∃c. JarContributes(m,j,c)) ∧ Starts(m) → Aborts(m) ∧ Exits(m) ∧ ¬AcceptsRequests(m)
D10.G5.claim  T entails prod.G5.
D10.G5.premises  prod.M1, prod.M5, prod.M13, prod.M17, prod.M18, prod.M19, prod.M20, prod.M22, prod.V47, core.V33, core.V37, core.V43, core.A19, core.T7, dw.A14, dw.A19, dw.A20, dw.V23, dw.V25, dw.T1, dw.T5
D10.G5.delta  Δ_dw; Δ_term
D10.G5.verdict  UNPROVEN
D10.G5.conformance  OPEN
D10.G5.delta_m  none; under Δ_M = {Starts(M_emptyJar)}, acc.O6 is an instance of the Aborts and ¬AcceptsRequests conjuncts, and no Observation formula carries Exits
D10.G5.evidence  acc.O6; BootstrapMicrolithAcceptanceTest#capabilitiesJarContributesNoCapability_abortsStartupWithoutAcceptingRequests (realized by DropwizardBootstrapMicrolithAcceptanceTest); EventBobBundleTest#shouldAbortWhenJarContributesNoCapabilityEvenWithRemotes
D10.G5.derivation  1. prod.M20 and prod.M22 give a supplied JAR j none of whose classes declares a name. Every class of j is skipped (core.V33), so InvalidJars[m] holds (core.V43 under prod.M1).
D10.G5.derivation  2. dw.A20 and dw.A14 under prod.M5 give ∀s. ¬RouterBuilt[m](s) ∧ ¬ServerStarted[m](s), so ¬AcceptsRequests(m) (prod.M17) follows with Δ_dw alone.
D10.G5.derivation  3. prod.M13 gives a Pre start (prod.V47) with a step. Δ_term reaches ServerStarted or AssemblyAborted, line 2 leaves AssemblyAborted, and prod.M18 gives Aborts(m).
D10.G5.derivation  4. The result is not vacuous: the abort path (dw.T1, core.T7, dw.T5) gives a model with Starts(m), and core.A19 is idle there.
D10.G5.derivation  5. prod.M19 leaves Exits unbridged, so that model with ¬Exits(m) fails φ. T ⊬ ¬φ, because T asserts no microlith. Verdict UNPROVEN; the Aborts and ¬AcceptsRequests conjuncts are PROVEN UNDER ASSUMPTIONS.
D10.G5.derivation  6. dw.A20 carries the abort that io.eventbob.core/docs/domain_spec.md §5 states for such a JAR. It excludes the former countermodel, which built the router because JarsLoaded holds vacuously (dw.V23).
D10.G5.derivation  7. Conformance: acc.O6 shows the configuration of line 1 aborting without ServerStarted at M_emptyJar, consistent with lines 2–3. φ is universal and Exits has no Observation, so OPEN.
```

## D10.G6

```text
D10.G6  [FOL]  ∀m. Running(m) ∧ StopSignal(m) → Stops(m) ∧ (∀x. InFlightAtStop(m,x) → GivenGrace(m,x))
D10.G6.claim  T entails prod.G6.
D10.G6.premises  prod.M2, prod.M5, prod.M24, prod.M25, prod.M26, prod.M27, prod.M28, dw.T8, core.T6, core.A18
D10.G6.delta  Δ_dw
D10.G6.verdict  PROVEN UNDER ASSUMPTIONS
D10.G6.conformance  OPEN
D10.G6.delta_m  none; core.O9 admits ShutdownInterrupted in place of GraceElapsed, and no run observes an interrupted stop
D10.G6.evidence  core.O9, dw.O9, acc.O18, acc.O19; ShutDownMicrolithAcceptanceTest#stopSignal_shutsDownCleanly, ShutDownMicrolithAcceptanceTest#inFlightWork_completesWithinShutdownGracePeriod (realized by DropwizardShutDownMicrolithAcceptanceTest); EventBobBundleTest#stop_closesEventBobBeforeTheCapabilitiesJarLoader
D10.G6.derivation  1. prod.M25 turns StopSignal(m) into a StopLibrary[m](s,s') step. dw.T8.post gives ShutdownMicrolith[m](s,s'), and core.T6.post gives RouterClosed[m](s') ∧ LoaderClosed[m](s'), so Stops(m) (prod.M26).
D10.G6.derivation  2. core.A18 under prod.M2 gives ∀s,x. RouterClosed[m](s) ∧ InFlight[m](s,x) → GraceElapsed[m](s). By prod.M28 that is GivenGrace(m,x) for every x.
D10.G6.derivation  3. Running(m) is not used. Without Δ_dw the bridges say nothing, and a microlith hosted otherwise is a countermodel.
D10.G6.derivation  4. Conformance: core.O9 weakens core.A18 to GraceElapsed ∨ ShutdownInterrupted, so Obs ⊬ GivenGrace. acc.O19 shows a handler in flight and its reply at M_slow; no Observation formula carries the router close or the grace period.
D10.G6.derivation  5. acc.O18 shows only ServerStarted at M_stop. The clean exit within the stop timeout that both tests assert has no symbol, and dw.O9 is a unit-test structure. OPEN.
```

## D10.P1

```text
D10.P1  [FOL]  ∀m. Starts(m) ∧ ((¬(∃j. JarSupplied(m,j)) ∧ ¬(∃c. RemoteSupplied(m,c))) ∨ (∃j. JarSupplied(m,j) ∧ ¬∃c. JarContributes(m,j,c)) ∨ DuplicateNames(m) ∨ (∃c. CannotLoadOrCreate(m,c))) → Aborts(m) ∧ ¬AcceptsRequests(m)
D10.P1.claim  The Goals prod.G1–prod.G6 entail the Value clause prod.P1.
D10.P1.premises  prod.G1, prod.G2, prod.G3, prod.G4, prod.G5, prod.G6, prod.V38, prod.P1
D10.P1.delta  none
D10.P1.verdict  UNPROVEN
D10.P1.conformance  OPEN
D10.P1.delta_m  none; under Δ_M = {Starts(M_dup), Starts(M_noCaps), Starts(M_emptyJar)}, acc.O4, acc.O5 and acc.O6 are instances of ψ (prod.M20–prod.M23), and none refutes it
D10.P1.evidence  acc.O4, acc.O5, acc.O6; BootstrapMicrolithAcceptanceTest#duplicateCapability_abortsStartupWithoutAcceptingRequests, BootstrapMicrolithAcceptanceTest#noCapabilitiesSupplied_abortsStartupWithoutAcceptingRequests, BootstrapMicrolithAcceptanceTest#capabilitiesJarContributesNoCapability_abortsStartupWithoutAcceptingRequests (realized by DropwizardBootstrapMicrolithAcceptanceTest)
D10.P1.derivation  1. prod.G4, prod.G5 and prod.G2 give Aborts ∧ ¬AcceptsRequests for the no-source, empty-JAR and cannot-load-or-create disjuncts of ψ.
D10.P1.derivation  2. No Goal mentions DuplicateNames (prod.V38). prod.G3 speaks of two distinct handler sources that declare one capability, and concludes Aborts only.
D10.P1.derivation  3. Countermodel over the business signature: DuplicateNames(m), Starts(m), AcceptsRequests(m), ¬Aborts(m), one supplied JAR that contributes a capability, no SourceDeclares, ¬SourcesAvailable(m). Every Goal holds and ψ fails.
D10.P1.derivation  4. ⋀G ⊬ ¬ψ: a structure with no microlith satisfies every Goal and ψ. Verdict UNPROVEN.
D10.P1.derivation  5. Gap: no Goal entails the duplicate-names clause of the Value. This is a Value/AC gap of the business use case, recorded and not fixed.
D10.P1.derivation  6. Conformance: ψ is universal, and no ∀ code-read Observation covers it. OPEN.
```

## D10.P2

```text
D10.P2  [none]  no formula: "capabilities become available/unavailable without half-initialized state"
D10.P2.claim  The Goals prod.G1–prod.G6 entail the Value clause prod.P2.
D10.P2.premises  prod.P2, prod.W1, prod.V22, prod.V43, core.V1
D10.P2.delta  none
D10.P2.verdict  INEXPRESSIBLE
D10.P2.conformance  N/A
D10.P2.delta_m  none
D10.P2.evidence  none
D10.P2.derivation  1. The business signature (prod.V22–prod.V43) has no state or time, so no formula over it names an intermediate state.
D10.P2.derivation  2. Without a formula, ⋀G ⊢ ψ cannot be posed. The pre-verdict is INEXPRESSIBLE, as prod.P2 records.
D10.P2.derivation  3. The structure signature has states (core.V1), but no spec defines "half-initialized", so a structure reading would be UNSOURCED. Conformance N/A.
```

## D10.P3

```text
D10.P3  [FOL]  ∀m,x. Stops(m) ∧ InFlightAtStop(m,x) → GivenGrace(m,x)
D10.P3.claim  The Goals prod.G1–prod.G6 entail the Value clause prod.P3.
D10.P3.premises  prod.G1, prod.G2, prod.G3, prod.G4, prod.G5, prod.G6, prod.P3, prod.M28, core.A18
D10.P3.delta  none
D10.P3.verdict  UNPROVEN
D10.P3.conformance  OPEN
D10.P3.delta_m  none; core.O9 admits ShutdownInterrupted in place of GraceElapsed, and no run observes an interrupted stop
D10.P3.evidence  core.O9, acc.O19; ShutDownMicrolithAcceptanceTest#inFlightWork_completesWithinShutdownGracePeriod (realized by DropwizardShutDownMicrolithAcceptanceTest)
D10.P3.derivation  1. prod.G6 gives GivenGrace only for a microlith with Running(m) ∧ StopSignal(m). ψ needs it whenever Stops(m) ∧ InFlightAtStop(m,x).
D10.P3.derivation  2. No Goal links Stops or InFlightAtStop to Running or StopSignal. Countermodel: Stops(m), InFlightAtStop(m,x), ¬GivenGrace(m,x) and no other atom true. Every Goal holds and ψ fails.
D10.P3.derivation  3. ⋀G ⊬ ¬ψ: a structure with no microlith satisfies every Goal and ψ. Verdict UNPROVEN.
D10.P3.derivation  4. Under the bridges, T ∪ Δ_dw ⊢ ψ, because core.A18 and prod.M28 give GivenGrace for every execution. The gap lies between the Value and the ACs only.
D10.P3.derivation  5. Conformance: as for the grace conjunct of prod.G6, core.O9 admits ShutdownInterrupted. OPEN.
```

## D10.P4

```text
D10.P4  [none]  no formula: "eliminate chatty calls"
D10.P4.claim  The Value line prod.P4 is checked as a Value clause.
D10.P4.premises  prod.P4
D10.P4.delta  none
D10.P4.verdict  UNSOURCED
D10.P4.conformance  N/A
D10.P4.delta_m  none
D10.P4.evidence  none
D10.P4.derivation  1. prod.P4 probes the Compose use case Value. It is no Value clause of the Operate use case, so ⋀G ⊢ ψ is not posed.
D10.P4.derivation  2. The pre-verdict is UNSOURCED, as prod.P4 records: no spec gives a measure of when calls are chatty.
D10.P4.derivation  3. D11 states the result of the probe.
```

## D11

```text
D11  [none]  no formula: "EventBob eliminates chatty calls"
D11.claim  The method can state and check the Compose use case Value clause "eliminate chatty calls".
D11.premises  prod.P4, prod.V16, prod.V20, prod.S1, dw.V5, dw.T3, core.V50
D11.delta  none
D11.verdict  UNSOURCED
D11.conformance  N/A
D11.delta_m  none
D11.evidence  none
D11.derivation  1. The signature reaches the carriers of the clause: remote forwarding through adapterOf (dw.V5, dw.T3), dispatch between capabilities (core.V50, prod.V20) and HTTP responses (prod.V16). prod.S1 composes a forwarded call across two microliths.
D11.derivation  2. "Chatty" needs a measure, such as a bound on remote calls per inbound request. No spec states one, so no symbol for it has an origin.
D11.derivation  3. FOL can state a fixed call bound once a spec names it, so the pre-verdict is UNSOURCED, not INEXPRESSIBLE.
D11.derivation  4. The result concerns the method's reach: it flags a Value clause that has no measure but cannot judge it. It is no judgment of the Compose use case.
```

## D12

```text
D12  [FOL]  ∀m,q,b. Responds(m,q,b) → ∃e. Decodes(q,e) ∧ (HandlerResult(m,e,b) ∨ ErrorEvent(m,e,b))
D12.claim  Every HTTP response of the events endpoint carries the handler result or an error event for the event its request decodes to.
D12.premises  prod.V16, prod.V17, prod.V18, prod.A19, prod.A20, prod.A21, dw.A15, core.A15, core.A16, core.A17, core.A26, core.A27
D12.delta  none
D12.verdict  UNPROVEN
D12.conformance  OPEN
D12.delta_m  Δ_M = {a Dropwizard-hosted run is the router state s0 of core.O7, routes e0 only in s0 with its server started, and answers a request q0 that decodes only to e0 with body b0; a body that answers a request whose decoded event gets no HttpReplied is wire(r) for no event r}. Obs ∪ Δ_M ∪ {φ} ⊢ ⊥ with minimal set {φ, core.O7, dw.O7, Δ_M}.
D12.evidence  core.O7, core.O8, dw.O5, dw.O6, dw.O7, prod.O21; EventBobTest#handlerReturningNullProducesNullResult
D12.derivation  1. φ is the transition-closure theorem on observable behaviour: prod.A21 fixes the transitions, and Responds is the observable. Only prod.A19 constrains Responds, by yielding it from an HttpReplied step; no axiom states the converse.
D12.derivation  2. T ⊬ φ: a model with Responds(m,q0,b0) and b0 outside the image of wire satisfies T, as for a blank-source request (prod.O21).
D12.derivation  3. Restricted to replies, φ' := ∀m,s,e,r. DwHosted(m) ∧ HttpReplied[m](s,e,r) → HandlerResult(m,e,wire(r)) ∨ ErrorEvent(m,e,wire(r)). dw.A15 gives Routes[m](t,e,r), which is a handler result when ¬Fails[m](t,e).
D12.derivation  4. With Fails, a callback that returns r1 gives Routes[m](t,e,r1), by core.A16 on a miss and core.A27 otherwise. A callback that returns no event gives an error envelope r2 by core.A17. core.A26 makes r = r1 or r = r2, so wire(r) is an error event (prod.V17) and T ⊢ φ'.
D12.derivation  5. T ⊬ ¬φ, because T asserts no microlith. Verdict UNPROVEN; the gap lies only in responses that no HttpReplied yields (line 2).
D12.derivation  6. The former finding on io.eventbob.core/docs/architecture.md §4 "handler fails → … error event returned" is closed by core.A27.
D12.derivation  7. Conformance: core.O7 gives a handler that completes with null, and dw.O7 says the endpoint then writes no wire-format event. The HTTP 500 body is framework behaviour, so it enters only through Δ_M. OPEN.
D12.derivation  8. Over HTTP the callback returns null in the routing state of the reply (dw.O5), so the throwing callback of core.O8 does not arise there.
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
D13.derivation  1. φ is dw.A16. prod.M4 shares EventBobBundle, Managed and Implements across microliths, so prod.M5 adds no index to φ.
D13.derivation  2. dw.O4 is ¬φ, so Obs ∪ {φ} ⊢ ⊥. φ alone and dw.O4 alone are each satisfiable, so the core is minimal.
D13.derivation  3. Finding: io.eventbob.dropwizard/docs/architecture.md §1 and domain_spec.md §2 call EventBobBundle a Managed implementation. The code registers an anonymous Managed instance in run (dw.O4), and dw.T8 describes that instance.
```

## D14.a

```text
D14.a  [none]  no formula: "all local and remote capabilities are registered, the healthcheck is registered unconditionally"
D14.a.claim  The registration wording in the AC behind prod.G1 is mechanism, omitted from the Goal.
D14.a.premises  prod.G1, prod.M16
D14.a.delta  none
D14.a.verdict  N/A
D14.a.conformance  N/A
D14.a.delta_m  none
D14.a.evidence  none
D14.a.derivation  1. prod.G1.omits lists "are registered" and "is registered": the registry is mechanism.
D14.a.derivation  2. prod.G1 states availability (Serves) instead. prod.M16 bridges Serves to a registration with a started server.
D14.a.derivation  3. The wording stays in docs/business_use_cases.md. It is recorded as a finding, not fixed.
```

## D14.b

```text
D14.b  [none]  no formula: "the server begins accepting requests"
D14.b.claim  The server wording in the AC behind prod.G1 is mechanism, omitted from the Goal.
D14.b.premises  prod.G1, prod.M17
D14.b.delta  none
D14.b.verdict  N/A
D14.b.conformance  N/A
D14.b.delta_m  none
D14.b.evidence  none
D14.b.derivation  1. prod.G1.omits lists "the server": the server is mechanism.
D14.b.derivation  2. prod.G1 states AcceptsRequests instead. prod.M17 bridges it to a started server.
D14.b.derivation  3. The wording stays in docs/business_use_cases.md. It is recorded as a finding, not fixed.
```

## D14.c

```text
D14.c  [none]  no formula: "the conflict is detected before the router is built"
D14.c.claim  The detection wording in the AC behind prod.G3 is mechanism, omitted from the Goal.
D14.c.premises  prod.G3, dw.A1
D14.c.delta  none
D14.c.verdict  N/A
D14.c.conformance  N/A
D14.c.delta_m  none
D14.c.evidence  none
D14.c.derivation  1. prod.G3.omits lists "the conflict is detected before the router is built": detection and the router are mechanism.
D14.c.derivation  2. prod.G3 states Aborts only. The structure keeps the omitted content in dw.A1, under which the router is never built.
D14.c.derivation  3. The wording stays in docs/business_use_cases.md. It is recorded as a finding, not fixed.
```

## D17

```text
D17  [none]  no formula: "the Given of the AC behind prod.G1 excludes the misconfigurations of the ACs behind prod.G2, prod.G3 and prod.G5"
D17.claim  Business finding: the Given "handler sources are available" of the AC behind prod.G1 does not exclude the misconfigurations of the ACs behind prod.G2, prod.G3 and prod.G5.
D17.premises  prod.G1, prod.G2, prod.G3, prod.G5, prod.V28, prod.M14
D17.delta  none
D17.verdict  N/A
D17.conformance  N/A
D17.delta_m  none
D17.evidence  acc.O3, acc.O4, acc.O6
D17.derivation  1. prod.G1 promises that a microlith whose handler sources are available (prod.V28) serves the declared capabilities and accepts requests.
D17.derivation  2. The Givens of prod.G2, prod.G3 and prod.G5 each describe a microlith with an available handler source: a hosted capability that cannot be loaded or created, two sources that declare one name, or a supplied JAR that contributes no capability. Those ACs promise that startup aborts.
D17.derivation  3. Read literally, both promises apply to one such microlith. Under the bridges (prod.M14), D10.G1.HS1 and D10.G1.HS2 turn this into a countermodel to prod.G1.
D17.derivation  4. acc.O3, acc.O4 and acc.O6 observe runs with a misconfigured supplied JAR that abort without accepting requests, as the later ACs require.
D17.derivation  5. Finding for a future /manage: the Given of the first AC should exclude the misconfigurations of the other ACs. The finding concerns docs/business_use_cases.md, so Verdict and Conformance are N/A.
```

## D18

```text
D18  [none]  no formula: "the acceptance test cited for the AC behind prod.G3 exercises two handler sources"
D18.claim  Traceability finding: docs/business_use_cases.md cites an acceptance test for the AC behind prod.G3 that exercises a duplicate within one handler source.
D18.premises  prod.G3, prod.M15, prod.U4, dw.V7, dw.V20, dw.V22
D18.delta  none
D18.verdict  N/A
D18.conformance  N/A
D18.delta_m  none
D18.evidence  acc.O4, dw.O8; BootstrapMicrolithAcceptanceTest#duplicateCapability_abortsStartupWithoutAcceptingRequests (realized by DropwizardBootstrapMicrolithAcceptanceTest); EventBobBundleTest#shouldThrowOnDuplicateCapabilityAcrossJarAndRemote
D18.derivation  1. The AC behind prod.G3 speaks of two handler sources that declare one capability name (prod.M15).
D18.derivation  2. acc.O4 supplies two capabilities JAR paths, echo.jar and echo-copy.jar, that declare one name. Both belong to the one source jarSource (dw.V7, dw.V20), so DuplicateAcrossSources (dw.V22) fails and the run is no instance of prod.G3.
D18.derivation  3. Among the cited tests of the pilot modules, only EventBobBundleTest#shouldThrowOnDuplicateCapabilityAcrossJarAndRemote (dw.O8) supplies two handler sources: a capabilities JAR and a remote declaration. The cited Spring test lies outside the pilot (prod.U4).
D18.derivation  4. Finding: no cited acceptance test exercises a duplicate across two handler sources. The finding concerns the traceability in docs/business_use_cases.md, so Verdict and Conformance are N/A.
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
D19.derivation  5. Finding: no test of either host observes the loader close on an aborted startup.
```

## D20

```text
D20  [FOL]  ∀m,s,s'. SpringHosted(m) ∧ AbortAssembly[m](s,s') ∧ ¬(∃x. Supplied[m](x)) → LoaderClosed[m](s')
D20.claim  Parity: an aborted Spring-hosted startup with no supplied source also closes the capabilities JAR loader; a Dropwizard-hosted one leaves it untouched.
D20.premises  prod.M32, prod.M35, spring.T5, spring.A11, dw.T5, dw.V25, core.V37
D20.delta  none
D20.verdict  PROVEN
D20.conformance  CONFIRMED
D20.delta_m  none
D20.evidence  spring.O10, acc.O24; BootstrapMicrolithAcceptanceTest#noCapabilitiesSupplied_abortsStartupWithoutAcceptingRequests (realized by SpringBootstrapMicrolithAcceptanceTest)
D20.derivation  1. spring.T5.post, read at m under prod.M32, sets LoaderClosed(s') for every abort. T ⊢ φ. PROVEN.
D20.derivation  2. dw.T5.post keeps LoaderClosed when no source is supplied (dw.V25, core.V37): the dw no-source check runs before the loader exists.
D20.derivation  3. At Spring the router bean depends on the loader bean, so the loader bean exists when the no-source check fails (spring.T5.origin). By spring.A11 it holds no class loader, so Closed is unchanged at both hosts.
D20.derivation  4. Conformance: spring.O10 carries over to every Spring-hosted m and gives φ. CONFIRMED. acc.O24 shows such an abort at M_noCaps_sp.
D20.derivation  5. Finding: AbortAssembly is a pair with different content (prod.M35); the difference is confined to LoaderClosed.
```

## D21

```text
D21  [none]  no formula: "the Spring wiring configuration builds at most one router"
D21.claim  Parity: the single-use rule of the Dropwizard wiring configuration has no Spring twin.
D21.premises  prod.M8, prod.M36
D21.delta  none
D21.verdict  UNSOURCED
D21.conformance  N/A
D21.delta_m  none
D21.evidence  dw.O2, spring.O2
D21.derivation  1. io.eventbob.dropwizard/docs/architecture.md §2 states that the bundle is single-use. No dw Export symbol counts calls, so the rule has no formula in dw either.
D21.derivation  2. The Spring docs state no such rule, and no spring symbol counts calls of the router factory method. The claim is unsourced for Spring.
D21.derivation  3. dw.O2: a second eventBob call throws IllegalStateException. spring.O2: EventBobConfig has no guard, and the container calls the factory method once per context.
D21.derivation  4. Finding: one router per context holds at Spring by singleton scope, not by code; EventBobConfig does not reject a direct second call of eventBob. Conformance N/A.
```

## D22

```text
D22  [none]  no formula: "a failed startup raises the same failure at both hosts"
D22.claim  Parity: Spring wraps every loading failure, a duplicate included, in IllegalStateException("Handler loading failed:..."); Dropwizard rethrows the original failure.
D22.premises  prod.M35
D22.delta  none
D22.verdict  UNSOURCED
D22.conformance  N/A
D22.delta_m  none
D22.evidence  spring.O7, spring.O9, dw.O8, acc.O23; EventBobConfigTest#shouldThrowOnDuplicateCapabilityAcrossJarAndRemote, EventBobBundleTest#shouldThrowOnDuplicateCapabilityAcrossJarAndRemote
D22.derivation  1. No theory has a symbol for the failure type or message, and neither the dw nor the spring docs name the type of a loading failure.
D22.derivation  2. spring.O9: eventBob wraps every load failure; the "No capabilities supplied" failure stays unwrapped at both hosts.
D22.derivation  3. Both duplicate unit tests assert the message with hasMessageContaining, so each passes with either form (spring.O7, dw.O8).
D22.derivation  4. acc.O23: a Spring-hosted run still logs "Duplicate capability", the fragment the business tests check.
D22.derivation  5. Finding: an undocumented parity difference in the failure value; the log fragment the business tests read is unaffected. Conformance N/A.
```

## D23

```text
D23  [none]  no formula: "the host closes the HTTP client of the remote handler adapters on shutdown"
D23.claim  Parity: a Spring context close closes the HTTP client after the router; Dropwizard never closes it.
D23.premises  spring.T7, dw.T8
D23.delta  none
D23.verdict  UNSOURCED
D23.conformance  N/A
D23.delta_m  none
D23.evidence  spring.O11
D23.derivation  1. No theory names the HTTP client, and neither the dw nor the spring docs state its lifecycle.
D23.derivation  2. spring.O11: the httpClient bean declares no destroyMethod, so the container infers HttpClient#close and calls it after the EventBob bean that depends on it.
D23.derivation  3. EventBobBundle#run creates the HTTP client and closes it nowhere.
D23.derivation  4. spring.T7 and dw.T8 agree on the router and loader order; the client close follows the router close, so in-flight remote calls end first.
D23.derivation  5. Finding: an undocumented parity difference at shutdown, outside the signature. Conformance N/A.
```

## D24

```text
D24  [none]  no formula: "the Spring wiring configuration implements a framework lifecycle contract"
D24.claim  Parity: dw.A16, the wiring configuration type implements Managed, has no Spring twin; Spring orders shutdown by bean dependency.
D24.premises  dw.A16, prod.M36, spring.A12, spring.T7
D24.delta  none
D24.verdict  UNSOURCED
D24.conformance  N/A
D24.delta_m  none
D24.evidence  dw.O4, spring.O8; EventBobConfigTest#contextClose_closesEventBobBeforeTheCapabilitiesJarLoader
D24.derivation  1. dw.A16 states that EventBobBundle implements Managed; dw.O4 shows that run registers an anonymous Managed instance instead.
D24.derivation  2. The Spring docs name no lifecycle type for the wiring configuration, so a Spring analogue of dw.A16 is unsourced; prod.M36 lists Type, EventBobBundle, Managed and Implements without a twin.
D24.derivation  3. The order dw.A16 serves is stated at Spring by spring.A12 and spring.T7: the router bean depends on the loader bean, so the context close destroys the router first.
D24.derivation  4. spring.O8 observes that order in a context close.
D24.derivation  5. Finding: the Spring spec states the mechanism, a bean dependency, where the dw spec states a type contract that its code does not meet. Conformance N/A.
```

## D25

```text
D25  [FOL]  ∀m. SpringHosted(m) → (SourcesAvailable(m) ↔ ∃x. Supplied[m](x))
D25.claim  Parity: at a Spring-hosted microlith, the handler sources are available exactly when one is supplied, as prod.M14 states for a Dropwizard-hosted one.
D25.premises  prod.M39, prod.M14, prod.V13, prod.M7, prod.M35, dw.V21, spring.V16
D25.delta  none
D25.verdict  PROVEN
D25.conformance  CONFIRMED
D25.delta_m  none
D25.evidence  acc.O24
D25.derivation  1. φ is prod.M39. T ⊢ φ. PROVEN.
D25.derivation  2. prod.M39 and prod.M14 have one right-hand side, ∃x. Supplied[m](x), and one business reading; prod.V13 reads Supplied[m] in the theory of m's host.
D25.derivation  3. Conformance: translated through prod.M39, φ is valid, so Obs ⊢ φ. CONFIRMED. acc.O24, read at M_noCaps_sp under prod.M7, gives the instance ¬SourcesAvailable(M_noCaps_sp).
D25.derivation  4. dw.V21 and spring.V16 have one formula, but Supplied is a pair with different content (prod.M35). D28 records that difference.
```

## D26

```text
D26  [none]  no formula: "an aborted Spring-hosted startup never starts the server, and the server starts only with a built router"
D26.claim  Parity: the Spring module docs state no server start, so dw.A13, dw.A14 and dw.T6 have no Spring twin, and Serves, AcceptsRequests and Running are unbridged at a Spring-hosted microlith.
D26.premises  dw.A13, dw.A14, dw.T6, prod.M16, prod.M17, prod.M24, prod.M36, prod.M37
D26.delta  none
D26.verdict  UNSOURCED
D26.conformance  N/A
D26.delta_m  none
D26.evidence  acc.O20, acc.O21; BootstrapMicrolithAcceptanceTest#normalStartup_acceptsRequests, BootstrapMicrolithAcceptanceTest#capabilityCannotBeCreated_abortsStartupWithoutAcceptingRequests (realized by SpringBootstrapMicrolithAcceptanceTest)
D26.derivation  1. io.eventbob.spring/docs/domain_spec.md and architecture.md never state that a server starts; a failed startup is described only as a failed context refresh and a process exit.
D26.derivation  2. The spring theory therefore has no ServerStarted, and dw.A13, dw.A14 and dw.T6 have no twin (prod.M36).
D26.derivation  3. docs/architecture.md §4 states for every host that the server starts accepting requests, so the gap lies in the module docs.
D26.derivation  4. prod.M16, prod.M17 and prod.M24 need ServerStarted and keep DwHosted(m); prod.M37 lists Serves, AcceptsRequests and Running as unbridged at a Spring-hosted m.
D26.derivation  5. acc.O20 and acc.O21 carry the Tomcat server-started marker in their glosses only: present in a good run, absent in an aborted one.
D26.derivation  6. Finding: the Spring docs should state the server start; with a ServerStarted symbol the three bridges could take Hosted(m). Conformance N/A.
```

## D27

```text
D27  [FOL]  ∀m. SpringHosted(m) → (Starts(m) ↔ ∃s,s'. StepSpring[m](s,s') ∧ FreshStart(m,s))
D27.claim  Parity: a Spring-hosted microlith starts when a spring transition leaves a fresh state, as prod.M13 states for a Dropwizard-hosted one.
D27.premises  prod.M38, prod.M13, prod.M5, prod.A21, prod.V47, prod.V52, dw.A14, prod.M15, prod.M18, prod.M19, prod.M29, prod.M37, prod.M39, prod.G1, prod.G2, prod.G3, prod.G4, prod.G5, prod.G6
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
D27.derivation  6. prod.G4 and prod.G5 keep Exits (prod.M19) and AcceptsRequests (prod.M37) unbridged, and prod.G2 also CannotLoadOrCreate (prod.M29). prod.G1 keeps Serves and AcceptsRequests, and prod.G6 keeps Running (prod.M37); D26 records that gap.
D27.derivation  7. Finding: prod.M38 names no outcome. Deriving Aborts(m) at a Spring-hosted m needs a Spring analogue of Δ_term, with RouterBuilt in place of ServerStarted; no bridge states that startup terminates.
```

## D28

```text
D28  [none]  no formula: "a supplied handler source is the same configuration at both hosts"
D28.claim  Parity: "supplied handler source" has one business reading at both hosts, at least one handler source is supplied, but the configurations it denotes differ: Dropwizard counts a null or empty argument as not supplied, Spring an absent bean or an empty list.
D28.premises  prod.M14, prod.M39, prod.M35, dw.V21, spring.V16
D28.delta  none
D28.verdict  N/A
D28.conformance  N/A
D28.delta_m  none
D28.evidence  acc.O5, acc.O24; EventBobBundleTest#shouldAbortWhenBothSourcesAreNull, EventBobBundleTest#shouldAbortWhenBothSourcesAreEmpty, EventBobConfigTest#shouldAbortWhenBothSourcesAreNull, EventBobConfigTest#shouldAbortWhenBothSourcesAreEmpty
D28.derivation  1. prod.M14 and prod.M39 bridge SourcesAvailable(m) to ∃x. Supplied[m](x), with one gloss: at least one handler source is supplied.
D28.derivation  2. dw.V21 and spring.V16 have one formula over SuppliedJar and SuppliedRemote; prod.M35 lists Supplied as a pair with different content.
D28.derivation  3. The content lies in which configuration yields no SuppliedJar and no SuppliedRemote: a null or empty constructor argument at Dropwizard, an absent bean or an empty list at Spring. No symbol carries an argument or a bean.
D28.derivation  4. The unit tests of both hosts pass null for an absent source, which stands in for an absent bean only at Spring. acc.O5 and acc.O24 observe the no-source abort at each host.
D28.derivation  5. Finding: the business reading is the same; the configurations it denotes differ. Each module doc states its own rule, so the finding concerns the spec documents, not T or the code. Verdict and Conformance are N/A.
```
