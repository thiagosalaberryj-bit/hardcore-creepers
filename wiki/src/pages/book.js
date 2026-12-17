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
 <h2>${t('Los tres marcadores','Three bookmarks')}</h2>
 <div class="panel bookmarks">
 <div class="choices">${[t('Fichas','Entries'),t('Logros','Goals'),t('Diario','Journal')].map((label,i)=>`<button data-mark="${i}" aria-controls="bookmark">${label}</button>`).join('')}</div>
 <div id="bookmark" aria-live="polite"></div>
 </div>
 <p class="note">${t('En el juego, usá las flechas para pasar de página, Inicio para el índice y Esc para cerrar.','In game, use the arrow keys to turn pages, Home for the index and Esc to close.')}</p>
 ${img('indice',t('Índice del libro','In-game index in Spanish'),'screen')}
 <h2>${t('Cómo completar una ficha','Completing an entry')}</h2>
 <ol>${(lang==='es'?['Antes del día de desbloqueo vas a ver un candado. Después aparece la silueta.','Mirá al creeper visible a 32 bloques o menos, sin obstáculos, para identificarlo.','Con la primera baja se revelan atributos, habilidades, hábitat y consejos. En Atributos → Progresión, tocá el perfil y usá los botones de día para comparar sin modificar tu mundo. Compará el daño estimado a 3, 5 y 8 bloques según tu equipo. Si llevás un escudo en la mano, la ficha incluye el bloqueo frontal y el nivel de Baluarte.','Con tres bajas se completa el estudio y se abre el desafío. Si perdés el libro, fabricá otro. El servidor conserva tu diario.']:['A lock marks future unlocks. Once eligible, each unknown variant has a silhouette.','Look directly at a visible creeper within 32 blocks with a clear line of sight.','The first kill reveals attributes, abilities, habitat and tips. In Stats → Growth, click the profile and use the day buttons to preview changes without editing your world. Compare estimated damage at 3, 5 and 8 blocks with your equipment. Holding a shield includes frontal blocking and its Bulwark level.','Three kills complete the study and open the challenge. If you lose the book, craft another one. Your journal stays on the server.']).map(s=>`<li>${s}</li>`).join('')}</ol>
 <div class="choices" id="preview-choices">
 <button data-shot="atributos">${t('Atributos','Stats')}</button>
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
 <p>${t('Al completar «Experto en explosivos» podés colgar tu diploma en la pared. Si lo perdés, abrí el libro y elegí Logros → Descubrimiento → Experto en explosivos → Reponer diploma. Dejá un espacio libre en el inventario. La reposición no vuelve a dar niveles.','Complete the Explosives Expert achievement to earn a diploma you can hang on the wall. If you lose it, open Goals → Discovery → goal 7 → Replace diploma. Leave a free inventory slot. Replacing it does not award more levels.')}</p>
 ${img('diploma-sala',t('Diploma de maestría en la biblioteca','Mastery diploma in the library'),'screen')}
 <h3>${t('Recompensas secretas','Secret rewards')}</h3>
 <p>${t('Una de las tres recompensas secretas es el disco <strong>«Punto de fuga»</strong>. Las otras dos te toca descubrirlas jugando.','One of the three secret rewards is the <strong>“Punto de fuga”</strong> music disc. You’ll have to discover the other two in game.')}</p>
 <p class="note">${t('En el juego, el disco termina con el siseo de un creeper. Acá podés escuchar la pista original sin ese efecto.','In game, the disc ends with a creeper hiss. Listen to the original track without that effect here.')}</p>
 <div id="record-slot"></div>
 ${link('logros',t('Ver los 43 logros','Browse all 43 achievements')+icon('arrow'),'plain')}</article>`
}
function setupBook(){
 setupBulwark()
 const shots=document.querySelectorAll('[data-shot]')
 function preview(button){
  for(const b of shots)pressed(b,b===button)
  $('#book-screen').innerHTML=img(button.dataset.shot+'-tempestad',button.textContent+' · '+entries.tempestad[0]+t(' en Hardcore, día 150',' on Hardcore, day 150 (Spanish)'),'screen')
 }
 for(const b of shots)b.onclick=()=>preview(b)
 preview(shots[1])
 const marks=document.querySelectorAll('[data-mark]')
 const content=[
  [t('El marcador verde abre las fichas y el resumen del mundo. Ahí ves el día, el perfil, la dificultad, Improved Mobs y el próximo desbloqueo.','Green opens entries and the world overview with day, profile, difficulty, Improved Mobs status and the next unlock.'),'bestiario',t('Explorar variantes','Browse variants')],
  [t('El marcador dorado muestra los logros. Dejá espacio en el inventario y elegí Cobrar para recibir tu recompensa.','Gold shows achievements. Leave space in your inventory and select Claim to collect your reward.'),'logros',t('Ver los logros','See achievements')],
  [t('El marcador rojo lleva tu cuenta personal de bajas, muertes y encuentros. El servidor conserva el registro aunque pierdas el libro.','Red tracks your personal kills, deaths and encounters. The server keeps your records even if you lose the book.')]
 ]
 function openMark(i){
  marks.forEach((mark,n)=>pressed(mark,i===n))
  const [copy,page,label]=content[i]
  $('#bookmark').innerHTML=ribbon(i)+`<div><p>${copy}</p>${page?link(page,label+icon('arrow'),'plain'):''}</div>`
 }
 marks.forEach((button,i)=>button.onclick=()=>openMark(i))
 openMark(0)
}
function ribbon(i){
 const path=guide.ribbons[i].flatMap((bits,y)=>Array.from({length:7},(_,x)=>
  bits & (64>>x)?`M${x+3} ${y+3}h1v1h-1z`:'')).join('')
 return `<svg aria-hidden="true" class="ribbon" viewBox="0 0 13 17" shape-rendering="crispEdges">
 <path fill="#422b19" d="M0 0h13v17h-2v-1H9v-1H7v-1H6v1H4v1H2v1H0z"/>
 <path fill="${['#346540','#ae6c14','#96372b'][i]}" d="M1 1h11v15h-1v-1H9v-1H7v-1H6v1H4v1H2v1H1z"/>
 <path fill="#fff5c9" d="${path}"/></svg>`
}
