const biomes={
 normal:['Llanuras, llanuras de girasoles y praderas','Plains, sunflower plains and meadows'],
 acechador:['Taigas, incluidas las nevadas y las de árboles gigantes','Taigas, including snowy and old growth taigas'],
 emboscador:['Bosques, abedulares, bosques floridos y oscuros','Forests, birch forests, flower forests and dark forests'],
 demoledor:['Tierras baldías y cuevas de espeleotemas','Badlands and dripstone caves'],
 flashbang:['Llanuras nevadas, picos de hielo y laderas nevadas','Snowy plains, ice spikes and snowy slopes'],
 kamikaze:['Desiertos y sabanas','Deserts and savannas'],
 cazador:['Selvas, incluidas las de bambú y las dispersas','Jungles, including bamboo and sparse jungles'],
 corruptor:['Pantanos y manglares','Swamps and mangrove swamps'],
 fantasma:['Oscuridad profunda, cuevas frondosas y arboledas nevadas','Deep dark, lush caves and snowy groves'],
 tempestad:['Picos escarpados, helados o rocosos y colinas ventosas','Jagged, frozen or stony peaks and windswept hills'],
 singularidad:['Cuevas de espeleotemas, picos rocosos y colinas de grava azotadas por el viento','Dripstone caves, stony peaks and windswept gravelly hills']
}
const filmingBiomes={
 normal:['Llanura de girasoles','Sunflower Plains'],
 acechador:['Taiga de pinos ancestrales','Old Growth Pine Taiga'],
 emboscador:['Bosque florido','Flower Forest'],
 demoledor:['Tierras baldías','Badlands'],
 flashbang:['Picos de hielo','Ice Spikes'],
 kamikaze:['Desierto','Desert'],
 cazador:['Selva','Jungle'],
 corruptor:['Pantano','Swamp'],
 fantasma:['Arboleda nevada','Grove'],
 tempestad:['Picos helados','Frozen Peaks'],
 singularidad:['Colinas de grava azotadas por el viento','Windswept Gravelly Hills']
}
const habitat=id=>t(...biomes[id])
function card(m,chance){
 const name=entries[m.id][0]
 return link('mob/'+m.id,`<div class="shot">${img(m.id,'','photo')}<span>${icon('sun')}${day(m.day)}</span>${chance==null?'':`<strong class="odds">${rounded(chance,2)}%</strong>`}</div><div class="caption"><strong>${name}</strong><small><span aria-hidden="true">♥</span> ${pv(attributes(m).hp)}</small>${icon('arrow')}</div>`,'card '+m.id)
}
function catalogMarkup(){
 return ` <section class="wrap catalog">
 <div class="row"><h2 tabindex="-1">${img('bestiary')}${t('Bestiario','Bestiary')}</h2>
 <button class="button" id="compare" aria-controls="comparison" aria-expanded="false">${t('Comparar','Compare')}</button></div>
 <div id="comparison" class="panel" hidden></div>
 <div class="filters">${search(t('Buscar por nombre o bioma','Search by name or biome'))}
 <select id="order" aria-label="${t('Ordenar por','Sort by')}">
 ${[['day',t('Por día de aparición','By unlock day')],['hp',t('Más vida','Most health')],['speed',t('Más velocidad','Fastest')],['power',t('Más potencia','Most power')],['fuse',t('Mecha más corta','Shortest fuse')]].map(([key,label])=>`<option value="${key}">${label}</option>`).join('')}
 </select><span id="total" class="label" role="status"></span></div>
 <div class="grid" id="cards"></div></section>`
}
function showCatalog(smooth=true){
 $('.catalog h2').focus({preventScroll:true})
 $('.catalog').scrollIntoView({behavior:smooth&&motion.matches?'smooth':'instant'})
}
const catalogState={query:'',order:'day',pair:['acechador','demoledor'],expanded:false,distance:3}
function setupCatalog(){
 const input=$('.search input'),order=$('#order')
 input.value=catalogState.query
 order.value=catalogState.order
 input.oninput=order.onchange=filterHome
 filterHome()
 $('#compare').onclick=()=>{
  catalogState.expanded=!catalogState.expanded
  compareVariants()
 }
 compareVariants()
}
function filterHome(){
 const query=catalogState.query=$('.search input').value
 const key=catalogState.order=$('#order').value
 const matches=monsters.filter(m=>norm([m.id,entries[m.id][0],guide.en.entries[m.id][0],habitat(m.id),day(m.day)].join(' ')).includes(norm(query.trim())))
 const value=m=>attributes(m)[key]??m[key]
 matches.sort((a,b)=>(key==='day'||key==='fuse'?1:-1)*(value(a)-value(b)))
 $('#total').textContent=matches.length+' / '+monsters.length
 $('#cards').innerHTML=matches.map(m=>card(m)).join('')||nothing()
}
function estimateHelp(){
 return `<details class="estimate-help"><summary>${t('¿Cómo se calcula?','How is this calculated?')}</summary>
 <p>${t('El cálculo muestra cuánta vida perdés por la explosión a cielo abierto con el equipo y la dificultad elegidos. Dos puntos de vida equivalen a un corazón. Los rayos, el gas y las pociones se cuentan aparte.','Estimates show health lost to an open-air blast with the selected gear and difficulty. Two health points equal one heart. Lightning, gas and potions are excluded.')}</p>
 <p>${t('El fenómeno modifica el daño de las variantes indicadas y reemplaza su bonificación habitual en Hardcore. Cada pieza con Protección contra explosiones IV sustituye una con Protección IV y aporta un 16 % extra de reducción.','Event damage applies to the featured variants and replaces their regular Hardcore bonus. Each Blast Protection IV piece replaces one Protection IV piece and adds 16% damage reduction.')}</p>
 <p>${t('Levantá el escudo de frente. Baluarte suma 5 puntos de bloqueo por nivel hasta el 100 %. La nube y otras habilidades siguen activas. Encantá un escudo o un libro en la mesa, comerciá con bibliotecarios o buscá libros en mazmorras y bibliotecas de fortalezas. Para conseguir Baluarte V, combiná dos IV en el yunque.','Face the blast with your shield raised. Bulwark adds 5 percentage points per level up to 100%. Clouds and other abilities still apply. Enchant a shield or book at the table, trade with librarians or find books in dungeons and stronghold libraries. Combine two IVs at an anvil for Bulwark V.')}</p>
 <p>${t('La velocidad se expresa en bloques por segundo sobre terreno llano, sin efectos ni aceleraciones temporales.','Speed is measured in blocks per second on flat ground without effects or temporary boosts.')}</p></details>`
}

function compareVariants(){
 const {pair,expanded}=catalogState,panel=$('#comparison')
 panel.hidden=!expanded
 $('#compare').setAttribute('aria-expanded',String(expanded))
 $('#compare').textContent=expanded?t('Cerrar comparación','Close comparison'):t('Comparar','Compare')
 if(!expanded){panel.replaceChildren();return}
 panel.innerHTML=`<div class="duel">
 <div class="pair">${pair.map((id,i)=>`<div class="contestant">
 <a class="entry-link"></a>
 <select aria-label="${t('Variante','Variant')} ${i+1}">${monsters.map(m=>`<option value="${m.id}" ${m.id===id?'selected':''}>${entries[m.id][0]}</option>`).join('')}</select></div>`).join('')}
 <button id="swap" type="button" aria-label="${t('Intercambiar variantes','Swap variants')}">${icon('arrow')}${icon('back')}</button></div>
 <div id="versus" aria-live="polite"></div>
 ${estimateHelp()}</div>
 <div class="compare-settings">
 <h3>${img('goal3')}${t('Condiciones','Conditions')}</h3>
 ${simulation()}
 ${shieldControl()}
 <div class="distance"><h4>${t('Distancia a la explosión','Distance from blast')}</h4>
 <div class="choices">${[3,5,8].map(d=>`<button data-distance="${d}">${d} ${t('bloques','blocks')}</button>`).join('')}</div></div>
 </div>`
 const choices=panel.querySelectorAll('.pair select')
 function choose(){
  choices.forEach((el,i)=>{
   const id=pair[i],m=monsters.find(item=>item.id===id)
   el.value=id
   const a=el.previousElementSibling
   a.href=href('mob/'+id)
   a.setAttribute('aria-label',t('Ver ficha de ','View entry for ')+entries[id][0])
   a.innerHTML=`<div class="portrait ${id}">${img(id,'','photo')}</div><div>${img('goal'+m.goal)}<span>${day(m.day)}</span>${icon('arrow')}</div>`
  })
  renderStats()
 }
 $('#swap').onclick=()=>{pair.reverse();choose()}
 choices.forEach((el,i)=>el.onchange=()=>{
  if(pair[1-i]===el.value)pair[1-i]=pair[i]
  pair[i]=el.value
  choose()
 })
 const distances=panel.querySelectorAll('[data-distance]')
 distances.forEach(button=>button.onclick=()=>{catalogState.distance=+button.dataset.distance;renderStats()})
 function renderStats(){
  const d=catalogState.distance
  distances.forEach(button=>pressed(button,+button.dataset.distance===d))
  const [left,right]=pair.map(id=>{
   const m=monsters.find(item=>item.id===id),a=attributes(m),damage=equippedHit(a,d)
   const raw=[a.hp,blocksPerSecond(a.speed),m.scale,a.power,a.fuse,damage]
   const stats=[...statsFor(m),[t('Daño a ','Damage at ')+d+' '+t('bloques','blocks'),pv(damage)+(shieldLevel<0?'':' · −'+shieldPercent(m)+'%')]]
   return stats.map(([label,value],i)=>({label,value:i===1?rounded(raw[i])+' b/s':value,amount:raw[i],peak:i===2?maxScale(m):raw[i]}))
  })
  function side(stat,max){
   const growth=stat.peak>stat.amount?`<i class="scale-range" style="width:${100*(stat.peak-stat.amount)/max}%"></i>`:''
   return `<div class="side"><b>${stat.value}</b><div class="stat-track" aria-hidden="true"><i style="width:${max?100*stat.amount/max:0}%"></i>${growth}</div></div>`
  }
  $('#versus').innerHTML=left.map((stat,i)=>{
   const max=Math.max(stat.peak,right[i].peak)
   return `<div class="stat">${side(stat,max)}<span>${stat.label}</span>${side(right[i],max)}</div>`
  }).join('')
 }
 choose()
 setupSimulation(()=>{renderStats();filterHome()})
 setupAccordions()
}
function detail(m){
 const [name,desc,skill,tip]=entries[m.id]
 const index=monsters.indexOf(m)
 const neighbor=offset=>monsters[(index+offset+monsters.length)%monsters.length]
 const challenge=goals.find(g=>g.id===m.goal)
 const views=[['field',t('Guía','Guide')],['stats',t('Atributos','Stats')],['hit',t('Daño','Damage')],['spawn',t('Hábitat','Habitat')]]
 return `<article class="wrap article dossier" data-mob="${m.id}">
 <div class="identity">
 <div class="portrait ${m.id}">${img(m.id,name,'photo')}</div>
 <div><div class="kicker">${day(m.day)} · ${index+1} / ${monsters.length}</div>
 <h1>${name}</h1></div>
 <p>${desc} ${skill}</p>
 </div>
 <div class="choices dossier-tabs" role="tablist" aria-label="${name}">${views.map(([key,label])=>`<button id="view-${key}" role="tab" data-view="${key}" aria-controls="pane-${key}">${label}</button>`).join('')}</div>
 <div class="dossier-body">
 <section role="tabpanel" id="pane-field" aria-labelledby="view-field">
 <aside>${tip}</aside>
 <div class="field-grid"><div class="challenge">
 <h2>${t('Cómo conseguir el trofeo','How to earn the trophy')}</h2>
 <p>${t('Derrotá a esta variante tres veces para completar su estudio. Después cumplí el desafío y cobrá el trofeo en el marcador dorado.','Defeat this variant three times to study it. Then complete its challenge and claim the trophy under the gold bookmark.')}</p>
 ${achievement(challenge)}
 </div><div> <section class="demo">
 <h2>${t('Explosión de ','Explosion · ')}${name}</h2>
 <p class="note">${t('Bioma de la grabación','Filming location')} · ${t(...filmingBiomes[m.id])} · Hardcore</p>
 ${m.id==='corruptor'?`<p>${t('La nube dura 30 segundos en este perfil. Por defecto, el Corruptor deja los bloques intactos. El video salta al final para mostrar cómo se disipa el gas.','The cloud lasts 30 seconds on this profile. By default, the Corruptor leaves blocks intact. The video skips ahead to show the gas clearing.')}</p>`:''}
 <p>${m.id==='singularidad'?t('Al terminar de crecer, se encoge hasta desaparecer. Entonces se abre el agujero negro y, al cerrarse, llega el impacto. ','After growing, it shrinks out of sight. The black hole opens and deals damage as it closes. '):''}${t('El video contiene destellos y sonido.','The video contains flashes and sound.')}</p>
 <video controls playsinline poster="media/${m.id}.webp" preload="none" aria-label="${name}" src="media/${m.id}.mp4"></video></section>
 ${m.id==='corruptor'?`<h2>${t('Efectos del gas','Gas effects')}</h2>
 <p>${t('En Hardcore, cada aplicación causa Náusea I durante 8 s, Debilidad III y Hambre IV durante 15 s y Descomposición II durante 5 s. El gas renueva estos efectos mientras sigas adentro.','On Hardcore, each application inflicts Nausea I for 8 s, Weakness III and Hunger IV for 15 s, and Wither II for 5 s. Staying in the cloud refreshes these effects.')}</p>
 <aside>${t('Para Antídoto, rozá el borde de la nube, salí y tomá leche dentro de los 10 segundos del primer efecto. Quedate afuera 5 segundos. Olor se quita con agua y no impide completar el desafío.','For Antidote, step just inside the cloud, leave and drink milk within 10 seconds of the first effect. Stay out for 5 seconds. Scent washes off in water and does not prevent you from completing the challenge.')}</aside>`:''}
</div></div></section>
 <section class="panel mob-controls" hidden>${simulation('detail')}</section>
 <section class="panel" role="tabpanel" id="pane-stats" aria-labelledby="view-stats" hidden>
  <div id="level" class="label"></div>
 <div id="ability"></div>
 <div class="meter evolution-meter" aria-hidden="true"><div id="evolution-fill"></div></div>
 <div id="metrics" aria-live="polite"></div><dl class="event-stats" id="fixed"></dl>

 </section>
 <section class="panel" role="tabpanel" id="pane-hit" aria-labelledby="view-hit" hidden>
  ${shieldControl()}
 <p class="note" id="shield-note" aria-live="polite"></p>
 <div id="damage" aria-live="polite"></div>
 <div class="row"><label for="distance-preview">${t('Distancia','Distance')}</label><output id="distance-value" for="distance-preview"></output></div>
 <input type="range" id="distance-preview" min="1" max="48" value="10">
 <output id="impact" for="distance-preview" aria-live="polite" aria-atomic="true">
  <span>${t('Daño estimado','Estimated damage')}</span>
  <strong></strong><small></small>
 </output>
 ${estimateHelp()}

 </section>
 <section class="panel" role="tabpanel" id="pane-spawn" aria-labelledby="view-spawn" hidden>
  <section class="spawn-panel">
 <div class="row"><h3>${t('Probabilidad de aparición','Spawn chance')}</h3><strong id="variant-odds" aria-live="polite"></strong></div>
 ${spawnControls()}
 <p class="note" id="odds-context"></p>
 ${link('dias',t('Ver todas las variantes','See all variants')+icon('arrow'),'plain')}
 </section>

 <h3>${t('Biomas preferidos','Preferred biomes')}</h3><p>${habitat(m.id)}.</p>
 </section></div>
 <div class="row neighbors">${link('mob/'+neighbor(-1).id,icon('back')+entries[neighbor(-1).id][0],'plain')}${link('mob/'+neighbor(1).id,entries[neighbor(1).id][0]+icon('arrow'),'plain')}</div></article>`
}

function setupDossier(){
 const buttons=[...document.querySelectorAll('[data-view]')]
 const body=$('.dossier-body')
 function open(button){
  const view=button.dataset.view
  const sticky=$('.identity').getBoundingClientRect().bottom<=$('header').offsetHeight
  $('.dossier').dataset.viewing=view
  $('.mob-controls').hidden=view==='field'
  if(view!=='field')$('.demo video').pause()
  for(const b of buttons){
   const current=b===button
   b.setAttribute('aria-selected',String(current))
   b.tabIndex=current?0:-1
   $('#pane-'+b.dataset.view).hidden=!current
  }
  if(sticky)body.scrollIntoView({block:'start'})
 }
 buttons.forEach((button,i)=>{
  button.onclick=()=>open(button)
  button.onkeydown=e=>{
   const next={ArrowRight:i+1,ArrowLeft:i-1,Home:0,End:buttons.length-1}[e.key]
   if(next===undefined)return
   e.preventDefault()
   const target=buttons[(next+buttons.length)%buttons.length]
   open(target)
   target.focus()
  }
 })
 open(buttons[0])
}
