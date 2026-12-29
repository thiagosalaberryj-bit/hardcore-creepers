function install(){
 return `<article class="wrap article reading">${title(t('Instalación','Installation'),'Minecraft Java 1.21.1 · NeoForge 21.1.265 · Java 21')}
 <aside>${t('Archivo de esta versión','File for this version')} <code>hardcore-creepers-${guide.version}.jar</code> ${t('para NeoForge.','for NeoForge.')}</aside>
 <details class="release-notes">
 <summary>${guide.version} · ${t('El último presagio','The Last Omen')}</summary>
 <p>${t('Cinco fenómenos regionales y tres globales se suman al calendario. Abrí el marcador violeta del bestiario para consultar victorias, retirar cuadros y aplicar ocho poderes a tu equipo.','Five regional and three global events join the calendar. Open the purple bookmark in your bestiary to review wins, collect paintings and apply eight powers to your gear.')}</p>
 <p>${t('Al actualizar desde la 2.1, conservá los archivos TOML y revisá la sección','When upgrading from 2.1, keep your TOML files and check the')} <code>[events]</code> ${t('de','section in')} <code>hardcore-creepers-server.toml</code>. ${t('El calendario viene activo. Si ya habías guardado','The calendar is on by default. If you previously saved')} <code>worldEvents = false</code>, ${t('seguirá apagado.','it stays off.')}</p>
 <p>${t('El daño directo y los escudos cambiaron. Antes de salir revisá la estimación del bestiario con tu equipo actual.','Direct damage and shields have changed. Check the bestiary estimate with your current gear before setting out.')}</p>
 <div class="actions">${link('config',t('Ver ajustes','View settings')+icon('arrow'),'plain')}
 ${link('libro',t('Fabricar el libro','Craft the book')+icon('arrow'),'plain')}
 ${link('fenomenos',t('Ver los fenómenos','Explore phenomena')+icon('arrow'),'plain')}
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
