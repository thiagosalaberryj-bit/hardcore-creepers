function bulwarkDemo(){
 const name=t('Baluarte','Bulwark')
 const shot=(file,label,blocked,remaining)=>`<figure>
 <figcaption>${label}<span>${blocked}% ${t('de bloqueo','blocked')}</span></figcaption>
 <video muted playsinline preload="metadata" aria-label="${label}" poster="media/${file}.webp" src="media/${file}.mp4"></video>
 <div class="remaining">${t('Tras el impacto','After impact')} <strong>${remaining.toLocaleString(lang,{minimumFractionDigits:2})} / 20 ${t('PV','HP')}</strong></div>
 </figure>`
 return `<section class="bulwark" aria-labelledby="bulwark-title">
 <h2 id="bulwark-title" tabindex="-1">${img('enchanted_book')}${t('Baluarte en acción','Bulwark in action')}</h2>
 <p>${t('Baluarte es un encantamiento para el escudo. Cada nivel suma 5 puntos porcentuales de bloqueo frontal contra explosiones de creepers, hasta un máximo del 100 %.','Bulwark is a shield enchantment. Each level adds 5 percentage points of frontal protection against creeper blasts, up to 100%.')}</p>
 <div class="panel trial">
 <h3>${t('Acechador a 3 bloques · Grabación de la 2.1','Stalker at 3 blocks · Recorded in 2.1')}</h3>
 <p class="note">${t('Taiga · Perfil Vanilla · Día 3 · Dificultad Normal · Sin armadura','Taiga · Vanilla profile · Day 3 · Normal difficulty · No armor')}</p>
 <div class="takes">
 ${shot('shield',t('Escudo normal','Plain shield'),65,11.14)}
 ${shot('bulwark',name+' V',90,17.47)}
 </div>
 <div class="trial-controls">
 <button class="button" type="button" id="trial-play">${t('Reproducir','Play')}</button>
 <input type="range" id="trial-seek" min="0" max="5" step=".05" value="0" aria-label="${t('Posición de ambos videos','Position in both videos')}">
 <output for="trial-seek">0:00 / 0:05</output>
 </div>
 <p class="note" id="trial-status">${t('Los dos videos se reproducen juntos, sin sonido y con destellos.','Both clips play together, with flashes and no sound.')}</p>
 <aside>${t('En la 2.2, frente al Acechador, el escudo normal bloquea el 50 % y Baluarte V el 75 %. En los videos podés comparar el bloqueo de la versión anterior.','In 2.2, a plain shield blocks 50% of a Stalker’s frontal blast and Bulwark V blocks 75%. Both videos show the previous version’s shield mechanics.')}</aside>
 </div>
 <h3>${t('¿Dónde consigo el libro encantado?','Where can I find the enchanted book?')}</h3>
 <p>${t('Encantá un libro en la mesa de encantamientos o buscá la oferta de un bibliotecario de nivel 3. También puede aparecer en cofres de mazmorras y bibliotecas de fortalezas. Si tenés el escudo a mano, podés encantarlo directamente en la mesa.','Enchant a book at an enchanting table or check a journeyman librarian’s offers. Books may also appear in dungeon and stronghold library chests. You can enchant your shield directly at the table too.')}</p>
 <p>${t('Para llegar a Baluarte V, combiná dos libros de Baluarte IV en el yunque. Después colocá el escudo a la izquierda y el libro a la derecha.','Combine two Bulwark IV books at an anvil to get Bulwark V. Then put the shield on the left and the book on the right.')}</p>
 ${link('mob/acechador',t('Probar otros niveles de Baluarte','Try other Bulwark levels')+icon('arrow'),'plain')}
 </section>`
}

function setupBulwark(){
 const [plain,enchanted]=document.querySelectorAll('.takes video')
 const button=$('#trial-play'),seek=$('#trial-seek'),clock=$('.trial-controls output')
 const play=t('Reproducir','Play'),pause=t('Pausar','Pause'),replay=t('Repetir','Replay')
 $('#find-bulwark').onclick=()=>{
  const title=$('#bulwark-title')
  title.focus({preventScroll:true})
  title.scrollIntoView({behavior:motion.matches?'smooth':'instant'})
 }
 function display(time){
  seek.value=time
  clock.textContent='0:0'+Math.floor(time)+' / 0:05'
 }
 function stop(){
  plain.pause()
  enchanted.pause()
  button.textContent=plain.ended?replay:play
 }
 function jump(time){
  plain.currentTime=enchanted.currentTime=time
  display(time)
 }
 seek.oninput=()=>{jump(+seek.value);if(plain.paused)button.textContent=play}
 button.onclick=async()=>{
  if(!plain.paused){stop();return}
  if(plain.ended||+seek.value===5)jump(0)
  button.textContent=pause
  try{
   await Promise.all([plain.play(),enchanted.play()])
  }catch(error){
   if(error.name==='AbortError')return
   stop()
   $('#trial-status').textContent=t('No se pudieron reproducir los videos. Volvé a intentarlo.','Unable to play both clips. Please try again.')
  }
 }
 plain.ontimeupdate=()=>{
  if(plain.seeking)return
  display(plain.currentTime)
  if(!enchanted.seeking&&Math.abs(plain.currentTime-enchanted.currentTime)>.09)enchanted.currentTime=plain.currentTime
 }
 plain.onended=stop
}
