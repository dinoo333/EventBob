# Reading Theory Expressions

This manual teaches you to read the formulas in the theory files aloud, as English sentences. It assumes you have never
seen logic notation. Read [Reading the Theory Files](theory_reading_guide.md) first for the file layout and statement
IDs.

Every real formula below is copied word for word from the theory files. Examples marked "Made up" are about users and
orders; they appear in no theory file.

## Contents

1. [How to use this manual](#1-how-to-use-this-manual)
2. [Words and objects](#2-words-and-objects)
3. [Declarations](#3-declarations)
4. [The symbols, one by one](#4-the-symbols-one-by-one)
   - [4.1 Names, parentheses, commas and the dot](#41-names-parentheses-commas-and-the-dot)
   - [4.2 Not](#42-not)
   - [4.3 And](#43-and)
   - [4.4 Or](#44-or)
   - [4.5 If … then](#45-if--then)
   - [4.6 Exactly when](#46-exactly-when)
   - [4.7 False](#47-false)
   - [4.8 For every](#48-for-every)
   - [4.9 There is](#49-there-is)
   - [4.10 Equal and different](#410-equal-and-different)
   - [4.11 Numbers](#411-numbers)
   - [4.12 Kinds in declarations](#412-kinds-in-declarations)
   - [4.13 Sets](#413-sets)
   - [4.14 And over a set](#414-and-over-a-set)
   - [4.15 States and steps](#415-states-and-steps)
   - [4.16 Keeping facts unchanged](#416-keeping-facts-unchanged)
   - [4.17 Any number of steps](#417-any-number-of-steps)
   - [4.18 One microlith's copy](#418-one-microliths-copy)
   - [4.19 Talking about formulas](#419-talking-about-formulas)
   - [4.20 Symbols the files do not use](#420-symbols-the-files-do-not-use)
5. [Truth in a run vs. proof](#5-truth-in-a-run-vs-proof)
6. [First-order logic, transitive closure and schemes](#6-first-order-logic-transitive-closure-and-schemes)
7. [Grouping and scope](#7-grouping-and-scope)
8. [Tags in brackets](#8-tags-in-brackets)
9. [A method for reading any formula](#9-a-method-for-reading-any-formula)
10. [Worked translations](#10-worked-translations)
11. [Pitfalls](#11-pitfalls)
12. [Quick reference](#12-quick-reference)

## 1. How to use this manual

Read §2 to §4 once, in order. They build on each other. Then use §9 as a recipe and §12 as a cheat sheet.

A formula never does anything. It states something that is true or false. Reading a formula means turning it into one
English sentence that states the same thing, no more and no less.

## 2. Words and objects

A formula talks about things, such as microliths, JARs, classes, states and invocations. It uses four kinds of words.

**Variables** stand for any thing of one kind, like a loop variable. A letter's kind depends on the theory file:

- In the product theory (`docs/theory.md`): `m` a microlith, `c` a capability, `j` a JAR, `i` an interceptor, `k` an
  invocation, `p` an aspect position, `n` an interceptor name.
- In the core theory (`io.eventbob.core/docs/theory.md`): `s` a state, `c` a class, `n` a capability name, `h` a
  handler, `j` a JAR, `g` an aspects configuration, `d` the aspects given to its creation, `p` an aspect position,
  `x` and `y` interceptor names, `w` an intercepted capability, `v` an invocation, `k` a step number, `r` a result,
  `l` a class loader.

These letters are habits, not rules. Always check the declaration (§3) of a predicate the variable appears in.

**Constants** name one fixed thing, like an enum constant: `mCore` (the module `io.eventbob.core`), `Healthcheck`,
`M_noCaps` (one acceptance test run).

**Predicates** state a yes/no fact about things, like a boolean method. `Starts(m)` reads "m starts".
`Declares(c,n)` reads "class c declares name n".

**Functions** give one thing for other things, like a method that always returns a value. `classOf(h)` is "the class
of handler h". `size(w)` is "the number of interceptors that w applies".

## 3. Declarations

The Signature section (§2 of each theory file) declares every word before a formula uses it. Each declaration is a `V`
statement.

| Declaration | Read aloud | Software analogy | Real example |
|---|---|---|---|
| `sort X` | "X is a kind of thing" | a type | `prod.V10  sort Microlith` |
| `const a, b : X` | "a and b are fixed things of kind X" | enum constants | `prod.V4  const Domain, InfraLib, App, CapJars : Layer` |
| `pred P ⊆ A × B` | "P is a yes/no fact about an A and a B" | `boolean p(A a, B b)` | `core.V11  pred Declares ⊆ Class × Name` |
| `pred P ⊆ A` | "P is a yes/no fact about an A" | `boolean p(A a)` | `prod.V27  pred Starts ⊆ Microlith` |
| `func f : A → B` | "f gives a B for each A" | `B f(A a)` that always returns | `core.V8  func classOf : Handler → Class` |
| `func f : A × B → C` | "f gives a C for each A and B" | `C f(A a, B b)` | `prod.V95  func reaching : Microlith × Invocation × Interceptor → Result` |
| `def …` | "this name means, by definition, …" | a helper method | `core.V33  def ∀c. Skipped(c) ↔ ¬(∃n. Declares(c,n)) ∧ ¬(∃x. DeclaresIName(c,x)) ∧ ¬MarkedNameless(c)` |

A `func` gives exactly one result for each input. A `def` adds no new fact: it names a longer formula.

## 4. The symbols, one by one

Each subsection gives the meaning, an analogy, a made-up example, a real example and common misreadings.

### 4.1 Names, parentheses, commas and the dot

**Meaning.** `P(a,b)` applies predicate or function `P` to `a` and `b`, as a method call does. Parentheses also
group, as in arithmetic: `¬(A ∧ B)`. In `∀x,y.` the comma lists several variables. The dot after a quantifier ends the
variable list; the formula after it is what the quantifier speaks about.

Made up: `Owns(u,o)` reads "user u owns order o". `∀u,o. …` reads "for every user u and every order o, …".

Real:

```text
core.A28  [FOL]  ∀c,x,y. DeclaresIName(c,x) ∧ DeclaresIName(c,y) → x = y
```

Read: "For every class c and interceptor names x and y: if c declares interceptor name x and c declares interceptor
name y, then x and y are the same name." In short: a class declares at most one interceptor name.

**Misreading.** The dot is not a full stop. It does not end the formula.

### 4.2 Not

**Symbol:** `¬`. **Meaning.** `¬A` is true exactly when A is false. Analogy: `!a` in Java.

Made up: `¬Paid(o)` reads "order o is not paid".

Real:

```text
core.A33  [FOL]  ∀c. InInterceptionLayer(c) → ¬Public(c)
```

Read: "For every type c: if c belongs to the Interception layer, then c is not public API of the module."

**Misreading.** `¬` covers only what follows it directly: `¬A ∧ B` is "(not A) and B", not "not (A and B)".

### 4.3 And

**Symbol:** `∧`. **Meaning.** `A ∧ B` is true when both A and B are true. Analogy: `a && b`.

Made up: `Paid(o) ∧ Shipped(o)` reads "order o is paid and shipped".

Real: `core.A28` in 4.1 joins two facts with `∧`: "c declares x and c declares y".

**Misreading.** `∧` says nothing about order in time. `A ∧ B` is the same as `B ∧ A`.

### 4.4 Or

**Symbol:** `∨`. **Meaning.** `A ∨ B` is true when A is true, or B is true, or both. Analogy: `a || b`.

Made up: `Admin(u) ∨ Owns(u,o)` reads "u is an admin or owns order o (or both)".

Real:

```text
core.A20  [FOL]  ∀c,d. InCore(c) ∧ DependsOn(c,d) → InCore(d) ∨ InJdk(d)
```

Read: "For all types c and d: if c is a type of the core module and c imports d, then d is a core type or a JDK type."

**Misreading.** `∨` is not "either … or, but not both". Both may hold.

### 4.5 If … then

**Symbol:** `→`. **Meaning.** `A → B` reads "if A then B". It is false in one case only: A is true and B is false.

| A | B | A → B |
|---|---|---|
| true | true | true |
| true | false | **false** |
| false | true | true |
| false | false | true |

Analogy: a rule "if an order is paid, it ships". Only a paid order that does not ship breaks the rule. An unpaid order
cannot break it, whether it ships or not. So `A → B` is true whenever A is false. This is called vacuous truth.

Made up: `∀o. Paid(o) → Shipped(o)` reads "every paid order is shipped".

Real: `core.A33` in 4.2. Read: "if c is in the Interception layer, then c is not public". A type outside that layer
satisfies the rule whether it is public or not.

**Misreadings.**

- `→` is not cause and effect. It does not say A makes B happen.
- `→` is not time order. It does not say A happens first.
- `A → B` is not `B → A`. "Every paid order ships" does not say "every shipped order is paid".

### 4.6 Exactly when

**Symbol:** `↔`. **Meaning.** `A ↔ B` reads "A if and only if B", or "A exactly when B". It is true when A and B are
both true or both false. In a `def`, it gives the meaning of a new word. Analogy: `a == b` for two booleans.

Made up: `∀o. Late(o) ↔ Shipped(o) ∧ ¬OnTime(o)` reads "an order is late exactly when it is shipped and not on time".

Real:

```text
core.V33  def ∀c. Skipped(c) ↔ ¬(∃n. Declares(c,n)) ∧ ¬(∃x. DeclaresIName(c,x)) ∧ ¬MarkedNameless(c)
```

Read: "A class c is skipped exactly when there is no capability name n that c declares, no interceptor name x that c
declares, and c does not carry the interceptor-name marker without a usable name."

**Misreading.** `↔` is stronger than `→`. `A ↔ B` says both `A → B` and `B → A`.

### 4.7 False

**Symbol:** `⊥`. **Meaning.** `⊥` is a statement that is always false. Analogy: the literal `false`.

Made up: `∀o. Refunded(o) ↔ ⊥` reads "no order is ever refunded".

Real:

```text
accp.A1  [FOL][closed-world]  ∀s,s'. StepAccp(s,s') ↔ ⊥
```

Read: "For all states s and s': there is a step of accp from s to s' exactly when false holds." That is: accp has no
step at all. The `.gloss` says an aggregator has no run of its own.

**Misreading.** `⊥` is not "unknown". It is definitely false.

### 4.8 For every

**Symbol:** `∀`. **Meaning.** `∀x. A` is true when A holds for every thing x of x's kind. Analogy:
`users.stream().allMatch(u -> …)`. Over an empty collection, `allMatch` returns true. So does `∀`.

Made up: `∀u. Active(u)` reads "every user is active".

Real: `core.A28` in 4.1 and `core.A33` in 4.2 both start with `∀`.

**Misreadings.**

- `∀` does not say any thing exists. "Every refunded order is logged" is true when no order is refunded.
- `∀x. A → B` says nothing about the x for which A is false.

### 4.9 There is

**Symbol:** `∃`. **Meaning.** `∃x. A` is true when A holds for at least one x. Analogy: `anyMatch`. Over an empty
collection, `anyMatch` returns false. So does `∃`.

Made up: `∃o. Owns(u,o) ∧ Paid(o)` reads "u owns at least one paid order".

Real:

```text
prod.V57  def ∀m,i. HasInterceptor(m,i) ↔ ∃j. JarSupplied(m,j) ∧ JarContributesInterceptor(m,j,i)
```

Read: "Microlith m has interceptor i exactly when there is a JAR j that is supplied to m and contributes i in m."

**Misreadings.**

- `∃` means "at least one", not "exactly one".
- `¬∃x. A` ("there is no x with A") differs from `∃x. ¬A` ("some x lacks A"). See §11.

### 4.10 Equal and different

**Symbols:** `=` and `≠`. **Meaning.** `a = b` says a and b are the same thing. `a ≠ b` says they are different things.
Analogy: two references to the same object.

Made up: `owner(o) = u` reads "the owner of order o is u".

Real:

```text
brdw.O2  [ground]  M_brdDup ⊨ (∀j. SuppliedJar(j) ↔ j = brdJarEcho ∨ j = brdJarEchoCopy) ∧ brdJarEcho ≠ brdJarEchoCopy
```

Read: "In run `M_brdDup`: a JAR j is supplied exactly when j is `brdJarEcho` or j is `brdJarEchoCopy`; and these two
JARs are different." (`⊨` is explained in §5.)

**Misreading.** `=` compares things. `↔` compares statements. `Skipped(c)` is already a statement; the files never write
`Skipped(c) = true`.

### 4.11 Numbers

**Symbols:** `ℕ`, `<`, `≤`, `+`. **Meaning.** `ℕ` is the natural numbers 0, 1, 2, …. `a < b` is "a is less than b".
`a ≤ b` is "a is at most b". `a+1` is "a plus one". Aspect positions and step numbers are naturals.

Made up: `∀o. 1 ≤ items(o)` reads "every order has at least one item".

Real:

```text
prod.A8  [FOL]  rank(Domain) < rank(InfraLib)
core.A42  [FOL]  ∀v,l1,l2. RunsWith(v,size(cap(v))+1,l1) ∧ StartsWith(v,l2) → l1 = l2
```

Read `prod.A8`: "The rank of the Domain layer is less than the rank of the Infrastructure Library layer."

Read `core.A42`: "For every invocation v and class loaders l1 and l2: if, in v, step number size(cap(v))+1 is entered
with context class loader l1, and l2 is the context class loader of the calling thread when v's intercepted capability
is called, then l1 and l2 are the same." Step size(cap(v))+1 is the handler the intercepted capability wraps
(`core.V71`).

**Misreading.** `<` on aspect positions means "declared earlier". It is not a time comparison.

### 4.12 Kinds in declarations

**Symbols:** `×`, `⊆`, `:` and `→` in declarations (§3). **Meaning.** `A × B` is "an A and a B together".
`pred P ⊆ A × B` says P is a yes/no fact about an A and a B. `func f : A → B` says f takes an A and gives a B. The colon
separates the name from its kinds.

Made up: `pred Owns ⊆ User × Order` reads "Owns is a yes/no fact about a user and an order".

Real:

```text
core.V71  func size : Handler → ℕ
```

Read: "size gives a natural number for each handler."

**Misreadings.**

- `→` in a `func` declaration is not "implies". It points from the input kinds to the result kind.
- `⊆` in a declaration does not compare two predicates.

### 4.13 Sets

**Symbols:** `{…}`, `∈`, `{x : X | φ}`, `∪`, `∖`. **Meaning.**

- `{a, b, c}` is the set holding a, b and c.
- `{8..17, 19..24}` is the numbers 8 to 17 and 19 to 24.
- `x ∈ S` is "x is a member of S".
- `{x : X | φ}` is "the things x of kind X for which φ holds". Here `|` reads "such that".
- `S ∪ U` is "everything in S or in U". `S ∖ U` is "everything in S and not in U".

Analogy: `{x : X | φ}` is `xs.stream().filter(x -> φ)`.

Made up: `{o : Order | Paid(o)}` reads "the paid orders". `Admins ∪ Owners` reads "everyone who is an admin or an
owner".

Real:

```text
dw.M2  core sort Jar ↦ {j : Jar | SuppliedJar(j)}; every core quantifier over Jar is relativized to SuppliedJar
core.V48  def [TC]  ∀s,s'. StartupAborted(s,s') ↔ ∃t. (ScanAny ∪ InstantiateAny)*(s,t) ∧ AbortStartup(t,s')
```

Read `dw.M2`: "The core's kind Jar maps to the JARs j that are supplied. Every core quantifier over Jar is relativized
to supplied JARs." Relativized is the standard logic term: "for every JAR" becomes "for every supplied JAR", and "there
is a JAR" becomes "there is a supplied JAR".

Read the `∪` in `core.V48`: `ScanAny ∪ InstantiateAny` is the steps that are a scan or an instantiation. §10.11
translates the whole formula.

`∖` appears as `Keeps∖{…}` (4.16). `∈` appears in schemes ("for each fluent P ∈ F", §6.3) and under `⋀` (4.14).

**Misreadings.**

- `|` inside braces is not the ASCII fallback for `∨`.
  [Reading conventions](theory.md#reading-conventions) in `docs/theory.md` states this reading. The set-builder form
  occurs only in Mappings: `dw.M2`, `spring.M2`, `brdw.M1`, `brsp.M1`, `dwecho.M1`, `specho.M1`, `dwupper.M1` and
  `spupper.M1`.
- `∈` never states that a microlith or other thing belongs to a set. Inside a Goal it appears only as the index of
  `prod.G18`'s `⋀`, ranging over Goal numbers. Elsewhere it ranges over fluents in scheme clauses (`core.V37`,
  `dw.V25`).

### 4.14 And over a set

**Symbol:** `⋀`. **Meaning.** `⋀_{x ∈ S} A_x` is "A_x holds for every x in S". It is one long `∧` with one part per
member of S. Analogy: a loop that checks every element of a fixed list.

Made up: `⋀_{d ∈ {Mon, Tue}} Open(d)` reads "the shop is open on Monday and on Tuesday".

Real:

```text
dw.V25  def F_dw = {Merged, RouterBuilt, AssemblyAborted, ServerStarted, HttpReplied}; Keeps_P as in core.V37 for P ∈ F_dw; KeepsDw(s,s') ↔ ⋀_{P ∈ F_dw} Keeps_P(s,s'); Keeps∖S in a dw post ranges over F ∪ F_dw; in a core post it keeps its core.V37 meaning
```

Read the middle part: "KeepsDw(s,s') holds exactly when Keeps_P(s,s') holds for each of the five Dropwizard facts P in
F_dw." That is, each of those five facts is the same in s and s'.

**Misreading.** `⋀` is a finite list of `∧`. It is not a quantifier over all predicates (§6).

### 4.15 States and steps

**Symbols:** primes, `pre`, `post`, `.begin`, `.end`, `;`. **Meaning.** Behavior is a sequence of states. A step goes
from one state to the next.

- A prime marks a second variable of the same kind. For states, `s'` is by convention the state after a step. The
  files also use `i'`, `k'` and `m'` for a second interceptor, step number or microlith.
- A Transformation `T(s,s',…) ↔ pre ∧ post` says: the step T goes from s to s' exactly when `pre` holds in s and
  `post` relates s to s'. The `.pre` and `.post` sub-lines spell them out.
- `.begin` and `.end` name two separate steps. One starts an operation that takes time, such as routing an event;
  the other finishes it. Other steps may happen between them (`prod.S3`).
- `A ; B` in a Scenario reads "A, then B".

Analogy: a method contract with a precondition and a postcondition.

Made up: `Ship(s,s',o) ↔ pre ∧ post`, with pre "o is paid in s" and post "o is shipped in s'".

Real:

```text
core.T4  RouteEvent.begin(s,s',e) ↔ pre ∧ post
core.T4.gloss  The router finds the handler registered under the target of e and starts it on a virtual thread.
core.T5  RouteEvent.end(s,s',e,r) ↔ pre ∧ post
core.T5.gloss  The routing of e completes with a handler result or a callback result.
core.S2  ScanJarForHandlers(s0,s1,j1) ; AbortStartup(s1,s2)
```

Read `core.S2`: "JAR j1 is scanned from state s0 to s1; then startup aborts from s1 to s2."

**Misreadings.**

- A prime is not a derivative or a copy. It only names a second variable.
- As sequential composition, `;` appears only in Scenarios. In other statements, such as `dw.V25`, `prod.M43` and a
  `.delta` line, it only separates clauses or list items. Inside formulas, order in time is written with states.

### 4.16 Keeping facts unchanged

**Symbols:** `Keeps_P`, `Keeps∖S`, `x̄`. **Meaning.** A step changes a few facts. These symbols say which other facts
stay the same.

- `Keeps_P(s,s')` reads "fact P is the same in s and s'".
- `Keeps∖S(s,s')` reads "every core fluent except those in S is the same in s and s'". In a Dropwizard post, the
  fluents of `F_dw` count too (`dw.V25`).
- `x̄` reads "all the other arguments", a list of variables of any length.

Analogy: in a code review, "this method changes only the `status` field".

Made up: `Keeps∖{Status}(s,s')` reads "between s and s', nothing changes except order status".

Real:

```text
core.V37  def ∀s,s'. Keeps_P(s,s') ↔ ∀x̄. P(s,x̄) ↔ P(s',x̄), for each fluent P ∈ F = {Discovered, Instantiated, Bound, CreatedFor, Closed, Registered, InFlight, GraceElapsed, RouterClosed, LoaderClosed, Aborted, ShutdownInterrupted}
```

Read: "For each fluent P in the list F: for all states s and s', s' keeps P from s exactly when, for all other
arguments x̄, P holds in s with x̄ exactly when P holds in s' with x̄." A fluent is a fact that can change from state to
state. `core.V37` is a scheme: one definition per P (§6.3).

In `core.T2.post` (§10.3), `Keeps∖{Instantiated, Bound}(s,s')` reads "every core fluent except Instantiated and Bound is
the same in s and s'".

**Misreading.** `Keeps∖S` does not say the facts in S change. It says nothing about them.

### 4.17 Any number of steps

**Symbols:** `R*` and `R⁺`. **Meaning.** `R*(a,b)` reads "zero or more R steps lead from a to b". `R⁺(a,b)` reads "one or
more R steps lead from a to b". With zero steps, a and b are the same.

Analogy: "b is reachable from a" in a graph. `R⁺` is "reachable by a path of at least one edge".

Made up: `ReportsTo⁺(u,ceo)` reads "u reaches the CEO through a chain of one or more reporting links".

Real:

```text
prod.A13  [TC]  ∀n. InLayer(n,InfraLib) → ¬Dep⁺(mCore,n)
```

Read: "For every module n: if n belongs to the Infrastructure Library layer, then io.eventbob.core does not reach n
through a chain of one or more non-test Maven dependencies." §6.2 explains why this needs the `[TC]` tag.

**Misreading.** `Dep⁺` is not one dependency. It is a chain of any positive length.

### 4.18 One microlith's copy

**Symbols:** `P[m]`, `φ[m]`, subscripts. **Meaning.** The product theory holds one core and Dropwizard structure per
Dropwizard-hosted microlith, and one core and Spring structure per Spring-hosted microlith (`prod.V13`). For an
imported core, Dropwizard or Spring symbol P, `P[m]` is P read at microlith m: m's copy of P. `φ[m]` is formula φ with
each such symbol P replaced by `P[m]`.

A subscript is part of a name. `M_noCaps` is one constant. `F_dw` is one set. `ψ_k` and `Keeps_P` stand for one name
per value of k or P.

Analogy: each microlith is its own object; `P[m]` is like `m.p()`.

Made up: `Balance[u](t)` reads "the balance of u's own account at time t".

Real:

```text
prod.M17  bridge  ∀m. DwHosted(m) → (AcceptsRequests(m) ↔ ∃s. ServerStarted[m](s))
```

Read: "For every microlith m: if m is Dropwizard-hosted, then m accepts requests exactly when there is a state s by
which m's server has started." `ServerStarted[m]` is m's copy of the Dropwizard fact `ServerStarted`.

**Misreading.** `P[m]` is not array indexing.

### 4.19 Talking about formulas

**Symbols:** `φ`, `ψ`, `T`, `Obs`, `Δ`, `⊢`, `⊬`, `⊨`, `↦`, `≡`, `:=`, `–`. These symbols talk about formulas,
theories and runs. They are not inside the theory's axioms or Goals, with one exception: `prod.G18` combines other
Goals through `ψ_k` (§6.3).

- `φ` and `ψ` (phi, psi) stand for some formula, like a variable that holds a statement.
- `T` is the spec theory: every theory statement except Goals and Observations. `Obs` is the set of all Observations.
- `Δ`, `Δ_M`, `Δ_dw`, `Δ_term` (delta) name sets of extra assumptions.
- `⊢` reads "proves". `T ⊢ φ` says φ follows from T by reasoning. `⊬` reads "does not prove".
- `⊨` reads "satisfies". `M ⊨ φ` says φ is true in the situation M.
- `↦` reads "maps to". A Mapping translates one theory's symbols or runs into another's.
- `≡` appears only in Mappings, as `dw ≡ spring` (`prod.M8`, `prod.M35`, `prod.M36`, and the `prod.M37.origin`), for
  the pairing of the Dropwizard and Spring theories: `prod.M8` and `prod.M35` list the paired symbols, `prod.M36` the
  symbols without a twin. Between statement IDs in such a Mapping, `↔` means paired, not if-and-only-if.
  [Reading conventions](theory.md#reading-conventions) in `docs/theory.md` states both.
- `:=` reads "is defined as". It appears in prose, such as the header of `docs/theory_conclusions.md`.
- `–` (en dash) is a range of statement IDs: `core.X7–core.X37`.

Made up: "`Shop ⊢ every paid order ships`" says the shop's rules prove it. "`Tuesday ⊨ order 42 shipped`" says it
happened on Tuesday.

Real: §5 explains `⊨` and `⊢` with real runs and Conclusions.

**Misreading.** `⊢` and `⊨` are not `→`. They are statements about a theory or a run, not parts of a formula.

### 4.20 Symbols the files do not use

The formulas in the theory files use no `∉`, `≥`, `>`, subtraction or `⊃`.

## 5. Truth in a run vs. proof

### 5.1 Two ways a statement can be true

**`M ⊨ φ`: true in one situation.** M is one concrete situation, such as one acceptance test run. `M ⊨ φ` says: in M,
φ is true. It is checked by looking at M, like a test's assertions.

**`T ⊢ φ`: true by reasoning.** `T ⊢ φ` says φ follows from the theory T by logic alone. Then φ holds in every situation
that obeys T. It is checked by a proof, like proving a loop invariant.

**`T ⊬ φ`.** T does not prove φ. φ may still hold in some or all real runs.

Made up: "order 42 was shipped" is a fact about one day (`⊨`). "Every paid order ships", derived from the shop's rules,
is a proof (`⊢`).

### 5.2 Runs as constants

A run constant names one test run. `acc.O5` is about the run `M_noCaps`:

```text
acc.O5  [ground]  M_noCaps ⊨ ¬(∃x. Supplied(x)) ∧ ∃s. AssemblyAborted(s) ∧ ¬∃t. ServerStarted(t)
acc.O5.check  test BootstrapMicrolithAcceptanceTest#noCapabilitiesSupplied_abortsStartupWithoutAcceptingRequests
```

Read: "In run `M_noCaps`: no handler source is supplied; there is a state by which startup has aborted; and there is no
state by which the server has started." The `.check` names the acceptance test that observes this run.

`[ground]` marks an Observation about named things, such as a run, a module or a JAR, rather than a general `∀`
statement. For example, `prod.O22  [ground]  Dep(mAccBrokenDw,mDw)` is about two modules.
[Reading conventions](theory.md#reading-conventions) in `docs/theory.md` defines the tag.

### 5.3 How runs are mapped

The broken-application theories name their own runs, such as `M_brdDup`. `prod.M43` maps them to the acceptance runs.
Its line begins:

`prod.M43  accp: each run const of brdw.X1 ↦ the acc run of the same BrokenMode: M_brdDup ↦ M_dup, …`

Read: "each run constant of the broken Dropwizard theory maps to the acceptance run with the same BrokenMode;
`M_brdDup` maps to `M_dup`". Later on the same line: "a brdw or brsp Observation M ⊨ φ ↦ φ[M_k] for the image M_k of
M". That is, a fact observed in run M becomes the same fact about the microlith constant `M_k`.

### 5.4 From an Observation to a Conclusion

`D10.G4` is the Conclusion about `prod.G4`: if a microlith is supplied no JAR that contributes a capability and no
remote capability, and starts, then it aborts, exits and does not accept requests.

```text
D10.G4.conformance  OPEN
D10.G4.delta_m  none; under Δ_M = {Starts(M_noCaps), Starts(M_intOnly)}, acc.O5 and acc.O41, read under prod.M7 with DwHosted from prod.V12 and prod.O22, give Aborts and ¬AcceptsRequests at M_noCaps (Case A) and at M_intOnly (Case B), and no Observation formula carries Exits
D10.G4.evidence  acc.O5, acc.O41, brdw.O8, acc.O39, caps.O11, caps.O12, caps.O13, dw.O13, spring.O14, prod.M43, prod.M46; BootstrapMicrolithAcceptanceTest#noCapabilitiesSupplied_abortsStartupWithoutAcceptingRequests, BootstrapMicrolithAcceptanceTest#onlyInterceptorJars_abortsStartupWithoutAcceptingRequests (realized by DropwizardBootstrapMicrolithAcceptanceTest); EventBobBundleTest#shouldAbortWhenBothSourcesAreNull, EventBobBundleTest#shouldAbortWhenBothSourcesAreEmpty, EventBobBundleTest#shouldThrowWhenOnlyInterceptorJarsAndNoRemote, EventBobConfigTest#shouldAbortWhenBothSourcesAreNull, EventBobConfigTest#shouldAbortWhenBothSourcesAreEmpty, EventBobConfigTest#shouldThrowWhenOnlyInterceptorJarsAndNoRemote
```

The chain, step by step:

1. The test `BootstrapMicrolithAcceptanceTest#noCapabilitiesSupplied_abortsStartupWithoutAcceptingRequests` runs the
   broken application with no capabilities. `acc.O5` records what it observes (5.2).
2. The test `BootstrapMicrolithAcceptanceTest#onlyInterceptorJars_abortsStartupWithoutAcceptingRequests` runs it with
   a JAR that holds only interceptors. `acc.O41` records what it observes.
3. `prod.M7` maps `M_noCaps` and `M_intOnly` to Microlith constants hosted by the module `mAccBrokenDw`.
4. `prod.O22` observes `Dep(mAccBrokenDw,mDw)`. With `prod.V12`, this makes both microliths Dropwizard-hosted.
5. The `.delta_m` value is "none": no assumption makes the conformance hold. It records that under
   Δ_M = {Starts(M_noCaps), Starts(M_intOnly)}, `acc.O5` and `acc.O41` show two of the three outcomes, Aborts and
   ¬AcceptsRequests: at `M_noCaps`, where no JAR is supplied (Case A), and at `M_intOnly`, where a JAR is supplied
   (Case B).
6. `D10.G4.derivation` line 7 concludes: no Observation carries Exits, so conformance OPEN.

Each run shows the Goal's outcomes once, without Exits. The Goal speaks about every microlith, so runs alone cannot
confirm it.

### 5.5 The verdicts in plain words

The header of `docs/theory_conclusions.md` defines each value. The tables list the values that occur in the file.

| Verdict | Formula | Plain words | Real Conclusion |
|---|---|---|---|
| PROVEN | `T ⊢ φ` | The theory proves the claim. | `D20` |
| PROVEN UNDER ASSUMPTIONS | `T ∪ Δ ⊢ φ` | The theory proves it once the assumptions Δ are added. | `D10.G3.HS1` (Δ is `Δ_host; Δ_term`) |
| DISPROVEN | `T ⊢ ¬φ` | The theory proves the claim false. | `D4` |
| UNPROVEN | neither | The theory proves neither the claim nor its opposite. | `D10.G4` |
| INEXPRESSIBLE (a pre-verdict) | none | The logic cannot state the claim. | `D10.P2` |

| Conformance | Formula | Plain words | Real Conclusion |
|---|---|---|---|
| CONFIRMED | `Obs ⊢ φ` | The Observations prove the claim. | `D20`, through the code-read Observation `spring.O10` |
| CONFIRMED UNDER Δ_M | `Obs ∪ Δ_M ⊢ φ` | The Observations, together with the assumptions Δ_M stated in `.delta_m`, prove the claim. | `D27` (Δ_M: no microlith has both hosts) |
| REFUTED | `Obs ∪ {φ} ⊢ ⊥` | The Observations contradict the claim. | `D4`, with `.core  φ, core.O1` |
| OPEN | none | Neither CONFIRMED, CONFIRMED UNDER Δ_M nor REFUTED. | `D10.G4` |
| N/A | none | The claim is outside the Observations' vocabulary. | `D10.P2` |

`D20` claims: an aborted Spring-hosted startup with no supplied source also closes the capabilities JAR loader. `D4`
claims: two capabilities with one name and different versions can coexist in one microlith; the theory proves this
false, and the code-read Observation `core.O1` contradicts it.

## 6. First-order logic, transitive closure and schemes

### 6.1 What "first-order" means

In first-order logic, a variable stands for a thing: a microlith, a JAR, a name, an invocation, a number. A variable
never stands for a predicate or a formula.

Made up, first-order: `∀u. Admin(u) → Active(u)` ("every admin is active"). The variable u ranges over users.

Made up, not first-order: "for every property P of users, if every admin has P, then …". The variable P ranges over
properties. First-order logic cannot say this.

The tag `[FOL]` marks first-order formulas. They use connectives, quantifiers, comparison and arithmetic on ℕ, and no
`*` or `⁺`.

### 6.2 Transitive closure

"b is reachable from a in some number of steps" cannot be one first-order formula. A formula has a fixed size, so it can
spell out only a fixed number of steps. "One step, or two, or three, …" would need an endless formula. A known result
of logic, from the compactness theorem, shows more: no first-order formula at all expresses it, not only this obvious
attempt. The theory adds `R*` and `R⁺` for it, and tags formulas that use them `[TC]`.

```text
prod.A13  [TC]  ∀n. InLayer(n,InfraLib) → ¬Dep⁺(mCore,n)
core.V47  def [TC]  ∀s,s'. StartMicrolith(s,s') ↔ ∃t. ScanAny*(s,t) ∧ DiscoveryComplete(t) ∧ InstantiateAny*(t,s') ∧ ∀c. Discovered(s',c) → ∃h. Instantiated(s',h) ∧ classOf(h) = c
```

4.17 translates `prod.A13`.

Read `core.V47`: "For all states s and s': StartMicrolith goes from s to s' exactly when there is a state t such that:
zero or more JAR scans lead from s to t; discovery is complete in t; zero or more handler instantiations lead from t to
s'; and for every class c discovered in s', some handler h instantiated in s' has class c."

### 6.3 Schemes: one formula per instance

A scheme is a pattern that stands for several first-order formulas, one per instance. The theory uses schemes to say
"for each fact P" while staying first-order: the instances form a fixed, finite list.

**`core.V37`, "for each fluent P ∈ F".** The line in 4.16 stands for twelve definitions, one per fluent in F. For
P = Bound: "s' keeps Bound from s exactly when, for all names and handlers, Bound holds in s exactly when it holds in
s'."

**`φ[m]` in Mappings.**

```text
prod.M2  core sentences core.X7–core.X37 ↦ ∀m. φ[m]
```

Read: "Each core sentence φ exported as `core.X7` to `core.X37` maps to: for every microlith m, φ holds at m." The
line stands for twelve formulas, one per exported axiom: `core.A7`, `core.A10`, `core.A13`–`core.A19` and
`core.A25`–`core.A27`. Other core axioms do not reach the product through this Mapping.

**`ψ_k` in `prod.G18`.**

```text
prod.G18  [FOL]  ∀m,m'. SameJarsAndConfig(m,m') ∧ DropwizardBased(m) ∧ SpringBased(m') → ⋀_{k ∈ {8..17, 19..24}} (ψ_k(m) ∧ ψ_k(m'))
```

The prose above the Goals defines ψ_k: "ψ_k(x) in prod.G18 is Goal k with m := x". `prod.G18.gloss`
reads ψ_k(x) as Goal k holding at the one microlith x. Read: "For all microliths m and m': if m and m' host the same
unmodified JARs with the same aspects configuration, m is Dropwizard-based and m' is Spring-based, then each of Goals 8
to 17 and 19 to 24 holds at m and at m'." The `⋀` expands to sixteen parts, one per Goal number.

### 6.4 Statements about the theory

`⊢`, `⊬`, `⊨` and `Δ` belong to Observations, Mappings and Conclusions. They talk about the theory and about runs. They
never occur inside an axiom or a Goal.

## 7. Grouping and scope

[Reading conventions](theory.md#reading-conventions) in `docs/theory.md` states the operator precedence and
quantifier scope. They are the usual rules in logic:

1. Parentheses group first.
2. `¬` applies to the smallest thing right after it: `¬Skipped(c)`, or `¬(…)`, or `¬∃x. …`.
3. `∧` and `∨` group before `→` and `↔`.
4. A quantifier's formula runs to the end of the enclosing parentheses, or to the end of the formula.

The files add parentheses wherever `∧` and `∨` mix at one level, and wherever `→` and `↔` mix at one level.

Rule 3 in practice: `core.A20` (4.4) reads as `∀c,d. (InCore(c) ∧ DependsOn(c,d)) → (InCore(d) ∨ InJdk(d))`.

Rule 4 in practice:

```text
prod.V70  def ∀m,p,c. FirstMatching(m,p,c) ↔ AspectAt(m,p) ∧ Matches(m,p,c) ∧ ¬∃q. q < p ∧ AspectAt(m,q) ∧ Matches(m,q,c)
```

`¬∃q.` covers everything after it to the end of the line: `¬(∃q. q < p ∧ AspectAt(m,q) ∧ Matches(m,q,c))`. Read: "no
earlier position q holds a matching aspect".

A trailing comma clause is not part of the formula. In `core.V37` (4.16), the formula ends before ", for each fluent
P ∈ F". The clause says which P the definition covers.

Free variables. A Transformation names its variables in the step itself, as in `core.T4` (4.15). Read it for every
`s`, `s'` and `e`. A Scenario's variables (`s0`, `s1`, `j1`) name the states and things of one example run, as
[Reading conventions](theory.md#reading-conventions) states. Every axiom and Goal quantifies its variables explicitly.
`dw.V25` and `spring.V20` define `KeepsDw(s,s')` and `KeepsSpring(s,s')` with `s` and `s'` free; read them for every
`s` and `s'`.

## 8. Tags in brackets

A bracketed tag after the ID says which logic the formula needs or what it rests on. A tag does not change the words of
the formula.

| Tag | Meaning |
|---|---|
| `[FOL]` | First-order logic (§6.1). |
| `[TC]` | Uses `R*` or `R⁺` (§6.2). |
| `[closed-world]` | The axiom lists every possibility. `core.A25.gloss` says a core step is one of the seven Transformations "and nothing else". [Reading conventions](theory.md#reading-conventions) defines the tag. |
| `[HS1]`, `[HS2]` | Holds only under that host-specific choice. `HS1`: one remote list is one handler source. `HS2`: each remote declaration is one handler source. See `docs/theory.md` §7. |
| `[ground]` | An Observation about named things, such as a run, a module or a JAR, rather than a general `∀` statement (§5.2). [Reading conventions](theory.md#reading-conventions) defines the tag. |
| `[∀ code-read]` | An Observation of a general fact read from the code. It starts with `∀`. |
| `[evidence-only]` | Used in `prod.U3`, `accp.U6` and `accp.X4`: an import or export read as evidence only. [Reading conventions](theory.md#reading-conventions) defines the tag. |
| `[test-scope, evidence-only]` | Used in `acc.U1`–`acc.U6`: an import through a test-scope Maven dependency, read as evidence only. [Reading conventions](theory.md#reading-conventions) defines the tag. |

## 9. A method for reading any formula

1. **Read the `.gloss` first.** It is the author's plain-English statement. Use the formula to check it.
2. **List the quantifiers.** Write down each variable after `∀` or `∃`.
3. **Name each variable's kind.** Look up a predicate it appears in. In `JarSupplied(m,j)`, the declaration
   `pred JarSupplied ⊆ Microlith × JAR` makes m a microlith and j a JAR.
4. **Find the main connective.** Apply §7. Most Goals have the shape `∀… . conditions → outcomes`.
5. **Translate inside out.** Turn each predicate into a short phrase. Join the phrases with "and", "or", "not",
   "if … then", "exactly when".
6. **Restate as one sentence.** "For every …, if …, then …". Compare it with the `.gloss`. Check that your sentence adds
   nothing and drops nothing.

## 10. Worked translations

Each example gives the formula verbatim, a word-by-word reading, a plain sentence, and what it means for the code.

### 10.1 Axiom: core.A1

```text
core.A1  [FOL]  ∀s,n,h. Bound(s,n,h) → ∃n2. Declares(classOf(h),n2)
```

- Word by word: for every state s, name n and handler h: if in s, n is bound to h, then there is a name n2 that the
  class of h declares.
- `Declares(c,n2)` reads "class c carries a capability declaration naming n2" (`core.V11`). The `∃n2` asks for at
  least one such name; it need not be n.
- Sentence: the loader binds a name only to a handler whose class declares a capability. A class that declares only an
  interceptor name has no such n2, so its instances are never bound (`core.A1.gloss`).
- Code: `JarHandlerLoader` registers only classes annotated with `@Capability`.

### 10.2 Definition with "no earlier": prod.V70

```text
prod.V70  def ∀m,p,c. FirstMatching(m,p,c) ↔ AspectAt(m,p) ∧ Matches(m,p,c) ∧ ¬∃q. q < p ∧ AspectAt(m,q) ∧ Matches(m,q,c)
```

- Word by word: for every microlith m, position p and capability c: "p is the first matching aspect for c" means
  there is an aspect at p, it matches c, and there is no position q before p with an aspect that matches c.
- Sentence: p is the first matching aspect for c when the aspect at p matches c and no aspect declared before p
  matches c.
- Related: the core axiom `core.A30` states the same rule for the core sort AspectsConfig. In code, the rule is
  `AspectsConfiguration#interceptorNamesFor`.

### 10.3 Transformation with pre and post: core.T2

```text
core.T2  InstantiateHandler(s,s',c,h) ↔ pre ∧ post
core.T2.pre  ¬Aborted(s) ∧ ¬InvalidJars ∧ DiscoveryComplete(s) ∧ Discovered(s,c) ∧ Creatable(c) ∧ classOf(h) = c ∧ ¬(∃x. Instantiated(s,x) ∧ classOf(x) = c)
core.T2.post  (∀x. Instantiated(s',x) ↔ Instantiated(s,x) ∨ x = h) ∧ (∀n,x. Bound(s',n,x) ↔ Bound(s,n,x) ∨ (x = h ∧ Declares(c,n))) ∧ Keeps∖{Instantiated, Bound}(s,s')
```

- The step "instantiate handler h of class c" goes from s to s' exactly when pre holds in s and post relates s to s'.
- Pre, word by word: startup has not aborted; no JAR is invalid; discovery is complete; c is discovered and can be
  created; h is of class c; no instance of c exists yet.
- Post, word by word: the instances in s' are those of s plus h. The bindings in s' are those of s plus h under every
  name c declares. Every other core fluent stays the same.
- Sentence: once discovery is complete, if startup has not aborted, no JAR is invalid and c can be created, one step
  creates an instance of a discovered class c that has none, and binds it under each name c declares. `core.V47` (§6.2) states that startup ends with an instance for every discovered
  class.
- Code: the create phase of `JarHandlerLoader`, after the scan phase.

### 10.4 Mapping: prod.M2

```text
prod.M2  core sentences core.X7–core.X37 ↦ ∀m. φ[m]
```

- Word by word: each core sentence φ among the exports `core.X7` to `core.X37` maps to "for every microlith m, φ at m".
- Sentence: each core rule exported as `core.X7` to `core.X37` holds in every microlith. §6.3 explains this scheme.
- Code: every microlith runs the same core module.

### 10.5 Bridge: prod.M14

```text
prod.M14  bridge  ∀m. DwHosted(m) → (SourcesAvailable(m) ↔ ∃x. Supplied[m](x))
```

- A bridge links a business word to a structure word.
- Word by word: for every microlith m: if m is Dropwizard-hosted, then "m's handler sources are available" holds
  exactly when some source x is supplied, in m's copy of the Dropwizard theory.
- Sentence: at a Dropwizard-hosted microlith, "handler sources are available" means at least one source is supplied.
- Code: the `EventBobBundle` check that the JAR list or the remote list is non-empty.

### 10.6 Observation from code: core.O1

```text
core.O1  [∀ code-read]  ∀s,h,c1,c2,j1,j2,n. InJar(c1,j1) ∧ InJar(c2,j2) ∧ (c1 ≠ c2 ∨ j1 ≠ j2) ∧ Declares(c1,n) ∧ Declares(c2,n) → ¬Instantiated(s,h)
core.O1.subject  io.eventbob.core.JarHandlerLoader#scanAndLoad
core.O1.token  jarByCapability.putIfAbsent(declaration.capability(), jarPath);
core.O1.check  code-read
```

- Word by word: for every state s, handler h, classes c1 and c2, JARs j1 and j2, and name n: if c1 is in j1, c2 is in
  j2, the classes or the JARs differ, and both classes declare n, then h is not instantiated in s.
- Sentence: when two declarations in the JARs given to the loader share a name, no handler is ever created.
- Code: `scanAndLoad` records each name with its JAR and throws on a second one, before any creation. The `.token` is
  the line that does it. `.check code-read` says the fact was read from the code; no test is cited.

### 10.7 Observation from a test run: acc.O5

```text
acc.O5  [ground]  M_noCaps ⊨ ¬(∃x. Supplied(x)) ∧ ∃s. AssemblyAborted(s) ∧ ¬∃t. ServerStarted(t)
acc.O5.check  test BootstrapMicrolithAcceptanceTest#noCapabilitiesSupplied_abortsStartupWithoutAcceptingRequests
```

- Word by word: in the run `M_noCaps`: no source is supplied, and there is a state by which startup has aborted, and
  there is no state by which the server has started.
- Sentence: in the acceptance run with no capabilities, startup aborts and the server never starts.
- Code: the cited acceptance test starts the broken application with `NO_CAPABILITIES` and asserts the abort. §5.4
  follows this Observation into a Conclusion.

### 10.8 Goal from the new use case: prod.G15

```text
prod.G15  [FOL]  ∀m,p,n. AspectAt(m,p) ∧ Lists(m,p,n) ∧ ¬(∃i. HasInterceptor(m,i) ∧ iname(i) = n) ∧ Starts(m) → Aborts(m) ∧ AbortNames(m,n) ∧ Exits(m) ∧ ¬AcceptsRequests(m)
prod.G15.origin  docs/business_use_cases.md "Given an aspect lists an interceptor name that no supplied JAR contributes, when the microlith starts, then startup aborts with a message naming that interceptor name, and the process exits without accepting requests."
```

- Variables: m a microlith, p an aspect position, n an interceptor name.
- Word by word: for every m, p and n: if m has an aspect at p, that aspect lists n, m has no interceptor named n, and
  m starts, then m aborts, the abort names n, m exits, and m does not accept requests.
- Sentence: if a microlith starts while one of its aspects lists an interceptor name that none of its interceptors
  has, its startup aborts with a message naming that name, and it exits without accepting requests.
- `.origin` quotes the business criterion word for word; the formula keeps each part of it.
- Code: a host that reads an aspects configuration must abort this way, before it accepts requests.

### 10.9 Goal with functions: prod.G20

```text
prod.G20  [FOL]  ∀m,c,k,p,i. Hosts(m,c) ∧ Invokes(m,k,c) ∧ FirstMatching(m,p,c) ∧ AspectInterceptor(m,p,i) ∧ ActsOn(m,i,k) ∧ InterceptorFails(m,i,k) → TreatedAsCapabilityFailure(m,k) ∧ returns(m,k,i) = failureOf(m,k,i) ∧ (∀i'. NextOuter(m,p,k,i',i) → reaching(m,k,i') = failureOf(m,k,i))
```

- Variables: m microlith, c capability, k invocation, p aspect position, i interceptor.
- Conditions: m hosts c; k invokes c; p is the first matching aspect for c; p lists i; i acts on k; i fails.
- Outcomes: the invocation is treated as a capability failure would be; what i returns is its failure; and if some
  interceptor i' is the nearest acting one listed before i in aspect p (`NextOuter`, `prod.V112`), the result reaching
  i' is i's failure. If there is none, this part says nothing.
- `returns`, `reaching` and `failureOf` are functions, so each gives exactly one result. That is how the theory says
  "each interceptor acts on one result".
- Sentence: an interceptor's failure is treated as a capability failure, and it is the result that reaches the
  nearest acting interceptor listed before it, if there is one.
- Related: the core axiom `core.A37` states one part of this for core's `InterceptedCapability`: the next step gives an
  interceptor the result of the step after it, as the same instance, success or failure. It says nothing about
  "treated as a capability failure".

### 10.10 Conclusion: D10.G5

```text
D10.G5  [FOL]  ∀m,j. JarSupplied(m,j) ∧ ¬(∃c. JarContributes(m,j,c)) ∧ ¬(∃i. JarContributesInterceptor(m,j,i)) ∧ Starts(m) → Aborts(m) ∧ Exits(m) ∧ ¬AcceptsRequests(m)
D10.G5.claim  T entails prod.G5.
D10.G5.delta  Δ_dw; Δ_term
D10.G5.verdict  UNPROVEN
D10.G5.conformance  OPEN
```

- The first line repeats the claimed formula, `prod.G5`: if a microlith is supplied a JAR that contributes neither a
  capability nor an interceptor, and starts, then it aborts, exits and does not accept requests.
- `.claim`: the spec theory T proves it.
- `.delta`: the assumptions the proof uses, named in the file header (`Δ_dw`, `Δ_term`).
- `.verdict UNPROVEN`: the derivation proves the Aborts and ¬AcceptsRequests parts under those assumptions. Exits has
  no bridge, so the whole formula is not proven.
- `.conformance OPEN`: one acceptance run agrees, but φ speaks about every microlith, and Exits has no Observation
  (`D10.G5.derivation` line 7).
- Code: the per-JAR "contributes neither a capability nor an interceptor" abort of `JarHandlerLoader`. The derivation
  reads the interceptor conjunct (`prod.V56`) through its bridge `prod.M50`: no class of the JAR declares a capability
  name or an interceptor name, so every class is skipped (`core.V33`) and the JAR set is invalid (`core.V43`).

### 10.11 Transitive closure: core.V48

```text
core.V48  def [TC]  ∀s,s'. StartupAborted(s,s') ↔ ∃t. (ScanAny ∪ InstantiateAny)*(s,t) ∧ AbortStartup(t,s')
```

- `ScanAny` is a scan of some JAR (`core.V44`). `InstantiateAny` is an instantiation of some handler (`core.V45`).
- `(ScanAny ∪ InstantiateAny)*(s,t)`: zero or more steps lead from s to t, each a scan or an instantiation.
- Word by word: for all states s and s': StartupAborted goes from s to s' exactly when there is a state t such that
  zero or more scans and instantiations lead from s to t, and an AbortStartup step goes from t to s'.
- Sentence: an aborted startup is zero or more loading steps followed by one abort step.
- Code: `JarHandlerLoader` aborts during scanning or creation.

### 10.12 Reading at one microlith: prod.M18

```text
prod.M18  bridge  ∀m. Hosted(m) → (Aborts(m) ↔ ∃s. AssemblyAborted[m](s))
```

- `AssemblyAborted[m]` is microlith m's copy of the host fact `AssemblyAborted` (4.18). `Hosted(m)` means m is
  Dropwizard-hosted or Spring-hosted (`prod.V51`).
- Word by word: for every microlith m: if m is hosted, then m aborts exactly when there is a state s by which, in m's
  own copy of its host theory, startup has aborted.
- Sentence: at a hosted microlith, the business word "aborts" means the host's startup reached an aborted state.
- Code: each host's startup path that throws before the microlith accepts requests.

### 10.13 From a run to a Conclusion: acc.O24 and D20

```text
acc.O24  [ground]  M_noCaps_sp ⊨ ¬(∃x. Supplied(x)) ∧ ∃s. AssemblyAborted(s)
D20.verdict  PROVEN
D20.conformance  CONFIRMED
```

- `acc.O24`, word by word: in the Spring run `M_noCaps_sp`, no source is supplied, and there is a state by which
  startup has aborted.
- `D20` claims that an aborted Spring-hosted startup with no supplied source also closes the capabilities JAR loader.
- `.verdict PROVEN`: `D20.derivation` line 1 reads `spring.T5.post` at m; it sets the loader closed for every abort.
- `.conformance CONFIRMED`: `D20.derivation` line 4 says the code-read Observation `spring.O10` carries over to every
  Spring-hosted m and gives φ. The same line cites `acc.O24` as one run showing such an abort.
- One run alone cannot confirm a claim about every microlith (§5.4). Here a general code-read Observation does.

## 11. Pitfalls

- **`→` is not cause or time.** `A → B` only says: whenever A holds, B holds. Order in time is written with states or
  `;`.
- **`A → B` is true when A is false.** A Goal about microliths that start says nothing about one that never starts.
  Conclusions use this: "a model of T in which no microlith starts satisfies φ".
- **`∀` over nothing is true.** Like `allMatch` on an empty list.
- **`∨` is inclusive.** `A ∨ B` holds when A, B or both hold.
- **`¬∃x. φ` is not `∃x. ¬φ`.** `¬∃i. HasInterceptor(m,i)` says m has no interceptor at all. `∃i. ¬HasInterceptor(m,i)`
  only says some interceptor is not m's.
- **`¬∀x. φ` is not `∀x. ¬φ`.** "Not every JAR is valid" differs from "every JAR is invalid".
- **`=` compares things; `↔` compares statements.**
- **`≡` is not `=`.** It appears only in Mappings, as `dw ≡ spring`.
- **`⊆` and `→` in declarations are not connectives.** They give the kinds of arguments and results.
- **`⊨` is one run; `⊢` is every situation that obeys the theory.** A passing test shows `M ⊨ φ`, never `T ⊢ φ`.
- **A predicate is not a method call.** `Starts(m)` does not start anything. It states that m starts.

## 12. Quick reference

| Symbol | Say aloud | Section |
|---|---|---|
| `¬A` | not A | 4.2 |
| `A ∧ B` | A and B | 4.3 |
| `A ∨ B` | A or B (or both) | 4.4 |
| `A → B` | if A then B | 4.5 |
| `A ↔ B` | A exactly when B | 4.6 |
| `⊥` | false | 4.7 |
| `∀x. A` | for every x, A | 4.8 |
| `∃x. A` | there is an x with A | 4.9 |
| `∀x,y.` | for every x and y | 4.1 |
| `a = b`, `a ≠ b` | a is b; a is not b | 4.10 |
| `ℕ`, `<`, `≤`, `+` | naturals; less than; at most; plus | 4.11 |
| `A × B`, `⊆`, `f : A → B` | an A and a B; is a fact about; f gives a B for each A | 4.12 |
| `{a, b}`, `{8..17}` | the set of a and b; 8 to 17 | 4.13 |
| `x ∈ S` | x is in S | 4.13 |
| `{x : X \| φ}` | the X's x such that φ | 4.13 |
| `S ∪ U`, `S ∖ U` | S or U; S except U | 4.13 |
| `⋀_{x ∈ S} A_x` | A_x for every x in S | 4.14 |
| `s'`, `i'` | s prime: a second variable | 4.15 |
| `pre`, `post` | before; after | 4.15 |
| `.begin`, `.end` | the step that starts; the step that finishes | 4.15 |
| `A ; B` | A, then B (in Scenarios) | 4.15 |
| `Keeps_P`, `Keeps∖S`, `x̄` | keeps P; keeps all but S; the other arguments | 4.16 |
| `R*`, `R⁺` | zero or more R steps; one or more | 4.17 |
| `P[m]`, `φ[m]` | P at m; φ at m | 4.18 |
| `M_noCaps`, `F_dw`, `ψ_k` | one name with a subscript | 4.18 |
| `φ`, `ψ` | some formula | 4.19 |
| `T`, `Obs`, `Δ` | the theory; the Observations; assumptions | 4.19 |
| `T ⊢ φ`, `T ⊬ φ` | T proves φ; T does not prove φ | 5 |
| `M ⊨ φ` | φ is true in run M | 5 |
| `↦` | maps to | 4.19 |
| `≡` | pairs (Mappings only, as `dw ≡ spring`) | 4.19 |
| `:=` | is defined as | 4.19 |
| `–` | a range of statement IDs | 4.19 |
| `§` | a section of a doc | — |
