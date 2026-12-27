// Original 160 x 88 event scenes, shared by the bestiary and the painting atlas.
const fs=require('node:fs'), z=require('node:zlib')
const {Canvas,n,chunk}=require('./singularidad.cjs')
const {round,floor,sin,cos,abs,max,min,hypot}=Math
const W=160,H=88
function save(id,c){
  const rows=Buffer.alloc(H*(W*3+1))
  for(let y=0;y<H;y++)c.buf.copy(rows,y*(W*3+1)+1,y*W*3,(y+1)*W*3)
  fs.writeFileSync('src/main/resources/assets/hc5core/textures/gui/events/'+id+'.png',Buffer.concat([
    Buffer.from('89504e470d0a1a0a','hex'),chunk('IHDR',Buffer.concat([n(W),n(H),Buffer.from([8,2,0,0,0])])),
    chunk('IDAT',z.deflateSync(rows)),chunk('IEND',Buffer.alloc(0))]))
}
function landscape(id,sky){
  if(process.argv.length>2&&!process.argv.slice(2).includes(id))return
  const c=new Canvas(W,H),storm=id==='collapse'
  let seed=storm?11:267
  const rand=m=>floor((seed=(Math.imul(1664525,seed)+1013904223)>>>0)/4294967296*m)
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
  for(let i=0;i<(storm?70:29);i++){
    let x=rand(60),y=rand(46),w=6+rand(30)
    if(i%2)x=W-w-x
    if(x<103 && x+w>56 && y>6)continue
    let k=1+floor(y/13)
    box(x,y,w,1+rand(3),k);box(x+4,y-2,w>>1,3,k)
    box(x+2,y+1,w-4,1,k+2)
  }
  {
    const cx=storm?83:89,cy=storm?28:31,R=storm?12:16
    // In the storm, staggered cold fronts wind into an open eye.
    if(storm){
      for(let j=0;j<130;j++){
        let a=rand(628)/100,r=14+rand(57),l=.07+rand(58)/100
        for(let t=0;t<l;t+=.009){
          let d=r-t*18,x=cx+1.5*d*cos(a+t),y=cy+.71*d*sin(a+t)
          box(x,y,2,1+rand(2),min(9,2+floor(t*6)+rand(3)+floor((70-r)/18)))
        }
      }
      function bolt(pts,w=1){
        let arr=[]
        for(let j=1;j<pts.length;j++){
          let [x,y]=pts[j-1],[X,Y]=pts[j],m=round(hypot(X-x,Y-y)/3)
          for(let i=0;i<m;i++)arr.push([x+(X-x)*i/m+rand(3)-1,y+(Y-y)*i/m+rand(3)-1])
        }
        arr.push(pts.at(-1))
        for(let [dx,dy,k] of (w?[[0,2,5],[1,0,7],[-1,0,8],[0,0,10]]:[[0,0,8]]))
          for(let j=1;j<arr.length;j++)line(round(arr[j-1][0])+dx,round(arr[j-1][1])+dy,round(arr[j][0])+dx,round(arr[j][1])+dy,k)
      }
      bolt([[4,0],[13,13],[25,12],[35,21],[45,18],[64,27],[82,26]])
      bolt([[34,21],[19,22],[15,31],[2,34]],0)
      bolt([[152,1],[133,13],[134,19],[109,20],[101,29],[82,29]])
      bolt([[126,20],[136,25],[142,36],[158,39]],0)
      bolt([[30,55],[46,42],[42,39],[62,36],[80,27]])
      bolt([[119,57],[114,46],[124,45],[110,34],[81,28]],0)
    }else{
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
    if(storm){
      for(let j=0;j<28;j++){
        let a=rand(628)/100,r=14+rand(19)
        for(let t=0;t<.68;t+=.015){
          let d=r-t*13,x=d*cos(a+t)*1.2,y=d*sin(a+t)*.82
          if(hypot(x,y)>R-.3)dot(cx+x,cy+y,6+floor(t*5)+rand(2))
        }
      }
    }else{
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
  if(storm){
    for(let y=64;y<88;y++) for(let x=0;x<W;x++){
      let d=abs(x-82),k=d<y-60?6:1
      dot(x,y,k+rand(3))
    }
    for(let side of [-1,1])for(let i=0;i<31;i++){
      let y=rand(35)+40,x=82+side*(rand(2*(y-39))+3),w=1+rand(y>58?7:4)
      box(x,y,w,w,1);box(x,y,w,1,8);box(x+(side<0?w-1:0),y,1,w,5)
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
landscape('collapse',[0x060c20,0x0b1330,0x141e48,0x223267,0x384687,0x4a58a2,0x5656db,0x557ff1,0x59cbff,0x9df8ff,0xfbffff])
