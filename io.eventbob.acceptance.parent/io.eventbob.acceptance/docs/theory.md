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
acc.U1.gloss  acc reaches core only through test-scope dependencies on Dropwizard and Spring microliths, which depend on io.eventbob.dropwizard or io.eventbob.spring, which depend on io.eventbob.core; acc uses core symbols as evidence only.
acc.U1.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance/pom.xml <dependency> io.eventbob.example.microlith.dw.echo, io.eventbob.example.microlith.dw.upper, io.eventbob.acceptance.broken.dw, io.eventbob.example.microlith.spring.echo, io.eventbob.example.microlith.spring.upper and io.eventbob.acceptance.broken.spring, test scope

acc.U2  dw: io.eventbob.dropwizard/docs/theory.md, Export dw.X1–dw.X20, dw.X23 and dw.X24 [test-scope, evidence-only]
acc.U2.gloss  acc reaches dw only through test-scope dependencies on Dropwizard microliths (io.eventbob.acceptance.parent/io.eventbob.acceptance/pom.xml); the alternatives dw.X21 and dw.X22 are not imported, and no acc Observation depends on them.
acc.U2.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance/pom.xml <dependency> io.eventbob.example.microlith.dw.echo, io.eventbob.example.microlith.dw.upper and io.eventbob.acceptance.broken.dw, test scope

acc.U3  spring: io.eventbob.spring/docs/theory.md, Export spring.X1–spring.X17, spring.X20 and spring.X21 [test-scope, evidence-only]
acc.U3.gloss  acc reaches spring only through test-scope dependencies on Spring microliths (io.eventbob.acceptance.parent/io.eventbob.acceptance/pom.xml); the alternatives spring.X18 and spring.X19 are not imported, and no acc Observation depends on them.
acc.U3.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance/pom.xml <dependency> io.eventbob.example.microlith.spring.echo, io.eventbob.example.microlith.spring.upper and io.eventbob.acceptance.broken.spring, test scope

acc.U4  brdw: io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.dw/docs/theory.md, Export brdw.X2 [test-scope, evidence-only]
acc.U4.gloss  acc names the JAR paths of the broken Dropwizard application only to state what its image copies there (acc.O39).
acc.U4.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance/pom.xml <dependency> io.eventbob.acceptance.broken.dw, test scope

acc.U5  brsp: io.eventbob.acceptance.parent/io.eventbob.acceptance.broken.spring/docs/theory.md, Export brsp.X2 [test-scope, evidence-only]
acc.U5.gloss  acc names the JAR paths of the broken Spring application only to state what its image copies there (acc.O40).
acc.U5.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance/pom.xml <dependency> io.eventbob.acceptance.broken.spring, test scope

acc.U6  caps: io.eventbob.acceptance.parent/io.eventbob.acceptance.capabilities/docs/theory.md, Export caps.X1 [test-scope, evidence-only]
acc.U6.gloss  acc names the classifier JARs of io.eventbob.acceptance.capabilities only to state that the broken images copy them (acc.O39, acc.O40).
acc.U6.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance/pom.xml <dependency> io.eventbob.acceptance.capabilities, test scope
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
acc.V5.gloss  the run of the broken Dropwizard echo microlith given no JAR and no remote capability
acc.V5.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/DropwizardBootstrapMicrolithAcceptanceTest.java "return Images.dwEchoBroken();"; io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/BootstrapMicrolithAcceptanceTest.java "BrokenMode.NO_CAPABILITIES"

acc.V6  const M_emptyJar : Mod(core ∪ dw)
acc.V6.gloss  the run of the broken Dropwizard echo microlith given a JAR that contributes neither a capability nor an interceptor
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

acc.V16  const M_boot_sp : Mod(core ∪ spring)
acc.V16.gloss  the run of the good Spring echo microlith in normalStartup_acceptsRequests; each acc constant names one run, a structure for the imported signature, and acc.O<n> states M ⊨ φ about it
acc.V16.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/SpringBootstrapMicrolithAcceptanceTest.java "return Images.springEcho();"; io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/BootstrapMicrolithAcceptanceTest.java "new GenericContainer<>(goodImage())"

acc.V17  const M_capFail_sp : Mod(core ∪ spring)
acc.V17.gloss  the run of the broken Spring echo microlith hosting a capability that cannot be created
acc.V17.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/SpringBootstrapMicrolithAcceptanceTest.java "return Images.springEchoBroken();"; io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/BootstrapMicrolithAcceptanceTest.java "BrokenMode.CAPABILITY_FAILURE"

acc.V18  const M_unloadable_sp : Mod(core ∪ spring)
acc.V18.gloss  the run of the broken Spring echo microlith hosting a capability class that cannot be loaded
acc.V18.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/SpringBootstrapMicrolithAcceptanceTest.java "return Images.springEchoBroken();"; io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/BootstrapMicrolithAcceptanceTest.java "BrokenMode.CAPABILITY_UNLOADABLE"

acc.V19  const M_dup_sp : Mod(core ∪ spring)
acc.V19.gloss  the run of the broken Spring echo microlith given two capabilities JARs that declare the same capability
acc.V19.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/SpringBootstrapMicrolithAcceptanceTest.java "return Images.springEchoBroken();"; io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/BootstrapMicrolithAcceptanceTest.java "BrokenMode.DUPLICATE_CAPABILITY"

acc.V20  const M_noCaps_sp : Mod(core ∪ spring)
acc.V20.gloss  the run of the broken Spring echo microlith given no JAR and no remote capability
acc.V20.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/SpringBootstrapMicrolithAcceptanceTest.java "return Images.springEchoBroken();"; io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/BootstrapMicrolithAcceptanceTest.java "BrokenMode.NO_CAPABILITIES"

acc.V21  const M_emptyJar_sp : Mod(core ∪ spring)
acc.V21.gloss  the run of the broken Spring echo microlith given a JAR that contributes neither a capability nor an interceptor
acc.V21.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/SpringBootstrapMicrolithAcceptanceTest.java "return Images.springEchoBroken();"; io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/BootstrapMicrolithAcceptanceTest.java "BrokenMode.EMPTY_JAR"

acc.V22  const M_health_sp : Mod(core ∪ spring)
acc.V22.gloss  the run of the good Spring echo microlith shared by the healthcheck tests
acc.V22.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/SpringHealthcheckAcceptanceTest.java "new GenericContainer<>(Images.springEcho())"

acc.V23  const M_invert_sp : Mod(core ∪ spring)
acc.V23.gloss  the run of the good Spring echo microlith shared by the invert tests
acc.V23.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/SpringInvertCapabilityAcceptanceTest.java "new GenericContainer<>(Images.springEcho())"

acc.V24  const M_echoUpper_sp : Mod(core ∪ spring)
acc.V24.gloss  the run of the Spring echo microlith beside the real Spring upper microlith, shared by the echo tests
acc.V24.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/SpringEchoCapabilityAcceptanceTest.java "new GenericContainer<>(Images.springEchoAndUpper())"

acc.V25  const M_decoy404_sp : Mod(core ∪ spring)
acc.V25.gloss  the run of the Spring echo microlith beside a decoy upper application that answers HTTP 404
acc.V25.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/SpringRemoteCapabilityFailureAcceptanceTest.java "return Images.springEchoAndDecoyUpper();"; io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/RemoteCapabilityFailureAcceptanceTest.java "DecoyUpperApplication.MODE_FIXED_404"

acc.V26  const M_decoy500_sp : Mod(core ∪ spring)
acc.V26.gloss  the run of the Spring echo microlith beside a decoy upper application that answers HTTP 500
acc.V26.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/SpringRemoteCapabilityFailureAcceptanceTest.java "return Images.springEchoAndDecoyUpper();"; io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/RemoteCapabilityFailureAcceptanceTest.java "DecoyUpperApplication.MODE_FIXED_500"

acc.V27  const M_decoyUnreachable_sp : Mod(core ∪ spring)
acc.V27.gloss  the run of the Spring echo microlith beside a decoy upper application whose port is never opened
acc.V27.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/SpringRemoteCapabilityFailureAcceptanceTest.java "return Images.springEchoAndDecoyUpper();"; io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/RemoteCapabilityFailureAcceptanceTest.java "DecoyUpperApplication.MODE_UNREACHABLE"

acc.V28  const M_decoyDelayed_sp : Mod(core ∪ spring)
acc.V28.gloss  the run of the Spring echo microlith beside a decoy upper application that answers after more than 1000 ms
acc.V28.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/SpringRemoteCapabilityFailureAcceptanceTest.java "return Images.springEchoAndDecoyUpper();"; io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/RemoteCapabilityFailureAcceptanceTest.java "DecoyUpperApplication.MODE_DELAYED_PAST_1000MS"

acc.V29  const M_stop_sp : Mod(core ∪ spring)
acc.V29.gloss  the run of the good Spring echo microlith that receives a stop signal while idle
acc.V29.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/SpringShutDownMicrolithAcceptanceTest.java "return Images.springEcho();"; io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/ShutDownMicrolithAcceptanceTest.java "new GenericContainer<>(goodImage())"

acc.V30  const M_slow_sp : Mod(core ∪ spring)
acc.V30.gloss  the run of the broken Spring echo microlith hosting the slow capability, stopped while a request is in flight
acc.V30.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/SpringShutDownMicrolithAcceptanceTest.java "return Images.springEchoBroken();"; io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/ShutDownMicrolithAcceptanceTest.java "BrokenMode.SLOW"

acc.V31  const M_intOnly : Mod(core ∪ dw)
acc.V31.gloss  the run of the broken Dropwizard echo microlith given only a JAR that contributes interceptors and no capability, and no remote capability
acc.V31.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/DropwizardBootstrapMicrolithAcceptanceTest.java "return Images.dwEchoBroken();"; io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/BootstrapMicrolithAcceptanceTest.java "BrokenMode.INTERCEPTORS_ONLY"

acc.V32  const M_intBeside : Mod(core ∪ dw)
acc.V32.gloss  the run of the broken Dropwizard echo microlith given the echo capabilities JAR and a JAR that contributes only interceptors, with no aspects configuration
acc.V32.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/DropwizardBootstrapMicrolithAcceptanceTest.java "return Images.dwEchoBroken();"; io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/BootstrapMicrolithAcceptanceTest.java "BrokenMode.INTERCEPTED_WITHOUT_ASPECTS"

acc.V33  const M_dupInt : Mod(core ∪ dw)
acc.V33.gloss  the run of the broken Dropwizard echo microlith given the echo capabilities JAR and two paths to one interceptors JAR, so two interceptors share each interceptor name
acc.V33.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/DropwizardBootstrapMicrolithAcceptanceTest.java "return Images.dwEchoBroken();"; io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/BootstrapMicrolithAcceptanceTest.java "BrokenMode.DUPLICATE_INTERCEPTOR"

acc.V34  const M_intFail : Mod(core ∪ dw)
acc.V34.gloss  the run of the broken Dropwizard echo microlith given the echo capabilities JAR and a JAR whose interceptor cannot be created
acc.V34.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/DropwizardBootstrapMicrolithAcceptanceTest.java "return Images.dwEchoBroken();"; io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/BootstrapMicrolithAcceptanceTest.java "BrokenMode.INTERCEPTOR_FAILURE"

acc.V35  const M_intUnloadable : Mod(core ∪ dw)
acc.V35.gloss  the run of the broken Dropwizard echo microlith given the echo capabilities JAR and a JAR whose interceptor class cannot be loaded
acc.V35.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/DropwizardBootstrapMicrolithAcceptanceTest.java "return Images.dwEchoBroken();"; io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/BootstrapMicrolithAcceptanceTest.java "BrokenMode.INTERCEPTOR_UNLOADABLE"

acc.V36  const M_intOnly_sp : Mod(core ∪ spring)
acc.V36.gloss  the run of the broken Spring echo microlith given only a JAR that contributes interceptors and no capability, and no remote capability
acc.V36.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/SpringBootstrapMicrolithAcceptanceTest.java "return Images.springEchoBroken();"; io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/BootstrapMicrolithAcceptanceTest.java "BrokenMode.INTERCEPTORS_ONLY"

acc.V37  const M_intBeside_sp : Mod(core ∪ spring)
acc.V37.gloss  the run of the broken Spring echo microlith given the echo capabilities JAR and a JAR that contributes only interceptors, with no aspects configuration
acc.V37.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/SpringBootstrapMicrolithAcceptanceTest.java "return Images.springEchoBroken();"; io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/BootstrapMicrolithAcceptanceTest.java "BrokenMode.INTERCEPTED_WITHOUT_ASPECTS"

acc.V38  const M_dupInt_sp : Mod(core ∪ spring)
acc.V38.gloss  the run of the broken Spring echo microlith given the echo capabilities JAR and two paths to one interceptors JAR, so two interceptors share each interceptor name
acc.V38.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/SpringBootstrapMicrolithAcceptanceTest.java "return Images.springEchoBroken();"; io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/BootstrapMicrolithAcceptanceTest.java "BrokenMode.DUPLICATE_INTERCEPTOR"

acc.V39  const M_intFail_sp : Mod(core ∪ spring)
acc.V39.gloss  the run of the broken Spring echo microlith given the echo capabilities JAR and a JAR whose interceptor cannot be created
acc.V39.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/SpringBootstrapMicrolithAcceptanceTest.java "return Images.springEchoBroken();"; io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/BootstrapMicrolithAcceptanceTest.java "BrokenMode.INTERCEPTOR_FAILURE"

acc.V40  const M_intUnloadable_sp : Mod(core ∪ spring)
acc.V40.gloss  the run of the broken Spring echo microlith given the echo capabilities JAR and a JAR whose interceptor class cannot be loaded
acc.V40.origin  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/SpringBootstrapMicrolithAcceptanceTest.java "return Images.springEchoBroken();"; io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/BootstrapMicrolithAcceptanceTest.java "BrokenMode.INTERCEPTOR_UNLOADABLE"
```

## 3. Axioms

```text
acc.A0  none: acc states no axiom over the imported signature; its only axiom is the transition-closure axiom acc.A1 (§4)
```

## 4. Transformations

```text
acc.T0  none: acc defines no Transformation

acc.A1  [FOL][closed-world]  ∀s,s'. StepAcc(s,s') ↔ ⊥
acc.A1.gloss  StepAcc, the transition relation of acc, is empty; it is distinct from core Step, StepDw and StepSpring, which core.A25, dw.A19 and spring.A16 fix within each run.
acc.A1.origin  method: transition closure of a module without a use case of its own (acc.T0); io.eventbob.acceptance.parent/io.eventbob.acceptance/pom.xml <description> "Test-only module: no production (src/main) sources"
```

## 5. Observations

[ground] fixes its states as constants, such as s0, or binds them by ∃ inside a run fact M_k ⊨ φ; it never binds a state by ∀, and it uses ∃ only inside a run fact. [∀ code-read] starts with ∀.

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
acc.O6.gloss  The Dropwizard run is realized by DropwizardBootstrapMicrolithAcceptanceTest; the process exits non-zero, its log names "JAR contributes neither a capability nor an interceptor: /capabilities/empty.jar", and no request is accepted. caps.O9 and caps.O10 make every class of empty.jar skipped (core.V33).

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

acc.O20  [ground]  M_boot_sp ⊨ ∃s,e,r. target(e) = healthcheck ∧ HttpReplied(s,e,r) ∧ ¬ErrorEnvelope(e,r)
acc.O20.subject  BootstrapMicrolithAcceptanceTest#normalStartup_acceptsRequests
acc.O20.file  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/BootstrapMicrolithAcceptanceTest.java
acc.O20.token  assertThat(logsEventuallyContain(container, serverStartedMarker())).isTrue();
acc.O20.check  test BootstrapMicrolithAcceptanceTest#normalStartup_acceptsRequests
acc.O20.gloss  The Spring run is realized by SpringBootstrapMicrolithAcceptanceTest; a healthcheck event gets status 200 with payload true, and the log holds the server-started marker "Tomcat started on port".

acc.O21  [ground]  M_capFail_sp ⊨ ∃s. Aborted(s) ∧ AssemblyAborted(s)
acc.O21.subject  BootstrapMicrolithAcceptanceTest#capabilityCannotBeCreated_abortsStartupWithoutAcceptingRequests
acc.O21.file  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/BootstrapMicrolithAcceptanceTest.java
acc.O21.token  assertAbortsStartup(BrokenMode.CAPABILITY_FAILURE,
acc.O21.check  test BootstrapMicrolithAcceptanceTest#capabilityCannotBeCreated_abortsStartupWithoutAcceptingRequests
acc.O21.gloss  The Spring run is realized by SpringBootstrapMicrolithAcceptanceTest; the process exits non-zero, its log names "Cannot create capability class", and never holds the server-started marker "Tomcat started on port".

acc.O22  [ground]  M_unloadable_sp ⊨ InvalidJars ∧ ∃s. Aborted(s) ∧ AssemblyAborted(s)
acc.O22.subject  BootstrapMicrolithAcceptanceTest#capabilityCannotBeLoaded_abortsStartupWithoutAcceptingRequests
acc.O22.file  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/BootstrapMicrolithAcceptanceTest.java
acc.O22.token  assertAbortsStartup(BrokenMode.CAPABILITY_UNLOADABLE,
acc.O22.check  test BootstrapMicrolithAcceptanceTest#capabilityCannotBeLoaded_abortsStartupWithoutAcceptingRequests
acc.O22.gloss  The Spring run is realized by SpringBootstrapMicrolithAcceptanceTest; the process exits non-zero, its log names "Cannot load capability class" and NoClassDefFoundError, and never holds the server-started marker "Tomcat started on port".

acc.O23  [ground]  M_dup_sp ⊨ (∃c1,c2,j1,j2,n. SuppliedJar(j1) ∧ SuppliedJar(j2) ∧ j1 ≠ j2 ∧ InJar(c1,j1) ∧ InJar(c2,j2) ∧ Declares(c1,n) ∧ Declares(c2,n)) ∧ ∃s. Aborted(s) ∧ AssemblyAborted(s)
acc.O23.subject  BootstrapMicrolithAcceptanceTest#duplicateCapability_abortsStartupWithoutAcceptingRequests
acc.O23.file  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/BootstrapMicrolithAcceptanceTest.java
acc.O23.token  assertAbortsStartup(BrokenMode.DUPLICATE_CAPABILITY, "Duplicate capability",
acc.O23.check  test BootstrapMicrolithAcceptanceTest#duplicateCapability_abortsStartupWithoutAcceptingRequests
acc.O23.gloss  The Spring run is realized by SpringBootstrapMicrolithAcceptanceTest; echo.jar and echo-copy.jar are copies of one capabilities JAR; the process exits non-zero, its log names "Duplicate capability" and echo-copy.jar, and no request is accepted; the log never holds "Tomcat started on port".

acc.O24  [ground]  M_noCaps_sp ⊨ ¬(∃x. Supplied(x)) ∧ ∃s. AssemblyAborted(s)
acc.O24.subject  BootstrapMicrolithAcceptanceTest#noCapabilitiesSupplied_abortsStartupWithoutAcceptingRequests
acc.O24.file  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/BootstrapMicrolithAcceptanceTest.java
acc.O24.token  assertAbortsStartup(BrokenMode.NO_CAPABILITIES,
acc.O24.check  test BootstrapMicrolithAcceptanceTest#noCapabilitiesSupplied_abortsStartupWithoutAcceptingRequests
acc.O24.gloss  The Spring run is realized by SpringBootstrapMicrolithAcceptanceTest; the process exits non-zero, its log names "No capabilities supplied", and no request is accepted; the log never holds "Tomcat started on port".

acc.O25  [ground]  M_emptyJar_sp ⊨ (∃j. SuppliedJar(j) ∧ ¬∃c. InJar(c,j) ∧ ¬Skipped(c)) ∧ ∃s. Aborted(s) ∧ AssemblyAborted(s)
acc.O25.subject  BootstrapMicrolithAcceptanceTest#capabilitiesJarContributesNoCapability_abortsStartupWithoutAcceptingRequests
acc.O25.file  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/BootstrapMicrolithAcceptanceTest.java
acc.O25.token  assertAbortsStartup(BrokenMode.EMPTY_JAR,
acc.O25.check  test BootstrapMicrolithAcceptanceTest#capabilitiesJarContributesNoCapability_abortsStartupWithoutAcceptingRequests
acc.O25.gloss  The Spring run is realized by SpringBootstrapMicrolithAcceptanceTest; the process exits non-zero, its log names "JAR contributes neither a capability nor an interceptor: /capabilities/empty.jar", and no request is accepted; the log never holds "Tomcat started on port". caps.O9 and caps.O10 make every class of empty.jar skipped (core.V33).

acc.O26  [ground]  M_health_sp ⊨ ∃s,e,r. target(e) = healthcheck ∧ HttpReplied(s,e,r) ∧ ¬ErrorEnvelope(e,r)
acc.O26.subject  HealthcheckAcceptanceTest#omittedPayload_returnsTruePayload
acc.O26.file  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/HealthcheckAcceptanceTest.java
acc.O26.token  "source", "monitoring-system",
acc.O26.check  test HealthcheckAcceptanceTest#omittedPayload_returnsTruePayload
acc.O26.gloss  The Spring run is realized by SpringHealthcheckAcceptanceTest; a healthcheck event without a payload gets status 200 with payload true.

acc.O27  [ground]  M_health_sp ⊨ ∃s,e,r. target(e) = healthcheck ∧ HttpReplied(s,e,r) ∧ ¬ErrorEnvelope(e,r)
acc.O27.subject  HealthcheckAcceptanceTest#explicitNullPayload_returnsTruePayload
acc.O27.file  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/HealthcheckAcceptanceTest.java
acc.O27.token  request.put("payload", null);
acc.O27.check  test HealthcheckAcceptanceTest#explicitNullPayload_returnsTruePayload
acc.O27.gloss  The Spring run is realized by SpringHealthcheckAcceptanceTest; a healthcheck event with an explicit null payload gets status 200 with payload true.

acc.O28  [ground]  M_invert_sp ⊨ ∃s,t,e,r. Routes(t,e,r) ∧ ¬Fails(t,e) ∧ HttpReplied(s,e,r) ∧ ¬ErrorEnvelope(e,r)
acc.O28.subject  InvertCapabilityAcceptanceTest#knownCapability_returnsReversedPayload
acc.O28.file  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/InvertCapabilityAcceptanceTest.java
acc.O28.token  assertThat(response.body().get("payload")).isEqualTo("olleh");
acc.O28.check  test InvertCapabilityAcceptanceTest#knownCapability_returnsReversedPayload
acc.O28.gloss  The Spring run is realized by SpringInvertCapabilityAcceptanceTest; an invert event with payload "hello" gets status 200 with payload "olleh".

acc.O29  [ground]  M_invert_sp ⊨ ∃s,t,e,r. Miss(t,e) ∧ Routes(t,e,r) ∧ ErrorEnvelope(e,r) ∧ HttpReplied(s,e,r)
acc.O29.subject  InvertCapabilityAcceptanceTest#unknownCapability_returnsErrorEvent
acc.O29.file  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/InvertCapabilityAcceptanceTest.java
acc.O29.token  "target", "does-not-exist");
acc.O29.check  test InvertCapabilityAcceptanceTest#unknownCapability_returnsErrorEvent
acc.O29.gloss  The Spring run is realized by SpringInvertCapabilityAcceptanceTest; an event targeting "does-not-exist" gets status 200 with an error payload naming HandlerNotFoundException.

acc.O30  [ground]  M_invert_sp ⊨ ∃s,t,e,r. ¬Miss(t,e) ∧ Fails(t,e) ∧ Routes(t,e,r) ∧ ErrorEnvelope(e,r) ∧ HttpReplied(s,e,r)
acc.O30.subject  InvertCapabilityAcceptanceTest#handlerFailure_returnsErrorEvent
acc.O30.file  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/InvertCapabilityAcceptanceTest.java
acc.O30.token  request.put("payload", 12345);
acc.O30.check  test InvertCapabilityAcceptanceTest#handlerFailure_returnsErrorEvent
acc.O30.gloss  The Spring run is realized by SpringInvertCapabilityAcceptanceTest; an invert event with a numeric payload gets status 200 with an error payload naming ClassCastException.

acc.O31  [ground]  M_echoUpper_sp ⊨ ∃s,t,u,e,e2,r,r2,rc. SuppliedRemote(rc) ∧ target(e2) = remoteName(rc) ∧ Delegate(t,u,e,e2,r2) ∧ ¬ErrorEnvelope(e2,r2) ∧ HttpReplied(s,e,r) ∧ ¬ErrorEnvelope(e,r)
acc.O31.subject  EchoCapabilityAcceptanceTest#forwardsToRemoteUpperCapability_upperCasesPayload
acc.O31.file  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/EchoCapabilityAcceptanceTest.java
acc.O31.token  .contains("HELLO");
acc.O31.check  test EchoCapabilityAcceptanceTest#forwardsToRemoteUpperCapability_upperCasesPayload
acc.O31.gloss  The Spring run is realized by SpringEchoCapabilityAcceptanceTest; an echo event with payload "Hello" gets status 200 whose payload holds "HELLO", the result of the remote upper capability.

acc.O32  [ground]  M_echoUpper_sp ⊨ ∃s,t,u,e,e2,r,r2,h. Bound(t,target(e2),h) ∧ Delegate(t,u,e,e2,r2) ∧ ¬ErrorEnvelope(e2,r2) ∧ HttpReplied(s,e,r) ∧ ¬ErrorEnvelope(e,r)
acc.O32.subject  EchoCapabilityAcceptanceTest#dispatchesToLocalLowerCapability_lowerCasesPayload
acc.O32.file  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/EchoCapabilityAcceptanceTest.java
acc.O32.token  .contains("hello");
acc.O32.check  test EchoCapabilityAcceptanceTest#dispatchesToLocalLowerCapability_lowerCasesPayload
acc.O32.gloss  The Spring run is realized by SpringEchoCapabilityAcceptanceTest; an echo event with payload "Hello" gets status 200 whose payload holds "hello", the result of the local lower capability.

acc.O33  [ground]  M_decoy404_sp ⊨ ∃s,t1,u1,t2,u2,e,e1,e2,r,r1,r2,h,rc. Bound(t1,target(e1),h) ∧ Delegate(t1,u1,e,e1,r1) ∧ ¬ErrorEnvelope(e1,r1) ∧ SuppliedRemote(rc) ∧ target(e2) = remoteName(rc) ∧ Delegate(t2,u2,e,e2,r2) ∧ Fails(t2,e2) ∧ ErrorEnvelope(e2,r2) ∧ HttpReplied(s,e,r) ∧ ¬ErrorEnvelope(e,r)
acc.O33.subject  RemoteCapabilityFailureAcceptanceTest#remoteReturnsHttpError404_lowerSucceedsAndUpperCarriesErrorFragment
acc.O33.file  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/RemoteCapabilityFailureAcceptanceTest.java
acc.O33.token  assertPartialErrorResponse(DecoyUpperApplication.MODE_FIXED_404);
acc.O33.check  test RemoteCapabilityFailureAcceptanceTest#remoteReturnsHttpError404_lowerSucceedsAndUpperCarriesErrorFragment
acc.O33.gloss  The Spring run is realized by SpringRemoteCapabilityFailureAcceptanceTest; the reply has status 200, and its payload holds the lower result "hello" and the errorType and errorMessage fields of the upper error envelope.

acc.O34  [ground]  M_decoy500_sp ⊨ ∃s,t1,u1,t2,u2,e,e1,e2,r,r1,r2,h,rc. Bound(t1,target(e1),h) ∧ Delegate(t1,u1,e,e1,r1) ∧ ¬ErrorEnvelope(e1,r1) ∧ SuppliedRemote(rc) ∧ target(e2) = remoteName(rc) ∧ Delegate(t2,u2,e,e2,r2) ∧ Fails(t2,e2) ∧ ErrorEnvelope(e2,r2) ∧ HttpReplied(s,e,r) ∧ ¬ErrorEnvelope(e,r)
acc.O34.subject  RemoteCapabilityFailureAcceptanceTest#remoteReturnsHttpError500_lowerSucceedsAndUpperCarriesErrorFragment
acc.O34.file  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/RemoteCapabilityFailureAcceptanceTest.java
acc.O34.token  assertPartialErrorResponse(DecoyUpperApplication.MODE_FIXED_500);
acc.O34.check  test RemoteCapabilityFailureAcceptanceTest#remoteReturnsHttpError500_lowerSucceedsAndUpperCarriesErrorFragment
acc.O34.gloss  The Spring run is realized by SpringRemoteCapabilityFailureAcceptanceTest; the reply has status 200, and its payload holds the lower result "hello" and the errorType and errorMessage fields of the upper error envelope.

acc.O35  [ground]  M_decoyUnreachable_sp ⊨ ∃s,t1,u1,t2,u2,e,e1,e2,r,r1,r2,h,rc. Bound(t1,target(e1),h) ∧ Delegate(t1,u1,e,e1,r1) ∧ ¬ErrorEnvelope(e1,r1) ∧ SuppliedRemote(rc) ∧ target(e2) = remoteName(rc) ∧ Delegate(t2,u2,e,e2,r2) ∧ Fails(t2,e2) ∧ ErrorEnvelope(e2,r2) ∧ HttpReplied(s,e,r) ∧ ¬ErrorEnvelope(e,r)
acc.O35.subject  RemoteCapabilityFailureAcceptanceTest#remoteUnreachable_lowerSucceedsAndUpperCarriesErrorFragment
acc.O35.file  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/RemoteCapabilityFailureAcceptanceTest.java
acc.O35.token  assertPartialErrorResponse(DecoyUpperApplication.MODE_UNREACHABLE);
acc.O35.check  test RemoteCapabilityFailureAcceptanceTest#remoteUnreachable_lowerSucceedsAndUpperCarriesErrorFragment
acc.O35.gloss  The Spring run is realized by SpringRemoteCapabilityFailureAcceptanceTest; the reply has status 200, and its payload holds the lower result "hello" and the errorType and errorMessage fields of the upper error envelope.

acc.O36  [ground]  M_decoyDelayed_sp ⊨ ∃s,t,e,r. Fails(t,e) ∧ Routes(t,e,r) ∧ ErrorEnvelope(e,r) ∧ HttpReplied(s,e,r)
acc.O36.subject  RemoteCapabilityFailureAcceptanceTest#syncDispatchTimeoutExpires_wholeResponseIsErrorShaped
acc.O36.file  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/RemoteCapabilityFailureAcceptanceTest.java
acc.O36.token  .contains("Timeout waiting for response");
acc.O36.check  test RemoteCapabilityFailureAcceptanceTest#syncDispatchTimeoutExpires_wholeResponseIsErrorShaped
acc.O36.gloss  The Spring run is realized by SpringRemoteCapabilityFailureAcceptanceTest; the reply has status 200 and its whole payload is an error naming "Timeout waiting for response" and CompletionException.

acc.O37  [ground]  M_stop_sp ⊨ ∃s. RouterBuilt(s)
acc.O37.subject  ShutDownMicrolithAcceptanceTest#stopSignal_shutsDownCleanly
acc.O37.file  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/ShutDownMicrolithAcceptanceTest.java
acc.O37.token  sendStopSignal(container);
acc.O37.check  test ShutDownMicrolithAcceptanceTest#stopSignal_shutsDownCleanly
acc.O37.gloss  The Spring run is realized by SpringShutDownMicrolithAcceptanceTest; the server answers before the stop signal, and Spring Boot opens its port only after the context refresh has created every singleton, the EventBob bean included; after the stop signal the process stops within the stop timeout without being killed, which no symbol carries.

acc.O38  [ground]  M_slow_sp ⊨ ∃s1,s2,e,r. InFlight(s1,e) ∧ HttpReplied(s2,e,r) ∧ ¬ErrorEnvelope(e,r)
acc.O38.subject  ShutDownMicrolithAcceptanceTest#inFlightWork_completesWithinShutdownGracePeriod
acc.O38.file  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/ShutDownMicrolithAcceptanceTest.java
acc.O38.token  assertThat(inFlight).isNotDone();
acc.O38.check  test ShutDownMicrolithAcceptanceTest#inFlightWork_completesWithinShutdownGracePeriod
acc.O38.gloss  The Spring run is realized by SpringShutDownMicrolithAcceptanceTest; a request to the slow capability is in flight when the stop signal arrives; its reply arrives with status 200 and the slow payload, and the process stops within the stop timeout without being killed, which no symbol carries.

acc.O39  [ground]  brdJarFailing = capsJarFailing ∧ brdJarSlow = capsJarSlow ∧ brdJarUnloadable = capsJarUnloadable ∧ brdJarEmpty = capsJarEmpty ∧ brdJarInterceptors = capsJarInterceptors ∧ brdJarFailingInterceptor = capsJarFailingInterceptor ∧ brdJarUnloadableInterceptor = capsJarUnloadableInterceptor
acc.O39.subject  io.eventbob.acceptance.support.Images#dwEchoBroken
acc.O39.file  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/support/Images.java
acc.O39.token  return jarImage(path("eventbob.acceptance.dwEchoBrokenJar"), BROKEN_MICROLITH_JARS,
acc.O39.check  code-read
acc.O39.gloss  No run constant: the broken Dropwizard image serves every broken Dropwizard run. dwEchoBroken copies each JAR of BROKEN_MICROLITH_JARS to /capabilities/<name>.jar. FAILING, SLOW, UNLOADABLE, EMPTY, INTERCEPTORS, FAILING_INTERCEPTOR and UNLOADABLE_INTERCEPTOR read system properties that the failsafe configuration of io.eventbob.acceptance.parent/io.eventbob.acceptance/pom.xml sets to the failing, slow, unloadable, empty, interceptors, failing-interceptor and unloadable-interceptor classifier JARs of io.eventbob.acceptance.capabilities. INTERCEPTORS_COPY copies the interceptors classifier JAR a second time, to /capabilities/interceptors-copy.jar, a supplied JAR of its own (brdw.O9), as ECHO_COPY copies echo.jar; no constant equates brdJarInterceptorsCopy with a classifier JAR.

acc.O40  [ground]  brsJarFailing = capsJarFailing ∧ brsJarSlow = capsJarSlow ∧ brsJarUnloadable = capsJarUnloadable ∧ brsJarEmpty = capsJarEmpty ∧ brsJarInterceptors = capsJarInterceptors ∧ brsJarFailingInterceptor = capsJarFailingInterceptor ∧ brsJarUnloadableInterceptor = capsJarUnloadableInterceptor
acc.O40.subject  io.eventbob.acceptance.support.Images#springEchoBroken
acc.O40.file  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/support/Images.java
acc.O40.token  return jarImage(path("eventbob.acceptance.springEchoBrokenJar"), BROKEN_MICROLITH_JARS);
acc.O40.check  code-read
acc.O40.gloss  No run constant: the broken Spring image serves every broken Spring run. springEchoBroken copies the same JARs to the same paths as dwEchoBroken (acc.O39).

acc.O41  [ground]  M_intOnly ⊨ (∃j. SuppliedJar(j)) ∧ ¬(∃x. Supplied(x)) ∧ ∃s. AssemblyAborted(s) ∧ ¬∃t. ServerStarted(t)
acc.O41.subject  BootstrapMicrolithAcceptanceTest#onlyInterceptorJars_abortsStartupWithoutAcceptingRequests
acc.O41.file  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/BootstrapMicrolithAcceptanceTest.java
acc.O41.token  assertAbortsStartup(BrokenMode.INTERCEPTORS_ONLY,
acc.O41.check  test BootstrapMicrolithAcceptanceTest#onlyInterceptorJars_abortsStartupWithoutAcceptingRequests
acc.O41.gloss  The Dropwizard run is realized by DropwizardBootstrapMicrolithAcceptanceTest; the process exits non-zero, its log names "No capabilities supplied: no capabilities JAR and no remote capability", and no request is accepted. The run is supplied interceptors.jar alone and no remote capability (brdw.O1, brdw.O8), and its classes declare interceptor names and no capability (acc.O39, caps.O11–caps.O13), so no source supplies a capability.

acc.O42  [ground]  M_intBeside ⊨ ∃s,t,e,r. ServerStarted(s) ∧ Routes(t,e,r) ∧ ¬Fails(t,e) ∧ HttpReplied(s,e,r) ∧ ¬ErrorEnvelope(e,r)
acc.O42.subject  BootstrapMicrolithAcceptanceTest#interceptorOnlyJarBesideCapabilityJar_startsAndWarnsForEveryInterceptor
acc.O42.file  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/BootstrapMicrolithAcceptanceTest.java
acc.O42.token  assertThat(logsEventuallyContain(container, serverStartedMarker())).isTrue();
acc.O42.check  test BootstrapMicrolithAcceptanceTest#interceptorOnlyJarBesideCapabilityJar_startsAndWarnsForEveryInterceptor
acc.O42.gloss  The Dropwizard run is realized by DropwizardBootstrapMicrolithAcceptanceTest; the log holds the server-started marker; an invert event with payload "hello" gets status 200 with payload "olleh"; the log holds "Interceptor listed by no aspect: pass-one (/capabilities/interceptors.jar)" and the same for pass-two, which no symbol carries. The run is supplied echo.jar and interceptors.jar (brdw.O12).

acc.O43  [ground]  M_dupInt ⊨ (∃c1,c2,j1,j2,x. SuppliedJar(j1) ∧ SuppliedJar(j2) ∧ j1 ≠ j2 ∧ InJar(c1,j1) ∧ InJar(c2,j2) ∧ DeclaresIName(c1,x) ∧ DeclaresIName(c2,x)) ∧ ∃s. Aborted(s) ∧ AssemblyAborted(s) ∧ ¬∃t. ServerStarted(t)
acc.O43.subject  BootstrapMicrolithAcceptanceTest#duplicateInterceptorName_abortsStartup
acc.O43.file  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/BootstrapMicrolithAcceptanceTest.java
acc.O43.token  assertAbortsStartup(BrokenMode.DUPLICATE_INTERCEPTOR, "Duplicate interceptor name: ",
acc.O43.check  test BootstrapMicrolithAcceptanceTest#duplicateInterceptorName_abortsStartup
acc.O43.gloss  The Dropwizard run is realized by DropwizardBootstrapMicrolithAcceptanceTest; interceptors.jar and interceptors-copy.jar are copies of one interceptors JAR (acc.O39); the process exits non-zero, its log names "Duplicate interceptor name: " and both paths, and no request is accepted.

acc.O44  [ground]  M_intFail ⊨ ∃s. Aborted(s) ∧ AssemblyAborted(s) ∧ ¬∃t. ServerStarted(t)
acc.O44.subject  BootstrapMicrolithAcceptanceTest#interceptorFailingAtCreation_abortsStartup
acc.O44.file  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/BootstrapMicrolithAcceptanceTest.java
acc.O44.token  assertAbortsStartup(BrokenMode.INTERCEPTOR_FAILURE,
acc.O44.check  test BootstrapMicrolithAcceptanceTest#interceptorFailingAtCreation_abortsStartup
acc.O44.gloss  The Dropwizard run is realized by DropwizardBootstrapMicrolithAcceptanceTest; the process exits non-zero, its log names "Cannot create interceptor class io.eventbob.acceptance.capabilities.failinginterceptor.FailingInterceptor from /capabilities/failing-interceptor.jar" and "Simulated interceptor creation failure", and no request is accepted. No aspect lists the interceptor.

acc.O45  [ground]  M_intUnloadable ⊨ InvalidJars ∧ ∃s. Aborted(s) ∧ AssemblyAborted(s) ∧ ¬∃t. ServerStarted(t)
acc.O45.subject  BootstrapMicrolithAcceptanceTest#unloadableInterceptor_abortsStartup
acc.O45.file  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/BootstrapMicrolithAcceptanceTest.java
acc.O45.token  assertAbortsStartup(BrokenMode.INTERCEPTOR_UNLOADABLE,
acc.O45.check  test BootstrapMicrolithAcceptanceTest#unloadableInterceptor_abortsStartup
acc.O45.gloss  The Dropwizard run is realized by DropwizardBootstrapMicrolithAcceptanceTest; the process exits non-zero, its log names "Cannot load interceptor class io.eventbob.acceptance.capabilities.unloadableinterceptor.UnloadableInterceptor from /capabilities/unloadable-interceptor.jar" and NoClassDefFoundError, and no request is accepted.

acc.O46  [ground]  M_intOnly_sp ⊨ (∃j. SuppliedJar(j)) ∧ ¬(∃x. Supplied(x)) ∧ ∃s. AssemblyAborted(s)
acc.O46.subject  BootstrapMicrolithAcceptanceTest#onlyInterceptorJars_abortsStartupWithoutAcceptingRequests
acc.O46.file  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/BootstrapMicrolithAcceptanceTest.java
acc.O46.token  assertAbortsStartup(BrokenMode.INTERCEPTORS_ONLY,
acc.O46.check  test BootstrapMicrolithAcceptanceTest#onlyInterceptorJars_abortsStartupWithoutAcceptingRequests
acc.O46.gloss  The Spring run is realized by SpringBootstrapMicrolithAcceptanceTest; the process exits non-zero, its log names "No capabilities supplied: no capabilities JAR and no remote capability", and no request is accepted. The run is supplied interceptors.jar alone and no remote capability (brsp.O1, brsp.O8), and its classes declare interceptor names and no capability (acc.O39, caps.O11–caps.O13), so no source supplies a capability. The log never holds "Tomcat started on port".

acc.O47  [ground]  M_intBeside_sp ⊨ ∃s,t,e,r. RouterBuilt(s) ∧ Routes(t,e,r) ∧ ¬Fails(t,e) ∧ HttpReplied(s,e,r) ∧ ¬ErrorEnvelope(e,r)
acc.O47.subject  BootstrapMicrolithAcceptanceTest#interceptorOnlyJarBesideCapabilityJar_startsAndWarnsForEveryInterceptor
acc.O47.file  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/BootstrapMicrolithAcceptanceTest.java
acc.O47.token  assertThat(logsEventuallyContain(container, serverStartedMarker())).isTrue();
acc.O47.check  test BootstrapMicrolithAcceptanceTest#interceptorOnlyJarBesideCapabilityJar_startsAndWarnsForEveryInterceptor
acc.O47.gloss  The Spring run is realized by SpringBootstrapMicrolithAcceptanceTest; the log holds the server-started marker "Tomcat started on port"; an invert event with payload "hello" gets status 200 with payload "olleh"; the log holds "Interceptor listed by no aspect: pass-one (/capabilities/interceptors.jar)" and the same for pass-two, which no symbol carries. The run is supplied echo.jar and interceptors.jar (brsp.O12).

acc.O48  [ground]  M_dupInt_sp ⊨ (∃c1,c2,j1,j2,x. SuppliedJar(j1) ∧ SuppliedJar(j2) ∧ j1 ≠ j2 ∧ InJar(c1,j1) ∧ InJar(c2,j2) ∧ DeclaresIName(c1,x) ∧ DeclaresIName(c2,x)) ∧ ∃s. Aborted(s) ∧ AssemblyAborted(s)
acc.O48.subject  BootstrapMicrolithAcceptanceTest#duplicateInterceptorName_abortsStartup
acc.O48.file  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/BootstrapMicrolithAcceptanceTest.java
acc.O48.token  assertAbortsStartup(BrokenMode.DUPLICATE_INTERCEPTOR, "Duplicate interceptor name: ",
acc.O48.check  test BootstrapMicrolithAcceptanceTest#duplicateInterceptorName_abortsStartup
acc.O48.gloss  The Spring run is realized by SpringBootstrapMicrolithAcceptanceTest; interceptors.jar and interceptors-copy.jar are copies of one interceptors JAR (acc.O39); the process exits non-zero, its log names "Duplicate interceptor name: " and both paths, and no request is accepted. The log never holds "Tomcat started on port".

acc.O49  [ground]  M_intFail_sp ⊨ ∃s. Aborted(s) ∧ AssemblyAborted(s)
acc.O49.subject  BootstrapMicrolithAcceptanceTest#interceptorFailingAtCreation_abortsStartup
acc.O49.file  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/BootstrapMicrolithAcceptanceTest.java
acc.O49.token  assertAbortsStartup(BrokenMode.INTERCEPTOR_FAILURE,
acc.O49.check  test BootstrapMicrolithAcceptanceTest#interceptorFailingAtCreation_abortsStartup
acc.O49.gloss  The Spring run is realized by SpringBootstrapMicrolithAcceptanceTest; the process exits non-zero, its log names "Cannot create interceptor class io.eventbob.acceptance.capabilities.failinginterceptor.FailingInterceptor from /capabilities/failing-interceptor.jar" and "Simulated interceptor creation failure", and no request is accepted. No aspect lists the interceptor. The log never holds "Tomcat started on port".

acc.O50  [ground]  M_intUnloadable_sp ⊨ InvalidJars ∧ ∃s. Aborted(s) ∧ AssemblyAborted(s)
acc.O50.subject  BootstrapMicrolithAcceptanceTest#unloadableInterceptor_abortsStartup
acc.O50.file  io.eventbob.acceptance.parent/io.eventbob.acceptance/src/test/java/io/eventbob/acceptance/BootstrapMicrolithAcceptanceTest.java
acc.O50.token  assertAbortsStartup(BrokenMode.INTERCEPTOR_UNLOADABLE,
acc.O50.check  test BootstrapMicrolithAcceptanceTest#unloadableInterceptor_abortsStartup
acc.O50.gloss  The Spring run is realized by SpringBootstrapMicrolithAcceptanceTest; the process exits non-zero, its log names "Cannot load interceptor class io.eventbob.acceptance.capabilities.unloadableinterceptor.UnloadableInterceptor from /capabilities/unloadable-interceptor.jar" and NoClassDefFoundError, and no request is accepted. The log never holds "Tomcat started on port".
```

## 6. Export

```text
acc.X1  consts M_boot, M_capFail, M_unloadable, M_dup, M_noCaps, M_emptyJar, M_health, M_invert, M_echoUpper, M_decoy404, M_decoy500, M_decoyUnreachable, M_decoyDelayed, M_stop, M_slow, M_intOnly, M_intBeside, M_dupInt, M_intFail, M_intUnloadable

acc.X2  consts M_boot_sp, M_capFail_sp, M_unloadable_sp, M_dup_sp, M_noCaps_sp, M_emptyJar_sp, M_health_sp, M_invert_sp, M_echoUpper_sp, M_decoy404_sp, M_decoy500_sp, M_decoyUnreachable_sp, M_decoyDelayed_sp, M_stop_sp, M_slow_sp, M_intOnly_sp, M_intBeside_sp, M_dupInt_sp, M_intFail_sp, M_intUnloadable_sp
```

## 7. Mappings

```text
acc.M0  none: acc uses the core, dw, spring, brdw, brsp and caps symbols of acc.U1–acc.U6 under their own names; each run constant reads them in the signature of its own structure (acc.V1–acc.V30)
```

## 8. Scenarios

```text
acc.S0  none: acc composes no Transformation
```
