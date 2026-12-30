function powersGuide(){
 const list=guide.events.map(({id,emblem})=>({...guide[lang].phenomena[id],emblem,id}))
 return `<section id="powers">
 <h2 tabindex="-1">${t('Encantamientos y equipo','Enchantments and gear')}</h2>
 <p>${t('Cada victoria suma una aplicación gratis de nivel I. En el marcador violeta, elegí el fenómeno, pulsá Encantar y seleccioná una pieza compatible. Los usos se acumulan. Para subir de nivel necesitás experiencia y lapislázuli.','Each win grants one free rank I use. On the purple bookmark, choose the event, select Enchant and pick compatible gear. Free uses stack. Upgrades cost experience levels and lapis lazuli.')}</p>
 <p>${t('Los ocho poderes se aplican desde el libro. Impacto sísmico llega a II y los demás a III. Podés reparar o renombrar tu equipo en el yunque.','Apply the eight powers through the book. Seismic Impact goes up to II and the others to III. You can repair or rename your gear at an anvil.')}</p>
 <div class="powers-list">${list.map(({id,name,power,item,detail,controls,emblem},i)=>`<details${i===0?' open':''}>
 <summary>${img('goal'+emblem)}<span>${power}<small>${item}</small></span><span class="power-origin">${name}</span></summary>
 <div class="power-example">
 <div><div class="kicker">${name}</div><h3>${power} · ${id==='collapse'?'I–II':'I–III'}</h3><div id="how-${id}"><p>${detail}</p>
 <p>${id==='horizon'?t('Activá o desactivá el imán en la ficha del fenómeno dentro del bestiario. El alcance extra sirve para interactuar con bloques.','Toggle the magnet in the event entry of your bestiary. The extra reach applies to blocks.'):controls}</p></div></div>
 <video controls muted playsinline loop preload="${i===0?'metadata':'none'}" poster="media/gameplay-${id}.webp" src="media/gameplay-${id}.mp4" aria-label="${t('En partida','In game')} · ${power}" aria-describedby="how-${id}"></video>
 </div></details>`).join('')}</div>
 <div class="actions">${link('fenomenos',t('Ver requisitos y costos','Requirements and costs')+icon('arrow'),'plain')}
 <button type="button" id="find-bulwark" class="plain">${t('Baluarte para escudos','Bulwark for shields')}${icon('arrow')}</button></div>
 </section>`
}
function book(){
 return `<article class="wrap article reading">${title(t('El libro','The book'))}
 <div class="panel craft">
 <div><h2>${t('Cómo fabricar el bestiario','Crafting the bestiary')}</h2>
 <p>${t('Combiná un libro y una pólvora en dos casillas cualesquiera. Hacé clic derecho con el bestiario en la mano. El mundo sigue en marcha mientras leés.','Combine a book and one gunpowder in any two crafting slots. Right-click with the bestiary in hand. The world keeps running while you read.')}</p></div>
 <div class="recipe">
 <span>${img('book')}${t('1 libro','1 book')}</span>
 + <span>${img('gunpowder')}${t('1 pólvora','1 gunpowder')}</span>
 ${icon('arrow')}<span>${img('bestiary')}${t('Bestiario','Bestiary')}</span></div>
 </div>
 <aside>${t('Tu diario es personal. Si perdés el bestiario, fabricá otro para recuperar tus fichas, victorias y premios pendientes. Las variantes desactivadas se ocultan y vuelven a aparecer con su historial cuando se habilitan.','Your journal is personal. Craft a replacement book to recover your entries, wins and unclaimed rewards. Disabled variants are hidden and return with their history when enabled again.')}</aside>
 <h2>${t('Los cuatro marcadores','Four bookmarks')}</h2>
 <div class="panel bookmarks">
 <div class="choices">${[t('Bestiario','Bestiary'),t('Logros','Achievements'),t('Estadísticas','Statistics'),t('Fenómenos','Phenomena')].map((label,i)=>`<button data-mark="${i}" aria-controls="bookmark">${label}</button>`).join('')}</div>
 <div id="bookmark" aria-live="polite"></div>
 </div>
 <p class="note">${t('En el juego, usá las flechas para pasar de página, Inicio para el índice y Esc para cerrar. En pantallas angostas vas a encontrar los marcadores arriba.','In game, use the arrow keys to turn pages, Home for the index and Esc to close. On narrow screens the bookmarks move to the top.')}</p>
 <div id="bookmark-screen"></div>
 <h2>${t('Cómo completar una ficha','Completing an entry')}</h2>
 <ol>${(lang==='es'?['Antes del día de desbloqueo vas a ver un candado. Después aparece la silueta.','Mirá al creeper visible a 32 bloques o menos, sin obstáculos, para identificarlo.','Con la primera baja se revelan atributos, habilidades, hábitat y consejos. En Atributos → Progresión, tocá el perfil y usá los botones de día para comparar sin modificar tu mundo. Compará el daño estimado a 3, 5 y 8 bloques según tu equipo. Si llevás un escudo en la mano, la ficha incluye el bloqueo frontal y el nivel de Baluarte.','Con tres bajas se completa el estudio y se abre el desafío.']:['A lock marks future unlocks. Once eligible, each unknown variant has a silhouette.','Look directly at a visible creeper within 32 blocks with a clear line of sight.','The first kill reveals attributes, abilities, habitat and tips. In Stats → Growth, click the profile and use the day buttons to preview changes without editing your world. Compare estimated damage at 3, 5 and 8 blocks with your equipment. Holding a shield includes frontal blocking and its Bulwark level.','Three kills complete the study and open the challenge.']).map(s=>`<li>${s}</li>`).join('')}</ol>
 <div class="choices" id="preview-choices">
 <button data-shot="atributos">${t('Atributos','Stats')}</button>
 <button data-shot="habilidades">${t('Habilidades','Abilities')}</button>
 <button data-shot="habitat">${t('Hábitat','Habitat')}</button>
 <button data-shot="diario">${t('Diario','Journal')}</button>
 <button data-shot="progresion">${t('Progresión','Growth')}</button>
 </div>
 <div id="book-screen"></div>
 ${powersGuide()}
 ${bulwarkDemo()}
 ${collection()}</article>`
}
function collection(){
 const prize=(iconId,label,copy)=>`<div class="prize">${img(iconId)}<div><h3>${label}</h3><p>${copy}</p></div></div>`
 return `<section class="collection">
 <h2>${t('Trofeos y coleccionables','Trophies and collectibles')}</h2>
 <div class="showcase">
 <figure class="trophy-shelf">
 ${img('trofeos',t('Trofeos de Kamikaze, Tempestad y Normal con sus placas de bajas','Kamikaze, Tempest and Normal trophies with their kill counters'),'screen')}
 <figcaption>${['kamikaze','tempestad','normal'].map(id=>{
  const m=monsters.find(item=>item.id===id)
  return link('mob/'+id,img('goal'+m.goal)+entries[id][0]+icon('arrow'),'plain')
 }).join('')}</figcaption>
 </figure>
 <div class="prize-list">
 ${prize('goal28',t('Once trofeos','Eleven trophies'),t('Estudiá una variante con tres bajas y completá su desafío. En el marcador dorado, abrí el logro y cobrá el trofeo.','Study a variant by defeating it three times and complete its challenge. Open its achievement on the gold bookmark to claim the trophy.'))}
 ${prize('goal4',t('Armá tu vitrina','Build a display'),t('Dejá dos bloques de altura para cada figura. A ocho bloques o menos, apuntá al trofeo, la base o la placa para ver el dueño y sus bajas.','Leave two blocks of height per figure. From up to eight blocks away, aim at the figure, base or plaque to see its owner and kill count.'))}
 </div></div>
 <div class="collection-pair">
 <div>${img('diploma-sala',t('Diploma de maestría en la biblioteca','Mastery diploma in the library'),'screen')}
 <h3>${t('Diploma de maestría','Mastery diploma')}</h3>
 <p>${t('Estudiá todas las variantes habilitadas. En Logros → Descubrimiento, abrí Experto en explosivos para retirar el diploma y colgarlo en tu base.','Study all enabled variants. Under Achievements → Discovery, open Explosives Expert to claim your diploma and hang it in your base.')}</p></div>
 <div>${img('cronista'+t('','-en'),t('Certificado de Cronista del fin','End Chronicler certificate'),'screen')}
 <h3>${t('Cronista del fin','End Chronicler')}</h3>
 <p>${t('Ganá cada fenómeno disponible en tu mundo. Retirá el certificado en Logros → Fenómenos. Colgalo y hacé clic derecho con la mano vacía para consultar las fechas de tus victorias.','Win every available event in your world. Claim your certificate under Achievements → Phenomena. Hang it up and right-click with an empty hand to see your victory dates.')}</p></div>
 </div>
 <div class="collection-art">
 <div class="print-strip">${['storm','horizon','collapse'].map(id=>img('event-'+id,guide[lang].phenomena[id].name)).join('')}</div>
 <h3>${t('Cuadros y reliquias','Paintings and relics')}</h3>
 <p>${t('Cada encuentro te deja retirar un cuadro desde el marcador violeta, incluso si morís. La primera victoria en cada fenómeno global te da una reliquia con tu nombre y la fecha. Si la perdés y ya no está colocada, invalidá la anterior desde esa ficha para reponerla.','Claim a painting on the purple bookmark for every event you witness, even if you die. Your first win in each global event awards a relic with your name and the date. If you lose it and it is no longer placed, invalidate the old copy in that entry to replace it.')}</p>
 ${link('fenomenos',t('Ver los ocho fenómenos','See all eight events')+icon('arrow'),'plain')}</div>
 <div class="panel replacement">${prize('bestiary',t('Cómo reponer una pieza','Replacing a collectible'),t('Para recuperar un trofeo, diploma, certificado, cuadro o disco, volvé a su ficha 7 días del mundo después de retirarlo o reponerlo. Dejá una casilla libre y asegurate de no llevar la pieza encima. Los niveles y materiales se entregan una sola vez.','For a replacement trophy, diploma, certificate, painting or disc, return to its entry 7 in-game days after claiming or replacing it. Leave a free slot and make sure the item isn’t in your inventory. Levels and materials are only awarded once.'))}</div>
 <section class="sound-shelf" aria-labelledby="disc-title">
 <div class="disc-heading"><h3 id="disc-title">${t('Discos secretos','Secret discs')}</h3>
 ${link('logros',t('Ver los 59 logros','Browse all 59 achievements')+icon('arrow'),'plain')}</div>
 <p>${t('Dos de los seis logros secretos dan un disco. Buscá las pistas en el marcador dorado del bestiario.','Two of the six secret achievements award a disc. Look for clues on the gold bookmark of your bestiary.')}</p>
 <div class="jukebox">
 <div class="disc-picker" role="group" aria-label="${t('Elegí un disco','Choose a disc')}">
 ${records.map(({art,title},i)=>`<button type="button" data-disc="${i}">${img(art)}<span>${title()}</span></button>`).join('')}
 </div>
 <div id="record-slot"></div>
 </div>
 <p class="note">${t('En el juego, «Punto de fuga» termina con el siseo de un creeper. Acá podés escuchar la pista original sin ese efecto.','In game, “Punto de fuga” ends with a creeper hiss. Here you can hear the original track without that effect.')}</p>
 </section>
 </section>`
}
function setupBook(){
 setupBulwark()
 setupAccordions()
 const examples=document.querySelectorAll('.power-example video')
 for(const clip of examples){
  const details=clip.closest('details')
  details.ontoggle=()=>{
   if(details.open)clip.preload='metadata'
   else clip.pause()
  }
  clip.onplay=()=>{for(const other of examples)if(clip!==other)other.pause()}
 }
 const shots=document.querySelectorAll('[data-shot]')
 const screenshot=id=>id+t('','-en')
 function preview(button){
  for(const b of shots)pressed(b,b===button)
  const id=button.dataset.shot
  $('#book-screen').innerHTML=id==='progresion'
   ?img(screenshot('progresion-tempestad'),button.textContent+' · '+entries.tempestad[0]+t(' en Hardcore, día 150',' on Hardcore, day 150'),'screen')
   :img(screenshot(id),button.textContent,'screen')
 }
 for(const b of shots)b.onclick=()=>preview(b)
 preview(shots[0])
 const marks=document.querySelectorAll('[data-mark]')
 const content=[
  [t('Volvé a la última ficha que leíste. En el índice, revisá la dificultad, las variantes desbloqueadas, el próximo estreno y el progreso del estudio.','Return to your last entry. Open the index to check difficulty, unlocked variants, the next debut and your research progress.'),'bestiario',t('Explorar variantes','Browse variants')],
  [t('Elegí una categoría y un logro para ver tu avance. Los secretos tienen pistas hasta que los completes. Dejá espacio y pulsá Cobrar premio. Los premios se guardan por jugador y mundo.','Choose a category and an achievement to see your progress. Secrets display hints until completed. Make room in your inventory and select Claim reward. Rewards are saved per player and world.'),'logros',t('Ver los logros','See achievements')],
  [t('El marcador rojo lleva tu cuenta personal de bajas, muertes y encuentros. Las bajas y muertes se muestran en columnas separadas al estudiar cada variante. Tocá una fila para abrir su ficha.','Red tracks your personal kills, deaths and encounters. Studying a variant reveals its kills and deaths in separate columns. Select a row to open its entry.')],
  [t('El marcador violeta guarda tus encuentros, victorias y muertes. Elegí un fenómeno para retirar su cuadro o reliquia, cobrar tu primera victoria o encantar tu equipo.','Purple tracks encounters, wins and deaths. Pick a phenomenon to collect its painting or relic, claim your first victory reward or enchant your gear.'),'fenomenos',t('Explorar fenómenos','Explore phenomena')]
 ]
 function openMark(i){
  marks.forEach((mark,n)=>pressed(mark,i===n))
  const [copy,page,label]=content[i]
  $('#bookmark-screen').innerHTML=img(screenshot(['indice','premio','estadisticas','fenomenos'][i]),marks[i].textContent,'screen')
  $('#bookmark').innerHTML=ribbon(i)+`<div><p>${copy}</p>${page?link(page,label+icon('arrow'),'plain'):''}</div>`
 }
 marks.forEach((button,i)=>button.onclick=()=>openMark(i))
 openMark(0)
}
function ribbon(i){
 const size=guide.ribbons[i].length
 const w=12,offset=(w-size)/2
 const path=guide.ribbons[i].flatMap((bits,y)=>Array.from({length:size},(_,x)=>
  bits & (1<<(size-1-x))?`M${x+offset} ${y+offset}h1v1h-1z`:'')).join('')
 return `<svg aria-hidden="true" class="ribbon" viewBox="0 0 ${w} 17" shape-rendering="crispEdges">
 <path fill="#422b19" d="M0 0H12V17H10V16H8V15H4V16H2V17H0Z"/>
 <path fill="${['#346540','#ae6c14','#96372b','#634087'][i]}" d="M1 1H11V16H10V15H8V14H4V15H2V16H1Z"/>
 <path fill="#fff5c9" d="${path}"/></svg>`
}
