// Original pixel artwork for the collectible items. Run with Node 24 from the project root.
const fs = require('node:fs'), z = require('node:zlib'), path = require('node:path')
const root = 'src/main/resources/assets/hc5core/textures/'
const u32 = n => { const b = Buffer.alloc(4); b.writeUInt32BE(n); return b }
function chunk(type,data) {
  const b = Buffer.concat([Buffer.from(type),data])
  return Buffer.concat([u32(data.length),b,u32(z.crc32(b))])
}
let seed=417, W,H,buf
function rand(n){ seed=(Math.imul(seed,1664525)+1013904223)>>>0;return Math.floor(seed/4294967296*n) }
function canvas(w,h){W=w;H=h;buf=Buffer.alloc((w*4+1)*h)}
function save(name) {
  const f=root+name+'.png'
  fs.mkdirSync(path.dirname(f),{recursive:true})
  fs.writeFileSync(f,Buffer.concat([Buffer.from('89504e470d0a1a0a','hex'),
    chunk('IHDR',Buffer.concat([u32(W),u32(H),Buffer.from([8,6,0,0,0])])),
    chunk('IDAT',z.deflateSync(buf)),chunk('IEND',Buffer.alloc(0))]))
}
function dot(x,y,c){if(x>=0&&y>=0&&x<W&&y<H)buf.writeUInt32BE(c*256+255,(W*4+1)*y+1+x*4)}
function rect(x,y,w,h,c){for(let j=0;j<h;j++)for(let i=0;i<w;i++)dot(x+i,y+j,c)}
function face(x,y,s,c) {
  for(const d of [1,5])rect(x+d*s,y+2*s,2*s,2*s,c)
  rect(x+3*s,y+4*s,2*s,2*s,c)
  rect(x+2*s,y+5*s,4*s,2*s,c)
  for(const d of [2,5])rect(x+d*s,y+7*s,s,s,c)
}
const gold=[0xa45918,0xe29422,0xfabd35,0xffd34c,0xffea82,0xfff4aa], ink=0x20142b
canvas(64,32)
// Bevel each UV face individually. The torso and legs have different UV islands.
function bullion(u,v,w,h,d) {
  function panel(x,y,a,b) {
    for(let j=0;j<b;j++)for(let i=0;i<a;i++){
      const dist=i/a+j/b
      const c=j===0||i===0 ? 0xfff995 : j===b-1||i===a-1 ? 0xd89814 :
        dist<.65?0xffef65:dist<.87?0xffe33e:dist<1.1?0xffdb24:0xf8c525
      dot(x+i,y+j,c)
    }
  }
  panel(u+d,v,w,d);panel(u+d+w,v,w,d)
  panel(u,v+d,d,h);panel(u+d,v+d,w,h)
  panel(u+d+w,v+d,d,h);panel(u+2*d+w,v+d,w,h)
}
bullion(0,0,8,8,8)
bullion(16,16,8,12,4)
bullion(0,16,4,6,4)
face(8,8,1,0x331f14)
save('entity/tempestad_gold')
// A stopwatch with an electric bolt for the Tempestad fuse challenge.
canvas(16,16)
rect(6,0,4,3,ink);rect(7,1,2,2,0xffd453)
for(let y=2;y<16;y++)for(let x=0;x<16;x++){
  const r=Math.hypot(x-7.5,y-8.5)
  if(r<7)dot(x,y,r>6?ink:r>5?0x2db8e8:r>4?0x96f7ff:0x12305b)
}
for(const [x,y] of [[3,8],[12,8],[7,13]])dot(x,y,0xf7ffff)
for(const [x,y,w] of [[8,3,3],[7,4,3],[6,5,3],[5,6,4],[5,7,6],[4,8,7],[7,9,3],[7,10,2],[6,11,2],[6,12,1]]){
  rect(x,y,w,1,0xffc51b);dot(x,y,0xffffad)
}
save('item/goals/17')
canvas(16,16)
for(let y=0;y<16;y++)for(let x=0;x<16;x++){
  const r=Math.hypot(x-7.5,y-7.5)
  if(r<7.7)dot(x,y,r>6.7?0x111024:r<3.3?0x7ce144:
    [0x292439,0x141426,0x352f49,0x242538][Math.round(r*2)%4])
  if(r<6.7&&r>3.5&&Math.abs(x+y-15)<2)dot(x,y,0x585172)
}
rect(6,6,1,1,ink);rect(9,6,1,1,ink);rect(7,8,2,1,ink);dot(6,9,ink);dot(9,9,ink)
save('item/ultimo_siseo')
canvas(16,16)
rect(3,1,10,12,ink);rect(4,2,8,9,0xffc938);rect(4,2,8,1,gold[5]);face(4,2,1,ink)
rect(1,12,14,4,ink);rect(2,13,12,2,0xfac44e);rect(2,13,12,1,0xffeb75)
for(const x of [1,14]){rect(x,4,1,5,0x53dfff);rect(x==1?0:15,7,1,4,0xbbffff)}
save('item/trophy_tempestad_gold')
canvas(16,16)
rect(0,2,16,12,ink);rect(1,3,14,10,0xcb8328);rect(2,4,12,8,0x494083)
for(const x of [3,7,11]){rect(x,7,3,5,0x7ac64d);dot(x,8,ink);dot(x+2,8,ink);dot(x+1,9,ink)}
rect(9,4,2,2,0xffedb4);save('item/family')

// Wall diploma. The text and statistics are drawn from the owner's record by the client.
canvas(128,128)
for(const [i,c] of [0x211317,0x58331f,0x8b502c,0xa96b38,0x65331c,0xf6bf48,0x754522,0x382028,0xd59c4a,0xf6dea1].entries())
  rect(i,i,128-2*i,128-2*i,c)
rect(11,11,106,106,0xffedbe)
for(const a of [0,1])for(const b of [0,1]){
  const x=a?115:5,y=b?115:5
  rect(x,y,8,8,0x613c1c);rect(x+1,y+1,6,6,0xf6bd4e);rect(x+2,y+2,4,4,0xffe392)
}
for(const y of [36,101])rect(20,y,88,1,0xd8a955)
for(const x of [18,70])rect(x,19,40,1,0x996031)
rect(59,15,10,10,0x225539);face(60,15,1,0xa2da64)
for(const x of [59,65])rect(x,107,4,9,0x8e2c23)
rect(57,99,14,12,0xad571b);rect(58,100,12,10,0xffce4f);face(60,100,1,0x693917)
save('block/diploma')
canvas(16,16)
for(const [i,c] of [ink,0x9d572c,0xfed366,0xffedbf].entries())rect(i,1+i,16-i*2,14-i*2,c)
rect(5,5,6,1,0x714328);rect(4,7,8,1,0xb27e51);rect(5,9,6,1,0xb27e51)
rect(7,11,2,5,0xab2c1c);rect(6,10,4,4,0xffbd29)
save('item/diploma')

// Two mirrored ranks fade towards a narrow strip of violet light.
// Each silhouette is aligned to the same 8-unit head grid.
const width=256,height=128,frames=24
const blend=(a,b,f)=>{
  let c=0
  for(let sh of [16,8,0])c|=Math.round((a>>sh&255)*(1-f)+(b>>sh&255)*f)<<sh
  return c
}
const ranks=[
  [0,46,5,'soul',0x45ecff,'ember',0xff7725],
  [34,34,4,'star',0xffce44,'hunt',0xfc3448],
  [62,25,3,'leaf',0x95dd38,'potion',0xd85aff],
  [81,16,3,'flash',0xf3faff,'mist',0xabaac7],
  [102,10,2,'plain',0x57be51,'storm',0x4caaff]
]
const strip=[]
for(let t=0;t<frames;t++){
  seed=1074
  canvas(width,height)
  for(let y=0;y<height;y++)for(let x=0;x<128;x++){
    const v=Math.hypot((x-128)*.76,y-55)
    const color=[0xed94ed,0x9746bd,0x652784,0x41185e,0x2b1241,0x190c2b,0x100c1f,0x09091a][Math.min(7,Math.floor((v+rand(4))/12))]
    dot(x,y,color);dot(255-x,y,color)
  }
  for(let i=0;i<42;i++){
    const x=rand(120),y=rand(40)
    dot(x,y,0x9359b1);dot(255-x,y,0x9359b1)
  }
  // Far ridges and a central split of light. No letters or photorealistic scenery.
  for(let x=0;x<128;x++){
    let y=73-Math.floor(Math.abs(x-128)*.42)+rand(4)
    for(let j of [x,255-x]){
      rect(j,y,1,128-y,0x260e3d)
      rect(j,y+12,1,128-y,0x0c0920)
    }
  }
  for(let i=0;i<68;i++){
    const x=127+Math.round(6*Math.abs((i%28)-14)/7)-6
    rect(x-1,i,4,1,0x9a4be2);rect(x,i,2,1,t===5||t===6?0xffffff:0xffdaff)
  }
  for(const [x,y,s,l,lc,r,rc] of [...ranks].reverse()){
    for(const right of [false,true]){
      const side=right?-1:1, color=right?rc:lc,kind=right?r:l
      function fill(i,j,w,h,c){
        rect(right?256-i-w:i,j,w,h,c)
      }
      // Rim lighting is mirrored. Keep the faces upright and the texture still.
      const rim=blend(color,0xfebcff,.25)
      const dark=blend(0x0d1021,color,.16)
      const unit=(u,v,c)=>fill(x+u*s,y+v*s,s,s,c)
      fill(x+s-1,y+8*s,6*s+2,128,0x08081a)
      for(let v=8;v<26;v++)for(let u=1;u<7;u++){
        const f=Math.max(0,(23-v)/15)
        unit(u,v,blend(0x090817,blend([0x162337,0x1b302c,0x25442e][rand(3)],color,u==6?.5:.02),f))
      }
      fill(x-2,y-2,8*s+4,8*s+4,0x0a0817)
      fill(x,y-1,8*s+1,2,rim);fill(x+8*s,y,1,8*s,rim)
      for(let v=0;v<8;v++)for(let u=0;u<8;u++){
        let c=[0x396a40,0x4a8445,0x5d9a38,0x488251][rand(4)]
        c=blend(c,0x141027,(7-u)*.045+v*.022)
        if(u===6)c=blend(c,color,.22)
        if(v===0||u===7)c=blend(c,color,u===7?.82:.67)
        unit(u,v,c)
      }
      for(let [u,v,w,h] of [[1,2,2,2],[5,2,2,2],[3,4,2,2],[2,5,4,2],[2,7,1,1],[5,7,1,1]])
        fill(x+u*s,y+v*s,w*s,h*s,0x060615)
      // Characteristic pixel motes around the outline, leaving all faces bare.
      const count=kind==='plain'?2:kind==='storm'?12:9
      for(let j=0;j<count;j++){
        const phase=((t+7*j+3*s)%frames)/frames
        const px=x+2+Math.floor((j*13+3)% (8*s-3))
        const py=y-3-Math.round(phase*s*3)
        const c=phase>.8?dark:color
        switch(kind){
          case 'ember':case 'soul':
            fill(px,py,2,4,c);fill(px+1,py-2,1,2,c);fill(px+1,py+2,1,2,rim);break
          case 'leaf':
            fill(px,py,3,2,c);fill(px+2,py-1,2,2,c);break
          case 'mist':
            fill(px,py,3,3,blend(dark,c,.7));break
          case 'storm':
            fill(x+8*s+2+j%2,y+Math.round(phase*8*s),2,3,0x85edff)
            fill(px,py,2,1,c);break
          case 'potion':
            fill(px,py,3,1,c);fill(px+2,py,1,3,c);fill(px,py+2,1,1,c);break
          default:
            fill(px,py,1,3,c);fill(px-1,py+1,3,1,c)
        }
      }
    }
  }
  for(let x=0;x<128;x++){
    const y=110-Math.floor(20*Math.sin(Math.PI*x/256))+rand(3)
    for(let j of [x,255-x])rect(j,y,1,128-y,0x08081a)
  }
  for(const [x,h] of [[105,25],[115,17],[91,15],[65,10]])for(let j=0;j<h;j++){
    const d=Math.floor(j/5+j%6*.55)
    for(const k of [x,255-x])rect(k-d,96-h+j,d*2+1,1,0x08081a)
  }
  // The reflection leads back towards the light without obscuring the faces.
  for(let y=85;y<126;y++){
    const d=y-85
    const w=Math.min(117,4+Math.floor(d*2.1)+Math.floor(d/7)*3)
    const glint=Math.round(2+d*.25+Math.sin(y*.84+t*Math.PI/12)*2)
    for(let x=0;x<w;x++){
      let c=0x110c25
      if(y%3===0)c=0x1e1338
      if(x<glint&&y%3!==1)c=blend(y%3===0?0xbf62ba:0x652b7a,0x170b2a,d/43)
      if(x<2&&y%4===1)c=0xb272cc
      for(const j of [127-x,128+x])dot(j,y,c)
    }
  }
  for(const [x,y,c] of [[13,109,0x47e8fe],[48,94,0xf6ba39],[74,91,0x97d43c],[99,85,0xe6dffd]]){
    for(let k=0;k<5;k++){
      const a=x+k*4,b=y-Math.round(((k*9+t)%24)*.72)
      rect(a,b,1,2,c);rect(255-a,b,1,2,[0xff8038,0xfe3655,0xbd6cf6,0xa99fc2][[13,48,74,99].indexOf(x)])
    }
  }
  for(let i=0;i<3;i++)for(const j of [i,H-i-1])rect(0,j,W,1,[0x080817,0x663f79,0x241633][i])
  strip.push(buf)
}
buf=Buffer.concat(strip);H=frames*height
save('painting/family')
fs.writeFileSync(root+'painting/family.png.mcmeta',JSON.stringify({animation:{width,height,frametime:3}},null,2)+'\n')
