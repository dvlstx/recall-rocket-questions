#!/usr/bin/env node
/* Checks every feed toss-up with the website's own answer checker (copied live out of index.html),
   the same way tools/checker does it for the Android app. Usage: node tools/webcheck.js (from the repository root) */
const fs = require('fs'), path = require('path');
const root = path.join(__dirname, '..');
const html = fs.readFileSync(path.join(root, 'index.html'), 'utf8');
const a = html.indexOf('const GENERIC'), b = html.indexOf('function qrPick(');
if (a < 0 || b < a) { console.log('FAIL could not find the answer checker in index.html'); process.exit(1); }
const qrCheck = new Function('parseNum', html.slice(a, b) + '\nreturn qrCheck;')(s => parseFloat(s));

const item = (it, id, cat) => {
  const raw = String(it.ans || '').trim(), strict = raw[0] === '=', ans = strict ? raw.slice(1).trim() : raw;
  const extra = (it.accept || it.acc || []).map(String).filter(x => x.trim() && x !== ans);
  return { id, cat, ans, strict, acc: [ans, ...extra] };
};
const cats = {};
const built = JSON.parse(fs.readFileSync(path.join(__dirname, 'checker', 'content.json'), 'utf8'));
for (const [cat, list] of Object.entries(built.qr.items)) cats[cat] = list.map((it, i) => item(it, cat + ':' + i, cat));
const index = JSON.parse(fs.readFileSync(path.join(root, 'feed', 'index.json'), 'utf8'));
let fails = 0, n = 0;
const fail = m => { fails++; console.log('FAIL ' + m); };
for (const ref of index.packs) {
  const pack = JSON.parse(fs.readFileSync(path.join(root, 'feed', ref.url), 'utf8'));
  (pack.qr || []).forEach((it, i) => { if (cats[it.cat]) cats[it.cat].push(Object.assign(item(it, 'f:' + ref.id + ':' + i, it.cat), { feed: true })); });
}
for (const list of Object.values(cats)) for (const q of list) {
  if (!q.feed) continue;
  n++;
  for (const s of q.acc) if (!qrCheck(q, s)) fail(`${q.id} (${q.ans}) rejects its own accepted answer '${s}' on the website`);
  for (const o of list) {
    if (o === q) continue;
    if (qrCheck(o, q.ans)) fail(`website would mark '${q.ans}' (${q.id}) right for ${o.id} (${o.ans})`);
    if (!o.feed && qrCheck(q, o.ans)) fail(`website would mark built-in answer '${o.ans}' right for ${q.id} (${q.ans})`);
  }
}
console.log(`${n} feed toss-ups checked on the website's checker. ` + (fails ? fails + ' PROBLEM(S)' : 'ALL CHECKS PASSED'));
process.exit(fails ? 1 : 0);
