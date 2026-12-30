// Original mono game sounds. Pass the path to ffmpeg as the first argument.
const {execFileSync}=require('node:child_process')
const fs=require('node:fs'), path=require('node:path')
const ff=process.argv[2]||'ffmpeg', rate=48000, tau=2*Math.PI
const {sin,cos,min,max,exp,pow,round,tanh}=Math
let seed=1729
function rand(){return (seed=(Math.imul(1664525,seed)+1013904223)>>>0)/4294967296}
const buf=s=>new Float32Array(round(rate*s))
const env=(t,a,d)=>t<0?0:(1-exp(-t/a))*exp(-t/d)
const swell=(t,mid,w)=>exp(-(((t-mid)/w)**2))
function add(b,at,len,fn){
  let k=round(at*rate)
  for(let i=0;i<len*rate && i+k<b.length;i++)b[i+k]+=fn(i/rate)
}
// Second order resonator driven by deterministic broadband noise.
function wind(b,f,band,gain){
  let r=exp(-Math.PI*band/rate),c=2*r*cos(tau*f/rate),s=-r*r
  let a=0,d=0,out=new Float32Array(b.length),energy=0
  for(let i=0;i<b.length;i++){
    let y=2*rand()-1+c*a+s*d
    d=a;a=y;out[i]=y;energy+=y*y
  }
  let norm=Math.sqrt(b.length/energy)
  for(let i=0;i<b.length;i++)b[i]+=out[i]*norm*gain(i/rate)
}
function ring(b,at,notes,vol,decay){
  for(let [hz,g] of notes){
    let phase=rand()*tau
    add(b,at,decay*7,t=>g*vol*sin(phase+tau*hz*t)*env(t,.001,decay))
  }
}
function space(b,n,decay,gain){
  const dry=b.slice()
  for(let j=0;j<n;j++){
    let delay=.024+(j+rand())*decay*4/n, k=round(delay*rate)
    let level=gain*(j%2===0?1:-1)*exp(-delay/decay)
    let lp=0
    for(let i=k;i<b.length;i++){
      lp+=(dry[i-k]-lp)*.29
      b[i]+=lp*level
    }
  }
}
function save(name,b,peak,drive=1,loop=0){
  let fade=round(loop*rate)
  if(fade){
    let count=b.length-fade
    for(let i=0;i<fade;i++){
      let theta=i/fade*Math.PI/2
      b[i]=b[i+count]*cos(theta)+b[i]*sin(theta)
    }
    b=b.subarray(0,count)
  }
  let hi=0
  for(let i=0;i<b.length;i++){
    b[i]=tanh(b[i]*drive)*(loop?1:min(1,i/55,(b.length-i)/2300))
    hi=max(hi,Math.abs(b[i]))
  }
  let energy=0
  for(let i=0;i<b.length;i++){b[i]*=peak/hi;energy+=b[i]*b[i]}
  const file=(process.argv[3]||'src/main/resources/assets/hc5core/sounds')+'/'+name+'.ogg'
  fs.mkdirSync(path.dirname(file),{recursive:true})
  execFileSync(ff,['-hide_banner','-loglevel','error','-y','-f','f32le','-ar',String(rate),'-ac','1','-i','pipe:0','-c:a','libvorbis','-q:a','5',file],{input:Buffer.from(b.buffer,0,b.byteLength)})
  console.log(name,b.length/rate,Math.round(10*Math.log10(energy/b.length))+' dB RMS')
}
// Broadband impulses with independent grain, size and damping on each contact.
function strike(b,at,volume,size,tail){
  let a=0,d=0,e=0
  const hi=min(.96,.43/size),mid=.104/size,lo=.028/size
  add(b,at,tail*7,t=>{
    let n=rand()*2-1
    a+=(n-a)*hi
    d+=(a-d)*mid
    e+=(d-e)*lo
    return volume*((a-d)*env(t,.0003,tail*.23)+(d-e)*2*env(t,.0007,tail*.51)+e*5*env(t,.001,tail))
  })
}
// Use the same three double beats as the first audition.
require('./avisos-flashbang.cjs').heartbeat().forEach((b,i)=>
  save('flashbang/warning'+(i?i+1:''),b,.78,.25))
// Separate seed keeps the blast and aftermath unchanged when tuning the cue.
seed=984383024
// A sharp fracture, followed by a deep pressure wave and granular glass reflections.
{
  let b=buf(2.15)
  wind(b,3900,3300,t=>.55*env(t,.0008,.042))
  wind(b,1200,910,t=>.32*env(t,.002,.16))
  wind(b,180,140,t=>.46*env(t,.003,.25))
  wind(b,77,60,t=>.47*env(t,.012,.32))
  add(b,.004,1.5,t=>1.04*sin(tau*(46*t+9*(1-exp(-29*t))))*env(t,.002,.16))
  for(let i=0;i<19;i++)ring(b,.045+rand()**2*.57,[[760+rand()*2350,1]],.11,.063+rand()*.09)
  space(b,47,.31,.094)
  save('flashbang/explosion',b,.88,1.65)
}
// Filtered pressure and two slowly beating partials replace the continuous piercing tone.
{
  let b=buf(5.6)
  wind(b,135,75,t=>.054+.012*sin(4*t))
  wind(b,455,225,t=>.049+.019*sin(t*4.4))
  wind(b,1170,740,t=>.022+.021*swell(t,1,.56))
  add(b,0,5.6,t=>(.12+.035*cos(3.8*t))*(sin(tau*654*t+.65*sin(3*t))+.36*sin(tau*657*t))
    +.072*sin(tau*217*t)+.036*sin(tau*1065*t+.7*sin(1.9*t)))
  save('flashbang/ringing',b,.29,1,.6)
}
// Soft, irregular reflections. Rock and dirt absorb high frequencies with distance.
function cave(b,decay){
  const dry=b.slice()
  for(let k=0;k<315;k++){
    let delay=.025+rand()*decay*4, offset=round(delay*rate)
    let amount=(rand()-.5)*.19*exp(-delay/decay)
    let cutoff=.17/(1+delay*7), lp=0
    for(let i=offset;i<b.length;i++){
      lp+=(dry[i-offset]-lp)*cutoff
      b[i]+=lp*amount
    }
  }
  let a=0,d=0
  for(let i=0;i<b.length;i++){
    a+=(b[i]-a)*.29
    d+=(a-d)*.25
    b[i]=d
  }
}
// A pair of muffled blows through rock, each trailing off into grit.
for(let take=1;take<=2;take++){
  let b=buf(2.1)
  for(let [at,vol] of [[.04,1],[take===1?.44:.35,.77]]){
    strike(b,at,vol*.61,1.75,.056)
    strike(b,at+.016,vol*.5,2.5,.077)
    for(let i=0;i<34;i++) strike(b,at+.019+rand()**2*.28,vol*.14*rand(),1+rand(),.012)
    wind(b,135,130,t=>.18*vol*env(t-at,.009,.108))
    wind(b,388,320,t=>.063*vol*env(t-at,.005,.052))
  }
  cave(b,.34)
  save('depths/answer'+take,b,.78,1.35)
}
// A slab shifts, followed by gravel that bounces at progressively shorter intervals.
{
  let b=buf(3.4)
  wind(b,90,86,t=>.12*swell(t,.56,.29)+.046*swell(t,1.32,.42))
  wind(b,350,330,t=>.074*swell(t,.63,.27))
  wind(b,1380,1100,t=>.036*swell(t,.84,.45))
  for(let i=0;i<183;i++){
    let at=.18+rand()**1.25*2.35, size=.65+rand()**2*1.9, g=.29*rand()*exp(-at*.51)
    let jump=.06+rand()*.19
    for(let j=0;j<4;j++){
      strike(b,at,g,size,.014*size)
      at+=jump; jump*=.59;g*=.55
    }
  }
  cave(b,.31)
  save('depths/rubble',b,.48,1.18)
}
// Water splashing onto uneven rock. Use scattered impacts rather than pitched drops.
function drop(b,at,g){
  strike(b,at,g,.51,.015)
  for(let i=0;i<18;i++) strike(b,at+.006+rand()**2*.11,g*rand()*.36,.29+rand()*.35,.01)
}
{
  let b=buf(36),pool=buf(36)
  // Irregular, overlapping draughts. No oscillator or repeating heartbeat underneath.
  for(let [f,width,vol] of [[68,68,.053],[172,153,.039],[346,253,.022],[965,882,.012],[2450,2130,.006]]){
    let peaks=Array.from({length:9},()=>[rand()*36,.6+rand()*2.6,rand()*.83])
    wind(b,f,width,t=>{
      let flow=.43
      for(let [at,w,g] of peaks) flow+=g*swell(t,at,w)
      return vol*flow
    })
  }
  for(let at of [1.07,1.44,4.86,8.02,11.25,11.62,17.39,20.44,21.53,26.14,30.7,30.98,34.01])
    drop(pool,at,.19+rand()*.29)
  for(let i=0;i<5;i++){
    let at=rand()*32
    for(let j=0;j<12;j++) strike(pool,at+rand()**2*.47,rand()*.105,.5+rand(),.024)
  }
  cave(pool,.38)
  for(let i=0;i<b.length;i++) b[i]+=pool[i]
  save('depths/hollow',b,.48,1.48,2)
}
