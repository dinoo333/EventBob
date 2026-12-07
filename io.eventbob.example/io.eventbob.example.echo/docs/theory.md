# io.eventbob.example.echo Theory

## 0. Identity

```text
echo.I1  artifactId = io.eventbob.example.echo
echo.I1.origin  io.eventbob.example/io.eventbob.example.echo/pom.xml <artifactId>

echo.I2  packaging = jar
echo.I2.origin  io.eventbob.example/io.eventbob.example.echo/pom.xml (no <packaging>: the Maven default)

echo.I3  kind = capabilities JAR
echo.I3.origin  docs/architecture.md §3 "Layer: Capabilities JARs"
```

## 1. Imports

```text
echo.U1  core: io.eventbob.core/docs/theory.md, Export core.X1–core.X18, under the Mappings of §7
echo.U1.origin  io.eventbob.example/io.eventbob.example.echo/pom.xml <dependency> io.eventbob.core, provided scope
```

## 2. Signature

```text
echo.V1  const nEcho : Name
echo.V1.gloss  the capability name echo, a code literal of this module
echo.V1.origin  io.eventbob.example/io.eventbob.example.echo/src/main/java/io/eventbob/example/echo/EchoService.java "Processes echo request by calling lower and upper capabilities"

echo.V2  const nInvert : Name
echo.V2.gloss  the capability name invert, a code literal of this module
echo.V2.origin  io.eventbob.example/io.eventbob.example.echo/src/main/java/io/eventbob/example/echo/EchoService.java "Processes invert request by reversing the string"

echo.V3  const nLower : Name
echo.V3.gloss  the capability name lower, as the echo capability targets it
echo.V3.origin  io.eventbob.example/io.eventbob.example.echo/src/main/java/io/eventbob/example/echo/EchoService.java "by calling lower and upper capabilities"

echo.V4  const nUpper : Name
echo.V4.gloss  the capability name upper, as the echo capability targets it
echo.V4.origin  io.eventbob.example/io.eventbob.example.echo/src/main/java/io/eventbob/example/echo/EchoService.java "by calling lower and upper capabilities"

echo.V5  const cEcho : Class
echo.V5.gloss  the handler class EchoHandler
echo.V5.origin  io.eventbob.example/io.eventbob.example.echo/src/main/java/io/eventbob/example/echo/EchoHandler.java "public class EchoHandler implements EventHandler"

echo.V6  def ∀s,e. HandledByEcho(s,e) ↔ ∃h. Registered(s,target(e),h) ∧ classOf(h) = cEcho
echo.V6.gloss  in state s, the router holds an EchoHandler instance under the target of e
echo.V6.origin  method: definition over core.V19, core.V8, core.V9 and echo.V5
```

## 3. Axioms

```text
echo.A0  none: echo has no spec document; its only axiom is the transition-closure axiom echo.A1 (§4)
```

## 4. Transformations

```text
echo.T0  none: echo defines no Transformation

echo.A1  [FOL][closed-world]  ∀s,s'. StepEcho(s,s') ↔ ⊥
echo.A1.gloss  StepEcho, the transition relation of echo, is empty; the echo handler runs inside the core Steps of the microlith that hosts it (core.A25).
echo.A1.origin  method: transition closure of a module without a use case of its own (echo.T0); io.eventbob.example/io.eventbob.example.echo/pom.xml "Example service that calls lower service"
```

## 5. Observations

[ground] fixes its states as constants, such as s0, or binds them by ∃ inside a run fact M_k ⊨ φ; it never binds a state by ∀, and it uses ∃ only inside a run fact. [∀ code-read] starts with ∀. A subject <Class>#<Class> names the class declaration: its annotations, its header and its members.

```text
echo.O1  [ground]  Declares(cEcho,nEcho) ∧ Declares(cEcho,nInvert)
echo.O1.subject  io.eventbob.example.echo.EchoHandler#EchoHandler
echo.O1.file  io.eventbob.example/io.eventbob.example.echo/src/main/java/io/eventbob/example/echo/EchoHandler.java
echo.O1.token  @Capability("invert")
echo.O1.check  code-read
echo.O1.gloss  EchoHandler carries two capability declarations; one handler class serves the names echo and invert.

echo.O2  [∀ code-read]  ∀n. Declares(cEcho,n) → n = nEcho ∨ n = nInvert
echo.O2.subject  io.eventbob.example.echo.EchoHandler#EchoHandler
echo.O2.file  io.eventbob.example/io.eventbob.example.echo/src/main/java/io/eventbob/example/echo/EchoHandler.java
echo.O2.token  @Capability("echo")
echo.O2.check  absence @Capability\("(?!echo"\)|invert"\))
echo.O2.gloss  EchoHandler declares no other capability name. handle takes the invert branch only for the target invert ("invert".equals(event.getTarget())); every other target takes the echo branch. The invert branch reverses a String payload and sends no event; a non-String payload raises ClassCastException and a null payload NullPointerException. No symbol carries the payload.

echo.O3  [∀ code-read]  ∀s,s',e,r. HandledByEcho(s,e) ∧ target(e) ≠ nInvert ∧ RouteInbound(s,s',e,r) ∧ ¬ErrorEnvelope(e,r) ∧ ¬(∃u. CallbackReturns(u,e,r)) → ∃t1,u1,t2,u2,e1,e2,r1,r2. Step*(s,t1) ∧ target(e1) = nLower ∧ Delegate(t1,u1,e,e1,r1) ∧ Step*(u1,t2) ∧ target(e2) = nUpper ∧ Delegate(t2,u2,e,e2,r2) ∧ Step*(u2,s')
echo.O3.subject  io.eventbob.example.echo.EchoService#processEcho
echo.O3.file  io.eventbob.example/io.eventbob.example.echo/src/main/java/io/eventbob/example/echo/EchoService.java
echo.O3.token  Event lowerRequest = eventBuilder.request(event, "lower")
echo.O3.check  test EchoHandlerTest#shouldCallDispatcherWithTargetLower
echo.O3.gloss  A successful echo routing sends a request targeting lower, waits for its result, then sends one targeting upper, through the router's dispatcher (core.V50). Delegate does not attribute an event to the handler that sent it; the witnesses are echo's own requests. The cited test drives a stub dispatcher.

echo.O4  [∀ code-read]  ∀s,s',e,r. HandledByEcho(s,e) ∧ target(e) ≠ nInvert ∧ RouteInbound(s,s',e,r) ∧ ¬ErrorEnvelope(e,r) ∧ ¬(∃u. CallbackReturns(u,e,r)) → ∃t1,u1,t2,u2,e1,e2,r1,r2. target(e1) = nLower ∧ Delegate(t1,u1,e,e1,r1) ∧ (∀v,x. ¬CallbackReturns(v,e1,x)) ∧ target(e2) = nUpper ∧ Delegate(t2,u2,e,e2,r2) ∧ (∀v,x. ¬CallbackReturns(v,e2,x))
echo.O4.subject  io.eventbob.example.echo.EchoService#processEcho
echo.O4.file  io.eventbob.example/io.eventbob.example.echo/src/main/java/io/eventbob/example/echo/EchoService.java
echo.O4.token  dispatcher.send(lowerRequest, (err, evt) -> null, 1000)
echo.O4.check  code-read
echo.O4.gloss  Both requests carry an error callback that returns null. By core.T3, a delegated routing that fails, a miss included, completes with an error envelope built from the delegated request, and echo receives it as an ordinary result. The reply payload is the lower result payload, a space and the upper result payload (lowerResponse.getPayload() + " " + upperResponse.getPayload()); an error envelope contributes the text of its payload map. Payload "" yields " "; a null or non-String payload makes lower and upper fail, so the reply carries two error-envelope texts. No symbol carries the payload.

echo.O5  [∀ code-read]  ∀s,s',e,r. HandledByEcho(s,e) ∧ target(e) ≠ nInvert ∧ RouteInbound(s,s',e,r) ∧ ErrorEnvelope(e,r) ∧ ¬(∃x. RouterClosed(x)) → ∃t,e2. Step*(s,t) ∧ Step*(t,s') ∧ (target(e2) = nLower ∨ target(e2) = nUpper) ∧ ¬InFlight(s,e2) ∧ InFlight(t,e2)
echo.O5.subject  io.eventbob.example.echo.EchoService#processEcho
echo.O5.file  io.eventbob.example/io.eventbob.example.echo/src/main/java/io/eventbob/example/echo/EchoService.java
echo.O5.token  dispatcher.send(upperRequest, (err, evt) -> null, 1000)
echo.O5.check  test EchoHandlerTest#shouldThrowEventHandlingExceptionWhenLowerDispatcherTimesOut
echo.O5.gloss  In a run whose router is never closed, an echo routing ends in an error envelope only after a delegated routing to lower or upper began during it. Each send waits at most 1000 ms; Dispatcher#send then raises EventHandlingException "Timeout waiting for response". A handler that returns null also fails echo, after its routing ran. The formula does not say that the delegated routing still runs at s': it may end after echo gives up but before echo's own routing ends. The "Failed to send event" path that EchoHandlerTest#shouldThrowEventHandlingExceptionWhenLowerDispatcherFails drives cannot occur under the router: processEvent ends every future through exceptionally, and echo's callback neither throws nor returns an event. The run condition excludes close(): EventBob#close calls backgroundExecutor.shutdown() before it awaits the handlers, so a later send is rejected synchronously (RejectedExecutionException) while RouterClosed is still false; no symbol carries that interval. Assumes that the router has an event builder with no policy, as both hosts build it (io.eventbob.dropwizard/src/main/java/io/eventbob/dropwizard/EventBobBundle.java:117, io.eventbob.spring/src/main/java/io/eventbob/spring/EventBobConfig.java:128: EventBuilder.builder().build()), that each delegated routing starts its handler or meets its miss before echo's wait for it ends, and that a close() that has begun returns. The cited test drives a stub dispatcher.

echo.O6  [∀ code-read]  ∀s,s',e,r. HandledByEcho(s,e) ∧ target(e) ≠ nInvert ∧ RouteInbound(s,s',e,r) ∧ ¬(∃x. RouterClosed(x)) → ∃t,e1. Step*(s,t) ∧ Step*(t,s') ∧ target(e1) = nLower ∧ ¬InFlight(s,e1) ∧ (InFlight(t,e1) ∨ ∃t',r1. Miss(t,e1) ∧ Finish(t,t',e1,r1))
echo.O6.subject  io.eventbob.example.echo.EchoService#processEcho
echo.O6.file  io.eventbob.example/io.eventbob.example.echo/src/main/java/io/eventbob/example/echo/EchoService.java
echo.O6.token  eventBuilder.request(event, "lower").payload(event.getPayload())
echo.O6.check  code-read
echo.O6.gloss  In a run whose router is never closed, the echo branch first routes a lower request that carries the inbound payload, whatever its outcome; the router runs it, or answers it on the miss path when no lower capability is registered. The run condition excludes close(), after whose backgroundExecutor.shutdown() the lower send is rejected synchronously and no lower routing begins (echo.O5). Assumes that the router has an event builder with no policy, as both hosts build it (io.eventbob.dropwizard/src/main/java/io/eventbob/dropwizard/EventBobBundle.java:117, io.eventbob.spring/src/main/java/io/eventbob/spring/EventBobConfig.java:128: EventBuilder.builder().build()). Without an event builder, eventBuilder.request(event, "lower") throws; a policy may throw or retarget the request. Either way no request to lower is routed. Also assumes that the lower routing starts its handler or meets its miss before echo's wait for it ends.
```

## 6. Export

```text
echo.X1  consts nEcho, nInvert, nLower, nUpper, cEcho

echo.X2  defs HandledByEcho (echo.V6)
```

## 7. Mappings

```text
echo.M1  core: each symbol of core.X1–core.X18 keeps its name; core unmapped: none
```

## 8. Scenarios

```text
echo.S0  none: echo composes no Transformation
```
