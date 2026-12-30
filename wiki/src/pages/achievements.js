const groups=()=>[t('Descubrimiento','Discovery'),t('Combate','Combat'),t('Supervivencia','Survival'),t('Desafíos','Challenges'),t('Secretos','Secrets'),t('Fenómenos','Phenomena')]
const goalChecks=checklist('goals')
function achievement(g,track=false){
 return `<div class="goal">${g.hint?img('locked'):img('goal'+g.id)}<div><span class="label">${groups()[g.group]} · ${String(g.position).padStart(2,'0')}</span><h3>${g.name||t('Pista','Hint')}</h3><p>${g.hint||g.task}</p>${g.hint?'':`<b>${g.reward}</b>`}</div>${track?`<input type="checkbox" data-goal="${g.id}" aria-label="${t('Completado','Completed')} · ${g.position} ${g.name||''}" ${goalChecks.has(g.id)?'checked':''}>`:''}</div>`
}
function achievements(){
 return `<article class="wrap article">${title(t('59 logros','59 achievements'),'diploma')}
 <details class="goal-roster"><summary>${t('Variantes y fenómenos de mi mundo','My world’s variants and phenomena')}</summary>
 <p>${t('Probá la configuración de una partida nueva. Desmarcá variantes o fenómenos para ajustar los objetivos. Incluí los de días futuros. Tus marcas se conservan en esta guía.','Preview a new world’s settings. Uncheck variants or events to adjust the goals. Include future unlocks. Your checkmarks stay saved in this guide.')}</p>
 <div>${monsters.map(m=>`<label><input type="checkbox" data-variant="${m.id}" checked> ${entries[m.id][0]}</label>`).join('')}</div>
 <h3>${t('Fenómenos','Phenomena')}</h3>
 <p>${t('Cada fenómeno requiere a sus variantes. El colapso también requiere ambos legendarios.','Each event needs its featured variants. The Collapse also requires both legendary events.')}</p>
 <label><input type="checkbox" id="calendar-enabled" checked> ${t('Calendario natural','Natural calendar')}</label>
 <div>${guide.events.map(e=>`<label><input type="checkbox" data-event="${e.id}" checked> ${guide[lang].phenomena[e.id].name}</label>`).join('')}</div>
 <button class="plain" id="restore-variants">${t('Habilitar todo','Enable all')}</button></details>
 <div class="panel tracker" aria-live="polite"></div>
 <div class="filters"><select aria-label="${t('Categoría','Category')}"><option value="-1">${t('Todas las categorías','All categories')}</option>${guide.groupOrder.map(i=>`<option value="${i}">${groups()[i]}</option>`).join('')}</select>${search(t('Buscar logro o recompensa','Search goals or rewards'))}<label class="pending"><input type="checkbox" id="pending">${t('Solo pendientes','Only remaining')}</label></div>
 <p class="note">${t('Estudiá la variante antes de intentar su desafío. Si el creeper se hace explotar, la baja no cuenta. Para sobrevivir a una explosión tenés que recibir daño o empuje y seguir vivo cinco segundos.','Study a variant before its challenge. A creeper blowing itself up does not count as a kill. Surviving a blast requires taking damage or knockback and staying alive for five seconds.')}</p><div id="goals" aria-live="polite"></div></article>`
}
function visibleGoals(){
 const active=new Set(Array.from(document.querySelectorAll('.goal-roster [data-variant]:checked'),el=>el.dataset.variant))
 const enabled=new Set()
 const calendar=$('#calendar-enabled').checked
 // Collapse is evaluated last, once the two legendary switches are known.
 for(const {id,needs} of guide.events){
  const el=$('.goal-roster [data-event="'+id+'"]')
  el.disabled=!calendar||needs.some(v=>!active.has(v))||(id==='collapse'&&(!enabled.has('storm')||!enabled.has('horizon')))
  if(!el.disabled&&el.checked)enabled.add(id)
 }
 const special=active.size>Number(active.has('normal'))
 const required={15:'demoledor',17:'tempestad',19:'flashbang',20:'fantasma',21:'corruptor',23:'tempestad',42:'singularidad',43:'singularidad'}
 for(const m of monsters)required[m.goal]=m.id
 return goals.filter(({id,event})=>{
  if(id===57)return enabled.size>0
  if(event)return enabled.has(event)
  if(!active.size)return id===1
  if([2,38,39].includes(id))return special
  return !required[id]||active.has(required[id])
 }).map(g=>{
  if(g.id===57)return {...g,task:g.task+' '+t('Tipos requeridos','Types required')+' · '+enabled.size}
  if(g.id===16&&!special)return {...g,task:g.normalOnly.replace('%s',g.target)}
  if((g.id>=3&&g.id<=7)||g.id===25)return {...g,task:g.template.replace('%s',Math.min(active.size,g.target))}
  return g
 })
}
function updateGoals(){
 const group=Number($('select').value), q=norm($('.search input').value.trim())
 const list=visibleGoals().filter(g=>(!$('#pending').checked||!goalChecks.has(g.id))&&(group===-1||g.group===group)&&norm([String(g.position).padStart(2,'0'),g.name,g.task,g.reward,g.hint,groups()[g.group]].join(' ')).includes(q))
 $('#goals').innerHTML=list.map((g,i)=>{
  const heading=i&&list[i-1].group===g.group?'':`<h2 class="goal-section">${groups()[g.group]}</h2>`
  return heading+achievement(g,true)
 }).join('')||nothing()
}
function goalProgress(){
 const shown=visibleGoals()
 $('.intro h1').textContent=shown.length+' '+(shown.length===1?t('logro','achievement'):t('logros','achievements'))
 $('.tracker').innerHTML=progressView(goalChecks.count(shown.map(g=>g.id)),shown.length,t('Logros completados','Completed achievements'),goalChecks.note()+t(' · Independiente de tu partida.',' · Separate from your game.'))
}
function setupGoals(){
 $('.goal-roster').onchange=()=>{updateGoals();goalProgress()}
 $('#restore-variants').onclick=()=>{
  for(const el of document.querySelectorAll('.goal-roster input'))el.checked=true
  updateGoals()
  goalProgress()
 }
 $('.search input').oninput=$('select').onchange=$('#pending').onchange=updateGoals
 $('#goals').onchange=e=>{
  goalChecks.set(Number(e.target.dataset.goal),e.target.checked)
  goalProgress()
  if($('#pending').checked){
   const index=[...document.querySelectorAll('[data-goal]')].indexOf(e.target)
   updateGoals()
   const next=document.querySelectorAll('[data-goal]')[index]||$('#pending')
   next.focus({preventScroll:true})
  }
 }
 updateGoals()
 goalProgress()
}
