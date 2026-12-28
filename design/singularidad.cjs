// Original 16px bestiary glyphs. Run from the repository root.
const fs=require('node:fs'), z=require('node:zlib')
function n(v){const b=Buffer.alloc(4); b.writeUInt32BE(v);return b}
function chunk(name,data){
  const bytes=Buffer.concat([Buffer.from(name),data])
  return Buffer.concat([n(data.length),bytes,n(z.crc32(bytes))])
}
const colors={k:0x100b21,b:0x34235e,p:0x7244bb,v:0xb684fc,l:0xeadcff,w:0xffffff,g:0xf4ac38,d:0x13605e,t:0x2bbd9c,m:0x85ffe2}
function icon(id,rows){
  if (require.main!==module) return
  const pixels=Buffer.alloc(65*16)
  if(rows.length!==16||rows.some(s=>s.length!==16))throw Error(id)
  rows.forEach((s,y)=>[...s].forEach((c,x)=>{
    if(c!=='.')pixels.writeUInt32BE(colors[c]*256+255,y*65+1+4*x)
  }))
  fs.writeFileSync('src/main/resources/assets/hc5core/textures/item/goals/'+id+'.png',
    Buffer.concat([Buffer.from('89504e470d0a1a0a','hex'),chunk('IHDR',Buffer.concat([n(16),n(16),Buffer.from([8,6,0,0,0])])),
      chunk('IDAT',z.deflateSync(pixels)),chunk('IEND',Buffer.alloc(0))]))
}
// Trophy 41 shares its plinth with the other trophies in collectibles.cjs.
icon(42,[
'............v...',
'...........vlv..',
'.......kkkk.v...',
'.....kkttttkk...',
'....ktmmttttdk..',
'...ktmwmtdddtk..',
'...ktmttdkkkdtk.',
'..vktdddkkkkdtk.',
'.vpkdtddkkkdtk..',
'vpk.kdttdddtdk..',
'pk.v.kkdtttdk...',
'..vp...kkkkk....',
'.vp..v..........',
'.p..vp..........',
'...vp...........',
'...p............'])
icon(43,[
'...........kkkkk',
'..........klwwlk',
'....v......kkwlk',
'...vlv....klkkwk',
'....v....klk..k.',
'........klk.....',
'...ppppklk......',
'..pvbbklkp......',
'.pvkbklkbvp.....',
'.vbkklkkkkv.....',
'.vbkgkkkkbv.....',
'.pgggkkkbvp.....',
'kgvggkbvvp......',
'kggvggpp........',
'kkkgk...........',
'..kk............'])

// Generate the B2 sprite frames with transparent, square padding for Minecraft particles.
// Keep B2 and the flash at their original resolution. Only the grains move independently.
const root='src/main/resources/assets/hc5core/'
if (require.main===module) fs.mkdirSync(root+'textures/particle',{recursive:true})
const textures=[]
const {PI,cos,sin,sqrt,floor,abs,min,max,round,exp,pow,hypot,atan2}=Math, tau=PI*2;
const clamp=t=>max(0,min(1,t))
const ease=x=>clamp(x)**2*(3-2*clamp(x)),gauss=t=>exp(-t*t)
const hash=n=>{let x=sin(n*73.721+23.64)*21543.429;return x-floor(x)}
const pal=[0x080715,0x100b25,0x181034,0x221148,0x301360,0x411886,0x5422ad,0x6e31db,0x814aff,0xa06aff,0xbc8aff,0xd6afff,0xe9d6ff,0xfaefff,0xffffff];
const col=t=>pal[min(14,max(0,round(t)))];
const ink=0x02010b;
class Canvas {
 constructor(w,h){this.w=w;this.h=h;this.buf=Buffer.alloc(w*h*3)}
 put(x,y,c){x=round(x);y=round(y); if(x<0||y<0||x>=this.w||y>=this.h)return
 let p=(x+this.w*y)*3;this.buf[p]=c>>16;this.buf[p+1]=c>>8;this.buf[p+2]=c}
 lighter(x,y,c){x=round(x);y=round(y); if(x<0||x>=this.w||y<0||y>=this.h)return
 if(this.buf[(y*this.w+x)*3]<(c>>16)) this.put(x,y,c)}
 shine(x,y,t){this.lighter(x,y,col(t))}
}

const blockColors=[0x10091f,0x2a114b,0x492086,0x6933bd,0x9252ed,0xc58aff,0xecd4ff,0xfffaff]
const blockStars=[0x48216b,0x6934af,0x9952ef,0xeaabff,0xfffaff]
function blockDisk(c,T,cx,cy,s=1,collapse=0){
 if(s<.04)return
 const time=T*tau
 const tilt=.19+.033*sin(time)+.22*collapse
 const co=cos(tilt), si=sin(tilt)
 const height=.15+.015*sin(time+.7)
 const bend=u=>8.96/(1+pow(abs(u)/10.62,3.95))
 const r0=8.7
 const screen=(u,v)=>[cx+s*(co*u+si*v),cy+s*(co*v-si*u)]
 const near=u=>.8*gauss(u/17)
 function pos(a,r){
   let x=cos(a)*r,y=sin(a)*r*height
   if(sin(a)<0)y-=bend(x)
   else y+=near(x)
   if(sin(a)<0 && hypot(x,y)<r0+1)return
   return screen(x,y)
 }
 for(let py=max(0,floor(cy-20*s));py<min(c.h,cy+20*s);py++)for(let px=max(0,floor(cx-33*s));px<min(c.w,cx+33*s);px++){
   let xx=(px-cx)/s,yy=(py-cy)/s
   let u=co*xx-si*yy,v=si*xx+co*yy
   let r=hypot(u,v),a=atan2(v,u),d=r-r0
   let front=v>=0,h=front?v-near(u):v+bend(u)
   let dist=hypot(u,h/height),angle=atan2(h/height,u)
   let knot=cos(3*(angle-time)+.19*dist)+.62*sin(5*(angle-time)-.36*dist)+.4*cos(2*angle+time)
   let band=cos(4*(a-time)+.68*d)+.65*sin(2*(a-time)+.7)
   let colr=-1
   if(d>=0&&d<5.5+.65*band){
     if(d<1.1)colr=band>-.15?7:6
     else if(d<2.8)colr=band>.38?5:4
     else if(d<4.3+.35*band)colr=band>.12?3:2
     else if(band>-.6)colr=1
   }
   const edge=sqrt(max(0,1-(u/29.5)**2))
   const rear=-bend(u)-height*22*edge, top=near(u)+height*22*edge
   if(d>=0 && abs(u)<29.6 && v>rear-1 && v<top+1){
     let k=(v-rear)/(top-rear)
     let highlight=cos(u*.45-time*2+k*4)
     let depth=min(k,1-k)<.21?4:highlight>.76?4:3
     if(abs(u)>18)depth=max(depth,abs(u)>23?5:4)
     colr=max(colr,depth)
   }
   if((front?h>=0:(h<=0&&d>=0))&&dist>9&&dist<30.8){
     let lumin=7-abs(dist-20.6)*.4+knot*1.14
     colr=max(colr,min(7,max(2,floor(lumin))))
   }
   if(colr>=0)c.put(px,py,blockColors[colr])
   else if(d<0)c.put(px,py,ink)
 }
 for(let j=0;j<7;j++){
   let a=time+tau*j/7+.13,r=17+hash(j*71+3)*10
   let p=pos(a,r)
   if(!p)continue
   for(let n=0;n<10;n++){
     let q=pos(a-.036*n,r)
     if(q)c.lighter(...q,blockColors[max(2,7-floor(n*.5))])
   }
   let glint=cos(2*a+j)
   if(glint>.18&&s>.38){
      let len=max(1,round(s))
      c.lighter(p[0]+len,p[1],blockColors[6])
      c.lighter(p[0]-len,p[1],blockColors[6])
      c.lighter(p[0],p[1]-len,blockColors[6])
      c.lighter(p[0],p[1]+len,blockColors[6])
   }
   c.lighter(...p,blockColors[7])
 }
 for(let j=0;j<9;j++){
   let a=time+hash(j+7)*tau,b=sin(a+j)*.5+.5
   let p=pos(a,29+hash(j+1)*1.8)
   if(p&&s>.5&&b>.2)c.lighter(p[0],p[1]+s*(hash(47+j)-.5)*5,blockStars[floor(b*4)])
 }
}

const W=224,H=128,CX=112,CY=63
function flare(c,t){
 const glow=(.028+.972*ease(t/.155))*(1-.27*ease((t-.34)/.6))
 const intensity=1-ease((t-.165)/.67)
 const alpha=.175
 const co=cos(alpha),si=sin(alpha)
 if(intensity<=0)return
 const beams=[]
 for(let n=0;n<13;n++){
    let a=tau*(n+.3+hash(n)*.64)/13
    beams.push([cos(a),sin(a),14+hash(n+21)*21, .65+hash(n+9)*1.5])
 }
 for(let j=0;j<H;j++)for(let i=0;i<W;i++){
    let x=(i-CX)/glow,y=(j-CY)/glow
    let u=x*co-y*si,v=x*si+y*co
    let l=abs(u),h=abs(v),r=hypot(u,v)
    if(r>104)continue
    let a=atan2(v,u)
    let b=1+.093*sin(5*a+1.8+t*2)+.075*cos(9*a-.2-t*2)+.055*cos(13*a)
    let cloud=hypot(u*.88,v*1.1)/(b*17)
    let g=3.4*gauss(cloud*.48)+10.2*gauss(cloud*.92)
    let point=gauss(pow(l*.050,.66)+pow(h*.06,.66))*23
    let horizontal=gauss(v/(1.05+5*gauss(u/17)))*gauss(l/58)*15.5
    let vertical=gauss(u/(.9+3.6*gauss(v/11)))*gauss(h/24)*12
    let cold=0
    if(r<38)for(const [dx,dy,len,thick] of beams){
      let proj=u*dx+v*dy
      if(proj>2&&proj<len){
        let off=abs(-u*dy+v*dx)
        let tail=(1-proj/len)
        cold+=gauss(off/(.42+thick*tail*3.1))*8.8*tail
      }
    }
    let lit=g+point+horizontal+vertical+cold
    let val=min(18,lit)*intensity
    if(val>.5)c.shine(i,j,val)
 }
}

function sprite(name,c){
  const size=c.w, pixels=Buffer.alloc(size*(size*4+1))
  for(let y=0;y<size;y++)for(let x=0;x<size;x++){
    const color=c.buf.readUIntBE((y*size+x)*3,3)
    if(!color)continue
    // Translucent outer steps let the sky show through the flash.
    const alpha=name.startsWith("singularity_flash_")?[0,62,123,181,223,255,255,255][blockColors.indexOf(color)]:255
    pixels.writeUInt32BE(color*256+alpha,y*(size*4+1)+1+4*x)
  }
  textures.push('hc5core:'+name)
  fs.writeFileSync(root+'textures/particle/'+name+'.png',
    Buffer.concat([Buffer.from('89504e470d0a1a0a','hex'),chunk('IHDR',Buffer.concat([n(size),n(size),Buffer.from([8,6,0,0,0])])),
      chunk('IDAT',z.deflateSync(pixels)),chunk('IEND',Buffer.alloc(0))]))
}
// Alternate charged palette. Keep the same animation and opacity as the violet frames.
function electricSheet(name, frames, side, flash) {
  const sky=[0x041438,0x0b3781,0x1464dc,0x199bff,0x36ccff,0x88edff,0xc1faff,0xf4ffff]
  const stars=[0x1961c9,0x229bff,0x3bd6ff,0x9ef5ff,0xf4ffff]
  const size=frames[0].w, width=side*size, stride=width*4+1
  const pixels=Buffer.alloc(width*stride)
  frames.forEach((frame,f)=>{
    for(let y=0;y<size;y++)for(let x=0;x<size;x++){
      const c=frame.buf.readUIntBE((y*size+x)*3,3)
      if(!c)continue
      const i=blockColors.indexOf(c)
      const rgb=sky[i]??stars[blockStars.indexOf(c)]??ink
      const opacity=flash?[0,62,123,181,223,255,255,255][i]:255
      pixels.writeUInt32BE(rgb*256+opacity,(floor(f/side)*size+y)*stride+1+(f%side*size+x)*4)
    }
  })
  textures.push('hc5core:'+name)
  fs.writeFileSync(root+'textures/particle/'+name+'.png',
    Buffer.concat([Buffer.from('89504e470d0a1a0a','hex'),chunk('IHDR',Buffer.concat([n(width),n(width),Buffer.from([8,6,0,0,0])])),
      chunk('IDAT',z.deflateSync(pixels)),chunk('IEND',Buffer.alloc(0))]))
}
// Keep order in sync with EventHorizon.
module.exports={Canvas,n,chunk,blockDisk}
if (require.main===module) {
const disks=[],flashes=[]
for(let frame=0;frame<40;frame++){
  const c=new Canvas(72,72)
  blockDisk(c,frame/40,36,36)
  disks.push(c)
  sprite('horizon_'+frame,c)
}
for(let frame=0;frame<30;frame++){
  const raw=new Canvas(W,H),small=new Canvas(W/2,W/2)
  flare(raw,frame/36)
  for(let y=0;y<H;y+=2)for(let x=0;x<W;x+=2){
    let sum=0,peak=0
    for(let a=0;a<2;a++)for(let b=0;b<2;b++){
      const level=max(0,pal.indexOf(raw.buf.readUIntBE(((y+a)*W+x+b)*3,3)))
      sum+=level;peak=max(peak,level)
    }
    const index=min(7,round((peak*.75+sum*.0625)/2))
    if(index>0)small.put(x/2,y/2+(W-H)/4,blockColors[index])
  }
  flashes.push(small)
  sprite('singularity_flash_'+frame,small)
}
const star=new Canvas(7,7)
for(let i=-3;i<=3;i++){
  star.put(3+i,3,blockColors[7-abs(i)])
  star.put(3,3+i,blockColors[7-abs(i)])
}
sprite('singularity_star',star)
const grain=new Canvas(2,2)
grain.buf.fill(255)
sprite('singularity_grain',grain)
electricSheet('electric_disk',disks,7,false)
electricSheet('electric_flash',flashes,6,true)
fs.writeFileSync(root+'particles/event_horizon.json',JSON.stringify({textures},null,2)+'\n')
}
