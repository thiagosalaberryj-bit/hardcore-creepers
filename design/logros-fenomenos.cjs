// Original 16 × 16 bestiary sprites. Run node design/logros-fenomenos.cjs from the repo root.
const fs = require('node:fs')
const z = require('node:zlib')
const assets = 'src/main/resources/assets/hc5core'
const palette = {
  k: '20142b', w: 'ffffff', s: '3b3a54', a: '727b98', l: 'c2c9dd',
  b: '12305b', d: '264188', c: '2db8e8', t: '66eaff', i: 'd8fcff',
  o: '96461e', g: 'f6a326', y: 'ffe966', h: 'fff1cd', r: 'f53336',
  f: '145436', e: '369237', n: '76cc32', m: 'd1ff70',
  u: '34235e', p: '7244bb', v: 'b684fc', j: 'ed9cff', x: 'eadcff',
  V: 'c76bfb', J: 'ed85ff', Z: '9c40d0', P: '48187d', z: '351354', D: '080617',
  E: 'ff233b', R: '90243e', T: 'ffdf95', H: 'fc7432', Y: 'ffa62b',
  N: '252442', B: '333560', Q: '8cf6fb', C: '2475d0'
}
function uint(value) {
  const out = Buffer.alloc(4)
  out.writeUInt32BE(value)
  return out
}
function chunk(name, data) {
  const bytes = Buffer.concat([Buffer.from(name), data])
  return Buffer.concat([uint(data.length), bytes, uint(z.crc32(bytes))])
}
function sprite(id, art) {
  if (process.argv.length > 2 && !process.argv.slice(2).includes(String(id))) return
  const rows = art.trim().split('\n')
  if (rows.length !== 16) throw Error('Height: ' + id)
  const pixels = Buffer.alloc(65 * 16)
  rows.forEach((row, y) => {
    if (row.length !== 16) throw Error(id + ' row ' + y + ': ' + row)
    Array.from(row).forEach((pixel, x) => {
      if (pixel === '.') return
      if (!palette[pixel]) throw Error('Unknown color ' + pixel)
      pixels.writeUInt32BE(parseInt(palette[pixel] + 'ff', 16), 65 * y + 1 + 4 * x)
    })
  })
  const header = Buffer.concat([uint(16), uint(16), Buffer.from([8, 6, 0, 0, 0])])
  fs.writeFileSync(`${assets}/textures/item/goals/${id}.png`, Buffer.concat([
    Buffer.from('89504e470d0a1a0a', 'hex'), chunk('IHDR', header),
    chunk('IDAT', z.deflateSync(pixels)), chunk('IEND', Buffer.alloc(0))
  ]))
}

// Sandstorm
sprite(44, `
................
....kkkkkkkk....
..kkyhhhhyygkk..
.kyyggggggggogk.
.kygookkkkoogyk.
.kgyyyhhhhhyggk.
..kooggggoookk..
...kkkkkyyyyk.g.
..g.khyyggokk...
....kggookk..y..
.y...kkyyygk....
...g.khygok.....
.....kgokk...g..
....kygk..g.....
....kkk.........
................`)

// Forest of Shadows
sprite(45, `
......kkkk......
....kkmmnnkk....
...kmnnneeeek...
..kneeeeennefk..
.kkfnnneeeeffkk.
.kneeeffeefefek.
keeffkffeffkfffk
kffkkokfffkookfk
.kkfkkokfkokfkk.
...kkkkoookkkk..
......kgook.....
......kgook.....
.....kogoook....
....kooffoook...
...kkkffffkkk...
................`)

// Toxic Mist
sprite(46, `
..........kk....
.......kkkVk....
......kJvvk..k..
...kkkJvpk..kvk.
..kJjVZPpkkkZpk.
.kJvpPPppppPpZkk
.kVPPzzzzzzzPPZk
kvPzDDDDDDDDDzpk
kPzDEErDDrEEDzzk
kzzDDREDDERDDzpk
.kPzDDDDDDDzPPk.
.kvpPzzzzzPPPpk.
..kpzzppPPzkkk..
...kkkzppzk..kk.
......kkkk......
................`)

// Visitors
sprite(47, `
.....kkkkkk.....
...kkTyyyyTkk...
..kThhhhhhhhTk..
.kThhhhkkhhhhTk.
.kThhhkHHkhhhTk.
kTyyykyRRykyyyTk
kYyykyRRRRykyyYk
kYYkyRRooRRykYYk
kYkyRRokkoRRykYk
kkyRRooTTooRRykk
.kkggggggggggkk.
..kooooyyooook..
..koyykhhkyyok..
..kohhkyykhhok..
..koookggkoook..
..kkkkkkkkkkkk..`)

// Deep Darkness
sprite(48, `
................
....kkkkkkkk....
..kkllaaaaaakk..
.klaasssssssask.
.kaasskksskkssk.
kaaskskDkskDkssk
kaskDskDkkkDkbsk
kaskDkkDDkDDDksk
ksbkDkDDDDDDDkbk
kskDDtDDDDDDDkbk
kbkDtwcDDDDDDDbk
kbkDDgDDccccDDbk
kkkDDokctibbbkkk
.....kbcttck....
....kcttckk.....
....kkkkk.......`)

// The Eternal Storm
sprite(49, `
................
.......kkkkk....
.....kkiaaask...
....klaassBBkkk.
...klassBBBsllak
..klaasbbBBasssk
..kssbbbbbbbbbk.
...kkkkkkQQkkk..
....tc..cC...tc.
...tc..cC...tc..
..c...tCCC.c....
.d......Cd....c.
....tc.Cd...tc..
...tc.d....tc...
..d.......d.....
................`)

// The Event Horizon · the far arch rises behind the circular shadow.
sprite(50, `
................
................
......kkkk......
.....kvxxvk.....
....kxvppvxkk...
...kvxDDDDvxvkk.
..kvxDDDDDDvxwxk
.kvxvDDDDDxwxvk.
kvppxDxxwwxvkk..
kxwwwwvvDDDvk...
.kkvvxDDDDxpk...
...kkvxxxxpk....
.....kppppk.....
......kkkk......
................
................`)

// Midair shot
sprite(53, `
.....kk.........
....kkygk.......
...kk.kygk......
...k...kygk.....
..k.....kgk.....
.k......kgkk....
k.......kgkik...
ktckkkkkkkkiik..
kiwwwwwwwwwwwitk
ktckkkkkkkkiik..
k.......kgkik...
.k......kgkk....
..k....kygk.....
...k..kygk......
....kkygk.......
.....kk.........`)

// Soul Thread
sprite(54, `
...kk...........
..khyk..........
...kgkkkkk..kk..
...kgkiittkkitk.
...kgktwwiitttk.
...kgkitttccctk.
...kgkccckkkcck.
...kgkkkk...kk..
...kgk..........
...kgk....t.....
...kgk...twt....
..kkgkk...tkk...
.kttittkkkktck..
ktcbkctttttck...
.kk..kkcccck....
.......kkkk.....`)

// Three in one shot
sprite(55, `
.......kk.......
......kyyk......
.....kyhhyk.....
kkkk.kkyykk.kkkk
kyygk.kttk.kgyyk
kyhgk.kttk.kghyk
kggttkkttkkttggk
.kktiikttkiitkk.
...kttttttttk...
....kittitik....
.....kittik.....
......kitk......
......kttk......
......kcck......
.......kk.......
................`)

// Eye of the whirlwind
sprite(58, `
................
...........k....
.........kkrk...
.....kkkkryrk...
...kkgyyyyggkk..
..kgyggkkggyggk.
.krokhwkkkykggk.
krgkywwkkkgkygok
kgokykkkkkgkgygk
.kggkykkkkgyygk.
..kggygkkgyygk..
...kkggyyggkk...
...krgrkkkk.....
...krkk.........
....k...........
................`)

// Borrowed light
sprite(59, `
......kkkk......
.....kgkkgk.....
.....kgkkgk.....
....kkoyyokk....
...khyyyyyygk...
..kgggooooggok..
.kokkkkkkkkkkok.
.kgkccciiccckgk.
.kgkctiwwitckgk.
.kgkiwwwwwwikgk.
.kgkctiwwitckgk.
.kgkccciiccckgk.
.kokkkkkkkkkkok.
..khyyyyyyggok..
...kgggoooook...
....kkkkkkkk....`)

// Collapse · cloud banks crossing a cyan orbit with a fork of lightning.
sprite(52, `
................
.............t..
......kkkk..tit.
....kkctitkk.t..
...kctiwwitckkk.
...ktwDDDDitCCdk
..kCiDDDDDitwibk
.ktitDDDDtiwCdk.
kctitDtiwwtCkk..
ktwwwwtcDDitk...
kCCddtiDDwitk...
.kbbdCciitCk....
..kiikdCCdk.....
..it..kkkk......
..t.............
................`)

// Make way · boot and radiating shock
sprite(56, `
.....kkkkkk.....
.....kitcck.....
.....ktcCCk.....
.....ktcbCkkk...
.....ktdCCcitk..
.....kCCbCCCCk..
..y..kbbbbbbbk..
k..g..kkkkkkk..k
sk..y..h.w..g.ks
alk..gywwwyg.kla
kskkyhwwwwwhykak
..ghyygggggyyhg.
.gokkskk.kkkskog
..kslk..k..klsk.
...kk..klk..kk..
........k.......`)

// End Chronicler · copper frame, split moon, wax seal.
sprite(57, `
................
.kkkkkkkkkkkkkk.
khTTTTTTTTTTTTgk
kTkggggggggggkYk
kTgNNNhhNhNNNgok
kTgNNhhhNhhNNgok
kTgNNhhNhhhNNgok
kTgNNNhNhhNNNgok
kTgNNNNNNNNNNgok
kTgTTTTTTTTTTgok
kTgNNNNrrNNNNgok
kTkooogrrgoookok
kYooooRrrRoooook
.kkkkkRkkRkkkkk.
.....kRkkRk.....
................`)

// The certificate is also its own reading panel. Leave the centre clear
// for the player's signature and the actual, variable number of victories.
function certificate() {
  const pixels = Buffer.alloc(513 * 128)
  const copper = [0x231422, 0xf9b574, 0xb76242, 0x733334, 0xe18a58, 0x401e2b, 0x1b1425, 0x99503a]
  function paint(x, y, colour) {
    pixels.writeUInt32BE(colour * 256 + 255, y * 513 + 1 + x * 4)
  }
  for (let y = 0; y < 128; y++) for (let x = 0; x < 128; x++) {
    const u = Math.min(x, 127-x), v = Math.min(y, 127-y), edge = Math.min(u,v)
    const grain = (x*49 + y*21 + (x*y%79)*5) % 7
    const glow = Math.round(8 * Math.min(1, Math.max(0, (edge-8)/24)))
    let colour = 0x241828 + (grain + glow)*0x010101
    if (edge < copper.length) colour = copper[edge]
    if (edge === 2 && (x+y)%19 < 4) colour = 0xd67749
    if (u+v < 19 && edge >= 4) colour = copper[(u+v)%4 + 1]
    const stud = Math.abs(7-u) + Math.abs(7-v)
    if (stud <= 4) colour = [0xfff2b4,0xfac372,0xcb7343,0x9f4c33,0x492334][stud]
    if (edge === 10 && u+v > 22) colour = 0x74413a
    if (edge === 11 && (x+y)%16 === 0) colour = 0xe48556
    const dx = x-64, dy = y-107, d = Math.round(Math.hypot(dx,dy))
    if (d <= 11) colour = d === 11 ? 0x351522 : d === 10 ? 0xfcac67 : d === 9 ? 0x862639 : 0xb53c39
    if (d <= 7 && Math.abs(dx + Math.floor(dy/4) - (dy < 0 ? 1 : -1)) > 1)
      colour = dx < 0 ? 0xffdb89 : 0xfff0bf
    paint(x, y, colour)
  }
  const header = Buffer.concat([uint(128), uint(128), Buffer.from([8, 6, 0, 0, 0])])
  fs.writeFileSync(`${assets}/textures/block/chronicler_certificate.png`, Buffer.concat([
    Buffer.from('89504e470d0a1a0a', 'hex'), chunk('IHDR', header),
    chunk('IDAT', z.deflateSync(pixels)), chunk('IEND', Buffer.alloc(0))
  ]))
}
if (process.argv.length === 2) certificate()

// Offbeat · same pressing as Punto de fuga, with an electric sky label.
const record = {x:'k', N:'N', m:'a', L:'t', G:'c', E:'C'}
sprite(60, require('./vinilo.cjs').map(row => row.replace(/[^.]/g,key=>record[key])).join('\n'))

// Minecraft advancement tab only. The category list in the book is text only.
sprite(100, `
................
......kkkk......
....kkhhyykk....
...khyygggogk...
..khyggokkogok..
..kyggokdbkkok..
.khygokdbbbkuk..
.kygokdbbtbbuuk.
.kggkdbbtwtbuuk.
.kokdbbbbtbbuuk.
..kkbbbtbbbbpk..
..kvbbbbbduupk..
...kpvuuppvpk...
....kkvvvpkk....
......kkkk......
................`)
