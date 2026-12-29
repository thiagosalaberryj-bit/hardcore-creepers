function book(){
 return `<article class="wrap article reading">${title(t('El libro','The book'),t('Combiná un libro y una pólvora en dos casillas cualesquiera. Hacé clic derecho con el bestiario en la mano. El mundo sigue en marcha mientras leés.','Combine a book and one gunpowder in any two crafting slots. Right-click with the bestiary in hand. The world keeps running while you read.'))}
 <div class="craft">
 <div class="recipe">
 <span>${img('book')}${t('1 libro','1 book')}</span>
 + <span>${img('gunpowder')}${t('1 pólvora','1 gunpowder')}</span>
 ${icon('arrow')}<span>${img('bestiary')}${t('Bestiario','Bestiary')}</span></div>
 <div class="book-links">
 <button type="button" id="find-bulwark" class="plain">${img('enchanted_book')}${t('Ver Baluarte en acción','See Bulwark in action')}${icon('arrow')}</button>
 ${link('instalar',t('Instalación y actualización','Installation and upgrades')+icon('arrow'),'plain')}
 </div></div>
 <aside>${t('El índice y el diario muestran las variantes habilitadas. Las de días futuros siguen en el índice con un candado. Desactivar una variante oculta su ficha sin borrar tus datos.','The index and journal show enabled variants. A lock marks a variant that unlocks later. Disabling one hides its page and keeps your records.')}</aside>
 <h2>${t('Los cuatro marcadores','Four bookmarks')}</h2>
 <div class="panel bookmarks">
 <div class="choices">${[t('Bestiario','Bestiary'),t('Logros','Achievements'),t('Estadísticas','Statistics'),t('Fenómenos','Phenomena')].map((label,i)=>`<button data-mark="${i}" aria-controls="bookmark">${label}</button>`).join('')}</div>
 <div id="bookmark" aria-live="polite"></div>
 </div>
 <p class="note">${t('En el juego, usá las flechas para pasar de página, Inicio para el índice y Esc para cerrar. Las capturas de las fichas de variantes y de estadísticas corresponden a la 2.1, antes del cuarto marcador.','In game, use the arrow keys to turn pages, Home for the index and Esc to close. Variant entries and statistics were captured in 2.1, before the fourth bookmark.')}</p>
 <div id="bookmark-screen"></div>
 <h2>${t('Cómo completar una ficha','Completing an entry')}</h2>
 <ol>${(lang==='es'?['Antes del día de desbloqueo vas a ver un candado. Después aparece la silueta.','Mirá al creeper visible a 32 bloques o menos, sin obstáculos, para identificarlo.','Con la primera baja se revelan atributos, habilidades, hábitat y consejos. En Atributos → Progresión, tocá el perfil y usá los botones de día para comparar sin modificar tu mundo. Compará el daño estimado a 3, 5 y 8 bloques según tu equipo. Si llevás un escudo en la mano, la ficha incluye el bloqueo frontal y el nivel de Baluarte.','Con tres bajas se completa el estudio y se abre el desafío. Si perdés el libro, fabricá otro. El servidor conserva tu diario.']:['A lock marks future unlocks. Once eligible, each unknown variant has a silhouette.','Look directly at a visible creeper within 32 blocks with a clear line of sight.','The first kill reveals attributes, abilities, habitat and tips. In Stats → Growth, click the profile and use the day buttons to preview changes without editing your world. Compare estimated damage at 3, 5 and 8 blocks with your equipment. Holding a shield includes frontal blocking and its Bulwark level.','Three kills complete the study and open the challenge. If you lose the book, craft another one. Your journal stays on the server.']).map(s=>`<li>${s}</li>`).join('')}</ol>
 <div class="choices" id="preview-choices">
 <button data-shot="atributos">${t('Atributos','Stats')}</button>
 <button data-shot="habilidades">${t('Habilidades','Abilities')}</button>
 <button data-shot="habitat">${t('Hábitat','Habitat')}</button>
 <button data-shot="diario">${t('Diario','Journal')}</button>
 <button data-shot="progresion">${t('Progresión','Growth')}</button>
 </div>
 <div id="book-screen"></div>
 ${bulwarkDemo()}
 <h2>${t('Trofeos y coleccionables','Trophies and collectibles')}</h2>
 <p>${t('Cada desafío de variante te da un trofeo. Con todas las variantes hay once para coleccionar. Dejá dos bloques de altura para colocarlo y apuntá a la figura, la base o la placa desde ocho bloques o menos para ver el dueño y sus bajas.','Each variant challenge awards a trophy. With all variants enabled, there are eleven to collect. Leave two blocks of height to place one. Aim at the figure, base or plaque from up to eight blocks away to see the owner and their kill count.')}</p>
 <figure class="trophy-shelf">
 ${img('trofeos',t('Trofeos de Kamikaze, Tempestad y Normal con sus placas de bajas','Kamikaze, Tempest and Normal trophies with their kill counters'),'screen')}
 <figcaption>${['kamikaze','tempestad','normal'].map(id=>{
  const m=monsters.find(item=>item.id===id)
  return link('mob/'+id,img('goal'+m.goal)+entries[id][0]+icon('arrow'),'plain')
 }).join('')}</figcaption>
 </figure>
 <h3>${t('Diploma de maestría','Mastery diploma')}</h3>
 <p>${t('Estudiá todas las variantes habilitadas y abrí Logros → Descubrimiento → Experto en explosivos. Ahí podés cobrar tu diploma para colgarlo en la pared. Si lo perdés, volvé al mismo logro y elegí Reponer diploma.','Study every enabled variant and open Achievements → Discovery → Explosives Expert. Claim your diploma and hang it on a wall. If you lose it, return to that achievement and select Replace diploma.')}</p>
 <p>${t('Cada diploma, certificado, cuadro, disco o trofeo se puede reponer cada 7 días del mundo desde el último cobro o reposición. Dejá un espacio libre y asegurate de no tener la pieza encima. Los niveles y materiales se entregan una sola vez.','Each diploma, certificate, painting, disc or trophy can be replaced every 7 in-game days after claiming or replacing it. Leave a free slot and make sure you aren’t carrying the item. Levels and materials are only awarded once.')}</p>
 ${img('diploma-sala',t('Diploma de maestría en la biblioteca','Mastery diploma in the library'),'screen')}
 <h3>${t('Recompensas secretas','Secret rewards')}</h3>
 <p>${t('Dos de los seis logros secretos dan discos. El nuevo, «Después del trueno», es un tema instrumental de 2 min 40 s compuesto para el tocadiscos. El otro es <strong>«Punto de fuga»</strong>. En el libro podés leer una pista para cada logro.','Two of the six secret achievements award music discs. The new one, “After the Thunder”, is a 2-minute, 40-second instrumental written for the jukebox. The other is <strong>“Punto de fuga”</strong>. Read a hint for each achievement in your book.')}</p>
 <p class="note">${t('En el juego, «Punto de fuga» termina con el siseo de un creeper. Acá podés escuchar la pista original sin ese efecto.','In game, “Punto de fuga” ends with a creeper hiss. Listen to the original track without that effect here.')}</p>
 <div id="record-slot"></div>
 ${link('logros',t('Ver los 59 logros','Browse all 59 achievements')+icon('arrow'),'plain')}</article>`
}
function setupBook(){
 setupBulwark()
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
  [t('El marcador verde abre las fichas y el resumen del mundo. En esta prueba ya se mostraron diez variantes. Fijate en Desbloqueadas para saber cuántas pueden aparecer de forma natural.','Green opens entries and the world overview. Ten variants have already been shown in this test world. Check Unlocked to see how many can spawn naturally.'),'bestiario',t('Explorar variantes','Browse variants')],
  [t('El marcador dorado muestra los logros. Dejá espacio en el inventario y elegí Cobrar premio en la página del logro.','Gold shows achievements. Leave space in your inventory and select Claim reward on the achievement page.'),'logros',t('Ver los logros','See achievements')],
  [t('El marcador rojo lleva tu cuenta personal de bajas, muertes y encuentros. Las bajas y muertes se muestran en columnas separadas al estudiar cada variante. Los nombres sin descubrir aparecen como ?????.','Red tracks your personal kills, deaths and encounters. Studying a variant reveals its kills and deaths in separate columns. Undiscovered names appear as ?????.')],
  [t('El marcador violeta guarda tus encuentros, victorias y muertes. Elegí un fenómeno para retirar su cuadro, cobrar tu primera victoria o encantar tu equipo.','Purple tracks encounters, wins and deaths. Pick a phenomenon to collect its painting, claim your first victory reward or enchant your gear.'),'fenomenos',t('Explorar fenómenos','Explore phenomena')]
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
 // Use an even canvas for the eight-pixel face and an odd one for seven-pixel symbols.
 const w=size===8?12:13,offset=(w-size)/2
 const path=guide.ribbons[i].flatMap((bits,y)=>Array.from({length:size},(_,x)=>
  bits & (1<<(size-1-x))?`M${x+offset} ${y+3}h1v1h-1z`:'')).join('')
 return `<svg aria-hidden="true" class="ribbon" viewBox="0 0 ${w} 17" shape-rendering="crispEdges">
 <path fill="#422b19" d="M0 0H${w}v17h-2v-1h-2v-1h-2v-1H6v1H4v1H2v1H0z"/>
 <path fill="${['#346540','#ae6c14','#96372b','#634087'][i]}" d="M1 1H${w-1}v15h-1v-1h-2v-1h-2v-1H6v1H4v1H2v1H1z"/>
 <path fill="#fff5c9" d="${path}"/></svg>`
}
