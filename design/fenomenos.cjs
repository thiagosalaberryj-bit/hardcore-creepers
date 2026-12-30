// Original 160 x 88 event scenes, shared by the bestiary and the painting atlas.
const fs=require('node:fs'), z=require('node:zlib')
const {Canvas,n,chunk}=require('./singularidad.cjs')
const {eventLens,collapseClouds,horizonIsland}=require('../wiki/src/event-lens.js')
const {round,floor,sin,cos,abs,max,min,hypot}=Math
const W=160,H=88
function save(id,c){
  const rows=Buffer.alloc(H*(W*3+1))
  for(let y=0;y<H;y++)c.buf.copy(rows,y*(W*3+1)+1,y*W*3,(y+1)*W*3)
  fs.writeFileSync('src/main/resources/assets/hc5core/textures/gui/events/'+id+'.png',Buffer.concat([
    Buffer.from('89504e470d0a1a0a','hex'),chunk('IHDR',Buffer.concat([n(W),n(H),Buffer.from([8,2,0,0,0])])),
    chunk('IDAT',z.deflateSync(rows)),chunk('IEND',Buffer.alloc(0))]))
}

// The horizon opens over the lake. During collapse the valley tears away.
function landscape(id,sky){
  if(process.argv.length>2&&!process.argv.slice(2).includes(id))return
  const storm=id==='collapse'
  const c=new Canvas(W,H)
  let seed=storm?1901:954
  const rand=m=>floor((seed=(Math.imul(1664525,seed)+1013904223)>>>0)/4294967296*m)
  const dot=(x,y,k)=>c.put(x,y,sky[min(sky.length-1,max(0,round(k)))])
  const box=(x,y,w,h,k)=>{for(let j=0;j<h;j++)for(let i=0;i<w;i++)dot(x+i,y+j,k)}
  function line(x,y,a,b,k){
    const m=max(abs(a-x),abs(b-y),1)
    for(let i=0;i<=m;i++)dot(x+(a-x)*i/m,y+(b-y)*i/m,k)
  }
  const cx=storm?79:84,cy=storm?31:30,R=storm?15:12
  for(let y=0;y<69;y++)for(let x=0;x<W;x++){
    const r=hypot((x-cx)*.62,y-cy)
    const skyLight=storm?1.4+y/17+4.2*Math.exp(-r*r/950):.6+y/13+4.4*Math.exp(-r*r/540)
    dot(x,y,skyLight-abs(x-cx)/50+((x+y)%2)*.25+rand(4)/13)
  }
  for(let i=0;i<(storm?45:185);i++){
    const x=rand(W),y=rand(50)
    if(!storm&&i%6===0)line(x,y,x+(x-cx)*.055,y+(y-cy)*.055,6)
    if(i%25===0){box(x-1,y,3,1,7);box(x,y-1,1,3,7)}
    dot(x,y,5+rand(7))
  }
  // Layers of broken cloud catch light on the lower rim.
  if(storm){
    // Ragged, backlit cloud banks spiral toward the lens.
    for(let i=0;i<4;i++)for(let j=0;j<135;j++){
      const a=i*1.57+j*.011,r=28+j*.54
      const x=round(cx+cos(a)*r),y=round(cy+sin(a)*r*.57)+rand(4)
      const w=4+rand(9),k=round(7-j/38)
      box(x,y,w,3,k);box(x,y+1,w-3,2,k+2);box(x,y+3,w-1,3,k-2)
    }
  }
  for(let i=0;i<(storm?75:18);i++){
    const y=rand(46)-3,w=5+rand(26),x=rand(W+20)-10
    if(abs(x+w/2-cx)<(storm?22:33)+w/2 && y>5)continue
    const k=floor(1+y/13)+rand(2)
    box(x,y,w,2,k);box(x+w/4,y-2,w/2,3,k)
    box(x+1,y+2,w*.67,1,k+2)
    if(storm)box(x+w/3,y+3,w/2,1,k+3)
  }
  function bolt(points){
    for(const [offset,k] of [[-1,7],[1,8],[0,12]]){
      for(let n=1;n<points.length;n++){
        const [x,y]=points[n-1],[u,v]=points[n]
        line(x+offset,y,u+offset,v,k)
      }
    }
  }
  if(storm)for(const [u,v,r] of [[17,33,11],[121,48,17],[46,55,11]]){
    for(let x=u-r;x<=u+r;x++)for(let y=v-r;y<=v+r;y++){
      const a=hypot((x-u)*.85,y-v)
      const value=round(8.2-5*(a/r)**2+rand(3)*.5)
      if(value>=3)c.lighter(x,y,sky[value])
    }
  }
  const disk=eventLens(R,storm)
  disk(storm ? .55 : .28,(x,y,rgb)=>c.put(cx+x,cy+y,rgb))
  function paint(x,y,w,h,ink){
    const rgb=parseInt(ink.slice(1),16)
    for(let j=0;j<h;j++)for(let i=0;i<w;i++)c.put(x+i,y+j,rgb)
  }
  if(storm){
    collapseClouds(cx,cy,R,0,paint)
    bolt([[14,0],[28,13],[24,13],[36,25],[31,24],[45,42],[39,41],[49,60]])
    bolt([[147,1],[130,20],[134,19],[118,40],[125,37],[110,62]])
    line(130,21,143,30,9);line(143,30,140,32,10);line(140,32,155,43,9)
    line(34,24,21,35,9);line(21,35,25,35,10);line(25,35,16,45,9)
  }
  for(let i=0;i<3;i++){
    for(let x=0;x<W;x++){
      const y=round((storm?62:53)+i*5+sin(x*.145+i*3)*3+cos(x*.34)*1.6-abs(x-cx)*.12)+rand(2)
      box(x,y,1,H-y,5-i*1.7)
      if(!i&&x%4)dot(x,y,8)
      if(i===2&&rand(3)===0)box(x,y-rand(5),1,5,2)
    }
  }
  function fir(x,y,h,k){
    box(x-1,y-h,2,h,k)
    for(let a=2;a<h*.84;a+=3){
      const w=1+floor(a*.27)
      box(x-w,y-h+a,w*2+1,2,k)
      box(x-w+1,y-h+a-1,w*2-1,1,k+1)
      dot(x+(x<cx?w:-w),y-h+a,k+3)
    }
  }
  if(storm){
    function island(x,y,w,trees){
      for(let i=0;i<w;i+=2){
        const h=round(min(i+2,w-i+1)*.98)+rand(4)
        const lit=x<cx?i>w*.57:i<w*.43
        box(x+i,y,2,h,lit?2+rand(2):rand(2))
        box(x+i,y+1,2,2,1)
        box(x+i,y,2,1,6+rand(3))
        if(rand(3)===0)dot(x+i,y+h+rand(5),4)
      }
      if(trees){
        fir(x+round(w*.38),y,round(w*.72),0)
        fir(x+round(w*.7),y,round(w*.43),1)
      }
    }
    island(9,31,15,true);island(109,46,25,true);island(38,52,17,false)
    island(91,59,8,false);island(139,23,9,false)
    for(let y=47;y<66;y++){
      box(114,y,2,1,6+rand(3))
      if(y%4===0)dot(115,y,11)
    }
    for(let i=0;i<21;i++){
      const x=rand(W),y=rand(18)+46
      if(hypot(x-cx,y-cy)>R+8)box(x,y,1+rand(3),2,1+rand(4))
    }
    for(let x=0;x<W;x+=2){
      const y=round(80+4*sin(x*.12)+rand(4))
      box(x,y,2,16,1)
      fir(x,y,3+rand(9),1)
    }
  }else{
    for(let i=0;i<19;i++){
      const x=rand(W),y=rand(51)
      if(hypot((x-cx)*.6,y-cy)>30)line(x,y,x+(x-cx)*.05,y+(y-cy)*.05,8)
    }
  }
  if(!storm){
    for(const [u,v,r] of [[21,30,31],[137,32,23]]){
      for(let y=v-r;y<=v+r;y++)for(let x=max(0,u-r);x<=min(W-1,u+r);x++){
        const light=round(5.2-4.6*(hypot((x-u)*.9,y-v+sin(x*.32)*2)/r)**2+((x+y)%2)*.38)
        if(light>0)c.lighter(x,y,sky[light])
      }
    }
    horizonIsland(21,32,15,'grove',paint)
    horizonIsland(41,17,6,'stone',paint)
    horizonIsland(137,35,12,'pines',paint)
    horizonIsland(150,20,5,'stone',paint)
    for(let y=31;y<58;y++){
      box(29,y,2,1,y<48?6:4)
      if(y%5<3)dot(30,y,y<48?10:7)
    }
  }
  // Broken reflections and two foreground banks give the scene depth.
  if(!storm)for(let y=66;y<H;y++)for(let x=0;x<W;){
    const w=rand(8)+1,dist=abs(x+w/2-cx)
    const light=dist<(rand(12)+4+(y-66)*.4)
    box(x,y,w,1,light?7+rand(6):1+rand(3)+max(0,3-dist/12))
    x+=w
  }
  for(const side of [0,1]){
    const at=i=>side?159-i:i
    for(let i=0;i<56;i++){
      const x=at(i),y=round(63+i*.44+sin(i*.23)*2)
      box(x,y,1,H-y,0)
      if(i<(storm?27:41)&&i%4===0)fir(x,y,round((42-i)*(storm ? .42 : .46))+5+rand(10),0)
      if(i<47&&rand(3)===0)box(x,y+rand(3),2,1,2+rand(4))
    }
  }
  for(let i=0;i<33;i++){
    const x=rand(W),y=43+rand(44)
    if(abs(x-cx)>41){
      dot(x,y,8+rand(5))
      if(i%5===0)c.put(x,y,storm?0xffbc59:0xffdf99)
    }
  }
  save(id,c)
}
landscape('horizon',[0x080918,0x12112e,0x221848,0x342560,0x493279,0x64439d,0x8754bd,0xa465e4,0xbd81fa,0xd49fff,0xe6c6ff,0xf6e6ff,0xfffcff])
landscape('collapse',[0x030b1b,0x081731,0x102851,0x193c6a,0x245790,0x2972ae,0x3291cc,0x46aeeb,0x5acaff,0x8edcff,0xabf4ff,0xdbfaff,0xffffff])
