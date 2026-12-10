package io.eventbob.core;

import static io.modelwrapper.Model.*;

import io.modelwrapper.Model.*;

/**
 * The core theory as a Java model. Converted from io.eventbob.core/docs/theory.md by convert_theory.py.
 * An experiment: no Model Wrapper library exists. It compiles only against the signature stub beside it.
 */
final class CoreTheory {

  private CoreTheory() {}

  // ---------------------------------------------------------------------------------------------
  // Sorts. One marker type per sort, so the compiler tells a Name from an IName.
  // ---------------------------------------------------------------------------------------------

  interface Sorts {
    interface State {}
    interface Jar {}
    interface Class {}
    interface Name {}
    interface Handler {}
    interface ClassLoader {}
    interface Event {}
    interface InterceptorName {}
    interface AspectsConfiguration {}
    interface AspectsDeclaration {}
    interface Invocation {}
    interface Result {}
    interface ContextClassLoader {}
  }

  static final Sort<Sorts.State> State = sort("core.V1", "State", Sorts.State.class)
      .gloss("a state of one microlith's loader and router")
      .origin("method: the sort over which §4 Transformations are stated");

  static final Sort<Sorts.Jar> Jar = sort("core.V2", "Jar", Sorts.Jar.class)
      .gloss("a JAR given to the loader; it may contribute capabilities, interceptors, both or neither")
      .origin("io.eventbob.core/docs/architecture.md §2 \"loader receives JAR paths at construction\"; §1 "
          + "\"loads JARs that contribute capabilities, interceptors, or both\"");

  static final Sort<Sorts.Class> Class = sort("core.V3", "Class", Sorts.Class.class)
      .gloss("a Java type of a JAR, of this module, of a host, or of the JDK; a type as loaded from a "
          + "given JAR is its own element")
      .origin("io.eventbob.core/docs/architecture.md §5 \"no type in this module may import\"");

  static final Sort<Sorts.Name> Name = sort("core.V4", "Name", Sorts.Name.class)
      .gloss("a capability name")
      .origin("io.eventbob.core/docs/domain_spec.md §2 \"the capability identifiers it can serve\"");

  static final Sort<Sorts.Handler> Handler = sort("core.V5", "Handler", Sorts.Handler.class)
      .gloss("a handler instance, or an interceptor instance that the loader creates (core.V14); an "
          + "interceptor instance is never bound or registered (core.A1). The context class loader "
          + "decorator that the loader wraps around a JAR capability's instance denotes that instance: "
          + "every symbol over Handler, equality included, reads through it")
      .origin("io.eventbob.core/docs/domain_spec.md §2 \"construct a single handler instance\"; "
          + "io.eventbob.core/docs/architecture.md §3 \"outside a JAR capability's context class loader "
          + "decorator\"");

  static final Sort<Sorts.ClassLoader> ClassLoader = sort("core.V6", "ClassLoader", Sorts.ClassLoader.class)
      .gloss("an isolated class loader")
      .origin("io.eventbob.core/docs/domain_spec.md §2 \"A dedicated class loader created for a single "
          + "JAR\"");

  static final Sort<Sorts.Event> Event = sort("core.V7", "Event", Sorts.Event.class)
      .gloss("a routing envelope")
      .origin("io.eventbob.core/docs/architecture.md §3 \"an immutable message carrying source, target, "
          + "metadata, parameters, and payload\"");

  static final Sort<Sorts.InterceptorName> InterceptorName =
      sort("core.V51", "IName", Sorts.InterceptorName.class)
      .gloss("an interceptor name")
      .origin("io.eventbob.core/docs/domain_spec.md §2 \"The name an interceptor declares, by an "
          + "annotation on its class\"");

  static final Sort<Sorts.AspectsConfiguration> AspectsConfiguration =
      sort("core.V52", "AspectsConfig", Sorts.AspectsConfiguration.class)
      .gloss("a created aspects configuration: the aspects of one microlith, in declared order")
      .origin("io.eventbob.core/docs/domain_spec.md §2 \"The ordered list of the aspects of one "
          + "microlith\"");

  static final Sort<Sorts.AspectsDeclaration> AspectsDeclaration =
      sort("core.V53", "AspectsDecl", Sorts.AspectsDeclaration.class)
      .gloss("the aspects given to the creation of an aspects configuration, in declared order, before "
          + "any check")
      .origin("io.eventbob.core/docs/domain_spec.md §5 \"An aspects configuration is checked when it is "
          + "created\"");

  static final Sort<Sorts.Invocation> Invocation = sort("core.V54", "Invocation", Sorts.Invocation.class)
      .gloss("one delivery of an event to an intercepted capability, together with its result; "
          + "independent of State")
      .origin("io.eventbob.core/docs/domain_spec.md §2 \"One delivery of an event to an intercepted "
          + "capability, together with its result\"");

  static final Sort<Sorts.Result> Result = sort("core.V55", "Result", Sorts.Result.class)
      .gloss("an event that a step returns or a failure that it throws, as an instance; two results are "
          + "equal only when they are the same instance")
      .origin("io.eventbob.core/docs/domain_spec.md §2 \"Its result is the event returned or the failure "
          + "thrown, as the interceptors leave it\"");

  static final Sort<Sorts.ContextClassLoader> ContextClassLoader =
      sort("core.V56", "CtxLoader", Sorts.ContextClassLoader.class)
      .gloss("a class loader held as a thread's context class loader; any class loader, isolated or not")
      .origin("io.eventbob.core/docs/architecture.md §4 \"each interceptor runs with its own class loader "
          + "as the thread context class loader\"");

  // ---------------------------------------------------------------------------------------------
  // Variables. The Java name says what the variable is. The name in quotes is the name the theory
  // uses, and the generated text prints it.
  // ---------------------------------------------------------------------------------------------

  static final Var<Sorts.State> state = State.var("s"), state0 = State.var("s0"), state1 = State.var("s1"),
      state2 = State.var("s2"), state3 = State.var("s3"), state4 = State.var("s4"),
      state5 = State.var("s5"), nextState = State.var("s'"), midState = State.var("t"),
      laterState = State.var("u");
  static final Var<Sorts.Jar> jar = Jar.var("j"), jar1 = Jar.var("j1"), jar2 = Jar.var("j2"),
      otherJar = Jar.var("k");
  static final Var<Sorts.Class> javaClass = Class.var("c"), javaClass1 = Class.var("c1"),
      javaClass2 = Class.var("c2"), otherClass = Class.var("d");
  static final Var<Sorts.Name> capabilityName = Name.var("n"), capabilityName0 = Name.var("n0"),
      capabilityName1 = Name.var("n1"), capabilityName2 = Name.var("n2");
  static final Var<Sorts.Handler> builtInHandler = Handler.var("b"), handler = Handler.var("h"),
      handler0 = Handler.var("h0"), handler1 = Handler.var("h1"), handler2 = Handler.var("h2"),
      interceptedHandler = Handler.var("w"), interceptedHandler1 = Handler.var("w1"),
      interceptedHandler2 = Handler.var("w2"), anyHandler = Handler.var("x");
  static final Var<Sorts.ClassLoader> classLoader = ClassLoader.var("l"),
      classLoader1 = ClassLoader.var("l1"), classLoader2 = ClassLoader.var("l2");
  static final Var<Sorts.Event> event = Event.var("e"), event0 = Event.var("e0"), event1 = Event.var("e1"),
      event2 = Event.var("e2"), resultEvent = Event.var("r"), resultEvent1 = Event.var("r1"),
      resultEvent2 = Event.var("r2"), anyEvent = Event.var("x");
  static final Var<Sorts.InterceptorName> interceptorName = InterceptorName.var("x"),
      interceptorName1 = InterceptorName.var("x1"), interceptorName2 = InterceptorName.var("x2"),
      otherInterceptorName = InterceptorName.var("y"), thirdInterceptorName = InterceptorName.var("z");
  static final Var<Sorts.AspectsConfiguration> aspectsConfig = AspectsConfiguration.var("g"),
      aspectsConfig0 = AspectsConfiguration.var("g0");
  static final Var<Sorts.AspectsDeclaration> aspectsDecl = AspectsDeclaration.var("d");
  static final Var<Sorts.Invocation> invocation = Invocation.var("v");
  static final Var<Sorts.Result> result = Result.var("r"), result1 = Result.var("r1"),
      result2 = Result.var("r2"), anyResult = Result.var("x");
  static final Var<Sorts.ContextClassLoader> contextLoader = ContextClassLoader.var("l"),
      contextLoader1 = ContextClassLoader.var("l1"), contextLoader2 = ContextClassLoader.var("l2");
  static final Var<Nat> position = NATURAL.var("k"), position1 = NATURAL.var("k1"),
      position2 = NATURAL.var("k2"), earlierPosition = NATURAL.var("k'"), aspectIndex = NATURAL.var("p"),
      earlierAspectIndex = NATURAL.var("q");

  // ---------------------------------------------------------------------------------------------
  // §2 Signature: functions, predicates and constants.
  // ---------------------------------------------------------------------------------------------

  static final Fn1<Sorts.Handler, Sorts.Class> classOf = func("core.V8", "classOf", Handler, Class)
      .gloss("the class from which handler instance h was constructed")
      .origin("io.eventbob.core/docs/domain_spec.md §2 \"construct a single handler instance from a "
          + "discovered handler class\"");

  static final Fn1<Sorts.Event, Sorts.Name> targetOf = func("core.V9", "target", Event, Name)
      .gloss("the target capability name of event e")
      .origin("io.eventbob.core/docs/architecture.md §2 \"Matches an inbound event's target field against "
          + "the registered capability map\"");

  static final Pred2<Sorts.Class, Sorts.Jar> InJar = pred("core.V10", "InJar", Class, Jar)
      .gloss("class c is a class file of JAR j")
      .origin("io.eventbob.core/docs/domain_spec.md §2 \"traverse all class files in a JAR\"");

  static final Pred2<Sorts.Class, Sorts.Name> Declares = pred("core.V11", "Declares", Class, Name)
      .gloss("class c carries a capability declaration naming n")
      .origin("io.eventbob.core/docs/domain_spec.md §2 \"binds that class to one or more capability "
          + "names\"");

  static final Pred1<Sorts.Class> Loadable = pred("core.V12", "Loadable", Class)
      .gloss("class c can be loaded and passes the checks made when it is loaded; for a class that "
          + "carries the interceptor-name marker, it also implements the interceptor contract, declares "
          + "a non-blank interceptor name, and declares no capability (core.A52, core.A53)")
      .origin("io.eventbob.core/docs/domain_spec.md §5 \"capability-annotated classes that cannot be "
          + "loaded\"; \"classes that declare an interceptor name and cannot be loaded\"; "
          + "io.eventbob.core/docs/architecture.md §4 \"an interceptor class cannot be loaded, that is, "
          + "it fails to load, is not an interceptor, declares no or a blank interceptor name, or also "
          + "declares a capability\"");

  static final Pred2<Sorts.State, Sorts.Class> Discovered = pred("core.V13", "Discovered", State, Class)
      .gloss("by state s, class c was found during JAR scanning and loaded: a capability class confirmed "
          + "to implement the handler contract, or an interceptor class that passed the checks of "
          + "core.V12")
      .origin("io.eventbob.core/docs/domain_spec.md §2 \"their capability-annotated classes and the "
          + "classes that declare an interceptor name are identified and loaded without "
          + "instantiation\"; \"a class carrying at least one capability declaration was found during "
          + "JAR scanning\"");

  static final Pred2<Sorts.State, Sorts.Handler> Instantiated =
      pred("core.V14", "Instantiated", State, Handler)
      .gloss("by state s, the loader has constructed instance h of a discovered class, a handler or an "
          + "interceptor; the loader never constructs a built-in capability (core.V88)")
      .origin("io.eventbob.core/docs/domain_spec.md §2 \"discovered interceptor classes and discovered "
          + "handler classes are instantiated exactly once\"; \"the loader does not create them\"");

  static final Pred3<Sorts.State, Sorts.Name, Sorts.Handler> Bound =
      pred("core.V15", "Bound", State, Name, Handler)
      .gloss("in state s, the loader's registry maps name n, declared by a class of a JAR, to handler h "
          + "created from that class; the built-in capabilities, which the loader returns with these "
          + "entries, are core.V88. When interceptors apply to n, the loader registers an intercepted "
          + "capability that wraps h (core.V70), one per name; Bound reads through it, and through the "
          + "context class loader decorator (core.V5), to h")
      .origin("io.eventbob.core/docs/domain_spec.md §2 \"a handler instance was successfully mapped to a "
          + "capability name in the capability-to-handler registry\"");

  static final Pred3<Sorts.State, Sorts.ClassLoader, Sorts.Jar> CreatedFor =
      pred("core.V16", "CreatedFor", State, ClassLoader, Jar)
      .gloss("by state s, isolated class loader l has been created for JAR j")
      .origin("io.eventbob.core/docs/domain_spec.md §2 \"an isolated class loader was created for a JAR "
          + "during loading\"");

  static final Pred2<Sorts.ClassLoader, Sorts.Class> Sees = pred("core.V17", "Sees", ClassLoader, Class)
      .gloss("class c is visible to class loader l")
      .origin("io.eventbob.core/docs/architecture.md §5 \"no JAR sees another JAR's classes\"");

  static final Pred2<Sorts.State, Sorts.ClassLoader> Closed = pred("core.V18", "Closed", State, ClassLoader)
      .gloss("in state s, isolated class loader l is closed")
      .origin("io.eventbob.core/docs/domain_spec.md §2 \"stays open until the loader is closed\"");

  static final Pred3<Sorts.State, Sorts.Name, Sorts.Handler> Registered =
      pred("core.V19", "Registered", State, Name, Handler)
      .gloss("in state s, the router's capability-to-handler map holds handler h under name n; an "
          + "intercepted capability that wraps h, or the context class loader decorator (core.V5), is "
          + "read through to h, as in core.V15")
      .origin("io.eventbob.core/docs/architecture.md §3 \"Holds the capability-to-handler map\"");

  static final Pred3<Sorts.State, Sorts.Event, Sorts.Event> Routes =
      pred("core.V20", "Routes", State, Event, Event)
      .gloss("routing event e in state s completes with result event r, the value of the returned future")
      .origin("io.eventbob.core/docs/architecture.md §4 \"result event returned\"");

  static final Pred2<Sorts.State, Sorts.Event> Fails = pred("core.V21", "Fails", State, Event)
      .gloss("routing event e in state s raises a failure: a routing miss or a failure of the registered "
          + "handler; for a capability the loader returns, that handler is its intercepted capability, "
          + "so an interceptor's failure counts (core.A50)")
      .origin("io.eventbob.core/docs/architecture.md §3 \"a hierarchy of typed failures covering handler "
          + "errors and routing misses\"");

  static final Pred3<Sorts.State, Sorts.Event, Sorts.Event> CallbackReturns =
      pred("core.V22", "CallbackReturns", State, Event, Event)
      .gloss("the error callback, invoked for event e in state s, returns the non-null event r")
      .origin("io.eventbob.core/docs/architecture.md §4 \"non-null event that becomes the result\"");

  static final Pred2<Sorts.Event, Sorts.Event> ErrorEnvelope =
      pred("core.V23", "ErrorEnvelope", Event, Event)
      .gloss("event r is an error envelope built from original event e")
      .origin("io.eventbob.core/docs/domain_spec.md §2 \"construct a fallback routing envelope from the "
          + "original event and the routing failure\"");

  static final Pred2<Sorts.State, Sorts.Event> InFlight = pred("core.V24", "InFlight", State, Event)
      .gloss("in state s, a handler is still executing event e")
      .origin("io.eventbob.core/docs/architecture.md §5 \"awaits in-flight handlers\"");

  static final Pred1<Sorts.State> GraceElapsed = pred("core.V25", "GraceElapsed", State)
      .gloss("by state s, the shutdown grace period has elapsed")
      .origin("io.eventbob.core/docs/architecture.md §4 \"the shutdown grace period elapses\"");

  static final Pred1<Sorts.State> RouterClosed = pred("core.V26", "RouterClosed", State)
      .gloss("by state s, the router's close operation has returned")
      .origin("io.eventbob.core/docs/architecture.md §5 \"the router's close operation\"");

  static final Pred1<Sorts.State> LoaderClosed = pred("core.V27", "LoaderClosed", State)
      .gloss("by state s, the capabilities JAR loader's close operation has been called")
      .origin("io.eventbob.core/docs/architecture.md §4 \"the capabilities JAR loader is then closed\"");

  static final Pred1<Sorts.Class> InCore = pred("core.V28", "InCore", Class)
      .gloss("type c is a type of this module as resolved from the host")
      .origin("io.eventbob.core/docs/architecture.md §5 \"no type in this module may import\"");

  static final Pred1<Sorts.Class> InJdk = pred("core.V29", "InJdk", Class)
      .gloss("type c is a JDK type")
      .origin("io.eventbob.core/docs/architecture.md §5 \"this module depends only on the JDK\"");

  static final Pred2<Sorts.Class, Sorts.Class> DependsOn = pred("core.V30", "DependsOn", Class, Class)
      .gloss("type c imports type d")
      .origin("io.eventbob.core/docs/architecture.md §5 \"No framework, library, or infrastructure "
          + "import\"");

  static final Pred1<Sorts.Class> Public = pred("core.V31", "Public", Class)
      .gloss("type c is public API of this module")
      .origin("io.eventbob.core/docs/architecture.md §5 \"only handler contracts, capability markers, the "
          + "interceptor contract, the interceptor-name marker, the aspects configuration, and value "
          + "objects are public\"");

  static final Pred1<Sorts.Class> InLoadingLayer = pred("core.V32", "InLoadingLayer", Class)
      .gloss("type c belongs to the Loading Implementations layer")
      .origin("io.eventbob.core/docs/architecture.md §3 \"Hidden implementations that fulfil the handler "
          + "loader contract\"");

  static final Pred2<Sorts.State, Sorts.State> Step = pred("core.V36", "Step", State, State)
      .gloss("one transition of a microlith's loader and router; fixed by core.A25")
      .origin("method: the transition relation over which §4 Transformations are stated");

  static final Pred1<Sorts.State> Aborted = pred("core.V38", "Aborted", State)
      .gloss("by state s, JAR loading has aborted")
      .origin("io.eventbob.core/docs/architecture.md §4 \"loading aborts, naming the JAR, and closes the "
          + "class loaders it opened\"");

  static final Pred1<Sorts.Class> ImplementsHandler = pred("core.V39", "ImplementsHandler", Class)
      .gloss("class c implements the handler contract")
      .origin("io.eventbob.core/docs/domain_spec.md §2 \"confirmed to implement the handler contract\"");

  static final Pred1<Sorts.Class> Creatable = pred("core.V40", "Creatable", Class)
      .gloss("a capability or an interceptor can be created from class c")
      .origin("io.eventbob.core/docs/architecture.md §4 \"a capability cannot be created\"");

  static final Pred2<Sorts.State, Sorts.Event> CallbackThrows =
      pred("core.V41", "CallbackThrows", State, Event)
      .gloss("the error callback, invoked for event e in state s, throws")
      .origin("io.eventbob.core/docs/domain_spec.md §2 \"the error callback returned null or itself "
          + "threw\"");

  static final Pred1<Sorts.State> ShutdownInterrupted = pred("core.V42", "ShutdownInterrupted", State)
      .gloss("by state s, the router's await of in-flight handlers was interrupted")
      .origin("io.eventbob.core/docs/architecture.md §4 \"the await is interrupted\"");

  static final Pred2<Sorts.Class, Sorts.InterceptorName> DeclaresInterceptorName =
      pred("core.V57", "DeclaresIName", Class, InterceptorName)
      .gloss("class c declares interceptor name x by the interceptor-name marker")
      .origin("io.eventbob.core/docs/architecture.md §3 \"a non-repeatable declaration of an interceptor "
          + "class's interceptor name\"");

  static final Pred2<Sorts.AspectsConfiguration, Nat> AspectAt =
      pred("core.V58", "AspectAt", AspectsConfiguration, NATURAL)
      .gloss("g has an aspect at position p; an aspect is identified by its position, counted from 1, so "
          + "the declared order is < on ℕ, read as the standard naturals")
      .origin("io.eventbob.core/docs/domain_spec.md §2 \"Identified by its position in the aspects "
          + "configuration, counted from 1\"");

  static final Pred3<Sorts.AspectsConfiguration, Nat, Sorts.Name> Matches =
      pred("core.V59", "Matches", AspectsConfiguration, NATURAL, Name)
      .gloss("the capability-name pattern of the aspect at position p of g, a java.util.regex pattern, "
          + "matches the whole capability name n; a match of part of n does not count; matching is "
          + "case-sensitive unless the pattern sets an inline flag")
      .origin("io.eventbob.core/docs/domain_spec.md §2 \"matched against the whole capability name; a "
          + "match of part of the name does not count\"");

  static final Pred3<Sorts.AspectsConfiguration, Nat, Sorts.InterceptorName> Lists =
      pred("core.V60", "Lists", AspectsConfiguration, NATURAL, InterceptorName)
      .gloss("the aspect at position p of g lists interceptor name x")
      .origin("io.eventbob.core/docs/domain_spec.md §2 \"pairs one capability-name pattern with an "
          + "ordered list of interceptor names\"");

  static final Pred4<Sorts.AspectsConfiguration, Nat, Sorts.InterceptorName, Sorts.InterceptorName> ListedBefore =
      pred("core.V61", "ListedBefore", AspectsConfiguration, NATURAL, InterceptorName, InterceptorName)
      .gloss("the aspect at position p of g lists x before y")
      .origin("io.eventbob.core/docs/domain_spec.md §2 \"pairs one capability-name pattern with an "
          + "ordered list of interceptor names\"");

  static final Pred3<Sorts.AspectsConfiguration, Sorts.Name, Nat> Selected =
      pred("core.V62", "Selected", AspectsConfiguration, Name, NATURAL)
      .gloss("aspect selection in g for capability name n selects the aspect at position p")
      .origin("io.eventbob.core/docs/domain_spec.md §2 \"Choosing, for a capability name, the aspect "
          + "whose interceptors apply to that capability\"");

  static final Pred2<Sorts.AspectsDeclaration, Nat> BadPattern =
      pred("core.V65", "BadPattern", AspectsDeclaration, NATURAL)
      .gloss("the aspect at position p of d has an absent, blank or invalid capability-name pattern")
      .origin("io.eventbob.core/docs/domain_spec.md §5 \"an absent, blank or invalid capability-name "
          + "pattern\"");

  static final Pred3<Sorts.AspectsDeclaration, Nat, Sorts.InterceptorName> ListsTwice =
      pred("core.V66", "ListsTwice", AspectsDeclaration, NATURAL, InterceptorName)
      .gloss("the aspect at position p of d lists interceptor name x twice")
      .origin("io.eventbob.core/docs/domain_spec.md §5 \"an interceptor name listed twice in one aspect\"");

  static final Pred2<Sorts.AspectsConfiguration, Sorts.AspectsDeclaration> CreatedFrom =
      pred("core.V67", "CreatedFrom", AspectsConfiguration, AspectsDeclaration)
      .gloss("g was created from d and holds the aspects of d in their declared order")
      .origin("io.eventbob.core/docs/architecture.md §3 \"It checks the aspects when created and performs "
          + "aspect selection for a capability name\"");

  static final Pred2<Sorts.AspectsDeclaration, Nat> CreationFails =
      pred("core.V68", "CreationFails", AspectsDeclaration, NATURAL)
      .gloss("creating an aspects configuration from d fails with a message naming the aspect at "
          + "position p")
      .origin("io.eventbob.core/docs/architecture.md §4 \"creating the aspects configuration fails at the "
          + "first fault, naming the aspect by its 1-based position\"");

  static final Pred1<Sorts.Class> InInterceptionLayer = pred("core.V69", "InInterceptionLayer", Class)
      .gloss("type c belongs to the Interception layer")
      .origin("io.eventbob.core/docs/architecture.md §3 \"A hidden implementation of the intercepted "
          + "capability\"");

  static final Pred2<Sorts.Handler, Sorts.Handler> Intercepts =
      pred("core.V70", "Intercepts", Handler, Handler)
      .gloss("handler w is the intercepted capability of handler h: a handler that wraps h with the "
          + "interceptors that apply to it, or h itself when the loader keeps it unchanged, which "
          + "applies no interceptor (size(w) = 0, core.A47). For a JAR capability, w wraps, or is, the "
          + "context class loader decorator of h, which denotes h (core.V5)")
      .origin("io.eventbob.core/docs/architecture.md §3 \"a handler that wraps one handler with the "
          + "interceptors that apply to it, in listed order\"; §4 \"keeps its handler unchanged\"");

  static final Fn1<Sorts.Handler, Nat> interceptorCount = func("core.V71", "size", Handler, NATURAL)
      .gloss("the number of interceptors that intercepted capability w applies; they are its steps 1 to "
          + "size(w) in listed order, and step size(w)+1 is the handler w wraps")
      .origin("io.eventbob.core/docs/domain_spec.md §2 \"A handler together with the interceptors that "
          + "apply to it, in listed order\"");

  static final Fn2<Sorts.Handler, Nat, Sorts.ContextClassLoader> interceptorClassLoader =
      func("core.V72", "iloader", Handler, NATURAL, ContextClassLoader)
      .gloss("the class loader that intercepted capability w gives the interceptor at step k")
      .origin("io.eventbob.core/docs/architecture.md §3 \"runs each interceptor with its own class loader "
          + "as the thread context class loader\"");

  static final Fn1<Sorts.Invocation, Sorts.Handler> interceptedCapabilityOf =
      func("core.V73", "cap", Invocation, Handler)
      .gloss("the intercepted capability that invocation v delivers its event to")
      .origin("io.eventbob.core/docs/domain_spec.md §2 \"One delivery of an event to an intercepted "
          + "capability\"");

  static final Fn1<Sorts.Invocation, Sorts.Event> eventOf = func("core.V74", "ev", Invocation, Event)
      .gloss("the event of invocation v, the one its caller hands to the intercepted capability")
      .origin("io.eventbob.core/docs/domain_spec.md §2 \"One delivery of an event to an intercepted "
          + "capability\"");

  static final Pred3<Sorts.Invocation, Nat, Sorts.Event> Acts =
      pred("core.V75", "Acts", Invocation, NATURAL, Event)
      .gloss("in v, step k acts on event e: for 1 ≤ k ≤ size(cap(v)) the interceptor at step k is called "
          + "on e; for k = size(cap(v))+1 the wrapped handler is called on e")
      .origin("io.eventbob.core/docs/architecture.md §4 \"the interceptors act on the event in listed "
          + "order\"; \"the handler acts on the same event with the same event builder and dispatcher\"");

  static final Pred2<Sorts.Invocation, Nat> PassesOn = pred("core.V76", "PassesOn", Invocation, NATURAL)
      .gloss("in v, the interceptor at step k uses its next step for the first time while it runs")
      .origin("io.eventbob.core/docs/domain_spec.md §2 \"or passes the same event to its next step\"");

  static final Pred1<Sorts.Result> IsFailure = pred("core.V77", "IsFailure", Result)
      .gloss("result r is a failure, a thrown instance of any kind; otherwise r is an event")
      .origin("io.eventbob.core/docs/architecture.md §4 \"the failure, of any kind\"");

  static final Pred3<Sorts.Invocation, Nat, Sorts.Result> Leaves =
      pred("core.V78", "Leaves", Invocation, NATURAL, Result)
      .gloss("in v, step k completes with result r: it returns the event r or throws the failure r")
      .origin("io.eventbob.core/docs/architecture.md §4 \"the caller receives the result as the "
          + "interceptors leave it\"");

  static final Pred3<Sorts.Invocation, Nat, Sorts.Result> NextGives =
      pred("core.V79", "NextGives", Invocation, NATURAL, Result)
      .gloss("in v, the first use of the next step of the interceptor at step k returns the event r to "
          + "it or throws the failure r to it")
      .origin("io.eventbob.core/docs/domain_spec.md §2 \"It passes the same event on and returns the "
          + "step's result, or throws the step's failure unchanged\"");

  static final Pred2<Sorts.Invocation, Sorts.Result> CallerGets =
      pred("core.V80", "CallerGets", Invocation, Result)
      .gloss("the intercepted capability cap(v), called for v, returns the event r or throws the failure "
          + "r to its caller")
      .origin("io.eventbob.core/docs/architecture.md §4 \"and then the caller as the same instance\"");

  static final Pred3<Sorts.Invocation, Nat, Sorts.Result> Misuse =
      pred("core.V81", "Misuse", Invocation, NATURAL, Result)
      .gloss("in v, a use of the next step of the interceptor at step k other than the first use while "
          + "it runs, a second use or one after it returned or threw, throws the failure r")
      .origin("io.eventbob.core/docs/architecture.md §4 \"an interceptor uses its next step twice, or "
          + "after it returned or threw\"");

  static final Pred2<Sorts.Invocation, Nat> ActsAgain = pred("core.V82", "ActsAgain", Invocation, NATURAL)
      .gloss("in v, step k is called a second time")
      .origin("io.eventbob.core/docs/domain_spec.md §2 \"The interceptor may use it at most once\"");

  static final Pred2<Sorts.Invocation, Sorts.ContextClassLoader> StartsWith =
      pred("core.V83", "StartsWith", Invocation, ContextClassLoader)
      .gloss("the context class loader of the calling thread when cap(v) is called for v")
      .origin("io.eventbob.core/docs/architecture.md §4 \"the one the invocation started with\"");

  static final Pred3<Sorts.Invocation, Nat, Sorts.ContextClassLoader> RunsWith =
      pred("core.V84", "RunsWith", Invocation, NATURAL, ContextClassLoader)
      .gloss("in v, the intercepted capability enters step k with context class loader l on the thread "
          + "that calls it; an interceptor that calls its next step resumes with the loader it held at "
          + "that call (core.O19); RunsWith fixes neither a loader a step sets itself nor the loader a "
          + "library of the step resolves classes with, so no Goal on class isolation rests on it")
      .origin("io.eventbob.core/docs/architecture.md §4 \"each interceptor runs with its own class loader "
          + "as the thread context class loader\"");

  static final Pred2<Sorts.Invocation, Sorts.ContextClassLoader> FinishesWith =
      pred("core.V85", "FinishesWith", Invocation, ContextClassLoader)
      .gloss("the context class loader of the calling thread when cap(v), called for v, returns or "
          + "throws")
      .origin("io.eventbob.core/docs/architecture.md §4 \"each is restored afterwards, on failure too\"");

  static final Pred2<Sorts.Name, Sorts.Handler> BuiltIn = pred("core.V88", "BuiltIn", Name, Handler)
      .gloss("the loader was created with built-in capability h under name n; it returns h under n with "
          + "the capabilities it binds, wrapped by the interceptors that apply to n as in core.V15, and "
          + "it never creates h; not a fluent")
      .origin("io.eventbob.core/docs/architecture.md §2 \"with an aspects configuration and the built-in "
          + "capabilities\"; io.eventbob.core/docs/domain_spec.md §2 \"Built-in capabilities are "
          + "registered in this phase too, with the interceptors that apply to them; the loader does "
          + "not create them\"");

  static final Const<Sorts.AspectsConfiguration> loaderAspectsConfiguration =
      constant("core.V89", "ga", AspectsConfiguration)
      .gloss("the aspects configuration the loader was created with; not a fluent")
      .origin("io.eventbob.core/docs/architecture.md §2 \"loader receives JAR paths at construction, with "
          + "an aspects configuration and the built-in capabilities\"");

  static final Pred2<Sorts.AspectsDeclaration, Nat> BadEntry =
      pred("core.V90", "BadEntry", AspectsDeclaration, NATURAL)
      .gloss("the aspect at position p of d is absent, has no interceptor-name list, or lists an absent "
          + "or blank interceptor name")
      .origin("io.eventbob.core/docs/domain_spec.md §5 \"an absent aspect\"; \"an absent interceptor-name "
          + "list, an absent or blank interceptor name\"");

  static final Pred1<Sorts.Class> MarkedNameless = pred("core.V91", "MarkedNameless", Class)
      .gloss("class c carries the interceptor-name marker without a usable value, so it declares no "
          + "interceptor name (core.V57); it is not skipped (core.V33) and cannot be loaded (core.A52)")
      .origin("io.eventbob.core/docs/architecture.md §4 \"declares no or a blank interceptor name\"");

  static final Pred2<Sorts.Name, Sorts.Handler> InterceptedAs =
      pred("core.V92", "InterceptedAs", Name, Handler)
      .gloss("the loader returns intercepted capability w under capability name n, a name it binds "
          + "(core.V15) or a built-in one (core.V88); for a name it binds, w wraps, or is, the context "
          + "class loader decorator of the bound handler (core.V5, core.V70); not a fluent")
      .origin("io.eventbob.core/docs/architecture.md §4 \"each capability name, built-in or from a JAR, "
          + "is registered as an intercepted capability with the interceptors\"");

  static final Pred3<Sorts.Handler, Nat, Sorts.Class> StepIs =
      pred("core.V93", "StepIs", Handler, NATURAL, Class)
      .gloss("the interceptor at step k of intercepted capability w is the instance the loader created "
          + "from interceptor class c")
      .origin("io.eventbob.core/docs/architecture.md §3 \"a handler that wraps one handler with the "
          + "interceptors that apply to it, in listed order\"");

  static final Fn1<Sorts.Event, Sorts.Result> resultOf = func("core.V94", "ret", Event, Result)
      .gloss("the result that a step's returning event e is; a result is an event returned or a failure "
          + "thrown (core.A49)")
      .origin("io.eventbob.core/docs/domain_spec.md §2 \"Its result is the event returned or the failure "
          + "thrown\"");

  static final Pred1<Sorts.InterceptorName> Warned = pred("core.V95", "Warned", InterceptorName)
      .gloss("the loader has logged a warning naming interceptor name x; not a fluent")
      .origin("io.eventbob.core/docs/architecture.md §4 \"one that no aspect lists is logged as a warning "
          + "naming its interceptor name\"");

  // ---------------------------------------------------------------------------------------------
  // Symbols that a definition or a Transformation introduces. Java cannot refer to a field before
  // its declaration, and the theory does (core.V33 uses core.V57). So each symbol is declared here
  // and its statement follows below.
  // ---------------------------------------------------------------------------------------------

  static final Pred1<Sorts.Class> Skipped = symbol("Skipped", Class);  // core.V33
  static final Pred1<Sorts.State> DiscoveryComplete = symbol("DiscoveryComplete", State);  // core.V34
  static final Pred2<Sorts.State, Sorts.Event> Miss = symbol("Miss", State, Event);  // core.V35
  static final Pred0 InvalidJars = symbol("InvalidJars");  // core.V43
  static final Pred2<Sorts.State, Sorts.State> ScanAny = symbol("ScanAny", State, State);  // core.V44
  static final Pred2<Sorts.State, Sorts.State> InstantiateAny =
      symbol("InstantiateAny", State, State);  // core.V45
  static final Pred4<Sorts.State, Sorts.State, Sorts.Event, Sorts.Event> Finish =
      symbol("Finish", State, State, Event, Event);  // core.V46
  static final Pred2<Sorts.State, Sorts.State> StartMicrolith =
      symbol("StartMicrolith", State, State);  // core.V47
  static final Pred2<Sorts.State, Sorts.State> StartupAborted =
      symbol("StartupAborted", State, State);  // core.V48
  static final Pred4<Sorts.State, Sorts.State, Sorts.Event, Sorts.Event> RouteInbound =
      symbol("RouteInbound", State, State, Event, Event);  // core.V49
  static final Pred5<Sorts.State, Sorts.State, Sorts.Event, Sorts.Event, Sorts.Event> Delegate =
      symbol("Delegate", State, State, Event, Event, Event);  // core.V50
  static final Pred3<Sorts.AspectsConfiguration, Sorts.Name, Sorts.InterceptorName> AppliesTo =
      symbol("AppliesTo", AspectsConfiguration, Name, InterceptorName);  // core.V63
  static final Pred2<Sorts.AspectsDeclaration, Nat> Faulty =
      symbol("Faulty", AspectsDeclaration, NATURAL);  // core.V64
  static final Pred2<Sorts.Invocation, Nat> Ends = symbol("Ends", Invocation, NATURAL);  // core.V86
  static final Pred2<Sorts.Invocation, Nat> FailsOnEvent =
      symbol("FailsOnEvent", Invocation, NATURAL);  // core.V87
  static final Pred3<Sorts.State, Sorts.State, Sorts.Jar> ScanJarForHandlers =
      symbol("ScanJarForHandlers", State, State, Jar);  // core.T1
  static final Pred4<Sorts.State, Sorts.State, Sorts.Class, Sorts.Handler> InstantiateHandler =
      symbol("InstantiateHandler", State, State, Class, Handler);  // core.T2
  static final Pred4<Sorts.State, Sorts.State, Sorts.Event, Sorts.Event> ProduceErrorEnvelope =
      symbol("ProduceErrorEnvelope", State, State, Event, Event);  // core.T3
  static final Pred3<Sorts.State, Sorts.State, Sorts.Event> RouteEventBegin =
      symbol("RouteEvent.begin", State, State, Event);  // core.T4
  static final Pred4<Sorts.State, Sorts.State, Sorts.Event, Sorts.Event> RouteEventEnd =
      symbol("RouteEvent.end", State, State, Event, Event);  // core.T5
  static final Pred2<Sorts.State, Sorts.State> ShutdownMicrolith =
      symbol("ShutdownMicrolith", State, State);  // core.T6
  static final Pred2<Sorts.State, Sorts.State> AbortStartup =
      symbol("AbortStartup", State, State);  // core.T7

  // ---------------------------------------------------------------------------------------------
  // §0. Identity
  // ---------------------------------------------------------------------------------------------

  static final Identity identityArtifactId = identity("core.I1", "artifactId", "io.eventbob.core")
      .origin("io.eventbob.core/pom.xml <artifactId>");

  static final Identity identityPackaging = identity("core.I2", "packaging", "jar")
      .origin("io.eventbob.core/pom.xml <packaging>");

  static final Identity identityKind = identity("core.I3", "kind", "Event Routing Core context")
      .origin("io.eventbob.core/docs/domain_spec.md §3 \"Context: Event Routing Core\"");

  // ---------------------------------------------------------------------------------------------
  // §1. Imports
  // ---------------------------------------------------------------------------------------------

  static final None noImports = none("core.U0");

  // ---------------------------------------------------------------------------------------------
  // §2. Signature
  // Sorts, functions, predicates and constants are declared above. The definitions follow.
  // ---------------------------------------------------------------------------------------------

  static final Def skippedDefinition = def("core.V33")
      .forAll(javaClass)
      .define(Skipped.of(javaClass))
      .as(not(exists(capabilityName).that(Declares.of(javaClass, capabilityName)))
              .and(not(exists(interceptorName).that(DeclaresInterceptorName.of(javaClass, interceptorName))))
              .and(not(MarkedNameless.of(javaClass))))
      .gloss("a class is skipped iff it carries no capability declaration and no interceptor-name "
          + "marker, usable or not (core.V91)")
      .origin("io.eventbob.core/docs/domain_spec.md §5 \"a class with neither is skipped, not a hard "
          + "failure\"");

  static final Def discoveryCompleteDefinition = def("core.V34")
      .forAll(state)
      .define(DiscoveryComplete.of(state))
      .as(forAll(javaClass, jar).that(
              InJar.of(javaClass, jar).and(not(Skipped.of(javaClass)))
                  .implies(Discovered.of(state, javaClass))))
      .gloss("the discovery phase is complete in s iff every capability class and every interceptor "
          + "class of every JAR is discovered in s")
      .origin("io.eventbob.core/docs/domain_spec.md §2 \"JARs are scanned and their capability-annotated "
          + "classes and the classes that declare an interceptor name are identified\"");

  static final Def missDefinition = def("core.V35")
      .forAll(state, event)
      .define(Miss.of(state, event))
      .as(not(exists(handler).that(Registered.of(state, targetOf.of(event), handler))))
      .gloss("a routing miss: in s the router holds no handler under the target of e")
      .origin("io.eventbob.core/docs/architecture.md §4 \"no registration for the target name\"");

  // A scheme: one definition per fluent. The formula is kept as text; the fluent set is data.
  static final FluentScheme<Sorts.State> fluents = fluentScheme("core.V37", State,
          "∀s,s'. Keeps_P(s,s') ↔ ∀x̄. P(s,x̄) ↔ P(s',x̄), for each fluent P ∈ F = {Discovered, "
          + "Instantiated, Bound, CreatedFor, Closed, Registered, InFlight, GraceElapsed, RouterClosed, "
          + "LoaderClosed, Aborted, ShutdownInterrupted}")
      .fluents(Discovered, Instantiated, Bound, CreatedFor, Closed, Registered, InFlight, GraceElapsed,
          RouterClosed, LoaderClosed, Aborted, ShutdownInterrupted)
      .gloss("Keeps∖S(s,s') abbreviates the conjunction of Keeps_P(s,s') over every P ∈ F∖S; it is the "
          + "explicit frame of each post")
      .origin("method: frame abbreviation for §4 posts");

  static final Def invalidJarsDefinition = def("core.V43")
      .define(InvalidJars)
      .as((exists(javaClass1, javaClass2, jar1, jar2, capabilityName).that(
              InJar.of(javaClass1, jar1)
                  .and(InJar.of(javaClass2, jar2))
                  .and(javaClass1.ne(javaClass2).or(jar1.ne(jar2)))
                  .and(Declares.of(javaClass1, capabilityName))
                  .and(Declares.of(javaClass2, capabilityName))))
              .or(exists(javaClass, jar).that(
                      InJar.of(javaClass, jar)
                          .and(not(Skipped.of(javaClass)))
                          .and(not(Loadable.of(javaClass))
                                  .or((exists(capabilityName).that(Declares.of(javaClass, capabilityName)))
                                          .and(not(ImplementsHandler.of(javaClass)))))))
              .or(exists(jar).that(
                      forAll(javaClass).that(InJar.of(javaClass, jar).implies(Skipped.of(javaClass)))))
              .or(exists(javaClass1, javaClass2, jar1, jar2, interceptorName).that(
                      InJar.of(javaClass1, jar1)
                          .and(InJar.of(javaClass2, jar2))
                          .and(javaClass1.ne(javaClass2).or(jar1.ne(jar2)))
                          .and(DeclaresInterceptorName.of(javaClass1, interceptorName))
                          .and(DeclaresInterceptorName.of(javaClass2, interceptorName))))
              .or(exists(javaClass, jar, capabilityName, builtInHandler).that(
                      InJar.of(javaClass, jar)
                          .and(Declares.of(javaClass, capabilityName))
                          .and(BuiltIn.of(capabilityName, builtInHandler))))
              .or(exists(aspectIndex, interceptorName).that(
                      Lists.of(loaderAspectsConfiguration, aspectIndex, interceptorName)
                          .and(not(exists(javaClass, jar).that(
                                      InJar.of(javaClass, jar)
                                          .and(DeclaresInterceptorName.of(javaClass, interceptorName))))))))
      .gloss("some JAR set fails a check made before anything is created: a duplicate capability name; a "
          + "capability class or an interceptor class that cannot be loaded (core.V12), or a capability "
          + "class that is not a handler; a JAR with neither a capability class nor an interceptor "
          + "class; a duplicate interceptor name; a JAR capability with a built-in capability's name; "
          + "or an aspect of the loader's aspects configuration that lists an interceptor name no JAR "
          + "contributes")
      .origin("io.eventbob.core/docs/architecture.md §4 \"Alternate: invalid JAR\"; \"Alternate: unknown "
          + "interceptor name\"");

  static final Def scanAnyDefinition = def("core.V44")
      .forAll(state, nextState)
      .define(ScanAny.of(state, nextState))
      .as(exists(jar).that(ScanJarForHandlers.of(state, nextState, jar)))
      .gloss("a scan of some JAR")
      .origin("method: abbreviation over core.T1");

  static final Def instantiateAnyDefinition = def("core.V45")
      .forAll(state, nextState)
      .define(InstantiateAny.of(state, nextState))
      .as(exists(javaClass, handler).that(InstantiateHandler.of(state, nextState, javaClass, handler)))
      .gloss("an instantiation of some discovered class")
      .origin("method: abbreviation over core.T2");

  static final Def finishDefinition = def("core.V46")
      .forAll(state, nextState, event, resultEvent)
      .define(Finish.of(state, nextState, event, resultEvent))
      .as(RouteEventEnd.of(state, nextState, event, resultEvent)
              .or(ProduceErrorEnvelope.of(state, nextState, event, resultEvent)))
      .gloss("the routing of e completes with result r")
      .origin("method: abbreviation over core.T5 and core.T3");

  static final Def startMicrolithDefinition = def("core.V47", TC)
      .forAll(state, nextState)
      .define(StartMicrolith.of(state, nextState))
      .as(exists(midState).that(
              ScanAny.star().of(state, midState)
                  .and(DiscoveryComplete.of(midState))
                  .and(InstantiateAny.star().of(midState, nextState))
                  .and(forAll(javaClass).that(
                          Discovered.of(nextState, javaClass)
                              .implies(exists(handler).that(
                                      Instantiated.of(nextState, handler)
                                          .and(classOf.of(handler).eq(javaClass))))))))
      .gloss("R* is the reflexive-transitive closure of R; every JAR is scanned, then every discovered "
          + "class, interceptor class or capability class, is instantiated once; the loader then "
          + "returns the bound capabilities with the built-in ones (core.V88)")
      .origin("io.eventbob.core/docs/architecture.md §4 \"Infrastructure creates a router instance, loads "
          + "handlers from one or more sources\"");

  static final Def startupAbortedDefinition = def("core.V48", TC)
      .forAll(state, nextState)
      .define(StartupAborted.of(state, nextState))
      .as(exists(midState).that(
              union(ScanAny, InstantiateAny).star().of(state, midState)
                  .and(AbortStartup.of(midState, nextState))))
      .gloss("loading proceeds for some steps and then aborts")
      .origin("io.eventbob.core/docs/architecture.md §4 \"loading aborts, naming the JAR, and closes the "
          + "class loaders it opened\"");

  static final Def routeInboundDefinition = def("core.V49", TC)
      .forAll(state, nextState, event, resultEvent)
      .define(RouteInbound.of(state, nextState, event, resultEvent))
      .as((exists(midState, laterState).that(
              RouteEventBegin.of(state, midState, event)
                  .and(Step.star().of(midState, laterState))
                  .and(Finish.of(laterState, nextState, event, resultEvent))))
              .or(Miss.of(state, event).and(Finish.of(state, nextState, event, resultEvent))))
      .gloss("a routed event either starts a handler and later completes, or misses and completes on the "
          + "error path")
      .origin("io.eventbob.core/docs/architecture.md §4 \"The router receives an event, resolves the "
          + "target capability, and delivers the event to the registered\"");

  static final Def delegateDefinition = def("core.V50", TC)
      .forAll(state, nextState, event1, event2, resultEvent)
      .define(Delegate.of(state, nextState, event1, event2, resultEvent))
      .as(InFlight.of(state, event1)
              .and(RouteInbound.of(state, nextState, event2, resultEvent))
              .and(InFlight.of(nextState, event1)))
      .gloss("while the handler of e1 runs, its outbound event e2 is routed by the same router")
      .origin("io.eventbob.core/docs/architecture.md §4 \"A running handler dispatches an outbound event "
          + "to another capability within the same microlith\"");

  static final Def appliesToDefinition = def("core.V63")
      .forAll(aspectsConfig, capabilityName, interceptorName)
      .define(AppliesTo.of(aspectsConfig, capabilityName, interceptorName))
      .as(exists(aspectIndex).that(
              Selected.of(aspectsConfig, capabilityName, aspectIndex)
                  .and(Lists.of(aspectsConfig, aspectIndex, interceptorName))))
      .gloss("under g, interceptor name x applies to capability name n iff the selected aspect lists x; "
          + "an aspect with an empty list, or no selected aspect, applies none")
      .origin("io.eventbob.core/docs/domain_spec.md §2 \"exactly the interceptors it lists apply, in "
          + "listed order\"");

  static final Def faultyDefinition = def("core.V64")
      .forAll(aspectsDecl, aspectIndex)
      .define(Faulty.of(aspectsDecl, aspectIndex))
      .as(BadPattern.of(aspectsDecl, aspectIndex)
              .or(BadEntry.of(aspectsDecl, aspectIndex))
              .or(exists(interceptorName).that(ListsTwice.of(aspectsDecl, aspectIndex, interceptorName))))
      .gloss("the aspect at position p of d is absent, has an absent, blank or invalid capability-name "
          + "pattern, has no interceptor-name list, lists an absent or blank interceptor name, or lists "
          + "one interceptor name twice; one name listed by two aspects is no fault")
      .origin("io.eventbob.core/docs/domain_spec.md §5 \"an absent aspect, an absent, blank or invalid "
          + "capability-name pattern, an absent interceptor-name list, an absent or blank interceptor "
          + "name, or an interceptor name listed twice in one aspect fails its creation\"");

  static final Def endsDefinition = def("core.V86")
      .forAll(invocation, position)
      .define(Ends.of(invocation, position))
      .as(num(1).le(position)
              .and(position.le(interceptorCount.of(interceptedCapabilityOf.of(invocation))))
              .and(not(PassesOn.of(invocation, position)))
              .and(exists(result).that(
                      Leaves.of(invocation, position, result).and(not(IsFailure.of(result))))))
      .gloss("in v, the interceptor at step k ends the invocation: it returns without passing the event "
          + "on")
      .origin("io.eventbob.core/docs/architecture.md §4 \"it returns without passing the event on\"");

  static final Def failsOnEventDefinition = def("core.V87")
      .forAll(invocation, position)
      .define(FailsOnEvent.of(invocation, position))
      .as(num(1).le(position)
              .and(position.le(interceptorCount.of(interceptedCapabilityOf.of(invocation))))
              .and(not(PassesOn.of(invocation, position)))
              .and(exists(result).that(Leaves.of(invocation, position, result).and(IsFailure.of(result)))))
      .gloss("in v, the interceptor at step k fails on the event: it throws before passing the event on")
      .origin("io.eventbob.core/docs/architecture.md §4 \"it throws before passing the event on\"");

  // ---------------------------------------------------------------------------------------------
  // §3. Axioms
  // ---------------------------------------------------------------------------------------------

  static final Axiom boundHandlerDeclaresACapability = axiom("core.A1", FOL)
      .forAll(state, capabilityName, handler)
      .given(Bound.of(state, capabilityName, handler))
      .then(exists(capabilityName2).that(Declares.of(classOf.of(handler), capabilityName2)))
      .gloss("The loader maps a name only to a handler whose class carries a capability declaration; an "
          + "interceptor instance is never bound.")
      .origin("io.eventbob.core/docs/domain_spec.md §5 \"the loader must not register any handler that "
          + "does not carry\"; \"this rule covers handlers discovered from JARs, not built-in "
          + "capabilities\"");

  static final Axiom skippedClassIsNeverDiscovered = axiom("core.A2", FOL)
      .forAll(state, javaClass)
      .given(Skipped.of(javaClass))
      .then(not(Discovered.of(state, javaClass)))
      .gloss("A class that carries no capability declaration and declares no interceptor name is never "
          + "discovered.")
      .origin("io.eventbob.core/docs/domain_spec.md §5 \"a class with neither is skipped, not a hard "
          + "failure\"");

  static final Axiom discoveredClassIsSeenByItsJarClassLoader = axiom("core.A3", FOL)
      .forAll(state, javaClass, jar)
      .given(Discovered.of(state, javaClass))
      .and(InJar.of(javaClass, jar))
      .then(exists(classLoader).that(
                CreatedFor.of(state, classLoader, jar).and(Sees.of(classLoader, javaClass))))
      .gloss("A discovered class, a capability class or an interceptor class, is loaded by the isolated "
          + "class loader of its JAR.")
      .origin("io.eventbob.core/docs/domain_spec.md §2 \"loaded by the JAR's isolated class loader\"");

  static final Axiom oneClassLoaderPerJar = axiom("core.A4", FOL)
      .forAll(state, classLoader1, classLoader2, jar)
      .given(CreatedFor.of(state, classLoader1, jar))
      .and(CreatedFor.of(state, classLoader2, jar))
      .then(classLoader1.eq(classLoader2))
      .gloss("At most one isolated class loader exists per JAR, whatever the JAR contributes.")
      .origin("io.eventbob.core/docs/domain_spec.md §5 \"the loader must create exactly one isolated "
          + "class loader per JAR\"");

  static final Axiom oneJarPerClassLoader = axiom("core.A5", FOL)
      .forAll(state, classLoader, jar1, jar2)
      .given(CreatedFor.of(state, classLoader, jar1))
      .and(CreatedFor.of(state, classLoader, jar2))
      .then(jar1.eq(jar2))
      .gloss("No isolated class loader serves two JARs.")
      .origin("io.eventbob.core/docs/domain_spec.md §5 \"sharing class loaders across JARs is forbidden\"");

  static final Axiom instantiationOnlyAfterDiscoveryCompletes = axiom("core.A6", FOL)
      .forAll(state, handler)
      .given(Instantiated.of(state, handler))
      .then(DiscoveryComplete.of(state))
      .gloss("A handler or an interceptor is instantiated only in states where discovery is complete "
          + "across all JARs.")
      .origin("io.eventbob.core/docs/domain_spec.md §5 \"the discovery phase must complete across all "
          + "JARs before any handler or\"");

  static final Axiom duplicateCapabilityNameAcrossClassesBlocksInstantiation = axiom("core.A7", FOL)
      .forAll(state, handler, javaClass1, javaClass2, jar1, jar2, capabilityName)
      .given(InJar.of(javaClass1, jar1))
      .and(InJar.of(javaClass2, jar2))
      .and(javaClass1.ne(javaClass2))
      .and(Declares.of(javaClass1, capabilityName))
      .and(Declares.of(javaClass2, capabilityName))
      .then(not(Instantiated.of(state, handler)))
      .gloss("If two distinct JAR classes declare the same capability name, nothing is ever "
          + "instantiated.")
      .origin("io.eventbob.core/docs/domain_spec.md §5 \"duplicate capability names and "
          + "capability-annotated classes\"");

  static final Axiom unloadableClassBlocksInstantiation = axiom("core.A8", FOL)
      .forAll(state, handler, javaClass, jar)
      .given(InJar.of(javaClass, jar))
      .and(not(Skipped.of(javaClass)))
      .and(not(Loadable.of(javaClass)))
      .then(not(Instantiated.of(state, handler)))
      .gloss("If a capability class or an interceptor class of a JAR cannot be loaded (core.V12), "
          + "nothing is ever instantiated.")
      .origin("io.eventbob.core/docs/domain_spec.md §5 \"capability-annotated classes that cannot be "
          + "loaded\"; \"classes that declare an interceptor name and cannot be loaded\"");

  static final Axiom jarContributingNothingBlocksInstantiation = axiom("core.A9", FOL)
      .forAll(state, handler, jar)
      .given(forAll(javaClass).that(InJar.of(javaClass, jar).implies(Skipped.of(javaClass))))
      .then(not(Instantiated.of(state, handler)))
      .gloss("If some JAR holds neither a capability class nor an interceptor class, nothing is ever "
          + "instantiated.")
      .origin("io.eventbob.core/docs/architecture.md §3 \"creates interceptors and capabilities only "
          + "after every JAR passes these checks\"; io.eventbob.core/docs/domain_spec.md §5 \"a JAR in "
          + "which every class is skipped contributes neither a capability nor an interceptor and "
          + "aborts startup\"");

  static final Axiom duplicateCapabilityNameAcrossJarsBlocksInstantiation = axiom("core.A10", FOL)
      .forAll(state, handler, javaClass1, javaClass2, jar1, jar2, capabilityName)
      .given(InJar.of(javaClass1, jar1))
      .and(InJar.of(javaClass2, jar2))
      .and(jar1.ne(jar2))
      .and(Declares.of(javaClass1, capabilityName))
      .and(Declares.of(javaClass2, capabilityName))
      .then(not(Instantiated.of(state, handler)))
      .gloss("If classes in two different JARs declare the same capability name, nothing is ever "
          + "instantiated.")
      .origin("io.eventbob.core/docs/architecture.md §5 \"duplicate capability names across capabilities "
          + "JARs must cause a hard\"");

  static final Axiom oneInstancePerClass = axiom("core.A11", FOL)
      .forAll(state, handler1, handler2)
      .given(Instantiated.of(state, handler1))
      .and(Instantiated.of(state, handler2))
      .and(classOf.of(handler1).eq(classOf.of(handler2)))
      .then(handler1.eq(handler2))
      .gloss("The loader instantiates each discovered class, handler or interceptor, at most once.")
      .origin("io.eventbob.core/docs/domain_spec.md §2 \"discovered interceptor classes and discovered "
          + "handler classes are instantiated exactly once\"");

  static final Axiom namesOfOneClassShareOneInstance = axiom("core.A12", FOL)
      .forAll(state, capabilityName1, capabilityName2, handler1, handler2)
      .given(Bound.of(state, capabilityName1, handler1))
      .and(Bound.of(state, capabilityName2, handler2))
      .and(classOf.of(handler1).eq(classOf.of(handler2)))
      .then(handler1.eq(handler2))
      .gloss("All names bound to handlers of one class share a single instance; the intercepted "
          + "capability the loader registers per name around it is read through (core.V15).")
      .origin("io.eventbob.core/docs/domain_spec.md §2 \"instantiated once and shared across all its "
          + "registrations\"; \"is registered as an intercepted capability around that shared "
          + "instance\"");

  static final Axiom jarClassLoaderClosesOnlyAfterRouterCloses = axiom("core.A13", FOL)
      .forAll(state, classLoader, jar, capabilityName, handler)
      .given(Closed.of(state, classLoader))
      .and(CreatedFor.of(state, classLoader, jar))
      .and(Registered.of(state, capabilityName, handler))
      .and(InJar.of(classOf.of(handler), jar))
      .then(RouterClosed.of(state))
      .gloss("The class loader of a JAR whose handler the router holds is closed only when the router is "
          + "closed. core.A54 states the same for the JAR of an interceptor that applies to a "
          + "capability the router holds.")
      .origin("io.eventbob.core/docs/domain_spec.md §5 \"its isolated class loader is closed only after "
          + "the router is closed\"");

  static final Axiom everyRoutingCompletesWithAnEvent = axiom("core.A14", FOL)
      .forAll(state, event)
      .that(exists(resultEvent).that(Routes.of(state, event, resultEvent)))
      .gloss("Routing any event in any state completes with an event.")
      .origin("io.eventbob.core/docs/domain_spec.md §2 \"the router always returns a valid event\"");

  static final Axiom missIsAFailure = axiom("core.A15", FOL)
      .forAll(state, event)
      .given(Miss.of(state, event))
      .then(Fails.of(state, event))
      .gloss("A routing miss is a routing failure.")
      .origin("io.eventbob.core/docs/architecture.md §2 \"if no registration exists an error path is "
          + "taken\"");

  static final Axiom callbackEventIsTheResultOnAMiss = axiom("core.A16", FOL)
      .forAll(state, event, resultEvent)
      .given(Miss.of(state, event))
      .and(CallbackReturns.of(state, event, resultEvent))
      .then(Routes.of(state, event, resultEvent))
      .gloss("On a routing miss, a non-null event returned by the error callback is the routing result.")
      .origin("io.eventbob.core/docs/architecture.md §4 \"non-null event that becomes the result\"");

  static final Axiom failureWithoutCallbackEventGivesErrorEnvelope = axiom("core.A17", FOL)
      .forAll(state, event)
      .given(Fails.of(state, event))
      .and(not(exists(resultEvent).that(CallbackReturns.of(state, event, resultEvent))))
      .then(exists(resultEvent).that(
                Routes.of(state, event, resultEvent).and(ErrorEnvelope.of(event, resultEvent))))
      .gloss("On a routing failure whose error callback returns null or throws, the result is an error "
          + "envelope built from the original event.")
      .origin("io.eventbob.core/docs/domain_spec.md §5 \"an error envelope must be produced from the "
          + "original event\"");

  static final Axiom inFlightAfterCloseMeansGraceElapsed = axiom("core.A18", FOL)
      .forAll(state, event)
      .given(RouterClosed.of(state))
      .and(InFlight.of(state, event))
      .then(GraceElapsed.of(state))
      .gloss("Once the router's close has returned, a handler still in flight implies the grace period "
          + "elapsed.")
      .origin("io.eventbob.core/docs/architecture.md §5 \"awaits in-flight handlers that finish within "
          + "the shutdown grace\"");

  static final Axiom loaderClosesOnlyAfterRouterCloses = axiom("core.A19", FOL)
      .forAll(state, capabilityName, handler)
      .given(LoaderClosed.of(state))
      .and(Registered.of(state, capabilityName, handler))
      .then(RouterClosed.of(state))
      .gloss("While the router holds a handler, the capabilities JAR loader is closed only after the "
          + "router is closed, so in-flight handlers can still load classes from their JARs.")
      .origin("io.eventbob.core/docs/architecture.md §5 \"the router is closed before the capabilities "
          + "JAR loader, so in-flight handlers can still load classes from their JARs\"");

  static final Axiom coreDependsOnlyOnCoreAndJdk = axiom("core.A20", FOL)
      .forAll(javaClass, otherClass)
      .given(InCore.of(javaClass))
      .and(DependsOn.of(javaClass, otherClass))
      .then(InCore.of(otherClass).or(InJdk.of(otherClass)))
      .gloss("A type of this module imports only types of this module or of the JDK.")
      .origin("io.eventbob.core/docs/architecture.md §5 \"this module depends only on the JDK\"");

  static final Axiom loadingLayerIsNotPublic = axiom("core.A21", FOL)
      .forAll(javaClass)
      .given(InLoadingLayer.of(javaClass))
      .then(not(Public.of(javaClass)))
      .gloss("No Loading Implementations type is public.")
      .origin("io.eventbob.core/docs/architecture.md §5 \"the context class loader decorator are hidden\"");

  static final Axiom everyJarClassLoaderSeesCoreTypes = axiom("core.A22", FOL)
      .forAll(state, classLoader, jar, javaClass)
      .given(CreatedFor.of(state, classLoader, jar))
      .and(InCore.of(javaClass))
      .then(Sees.of(classLoader, javaClass))
      .gloss("Every isolated class loader sees this module's types as resolved from the host.")
      .origin("io.eventbob.core/docs/architecture.md §5 \"io.eventbob.core classes always resolve from "
          + "the host\"");

  static final Axiom jarClassLoaderSeesNoOtherJar = axiom("core.A23", FOL)
      .forAll(state, classLoader, jar, otherJar, javaClass)
      .given(CreatedFor.of(state, classLoader, jar))
      .and(Sees.of(classLoader, javaClass))
      .and(InJar.of(javaClass, otherJar))
      .then(otherJar.eq(jar))
      .gloss("The class loader of one JAR sees no class of another JAR.")
      .origin("io.eventbob.core/docs/architecture.md §5 \"no JAR sees another JAR's classes\"");

  static final Axiom throwingCallbackReturnsNoEvent = axiom("core.A24", FOL)
      .forAll(state, event)
      .given(CallbackThrows.of(state, event))
      .then(not(exists(resultEvent).that(CallbackReturns.of(state, event, resultEvent))))
      .gloss("An error callback that throws returns no event.")
      .origin("io.eventbob.core/docs/domain_spec.md §2 \"the caller's error callback returns null or "
          + "itself fails\"");

  // ---------------------------------------------------------------------------------------------
  // §4. Transformations
  // ---------------------------------------------------------------------------------------------

  static final StepDef scanJarForHandlersStep =
      step("core.T1", ScanJarForHandlers.of(state, nextState, jar))
      .pre(not(Aborted.of(state)))
      .and(not(LoaderClosed.of(state)))
      .and(not(exists(classLoader).that(CreatedFor.of(state, classLoader, jar))))
      .and(exists(javaClass).that(InJar.of(javaClass, jar).and(not(Skipped.of(javaClass)))))
      .and(forAll(javaClass).that(
                InJar.of(javaClass, jar).and(not(Skipped.of(javaClass))).implies(Loadable.of(javaClass))))
      .and(forAll(javaClass, capabilityName).that(
                InJar.of(javaClass, jar).and(Declares.of(javaClass, capabilityName))
                    .implies(ImplementsHandler.of(javaClass)
                            .and(not(exists(builtInHandler).that(BuiltIn.of(capabilityName, builtInHandler)))))))
      .and(forAll(javaClass, otherClass, capabilityName).that(
                InJar.of(javaClass, jar)
                    .and(Declares.of(javaClass, capabilityName))
                    .and(Declares.of(otherClass, capabilityName))
                    .and(InJar.of(otherClass, jar).or(Discovered.of(state, otherClass)))
                    .implies(javaClass.eq(otherClass))))
      .and(forAll(javaClass, otherClass, interceptorName).that(
                InJar.of(javaClass, jar)
                    .and(DeclaresInterceptorName.of(javaClass, interceptorName))
                    .and(DeclaresInterceptorName.of(otherClass, interceptorName))
                    .and(InJar.of(otherClass, jar).or(Discovered.of(state, otherClass)))
                    .implies(javaClass.eq(otherClass))))
      .post(exists(classLoader).that(
                not(exists(otherJar).that(CreatedFor.of(state, classLoader, otherJar)))
                    .and(not(Closed.of(state, classLoader)))
                    .and(forAll(javaClass).that(
                            InJar.of(javaClass, jar).implies(Sees.of(classLoader, javaClass))))
                    .and(forAll(classLoader2, otherJar).that(
                            CreatedFor.of(nextState, classLoader2, otherJar)
                                .iff(CreatedFor.of(state, classLoader2, otherJar)
                                        .or(classLoader2.eq(classLoader).and(otherJar.eq(jar))))))
                    .and(forAll(javaClass).that(
                            Discovered.of(nextState, javaClass)
                                .iff(Discovered.of(state, javaClass)
                                        .or(InJar.of(javaClass, jar).and(not(Skipped.of(javaClass)))))))
                    .and(fluents.keepsExcept(CreatedFor, Discovered).of(state, nextState))))
      .gloss("A valid JAR gets a fresh isolated class loader, and its capability classes and interceptor "
          + "classes become discovered; a JAR that contributes only interceptors is scanned like any "
          + "other.")
      .origin("io.eventbob.core/docs/domain_spec.md §2 \"traverse all class files in a JAR\"; \"and the "
          + "classes that carry the interceptor-name annotation\"");

  static final StepDef instantiateHandlerStep =
      step("core.T2", InstantiateHandler.of(state, nextState, javaClass, handler))
      .pre(not(Aborted.of(state)))
      .and(not(InvalidJars))
      .and(DiscoveryComplete.of(state))
      .and(Discovered.of(state, javaClass))
      .and(Creatable.of(javaClass))
      .and(classOf.of(handler).eq(javaClass))
      .and(not(exists(anyHandler).that(
                    Instantiated.of(state, anyHandler).and(classOf.of(anyHandler).eq(javaClass)))))
      .post(forAll(anyHandler).that(
                Instantiated.of(nextState, anyHandler)
                    .iff(Instantiated.of(state, anyHandler).or(anyHandler.eq(handler)))))
      .and(forAll(capabilityName, anyHandler).that(
                Bound.of(nextState, capabilityName, anyHandler)
                    .iff(Bound.of(state, capabilityName, anyHandler)
                            .or(anyHandler.eq(handler).and(Declares.of(javaClass, capabilityName))))))
      .and(fluents.keepsExcept(Instantiated, Bound).of(state, nextState))
      .gloss("One instance of a discovered class is created and bound under every capability name the "
          + "class declares; an interceptor class declares none, so its instance is bound under no "
          + "name.")
      .origin("io.eventbob.core/docs/domain_spec.md §2 \"construct a single handler instance from a "
          + "discovered handler class\"; \"discovered interceptor classes and discovered handler "
          + "classes are instantiated exactly once\"");

  static final StepDef produceErrorEnvelopeStep =
      step("core.T3", ProduceErrorEnvelope.of(state, nextState, event, resultEvent))
      .pre(InFlight.of(state, event).or(Miss.of(state, event).and(not(RouterClosed.of(state)))))
      .and(Fails.of(state, event))
      .and(not(exists(anyEvent).that(CallbackReturns.of(state, event, anyEvent))))
      .post(ErrorEnvelope.of(event, resultEvent))
      .and(Routes.of(state, event, resultEvent))
      .and(forAll(anyEvent).that(
                InFlight.of(nextState, anyEvent).iff(InFlight.of(state, anyEvent).and(anyEvent.ne(event)))))
      .and(fluents.keepsExcept(InFlight).of(state, nextState))
      .gloss("A routing failure whose callback returns no event completes with an error envelope built "
          + "from the original event.")
      .origin("io.eventbob.core/docs/domain_spec.md §2 \"construct a fallback routing envelope from the "
          + "original event and the routing failure\"");

  static final StepDef routeEventBeginStep = step("core.T4", RouteEventBegin.of(state, nextState, event))
      .pre(not(RouterClosed.of(state)))
      .and(not(Miss.of(state, event)))
      .and(not(InFlight.of(state, event)))
      .post(forAll(anyEvent).that(
                InFlight.of(nextState, anyEvent).iff(InFlight.of(state, anyEvent).or(anyEvent.eq(event)))))
      .and(fluents.keepsExcept(InFlight).of(state, nextState))
      .gloss("The router finds the handler registered under the target of e and starts it on a virtual "
          + "thread.")
      .origin("io.eventbob.core/docs/architecture.md §4 \"handler found by capability name; executed on a "
          + "virtual thread\"");

  static final StepDef routeEventEndStep =
      step("core.T5", RouteEventEnd.of(state, nextState, event, resultEvent))
      .pre(InFlight.of(state, event).or(Miss.of(state, event).and(not(RouterClosed.of(state)))))
      .and(Routes.of(state, event, resultEvent))
      .and(not(Fails.of(state, event)
                    .and(not(exists(anyEvent).that(CallbackReturns.of(state, event, anyEvent))))))
      .post(forAll(anyEvent).that(
                InFlight.of(nextState, anyEvent).iff(InFlight.of(state, anyEvent).and(anyEvent.ne(event)))))
      .and(fluents.keepsExcept(InFlight).of(state, nextState))
      .gloss("The routing of e completes with a handler result or a callback result.")
      .origin("io.eventbob.core/docs/architecture.md §4 \"result event returned asynchronously\"");

  static final StepDef shutdownMicrolithStep = step("core.T6", ShutdownMicrolith.of(state, nextState))
      .pre(not(RouterClosed.of(state)))
      .post(RouterClosed.of(nextState))
      .and(LoaderClosed.of(nextState))
      .and(forAll(anyEvent).that(InFlight.of(nextState, anyEvent).implies(InFlight.of(state, anyEvent))))
      .and(GraceElapsed.of(nextState)
                .iff(GraceElapsed.of(state).or(exists(anyEvent).that(InFlight.of(nextState, anyEvent)))))
      .and(forAll(classLoader).that(
                Closed.of(nextState, classLoader)
                    .iff(Closed.of(state, classLoader)
                            .or(exists(jar).that(CreatedFor.of(state, classLoader, jar))))))
      .and(fluents.keepsExcept(RouterClosed, LoaderClosed, InFlight, GraceElapsed, Closed).of(state, nextState))
      .gloss("The router closes after its in-flight handlers complete or the grace period elapses; then "
          + "the loader closes every class loader it created.")
      .origin("io.eventbob.core/docs/architecture.md §4 \"router close is called; the virtual thread "
          + "executor is shut down\"; io.eventbob.core/docs/architecture.md §4 \"the capabilities JAR "
          + "loader is then closed, releasing its class loaders\"");

  static final StepDef abortStartupStep = step("core.T7", AbortStartup.of(state, nextState))
      .pre(not(Aborted.of(state)))
      .and(InvalidJars
                .or(exists(javaClass).that(
                        Discovered.of(state, javaClass).and(not(Creatable.of(javaClass))))))
      .post(Aborted.of(nextState))
      .and(forAll(classLoader).that(
                Closed.of(nextState, classLoader)
                    .iff(Closed.of(state, classLoader)
                            .or(exists(jar).that(CreatedFor.of(state, classLoader, jar))))))
      .and(fluents.keepsExcept(Aborted, Closed).of(state, nextState))
      .gloss("Loading aborts and closes every class loader it created.")
      .origin("io.eventbob.core/docs/domain_spec.md §2 \"does not implement the handler contract aborts "
          + "startup\"; io.eventbob.core/docs/architecture.md §4 \"loading aborts, naming the JAR, and "
          + "closes the class loaders it opened\"");

  static final Axiom stepIsOneOfTheSevenTransformations = axiom("core.A25", FOL, CLOSED_WORLD)
      .forAll(state, nextState)
      .that(Step.of(state, nextState)
                .iff((exists(jar).that(ScanJarForHandlers.of(state, nextState, jar)))
                        .or(exists(javaClass, handler).that(
                                InstantiateHandler.of(state, nextState, javaClass, handler)))
                        .or(AbortStartup.of(state, nextState))
                        .or(exists(event).that(RouteEventBegin.of(state, nextState, event)))
                        .or(exists(event, resultEvent).that(
                                RouteEventEnd.of(state, nextState, event, resultEvent)))
                        .or(exists(event, resultEvent).that(
                                ProduceErrorEnvelope.of(state, nextState, event, resultEvent)))
                        .or(ShutdownMicrolith.of(state, nextState))))
      .gloss("A core transition is one of the seven Transformations and nothing else.")
      .origin("io.eventbob.core/docs/architecture.md §4 \"Use Case: Start Microlith\" → core.T1, core.T2, "
          + "core.T7; \"Use Case: Route Inbound Event\" → core.T4, core.T5, core.T3; \"Use Case: "
          + "Delegate to Capability\" → core.T4, core.T5 nested within an in-flight event (core.V50, "
          + "core.O6); \"Use Case: Shut Down Microlith\" → core.T6");

  static final Axiom atMostOneRoutingResult = axiom("core.A26", FOL)
      .forAll(state, event, resultEvent1, resultEvent2)
      .given(Routes.of(state, event, resultEvent1))
      .and(Routes.of(state, event, resultEvent2))
      .then(resultEvent1.eq(resultEvent2))
      .gloss("Routing an event in a state completes with at most one result event.")
      .origin("io.eventbob.core/docs/architecture.md §2 \"the result is returned as an asynchronous "
          + "future\"; io.eventbob.core/docs/domain_spec.md §2 \"the router always returns a valid "
          + "event\"");

  static final Axiom callbackEventIsTheResultOnAHandlerFailure = axiom("core.A27", FOL)
      .forAll(state, event, resultEvent)
      .given(Fails.of(state, event))
      .and(not(Miss.of(state, event)))
      .and(CallbackReturns.of(state, event, resultEvent))
      .then(Routes.of(state, event, resultEvent))
      .gloss("When a handler fails, a non-null event returned by the error callback is the routing "
          + "result; an error envelope is built only when the callback returns null or throws. For a "
          + "capability the loader returns, the failing handler is its intercepted capability, an "
          + "interceptor's failure included (core.A50).")
      .origin("io.eventbob.core/docs/architecture.md §4 \"handler fails → failure propagates\"; \"error "
          + "event returned\"; io.eventbob.core/docs/domain_spec.md §2 \"because the error callback "
          + "returned null or itself threw\"");

  static final Axiom atMostOneInterceptorNamePerClass = axiom("core.A28", FOL)
      .forAll(javaClass, interceptorName, otherInterceptorName)
      .given(DeclaresInterceptorName.of(javaClass, interceptorName))
      .and(DeclaresInterceptorName.of(javaClass, otherInterceptorName))
      .then(interceptorName.eq(otherInterceptorName))
      .gloss("A class declares at most one interceptor name.")
      .origin("io.eventbob.core/docs/domain_spec.md §2 \"so a class declares at most one interceptor "
          + "name\"");

  static final Axiom listedOrderIsAStrictTotalOrder = axiom("core.A29", FOL)
      .forAll(aspectsConfig, aspectIndex, interceptorName, otherInterceptorName, thirdInterceptorName)
      .that((Lists.of(aspectsConfig, aspectIndex, interceptorName)
                .implies(AspectAt.of(aspectsConfig, aspectIndex)))
                .and(ListedBefore.of(aspectsConfig, aspectIndex, interceptorName, otherInterceptorName)
                        .implies(Lists.of(aspectsConfig, aspectIndex, interceptorName)
                                .and(Lists.of(aspectsConfig, aspectIndex, otherInterceptorName))
                                .and(not(ListedBefore.of(aspectsConfig, aspectIndex, otherInterceptorName, interceptorName)))))
                .and(ListedBefore.of(aspectsConfig, aspectIndex, interceptorName, otherInterceptorName)
                        .and(ListedBefore.of(aspectsConfig, aspectIndex, otherInterceptorName, thirdInterceptorName))
                        .implies(ListedBefore.of(aspectsConfig, aspectIndex, interceptorName, thirdInterceptorName)))
                .and(Lists.of(aspectsConfig, aspectIndex, interceptorName)
                        .and(Lists.of(aspectsConfig, aspectIndex, otherInterceptorName))
                        .and(interceptorName.ne(otherInterceptorName))
                        .implies(ListedBefore.of(aspectsConfig, aspectIndex, interceptorName, otherInterceptorName)
                                .or(ListedBefore.of(aspectsConfig, aspectIndex, otherInterceptorName, interceptorName)))))
      .gloss("The listed order of an aspect is a strict total order on the names it lists, so the list "
          + "holds each name once; the list may be empty.")
      .origin("io.eventbob.core/docs/domain_spec.md §2 \"the list may be empty and holds each name at "
          + "most once\"");

  static final Axiom firstMatchingAspectIsSelected = axiom("core.A30", FOL)
      .forAll(aspectsConfig, capabilityName, aspectIndex)
      .that(Selected.of(aspectsConfig, capabilityName, aspectIndex)
                .iff(AspectAt.of(aspectsConfig, aspectIndex)
                        .and(Matches.of(aspectsConfig, aspectIndex, capabilityName))
                        .and(not(exists(earlierAspectIndex).that(
                                    earlierAspectIndex.lt(aspectIndex)
                                        .and(AspectAt.of(aspectsConfig, earlierAspectIndex))
                                        .and(Matches.of(aspectsConfig, earlierAspectIndex, capabilityName)))))))
      .gloss("Aspect selection selects the first aspect, in declared order, whose pattern matches the "
          + "whole capability name, so at most one; an aspect with an empty list is still selected and "
          + "shadows later aspects; with no matching aspect none is selected.")
      .origin("io.eventbob.core/docs/domain_spec.md §2 \"The selected aspect is the first aspect, in "
          + "declared order, whose capability-name pattern matches the whole capability name\"; \"An "
          + "aspect with an empty list is still selected, so it shadows later aspects\"");

  static final Axiom aspectsConfigurationCreatedIffNoAspectIsFaulty = axiom("core.A31", FOL)
      .forAll(aspectsDecl)
      .that(((exists(aspectsConfig).that(CreatedFrom.of(aspectsConfig, aspectsDecl)))
                .iff(not(exists(aspectIndex).that(Faulty.of(aspectsDecl, aspectIndex)))))
                .and(forAll(aspectIndex).that(
                        CreationFails.of(aspectsDecl, aspectIndex)
                            .iff(Faulty.of(aspectsDecl, aspectIndex)
                                    .and(not(exists(earlierAspectIndex).that(
                                                earlierAspectIndex.lt(aspectIndex)
                                                    .and(Faulty.of(aspectsDecl, earlierAspectIndex)))))))))
      .gloss("An aspects configuration is created from the given aspects iff no aspect is faulty; "
          + "otherwise its creation fails naming the first faulty aspect by its position.")
      .origin("io.eventbob.core/docs/domain_spec.md §5 \"An aspects configuration is checked when it is "
          + "created\"; \"the message names the first faulty aspect by its position\"");

  static final Axiom badPatternOrRepeatedNameIsFaulty = axiom("core.A32", FOL)
      .forAll(aspectsDecl, aspectIndex, interceptorName)
      .given(BadPattern.of(aspectsDecl, aspectIndex)
                  .or(ListsTwice.of(aspectsDecl, aspectIndex, interceptorName)))
      .then(Faulty.of(aspectsDecl, aspectIndex))
      .gloss("An aspect with an absent, blank or invalid pattern, or one that lists a name twice, is "
          + "faulty.")
      .origin("io.eventbob.core/docs/domain_spec.md §5 \"an absent, blank or invalid capability-name "
          + "pattern\"; \"an interceptor name listed twice in one aspect fails its creation\"");

  static final Axiom interceptionLayerIsNotPublic = axiom("core.A33", FOL)
      .forAll(javaClass)
      .given(InInterceptionLayer.of(javaClass))
      .then(not(Public.of(javaClass)))
      .gloss("No Interception type is public.")
      .origin("io.eventbob.core/docs/architecture.md §5 \"The intercepted capability implementation is "
          + "hidden\"");

  static final Axiom interceptedCapabilityWrapsOneHandler = axiom("core.A34", FOL)
      .that((forAll(interceptedHandler, handler1, handler2).that(
                Intercepts.of(interceptedHandler, handler1).and(Intercepts.of(interceptedHandler, handler2))
                    .implies(handler1.eq(handler2))))
                .and(forAll(invocation).that(
                        exists(handler).that(Intercepts.of(interceptedCapabilityOf.of(invocation), handler)))))
      .gloss("An intercepted capability wraps exactly one handler.")
      .origin("io.eventbob.core/docs/architecture.md §3 \"a handler that wraps one handler with the "
          + "interceptors that apply to it, in listed order\"");

  static final Axiom stepActsIffEarlierInterceptorsPassedOn = axiom("core.A35", FOL)
      .forAll(invocation, position)
      .given(num(1).le(position))
      .and(position.le(interceptorCount.of(interceptedCapabilityOf.of(invocation)).plus(1)))
      .then(Acts.of(invocation, position, eventOf.of(invocation))
                .iff(forAll(earlierPosition).that(
                        num(1).le(earlierPosition).and(earlierPosition.lt(position))
                            .implies(PassesOn.of(invocation, earlierPosition)))))
      .gloss("A step acts on the invocation's event iff every interceptor listed before it passed the "
          + "event on: the first step always acts, the interceptors act in listed order, an interceptor "
          + "that ends the invocation or fails on the event stops the interceptors listed after it and "
          + "the handler, and when every interceptor passes the event on the handler acts.")
      .origin("io.eventbob.core/docs/domain_spec.md §5 \"that ends the invocation or fails while acting "
          + "on the event stops the interceptors listed after it and the handler from acting on that "
          + "invocation\"; io.eventbob.core/docs/domain_spec.md §2 \"When every interceptor passes the "
          + "event on, the handler acts on that same event\"");

  static final Axiom stepsActOnlyOnTheInvocationEvent = axiom("core.A36", FOL)
      .that((forAll(invocation, position, event).that(
                Acts.of(invocation, position, event)
                    .implies(event.eq(eventOf.of(invocation))
                            .and(num(1).le(position))
                            .and(position.le(interceptorCount.of(interceptedCapabilityOf.of(invocation)).plus(1))))))
                .and(forAll(invocation, position).that(
                        PassesOn.of(invocation, position)
                            .implies(num(1).le(position)
                                    .and(position.le(interceptorCount.of(interceptedCapabilityOf.of(invocation))))
                                    .and(Acts.of(invocation, position, eventOf.of(invocation)))))))
      .gloss("Every step acts only on the invocation's event, and only an acting interceptor passes the "
          + "event on.")
      .origin("io.eventbob.core/docs/domain_spec.md §5 \"The next step passes on the event the "
          + "interceptor received\"");

  static final Axiom nextGivesTheResultOfTheNextStep = axiom("core.A37", FOL)
      .forAll(invocation, position, result)
      .that(NextGives.of(invocation, position, result)
                .iff(PassesOn.of(invocation, position).and(Leaves.of(invocation, position.plus(1), result))))
      .gloss("The next step gives an interceptor exactly the result of the step listed after it, success "
          + "or failure, as the same instance; nothing between the steps catches, wraps or unwraps it.")
      .origin("io.eventbob.core/docs/domain_spec.md §2 \"returns the step's result, or throws the step's "
          + "failure unchanged\"; io.eventbob.core/docs/domain_spec.md §5 \"it never catches, wraps or "
          + "unwraps a failure\"");

  static final Axiom actingStepLeavesAtMostOneResult = axiom("core.A38", FOL)
      .forAll(invocation, position, result1, result2)
      .that((Leaves.of(invocation, position, result1).and(Leaves.of(invocation, position, result2))
                .implies(result1.eq(result2)))
                .and(Leaves.of(invocation, position, result1)
                        .implies(Acts.of(invocation, position, eventOf.of(invocation)))))
      .gloss("Only an acting step completes, with at most one result; with core.A37 each interceptor "
          + "acts on at most one result.")
      .origin("io.eventbob.core/docs/architecture.md §4 \"each on the one result that reaches it\"");

  static final Axiom callerGetsTheFirstStepResult = axiom("core.A39", FOL)
      .forAll(invocation, result)
      .that(CallerGets.of(invocation, result).iff(Leaves.of(invocation, num(1), result)))
      .gloss("The caller of an intercepted capability receives the result the first step leaves, as the "
          + "same instance.")
      .origin("io.eventbob.core/docs/architecture.md §4 \"the caller receives the result as the "
          + "interceptors leave it\"; \"and then the caller as the same instance\"");

  static final Axiom noStepIsCalledTwice = axiom("core.A40", FOL)
      .forAll(invocation, position, result)
      .that(not(ActsAgain.of(invocation, position))
                .and(Misuse.of(invocation, position, result)
                        .implies(IsFailure.of(result)
                                .and(num(1).le(position))
                                .and(position.le(interceptorCount.of(interceptedCapabilityOf.of(invocation))))
                                .and(not(NextGives.of(invocation, position, result))))))
      .gloss("No step is called twice in one invocation; any other use of a next step fails, and its "
          + "failure is never the next step's result, so an interceptor that lets it through fails with "
          + "a failure of its own.")
      .origin("io.eventbob.core/docs/domain_spec.md §2 \"The interceptor may use it at most once, and "
          + "only before it returns or throws; any other use is a failure of that interceptor\"");

  static final Axiom interceptorRunsWithItsOwnClassLoader = axiom("core.A41", FOL)
      .forAll(invocation, position, contextLoader)
      .given(RunsWith.of(invocation, position, contextLoader))
      .and(num(1).le(position))
      .and(position.le(interceptorCount.of(interceptedCapabilityOf.of(invocation))))
      .then(contextLoader.eq(interceptorClassLoader.of(interceptedCapabilityOf.of(invocation), position)))
      .gloss("Each interceptor is entered with its own class loader as the thread context class loader.")
      .origin("io.eventbob.core/docs/architecture.md §4 \"each interceptor runs with its own class loader "
          + "as the thread context class loader\"");

  static final Axiom handlerRunsWithTheStartingContextLoader = axiom("core.A42", FOL)
      .forAll(invocation, contextLoader1, contextLoader2)
      .given(RunsWith.of(invocation, interceptorCount.of(interceptedCapabilityOf.of(invocation)).plus(1), contextLoader1))
      .and(StartsWith.of(invocation, contextLoader2))
      .then(contextLoader1.eq(contextLoader2))
      .gloss("The wrapped handler is entered with the context class loader the invocation started with, "
          + "never an interceptor's.")
      .origin("io.eventbob.core/docs/architecture.md §4 \"the next step is entered with the one the "
          + "invocation started with, so the handler runs with it\"");

  static final Axiom contextLoaderIsRestored = axiom("core.A43", FOL)
      .forAll(invocation, contextLoader1, contextLoader2)
      .given(num(1).le(interceptorCount.of(interceptedCapabilityOf.of(invocation))))
      .and(StartsWith.of(invocation, contextLoader1))
      .and(FinishesWith.of(invocation, contextLoader2))
      .then(contextLoader1.eq(contextLoader2))
      .gloss("An intercepted capability that applies an interceptor leaves the caller's context class "
          + "loader as it found it, on failure too.")
      .origin("io.eventbob.core/docs/architecture.md §4 \"each is restored afterwards, on failure too\"");

  static final Axiom duplicateInterceptorNameBlocksInstantiation = axiom("core.A44", FOL)
      .forAll(state, handler, javaClass1, javaClass2, jar1, jar2, interceptorName)
      .given(InJar.of(javaClass1, jar1))
      .and(InJar.of(javaClass2, jar2))
      .and(javaClass1.ne(javaClass2).or(jar1.ne(jar2)))
      .and(DeclaresInterceptorName.of(javaClass1, interceptorName))
      .and(DeclaresInterceptorName.of(javaClass2, interceptorName))
      .then(not(Instantiated.of(state, handler)))
      .gloss("If two JAR classes declare the same interceptor name, within one JAR or across two, "
          + "nothing is ever instantiated.")
      .origin("io.eventbob.core/docs/domain_spec.md §5 \"duplicate interceptor names\"; "
          + "io.eventbob.core/docs/architecture.md §5 \"two interceptors that share an interceptor "
          + "name\"");

  static final Axiom builtInNameClaimedByJarBlocksInstantiation = axiom("core.A45", FOL)
      .forAll(state, handler, javaClass, jar, capabilityName, builtInHandler)
      .given(InJar.of(javaClass, jar))
      .and(Declares.of(javaClass, capabilityName))
      .and(BuiltIn.of(capabilityName, builtInHandler))
      .then(not(Instantiated.of(state, handler)))
      .gloss("If a JAR class declares a built-in capability's name, nothing is ever instantiated.")
      .origin("io.eventbob.core/docs/domain_spec.md §5 \"a JAR capability that claims a built-in "
          + "capability's name\"");

  static final Axiom unknownListedInterceptorNameBlocksInstantiation = axiom("core.A46", FOL)
      .forAll(state, handler, aspectIndex, interceptorName)
      .given(Lists.of(loaderAspectsConfiguration, aspectIndex, interceptorName))
      .and(not(exists(javaClass, jar).that(
                    InJar.of(javaClass, jar).and(DeclaresInterceptorName.of(javaClass, interceptorName)))))
      .then(not(Instantiated.of(state, handler)))
      .gloss("If an aspect of the loader's aspects configuration lists an interceptor name that no JAR "
          + "contributes, nothing is ever instantiated.")
      .origin("io.eventbob.core/docs/domain_spec.md §5 \"an aspect that lists an interceptor name no JAR "
          + "contributes\"");

  static final Axiom oneInterceptedCapabilityPerName = axiom("core.A47", FOL)
      .that((forAll(state, capabilityName, handler).that(
                not(InvalidJars)
                    .and(Bound.of(state, capabilityName, handler).or(BuiltIn.of(capabilityName, handler)))
                    .implies(exists(interceptedHandler).that(
                            InterceptedAs.of(capabilityName, interceptedHandler)))))
                .and(forAll(capabilityName, interceptedHandler1, interceptedHandler2).that(
                        InterceptedAs.of(capabilityName, interceptedHandler1)
                            .and(InterceptedAs.of(capabilityName, interceptedHandler2))
                            .implies(interceptedHandler1.eq(interceptedHandler2))))
                .and(forAll(capabilityName, interceptedHandler).that(
                        InterceptedAs.of(capabilityName, interceptedHandler)
                            .implies((exists(javaClass, jar).that(
                                    InJar.of(javaClass, jar).and(Declares.of(javaClass, capabilityName))))
                                    .or(exists(handler).that(BuiltIn.of(capabilityName, handler))))))
                .and(forAll(state, capabilityName, interceptedHandler, handler).that(
                        InterceptedAs.of(capabilityName, interceptedHandler)
                            .and(Bound.of(state, capabilityName, handler)
                                    .or(BuiltIn.of(capabilityName, handler)))
                            .implies(Intercepts.of(interceptedHandler, handler)
                                    .and(interceptorCount.of(interceptedHandler).eq(num(0))
                                            .implies(interceptedHandler.eq(handler)))))))
      .gloss("When loading passes its checks, the loader returns one intercepted capability under each "
          + "capability name it binds or is given as built-in, and under no other name; it wraps the "
          + "handler of that name, and it is that handler itself when no interceptor applies.")
      .origin("io.eventbob.core/docs/architecture.md §4 \"each capability name, built-in or from a JAR, "
          + "is registered as an intercepted capability with the interceptors\"; \"keeps its handler "
          + "unchanged\"");

  static final Axiom stepsAreTheSelectedInterceptorsInListedOrder = axiom("core.A48", FOL)
      .forAll(capabilityName, interceptedHandler)
      .given(InterceptedAs.of(capabilityName, interceptedHandler))
      .then((forAll(position).that(
                num(1).le(position).and(position.le(interceptorCount.of(interceptedHandler)))
                    .implies(exists(javaClass).that(StepIs.of(interceptedHandler, position, javaClass)))))
                .and(forAll(position, javaClass1, javaClass2).that(
                        StepIs.of(interceptedHandler, position, javaClass1)
                            .and(StepIs.of(interceptedHandler, position, javaClass2))
                            .implies(javaClass1.eq(javaClass2))))
                .and(forAll(position, javaClass).that(
                        StepIs.of(interceptedHandler, position, javaClass)
                            .implies(num(1).le(position)
                                    .and(position.le(interceptorCount.of(interceptedHandler)))
                                    .and(exists(jar).that(InJar.of(javaClass, jar)))
                                    .and(exists(interceptorName).that(
                                            DeclaresInterceptorName.of(javaClass, interceptorName)
                                                .and(AppliesTo.of(loaderAspectsConfiguration, capabilityName, interceptorName)))))))
                .and(forAll(interceptorName).that(
                        AppliesTo.of(loaderAspectsConfiguration, capabilityName, interceptorName)
                            .implies(exists(position, javaClass).that(
                                    StepIs.of(interceptedHandler, position, javaClass)
                                        .and(DeclaresInterceptorName.of(javaClass, interceptorName))))))
                .and(forAll(aspectIndex, position1, position2, javaClass1, javaClass2, interceptorName1, interceptorName2).that(
                        Selected.of(loaderAspectsConfiguration, capabilityName, aspectIndex)
                            .and(StepIs.of(interceptedHandler, position1, javaClass1))
                            .and(StepIs.of(interceptedHandler, position2, javaClass2))
                            .and(DeclaresInterceptorName.of(javaClass1, interceptorName1))
                            .and(DeclaresInterceptorName.of(javaClass2, interceptorName2))
                            .implies(position1.lt(position2)
                                    .iff(ListedBefore.of(loaderAspectsConfiguration, aspectIndex, interceptorName1, interceptorName2))))))
      .gloss("The steps of the intercepted capability under name n are the interceptors whose names the "
          + "aspect selected for n lists, one step per name, each an instance of a JAR class that "
          + "declares that name, in listed order.")
      .origin("io.eventbob.core/docs/architecture.md §4 \"is registered as an intercepted capability with "
          + "the interceptors of the aspect it selects\"; io.eventbob.core/docs/domain_spec.md §2 "
          + "\"exactly the interceptors it lists apply, in listed order\"");

  static final Axiom returnedEventsAreTheNonFailureResults = axiom("core.A49", FOL)
      .forAll(event1, event2, result)
      .that((resultOf.of(event1).eq(resultOf.of(event2)).implies(event1.eq(event2)))
                .and(not(IsFailure.of(resultOf.of(event1))))
                .and(not(IsFailure.of(result)).implies(exists(event).that(result.eq(resultOf.of(event))))))
      .gloss("A returned event is a result that is no failure, distinct events are distinct results, and "
          + "every result that is no failure is a returned event.")
      .origin("io.eventbob.core/docs/domain_spec.md §2 \"Its result is the event returned or the failure "
          + "thrown, as the interceptors leave it\"");

  static final Axiom invocationIsTheRouting = axiom("core.A50", FOL)
      .forAll(state, event, invocation, handler, resultEvent, anyResult)
      .given(Registered.of(state, targetOf.of(event), handler))
      .and(not(RouterClosed.of(state)))
      .and(Intercepts.of(interceptedCapabilityOf.of(invocation), handler))
      .and(eventOf.of(invocation).eq(event))
      .then((CallerGets.of(invocation, resultOf.of(resultEvent))
                .implies(Routes.of(state, event, resultEvent).and(not(Fails.of(state, event)))))
                .and(CallerGets.of(invocation, anyResult).and(IsFailure.of(anyResult))
                        .implies(Fails.of(state, event))))
      .gloss("When the open router holds handler h under the target of e, an invocation that delivers e "
          + "to the intercepted capability of h is that routing: the event the intercepted capability "
          + "returns is the routing result, and the failure it throws is a handler failure of that "
          + "routing.")
      .origin("io.eventbob.core/docs/architecture.md §4 \"handler found by capability name; executed on a "
          + "virtual thread\"; \"To the router it is a handler failure\"");

  static final Axiom unlistedInterceptorNameIsWarned = axiom("core.A51", FOL)
      .forAll(state, interceptorName)
      .given(DiscoveryComplete.of(state))
      .and(not(InvalidJars))
      .and(exists(javaClass, jar).that(
                InJar.of(javaClass, jar).and(DeclaresInterceptorName.of(javaClass, interceptorName))))
      .and(not(exists(aspectIndex).that(Lists.of(loaderAspectsConfiguration, aspectIndex, interceptorName))))
      .then(Warned.of(interceptorName))
      .gloss("Once every JAR is scanned and passes the checks made before anything is created, the "
          + "loader warns of each contributed interceptor name that no aspect lists. No axiom states "
          + "that it warns in no other case.")
      .origin("io.eventbob.core/docs/architecture.md §4 \"one that no aspect lists is logged as a warning "
          + "naming its interceptor name\"");

  static final Axiom namelessInterceptorMarkerIsNotLoadable = axiom("core.A52", FOL)
      .forAll(javaClass)
      .given(MarkedNameless.of(javaClass))
      .then(not(Loadable.of(javaClass)))
      .gloss("A class that carries the interceptor-name marker without a usable name cannot be loaded, "
          + "so its JAR set is invalid (core.V43).")
      .origin("io.eventbob.core/docs/architecture.md §4 \"declares no or a blank interceptor name\"");

  static final Axiom capabilityAndInterceptorClassIsNotLoadable = axiom("core.A53", FOL)
      .forAll(javaClass, capabilityName, interceptorName)
      .given(Declares.of(javaClass, capabilityName))
      .and(DeclaresInterceptorName.of(javaClass, interceptorName))
      .then(not(Loadable.of(javaClass)))
      .gloss("A class that declares both a capability and an interceptor name cannot be loaded.")
      .origin("io.eventbob.core/docs/architecture.md §4 \"or also declares a capability\"");

  static final Axiom interceptorJarClassLoaderClosesOnlyAfterRouterCloses = axiom("core.A54", FOL)
      .forAll(state, classLoader, jar, capabilityName, handler, interceptedHandler, position, javaClass)
      .given(Closed.of(state, classLoader))
      .and(CreatedFor.of(state, classLoader, jar))
      .and(Registered.of(state, capabilityName, handler))
      .and(InterceptedAs.of(capabilityName, interceptedHandler))
      .and(StepIs.of(interceptedHandler, position, javaClass))
      .and(InJar.of(javaClass, jar))
      .then(RouterClosed.of(state))
      .gloss("The class loader of the JAR of an interceptor that applies to a capability the router "
          + "holds is closed only when the router is closed.")
      .origin("io.eventbob.core/docs/domain_spec.md §5 \"a handler or an interceptor may load classes and "
          + "read resources from its JAR while it runs\"");

  // ---------------------------------------------------------------------------------------------
  // §5. Observations
  // ---------------------------------------------------------------------------------------------

  static final Observation observedScanRejectsDuplicateCapabilityName =
      observation("core.O1", FORALL_CODE_READ)
      .forAll(state, handler, javaClass1, javaClass2, jar1, jar2, capabilityName)
      .given(InJar.of(javaClass1, jar1))
      .and(InJar.of(javaClass2, jar2))
      .and(javaClass1.ne(javaClass2).or(jar1.ne(jar2)))
      .and(Declares.of(javaClass1, capabilityName))
      .and(Declares.of(javaClass2, capabilityName))
      .then(not(Instantiated.of(state, handler)))
      .subject("io.eventbob.core.JarHandlerLoader#scanAndLoad")
      .file("io.eventbob.core/src/main/java/io/eventbob/core/JarHandlerLoader.java")
      .token("jarByCapability.putIfAbsent(declaration.capability(), jarPath);")
      .check("code-read")
      .gloss("scanAndLoad keys every declaration of every JAR by name and throws on a second occurrence; "
          + "create runs only after scanAndLoad returns.");

  static final Observation observedAbortClosesEveryOpenedClassLoader =
      observation("core.O2", FORALL_CODE_READ)
      .forAll(state, nextState)
      .given(AbortStartup.of(state, nextState))
      .then(forAll(classLoader, jar).that(
                CreatedFor.of(state, classLoader, jar).implies(Closed.of(nextState, classLoader))))
      .subject("io.eventbob.core.JarHandlerLoader#loadHandlers")
      .file("io.eventbob.core/src/main/java/io/eventbob/core/JarHandlerLoader.java")
      .token("closeAll(opened, failure);")
      .check("code-read")
      .gloss("Any failure in scanAndLoad or create closes every class loader opened so far before it is "
          + "rethrown.");

  static final Observation observedCapabilityNameAloneIsTheKey = observation("core.O3", FORALL_CODE_READ)
      .forAll(state, javaClass1, javaClass2, jar1, jar2, capabilityName)
      .given(Discovered.of(state, javaClass1))
      .and(Discovered.of(state, javaClass2))
      .and(InJar.of(javaClass1, jar1))
      .and(InJar.of(javaClass2, jar2))
      .and(Declares.of(javaClass1, capabilityName))
      .and(Declares.of(javaClass2, capabilityName))
      .then(javaClass1.eq(javaClass2).and(jar1.eq(jar2)))
      .subject("io.eventbob.core.JarHandlerLoader#scanAndLoad")
      .file("io.eventbob.core/src/main/java/io/eventbob/core/JarHandlerLoader.java")
      .token("jarByCapability.putIfAbsent(declaration.capability(), jarPath);")
      .check("code-read")
      .gloss("scanAndLoad keys every declaration of every JAR by its capability name alone; two "
          + "declarations with equal names collide whatever else differs between their classes, JARs or "
          + "declared versions.");

  static final Observation observedBuilderKeepsOneHandlerPerName = observation("core.O4", FORALL_CODE_READ)
      .forAll(state, capabilityName, handler1, handler2)
      .given(Registered.of(state, capabilityName, handler1))
      .and(Registered.of(state, capabilityName, handler2))
      .then(handler1.eq(handler2))
      .subject("io.eventbob.core.EventBob.Builder#handler")
      .file("io.eventbob.core/src/main/java/io/eventbob/core/EventBob.java")
      .token("this.handlers.put(target, handler);")
      .check("code-read")
      .gloss("Builder#handler stores the pair in a map; a second call with the same target replaces the "
          + "earlier handler and raises nothing; the router copies the map.");

  // Not a formula of the grammar. Kept as text.
  static final Raw observedRouterIsEventBob = raw("core.O5", GROUND,
          "Router^M = io.eventbob.core.EventBob")
      .subject("io.eventbob.core.EventBob#processEvent")
      .file("io.eventbob.core/src/main/java/io/eventbob/core/EventBob.java")
      .token("public class EventBob implements AutoCloseable")
      .check("code-read")
      .gloss("Registered, Routes, Fails, InFlight and RouterClosed are interpreted on an EventBob "
          + "instance: Registered(s,n,h) iff its handlers map holds h under n; Routes(s,e,r) iff "
          + "processEvent(e, onError) completes with r; RouterClosed(s) iff its close() has returned.");

  // Not a formula of the grammar. Kept as text.
  static final Raw observedDispatcherIsProcessEvent = raw("core.O6", GROUND,
          "Dispatcher^M = this::processEvent of the routing EventBob instance")
      .subject("io.eventbob.core.EventBob#processEvent")
      .file("io.eventbob.core/src/main/java/io/eventbob/core/EventBob.java")
      .token("this.dispatcher = this::processEvent;")
      .check("test EventBobTest#reDispatchedEventsRouteToCorrectHandlers")
      .gloss("A handler's outbound event is routed by processEvent of the router that runs the handler.");

  static final Observation observedHandlerReturningNullGivesNoResult = observation("core.O7", GROUND)
      .forAll(resultEvent)
      .that(Registered.of(state0, capabilityName0, handler0)
                .and(targetOf.of(event0).eq(capabilityName0))
                .and(not(Fails.of(state0, event0)))
                .and(not(Routes.of(state0, event0, resultEvent))))
      .subject("io.eventbob.core.EventBob#processEvent")
      .file("io.eventbob.core/src/main/java/io/eventbob/core/EventBob.java")
      .token("return delegate.handle(event, eventBuilder, dispatcher);")
      .check("test EventBobTest#handlerReturningNullProducesNullResult")
      .gloss("s0: a router holding h0 = (event, eventBuilder, dispatcher) -> null under n0 = \"null\"; "
          + "e0 targets \"null\"; the future completes normally with value null. The quantifier over r "
          + "rests on code-read: null is no Event.");

  static final Observation observedThrowingCallbackGivesNoResult = observation("core.O8", FORALL_CODE_READ)
      .forAll(state, event)
      .given(Fails.of(state, event))
      .and(CallbackThrows.of(state, event))
      .then(not(exists(resultEvent).that(Routes.of(state, event, resultEvent))))
      .subject("io.eventbob.core.EventBob#processEvent")
      .file("io.eventbob.core/src/main/java/io/eventbob/core/EventBob.java")
      .token("var errorEvent = onError.apply(e, event);")
      .check("code-read")
      .gloss("onError runs inside exceptionally; an exception it throws completes the future "
          + "exceptionally, so neither a callback event nor DefaultErrorEvent.create is the result.");

  static final Observation observedCloseWaitsForGraceOrInterrupt = observation("core.O9", FORALL_CODE_READ)
      .forAll(state, event)
      .given(RouterClosed.of(state))
      .and(InFlight.of(state, event))
      .then(GraceElapsed.of(state).or(ShutdownInterrupted.of(state)))
      .subject("io.eventbob.core.EventBob#close")
      .file("io.eventbob.core/src/main/java/io/eventbob/core/EventBob.java")
      .token("backgroundExecutor.awaitTermination(30, TimeUnit.SECONDS);")
      .check("code-read")
      .gloss("close() calls backgroundExecutor.shutdown(), then awaits termination for 30 seconds (the "
          + "grace period); an InterruptedException restores the interrupt flag and close() returns; "
          + "close() closes no class loader.");

  static final Observation observedInterceptorNameIsNotRepeatable =
      observation("core.O10", FORALL_CODE_READ)
      .forAll(javaClass, interceptorName, otherInterceptorName)
      .given(DeclaresInterceptorName.of(javaClass, interceptorName))
      .and(DeclaresInterceptorName.of(javaClass, otherInterceptorName))
      .then(interceptorName.eq(otherInterceptorName))
      .subject("io.eventbob.core.InterceptorName#value")
      .file("io.eventbob.core/src/main/java/io/eventbob/core/InterceptorName.java")
      .token("public @interface InterceptorName {")
      .check("absence @Repeatable")
      .gloss("DeclaresIName(c,x) iff class c is annotated @InterceptorName with value x. The annotation "
          + "targets types, has one String value and is not @Repeatable, so a class carries it at most "
          + "once.");

  static final Observation observedFirstMatchingAspectIsSelected = observation("core.O11", FORALL_CODE_READ)
      .forAll(aspectsConfig, capabilityName, aspectIndex)
      .that(Selected.of(aspectsConfig, capabilityName, aspectIndex)
                .iff(AspectAt.of(aspectsConfig, aspectIndex)
                        .and(Matches.of(aspectsConfig, aspectIndex, capabilityName))
                        .and(not(exists(earlierAspectIndex).that(
                                    earlierAspectIndex.lt(aspectIndex)
                                        .and(AspectAt.of(aspectsConfig, earlierAspectIndex))
                                        .and(Matches.of(aspectsConfig, earlierAspectIndex, capabilityName)))))))
      .subject("io.eventbob.core.AspectsConfiguration#interceptorNamesFor")
      .file("io.eventbob.core/src/main/java/io/eventbob/core/AspectsConfiguration.java")
      .token(".matcher(capabilityName).matches()")
      .check("test AspectsConfigurationTest#emptyInterceptorListShadowsLaterAspects")
      .gloss("Selected(g,n,p) iff interceptorNamesFor(n) on g returns the list of the aspect at 1-based "
          + "position p; it returns Optional.empty() when no aspect matches. Matches(g,p,n) iff the "
          + "aspect's Pattern, compiled once by the constructor without flags, gives "
          + "matcher(n).matches(), a whole-name match; find() is not used. The loop returns at the "
          + "first match, whether or not its list is empty.");

  static final Observation observedPatternMatchesWholeNameOnly = observation("core.O12", GROUND)
      .that(AspectAt.of(aspectsConfig0, num(1))
                .and(AspectAt.of(aspectsConfig0, num(2)))
                .and(Selected.of(aspectsConfig0, capabilityName0, num(3))))
      .subject("io.eventbob.core.AspectsConfiguration#interceptorNamesFor")
      .file("io.eventbob.core/src/main/java/io/eventbob/core/AspectsConfiguration.java")
      .token(".matcher(capabilityName).matches()")
      .check("test AspectsConfigurationTest#patternMatchesWholeNameOnly")
      .gloss("g0 holds the aspects (\"ech\", [a]), (\"echo2\", [b]) and (\"echo\", [c]); n0 = \"echo\"; "
          + "interceptorNamesFor(\"echo\") returns [c]. With core.O11, neither \"ech\" nor \"echo2\" "
          + "matches \"echo\".");

  static final Observation observedCompileReportsFirstFaultyAspect =
      observation("core.O13", FORALL_CODE_READ)
      .forAll(aspectsDecl)
      .that(((exists(aspectsConfig).that(CreatedFrom.of(aspectsConfig, aspectsDecl)))
                .iff(not(exists(aspectIndex).that(Faulty.of(aspectsDecl, aspectIndex)))))
                .and(forAll(aspectIndex).that(
                        CreationFails.of(aspectsDecl, aspectIndex)
                            .iff(Faulty.of(aspectsDecl, aspectIndex)
                                    .and(not(exists(earlierAspectIndex).that(
                                                earlierAspectIndex.lt(aspectIndex)
                                                    .and(Faulty.of(aspectsDecl, earlierAspectIndex)))))))))
      .subject("io.eventbob.core.AspectsConfiguration#compile")
      .file("io.eventbob.core/src/main/java/io/eventbob/core/AspectsConfiguration.java")
      .token("compiled.add(compile(number, aspect));")
      .check("test AspectsConfigurationTest#reportsFirstOfTwoFaultyAspects")
      .gloss("The constructor numbers the aspects from 1 in list order and compiles each; compile throws "
          + "IllegalArgumentException with the aspect's number at its first fault: a null aspect, a "
          + "null, blank or invalid pattern, a null name list, a null or blank name, or a name seen "
          + "twice in the aspect. It makes no other check, so a name listed by two aspects passes. A "
          + "null list of aspects throws NullPointerException; it is no AspectsDecl.");

  static final Observation observedCompileRejectsBadPatternAndRepeatedName =
      observation("core.O14", FORALL_CODE_READ)
      .forAll(aspectsDecl, aspectIndex, interceptorName)
      .given(BadPattern.of(aspectsDecl, aspectIndex)
                  .or(ListsTwice.of(aspectsDecl, aspectIndex, interceptorName)))
      .then(Faulty.of(aspectsDecl, aspectIndex))
      .subject("io.eventbob.core.AspectsConfiguration#compile")
      .file("io.eventbob.core/src/main/java/io/eventbob/core/AspectsConfiguration.java")
      .token("if (!seen.add(name)) {")
      .check("test AspectsConfigurationTest#rejectsNameListedTwiceInOneAspect")
      .gloss("compilePattern throws for a null or blank pattern and for a PatternSyntaxException; "
          + "compile throws when its HashSet already holds a listed name.");

  static final Observation observedCompiledAspectKeepsListedOrder =
      observation("core.O15", FORALL_CODE_READ)
      .forAll(aspectsConfig, aspectIndex, interceptorName, otherInterceptorName, thirdInterceptorName)
      .that((Lists.of(aspectsConfig, aspectIndex, interceptorName)
                .implies(AspectAt.of(aspectsConfig, aspectIndex)))
                .and(ListedBefore.of(aspectsConfig, aspectIndex, interceptorName, otherInterceptorName)
                        .implies(Lists.of(aspectsConfig, aspectIndex, interceptorName)
                                .and(Lists.of(aspectsConfig, aspectIndex, otherInterceptorName))
                                .and(not(ListedBefore.of(aspectsConfig, aspectIndex, otherInterceptorName, interceptorName)))))
                .and(ListedBefore.of(aspectsConfig, aspectIndex, interceptorName, otherInterceptorName)
                        .and(ListedBefore.of(aspectsConfig, aspectIndex, otherInterceptorName, thirdInterceptorName))
                        .implies(ListedBefore.of(aspectsConfig, aspectIndex, interceptorName, thirdInterceptorName)))
                .and(Lists.of(aspectsConfig, aspectIndex, interceptorName)
                        .and(Lists.of(aspectsConfig, aspectIndex, otherInterceptorName))
                        .and(interceptorName.ne(otherInterceptorName))
                        .implies(ListedBefore.of(aspectsConfig, aspectIndex, interceptorName, otherInterceptorName)
                                .or(ListedBefore.of(aspectsConfig, aspectIndex, otherInterceptorName, interceptorName)))))
      .subject("io.eventbob.core.AspectsConfiguration#compile")
      .file("io.eventbob.core/src/main/java/io/eventbob/core/AspectsConfiguration.java")
      .token("return new CompiledAspect(pattern, List.copyOf(names));")
      .check("test AspectsConfigurationTest#firstWholeNameMatchSelectsAspect")
      .gloss("A compiled aspect keeps an immutable copy of its checked name list, free of duplicates, in "
          + "the given order. ListedBefore(g,p,x,y) iff x has a lower index than y in that list.");

  static final Observation observedInvokeRunsStepsInOrder = observation("core.O16", FORALL_CODE_READ)
      .forAll(invocation, position)
      .that((num(1).le(position)
                .and(position.le(interceptorCount.of(interceptedCapabilityOf.of(invocation)).plus(1)))
                .implies(Acts.of(invocation, position, eventOf.of(invocation))
                        .iff(forAll(earlierPosition).that(
                                num(1).le(earlierPosition).and(earlierPosition.lt(position))
                                    .implies(PassesOn.of(invocation, earlierPosition))))))
                .and(forAll(event).that(
                        (Acts.of(invocation, position, event)
                            .implies(event.eq(eventOf.of(invocation))
                                    .and(num(1).le(position))
                                    .and(position.le(interceptorCount.of(interceptedCapabilityOf.of(invocation)).plus(1)))))
                            .and(PassesOn.of(invocation, position)
                                    .implies(num(1).le(position)
                                            .and(position.le(interceptorCount.of(interceptedCapabilityOf.of(invocation))))
                                            .and(Acts.of(invocation, position, eventOf.of(invocation))))))))
      .subject("io.eventbob.core.InterceptedCapability#invoke")
      .file("io.eventbob.core/src/main/java/io/eventbob/core/InterceptedCapability.java")
      .token("return applied.interceptor().intercept(invocation.event(), invocation.eventBuilder(), "
          + "next);")
      .check("test InterceptedCapabilityTest#endingInterceptorStopsLaterInterceptorsAndCapability")
      .gloss("handle calls invoke(0); invoke(i) calls interceptor i+1, or the capability once i equals "
          + "the list size, always with the invocation's event, event builder and dispatcher. Only "
          + "Step.proceed() of interceptor i calls invoke(i+1), and Interceptor.Next has no method that "
          + "takes an event. Step k of the formula is list index k-1.");

  static final Observation observedProceedPassesResultsUnchanged = observation("core.O17", FORALL_CODE_READ)
      .forAll(invocation, position, result, result2)
      .that((NextGives.of(invocation, position, result)
                .iff(PassesOn.of(invocation, position).and(Leaves.of(invocation, position.plus(1), result))))
                .and(Leaves.of(invocation, position, result).and(Leaves.of(invocation, position, result2))
                        .implies(result.eq(result2)))
                .and(Leaves.of(invocation, position, result)
                        .implies(Acts.of(invocation, position, eventOf.of(invocation))))
                .and(CallerGets.of(invocation, result).iff(Leaves.of(invocation, num(1), result))))
      .subject("io.eventbob.core.InterceptedCapability#proceed")
      .file("io.eventbob.core/src/main/java/io/eventbob/core/InterceptedCapability.java")
      .token("return invoke(index, invocation);")
      .check("absence catch\\s*\\(")
      .gloss("proceed() returns what invoke returns, and handle returns invoke(0); the class has no "
          + "catch clause, only finally blocks that restore the context class loader and expire the "
          + "step, so any Throwable passes unchanged, as the same instance. The cited tests "
          + "InterceptedCapabilityTest#capabilityFailureReachesEachInterceptorAsSameInstance and "
          + "#interceptorFailureOnResultReachesEarlierInterceptors exercise it.");

  static final Observation observedSecondProceedFails = observation("core.O18", FORALL_CODE_READ)
      .forAll(invocation, position, result)
      .that(not(ActsAgain.of(invocation, position))
                .and(Misuse.of(invocation, position, result)
                        .implies(IsFailure.of(result)
                                .and(num(1).le(position))
                                .and(position.le(interceptorCount.of(interceptedCapabilityOf.of(invocation))))
                                .and(not(NextGives.of(invocation, position, result))))))
      .subject("io.eventbob.core.InterceptedCapability#proceed")
      .file("io.eventbob.core/src/main/java/io/eventbob/core/InterceptedCapability.java")
      .token("if (used.getAndSet(true)) {")
      .check("test InterceptedCapabilityTest#racingProceedCallsRunTheNextStepOnce")
      .gloss("Each interceptor call gets a new Step. Its AtomicBoolean is set by the first proceed() and "
          + "by expire() in the finally of invoke; any later proceed() throws a new "
          + "IllegalStateException naming the interceptor before it calls the next step. So the next "
          + "step runs at most once, even when two threads call proceed() at once, and the thrown "
          + "failure is a fresh instance, never the next step's result. "
          + "InterceptedCapabilityTest#proceedTwiceFailsTheInterceptor covers the sequential case.");

  static final Observation observedEachStepRunsWithItsClassLoader =
      observation("core.O19", FORALL_CODE_READ)
      .forAll(invocation, position, contextLoader, contextLoader2)
      .that((RunsWith.of(invocation, position, contextLoader)
                .and(num(1).le(position))
                .and(position.le(interceptorCount.of(interceptedCapabilityOf.of(invocation))))
                .implies(contextLoader.eq(interceptorClassLoader.of(interceptedCapabilityOf.of(invocation), position))))
                .and(RunsWith.of(invocation, interceptorCount.of(interceptedCapabilityOf.of(invocation)).plus(1), contextLoader)
                        .and(StartsWith.of(invocation, contextLoader2))
                        .implies(contextLoader.eq(contextLoader2))))
      .subject("io.eventbob.core.InterceptedCapability#invoke")
      .file("io.eventbob.core/src/main/java/io/eventbob/core/InterceptedCapability.java")
      .token("thread.setContextClassLoader(applied.classLoader());")
      .check("test "
          + "InterceptedCapabilityTest#interceptorRunsWithItsClassLoaderAndCapabilityWithInvocationClassLoader")
      .gloss("invoke sets the interceptor's class loader before calling it; proceed() sets the loader "
          + "captured by handle before calling the next step, and restores that thread's previous "
          + "loader afterwards, so the interceptor resumes with the loader it held when it called "
          + "proceed(); an interceptor that sets the loader itself is not constrained. The capability "
          + "is called within the last proceed(), or directly by handle when the list is empty, so with "
          + "the captured loader, on whichever thread calls proceed(); "
          + "InterceptedCapabilityTest#proceedOnAnotherThreadRestoresThatThreadsClassLoader shows this, "
          + "and that the other thread gets its own loader back.");

  static final Observation observedHandleRestoresContextLoader = observation("core.O20", FORALL_CODE_READ)
      .forAll(invocation, contextLoader1, contextLoader2)
      .given(num(1).le(interceptorCount.of(interceptedCapabilityOf.of(invocation))))
      .and(StartsWith.of(invocation, contextLoader1))
      .and(FinishesWith.of(invocation, contextLoader2))
      .then(contextLoader1.eq(contextLoader2))
      .subject("io.eventbob.core.InterceptedCapability#handle")
      .file("io.eventbob.core/src/main/java/io/eventbob/core/InterceptedCapability.java")
      .token("thread.setContextClassLoader(previous);")
      .check("test InterceptedCapabilityTest#restoresContextClassLoaderOnFailure")
      .gloss("invoke(0) restores the loader it found in a finally block, so handle leaves the caller's "
          + "loader on return and on throw. With an empty list, handle calls the capability directly "
          + "and restores nothing, so the formula requires one interceptor.");

  static final Observation observedInterceptionTypesAreNotPublic = observation("core.O21", FORALL_CODE_READ)
      .forAll(javaClass)
      .given(InInterceptionLayer.of(javaClass))
      .then(not(Public.of(javaClass)))
      .subject("io.eventbob.core.InterceptedCapability#handle")
      .file("io.eventbob.core/src/main/java/io/eventbob/core/InterceptedCapability.java")
      .token("final class InterceptedCapability implements EventHandler {")
      .check("code-read")
      .gloss("InInterceptionLayer holds InterceptedCapability and its nested types. "
          + "InterceptedCapability and its record AppliedInterceptor are package-private; Invocation "
          + "and Step are private.");

  static final Observation observedInterceptedCapabilityHoldsOneHandler =
      observation("core.O22", FORALL_CODE_READ)
      .forAll(interceptedHandler, handler1, handler2, invocation)
      .that((Intercepts.of(interceptedHandler, handler1).and(Intercepts.of(interceptedHandler, handler2))
                .implies(handler1.eq(handler2)))
                .and(exists(handler).that(Intercepts.of(interceptedCapabilityOf.of(invocation), handler))))
      .subject("io.eventbob.core.InterceptedCapability#capability")
      .file("io.eventbob.core/src/main/java/io/eventbob/core/InterceptedCapability.java")
      .token("private final EventHandler capability;")
      .check("code-read")
      .gloss("Intercepts(w,h) iff w is an InterceptedCapability whose final field capability holds h, or "
          + "w = h is a handler that JarHandlerLoader#intercept returns unchanged (core.V70). For a JAR "
          + "capability, that field, or the handler returned unchanged, is the "
          + "ContextClassLoaderEventHandler that JarHandlerLoader.CapabilityClass#create wraps around "
          + "h, which denotes h (core.V5). The constructor sets that field once, rejecting null, and no "
          + "other code assigns it; intercept never wraps an InterceptedCapability.");

  static final Observation observedScanRejectsDuplicateInterceptorName =
      observation("core.O23", FORALL_CODE_READ)
      .forAll(state, handler, javaClass1, javaClass2, jar1, jar2, interceptorName)
      .given(InJar.of(javaClass1, jar1))
      .and(InJar.of(javaClass2, jar2))
      .and(javaClass1.ne(javaClass2).or(jar1.ne(jar2)))
      .and(DeclaresInterceptorName.of(javaClass1, interceptorName))
      .and(DeclaresInterceptorName.of(javaClass2, interceptorName))
      .then(not(Instantiated.of(state, handler)))
      .subject("io.eventbob.core.JarHandlerLoader#scanAndLoad")
      .file("io.eventbob.core/src/main/java/io/eventbob/core/JarHandlerLoader.java")
      .token("Path previousJar = jarByInterceptorName.putIfAbsent(interceptorClass.name(), jarPath);")
      .check("test JarHandlerLoaderTest#loadHandlers_withDuplicateInterceptorName_throws")
      .gloss("scanAndLoad keys every loaded interceptor class of every JAR by its interceptor name, in a "
          + "map separate from the capability names, and throws \"Duplicate interceptor name: N (P1, "
          + "P2)\" on a second occurrence, within one JAR or across two; create, which instantiates, "
          + "runs only after scanAndLoad returns.");

  static final Observation observedScanRejectsBuiltInName = observation("core.O24", FORALL_CODE_READ)
      .forAll(state, handler, javaClass, jar, capabilityName, builtInHandler)
      .given(InJar.of(javaClass, jar))
      .and(Declares.of(javaClass, capabilityName))
      .and(BuiltIn.of(capabilityName, builtInHandler))
      .then(not(Instantiated.of(state, handler)))
      .subject("io.eventbob.core.JarHandlerLoader#scanAndLoad")
      .file("io.eventbob.core/src/main/java/io/eventbob/core/JarHandlerLoader.java")
      .token("if (builtInCapabilities.containsKey(declaration.capability())) {")
      .check("test JarHandlerLoaderTest#loadHandlers_withJarClaimingBuiltInName_throws")
      .gloss("BuiltIn(n,b) iff the builtInCapabilities map given to the constructor holds b under n. "
          + "scanAndLoad throws \"Duplicate capability: N (built-in, P)\" when a loaded capability "
          + "class declares such a name, before create runs.");

  static final Observation observedScanRejectsJarContributingNothing =
      observation("core.O25", FORALL_CODE_READ)
      .forAll(state, handler, jar)
      .given(forAll(javaClass).that(InJar.of(javaClass, jar).implies(Skipped.of(javaClass))))
      .then(not(Instantiated.of(state, handler)))
      .subject("io.eventbob.core.JarHandlerLoader#scanAndLoad")
      .file("io.eventbob.core/src/main/java/io/eventbob/core/JarHandlerLoader.java")
      .token("\"JAR contributes neither a capability nor an interceptor: \" + jarPath);")
      .check("test JarHandlerLoaderTest#loadHandlers_withJarContributingNeither_throws")
      .gloss("scan classifies each class file by its annotation descriptors; scanAndLoad throws for a "
          + "JAR in which no class file carries a capability declaration or the interceptor-name "
          + "annotation, before that JAR's class loader exists and before create runs.");

  static final Observation observedScanRejectsUnknownListedInterceptorName =
      observation("core.O26", FORALL_CODE_READ)
      .forAll(state, handler, aspectIndex, interceptorName)
      .given(Lists.of(loaderAspectsConfiguration, aspectIndex, interceptorName))
      .and(not(exists(javaClass, jar).that(
                    InJar.of(javaClass, jar).and(DeclaresInterceptorName.of(javaClass, interceptorName)))))
      .then(not(Instantiated.of(state, handler)))
      .subject("io.eventbob.core.JarHandlerLoader#scanAndLoad")
      .file("io.eventbob.core/src/main/java/io/eventbob/core/JarHandlerLoader.java")
      .token("aspects.requireKnownInterceptorNames(jarByInterceptorName.keySet());")
      .check("test JarHandlerLoaderTest#loadHandlers_withAspectListingUnknownInterceptorName_throws")
      .gloss("ga is the AspectsConfiguration given to the JarHandlerLoader constructor. After every JAR "
          + "is scanned, scanAndLoad passes the loaded interceptor names to "
          + "requireKnownInterceptorNames, which throws \"Aspect <n> lists unknown interceptor name: "
          + "N\" at the first aspect, in declared order, that lists another name; create runs only "
          + "after scanAndLoad returns.");

  static final Observation observedInterceptBuildsStepsFromSelectedAspect =
      observation("core.O27", FORALL_CODE_READ)
      .forAll(capabilityName, interceptedHandler)
      .given(InterceptedAs.of(capabilityName, interceptedHandler))
      .then((forAll(position).that(
                num(1).le(position).and(position.le(interceptorCount.of(interceptedHandler)))
                    .implies(exists(javaClass).that(StepIs.of(interceptedHandler, position, javaClass)))))
                .and(forAll(position, javaClass1, javaClass2).that(
                        StepIs.of(interceptedHandler, position, javaClass1)
                            .and(StepIs.of(interceptedHandler, position, javaClass2))
                            .implies(javaClass1.eq(javaClass2))))
                .and(forAll(position, javaClass).that(
                        StepIs.of(interceptedHandler, position, javaClass)
                            .implies(num(1).le(position)
                                    .and(position.le(interceptorCount.of(interceptedHandler)))
                                    .and(exists(jar).that(InJar.of(javaClass, jar)))
                                    .and(exists(interceptorName).that(
                                            DeclaresInterceptorName.of(javaClass, interceptorName)
                                                .and(AppliesTo.of(loaderAspectsConfiguration, capabilityName, interceptorName)))))))
                .and(forAll(interceptorName).that(
                        AppliesTo.of(loaderAspectsConfiguration, capabilityName, interceptorName)
                            .implies(exists(position, javaClass).that(
                                    StepIs.of(interceptedHandler, position, javaClass)
                                        .and(DeclaresInterceptorName.of(javaClass, interceptorName))))))
                .and(forAll(aspectIndex, position1, position2, javaClass1, javaClass2, interceptorName1, interceptorName2).that(
                        Selected.of(loaderAspectsConfiguration, capabilityName, aspectIndex)
                            .and(StepIs.of(interceptedHandler, position1, javaClass1))
                            .and(StepIs.of(interceptedHandler, position2, javaClass2))
                            .and(DeclaresInterceptorName.of(javaClass1, interceptorName1))
                            .and(DeclaresInterceptorName.of(javaClass2, interceptorName2))
                            .implies(position1.lt(position2)
                                    .iff(ListedBefore.of(loaderAspectsConfiguration, aspectIndex, interceptorName1, interceptorName2))))))
      .subject("io.eventbob.core.JarHandlerLoader#intercept")
      .file("io.eventbob.core/src/main/java/io/eventbob/core/JarHandlerLoader.java")
      .token("applied.add(interceptors.get(name));")
      .check("test JarHandlerLoaderTest#loadHandlers_appliesInterceptorsPerCapabilityName")
      .gloss("intercept takes the list aspects.interceptorNamesFor(n) returns, the selected aspect's "
          + "names in listed order (core.O11, core.O15), and builds one InterceptedCapability whose "
          + "k-th AppliedInterceptor is the instance created from the one loaded class declaring the "
          + "k-th name; scanAndLoad has already rejected a duplicate and an unknown name (core.O23, "
          + "core.O26), so interceptors.get(name) finds that class. size(w) is the list size.");

  static final Observation observedCreateReturnsOneInterceptedCapabilityPerName =
      observation("core.O28", FORALL_CODE_READ)
      .forAll(capabilityName)
      .that((forAll(state, handler).that(
                not(InvalidJars)
                    .and(Bound.of(state, capabilityName, handler).or(BuiltIn.of(capabilityName, handler)))
                    .implies(exists(interceptedHandler).that(
                            InterceptedAs.of(capabilityName, interceptedHandler)))))
                .and(forAll(interceptedHandler1, interceptedHandler2).that(
                        InterceptedAs.of(capabilityName, interceptedHandler1)
                            .and(InterceptedAs.of(capabilityName, interceptedHandler2))
                            .implies(interceptedHandler1.eq(interceptedHandler2))))
                .and(forAll(interceptedHandler).that(
                        InterceptedAs.of(capabilityName, interceptedHandler)
                            .implies((exists(javaClass, jar).that(
                                    InJar.of(javaClass, jar).and(Declares.of(javaClass, capabilityName))))
                                    .or(exists(handler).that(BuiltIn.of(capabilityName, handler))))))
                .and(forAll(state, interceptedHandler, handler).that(
                        InterceptedAs.of(capabilityName, interceptedHandler)
                            .and(Bound.of(state, capabilityName, handler)
                                    .or(BuiltIn.of(capabilityName, handler)))
                            .implies(Intercepts.of(interceptedHandler, handler)
                                    .and(interceptorCount.of(interceptedHandler).eq(num(0))
                                            .implies(interceptedHandler.eq(handler)))))))
      .subject("io.eventbob.core.JarHandlerLoader#create")
      .file("io.eventbob.core/src/main/java/io/eventbob/core/JarHandlerLoader.java")
      .token("handlers.put(capability, intercept(capability, handler, interceptors)));")
      .check("test "
          + "JarHandlerLoaderTest#loadHandlers_withAspectListingNoInterceptor_registersHandlerUnchanged")
      .gloss("InterceptedAs(n,w) iff the map loadHandlers returns holds w under n. create puts, under "
          + "each built-in name and each name a loaded capability class declares, intercept(n, handler, "
          + "interceptors), and no other entry; intercept returns the handler itself when the name "
          + "selects no aspect or an aspect with an empty list. create runs only after scanAndLoad "
          + "passes every check. "
          + "JarHandlerLoaderTest#loadHandlers_appliesSelectedInterceptorsToBuiltInCapability covers a "
          + "built-in. For a JAR capability, the handler create passes to intercept is the "
          + "ContextClassLoaderEventHandler that CapabilityClass#create wraps around the instance h "
          + "that Bound reads; it denotes h (core.V5), so Intercepts(w,h) holds and, when size(w) = 0, "
          + "w = h. The check test asserts that the handler registered unchanged is that decorator.");

  static final Observation observedProcessEventCallsTheInterceptedCapability =
      observation("core.O29", FORALL_CODE_READ)
      .forAll(state, event, invocation, handler, resultEvent, anyResult)
      .given(Registered.of(state, targetOf.of(event), handler))
      .and(not(RouterClosed.of(state)))
      .and(Intercepts.of(interceptedCapabilityOf.of(invocation), handler))
      .and(eventOf.of(invocation).eq(event))
      .then((CallerGets.of(invocation, resultOf.of(resultEvent))
                .implies(Routes.of(state, event, resultEvent).and(not(Fails.of(state, event)))))
                .and(CallerGets.of(invocation, anyResult).and(IsFailure.of(anyResult))
                        .implies(Fails.of(state, event))))
      .subject("io.eventbob.core.EventBob#processEvent")
      .file("io.eventbob.core/src/main/java/io/eventbob/core/EventBob.java")
      .token("return delegate.handle(event, eventBuilder, dispatcher);")
      .check("test EventBobTest#invokesOnErrorCallbackWhenHandlerThrows")
      .gloss("processEvent calls handle on the handler its map holds under the target, the intercepted "
          + "capability for a capability the loader returns (core.O28); the event it returns completes "
          + "the future, and any Throwable it throws enters exceptionally, the handler failure path. A "
          + "null return completes the future with null, which is no Event (core.O7).");

  static final Observation observedScanWarnsOfUnlistedInterceptor =
      observation("core.O30", FORALL_CODE_READ)
      .forAll(interceptorName)
      .given(Warned.of(interceptorName))
      .then((exists(state).that(DiscoveryComplete.of(state)))
                .and(not(InvalidJars))
                .and(exists(javaClass, jar).that(
                        InJar.of(javaClass, jar).and(DeclaresInterceptorName.of(javaClass, interceptorName))))
                .and(not(exists(aspectIndex).that(
                            Lists.of(loaderAspectsConfiguration, aspectIndex, interceptorName)))))
      .subject("io.eventbob.core.JarHandlerLoader#scanAndLoad")
      .file("io.eventbob.core/src/main/java/io/eventbob/core/JarHandlerLoader.java")
      .token("logger.log(Level.WARNING, \"Interceptor listed by no aspect: \" + interceptorClass.name()")
      .check("test JarHandlerLoaderTest#loadHandlers_withUnlistedInterceptor_logsWarningNamingIt")
      .gloss("scanAndLoad logs one WARNING \"Interceptor listed by no aspect: N (P)\" per loaded "
          + "interceptor class whose name no aspect lists, after the loop over every JAR and after "
          + "requireKnownInterceptorNames, so only when every check made before anything is created has "
          + "passed; a check that fails throws first and no warning is logged. Creation, which may "
          + "still abort, runs later. Only this direction is read: a JAR that is missing or cannot be "
          + "read, a class entry that cannot be parsed, or a capability class whose descriptor carries "
          + "no usable declaration also throws before the warning, and the condition does not carry "
          + "each of these faults, so the converse (core.A51) is stronger than the code.");

  static final Observation observedUnusableInterceptorClassIsNotLoadable =
      observation("core.O31", FORALL_CODE_READ)
      .forAll(javaClass, capabilityName, interceptorName)
      .that((MarkedNameless.of(javaClass).implies(not(Loadable.of(javaClass))))
                .and(Declares.of(javaClass, capabilityName)
                        .and(DeclaresInterceptorName.of(javaClass, interceptorName))
                        .implies(not(Loadable.of(javaClass)))))
      .subject("io.eventbob.core.JarHandlerLoader#interceptorName")
      .file("io.eventbob.core/src/main/java/io/eventbob/core/JarHandlerLoader.java")
      .token("+ \" declares no interceptor name\", cause);")
      .check("test JarHandlerLoaderTest#loadHandlers_withInterceptorWithoutName_throws")
      .gloss("scan classifies a class file by its annotation descriptors, so a class file that carries "
          + "@InterceptorName is an interceptor class even when its value is unusable; interceptorName "
          + "then throws \"declares no interceptor name\". A class file with both descriptors throws "
          + "\"declares both a capability and an interceptor name\" "
          + "(JarHandlerLoaderTest#loadHandlers_withClassDeclaringCapabilityAndInterceptor_throws). "
          + "Both throw in scanAndLoad, before create runs.");

  // ---------------------------------------------------------------------------------------------
  // §6. Export
  // ---------------------------------------------------------------------------------------------

  static final Export exportedSorts = export("core.X1").sorts(State, Jar, Class, Name, Handler,
          ClassLoader, Event, InterceptorName, AspectsConfiguration, AspectsDeclaration, Invocation,
          Result);

  static final Export exportedFunctionsAndConstants = export("core.X2").funcs(classOf, targetOf,
          interceptorCount, interceptedCapabilityOf, eventOf, resultOf).consts(loaderAspectsConfiguration);

  static final Export exportedPredicates = export("core.X3").preds(InJar, Declares, Discovered,
          Instantiated, Bound, CreatedFor, Closed, Registered, Routes, Fails, CallbackReturns,
          ErrorEnvelope, InFlight, GraceElapsed, RouterClosed, LoaderClosed, Aborted, Step,
          DeclaresInterceptorName, BuiltIn, MarkedNameless, AspectAt, Matches, Lists, ListedBefore,
          Selected, BadPattern, BadEntry, ListsTwice, CreatedFrom, Intercepts, InterceptedAs, StepIs, Acts,
          PassesOn, IsFailure, Leaves, NextGives, CallerGets, Warned);

  static final Export exportedDefinitions = export("core.X4").defs(skippedDefinition,
          discoveryCompleteDefinition, missDefinition, fluents, invalidJarsDefinition, appliesToDefinition,
          faultyDefinition, endsDefinition, failsOnEventDefinition);

  static final Export exportedSteps = export("core.X5").steps(scanJarForHandlersStep,
          instantiateHandlerStep, produceErrorEnvelopeStep, routeEventBeginStep, routeEventEndStep,
          shutdownMicrolithStep, abortStartupStep);

  static final Export exportedComposites = export("core.X6").composites(finishDefinition,
          startMicrolithDefinition, startupAbortedDefinition, routeInboundDefinition, delegateDefinition);

  static final Export exportsDuplicateCapabilityNameAcrossClassesBlocksInstantiation =
      export("core.X7").sentence(duplicateCapabilityNameAcrossClassesBlocksInstantiation);

  static final Export exportsDuplicateCapabilityNameAcrossJarsBlocksInstantiation =
      export("core.X8").sentence(duplicateCapabilityNameAcrossJarsBlocksInstantiation);

  static final Export exportsJarClassLoaderClosesOnlyAfterRouterCloses =
      export("core.X9").sentence(jarClassLoaderClosesOnlyAfterRouterCloses);

  static final Export exportsEveryRoutingCompletesWithAnEvent =
      export("core.X10").sentence(everyRoutingCompletesWithAnEvent);

  static final Export exportsMissIsAFailure = export("core.X11").sentence(missIsAFailure);

  static final Export exportsCallbackEventIsTheResultOnAMiss =
      export("core.X12").sentence(callbackEventIsTheResultOnAMiss);

  static final Export exportsFailureWithoutCallbackEventGivesErrorEnvelope =
      export("core.X13").sentence(failureWithoutCallbackEventGivesErrorEnvelope);

  static final Export exportsInFlightAfterCloseMeansGraceElapsed =
      export("core.X14").sentence(inFlightAfterCloseMeansGraceElapsed);

  static final Export exportsLoaderClosesOnlyAfterRouterCloses =
      export("core.X15").sentence(loaderClosesOnlyAfterRouterCloses);

  static final Export exportsStepIsOneOfTheSevenTransformations =
      export("core.X16").sentence(stepIsOneOfTheSevenTransformations);

  static final Export exportsAtMostOneRoutingResult = export("core.X17").sentence(atMostOneRoutingResult);

  static final Export exportsCallbackEventIsTheResultOnAHandlerFailure =
      export("core.X18").sentence(callbackEventIsTheResultOnAHandlerFailure);

  static final Export exportsAtMostOneInterceptorNamePerClass =
      export("core.X19").sentence(atMostOneInterceptorNamePerClass);

  static final Export exportsListedOrderIsAStrictTotalOrder =
      export("core.X20").sentence(listedOrderIsAStrictTotalOrder);

  static final Export exportsFirstMatchingAspectIsSelected =
      export("core.X21").sentence(firstMatchingAspectIsSelected);

  static final Export exportsAspectsConfigurationCreatedIffNoAspectIsFaulty =
      export("core.X22").sentence(aspectsConfigurationCreatedIffNoAspectIsFaulty);

  static final Export exportsBadPatternOrRepeatedNameIsFaulty =
      export("core.X23").sentence(badPatternOrRepeatedNameIsFaulty);

  static final Export exportsInterceptedCapabilityWrapsOneHandler =
      export("core.X24").sentence(interceptedCapabilityWrapsOneHandler);

  static final Export exportsStepActsIffEarlierInterceptorsPassedOn =
      export("core.X25").sentence(stepActsIffEarlierInterceptorsPassedOn);

  static final Export exportsStepsActOnlyOnTheInvocationEvent =
      export("core.X26").sentence(stepsActOnlyOnTheInvocationEvent);

  static final Export exportsNextGivesTheResultOfTheNextStep =
      export("core.X27").sentence(nextGivesTheResultOfTheNextStep);

  static final Export exportsActingStepLeavesAtMostOneResult =
      export("core.X28").sentence(actingStepLeavesAtMostOneResult);

  static final Export exportsCallerGetsTheFirstStepResult =
      export("core.X29").sentence(callerGetsTheFirstStepResult);

  static final Export exportsOneInterceptedCapabilityPerName =
      export("core.X30").sentence(oneInterceptedCapabilityPerName);

  static final Export exportsStepsAreTheSelectedInterceptorsInListedOrder =
      export("core.X31").sentence(stepsAreTheSelectedInterceptorsInListedOrder);

  static final Export exportsReturnedEventsAreTheNonFailureResults =
      export("core.X32").sentence(returnedEventsAreTheNonFailureResults);

  static final Export exportsInvocationIsTheRouting = export("core.X33").sentence(invocationIsTheRouting);

  static final Export exportsUnlistedInterceptorNameIsWarned =
      export("core.X34").sentence(unlistedInterceptorNameIsWarned);

  static final Export exportsNamelessInterceptorMarkerIsNotLoadable =
      export("core.X35").sentence(namelessInterceptorMarkerIsNotLoadable);

  static final Export exportsCapabilityAndInterceptorClassIsNotLoadable =
      export("core.X36").sentence(capabilityAndInterceptorClassIsNotLoadable);

  static final Export exportsInterceptorJarClassLoaderClosesOnlyAfterRouterCloses =
      export("core.X37").sentence(interceptorJarClassLoaderClosesOnlyAfterRouterCloses);

  // ---------------------------------------------------------------------------------------------
  // §7. Mappings
  // ---------------------------------------------------------------------------------------------

  static final None noMappings = none("core.M0", "core imports no theory (core.U0)");

  // ---------------------------------------------------------------------------------------------
  // §8. Scenarios
  // ---------------------------------------------------------------------------------------------

  static final Scenario scenarioRouteOneEventThenShutDown = scenario("core.S1")
      .then(ScanJarForHandlers.of(state0, state1, jar1))
      .then(InstantiateHandler.of(state1, state2, javaClass1, handler1))
      .then(RouteEventBegin.of(state2, state3, event1))
      .then(RouteEventEnd.of(state3, state4, event1, resultEvent1))
      .then(ShutdownMicrolith.of(state4, state5))
      .gloss("One JAR j1 whose class c1 declares n1; the router holds h1 under n1; e1 targets n1 and "
          + "completes with r1; shutdown closes the class loader of j1.");

  static final Scenario scenarioAbortAfterFirstScan = scenario("core.S2")
      .then(ScanJarForHandlers.of(state0, state1, jar1))
      .then(AbortStartup.of(state1, state2))
      .gloss("JARs j1 and j2 hold distinct classes that both declare n1; the scan of j1 creates its "
          + "class loader, and AbortStartup closes it.");

  // ---------------------------------------------------------------------------------------------
  // The theory file: every statement, by section, in the order of the source file.
  // ---------------------------------------------------------------------------------------------

  static final Theory THEORY = theory("core", "io.eventbob.core Theory")
      .section(IDENTITY, identityArtifactId, identityPackaging, identityKind)
      .section(IMPORTS, noImports)
      .section(SIGNATURE, State, Jar, Class, Name, Handler, ClassLoader, Event, classOf, targetOf, InJar,
          Declares, Loadable, Discovered, Instantiated, Bound, CreatedFor, Sees, Closed, Registered,
          Routes, Fails, CallbackReturns, ErrorEnvelope, InFlight, GraceElapsed, RouterClosed,
          LoaderClosed, InCore, InJdk, DependsOn, Public, InLoadingLayer, skippedDefinition,
          discoveryCompleteDefinition, missDefinition, Step, fluents, Aborted, ImplementsHandler,
          Creatable, CallbackThrows, ShutdownInterrupted, invalidJarsDefinition, scanAnyDefinition,
          instantiateAnyDefinition, finishDefinition, startMicrolithDefinition, startupAbortedDefinition,
          routeInboundDefinition, delegateDefinition, InterceptorName, AspectsConfiguration,
          AspectsDeclaration, Invocation, Result, ContextClassLoader, DeclaresInterceptorName, AspectAt,
          Matches, Lists, ListedBefore, Selected, appliesToDefinition, faultyDefinition, BadPattern,
          ListsTwice, CreatedFrom, CreationFails, InInterceptionLayer, Intercepts, interceptorCount,
          interceptorClassLoader, interceptedCapabilityOf, eventOf, Acts, PassesOn, IsFailure, Leaves,
          NextGives, CallerGets, Misuse, ActsAgain, StartsWith, RunsWith, FinishesWith, endsDefinition,
          failsOnEventDefinition, BuiltIn, loaderAspectsConfiguration, BadEntry, MarkedNameless,
          InterceptedAs, StepIs, resultOf, Warned)
      .section(AXIOMS, boundHandlerDeclaresACapability, skippedClassIsNeverDiscovered,
          discoveredClassIsSeenByItsJarClassLoader, oneClassLoaderPerJar, oneJarPerClassLoader,
          instantiationOnlyAfterDiscoveryCompletes,
          duplicateCapabilityNameAcrossClassesBlocksInstantiation, unloadableClassBlocksInstantiation,
          jarContributingNothingBlocksInstantiation, duplicateCapabilityNameAcrossJarsBlocksInstantiation,
          oneInstancePerClass, namesOfOneClassShareOneInstance, jarClassLoaderClosesOnlyAfterRouterCloses,
          everyRoutingCompletesWithAnEvent, missIsAFailure, callbackEventIsTheResultOnAMiss,
          failureWithoutCallbackEventGivesErrorEnvelope, inFlightAfterCloseMeansGraceElapsed,
          loaderClosesOnlyAfterRouterCloses, coreDependsOnlyOnCoreAndJdk, loadingLayerIsNotPublic,
          everyJarClassLoaderSeesCoreTypes, jarClassLoaderSeesNoOtherJar, throwingCallbackReturnsNoEvent)
      .section(TRANSFORMATIONS, scanJarForHandlersStep, instantiateHandlerStep, produceErrorEnvelopeStep,
          routeEventBeginStep, routeEventEndStep, shutdownMicrolithStep, abortStartupStep,
          stepIsOneOfTheSevenTransformations, atMostOneRoutingResult,
          callbackEventIsTheResultOnAHandlerFailure, atMostOneInterceptorNamePerClass,
          listedOrderIsAStrictTotalOrder, firstMatchingAspectIsSelected,
          aspectsConfigurationCreatedIffNoAspectIsFaulty, badPatternOrRepeatedNameIsFaulty,
          interceptionLayerIsNotPublic, interceptedCapabilityWrapsOneHandler,
          stepActsIffEarlierInterceptorsPassedOn, stepsActOnlyOnTheInvocationEvent,
          nextGivesTheResultOfTheNextStep, actingStepLeavesAtMostOneResult, callerGetsTheFirstStepResult,
          noStepIsCalledTwice, interceptorRunsWithItsOwnClassLoader,
          handlerRunsWithTheStartingContextLoader, contextLoaderIsRestored,
          duplicateInterceptorNameBlocksInstantiation, builtInNameClaimedByJarBlocksInstantiation,
          unknownListedInterceptorNameBlocksInstantiation, oneInterceptedCapabilityPerName,
          stepsAreTheSelectedInterceptorsInListedOrder, returnedEventsAreTheNonFailureResults,
          invocationIsTheRouting, unlistedInterceptorNameIsWarned, namelessInterceptorMarkerIsNotLoadable,
          capabilityAndInterceptorClassIsNotLoadable, interceptorJarClassLoaderClosesOnlyAfterRouterCloses)
      .section(OBSERVATIONS, observedScanRejectsDuplicateCapabilityName,
          observedAbortClosesEveryOpenedClassLoader, observedCapabilityNameAloneIsTheKey,
          observedBuilderKeepsOneHandlerPerName, observedRouterIsEventBob,
          observedDispatcherIsProcessEvent, observedHandlerReturningNullGivesNoResult,
          observedThrowingCallbackGivesNoResult, observedCloseWaitsForGraceOrInterrupt,
          observedInterceptorNameIsNotRepeatable, observedFirstMatchingAspectIsSelected,
          observedPatternMatchesWholeNameOnly, observedCompileReportsFirstFaultyAspect,
          observedCompileRejectsBadPatternAndRepeatedName, observedCompiledAspectKeepsListedOrder,
          observedInvokeRunsStepsInOrder, observedProceedPassesResultsUnchanged,
          observedSecondProceedFails, observedEachStepRunsWithItsClassLoader,
          observedHandleRestoresContextLoader, observedInterceptionTypesAreNotPublic,
          observedInterceptedCapabilityHoldsOneHandler, observedScanRejectsDuplicateInterceptorName,
          observedScanRejectsBuiltInName, observedScanRejectsJarContributingNothing,
          observedScanRejectsUnknownListedInterceptorName, observedInterceptBuildsStepsFromSelectedAspect,
          observedCreateReturnsOneInterceptedCapabilityPerName,
          observedProcessEventCallsTheInterceptedCapability, observedScanWarnsOfUnlistedInterceptor,
          observedUnusableInterceptorClassIsNotLoadable)
      .section(EXPORT, exportedSorts, exportedFunctionsAndConstants, exportedPredicates,
          exportedDefinitions, exportedSteps, exportedComposites,
          exportsDuplicateCapabilityNameAcrossClassesBlocksInstantiation,
          exportsDuplicateCapabilityNameAcrossJarsBlocksInstantiation,
          exportsJarClassLoaderClosesOnlyAfterRouterCloses, exportsEveryRoutingCompletesWithAnEvent,
          exportsMissIsAFailure, exportsCallbackEventIsTheResultOnAMiss,
          exportsFailureWithoutCallbackEventGivesErrorEnvelope, exportsInFlightAfterCloseMeansGraceElapsed,
          exportsLoaderClosesOnlyAfterRouterCloses, exportsStepIsOneOfTheSevenTransformations,
          exportsAtMostOneRoutingResult, exportsCallbackEventIsTheResultOnAHandlerFailure,
          exportsAtMostOneInterceptorNamePerClass, exportsListedOrderIsAStrictTotalOrder,
          exportsFirstMatchingAspectIsSelected, exportsAspectsConfigurationCreatedIffNoAspectIsFaulty,
          exportsBadPatternOrRepeatedNameIsFaulty, exportsInterceptedCapabilityWrapsOneHandler,
          exportsStepActsIffEarlierInterceptorsPassedOn, exportsStepsActOnlyOnTheInvocationEvent,
          exportsNextGivesTheResultOfTheNextStep, exportsActingStepLeavesAtMostOneResult,
          exportsCallerGetsTheFirstStepResult, exportsOneInterceptedCapabilityPerName,
          exportsStepsAreTheSelectedInterceptorsInListedOrder,
          exportsReturnedEventsAreTheNonFailureResults, exportsInvocationIsTheRouting,
          exportsUnlistedInterceptorNameIsWarned, exportsNamelessInterceptorMarkerIsNotLoadable,
          exportsCapabilityAndInterceptorClassIsNotLoadable,
          exportsInterceptorJarClassLoaderClosesOnlyAfterRouterCloses)
      .section(MAPPINGS, noMappings)
      .section(SCENARIOS, scenarioRouteOneEventThenShutDown, scenarioAbortAfterFirstScan);
}
