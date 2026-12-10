#!/usr/bin/env python3
"""Evaluate the axioms of a theory file over a trace of recorded facts.

Usage: check_trace.py <theory.md> <trace.jsonl> [statement id ...]

Experiment code. The formulas are read from the theory file; nothing is copied. A statement is
evaluated in each world of the trace (one world per JarHandlerLoader). Verdicts:
  VIOLATED       some world has an assignment that makes the statement false
  HELD           the premise was true in some world and no world violated the statement
  NOT EXERCISED  no world made the premise true
  NOT BOUND      the statement uses a symbol the binding does not report
"""
import json
import os
import re
import sys
from collections import defaultdict

sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'core-conversion'))
from convert_theory import read_statements, parse, strip, text  # noqa: E402

TAGS = re.compile(r'^(?:\[[^\]]*\])+\s*')


# ---------------------------------------------------------------- the theory

class Theory:
    def __init__(self, path):
        self.stmts = read_statements(path)
        self.preds, self.funcs, self.defs, self.axioms = {}, {}, {}, {}
        for sid, st in self.stmts.items():
            body = st['body']
            if st['kind'] == 'V':
                m = re.match(r'pred (\S+) ⊆ (.*)$', body)
                if m:
                    self.preds[m.group(1)] = [x.strip() for x in m.group(2).split('×')]
                m = re.match(r'pred (\S+)$', body)
                if m:
                    self.preds[m.group(1)] = []
                m = re.match(r'func (\S+) : (.*) → (\S+)$', body)
                if m:
                    self.funcs[m.group(1)] = ([x.strip() for x in m.group(2).split('×')], m.group(3))
                if body.startswith('def '):
                    self._define(sid, TAGS.sub('', body[4:].strip()))
            elif st['kind'] == 'A':
                try:
                    self.axioms[sid] = strip(parse(TAGS.sub('', body)))
                except Exception:
                    self.axioms[sid] = None

    def _define(self, sid, src):
        try:
            f = strip(parse(src))
        except Exception:
            return
        while f[0] == 'q' and f[1] == '∀':
            f = f[3]
        if f[0] == 'iff' and f[1][0] == 'pred' and f[1][1][0] == 'sym':
            head = f[1]
            if all(a[0] == 'var' for a in head[2]):
                self.defs[head[1][1]] = ([a[1] for a in head[2]], f[2], sid)

    def needs(self, f, seen=None):
        """The declared symbols a formula depends on, definitions expanded."""
        seen = set() if seen is None else seen
        out = set()

        def term(t):
            if t[0] == 'app':
                out.add(t[1])
                for a in t[2]:
                    term(a)
            elif t[0] == 'plus':
                term(t[1]); term(t[2])

        def walk(g):
            k = g[0]
            if k == 'pred':
                sym = g[1]
                if sym[0] != 'sym':
                    out.add(text(g).split('(')[0])
                elif sym[1] in self.defs:
                    if sym[1] not in seen:
                        seen.add(sym[1])
                        out.update(self.needs(self.defs[sym[1]][1], seen))
                else:
                    out.add(sym[1])
                for a in g[2]:
                    term(a)
            elif k == 'cmp':
                term(g[2]); term(g[3])
            elif k in ('not',):
                walk(g[1])
            elif k in ('and', 'or'):
                for x in g[1]:
                    walk(x)
            elif k in ('imp', 'iff'):
                walk(g[1]); walk(g[2])
            elif k == 'q':
                walk(g[3])
        walk(f)
        return out

    def sorts(self, f, known=None):
        """Sort of every variable of a formula, from the declared signatures."""
        env = dict(known or {})
        pending = []

        def term(t, want):
            if t[0] == 'var':
                if want:
                    env.setdefault(t[1], want)
                return env.get(t[1])
            if t[0] == 'app':
                ins, out = self.funcs.get(t[1], ([None] * len(t[2]), None))
                for a, s in zip(t[2], ins):
                    term(a, s)
                return out
            return 'ℕ'

        def walk(g):
            k = g[0]
            if k == 'pred' and g[1][0] == 'sym':
                name = g[1][1]
                if name in self.defs:
                    params, body, _ = self.defs[name]
                    inner = self.sorts(body)
                    want = [inner.get(p) for p in params]
                else:
                    want = self.preds.get(name, [None] * len(g[2]))
                for a, s in zip(g[2], want):
                    term(a, s)
            elif k == 'cmp':
                pending.append(g)
            elif k == 'not':
                walk(g[1])
            elif k in ('and', 'or'):
                for x in g[1]:
                    walk(x)
            elif k in ('imp', 'iff'):
                walk(g[1]); walk(g[2])
            elif k == 'q':
                walk(g[3])
        walk(f)
        for g in pending * 2:
            a, b = term(g[2], None), term(g[3], None)
            term(g[2], b); term(g[3], a)
        return env


# ---------------------------------------------------------------- one world of the trace

class World:
    def __init__(self, wid):
        self.id, self.test = wid, '?'
        self.facts = defaultdict(dict)      # symbol -> {tuple: (seq, site)}
        self.elems = defaultdict(set)       # sort -> ids
        self.last = 0

    def add(self, sym, args, seq, site):
        self.facts[sym].setdefault(tuple(args), (seq, site))
        self.last = max(self.last, seq)


def read_trace(path):
    worlds, bound, end = {}, [], {}
    for line in open(path, encoding='utf-8'):
        e = json.loads(line)
        if e['t'] == 'bound':
            bound = e['symbols']
        elif e['t'] == 'end':
            end = e
        else:
            w = worlds.setdefault(e['w'], World(e['w']))
            if e['t'] == 'world':
                if e['test'] != '?' and w.test == '?':
                    w.test = e['test']
            elif e['t'] == 'elem':
                w.elems[e['sort']].add(e['id'])
            else:
                w.add(e['p'], e['a'], e['seq'], e['at'])
    return worlds, bound, end


# ---------------------------------------------------------------- evaluation

class Eval:
    def __init__(self, theory, world):
        self.th, self.w = theory, world
        self.domains = defaultdict(set)
        for sort, ids in world.elems.items():
            self.domains[sort] |= ids
        states = {0, world.last}
        for sym, tuples in world.facts.items():
            if sym in theory.funcs:
                ins, out = theory.funcs[sym]
                sorts, fluent = ins + [out], False
            else:
                sorts = theory.preds[sym]
                fluent = bool(sorts) and sorts[0] == 'State'
                sorts = sorts[1:] if fluent else sorts
            for tup, (seq, _) in tuples.items():
                for v, s in zip(tup, sorts):
                    self.domains[s].add(v)
                if fluent:
                    states.add(seq)
        self.domains['State'] = states

    def fluent(self, name):
        s = self.th.preds.get(name)
        return bool(s) and s[0] == 'State'

    def term(self, t, env):
        if t[0] == 'var':
            return env[t[1]]
        if t[0] == 'num':
            return int(t[1])
        if t[0] == 'plus':
            a, b = self.term(t[1], env), self.term(t[2], env)
            return None if a is None or b is None else a + b
        args = tuple(self.term(a, env) for a in t[2])
        for tup in self.w.facts.get(t[1], {}):
            if tup[:-1] == args:
                return tup[-1]
        return None                         # the function has no recorded value here

    def atom(self, name, vals):
        if None in vals:
            return False
        if self.fluent(name):
            hit = self.w.facts.get(name, {}).get(tuple(vals[1:]))
            return hit is not None and hit[0] <= vals[0]
        return tuple(vals) in self.w.facts.get(name, {})

    def holds(self, f, env, sorts):
        k = f[0]
        if k == 'bot':
            return False
        if k == 'pred':
            name = f[1][1]
            vals = [self.term(a, env) for a in f[2]]
            if name in self.th.defs:
                params, body, _ = self.th.defs[name]
                return self.holds(body, dict(zip(params, vals)), self.th.sorts(body))
            return self.atom(name, vals)
        if k == 'cmp':
            a, b = self.term(f[2], env), self.term(f[3], env)
            if a is None or b is None:
                return False
            return {'=': a == b, '≠': a != b, '<': a < b, '≤': a <= b}[f[1]]
        if k == 'not':
            return not self.holds(f[1], env, sorts)
        if k == 'and':
            return all(self.holds(x, env, sorts) for x in f[1])
        if k == 'or':
            return any(self.holds(x, env, sorts) for x in f[1])
        if k == 'imp':
            return (not self.holds(f[1], env, sorts)) or self.holds(f[2], env, sorts)
        if k == 'iff':
            return self.holds(f[1], env, sorts) == self.holds(f[2], env, sorts)
        results = self.assignments(f[2], env, sorts, lambda e: self.holds(f[3], e, sorts))
        return all(results) if f[1] == '∀' else any(results)

    def assignments(self, names, env, sorts, fn):
        """Lazily apply fn to every assignment of names over their domains."""
        def rec(i, e):
            if i == len(names):
                yield fn(e)
                return
            for v in sorted(self.domains[sorts[names[i]]], key=str):
                e2 = dict(e); e2[names[i]] = v
                yield from rec(i + 1, e2)
        return rec(0, env)


def free_vars(f, bound=frozenset()):
    out = []

    def term(t, b):
        if t[0] == 'var' and t[1] not in b and t[1] not in out:
            out.append(t[1])
        elif t[0] == 'app':
            for a in t[2]:
                term(a, b)
        elif t[0] == 'plus':
            term(t[1], b); term(t[2], b)

    def walk(g, b):
        k = g[0]
        if k == 'pred':
            for a in g[2]:
                term(a, b)
        elif k == 'cmp':
            term(g[2], b); term(g[3], b)
        elif k == 'not':
            walk(g[1], b)
        elif k in ('and', 'or'):
            for x in g[1]:
                walk(x, b)
        elif k in ('imp', 'iff'):
            walk(g[1], b); walk(g[2], b)
        elif k == 'q':
            walk(g[3], b | set(g[2]))
    walk(f, set(bound))
    return out


def check(theory, world, axiom):
    """Returns (premise conjuncts satisfied, times the premise held, violations)."""
    ev = Eval(theory, world)
    sorts = theory.sorts(axiom)
    body = axiom
    prefix = []
    while body[0] == 'q' and body[1] == '∀':
        prefix += body[2]
        body = body[3]
    premise, conclusion = (body[1], body[2]) if body[0] == 'imp' else (None, body)
    conjuncts = [] if premise is None else (premise[1] if premise[0] == 'and' else [premise])
    reached = [False] * len(conjuncts)
    held, violations = 0, []

    def conclude(env):
        nonlocal held
        held += 1
        rest = [v for v in prefix if v not in env]
        for ok_env in ev.assignments(rest, env, sorts, lambda e: (ev.holds(conclusion, e, sorts), e)):
            if not ok_env[0] and len(violations) < 3:
                violations.append(ok_env[1])

    def step(i, env):
        if i == len(conjuncts):
            conclude(env)
            return
        c = conjuncts[i]
        missing = [v for v in free_vars(c) if v not in env]
        for ok_env in ev.assignments(missing, env, sorts, lambda e: (ev.holds(c, e, sorts), e)):
            if ok_env[0]:
                reached[i] = True
                step(i + 1, ok_env[1])

    step(0, {})
    return conjuncts, reached, held, violations, sorts


def sites(theory, world, axiom, env):
    """The recorded facts an assignment touches, with the code location of each."""
    out = []

    def walk(g):
        k = g[0]
        if k == 'pred' and g[1][0] == 'sym' and g[1][1] not in theory.defs:
            ev = Eval(theory, world)
            try:
                vals = [ev.term(a, env) for a in g[2]]
            except KeyError:
                return
            name = g[1][1]
            key = tuple(vals[1:]) if ev.fluent(name) else tuple(vals)
            hit = world.facts.get(name, {}).get(key)
            if hit and (name, hit[1]) not in out:
                out.append((name, hit[1]))
        elif k == 'not':
            walk(g[1])
        elif k in ('and', 'or'):
            for x in g[1]:
                walk(x)
        elif k in ('imp', 'iff'):
            walk(g[1]); walk(g[2])
        elif k == 'q':
            walk(g[3])
    walk(axiom)
    return out


def short(v):
    return os.path.basename(v) if isinstance(v, str) and v.startswith('/') else \
        re.sub(r'@/.*/', '@', v) if isinstance(v, str) else str(v)


def main(theory_path, trace_path, *only):
    theory = Theory(theory_path)
    worlds, bound, end = read_trace(trace_path)
    counts = defaultdict(int)
    lines = []
    for sid, axiom in theory.axioms.items():
        if only and sid not in only:
            continue
        if axiom is None:
            counts['NOT BOUND'] += 1
            lines.append('%-9s NOT BOUND      the formula is not parsed' % sid)
            continue
        unbound = sorted(theory.needs(axiom) - set(bound))
        if unbound:
            counts['NOT BOUND'] += 1
            lines.append('%-9s NOT BOUND      %s' % (sid, ', '.join(unbound)))
            continue
        exercised, violated, furthest, conj = 0, [], -1, []
        for w in worlds.values():
            conj, reached, held, violations, sorts = check(theory, w, axiom)
            furthest = max([furthest] + [i for i, r in enumerate(reached) if r])
            exercised += 1 if held else 0
            if violations:
                violated.append((w, violations[0]))
        if violated:
            counts['VIOLATED'] += 1
            w, env = violated[0]
            lines.append('%-9s VIOLATED       in %d of %d worlds; first: %s'
                         % (sid, len(violated), len(worlds), w.test))
            lines.append('%-9s                %s' % ('', '  '.join(
                '%s=%s' % (k, short(v)) for k, v in env.items())))
            for name, site in sites(theory, w, axiom, env):
                lines.append('%-9s                %s at %s' % ('', name, site))
        elif exercised:
            counts['HELD'] += 1
            lines.append('%-9s HELD           premise true in %d of %d worlds'
                         % (sid, exercised, len(worlds)))
        else:
            counts['NOT EXERCISED'] += 1
            why = 'no world gives the variables a value'
            if conj and furthest + 1 < len(conj):
                why = 'premise never true; first part never met: ' + text(conj[furthest + 1])
            lines.append('%-9s NOT EXERCISED  %s' % (sid, why))
    print('trace: %d worlds, %d facts dropped outside a world, %d probe failures'
          % (len(worlds), end.get('dropped', -1), end.get('probeFailures', -1)))
    seen = {s for w in worlds.values() for s, t in w.facts.items() if t}
    never = [s for s in bound if s not in seen]
    print('bound symbols: %s' % ', '.join(bound))
    print('bound symbols never true in any world: %s' % (', '.join(never) or 'none'))
    print('verdicts: ' + ', '.join('%d %s' % (counts[k], k)
                                    for k in ('VIOLATED', 'HELD', 'NOT EXERCISED', 'NOT BOUND')))
    print()
    print('\n'.join(l for l in lines if ' NOT BOUND ' not in l))
    print()
    print('\n'.join(l for l in lines if ' NOT BOUND ' in l))


if __name__ == '__main__':
    main(*sys.argv[1:])
