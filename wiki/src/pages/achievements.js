const groups=()=>[t('Descubrimiento','Discovery'),t('Combate','Combat'),t('Supervivencia','Survival'),t('Desafíos','Challenges'),t('Secretos','Secrets')]
const goalChecks=checklist('goals')
function achievement(g,track=false){
 return `<div class="goal">${g.hint?img('locked'):img('goal'+g.id)}<div><span class="label">${groups()[g.group]} · ${String(g.position).padStart(2,'0')}</span><h3>${g.name||t('Pista','Hint')}</h3><p>${g.hint||g.task}</p>${g.hint?'':`<b>${g.reward}</b>`}</div>${track?`<input type="checkbox" data-goal="${g.id}" aria-label="${t('Completado','Completed')} · ${g.position} ${g.name||''}" ${goalChecks.has(g.id)?'checked':''}>`:''}</div>`
}
function achievements(){
 return `<article class="wrap article">${title(t('43 logros','43 achievements'),t('Abrí el logro en el marcador dorado y pulsá Cobrar premio con espacio en tu inventario. Los premios se guardan por jugador y mundo. Si el creeper se hace explotar, no cuenta como baja.','Open the achievement under the gold bookmark and select Claim reward with room in your inventory. Rewards are saved per player and world. A creeper blowing itself up does not count as a kill.'),'diploma')}
 <details class="goal-roster"><summary>${t('Probar con las variantes de mi mundo','Preview my world’s variants')}</summary>
 <p>${t('Desmarcá una variante para ocultar sus logros y ajustar las metas compartidas. Incluí las que se desbloquean más adelante. Esta vista conserva tus marcas y no cambia tu partida.','Uncheck a variant to hide its achievements and adjust shared targets. Include future unlocks. This preview keeps your checkmarks and leaves your game untouched.')}</p>
 <div>${monsters.map(m=>`<label><input type="checkbox" data-variant="${m.id}" checked> ${entries[m.id][0]}</label>`).join('')}</div>
 <button class="plain" id="restore-variants">${t('Habilitar todas','Enable all')}</button></details>
 <div class="panel tracker" aria-live="polite"></div>
 <div class="filters"><select aria-label="${t('Categoría','Category')}"><option value="-1">${t('Todas las categorías','All categories')}</option>${groups().map((s,i)=>`<option value="${i}">${s}</option>`).join('')}</select>${search(t('Buscar logro o recompensa','Search goals or rewards'))}<label class="pending"><input type="checkbox" id="pending">${t('Solo pendientes','Only remaining')}</label></div>
 <p class="note">${t('Valores predeterminados. Para los desafíos, primero estudiá la variante. Para sobrevivir a una explosión tenés que recibir daño o empuje y seguir vivo cinco segundos.','Default rewards and targets. Study a variant before its challenge. Surviving a blast requires taking damage or knockback and staying alive for five seconds.')}</p><div id="goals" aria-live="polite"></div></article>`
}
function visibleGoals(){
 const active=new Set(Array.from(document.querySelectorAll('.goal-roster input:checked'),el=>el.dataset.variant))
 const special=active.size>Number(active.has('normal'))
 const required={15:'demoledor',17:'tempestad',19:'flashbang',20:'fantasma',21:'corruptor',23:'tempestad',42:'singularidad',43:'singularidad'}
 for(const m of monsters)required[m.goal]=m.id
 return goals.filter(({id})=>{
  if(!active.size)return id===1
  if([2,38,39].includes(id))return special
  return !required[id]||active.has(required[id])
 }).map(g=>{
  if(g.id===16&&!special)return {...g,task:g.normalOnly.replace('%s',g.target)}
  if((g.id>=3&&g.id<=7)||g.id===25)return {...g,task:g.template.replace('%s',Math.min(active.size,g.target))}
  return g
 })
}
function updateGoals(){
 const group=Number($('select').value), q=norm($('.search input').value.trim())
 const list=visibleGoals().filter(g=>(!$('#pending').checked||!goalChecks.has(g.id))&&(group===-1||g.group===group)&&norm([String(g.position).padStart(2,'0'),g.name,g.task,g.reward,g.hint,groups()[g.group]].join(' ')).includes(q))
 $('#goals').innerHTML=list.sort((a,b)=>a.position-b.position).map(g=>achievement(g,true)).join('')||nothing()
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
   const next=e.target.closest('.goal').nextElementSibling?.querySelector('input')||$('#pending')
   e.target.closest('.goal').remove()
   if(!$('.goal'))updateGoals()
   next.focus({preventScroll:true})
  }
 }
 updateGoals()
 goalProgress()
}
