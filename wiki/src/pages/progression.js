let chosenBiome='plains',chosenWeather='clear'
function spawnControls(){
 const names={
  plains:'Llanuras',sunflower_plains:'Llanuras de girasoles',meadow:'Pradera',
  taiga:'Taiga',snowy_taiga:'Taiga nevada',old_growth_pine_taiga:'Taiga de pinos gigantes',old_growth_spruce_taiga:'Taiga de abetos gigantes',
  forest:'Bosque',birch_forest:'Abedular',flower_forest:'Bosque florido',old_growth_birch_forest:'Abedular antiguo',dark_forest:'Bosque oscuro',
  badlands:'Tierras baldías',eroded_badlands:'Tierras baldías erosionadas',wooded_badlands:'Tierras baldías boscosas',dripstone_caves:'Cuevas de espeleotemas',
  jungle:'Selva',sparse_jungle:'Selva dispersa',bamboo_jungle:'Selva de bambú',desert:'Desierto',savanna:'Sabana',savanna_plateau:'Meseta de sabana',windswept_savanna:'Sabana ventosa',
  deep_dark:'Oscuridad profunda',lush_caves:'Cuevas frondosas',grove:'Arboleda nevada',swamp:'Pantano',mangrove_swamp:'Manglar',
  jagged_peaks:'Picos escarpados',frozen_peaks:'Picos helados',stony_peaks:'Picos rocosos',windswept_hills:'Colinas ventosas',windswept_gravelly_hills:'Colinas de grava ventosas',
  snowy_plains:'Llanuras nevadas',ice_spikes:'Picos de hielo',snowy_slopes:'Laderas nevadas'
 }
 const label=id=>t(names[id],id[0].toUpperCase()+id.slice(1).replaceAll('_',' '))
 const list=[...new Set(Object.values(guide.preferred).flat())].sort((a,b)=>label(a).localeCompare(label(b),lang))
 const option=(id,name,selected)=>`<option value="${id}" ${id===selected?'selected':''}>${name}</option>`
 return `<div class="conditions">
 <label>${t('Bioma','Biome')}<select id="biome">${list.map(id=>option(id,label(id),chosenBiome)).join('')}${option('other',t('Otro bioma','Other biome'),chosenBiome)}</select></label>
 <label>${t('Clima','Weather')}<select id="weather">${[['clear',t('Despejado','Clear')],['rain',t('Lluvia','Rain')],['storm',t('Tormenta eléctrica','Thunderstorm')]].map(([id,name])=>option(id,name,chosenWeather)).join('')}</select></label>
 </div>`
}
function setupSpawnPreview(update){
 $('#biome').onchange=$('#weather').onchange=()=>{
  chosenBiome=$('#biome').value
  chosenWeather=$('#weather').value
  describeConditions()
  update()
 }
 setupSimulation(update)
}
function calendar(){
 return `<article class="wrap article calendar">${title(t('Progresión','Progression'),'goal3')}
 <div class="calendar-grid">
 <section class="panel calendar-controls">${simulation('calendar')}</section>
 <section class="panel probabilities">
 <div class="row"><h2 id="available"></h2><span id="growth" class="label"></span></div>
 <div id="chance" aria-live="polite"></div>
 <div id="pool"></div>
 <div id="next-unlock"></div>
 <p class="note">${t('Por cada creeper que aparece en el mundo normal con espacio suficiente. El día de estreno aumenta la probabilidad de la nueva variante.','Per creeper spawn in the Overworld with enough space. Each new variant gets a boost on its debut day.')}</p>
 </section></div></article>`
}
function updateDay(){
 const d=worldDay,chances=spawnDistribution(d,chosenBiome,chosenWeather==='storm')
 const pct=100-chances.get('normal')
 const next=monsters.find(m=>m.day>d),pool=monsters.filter(m=>chances.get(m.id)>0)
 const profile=guide.presets[selectedProfile]
 $('#growth').textContent=t('Dificultad','Difficulty')+' '+difficultyAt(d,profile)+' / '+profile.cap
 $('#chance').innerHTML=pool.length?`<div class="row"><b>${rounded(100-pct)}% ${t('normales','normal')}</b><b>${rounded(pct)}% ${t('especiales','special')}</b></div><div class="meter"><div style="width:${pct}%"></div></div>`:
  t('En Horizonte no aparecen creepers de forma natural a esta profundidad.','During The Event Horizon, creepers cannot spawn naturally at this depth.')
 $('#available').textContent=t('Apariciones','Spawns')+' · '+day(d)
 $('#pool').innerHTML=pool.map(m=>{
  const chance=chances.get(m.id)
  return link('mob/'+m.id,img(m.id,'','photo')+`<span>${entries[m.id][0]}<small>${day(m.day)}</small></span><span class="odds-track"><i style="width:${chance}%"></i></span><b class="odds">${rounded(chance,2)}%</b>`,'spawn-row '+m.id)
 }).join('')
 $('#next-unlock').innerHTML=next?link('mob/'+next.id,img(next.id,'','photo')+`<span>${t('Próximo desbloqueo','Next unlock')}<strong>${entries[next.id][0]} · ${day(next.day)}</strong></span>`+icon('arrow'),'mini next '+next.id):''
}
