// Mirrors WorldDays, Balance, BestiaryPages and the default server settings.
let selectedProfile=1, worldDay=6, scaleHits=true
let encounterId='', charged=false, underground=false
function activeEncounter(d=worldDay){
 return guide.events.find(e=>e.id===encounterId&&d>=e.day)
}
const customGrowth=[...guide.presets[3].growth]
function interpolate(points,x){
 const i=points.findIndex(([day])=>day>=x)
 if(i<0)return points.at(-1)[1]
 if(!i)return points[0][1]
 const [a,b]=points[i-1],[c,d]=points[i]
 return b+(x-a)*(d-b)/(c-a)
}
function difficultyAt(d,profile){
 const statDay=1+Math.floor((d-1)*profile.rate)
 return Math.min(profile.cap,Math.floor(interpolate(guide.difficulty,statDay)))
}
function biomeBonus(id){
 if(id==='normal')return 1.25
 if(id==='singularidad')return 3
 return ['tempestad','demoledor','kamikaze','flashbang'].includes(id)?1.5:1.75
}
// VariantProfiles.chances, with default Overworld weights. The reference
// distribution uses Advanced in clear plains even when the simulator does not.
function spawnDistribution(d,biome,storm,index=selectedProfile){
 const pool=monsters.filter(m=>m.day<=d)
 const result=new Map([[pool[0].id,100]])
 if(pool.length===1)return result
 const share=interpolate(curve,d)/100
 const reference=guide.presets[1].specials,profile=guide.presets[index].specials
 const normal=(1-share)*(guide.preferred.normal.includes(biome)?1.25:1)
 let referenceTotal=0,total=0
 for(const {id} of pool.slice(1)){
  const heavy=['singularidad','demoledor','tempestad'].includes(id)
  const local=guide.preferred[id].includes(biome)?biomeBonus(id):1
  const base=id==='singularidad'?0.5:1
  const weight=base*local*profile**(heavy?2:1)*(id==='tempestad'&&storm?2:1)
  referenceTotal+=base*reference**(heavy?2:1)
  total+=weight
  result.set(id,weight)
 }
 const specials=total*share*1.25/referenceTotal
 const common=Math.max(9,100*normal/(normal+specials))
 result.set('normal',common)
 for(const {id} of pool.slice(1))result.set(id,(100-common)*result.get(id)/total)
 // The default roster unlocks one new variant at a time. Its debut can
 // borrow from other variants while keeping Normal at or above 9%.
 const first=pool.find(m=>m.day===d)
 if(first){
  const current=result.get(first.id),extra=guide.debut[first.id]-current
  if(extra>0){
   const take=extra/(91-current)
   for(const [id,weight] of result)result.set(id,id===first.id?current+extra:weight-(weight-(id==='normal'?9:0))*take)
  }
 }
 const event=activeEncounter(d)
 if(event)applyEncounterOdds(result,event)
 return result
}
// Default natural rolls inside the combat zone, with room for every variant.
function applyEncounterOdds(pool,{id,needs}){
 if(['storm','horizon','collapse','sand'].includes(id)){
  const featured=id==='horizon'&&underground?[]:needs
  for(const key of pool.keys()){
   const share=id==='sand'?(key==='kamikaze'?2:1)/3:1/featured.length
   pool.set(key,featured.includes(key)?100*share:0)
  }
  return
 }
 const rest=100-needs.reduce((sum,key)=>sum+pool.get(key),0)
 const target=id==='depths'?40:id==='visitors'?70:35
 const remaining=100-target*needs.length
 const normal=pool.get('normal')
 if(id==='visitors'){
  const floor=Math.max(9,remaining*normal/rest)
  for(const [key,p] of pool)pool.set(key,key==='normal'?floor:key==='fantasma'?target:p*(remaining-floor)/(rest-normal))
  return
 }
 const share=normal*remaining/rest
 const adjust=share<9?91/(100-share):1
 for(const [key,p] of pool)pool.set(key,key==='normal'?Math.max(9,share):(needs.includes(key)?target:p*remaining/rest)*adjust)
}
function attributes(m,d=worldDay,index=selectedProfile,event=activeEncounter(d)){
 const profile=guide.presets[index],difficulty=difficultyAt(d,profile),normal=m.id==='normal'
 const health=normal||m.id==='flashbang'?1:['fantasma','acechador'].includes(m.id)?(1+profile.health)/2:profile.health
 const [hpGain,damageGain,speedGain,fuseCut]=index===3?customGrowth:profile.growth
 const start=difficultyAt(m.day,profile)
 const varies=(m.id!=='flashbang'&&hpGain)||speedGain||(m.fuse>1&&fuseCut)||(scaleHits&&damageGain)
 const progress=start>=profile.cap||!varies?0:Math.max(0,(difficulty-start)/(profile.cap-start))
 const step=progress/100
 const baseHp=Math.max(1,Math.round(m.hp*health*100)/100)
 const hp=m.id==='flashbang'?baseHp:Math.min(1024,baseHp*(1+hpGain*step))
 const speed=m.speed*Math.sqrt(1+speedGain*step)
 const ticks=Math.round(m.fuse*20)
 const fuse=(ticks<=20?ticks:Math.max(20,ticks-Math.round(ticks*fuseCut*step)))/20
 let factor=1
 if(index<2){
  if(m.id==='demoledor')factor=[.58,.83][index]
  else if(['singularidad','tempestad','kamikaze','corruptor','cazador'].includes(m.id))factor=[.75,.9][index]
 }
 const featured=event?.needs.includes(m.id)
 const collapse=featured&&event.id==='collapse'
 const energized=collapse&&m.id==='singularidad'&&charged
 const basePower=Math.max(1,Math.round(m.power*factor))*(m.id==='tempestad'?2:1)
 let power=basePower
 if(featured&&event.id==='storm')power*=1.1
 if(collapse)power=Math.min(64,energized?Math.max(24,power*3):power*(m.id==='tempestad'?1.25:1.5))
 const {bonus,damage}=blastScale(m,index,event,scaleHits?damageGain*step:0)
 const pursuit=collapse&&m.id==='singularidad'?1.06:1
 return {hp,speed:speed*pursuit,power,basePower,damage,fuse,difficulty,progress,m,d,index,collapse,energized,bonus}
}
// Flat grass at 20 ticks per second, steady MoveControl speed 1.0.
// The ground acceleration and forward input both contain movementSpeed.
const blocksPerSecond=speed=>20*.98*speed*speed/(1-.6*.91)
function damageAt(stats,distance){
 const radius=stats.power*2
 if(distance>radius)return 0
 const {m,index,d,damage}=stats
 if(index===3||!m.anchors){
  const impact=1-distance/radius
  const blast=(impact*impact+impact)*7
  return (stats.collapse?1.5*(1+blast*stats.basePower):1+blast*stats.power)*damage
 }
 // Match BestiaryPages.Defense and BlastCurves for the default open-air
 // hit on Normal. Undo the reference armor at each anchor before interpolating.
 const profile=guide.presets[index]
 const start=difficultyAt(m.day,profile)
 const base=Math.round(Math.round(m.damage*100)*m.hits[index])
 // The Eternal Storm expands the hit radius and scales the original curve.
 const reference=stats.collapse?stats.power:stats.basePower
 const ratio=stats.power/reference
 const specialist=stats.energized&&index===2
 const key=specialist?'hardcore_charged':stats.energized?'collapse_charged':m.id==='tempestad'?'collapse_storm':'collapse_void'
 const anchors=stats.collapse?guide.collapseCurves[key]:m.anchors
 const distances=stats.collapse?guide.collapseDistances:guide.distances
 const points=anchors.map(([day,...hearts])=>{
  const targets=hearts.map((h,i)=>[distances[i],h])
  if(targets.at(-1)[0]<reference*2)targets.push([reference*2+1,0])
  const progress=start>=profile.cap?0:Math.max(0,(difficultyAt(day,profile)-start)/(profile.cap-start))
  const percent=Math.round(base*(1+profile.growth[1]*progress/100))
  let hp=interpolate(targets,distance/ratio)*[.55,.78,1][index]*200/percent/(day>=20?.36:1)
  if(specialist){
   hp/=.36*stats.bonus
   const now=Math.round(base*(1+profile.growth[1]*stats.progress/100))
   if(now>percent)hp*=.70+.30*percent/now
  }
  const armor=day<=5?15:20,divisor=day<=5?2:day<=10?4:5
  const b=(25-armor)*divisor
  return [day,Math.max((Math.sqrt(b*b+100*divisor*hp)-b)/2,hp/(1-armor/125))/1.5/(specialist ? .60 : 1)]
 })
 return interpolate(points,d)*damage*ratio
}
const rounded=(n,digits=1)=>number(+n.toFixed(digits))
const pv=n=>rounded(n,2)+t(' PV',' HP')
const maxScale=m=>m.id==='singularidad'?2.1:m.scale
function statsFor(m){
 const a=attributes(m)
 const scale=number(m.scale)+(maxScale(m)>m.scale?'–'+number(maxScale(m)):'')+'×'
 return [[t('Vida','Health'),pv(a.hp)],[t('Velocidad','Speed'),'≈ '+rounded(blocksPerSecond(a.speed))+t(' bloques/s',' blocks/s')],[t('Tamaño','Scale'),scale],[t('Potencia','Power'),number(a.power)],[t('Mecha','Fuse'),number(a.fuse)+' s']]
}
function pressed(button,active){
 button.disabled=active
 button.setAttribute('aria-pressed',String(active))
}
function profileChoices(){
 const names=['Vanilla',t('Avanzado','Advanced'),'Hardcore',t('Personalizado','Custom')]
 return `<div class="choices presets" role="group" aria-label="${t('Perfil','Profile')}">${names.map((name,i)=>`<button data-profile="${i}">${name}</button>`).join('')}</div>`
}
function setupChoices(onChange){
 const buttons=document.querySelectorAll('[data-profile]')
 function select(i){
  selectedProfile=i
  buttons.forEach((button,n)=>pressed(button,n===i))
  onChange(i)
 }
 buttons.forEach((button,i)=>button.onclick=()=>select(i))
 select(selectedProfile)
}
function growthLabels(){
 return [t('Vida','Health'),t('Daño','Damage'),t('Velocidad','Speed'),t('Mecha','Fuse')]
}
function growthSummary(index,includeDamage=scaleHits){
 const gains=[...(index===3?customGrowth:guide.presets[index].growth)]
 if(!includeDamage)gains[1]=0
 return `<div class="limits">${growthLabels().map((label,i)=>`<div>${label}<b>${gains[i]?(i===3?'−':'+')+number(gains[i])+'%':'—'}</b></div>`).join('')}</div>`
}
function growthTable(m){
 const columns=[m.day,worldDay,150].map(d=>{
  const a=attributes(m,d)
  return [pv(a.hp),'×'+number(a.damage),rounded(blocksPerSecond(a.speed))+' b/s',number(a.fuse)+' s']
 })
 return `<table class="evolution"><thead><tr><th>${t('Atributo','Stat')}</th><th>${t('Base','Base')}</th><th>${day(worldDay)}</th><th>${t('Tope','Cap')}</th></tr></thead>
 <tbody>${growthLabels().map((name,i)=>`<tr><th scope="row">${name}</th>${columns.map(col=>`<td>${col[i]}</td>`).join('')}</tr>`).join('')}</tbody></table>`
}
let shieldLevel=-1, armorSet=0, protection=-1, gameDifficulty=1
function equippedHit(stats,distance,bare=false){
 if(!stats.damage)return 0
 const raw=damageAt(stats,distance)/stats.damage
 const scaled=[Math.min(raw/2+1,raw),raw,raw*1.5][gameDifficulty]
 if(bare)return scaled*stats.damage
 const hit=scaled*(1-shieldPercent(stats.m)/100)
 const [armor,divisor]=[[0,2],[15,2],[20,4],[20,5]][armorSet]
 const absorbed=Math.min(20,Math.max(armor/5,armor-hit/divisor))
 // All four enchanted pieces give 16 protection points. Blast IV also
 // reduces the remaining damage by 16% per piece.
 const magic=armorSet&&protection>=0 ? .36*(1-.16*protection) : 1
 return hit*(1-absorbed/25)*magic*stats.damage
}
function picker(id,label,options,current,offset=0){
 return `<label>${label}<select id="${id}">${options.map((name,i)=>`<option value="${i+offset}" ${current===i+offset?'selected':''}>${name}</option>`).join('')}</select></label>`
}
function shieldControl(){
 const name=t('Baluarte','Bulwark')
 const options=[t('Sin escudo','No shield'),t('Escudo normal','Plain shield'),...['I','II','III','IV','V'].map(n=>name+' '+n)]
 const enchantments=[t('Sin encantar','Unenchanted'),t('Protección IV × 4','Protection IV × 4'),...[1,2,3,4].map(n=>t('Contra explosiones IV','Blast Protection IV')+' × '+n)]
 return `<div class="conditions equipment">
 ${picker('difficulty',t('Dificultad de Minecraft','Minecraft difficulty'),[t('Fácil','Easy'),'Normal',t('Difícil','Hard')],gameDifficulty)}
 ${picker('shield',t('Bloqueo frontal','Frontal block'),options,shieldLevel,-1)}
 ${picker('armor',t('Armadura completa','Full armor set'),[t('Sin armadura','No armor'),t('Hierro','Iron'),t('Diamante','Diamond'),t('Netherita','Netherite')],armorSet)}
 ${picker('protection',t('Encantamiento','Enchantment'),enchantments,protection,-1)}
 </div><p id="armor-note" class="note"></p>`
}
function shieldPercent(m,level=shieldLevel){
 return level<0?0:Math.min(100,m.block+5*level)
}
function simulation(context){
 const calendar=context==='calendar'
 const slider=`<div class="row"><label for="day">${t('Día de juego','In-game day')}</label><output for="day" id="value"></output></div>
 <input id="day" type="range" min="1" max="150" value="${worldDay}">
`
 const ticks=`<div class="ticks">${monsters.map(m=>`<button data-day="${m.day}" title="${entries[m.id][0]}" aria-label="${day(m.day)} · ${entries[m.id][0]}">${m.day}</button>`).join('')}</div>`
 const options=` <label class="shield-picker">${t('Fenómeno activo','Active phenomenon')}
 <select id="encounter"><option value="">${t('Sin fenómeno','No event')}</option>${guide.events.map(e=>`<option value="${e.id}" ${e.id===encounterId?'selected':''}>${guide[lang].phenomena[e.id].name} · ${day(e.day)}</option>`).join('')}</select></label>
 <div id="encounter-info" aria-live="polite"></div>
 <div id="depth-setting" hidden><label class="pending"><input type="checkbox" id="underground" ${underground?'checked':''}>${t('A más de 20 bloques bajo la superficie','Over 20 blocks below the surface')}</label></div>
 ${calendar?'':`<div class="battle-options"><div id="charge-setting" hidden><label class="pending"><input type="checkbox" id="charged" ${charged?'checked':''}>${t('Singularidad cargada por un rayo','Lightning-charged Singularity')}</label></div>
 <label class="pending scaling"><input type="checkbox" id="scaling" ${scaleHits?'checked':''}>${t('Daño progresivo','Progressive damage')}</label>
 <div class="tune-growth" hidden><p class="note">${t('Ajustá los porcentajes máximos de Personalizado. Para aplicarlos al mundo usá la sección [progression] del servidor.','Set Custom percentage limits. Use the server’s [progression] section to apply them to a world.')}</p>
 ${growthLabels().map((name,i)=>`<label>${name} <output></output><input type="range" data-gain="${i}" min="0" max="${[200,200,100,50][i]}" value="${customGrowth[i]}"></label>`).join('')}</div></div>`}`
 if(!context)return profileChoices()+slider+ticks+options
 return `${slider}
 <details class="world-options" ${matchMedia('(min-width: 881px)').matches?'open':''}>
 <summary><span>${t('Condiciones','Conditions')}<small id="condition-summary"></small></span></summary>
 ${profileChoices()}${calendar?ticks:''}${options}
 ${calendar?spawnControls()+`<p class="note">${t('Los días numerados marcan estrenos. Elegir un fenómeno adelanta el calendario si hace falta.','Numbered days mark debuts. Selecting an event advances the day if necessary.')}</p>`:''}
 </details>`
}
function describeConditions(){
 const summary=$('#condition-summary')
 if(!summary)return
 const values=[$('[data-profile="'+selectedProfile+'"]').textContent]
 if($('.calendar'))values.push($('#biome').selectedOptions[0].textContent,$('#weather').selectedOptions[0].textContent)
 const event=activeEncounter()
 if(event)values.push(guide[lang].phenomena[event.id].name)
 summary.textContent=values.join(' · ')
}
function setupSimulation(update){
 const range=$('#day')
 const select=$('#encounter')
 select.onchange=()=>{
  encounterId=select.value
  const event=guide.events.find(e=>e.id===encounterId)
  if(event)range.value=Math.max(+range.value,event.day)
  refresh()
 }
 $('#underground').onchange=refresh
 if($('#charged'))$('#charged').onchange=$('#scaling').onchange=refresh
 if($('#shield'))for(const el of document.querySelectorAll('.equipment select'))el.onchange=refresh
 function refresh(){
  if($('.tune-growth'))$('.tune-growth').hidden=selectedProfile!==3
  for(const input of document.querySelectorAll('[data-gain]')){
   const i=+input.dataset.gain
   customGrowth[i]=+input.value
   input.parentElement.querySelector('output').textContent=(i===3?'−':'+')+input.value+'%'
  }
  worldDay=Number(range.value)
  const event=activeEncounter()
  if(!event)encounterId=select.value=''
  if($('#charged'))charged=$('#charged').checked
  underground=$('#underground').checked
  const mob=$('.dossier')?.dataset.mob
  if($('#charge-setting'))$('#charge-setting').hidden=event?.id!=='collapse'||(!!mob&&mob!=='singularidad')
  $('#depth-setting').hidden=event?.id!=='horizon'||!$('#biome')
  const boosted=event&&(!mob||event.needs.includes(mob))
  const note=boosted&&$('#shield')?`<b>${t('Daño de explosión','Blast damage')} +${event.blast[selectedProfile]}%</b>`:''
  $('#encounter-info').innerHTML=event?`${img('event-'+event.id)}<span>${event.needs.map(id=>entries[id][0]).join(' · ')}<br>${note} ${link('fenomenos',t('Guía del fenómeno','Event guide'))}</span>`:''
  if($('#shield')){
   shieldLevel=+$('#shield').value
   gameDifficulty=+$('#difficulty').value
   armorSet=+$('#armor').value
   $('#protection').disabled=!armorSet
   if(!armorSet)$('#protection').value='-1'
   protection=+$('#protection').value
   $('#armor-note').textContent=protection>0?t('Piezas con Protección IV restantes','Remaining Protection IV pieces')+' · '+(4-protection)+' · '+t('Reducción adicional','Extra reduction')+' '+protection*16+'%':''
  }
  if($('#scaling'))scaleHits=$('#scaling').checked
  describeConditions()
  $('#value').textContent=day(worldDay)
  for(const button of document.querySelectorAll('[data-day]'))pressed(button,+button.dataset.day===worldDay)
  update()
 }
 for(const input of document.querySelectorAll('[data-gain]'))input.oninput=refresh
 range.oninput=refresh
 document.querySelectorAll('[data-day]').forEach(button=>button.onclick=()=>{range.value=button.dataset.day;refresh()})
 setupChoices(refresh)
}
function updateDetail(m){
 const stats=attributes(m)
 const chance=spawnDistribution(worldDay,chosenBiome,chosenWeather==='storm').get(m.id)??0
 $('#variant-odds').textContent=rounded(chance,2)+'%'
 $('#odds-context').textContent=day(worldDay)+' · '+$('[data-profile="'+selectedProfile+'"]').textContent+' · '+(worldDay<m.day?
  t('Disponible desde el día ','Available from day ')+m.day:
  encounterId==='horizon'&&underground?t('A esta profundidad no aparecen creepers.','Creepers cannot spawn at this depth.'):t('Por cada creeper que aparece con los ajustes predeterminados.','Per creeper spawn with default settings.'))
 $('#metrics').innerHTML=growthTable(m)
 const follow=m.id==='acechador'&&selectedProfile!==3?Math.min(48,m.range):m.range
 const blocks=n=>number(n)+(n===1?t(' bloque',' block'):t(' bloques',' blocks'))
 const details=[...statsFor(m).slice(2,4),[t('Radio de daño','Blast radius'),blocks(2*stats.power)],
  [t('Seguimiento','Follow range'),blocks(follow)],[t('Resistencia al empuje','Knockback resistance'),rounded(m.resist*100)+'%']]
 $('#fixed').innerHTML=details.map(([label,value])=>`<dt>${label}</dt><dd>${value}</dd>`).join('')
 $('#evolution-fill').style.width=stats.progress*100+'%'
 $('#level').textContent=t('Dificultad','Difficulty')+' '+stats.difficulty+' / '+guide.presets[selectedProfile].cap+(m.day>worldDay?t(' · Se desbloquea el día ',' · Unlocks on day ')+m.day:'')
 const custom=selectedProfile===3
 const boltRange=stats.collapse?6.75:encounterId==='storm'?6:5
 const boltHearts=stats.collapse?4.5:3
 const effects={
  singularidad:stats.collapse?t('Campo de gravedad de 16 a 32 bloques. Se activa a 5 bloques.','Gravity field grows from 16 to 32 blocks. Triggers within 5 blocks.'):encounterId==='horizon'?t('El campo de gravedad crece hasta 24 bloques.','The gravity field grows to 24 blocks.'):'',
  emboscador:t('Ceguera','Blindness')+' · '+(custom?t('Sí','On'):t('No','Off')),
  fantasma:t('Lentitud por proximidad','Proximity slowness')+' · '+(custom?t('Sí','On'):t('No','Off')),
  cazador:t('Al perderte de vista puede olfatear huellas recientes hasta a 16 bloques. Cada intento tiene un 35 % de probabilidad de éxito.','After losing sight of you it can sniff out recent tracks within 16 blocks. Each attempt has a 35% chance of success.'),
  corruptor:t('El gas causa Hambre IV y alcanza 32 bloques al aire libre o hasta 64 en túneles angostos. Los enemigos son inmunes al gas.','Gas inflicts Hunger IV and reaches 32 blocks in the open or up to 64 in narrow tunnels. Hostile mobs are immune to the gas.')+' · '+t('Duración','Duration')+' '+(30*guide.presets[selectedProfile].duration).toLocaleString(lang)+' s',
  tempestad:t(`El cálculo incluye la potencia del creeper cargado. A la vista y a ${number(boltRange)} bloques o menos, la descarga final suma ${number(boltHearts)} corazones de daño base por separado.`,`Estimates include charged blast power. If you are in sight within ${number(boltRange)} blocks, the final strike separately deals ${number(boltHearts)} hearts of base damage.`)
 }
 effects.kamikaze=effects.fantasma
 $('#ability').textContent=effects[m.id]||''
 const block=shieldPercent(m)
 const slider=$('#distance-preview')
 slider.oninput=()=>{
  const distance=+slider.value
  const loss=equippedHit(stats,distance)
  $('#distance-value').textContent=blocks(distance)
  const impact=$('#impact'),outside=distance>stats.power*2
  impact.querySelector('strong').textContent=pv(loss)
  impact.querySelector('small').textContent=outside
   ?t('Fuera del radio de la explosión','Outside the blast radius')
   :rounded(loss/2,2)+' ♥'
  impact.classList.toggle('outside',outside)
 }
 slider.oninput()
 $('#shield-note').textContent=shieldLevel<0?t('Con un escudo normal bloquearías el ','A plain shield would block ')+m.block+'%.':
  t('Bloqueás el ','You block ')+block+t('% del impacto.','% of the blast.')
 $('#damage').innerHTML=[3,5,8].map(n=>{
  const raw=equippedHit(stats,n,true)
  return `<div>${n} ${t('bloques','blocks')}<strong>${pv(equippedHit(stats,n))}</strong>${shieldLevel<0&&!armorSet?'':`<small>${t('Sin equipo','No gear')}<br>${pv(raw)}</small>`}</div>`
 }).join('')
}
