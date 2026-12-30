function tuningGuide(){
 return `<h2>${t('Generador de ajustes TOML','TOML settings generator')}</h2>
 <p>${t('Elegí qué cambiar y copiá la línea que aparece abajo. El generador usa los valores predeterminados. El perfil Personalizado aplica los del archivo sin ajustes adicionales.','Choose a setting and copy the line below. The generator starts with default values. The Custom profile uses file values without further adjustments.')}</p>
 <section class="panel tuning">
 <div class="conditions">
 <label>${t('Variante o sistema','Variant or system')}<select id="subject">${monsters.map(m=>`<option value="${m.id}">${entries[m.id][0]}</option>`).join('')}<option value="progression">${t('Progresión','Progression')}</option><option value="events">${t('Fenómenos','Phenomena')}</option><option value="achievements">${t('Logros','Achievements')}</option></select></label>
 <label>${t('Ajuste','Setting')}<select id="setting"></select></label>
 </div>
 <div id="setting-value"></div><div id="toml" aria-live="polite"></div>
 <p class="note">${t('Cerrá el mundo o detené el servidor. Hacé una copia de','Close the world or stop the server. Back up')} <code>hardcore-creepers-server.toml</code>${t(', reemplazá la línea en la sección indicada y guardá. Volvé a abrir el mundo.',', replace the line in the indicated section and save. Reopen the world.')}</p>
 </section>`
}

function tuningFields(id){
 if(id==='progression')return {
  healthGain:[t('Personalizado · Vida extra (%)','Custom · Extra health (%)'),customGrowth[0],0,200],
  damageGain:[t('Personalizado · Daño extra (%)','Custom · Extra damage (%)'),customGrowth[1],0,200],
  speedGain:[t('Personalizado · Velocidad extra (%)','Custom · Extra speed (%)'),customGrowth[2],0,100],
  fuseReduction:[t('Personalizado · Reducción de mecha (%)','Custom · Fuse reduction (%)'),customGrowth[3],0,50],
  progressionRate:[t('Ritmo del calendario · 0 lo pausa','Calendar rate · 0 pauses it'),1,0,100],
  difficultyCap:[t('Tope de puntos de dificultad','Difficulty point cap'),250,0,250,1],
  minimumNormal:[t('Mínimo de normales (%)','Minimum normal share (%)'),9,0,100],
  debutDay:[t('Bonificación de estreno','First-day boost'),true],
  newVariantWeight:[t('Peso de nuevas variantes','New variant weight'),2,1,100],
  bonusDays:[t('Días de bonificación','Bonus days'),2,0,1000,1],
  studyKills:[t('Bajas para completar el estudio','Kills to complete research'),3,2,1000,1],
  notifications:[t('Avisos al desbloquear','Unlock notifications'),true]
 }
 if(id==='events')return {
  worldEvents:[t('Calendario natural','Natural calendar'),true],
  'eventCalendar.minDays':[t('Días mínimos','Minimum days'),5,1,3650,1],
  'eventCalendar.maxDays':[t('Días máximos','Maximum days'),10,1,3650,1],
  ...Object.fromEntries(guide.events.flatMap(({id})=>{
   const name=guide[lang].phenomena[id].name
   return [[id,[name,true]],['eventRules.'+id+'.protectBlocks',[name+t(' · Proteger bloques',' · Protect blocks'),id==='visitors']]]
  }))
 }
 if(id==='achievements')return {
  rewards:[t('Recompensas','Rewards'),true],items:[t('Objetos','Items'),true],trophies:[t('Trofeos','Trophies'),true],
  autoClaim:[t('Cobro automático','Auto-claim'),false],allowCreative:[t('Progreso en Creativo','Creative progress'),false],allowLab:[t('Progreso en el laboratorio','Lab progress'),false]
 }
 const m=monsters.find(x=>x.id===id)
 return {
  maxHealth:[t('Vida · 2 PV por corazón','Health · 2 HP per heart'),m.hp,1,1024],
  movementSpeed:[t('Velocidad base','Base speed'),m.speed,0,2],
  followRange:[t('Alcance en bloques','Range in blocks'),m.range,1,256],
  damageMultiplier:[t('Multiplicador de daño','Damage multiplier'),m.damage,0,20],
  baseExplosionPower:[t('Potencia de explosión','Explosion power'),m.power,1,32,1],
  fuseTicks:[t('Mecha · 20 ticks por segundo','Fuse · 20 ticks per second'),Math.round(m.fuse*20),1,1200,1],
  scale:[t('Tamaño relativo','Relative size'),m.scale,.0625,4],
  knockbackResistance:[t('Resistencia al empuje','Knockback resistance'),m.resist,0,1],
  unlockDay:[t('Día de desbloqueo','Unlock day'),m.day,1,10000,1],
  enabled:[t('Aparición natural','Natural spawning'),true],
  'spawning.spawnWeight':[t('Peso de aparición','Spawn weight'),id==='singularidad'?.5:1,0,100],
  'spawning.preferredBiomeWeight':[t('Peso en biomas preferidos','Preferred biome weight'),biomeBonus(id),0,100],
  'abilities.shieldBlock':[t('Bloqueo del escudo (%)','Shield block (%)'),m.block,0,100,1],
  ...(id==='flashbang'?{}:{'abilities.terrainDamage':[t('Romper bloques','Break blocks'),id!=='corruptor']}),
  ...(id==='corruptor'?{
   'abilities.abilityRange':[t('Gas · Radio al aire libre (bloques)','Gas · Open radius (blocks)'),32,1,64,1],
   'abilities.tunnelRange':[t('Gas · Recorrido en túneles (bloques)','Gas · Tunnel range (blocks)'),64,1,96,1],
   'abilities.cloudTicks':[t('Gas · Duración base (ticks)','Gas · Base duration (ticks)'),600,20,2400,1]
  }:{}),
  'abilities.variantAI':[t('Tácticas de la variante','Variant tactics'),true]
 }
}
function setupTuning(){
 const subject=$('#subject'),setting=$('#setting')
 let fields
 function configure(){
  const key=setting.value,[,base,min,max,step]=fields[key]
  const toggle=typeof base==='boolean'
  const part=key.split('.'),name=part.pop(),section=[subject.value,...part].join('.')
  const control=toggle?`<select id="amount">${[true,false].map(v=>`<option value="${v}" ${base===v?'selected':''}>${v?t('Sí','On'):t('No','Off')}</option>`).join('')}</select>`:
   `<input id="amount" type="number" min="${min}" max="${max}" step="${step||'any'}" required value="${base}">`
  $('#setting-value').innerHTML=`<label class="pick">${t('Valor','Value')}${toggle?'':' · '+number(min)+' – '+number(max)}${control}</label>
   <p>${t('Sección','Section')} <code>[${section}]</code></p>`
  const amount=$('#amount')
  function preview(){
   const value=toggle?amount.value:amount.valueAsNumber
   const literal=!toggle&&!step&&Number.isInteger(value)?value.toFixed(1):value
   $('#toml').innerHTML=amount.validity.valid?copyLine(name+' = '+literal):`<p role="alert">${t('Ingresá un valor válido dentro del rango.','Enter a valid value within range.')}</p>`
  }
  amount.oninput=preview
  preview()
 }
 subject.onchange=()=>{
  const previous=setting.value
  fields=tuningFields(subject.value)
  setting.replaceChildren(...Object.entries(fields).map(([key,[label]])=>new Option(label,key,false,key===previous)))
  configure()
 }
 setting.onchange=configure
 subject.onchange()
}
