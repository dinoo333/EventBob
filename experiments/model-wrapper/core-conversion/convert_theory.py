#!/usr/bin/env python3
"""Convert io.eventbob.core/docs/theory.md to the Java model shape of the Model Wrapper draft.

Draft tooling for one experiment. It parses every formula of the theory file into a tree, prints the
tree back and compares it with the source text (round trip), infers the sort of every variable from
the declared signatures, and writes CoreTheory.java.

Usage: convert_theory.py <theory.md> <out.java> <report.txt>
"""
import re
import sys
from collections import OrderedDict, defaultdict

W = 108  # line width of the generated Java

# ---------------------------------------------------------------- reading the file

LINE = re.compile(r'^(core\.([A-Z]+)(\d+))(?:\.([a-z]+))?  (.*)$')


def read_statements(path):
    stmts = OrderedDict()
    section = None
    for raw in open(path, encoding='utf-8').read().split('\n'):
        if raw.startswith('## '):
            section = raw[3:].strip()
            continue
        m = LINE.match(raw)
        if not m:
            continue
        sid, kind, num, sub, text = m.groups()
        if sub is None:
            stmts[sid] = {'id': sid, 'kind': kind, 'num': int(num), 'body': text, 'subs': OrderedDict(),
                          'section': section}
        else:
            stmts[sid]['subs'][sub] = text
    return stmts


# ---------------------------------------------------------------- tokens

TOKEN = re.compile(
    r"\s*(?:(?P<id>[A-Za-z][A-Za-z0-9_]*(?:\.[a-z][A-Za-z0-9]*)?'?)|(?P<num>\d+)|"
    r"(?P<sym>[∀∃¬∧∨→↔⊥(),.=≠<≤+;{}∖∪*]))")


class ParseError(Exception):
    pass


def tokenize(text):
    out, pos = [], 0
    text = text.rstrip()
    while pos < len(text):
        m = TOKEN.match(text, pos)
        if not m:
            raise ParseError('cannot read at: ' + text[pos:pos + 25])
        pos = m.end()
        if m.group('id'):
            out.append(('id', m.group('id')))
        elif m.group('num'):
            out.append(('num', m.group('num')))
        else:
            out.append(('sym', m.group('sym')))
    return out


# ---------------------------------------------------------------- parser

class Parser:
    def __init__(self, text):
        self.t = tokenize(text)
        self.i = 0

    def peek(self, k=0):
        return self.t[self.i + k] if self.i + k < len(self.t) else (None, None)

    def at(self, sym, k=0):
        return self.peek(k) == ('sym', sym)

    def take(self, sym):
        if not self.at(sym):
            raise ParseError('expected %s, found %s' % (sym, self.peek()[1]))
        self.i += 1

    def done(self):
        return self.i >= len(self.t)

    def formula(self):
        a = self.imp()
        if self.at('↔'):
            self.i += 1
            return ('iff', a, self.imp())
        return a

    def imp(self):
        a = self.disj()
        if self.at('→'):
            self.i += 1
            return ('imp', a, self.imp())
        return a

    def disj(self):
        parts = [self.conj()]
        while self.at('∨'):
            self.i += 1
            parts.append(self.conj())
        return parts[0] if len(parts) == 1 else ('or', parts)

    def conj(self):
        parts = [self.unary()]
        while self.at('∧'):
            self.i += 1
            parts.append(self.unary())
        return parts[0] if len(parts) == 1 else ('and', parts)

    def unary(self):
        if self.at('¬'):
            self.i += 1
            return ('not', self.unary())
        if self.at('∀') or self.at('∃'):
            q = self.peek()[1]
            self.i += 1
            names = [self.ident()]
            while self.at(','):
                self.i += 1
                names.append(self.ident())
            self.take('.')
            return ('q', q, names, self.formula())
        return self.atom()

    def ident(self):
        kind, val = self.peek()
        if kind != 'id':
            raise ParseError('expected a name, found %s' % val)
        self.i += 1
        return val

    def args(self):
        self.take('(')
        out = [self.term()]
        while self.at(','):
            self.i += 1
            out.append(self.term())
        self.take(')')
        return out

    def atom(self):
        if self.at('⊥'):
            self.i += 1
            return ('bot',)
        if self.at('('):
            if self.peek(1)[0] == 'id' and self.at('∪', 2):
                self.i += 1
                names = [self.ident()]
                while self.at('∪'):
                    self.i += 1
                    names.append(self.ident())
                self.take(')')
                self.take('*')
                return ('pred', ('star', ('union', names)), self.args())
            self.i += 1
            f = self.formula()
            self.take(')')
            return ('paren', f)
        if self.peek() == ('id', 'Keeps') and self.at('∖', 1):
            self.i += 2
            self.take('{')
            names = [self.ident()]
            while self.at(','):
                self.i += 1
                names.append(self.ident())
            self.take('}')
            return ('pred', ('keeps', names), self.args())
        if self.peek()[0] == 'id' and self.at('*', 1):
            name = self.ident()
            self.i += 1
            return ('pred', ('star', ('sym', name)), self.args())
        a = self.term()
        for op in ('=', '≠', '<', '≤'):
            if self.at(op):
                self.i += 1
                return ('cmp', op, a, self.term())
        if a[0] == 'var':
            return ('pred', ('sym', a[1]), [])
        if a[0] == 'app':
            return ('pred', ('sym', a[1]), a[2])
        raise ParseError('a term stands where a formula is expected')

    def term(self):
        a = self.primary()
        while self.at('+'):
            self.i += 1
            a = ('plus', a, self.primary())
        return a

    def primary(self):
        kind, val = self.peek()
        if kind == 'num':
            self.i += 1
            return ('num', val)
        name = self.ident()
        if self.at('('):
            return ('app', name, self.args())
        return ('var', name)


def parse(text):
    p = Parser(text)
    f = p.formula()
    if not p.done():
        raise ParseError('text left over: %s' % p.peek()[1])
    return f


# ---------------------------------------------------------------- printing back (round trip)

def symtext(s):
    if s[0] == 'sym':
        return s[1]
    if s[0] == 'star':
        return symtext(s[1]) + '*'
    if s[0] == 'union':
        return '(' + ' ∪ '.join(s[1]) + ')'
    return 'Keeps∖{' + ', '.join(s[1]) + '}'


def termtext(t):
    if t[0] in ('var', 'num'):
        return t[1]
    if t[0] == 'plus':
        return termtext(t[1]) + '+' + termtext(t[2])
    return t[1] + '(' + ','.join(termtext(a) for a in t[2]) + ')'


def text(f):
    k = f[0]
    if k == 'bot':
        return '⊥'
    if k == 'paren':
        return '(' + text(f[1]) + ')'
    if k == 'pred':
        return symtext(f[1]) + ('(' + ','.join(termtext(a) for a in f[2]) + ')' if f[2] else '')
    if k == 'cmp':
        return termtext(f[2]) + ' ' + f[1] + ' ' + termtext(f[3])
    if k == 'not':
        return '¬' + text(f[1])
    if k == 'and':
        return ' ∧ '.join(text(x) for x in f[1])
    if k == 'or':
        return ' ∨ '.join(text(x) for x in f[1])
    if k == 'imp':
        return text(f[1]) + ' → ' + text(f[2])
    if k == 'iff':
        return text(f[1]) + ' ↔ ' + text(f[2])
    return f[1] + ','.join(f[2]) + '. ' + text(f[3])


def strip(f):
    """Drop the parenthesis nodes; the tree keeps the structure."""
    k = f[0]
    if k == 'paren':
        return strip(f[1])
    if k == 'not':
        return ('not', strip(f[1]))
    if k in ('and', 'or'):
        return (k, [strip(x) for x in f[1]])
    if k in ('imp', 'iff'):
        return (k, strip(f[1]), strip(f[2]))
    if k == 'q':
        return ('q', f[1], f[2], strip(f[3]))
    return f


PREC = {'iff': 1, 'imp': 2, 'or': 3, 'and': 4}


def minimal(f, last=True):
    """Print a stripped tree with only the parentheses the grammar needs."""
    k = f[0]

    def child(c, parent, is_last, right_of_imp=False):
        s = minimal(c, is_last)
        ck = c[0]
        need = False
        if ck in PREC:
            need = PREC[ck] < PREC[parent] or (PREC[ck] == PREC[parent] and not right_of_imp)
        if ck == 'q' and not is_last:
            need = True
        if ck == 'not' and not is_last and ends_open(c):
            need = True
        return '(' + s + ')' if need else s

    if k in ('and', 'or'):
        sep = ' ∧ ' if k == 'and' else ' ∨ '
        n = len(f[1])
        return sep.join(child(c, k, last and i == n - 1) for i, c in enumerate(f[1]))
    if k == 'imp':
        return child(f[1], k, False) + ' → ' + child(f[2], k, last, True)
    if k == 'iff':
        return child(f[1], k, False) + ' ↔ ' + child(f[2], k, last)
    if k == 'not':
        g = f[1]
        s = minimal(g, last)
        return '¬' + ('(' + minimal(g, True) + ')' if g[0] in PREC else s)
    if k == 'q':
        return f[1] + ','.join(f[2]) + '. ' + minimal(f[3], True)
    return text(f)


def ends_open(f):
    """True when the formula ends with a quantifier whose scope runs to the right."""
    k = f[0]
    if k == 'q':
        return True
    if k == 'not':
        return ends_open(f[1])
    if k in ('and', 'or'):
        return ends_open(f[1][-1])
    if k in ('imp', 'iff'):
        return ends_open(f[2])
    return False


# ---------------------------------------------------------------- sort inference

class Sorts:
    def __init__(self):
        self.preds = {}   # name -> [sorts]
        self.funcs = {}   # name -> ([sorts], sort)
        self.consts = {}  # name -> sort
        self.conflicts = []

    def sig(self, s):
        if s[0] == 'sym':
            return self.preds.get(s[1])
        if s[0] == 'star':
            return self.sig(s[1])
        if s[0] == 'union':
            return self.preds.get(s[1][0])
        return ['State', 'State']

    def set(self, env, sid, name, sort):
        if name in self.consts:
            return
        old = env.get(name)
        if old is None:
            env[name] = sort
            self.changed = True
        elif old != sort:
            note = '%s: variable %s is used as %s and as %s' % (sid, name, old, sort)
            if note not in self.conflicts:
                self.conflicts.append(note)

    def term(self, t, env, sid, want=None):
        k = t[0]
        if k == 'num':
            return 'ℕ'
        if k == 'var':
            if t[1] in self.consts:
                return self.consts[t[1]]
            if want:
                self.set(env, sid, t[1], want)
            return env.get(t[1])
        if k == 'plus':
            self.term(t[1], env, sid, 'ℕ')
            self.term(t[2], env, sid, 'ℕ')
            return 'ℕ'
        sig = self.funcs.get(t[1])
        if sig is None:
            for a in t[2]:
                self.term(a, env, sid)
            return None
        for a, s in zip(t[2], sig[0]):
            self.term(a, env, sid, s)
        return sig[1]

    def formula(self, f, env, sid):
        k = f[0]
        if k == 'pred':
            sig = self.sig(f[1])
            for i, a in enumerate(f[2]):
                self.term(a, env, sid, sig[i] if sig and i < len(sig) else None)
        elif k == 'cmp':
            want = 'ℕ' if f[1] in ('<', '≤') else None
            sa = self.term(f[2], env, sid, want)
            sb = self.term(f[3], env, sid, want or sa)
            if sb and not sa:
                self.term(f[2], env, sid, sb)
        elif k in ('not', 'paren'):
            self.formula(f[1], env, sid)
        elif k in ('and', 'or'):
            for x in f[1]:
                self.formula(x, env, sid)
        elif k in ('imp', 'iff'):
            self.formula(f[1], env, sid)
            self.formula(f[2], env, sid)
        elif k == 'q':
            self.formula(f[3], env, sid)


# ---------------------------------------------------------------- Java emission

# The Java name of a variable says what the variable is. The key is the sort and the letter the theory
# uses; a digit of the theory name is kept. The theory name itself is kept inside the variable, for the
# generated text. Written by hand from the glosses of core.
WORDS = {
    ('State', 's'): 'state', ('State', "s'"): 'nextState', ('State', 't'): 'midState',
    ('State', 'u'): 'laterState',
    ('Jar', 'j'): 'jar', ('Jar', 'k'): 'otherJar',
    ('Class', 'c'): 'javaClass', ('Class', 'd'): 'otherClass',
    ('Name', 'n'): 'capabilityName',
    ('Handler', 'h'): 'handler', ('Handler', 'b'): 'builtInHandler', ('Handler', 'w'): 'interceptedHandler',
    ('Handler', 'x'): 'anyHandler',
    ('ClassLoader', 'l'): 'classLoader',
    ('Event', 'e'): 'event', ('Event', 'r'): 'resultEvent', ('Event', 'x'): 'anyEvent',
    ('IName', 'x'): 'interceptorName', ('IName', 'y'): 'otherInterceptorName',
    ('IName', 'z'): 'thirdInterceptorName',
    ('AspectsConfig', 'g'): 'aspectsConfig',
    ('AspectsDecl', 'd'): 'aspectsDecl',
    ('Invocation', 'v'): 'invocation',
    ('Result', 'r'): 'result', ('Result', 'x'): 'anyResult',
    ('CtxLoader', 'l'): 'contextLoader',
    ('ℕ', 'k'): 'position', ('ℕ', "k'"): 'earlierPosition', ('ℕ', 'p'): 'aspectIndex',
    ('ℕ', 'q'): 'earlierAspectIndex',
}


def word(sort, name):
    m = re.match(r"([A-Za-z]+'?)(\d*)$", name)
    return WORDS[(sort, m.group(1))] + m.group(2)


# The Java name of a symbol. Only the terse theory names are replaced; the theory name stays in quotes.
SYMBOLS = {
    'IName': 'InterceptorName', 'CtxLoader': 'ContextClassLoader', 'AspectsConfig': 'AspectsConfiguration',
    'AspectsDecl': 'AspectsDeclaration', 'ℕ': 'NATURAL',
    'target': 'targetOf', 'size': 'interceptorCount', 'iloader': 'interceptorClassLoader',
    'cap': 'interceptedCapabilityOf', 'ev': 'eventOf', 'ret': 'resultOf', 'ga': 'loaderAspectsConfiguration',
    'DeclaresIName': 'DeclaresInterceptorName', 'RouteEvent.begin': 'RouteEventBegin',
    'RouteEvent.end': 'RouteEventEnd',
}

# The Java name of a statement, written by hand from its gloss. A definition and a Transformation are
# named after the symbol they introduce, and an exported sentence after its axiom.
STATEMENTS = {
    'I1': 'identityArtifactId', 'I2': 'identityPackaging', 'I3': 'identityKind',
    'U0': 'noImports', 'M0': 'noMappings', 'V37': 'fluents',
    'S1': 'scenarioRouteOneEventThenShutDown', 'S2': 'scenarioAbortAfterFirstScan',
    'X1': 'exportedSorts', 'X2': 'exportedFunctionsAndConstants', 'X3': 'exportedPredicates',
    'X4': 'exportedDefinitions', 'X5': 'exportedSteps', 'X6': 'exportedComposites',
    'A1': 'boundHandlerDeclaresACapability',
    'A2': 'skippedClassIsNeverDiscovered',
    'A3': 'discoveredClassIsSeenByItsJarClassLoader',
    'A4': 'oneClassLoaderPerJar',
    'A5': 'oneJarPerClassLoader',
    'A6': 'instantiationOnlyAfterDiscoveryCompletes',
    'A7': 'duplicateCapabilityNameAcrossClassesBlocksInstantiation',
    'A8': 'unloadableClassBlocksInstantiation',
    'A9': 'jarContributingNothingBlocksInstantiation',
    'A10': 'duplicateCapabilityNameAcrossJarsBlocksInstantiation',
    'A11': 'oneInstancePerClass',
    'A12': 'namesOfOneClassShareOneInstance',
    'A13': 'jarClassLoaderClosesOnlyAfterRouterCloses',
    'A14': 'everyRoutingCompletesWithAnEvent',
    'A15': 'missIsAFailure',
    'A16': 'callbackEventIsTheResultOnAMiss',
    'A17': 'failureWithoutCallbackEventGivesErrorEnvelope',
    'A18': 'inFlightAfterCloseMeansGraceElapsed',
    'A19': 'loaderClosesOnlyAfterRouterCloses',
    'A20': 'coreDependsOnlyOnCoreAndJdk',
    'A21': 'loadingLayerIsNotPublic',
    'A22': 'everyJarClassLoaderSeesCoreTypes',
    'A23': 'jarClassLoaderSeesNoOtherJar',
    'A24': 'throwingCallbackReturnsNoEvent',
    'A25': 'stepIsOneOfTheSevenTransformations',
    'A26': 'atMostOneRoutingResult',
    'A27': 'callbackEventIsTheResultOnAHandlerFailure',
    'A28': 'atMostOneInterceptorNamePerClass',
    'A29': 'listedOrderIsAStrictTotalOrder',
    'A30': 'firstMatchingAspectIsSelected',
    'A31': 'aspectsConfigurationCreatedIffNoAspectIsFaulty',
    'A32': 'badPatternOrRepeatedNameIsFaulty',
    'A33': 'interceptionLayerIsNotPublic',
    'A34': 'interceptedCapabilityWrapsOneHandler',
    'A35': 'stepActsIffEarlierInterceptorsPassedOn',
    'A36': 'stepsActOnlyOnTheInvocationEvent',
    'A37': 'nextGivesTheResultOfTheNextStep',
    'A38': 'actingStepLeavesAtMostOneResult',
    'A39': 'callerGetsTheFirstStepResult',
    'A40': 'noStepIsCalledTwice',
    'A41': 'interceptorRunsWithItsOwnClassLoader',
    'A42': 'handlerRunsWithTheStartingContextLoader',
    'A43': 'contextLoaderIsRestored',
    'A44': 'duplicateInterceptorNameBlocksInstantiation',
    'A45': 'builtInNameClaimedByJarBlocksInstantiation',
    'A46': 'unknownListedInterceptorNameBlocksInstantiation',
    'A47': 'oneInterceptedCapabilityPerName',
    'A48': 'stepsAreTheSelectedInterceptorsInListedOrder',
    'A49': 'returnedEventsAreTheNonFailureResults',
    'A50': 'invocationIsTheRouting',
    'A51': 'unlistedInterceptorNameIsWarned',
    'A52': 'namelessInterceptorMarkerIsNotLoadable',
    'A53': 'capabilityAndInterceptorClassIsNotLoadable',
    'A54': 'interceptorJarClassLoaderClosesOnlyAfterRouterCloses',
    'O1': 'observedScanRejectsDuplicateCapabilityName',
    'O2': 'observedAbortClosesEveryOpenedClassLoader',
    'O3': 'observedCapabilityNameAloneIsTheKey',
    'O4': 'observedBuilderKeepsOneHandlerPerName',
    'O5': 'observedRouterIsEventBob',
    'O6': 'observedDispatcherIsProcessEvent',
    'O7': 'observedHandlerReturningNullGivesNoResult',
    'O8': 'observedThrowingCallbackGivesNoResult',
    'O9': 'observedCloseWaitsForGraceOrInterrupt',
    'O10': 'observedInterceptorNameIsNotRepeatable',
    'O11': 'observedFirstMatchingAspectIsSelected',
    'O12': 'observedPatternMatchesWholeNameOnly',
    'O13': 'observedCompileReportsFirstFaultyAspect',
    'O14': 'observedCompileRejectsBadPatternAndRepeatedName',
    'O15': 'observedCompiledAspectKeepsListedOrder',
    'O16': 'observedInvokeRunsStepsInOrder',
    'O17': 'observedProceedPassesResultsUnchanged',
    'O18': 'observedSecondProceedFails',
    'O19': 'observedEachStepRunsWithItsClassLoader',
    'O20': 'observedHandleRestoresContextLoader',
    'O21': 'observedInterceptionTypesAreNotPublic',
    'O22': 'observedInterceptedCapabilityHoldsOneHandler',
    'O23': 'observedScanRejectsDuplicateInterceptorName',
    'O24': 'observedScanRejectsBuiltInName',
    'O25': 'observedScanRejectsJarContributingNothing',
    'O26': 'observedScanRejectsUnknownListedInterceptorName',
    'O27': 'observedInterceptBuildsStepsFromSelectedAspect',
    'O28': 'observedCreateReturnsOneInterceptedCapabilityPerName',
    'O29': 'observedProcessEventCallsTheInterceptedCapability',
    'O30': 'observedScanWarnsOfUnlistedInterceptor',
    'O31': 'observedUnusableInterceptorClassIsNotLoadable',
}


def jid(name):
    return SYMBOLS.get(name) or name.replace('.', '_').replace("'", '_')


def jstr(s, ind):
    s = s.replace('\\', '\\\\').replace('"', '\\"')
    if len(s) + ind <= W - 12:
        return '"' + s + '"'
    words, lines, cur = s.split(' '), [], ''
    for w in words:
        if cur and len(cur) + len(w) + 1 > W - ind - 8:
            lines.append(cur + ' ')
            cur = w
        else:
            cur = (cur + ' ' + w) if cur else w
    lines.append(cur)
    pad = '\n' + ' ' * ind + '+ '
    return pad.join('"' + ln + '"' for ln in lines)


class Emit:
    def __init__(self, varid):
        self.varid = varid  # (sid, name) -> java identifier
        self.sid = None

    def v(self, name):
        return self.varid(self.sid, name)

    def sym(self, s):
        if s[0] == 'sym':
            return jid(s[1])
        if s[0] == 'star':
            return self.sym(s[1]) + '.star()'
        if s[0] == 'union':
            return 'union(' + ', '.join(jid(n) for n in s[1]) + ')'
        return 'fluents.keepsExcept(' + ', '.join(jid(n) for n in s[1]) + ')'

    def term(self, t):
        k = t[0]
        if k == 'num':
            return 'num(' + t[1] + ')'
        if k == 'var':
            return self.v(t[1])
        if k == 'plus':
            return self.term(t[1]) + '.plus(' + t[2][1] + ')'
        return jid(t[1]) + '.of(' + ', '.join(self.term(a) for a in t[2]) + ')'

    WRAP = {'and': ('or', 'imp', 'iff', 'q'), 'or': ('imp', 'iff', 'q'), 'imp': ('imp', 'iff', 'q'),
            'iff': ('imp', 'iff', 'q')}

    def recv(self, c, op, ind):
        s = self.fmt(c, ind)
        return '(' + s + ')' if c[0] in self.WRAP[op] else s

    def one(self, f):
        return self.fmt(f, -10 ** 6)

    def fmt(self, f, ind):
        k = f[0]
        if k == 'bot':
            return 'FALSE'
        if k == 'pred':
            return self.sym(f[1]) + ('.of(' + ', '.join(self.term(a) for a in f[2]) + ')' if f[2] else '')
        if k == 'cmp':
            op = {'=': 'eq', '≠': 'ne', '<': 'lt', '≤': 'le'}[f[1]]
            return self.term(f[2]) + '.' + op + '(' + self.term(f[3]) + ')'
        flat = None
        if ind >= 0:
            flat = self.one(f)
            if len(flat) + ind <= W:
                return flat
        brk = '\n' + ' ' * (ind + 4) if ind >= 0 else ''
        if k == 'not':
            return 'not(' + self.fmt(f[1], ind + 4) + ')'
        if k in ('and', 'or'):
            out = self.recv(f[1][0], k, ind)
            for c in f[1][1:]:
                out += brk + '.' + k + '(' + self.fmt(c, ind + 8) + ')'
            return out
        if k in ('imp', 'iff'):
            word = 'implies' if k == 'imp' else 'iff'
            return self.recv(f[1], k, ind) + brk + '.' + word + '(' + self.fmt(f[2], ind + 8) + ')'
        word = 'forAll' if f[1] == '∀' else 'exists'
        head = word + '(' + ', '.join(self.v(n) for n in f[2]) + ').that('
        return head + brk + self.fmt(f[3], ind + 4) + ')'


def main(src, out_java, out_report):
    stmts = read_statements(src)
    report = []
    sorts = Sorts()
    parsed = {}   # sid -> dict part -> tree (with parens)
    rawed = []

    # ---- signature declarations
    sort_names = []
    for sid, st in stmts.items():
        b = st['body']
        if st['kind'] != 'V':
            continue
        m = re.match(r'sort (\w+)$', b)
        if m:
            st['decl'] = ('sort', m.group(1))
            sort_names.append(m.group(1))
            continue
        m = re.match(r'pred (\w+) ⊆ (.+)$', b)
        if m:
            sig = [x.strip() for x in m.group(2).split('×')]
            st['decl'] = ('pred', m.group(1), sig)
            sorts.preds[m.group(1)] = sig
            continue
        m = re.match(r'func (\w+) : (.+) → (\S+)$', b)
        if m:
            sig = [x.strip() for x in m.group(2).split('×')]
            st['decl'] = ('func', m.group(1), sig, m.group(3))
            sorts.funcs[m.group(1)] = (sig, m.group(3))
            continue
        m = re.match(r'const (\w+) : (\S+)$', b)
        if m:
            st['decl'] = ('const', m.group(1), m.group(2))
            sorts.consts[m.group(1)] = m.group(2)

    # ---- parse every formula, round trip
    def try_parse(sid, part, txt):
        try:
            tree = parse(txt)
        except ParseError as e:
            return None, str(e)
        back = text(tree)
        if back != txt.rstrip():
            return None, 'round trip differs'
        parsed.setdefault(sid, OrderedDict())[part] = tree
        return tree, None

    n_formulas = 0
    for sid, st in stmts.items():
        k, b = st['kind'], st['body']
        st['tags'] = []
        if 'decl' in st or k in ('I', 'X') or b.startswith('none'):
            continue
        m = re.match(r'(def )?((?:\[[^\]]+\])*)\s*(.*)$', b)
        is_def, tags, body = m.group(1), re.findall(r'\[([^\]]+)\]', m.group(2)), m.group(3)
        st['tags'], st['isdef'] = tags, bool(is_def)
        if k == 'S':
            parts = [x.strip() for x in body.split(' ; ')]
            ok = True
            for i, ptxt in enumerate(parts):
                tree, err = try_parse(sid, 'step%d' % i, ptxt)
                n_formulas += 1
                ok = ok and tree is not None
            if not ok:
                rawed.append((sid, 'scenario step not read'))
            continue
        if k == 'T':
            head = body.replace(' ↔ pre ∧ post', '')
            for part, ptxt in (('head', head), ('pre', st['subs'].get('pre')), ('post', st['subs'].get('post'))):
                tree, err = try_parse(sid, part, ptxt)
                n_formulas += 1
                if tree is None:
                    rawed.append((sid, part + ': ' + err))
            continue
        tree, err = try_parse(sid, 'f', body)
        n_formulas += 1
        if tree is None:
            parsed.pop(sid, None)
            rawed.append((sid, err))
            st['raw'] = True

    # ---- sort inference to a fixpoint
    envs = defaultdict(dict)

    def head_of(st, trees):
        if st['kind'] == 'T':
            return trees['head']
        if st.get('isdef'):
            f = strip(trees['f'])
            if f[0] == 'q':
                f = f[3]
            if f[0] == 'iff' and f[1][0] == 'pred':
                return f[1]
        return None

    for _ in range(12):
        sorts.changed = False
        for sid, trees in parsed.items():
            for tree in trees.values():
                sorts.formula(tree, envs[sid], sid)
            h = head_of(stmts[sid], trees)
            if h is not None and h[1][0] == 'sym' and h[1][1] not in sorts.preds:
                sig = [envs[sid].get(a[1]) if a[0] == 'var' else None for a in h[2]]
                if all(sig):
                    sorts.preds[h[1][1]] = sig
                    sorts.changed = True
        if not sorts.changed:
            break

    def names_in(tree, acc):
        k = tree[0]
        if k == 'var':
            acc.add(tree[1])
        elif k in ('app',):
            for a in tree[2]:
                names_in(a, acc)
        elif k == 'plus':
            names_in(tree[1], acc)
            names_in(tree[2], acc)
        elif k == 'pred':
            for a in tree[2]:
                names_in(a, acc)
        elif k == 'cmp':
            names_in(tree[2], acc)
            names_in(tree[3], acc)
        elif k in ('not', 'paren'):
            names_in(tree[1], acc)
        elif k in ('and', 'or'):
            for x in tree[1]:
                names_in(x, acc)
        elif k in ('imp', 'iff'):
            names_in(tree[1], acc)
            names_in(tree[2], acc)
        elif k == 'q':
            acc.update(tree[2])
            names_in(tree[3], acc)

    pool = defaultdict(set)   # name -> sorts
    unsorted = []
    for sid, trees in parsed.items():
        acc = set()
        for tree in trees.values():
            names_in(tree, acc)
        for n in acc:
            if n in sorts.consts:
                continue
            s = envs[sid].get(n)
            if s is None:
                unsorted.append('%s: %s' % (sid, n))
                s = '?'
                envs[sid][n] = s
            pool[n].add(s)

    def sort_j(s):
        return 'Nat' if s == 'ℕ' else ('Object' if s == '?' else 'Sorts.' + jid(s))

    def sort_field(s):
        return jid(s)

    def varid(sid, name):
        if name in sorts.consts:
            return jid(name)
        return word(envs[sid][name], name)

    def fname(sid):
        st = stmts[sid]
        key = sid.split('.')[1]
        if 'decl' in st:
            return jid(st['decl'][1])
        if key in STATEMENTS:
            return STATEMENTS[key]
        if st['kind'] == 'X':
            target = fname(st['body'].split(' ', 1)[1].strip())
            return 'exports' + target[0].upper() + target[1:]
        h = head_of(st, parsed[sid])
        sym = jid(h[1][1])
        return sym[0].lower() + sym[1:] + ('Step' if st['kind'] == 'T' else 'Definition')

    em = Emit(varid)
    L = []
    add = L.append

    def tail(st, ind=4, skip=()):
        out = ''
        for sub in ('gloss', 'origin'):
            if sub in st['subs'] and sub not in skip:
                out += '\n' + ' ' * ind + '.' + sub + '(' + jstr(st['subs'][sub], ind + 4) + ')'
        return out

    def tagargs(st):
        m = {'FOL': 'FOL', 'closed-world': 'CLOSED_WORLD', 'TC': 'TC', 'ground': 'GROUND',
             '∀ code-read': 'FORALL_CODE_READ'}
        return ''.join(', ' + m[t] for t in st['tags'])

    add('package io.eventbob.core;')
    add('')
    add('import static io.modelwrapper.Model.*;')
    add('')
    add('import io.modelwrapper.Model.*;')
    add('')
    add('/**')
    add(' * The core theory as a Java model. Converted from io.eventbob.core/docs/theory.md by convert_theory.py.')
    add(' * An experiment: no Model Wrapper library exists. It compiles only against the signature stub beside it.')
    add(' */')
    add('final class CoreTheory {')
    add('')
    add('  private CoreTheory() {}')
    add('')
    add('  // ---------------------------------------------------------------------------------------------')
    add('  // Sorts. One marker type per sort, so the compiler tells a Name from an IName.')
    add('  // ---------------------------------------------------------------------------------------------')
    add('')
    add('  interface Sorts {')
    for s in sort_names:
        add('    interface %s {}' % jid(s))
    add('  }')
    add('')
    for sid, st in stmts.items():
        if st.get('decl', ('',))[0] == 'sort':
            n = st['decl'][1]
            add('  static final Sort<Sorts.%s> %s = sort("%s", "%s", Sorts.%s.class)%s;' % (
                jid(n), jid(n), sid, n, jid(n), tail(st, 6)))
            add('')

    add('  // ---------------------------------------------------------------------------------------------')
    add('  // Variables. The Java name says what the variable is. The name in quotes is the name the theory')
    add('  // uses, and the generated text prints it.')
    add('  // ---------------------------------------------------------------------------------------------')
    add('')
    by_sort = defaultdict(list)
    for n in pool:
        for s in pool[n]:
            by_sort[s].append((word(s, n), n))
    order = sort_names + ['ℕ', '?']
    for s in order:
        if s not in by_sort:
            continue
        items = sorted(by_sort[s], key=lambda x: (re.sub(r'\d', '', x[1]), x[1]))
        decl = ', '.join('%s = %s.var("%s")' % (i, sort_field(s), n) for i, n in items)
        line = '  static final Var<%s> %s;' % (sort_j(s), decl)
        while len(line) > W:
            cut = line.rfind(', ', 0, W)
            add(line[:cut + 1])
            line = '      ' + line[cut + 2:]
        add(line)
    add('')

    add('  // ---------------------------------------------------------------------------------------------')
    add('  // §2 Signature: functions, predicates and constants.')
    add('  // ---------------------------------------------------------------------------------------------')
    add('')
    for sid, st in stmts.items():
        d = st.get('decl')
        if not d or d[0] == 'sort':
            continue
        if d[0] == 'pred':
            typ = 'Pred%d<%s>' % (len(d[2]), ', '.join(sort_j(x) for x in d[2]))
            add('  static final %s %s = pred("%s", "%s", %s)%s;' % (
                typ, jid(d[1]), sid, d[1], ', '.join(sort_field(x) for x in d[2]), tail(st, 6)))
        elif d[0] == 'func':
            typ = 'Fn%d<%s, %s>' % (len(d[2]), ', '.join(sort_j(x) for x in d[2]), sort_j(d[3]))
            add('  static final %s %s = func("%s", "%s", %s, %s)%s;' % (
                typ, jid(d[1]), sid, d[1], ', '.join(sort_field(x) for x in d[2]), sort_field(d[3]), tail(st, 6)))
        else:
            add('  static final Const<%s> %s = constant("%s", "%s", %s)%s;' % (
                sort_j(d[2]), jid(d[1]), sid, d[1], sort_field(d[2]), tail(st, 6)))
        add('')

    add('  // ---------------------------------------------------------------------------------------------')
    add('  // Symbols that a definition or a Transformation introduces. Java cannot refer to a field before')
    add('  // its declaration, and the theory does (core.V33 uses core.V57). So each symbol is declared here')
    add('  // and its statement follows below.')
    add('  // ---------------------------------------------------------------------------------------------')
    add('')
    declared = set()
    for sid, trees in parsed.items():
        h = head_of(stmts[sid], trees)
        if h is None:
            continue
        name = h[1][1]
        sig = sorts.preds.get(name)
        if sig is None:
            report.append('NO SIGNATURE: %s %s' % (sid, name))
            continue
        declared.add(name)
        typ = 'Pred%d%s' % (len(sig), '<' + ', '.join(sort_j(x) for x in sig) + '>' if sig else '')
        add('  static final %s %s = symbol("%s"%s);  // %s' % (
            typ, jid(name), name, ''.join(', ' + sort_field(x) for x in sig), sid))
    add('')

    def statement_body(st, tree, ind=6):
        """forAll / given / then, or that(...)."""
        pad = '\n' + ' ' * ind
        f = strip(tree)
        out = ''
        if f[0] == 'q' and f[1] == '∀':
            out += pad + '.forAll(' + ', '.join(em.v(n) for n in f[2]) + ')'
            f = f[3]
        if f[0] == 'imp':
            a = f[1]
            parts = a[1] if a[0] == 'and' else [a]
            out += pad + '.given(' + em.fmt(parts[0], ind + 8) + ')'
            for c in parts[1:]:
                out += pad + '.and(' + em.fmt(c, ind + 6) + ')'
            out += pad + '.then(' + em.fmt(f[2], ind + 6) + ')'
        else:
            out += pad + '.that(' + em.fmt(f, ind + 6) + ')'
        return out

    axiom_by_text = {}
    obs_files_ok, obs_files_bad = 0, []
    restated = []
    redundant = []

    def emit_statement(sid):
        st = stmts[sid]
        k, b = st['kind'], st['body']
        em.sid = sid
        name = fname(sid)
        if 'decl' in st:
            return
        if k == 'I':
            key, val = b.split(' = ', 1)
            add('  static final Identity %s = identity("%s", "%s", "%s")%s;' % (name, sid, key, val, tail(st, 6)))
        elif b.startswith('none'):
            txt = b[5:].strip() if b.startswith('none:') else ''
            add('  static final None %s = none("%s"%s)%s;' % (
                name, sid, ', ' + jstr(txt, 8) if txt else '', tail(st, 6)))
        elif k == 'X':
            m = re.match(r'(\w+) (.*)$', b)
            word, rest = m.group(1), m.group(2)
            call = ''
            if word == 'sorts':
                call = '.sorts(' + ', '.join(jid(x.strip()) for x in rest.split(',')) + ')'
            elif word == 'funcs':
                fs, _, cs = rest.partition('; const ')
                call = '.funcs(' + ', '.join(jid(x.strip()) for x in fs.split(',')) + ')'
                if cs:
                    call += '.consts(' + ', '.join(jid(x.strip()) for x in cs.split(',')) + ')'
            elif word == 'preds':
                call = '.preds(' + ', '.join(jid(x.strip()) for x in rest.split(',')) + ')'
            elif word in ('defs', 'Steps', 'composites'):
                refs = re.findall(r'\(core\.([VT]\d+)\)', rest)
                call = '.%s(%s)' % (word.lower(), ', '.join(fname('core.' + r) for r in refs))
            elif word == 'sentence':
                call = '.sentence(' + fname(rest.strip()) + ')'
            line = '  static final Export %s = export("%s")%s%s;' % (name, sid, call, tail(st, 6))
            if len(line) > W and '\n' not in line:
                cut = line.rfind(', ', 0, W)
                while cut > 0 and len(line) > W:
                    add(line[:cut + 1])
                    line = '          ' + line[cut + 2:]
                    cut = line.rfind(', ', 0, W)
            add(line)
        elif st.get('raw'):
            m = re.search(r'P ∈ F = \{([^}]*)\}', b)
            if m:
                fl = ', '.join(jid(x.strip()) for x in m.group(1).split(','))
                add('  // A scheme: one definition per fluent. The formula is kept as text; the fluent set is data.')
                add('  static final FluentScheme<Sorts.State> %s = fluentScheme("%s", State,\n          %s)' % (
                    name, sid, jstr(re.sub(r'^def ', '', b), 10)))
                line = '      .fluents(' + fl + ')'
                cut = line.rfind(', ', 0, W)
                add(line[:cut + 1])
                add('          ' + line[cut + 2:] + tail(st, 6) + ';')
            else:
                add('  // Not a formula of the grammar. Kept as text.')
                extra = ''
                if k == 'O':
                    extra = observation_tail(st)
                add('  static final Raw %s = raw("%s"%s,\n          %s)%s%s;' % (
                    name, sid, tagargs(st), jstr(re.sub(r'^(\[[^\]]+\])+\s*', '', b), 10), extra, tail(st, 6)))
        elif k == 'S':
            out = '  static final Scenario %s = scenario("%s")' % (name, sid)
            for tree in parsed[sid].values():
                out += '\n      .then(' + em.fmt(strip(tree), 12) + ')'
            add(out + tail(st, 6) + ';')
        elif k == 'T':
            t = parsed[sid]
            out = '  static final StepDef %s = step("%s", %s)' % (name, sid, em.fmt(t['head'], 8))
            for part in ('pre', 'post'):
                f = strip(t[part])
                parts = f[1] if f[0] == 'and' else [f]
                out += '\n      .%s(' % part + em.fmt(parts[0], 12) + ')'
                for c in parts[1:]:
                    out += '\n      .and(' + em.fmt(c, 12) + ')'
            add(out + tail(st, 6) + ';')
        elif st.get('isdef'):
            f = strip(parsed[sid]['f'])
            out = '  static final Def %s = def("%s"%s)' % (name, sid, tagargs(st))
            if f[0] == 'q':
                out += '\n      .forAll(' + ', '.join(em.v(n) for n in f[2]) + ')'
                f = f[3]
            out += '\n      .define(' + em.fmt(f[1], 12) + ')'
            out += '\n      .as(' + em.fmt(f[2], 10) + ')'
            add(out + tail(st, 6) + ';')
        elif k == 'A':
            axiom_by_text[re.sub(r'^(\[[^\]]+\])+\s*', '', b)] = name
            add('  static final Axiom %s = axiom("%s"%s)%s%s;' % (
                name, sid, tagargs(st), statement_body(st, parsed[sid]['f']), tail(st, 6)))
        elif k == 'O':
            ftxt = re.sub(r'^(\[[^\]]+\])+\s*', '', b)
            same = axiom_by_text.get(ftxt)
            if same:
                restated.append('%s restates core.%s' % (sid, same))
            body = statement_body(st, parsed[sid]['f'])
            add('  static final Observation %s = observation("%s"%s)%s%s%s;' % (
                name, sid, tagargs(st), body, observation_tail(st), tail(st, 6)))
        if sid in parsed and k != 'S':
            for part, tree in parsed[sid].items():
                if part == 'head':
                    continue
                src_txt = text(tree)
                if minimal(strip(tree)) != src_txt:
                    redundant.append('%s%s' % (sid, '' if part == 'f' else '.' + part))
        add('')

    def observation_tail(st):
        """The pins keep the shape and the text of the theory file: plain strings, same rules."""
        nonlocal obs_files_ok
        sub = st['subs']
        cls = sub['subject'].partition('#')[0]
        top = cls[len('io.eventbob.core.'):].split('.')[0]
        if sub.get('file') == 'io.eventbob.core/src/main/java/io/eventbob/core/%s.java' % top:
            obs_files_ok += 1
        else:
            obs_files_bad.append(st['id'])
        out = ''
        for name in ('subject', 'file', 'token', 'check'):
            out += '\n      .' + name + '(' + jstr(sub[name], 10) + ')'
        return out

    titles = OrderedDict()
    for sid, st in stmts.items():
        titles.setdefault(st['section'], []).append(sid)
    for title, ids in titles.items():
        add('  // ---------------------------------------------------------------------------------------------')
        add('  // §' + title)
        if title.startswith('2.'):
            add('  // Sorts, functions, predicates and constants are declared above. The definitions follow.')
        add('  // ---------------------------------------------------------------------------------------------')
        add('')
        for sid in ids:
            emit_statement(sid)

    add('  // ---------------------------------------------------------------------------------------------')
    add('  // The theory file: every statement, by section, in the order of the source file.')
    add('  // ---------------------------------------------------------------------------------------------')
    add('')
    out = '  static final Theory THEORY = theory("core", "io.eventbob.core Theory")'
    for title, ids in titles.items():
        const = re.sub(r'^\d+\. ', '', title).upper()
        refs = []
        for sid in ids:
            st = stmts[sid]
            refs.append(jid(st['decl'][1]) if 'decl' in st else fname(sid))
        line = '      .section(%s, %s)' % (const, ', '.join(refs))
        chunks = []
        while len(line) > W:
            cut = line.rfind(', ', 0, W)
            chunks.append(line[:cut + 1])
            line = '          ' + line[cut + 2:]
        chunks.append(line)
        out += '\n' + '\n'.join(chunks)
    add(out + ';')
    add('}')

    def wrap_declaration(chunk):
        first, sep, rest = chunk.partition('\n')
        if len(first) > W and ' = ' in first and first.startswith('  static final'):
            first = first.replace(' = ', ' =\n      ', 1)
        return first + sep + rest

    L[:] = [wrap_declaration(x) for x in L]
    open(out_java, 'w', encoding='utf-8').write('\n'.join(L) + '\n')

    kinds = defaultdict(int)
    for st in stmts.values():
        kinds[st['kind']] += 1
    report.insert(0, 'statements: %d  (%s)' % (len(stmts), ', '.join('%s %d' % kv for kv in sorted(kinds.items()))))
    report.append('formulas parsed and printed back identical to the source: %d of %d' % (
        n_formulas - len(rawed), n_formulas))
    report.append('kept as text (not a formula of the grammar): %s' % (
        ', '.join('%s [%s]' % r for r in rawed) or 'none'))
    report.append('variables with no inferred sort: %s' % (', '.join(unsorted) or 'none'))
    report.append('sort conflicts: %s' % ('; '.join(sorts.conflicts) or 'none'))
    multi = {n: sorted(s) for n, s in pool.items() if len(s) > 1}
    report.append('variable names used with more than one sort: %d of %d names' % (len(multi), len(pool)))
    for n in sorted(multi):
        report.append('  %s: %s' % (n, ', '.join(multi[n])))
    report.append('observations whose formula is the text of an axiom: %d of %d' % (len(restated), kinds['O']))
    for r in restated:
        report.append('  ' + r)
    report.append('observation .file derivable from .subject: %d of %d%s' % (
        obs_files_ok, kinds['O'], (' (not: ' + ', '.join(obs_files_bad) + ')') if obs_files_bad else ''))
    report.append('formulas with parentheses the grammar does not need (a generator would print them '
                  'differently): %d' % len(redundant))
    report.append('  ' + ', '.join(redundant))
    report.append('symbols introduced by a definition or Transformation: %d' % len(declared))
    report.append('generated Java lines: %d   source lines: %d' % (
        sum(x.count('\n') + 1 for x in L), len(open(src, encoding='utf-8').read().split('\n'))))
    open(out_report, 'w', encoding='utf-8').write('\n'.join(report) + '\n')
    print('\n'.join(report))


if __name__ == '__main__':
    main(*sys.argv[1:4])
