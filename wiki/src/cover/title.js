// Vertices are drawn on a 78 × 96 stone face. Inner contours form the counters.
const alphabet = {
 H:'0,0 28,0 28,34 50,34 50,0 78,0 78,96 50,96 50,60 28,60 28,96 0,96',
 A:'0,0 78,0 78,96 51,96 51,63 27,63 27,96 0,96|27,22 27,41 51,41 51,22',
 R:'0,0 78,0 78,52 61,52 61,60 71,60 71,72 78,72 78,96 49,96 49,80 41,80 41,65 28,65 28,96 0,96|28,21 28,42 51,42 51,21',
 D:'0,0 63,0 63,9 78,9 78,87 63,87 63,96 0,96|26,21 26,75 52,75 52,21',
 C:'0,0 78,0 78,25 29,25 29,71 78,71 78,96 0,96',
 E:'0,0 78,0 78,22 28,22 28,36 68,36 68,58 28,58 28,74 78,74 78,96 0,96',
 P:'0,0 78,0 78,63 29,63 29,96 0,96|29,22 29,42 51,42 51,22',
 S:'0,0 78,0 78,22 26,22 26,36 78,36 78,96 0,96 0,74 51,74 51,60 0,60'
}

// Pixel coordinates on the red face. Project the markings through the
// same plane as the silhouette so they stay aligned in perspective.
const heartContour=[[1,0],[3,0],[3,1],[4,1],[4,0],[6,0],[6,1],[7,1],[7,4],[6,4],[6,5],[5,5],[5,6],[4,6],[4,7],[3,7],[3,6],[2,6],[2,5],[1,5],[1,4],[0,4],[0,1],[1,1]]
const heartPoint=([x,y])=>[78*x/7,96*y/7]
function heartDetails(project,path){
 const mark=[[1,1],[2,1],[2,2],[3,2],[3,4],[2,4],[2,3],[1,3]]
 const paint=(points,color)=>path(points.map(heartPoint).map(project),color)
 const eyes=paint(mark,'#301220')+paint(mark.map(([x,y])=>[7-x,y]),'#301220')
 const shade=[0,1,2,3,2,1,0].map((step,x)=>{
  const y=3+step
  return paint([[x,y],[x+1,y],[x+1,y+1],[x,y+1]],'#a31925')
 }).join('')
 return eyes+shade
}

// Each corner belongs to two perpendicular edges. Offset both together so
// the bevel, ink and extrusion share vertices even at the inside corners.
function offsetRing(ring,amount,bottom=amount){
 return ring.map(([x,y],i)=>{
  const [px,py]=ring.at(i-1),[nx,ny]=ring[(i+1)%ring.length]
  return [x-amount*Math.sign(ny-py),y+(nx<px?bottom:amount)*Math.sign(nx-px)]
 })
}
// In screen space keep only the part of a polygon beyond a given line.
// Intersections use the projected edges, including the perspective skew.
function clipWall(points,a,b,gap){
 const dx=b[0]-a[0],dy=b[1]-a[1],length=Math.hypot(dx,dy)
 const distance=([x,y])=>((x-a[0])*dy-(y-a[1])*dx)/length-gap
 const result=[]
 for(const [k,p] of points.entries()){
  const q=points.at(k-1),dp=distance(p),dq=distance(q)
  if((dp>=0)!==(dq>=0)){
   const t=dq/(dq-dp)
   result.push([q[0]+(p[0]-q[0])*t,q[1]+(p[1]-q[1])*t])
  }
  if(dp>=0)result.push(p)
 }
 return result
}
// A hidden or very narrow wall is entirely covered by the outer ink.
function exposed(a,b,deep,border){
 const [x,y]=deep(a)
 const dx=b[0]-a[0],dy=b[1]-a[1]
 return dy*(x-a[0])-dx*(y-a[1])>Math.abs(dy)*(border+2)
}
function stoneWall(face,k,deep,path,border){
 const a=face[k],b=face[(k+1)%face.length]
 const prev=face.at(k-1),next=face[(k+2)%face.length]
 const backA=deep(a),backB=deep(b)
 const bottom=a[1]===b[1]
 let panel=[a,b,backB,backA]
 if(bottom){
  // At re-entrant corners continue the upright border into the recess.
  // At outer corners keep the complete edge, with no inset.
  if(prev[1]>a[1]&&!exposed(prev,a,deep,border))panel=clipWall(panel,backA,a,border)
  if(next[1]>b[1]&&!exposed(b,next,deep,border))panel=clipWall(panel,b,backB,border)
 }else{
  panel=clipWall(panel,a,b,border)
  if(prev[0]>a[0])panel=clipWall(panel,backA,a,border)
  if(next[0]<b[0])panel=clipWall(panel,b,backB,border)
 }
 return panel.length>2?path(panel,bottom?'#302d33':'#514c53'):''
}
function stoneLetter(letter,i,row,left,width){
 const heart=letter==='O'
 const front=([x,y])=>[+(354+(left+x*width/78-354)*(.935+.065*y/96)).toFixed(3),y]
 const deep=([x,y])=>[354+(x-354)*.965,y+(heart?16:20)]
 const coords=alphabet[letter]
 const rings=heart?[heartContour.map(heartPoint)]:coords.split('|').map(r=>r.split(' ').map(p=>p.split(',').map(Number)))
 const shape=pts=>'M'+pts.join('L')+'Z'
 const path=(points,fill)=>`<path d="${shape(points)}" fill="${fill}"/>`
 const id='stone'+row+i
 const d=rings.map(r=>shape(r.map(front))).join('')
 const ink='#100e13',sides=[],bevel=[]
 // Cut the counters out of both planes. The swept edges close only the
 // visible walls of the tunnel, leaving a clear line of sight through D.
 const border=heart?5.6:4
 const rims=rings.map(ring=>offsetRing(ring,-border).map(front))
 const plate=loops=>`<path d="${loops.map(shape).join('')}" fill="${ink}" fill-rule="evenodd"/>`
 const outline=[plate(rims),plate(rims.map(ring=>ring.map(deep)))]
 // Only a downward-facing ledge has a fine seam at the front.
 const frame=plate(rings.map(ring=>offsetRing(ring,-border,-1.25).map(front)))
 // Lower planes hide the rear edges of steps higher up on the same letter.
 for(const [index,ring] of rings.entries()){
  const rim=rims[index]
  const face=ring.map(front)
  const inset=offsetRing(ring,2.4).map(front)
  ring.forEach(([x,y],k)=>{
   const next=(k+1)%ring.length,[u,v]=ring[next]
   const a=face[k],b=face[next],p=rim[k],q=rim[next]
   outline.push(path([p,q,deep(q),deep(p)],ink))
   // Short counters end inside the extrusion. Omit the sliver behind their rim.
   const hidden=index>0 && y!==v && Math.abs(v-y)<=deep(a)[1]-a[1]+border
   if(!hidden && exposed(a,b,deep,border)){
    const color=v===y?'#8b1420':'#b82531'
    const markup=heart?`<path d="M${a}L${deep(a)}L${deep(b)}L${b}" fill="${color}" stroke="${ink}" stroke-width="4" stroke-linejoin="bevel"/>`:stoneWall(face,k,deep,path,border)
    sides.push({height:(y+v)/2,markup})
   }
   const tone=heart?(u>x?'#ff8880':v<y?'#ff635b':v>y?'#af1621':'#931727'):u>x?'#fffaf0':v<y?'#f4ede3':v>y?'#aaa09b':'#887e7d'
   bevel.push(path([a,b,inset[next],inset[k]],tone))
  })
 }
 return {
  base:outline.join(''),
  walls:sides.sort((a,b)=>a.height-b.height).map(w=>w.markup).join(''),
  face:`<clipPath id="${id}"><path d="${d}" clip-rule="evenodd"/></clipPath>
   ${frame}
   <path class="${heart?'heart':'stone'}" d="${d}" fill="${heart?'#ed3433':'url(#rock'+row+')'}" fill-rule="evenodd"/>
   <g clip-path="url(#${id})">${heart?heartDetails(front,path):stoneDetails(front,width,i,row)}${bevel.join('')}</g>`
 }
}

function stoneDetails(front,width,i,row){
 const cracks=['M0 17L11 19 15 24 26 25 33 30M15 24L13 30','M55 96L57 86 53 82 55 72 51 65M53 82L48 79','M78 63L64 62 58 56 47 53M58 56L60 50','M21 0L20 12 25 17 22 25 26 31M25 17L34 16','M0 74L9 73 17 79 25 77 36 83M17 79L12 94','M61 0L60 7 66 13 67 21M66 13L78 12']
 const line=cracks[(i+row*3)%cracks.length]
 const x=front([0,0])[0]
 const skew=(front([0,96])[0]-x)/96
 return `<g transform="matrix(${.96*width/78},0,${skew},1,${x},0)">
   <path d="${line}" fill="none" stroke="#fff6eb" stroke-width="2.6" transform="translate(0 2)"/>
   <path d="${line}" fill="none" stroke="#6c6161" stroke-width="2"/>
   <path d="${(i+row)%3===0?'M8 96l2-6 6-1 4 7':(i+row)%3===1?'M78 6l-5-1 1 6 4 2':'M0 48l5 4-5 5'}" fill="#433e40"/>
   <path d="M5 ${31+i*5}h7v4H5zM38 8h12v4H38zM63 85h8v3H63z" opacity=".065"/>
  </g>`

}
function word(str,row){
 // Give the heart its own wider slot while keeping both words the same width.
 const slot=120
 const width=str.includes('O')?(708-7*12-slot)/7:78
 let left=0
 const letters=[...str].map((c,i)=>{
  const glyph=c==='O'?stoneLetter(c,i,row,left+8,96.5):stoneLetter(c,i,row,left,width)
  left+=(c==='O'?slot:width)+12
  return glyph
 })
 // Animate the three layers in lockstep. Draw every face above every wall.
 const piece=(i,layer)=>`<g class="piece ${layer==='face'?'glyph':layer}" style="--i:${row*8+i}">${letters[i][layer]}</g>`
 const order=[0,7,1,6,2,5,3,4]
 return `<svg viewBox="-6 -6 720 128" aria-hidden="true"><defs><linearGradient id="rock${row}" x2="0" y2="1">
 <stop stop-color="#c5bfbc"/><stop offset=".55" stop-color="#e6ded5"/><stop offset="1" stop-color="#cec3bf"/></linearGradient></defs>
 ${order.map(i=>piece(i,'base')+piece(i,'walls')).join('')}
 ${letters.map((_,i)=>piece(i,'face')).join('')}</svg>`
}

function hero(t,bookUrl,animation){
 return `<section class="hero">
 <canvas id="valley" aria-hidden="true"></canvas>
 <div class="lead ${animation}">
 <h1 aria-label="Hardcore Creepers">${word('HARDCORE',0)}${word('CREEPERS',1)}<span aria-hidden="true">${t('¡Pulido y accesibilidad!','Polish & Accessibility!')}</span></h1>
 <a class="button" href="${bookUrl}">${t('Cómo empezar','Getting started')}<svg aria-hidden="true" viewBox="0 0 12 12"><path fill="currentColor" d="M1 5h6V3H5V1h3v2h2v2h2v2h-2v2H8v2H5V9h2V7H1z"/></svg></a>
 </div>
 <button class="explore" aria-label="${t('Bajar al bestiario','Scroll to bestiary')}">
 <svg viewBox="0 0 20 14" aria-hidden="true"><path fill="currentColor" d="M0 1h4v3h4v3h4V4h4V1h4v5h-4v3h-4v3H8V9H4V6H0z"/></svg></button>
 </section>`
}

// The static pages and client-side navigation use the same SVG and controls.
if(typeof module!=="undefined")module.exports=hero
