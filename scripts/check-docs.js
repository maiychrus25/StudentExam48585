const fs = require('node:fs');
const path = require('node:path');
const assert = require('node:assert/strict');

const root = path.resolve(__dirname, '..');
for (const name of ['AGENTS.md', 'DESIGN.md', 'README.md', 'SYSTEM_DOCUMENTATION.md', 'docs/LEARNING_GUIDE.md', 'docs/reference/exam44858.jpg']) {
  assert.ok(fs.existsSync(path.join(root, name)), `Missing ${name}`);
}

const docs = fs.readFileSync(path.join(root, 'SYSTEM_DOCUMENTATION.md'), 'utf8');
const build = fs.readFileSync(path.join(root, 'app/build.gradle.kts'), 'utf8');
const version = build.match(/versionName\s*=\s*"([^"]+)"/)[1];

assert.ok(docs.includes(`Phiên bản: ${version}`), 'Update documented version');
assert.ok(docs.includes('<!-- docs-check: exam44858-2026-12-01 -->'), 'Missing behavior marker');
console.log(`docs-check passed: exam 44858, version ${version}`);
