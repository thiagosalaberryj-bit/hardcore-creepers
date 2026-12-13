// Foto de familia. Twenty frames of stained glass pixel art. Node 24.
const fs=require("node:fs"),z=require("node:zlib")
const W=384,H=192,S=3
const root='src/main/resources/assets/hc5core/textures/painting/'
const pack='build/vidriera/assets/hc5core/textures/painting/'
fs.mkdirSync(pack,{recursive:true})
fs.mkdirSync(root,{recursive:true})
const preview=process.argv.includes('--preview')
for(const spanish of [true,false]){
  const frames=[]
  const filename=spanish?'family_es':'family'
  const raw=spanish&&preview?fs.openSync("build/vidriera.rgba","w"):null
  const lang=JSON.parse(fs.readFileSync(root+'../../lang/'+(spanish?'es_ar':'en_us')+'.json','utf8'))

  const dark=0x0a091b, brass=0xc08544
  function mix(a,b,k){return [0,8,16].reduce((v,s)=>v|(Math.round(((a>>s)&255)*(1-k)+((b>>s)&255)*k)<<s),0)}
  for(let t=0;t<20;t++){
   const buf=Buffer.alloc(W*H*4)
   let seed=491
   const rnd=()=>((seed=Math.imul(seed,16807)>>>0)%100)/100
   const dot=(x,y,c)=>{if(x>=0&&y>=0&&x<W&&y<H)buf.writeUInt32BE(c*256+255,(y*W+x)*4)}
   function box(x,y,w,h,c){for(let i=0;i<w;i++)for(let j=0;j<h;j++)dot(x+i,y+j,c)}
   function diamond(x,y,r,c){for(let j=-r;j<r;j++){let w=r-Math.floor(Math.abs(j+.5));box(x-w,y+j,2*w,1,c)}}
   function star(x,y,c,r){box(x-r,y,2*r+1,1,c);box(x,y-r,1,2*r+1,c)}
   function head(x,y,s,c){
     box(x-4*s-1,y-4*s-1,s*8+2,s*8+2,dark)
     for(let j=0;j<8;j++)for(let i=0;i<8;i++){
      let brightness=.57+.30*rnd()-.13*j/7
      let pixel=mix(0x0b1e2d,c,brightness)
      if(i===0||j===0)pixel=mix(pixel,c,.38)
      box(x+(i-4)*s,y+(j-4)*s,s,s,pixel)
     }
     for(let [u,v,w,h] of [[1,2,2,2],[5,2,2,2],[3,4,2,2],[2,5,4,2],[2,7,1,1],[5,7,1,1]])box(x+(u-4)*s,y+(v-4)*s,w*s,h*s,dark)
   }
   // Five columns of glyph pixels encoded by row, at the painting's native resolution.
   const font={
    A:[14,17,17,31,17,17,17],B:[30,17,17,30,17,17,30],C:[15,16,16,16,16,16,15],
    D:[30,17,17,17,17,17,30],E:[31,16,16,30,16,16,31],F:[31,16,16,30,16,16,16],
    G:[15,16,16,23,17,17,15],H:[17,17,17,31,17,17,17],I:[14,4,4,4,4,4,14],
    K:[17,18,20,24,20,18,17],L:[16,16,16,16,16,16,31],M:[17,27,21,21,17,17,17],
    N:[17,25,25,21,19,19,17],O:[14,17,17,17,17,17,14],P:[30,17,17,30,16,16,16],
    R:[30,17,17,30,20,18,17],S:[15,16,16,14,1,1,30],T:[31,4,4,4,4,4,4],
    U:[17,17,17,17,17,17,14],Y:[17,17,10,4,4,4,4],Z:[31,1,2,4,8,16,31],' ':[0,0,0,0,0,0,0]
   }
   function plaque(x,y,text,c,s=1){
    text=lang['hc5core.variant.'+text.toLowerCase()].toUpperCase().replace(' CREEPER','')
   const h=7*s,w=6*s*text.length, left=x-w/2
    box(left-5,y-4,w+10,h+8,dark)
    box(left-4,y-3,w+8,h+6,mix(brass,c,.47))
    box(left-4,y-2,w+8,h+4,0x110f24)
    for(let i=0;i<text.length;i++)font[text[i]].forEach((row,j)=>{
      for(let k=0;k<5;k++)if(row&(16>>k))box(left+(i*6+k)*s,y+j*s,s,s,mix(c,0xfff8ea,.76))
    })
   }
   for(let y=0;y<H;y++)for(let x=0;x<W;x++){
    const u=Math.min(x,W-x-1),v=Math.min(y,H-y-1)
    const b=(Math.floor((u+v)/12)+Math.floor((u-v)/12))&3
    dot(x,y,(u+v)%12===0||(u-v)%12===0?0x111024:[0x211944,0x29204c,0x171333,0x302056][b])
   }
   for(let [r,c] of [[89,dark],[87,brass],[86,0x552e39],[84,0xffdf83],[83,dark],[81,0x235293],[78,0x0c1937]])diamond(192,94,r,c)
   for(let side of [-1,1]){
    const types=side<0?['FANTASMA','ACECHADOR','EMBOSCADOR','DEMOLEDOR','SINGULARIDAD']:['KAMIKAZE','CAZADOR','NORMAL','FLASHBANG','CORRUPTOR']
    const colors=side<0?[0x58fff0,0xffd14e,0xb1f739,0xb4bed2,0x9570ff]:[0xff7226,0xff485a,0x6ccc5a,0xfffdeb,0xe55aff]
    for(let [i,[dx,y]] of [[153,30],[86,30],[153,148],[86,148],[124,89]].entries()){
     const x=192+side*dx,c=colors[i],kind=types[i],q=(t+3*i)%20
     const face=kind==='NORMAL'?0x7ada4a:mix(0x75e060,c,.82)
     for(let [r,b] of [[28,dark],[27,mix(c,brass,.35)],[26,dark],[24,mix(0x100d29,c,.27)]])diamond(x,y,r,b)
     box(x-18,y-18,36,36,mix(c,0x111128,.28))
     head(x,y,4,face)
     for(let d of [-1,1]){
      for(let j=0;j<3;j++){
       let phase=(q+7*j+(d===1?3:0))%20
       let a=x+d*(21+Math.round(3*Math.sin(phase*.31))),b=y+13-Math.floor(phase*1.6)
       if(kind==='KAMIKAZE'){
        const h=3+(phase%6)
        box(a-2,b,5,h,0xf54a1c);box(a-1,b-2,2,h,0xff9625);box(a-1,b+2,3,h-2,0xffe04a)
       }else if(kind==='DEMOLEDOR'){
        let r=2+Math.floor(phase/6)
        box(a-r,b-r,r*2,r*2,mix(0x555674,c,phase/24));box(a-r,b-r,r,1,c)
       }else if(kind==='CORRUPTOR'){
        let r=1+phase%3
        box(a-r,b-r,r*2+1,r*2+1,c);box(a-r+1,b-r+1,r*2-1,r*2-1,0x561d85);dot(a-r+1,b-r+1,0xffcdfb)
       }else if(kind==='EMBOSCADOR'){
        box(a-2,b-2,5,4,0x4b951d);box(a-3,b,4,3,c);box(a+1,b-3,2,3,c)
       }else if(kind==='FANTASMA'){
        for(let k=0;k<7;k++)box(a+Math.round(Math.sin(k+q*.3)),b+k,2,1,mix(c,0x0d1335,k/7))
       }else if(kind==='FLASHBANG')star(a,b,c,phase<5?5:2)
       else if(kind==='ACECHADOR')diamond(a,b,phase<6?3:1,c)
       else if(kind==='SINGULARIDAD'){
        const k=phase*Math.PI/10
        dot(x+Math.round(27*Math.cos(k)),y+Math.round(17*Math.sin(k)),0xfff2ff)
       }
      }
      if(kind==='CAZADOR'){
       let r=21+Math.round(Math.sin(q*.314)*2)
       for(let v of [-1,1])for(let k=0;k<9;k++){
        box(x+d*r,y+v*(18-k),2,2,c);box(x+d*(r-k),y+v*18,2,2,c)
       }
       box(x+d*r-2,y,6,1,0xffffff)
      }
     }
     if(kind==='SINGULARIDAD'){
      diamond(x,y-19,8,0x9851fc);diamond(x,y-19,6,0xe3cfff);diamond(x,y-19,5,0x060011)
      for(let j=-15;j<=15;j++)box(x+j,y-19-Math.round(j*.19),1,2,(j+q+20)%5<2?0xffffff:0xbc8aff)
     }
     plaque(x,y+21,kind,c)
    }
   }
   for(let d of [-1,1]){
    for(let i=0;i<47;i++){
     const x=192+d*(39+Math.round(2*Math.sin(i*.22+t*.63))+(i%13<7?i%13:0))
     box(x-2,i+59,5,1,0x186faa);box(x-1,i+59,3,1,0x2ed8ff);dot(x,i+59,0xffffff)
    }
    for(let k=0;k<6;k++){
     let a=192+d*(48+k*3),b=84+Math.round(8*Math.sin(k+t*.314))
     star(a,b,k===t%6?0xffffff:0x65bdff,k%3)
    }
    for(let k=0;k<3;k++)diamond(192,94+d*(57+6*k),3,k===(t>>1)%3?0xffffff:0x47d0ff)
   }
   box(157,47,70,70,0x3bcfff)
   box(158,48,68,68,0xcdffff)
   head(192,82,8,0x54e4da)
   plaque(192,124,'TEMPESTAD',0x6dfaff,2)
   for(let x of [11,138,246,373])for(let y of [12,180])star(x,y,0xffcb69,2)
   for(let x of [17,367])diamond(x,94,5,brass)
   for(let i=0;i<5;i++){
     const c=[dark,0x563328,0xf3bb58,0x805036,0x120f24][i]
     for(let x of [i,W-1-i])box(x,i,1,H-2*i,c)
     for(let y of [i,H-1-i])box(i,y,W-2*i,1,c)
   }
   frames.push(buf)
   if(raw===null)continue
   const out=Buffer.alloc(W*H*S*S*4)
   for(let y=0;y<H*S;y++)for(let x=0;x<W*S;x++)out.writeUInt32BE(buf.readUInt32BE(4*(W*Math.floor(y/S)+Math.floor(x/S))),4*(W*S*y+x))
   fs.writeSync(raw,out)
  }
  if(raw!==null)fs.closeSync(raw)
  const u32=n=>{const b=Buffer.alloc(4);b.writeUInt32BE(n);return b}
  function chunk(name,data){
   const body=Buffer.concat([Buffer.from(name),data])
   return Buffer.concat([u32(data.length),body,u32(z.crc32(body))])
  }
  const rows=[]
  for(const frame of frames)for(let j=0;j<H;j++)rows.push(Buffer.from([0]),frame.subarray(j*W*4,(j+1)*W*4))
  const sheet=Buffer.concat([Buffer.from('89504e470d0a1a0a','hex'),
   chunk('IHDR',Buffer.concat([u32(W),u32(H*frames.length),Buffer.from([8,6,0,0,0])])),
   chunk('IDAT',z.deflateSync(Buffer.concat(rows))),chunk('IEND',Buffer.alloc(0))])
  for(const dir of [root,pack]){
   fs.writeFileSync(dir+filename+'.png',sheet)
   fs.writeFileSync(dir+filename+'.png.mcmeta',JSON.stringify({animation:{width:W,height:H,frametime:3}})+'\n')
  }
}
fs.writeFileSync('build/vidriera/pack.mcmeta',JSON.stringify({pack:{pack_format:34,description:'Hardcore Creepers · Vidriera de las once variantes'}}))
