// One 32px illustration per pose. The copper plinth and socket are rendered separately.
const fs=require('node:fs'),z=require('node:zlib')
const root='src/main/resources/assets/hc5core/'
const colors={k:'100e1b',s:'262337',a:'454056',l:'7f7580',p:'3f2449',d:'382357',v:'753ec2',j:'b479ea',q:'e6baff',
    b:'12264b',c:'17659c',t:'28bada',i:'87f2ef',w:'f8fff2',o:'54272c',r:'9a4430',g:'e4793e',y:'ffca70',h:'fff3a4'}
const names=["contained_singularity","collapse_core","storm_core"]
function frame(t,placed=false){
const data=[]
let x0=64
let p=function(x,y,c){
 if(x<0||x>=32||y<0||y>=32)return
 data[x0+x+y*96]=c
}
function line(x,y,X,Y,c){
  let n=Math.max(Math.abs(X-x),Math.abs(Y-y),1)
  for(let a=0;a<=n;a++)p(Math.round(x+(X-x)*a/n),Math.round(y+(Y-y)*a/n),c)
}
function fill(y,a,b,c){line(a,y,b,y,c)}
function path(c,...v){for(let i=2;i<v.length;i+=2)line(...v.slice(i-2,i+2),c)}
function art(x,y,rows){for(let row of rows){Array.from(row).forEach((c,i)=>{if(c!=='.')p(x+i,y,c)});y++}}
function foot(c){
 if(placed)return
 art(5,26,[
 '....kooygggggggrrk....',
 '..kryhggggroooogyrrok.',
 '.kaggroosssssssorggro.',
 '.kskksssaaaaasssskkso.',
 '..kkksssssssssssskkk..'])
 fill(28,9,22,'s')
 fill(29,8,23,'k')
 art(13,27,['.kggk.','kg'+c+c+'gk','.orrok','..kk..'])
}
// Split copper conductor with a lightning blade
foot('i')
for(let mirror=0;mirror<2;mirror++){
 const old=p
 const fmt=(x,y,c)=>old(mirror?31-x:x,y,c)
 p=fmt
 art(3,9,['..kgk....','..kygk...','.kygrk...','.kgrk....','kygok....','kgrok....','kgrok....','kgrok....','kygrk....','.kyrk....','.kygok...','..kygrk..','...krgrk.','....krygk','.....krok','.....kygk','.....kgrk','....krokk'])
 p=old
}
const discharge=Math.sin(t*3)**12
art(9,1,['.........kkk...','........kiwk...','.......kiwik...','......kiwik....','.....kiwik.....','.....kwitk.....','....kiwtk......','...kiwik.......','...kwitk.......','..kiwitkkkkk...','.kiwwwwwwwik...','.kwiiittiwik...','kttccckiwik....','kkkkkkiwik.....','....kiwitk.....','....kwitk......','...kiwik.......','...kwik........','..kiwtk........','..kwtk.........','.kitk..........','.ktk...........','..k............'])
const shift=Math.round(2*Math.sin(t*3))
path('i',5,10,8,7+shift,11,8,13,6)
path('t',20,18,22,18+shift,22,19,25,17)
if(discharge>.20){
 path('w',5,10,9,11,8,13,14,12)
 path('i',19,11,23,9,22,7,26,9)
 for(let y=0;y<25;y++)for(let x=9;x<=23;x++){
   const idx=x0+x+96*y
   if(data[idx]=='t'||data[idx]=='i')p(x,y,'w')
 }
}
// Horizon
x0=0;foot('j')
if(!placed)art(11,21,['kgr....rgk','kygk..kyrk','.kygkkygk.','..kgyygk..','...ksak...'])
for(let y=1;y<25;y++)for(let x=1;x<31;x++){
 let a=x-15.5,b=y-13.5,r=Math.hypot(a,b),c=Math.abs(b+a*.29)
 if(r<10.4){
   let tint=r<6.9?'k':r<7.8?'q':r<8.65?'j':r<9.7?'v':'d'
   if(r>7 && r<9 && Math.cos(Math.atan2(b,a)*2-t*2)>.83)tint='w'
   p(x,y,tint)
 }
 if(Math.abs(a)<15&&c<3.8-Math.abs(a)*.14&&(b+a*.29>=0||r>8.1)){
   p(x,y,c<.75?'w':c<1.5?'q':c<2.4?'v':'d')
 }
}
path('q',5,9,6,9,7,7)
for(const a of [t,t+Math.PI]){
 const x=Math.round(15.5+13*Math.cos(a)),y=Math.round(13.5+5*Math.sin(a)-3.8*Math.cos(a))
 if(Math.sin(a)>0||Math.abs(Math.cos(a))>.72)art(x-1,y-1,['.q.','qww','.q.'])
}
// A blue accretion disk crossed by one white fork, like the event sky.
x0=32;foot('t')
if(!placed)art(10,21,['kgk......kgk','.kgrk..krgk.','..kgyrrygk..','...krggrk...','....kssk....'])
const flash=Math.max(0,Math.cos(t*3))**10
for(let y=1;y<25;y++)for(let x=0;x<32;x++){
 const u=x-15.5,v=y-13,r=Math.hypot(u,v)
 const a=u*.98-v*.2,b=v*.98+u*.2
 const arc=7.7/(1+(Math.abs(a)/8.8)**4)
 const far=b+arc,front=b-.9
 const shine=Math.cos(a*.44-t*2)
 let c=r<6.45?'k':r<7.42?'w':r<8.6?'i':r<9.35?'t':r<10?'b':null
 if(r>7.4 && Math.hypot(a,far*4)<15.3 && far<0)c=far>-.95?'i':far>-1.86?'t':'c'
 if(r>7.8 && Math.abs(a)<14.4 && far>=0 && b<=1)c='c'
 if(Math.hypot(a,front*5.9)<15.45 && front>-.2)
   c=front<.8?'w':front<1.6+shine*.33?'i':front<2.05?'t':'c'
 if(c)p(x,y,c)
}
path('c',4,0,6,4,5,5,10,8)
path('i',3,0,5,4,4,5,9,8)
path('t',25,16,28,18,27,19,31,22)
path('i',26,17,29,18,28,19,30,20)
path('t',22,1,14,10,18,10,11,22)
path('w',21,1,13,11,17,11,11,22)
if(flash>.4){
 path('w',3,0,5,4,4,5,10,8)
 path('w',22,1,14,10,18,10,11,22)
 path('w',24,16,28,18,27,19,31,22)
}
return data
}
function uint(v){let b=Buffer.alloc(4);b.writeUInt32BE(v);return b}
function chunk(t,b){let d=Buffer.concat([Buffer.from(t),b]);return Buffer.concat([uint(b.length),d,uint(z.crc32(d))])}
function write(file,width,height,colorAt){
 const pixels=Buffer.alloc((width*4+1)*height)
 for(let y=0;y<height;y++)for(let x=0;x<width;x++){
   const color=colorAt(x,y)
   if(color)pixels.writeUInt32BE(parseInt(color+'ff',16),y*(width*4+1)+x*4+1)
 }
 fs.writeFileSync(root+'textures/'+file+'.png',Buffer.concat([
   Buffer.from('89504e470d0a1a0a','hex'),chunk('IHDR',Buffer.concat([uint(width),uint(height),Buffer.from([8,6,0,0,0])])),
   chunk('IDAT',z.deflateSync(pixels)),chunk('IEND',Buffer.alloc(0))]))
}
fs.mkdirSync(root+'textures/relic',{recursive:true})
// Shared copper and dark enamel nameplate. The lettering is localized at runtime.
write('relic/plaque',32,8,(x,y)=>{
 const edge=Math.min(x,31-x)
 if(y===0&&x===4)return "ffffff" // neutral sample for the metalwork
 if(y===0)return colors[edge<2?'o':x<10?'y':'g']
 if(y===7)return colors.k
 if(y===6)return colors[edge>1?'r':'o']
 if(edge===0)return colors.o
 if(edge===1)return colors.g
 if(edge===2&&(y===2||y===4))return colors.y
 return colors[edge===2||y===1?'s':'k']
})
const frames=Array.from({length:32},(_,i)=>frame(2*Math.PI*i/32,true))
const inventory=frame(0)
names.forEach((name,i)=>{
 write('item/'+name,32,32,(x,y)=>colors[inventory[i*32+x+96*y]])
 write('relic/'+name,32,32*32,(x,y)=>colors[frames[y>>5][i*32+x+(y%32)*96]])
 const tex='hc5core:item/'+name
 for(const [folder,model] of Object.entries({
   block:{textures:{particle:tex},elements:[]},
   item:{parent:'minecraft:item/generated',textures:{layer0:tex}}
 }))fs.writeFileSync(root+'models/'+folder+'/'+name+'.json',JSON.stringify(model)+'\n')
})
