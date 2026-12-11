#!/usr/bin/env node
'use strict';
/*
 * ttt/npm/ttt_js.js — TTT (Topology / Traversal / Trigger) analyzer for JavaScript, using the
 * Jelly static analyzer (@cs-au-dk/jelly) as the call-graph backend instead of @persper/js-callgraph.
 *
 * Same TTT model and output format as ttt/npm/ttt_js.js, but the call graph comes from Jelly's
 * points-to-based analysis (JAM/TAPIR/ACG + approximate interpretation), which is generally more
 * precise/complete than the ACG re-implementation in js-callgraph.
 *
 * Pipeline:
 *   1. Jelly  : run `jelly -b <pkgRoot> --ignore-dependencies -j cg.json <entry>` -> a call graph in
 *               JSON (functions keyed by SOURCE LOCATION, fun2fun caller->callee edges, incl. self
 *               edges = recursion).
 *   2. @babel : parse the exact files Jelly analyzed -> map each Jelly function location back to a
 *               NAME (Jelly emits locations, not names), plus the annotation-free "heap-descent"
 *               check that confirms a Traversal and infers the composite (Topology).
 *   3. graph  : Tarjan SCC + self-edges over fun2fun -> recursion; BFS from the public entry
 *               function(s) -> Trigger reachability.
 *
 * Output matches ttt/npm/ttt_js.js: a human-readable report on stdout and (optionally) findings.json.
 *
 * Usage:
 *   node ttt_js.js --package <dir> [--entry-func <name> ...] [--emit-json <out>] [--basedir <dir>]
 *                  [--max-files <n>] [--jelly-timeout <ms>] [--node-mb <mb>]
 */
const fs = require('fs');
const path = require('path');
const os = require('os');
const { execFileSync } = require('child_process');
const parser = require('@babel/parser');
const traverse = require('@babel/traverse').default;

// ----------------------------------------------------------------------------- args
function parseArgs(argv) {
  const a = { package: null, entryFuncs: [], emitJson: null, basedir: null,
              maxFiles: 4000, jellyTimeout: 300000, nodeMb: 8192 };
  for (let i = 2; i < argv.length; i++) {
    const k = argv[i];
    if (k === '--package') a.package = argv[++i];
    else if (k === '--entry-func') a.entryFuncs.push(argv[++i]);
    else if (k === '--emit-json') a.emitJson = argv[++i];
    else if (k === '--basedir') a.basedir = argv[++i];
    else if (k === '--max-files') a.maxFiles = parseInt(argv[++i], 10);
    else if (k === '--jelly-timeout') a.jellyTimeout = parseInt(argv[++i], 10);
    else if (k === '--node-mb') a.nodeMb = parseInt(argv[++i], 10);
  }
  if (!a.package) { console.error('error: --package <dir> is required'); process.exit(2); }
  return a;
}

// ----------------------------------------------------------------------------- Jelly call graph
function findPkgRoot(start) {
  let d = path.resolve(start);
  for (;;) {
    if (fs.existsSync(path.join(d, 'package.json'))) return d;
    const up = path.dirname(d);
    if (up === d) return path.resolve(start);   // no package.json found — fall back
    d = up;
  }
}

function runJelly(pkgRoot, entry, args) {
  const bin = path.join(__dirname, 'node_modules', '.bin', 'jelly');
  const out = path.join(os.tmpdir(), `ttt-jelly-cg-${process.pid}.json`);
  try {
    execFileSync(bin, ['-b', pkgRoot, '--ignore-dependencies', '-j', out, entry], {
      stdio: ['ignore', 'ignore', 'ignore'],
      timeout: args.jellyTimeout,
      env: { ...process.env, NODE_OPTIONS: `--max-old-space-size=${args.nodeMb}` },
    });
  } catch (e) { /* jelly may exit non-zero (timeout / partial) but still write the CG */ }
  let cg = null;
  try { cg = JSON.parse(fs.readFileSync(out, 'utf8')); } catch { cg = null; }
  try { fs.unlinkSync(out); } catch {}
  return cg;
}

// Build {adj, nodes} keyed by `name@basename` (synthetic `#<id>@basename` for unnamed functions), by
// mapping each Jelly function location back to a babel-recovered name.
function jellyCallGraph(cg, pkgRoot, locIndexByFile) {
  const adj = new Map(), nodes = new Set();
  if (!cg || !cg.functions || !cg.fun2fun) return { adj, nodes, idOf: () => null };

  const base = cg.files.map(f => path.basename(f));                 // fileIdx -> basename
  const idOf = new Map();                                           // jelly funcId -> node id
  for (const [fid, loc] of Object.entries(cg.functions)) {
    // location: "fileIdx:startLine:startCol:endLine:endCol"
    const [fi, sl, sc] = loc.split(':').map(Number);
    const cands = (locIndexByFile.get(fi) || {})[sl] || [];        // babel funcs on that file+line
    let name = null;
    if (cands.length === 1) name = cands[0].name;
    else if (cands.length > 1) {                                   // disambiguate by nearest column
      let best = cands[0], bd = Math.abs((cands[0].col + 1) - sc);
      for (const c of cands.slice(1)) { const d = Math.abs((c.col + 1) - sc); if (d < bd) { bd = d; best = c; } }
      name = best.name;
    }
    idOf.set(Number(fid), name ? `${name}@${base[fi]}` : `#${fid}@${base[fi] || '?'}`);
  }
  for (const [a, b] of cg.fun2fun) {
    const s = idOf.get(a), t = idOf.get(b);
    if (!s || !t) continue;
    nodes.add(s); nodes.add(t);
    if (!adj.has(s)) adj.set(s, new Set());
    adj.get(s).add(t);
  }
  return { adj, nodes, idOf };
}

// ----------------------------------------------------------------------------- recursion (Tarjan SCC + self-edges)
function recursion(adj, nodes) {
  const index = new Map(), low = new Map(), onStack = new Set(), stack = [];
  const sccId = new Map(), sccSize = new Map();
  let idx = 0, nid = 0;
  const succ = (n) => [...(adj.get(n) || [])];
  for (const root of nodes) {
    if (index.has(root)) continue;
    const work = [[root, succ(root)[Symbol.iterator]()]];
    index.set(root, idx); low.set(root, idx); idx++; stack.push(root); onStack.add(root);
    while (work.length) {
      const [v, it] = work[work.length - 1];
      let descended = false, step = it.next();
      while (!step.done) {
        const w = step.value;
        if (!index.has(w)) {
          index.set(w, idx); low.set(w, idx); idx++; stack.push(w); onStack.add(w);
          work.push([w, succ(w)[Symbol.iterator]()]); descended = true; break;
        } else if (onStack.has(w)) { low.set(v, Math.min(low.get(v), index.get(w))); }
        step = it.next();
      }
      if (descended) continue;
      if (low.get(v) === index.get(v)) {
        const comp = nid++; let size = 0, w;
        do { w = stack.pop(); onStack.delete(w); sccId.set(w, comp); size++; } while (w !== v);
        sccSize.set(comp, size);
      }
      work.pop();
      if (work.length) { const p = work[work.length - 1][0]; low.set(p, Math.min(low.get(p), low.get(v))); }
    }
  }
  const selfRec = new Set();
  for (const [n, outs] of adj) if (outs.has(n)) selfRec.add(n);
  const isRec = (n) => selfRec.has(n) || (sccId.has(n) && sccSize.get(sccId.get(n)) > 1);
  return { isRec };
}

function pathFrom(adj, entry, target) {
  if (entry === target) return [entry];
  const parent = new Map([[entry, null]]); const q = [entry];
  while (q.length) {
    const m = q.shift();
    for (const t of (adj.get(m) || [])) {
      if (!parent.has(t)) {
        parent.set(t, m);
        if (t === target) { const p = [t]; while (parent.get(p[p.length - 1]) !== null) p.push(parent.get(p[p.length - 1])); return p.reverse(); }
        q.push(t);
      }
    }
  }
  return null;
}

// ----------------------------------------------------------------------------- babel: functions + heap-descent
// Returns { funcs, locIndexByFile } where locIndexByFile: Map(fileIdx -> {line -> [{name,cls,col}]}).
function collectFunctions(fileAbs) {
  const funcs = [];
  const locIndexByFile = new Map();
  fileAbs.forEach((file, fi) => {
    let code; try { code = fs.readFileSync(file, 'utf8'); } catch { return; }
    let ast;
    try {
      ast = parser.parse(code, {
        sourceType: 'unambiguous', errorRecovery: true,
        plugins: ['classProperties', 'classPrivateProperties', 'classPrivateMethods', 'optionalChaining', 'nullishCoalescingOperator',
                  ...(/\.ts$/.test(file) ? ['typescript'] : ['jsx'])],
      });
    } catch { return; }
    const base = path.basename(file);
    const byLine = {};
    locIndexByFile.set(fi, byLine);
    const record = (name, cls, node, params) => {
      const line = node.loc ? node.loc.start.line : 0;
      const col = node.loc ? node.loc.start.column : 0;
      funcs.push({ name, file: base, fileIdx: fi, line, col, cls, params, node });
      (byLine[line] = byLine[line] || []).push({ name, cls, col });
    };
    traverse(ast, {
      'FunctionDeclaration|ClassMethod|ClassPrivateMethod|ObjectMethod'(p) {
        const node = p.node;
        let name = null;
        if (node.type === 'FunctionDeclaration') name = node.id && node.id.name;
        else name = node.key && (node.key.name || node.key.value);
        if (!name) return;
        let cls = null;
        const clsPath = p.findParent(pp => pp.isClassDeclaration() || pp.isClassExpression());
        if (clsPath && clsPath.node.id) cls = clsPath.node.id.name;
        const params = (node.params || []).map(pr => (pr.type === 'Identifier' ? pr.name : null)).filter(Boolean);
        record(name, cls, node, params);
      },
      // named function expressions / arrows assigned to a variable: `var walk = function(...) {}` / `=> {}`
      VariableDeclarator(p) {
        const init = p.node.init;
        if (init && (init.type === 'FunctionExpression' || init.type === 'ArrowFunctionExpression')
            && p.node.id && p.node.id.type === 'Identifier') {
          const params = (init.params || []).map(pr => (pr.type === 'Identifier' ? pr.name : null)).filter(Boolean);
          record(p.node.id.name, null, init, params);
        }
      },
    });
  });
  return { funcs, locIndexByFile };
}

function flowConfirmed(fn, recNames) {
  const tainted = new Set(fn.params);
  let confirmed = false;
  const derives = (node) => {
    if (!node) return false;
    if (node.type === 'Identifier') return tainted.has(node.name);
    if (node.type === 'ThisExpression') return true;
    if (node.type === 'MemberExpression') return derives(node.object);
    if (node.type === 'CallExpression') return derives(node.callee);
    if (node.type === 'OptionalMemberExpression') return derives(node.object);
    return false;
  };
  let changed = true, guard = 0;
  while (changed && guard++ < 5) {
    changed = false;
    traverse(fn.node, {
      noScope: true,
      ForOfStatement(p) {
        if (derives(p.node.right) && p.node.left) {
          const decl = p.node.left.declarations ? p.node.left.declarations[0] : null;
          const id = decl ? decl.id : p.node.left;
          if (id && id.type === 'Identifier' && !tainted.has(id.name)) { tainted.add(id.name); changed = true; }
        }
      },
      VariableDeclarator(p) {
        if (p.node.id.type === 'Identifier' && p.node.init && derives(p.node.init) && !tainted.has(p.node.id.name)) {
          tainted.add(p.node.id.name); changed = true;
        }
      },
    });
  }
  traverse(fn.node, {
    noScope: true,
    CallExpression(p) {
      const callee = p.node.callee;
      const calleeName = callee.type === 'MemberExpression' ? (callee.property && callee.property.name)
                        : (callee.type === 'Identifier' ? callee.name : null);
      if (!calleeName || !recNames.has(calleeName)) return;
      if (callee.type === 'MemberExpression' && derives(callee.object) && callee.object.type !== 'ThisExpression') confirmed = true;
      for (const arg of p.node.arguments) if (derives(arg)) confirmed = true;
    },
  });
  return confirmed;
}

const HELPER_NOISE = new Set([
  '_typeof', 'toPrimitive', 'toPropertyKey', '_defineProperty', '_classCallCheck', '_createClass',
  '_inherits', '_possibleConstructorReturn', '_getPrototypeOf', '_setPrototypeOf', '_createSuper',
  '_isNativeReflectConstruct', '_superPropBase', '_get', '_set', '_extends', '_objectSpread',
  '_objectSpread2', 'ownKeys', '_arrayLikeToArray', '_unsupportedIterableToArray', '_toPropertyKey',
  '_createForOfIteratorHelper', '_slicedToArray', '_toConsumableArray', '_arrayWithHoles',
  '_iterableToArray', '_nonIterableSpread', '_nonIterableRest', '_defineProperties', 'constructor',
  '_regeneratorRuntime', 'asyncGeneratorStep', '_asyncToGenerator', '_wrapNativeSuper', '_construct',
]);

// ----------------------------------------------------------------------------- report
function render(target, composites, traversals, triggered, ms) {
  const L = [];
  L.push('==================================================================');
  L.push(`TTT analysis report (Jelly backend): ${target}`);
  L.push(`time: ${(ms / 1000).toFixed(1)} s`);
  L.push('==================================================================\n');
  L.push(`TOPOLOGY  — composites (self-referential many-to-many types)  [${composites.length}]`);
  for (const c of composites) L.push(`  ${c.container} -> ${c.component} [${c.kind}] (${c.field})   [inferred]`);
  L.push(`\nTRAVERSAL — recursive methods over a composite (flow-confirmed)  [${traversals.length}]`);
  for (const t of traversals) L.push(`  ${t.method}   (component ${t.componentType}) [${t.flowConfirmed ? 'confirmed' : 'unconfirmed'}]`);
  L.push(`\nTRIGGER   — traversals reachable from the entry point  [${triggered.length}]`);
  for (const g of triggered) {
    L.push(`  ${g.method}   <- entry ${g.entryPoint}`);
    if (g.path && g.path.length) L.push('      path: ' + g.path.map(x => x.split('@')[0]).join(' -> '));
  }
  L.push('');
  return L.join('\n');
}

// ----------------------------------------------------------------------------- main
function main() {
  const args = parseArgs(process.argv);
  const root = path.resolve(args.package);
  const pkgRoot = args.basedir ? path.resolve(args.basedir) : findPkgRoot(root);
  const target = path.basename(root.replace(/\/$/, ''));
  const t0 = Date.now();

  // 1) Jelly call graph over the package (entry = the given dir; Jelly expands it, basedir bounds it)
  const cg = runJelly(pkgRoot, root, args);
  if (!cg) { console.error('error: Jelly produced no call graph (see stderr / timeout).'); process.exit(3); }
  const fileAbs = cg.files.map(f => path.resolve(pkgRoot, f));

  // 2) babel over exactly those files -> names + locations + heap-descent inputs
  const { funcs, locIndexByFile } = collectFunctions(fileAbs);

  // 3) build the name-keyed graph from Jelly's fun2fun and detect recursion
  const { adj, nodes } = jellyCallGraph(cg, pkgRoot, locIndexByFile);
  const { isRec } = recursion(adj, nodes);
  const recNames = new Set();
  for (const n of nodes) if (isRec(n) && !n.startsWith('#')) recNames.add(n.split('@')[0]);

  // topology + traversals: recursive named functions that descend into this/param structure
  const traversals = [], composites = [], seenComp = new Set();
  for (const fn of funcs) {
    if (HELPER_NOISE.has(fn.name)) continue;
    const nid = `${fn.name}@${fn.file}`;
    if (!isRec(nid)) continue;
    const method = fn.cls ? `${fn.cls}.${fn.name}` : fn.name;
    if (!flowConfirmed(fn, recNames)) continue;
    const comp = fn.cls || fn.name;
    if (traversals.some(t => t.key === nid)) continue;
    traversals.push({ method, key: nid, componentType: comp, flowConfirmed: true });
    if (!seenComp.has(comp)) {
      seenComp.add(comp);
      composites.push({ container: comp, component: comp, intermediate: null,
                        field: '(inferred: recursive self/param descent)', kind: 'INFERRED' });
    }
  }

  // triggers: reachable from the public entry function(s)
  const entryNames = args.entryFuncs.length ? args.entryFuncs : [...recNames];
  const entryIds = [...nodes].filter(n => entryNames.includes(n.split('@')[0]));
  const triggered = [];
  for (const t of traversals) {
    for (const e of entryIds) {
      const p = pathFrom(adj, e, t.key);
      if (p) { triggered.push({ method: t.method, entryPoint: e.split('@')[0], path: p }); break; }
    }
  }

  const ms = Date.now() - t0;
  process.stdout.write(render(target, composites, traversals, triggered, ms) + '\n');
  process.stdout.write(`${target.padEnd(24)} time=${(ms / 1000).toFixed(1)}s  ` +
    `jelly_functions=${Object.keys(cg.functions).length}  edges=${cg.fun2fun.length}  ` +
    `topology=${composites.length}  traversals=${traversals.length}  triggered=${triggered.length}\n`);
  if (args.emitJson) {
    fs.writeFileSync(args.emitJson, JSON.stringify({
      target, backend: 'jelly', jellyVersion: (cg.time ? undefined : undefined),
      analysisMillis: ms,
      jelly: { functions: Object.keys(cg.functions).length, funEdges: cg.fun2fun.length, files: cg.files.length },
      composites,
      traversals: traversals.map(t => ({ method: t.method, componentType: t.componentType, flowConfirmed: t.flowConfirmed })),
      triggeredTraversals: triggered.map(g => ({ method: g.method, entryPoint: g.entryPoint, callPathLength: g.path ? g.path.length : 0 })),
    }, null, 2));
    process.stdout.write(`wrote findings JSON to ${args.emitJson}\n`);
  }
  process.exit(triggered.length ? 1 : 0);
}

main();
