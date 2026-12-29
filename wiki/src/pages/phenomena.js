// The static guide and the in-browser reader use the same content and routes.
function phenomenaContent(data,language,t,path){
 const {entries,phenomena}=data[language]
 const notes={
  forest:[
   t('Bosques, taigas y cerezales','Forests, taigas and cherry groves'),
   t('Buscá un claro. Las hojas tiemblan antes de que salte el Emboscador. Las chispas doradas delatan al Acechador en los flancos.','Head for a clearing. Leaves shake before an Ambusher drops. Watch for a Stalker’s gold sparks on your flanks.')],
  sand:[
   t('Desiertos, sabanas y badlands · Día','Deserts, savannas and badlands · Daytime'),
   t('Cada salto del Kamikaze deja un remolino. Esquivá de costado y salí del humo del Demoledor antes del siguiente salto.','Every Kamikaze jump leaves a whirlwind. Dodge sideways and clear the Demolisher’s smoke before the next leap.')],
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
   t('Global · Día · Cinco fases','Global · Daytime · Five phases'),
   t('Salí de las marcas azules antes del rayo. Si dos Tempestad se conectan, tenés dos segundos para salir de la línea. Evitá el suelo electrificado.','Get clear of blue markers before lightning strikes. When two Tempests connect, you have two seconds to leave the line. Avoid electrified ground.')],
  horizon:[
   t('Global · Noche · Cuatro fases','Global · Night · Four phases'),
   t('Buscá techo antes del pulso. Mantenete a más de cinco bloques de los pozos. Si llegás al centro, mirá hacia la salida y saltá. Llevá perlas contra la atracción de Singularidad.','Find a roof before each pulse. Stay over five blocks from wells. At the center, face your escape route and jump. Bring ender pearls to escape a Singularity’s pull.')],
  collapse:[
   t('Global · Noche · Cuatro fases','Global · Night · Four phases'),
   t('Mirá al sur. Cuando un Tempestad carga a Singularidad, el núcleo pasa de violeta a celeste. Buscá cobertura sólida y vigilá las islas que caen después del pulso.','Look south. When a Tempest charges a Singularity, the core turns from violet to cyan. Take solid cover and watch for falling islands after a pulse.')]
 }
 const card=({id,needs,day,blast})=>{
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
  return `<section class="panel encounter" data-encounter="${id}">
   <img class="pixel" src="media/event-${id}.png" alt="" width="160" height="88">
   <h3>${name}</h3>
   <strong>${t('Día','Day')} ${day} · ${where}</strong>
   <p>${variants}</p><p>${tip}</p>
   <dl class="event-stats">${rows.map(([label,value])=>`<dt>${label}</dt><dd>${value}</dd>`).join('')}</dl>
   <div><b>${power} · ${item}</b><p>${detail}</p>
   <details><summary>${t('Daño y costos por nivel','Damage and rank costs')}</summary>
    <p>${t('Daño de las explosiones','Blast damage')}</p>
    <dl class="event-stats">${['Vanilla',t('Avanzado','Advanced'),'Hardcore',t('Personalizado','Custom')].map((mode,i)=>`<dt>${mode}</dt><dd>+${blast[i]}%</dd>`).join('')}</dl>
    <p>${t('Cada victoria da un uso gratis de nivel I. Sin usos disponibles, estos son los precios por nivel.','Each win grants one free rank I use. When you run out, each rank costs the following.')}</p>
    <dl class="event-stats">${prices.map((price,i)=>`<dt>${power} ${'I'.repeat(i+1)}</dt><dd>${cost(price)}</dd>`).join('')}</dl>
   </details></div>
  </section>`
 }
 return `<aside>${t('Jugá en Supervivencia en el mundo normal. Para ganar, participá en al menos la mitad del combate sin morir y quedate en la zona hasta el final.','Play Survival in the Overworld. To win, take part in at least half the fight without dying and stay in the area until it ends.')}</aside>
 <details><summary>${t('¿Cuándo puede empezar un fenómeno?','When can an event start?')}</summary>
 <p>${t('El servidor espera de 5 a 10 días del mundo entre oportunidades. Revisa el horario, tu actividad y las variantes habilitadas. Las fechas indican cuándo se desbloquea cada fenómeno. El primer aviso puede tardar más en llegar.','The server waits 5 to 10 in-game days between opportunities. It checks the time, your activity and the enabled variants. These dates are unlock days. Your first warning may come later.')}</p>
 <p>${t('Para el bosque, la arena o la niebla, recorré 1.000 bloques a pie o viajá 30 minutos. Si tenés cama, la cuenta empieza a los 30 segundos de alejarte más de 144 bloques. Pasá dos minutos en la misma familia de biomas y cruzá de un chunk a otro. Durante el encuentro tenés 30 segundos para volver si salís del bioma. Podés cruzar ríos sin interrumpirlo.','For the forest, sand or mist, walk 1,000 blocks or travel for 30 minutes. If you have a bed, tracking starts after 30 seconds more than 144 blocks away. Spend two minutes in the same biome family and cross a chunk boundary. If you leave the biome during a fight, return within 30 seconds. You can cross rivers without interrupting it.')}</p>
 </details>
 <h2>${t('Cinco fenómenos regionales','Five regional phenomena')}</h2>
 <p>${t('Los encuentros regionales tienen el mismo peso entre los que cumplen los requisitos. El daño extra solo afecta a las variantes de cada ficha y reemplaza su bonificación habitual en Hardcore.','Eligible regional events have equal weight. Extra blast damage applies only to the variants listed on each card and replaces their usual Hardcore bonus.')}</p>
 <div class="encounters">${data.events.slice(0,5).map(card).join('')}</div>
 <h2>${t('Tres fenómenos globales','Three global phenomena')}</h2>
 <p>${t('El sueño se bloquea durante estos encuentros. Para que ocurra El colapso, una misma persona presente debe haber ganado La tormenta eterna y La noche del horizonte. Las victorias de dos jugadores distintos no se combinan.','Sleep is blocked during global events. To trigger The Collapse, one player present must have survived both The Eternal Storm and The Event Horizon. Two different players’ wins cannot be combined.')}</p>
 <div class="encounters">${data.events.slice(5).map(card).join('')}</div>
 <h2>${t('Qué te llevás','What you earn')}</h2>
 <img class="screen" src="media/colapso${t('','-en')}.png" alt="${t('Ficha de El colapso con dos cuadros y un premio por cobrar','The Collapse with two paintings and one unclaimed reward')}">
 <p>${t('Abrí el marcador violeta del bestiario. Cada encuentro presenciado da una copia de su cuadro, incluso si morís. Tu primera victoria global de cada tipo también desbloquea una reliquia. En su placa dorada figuran tu nombre y el día de la victoria.','Open the purple bookmark in your bestiary. Each encounter you witness gives you a copy of its painting, even if you die. Your first victory in each global event also unlocks a relic. Its gold plaque shows your name and the day of the win.')}</p>
 <p>${t('Cada victoria suma una aplicación gratis del poder de ese fenómeno a nivel I. En Encantar elegí la pieza y confirmá. Los usos se acumulan. Las mejoras cuestan niveles y lapislázuli. Impacto sísmico llega al nivel II y los demás poderes al III.','Every win adds one free level I use of that event’s power. Choose Enchant, select your gear and confirm. Free uses stack. Upgrades cost levels and lapis lazuli. Seismic Impact goes up to II, all other powers to III.')}</p>
 <p>${t('Los poderes se aplican en el bestiario. No se consiguen en la mesa, el yunque, las ofertas de aldeanos, la pesca ni el botín aleatorio. Podés usar el yunque para reparar una pieza o cambiarle el nombre.','Apply event powers through the bestiary. You cannot obtain them from the enchanting table, anvil, villager trades, fishing or random loot. You can still repair or rename an enchanted item at an anvil.')}</p>
 <h2>${t('Cronista del fin','End Chronicler')}</h2>
 <p>${t('Sobreviví una vez a cada fenómeno posible en tu mundo. En Logros → Fenómenos podés cobrar 20 niveles, 64 lapislázulis y un certificado personal. Colgalo en una pared y hacé clic derecho con la mano vacía para ver las fechas de tus primeras victorias.','Survive each phenomenon available in your world once. Open Achievements → Phenomena to claim 20 levels, 64 lapis lazuli and a personal certificate. Hang it on a wall and right-click with an empty hand to see the dates of your first victories.')}</p>
 <img class="screen" src="media/cronista${t('','-en')}.png" alt="${t('Certificado de Cronista del fin con las ocho primeras victorias','End Chronicler certificate with all eight first victories')}">
 <p>${t('Si perdés el certificado, volvé al logro pasados 7 días del mundo desde el cobro o la última reposición. Necesitás espacio libre y no llevar un certificado encima. La copia conserva los fenómenos y las fechas originales.','If you lose your certificate, return to the achievement 7 in-game days after claiming or replacing it. Make sure you have a free slot and aren’t carrying a certificate. Your replacement keeps the original list of events and dates.')}</p>`
}
if(typeof module!=='undefined')module.exports=phenomenaContent

function phenomenaPage(){
 return `<article class="wrap article reading">
 ${title(t('Fenómenos','Phenomena'),guide.routes[lang+'/fenomenos'].description,'goal52')}
 ${phenomenaContent(guide,lang,t,href)}</article>`
}
