function install(){
 return `<article class="wrap article reading">${title(t('Instalación','Installation'),'Minecraft Java 1.21.1 · NeoForge 21.1.265 · Java 21')}
 <aside>${t('Esta guía describe la versión 2.0.0 en preparación. Antes de descargar, comprobá la versión publicada en CurseForge. La 1.5.0 todavía no incluye el bestiario.','This guide covers the upcoming 2.0.0 release. Check the published version on CurseForge before downloading. The 1.5.0 release does not include the bestiary.')}</aside>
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
 const steps={
  profile:[t('Crear el perfil','Create a profile'),t('Usá las versiones de Minecraft, NeoForge y Java indicadas arriba.','Use the Minecraft, NeoForge and Java versions listed above.')],
  backup:[t('Guardar una copia','Make a backup'),t('Cerrá el juego y el servidor. Hacé una copia del mundo antes de cambiar los archivos.','Close the game and server. Back up your world before changing files.')],
  add:[t('Instalar el mod','Install the mod'),t('En CurseForge buscá Hardcore Creepers en Añadir contenido o copiá el JAR a la carpeta mods.','In CurseForge, search for Hardcore Creepers under Add Content or place the JAR in mods.')],
  replace:[t('Reemplazar el JAR','Replace the JAR'),t('Reemplazá el JAR anterior en mods. Si tenías el datapack ZIP por separado, retiralo de la copia.','Replace the previous JAR in mods. If you used a separate datapack ZIP, remove it from the copy.')],
  match:[t('Revisar versiones','Check versions'),t('En multijugador, usá la misma versión en cliente y servidor. Improved Mobs es opcional. La combinación probada usa Improved Mobs 1.16.1 y TenshiLib 2.4.0 para NeoForge.','For multiplayer, use the same version on client and server. Improved Mobs is optional. The tested combination uses Improved Mobs 1.16.1 and TenshiLib 2.4.0 for NeoForge.')],
  test:[t('Probar el mundo','Test the world'),t('Entrá al mundo, fabricá el libro y abrilo con clic derecho.','Enter your world, craft the book and right-click to open it.')],
  verify:[t('Probar la copia','Test the copy'),t('Revisá el perfil, la progresión y el inventario antes de seguir. La actualización mantiene el perfil elegido.','Check the profile, progression and inventory before continuing. Upgrading keeps the selected profile.')]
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
