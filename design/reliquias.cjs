// Reuse the live sky atlas for Horizon. Bake the Collapse shader into a matching
// atlas so a placed relic needs only a single textured quad on any graphics preset.
const fs = require('node:fs'), z = require('node:zlib')
const {Canvas, n, chunk, blockDisk} = require('./singularidad.cjs')
const collapse = require('./disco-colapso.cjs')
const root = 'src/main/resources/assets/hc5core/'
function write(file,canvas) {
  const {w,h,buf}=canvas
  const pixels=Buffer.alloc((w*4+1)*h)
  for(let y=0;y<h;y++)for(let x=0;x<w;x++){
    const rgb=buf.readUIntBE((y*w+x)*3,3)
    if(rgb)pixels.writeUInt32BE(rgb*256+255,y*(w*4+1)+x*4+1)
  }
  fs.writeFileSync(root+'textures/'+file+'.png',Buffer.concat([
    Buffer.from('89504e470d0a1a0a','hex'),chunk('IHDR',Buffer.concat([n(w),n(h),Buffer.from([8,6,0,0,0])])),
    chunk('IDAT',z.deflateSync(pixels,{level:9})),chunk('IEND',Buffer.alloc(0))]))
}
function item(id,disk){
  const c=new Canvas(32,32)
  function box(x,y,w,h,color) {
    for(let j=0;j<h;j++) for(let i=0;i<w;i++) c.put(x+i,y+j,color)
  }
  // The same stone steps and gold plaque as the trophy model.
  box(5,24,22,8,0x1b1720); box(6,25,20,1,0x827780)
  box(6,26,20,5,0x443f4c); box(7,26,18,4,0x6c3a20)
  box(8,26,16,3,0xe19828); box(8,26,16,1,0xffda77); box(8,28,16,1,0xbd7021)
  box(5,30,22,1,0x635d66)
  if(disk) {
    for(let y=0;y<19;y++)for(let x=0;x<32;x++){
      const at=(y*5+2)*144+Math.floor(4.5*x+2)
      c.put(x,y+3,disk.buf.readUIntBE(at*3,3))
    }
  } else {
    box(2,8,28,4,0x293554); box(4,6,21,4,0x4c6180); box(8,3,14,5,0x758ba7)
    box(10,2,9,2,0xa8c0d5); box(17,5,10,5,0x607796)
    box(13,7,9,4,0x394c6e); box(5,11,20,2,0x172844)
    box(10,11,9,1,0x6adaff); box(18,10,5,1,0xb6ffff)
    for(let x of [4,8,21,26])box(x,14+x%3,1,3,0x449fe7)
  }
  const bolt=(x,y,d,side)=>{
    for(let i=0;i<d;i++){
      let u=x+side*(i<d/2?-i:i<d/2+1?-1:d/2-i)
      box(Math.round(u)-1,y+i,3,1,0x168ff9)
      c.put(u,y+i,0xf2ffff)
    }
  }
  if(!disk)bolt(17,12,11,1)
  if(id==='collapse_core'){bolt(6,3,7,-1);bolt(27,15,7,1)}
  write('item/'+id,c)
  const tex='hc5core:item/'+id
  for(const [folder,model] of Object.entries({
    block:{textures:{particle:tex},elements:[]},
    item:{parent:'minecraft:item/generated',textures:{layer0:tex}}
  }))fs.writeFileSync(root+'models/'+folder+'/'+id+'.json',JSON.stringify(model)+'\n')
}
fs.mkdirSync(root+'textures/relic',{recursive:true})
const sheet=new Canvas(144*16,96*10)
for(let f=0;f<160;f++) {
  const disk=new Canvas(144,96)
  blockDisk(disk,f/160,72,48,2)
  if(!f)item('contained_singularity',disk)
  collapse(disk,f)
  if(!f)item('collapse_core',disk)
  for(let y=0;y<96;y++) {
    let start=((Math.floor(f/16)*96+y)*sheet.w+(f%16)*144)*3
    disk.buf.copy(sheet.buf,start,y*432,(y+1)*432)
  }
}
write('relic/collapse_core',sheet)
item('storm_core')
const white=new Canvas(1,1)
white.put(0,0,0xffffff)
write('relic/white',white)
