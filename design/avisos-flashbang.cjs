// Audition the same approach with four different families of mono creature sounds.
// node design/avisos-flashbang.cjs <ffmpeg> [directory]
const fs=require('node:fs'), {execFileSync}=require('node:child_process')
const ff=process.argv[2]||'ffmpeg', out=process.argv[3]||'build/muestras/avisos'
const sr=48000, tau=Math.PI*2, {sin,exp,cos,sqrt}=Math
let seed=2237
const random=()=> (seed=(Math.imul(seed,1664525)+1013904223)>>>0)/4294967296
const buf=s=>new Float32Array(Math.round(s*sr))
const hump=(t,c,w)=>exp(-(((t-c)/w)**2))
// An air or tissue resonance, excited by noise or by an irregular glottal pulse.
function band(b,f,width,gain,source){
  let x=0,y=0,sq=0
  let r=exp(-Math.PI*width/sr), a=2*r*cos(tau*f/sr)
  let w=buf(b.length/sr)
  for(let i=0;i<w.length;i++){
    const v=(source?source[i]:random()-.5)+a*x-r*r*y
    y=x;x=v;w[i]=v;sq+=v*v
  }
  let norm=sqrt(w.length/sq)
  for(let i=0;i<b.length;i++) b[i]+=w[i]*norm*gain(i/sr)
}
function take(kind){
  const b=buf(.36), shift=.9+.2*random()
  if(kind==='latido'){
    let gap=.119+random()*.022
    for(let [at,g,f] of [[.041,1,79],[gap+.041,.65,102]]){
      band(b,f*shift,51,t=>g*hump(t,at,.035))
      band(b,158,110,t=>g*.43*hump(t,at-.005,.025))
      band(b,328,300,t=>g*.12*hump(t,at-.015,.019))
    }
  }else if(kind==='jadeo'){
    let peak=.113*shift
    band(b,436*shift,255,t=>.66*hump(t,peak,.075))
    band(b,939*shift,413,t=>.43*hump(t,peak*.88,.059))
    band(b,2200,1160,t=>.16*hump(t,peak*.76,.046))
    band(b,167,138,t=>.48*hump(t,.17,.058))
    for(let i=0;i<b.length;i++) b[i]*=.85+.12*sin(tau*27*i/sr)+.08*sin(tau*53*i/sr)
  }else if(kind==='crujido'){
    for(let n=0;n<84;n++){
      let at=Math.round((.027+.19*random()**1.9)*sr), g=.09+random()**4
      let x=0,y=0,rate=.08+random()*.41
      for(let i=0;i<2600;i++){
        x+=rate*(random()-.5-x);y+=.09*(x-y)
        b[at+i]+=(x-.69*y)*g*exp(-i/235)*(1-exp(-i/16))
      }
    }
    band(b,224,165,t=>.048*hump(t,.095,.071))
  }else{
    const throat=buf(.36)
    let phase=0
    for(let i=0;i<b.length;i++){
      let t=i/sr
      phase+=(40+36*hump(t,.062,.087)+8*sin(98*t))*shift/sr
      throat[i]=hump(phase%1,.25,.045)*(1+.61*sin(phase*3.13))+.15*(random()-.5)
    }
    band(b,307*shift,168,t=>.85*hump(t,.13,.10),throat)
    band(b,691*shift,218,t=>.67*hump(t,.123,.097),throat)
    band(b,1370,615,t=>.29*hump(t,.091,.083),throat)
  }
  let norm=.18/sqrt(b.reduce((s,v)=>s+v*v,0)/b.length)
  for(let i=0;i<b.length;i++) b[i]=.75*Math.tanh(b[i]*norm)*Math.min(1,i/500,(b.length-i)/1700)
  return b
}
function write(file,b,args){
  execFileSync(ff,['-y','-v','error','-f','f32le','-ar',String(sr),'-ac','1','-i','pipe:0',...args,file],{input:Buffer.from(b.buffer)})
}
function heartbeat(){
  seed=2237
  return Array.from({length:3},()=>take('latido'))
}
module.exports={heartbeat}
if(require.main!==module) return
fs.mkdirSync(out,{recursive:true})
let compare=buf(24)
for(const [i,kind] of ['latido','jadeo','crujido','grunido'].entries()){
  const versions=i===0?heartbeat():Array.from({length:3},()=>take(kind))
  const demo=buf(6)
  let at=.24
  for(let [j,dt] of [1.1,1.1,.75,.75,.50,.50,.30,.30,.30].entries()){
    let s=versions[[0,2,1,2,0,1,0,2,1][j]], start=Math.round(at*sr)
    for(let k=0;k<s.length;k++) demo[k+start]+=s[k]*(.36+j*.075)
    at+=dt
  }
  compare.set(demo,i*demo.length)
  write(out+'/'+(i+1)+'-'+kind+'.mp3',demo,['-b:a','192k'])
}
write(out+'/comparacion.mp3',compare,['-b:a','192k'])
