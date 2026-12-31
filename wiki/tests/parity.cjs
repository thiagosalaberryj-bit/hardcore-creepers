// Run after Gradle checkCompatibility and node wiki/build.mjs, from the repository root.
const fs = require('node:fs')
const vm = require('node:vm')
const assert = require('node:assert/strict')
const read = file => fs.readFileSync(file, 'utf8')
const source = [read('build/wiki/data.js'), 'const {monsters,curve}=guide',
  read('wiki/src/pages/phenomena.js'), read('wiki/src/stats.js')]
const sim = vm.runInNewContext(source.join('\n') +
  '\n;({attributes,spawnDistribution,monsters,presets:guide.presets})')
let stats = 0, rolls = 0, last, distribution
for (const line of read('build/verification/wiki.tsv').trim().split(/\r?\n/)) {
  const [kind, profile, day, id, ...expected] = line.split('\t')
  const index = sim.presets.findIndex(p => p.id === profile)
  const monster = sim.monsters.find(m => m.id === id)
  assert.ok(index >= 0 && monster, line)
  function near(actual, value) {
    assert.ok(Math.abs(actual - Number(value)) < 1e-8, line + ' expected ' + value + ', got ' + actual)
  }
  if (kind === 'stats') {
    const a = sim.attributes(monster, Number(day), index)
    const values = [a.difficulty, a.hp, a.speed, a.fuse * 20, a.damage, a.basePower]
    assert.equal(values.length, expected.length)
    values.forEach((v, i) => near(v, expected[i]))
    stats++
  } else {
    assert.equal(kind, 'spawn')
    const [biome, thunder, weight] = expected
    const key = [index, day, biome, thunder].join('/')
    if (last !== key) {
      distribution = sim.spawnDistribution(Number(day), biome, thunder === 'true', index)
      last = key
      rolls++
    }
    near(distribution.get(id) ?? 0, weight)
  }
}
assert.equal(rolls, 4 * 150 * 4 * 2)
assert.equal(stats, sim.presets.length * sim.monsters.reduce((n, m) => n + 151 - m.day, 0))
console.log('Wiki vs JVM:', stats, 'attribute sets and', rolls, 'spawn distributions OK')
