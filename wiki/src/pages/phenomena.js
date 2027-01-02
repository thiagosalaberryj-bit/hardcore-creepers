// Damage against players. A featured event replaces the ordinary Hardcore
// bonus. Keep the two rounds to whole percentage points used by Balance and Growth.
function blastScale(m,index,event,growth=0){
 const base=Math.round(Math.round(m.damage*100)*m.hits[index])
 const bonus=event?.needs.includes(m.id)?1+event.blast[index]/100:index===2?m.bonus:1
 return {bonus,damage:Math.round(base*(1+growth))/100*bonus}
}

function multiplierRows(data,language,event,readDamage){
 const format=value=>'×'+value.toLocaleString(language==='es'?'es-AR':'en-US',{maximumFractionDigits:4})
 return event.needs.map(id=>{
  const m=data.monsters.find(m=>m.id===id)
  const value=encounter=>format(readDamage(m,encounter))
  return `<tr><th scope="row"><img class="pixel" alt="" src="${data.images['goal'+m.goal]}">${data[language].entries[id][0]}</th><td>${value(null)}</td><td>${value(event)}</td></tr>`
 }).join('')
}

// The static guide and the in-browser reader use the same content and routes.
function phenomenaContent(data,language,t,path){
 const {entries,phenomena}=data[language]
 const notes={
  forest:[
   t('Bosques, taigas y cerezales','Forests, taigas and cherry groves'),
   t('Buscá un claro. Las hojas tiemblan antes de que salte el Emboscador. Las chispas doradas delatan al Acechador en los flancos.','Head for a clearing. Leaves shake before an Ambusher drops. Watch for a Stalker’s gold sparks on your flanks.')],
  sand:[
   t('Desiertos, sabanas y badlands · Día','Deserts, savannas and badlands · Daytime'),
   t('El remolino dura cuatro segundos donde saltó el Kamikaze. Si lo cruzás, te lanza al aire. La ola de arena del Demoledor recorre 36 bloques en 2,25 segundos. Ponete detrás de una pared para evitar la arena en los ojos.','A whirlwind stays where the Kamikaze jumped for four seconds. Crossing it launches you into the air. The Demolisher’s sand wave travels 36 blocks in 2.25 seconds. Get behind a wall to keep sand out of your eyes.')],
  mist:[
   t('Selvas, pantanos y manglares','Jungles, swamps and mangrove swamps'),
   t('Podés atravesar la bruma. Lo peligroso es el gas violeta del Corruptor. Lavá el olor en agua para que el Cazador pierda el rastro.','The haze is safe. Avoid the Corruptor’s purple gas and wash off the scent in water to throw the Hunter off your trail.')],
  visitors:[
   t('De noche, tras 10 minutos de actividad a 128 bloques o menos de tu cama','At night after 10 active minutes within 128 blocks of your bed'),
   t('Alejate de puertas y ventanas cuando brillen en azul. Las paredes sólidas frenan a los Fantasmas. Dormir hasta el amanecer cancela la visita.','Back away from doors and windows when they glow blue. Solid walls stop the intruders. Sleeping through the night cancels the visit.')],
  depths:[
   t('Tras 5 minutos en cuevas, lejos de casa o más de 32 bloques por debajo de tu cama','After 5 minutes in caves, away from home or more than 32 blocks below your bed'),
   t('Cuando se apague la cueva, aprovechá el destello del Flashbang. El contorno celeste revela a los Fantasmas. Quedate bajo tierra hasta el final.','When the cave goes dark, use the flash to spot sky-blue outlines of invisible enemies. Stay underground until the end.')],
  storm:[
   t('Día · Cinco fases','Daytime · Five phases'),
   t('Salí de las marcas azules antes del rayo. Si dos Tempestad se conectan, tenés dos segundos para salir de la línea. Evitá el suelo electrificado.','Get clear of blue markers before lightning strikes. When two Tempests connect, you have two seconds to leave the line. Avoid electrified ground.')],
  horizon:[
   t('Noche · Cuatro fases','Night · Four phases'),
   t('Buscá techo antes del pulso. Mantenete a más de cinco bloques de los pozos. Si llegás al centro, mirá hacia la salida y saltá. Llevá perlas contra la atracción de Singularidad.','Find a roof before each pulse. Stay over five blocks from wells. At the center, face your escape route and jump. Bring ender pearls to escape a Singularity’s pull.')],
  collapse:[
   t('Noche · Cuatro fases','Night · Four phases'),
   t('Mirá al sur. Cuando un Tempestad carga a Singularidad, el núcleo pasa de violeta a celeste. Buscá cobertura sólida y vigilá las islas que caen después del pulso.','Look south. When a Tempest charges a Singularity, the core turns from violet to cyan. Take solid cover and watch for falling islands after a pulse.')]
 }
 const card=event=>{
  const {id,needs,day}=event
  const final=id==='collapse',global=final||id==='storm'||id==='horizon'
  const warning=id==='horizon'?45:final?30:15
  const duration=global?(id==='storm'?t('Hasta el anochecer','Until dusk'):t('Hasta el amanecer','Until dawn')):t('Hasta 3 min','Up to 3 min')
  const rewards=final?[8,24]:global?[6,16]:[3,8]
  const prices=final?[[10,32],[18,64]]:global?[[8,24],[12,48],[16,64]]:[[5,16],[8,32],[12,48]]
  const cost=([xp,lapis])=>xp+t(' niveles + ',' levels + ')+lapis+t(' lapislázulis',' lapis')
  const rows=[
   [t('Presagio','Warning'),warning+' s'],
   [t('Combate','Combat'),duration],
   global?[t('Por oportunidad válida','Per eligible window'),final?'1%':'5%']:[t('Radio','Radius'),t('128 bloques','128 blocks')],
   [t('Primera victoria','First victory'),cost(rewards)]
  ]
  const {name,power,item,detail}=phenomena[id]
  const [where,tip]=notes[id]
  const variants=needs.map(v=>`<a href="${path('mob/'+v)}">${entries[v][0]}</a>`).join(' · ')
  return `<section class="encounter" id="event-${id}" data-encounter="${id}">
   <div class="panel event-guide">
   <div class="event-picture">
    <img class="pixel" src="${data.images['event-'+id]}" alt="" width="160" height="88">
    <dl class="event-stats">${rows.map(([label,value])=>`<dt>${label}</dt><dd>${value}</dd>`).join('')}</dl>
   </div>
   <div class="event-copy">
    <div class="kicker">${t('Día','Day')} ${day} · ${global?t('Global','Global'):t('Regional','Regional')}</div>
    <h2>${name}</h2>
    <strong>${where}</strong>
    <p>${variants}${final?` <button type="button" class="unknown" aria-controls="charged-entry" aria-expanded="false" aria-label="${t('Creeper desconocido','Unknown creeper')}" hidden><img class="pixel" src="${data.images.goal41}" alt="">???</button>`:''}</p>
    ${final?`<div id="charged-entry" hidden>
     <strong>${t('Creeper desconocido','Unknown creeper')}</strong>
     <p>${t('Un rayo. Un destello celeste. Una sola lectura antes del impacto.','One bolt. A flash of cyan. A single reading before impact.')}</p>
     <dl><div><dt>${t('Vida','Health')}</dt><dd>???</dd></div><div><dt>${t('Potencia','Power')}</dt><dd>24</dd></div><div><dt>${t('Mecha','Fuse')}</dt><dd>???</dd></div></dl>
    </div>`:''}
    <p>${tip}</p>
    ${final?`<p><b>${t('Requisito','Requirement')}</b> · ${t('Una misma persona presente debe haber ganado La tormenta eterna y La noche del horizonte.','One player present must have won both The Eternal Storm and The Event Horizon.')}</p>`:''}
    <div class="power-reward"><b>${power} · ${item}</b><p>${detail}</p></div>
   </div>
   </div>
   <div class="event-costs"><div class="panel">
    <h3>${t('Multiplicador de daño','Damage multiplier')}</h3>
    <div class="mult-controls" hidden>
     <label>${t('Perfil','Profile')}<select data-mode>${['Vanilla',t('Avanzado','Advanced'),'Hardcore',t('Personalizado','Custom')].map((mode,i)=>`<option value="${i}">${mode}</option>`).join('')}</select></label>
     <label>${t('Día','Day')}<input data-when type="number" min="${day}" max="150" value="${day}" inputmode="numeric"></label>
    </div>
    <table class="multipliers">
     <thead><tr><th scope="col">Creeper</th><th scope="col">${t('Sin evento','No event')}</th><th scope="col">${t('En evento','In event')}</th></tr></thead>
     <tbody aria-live="polite">${multiplierRows(data,language,event,(m,e)=>blastScale(m,1,e).damage)}</tbody>
    </table>
    <p class="note multiplier-caption">${t('Perfil Avanzado, antes del aumento por progreso.','Advanced profile, before progression bonuses.')}</p>
    </div><div class="panel">
    <h3>${t('Costo por nivel','Cost per rank')}</h3>
    <div class="cost-power"><img class="pixel" alt="" src="${data.images['goal'+event.emblem]}"><span>${power}<small>${item}</small></span></div>
    <dl class="event-stats">${prices.map((price,i)=>`<dt>${t('Nivel','Rank')} ${'I'.repeat(i+1)}</dt><dd>${cost(price)}</dd>`).join('')}</dl>
    <p class="note">${t('Cada victoria suma un uso gratis de nivel I.','Each win grants one free rank I use.')}</p>
    </div></div>
  </section>`
 }
 const tile=({id,day,emblem})=>`<button class="event-choice" data-pick="${id}" aria-controls="event-${id}">
  <img class="pixel" width="40" height="40" src="${data.images['goal'+emblem]}" alt="">
  <span>${t('Día','Day')} ${day}</span><strong>${phenomena[id].name}</strong>
 </button>`
 return `<div class="encounters" role="group" aria-label="${t('Elegí un fenómeno','Choose an event')}" hidden>${data.events.map(tile).join('')}</div>
 <div class="event-deck">${data.events.map(card).join('')}</div>
 <div class="event-help">
 <section class="event-chapter" id="calendar" tabindex="-1"><h2>${t('Calendario y requisitos','Calendar and requirements')}</h2>
 <div class="schedule">
 <div class="panel cadence"><strong>${t('Cada 5 a 10 días del mundo','Every 5 to 10 in-game days')}</strong>
 <p>${t('La fecha de cada fenómeno marca su desbloqueo. A partir de ese día, puede empezar en la siguiente oportunidad si cumplís los requisitos.','Each date marks when an event unlocks. From that day on, the event can start at the next opportunity if you meet the requirements.')}</p></div>
 <div class="panel"><h3><img class="pixel" src="${data.images.goal3}" alt="">${t('Encuentros regionales','Regional events')}</h3>
 <p>${t('Todos los encuentros regionales que cumplen los requisitos tienen la misma probabilidad.','All eligible regional events have equal odds.')}</p>
 <p>${t('Para el bosque, la arena o la niebla, caminá 1.000 bloques o viajá 30 minutos. Si tenés cama, la cuenta empieza tras 30 segundos a más de 144 bloques de ella.','For forest, sand or mist, walk 1,000 blocks or travel for 30 minutes. If you have a bed, stay over 144 blocks away for 30 seconds to start the count.')}</p>
 <p>${t('Pasá 2 minutos en la misma familia de biomas y cruzá a otro chunk. Si salís durante el combate, tenés 30 segundos para volver. Podés cruzar ríos.','Spend 2 minutes in the same biome family and cross into another chunk. If you leave during combat, you have 30 seconds to return. You can cross rivers.')}</p></div>
 <div class="panel"><h3><img class="pixel" src="${data.images.goal52}" alt="">${t('Fenómenos globales','Global events')}</h3>
 <p>${t('Durante un fenómeno global no podés dormir. El colapso requiere dos victorias previas, una en La tormenta eterna y otra en La noche del horizonte.','You can’t sleep during global events. The Collapse requires two previous wins, one in The Eternal Storm and one in The Event Horizon.')}</p>
 <p>${t('El jugador que ganó ambos encuentros debe estar presente. Las victorias de jugadores distintos no se combinan.','The player who won both events must be present. Wins by different players cannot be combined.')}</p></div>
 </div>
 </section>
 <section class="event-chapter" id="rewards" tabindex="-1"><h2>${t('Cuadros, reliquias y poderes','Paintings, relics and powers')}</h2>
 <div class="event-reward"><img class="screen" src="${data.images['colapso'+t('','-en')]}" alt="${t('Ficha de El colapso con dos cuadros y un premio por cobrar','The Collapse with two paintings and one unclaimed reward')}"><div>
 <h3>${t('Al presenciar el encuentro','Witness an event')}</h3>
 <p>${t('Abrí la ficha del fenómeno en el marcador violeta para retirar tu cuadro, incluso si morís.','Open the event entry on the purple bookmark to claim your painting, even if you die.')}</p>
 <h3>${t('Al ganar','Win the encounter')}</h3>
 <p>${t('Cada victoria suma un uso gratis de nivel I. En Encantar, elegí el equipo y confirmá. Los usos se acumulan. La primera victoria en cada fenómeno global también da una reliquia con tu nombre y el día de la victoria.','Each win grants a free rank I use. Select Enchant, choose your gear and confirm. Uses stack. Your first win in each global event also awards a relic with your name and victory date.')}</p>
 <h3>${t('Al mejorar tu equipo','Upgrade your gear')}</h3>
 <p>${t('Usá niveles y lapislázuli en el bestiario. Impacto sísmico llega a II y los demás poderes a III. Solo podés aplicarlos desde el libro. El yunque sirve para reparar o renombrar la pieza.','Spend levels and lapis in the bestiary. Seismic Impact goes up to II and the others to III. These powers are exclusive to the book. Use an anvil to repair or rename the item.')}</p>
 </div></div>
 </section>
 <section class="event-chapter" id="chronicler" tabindex="-1"><h2>${t('Cronista del fin','End Chronicler')}</h2>
 <div class="event-reward"><img class="screen" src="${data.images['cronista'+t('','-en')]}" alt="${t('Certificado de Cronista del fin con las ocho primeras victorias','End Chronicler certificate with all eight first victories')}"><div>
 <h3>${t('Tu primera victoria en cada fenómeno','Your first win in every event')}</h3>
 <p>${t('Sobreviví una vez a cada fenómeno disponible en tu mundo. En Logros → Fenómenos, cobrá tu certificado personal junto con 20 niveles y 64 lapislázulis.','Survive each available event once. Claim your personal certificate, 20 levels and 64 lapis under Achievements → Phenomena.')}</p>
 <h3>${t('Fechas y reposición','Dates and replacements')}</h3>
 <p>${t('Colgá el certificado y hacé clic derecho con la mano vacía para consultar las fechas. Si lo perdés, volvé al logro pasados 7 días del mundo desde el último cobro. Dejá espacio en el inventario y asegurate de no llevar otra copia. Las fechas se conservan.','Hang the certificate and right-click with an empty hand to check the dates. If lost, return to the achievement 7 in-game days after the last claim. Leave a free slot and make sure you aren’t carrying a copy. Your dates are preserved.')}</p></div></div></section>
 </div>`
}
if(typeof module!=='undefined')module.exports=phenomenaContent

function phenomenaPage(){
 return `<article class="wrap article phenomena">
 ${title(t('Fenómenos','Phenomena'),'goal52')}
 ${phenomenaContent(guide,lang,t,href)}</article>`
}
function setupPhenomena(){
 const gallery=$('.encounters')
 const jump=document.createElement('div')
 jump.className='chapter-links'
 for(const chapter of document.querySelectorAll('.event-chapter')){
  const button=document.createElement('button')
  button.className='plain'
  button.textContent=chapter.querySelector('h2').textContent
  button.onclick=()=>{
   chapter.focus({preventScroll:true})
   chapter.scrollIntoView({behavior:motion.matches?'smooth':'instant'})
  }
  jump.append(button)
 }
 gallery.before(jump)
 gallery.hidden=false
 const choices=[...gallery.querySelectorAll('button')]
 const mystery=$('.unknown'),entry=$('#charged-entry')
 mystery.hidden=false
 mystery.onclick=()=>{
  entry.hidden=!entry.hidden
  mystery.setAttribute('aria-expanded',String(!entry.hidden))
 }
 let mode=selectedProfile,when=worldDay
 function updateMultipliers(panel,event){
  const controls=panel.querySelector('.mult-controls')
  const profile=controls.querySelector('[data-mode]'),date=controls.querySelector('[data-when]')
  const rows=panel.querySelector('.multipliers tbody')
  controls.hidden=false
  profile.value=mode
  date.value=Math.max(when,event.day)
  function draw(){
   const d=+date.value
   rows.innerHTML=multiplierRows(guide,lang,event,(m,e)=>attributes(m,d,mode,e).damage)
   const caption=scaleHits
    ?t('Daño de explosión contra jugadores con el progreso del día elegido.','Blast damage against players with progression for the selected day.')
    :t('Daño de explosión contra jugadores sin daño progresivo.','Blast damage against players with progressive damage off.')
   panel.querySelector('.multiplier-caption').textContent=mode===2
    ?caption+t(' El bono del evento reemplaza al habitual de Hardcore.',' The event bonus replaces the usual Hardcore bonus.')
    :caption
  }
  profile.onchange=()=>{mode=+profile.value;draw()}
  date.oninput=()=>{if(date.value&&date.validity.valid){when=+date.value;draw()}}
  date.onchange=()=>{
   when=Math.max(event.day,Math.min(150,Math.round(+date.value)))
   date.value=when
   draw()
  }
  draw()
 }
 let stopBanner
 function show(current){
  stopBanner?.()
  stopBanner=animateEventBanner($('.panorama'),current.dataset.pick)
  if(current.getAttribute('aria-pressed')==='true')return
  for(const button of choices){
   const selected=button===current
   button.setAttribute('aria-pressed',String(selected))
   const panel=$('#event-'+button.dataset.pick)
   panel.hidden=!selected
   if(selected)updateMultipliers(panel,guide.events.find(event=>event.id===button.dataset.pick))
  }
 }
 choices.forEach(button=>button.onclick=()=>show(button))
 const linked=online&&choices.find(b=>location.hash==='#event-'+b.dataset.pick)
 show(linked||choices.find(b=>b.dataset.pick===encounterId)||choices[0])
 if(linked)requestAnimationFrame(()=>$('#event-'+linked.dataset.pick)?.scrollIntoView({block:'start'}))
 return ()=>stopBanner()
}
