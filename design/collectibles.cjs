// Original pixel artwork for the collectible items. Run with Node 24 from the project root.
const fs = require('node:fs'), z = require('node:zlib'), path = require('node:path')
const root = 'src/main/resources/assets/hc5core/textures/'
const u32 = n => { const b = Buffer.alloc(4); b.writeUInt32BE(n); return b }
function chunk(type,data) {
  const b = Buffer.concat([Buffer.from(type),data])
  return Buffer.concat([u32(data.length),b,u32(z.crc32(b))])
}
let seed=417, W,H,buf
function rand(n){ seed=(Math.imul(seed,1664525)+1013904223)>>>0;return Math.floor(seed/4294967296*n) }
function canvas(w,h){W=w;H=h;buf=Buffer.alloc((w*4+1)*h)}
function save(name,folder=root) {
  const f=folder+name+'.png'
  fs.mkdirSync(path.dirname(f),{recursive:true})
  fs.writeFileSync(f,Buffer.concat([Buffer.from('89504e470d0a1a0a','hex'),
    chunk('IHDR',Buffer.concat([u32(W),u32(H),Buffer.from([8,6,0,0,0])])),
    chunk('IDAT',z.deflateSync(buf)),chunk('IEND',Buffer.alloc(0))]))
}
function dot(x,y,c){if(x>=0&&y>=0&&x<W&&y<H)buf.writeUInt32BE(c*256+255,(W*4+1)*y+1+x*4)}
function rect(x,y,w,h,c){for(let j=0;j<h;j++)for(let i=0;i<w;i++)dot(x+i,y+j,c)}
function face(x,y,s,c) {
  for(const d of [1,5])rect(x+d*s,y+2*s,2*s,2*s,c)
  rect(x+3*s,y+4*s,2*s,2*s,c)
  rect(x+2*s,y+5*s,4*s,2*s,c)
  for(const d of [2,5])rect(x+d*s,y+7*s,s,s,c)
}
const gold=[0xa45918,0xe29422,0xfabd35,0xffd34c,0xffea82,0xfff4aa], ink=0x20142b
canvas(64,32)
// Bevel each UV face individually. The torso and legs have different UV islands.
function bullion(u,v,w,h,d) {
  function panel(x,y,a,b) {
    for(let j=0;j<b;j++)for(let i=0;i<a;i++){
      const dist=i/a+j/b
      const c=j===0||i===0 ? 0xfff995 : j===b-1||i===a-1 ? 0xd89814 :
        dist<.65?0xffef65:dist<.87?0xffe33e:dist<1.1?0xffdb24:0xf8c525
      dot(x+i,y+j,c)
    }
  }
  panel(u+d,v,w,d);panel(u+d+w,v,w,d)
  panel(u,v+d,d,h);panel(u+d,v+d,w,h)
  panel(u+d+w,v+d,d,h);panel(u+2*d+w,v+d,w,h)
}
bullion(0,0,8,8,8)
bullion(16,16,8,12,4)
bullion(0,16,4,6,4)
face(8,8,1,0x331f14)
save('entity/tempestad_gold')
// A stopwatch with an electric bolt for the Tempestad fuse challenge.
canvas(16,16)
rect(6,0,4,3,ink);rect(7,1,2,2,0xffd453)
for(let y=2;y<16;y++)for(let x=0;x<16;x++){
  const r=Math.hypot(x-7.5,y-8.5)
  if(r<7)dot(x,y,r>6?ink:r>5?0x2db8e8:r>4?0x96f7ff:0x12305b)
}
for(const [x,y] of [[3,8],[12,8],[7,13]])dot(x,y,0xf7ffff)
for(const [x,y,w] of [[8,3,3],[7,4,3],[6,5,3],[5,6,4],[5,7,6],[4,8,7],[7,9,3],[7,10,2],[6,11,2],[6,12,1]]){
  rect(x,y,w,1,0xffc51b);dot(x,y,0xffffad)
}
save('item/goals/17')
// Journal art. Left and right outlines share the same pixel grid.
function badge(id,rows){
  const palette={x:ink,w:0xffffff,c:0xd8fcff,t:0x66eaff,b:0x1e97d2,n:0x264188,
    i:0xfff1cd,s:0xc2c9dd,m:0x727b98,d:0x3b3a54,y:0xffe966,g:0xf6a326,o:0x96461e,
    h:0xff9680,r:0xf53336,a:0xb10d31,v:0x681b37,
    L:0xd1ff70,G:0x76cc32,E:0x369237,k:0x145436,
    W:0xffd3fa,P:0xec8bff,p:0xb44ee1,q:0x7628b1,
    M:0x270e40,R:0x45136a,S:0x622096,Y:0x9036cb,
    T:0xe3d1bc,H:0xb9a294,J:0x796963,N:0x252442,
    A:0x100b21,B:0x7244bb,C:0xb684fc,D:0xeadcff,F:0x34235e,U:0x455f85,Z:0x293957}
  canvas(16,16)
  if(rows.length!==16)throw Error('Badge height '+id)
  rows.forEach((row,y)=>{
    if(row.length!==16)throw Error('Badge '+id+' row '+y)
    ;[...row].forEach((key,x)=>{
      if(key==='.')return
      if(!(key in palette))throw Error('Unknown color '+key)
      dot(x,y,palette[key])
    })
  })
  save(typeof id==='number'?'item/goals/'+id:'item/'+id)
}
// Half a heart of health.
badge(18,[
 '................',
 '...xxxx..xxxx...',
 '..xhhhhxxmmmdx..',
 '.xhwwhhrxssmmdx.',
 '.xhwhrrrmsssmdx.',
 '.xhrrrrrmssmmdx.',
 '.xhrrrrrmssmmdx.',
 '.xarrrrammmmddx.',
 '..xarrrammmddx..',
 '...xarramdddx...',
 '....xaramddx....',
 '.....xaamdx.....',
 '......xvdx......',
 '.......xx.......',
 '................',
 '................'
])
// Three stars over a crescent for the three variants in one night.
badge(25,[
 '.....xxxxxx.....',
 '...xxnnnnnnxx...',
 '..xnntnnnynnmx..',
 '.xnntnnnywynnnx.',
 '.xntcnnnnynnnnx.',
 'xntwcnnnnnnntnnx',
 'xnwwcnnnntntwtnx',
 'xnwwwnnnnwnntnnx',
 'xnwwwcnnnnnnnnnx',
 'xnwwwwcnnnnnctnx',
 'xntwwwwwccwwtnnx',
 '.xntcwwwwwctnnx.',
 '.xnnntttttnnnnx.',
 '..xnnnnnnnnnnx..',
 '...xxnnnnnnxx...',
 '.....xxxxxx.....'
])
badge(26,[
 '.....xxxxxx.....',
 '...xxwwwwwwxx...',
 '..xwwwiiiiiisx..',
 '.xwwiiiiiiiissx.',
 '.xwiiiiiiiiissx.',
 '.xiiissiiiisssx.',
 '.xiixxxiixxxisx.',
 '.xsxxxxiixxxxsx.',
 '.xsxxxxssxxxxsx.',
 '..xisssxxsssix..',
 '..xmsixxxxismx..',
 '...xxiiiiiixx...',
 '....xixssxix....',
 '....xsxssxsx....',
 '.....xxxxxx.....',
 '................'
])
// Survivor's gilded heart. A dark inner line keeps the two silhouettes distinct.
badge(27,[
 '...xxxx..xxxx...',
 '..xyyyyxxyyyyx..',
 '.xyxxxxxxxxxxyx.',
 'xyxhwhhxxhhhaxyx',
 'xyxwrrrrrrrrrxyx',
 'xyxhrrrrrrrrrxyx',
 'xgxrrrrrrrrraxyx',
 'xgxarrrrrraaaxgx',
 '.xgxarrrraaaxgx.',
 '..xgxarraaaxgx..',
 '...xgxaaaaxgx...',
 '....xgxvvxgx....',
 '.....xgxxgx.....',
 '......xggx......',
 '.......xx.......',
 '................'
])
// The plinths use the same four rows for every trophy.
function trophy(id,top){
  badge(id,[...top,
    '...xxxxxxxxxx...',
    '..xmyyyyyyyymx..',
    '..xdoggggggodx..',
    '...xxxxxxxxxx...'
  ])
}
// Normal · carved grass block
trophy(28, [
 '................',
 '................',
 '....xxxxxxxx....',
 '...xLLLLLLLEx...',
 '...xLGLGGGGEk...',
 '...xGxxGGxxEk...',
 '...xGxxGGxxGk...',
 '...xGGGxxGGEk...',
 '...xGGxxxxGEk...',
 '...xEGxGExEEk...',
 '...xEEGEGEEEk...',
 '....xxkkkkxx....'
])
// Acechador · gold dust
trophy(29, [
 '.............g..',
 '..g.........gyg.',
 '.gyg........g...',
 '..gxxxxxxxxxx...',
 '...xwiyyyyygx...',
 '...xyxxyyxxgx.g.',
 '.g.xyxxyyxxgx...',
 '...xyyyxxyygx...',
 '...xyyxxxxggx.g.',
 '.g.xggxggxgoxgyg',
 'gyg.xgggggox..g.',
 '.g...xoooox.....'
])
// Emboscador · canopy and trailing vines
trophy(30, [
 '........xx......',
 '..xxx..xLExxxx..',
 '..xGLxxLGxGLGx..',
 '.xxxGLGGEGGExxx.',
 'xLGGEEEkkEELGLGx',
 '.xGkGLLGGLLEGEx.',
 '.xExkxxGGxxkkGx.',
 '.xkxGxxEGxxGxEx.',
 '..kxEEExxGEEkx..',
 '.xGkxExxxxExxGx.',
 '..xxkExEExEkxEx.',
 '..x.xkkEEkkx.x..'
])
// Demoledor · ash column
trophy(31, [
 '......xxxx......',
 '...xxxTTTHxxx...',
 '..xTTHHHHHHTHx..',
 '..xHHxxHHxxHJx..',
 '.xTHHxxHHxxHHJx.',
 'xTHJHHHxxHHJTHJx',
 'xHJJHHxxxxHHHJJx',
 '.xxJJHxHHxHJJxx.',
 '...xxxHHJJxxx...',
 '.....xTHHJx.....',
 '..xx.xTHHJx.xx..',
 '.xTHxTHJJHHxHJx.'
])
// Cazador · bionic eye
trophy(32, [
 '................',
 '................',
 '...xxxxxxxxxx...',
 '...xGGGEGEGEx...',
 '...xGEGEssmmx...',
 '...xExxEsrrdx...',
 '...xExxEmrrdx...',
 '...xEEExxdddx...',
 '...xkExxxxEkx...',
 '...xEkxEExEkx...',
 '...xkEEEEkkkx...',
 '....xkkkkkkx....'
])
// Kamikaze · burning trail
trophy(33, [
 '........x.......',
 '.......xrx......',
 '......xrgx..x...',
 '...x..xygrxxrx..',
 '..xrxxyiygxrrx..',
 '..xggyyyyyyygx..',
 '.xrgyxxyyxxygrx.',
 '.xryyxxyyxxyyrx.',
 'xrgyyyyxxyyyygrx',
 'xrgyyyxxxxyyygrx',
 '.xrggyxggxyggrx.',
 '..xrrggggggrrx..'
])
// Fantasma · floating veil and soul flames
trophy(34, [
 '.....xxxxxx.....',
 '....xwcccctx....',
 '...xwcctttttx...',
 '...xcttttttbx...',
 '.t.xcxxttxxtx.t.',
 '.tcxtxxttxxbxct.',
 'ct.xtttxxttbx.tc',
 'twxttbxxxxbbxtwt',
 'bt.xbtxttxtbx.tb',
 '.b.xtttttbtbx.b.',
 '...xtbxbtxbtx...',
 '...xbx.xtx.xb...'
])
// Corruptor · drifting miasma
trophy(35, [
 '.........pY.....',
 '......pp..Y.....',
 '.....YYYYS......',
 '..pY.YSSRS.YY...',
 '.YYSYSRRRRSYpY..',
 '.SSRRWWRRWWRSY..',
 '.RRRRDDMMDDRRR..',
 '.YSSMMMWWMMMSYS.',
 'YSSMMMWWWWMMRRSR',
 'SRRMRRWMMWRRMMRM',
 '.MMMRSSRRSSMMMM.',
 '....MMMMMMMM....'
])
// Tempestad · thunderhead
const thunderhead = [
 '................',
 '......xxxx......',
 '.....xwssmx.....',
 '..xxxsmUUUmxxx..',
 '.xssmUUUUUUsmmx.',
 '.xmUUwwUUwwmUUx.',
 'xsmUUccUUccUUmUx',
 'xmUUUUUwwUUUUUZx',
 'xUUUZZwwwwZZUUZx',
 '.xZZZZwZZwZZZZx.',
 '..xxxZZZZZZxxx..',
 '.....xxxxxx.....'
]
trophy(36, thunderhead)
const gilded = {s:'i',m:'y',U:'g',Z:'o',c:'i'}
trophy('trophy_tempestad_gold', thunderhead.map(row => row.replace(/[smUZc]/g, key => gilded[key])))
// Flashbang · lantern
trophy(37, [
 '......xxxx......',
 '.....xyggyx.....',
 '.....xg..gx.....',
 '...xxxyyyyxxx...',
 '..xiyyyyyyyygx..',
 '...xgwwwwwwgx...',
 '.y.xwxxwwxxwx.y.',
 'ywyxwxxwwxxwxywy',
 '.y.xcwwxxwwcx.y.',
 '...xcwxxxxwcx...',
 '..xygcxccxcgyx..',
 '..xggyyyyyyggx..'
])
// Singularidad · crystal sphere
trophy(41, [
 '......AAAA......',
 '....ABCCDDBA....',
 '...ACwCAAACBABB.',
 '...AwAAAAAACACCB',
 '..ACADDAADDABACB',
 '..ACADDAADDACACB',
 '..ABAAADDAAACDB.',
 '.BABAADDDDAADB..',
 'BCBABADAADCDB...',
 'BC.ACBACDDBA....',
 '.BCDDDDBBBBA....',
 '..BBBBAAAA......'
])
// Punto de fuga · indigo vinyl
badge('ultimo_siseo', [
 '.....xxxxxx.....',
 '...xxNmmNNNxx...',
 '..xNmmNNNNNNNx..',
 '.xNmNNNNNNNNNNx.',
 '.xmNxxLLLLxxNNx.',
 'xNmxxLLLLLGxxNNx',
 'xNNxLxxLLxxGxNNx',
 'xNNxLxxLLxxGxNNx',
 'xNNxLGGxxGGExNNx',
 'xNNxGGxxxxGExNNx',
 'xNNxxGxGGxExxNNx',
 '.xNNxxEEEExxNNx.',
 '.xNNNNNNNNNNNNx.',
 '..xNNNNNNNNNNx..',
 '...xxNNNNNNxx...',
 '.....xxxxxx.....'
])
// Secret achievement lock
badge(38,[
 '.....xxxxxx.....',
 '....xwssssmx....',
 '...xwsmmmmmdx...',
 '...xsx....xdx...',
 '...xsx....xdx...',
 '...xsx....xdx...',
 '..xxxxxxxxxxxx..',
 '.xyyyyyyyyyyygx.',
 '.xyggggxxggggox.',
 '.xygggxxxxgggox.',
 '.xygggxxxxgggox.',
 '.xyggggxxggggox.',
 '.xyggggxxggggox.',
 '.xgooooooooooox.',
 '..xxxxxxxxxxxx..',
 '................'
])


canvas(16,16)
rect(0,2,16,12,ink);rect(1,3,14,10,0xcb8328);rect(2,4,12,8,0x494083)
for(const x of [3,7,11]){rect(x,7,3,5,0x7ac64d);dot(x,8,ink);dot(x+2,8,ink);dot(x+1,9,ink)}
rect(9,4,2,2,0xffedb4);save('item/family')

// Wall diploma. The text and statistics are drawn from the owner's record by the client.
canvas(128,128)
for(const [i,c] of [0x211317,0x58331f,0x8b502c,0xa96b38,0x65331c,0xf6bf48,0x754522,0x382028,0xd59c4a,0xf6dea1].entries())
  rect(i,i,128-2*i,128-2*i,c)
rect(11,11,106,106,0xffedbe)
for(const a of [0,1])for(const b of [0,1]){
  const x=a?115:5,y=b?115:5
  rect(x,y,8,8,0x613c1c);rect(x+1,y+1,6,6,0xf6bd4e);rect(x+2,y+2,4,4,0xffe392)
}
for(const y of [36,101])rect(20,y,88,1,0xd8a955)
for(const x of [18,70])rect(x,19,40,1,0x996031)
rect(59,15,10,10,0x225539);face(60,15,1,0xa2da64)
for(const x of [59,65])rect(x,107,4,9,0x8e2c23)
rect(57,99,14,12,0xad571b);rect(58,100,12,10,0xffce4f);face(60,100,1,0x693917)
save('block/diploma')
canvas(16,16)
for(const [i,c] of [ink,0x9d572c,0xfed366,0xffedbf].entries())rect(i,1+i,16-i*2,14-i*2,c)
rect(5,5,6,1,0x714328);rect(4,7,8,1,0xb27e51);rect(5,9,6,1,0xb27e51)
rect(7,11,2,5,0xab2c1c);rect(6,10,4,4,0xffbd29)
save('item/diploma')

if(!process.argv.includes('--lake')){
  require('./vidriera.cjs')
  return
}
// Eleven portraits, a charged Tempestad between the two banks of a mountain lake.
const width=256,height=128,frames=24
const blend=(a,b,f)=>{
  let c=0
  for(let sh of [16,8,0])c|=Math.round((a>>sh&255)*(1-f)+(b>>sh&255)*f)<<sh
  return c
}
const strip=[]
for(let t=0;t<frames;t++){
  seed=3201
  canvas(width,height)
  const phase=t*Math.PI/12
  const stars=(x,y,c,s)=>{rect(x-s,y,s*2+1,1,c);rect(x,y-s,1,s*2+1,c)}
  const sky=[0x0b0d29,0x1b1744,0x342064,0x51277d,0x7b3886,0xbb5284,0xe4787f,0xffab78,0xffcd7b]
  for(let y=0;y<90;y++)rect(0,y,256,1,sky[Math.min(8,Math.floor(y/10))])
  for(let i=0;i<110;i++){
    let x=rand(256),y=rand(48)
    stars(x,y,blend(0x522775,0xffeafa,.52+.42*Math.sin(phase+3*i)),i%14===1?1:0)
  }
  for(let i=0;i<25;i++){
    let x=rand(250),y=rand(46)+5,w=rand(28)+5
    rect(x,y,w,2,sky[Math.floor(y/10)+1])
    rect(x+6,y-2,w>>1,2,sky[Math.floor(y/10)+1])
  }
  for(let y=-22;y<=22;y++){
    const r=Math.round(Math.sqrt(22*22-y*y))
    rect(128-r,y+34,r*2,1,y<9?0xffedbd:0xffcca1)
  }
  for(let x=0;x<128;x++){
    const y=63+Math.round(8*Math.sin(.14*x)+4*Math.cos(.38*x))+rand(3)
    for(let j of [x,255-x])rect(j,y,1,90-y,0x472455)
  }
  rect(0,73,256,55,0x0e102d)
  for(let i=0;i<138;i++){
    const y=74+rand(54),x=rand(256),w=1+rand(14)
    rect(x,y,w,1,(i%2)?0x252055:0x3e2465)
    if(i<45)rect(125+rand(24)-12+Math.floor(3*Math.sin(phase+i)),y,w,1,i%2?0x854f9e:0x54aff0)
  }
  function portrait(cx,y,s,kind,c,dir){
    const x=cx-4*s,base=y+13*s, rim=blend(c,0xfffded,.44)
    const unit=(u,v,w,h,col)=>rect(x+s*u,y+s*v,s*w,s*h,col)
    // Short busts on tiers of basalt, facing the viewer.
    rect(x+s-2,y+8*s,6*s+4,6*s,0x080d20)
    for(let v=8;v<14;v++)for(let u=1;u<7;u++){
      let k=blend([0x306a44,0x205039,0x538339,0x294036][rand(4)],0x10132b,(v-8)/6)
      if(u===1||u===6)k=blend(k,c,.32)
      unit(u,v,1,1,k)
    }
    rect(x-2,y-2,8*s+4,8*s+4,0x09091f)
    rect(x-1,y-1,8*s+2,8*s+1,c)
    for(let v=0;v<8;v++)for(let u=0;u<8;u++){
      let k=[0x458844,0x69aa49,0x799f3e,0x418145,0x438a41,0x80b84e][rand(6)]
      k=blend(k,0x121630,v*.032+Math.abs(u-3.5)*.028)
      if(u===0||u===7||v===0)k=blend(k,c,v===0?.58:.35)
      if(kind==='soul')k=blend(k,0x178d97,.37)
      if(kind==='storm')k=blend(k,0x43e7de,.20)
      unit(u,v,1,1,k)
    }
    for(const [u,v,w,h] of [[1,2,2,2],[5,2,2,2],[3,4,2,2],[2,5,4,2],[2,7,1,1],[5,7,1,1]])unit(u,v,w,h,0x080a1b)
    for(let j=0;j<6;j++){
      const f=((t+[4,17,1,10,22,8][j])%24)/24,px=x+Math.round((j+.5)*8*s/6),py=y-4-Math.round(f*13)
      const col=blend(c,0x492459,f*.68)
      if(kind==='leaf'){rect(px,py,3,2,col);rect(px+2,py-1,2,2,col)}
      if(kind==='mist')rect(px,py,3,3,col)
      if(kind==='star'||kind==='hunt'||kind==='flash')stars(px,py,j%3?col:rim,j%3?1:2)
      if(kind==='soul'||kind==='ember'){rect(px,py,2,4,col);dot(px,py+2,rim);rect(px+1,py-2,1,2,col)}
      if(kind==='potion'){rect(px,py,3,1,col);rect(px+2,py,1,3,col);dot(px,py+2,col)}
      if(kind==='plain')dot(px,py,col)
    }
    if(kind==='void'){
      const cy=y-12
      for(let i=-7;i<=7;i++){
        const r=Math.round(Math.sqrt(49-i*i))
        rect(cx-r,cy+i,2*r+1,1,Math.abs(i)<6?0xb580ff:0xfceaff)
        if(Math.abs(i)<6)rect(cx-r+1,cy+i,2*r-1,1,0x080918)
      }
      for(let i=-13;i<=13;i++){
        let v=cy+2-Math.round(.22*i)
        rect(cx+i,v,1,2,0xa163e9)
        dot(cx+i,v,Math.cos(i*.4+phase*2)>.4?0xffffff:0xf6c1ff)
      }
    }
    if(kind==='storm'){
      for(const sign of [-1,1]){
        for(let i=0;i<52;i++){
          const d=Math.round(2.4*Math.sin(.42*i+phase*2)+1.4*Math.cos(.77*i+phase))
          const px=cx+sign*((i<34?20:16)+d)
          rect(px-1,y+i-2,4,1,0x317abf)
          rect(px,y+i-2,2,1,(i+t)%14<9?0x8dfcff:0xffffff)
        }
        for(let j=0;j<4;j++)stars(cx+sign*(18+4*(j%2)),y+((6*t+13*j)%48),0xecffff,1)
      }
      for(let j=0;j<32;j++)rect(x+j,y-4+Math.round(1.5*Math.sin(j*.45+phase*2)),2,2,0xabffff)
    }
    const half=4*s+3
    rect(cx-half,base,half*2,6,0x15122d)
    rect(cx-half,base,half*2,2,blend(0x46315a,c,.45))
    for(let j=0;j<14;j++)rect(cx-half+rand(half*2-4),base+2+rand(5),4,1,j%2?0x171129:0x362246)
    if(dir){
      // Jagged ledges drop into the lake, with broken vertical reflections.
      for(let j=0;j<half*2;j++){
        const k=cx-half+j
        const shore=base+7+Math.floor(Math.abs(cx-128)/9)+rand(3)
        rect(k,base+4,1,shore-base-4,0x0b0b21)
        if(j%3===0)rect(k,base+3,1,rand(7),0x23173c)
        const glow=blend(0x151535,c,.25)
        for(let l=0;l<5;l++){
          const yy=shore+l*3
          if((j*11+l*7)%13<5)rect(k+Math.round(Math.sin(phase+l+j*.25)*2),yy,2,1,glow)
        }
      }
    }
  }
  for(const [cx,y,s,a,ac,b,bc] of [
    [95,36,2,'void',0xcf82ff,'soul',0x5ffcff],
    [76,45,2,'star',0xffdb52,'hunt',0xfa4557],
    [57,54,3,'leaf',0x95eb31,'potion',0xdc67ff],
    [35,64,3,'plain',0x54cb66,'flash',0xffffec],
    [13,72,3,'mist',0xa9a2be,'ember',0xff8031]
  ]){
    portrait(cx,y,s,a,ac,1);portrait(256-cx,y,s,b,bc,-1)
  }
  portrait(128,33,4,'storm',0x46c6ff,0)
  for(let i=0;i<15;i++){
    const x=rand(92),y=123-rand(11)-Math.floor(x*.22)
    for(const j of [x,255-x])rect(j,y,1+rand(3),1,0x251831)
  }
  for(let j=0;j<2;j++)for(const i of [j,127-j])rect(0,i,256,1,j?0x62427a:0x100b21)
  strip.push(buf)
}
buf=Buffer.concat(strip);H=frames*height
save('painting/family')
fs.writeFileSync(root+'painting/family.png.mcmeta',JSON.stringify({animation:{width,height,frametime:3}},null,2)+'\n')

if(process.argv.includes('--preview')){
  const scale=4
  const stream=fs.openSync('build/familia.rgba','w')
  for(const frame of strip){
    canvas(width*scale,height*scale)
    for(let y=0;y<height;y++)for(let x=0;x<width;x++){
      const pixel=frame.readUInt32BE(y*(width*4+1)+1+x*4)>>>8
      rect(x*scale,y*scale,scale,scale,pixel)
    }
    if(frame===strip[0])savePreview()
    for(let y=0;y<H;y++)fs.writeSync(stream,buf,y*(4*W+1)+1,4*W)
  }
  fs.closeSync(stream)
  function savePreview(){
    save('foto-familia-11','assets/bestiario/')
  }
}
