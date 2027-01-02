// Run with Node 22+ from the repository root. Only explicitly listed files ship.
import {readFileSync,writeFileSync,mkdirSync,copyFileSync} from 'node:fs'
import assert from 'node:assert/strict'
import {createHash} from 'node:crypto'
import {publishPages} from './pages.mjs'
const out='build/wiki/', assets='src/main/resources/assets/hc5core/', core='src/main/java/ar/hardcorecreepers/core/'
const read=f=>readFileSync(f,'utf8')
mkdirSync(out+'media',{recursive:true})
const copy=(from,to)=>copyFileSync(from,out+to)
copy('assets/bestiary-512.png','media/bestiary-512.png')
copy('assets/bestiary-512.png','media/logo.png') // Keep previously shared URLs working.
for(const file of ['Jersey10-Regular.ttf','OFL.txt'])copy('wiki/fonts/'+file,file)

// Keep the standalone build usable from file:// without an HTTP server.
const buildHash=createHash('sha256')
function bundle(target,folder,files){
 const parts=files.map(file=>read('wiki/'+folder+'/'+file).trimEnd())
 const content=parts.join(target.endsWith('.js')?'\n;\n':'\n\n')+'\n'
 buildHash.update(content)
 writeFileSync(out+target,content)
}
bundle('style.css','styles',['base.css','pages.css','bestiary.css','controls.css','settings.css','navigation.css','cover.css'])
bundle('cover.js','src/cover',['title.js'])
bundle('valley.js','src/cover',['valley.js'])
bundle('app.js','src',[
 'header.js','shared.js','seo.js','navigation.js','panoramas.js','event-lens.js','event-skies.js','stats.js','pages/bestiary.js','pages/progression.js',
 'pages/phenomena.js','pages/achievements.js','pages/bulwark.js','pages/book.js','record.js','pages/commands.js','pages/tuning.js','pages/settings.js','pages/install.js','router.js'
])
// Keep the same public files but request a fresh URL whenever the art changes.
const images={}
function media(from,to){
  const path='media/'+to
  copy(from,path)
  if(to.endsWith('.png')){
    const hash=createHash('sha256').update(readFileSync(from)).digest('hex').slice(0,12)
    images[to.slice(0,-4)]=path+'?v='+hash
  }
}

for(const shot of ['indice','atributos','habilidades','habitat','diario','estadisticas','premio','fenomenos','colapso','cronista']){
  for(const suffix of ['','-en'])media('assets/bestiario/'+shot+suffix+'.png',shot+suffix+'.png')
}
for(const f of ['trofeos.png','diploma-sala.png','atributos-tempestad.png','progresion-tempestad.png','progresion-tempestad-en.png'])media('assets/bestiario/'+f,f)
media('assets/musica/Punto-de-fuga-final.mp3','punto-de-fuga.mp3')
media(assets+'sounds/music/despues_del_trueno.ogg','despues-del-trueno.ogg')
media(assets+'textures/item/goals/60.png','despues_del_trueno.png')
for(const f of ['bestiary','ultimo_siseo','diploma'])media(assets+'textures/item/'+f+'.png',f+'.png')
for(const id of ['book','gunpowder','enchanted_book'])media('wiki/media/'+id+'.png',id+'.png')
media(assets+'textures/item/goals/38.png','locked.png')
// Use the same order and pixel art as the book.
const ribbonIcons=new Map([...read(core+'client/BookRibbon.java').matchAll(/\("(\w+)",\s*0x\w+,\s*new int\[\]\{([^}]+)\}/g)]
  .map(([,key,bits])=>[key,bits.split(',').map(Number)]))
const ribbons=['guide','goals','record','events'].map(key=>{
  assert.ok(ribbonIcons.has(key),key)
  return ribbonIcons.get(key)
})
const days=read(core+'WorldDays.java')
const debut={}
for(const [,names,value] of days.split('double debutShare')[1].split('};')[0].matchAll(/case (.+?) -> (\.\d+);/g)){
  for(const id of names.match(/\w+/g))debut[id]=Number(value)*100
}
assert.equal(Object.keys(debut).length,10)
const unlock=Object.fromEntries([...days.matchAll(/case "(\w+)" -> (\d+);/g)].map(([,k,n])=>[k,+n]))
const curve=[...days.split('SPECIALS =')[1].split('};')[0].matchAll(/\{(\d+),\s*(\d+)\}/g)].map(([,x,y])=>[+x,+y])
assert.equal(curve.length,7)
const profiles=read(core+'VariantProfiles.java')
const difficulty=[...days.split('DIFFICULTY =')[1].split('};')[0].matchAll(/\{(\d+),\s*(\d+)\}/g)].map(([,x,y])=>[+x,+y])
const balance=read(core+'Balance.java')
const presets=[...balance.matchAll(/^    (VANILLA|ADVANCED|HARDCORE|CUSTOM)\(([\d., ]+)\)/gm)].map(([,id,values])=>{
  const [health,,duration,rate,cap,specials,...growth]=values.split(',').map(Number)
  assert.equal(growth.length,4)
  return {id:id.toLowerCase(),health,duration,rate,cap,specials,growth}
})
const hits=Object.fromEntries([...balance.matchAll(/case "(\w+)" -> vanilla \? ([.\d]+) : ([.\d]+);/g)].map(([,id,v,a])=>[id,[+v,+a,1,1]]))
assert.equal(presets.length,4)
assert.equal(difficulty.length,10)
const shieldDefaults=read(core+'CombatSettings.java').split('.defineInRange("shieldBlock", switch (id) {')[1].split('}, 0, 100)')[0]
const blocks=new Map()
for(const [,ids,percent] of shieldDefaults.matchAll(/case (.*?) -> (\d+);/g)){
  for(const id of ids.match(/\w+/g))blocks.set(id,+percent)
}
const fallbackBlock=+shieldDefaults.match(/default -> (\d+);/)[1]
assert.equal(blocks.size,9)
// The comparator uses the book's three open-air distances. Extract every
// ordinary milestone so that the wiki follows balance changes in the mod.
const blasts=read(core+'BlastCurves.java')
const distances=blasts.match(/int\[\] DISTANCES = \{([^}]+)\}/)[1].split(',').map(Number)
const collapseDistances=blasts.match(/int\[\] COLLAPSE_DISTANCES = \{([^}]+)\}/)[1].split(',').map(Number)
const curves=new Map([...blasts.matchAll(/^        ([A-Z_]+)\(\s*((?:new Anchor\([^)]+\),?\s*)+)\)[,;]?/gm)]
  .map(([,id,rows])=>[id.toLowerCase(),[...rows.matchAll(/new Anchor\(([^)]+)\)/g)].map(([,row])=>row.split(',').map(Number))]))
const bonuses=new Map()
for(const [,ids,n] of blasts.matchAll(/case ([A-Z, ]+) -> (1\.\d+);/g)){
  for(const id of ids.split(', '))bonuses.set(id.toLowerCase(),+n)
}
const collapseCurves=Object.fromEntries(['collapse_storm','collapse_void','collapse_charged','hardcore_charged'].map(id=>{
  const rows=curves.get(id)
  assert.ok(rows?.every(row=>row.length===collapseDistances.length+1))
  return [id,rows]
}))
assert.equal(curves.size,14)
assert.equal(bonuses.size,7)
const monsters=[...profiles.matchAll(/new Settings\(builder, "(\w+)", ([\d., ]+)\)/g)].map(([,id,nums],index)=>{
  const [hp,speed,range,scale,resist,damage,power,fuse]=nums.split(',').map(Number)
  assert.ok(unlock[id] && fuse>0 && hp>0)
  media('assets/variantes/'+id+'.png',id+'.png')
  for(const ext of ['.mp4','.webp'])media('assets/bestiario/explosiones/'+id+ext,id+ext)
  assert.ok(hits[id])
  const anchors=curves.get(id)
  assert.ok(id==='flashbang'||anchors?.length)
  return {id,anchors,bonus:bonuses.get(id)??1,block:blocks.get(id)??fallbackBlock,day:unlock[id],hp,speed,range,resist,scale,power,damage,hits:hits[id],fuse:fuse/20,goal:index===10?41:28+index}
}).sort((a,b)=>a.day-b.day)
assert.equal(monsters.length,11)
const settings=read(core+'GoalSettings.java')
const targets=settings.match(/TARGETS = \{([^}]+)\}/)[1].split(',').map(Number)
assert.equal(targets.length,44)
// Keep save IDs stable. The book defines the order seen by players.
const categorySource=read(core+'client/BestiaryScreen.java').split('CATEGORIES =')[1].split('};')[0]
const categories=[...categorySource.matchAll(/\{([\d, ]+)\}/g)].map(([,row])=>row.split(',').map(Number))
assert.deepEqual(categories.flat().filter(id=>id<=43).sort((a,b)=>a-b),targets.slice(1).map((_,i)=>i+1))
const eventsSource=read(core+'WorldEvent.java')
const boosts=new Map()
for(const [,ids,values] of eventsSource.matchAll(/case ([A-Z, ]+) -> bonus\(mode, ([\d, ]+)\)/g)){
  for(const id of ids.split(', '))boosts.set(id,[...values.split(',').map(Number),0])
}
const powers=new Map([...eventsSource.matchAll(/case ([A-Z]+) -> "(\w+)";/g)].map(([,id,power])=>[id.toLowerCase(),power]))
const eventControls=Object.fromEntries([...read(core+'client/EventPages.java').matchAll(/case (\w+) -> "(\w+Controls)";/g)].map(([,key,control])=>[key.toLowerCase(),control]))
const threadKey=read(core+'client/ThreadGuide.java').match(/"key.hc5core.thread",GLFW.GLFW_KEY_(\w+)/)[1]
const settingsKey=read(core+'client/ConfigMenu.java').match(/"key\.hc5core\.event_settings",\s*KeyConflictContext\.IN_GAME,\s*InputConstants\.Type\.KEYSYM,\s*GLFW\.GLFW_KEY_(\w+)/)[1]
const events=[...eventsSource.matchAll(/^    ([A-Z]+)\(("[^)]*")\)/gm)].map(([,key,variants])=>{
  const id=key.toLowerCase()
  const needs=JSON.parse('['+variants+']')
  const day=id==='collapse'?50:Math.max(...needs.map(v=>unlock[v]))+(['storm','horizon'].includes(id)?3:0)
  assert.ok(day&&powers.has(id))
  for(const ext of ['mp4','webp'])media('wiki/media/powers/'+id+'.'+ext,'gameplay-'+id+'.'+ext)
  media(assets+'textures/gui/events/'+id+'.png','event-'+id+'.png')
  const blast=boosts.get(key)
  assert.equal(blast?.length,4)
  return {id,needs,day,blast}
}).sort((a,b)=>a.day-b.day)
assert.equal(events.length,8)
const eventGoals=new Map()
for(const [,name,id,kind] of read(core+'EventGoal.java').matchAll(/^    ([A-Z_]+)\((\d+),\s*(\w+),/gm)){
  const event=kind.toLowerCase()
  assert.ok(+id===57||events.some(e=>e.id===event),name)
  eventGoals.set(+id,+id===57?null:event)
  assert.ok(categories[id>=58?4:5].includes(+id),name)
  if(name.endsWith('_WIN'))events.find(e=>e.id===event).emblem=+id
}
// Public numbers follow the player journey. Persistent checkmarks and icons use save IDs.
const groupOrder=[0,1,2,3,5,4]
const order=groupOrder.flatMap(i=>categories[i])
assert.deepEqual(categories[3],monsters.map(m=>m.goal))
assert.ok(events.every(e=>e.emblem))
assert.deepEqual(categories[5],events.flatMap(e=>categories[5].filter(id=>eventGoals.get(id)===e.id)).concat(57))
assert.deepEqual([...order].sort((a,b)=>a-b),Array.from({length:60},(_,i)=>i+1).filter(id=>id!==51))
// Merging development tools can advance build.gradle before a CurseForge file exists.
const published=read('CHANGELOG.md').match(/^## (\d+\.\d+\.\d+) [^\r\n]+\r?\n\r?\n\d{4}-\d\d-\d\d [^\r\n]*\/hardcore-creepers\/files\/\d+/m)
assert.ok(published,'Expected a dated release with a CurseForge file in CHANGELOG.md')
const version=published[1]
// The currently published release and the development branch use different command names.
const commands=[
 [0,'perfil','hc5_profile','Abrí el menú de perfiles.','Open the profile menu.'],
 ...presets.map(p=>[0,'perfil '+p.id,'hc5_profile '+p.id,'Cambiá el perfil del mundo.','Change the world profile.']),
 [1,'estado','function hc5:estado','Consultá día, dificultad, conversiones y daño.','Check the day, difficulty, conversions and damage.'],
 [1,'estado detallado','function hc5:diagnostico','Actualizá los cálculos y consultá el progreso en ticks.','Recalculate difficulty and check progress in ticks.'],
 [1,'estado inspeccionar','function hc5:inspeccionar','Consultá el multiplicador del creeper más cercano en 128 bloques. 100 equivale a ×1.','Inspect the nearest creeper within 128 blocks. 100 means ×1.'],
 [2,'eventos','hc5_events status','Consultá el calendario y el encuentro actual.','Check the calendar and the active event.'],
 [2,'eventos detener','hc5_events stop','Cancelá el encuentro sin conceder victorias.','Cancel the event without awarding victories.'],
 [1,'aparicion activar','function hc5:activar','Reanudá la conversión natural de creepers.','Resume natural creeper conversion.'],
 [1,'aparicion desactivar','function hc5:desactivar','Pausá la conversión natural y el calendario. Esto cancela el evento en curso.','Pause natural conversions and scheduling. This cancels the current event.'],
 [1,'dano activar','function hc5:config/escalado_dano_on','Activá el aumento progresivo de daño.','Enable progressive damage scaling.'],
 [1,'dano desactivar','function hc5:config/escalado_dano_off','Conservá el daño base sin cambiar la progresión de vida, velocidad o mecha.','Keep base damage without changing health, speed or fuse progression.'],
 [1,'dificultad auto','function hc5:auto','Quitá la dificultad manual. Si desactivaste las conversiones, reactivalas por separado.','Clear manual difficulty. If you disabled conversions, turn them back on separately.']
].map(([group,path,previous,es,en])=>({group,current:'/hc5 '+path,previous:'/'+previous,es,en}))
for(const {previous} of commands) if(previous.startsWith('/function hc5:'))
 read('src/main/resources/data/hc5/function/'+previous.slice('/function hc5:'.length)+'.mcfunction')
const commandVersion=version==='3.1.0'?'previous':'current'
const spawnSource=read(core+'SpawnWeights.java')
const preferred=Object.fromEntries([...spawnSource.matchAll(/case "(\w+)" -> Set\.of\(([^)]+)\)/g)]
  .map(([,id,items])=>[id,JSON.parse('['+items+']')]))
assert.ok(monsters.every(m=>preferred[m.id]?.length))
const thunderDuration=JSON.parse(read('src/main/resources/data/hc5core/jukebox_song/despues_del_trueno.json')).length_in_seconds
const data={thunderDuration,monsters,groupOrder,distances,collapseDistances,collapseCurves,events,curve,debut,difficulty,presets,ribbons,version,commands,commandVersion,preferred}
for(const [lang,file] of [['es','es_ar'],['en','en_us']]){
  const loc=JSON.parse(read(assets+'lang/'+file+'.json'))
  const get=k=>{assert.ok(loc['hc5core.'+k],k);return loc['hc5core.'+k]}
  const entries={}
  for(const {id} of monsters) entries[id]=[get('variant.'+id),...['desc','skill','tip'].map(k=>get('book.'+k+'.'+id))]
  const phenomena=Object.fromEntries(events.map(({id})=>{
    const power=loc['enchantment.hc5core.'+powers.get(id)]
    assert.ok(power)
    const controls=get('book.event.'+eventControls[id]).replace('%%','%').replace('%s',threadKey)
    return [id,{name:get('events.'+id),power,controls,item:get('book.event.item.'+id),detail:get('book.event.detail.'+id)}]
  }))
  const goals=order.map((id,i)=>{
    const target=targets[id]??(id===57?events.length:1)
    const group=categories.findIndex(ids=>ids.includes(id))
    const position=i+1
    const event=eventGoals.get(id)
    if(group===4)return {id,group,position,event,hint:get('book.hint.'+id)}
    const [name,task,reward]=['name','task','reward'].map(k=>get('book.goal.'+id+'.'+k).replaceAll('%s',target))
    if(lang==='es')media(assets+'textures/item/goals/'+id+'.png','goal'+id+'.png')
    const template=get('book.goal.'+id+'.task')
    return {id,group,position,event,name,task,reward,target,template,
      normalOnly:id===16?get('book.normalStreak'):undefined}
  })
  assert.deepEqual(categories.map(ids=>ids.length),[7,11,11,11,6,13])
  for(const m of monsters)assert.equal(goals.find(g=>g.id===m.goal)?.group,3,m.id)
  const keyLabel=loc['key.hc5core.event_settings']
  const category=loc['key.categories.hc5core']
  assert.ok(keyLabel&&category)
  const controls=lang==='es'?'Opciones → Controles → Asignación de teclas':'Options → Controls → Key Binds'
  const shortcutPath=[controls,category,keyLabel].join(' → ')
  data[lang]={entries,goals,phenomena,settingsKey,shortcutPath}
}
data.images=images
data.revision=buildHash.update(JSON.stringify(data)).update(read('wiki/pages.mjs')).digest('hex').slice(0,12)
data.routes=publishPages(data,read('wiki/index.html'),out)
writeFileSync(out+'data.js','const guide = '+JSON.stringify(data,null,1)+';\n')
console.log('Wiki ES/EN · 11 variants · 8 phenomena · 53 public goals + 6 hints')
