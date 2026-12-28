// Original 160 x 88 event scenes, shared by the bestiary and the painting atlas.
const fs=require('node:fs'), z=require('node:zlib')
const {Canvas,n,chunk,blockDisk}=require('./singularidad.cjs')
const {round,floor,sin,cos,abs,max,min,hypot}=Math
const W=160,H=88
function save(id,c){
  const rows=Buffer.alloc(H*(W*3+1))
  for(let y=0;y<H;y++)c.buf.copy(rows,y*(W*3+1)+1,y*W*3,(y+1)*W*3)
  fs.writeFileSync('src/main/resources/assets/hc5core/textures/gui/events/'+id+'.png',Buffer.concat([
    Buffer.from('89504e470d0a1a0a','hex'),chunk('IHDR',Buffer.concat([n(W),n(H),Buffer.from([8,2,0,0,0])])),
    chunk('IDAT',z.deflateSync(rows)),chunk('IEND',Buffer.alloc(0))]))
}
// The painting uses the same lens geometry as the night sky, with a cold palette.
function collapsePainting(c,rand){
  const put=(x,y,k)=>c.put(x,y,k)
  const box=(x,y,w,h,k)=>{for(let j=0;j<h;j++)for(let i=0;i<w;i++)put(x+i,y+j,k)}
  const cx=79,cy=27
  const clouds=[0x02071a,0x061131,0x071c4c,0x0c296c,0x103b92,0x1254bf,0x1c79ed,0x35bafa,0x9aebff]
  for(let y=0;y<88;y++)for(let x=0;x<160;x++){
    let u=(x-cx)/75,v=(y-cy)/39
    const d=hypot(u,v),a=Math.atan2(v,u)+2.8*d
    const edge=d+.075*sin(6*a)+.061*cos(11*a+d)+.024*sin(19*a)+rand(5)*.007
    let k=1+floor(rand(7)/6)
    if(edge>.73)k=round(1+6*Math.exp(-(edge-.73)*5)+.6*sin(a*7))
    if(y>58)k=max(k,3)
    put(x,y,clouds[min(8,max(0,k))])
    if(d<.85 && rand(28)===0)put(x,y,[0xb7d8ff,0x78bbff,0xffffff,0x2d6399][rand(4)])
  }
  function bolt(points){
    for(let [offset,k] of [[-2,0x1039ac],[2,0x1858ff],[1,0x5cddff],[0,0xffffff]]){
      for(let n=1;n<points.length;n++){
        let [x,y]=points[n-1],[u,v]=points[n],len=max(abs(u-x),abs(v-y))
        for(let i=0;i<=len;i++)put(x+offset+(u-x)*i/len,y+(v-y)*i/len,k)
      }
    }
  }
  bolt([[18,0],[21,9],[19,12],[33,18],[32,23],[52,29],[65,29]])
  bolt([[150,0],[136,12],[138,14],[119,25],[115,32],[126,37],[123,48],[134,61]])
  bolt([[57,32],[46,38],[47,45],[34,50],[30,58]])
  const lens=new Canvas(W,H)
  blockDisk(lens,.135,cx,cy,2.02)
  const colors=[0x001027,0x05266c,0x0744bc,0x106dff,0x2eafff,0x65dbff,0xb5faff,0xf7ffff]
  for(let y=0;y<61;y++)for(let x=0;x<W;x++){
    const rgb=lens.buf.readUIntBE((W*y+x)*3,3)
    if(!rgb && hypot(x-cx,y-cy)>17.6)continue
    const red=rgb>>16
    const shade=[8,32,62,88,125,170,209,246].filter(t=>red>=t).length
    put(x,y,shade===0?0x01020b:colors[shade-1])
  }
  // Snow ridges, reflected light and the little pair of lanterns on the pier.
  for(let x=0;x<W;x++){
    const h=round(55+4*cos(x*.34)+2*sin(x*.66)+rand(3))
    for(let y=h;y<72;y++){
      const sun=sin(.34*x)>.25
      put(x,y,y<h+3+rand(3)?sun?0xc4ecff:0x5589ba:y<h+9?sun?0x28466c:0x1d2f56:0x0e2037)
    }
    for(let y=72;y<H;y++){
      const d=abs(x-78)
      let k=d<rand(14)+3?6+rand(3):d<27?4+rand(3):2+rand(2)
      put(x,y,clouds[k])
    }
  }
  function pine(x,y,h,near){
    const dark=near?0x030d18:0x081a29
    box(x-1,y-h,2,h,dark)
    for(let i=2;i<h-2;i+=3){
      let w=min(11,1+floor(i*.29))
      box(x-w,y-h+i,2*w+1,3,dark)
      box(x-w+1,y-h+i-1,2*w,1,near?0x0b2830:0x0d343e)
      put(x+(x<80?w:-w),y-h+i,0x286b86)
    }
  }
  for(let i=0;i<37;i++)pine(rand(160),70+rand(3),5+rand(9),false)
  for(let s of [-1,1]){
    for(let i=0;i<52;i++){
      let x=s<0?i:159-i
      let y=65+floor(i*.35)+rand(2)
      box(x,y,1,88-y,0x061321)
      if(i%6===1)pine(x,y,13+floor((50-i)*.57)+rand(9),true)
    }
  }
  function island(x,y,r,h){
    for(let i=-r;i<=r;i++){
      let len=round(h*(1-abs(i)/(r+1))*.88)+rand(3)
      box(x+i,y,1,len,0x081322)
      box(x+i,y,1,2,0x4c352c)
      put(x+i,y-1,i%2?0x58945b:0x42674d)
      put(x+i,y+len-1,0x2576ad)
    }
    for(let i=0;i<6;i++)put(x+rand(2*r)-r,y+rand(h)+3,0x6fdfff)
  }
  island(31,35,9,15);island(49,44,4,7);island(116,41,7,10);island(138,29,5,8)
  for(let x of [68,91]){
    box(x,78,2,10,0x291e1c);box(x-2,73,6,7,0x462e24)
    box(x-1,74,4,5,0xf88732);box(x,75,2,3,0xffed8d);box(x,71,2,2,0x363646)
  }
}

function landscape(id,sky){
  if(process.argv.length>2&&!process.argv.slice(2).includes(id))return
  const c=new Canvas(W,H)
  let seed=267
  const rand=m=>floor((seed=(Math.imul(1664525,seed)+1013904223)>>>0)/4294967296*m)
  if(id==='collapse'){collapsePainting(c,rand);save(id,c);return}
  const dot=(x,y,k)=>c.put(x,y,typeof k==='string'?parseInt(k,16):sky[k])
  const box=(x,y,w,h,k)=>{for(let j=0;j<h;j++)for(let i=0;i<w;i++)dot(x+i,y+j,k)}
  function line(x,y,a,b,k){
    const m=max(abs(a-x),abs(b-y),1)
    for(let i=0;i<=m;i++)dot(x+(a-x)*i/m,y+(b-y)*i/m,k)
  }
  for(let y=0;y<H;y++)for(let x=0;x<W;x++){
    let d=hypot((x-80)*.6,y-33)
    let light=max(0,1-d/48)
    let k=1+y*.086+light*light*4.4
    if(y>=65)k=2+(1-abs(x-80)/80)*2
    dot(x,y,max(0,min(9,floor(k+((x+y)%2)*.28+rand(8)/30))))
  }
  for(let i=0;i<97;i++){
    let x=rand(W),y=rand(50)
    if(i%17===1){box(x-1,y,3,1,7);box(x,y-1,1,3,7)}
    dot(x,y,4+rand(7))
  }
  // Long rectangular clouds break up the sky, leaving a clear central silhouette.
  for(let i=0;i<29;i++){
    let x=rand(60),y=rand(46),w=6+rand(30)
    if(i%2)x=W-w-x
    if(x<103 && x+w>56 && y>6)continue
    let k=1+floor(y/13)
    box(x,y,w,1+rand(3),k);box(x+4,y-2,w>>1,3,k)
    box(x+2,y+1,w-4,1,k+2)
  }
  {
    const cx=89,cy=31,R=16
    {
      for(let i=0;i<68;i++){
        let x=rand(W),y=rand(48)
        line(x,y,round(x+(cx-x)*.12),round(y+(cy-y)*.12),3)
        dot(x,y,7)
      }
    }
    for(let y=-26;y<=26;y++)for(let x=-29;x<=29;x++){
      let d=hypot(x,y)-R
      if(d<0)dot(cx+x,cy+y,'02020c')
      else if(d<1.25)dot(cx+x,cy+y,10)
      else if(d<3 || d<7 && rand(10)>d)dot(cx+x,cy+y,round(9-d*.8)+rand(2))
    }
    {
      // Lensed light from the far side of the disk folds around the shadow.
      const violet=['181230','28184f','482580','6a36ae','9651db','bc76ff','daa2ff','f7caff','fff2ff','ffffff']
      const paint=(x,y,k)=>dot(cx+x,cy+y,violet[min(9,max(0,floor(k)))])
      for(let j=-26;j<=24;j++)for(let i=-55;i<=55;i++){
        let r=hypot(i,j),a=Math.atan2(j,i)
        let d=r-14
        if(d<0)dot(cx+i,cy+j,d< -2?'050313':'100824')
        else if(d<1.25)paint(i,j,7+cos(a*3))
        else if(d<9){
          let band=cos(d*2+a*3)+.6*sin(d*4+a*5)
          paint(i,j,5-d*.5+band+rand(2))
        }
      }
      // Threads curve into the aperture rather than cutting straight across it.
      for(let i=-83;i<70;i++){
        let side=abs(i),fade=min(1,max(0,(72-side)/41))
        let x=cx+i, y=cy+1+i*.106, u=side/19
        let edge=side<22?Math.sqrt(484-i*i)*.8:0
        let tail=3*Math.sin(i*.10)
        for(let strand=0;strand<6;strand++){
          let amp=1+strand*.078
          let top=side<19*amp ? 17*Math.sqrt(amp*amp-u*u)+1.5 : 1.5
          let b=round(y-top-strand*.58)
          let k=round(3+fade*(5-strand*.9)+rand(2))
          if(rand(8)>strand && (side<36 || rand(6)<2))dot(x,b,violet[min(9,k)])
          if(side<19 && strand<3 && i<9)dot(x,b-1,violet[7-strand])
        }
        if(side>16 && side<70){
          let distance=side-16
          for(let j=0;j<9;j++){
            let h=y+(.5-j*.18)*distance*.14+tail*(1-fade)*.5
            if(rand(8)>3)dot(x,h,violet[round(1+4*fade+rand(2))])
          }
        }
        let front=y+1+5*Math.exp(-((i+4)**2)/510)+.04*i
        let width=1+fade*3
        for(let j=0;j<7;j++){
          if(side>53 && rand(6)>1)continue
          let ribbon=front+width*(j/3-1)+Math.sin(.18*i+j*.46)*.43
          let k=[3,5,8,7,5,3,2][j]*fade+rand(2)+max(0,-i/28)*fade
          paint(i,ribbon-cy,k)
        }
        if(side<51)paint(i,front-1-cy,side<22?9:5+3*fade)
        if(side<23 && side>10)paint(i,.1*i+2+edge,5+rand(3))
        if(side>22 && rand(4)==0)dot(x,front+rand(9)-4,9)
      }
      // Keep the landscape seed independent of the number of light trails.
      seed=1525259646
    }
  }
  for(let row=0;row<3;row++){
    for(let x=0;x<W;x++){
      const y=round(54+row*5+4*cos(.12*x+row)+2*sin(.23*x+row)+rand(3)-abs(x-80)*.055)
      box(x,y,1,68-y,5-row*2)
      if(row===0)dot(x,y,8)
      if(row===2 && rand(3)===0)box(x,y-1-rand(4),1,6,1)
    }
  }
  for(let y=67;y<H;y++){
    for(let x=0;x<W;){
      let bright=abs(x-80)<rand(23)+2
      let w=rand(7)+1
      box(x,y,w,1,bright?5+rand(6):1+rand(4));x+=w
    }
  }
  for(let side of [0,1]){
    for(let i=0;i<59;i++){
      let x=side?159-i:i,y=66+round(i*.32)+rand(2)
      box(x,y,1,88-y,0)
      if(i<42&&rand(4)===0){
        let h=round((44-i)*.42)+rand(9)+5
        box(x-1,y-h,2,h,0)
        for(let j=2;j<h-1;j+=3){
          let w=min(7,1+floor(j/3))
          box(x-w,y-h+j,w*2+1,2,0);box(x-w+1,y-h+j-1,w*2-1,1,1)
        }
      }
    }
  }
  save(id,c)
}
landscape('horizon',[0x090919,0x120e27,0x21173b,0x332152,0x432c6b,0x61418d,0x8056a9,0xa176ce,0xbe97ee,0xdebaff,0xfff2ff])
landscape('collapse')
