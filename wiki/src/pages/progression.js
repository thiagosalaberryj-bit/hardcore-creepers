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
  update()
 }
 setupSimulation(update)
}
function calendar(){
 return `<article class="wrap article">${title(t('Progresión','Progression'),t('Elegí un fenómeno para ver qué creepers aparecen en la zona de combate. Si todavía no llegó su día de desbloqueo, el calendario avanza hasta esa fecha.','Choose an event to see which creepers spawn in its combat zone. If the event is still locked, the calendar advances to its unlock day.'),'goal3')}
 <section class="panel">${simulation()}
 ${spawnControls()}
 <div id="chance" aria-live="polite"></div>
 <p class="note">${t('Las cifras indican qué variante sale por cada creeper que aparece en el mundo normal, con espacio suficiente y los ajustes iniciales. Durante un fenómeno se supone que ya estás en la zona de combate. Para ver la probabilidad de que empiece cada encuentro, consultá la guía de fenómenos.','These odds apply to each creeper spawn in the Overworld with enough space and default settings. Selecting an event places you inside its combat zone. The event guide lists the chances of each global encounter starting.')}</p>
 <div class="growth" id="growth"></div></section>
 <h2 id="available"></h2><div class="grid" id="pool"></div></article>`
}
function updateDay(){
 const d=worldDay,chances=spawnDistribution(d,chosenBiome,chosenWeather==='storm')
 const pct=100-chances.get('normal')
 const next=monsters.find(m=>m.day>d), pool=monsters.filter(m=>chances.get(m.id)>0)
 const normal=attributes(monsters[0])
 $('#growth').innerHTML=`<strong>${t('Dificultad','Difficulty')} ${normal.difficulty} / ${guide.presets[selectedProfile].cap}</strong>
 <p>${t('Cada variante parte de sus valores base al desbloquearse. Estos son los cambios máximos del perfil. Flashbang conserva su vida y las mechas de un segundo o menos mantienen su duración.','Each variant starts at its base values on unlock. These are the profile limits. Flashbang keeps its health and fuses of one second or less keep their duration.')}</p>
 ${growthSummary(selectedProfile)}
 <p class="note">${t('Abrí una ficha para comparar la base, el día elegido y el tope.','Open an entry to compare base, selected day and maximum values.')}</p>`
 $('#chance').innerHTML=`<div class="row"><b>${number(+(100-pct).toFixed(1))}% ${t('normales','normal')}</b><b>${number(+pct.toFixed(1))}% ${t('especiales','special')}</b></div><div class="meter"><div style="width:${pct}%"></div></div>${next?link('mob/'+next.id,img(next.id,'','photo')+`<span>${t('Próximo desbloqueo','Next unlock')}<strong>${entries[next.id][0]} · ${day(next.day)}</strong></span>`+icon('arrow'),'mini next '+next.id):`<div class="mini next">${img('diploma')}${t('Ya pueden aparecer las once variantes.','All eleven variants can now spawn.')}</div>`}`
 if(activeEncounter()){
  $('#chance .next').remove()
  if(!pool.length)$('#chance').textContent=t('En Horizonte no aparecen creepers de forma natural a esta profundidad.','During The Event Horizon, creepers cannot spawn naturally at this depth.')
 }
 $('#available').textContent=t('Probabilidad por variante','Chance per variant')+' · '+pool.length
 $('#pool').innerHTML=pool.map(m=>card(m,chances.get(m.id))).join('')
}
