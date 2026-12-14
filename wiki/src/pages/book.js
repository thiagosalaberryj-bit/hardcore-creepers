function book(){
 return `<article class="wrap article reading">${title(t('El libro','The book'),t('Combiná un libro y una pólvora en dos casillas cualesquiera. Hacé clic derecho con el bestiario en la mano. El mundo sigue en marcha mientras leés.','Combine a book and one gunpowder in any two crafting slots. Right-click with the bestiary in hand. The world keeps running while you read.'))}
 <div class="craft">
 <div class="recipe">
 <span>${img('book')}${t('1 libro','1 book')}</span>
 + <span>${img('gunpowder')}${t('1 pólvora','1 gunpowder')}</span>
 ${icon('arrow')}<span>${img('bestiary')}${t('Bestiario','Bestiary')}</span></div>
 ${link('instalar',t('Instalación y actualización','Installation and upgrades')+icon('arrow'),'plain')}
 </div>
 <h2>${t('Los tres marcadores','Three bookmarks')}</h2>
 <div class="panel bookmarks">
 <div class="choices">${[t('Fichas','Entries'),t('Logros','Goals'),t('Diario','Journal')].map((label,i)=>`<button data-mark="${i}" aria-controls="bookmark">${label}</button>`).join('')}</div>
 <div id="bookmark" aria-live="polite"></div>
 </div>
 <p class="note">${t('En el juego, usá las flechas para pasar de página, Inicio para el índice y Esc para cerrar.','In game, use the arrow keys to turn pages, Home for the index and Esc to close.')}</p>
 ${img('indice',t('Índice del libro','In-game index in Spanish'),'screen')}
 <h2>${t('Cómo completar una ficha','Completing an entry')}</h2>
 <ol>${(lang==='es'?['Antes del día de desbloqueo vas a ver un candado. Después aparece la silueta.','Mirá al creeper visible a 32 bloques o menos, sin obstáculos, para identificarlo.','Con la primera baja se revelan atributos, habilidades, hábitat y consejos. En Atributos → Progresión, tocá el perfil y usá los botones de día para comparar sin modificar tu mundo. Compará el daño estimado a 3, 5 y 8 bloques según tu equipo.','Con tres bajas se completa el estudio y se abre el desafío. Si perdés el libro, fabricá otro. El servidor conserva tu diario.']:['A lock marks future unlocks. Once eligible, each unknown variant has a silhouette.','Look directly at a visible creeper within 32 blocks with a clear line of sight.','The first kill reveals attributes, abilities, habitat and tips. In Stats → Growth, click the profile and use the day buttons to preview changes without editing your world. Compare estimated damage at 3, 5 and 8 blocks with your equipment.','Three kills complete the study and open the challenge. If you lose the book, craft another one. Your journal stays on the server.']).map(s=>`<li>${s}</li>`).join('')}</ol>
 <div class="choices" id="preview-choices">
 <button data-shot="atributos">${t('Atributos','Stats')}</button>
 <button data-shot="progresion">${t('Progresión','Growth')}</button>
 </div>
 <div id="book-screen"></div>
 <h2>${t('Trofeos y coleccionables','Trophies and collectibles')}</h2>
 <p>${t('Cada desafío da una de las once estatuas. Dejá dos bloques de altura. Apuntá a la figura, la base o la placa desde un máximo de ocho bloques para ver el nombre, el dueño y sus bajas.','Each challenge awards one of eleven statues. Allow two blocks of height. Aim at the figure, base or plaque from up to eight blocks away to see its name, owner and kill count.')}</p>
 ${img('diploma-sala',t('Diploma de maestría en la biblioteca','Mastery diploma in the library'),'screen')}
 <p>${t('El diploma se puede colgar. Reservá una pared de cuatro por dos bloques para el cuadro animado. En el juego, un siseo del creeper acompaña el final del disco. Escuchá acá la pista original sin ese efecto.','Hang your diploma and leave a four-by-two space for the animated painting. In game, a creeper hiss accompanies the end of the record. Listen to the original track here without the effect.')}</p>
 <p>${t('Si perdés el diploma, sostené el libro y buscá Logros → Descubrimiento → Experto en explosivos → Reponer diploma. Dejá un espacio libre. La reposición no vuelve a dar niveles.','Lost your diploma? Hold the book and open Achievements → Discovery → goal 7. Request a replacement with a free inventory slot. This does not repeat the level reward.')}</p>
 <div id="record-slot"></div>
 ${link('logros',t('Ver los 43 logros','Browse all 43 achievements')+icon('arrow'),'plain')}</article>`
}
function setupBook(){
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
