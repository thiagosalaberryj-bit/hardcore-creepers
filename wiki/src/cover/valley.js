// Author the valley in a small pixel grid, recomposing the two banks on narrow screens.
function valleyScene(canvas,W,H){
 canvas.width=W
 canvas.height=H
 const layer=()=>{
  const sheet=document.createElement('canvas')
  sheet.width=W
  sheet.height=H
  return sheet.getContext('2d')
 }
 const skyLayer=layer(),land=layer(),banks=layer(),foreground=layer(),screen=canvas.getContext('2d')
 let ctx=skyLayer
 const extra=H-216
 const horizon=Math.round(extra*.74)
 const scale=(H-horizon)/216
 let seed=4378
 const rnd=()=>((seed=seed*16807%2147483647)/2147483647)
 const pick=list=>list[Math.floor(rnd()*list.length)]
 const box=(x,y,w,h,c)=>{
  ctx.fillStyle=c
  ctx.fillRect(Math.round(x),Math.round(y),Math.round(w),Math.round(h))
 }
 const sky=ctx.createLinearGradient(0,0,0,148+horizon)
 ;['#509eea','#83c7fc','#bce5ff','#fff1bb'].forEach((c,i)=>sky.addColorStop(i/3,c))
 box(0,0,W,H,sky)
 const wide=W/H>1.38
 const sun=Math.round(W*(wide ? .907:.812))
 for(const s of [68,53,41,33,25])box(sun-s/2,Math.round((wide ? .126 : .145)*H)-s/2,s,s,s===25?'#fffde1':'#fffae338')
 function cloud(x,y,s){
  for(const [dx,dy,w,h] of [[0,0,52,6],[12,-5,26,6],[30,-10,24,14],[50,-3,15,8],[68,4,12,2],[-13,1,9,3]]){
   box(x+dx*s,y+dy*s,w*s,(h+2)*s,'#d4edff')
   box(x+dx*s,y+dy*s,w*s,h*s,'#fffef5')
  }
 }
 ctx=land
 land.translate(0,horizon)
 land.scale(1,scale)
 // Snow lines and shaded rock faces behind the forest.
 for(let layer=0;layer<2;layer++){
  let drift=0
  for(let x=0;x<W;x+=4){
   drift=drift*.9+(rnd()-.48)*7
   const u=x/W
   const mass=(mid,width)=>Math.max(0,1-Math.abs(u-mid)/width)
   const rise=layer?34*mass(.26,.18)+26*mass(.74,.23):63*mass(.18,.18)+37*mass(.25,.06)+45*mass(.89,.19)+22*mass(.68,.18)
   const y=4*Math.floor((128+layer*13-rise*(1+extra/700)+drift)/4)
   box(x,y,4,160-y,layer?pick(['#759eb8','#739bb7','#769bb1']):pick(['#92b7d2','#96bcd7','#9ac0da']))
   if(!layer&&y<95)box(x,y,4,Math.max(4,Math.floor((100-y)*rnd()/4)*4),pick(['#d8ebf9','#e6f5ff','#bcd7eb']))
  }
 }
 for(let x=0;x<W;x+=3){
  const y=136+Math.round(8*Math.sin(x/28)+rnd()*5)
  box(x,y,4,38,'#5d9a97')
  box(x+1,y-4,2,7,'#5d9a97')
 }
 const lake=ctx.createLinearGradient(0,145,0,216)
 lake.addColorStop(0,'#81d7e6');lake.addColorStop(1,'#3284c7')
 box(0,149,W,70,lake)
 for(let i=0;i<W*.75;i++)box(rnd()*W,150+rnd()*66,1+rnd()*10,1,pick(['#c7f2f8a6','#408ec78c','#adf6f451']))
 // Split the static layers at the lake and waterfall for animated highlights.
 for(const layer of [banks,foreground]){
  layer.translate(0,horizon)
  layer.scale(1,scale)
 }
 ctx=banks
 const waterfallX=Math.round(Math.round(W*.27)*(W<300 ? .65 : .51))
 // Mirror the drawing coordinate system, but vary elevation and vegetation.
 function bank(right){
  ctx.save()
  if(right){ctx.translate(W,0);ctx.scale(-1,1)}
  const zoom=Math.min(1,Math.max(.64,W/455))
  function crown(x,y,w,h,colors){
   const l=Math.floor(w*.64)
   box(x,y,w,h,colors[1])
   box(x,y,l,h,colors[0])
   box(x,y,w,2,colors[2])
   for(let i=0;i<w*h/7;i++){
    const a=rnd()*w,b=rnd()*h
    box(x+a,y+b,1+rnd()*2,1+rnd()*1.5,colors[a>l?pick([0,1,3]):pick([0,1,2])])
   }
  }
  const spruce=(x,y,h,far)=>{
   const r=Math.max(2,Math.round(h/14))
   const shades=far?['#357770','#2c6661','#578d6b','#22595a']:['#22583c','#164634','#458047','#123e33']
   box(x-r/2,y-h*.9,r,h*.9,far?'#325750':'#49362a')
   for(let i=4;i>=0;i--){
    const a=(i+1)*r*.69
    crown(Math.round(x-a),Math.floor(y-h+i*r*2.28),Math.ceil(a*2),r*2.8,shades)
   }
  }
  const cliff=(x,y,w,h)=>{
   const rows=Math.ceil(h/7)
   for(let k=0;k<rows;k++)for(let j=0;j<w;j+=7){
    const px=x+j,py=y+7*k
    box(px,py,7,7,pick(['#66777a','#63727a','#788083','#7f8786','#646b70']))
    for(let i=0;i<4;i++)box(px+rnd()*5,py+rnd()*5,2,2,pick(['#38475733','#d1cbb12b']))
   }
   box(x,y,w,6,'#795137')
   box(x,y+6,w,3,'#313d3955')
   box(x,y-2,w,4,'#70a53c')
   box(x,y-2,w,1,'#a2ca51')
   for(let j=0;j<w;j+=2)box(x+j,y+2,2,rnd()*3,'#558030')
  }
  const width=Math.round(W*(right ? .27 : .23))
  for(let i=0;i<width;i+=7){
   const top=Math.round( (right?95:110) + ((i/width)**2)*51 + 4*Math.sin(i/15) )
   cliff(i,top,7,158-top)
   if(rnd()<.56)spruce(i,top-1,16+rnd()*20,true)
  }
  if(right){
   const x=waterfallX
   cliff(x-22,103,47,52)
   for(let i=0;i<14;i++){
    const a=x+3+i
    box(a,102,1,55,pick(['#5bc6eb','#87e4fa','#369dd8','#45b4e6']))
    box(a,102+rnd()*35,1,6+rnd()*10,'#d5fcffa8')
   }
   for(let i=0;i<25;i++)box(x+rnd()*19,151+rnd()*6,3,2,'#e6ffffbb')
   ctx.restore()
   ctx=foreground
   ctx.save()
   ctx.translate(W,0)
   ctx.scale(-1,1)
   spruce(x-10,101,33,true)
  }
  for(let k=0;k<8;k++){
   const y=153+k*9,x=Math.round(W*(.39+.09*Math.sin(k*1.1+(right?3.14:0))-.019*k))
   const shade=k<3?'#659e34':'#598b2c'
   box(0,y+5,x,6,'#66513c')
   box(0,y+2,x,5,shade)
   box(0,y,x,4,k>=3?'#91bd36':'#97bf47')
   box(x,y+5,6,4,'#e3ca81')
   for(let j=0;j<x/3;j++)box(x*rnd(),y+rnd()*6,1+rnd()*4,1,pick(['#ece24a6b','#386d306b']))
   if(k<3)for(let j=0;j<4;j++){
    const near=x*(.38+rnd()*.52)
    if(!right||near>width*.66)spruce(near,y,16+rnd()*22,true)
   }
  }
  // Foreground ledges and blocky oak canopies.
  for(let k=0;k<4;k++){
   const x=Math.floor(W*(.145+k*.043+(right ? .018 : 0)))
   const y=160+k*15+(right?6:0)
   cliff(0,y,x,55)
   box(0,y-7,x,7,'#93c842')
   for(let i=0;i<x/3;i++){
    const a=rnd()*(x-4)
    box(a,y-7+rnd()*6,3,1,pick(['#71ac30','#b6d545','#59932b']))
    if(rnd()<.28){
     box(a,y-10,1,5,'#407b1d');box(a+1,y-11,1,4,'#699826')
    }
   }
   if(k>0)for(let i=0;i<k;i++){
    const a=x-5-rnd()*x*.32
    box(a,y-12,1,8,'#396b24')
    box(a-2,y-9,2,2,'#4a8525')
    const petal=pick(['#fffcdf','#ffdf22','#ff4c26','#e52b24'])
    box(a-2,y-14,5,3,petal);box(a-1,y-15,3,5,petal);box(a,y-14,1,2,'#ffab18')
   }
  }
  if(!right)spruce(W*.135,157,53*zoom,false)
  const x=Math.floor(W*(right ? .057 : .042)),y=right?172:158
  const top=y-(right?81:99)*zoom
  box(x-10,top,20,y-top,'#573820');box(x+2,top,8,y-top,'#86552f')
  for(let k=0;k<32;k++)box(x-9+rnd()*16,top+rnd()*(y-top-14),2,14,pick(['#36271955','#a5744636']))
  const spread=Math.min(zoom,W/360)
  const green=['#397822','#215523','#72a626','#123f28']
  for(const [dx,dy,w,h] of [[-48,6,96,31],[22,-9,46,32],[-60,-18,86,35],[-35,-40,78,33]]){
   crown(x+Math.round(dx*spread),Math.round(top+dy*zoom),Math.round(w*spread),Math.round(h*zoom),green)
  }
  crown(-15,y+5,Math.round(85*zoom),24,green)
  crown(-9,193,Math.round(98*zoom),25,['#3c7626','#2a6027','#86b82e','#174927'])
  ctx.restore()
 }
 bank(false);bank(true)
 const glints=Array.from({length:Math.ceil(W/4)},()=>[rnd()*W,150+rnd()*65,2+rnd()*9,rnd()*6])
 const motes=Array.from({length:Math.ceil(W/12)},()=>[rnd()*W,rnd()*H,rnd()*6])
 ctx=screen
 return time=>{
  ctx.drawImage(skyLayer.canvas,0,0)
  const drift=(x,y,s,speed)=>cloud(((x+speed*time+100)%(W+220))-100,y,s)
  drift(-17,H*.15,1.05,3)
  drift(W*.23,H*.245,.63,2)
  drift(W*.52,H*.06,.58,1.3)
  drift(W*.88,H*.29,.97,2.4)
  drift(W*.60,H*.46,.81,3.4)
  drift(W*.03,H*.42,.68,1.8)
  // A flock crosses the sky at a different speed from the clouds.
  const lead=(time*7+W*.32)%(W+72)-14
  for(const [i,[dx,dy]] of [[0,0],[-9,-5],[-12,4],[-22,7]].entries()){
   const x=lead+dx,y=H*(wide ? .07 : .184)+dy+Math.sin(time*1.8+i)
   const wing=Math.sin(time*4+i)>.15?1:-1
   box(x,y,2,1,'#385479')
   box(x-2,y+wing,2,1,'#385479')
   box(x+2,y+wing,2,1,'#385479')
  }
  ctx.drawImage(land.canvas,0,0)
  for(const [x,y,len,phase] of glints){
   const wave=Math.sin(time*2+phase)
   box(x+wave*3,horizon+y*scale,len*(wave+1)/2,1,'#edffffa8')
  }
  ctx.drawImage(banks.canvas,0,0)
  const falls=W-waterfallX-17
  ctx.save()
  ctx.beginPath()
  ctx.rect(falls,horizon+102*scale,14,55*scale)
  ctx.clip()
  for(let j=0;j<14;j++){
   const y=94+((time*29+j*23)%63)
   box(falls+j,horizon+y*scale,1,scale*(4+j%7),'#e1ffffac')
  }
  ctx.restore()
  ctx.drawImage(foreground.canvas,0,0)
  for(const [x,y,phase] of motes){
   const alpha=Math.sin(time*1.4+phase)
   if(alpha<.1)continue
   ctx.globalAlpha=alpha*.83
   const a=x+5*Math.cos(time*.65+phase),b=(H+y-(time*4)%H)%H
   box(a,b,1,1,'#ffffce')
   if(alpha>.8&&phase<2){
    box(a-1,b,3,1,'#ffeb8799')
    box(a,b-1,1,3,'#fff2a899')
   }
  }
  ctx.globalAlpha=1
 }
}

function animateValley(canvas){
 return animateLandscape(canvas,()=> {
  const ratio=canvas.clientWidth/canvas.clientHeight
  if(!Number.isFinite(ratio)||!ratio)return
  const h=Math.min(520,Math.max(216,Math.round(186/ratio)))
  return [Math.min(1440,Math.max(1,Math.round(h*ratio))),h]
 },valleyScene)
}

// One visible canvas per route. Also stop the clock when the tab is hidden.
function animateLandscape(canvas,dimensions,scene){
 const reduced=matchMedia('(prefers-reduced-motion: reduce)')
 let draw,frame,visible=false,last=0,time=0
 function tick(now){
  if(now-last>=48){
   time+=Math.min(100,now-last)/1000
   last=now
   draw(time)
  }
  frame=requestAnimationFrame(tick)
 }
 function sync(){
  cancelAnimationFrame(frame)
  if(visible&&draw&&!reduced.matches&&!document.hidden)frame=requestAnimationFrame(tick)
 }
 function size(){
  const size=dimensions()
  if(!size)return
  const [w,h]=size
  if(draw&&canvas.width===w&&canvas.height===h)return
  draw=scene(canvas,w,h)
  draw(time)
  sync()
 }
 const resize=new ResizeObserver(size)
 const view=new IntersectionObserver(([entry])=>{visible=entry.isIntersecting&&canvas.isConnected;sync()})
 size()
 resize.observe(canvas)
 view.observe(canvas)
 reduced.addEventListener('change',sync)
 document.addEventListener('visibilitychange',sync)
 return ()=>{
  visible=false
  cancelAnimationFrame(frame)
  view.disconnect()
  resize.disconnect()
  reduced.removeEventListener('change',sync)
  document.removeEventListener('visibilitychange',sync)
 }
}
