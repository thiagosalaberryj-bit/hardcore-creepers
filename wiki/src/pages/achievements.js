const groups=()=>[t('Descubrimiento','Discovery'),t('Combate','Combat'),t('Supervivencia','Survival'),t('Desafíos','Challenges'),t('Secretos','Secrets')]
const goalChecks=checklist('goals')
function achievement(g,track=false){
 return `<div class="goal">${g.hint?img('locked'):img('goal'+g.id)}<div><span class="label">${groups()[g.group]} · ${String(g.position).padStart(2,'0')}</span><h3>${g.name||t('Pista','Hint')}</h3><p>${g.hint||g.task}</p>${g.hint?'':`<b>${g.reward}</b>`}</div>${track?`<input type="checkbox" data-goal="${g.id}" aria-label="${t('Completado','Completed')} · ${g.position} ${g.name||''}" ${goalChecks.has(g.id)?'checked':''}>`:''}</div>`
}
function achievements(){
 return `<article class="wrap article">${title(t('43 logros','43 achievements'),t('Elegí el marcador dorado del libro y pulsá Cobrar con espacio en tu inventario. Los premios se guardan por jugador y mundo. Si el creeper se hace explotar, no cuenta como baja.','Open the gold bookmark and select Claim with room in your inventory. Rewards are saved per player and world. A creeper blowing itself up does not count as a kill.'),'diploma')}
 <div class="panel tracker" aria-live="polite"></div>
 <div class="filters"><select aria-label="${t('Categoría','Category')}"><option value="-1">${t('Todas las categorías','All categories')}</option>${groups().map((s,i)=>`<option value="${i}">${s}</option>`).join('')}</select>${search(t('Buscar logro o recompensa','Search goals or rewards'))}<label class="pending"><input type="checkbox" id="pending">${t('Solo pendientes','Only remaining')}</label></div>
 <p class="note">${t('Valores predeterminados. Para los desafíos, primero estudiá la variante. Para sobrevivir a una explosión tenés que recibir daño o empuje y seguir vivo cinco segundos.','Default rewards and targets. Study a variant before its challenge. Surviving a blast requires taking damage or knockback and staying alive for five seconds.')}</p><div id="goals" aria-live="polite"></div></article>`
}
function updateGoals(){
 const group=Number($('select').value), q=norm($('.search input').value.trim())
 const list=goals.filter(g=>(!$('#pending').checked||!goalChecks.has(g.id))&&(group===-1||g.group===group)&&norm([String(g.position).padStart(2,'0'),g.name,g.task,g.reward,g.hint,groups()[g.group]].join(' ')).includes(q))
 $('#goals').innerHTML=list.sort((a,b)=>a.position-b.position).map(g=>achievement(g,true)).join('')||nothing()
}
function goalProgress(){
 $('.tracker').innerHTML=progressView(goalChecks.count(goals.map(g=>g.id)),goals.length,t('Logros completados','Completed achievements'),goalChecks.note()+t(' · Independiente de tu partida.',' · Separate from your game.'))
}
function setupGoals(){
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
