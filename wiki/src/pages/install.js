function install(){
 return `<article class="wrap article reading">${title(t('Instalación','Installation'),'Minecraft Java 1.21.1 · NeoForge 21.1.265 · Java 21')}
 <aside>${t('Para usar el bestiario, elegí Hardcore Creepers ','For the bestiary, choose Hardcore Creepers ')}${guide.version}${t(' en CurseForge. Comprobá que el archivo sea para Minecraft Java 1.21.1 y NeoForge.',' on CurseForge. Check that the file is for Minecraft Java 1.21.1 and NeoForge.')}</aside>
 <details class="release-notes">
 <summary>${t('Novedades de la','What’s new in')} ${guide.version} · The Bestiary Update</summary>
 <p>${t('Combiná un libro y una pólvora. El bestiario registra tus encuentros con once variantes. La tercera baja de cada una abre su desafío.','Combine a book and one gunpowder. The bestiary records your encounters with all eleven variants. Defeat each one three times to unlock its challenge.')}</p>
 <p>${t('El Acechador puede aparecer desde el día 3. A partir del día 24, Singularidad puede arrastrarte hacia un agujero negro. El perfil de tu mundo define cuánto cambian los atributos con el tiempo.','Stalkers can appear from day 3. From day 24, Singularity can pull you into a black hole. Your world profile determines how much each variant’s stats change over time.')}</p>
 <p>${t('El bloqueo frontal depende de la variante. Baluarte suma 5 puntos porcentuales por nivel. En El libro podés comparar dos videos del mismo impacto con y sin el encantamiento.','Frontal shield protection depends on the variant. Bulwark adds 5 percentage points per level. Open The book to compare two recordings of the same blast with and without the enchantment.')}</p>
 <p>${t('El Kamikaze deja una estela de fuego y salta hacia donde estabas al oír el aviso. Movete de costado para esquivarlo. Si lo derrotás en el aire, evitás la explosión.','The Kamikaze leaves a trail of fire and leaps toward your position at the warning sound. Step sideways to dodge it. Defeat it in midair to prevent the explosion.')}</p>
 <p>${t('El marcador dorado reúne 43 logros, tres de ellos secretos. Podés colocar un trofeo por variante y ver cuántas veces la derrotaste.','The gold bookmark lists 43 achievements, including three secrets. Display a trophy for each variant and check your kill count on its plaque.')}</p>
 <div class="actions">${link('libro',t('Fabricar el libro','Craft the book')+icon('arrow'),'plain')}
 ${link('dias',t('Ver el calendario','View the calendar')+icon('arrow'),'plain')}
 ${link('logros',t('Explorar logros','Explore achievements')+icon('arrow'),'plain')}</div>
 </details>
 <div class="choices install-mode">
 <button data-mode="new">${t('Instalación nueva','Fresh install')}</button>
 <button data-mode="upgrade">${t('Desde 1.5.0','From 1.5.0')}</button></div>
 <div class="panel tracker" aria-live="polite"></div>
 <ol class="steps"></ol>
 <div class="actions"><a class="button" href="${site}/files/all">CurseForge ${icon('exit')}</a>${link('libro',t('Fabricar el libro','Craft the book')+icon('arrow'),'plain')}</div></article>`
}
const installChecks=checklist('install')
let installMode='new'
function setupInstall(){
 setupAccordions()
 const steps={
  profile:[t('Crear el perfil','Create a profile'),t('Usá las versiones de Minecraft, NeoForge y Java indicadas arriba.','Use the Minecraft, NeoForge and Java versions listed above.')],
  backup:[t('Guardar una copia','Make a backup'),t('Cerrá el juego y el servidor. Hacé una copia del mundo antes de cambiar los archivos.','Close the game and server. Back up your world before changing files.')],
  add:[t('Instalar el mod','Install the mod'),t('En CurseForge buscá Hardcore Creepers en Añadir contenido o copiá el JAR a la carpeta mods.','In CurseForge, search for Hardcore Creepers under Add Content or place the JAR in mods.')],
  replace:[t('Reemplazar el JAR','Replace the JAR'),t('Reemplazá el JAR anterior en mods. Si tenías el datapack ZIP por separado, retiralo de la copia.','Replace the previous JAR in mods. If you used a separate datapack ZIP, remove it from the copy.')],
  match:[t('Revisar versiones','Check versions'),t('En multijugador, usá la misma versión en cliente y servidor. Improved Mobs es opcional. La combinación probada usa Improved Mobs 1.16.1 y TenshiLib 2.4.0 para NeoForge.','For multiplayer, use the same version on client and server. Improved Mobs is optional. The tested combination uses Improved Mobs 1.16.1 and TenshiLib 2.4.0 for NeoForge.')],
  test:[t('Probar el mundo','Test the world'),t('Entrá al mundo, fabricá el libro y abrilo con clic derecho.','Enter your world, craft the book and right-click to open it.')],
  verify:[t('Probar la copia','Test the copy'),t('Se conservan tu perfil y el tiempo acumulado. En mundos avanzados pueden desbloquearse variantes de inmediato. Abrí el libro y revisá el día y la dificultad antes de salir.','Your profile and elapsed time carry over. Older worlds may unlock variants immediately. Open the book and check the day and difficulty before heading out.')]
 }
 const modes=document.querySelectorAll('[data-mode]')
 let ids
 function update(){
  $('.tracker').innerHTML=progressView(installChecks.count(ids),ids.length,t('Prepará tu mundo','Prepare your world'),installChecks.note())
 }
 function select(mode){
  installMode=mode
  modes.forEach(b=>pressed(b,b.dataset.mode===mode))
  const keys=mode==='new'?['profile','add','match','test']:['backup','replace','match','verify']
  ids=keys.map(key=>mode+'-'+key)
  $('.steps').innerHTML=keys.map((key,i)=>{
   const [label,copy]=steps[key]
   return `<li><label><input type="checkbox" data-step="${ids[i]}" ${installChecks.has(ids[i])?'checked':''}><span><strong>${label}</strong>${copy}</span></label></li>`
  }).join('')
  update()
 }
 modes.forEach(b=>b.onclick=()=>select(b.dataset.mode))
 $('.steps').onchange=e=>{
  installChecks.set(e.target.dataset.step,e.target.checked)
  update()
 }
 select(installMode)
}
