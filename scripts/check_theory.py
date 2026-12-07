#!/usr/bin/env python3
"""Mechanical checks over the theory.md files and docs/theory_conclusions.md.

Usage: python3 scripts/check_theory.py [ROOT] [--since REV] [--self-test]

ROOT defaults to `git rev-parse --show-toplevel`. The script discovers every `*/docs/theory.md` and
docs/theory_conclusions.md under ROOT; finding no theory or no conclusions file is an error. Discovery and the Java
index skip target, .git, node_modules, .claude and .idea. The script reads only; it never writes a file.

Exit codes: 0 PASS, 1 FAIL, 2 usage error (bad arguments, git or REV unavailable).

Theory checks:
- Every non-blank line in a fenced block starts with a statement ID `<ctx>.<Kind><n>[.<suffix>]`; `<ctx>` is a
  lowercase prefix, one per theory file, so the prefixes are discovered from the theories. IDs are unique corpus-wide,
  numbered from 0 or 1 without gaps per kind, and a sub-line follows its base statement. A statement has each sub-line
  at most once. A blank (whitespace-only) line may separate two statements but not a statement from its sub-lines:
  a blank line directly before a sub-line is an error.
- Every cited ID is defined; a citation whose prefix no theory uses is undefined.
- No Verdict or Conformance word, no Conclusion ID and no reference to theory_conclusions in a theory.
- Origin anchors: an `.origin` body is read left to right. An unquoted token that contains "/", ends in a doc or code
  extension, or names an existing file is a path; it must exist and becomes the current doc. Each quoted anchor is
  non-blank and is checked against the current doc (whitespace-normalized). A quote with no preceding path and an
  odd number of `"` are errors.
- An anchor in a .md doc that occurs only inside a TODO note is an error. TODO notes are quoted spans
  `"TODO:..."` and table rows whose first cell starts with `TODO:`.
- Every axiom (A) and transformation (T), except a `none:` placeholder, has `.gloss` and `.origin`; the `.origin`
  carries a non-blank quoted anchor or starts with `method:`.
- Every Goal has `.gloss`, `.origin` and `.omits`; its `.origin` quotes one full Acceptance Criterion bullet of
  docs/business_use_cases.md.
- Every Observation has `.subject`, `.file`, `.token`, `.check`, `.gloss` and a basis tag.
  [ground] fixes its states as constants or binds them by ∃ inside a run fact; it never binds a State variable by ∀.
  It contains ∃ only in a run fact `M_<name> ⊨ ...`. In a [ground] formula with ∀, every applied symbol must be
  declared (`pred N ⊆ ...` or `func f : ... → ...`) and no ∀-bound variable may occur in a State-sorted argument
  position.
  [∀ code-read] starts with ∀.
  Known limit: the ground-shape check inspects applied argument positions only; a ∀-bound State variable used
  only in an equality is not caught.
- `.file` exists; `.token` is non-empty and occurs in it; the `.subject` member is non-empty and occurs in it as a
  whole identifier.
- `.check absence <regex>` is a valid regex and matches no line; `.check test <Class>#<method>` resolves to one class file declaring the
  method. When the cited test class is abstract, the Observation names a class that resolves uniquely and declares
  `extends <Class>`. A simple class name that several modules declare resolves within the module of `.file`; a
  package-qualified name resolves by path. In a Conclusion `.evidence`, an ambiguous simple name is an error.

Conclusion checks:
- Non-blank fenced lines carry D-IDs, with blank lines as in a theory; required fields are present; only
  `.derivation` repeats; Verdict and Conformance are values of the model.
- Cited theory IDs exist; `.evidence` tests resolve; every ID cited in `.derivation` is listed in `.premises`,
  `.delta`, `.delta_m` or `.evidence`; `.derivation` has 3 to 8 lines.
- A REFUTED Conclusion has `.core`. Every `.core` holds φ and at least one Observation, and nothing else.

--since REV prints `REVIEW <ID> <doc>:<line>` for each .md Origin anchor whose enclosing sentence overlaps a hunk of
`git diff -U0 REV -- <doc>`. REVIEW lines do not fail the run.

--self-test runs the checks on the real corpus (must PASS), then applies one in-memory mutation per rule and asserts
the expected error. A mutation whose target text is missing reports "fixture stale".
"""
import os
import re
import subprocess
import sys

SKIP_DIRS = {'target', '.git', 'node_modules', '.claude', '.idea'}
CONCLUSIONS = 'docs/theory_conclusions.md'

ID_RE = re.compile(r'^(?P<base>(?P<ctx>[a-z]+)\.(?P<kind>[IUVATOXMSKWPG])(?P<num>\d+))'
                   r'(?P<suffix>\.[A-Za-z_]+)?(\s|$)')
REF_RE = re.compile(r'\b([a-z]+\.[IUVATOXMSKWPG]\d+)\b')
OBS_RE = re.compile(r'^[a-z]+\.O\d+$')
FORBIDDEN = re.compile(r'\b(PROVEN|DISPROVEN|UNPROVEN|CONTRADICTED|CONFIRMED|REFUTED|OPEN|INEXPRESSIBLE|UNSOURCED'
                       r'|TODO)\b|\bD\d+\b|theory_conclusions')
FORBIDDEN_P = re.compile(r'\b(PROVEN|DISPROVEN|UNPROVEN|CONTRADICTED|CONFIRMED|REFUTED|OPEN|TODO)\b|\bD\d+\b'
                         r'|theory_conclusions')
P_LINE = re.compile(r'^prod\.P\d+\s')
ORIGIN_TOKEN = re.compile(r'"([^"]*)"|([^\s"]+)')
PATH_LIKE = re.compile(r'/|\.(md|java|xml|properties|ya?ml)$')
TODO_SPAN = re.compile(r'"TODO:[^"]*"|^[ \t]*\|[ \t]*TODO:.*$', re.M)
SENTENCE_BOUNDARY = re.compile(r'[.!?](?=\s)|\n[ \t]*\n|\n(?=[ \t]*(?:[-*+]|\d+\.)[ \t])|\n(?=[ \t]*#)|\|')
PRED_DECL = re.compile(r'^pred (\w+) ⊆ (.+)$')
FUNC_DECL = re.compile(r'^func (\w+) : (.+) → \S+$')
APPLIED = re.compile(r'([A-Za-z_]\w*)(?:\[[^\]]*\])?\(')
FORALL = re.compile(r'∀([^.]+)\.')

D_RE = re.compile(r'^(?P<base>D\d+(?:\.(?:HS\d+|[a-z]|[GP]\d+(?:\.HS\d+)?))?)(?P<suffix>\.[a-z_]+)?(\s|$)')
TEST_RE = re.compile(r'\b((?:[a-z]\w*\.)*[A-Z]\w*Test)#(\w+)')
VERDICTS = {'PROVEN', 'DISPROVEN', 'UNPROVEN', 'PROVEN UNDER ASSUMPTIONS', 'CONTRADICTED', 'INEXPRESSIBLE',
            'UNSOURCED', 'N/A'}
CONFS = {'CONFIRMED', 'REFUTED', 'OPEN', 'CONFIRMED UNDER Δ_M', 'N/A'}
REQ = ('.claim', '.premises', '.delta', '.verdict', '.conformance', '.evidence', '.derivation')


class UsageError(Exception):
    pass


def norm(s):
    return re.sub(r'\s+', ' ', s)


def body_of(line):
    parts = line.split(None, 1)
    return parts[1] if len(parts) > 1 else ''


class Corpus:
    """File access under ROOT. For the self-test, an in-memory overlay (path -> content) replaces file contents and
    a hidden set of paths is treated as absent."""

    def __init__(self, root, overlay=None, hidden=None):
        self.root = root
        self.overlay = overlay or {}
        self.hidden = set(hidden or ())
        self.theories = []
        self.java_index = {}
        for dp, dn, fn in os.walk(root):
            dn[:] = sorted(d for d in dn if d not in SKIP_DIRS)
            rel_dir = os.path.relpath(dp, root)
            for f in fn:
                rel = f if rel_dir == '.' else os.path.join(rel_dir, f)
                if f == 'theory.md' and os.path.basename(dp) == 'docs':
                    self.theories.append(rel)
                elif f.endswith('.java'):
                    self.java_index.setdefault(f[:-5], []).append(rel)
        self.theories = sorted(t for t in self.theories if t not in self.hidden)
        self.conclusions = [CONCLUSIONS] if self.isfile(CONCLUSIONS) else []

    def isfile(self, path):
        if path in self.hidden:
            return False
        return path in self.overlay or os.path.isfile(os.path.join(self.root, path))

    def read(self, path):
        if path in self.overlay:
            return self.overlay[path]
        with open(os.path.join(self.root, path), encoding='utf-8') as fh:
            return fh.read()


def split_args(text, open_idx):
    """Top-level arguments of the application whose '(' is at open_idx, or None if unbalanced."""
    depth, start, args = 0, open_idx + 1, []
    for k in range(open_idx, len(text)):
        c = text[k]
        if c == '(':
            depth += 1
        elif c == ')':
            depth -= 1
            if depth == 0:
                args.append(text[start:k].strip())
                return args
        elif c == ',' and depth == 1:
            args.append(text[start:k].strip())
            start = k + 1
    return None


def module_of(path):
    """The module directory of a source path (the part before '/src/'), or None."""
    return path.split('/src/', 1)[0] + '/' if '/src/' in path else None


def resolve_test_class(corpus, name, module=None):
    """Files declaring test class `name`. A package-qualified name selects by path; a simple name that resolves to
    several files is narrowed to those under `module`, if given."""
    simple = name.rsplit('.', 1)[-1]
    files = corpus.java_index.get(simple, [])
    if '.' in name:
        suffix = '/' + name.replace('.', '/') + '.java'
        return [f for f in files if ('/' + f).endswith(suffix)]
    if len(files) > 1 and module:
        return [f for f in files if f.startswith(module)]
    return files


def ground_forall_errors(base, formula, signature):
    errors = []
    bound = set()
    for m in FORALL.finditer(formula):
        bound.update(v.strip() for v in m.group(1).split(','))
    for m in APPLIED.finditer(formula):
        name = m.group(1)
        args = split_args(formula, m.end() - 1)
        if args is None:
            errors.append(f'Observation {base} [ground] formula has unbalanced parentheses')
            break
        sigs = [s for s in signature.get(name, []) if len(s) == len(args)]
        if not sigs:
            errors.append(f'Observation {base} [ground] formula applies undeclared {name}/{len(args)}')
            continue
        for i, arg in enumerate(args):
            if arg in bound and any(s[i] == 'State' for s in sigs):
                errors.append(f'Observation {base} [ground] formula quantifies over State variable {arg}')
    return errors


def check(corpus):
    """Return (errors, stats, anchors) where anchors lists (ID, doc, quoted text) of .md Origin anchors."""
    errors = []
    counts = {}
    defined = set()
    all_lines = []
    if not corpus.theories:
        errors.append(f'no docs/theory.md found under {corpus.root}')
    if not corpus.conclusions:
        errors.append(f'no {CONCLUSIONS} found under {corpus.root}')
    for tf in corpus.theories:
        text = corpus.read(tf)
        for i, line in enumerate(text.splitlines(), 1):
            if (FORBIDDEN_P if P_LINE.match(line) else FORBIDDEN).search(line):
                errors.append(f'{tf}:{i} Verdict or Conformance word in a theory: {line[:80]}')
        in_block = False
        seq = {}
        seen_base = set()
        prefixes = set()
        after_blank = False
        for i, line in enumerate(text.splitlines(), 1):
            if line.startswith('```'):
                in_block = not in_block
                after_blank = False
                continue
            if not in_block:
                continue
            if not line.strip():
                after_blank = True
                continue
            follows_blank, after_blank = after_blank, False
            m = ID_RE.match(line)
            if not m:
                errors.append(f'{tf}:{i} line in fenced block has no ID: {line[:60]}')
                continue
            prefixes.add(m['ctx'])
            base, kind, num, suffix = m['base'], m['ctx'] + '.' + m['kind'], int(m['num']), m['suffix']
            if suffix is not None and follows_blank:
                errors.append(f'{tf}:{i} blank line before sub-line {base}{suffix}')
            if suffix is None:
                if base in seen_base or base in defined:
                    errors.append(f'{tf}:{i} duplicate ID {base}')
                seen_base.add(base)
                defined.add(base)
                prev = seq.get(kind)
                if prev is None:
                    if num not in (0, 1):
                        errors.append(f'{tf}:{i} {kind} starts at {num}')
                elif num != prev + 1:
                    errors.append(f'{tf}:{i} {kind} not sequential: {prev} -> {num}')
                seq[kind] = num
                counts[kind] = counts.get(kind, 0) + 1
            elif base not in seen_base:
                errors.append(f'{tf}:{i} sub-line before base statement: {base}{suffix}')
                continue
            all_lines.append((tf, i, base, suffix, line))
        if len(prefixes) > 1:
            errors.append(f'{tf} uses more than one ID prefix: {", ".join(sorted(prefixes))}')

    for tf, i, base, suffix, line in all_lines:
        for ref in REF_RE.findall(line[len(base):]):
            if ref not in defined:
                errors.append(f'{tf}:{i} cites undefined ID {ref}')

    by_stmt = {}
    for tf, i, base, suffix, line in all_lines:
        parts = by_stmt.setdefault(base, {})
        if suffix is not None and suffix in parts:
            errors.append(f'{tf}:{i} duplicate sub-line {base}{suffix}')
            continue
        parts[suffix] = (tf, i, line)

    signature = {}
    for base, parts in by_stmt.items():
        head = body_of(parts[None][2]).strip()
        pm = PRED_DECL.match(head) or FUNC_DECL.match(head)
        if pm:
            signature.setdefault(pm.group(1), []).append([s.strip() for s in pm.group(2).split('×')])

    # Origin anchors.
    doc_cache = {}
    anchors = []
    anchor_count = 0
    for tf, i, base, suffix, line in all_lines:
        if suffix != '.origin':
            continue
        body = body_of(line)
        if body.count('"') % 2:
            errors.append(f'{tf}:{i} Origin of {base} has an odd number of quotes')
            continue
        path = None
        for tm in ORIGIN_TOKEN.finditer(body):
            if tm.group(2) is not None:
                candidate = tm.group(2).strip('(),;:')
                if PATH_LIKE.search(candidate) or corpus.isfile(candidate):
                    path = candidate
                    if not corpus.isfile(path):
                        errors.append(f'{tf}:{i} Origin path missing: {path}')
                continue
            q = tm.group(1)
            anchor_count += 1
            if not norm(q).strip():
                errors.append(f'{tf}:{i} Origin anchor of {base} is blank')
                continue
            if path is None:
                errors.append(f'{tf}:{i} Origin anchor of {base} without doc path')
                continue
            if not corpus.isfile(path):
                continue
            if path not in doc_cache:
                raw = corpus.read(path)
                settled = norm(TODO_SPAN.sub('\x00', raw)) if path.endswith('.md') else None
                doc_cache[path] = (norm(raw), settled)
            full, settled = doc_cache[path]
            if norm(q) not in full:
                errors.append(f'{tf}:{i} Origin anchor not found in {path}: "{q}"')
                continue
            if settled is not None:
                if norm(q) not in settled:
                    errors.append(f'{tf}:{i} Origin anchor of {base} occurs only in a TODO note of {path}: "{q}"')
                anchors.append((base, path, q))

    # Axioms and transformations: .gloss and .origin with a quoted anchor or method:.
    for base, parts in by_stmt.items():
        if base.split('.')[1][0] not in 'AT':
            continue
        if body_of(parts[None][2]).startswith('none:'):
            continue
        for req in ('.gloss', '.origin'):
            if req not in parts:
                errors.append(f'{base} missing {req}')
        if '.origin' in parts:
            body = body_of(parts['.origin'][2])
            quoted = [tm.group(1) for tm in ORIGIN_TOKEN.finditer(body) if tm.group(1) is not None]
            if not body.startswith('method:') and not any(norm(q).strip() for q in quoted):
                errors.append(f'{base} Origin has no non-blank quoted anchor')

    goals = 0
    for base, parts in by_stmt.items():
        if not base.startswith('prod.G'):
            continue
        goals += 1
        for req in ('.gloss', '.origin', '.omits'):
            if req not in parts:
                errors.append(f'{base} missing {req}')
        if '.origin' in parts:
            o = parts['.origin'][2]
            qs = re.findall(r'"([^"]+)"', o)
            if 'docs/business_use_cases.md' not in o or len(qs) != 1:
                errors.append(f'{base} Origin must quote one anchor in docs/business_use_cases.md')
            else:
                doc = norm(corpus.read('docs/business_use_cases.md'))
                if '- ' + norm(qs[0]) + ' ' not in doc:
                    errors.append(f'{base} Origin anchor is not a full Acceptance Criterion bullet')

    obs_checked = 0
    for base, parts in by_stmt.items():
        if base.split('.')[1][0] != 'O':
            continue
        obs_checked += 1
        missing = [req for req in ('.subject', '.file', '.token', '.check', '.gloss') if req not in parts]
        for req in missing:
            errors.append(f'Observation {base} missing {req}')
        head = parts[None][2]
        tag = re.search(r'\[(ground|∀ code-read)\]', head)
        if not tag:
            errors.append(f'Observation {base} missing basis tag')
        else:
            formula = head[tag.end():].strip()
            if tag.group(1) == 'ground':
                if '∀' in formula:
                    errors.extend(ground_forall_errors(base, formula, signature))
                if '∃' in formula and not re.match(r'M_\w+ ⊨', formula):
                    errors.append(f'Observation {base} [ground] formula contains ∃ outside an M_k ⊨ run fact')
            elif not formula.startswith('∀'):
                errors.append(f'Observation {base} [∀ code-read] formula does not start with ∀')
        if missing:
            continue
        fpath = body_of(parts['.file'][2]).strip()
        if not corpus.isfile(fpath):
            errors.append(f'Observation {base} .file missing: {fpath}')
            continue
        src = corpus.read(fpath)
        token = body_of(parts['.token'][2])
        if not token.strip():
            errors.append(f'Observation {base} .token is empty')
        elif token not in src:
            errors.append(f'Observation {base} .token not in file: {token}')
        subject = body_of(parts['.subject'][2])
        if '#' not in subject:
            errors.append(f'Observation {base} .subject has no #member: {subject}')
        else:
            member = subject.split('#', 1)[1].strip()
            if not member:
                errors.append(f'Observation {base} .subject has an empty member')
            elif not re.search(r'(?<![\w$])' + re.escape(member) + r'(?![\w$])', src):
                errors.append(f'Observation {base} subject member not in file: {member}')
        chk = body_of(parts['.check'][2]).strip()
        if chk.startswith('absence '):
            try:
                rx = re.compile(chk[len('absence '):])
            except re.error as exc:
                errors.append(f'Observation {base} invalid absence regex: {exc}')
                continue
            hits = [ln for ln in src.splitlines() if rx.search(ln)]
            if hits:
                errors.append(f'Observation {base} absence check matched: {hits}')
        elif chk.startswith('test '):
            if chk[5:].count('#') != 1:
                errors.append(f'Observation {base} malformed test check: {chk}')
                continue
            cls, meth = chk[5:].split('#')
            files = resolve_test_class(corpus, cls, module_of(fpath))
            if len(files) != 1:
                errors.append(f'Observation {base} test class {cls} resolves to {len(files)} files')
                continue
            cls = cls.rsplit('.', 1)[-1]
            cls_src = corpus.read(files[0])
            if not re.search(r'\bvoid\s+' + re.escape(meth) + r'\s*\(', cls_src):
                errors.append(f'Observation {base} test method not found: {cls}#{meth}')
            if re.search(r'\babstract\s+class\s+' + re.escape(cls) + r'\b', cls_src):
                named = set()
                for _, _, ln in parts.values():
                    named.update(re.findall(r'\b[A-Z]\w*\b', ln))
                realized = False
                for name in sorted(named):
                    real = corpus.java_index.get(name, [])
                    if len(real) == 1 and re.search(r'\bclass\s+' + re.escape(name) + r'\b[^{]*\bextends\s+'
                                                    + re.escape(cls) + r'\b', corpus.read(real[0])):
                        realized = True
                        break
                if not realized:
                    errors.append(f'Observation {base} names no class that extends abstract {cls}')
        elif chk not in ('code-read', 'config'):
            errors.append(f'Observation {base} unknown .check: {chk}')

    concl_count = 0
    for cf in corpus.conclusions:
        text = corpus.read(cf)
        in_block = False
        after_blank = False
        stmts = {}
        for i, line in enumerate(text.splitlines(), 1):
            if line.startswith('```'):
                in_block = not in_block
                after_blank = False
                continue
            if not in_block:
                continue
            if not line.strip():
                after_blank = True
                continue
            follows_blank, after_blank = after_blank, False
            m = D_RE.match(line)
            if not m:
                errors.append(f'{cf}:{i} line in fenced block has no Conclusion ID: {line[:60]}')
                continue
            base, suffix = m['base'], m['suffix']
            if suffix is not None and follows_blank:
                errors.append(f'{cf}:{i} blank line before sub-line {base}{suffix}')
            if suffix is None:
                if base in stmts:
                    errors.append(f'{cf}:{i} duplicate ID {base}')
                stmts[base] = {}
                concl_count += 1
            elif base not in stmts:
                errors.append(f'{cf}:{i} sub-line before base statement: {base}{suffix}')
                continue
            elif suffix != '.derivation' and suffix in stmts[base]:
                errors.append(f'{cf}:{i} duplicate sub-line {base}{suffix}')
            stmts[base].setdefault(suffix, []).append(line[len(base) + len(suffix or ''):].strip())
            for ref in REF_RE.findall(line):
                if ref not in defined:
                    errors.append(f'{cf}:{i} cites undefined ID {ref}')
            if suffix == '.evidence':
                for cls, meth in TEST_RE.findall(line):
                    files = resolve_test_class(corpus, cls)
                    if len(files) != 1:
                        errors.append(f'{cf}:{i} test class {cls} resolves to {len(files)} files')
                    elif not re.search(r'\bvoid\s+' + re.escape(meth) + r'\s*\(', corpus.read(files[0])):
                        errors.append(f'{cf}:{i} test method not found: {cls}#{meth}')
        for base, parts in stmts.items():
            for req in REQ:
                if req not in parts:
                    errors.append(f'Conclusion {base} missing {req}')
            v = parts.get('.verdict', [''])[0]
            if v not in VERDICTS:
                errors.append(f'Conclusion {base} Verdict not in model: {v}')
            c = parts.get('.conformance', [''])[0]
            if c not in CONFS:
                errors.append(f'Conclusion {base} Conformance not in model: {c}')
            if c == 'REFUTED' and '.core' not in parts:
                errors.append(f'Conclusion {base} REFUTED without .core')
            for core_line in parts.get('.core', []):
                elems = [e.strip() for e in core_line.split(',')]
                for e in elems:
                    if e != 'φ' and not OBS_RE.match(e):
                        errors.append(f'Conclusion {base} .core element {e} is not φ or an Observation')
                if 'φ' not in elems or not any(OBS_RE.match(e) for e in elems):
                    errors.append(f'Conclusion {base} .core needs φ and at least one Observation')
            listed = set()
            for fld in ('.premises', '.delta', '.delta_m', '.evidence'):
                for ln in parts.get(fld, []):
                    listed.update(REF_RE.findall(ln))
            used = set()
            for ln in parts.get('.derivation', []):
                used.update(REF_RE.findall(ln))
            for ref in sorted(used - listed):
                errors.append(f'Conclusion {base} derivation cites {ref} not in premises/delta/delta_m/evidence')
            n = len(parts.get('.derivation', []))
            if not 3 <= n <= 8:
                errors.append(f'Conclusion {base} derivation has {n} lines, expected 3-8')

    stats = dict(counts=counts, anchors=anchor_count, observations=obs_checked, goals=goals, conclusions=concl_count)
    return errors, stats, anchors


def git(root, *args):
    try:
        res = subprocess.run(['git', '-C', root] + list(args), stdout=subprocess.PIPE, stderr=subprocess.PIPE,
                             universal_newlines=True)
    except OSError as exc:
        raise UsageError(f'git unavailable: {exc}')
    if res.returncode != 0:
        raise UsageError(f'git {" ".join(args)} failed: {res.stderr.strip()}')
    return res.stdout


def changed_lines(root, rev, path):
    """Line numbers of `path` (working tree) touched by `git diff -U0 rev`; a pure deletion touches both neighbours."""
    touched = set()
    for m in re.finditer(r'^@@ -\d+(?:,\d+)? \+(\d+)(?:,(\d+))? @@', git(root, 'diff', '-U0', rev, '--', path), re.M):
        start, count = int(m.group(1)), int(m.group(2) or 1)
        touched.update([start, start + 1] if count == 0 else range(start, start + count))
    return touched


def review_lines(corpus, anchors, rev):
    git(corpus.root, 'rev-parse', '--verify', '--quiet', rev + '^{commit}')
    out = []
    seen = set()
    touched_by_doc = {}
    for base, path, q in anchors:
        if path not in touched_by_doc:
            touched_by_doc[path] = changed_lines(corpus.root, rev, path)
        touched = touched_by_doc[path]
        if not touched:
            continue
        raw = corpus.read(path)
        rx = re.compile(r'\s+'.join(re.escape(w) for w in q.split()))
        for occ in rx.finditer(raw):
            start = 0
            for b in SENTENCE_BOUNDARY.finditer(raw, 0, occ.start()):
                start = b.end()
            nb = SENTENCE_BOUNDARY.search(raw, occ.end())
            end = nb.start() if nb else len(raw)
            first = raw.count('\n', 0, start) + 1
            last = raw.count('\n', 0, end) + 1
            if touched.intersection(range(first, last + 1)):
                key = (base, path, first)
                if key not in seen:
                    seen.add(key)
                    out.append(f'REVIEW {base} {path}:{first}')
    return out


def self_test(root):
    """Baseline PASS, then one in-memory mutation per rule; returns a list of failures."""
    failures = []
    base_errors, _, _ = check(Corpus(root))
    if base_errors:
        failures.append(f'baseline: expected PASS, got {len(base_errors)} errors: {base_errors[:3]}')

    def report(name, errors, expected):
        """expected: None (no new error), one error substring, or a tuple of substrings that must all occur."""
        new_errors = [e for e in errors if e not in base_errors]
        wanted = (expected,) if isinstance(expected, str) else (expected or ())
        if expected is None and new_errors:
            failures.append(f'{name}: expected no new error, got {new_errors}')
        elif not all(any(w in e for e in new_errors) for w in wanted):
            failures.append(f'{name}: expected {wanted}, got {new_errors}')
        else:
            print(f'self-test ok: {name}')

    core_t = 'io.eventbob.core/docs/theory.md'
    dw_t = 'io.eventbob.dropwizard/docs/theory.md'
    acc_t = 'io.eventbob.acceptance.parent/io.eventbob.acceptance/docs/theory.md'
    dw_arch = 'io.eventbob.dropwizard/docs/architecture.md'
    dw_a10 = 'EventBobBundle invokes `HandlerLoader.jarLoader`, receives a capability map, registers all entries.'
    cases = [
        # (name, path, line prefix or None for whole text, old, new, expected error substring or None for PASS)
        ('(1) anchor containing ";"', core_t, 'core.T4.origin', '; executed on a virtual thread',
         '; executed on a platform thread', 'Origin anchor not found in'),
        ('(2) anchor only in a TODO note', dw_arch, None, dw_a10, '"TODO: ' + dw_a10 + '"',
         'Origin anchor of dw.A10 occurs only in a TODO note'),
        ('(4) axiom without .gloss', dw_t, 'dw.A2.gloss', 'dw.A2.gloss', 'dw.A2.glosz', 'dw.A2 missing .gloss'),
        ('(5) non-Observation in .core', CONCLUSIONS, 'D4.core', 'φ, core.O1', 'φ, core.O1, core.A1',
         'Conclusion D4 .core element core.A1 is not φ or an Observation'),
        ('(6) realization does not extend the abstract test class', acc_t, 'acc.O1.gloss',
         'DropwizardBootstrapMicrolithAcceptanceTest', 'EventBobTest',
         'Observation acc.O1 names no class that extends abstract BootstrapMicrolithAcceptanceTest'),
        ('(6) realization found without the phrase "realized by"', acc_t, 'acc.O1.gloss', 'realized by',
         'run as', None),
        ('(7) member matches only as a substring', core_t, 'core.O7.subject', '#processEvent', '#processEv',
         'Observation core.O7 subject member not in file: processEv'),
        ('ground formula quantifies over a State variable', dw_t, 'dw.O9  ', 'RouterClosed(s1) ∧',
         '∀s. RouterClosed(s) ∧', 'Observation dw.O9 [ground] formula quantifies over State variable s'),
        ('blank anchor', dw_t, 'dw.A2.origin', '"no handler source may suppress or override it"', '" "',
         ('Origin anchor of dw.A2 is blank', 'dw.A2 Origin has no non-blank quoted anchor')),
        ('sub-line without base statement', dw_t, 'dw.A2.gloss', 'dw.A2.gloss', 'dw.A99.gloss  orphan\ndw.A2.gloss',
         'sub-line before base statement: dw.A99.gloss'),
        ('invalid absence regex', core_t, 'core.O1.check', 'code-read', 'absence (',
         'Observation core.O1 invalid absence regex'),
        ('duplicate sub-line', core_t, 'core.O1.check', 'code-read', 'code-read\ncore.O1.check  code-read',
         'duplicate sub-line core.O1.check'),
        ('empty member', core_t, 'core.O7.subject', '#processEvent', '#',
         'Observation core.O7 .subject has an empty member'),
        ('empty .token', core_t, 'core.O7.token', 'return delegate.handle(event, eventBuilder, dispatcher);', '',
         'Observation core.O7 .token is empty'),
        ('Origin path outside the old doc-path pattern', dw_t, 'dw.A10.origin', 'registers all entries"',
         'registers all entries" io.eventbob.dropwizard/src/main/java/io/eventbob/dropwizard/EventBobBundle.java'
         ' "receives a capability map"',
         'Origin anchor not found in io.eventbob.dropwizard/src/main/java/io/eventbob/dropwizard/EventBobBundle.java'),
        ('theory with two ID prefixes', acc_t, 'acc.A0  ', 'acc.A0', 'zz.A0',
         'uses more than one ID prefix: acc, zz'),
        ('reference with an unknown prefix', CONCLUSIONS, 'D4.premises', 'prod.V48', 'zz.V48',
         'cites undefined ID zz.V48'),
        ('ambiguous simple test-class name', CONCLUSIONS, 'D4.evidence',
         'JarHandlerLoaderTest#loadHandlers_withDuplicateAcrossJars_abortsBeforeAnyCapabilityIsCreated',
         'RemoteHandlerLoaderTest#shouldCreateAdapterForEachRemoteCapability',
         'test class RemoteHandlerLoaderTest resolves to 2 files'),
        ('package-qualified test-class name resolves', CONCLUSIONS, 'D4.evidence',
         'JarHandlerLoaderTest#loadHandlers_withDuplicateAcrossJars_abortsBeforeAnyCapabilityIsCreated',
         'io.eventbob.spring.loader.RemoteHandlerLoaderTest#shouldCreateAdapterForEachRemoteCapability', None),
        ('blank and whitespace-only lines between statements', dw_t, 'dw.A2  ', 'dw.A2', ' \t\n\ndw.A2', None),
        ('Unicode-space-only line between statements', dw_t, 'dw.A2  ', 'dw.A2', ' \ndw.A2', None),
        ('blank line at block start', dw_t, 'dw.I1  ', 'dw.I1', '\ndw.I1', None),
        ('blank line at block end', dw_t, 'dw.I3.origin', 'Integration"', 'Integration"\n', None),
        ('non-ID line in a theory block', dw_t, 'dw.A2  ', 'dw.A2', '---\ndw.A2',
         'line in fenced block has no ID: ---'),
        ('non-ID line in a conclusions block', CONCLUSIONS, 'D4.claim', 'D4.claim', 'stray text\nD4.claim',
         'line in fenced block has no Conclusion ID: stray text'),
        ('blank line between a statement and its sub-line', dw_t, 'dw.A2.gloss', 'dw.A2.gloss', '\ndw.A2.gloss',
         'blank line before sub-line dw.A2.gloss'),
        ('blank line inside a .derivation', CONCLUSIONS, 'D4.derivation  2.', 'D4.derivation', ' \nD4.derivation',
         'blank line before sub-line D4.derivation'),
    ]
    for name, path, prefix, old, new, expected in cases:
        text = Corpus(root).read(path)
        if prefix is None:
            if old not in text:
                failures.append(f'{name}: fixture stale')
                continue
            mutated = text.replace(old, new, 1)
        else:
            lines = text.split('\n')
            idx = [k for k, ln in enumerate(lines) if ln.startswith(prefix)]
            if len(idx) != 1 or old not in lines[idx[0]]:
                failures.append(f'{name}: fixture stale')
                continue
            lines[idx[0]] = lines[idx[0]].replace(old, new, 1)
            mutated = '\n'.join(lines)
        errors, _, _ = check(Corpus(root, {path: mutated}))
        report(name, errors, expected)

    whole = Corpus(root)
    hidden = whole.theories + whole.conclusions
    if not whole.theories or not whole.conclusions:
        failures.append('no theory or conclusions file found: fixture stale')
    else:
        errors, _, _ = check(Corpus(root, hidden=hidden))
        report('no theory or conclusions file found', errors,
               (f'no docs/theory.md found under {root}', f'no {CONCLUSIONS} found under {root}'))
    return failures


def main(argv):
    args = list(argv)
    since = None
    run_self_test = False
    root = None
    while args:
        a = args.pop(0)
        if a == '--since':
            if not args:
                raise UsageError('--since needs REV')
            since = args.pop(0)
        elif a == '--self-test':
            run_self_test = True
        elif a.startswith('-') or root is not None:
            raise UsageError(f'unexpected argument: {a}')
        else:
            root = a
    if root is None:
        root = git(os.getcwd(), 'rev-parse', '--show-toplevel').strip()
    root = os.path.abspath(root)
    if not os.path.isdir(root):
        raise UsageError(f'ROOT is not a directory: {root}')

    if run_self_test:
        failures = self_test(root)
        if failures:
            print(f'SELF-TEST FAIL ({len(failures)})')
            for f in failures:
                print('  ' + f)
            return 1
        print('SELF-TEST PASS')
        return 0

    corpus = Corpus(root)
    errors, stats, anchors = check(corpus)
    reviews = review_lines(corpus, anchors, since) if since else []
    for k in sorted(stats['counts']):
        print(f'{k}: {stats["counts"][k]}')
    print(f'anchors checked: {stats["anchors"]}; observations checked: {stats["observations"]}; '
          f'goals checked: {stats["goals"]}; conclusions checked: {stats["conclusions"]}')
    for r in reviews:
        print(r)
    if errors:
        print(f'FAIL ({len(errors)})')
        for e in errors:
            print('  ' + e)
        return 1
    print('PASS')
    return 0


if __name__ == '__main__':
    try:
        sys.exit(main(sys.argv[1:]))
    except UsageError as exc:
        print(f'usage: check_theory.py [ROOT] [--since REV] [--self-test]\nerror: {exc}', file=sys.stderr)
        sys.exit(2)
