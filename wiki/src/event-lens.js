// Shared by the animated wiki skyline and the still 160 × 88 paintings.
// Measure the orbit in core radii so that the void remains circular at any size.
function eventLens(radius,storm){
 const {sin,cos,abs,sqrt,atan2,hypot,max,min,ceil,round}=Math
 const colors=storm
  ?[0x010510,0x0a2b67,0x1144a0,0x1766d5,0x258df6,0x55c8ff,0x90ecff,0xd6fcff,0xffffff]
  :[0x060315,0x351956,0x562688,0x7739b4,0x9e59ea,0xc085ff,0xe1baff,0xf7eaff,0xffffff]
 const tilt=storm ? .235 : .186,ct=cos(tilt),st=sin(tilt)
 const span=3.24,bounds=ceil((span+.12)*radius)
 const pixels=[]
 for(let y=-2*radius;y<=2*radius;y++)for(let x=-bounds;x<=bounds;x++){
  const u=(x*ct-y*st)/radius,v=(x*st+y*ct)/radius
  const d=hypot(x,y)/radius
  // Lens the rear arc over the shadow. The near arc dips below the equator.
  const rim=sqrt(max(0,1-(u/span)**2))
  const bend=1.03/(1+(u/1.30)**4.0)
  const far=-bend-.37*rim,near=.36*rim+.035
  const edge=abs(u)<span ? min(abs(v-far),abs(v-near)) : Infinity
  let base=-1,phase=atan2(v,u),amp=0
  if(d<1)base=0
  else if(d<1.52){
   base=d<1.115?8:d<1.22?5:d<1.34?3:1
   if(base!==8)amp=.8
  }
  if(abs(u)<=span+.07&&(d>=1.09||v>0)){
   const half=.093+.115*rim
   const front=abs(v-near)<abs(v-far)
   const offset=front?v-near:v-far
   const angle=atan2(front?rim:-rim,u/span)
   if(d>1.12&&v>=far&&v<near&&base<3){
    base=abs(u)>2.4?3:2
    phase=angle+offset*3.2
    amp=.72
   }
   if(edge<half+.105||abs(u)>span-.09&&abs(v)<.18){
    const light=7.4-abs(offset)/half*4.2+.72*sin(37*offset+5*angle)
    const k=abs(u)>span-.09?4.7:light
    if(k>base){
     base=k
     phase=angle+offset*3.2
     amp=1.12
    }
   }
  }
  if(d>=1.34&&base<2&&d<1.54)base=2
  if(base>=0)pixels.push({x,y,base,phase,amp})
 }
 return (time,put)=>{
  for(const {x,y,base,phase,amp} of pixels){
   const a=phase-time
   const index=round(base+amp*(cos(3*a)+.56*sin(5*a+phase)))
   put(x,y,colors[max(0,min(8,index))])
  }
 }
}

// Each bank is a stepped silhouette with a backlit edge facing the lens.
// Offsets are in painting pixels. At t=0 the banner matches the framed scene.
function collapseClouds(cx,cy,r,t,paint){
 const scale=r/15
 const colors=['#07142e','#0e2650','#183f77','#2263a7','#4299dc','#87ddff']
 function bank(y,wind,steps){
  const dx=5*Math.sin(t*wind),dy=1.35*Math.sin(t*wind*1.85)
  function rect(x,top,width,height,shade){
   const left=Math.round(cx+(x+dx)*scale),right=Math.round(cx+(x+dx+width)*scale)
   const a=Math.round(cy+(y+dy+top)*scale),b=Math.round(cy+(y+dy+top+height)*scale)
   paint(left,a,right-left,b-a,colors[shade])
  }
  // The flat base and stair-stepped billows catch light on opposite
  // sides above and below the disk. Thin streamers shear off in the wind.
  for(const [x,width,top,bottom] of steps){
   const height=bottom-top
   rect(x,top,width,height,2)
   if(height>4)rect(x,top+2,width,height-3,1)
   if(height>9)rect(x,top+4,width,height-7,0)
  }
  for(const [x,width,top,bottom] of steps){
   const edge=y>0?top:bottom-1
   const sign=y>0?1:-1
   rect(x,edge,width,1,4)
   rect(x-1,edge+sign,width+3,1,3)
   rect(x+1,edge,Math.ceil(width*.54),1,5)
   if(bottom-top>5){
    rect(x-3,edge+sign*3,width+4,1,2)
    rect(x+2,edge+sign*2,width,1,3)
   }
  }
 }
 bank(-15,-.36,[[-79,11,-8,2],[-68,9,-10,5],[-59,11,-9,8],[-48,6,-10,6],[-42,5,-8,4],[-37,8,-8,6],[-29,6,-6,5],[-23,6,-5,2],[-17,7,-3,0]])
 bank(-23,.55,[[-33,12,-3,0],[-21,8,-4,1],[-13,7,-6,3],[-6,5,-5,2],[-1,6,-4,0],[5,9,-2,-1]])
 bank(5,-.49,[[22,6,0,2],[28,9,-2,4],[37,6,-3,5],[43,9,-5,6],[52,10,-3,5],[62,5,-4,6],[67,10,-2,3]])
 bank(-13,.38,[[14,6,-3,-1],[20,7,-5,0],[27,4,-6,2],[31,6,-11,5],[37,5,-13,7],[42,8,-13,9],[50,7,-12,7],[57,5,-9,5],[62,9,-6,4],[71,7,-5,1]])
 bank(11,-.46,[[-73,8,1,4],[-65,8,-1,6],[-57,5,-4,7],[-52,8,-6,8],[-44,5,-5,8],[-39,6,-3,8],[-33,4,-2,7],[-29,6,0,6],[-23,8,2,5]])
 bank(16,.64,[[-15,6,0,2],[-9,6,-1,4],[-3,6,-3,5],[3,6,-5,6],[9,5,-6,6],[14,8,-7,5],[22,6,-5,5],[28,5,-2,4],[33,8,-1,2],[41,6,0,2]])
}

// Small floating groves lit from the lake. Use the same silhouettes for
// the still painting and the moving islands in the header.
function horizonIsland(cx,cy,r,kind,paint){
 const rock=['#0b0a25','#1e1642','#30215c','#51337f','#8654b7','#c486fc','#f5caff']
 const unit=r/24
 function block(x,y,w,h,ink){
  const left=Math.round(x*unit),top=Math.round(y*unit)
  paint(cx+left,cy+top,Math.max(1,Math.round((x+w)*unit)-left),Math.max(1,Math.round((y+h)*unit)-top),rock[ink])
 }
 // Broad shelf, split stone columns and small pieces torn from the underside.
 const depths=kind==='grove'?[5,10,9,16,20,18,25,22,15,17,8,5]:[5,6,14,12,17,23,19,13,16,9,8,4]
 for(let i=0;i<depths.length;i++){
  const x=i*4-24,h=depths[i],shade=i%3===1?2:1
  block(x,0,4,h,shade)
  block(x,h-3,4,3,0)
  if(h>5)block(x+2,2,2,h-5,i>5?3:shade+1)
  if(i%3===0)block(x+2,h+3,2,2,3)
  if(i%4===0)block(x,-3,2,4,4)
 }
 block(-24,-1,48,4,2)
 block(-24,-2,48,2,4)
 block(-17,-3,38,2,5)
 block(7,-3,13,1,6)
 if(kind==='grove'){
  // A spreading crown with a bright rim, overhanging boughs and a few vines.
  block(-7,-20,5,18,0)
  block(-3,-15,2,12,3)
  block(-11,-5,13,3,1)
  block(-14,-17,10,4,1)
  block(-14,-21,3,5,1)
  block(-3,-14,8,3,1)
  block(3,-19,3,6,1)
  for(const [x,y,w,h] of [[-19,-23,12,7],[-13,-29,17,10],[-6,-33,10,9],[1,-28,8,11],[6,-23,7,6]]){
   block(x,y,w,h,2)
   block(x,y,w,h-3,3)
   block(x,y,w,3,4)
   block(x+w-4,y,4,2,5)
   block(x+w-2,y+2,2,3,4)
  }
  block(-17,-17,2,5,3)
  block(9,-17,2,6,4)
  block(6,-19,2,5,3)
  block(-4,-33,7,1,6)
  block(5,-27,4,2,5)
  block(10,-23,3,2,6)
  block(-18,-22,4,2,5)
  block(-10,-25,3,2,5)
  block(-2,-20,3,2,4)
  block(16,-7,1,5,3)
  block(15,-8,3,2,6)
 }else if(kind==='pines'){
  for(const [x,h] of [[-8,23],[6,34]]){
   block(x-1,-h,3,h-2,0)
   for(let i=0;i<4;i++){
    const a=2+i*2,y=-h+Math.round(i*h*.18)
    block(x-a,y,a*2+1,Math.round(h*.21),1)
    block(x-a,y,Math.max(2,a),3,3)
    block(x-a,y,2,2,5)
   }
  }
 }
}

if(typeof module!=='undefined')module.exports={eventLens,collapseClouds,horizonIsland}
