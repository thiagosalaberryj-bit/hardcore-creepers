// Seamless wind-driven cloud mask. Reuse it at different altitudes and scales.
const fs=require('fs'), z=require('zlib')
const N=64, dir='src/main/resources/assets/hc5core/textures/environment/'
fs.mkdirSync(dir,{recursive:true})
let seed=1319
const rnd=()=> (seed=(Math.imul(seed,1664525)+1013904223)>>>0)/4294967296
const {floor,abs,max,min}=Math
const field=Float32Array.from({length:65536},()=>rnd()*2-1)
const lerp=(x,y,t)=>x+(y-x)*t
function noise(x,y,k){
  x*=k; y*=k
  const i=floor(x),j=floor(y),s=x-i,t=y-j
  const v=(u,w)=>field[((u&(k-1))+((w&(k-1))<<8)+k*37)&65535]
  return lerp(lerp(v(i,j),v(i+1,j),s*s*(3-2*s)),
    lerp(v(i,j+1),v(i+1,j+1),s*s*(3-2*s)),t*t*(3-2*t))
}
function cloud(x,y){
  let sum=0
  for(let k=4;k<=16;k*=2)sum+=noise(x,y,k)*Math.pow(4/k,.72)
  return sum
}
const clamp=x=>max(0,min(x,1))
const palette=[0x060f20,0x0b1a2c,0x102339,0x162e46,0x1b394f,0x24475f,0x325871,0x48748a,0x658e9c,0x80b0be]
function tex(x,y){
  let u=x*.5+.5, v=y*.5+.5
  u+=.037*noise(u,v,8)
  v+=.052*noise(u+.37,v,4)
  const density=cloud(u,v)+.21*cloud(u*2+.22,v*2)
  const edge=cloud(u-.004,v-.014)-density
  const rim=clamp(1-abs(density+.48)*6)
  const shade=clamp(.38-.34*density+.47*edge+.27*rim)
  const c=palette[1+2*floor(shade*4.99)]
  return [c>>16,c>>8&255,c&255,Math.round(clamp(1.05+1.86*density)*3)*85]
}
function num(n){let p=Buffer.alloc(4);p.writeUInt32BE(n>>>0);return p}
function chunk(type,buf){
  let data=Buffer.concat([Buffer.from(type),buf])
  let crc=-1
  for(let b of data){crc^=b;for(let j=0;j<8;j++)crc=crc&1?(crc>>>1)^0xedb88320:crc>>>1}
  return Buffer.concat([num(buf.length),data,num(~crc)])
}
function bank(x,y) {
  const u=x*.5+.5, v=y*.5+.5
  const edge=clamp((1-x*x)*2.6)*clamp((1-y*y)*1.8)
  const n=cloud(u,v*.51)
  const deck=.39+.11*cloud(u,.18)+.05*n+.02*noise(u,v,32)
  const rim=clamp(1-abs(v-deck)*24)
  const stripe=u+v*.116
  const rain=cloud(stripe,.57)+.19*noise(stripe,v*.04,128)+.11*noise(stripe,v*.02,256)
  const d=clamp((deck-v)*23+.4)
  const shade=clamp(.35-.19*n+.18*rain-.19*d+.36*rim)
  const c=palette[floor(shade*9.99)]
  const alpha=edge*max(d*.97,clamp(.5+.47*rain)*clamp((.89-v)*2.4))
  return [c>>16,c>>8&255,c&255,Math.round(alpha*24)*10]
}
function write(name,w,h,sample){
  let data=Buffer.alloc(h*(w*4+1))
  for(let y=0;y<h;y++)for(let x=0;x<w;x++)data.set(sample((x+.5)*2/w-1,(y+.5)*2/h-1),y*(w*4+1)+1+x*4)
  fs.writeFileSync(dir+name+'.png',Buffer.concat([Buffer.from('89504e470d0a1a0a','hex'),
    chunk('IHDR',Buffer.concat([num(w),num(h),Buffer.from([8,6,0,0,0])])),
    chunk('IDAT',z.deflateSync(data)),chunk('IEND',Buffer.alloc(0))]))
}
write('supercell',N,N,tex)
write('rain_bank',80,26,bank)
