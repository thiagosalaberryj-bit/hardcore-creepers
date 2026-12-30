const records=[
 {art:'ultimo_siseo',title:()=>'Punto de fuga',src:'media/punto-de-fuga.mp3'},
 {art:'despues_del_trueno',duration:guide.thunderDuration,title:()=>t('Después del trueno','After the Thunder'),src:'media/despues-del-trueno.ogg'}
]
// The media node stays outside the router. Only its controls move between
// the book and the bottom of the viewport.
function createRecord(){
 const audio=document.createElement('audio')
 audio.preload='metadata'
 let current=0,pendingSeek
 audio.src=records[current].src
 audio.hidden=true
 const record=document.createElement('section')
 record.className='record'
 record.innerHTML=`${img(records[current].art)}<div class="track"><h3></h3><div class="transport">
 <button id="play" class="button"></button><input id="seek" type="range" min="0" max="1" value="0" step="0.1">
 <span id="clock"></span><button id="mute"></button>
 </div><small role="status"></small></div>
 <button id="stop-track"><svg viewBox="0 0 16 16" aria-hidden="true"><path stroke="currentColor" stroke-width="2.5" d="M3 3l10 10M3 13L13 3"/></svg></button>`
 document.body.append(audio,record)
 let slot,active=false,visible=false
 const observer=new IntersectionObserver(([entry])=>{
  if(entry.target!==slot)return
  visible=entry.intersectionRatio>=.55
  place()
 },{threshold:[0,.55,1]})
 function place(){
  const docked=active&&!visible
  if(docked&&slot&&!record.classList.contains('dock'))slot.style.minHeight=record.offsetHeight+'px'
  const target=docked||!slot?document.body:slot
  if(record.parentNode!==target)target.append(record)
  record.hidden=!slot&&!active
  record.classList.toggle('dock',docked)
  document.body.classList.toggle('listening',docked)
  if(slot&&!docked)slot.style.minHeight=''
 }

 const clock=$('#clock'),status=$('.record small')
 const play=$('#play'),mute=$('#mute'),seek=$('#seek')
 const symbol=path=>`<svg viewBox="0 0 16 16" aria-hidden="true"><path fill="currentColor" d="${path}"/></svg>`
 const time=s=>Math.floor(s/60)+':'+String(Math.floor(s%60)).padStart(2,'0')
 function update(){
  // Browsers can estimate the length of a streaming Ogg from its initial bitrate.
  const duration=records[current].duration||(Number.isFinite(audio.duration)?audio.duration:0)
  seek.disabled=!duration
  seek.max=duration||1
  seek.value=audio.currentTime
  seek.style.setProperty('--played',(duration?100*audio.currentTime/duration:0)+'%')
  seek.setAttribute('aria-valuetext',time(audio.currentTime))
  clock.textContent=time(audio.currentTime)+' / '+time(duration)
 }
 function buttons(){
  record.classList.toggle('playing',!audio.paused)
  play.setAttribute('aria-label',audio.paused?t('Reproducir','Play'):t('Pausar','Pause'))
  play.innerHTML=symbol(audio.paused?'M3 1v14h2v-2h3v-2h3V9h3V7h-3V5H8V3H5V1z':'M2 2h4v12H2zm8 0h4v12h-4z')
  mute.setAttribute('aria-label',audio.muted?t('Activar sonido','Unmute'):t('Silenciar','Mute'))
  mute.innerHTML=symbol('M1 5h3V3h2V1h2v14H6v-2H4v-2H1z'+(audio.muted?'M10 5h2v2h1V5h2v2h-2v2h2v2h-2V9h-1v2h-2V9h2V7h-2z':'M10 5h2v6h-2zm3-2h2v10h-2z'))
 }
 function labelTrack(){
  const disc=records[current],title=disc.title()
  record.setAttribute('aria-label',title)
  record.querySelector('img').src=guide.images[disc.art]
  record.querySelector('h3').textContent=title
  for(const choice of document.querySelectorAll('[data-disc]')){
   choice.setAttribute('aria-pressed',String(+choice.dataset.disc===current))
   choice.onclick=()=>{
    if(+choice.dataset.disc!==current){
     current=+choice.dataset.disc
     pendingSeek=null
     audio.pause()
     if(audio.src.startsWith('blob:'))URL.revokeObjectURL(audio.src)
     audio.src=records[current].src
     labelTrack()
     update()
    }
    play.click()
   }
  }
 }
 play.onclick=async()=>{
  status.textContent=''
  if(!audio.paused)return audio.pause()
  try{await audio.play()}catch(error){if(error.name==='AbortError')return;status.textContent=t('No se pudo reproducir la pista.','Could not play track.')}
 }
 mute.onclick=()=>{audio.muted=!audio.muted}
 const stop=$('#stop-track')
 function dismiss(){
  pendingSeek=null
  active=false
  audio.pause()
  audio.currentTime=0
  update()
  place()
 }
 stop.onclick=dismiss
 audio.onended=dismiss
 audio.onplay=()=>{active=true;place();buttons()}
 audio.onvolumechange=audio.onpause=buttons
 audio.ondurationchange=audio.onloadedmetadata=audio.ontimeupdate=update
 // Some local servers send the entire file without supporting byte ranges.
 // Only buffer a seekable copy if the player actually tries to skip ahead.
 seek.oninput=async()=>{
  const time=Number(seek.value)
  if(!online||audio.src.startsWith('blob:')||audio.seekable.length&&audio.seekable.end(0)>0){
   audio.currentTime=time
   update()
   return
  }
  if(pendingSeek){pendingSeek.time=time;return}
  const request=pendingSeek={time}
  try{
   const response=await fetch(audio.src,{cache:'force-cache'})
   if(!response.ok)throw Error(response.status)
   const file=await response.blob()
   if(request!==pendingSeek)return
   const resume=!audio.paused
   audio.src=URL.createObjectURL(file)
   audio.currentTime=request.time
   if(resume)play.click()
  }catch{
   if(request===pendingSeek)status.textContent=t('No se pudo cambiar de posición.','Could not seek in this track.')
  }finally{
   if(request===pendingSeek)pendingSeek=null
  }
 }
 return ()=>{
  observer.disconnect()
  slot=$('#record-slot')
  labelTrack()
  visible=false
  if(slot)observer.observe(slot)
  seek.setAttribute('aria-label',t('Posición de la canción','Seek'))
  stop.setAttribute('aria-label',t('Detener y cerrar','Stop and close'))
  buttons()
  update()
  place()
 }
}
let mountRecord
function routeRecord(){
 if(!mountRecord&&$('#record-slot'))mountRecord=createRecord()
 mountRecord?.()
}
