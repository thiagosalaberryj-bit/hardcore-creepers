// Paint at the same pixel scale as the other wiki headers. Keep the middle
// clear for the title, even in portrait, and never stretch the circular cores.
function animateEventBanner(canvas,first){
 const ids=guide.events.map(e=>e.id)
 const start=ids.indexOf(first)
 return animateLandscape(canvas,()=>{
  if(!canvas.clientHeight)return
  return [Math.round(118*canvas.clientWidth/canvas.clientHeight),118]
 },(surface,w,h)=>{
  surface.width=w
  surface.height=h
  const ctx=surface.getContext('2d')
  const scene=i=>eventSky(ids[(start+i)%ids.length],w,h)
  let current=scene(0),next,index=0
  return time=>{
   const i=Math.floor(time/8),fade=Math.max(0,time%8-7)
   if(i!==index){
    current=next||scene(i)
    next=null
    index=i
   }
   ctx.drawImage(current(time),0,0)
   if(fade){
    next??=scene(i+1)
    ctx.globalAlpha=fade*fade*(3-2*fade)
    ctx.drawImage(next(time),0,0)
    ctx.globalAlpha=1
   }
  }
 })
}

function eventSky(id,w,h){
 function layer(){
  const sheet=document.createElement('canvas')
  sheet.width=w
  sheet.height=h
  return sheet.getContext('2d')
 }
 const background=layer(),frame=layer()
 let ctx=background,seed=431+id.charCodeAt(0)
 const rand=n=>Math.floor(n*(seed=seed*16807%2147483647)/2147483647)
 const {sin,cos,abs,round,floor,PI}=Math
 const left=round(w*(w<480 ? .135 : .165)),right=w-left
 const forest=id==='forest',mist=id==='mist',sand=id==='sand',cave=id==='depths'
 const storm=id==='storm',visitors=id==='visitors',collapse=id==='collapse',horizon=id==='horizon'
 const effects=[]
 function box(x,y,a,b,c){
  ctx.fillStyle=c
  ctx.fillRect(round(x),round(y),round(a),round(b))
 }
 function line(x,y,u,v,c,size=1){
  const steps=Math.max(1,Math.ceil(Math.max(abs(x-u),abs(y-v))))
  for(let i=0;i<=steps;i++)box(x+(u-x)*i/steps,y+(v-y)*i/steps,size,size,c)
 }
 function glow(x,y,r,c){
  for(let n=3;n;n--)box(x-r*n,y-r*n,2*r*n,2*r*n,c+'18')
 }
 function sun(x,y,r,c){
  glow(x,y,r,c)
  box(x-r,y-r,r*2,r*2,c)
 }
 // Paint a seamless strip once per depth. Move the strips independently
 // with the wind so that nearer clouds overtake the distant ones.
 function cloudBelt(base,depth,wind,[shadow,body,edge,light]){
  const strip=document.createElement('canvas')
  strip.width=512
  strip.height=base+depth+9
  const brush=strip.getContext('2d')
  function band(x,y,width,height,ink){
   brush.fillStyle=ink
   const start=(x+strip.width)%strip.width
   brush.fillRect(start,y,width,height)
   if(start+width>strip.width)brush.fillRect(start-strip.width,y,width,height)
  }
  if(base<depth)band(0,0,strip.width,base+1,shadow)
  for(let x=0;x<strip.width;){
   const size=29+rand(45),y=base+rand(depth)
   const height=6+rand(9),half=floor(size*.48)
   band(x-5,y-height,size+9,height,body)
   band(x+5,y-height-4,half,6,shadow)
   band(x+half-4,y-height-2,half,5,shadow)
   band(x+3,y-3,size-6,5,body)
   band(x+half-8,y-2,half,6,body)
   band(x-6,y,size-5,2,edge)
   band(x+half-10,y+2,half+5,2,edge)
   band(x+half-6,y+4,half-6,1,light)
   band(x+1,y,6+rand(12),1,light)
   band(x-8,y-4,half+1,2,shadow)
   if(rand(3))band(x-12,y+7,8+rand(22),1,edge)
   x+=size-9+rand(14)
  }
  effects.push(t=>{
   const offset=round(t*wind)%strip.width
   for(let x=-offset;x<w;x+=strip.width)ctx.drawImage(strip,x,0)
  })
 }
 function ridge(base,amp,ink,lit=ink){
  const phase=rand(80)
  let rough=0
  for(let x=0;x<w;x+=3){
   rough=.8*rough+rand(5)-2
   const top=base-amp*abs(sin(x/65+phase)+.28*cos(x/21))+rough
   box(x,top,3,h,ink)
   box(x,top,3,3,lit)
  }
 }
 function fir(x,y,size,dark,mid,tip){
  const side=x<w/2?1:-1
  box(x-1,y-size,3,size,dark)
  for(let i=0;i<5;i++){
   const a=y-size+round(i*size*.15),r=round(size*(.057+i*.034))
   box(x-r,a+2,2*r+1,size*.18,dark)
   box(x-r+1,a,2*r-1,4,mid)
   box(x+(side>0?0:-r),a+2,r+1,size*.10,mid)
   box(x+side*(r-2),a+2,3,2,tip)
   if(i>1)box(x-r-2,a+6,2*r+5,3,dark)
  }
 }
 // Offset square clumps give deciduous trees a leafy outline and shaded undersides.
 function leaves(x,y,r,dark,mid,lit){
  for(let i=0;i<8;i++){
   const a=x-r+rand(r*2),b=y-rand(r)+rand(6),s=6+rand(8)
   box(a,b,s,s,dark)
   box(a,b,s-2,s*.55,mid)
   box(a+rand(4),b,3+rand(4),2,lit)
  }
 }
 function pool(y,source,base,light){
  box(0,y,w,h-y,base)
  box(0,y,w,2,light+'60')
  for(let i=0;i<w*.75;i++){
   const x=rand(w),v=rand(h-y)
   box(x,y+v,2+rand(17),1,abs(x-source)<rand(28)+v*.43?light:'#abdbff28')
  }
  effects.push(t=>{
   for(let i=0;i<12;i++){
    const a=t*2+i*7
    box(source-13+sin(a)*13,y+3+i*7%(h-y-3),3+8*abs(cos(a)),1,light)
   }
  })
 }
 const sky={
  forest:['#153d3d','#215344','#35795b','#6c9f62','#aec66b','#f5da89'],
  sand:['#873b53','#c04f3c','#e7723e','#ff9f4b','#ffc864','#ffe49c'],
  mist:['#281c46','#4d285f','#713883','#ad56b1','#e889db','#fab3ec'],
  visitors:['#0a102b','#121e43','#182e58','#22436a','#41708e','#73a5aa'],
  depths:['#060d1d','#0b1529','#0c2439','#0e3947','#165969','#2d8991'],
  storm:['#0a152b','#1c2a49','#244267','#32648c','#508ba5','#82c3cf'],
  horizon:['#06061b','#130f2e','#251441','#47235e','#6f4191','#b778e0'],
  collapse:['#060e22','#0d2247','#163863','#175193','#347cc0','#4aaccd']
 }[id]
 sky.forEach((ink,i)=>box(0,16*i,w,h,ink))
 if(visitors||horizon){
  for(let i=0;i<w/4;i++)box(rand(w),rand(70),1+rand(2),1,'#fff8ef91')
 }

 if(forest){
  // A dry forest floor and the opening in the canopy share a vanishing point.
  sun(right,31,9,'#fff7c1')
  for(let k=0;k<2;k++){
   const ink=k?'#2a6248':'#498054'
   for(let x=rand(14);x<w;x+=15+rand(26)){
    if(abs(x-right)<26)continue
    const y=17+rand(34),r=4+rand(7)
    box(x,0,r,93,ink)
    box(x+(x>right?0:r-2),0,2,85,k?'#518948':'#6c9854')
    line(x,y,x-14,y-16,ink,4)
    line(x+2,y+14,x+16,y-2,ink,4)
    leaves(x,y-10,13,ink,ink,k?'#3c7543':'#6c9854')
   }
   ridge(94+9*k,9,k?'#286145':'#598b47',k?'#579843':'#94b150')
  }
  for(let y=86;y<h;y+=2){
   const r=4+(y-86)*.75,x=right-r+sin(y/8)*7
   box(x,y,r*2,2,'#b1a353')
   box(x+rand(r),y,rand(r),1,'#e7ca68')
  }
  for(let k=-2;k<=2;k++)for(let y=0;y<106;y++)
   box(right+k*13+(38-y)*.49,y,4+(y+30)*.055,1,k%2?'#fff49528':'#fffbad51')
  for(const dir of [1,-1]){
   const x=dir===1?12:w-12
   box(x-10,0,20,h,'#142d29')
   box(x+dir*5,0,4,h,'#35503a')
   for(let i=0;i<14;i++)box(x-9+rand(15),rand(100),2,15+rand(20),'#0c2425')
   for(const a of [24,42,64])line(x,74-a*.35,x+dir*a,24-a*.25,'#162f28',7)
   line(x,86,x+dir*34,111,'#142d29',9)
   for(let n=0;n<5;n++)leaves(x+dir*n*14,24+rand(10)-n*3,13,'#132f28','#1d5138','#468434')
  }
  for(let x=0;x<w;x+=14){
   if(abs(x-right)>34)leaves(x,13+rand(7),10,'#183d31','#27623b','#54853b')
   if(abs(x-right)>33)leaves(x,109+rand(10),10,'#0a2c26','#155038','#68983c')
  }
  leaves(left,95,17,'#0d3027','#1a4a2b','#487a32')
  effects.push(t=>{
   const x=left+round(7*sin(t*.85))
   box(x-11,87,21,15,'#091c1d')
   if((t+.4)%3.9>.16){
    glow(x,92,3,'#ffae26')
    for(const k of [-6,1])box(x+k,92,4,2,'#ffcf52')
   }
   for(let i=0;i<12;i++){
    const a=t+i*5,u=(i*83+sin(a)*5+w)%w,v=68+sin(a*.7)*19
    if(cos(a)>.1){
     glow(u,v,2,'#ffe075')
     box(u,v,2,2,'#fff79b')
    }
    const y=(i*21+t*12)%102
    box((i*97+sin(y*.12+i)*7+w)%w,y,4,2,i%2?'#afce51':'#5d963c')
   }
  })
 }else if(mist){
  // The swamp is open water with low, spreading mangroves, exposed roots and vines.
  sun(right-11,31,10,'#ffe2f3')
  function mangrove(x,y,r,ink,leaf,edge){
   for(let i=-2;i<=2;i++){
    const u=x+i*r*.54
    line(x,y-34,u,y-49-abs(i)*3,ink,4)
    box(u-6,y-55,r*.64,11,leaf)
    box(u-6,y-56,r*.64,3,edge)
    box(u-4,y-57-rand(7),r*.56,9,leaf)
    box(u-3,y-56,6,2,edge)
    const a=u+rand(10)
    box(a,y-46,2,9+rand(21),leaf)
    line(x,y-16,x+i*7,y-8,ink,4)
    box(x+i*7,y-8,4,11,ink)
   }
   box(x-2,y-45,8,33,ink)
   box(x-1,y-37,2,20,leaf)
  }
  for(let x=8;x<w;x+=45+rand(40)){
   if(abs(x-right)>41)mangrove(x,94+rand(11),20,'#623076','#713985','#8b509f')
  }
  pool(79,right,'#42214d','#f797e6')
  mangrove(left,89,26,'#241430','#382049','#533058')
  mangrove(w-12,95,22,'#1b1631','#352046','#5a3357')
  for(let i=0;i<w/14;i++){
   const x=rand(w),y=89+rand(29)
   box(x,y,10,3,'#151631');box(x,y,8,1,'#417455')
   if(i%4===0)box(x+2,y-3,4,3,'#ffa4dc')
  }
  for(const x of [0,w-18]){
   box(x,0,18,h,'#150f28')
   for(let i=0;i<13;i++){
    const a=x+(x?1:-1)*(rand(20)-29),b=12+rand(36)
    box(a,0,9,8+rand(11),'#190e2a')
    box(a,0,2,b,'#190e2a');box(a-1,b,4,5,'#301d3c')
   }
  }
  for(const x of [left+28,right-30])glow(x,99,5,'#c4ff4b')
  effects.push(t=>{
   for(let i=0;i<16;i++){
    const x=(i*71+t*(5+i%3))%(w+110)-110,y=67+i*17%28+sin(t+i)*3
    box(x,y,49+i*3,5,'#ffb0fa26')
    box(x+12,y-3,32,3,'#fda5f824')
   }
   for(const x of [left+28,right-30]){
    box(x-8,98,18,2,'#b6e765')
    for(let i=0;i<4;i++){
     const rise=(t*9+8*i)%32,s=9+rise*.53
     const u=x+sin(t+i)*7
     ctx.globalAlpha=.44*(1-rise/32)
     box(u-s*.5,91-rise,s,7,'#bbfc83')
     box(u-s*.25,87-rise,s*.6,4,'#bbfc83')
     ctx.globalAlpha=1
    }
    for(let i=0;i<7;i++){
     const v=(i*11+t*13)%47,r=2+floor(v/9),u=x+sin(i+v*.16)*7
     box(u,97-v,r,r,'#c7ff9566')
     box(u,97-v,r,1,'#daff9fbc')
    }
   }
  })
 }else if(sand){
  sun(left,35,13,'#fff8b8')
  for(let x=-12;x<w;x+=37+rand(45)){
   const y=35+rand(35),width=18+rand(28)
   if(abs(x+width/2-left)<37||abs(x-right)<52)continue
   box(x-6,y+22,width+12,40,'#a54a46')
   box(x,y,width,52,'#aa4440')
   for(const dy of [0,9,24,28]){
    box(x,y+dy,width,4,'#cf5940')
    box(x,y+dy,width*.3,4,'#ff9a4f')
   }
   box(x+width-6,y+3,6,48,'#80354a')
   box(x-2,y,width+4,3,'#ffb35a')
  }
  for(let i=0;i<3;i++)for(let x=0;x<w;x+=3){
   const y=81+13*i+sin(x/51+3*i)*8
   box(x,y,3,42,['#e4803d','#c45339','#923944'][i])
   box(x,y,3,3,['#ffd576','#ffac54','#e66a34'][i])
  }
  function cactus(x,y,k){
   box(x,y-8*k,k*2,8*k,'#453236')
   box(x,y-8*k,k,7*k,'#755136')
   for(const d of [-1,1]){
    const v=y-(4+d)*k
    box(x+(d===1?2:-2)*k,v,d===1?4*k:3*k,k,'#453236')
    box(x+(d===1?5:-2)*k,v-3*k,k,3*k,'#453236')
   }
  }
  cactus(left-22,106,5);cactus(left+33,91,3);cactus(w-15,111,3)
  effects.push(t=>{
   for(let y=16;y<99;y++){
    const f=(99-y)/83,r=3+33*f*f,x=right+sin(4*f+t*1.6)*6+7*f
    const band=(y+t*15)%12
    box(x-r,y,2*r,1,band<4?'#bb5936c9':'#e68a40e6')
    box(x-r,y,r*.34,1,'#ffda7e')
    const s=cos(t*5+y*.55)
    box(x+r*s*.85-r*.16,y,r*.33+1,1,'#ffb954')
    if(band<1)box(x-r-4,y,2*r+6,1,'#ffd172')
   }
   for(let i=0;i<35;i++){
    const f=(i*.39+t*.3)%1,a=t*4+i
    box(right+(10+f*37)*sin(a),95-f*73+4*cos(a),i%5+2,2,i%2?'#8d3842':'#ffd976')
    box((i*43+t*74)%(w+34)-34,56+i*19%60,8+i%24,1,'#fff2989c')
   }
  })
 }else if(visitors){
  sun(right,26,9,'#d1eeff')
  ridge(79,25,'#1b3151')
  for(let x=0;x<w;x+=10+rand(10))fir(x,92,30+rand(29),'#0e213b','#193556','#2f5380')
  box(0,88,w,31,'#0d2134')
  for(let y=95;y<h;y++)box(left-5-(y-95)*1.4,y,10+(y-95)*1.25,1,'#89644c')
  for(let x=0;x<w;x+=17){
   if(abs(x-left)<40)continue
   box(x,82,3,18,'#090e20')
   box(x,82,3,1,'#48758b')
   box(x,87,17,3,'#0a1222')
  }
  const x=left
  // Solid gable behind both slopes, with a continuous roof over the side wall.
  box(x+14,25,8,31,'#39273b')
  box(x+13,24,10,3,'#885a4b')
  box(x-29,54,64,44,'#321e2a')
  for(let y=55;y<98;y+=5){
   box(x-26,y,52,4,'#864736')
   box(x+28,y,6,4,'#542f30')
   box(x-28,y,3,4,'#5e3527')
  }
  for(let i=0;i<=10;i++){
   const y=26+i*3
   box(x-3*i,y,6*i+2,3,i%2?'#8c492f':'#77402d')
   box(x+3*i,y,11,3,'#18233e')
   box(x+3*i+4,y,7,2,'#2e4769')
   for(const side of [-1,1]){
    box(x+side*3*i-3,y,7,6,'#1c253f')
    box(x+side*3*i-3,y,7,2,side<0?'#80abc1':'#5884a4')
   }
  }
  box(x-32,58,72,3,'#211a27')
  box(x-28,61,56,3,'#4f2a29')
  box(x+30,61,2,8,'#241829')
  glow(x+31,72,4,'#ffa638')
  box(x+28,68,7,9,'#251929')
  box(x+29,69,5,6,'#ff9739')
  box(x+30,70,3,4,'#ffed97')
  box(x-10,96,20,3,'#442a30')
  box(x-12,99,24,2,'#644239')
  box(x-7,71,14,27,'#361b20')
  box(x-4,74,8,23,'#a45832')
  box(x+1,84,2,2,'#ffda65')
  for(const [u,v] of [[x-17,74],[x+17,74],[x,48]]){
   glow(u,v,6,'#ff9224')
   box(u-6,v-7,12,14,'#421d25')
   for(const i of [-5,1])for(const j of [-6,1])box(u+i,v+j,4,5,'#ffd66b')
  }
  for(const u of [0,right+24,w-1])fir(u,113,77,'#080e20','#0b1d2c','#1f425c')
  effects.push(t=>{
   for(let i=0;i<5;i++){
    const v=(t*8+i*6)%30
    box(x+16+v*.48,21-v,6+v*.24,6,'#93abc053')
   }
   for(const [i,u] of [left-37,right-21,right+3].entries()){
    const a=t*1.6+i*4,b=u+sin(a)*8,v=70+10*cos(a*1.3)+i*6
    glow(b,v,5,'#00faff')
    for(let j=1;j<6;j++)box(b+sin(j+a)*3,v-j*2,4,4,'#3eeeff80')
    box(b-2,v-2,7,6,'#17cbff')
    box(b,v-1,3,4,'#e6ffff')
   }
  })
 }else if(cave){
  // Ancient city seen through a broken arch. The distant opening glows
  // through layers of deepslate, with a trail of souls over the sculk.
  const opening=left+6
  const palette=['#d8ffff','#93fafa','#55e0e3','#24b6c7','#198399','#12516a','#102f4e','#0b1b34','#070f24']
  for(let y=0;y<96;y+=2){
   for(let x=0;x<w;x+=2){
    const d=Math.hypot((x-opening)*.86,y-77)
    box(x,y,2,2,palette[Math.min(8,floor(d/10+rand(2)*.14))])
   }
  }
  function ruin(x,y,width,height,lit){
   box(x,y,width,height,'#081328')
   box(x,y,width,2,lit)
   box(x,y,2,height,'#143249')
   for(let j=5;j<height;j+=7)box(x,y+j,width,1,'#10243a')
  }
  for(let x=0;x<w;x+=16+rand(17)){
   if(abs(x-opening)<28)continue
   const y=51+rand(28)
   ruin(x,y,13,97-y,'#25556b')
   ruin(x-2,y-4,17,5,'#248690')
   if(rand(2))box(x+6,y+5,2,6,'#60c3ce')
  }
  for(let x=0;x<w;x+=4){
   const dist=abs(x-opening)
   const y=Math.min(36,4+floor(dist*.55))+rand(9)
   box(x,0,5,y,'#05091b')
   if(rand(3)===0){
    const r=rand(23)
    box(x,y-1,4,r,'#05091b')
    box(x+1,y+r-1,2,5,'#0b2034')
   }
  }
  for(const side of [-1,1])for(let i=0;i<8;i++){
   const x=opening+side*(30+i*4)
   const y=22+i*7+rand(4)
   box(x-4,0,9,y,'#060f23')
   box(x-4,y-4,9,4,'#10485c')
   if(i%2)box(x,y,2,5+rand(11),'#113048')
  }
  pool(83,opening,'#07162b','#6ee5eb')
  for(let i=0;i<4;i++)ruin(opening-18+i*3,81+i*5,36-i*6,4,'#328191')
  for(let x=0;x<w;x+=5){
   if(abs(x-opening)<22)continue
   const y=round(82+14*sin(x/29)+rand(6))
   box(x,y,6,h-y,'#02081a')
   box(x,y,6,4,'#0b3541')
   for(let i=0;i<6;i++)box(x+rand(5),y+rand(15),2,1,rand(4)?'#0c4752':'#18b7b2')
  }
  // Four bone prongs around the shrieker's mouth.
  for(let i=-6;i<=6;i++){
   const y=78+abs(i)*4+rand(4)
   box(right+i*5-2,y,6,h-y,'#06142b')
   box(right+i*5-2,y,6,5,'#0d515a')
   for(let j=0;j<5;j++)box(right+i*5+rand(4)-2,y+rand(30),2,1,'#1aa2a4')
  }
  box(right-20,74,40,10,'#031025')
  box(right-18,71,36,9,'#155967')
  box(right-13,72,26,6,'#070e22')
  for(const side of [-1,1])for(const back of [true,false]){
   const x=right+side*(back?10:16),y=back?68:80
   for(let j=0;j<4;j++){
    const u=x+side*(j<2?j*2:5-j)
    box(u-3,y-j*5,6,6,back?'#407487':'#70bbbf')
    box(u-2,y-j*5,3,5,back?'#78b1af':'#d2f4da')
   }
   box(x-1,y-20,3,5,'#e9ffe7')
  }
  for(const x of [0,w-8]){
   ruin(x,0,10,h,'#08101c')
   for(let j=0;j<5;j++)box(x+(x?1:-1)*j*4,0,6,62-j*9,'#03081a')
  }
  effects.push(t=>{
   for(let j=0;j<3;j++){
    const f=(t*.39+j/3)%1,y=70-f*38,x=right+7*sin(5*f+j)
    ctx.globalAlpha=1-f*f
    glow(x,y,4,'#16efff')
    box(x-4,y-5,9,9,'#0fc6d7')
    box(x-2,y-6,5,7,'#8efaff')
    box(x-2,y+2,5,5,'#35d9e6')
    box(x-2,y-3,2,3,'#084765')
    box(x+2,y-3,2,3,'#084765')
   }
   ctx.globalAlpha=1
   for(let i=0;i<16;i++){
    const y=82-(t*5+i*19)%47
    box(opening+18*sin(i*7+y*.04),y,1,2,'#e0ffff')
   }
  })
 }else if(storm){
  cloudBelt(28,14,9,['#294668','#37587a','#4f83a6','#91c6d4'])
  cloudBelt(15,17,21,['#152c49','#243e62','#40638a','#6d9eb9'])
  cloudBelt(3,17,37,['#080f20','#101d33','#1f3653','#305573'])
  for(let x=0;x<w;x+=38+rand(38)){
   const peak=51+rand(30)
   for(let y=0;y<96-peak;y+=2){
    box(x-y,peak+y,2*y+3,3,y<11?'#d4eeff':'#375778')
    box(x-y*.38,peak+y,y*1.38+3,3,y<8?'#8fbadd':'#1c3554')
   }
  }
  ridge(102,14,'#10253c','#285470')
  for(let x=0;x<w;x+=7+rand(7))fir(x,113,18+rand(17),'#071a27','#0c2436','#315772')
  box(0,108,w,11,'#071a27')
  bolts(left+12,15,left-12,84,0)
  bolts(right-17,13,right+4,87,1.75)
  const rain=Array.from({length:round(w*.42)},()=>[rand(w),rand(130),76+rand(58)])
  effects.push(t=>{
   for(const [u,y,speed] of rain){
    const v=(y+t*speed)%130-12,x=(u-v*.42+w)%w
    line(x,v,x-3,v+7,speed%3?'#cdefff48':'#a5d6ff85')
   }
  })
 }else if(horizon){
  // Starlight streams inward above a dark forest and a silver lake.
  const radius=Math.min(18,round(w*.037))
  const cx=w-Math.max(left,radius*3.4+3),cy=37
  aura(cx,cy,radius,'#bc7aff')
  const grove=Math.max(52,left),large=w>520
  // A low wash of violet follows the ridgeline behind the floating grove.
  for(let x=0;x<w;x+=4){
   const intensity=Math.exp(-(((x-grove)/95)**2))
   for(let y=5;y<85;y+=3){
    const distance=(y-43-6*sin(x/23))/26
    ctx.globalAlpha=.52*intensity*Math.exp(-distance*distance)
    box(x,y,4,3,'#b276fc')
   }
  }
  ctx.globalAlpha=1
  for(let i=0;i<46;i++){
   const x=rand(w),y=rand(71)
   line(x,y,x+Math.sign(x-cx)*rand(4),y+(y-cy)*.06,'#e7c3ff95')
  }
  ridge(91,23,'#4d3168','#ad6ec1')
  ridge(95,18,'#2a2050','#573870')
  for(let x=0;x<w;x+=6+rand(6))fir(x,95,10+rand(14),'#110f2d','#251b44','#6d4276')
  pool(93,cx,'#211741','#d7a6ff')
  // The left bank overhangs the water; keep the far bank below the disk.
  const bankWidth=Math.min(49,left)
  for(let x=0;x<w;x+=4){
   const dist=Math.min(x,w-x+41)
   if(dist>bankWidth)continue
   const top=87+round(30*dist/bankWidth)+rand(5)
   box(x,top,5,h-top,'#0a0920')
   if(x%20===0){
    const size=15+round((1-dist/bankWidth)*29)+rand(14)
    fir(x,top+3,size,'#090920','#1b1537','#79508a')
   }
  }
  effects.push(t=>{
   const trail=(t+.25)%4
   if(trail<1.2){
    const x=left+75-trail*74,y=4+trail*29
    line(x,y,x+28,y-11,'#ad84ec')
    line(x,y,x+10,y-4,'#fffaff')
   }
   for(let i=0;i<37;i++){
    const a=i*2.4,k=1-(i*.79+t*.25)%1,r=radius*(1.6+5*k)
    const x=cx+r*cos(a),y=cy+r*sin(a)
    line(x,y,x+cos(a)*k*5,y+sin(a)*k*5,'#ecd9ffae')
   }
   for(let j=0;j<6;j++)box(cx-12+sin(j*1.8+t*2)*8,96+4*j,11+j*2,1,'#ffefff')
  })
  // Keep each grove clear of the title. The waterfall follows the island
  // at its source but always meets the lake at the same height.
  const islands=[
   [grove,51,large?29:24,'grove'],
   [grove+44,24,11,'stone'],
   [grove-37,32,7,'stone'],
   [cx-(large?88:31),large?50:69,large?18:9,'pines'],
   [cx-3*radius-25,16,7,'stone']
  ]
  if(w>675)islands.push([grove+76,54,13,'pines'],[cx+71,53,9,'stone'])
  effects.push(t=>{
   for(const [i,[u,v,r,kind]] of islands.entries()){
    const x=round(u+sin(t*.55+i*1.7)*2)
    const y=round(v+sin(t*(.87+i*.12)+i*3)*3)
    horizonIsland(x,y,r,kind,box)
    if(kind!=='grove')continue
    const fall=x+round(r*.54)
    box(fall,y-2,4,96-y,'#7651bf')
    box(fall,y-2,2,95-y,'#ae83fa')
    box(fall-1,y-2,6,2,'#e2caff')
    for(let j=0;j<6;j++){
     const dy=(j*11+t*23)%(92-y)
     box(fall+j%3,y+dy,1,3,'#e5ceff')
    }
    box(fall-4,93,12,2,'#d3acff')
    for(let j=0;j<4;j++){
     box(fall-5+sin(j+t*3)*4,98+j*5,10+j*2,1,'#bb8bfc')
     const f=(t*.22+j*.25)%1
     box(x+12+12*f+sin(f*6)*3,y-19+15*f,2,1,'#f6caff')
    }
   }
  })
  singularity(cx,cy,radius)
 }else if(collapse){
  // A blue opening in the storm, with dark cloud banks being pulled around it.
  const radius=Math.min(21,round(w*.039))
  const cx=Math.max(left,radius*3.4+3),cy=44
  cloudBelt(44,16,6,['#174781','#1d5796','#3381bc','#70c9e6'])
  cloudBelt(24,20,11,['#0b2758','#143671','#2058a0','#3e98e4'])
  cloudBelt(7,21,18,['#030e29','#0b1d44','#123672','#2864ae'])
  aura(cx,cy,radius,'#4cafff')
  for(let i=0;i<4;i++)for(let j=0;j<55;j++){
   const a=j*.019+i*PI/2+.18,r=radius*1.7+j*1.45
   const x=cx+r*cos(a),y=cy+r*sin(a)*.78
   const u=rand(11)+5
   box(x,y+1,u,8,'#17489c')
   box(x,y+1,u-2,2,'#4795e7')
   box(x+3,y+3,u,6+rand(5),'#113c81')
  }
  ridge(101,22,'#174579','#347caa')
  for(let x=0;x<w;x+=8+rand(8))fir(x,114,18+rand(20),'#040f22','#0a233c','#1b4d6a')
  box(0,110,w,9,'#041024')
  singularity(cx,cy,radius)
  effects.push(t=>collapseClouds(cx,cy,radius,t,box))
  bolts(cx+radius*1.6,cy-11,cx+radius*3+31,-3,0)
  bolts(cx+radius*3+12,6,cx+radius*3+46,76,2.3)
  bolts(right-48,-3,right-12,52,.3)
  bolts(cx-radius*1.9,cy+radius*.9,4,95,.24)
  // Detached pieces of different depths float over a bank of clouds.
  const islands=[[right,63,29,true],[right-45,78,14],[right+28,25,10],[cx+60,77,14],[cx-21,87,8]]
  if(w>550)islands.push([right-88,31,19],[w-19,92,13],[left-84,77,13])
  islands.forEach(([u,v,r,tree],i)=>{
   const strata=Array.from({length:Math.ceil(r*.4)},()=>rand(5))
   effects.push(t=>{
    const x=u+3*cos(t*.66+i),y=v+5*sin(t*(.73+i*.09)+i*3)
    if(tree){
     fir(x+7,y,41,'#09152e','#103768','#429bd2')
     fir(x-9,y,26,'#08142c','#12284b','#2288c3')
    }
    for(let j=0;j<strata.length;j++){
     const a=r-j*2-strata[j],offset=round(j*.55)
     box(x-a+offset,y+3*j,2*a+2,4,'#163362')
     box(x-a,y+3*j,a*2,4,'#0c1633')
     box(x+a*.25,y+3*j,3+strata[j],3,'#13274b')
     box(x-a,y+3*j,a*.6,3,j%3?'#275082':'#34689d')
    }
    box(x-r,y-3,2*r,5,'#124965')
    for(let j=0;j<strata.length;j++){
     box(x-r+j*5,y-4-strata[j],3,strata[j],'#196277')
     if(j%3===1)box(x-r+j*5,y,2,5+strata[j],'#155476')
    }
    box(x-r,y-4,2*r,2,'#57ccd5')
    if(tree){
     box(x-21,y-3,5,61,'#388ce6')
     for(let j=0;j<4;j++)box(x-20+j%3,y-3+(j*11+24*t)%47,1,8,'#7befff')
    }
   })
  })
  effects.push(t=>{
   for(let i=0;i<19;i++){
    const k=(i*.36+t*.21)%1,a=i*8+k*1.6
    const r=22+(1-k)*84,s=2+i%5
    const x=cx+r*cos(a),y=cy+r*.83*sin(a)
    if(Math.hypot(x-cx,y-cy)<radius*1.45)continue
    box(x,y,s,s,'#122449')
    box(x,y,s,1,'#52beff')
   }
  })
 }
 // Each strike has a main channel and two forks. Only its own light pulses.
 function bolts(x,y,u,v,phase){
  let path
  function fork(x,y,u,v,n,main){
   let a=x,b=y
   for(let i=1;i<=n;i++){
    const c=x+(u-x)*i/n+(i===n?0:rand(17)-8),d=y+(v-y)*i/n
    path.push([a,b,c,d,main])
    if(main&&(i===3||i===6))fork(c,d,c+(i===3?19:-23),d+15,5,false)
    a=c;b=d
   }
  }
  const strikes=Array.from({length:4},()=>{
   path=[]
   fork(x,y,u,v,10,true)
   return path
  })
  effects.push(t=>{
   const p=(t+phase)%3.6
   if(p>1.45)return
   ctx.globalAlpha=(p<.13||p>.22&&p<.41)?1:.62*(1-p/1.45)
   for(const [a,b,c,d,main] of strikes[floor((t+phase)/3.6)%strikes.length]){
    if(main)line(a-2,b-2,c-2,d-2,'#47aaff46',6)
    line(a,b,c,d,main?'#f3ffff':'#89eaff',main?2:1)
   }
   ctx.globalAlpha=1
  })
 }
 function aura(cx,cy,r,tint){
  for(let i=0;i<5;i++){
   const a=round(r*(3.5-.37*i)),b=round(r*(2.55-.22*i))
   for(let y=-b;y<=b;y+=2){
    const width=round(a*Math.sqrt(1-(y/b)**2))
    box(cx-width,cy+y,2*width,2,tint+'13')
   }
  }
 }
 // Cache the small loop lazily. Reduced motion needs a single frame.
 function singularity(cx,cy,r){
  const render=eventLens(r,collapse),frames=[],size=r*7+1
  effects.push(t=>{
   const index=floor(t*9)%36
   if(!frames[index]){
    const sheet=document.createElement('canvas')
    sheet.width=size
    sheet.height=r*4+1
    const context=sheet.getContext('2d'),pixels=context.createImageData(size,sheet.height)
    render(index*PI/18+(collapse ? .55 : .28),(x,y,rgb)=>{
     const i=((y+2*r)*size+x+floor(size/2))*4
     pixels.data[i]=rgb>>16
     pixels.data[i+1]=(rgb>>8)&255
     pixels.data[i+2]=rgb&255
     pixels.data[i+3]=255
    })
    context.putImageData(pixels,0,0)
    frames[index]=sheet
   }
   ctx.drawImage(frames[index],round(cx)-floor(size/2),cy-2*r)
  })
 }
 ctx=frame
 return t=>{
  ctx.drawImage(background.canvas,0,0)
  for(const draw of effects)draw(t)
  return frame.canvas
 }
}
