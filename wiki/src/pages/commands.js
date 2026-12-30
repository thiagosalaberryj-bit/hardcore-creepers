// Public hc5 functions come from the packaged datapack. Keep command IDs in
// Spanish in both languages, as the dispatcher expects them verbatim.
function commandList(){
 const list=[]
 function add(group,cmd,help){
  list.push({group,cmd,help})
 }
 add(0,'/hc5_profile',t('Abrí el menú de perfiles de este mundo.','Open the profile menu for this world.'))
 guide.presets.forEach((p,i)=>add(0,'/hc5_profile '+p.id,t('Guardá este perfil en el mundo','Save this world profile')+' · '+$('[data-profile="'+i+'"]').textContent))
 add(6,'/hc5_events status',t('Consultá el calendario, la próxima oportunidad, la actividad y el encuentro actual.','Check the calendar, next opportunity, activity and current event.'))
 add(6,'/hc5_events stop',t('Cancelá el fenómeno o la prueba en curso sin conceder victorias.','Cancel the current event or test without awarding victories.'))
 for(const {id} of guide.events)add(6,'/hc5_events test '+id,guide[lang].phenomena[id].name+' · '+t('Prueba breve sin premios. Requiere el calendario natural apagado y estar en el mundo normal.','Brief test without rewards. Disable the natural calendar and enter the Overworld first.'))
 const basic={
  estado:t('Consultá el día, la dificultad, el modo manual y el escalado de daño.','Check the day, difficulty, manual mode and damage scaling.'),
  diagnostico:t('Actualizá los cálculos y consultá el progreso en ticks.','Recalculate difficulty and inspect progress in ticks.'),
  inspeccionar:t('Consultá el multiplicador base del creeper más cercano en 128 bloques. 100 equivale a ×1.','Check the base multiplier of the nearest creeper within 128 blocks. 100 means ×1.'),
  activar:t('Activá la conversión de los creepers que aparecen de forma natural.','Enable conversion of naturally spawning creepers.'),
  desactivar:t('Pausá las conversiones naturales.','Pause natural conversions.'),
  auto:t('Quitá la dificultad manual y retomá el calendario del mundo.','Clear the manual override and resume the world calendar.'),
  'config/escalado_dano_on':t('Activá el aumento de daño del perfil. Viene activo por defecto.','Enable the profile’s damage progression. Enabled by default.'),
  'config/escalado_dano_off':t('Mantené el daño base de cada variante. La vida, la velocidad y la mecha siguen el perfil.','Keep each variant’s base damage. Health, speed and fuse still follow the profile.'),
 }
 const lab={
  menu:t('Abrí el panel de pruebas.','Open the test menu.'),
  preparar:t('Iniciá el laboratorio en Difícil con 0 puntos. Se pausan las conversiones, la aparición natural y la regeneración. Se conserva el inventario al morir y se desactiva el daño de criaturas al terreno.','Start the lab on Hard at 0 points. Pauses conversions, natural spawning and regeneration, enables keepInventory and disables mob griefing.'),
  finalizar:t('Salí y retomá el calendario automático. Las reglas quedan modificadas. Usá /function hc5:activar para reanudar las conversiones.','Exit and resume the calendar. Game rules stay changed. Run /function hc5:activar to resume conversions.'),
  construir:t('Reemplazá el suelo de la zona por una plataforma de pruebas.','Replace the nearby floor with a testing platform.'),
  limpiar:t('Eliminá los creepers de prueba y las nubes marcadas en 128 bloques.','Remove test creepers and tagged clouds within 128 blocks.'),
  kit:t('Equipá el kit de pruebas. Reemplaza la armadura y cambia la vida máxima.','Equip the test kit. Replaces armor and changes maximum health.'),
  curar:t('Recuperá vida y limpiá los efectos.','Heal and clear effects.'),
  creativo:t('Pasá al modo Creativo.','Switch to Creative mode.'),
  supervivencia:t('Pasá al modo Supervivencia.','Switch to Survival mode.'),
  spawns_on:t('Permití la aparición natural de criaturas.','Enable natural mob spawning.'),
  spawns_off:t('Pausá la aparición natural de criaturas.','Pause natural mob spawning.'),
  terreno_on:t('Permití que las criaturas modifiquen bloques.','Allow mobs to change blocks.'),
  terreno_off:t('Protegé el terreno de las criaturas con mobGriefing.','Disable mobGriefing to protect terrain.'),
  muestra:t('Probá la distribución de variantes con una muestra de apariciones.','Test the distribution with a sample of spawns.'),
  nube:t('Inspeccioná la nube más cercana en 32 bloques.','Inspect the nearest cloud within 32 blocks.'),
  ia:t('Abrí el menú de IA del laboratorio.','Open the lab AI menu.'),
  'ia/escenarios':t('Elegí un escenario para probar la IA.','Choose an AI test scene.'),
  'ia/hojas':t('Construí una zona de hojas para probar emboscadas.','Build a patch of leaves to test ambushes.'),
  'ia/muro':t('Construí un muro para probar la persecución.','Build a wall to test pursuit.'),
  'ia/pasillo':t('Construí un pasillo de prueba.','Build a test corridor.'),
  'ia/cerrar':t('Cerrá el pasillo desde el lugar donde lo creaste.','Seal the corridor from the spot where you built it.')
 }
 for(const path of guide.functions){
  const cmd='/function hc5:'+path
  if(basic[path]){add(path==='auto'||path.startsWith('config/')?1:0,cmd,basic[path]);continue}
  const key=path.slice(4),[family,id]=key.split('/')
  const name=entries[id]?.[0]
  switch(family){
   case 'dificultad':add(1,cmd,t('Fijá la dificultad manual en '+id+' puntos. Usá /function hc5:auto para volver.','Set difficulty to '+id+' points. Run /function hc5:auto to resume the calendar.'));break
   case 'distancia':add(3,cmd,t('Situá la próxima prueba de explosión a '+id+' bloques.','Set the next blast test distance to '+id+' blocks.'));break
   case 'spawn':add(3,cmd,t('Generá un creeper a 12 bloques hacia +X','Spawn a creeper 12 blocks towards +X')+' · '+name);break
   case 'blast':add(3,cmd,t('En Supervivencia, iniciá una explosión a la distancia seleccionada','In Survival, start a blast at the selected distance')+' · '+name);break
   case 'sonido':add(5,cmd,t('Reproducí el sonido de prueba','Play a test sound')+' · '+(name||id.replaceAll('_',' ')));break
   default:add(family==='ia'?4:2,cmd,lab[key])
  }
 }
 add(4,'/hc5_ia',t('Compará las tácticas actuales con la persecución clásica.','Compare current tactics with classic pursuit.'))
 for(const {id} of monsters){
  const name=entries[id][0]
  add(4,'/hc5_ia '+id+' actual',name+' · '+t('Probá la IA configurada a 12 bloques hacia +X.','Test the configured AI 12 blocks towards +X.'))
  add(4,'/hc5_ia '+id+' clasica',name+' · '+t('Probá la persecución clásica a 12 bloques hacia +X.','Test classic pursuit 12 blocks towards +X.'))
 }
 return list
}

function copyLine(value){
 return `<div class="command"><code>${value}</code><button class="button">${t('Copiar','Copy')}</button></div>`
}
function commandGuide(){
 const topics=[t('Mundo y perfiles','World and profiles'),t('Progresión','Progression'),t('Laboratorio','Laboratory'),t('Aparición y explosiones','Spawns and explosions'),t('Pruebas de IA','AI tests'),t('Sonidos','Sounds'),t('Fenómenos','Phenomena')]
 return `<h2>${t('Buscar un comando','Find a command')}</h2>
 <p>${t('Filtrá por tema o escribí una acción. Pegá el comando en el chat de Minecraft.','Filter by topic or type an action. Paste the command into Minecraft chat.')}</p>
 <section class="panel manual">
 <div class="filters"><select id="topic" aria-label="${t('Tema','Topic')}"><option value="">${t('Todos los comandos','All commands')}</option>${topics.map((topic,i)=>`<option value="${i}">${topic}</option>`).join('')}</select>${search(t('Buscar comando','Find command'))}</div>
 <label class="pick"><span id="match-count"></span><select id="action"></select></label>
 <div id="instruction" aria-live="polite"></div>
 <p class="note">${t('En tu partida individual podés elegir el perfil. Para las funciones, las pruebas de IA y los comandos de fenómenos necesitás trucos habilitados o permisos de operador de nivel 2.','Single-player owners can choose their profile. Functions, AI tests and event commands require cheats or operator level 2.')}</p>
 </section>
 <details><summary>${t('Ejemplo de prueba con Tempestad','Example test with '+entries.tempestad[0])}</summary>
 <ol><li>${t('Creá una partida de prueba con comandos y buscá una zona despejada. Ejecutá','Create a test world with cheats enabled and find an open area. Run')} <code>/function hc5:lab/preparar</code>.</li>
 <li>${t('Fijá la dificultad en 250 puntos con','Set difficulty to 250 points with')} <code>/function hc5:lab/dificultad/250</code>. ${t('El laboratorio permite pasar el tope del perfil.','Lab mode can exceed the profile cap.')}</li>
 <li>${t('Generá la variante con','Spawn the variant with')} <code>/function hc5:lab/spawn/tempestad</code>. ${t('Consultá el modo y la dificultad con','Check mode and difficulty with')} <code>/function hc5:estado</code>.</li>
 <li>${t('Limpiá la zona con','Clear tests with')} <code>/function hc5:lab/limpiar</code> ${t('y salí con','and exit with')} <code>/function hc5:lab/finalizar</code>. ${t('Las reglas quedan modificadas. Para volver a convertir creepers, usá','Game rules stay changed. Resume creeper conversion with')} <code>/function hc5:activar</code>.</li></ol>
 </details>`
}
function setupCommands(){
 const list=commandList(),topic=$('#topic'),query=$('.manual input'),action=$('#action')
 function describe(){
  const item=list[action.value]
  const lab=item?.cmd.includes('hc5:lab/')||item?.cmd.startsWith('/hc5_ia')
  $('#instruction').innerHTML=item?`<p>${item.help}</p>${copyLine(item.cmd)}${lab?`<aside>${t('Usá un mundo de prueba. Empezá con /function hc5:lab/preparar. El laboratorio puede cambiar reglas, equipo y bloques de forma permanente.','Use a test world. Start with /function hc5:lab/preparar. Lab tests can permanently change rules, gear and blocks.')}</aside>`:''}`:nothing()
 }
 function filter(){
  const words=norm(query.value.trim()).split(/\s+/)
  const choices=[]
  list.forEach(({cmd,group,help},i)=>{
   if(topic.value!==''&&group!==+topic.value)return
   if(words.every(word=>norm(cmd+' '+help).includes(word)))choices.push(new Option(cmd.replace('/function hc5:',''),i))
  })
  action.replaceChildren(...choices)
  if(choices.some(option=>list[option.value].cmd==='/function hc5:estado'))action.value=list.findIndex(item=>item.cmd==='/function hc5:estado')
  action.parentElement.hidden=!choices.length
  $('#match-count').textContent=t('Elegí un comando','Select a command')+' · '+choices.length
  describe()
 }
 query.oninput=topic.onchange=filter
 action.onchange=describe
 filter()
 $('.reading').addEventListener('click',async e=>{
  const button=e.target.closest('.command button')
  if(!button)return
  const code=button.previousElementSibling
  try{
   await navigator.clipboard.writeText(code.textContent)
   button.textContent=t('Copiado','Copied')
  }catch{
   window.getSelection().selectAllChildren(code)
   button.textContent=t('Copiá la selección','Copy selection')
  }
  setTimeout(()=>button.textContent=t('Copiar','Copy'),2000)
 })
}
