function install(){
 return `<article class="wrap article reading">${title(t('Instalación','Installation'),'Minecraft Java 1.21.1 · NeoForge 21.1.265 · Java 21')}
 <aside>${t('Archivo de esta versión','File for this version')} <code>hardcore-creepers-${guide.version}.jar</code> ${t('para NeoForge.','for NeoForge.')}</aside>
 <details class="release-notes">
 <summary>${guide.version} · ${t('Tras tu rastro','On Your Trail')}</summary>
 <p>${t('El Corruptor deja un olor que atrae enemigos. Metete en agua para borrarlo. El Cazador sigue pisadas y la descarga final del Tempestad se suma a la explosión.','The Corruptor leaves a scent that attracts enemies. Wash it off in water. The Hunter follows footprints and the Tempest’s final strike adds to the blast.')}</p>
 <p>${t('El bestiario reúne las cuatro pestañas en una fila. Desde la página de cada logro podés cobrar el premio y reponer coleccionables cada siete días del mundo.','The bestiary puts all four tabs in one row. Open an achievement to claim its reward or replace a collectible after seven in-game days.')}</p>
 <p>${t('Al actualizar desde 2.0.x, conservá los archivos TOML. Si ya tenías una duración de nube guardada, ajustá','When upgrading from 2.0.x, keep your TOML files. If you already had a cloud duration set, use')} <code>cloudTicks = 600</code> ${t('para usar la nueva duración base de 30 segundos.','for the new 30-second base duration.')}</p>
 <p>${t('El Corruptor ya no aplica Lentitud y conserva el terreno por defecto. Si antes rompía bloques, consultá Ajustes → En el juego para desactivar esa opción. En Archivos podés generar los valores del gas.','The Corruptor no longer applies Slowness and leaves terrain intact by default. If block damage was enabled, see Settings → In game to turn it off. Use Files to generate gas settings.')}</p>
 <div class="actions">${link('config',t('Ver ajustes','View settings')+icon('arrow'),'plain')}
 ${link('libro',t('Fabricar el libro','Craft the book')+icon('arrow'),'plain')}
 ${link('dias',t('Ver el calendario','View the calendar')+icon('arrow'),'plain')}
 ${link('logros',t('Explorar logros','Explore achievements')+icon('arrow'),'plain')}</div>
 </details>
 <div class="choices install-mode">
 <button data-mode="new">${t('Instalación nueva','Fresh install')}</button>
 <button data-mode="upgrade">${t('Actualizar','Upgrade')}</button></div>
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
