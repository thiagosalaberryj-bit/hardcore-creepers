// Periodic voxel column data for collapse_sky.fsh. One texel per horizontal cell.
// Run from the repository root with node design/nubes-colapso.cjs.
const fs = require('node:fs'), z = require('node:zlib')
let seed=518676
function random() {
  seed=(Math.imul(seed,1664525)+1013904223)>>>0
  return seed/4294967296
}
function octave(size) {
  const field=Array.from({length:size*size},random)
  const at=(x,y)=>field[(x%size)+size*(y%size)]
  const smooth=x=>x*x*(3-2*x)
  const mix=(a,b,x)=>a+x*(b-a)
  return (x,y)=>{
    x*=size/256; y*=size/256
    const i=Math.floor(x),j=Math.floor(y),u=smooth(x-i),v=smooth(y-j)
    return mix(mix(at(i,j),at(i+1,j),u),mix(at(i,j+1),at(i+1,j+1),u),v)
  }
}
const [mass,fold,edge,shadow]=[14,32,75,22].map(octave)
const data=Buffer.alloc(256*(256*3+1))
for(let y=0;y<256;y++) for(let x=0;x<256;x++) {
  let i=y*769+1+x*3
  data[i]=Math.round(255*(.59*mass(x,y)+.26*fold(x,y)+.12*edge(x,y)+.03*random()))
  data[i+1]=Math.round(255*shadow(x,y))
  data[i+2]=Math.floor(256*random())
}
function n(v) {const b=Buffer.alloc(4); b.writeUInt32BE(v);return b}
function chunk(name,data) {
  const bytes=Buffer.concat([Buffer.from(name),data])
  return Buffer.concat([n(data.length),bytes,n(z.crc32(bytes))])
}
fs.writeFileSync('src/main/resources/assets/hc5core/textures/environment/collapse_clouds.png',
  Buffer.concat([Buffer.from('89504e470d0a1a0a','hex'),
    chunk('IHDR',Buffer.concat([n(256),n(256),Buffer.from([8,2,0,0,0])])),
    chunk('IDAT',z.deflateSync(data)),chunk('IEND',Buffer.alloc(0))]))
