const fs=require('node:fs'), z=require('node:zlib')
const root='assets/bestiario/propuestas/'
const W=256,H=128,ink=0x08091d
let seed,buf
function rand(n){seed=(Math.imul(1664525,seed)+1013904223)>>>0;return Math.floor(seed*n/4294967296)}
function mix(a,b,k){
 let c=0
 for(let i=0;i<=16;i+=8)c|=Math.round((a>>i&255)*(1-k)+(b>>i&255)*k)<<i
 return c
}
function rect(x,y,w,h,c){
 for(let j=Math.max(y,0);j<Math.min(y+h,H);j++)for(let i=Math.max(x,0);i<Math.min(x+w,W);i++)buf[j*W+i]=c
}
function twin(x,y,w,h,c){rect(x,y,w,h,c);rect(W-x-w,y,w,h,c)}
function star(x,y,c,s=1){
 rect(x-s,y,2*s+1,1,c);rect(x,y-s,1,2*s+1,c);rect(x,y,1,1,0xfff9df)
}
function sky(t,b){
 seed=778
 buf=new Uint32Array(W*H)
 for(let y=0;y<H;y++)for(let x=0;x<128;x++){
   const d=Math.hypot((128-x)*.58,(y-49)*.9)
   const c=[0xd1c7ff,0x9297fa,0x6864ca,0x52399b,0x422875,0x311c59,0x231640,0x17102e,0x100c22][Math.min(8,Math.floor((d+rand(2))/10))]
   twin(x,y,1,1,c)
 }
 for(let i=0;i<96;i++){
   const x=rand(W),y=rand(54),c=[0x8b73bf,0xd3aeed,0x6852a6][rand(3)]
   if(i%16)rect(x,y,1,1,c);else star(x,y,c)
 }
 for(let i=0;i<19;i++){
   let x=rand(91)-18,y=rand(42)
   const c=y>22?0x30205c:0x1a1137
   for(let k=0;k<4;k++)twin(x+rand(20),y+rand(6),14+rand(26),2+rand(4),c)
   twin(x+9,y+8,11+rand(25),1,0x73429d)
 }
 for(let x=0;x<128;x+=2){
   const top=39+Math.round(Math.sin(x*.11)*6+x*.27)+rand(3)
   twin(x,top,2,128-top,0x241540)
   twin(x,top+9,2,128-top,0x150f2e)
 }
 for(let j=0;j<21;j++){
   const x=rand(104),y=43+rand(17)+Math.round(x*.28)
   for(let k=0;k<22;k++){
     let a=Math.floor(k/5+k%5*.6)
     twin(x-a,y+k,2*a+1,1,0x100d26)
   }
 }
 // Two forks above the charged aura
 let points=b?[[115,-2],[103,12],[110,14],[91,29],[100,30],[86,49]]:[[119,-2],[106,12],[111,15],[99,25],[105,27],[98,37]]
 for(let j=1;j<points.length;j++){
   let [x,y]=points[j-1],[x1,y1]=points[j]
   for(let i=y;i<y1;i++){
     let k=x+Math.round((x1-x)*(i-y)/(y1-y))
     twin(k-2,i,6,1,0x7360ef);twin(k,i,2,1,t<3?0xffffff:0xc7ceff)
   }
 }
}
const colors={normal:0x92ed67,flash:0xfefcea,ghost:0x5af9e4,stalker:0xffcd35,leaves:0xb2f32c,fire:0xff782d,hunt:0xff344c,corrupt:0xe36aff,storm:0x6bdeff,smoke:0xb5b7cc,echo:0x39c2ba}
function mob(cx,base,w,name,t){
 seed=417+cx
 const s=w/8,x=cx-w/2,y=base-Math.round(23*s),c=colors[name],left=cx<128
 const X=u=>x+Math.round(u*s),Y=v=>y+Math.round(v*s)
 const box=(u,v,a,b,c)=>rect(X(u),Y(v),X(u+a)-X(u),Y(v+b)-Y(v),c)
 const storm=name==='storm',ghost=name==='ghost'
 function panel(u,v,a,b,part){
   const start=X(u),top=Y(v),wide=X(u+a)-start,high=Y(v+b)-top
   if(storm && part!==2){
     rect(start-4,top-4,wide+8,high+8,0x337ae1)
     rect(start-3,top-3,wide+6,high+6,0x9defff)
     rect(start-2,top-2,wide+4,high+4,0x4ab9fa)
   }
   if(storm&&part===2&&u===0){rect(start-4,top-4,wide*2+8,high+8,0x337ae1);rect(start-3,top-3,wide*2+6,high+6,0x9defff);rect(start-2,top-2,wide*2+4,high+4,0x4ab9fa)}
   rect(start-1,top-1,wide+2,high+2,ink)
   for(let j=0;j<b;j++)for(let i=0;i<a;i++){
     let color=[0x47783d,0x669442,0x81b54e,0x558d49,0x46764a][rand(5)]
     const lit=storm?Math.min(i,a-i-1):left?a-i-1:i
     color=mix(color,ink,Math.min(.86,(part===0?.015:.31)+lit*(part===0?.028:.048)+(part===1?j*.023:j*.01)))
     if(ghost)color=mix(color,0x55d6ca,.48)
     if(storm)color=mix(color,0x27bac9,.23)
     if(part===1&&j<2)color=mix(color,ink,.5-j*.2)
     if(part===2&&j>=b-2)color=mix(color,ink,.8)
     if(!lit||(!j&&part===0))color=mix(color,c,.49)
     box(u+i,v+j,1,1,color)
   }
   if(storm||left)rect(start+wide-1,top,1,high,c)
   if(storm||!left)rect(start,top,1,high,c)
   if(part===0)rect(start,top,wide,1,c)
 }
 panel(1,8,6,10,1)
 panel(0,17,4,6,2);panel(4,17,4,6,2)
 rect(cx-1,Y(17),2,base-Y(18),ink)
 panel(0,0,8,8,0)
 for(const a of [[1,2,2,2],[5,2,2,2],[3,4,2,2],[2,5,4,2],[2,7,1,1],[5,7,1,1]])box(...a,0x050713)
 if(name==='normal')return
 for(let i=0;i<11;i++){
   const phase=(t+i*7)%24
   const px=i<5?x+rand(w):cx+(i%2?1:-1)*(w/2+2+rand(4))
   const py=i<5?y-3-Math.floor(phase*.38):y+w+Math.floor((23-phase)*s*.45)
   if(ghost&&cx===128&&i<5)continue
   const light=mix(c,0xffffff,rand(4)*.12)
   if(name==='smoke')rect(px-1,py,2+rand(3),2+rand(3),mix(light,ink,.38))
   else if(name==='leaves'){rect(px-1,py,3,2,c);rect(px+1,py-1,2,2,0x609f29)}
   else if(name==='fire'||ghost){rect(px,py,2,3,c);rect(px+1,py-2,1,2,light);rect(px,py+2,1,1,0xfff2ae)}
   else if(name==='corrupt'){rect(px,py,3,1,c);rect(px+2,py,1,3,c);rect(px,py+2,1,1,c)}
   else if(name==='echo'){rect(px,py,1,2+i%4,light)}
   else if(name==='hunt'){rect(px,py,2,2,c);rect(px+1,py-1,1,1,light)}
   else star(px,py,light,i%4===0?2:1)
 }
 if(storm)for(let k=0;k<6;k++){
   const h=Y(1)+Math.floor(((t+4*k)%24)*s*.75)
   twin(x-4,h,2,4,0xd7ffff)
 }
}
function ledge(cx,y,w,c){
 const x=cx-w/2
 rect(x,y,w,H-y,0x0a0b20)
 rect(x,y,w,2,c)
 for(let i=x;i<x+w;i+=2){
   let h=rand(8)
   rect(i,y+2,2,h,0x2a1d48)
   rect(i,y+1,2,rand(3),0x594389)
   if(h>4)rect(i,y+5+h,2,2,0x1b1435)
   if(h===1)rect(i,y-2,1,2,0x8271b7)
 }
}
function paint(t,b){
 sky(t,b)
 const pairs=b?[
   [86,100,32,'smoke',32,'echo'],[57,106,24,'corrupt',24,'hunt'],
   [34,112,20,'fire',20,'normal'],[17,117,16,'flash',16,'leaves'],[6,122,12,'stalker',12,'ghost']
 ]:[
   [85,104,30,'smoke',28,'corrupt'],[54,105,24,'hunt',22,'fire'],
   [31,107,20,'normal',20,'flash'],[11,110,16,'leaves',14,'stalker']
 ]
 seed=995
 if(!b){
   ledge(128,83,46,0x90e3fe)
   for(const [x,y,w,k,z,q] of pairs)for(let j of [x,W-x])ledge(j,y,w+6,0x9568bd)
 }else ledge(128,94,256,0x583991)
 for(const [x,y,w,k,z,q] of pairs){
   const feet=b?y+Math.round(w*1.32):y
   mob(x,feet,w,k,t);mob(W-x,b?y+Math.round(z*1.32):y,z,q,t)
 }
 mob(128,b?138:82,b?40:24,'storm',t)
 if(!b){
   for(let i=0;i<24;i++){
     const h=110+rand(18),x=rand(128)
     twin(x,h,1+rand(12),1,0x211738)
   }
   ledge(128,118,34,0x599bba)
   mob(128,116,10,'ghost',t)
 }else{
   for(let x=0;x<128;x+=2){
     const y=120+rand(4)
     twin(x,y,2,128-y,ink);if(rand(3)===0)twin(x,y-2,1,3,0x281d43)
   }
 }
 for(let i=0;i<2;i++)for(let j of [i,127-i])rect(0,j,W,1,i?0x4d3968:ink)
 return buf
}
function n(v){const b=Buffer.alloc(4);b.writeUInt32BE(v);return b}
function chunk(id,data){const body=Buffer.concat([Buffer.from(id),data]);return Buffer.concat([n(data.length),body,n(z.crc32(body))])}
function pixels(data,s){
 const w=W*s,h=H*s,p=Buffer.alloc(h*(w*3+1))
 for(let j=0;j<h;j++)for(let i=0;i<w;i++)p.writeUIntBE(data[Math.floor(j/s)*W+Math.floor(i/s)],j*(w*3+1)+1+i*3,3)

 return z.deflateSync(p)
}
function output(b,file,s=4){
 const head=[Buffer.from('89504e470d0a1a0a','hex'),chunk('IHDR',Buffer.concat([n(W*s),n(H*s),Buffer.from([8,2,0,0,0])]))]
 const end=chunk('IEND',Buffer.alloc(0))
 const frames=Array.from({length:24},(_,t)=>pixels(paint((t+2)%24,b),s))
 fs.writeFileSync(root+file+'.png',Buffer.concat([...head,chunk('IDAT',frames[0]),end]))
 let seq=0
 const parts=[...head,chunk('acTL',Buffer.concat([n(24),n(0)]))]
 frames.forEach((frame,t)=>{
   parts.push(chunk('fcTL',Buffer.concat([n(seq++),n(W*s),n(H*s),n(0),n(0),Buffer.from([0,3,0,20,0,0])])))
   parts.push(t?chunk('fdAT',Buffer.concat([n(seq++),frame])):chunk('IDAT',frame))
 })
 fs.writeFileSync(root+file+'-animado.png',Buffer.concat([...parts,end]))
}
for(const b of [false,true])output(b,b?'E-once':'D-diez')
