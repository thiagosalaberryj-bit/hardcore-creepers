function animateBanner(canvas,page){
 if(page==='libro')return animateLandscape(canvas,()=>[568,216],valleyScene)
 return animateLandscape(canvas,()=>[544,118],(surface,w,h)=>bannerScene(surface,w,h,page))
}

function bannerScene(canvas,w,h,page){
 canvas.width=w
 canvas.height=h
 const ctx=canvas.getContext('2d')
 const lights=[],towers=[]
 let seed=535
 const rand=n=>{seed=seed*16807%2147483647;return Math.floor(n*seed/2147483647)}
 function box(x,y,a,b,c){
  ctx.fillStyle=c
  ctx.fillRect(Math.floor(x),Math.floor(y),a,b)
 }
 function sky(colors){
  colors.forEach((c,i)=>box(0,i*h/colors.length,w,Math.ceil(h/colors.length),c))
 }
 function glow(x,y,color){
  for(let i=4;i>0;i--)box(x-7*i,y-7*i,i*14,i*14,color+'22')
  box(x-5,y-5,10,10,color)
 }
 function ridge(base,amp,col,snow){
  for(let x=0;x<w;x+=3){
   const y=base-amp*Math.abs(Math.sin(x/48+base)+.37*Math.sin(x/13))+rand(4)
   box(x,y,3,h,col)
   if(snow&&y<base-amp*.88)box(x,y,3,4+rand(9),snow)
  }
 }
 function pine(x,y,n){
  box(x-2,y-n,4,n,'#302834')
  for(let j=1;j<=5;j++){
   const width=2+Math.round(j*n/28)
   box(x-width,y-n+j*n/8,width*2,Math.ceil(n/6),'#183437')
   box(x-width,y-n+j*n/8,width,Math.ceil(n/8),'#296250')
   box(x-width,y-n+j*n/8,width+3,3,'#badde5')
  }
 }
 function torch(x,y){
  lights.push([x,y+6])
  box(x-1,0,2,y,'#282437')
  box(x-5,y,10,14,'#20192a')
  box(x-3,y+2,6,9,'#ef842d')
  box(x-2,y+3,4,6,'#fff4a9')
  box(x-12,y-4,24,22,'#ffd56f24')
 }
 if(page==='dias'){
  sky(['#654990','#a16ba9','#ea8893','#ffaf73','#ffd28c','#fff4bc'])
  glow(108,51,'#fff9bd')
  for(let i=0;i<30;i++)box(rand(w),rand(56),10+rand(50),2+rand(3),'#ffe3af60')
  ridge(90,23,'#ab6178')
  ridge(107,36,'#70476a')
  for(let x=0;x<w;x+=4){
   const y=97-22*Math.cos(x/84)+rand(4)
   box(x,y,4,60,'#432e4e')
   box(x,y,4,4,'#ed9850')
   if(rand(3)===0)box(x,y-4,2,6,'#ffbe65')
  }
  for(const x of [30,59,438,470,514]){
   const y=65+rand(15)
   box(x,y-19,5,48,'#38294b')
   box(x-16,y-27,38,18,'#632653')
   box(x-10,y-33,25,9,'#9a4053')
   box(x-16,y-27,9,4,'#da624d')
  }
 }else if(page==='instalar'){
  sky(['#2d72c5','#488fe0','#68b6ed','#8ed6f9','#d9f3ff'])
  for(let i=0;i<20;i++)box(rand(w),rand(60),30+rand(40),3+rand(5),'#d0f2ff9c')
  ridge(93,40,'#637ea2','#d6f0ff')
  ridge(105,34,'#3c5771','#93bddc')
  ridge(117,16,'#82a8ba','#e7fcff')
  for(let x=0;x<w;x+=13)if(Math.abs(x-w/2)>106)pine(x,102+rand(12),35+rand(59))
 }else if(page==='config'){
  sky(['#141223','#25223b','#39304d','#524062'])
  for(let x=0;x<w;x+=10){
   const n=9+rand(38)
   box(x,0,10,n,'#1d192d')
   box(x,h-n,10,n,'#3e3454')
   box(x,h-n,10,3,'#645077')
   if(rand(4)===0)box(x,h-n+8,3,4,'#bf7ae3')
  }
  for(const x of [20,147,390,517]){
   box(x,0,13,h,'#291d26')
   box(x+2,0,4,h,'#694432')
   box(x-5,21,23,8,'#573a33')
  }
  box(0,11,w,11,'#392329')
  box(0,14,w,5,'#694734')
  for(const x of [60,118,429,490])torch(x,36+rand(26))
  for(const x of [77,448])for(let i=0;i<7;i++){
   const a=x+rand(32),b=58+rand(39)
   box(a,b,8,62,'#7c43c3');box(a,b,3,43,'#c483ff');box(a+2,b-4,4,5,'#ecd7ff')
  }
 }else{
  sky(['#101932','#172749','#233b64','#324c78','#4a6290','#677b9c'])
  for(let i=0;i<100;i++){
   const size=i%6===0?2:1
   box(rand(w),rand(78),size,size,'#d9e6ffa8')
  }
  glow(365,43,'#dceaff')
  ridge(103,29,'#23365a')
  ridge(114,24,'#182542')
  for(const x of [16,107,395,486])towers.push([x,x===16||x===486?67:61])
 }

 // Cache the landscape behind the moving elements.
 const backdrop=document.createElement('canvas')
 backdrop.width=w
 backdrop.height=h
 backdrop.getContext('2d').drawImage(canvas,0,0)
 const motes=Array.from({length:96},()=>[rand(w),rand(h),rand(60)/10])
 function glint(x,y,color){
  box(x-1,y,3,1,color)
  box(x,y-1,1,3,color)
 }
 function tower(x,y,time){
  // Cool light on the edges facing the moon, warm light inside the slit.
  const left=x<365
  box(x,y,42,h,'#161932')
  for(let j=0;j<9;j++){
   const row=y+j*7+1
   box(x+2,row,38,6,j%2?'#363758':'#414264')
   box(x+(left?2:33),row,7,6,'#292b4b')
   box(x+(left?38:2),row,2,6,'#59648b')
   box(x+10+j%2*16,row,1,6,'#21233e')
  }
  box(x-1,y,44,6,'#282b4a')
  box(x-1,y,44,1,'#6979a3')
  box(x,y+5,42,2,'#151932')
  for(let i=0;i<4;i++){
   const a=x+i*12
   box(a,y-7,6,11,'#464d72')
   box(a,y-7,6,1,'#8595bc')
   box(a+(left?5:0),y-6,1,10,'#65759c')
  }
  box(x+15,y+9,12,18,'#17152c')
  box(x+17,y+11,8,14,'#b66843')
  box(x+18,y+12,6,12,'#ffc269')
  const pulse=Math.round(Math.sin(time*3+x)+.4*Math.sin(time*7+y))
  box(x+19,y+14+pulse,4,8,'#ffedac')
  box(x+14,y+27,14,2,'#75617a')
 }
 function pennant(x,y,time){
  // The hoist stays fixed while the wave travels towards the forked tip.
  box(x-1,y-2,3,33,'#13152b')
  box(x,y,1,32,'#7784a7')
  box(x-2,y-3,5,4,'#1d203c')
  box(x-1,y-3,3,3,'#a58c78')
  box(x-1,y-3,3,1,'#d9c6a9')
  const phase=time*3.4+x
  for(let i=0;i<33;i++){
   const wave=phase-i*.29
   const top=y+1+Math.round(i/34*(Math.sin(wave)*2.6+Math.sin(phase*.7)*1.1))
   const fold=Math.cos(wave)
   // Indigo in shaded folds, muted wine on the ridges and a thin moonlit seam.
   const color=fold>.5?'#a13a57':fold>0?'#84294d':fold>-.55?'#632147':'#451d40'
   const cut=Math.max(0,i-25)
   const u=x+2+i
   box(u,top,1,1,fold>0?'#c0748b':'#8c4c70')
   box(u,top+1,1,7-cut,color)
   box(u,top+8+cut,1,8-cut,color)
   box(u,top+16,1,1,'#2e1837')
   const d=Math.abs(i-10)
   if(d<=4)box(u,top+4+d,1,9-2*d,fold>0?'#d2c1bf':'#a296ae')
   if(d<=1)box(u,top+7+d,1,3-2*d,color)
  }
 }
 return time=>{
  ctx.drawImage(backdrop,0,0)
  for(const [x,y] of lights){
   const pulse=Math.sin(time*3+x)+.45*Math.sin(time*7+y)
   ctx.globalAlpha=.16+.05*pulse
   box(x-8,y-8,17,17,'#ffb82f')
   box(x-4,y-5,9,11,'#ffdc4c')
   ctx.globalAlpha=1
   box(x-1,y-2+pulse,3,4,'#fffacf')
  }
  for(const [x,y,p] of motes){
   const drift=Math.sin(time*1.4+p)
   if(page==='instalar'){
    const size=p>4?2:1
    box((x+time*5+drift*3+w)%w,(y+time*(7+p))%h,size,size,'#f5fdffdb')
   }else if(page==='dias'){
    if(p>2)continue
    const u=(x+time*(10+p*4))%w,v=(y+time*6+drift*4+h)%h
    box(u,v,3,1,p>1?'#ffb54d':'#ed6845')
    box(u+(drift>0?2:0),v-1,1,1,'#ffdb85')
   }else if(page==='config'){
    if(p>2.3)continue
    const rise=(y+time*(5+p))%h
    ctx.globalAlpha=Math.sin(Math.PI*rise/h)*(.65+.3*drift)
    glint(x+drift*3,h-rise,p>1?'#e1adff':'#a465f6')
   }else if(y<70&&p<3){
    ctx.globalAlpha=Math.max(0,Math.sin(time*(1+p*.5)+x))
    glint(x,y,'#fff9ba')
   }
  }
  ctx.globalAlpha=1
  if(page==='logros'){
   const t=time%9
   if(t<1.6){
    const x=375-t*112,y=22+t*28
    for(let i=0;i<7;i++)box(x+i*3,y-i,3,1,'#fff2ae88')
    glint(x,y,'#ffffff')
   }
   // The sky and the flagpoles are both behind the battlements.
   for(const [x,y] of towers)pennant(x+15,y-30,time)
   for(const [x,y] of towers)tower(x,y,time)
  }
 }
}
