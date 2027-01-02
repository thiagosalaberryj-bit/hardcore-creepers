function copyLine(value){
 return `<div class="command"><code>${value}</code><button class="button">${t('Copiar','Copy')}</button></div>`
}
function commandGuide(){
 const topics=[t('Perfiles','Profiles'),t('Mundo y progresión','World and progression'),t('Eventos','Events')]
 return `<h2>${t('Comandos de administración','Admin commands')}</h2>
 <p>${t('Elegí la versión que tenés instalada. En partida individual podés cambiar el perfil. El resto requiere trucos o permisos de operador de nivel 2.','Choose your installed version. Single-player owners can change the profile. Other commands require cheats or operator level 2.')}</p>
 <section class="panel manual">
 <label class="pick">${t('Versión del mod','Mod version')}
 <select id="command-version"><option value="previous">3.1.0 · CurseForge</option><option value="current">3.2.0 · ${t('En pruebas','In testing')}</option></select></label>
 <div class="filters"><select id="topic" aria-label="${t('Tema','Topic')}"><option value="">${t('Todos los comandos','All commands')}</option>${topics.map((topic,i)=>`<option value="${i}">${topic}</option>`).join('')}</select>${search(t('Buscar comando','Find command'))}</div>
 <label class="pick"><span id="match-count"></span><select id="action"></select></label>
 <div id="instruction" aria-live="polite"></div>
 </section>
 <p class="note">${t('En la 3.2.0 podés seguir usando los comandos administrativos de la 3.1.0. Las herramientas de laboratorio quedan en la edición de desarrollo. Si usaste el laboratorio anterior, revisá la dificultad y las reglas del mundo al actualizar.','Version 3.2.0 keeps the 3.1.0 admin commands. Lab tools are available in the development build. If you used the old lab, check your difficulty and world rules after upgrading.')}</p>`
}
function setupCommands(){
 const list=guide.commands,topic=$('#topic'),query=$('.manual input'),action=$('#action')
 const version=$('#command-version')
 version.value=guide.commandVersion
 function describe(){
  const item=list[action.value]
  $('#instruction').innerHTML=item?`<p>${item[lang]}</p>${copyLine(item[version.value])}`:nothing()
 }
 function filter(){
  const words=norm(query.value.trim()).split(/\s+/)
  const selected=action.value
  const choices=[]
  list.forEach((item,i)=>{
   if(topic.value!==''&&item.group!==+topic.value)return
   const text=norm(item.current+' '+item.previous+' '+item[lang])
   if(words.every(word=>text.includes(word)))choices.push(new Option(item[version.value],i))
  })
  action.replaceChildren(...choices)
  if(choices.some(o=>o.value===selected))action.value=selected
  else if(choices.some(o=>list[o.value].current==='/hc5 estado'))action.value=list.findIndex(c=>c.current==='/hc5 estado')
  action.parentElement.hidden=!choices.length
  $('#match-count').textContent=t('Elegí un comando','Select a command')+' · '+choices.length
  describe()
 }
 query.oninput=topic.onchange=filter
 version.onchange=()=>{
  filter()
  const code=$('#profile .command code')
  if(code)code.textContent=code.textContent.replace(/^\/hc5(?:_profile| perfil)/,list[0][version.value])
 }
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
