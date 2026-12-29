// Mirrors WorldDays, Balance, BestiaryPages and the default server settings.
let selectedProfile=1, worldDay=6, scaleHits=true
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
 return result
}
function attributes(m,d=worldDay,index=selectedProfile){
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
 const power=Math.max(1,Math.round(m.power*factor))*(m.id==='tempestad'?2:1)
 const baseDamage=Math.round(Math.round(m.damage*100)*m.hits[index])
 const damage=Math.round(baseDamage*(1+(scaleHits?damageGain*step:0)))/100*(index===2?m.bonus:1)
 return {hp,speed,power,damage,fuse,difficulty,progress,m,d,index}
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
  return ((impact*impact+impact)*.5*7*radius+1)*damage
 }
 // Match BestiaryPages.Defense and BlastCurves for the default open-air
 // hit on Normal. Undo the reference armor at each anchor before interpolating.
 const profile=guide.presets[index]
 const start=difficultyAt(m.day,profile)
 const base=Math.round(Math.round(m.damage*100)*m.hits[index])
 const points=m.anchors.map(([day,...hearts])=>{
  const targets=hearts.map((h,i)=>[guide.distances[i],h])
  if(targets.at(-1)[0]<radius)targets.push([radius+1,0])
  const progress=start>=profile.cap?0:Math.max(0,(difficultyAt(day,profile)-start)/(profile.cap-start))
  const percent=Math.round(base*(1+profile.growth[1]*progress/100))
  const hp=interpolate(targets,distance)*[.55,.78,1][index]*200/percent/(day>=20?.36:1)
  const armor=day<=5?15:20,divisor=day<=5?2:day<=10?4:5
  const b=(25-armor)*divisor
  return [day,Math.max((Math.sqrt(b*b+100*divisor*hp)-b)/2,hp/(1-armor/125))/1.5]
 })
 return interpolate(points,d)*damage
}
const rounded=(n,digits=1)=>number(+n.toFixed(digits))
const pv=n=>rounded(n,2)+t(' PV',' HP')
const maxScale=m=>m.id==='singularidad'?2.1:m.scale
function statsFor(m){
 const a=attributes(m)
 const scale=number(m.scale)+(maxScale(m)>m.scale?'–'+number(maxScale(m)):'')+'×'
 return [[t('Vida','Health'),pv(a.hp)],[t('Velocidad','Speed'),'≈ '+rounded(blocksPerSecond(a.speed))+t(' bloques/s',' blocks/s')],[t('Tamaño','Scale'),scale],[t('Potencia','Power'),a.power],[t('Mecha','Fuse'),number(a.fuse)+' s']]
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
let shieldLevel=-1
function shieldControl(){
 const name=t('Baluarte','Bulwark')
 const options=[t('Sin escudo','No shield'),t('Escudo normal','Plain shield'),...['I','II','III','IV','V'].map(n=>name+' '+n)]
 return `<label class="shield-picker">${t('Bloqueo frontal','Frontal block')}
 <select id="shield">${options.map((label,i)=>`<option value="${i-1}" ${shieldLevel===i-1?'selected':''}>${label}</option>`).join('')}</select></label>`
}
function shieldPercent(m){
 return shieldLevel<0?0:Math.min(100,m.block+5*shieldLevel)
}
function simulation(){
 return `${profileChoices()}<div class="row"><label for="day">${t('Día de juego','In-game day')}</label><output for="day" id="value"></output></div>
 <input id="day" type="range" min="1" max="150" value="${worldDay}">
 <div class="ticks">${monsters.map(m=>`<button data-day="${m.day}" title="${entries[m.id][0]}" aria-label="${day(m.day)} · ${entries[m.id][0]}">${m.day}</button>`).join('')}</div>
 <label class="pending scaling"><input type="checkbox" id="scaling" ${scaleHits?'checked':''}>${t('Daño progresivo','Progressive damage')}</label>
 <div class="tune-growth" hidden><p class="note">${t('Ajustá los porcentajes máximos de Personalizado. Para aplicarlos al mundo usá la sección [progression] del servidor.','Set Custom percentage limits. Use the server’s [progression] section to apply them to a world.')}</p>
 ${growthLabels().map((name,i)=>`<label>${name} <output></output><input type="range" data-gain="${i}" min="0" max="${[200,200,100,50][i]}" value="${customGrowth[i]}"></label>`).join('')}</div>`
}
function setupSimulation(update){
 const range=$('#day')
 const shield=$('#shield')
 if(shield)shield.onchange=()=>{shieldLevel=Number(shield.value);refresh()}
 function refresh(){
  $('.tune-growth').hidden=selectedProfile!==3
  for(const input of document.querySelectorAll('[data-gain]')){
   const i=+input.dataset.gain
   customGrowth[i]=+input.value
   input.parentElement.querySelector('output').textContent=(i===3?'−':'+')+input.value+'%'
  }
  worldDay=Number(range.value)
  scaleHits=$('#scaling').checked
  $('#value').textContent=day(worldDay)
  for(const button of document.querySelectorAll('[data-day]'))pressed(button,+button.dataset.day===worldDay)
  update()
 }
 for(const input of document.querySelectorAll('[data-gain]'))input.oninput=refresh
 range.oninput=$('#scaling').onchange=refresh
 document.querySelectorAll('[data-day]').forEach(button=>button.onclick=()=>{range.value=button.dataset.day;refresh()})
 setupChoices(refresh)
}
function updateDetail(m){
 const stats=attributes(m)
 const chance=spawnDistribution(worldDay,chosenBiome,chosenWeather==='storm').get(m.id)??0
 $('#variant-odds').textContent=rounded(chance,2)+'%'
 $('#odds-context').textContent=day(worldDay)+' · '+$('[data-profile="'+selectedProfile+'"]').textContent+' · '+(worldDay<m.day?
  t('Disponible desde el día ','Available from day ')+m.day:
  t('Por cada creeper que aparece con los ajustes predeterminados.','Per creeper spawn with default settings.'))
 $('#metrics').innerHTML=growthTable(m)
 $('#fixed').textContent=statsFor(m).slice(2,4).map(pair=>pair.join(' · ')).join('   /   ')
 $('#evolution-fill').style.width=stats.progress*100+'%'
 $('#level').textContent=t('Dificultad','Difficulty')+' '+stats.difficulty+' / '+guide.presets[selectedProfile].cap+(m.day>worldDay?t(' · Se desbloquea el día ',' · Unlocks on day ')+m.day:'')
 const custom=selectedProfile===3
 const effects={
  acechador:t('Alcance de seguimiento','Follow range')+' · '+(custom?96:48)+t(' bloques',' blocks'),
  emboscador:t('Ceguera','Blindness')+' · '+(custom?t('Sí','On'):t('No','Off')),
  fantasma:t('Lentitud por proximidad','Proximity slowness')+' · '+(custom?t('Sí','On'):t('No','Off')),
  cazador:t('Al perderte de vista puede olfatear huellas recientes hasta a 16 bloques. Cada intento tiene un 35 % de probabilidad de éxito.','After losing sight of you it can sniff out recent tracks within 16 blocks. Each attempt has a 35% chance of success.'),
  corruptor:t('El gas causa Hambre IV y alcanza 32 bloques al aire libre o hasta 64 en túneles angostos. Los enemigos son inmunes al gas.','Gas inflicts Hunger IV and reaches 32 blocks in the open or up to 64 in narrow tunnels. Hostile mobs are immune to the gas.')+' · '+t('Duración','Duration')+' '+(30*guide.presets[selectedProfile].duration).toLocaleString(lang)+' s',
  tempestad:t('El cálculo incluye la potencia del creeper cargado. La descarga final suma 3 corazones de daño base si estás a la vista y a 5 bloques o menos.','Estimates include charged blast power. The final strike adds 3 hearts of base damage if you are in sight within 5 blocks.')
 }
 effects.kamikaze=effects.fantasma
 $('#ability').textContent=effects[m.id]||''
 const block=shieldPercent(m)
 $('#shield-note').textContent=shieldLevel<0?t('Con un escudo normal bloquearías el ','A plain shield would block ')+m.block+'%.':
  t('Bloqueás el ','You block ')+block+t('% del impacto.','% of the blast.')
 $('#damage').innerHTML=[3,5,8].map(n=>{
  const raw=damageAt(stats,n)
  return `<div>${n} ${t('bloques','blocks')}<strong>${pv(raw*(1-block/100))}</strong>${shieldLevel<0?'':`<small>${t('Sin escudo','Unblocked')}<br>${pv(raw)}</small>`}</div>`
 }).join('')
}
