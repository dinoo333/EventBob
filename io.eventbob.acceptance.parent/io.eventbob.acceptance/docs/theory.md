# io.eventbob.acceptance Theory

## 0. Identity

```text
acc.I1  artifactId = io.eventbob.acceptance
acc.I1.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance/pom.xml <artifactId>
acc.I2  packaging = jar
acc.I2.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance/pom.xml <packaging>
acc.I3  kind = acceptance verification module
acc.I3.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance/pom.xml <description>
```

## 1. Imports

```text
acc.U1  core: io.eventbob.core/docs/theory.md, Export core.X1–core.X18 [test-scope, evidence-only]
acc.U1.gloss  acc reaches core only through test-scope dependencies on Dropwizard microliths, which depend on io.eventbob.dropwizard, which depends on io.eventbob.core; acc uses core symbols as evidence only.
acc.U1.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance/pom.xml <dependency> io.eventbob.example.microlith.dw.echo and io.eventbob.acceptance.broken.dw, test scope
acc.U2  dw: io.eventbob.dropwizard/docs/theory.md, Export dw.X1–dw.X20, dw.X23 and dw.X24 [test-scope, evidence-only]
acc.U2.gloss  acc reaches dw only through test-scope dependencies on Dropwizard microliths (io.eventbob.acceptance.parent/io.eventbob.acceptance/pom.xml); the alternatives dw.X21 and dw.X22 are not imported, and no acc Observation depends on them.
acc.U2.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance/pom.xml <dependency> io.eventbob.example.microlith.dw.echo and io.eventbob.acceptance.broken.dw, test scope
```

## 2. Signature

```text
acc.V1  const M_boot : Mod(core ∪ dw)
acc.V1.gloss  the run of the good Dropwizard echo microlith in normalStartup_acceptsRequests; each acc constant names one run, a structure for the imported signature, and acc.O<n> states M ⊨ φ about it
acc.V1.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/DropwizardBootstrapMicrolithAcceptanceTest.java "return Images.dwEcho();"; io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/BootstrapMicrolithAcceptanceTest.java "new GenericContainer<>(goodImage())"
acc.V2  const M_capFail : Mod(core ∪ dw)
acc.V2.gloss  the run of the broken Dropwizard echo microlith hosting a capability that cannot be created
acc.V2.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/DropwizardBootstrapMicrolithAcceptanceTest.java "return Images.dwEchoBroken();"; io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/BootstrapMicrolithAcceptanceTest.java "BrokenMode.CAPABILITY_FAILURE"
acc.V3  const M_unloadable : Mod(core ∪ dw)
acc.V3.gloss  the run of the broken Dropwizard echo microlith hosting a capability class that cannot be loaded
acc.V3.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/DropwizardBootstrapMicrolithAcceptanceTest.java "return Images.dwEchoBroken();"; io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/BootstrapMicrolithAcceptanceTest.java "BrokenMode.CAPABILITY_UNLOADABLE"
acc.V4  const M_dup : Mod(core ∪ dw)
acc.V4.gloss  the run of the broken Dropwizard echo microlith given two capabilities JARs that declare the same capability
acc.V4.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/DropwizardBootstrapMicrolithAcceptanceTest.java "return Images.dwEchoBroken();"; io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/BootstrapMicrolithAcceptanceTest.java "BrokenMode.DUPLICATE_CAPABILITY"
acc.V5  const M_noCaps : Mod(core ∪ dw)
acc.V5.gloss  the run of the broken Dropwizard echo microlith given no capabilities JAR and no remote capability
acc.V5.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/DropwizardBootstrapMicrolithAcceptanceTest.java "return Images.dwEchoBroken();"; io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/BootstrapMicrolithAcceptanceTest.java "BrokenMode.NO_CAPABILITIES"
acc.V6  const M_emptyJar : Mod(core ∪ dw)
acc.V6.gloss  the run of the broken Dropwizard echo microlith given a capabilities JAR that contributes no capability
acc.V6.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/DropwizardBootstrapMicrolithAcceptanceTest.java "return Images.dwEchoBroken();"; io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/BootstrapMicrolithAcceptanceTest.java "BrokenMode.EMPTY_JAR"
acc.V7  const M_health : Mod(core ∪ dw)
acc.V7.gloss  the run of the good Dropwizard echo microlith shared by the healthcheck tests
acc.V7.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/DropwizardHealthcheckAcceptanceTest.java "new GenericContainer<>(Images.dwEcho())"
acc.V8  const M_invert : Mod(core ∪ dw)
acc.V8.gloss  the run of the good Dropwizard echo microlith shared by the invert tests
acc.V8.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/DropwizardInvertCapabilityAcceptanceTest.java "new GenericContainer<>(Images.dwEcho())"
acc.V9  const M_echoUpper : Mod(core ∪ dw)
acc.V9.gloss  the run of the Dropwizard echo microlith beside the real Dropwizard upper microlith, shared by the echo tests
acc.V9.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/DropwizardEchoCapabilityAcceptanceTest.java "new GenericContainer<>(Images.dwEchoAndUpper())"
acc.V10  const M_decoy404 : Mod(core ∪ dw)
acc.V10.gloss  the run of the Dropwizard echo microlith beside a decoy upper application that answers HTTP 404
acc.V10.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/DropwizardRemoteCapabilityFailureAcceptanceTest.java "return Images.dwEchoAndDecoyUpper();"; io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/RemoteCapabilityFailureAcceptanceTest.java "DecoyUpperApplication.MODE_FIXED_404"
acc.V11  const M_decoy500 : Mod(core ∪ dw)
acc.V11.gloss  the run of the Dropwizard echo microlith beside a decoy upper application that answers HTTP 500
acc.V11.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/DropwizardRemoteCapabilityFailureAcceptanceTest.java "return Images.dwEchoAndDecoyUpper();"; io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/RemoteCapabilityFailureAcceptanceTest.java "DecoyUpperApplication.MODE_FIXED_500"
acc.V12  const M_decoyUnreachable : Mod(core ∪ dw)
acc.V12.gloss  the run of the Dropwizard echo microlith beside a decoy upper application whose port is never opened
acc.V12.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/DropwizardRemoteCapabilityFailureAcceptanceTest.java "return Images.dwEchoAndDecoyUpper();"; io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/RemoteCapabilityFailureAcceptanceTest.java "DecoyUpperApplication.MODE_UNREACHABLE"
acc.V13  const M_decoyDelayed : Mod(core ∪ dw)
acc.V13.gloss  the run of the Dropwizard echo microlith beside a decoy upper application that answers after more than 1000 ms
acc.V13.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/DropwizardRemoteCapabilityFailureAcceptanceTest.java "return Images.dwEchoAndDecoyUpper();"; io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/RemoteCapabilityFailureAcceptanceTest.java "DecoyUpperApplication.MODE_DELAYED_PAST_1000MS"
acc.V14  const M_stop : Mod(core ∪ dw)
acc.V14.gloss  the run of the good Dropwizard echo microlith that receives a stop signal while idle
acc.V14.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/DropwizardShutDownMicrolithAcceptanceTest.java "return Images.dwEcho();"; io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/ShutDownMicrolithAcceptanceTest.java "new GenericContainer<>(goodImage())"
acc.V15  const M_slow : Mod(core ∪ dw)
acc.V15.gloss  the run of the broken Dropwizard echo microlith hosting the slow capability, stopped while a request is in flight
acc.V15.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/DropwizardShutDownMicrolithAcceptanceTest.java "return Images.dwEchoBroken();"; io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/ShutDownMicrolithAcceptanceTest.java "BrokenMode.SLOW"
```

## 3. Axioms

```text
acc.A0  none: acc states no axiom over the imported signature; its only axiom is the transition-closure axiom acc.A1 (§4)
```

## 4. Transformations

```text
acc.T0  none: acc defines no Transformation
acc.A1  [FOL][closed-world]  ∀s,s'. StepAcc(s,s') ↔ ⊥
acc.A1.gloss  StepAcc, the transition relation of acc, is empty; it is distinct from core Step and StepDw, which core.A25 and dw.A19 fix within each run.
acc.A1.origin  acc.T0: acc has no use case of its own; io.eventbob.acceptance.parent/io.eventbob.acceptance/pom.xml <description> "Test-only module: no production (src/main) sources"
```

## 5. Observations

[ground] fixes its states as constants; it may quantify over any sort except State. [∀ code-read] starts with ∀.

```text
acc.O1  [ground]  M_boot ⊨ ∃s,e,r. ServerStarted(s) ∧ target(e) = healthcheck ∧ HttpReplied(s,e,r) ∧ ¬ErrorEnvelope(e,r)
acc.O1.subject  BootstrapMicrolithAcceptanceTest#normalStartup_acceptsRequests
acc.O1.file  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/BootstrapMicrolithAcceptanceTest.java
acc.O1.token  assertThat(logsEventuallyContain(container, serverStartedMarker())).isTrue();
acc.O1.check  test BootstrapMicrolithAcceptanceTest#normalStartup_acceptsRequests
acc.O1.gloss  The Dropwizard run is realized by DropwizardBootstrapMicrolithAcceptanceTest; a healthcheck event gets status 200 with payload true, and the log holds the server-started marker.
acc.O2  [ground]  M_capFail ⊨ ∃s. Aborted(s) ∧ AssemblyAborted(s) ∧ ¬∃t. ServerStarted(t)
acc.O2.subject  BootstrapMicrolithAcceptanceTest#capabilityCannotBeCreated_abortsStartupWithoutAcceptingRequests
acc.O2.file  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/BootstrapMicrolithAcceptanceTest.java
acc.O2.token  assertAbortsStartup(BrokenMode.CAPABILITY_FAILURE,
acc.O2.check  test BootstrapMicrolithAcceptanceTest#capabilityCannotBeCreated_abortsStartupWithoutAcceptingRequests
acc.O2.gloss  The Dropwizard run is realized by DropwizardBootstrapMicrolithAcceptanceTest; the process exits non-zero, its log names "Cannot create capability class", and never holds the server-started marker.
acc.O3  [ground]  M_unloadable ⊨ InvalidJars ∧ ∃s. Aborted(s) ∧ AssemblyAborted(s) ∧ ¬∃t. ServerStarted(t)
acc.O3.subject  BootstrapMicrolithAcceptanceTest#capabilityCannotBeLoaded_abortsStartupWithoutAcceptingRequests
acc.O3.file  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/BootstrapMicrolithAcceptanceTest.java
acc.O3.token  assertAbortsStartup(BrokenMode.CAPABILITY_UNLOADABLE,
acc.O3.check  test BootstrapMicrolithAcceptanceTest#capabilityCannotBeLoaded_abortsStartupWithoutAcceptingRequests
acc.O3.gloss  The Dropwizard run is realized by DropwizardBootstrapMicrolithAcceptanceTest; the process exits non-zero, its log names "Cannot load capability class" and NoClassDefFoundError, and never holds the server-started marker.
acc.O4  [ground]  M_dup ⊨ (∃c1,c2,j1,j2,n. SuppliedJar(j1) ∧ SuppliedJar(j2) ∧ j1 ≠ j2 ∧ InJar(c1,j1) ∧ InJar(c2,j2) ∧ Declares(c1,n) ∧ Declares(c2,n)) ∧ ∃s. Aborted(s) ∧ AssemblyAborted(s) ∧ ¬∃t. ServerStarted(t)
acc.O4.subject  BootstrapMicrolithAcceptanceTest#duplicateCapability_abortsStartupWithoutAcceptingRequests
acc.O4.file  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/BootstrapMicrolithAcceptanceTest.java
acc.O4.token  assertAbortsStartup(BrokenMode.DUPLICATE_CAPABILITY, "Duplicate capability",
acc.O4.check  test BootstrapMicrolithAcceptanceTest#duplicateCapability_abortsStartupWithoutAcceptingRequests
acc.O4.gloss  The Dropwizard run is realized by DropwizardBootstrapMicrolithAcceptanceTest; echo.jar and echo-copy.jar are copies of one capabilities JAR; the process exits non-zero, its log names "Duplicate capability" and echo-copy.jar, and no request is accepted.
acc.O5  [ground]  M_noCaps ⊨ ¬(∃x. Supplied(x)) ∧ ∃s. AssemblyAborted(s) ∧ ¬∃t. ServerStarted(t)
acc.O5.subject  BootstrapMicrolithAcceptanceTest#noCapabilitiesSupplied_abortsStartupWithoutAcceptingRequests
acc.O5.file  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/BootstrapMicrolithAcceptanceTest.java
acc.O5.token  assertAbortsStartup(BrokenMode.NO_CAPABILITIES,
acc.O5.check  test BootstrapMicrolithAcceptanceTest#noCapabilitiesSupplied_abortsStartupWithoutAcceptingRequests
acc.O5.gloss  The Dropwizard run is realized by DropwizardBootstrapMicrolithAcceptanceTest; the process exits non-zero, its log names "No capabilities supplied", and no request is accepted.
acc.O6  [ground]  M_emptyJar ⊨ (∃j. SuppliedJar(j) ∧ ¬∃c. InJar(c,j) ∧ ¬Skipped(c)) ∧ ∃s. Aborted(s) ∧ AssemblyAborted(s) ∧ ¬∃t. ServerStarted(t)
acc.O6.subject  BootstrapMicrolithAcceptanceTest#capabilitiesJarContributesNoCapability_abortsStartupWithoutAcceptingRequests
acc.O6.file  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/BootstrapMicrolithAcceptanceTest.java
acc.O6.token  assertAbortsStartup(BrokenMode.EMPTY_JAR,
acc.O6.check  test BootstrapMicrolithAcceptanceTest#capabilitiesJarContributesNoCapability_abortsStartupWithoutAcceptingRequests
acc.O6.gloss  The Dropwizard run is realized by DropwizardBootstrapMicrolithAcceptanceTest; the process exits non-zero, its log names "Capabilities JAR contributes no capability" and empty.jar, and no request is accepted.
acc.O7  [ground]  M_health ⊨ ∃s,e,r. target(e) = healthcheck ∧ HttpReplied(s,e,r) ∧ ¬ErrorEnvelope(e,r)
acc.O7.subject  HealthcheckAcceptanceTest#omittedPayload_returnsTruePayload
acc.O7.file  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/HealthcheckAcceptanceTest.java
acc.O7.token  "source", "monitoring-system",
acc.O7.check  test HealthcheckAcceptanceTest#omittedPayload_returnsTruePayload
acc.O7.gloss  The Dropwizard run is realized by DropwizardHealthcheckAcceptanceTest; a healthcheck event without a payload gets status 200 with payload true.
acc.O8  [ground]  M_health ⊨ ∃s,e,r. target(e) = healthcheck ∧ HttpReplied(s,e,r) ∧ ¬ErrorEnvelope(e,r)
acc.O8.subject  HealthcheckAcceptanceTest#explicitNullPayload_returnsTruePayload
acc.O8.file  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/HealthcheckAcceptanceTest.java
acc.O8.token  request.put("payload", null);
acc.O8.check  test HealthcheckAcceptanceTest#explicitNullPayload_returnsTruePayload
acc.O8.gloss  The Dropwizard run is realized by DropwizardHealthcheckAcceptanceTest; a healthcheck event with an explicit null payload gets status 200 with payload true.
acc.O9  [ground]  M_invert ⊨ ∃s,t,e,r. Routes(t,e,r) ∧ ¬Fails(t,e) ∧ HttpReplied(s,e,r) ∧ ¬ErrorEnvelope(e,r)
acc.O9.subject  InvertCapabilityAcceptanceTest#knownCapability_returnsReversedPayload
acc.O9.file  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/InvertCapabilityAcceptanceTest.java
acc.O9.token  assertThat(response.body().get("payload")).isEqualTo("olleh");
acc.O9.check  test InvertCapabilityAcceptanceTest#knownCapability_returnsReversedPayload
acc.O9.gloss  The Dropwizard run is realized by DropwizardInvertCapabilityAcceptanceTest; an invert event with payload "hello" gets status 200 with payload "olleh".
acc.O10  [ground]  M_invert ⊨ ∃s,t,e,r. Miss(t,e) ∧ Routes(t,e,r) ∧ ErrorEnvelope(e,r) ∧ HttpReplied(s,e,r)
acc.O10.subject  InvertCapabilityAcceptanceTest#unknownCapability_returnsErrorEvent
acc.O10.file  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/InvertCapabilityAcceptanceTest.java
acc.O10.token  "target", "does-not-exist");
acc.O10.check  test InvertCapabilityAcceptanceTest#unknownCapability_returnsErrorEvent
acc.O10.gloss  The Dropwizard run is realized by DropwizardInvertCapabilityAcceptanceTest; an event targeting "does-not-exist" gets status 200 with an error payload naming HandlerNotFoundException.
acc.O11  [ground]  M_invert ⊨ ∃s,t,e,r. ¬Miss(t,e) ∧ Fails(t,e) ∧ Routes(t,e,r) ∧ ErrorEnvelope(e,r) ∧ HttpReplied(s,e,r)
acc.O11.subject  InvertCapabilityAcceptanceTest#handlerFailure_returnsErrorEvent
acc.O11.file  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/InvertCapabilityAcceptanceTest.java
acc.O11.token  request.put("payload", 12345);
acc.O11.check  test InvertCapabilityAcceptanceTest#handlerFailure_returnsErrorEvent
acc.O11.gloss  The Dropwizard run is realized by DropwizardInvertCapabilityAcceptanceTest; an invert event with a numeric payload gets status 200 with an error payload naming ClassCastException.
acc.O12  [ground]  M_echoUpper ⊨ ∃s,t,u,e,e2,r,r2,rc. SuppliedRemote(rc) ∧ target(e2) = remoteName(rc) ∧ Delegate(t,u,e,e2,r2) ∧ ¬ErrorEnvelope(e2,r2) ∧ HttpReplied(s,e,r) ∧ ¬ErrorEnvelope(e,r)
acc.O12.subject  EchoCapabilityAcceptanceTest#forwardsToRemoteUpperCapability_upperCasesPayload
acc.O12.file  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/EchoCapabilityAcceptanceTest.java
acc.O12.token  .contains("HELLO");
acc.O12.check  test EchoCapabilityAcceptanceTest#forwardsToRemoteUpperCapability_upperCasesPayload
acc.O12.gloss  The Dropwizard run is realized by DropwizardEchoCapabilityAcceptanceTest; an echo event with payload "Hello" gets status 200 whose payload holds "HELLO", the result of the remote upper capability.
acc.O13  [ground]  M_echoUpper ⊨ ∃s,t,u,e,e2,r,r2,h. Bound(t,target(e2),h) ∧ Delegate(t,u,e,e2,r2) ∧ ¬ErrorEnvelope(e2,r2) ∧ HttpReplied(s,e,r) ∧ ¬ErrorEnvelope(e,r)
acc.O13.subject  EchoCapabilityAcceptanceTest#dispatchesToLocalLowerCapability_lowerCasesPayload
acc.O13.file  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/EchoCapabilityAcceptanceTest.java
acc.O13.token  .contains("hello");
acc.O13.check  test EchoCapabilityAcceptanceTest#dispatchesToLocalLowerCapability_lowerCasesPayload
acc.O13.gloss  The Dropwizard run is realized by DropwizardEchoCapabilityAcceptanceTest; an echo event with payload "Hello" gets status 200 whose payload holds "hello", the result of the local lower capability.
acc.O14  [ground]  M_decoy404 ⊨ ∃s,t1,u1,t2,u2,e,e1,e2,r,r1,r2,h,rc. Bound(t1,target(e1),h) ∧ Delegate(t1,u1,e,e1,r1) ∧ ¬ErrorEnvelope(e1,r1) ∧ SuppliedRemote(rc) ∧ target(e2) = remoteName(rc) ∧ Delegate(t2,u2,e,e2,r2) ∧ Fails(t2,e2) ∧ ErrorEnvelope(e2,r2) ∧ HttpReplied(s,e,r) ∧ ¬ErrorEnvelope(e,r)
acc.O14.subject  RemoteCapabilityFailureAcceptanceTest#remoteReturnsHttpError404_lowerSucceedsAndUpperCarriesErrorFragment
acc.O14.file  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/RemoteCapabilityFailureAcceptanceTest.java
acc.O14.token  assertPartialErrorResponse(DecoyUpperApplication.MODE_FIXED_404);
acc.O14.check  test RemoteCapabilityFailureAcceptanceTest#remoteReturnsHttpError404_lowerSucceedsAndUpperCarriesErrorFragment
acc.O14.gloss  The Dropwizard run is realized by DropwizardRemoteCapabilityFailureAcceptanceTest; the reply has status 200, and its payload holds the lower result "hello" and the errorType and errorMessage fields of the upper error envelope.
acc.O15  [ground]  M_decoy500 ⊨ ∃s,t1,u1,t2,u2,e,e1,e2,r,r1,r2,h,rc. Bound(t1,target(e1),h) ∧ Delegate(t1,u1,e,e1,r1) ∧ ¬ErrorEnvelope(e1,r1) ∧ SuppliedRemote(rc) ∧ target(e2) = remoteName(rc) ∧ Delegate(t2,u2,e,e2,r2) ∧ Fails(t2,e2) ∧ ErrorEnvelope(e2,r2) ∧ HttpReplied(s,e,r) ∧ ¬ErrorEnvelope(e,r)
acc.O15.subject  RemoteCapabilityFailureAcceptanceTest#remoteReturnsHttpError500_lowerSucceedsAndUpperCarriesErrorFragment
acc.O15.file  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/RemoteCapabilityFailureAcceptanceTest.java
acc.O15.token  assertPartialErrorResponse(DecoyUpperApplication.MODE_FIXED_500);
acc.O15.check  test RemoteCapabilityFailureAcceptanceTest#remoteReturnsHttpError500_lowerSucceedsAndUpperCarriesErrorFragment
acc.O15.gloss  The Dropwizard run is realized by DropwizardRemoteCapabilityFailureAcceptanceTest; the reply has status 200, and its payload holds the lower result "hello" and the errorType and errorMessage fields of the upper error envelope.
acc.O16  [ground]  M_decoyUnreachable ⊨ ∃s,t1,u1,t2,u2,e,e1,e2,r,r1,r2,h,rc. Bound(t1,target(e1),h) ∧ Delegate(t1,u1,e,e1,r1) ∧ ¬ErrorEnvelope(e1,r1) ∧ SuppliedRemote(rc) ∧ target(e2) = remoteName(rc) ∧ Delegate(t2,u2,e,e2,r2) ∧ Fails(t2,e2) ∧ ErrorEnvelope(e2,r2) ∧ HttpReplied(s,e,r) ∧ ¬ErrorEnvelope(e,r)
acc.O16.subject  RemoteCapabilityFailureAcceptanceTest#remoteUnreachable_lowerSucceedsAndUpperCarriesErrorFragment
acc.O16.file  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/RemoteCapabilityFailureAcceptanceTest.java
acc.O16.token  assertPartialErrorResponse(DecoyUpperApplication.MODE_UNREACHABLE);
acc.O16.check  test RemoteCapabilityFailureAcceptanceTest#remoteUnreachable_lowerSucceedsAndUpperCarriesErrorFragment
acc.O16.gloss  The Dropwizard run is realized by DropwizardRemoteCapabilityFailureAcceptanceTest; the reply has status 200, and its payload holds the lower result "hello" and the errorType and errorMessage fields of the upper error envelope.
acc.O17  [ground]  M_decoyDelayed ⊨ ∃s,t,e,r. Fails(t,e) ∧ Routes(t,e,r) ∧ ErrorEnvelope(e,r) ∧ HttpReplied(s,e,r)
acc.O17.subject  RemoteCapabilityFailureAcceptanceTest#syncDispatchTimeoutExpires_wholeResponseIsErrorShaped
acc.O17.file  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/RemoteCapabilityFailureAcceptanceTest.java
acc.O17.token  .contains("Timeout waiting for response");
acc.O17.check  test RemoteCapabilityFailureAcceptanceTest#syncDispatchTimeoutExpires_wholeResponseIsErrorShaped
acc.O17.gloss  The Dropwizard run is realized by DropwizardRemoteCapabilityFailureAcceptanceTest; the reply has status 200 and its whole payload is an error naming "Timeout waiting for response" and CompletionException.
acc.O18  [ground]  M_stop ⊨ ∃s. ServerStarted(s)
acc.O18.subject  ShutDownMicrolithAcceptanceTest#stopSignal_shutsDownCleanly
acc.O18.file  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/ShutDownMicrolithAcceptanceTest.java
acc.O18.token  sendStopSignal(container);
acc.O18.check  test ShutDownMicrolithAcceptanceTest#stopSignal_shutsDownCleanly
acc.O18.gloss  The Dropwizard run is realized by DropwizardShutDownMicrolithAcceptanceTest; the server answers before the stop signal; after it the process stops within the stop timeout without being killed, which no symbol carries.
acc.O19  [ground]  M_slow ⊨ ∃s1,s2,e,r. InFlight(s1,e) ∧ HttpReplied(s2,e,r) ∧ ¬ErrorEnvelope(e,r)
acc.O19.subject  ShutDownMicrolithAcceptanceTest#inFlightWork_completesWithinShutdownGracePeriod
acc.O19.file  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/ShutDownMicrolithAcceptanceTest.java
acc.O19.token  assertThat(inFlight).isNotDone();
acc.O19.check  test ShutDownMicrolithAcceptanceTest#inFlightWork_completesWithinShutdownGracePeriod
acc.O19.gloss  The Dropwizard run is realized by DropwizardShutDownMicrolithAcceptanceTest; a request to the slow capability is in flight when the stop signal arrives; its reply arrives with status 200 and the slow payload, and the process stops within the stop timeout without being killed, which no symbol carries.
```

## 6. Export

```text
acc.X1  consts M_boot, M_capFail, M_unloadable, M_dup, M_noCaps, M_emptyJar, M_health, M_invert, M_echoUpper, M_decoy404, M_decoy500, M_decoyUnreachable, M_decoyDelayed, M_stop, M_slow
```

## 7. Mappings

```text
acc.M0  none: acc uses the core and dw symbols of acc.U1 and acc.U2 under their own names
```

## 8. Scenarios

```text
acc.S0  none: acc composes no Transformation
```
