// Generate the Corruptor's pixel art from the repository root with Node 22.
const fs = require('node:fs'), z = require('node:zlib')
const word = x => { const b = Buffer.alloc(4); b.writeUInt32BE(x); return b }
function chunk(type, data) {
  const bytes = Buffer.concat([Buffer.from(type), data])
  return Buffer.concat([word(data.length), bytes, word(z.crc32(bytes))])
}
// The renderer supplies the purple tint, motion and final fade.
// Leave the centers solid and use only broad patches of light and shadow.
const tones = { s: 0x8f8f8fff, m: 0xa7a7a7ff, h: 0xbfbfbfff }
const puffs = [
  [
    '............',
    '....hhh.....',
    '...hhmmmm...',
    '...hmmmmhh..',
    '.hhmmmmmmmh.',
    '.hmmmmmmmm..',
    '.mmmmmmmmm..',
    '..mmmmmmms..',
    '..ssmmmmss..',
    '....smms....',
    '....sss.....',
    '............',
  ],
  [
    '............',
    '......hh....',
    '.....hhmm...',
    '..hhhmmmm...',
    '.hhmmmmmmhh.',
    '.hmmmmmmmmh.',
    '..mmmmmmmmm.',
    '..smmmmmmm..',
    '...smmmmss..',
    '...ssmmms...',
    '.....sss....',
    '............',
  ],
  [
    '............',
    '....hhhh....',
    '...hhmmmhh..',
    '...hmmmmmh..',
    '..hmmmmmmm..',
    '.hhmmmmmm...',
    '.mmmmmmmmm..',
    '..mmmmmmsms.',
    '..ssmmsssss.',
    '...sms..ss..',
    '...ss.......',
    '............',
  ],
  [
    '............',
    '.....hhh....',
    '..hhhmmmh...',
    '..hhmmmmm...',
    '.hmmmmmmmh..',
    '.mmmmmmmmm..',
    '..mmmmmmmm..',
    '..smmmmmmss.',
    '...smmmmms..',
    '....ssmss...',
    '......ss....',
    '............',
  ],
  [
    '............',
    '...hh.......',
    '..hhmm.hhh..',
    '..hmmmmmhh..',
    '..mmmmmmmm..',
    '.hmmmmmmmm..',
    '.mmmmmmmmms.',
    '.ssmmmmmmss.',
    '...smmmmss..',
    '...ssmms....',
    '.....ss.....',
    '............',
  ],
  [
    '............',
    '.....hhh....',
    '....hhmmh...',
    '...hhmmmhh..',
    '..hmmmmmmmh.',
    '..mmmmmmmmm.',
    '..mmmmmmms..',
    '.smmmmmmms..',
    '.ssmmmmms...',
    '..sssmmss...',
    '.....sss....',
    '............',
  ],
]
function sprite(name, rows, palette) {
  const width = rows[0].length, height = rows.length
  if (rows.some(row => row.length !== width)) throw Error('Invalid sprite ' + name)
  const stride = 4 * width + 1, data = Buffer.alloc(height * stride)
  rows.forEach((row, y) => [...row].forEach((pixel, x) => {
    if (pixel !== '.') data.writeUInt32BE(palette[pixel], y * stride + 1 + x * 4)
  }))
  const header=Buffer.concat([word(width),word(height),Buffer.from([8,6,0,0,0])])
  fs.writeFileSync('src/main/resources/assets/hc5core/textures/'+name+'.png',
    Buffer.concat([Buffer.from('89504e470d0a1a0a','hex'),chunk('IHDR',header),chunk('IDAT',z.deflateSync(data)),chunk('IEND',Buffer.alloc(0))]))
}
puffs.forEach((rows, index) => sprite('particle/gas_' + index, rows, tones))

sprite('mob_effect/scent', [
  '.........p........',
  '.....p..pY...p....',
  '...p.Yp.YSY.Y.....',
  '...YSYpYSSYpSY.p..',
  '.p.YSpYWWWWpYSSY..',
  '.YSSYpWWWWWWpYSYp.',
  'pYSRYWWWWWWWCYRSY.',
  'YSRYDDDDDDDDCCYRSY',
  'YSSYDMMMDDMMMCYRSY',
  'SRRSDMMMDDMMMCSYSY',
  'SRRSYDDDMMDDCYRSRS',
  'RSYSSYCCCCCCYSSYRR',
  'MRSYSSCCCCCCSSYRSM',
  'MRRSSYCSCCSCYSSSRM',
  '.MRSRSYSRRRSYSRRM.',
  '..MMRSSRRRRSSRMM..',
  '....MMMRRRRMMM....',
  '.......MMMM.......',
], {
  M: 0x270e40ff, R: 0x45136aff, S: 0x622096ff, Y: 0x9036cbff, p: 0xb44ee1ff,
  W: 0xfff3ffff, D: 0xeadcffff, C: 0xb684fcff
})
