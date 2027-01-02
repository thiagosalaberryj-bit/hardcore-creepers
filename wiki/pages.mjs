import {mkdirSync,writeFileSync,rmSync,readFileSync} from 'node:fs'
import phenomenaContent from './src/pages/phenomena.js'
import headerMarkup from './src/header.js'
import wikiSeo from './src/seo.js'
import hero from './src/cover/title.js'

const valley=readFileSync(new URL('./src/cover/valley.js',import.meta.url),'utf8')

const escape=value=>String(value).replaceAll('&','&amp;').replaceAll('<','&lt;').replaceAll('>','&gt;').replaceAll('"','&quot;')
const sections={
 '':[['Hardcore Creepers · Wiki oficial del mod para Minecraft','Instalá Hardcore Creepers en Minecraft Java 1.21.1 con NeoForge. Compará las 11 variantes, mirá sus explosiones y descubrí cómo sobrevivir a cada una.'],
     ['Hardcore Creepers · Official Minecraft Mod Wiki','Install Hardcore Creepers for Minecraft Java 1.21.1 with NeoForge. Compare all 11 creeper variants, watch their explosions and learn how to survive each one.']],
 bestiario:[['Bestiario','Compará las 11 variantes de Hardcore Creepers por vida, velocidad, potencia y tiempo de mecha. Mirá dónde aparecen y cómo esquivar sus ataques.'],
            ['Bestiary','Compare all 11 Hardcore Creepers variants by health, speed, power and fuse time. Watch each attack and learn where to find each creeper and how to dodge it.']],
 libro:[['Cómo fabricar el bestiario','Combiná un libro y una pólvora en dos casillas cualesquiera. Abrilo con clic derecho para consultar las fichas, el diario y los premios.'],
        ['How to craft the bestiary','Combine a book and one gunpowder in any two crafting slots. Right-click to check entries, journal and rewards.']],
 dias:[['Progresión y apariciones','Consultá el día de desbloqueo de cada variante y cómo influyen el perfil, el bioma, el clima y los fenómenos en la probabilidad de encontrarla.'],
       ['Progression and spawns','Find the unlock day for each variant and see how profile, biome, weather and events affect your chances of encountering it.']],
 fenomenos:[['Fenómenos','Conocé los ocho fenómenos de Hardcore Creepers, dónde encontrarlos y cómo sobrevivir. Consultá el equipo para cada poder y los requisitos de El colapso.'],
            ['Phenomena','Find all eight Hardcore Creepers events. Learn how to survive each one, which gear takes its enchantment and how to unlock The Collapse.']],
 logros:[['Logros y recompensas','Explorá los 59 logros, las pistas de los seis secretos y sus premios. Probá qué objetivos cambian al desactivar variantes o fenómenos.'],
         ['Achievements and rewards','Explore 59 achievements, rewards and clues for six secrets. Preview how disabling variants or events changes your goals.']],
 config:[['Ajustes y comandos','Ajustá el destello y el pitido del Flashbang desde el juego. Elegí la dificultad y definí qué variantes aparecen o rompen bloques.'],
         ['Settings and commands','Adjust Flashbang brightness and ringing in game. Choose a difficulty profile and control which creeper variants spawn or break blocks.']],
 instalar:[['Instalación y actualización','Instalá Hardcore Creepers para Minecraft Java 1.21.1 con NeoForge 21.1.265 y Java 21. Al actualizar, guardá una copia del mundo.'],
           ['Installation and upgrades','Install Hardcore Creepers for Minecraft Java 1.21.1 with NeoForge 21.1.265 and Java 21. Back up your world before updating.']]
}
const pageTitles={
 bestiario:['Bestiario de las 11 variantes','Bestiary of all 11 creeper variants'],
 dias:['Progresión y días de aparición','Progression and spawn days'],
 fenomenos:['Los ocho fenómenos y sus poderes','All eight phenomena and their powers'],
 logros:['Logros, recompensas y simulador','Achievements, rewards and simulator'],
 config:['Accesibilidad, ajustes y comandos','Accessibility, settings and commands'],
 instalar:['Instalación en Minecraft 1.21.1 con NeoForge','Install on Minecraft 1.21.1 with NeoForge']
}

export function publishPages(data,template,out){
 const {SITE_URL,VERCEL_PROJECT_PRODUCTION_URL,VERCEL_ENV}=process.env
 const origin=SITE_URL|| (VERCEL_PROJECT_PRODUCTION_URL?'https://'+VERCEL_PROJECT_PRODUCTION_URL:'')
 if(origin && (new URL(origin).origin!==origin||!origin.startsWith('https://')))throw Error('SITE_URL must be an HTTPS origin without a trailing slash')
 if(!origin&&VERCEL_ENV==='production')throw Error('Set SITE_URL to the public origin of the wiki')
 const preview=VERCEL_ENV==='preview'
 const routes={}
 for(const [index,language] of ['es','en'].entries()){
  const add=(page,name,description)=>{
   const path=page?`/${language}/${page}/`:language==='es'?'/':'/en/'
   const heading=page.startsWith('mob/')?name+(language==='es'?' · Bestiario':' · Bestiary'):pageTitles[page]?.[index]||name
   routes[language+'/'+page]={path,name,title:page?heading+' · Hardcore Creepers':name,description}
  }
  for(const [key,text] of Object.entries(sections))add(key,...text[index])
  for(const {id,day} of data.monsters){
   const [name,desc]=data[language].entries[id]
   add('mob/'+id,name,language==='es'?`${name} en Hardcore Creepers, desde el día ${day}. ${desc}`:`${name} in Hardcore Creepers, from day ${day}. ${desc}`)
  }
 }
 for(const [key,{name,title,path,description}] of Object.entries(routes)){
  const [language,page,id]=key.split('/')
  const other=language==='es'?'en':'es'
  const t=(es,en)=>language==='es'?es:en
  const pathFor=lang=>routes[lang+'/'+key.slice(3)].path
  const {crumbs,links,json}=wikiSeo(routes,key,origin)
  const meta=[
   `<title>${escape(title)}</title>`,
   `<meta name="description" content="${escape(description)}">`,
   `<meta property="og:title" content="${escape(title)}">`,
   `<meta property="og:description" content="${escape(description)}">`,
   '<meta property="og:type" content="website">',
   '<meta name="twitter:card" content="summary">',
   `<meta property="og:image" content="${origin?origin+'/':''}media/bestiary-512.png">`,
   `<meta property="og:locale" content="${t('es_AR','en_US')}">`
  ]
  if(preview)meta.push('<meta name="robots" content="noindex">')
  if(origin){
   meta.push(`<script id="wiki-schema" type="application/ld+json">${json}</script>`)
   if(!preview&&path==='/'&&origin==='https://hardcore-creepers-wiki.vercel.app'){
    meta.push('<meta name="google-site-verification" content="PkrhRhX9NAgsD6W6H4VH_5OxLen8B3JisHAhm2ddKo4">')
   }
   meta.push('<link rel="preload" href="Jersey10-Regular.ttf" as="font" type="font/ttf" crossorigin>')
   meta.push(`<link rel="canonical" href="${origin}${path}">`,`<meta property="og:url" content="${origin}${path}">`)
   for(const locale of ['es','en','x-default'])meta.push(`<link rel="alternate" hreflang="${locale}" href="${origin}${pathFor(locale==='en'?'en':'es')}">`)
  }
  const {entries,goals}=data[language]
  const link=slug=>`<a href="${routes[language+'/'+slug].path}">${escape(routes[language+'/'+slug].name)}</a>`
  let content=''
  if(id){
   const [, ,skill,tip]=entries[id]
   const mob=data.monsters.find(m=>m.id===id)
   const challenge=goals.find(g=>g.id===mob.goal)
   content=`<p>${t('Día','Day')} ${mob.day} · ${escape(skill)}</p><p>${escape(tip)}</p><video controls preload="none" poster="media/${id}.webp" src="media/${id}.mp4"></video><h2>${escape(challenge.name)}</h2><p>${escape(challenge.task)}</p><p>${escape(challenge.reward)}</p>`
  }else if(page==='fenomenos')content=phenomenaContent(data,language,t,slug=>routes[language+'/'+slug].path)
  else if(page==='logros'){
   content=goals.toSorted((a,b)=>a.position-b.position).map(g=>g.hint?`<p>${g.position} · ${escape(g.hint)}</p>`:`<h2>${g.position} · ${escape(g.name)}</h2><p>${escape(g.task)}</p>`).join('')
  }else if(page==='libro')content=`<p>${t('Derrotá tres veces a una variante para estudiarla y abrir su desafío. Si perdés el libro, conservás el progreso.','Defeat a variant three times to study it and unlock its challenge. Losing the book does not erase your progress.')}</p>`
  else if(page==='instalar')content=`<h2>Hardcore Creepers ${data.version} · ${t('El último presagio','The Last Omen')}</h2><p>${t('Hacé una copia del mundo e instalá el mismo JAR en cliente y servidor. El calendario de fenómenos viene activo. Si ya lo habías desactivado en tu mundo, seguirá apagado.','Back up your world and install the same JAR on client and server. Natural events are on by default. If you turned them off, they stay off.')}</p>`
  else if(page==='config')content=`<h2>${t('Accesibilidad desde el juego','Accessibility in game')}</h2><p>${t('Esc → Mods → Hardcore Creepers → Configurar → Imagen y sonido locales → Flashbang. Activá el destello oscuro o ajustá el volumen del pitido.','Esc → Mods → Hardcore Creepers → Config → Local visuals and audio → Flashbang. Enable the dark overlay or adjust the ringing volume.')}</p><p>${t('Desde la 3.2.0, abrí los ajustes de fenómenos con','From 3.2.0, open event settings with')} <kbd>${escape(data[language].settingsKey)}</kbd>. ${t('Podés cambiar la tecla en','Rebind it under')} ${escape(data[language].shortcutPath)}.</p><h2>${t('Comandos','Commands')}</h2><ul>`+data.commands.map(c=>`<li><code>${escape(c[data.commandVersion])}</code> · ${escape(c[language])}</li>`).join('')+'</ul>'
  else if(page==='dias')content='<ol>'+data.monsters.toSorted((a,b)=>a.day-b.day).map(m=>`<li>${t('Día','Day')} ${m.day} · ${link('mob/'+m.id)}</li>`).join('')+'</ol>'
  else if(!page)content=''
  else content=data.monsters.map(m=>`<h2>${link('mob/'+m.id)}</h2><p>${t('Día','Day')} ${m.day} · ${escape(entries[m.id][1])}</p>`).join('')
  const heading=page?`<h1>${escape(name)}</h1>`:''
  const article=`<article class="wrap article">${crumbs}${heading}${content}</article>${links}`
  // Paint the valley before the deferred catalog scripts arrive. Keep the
  // static guide below the fold for readers without JavaScript.
  const intro=page?'':hero(t,routes[language+'/libro'].path,'enter')+
   `<script>const initialValley=animateValley(document.getElementById('valley'))</script>`
  const header=headerMarkup(t,slug=>routes[language+'/'+slug].path,pathFor(other),
   page==='bestiario'||page==='mob'?'':page)
  const depth=path.split('/').filter(Boolean).length
  const html=template.replace('{{language}}',language).replace('{{base}}','../'.repeat(depth)||'index.html')
   .replace('{{metadata}}',()=>meta.join('\n')).replace('{{header}}',()=>header)
   .replace('{{landscape}}',()=>page?'<script defer src="valley.js?v={{revision}}"></script>':`<script>${valley}</script>`)
   .replaceAll('{{revision}}',data.revision)
   .replace('{{article}}',()=>intro+article)
  const dir=out+path.slice(1)
  mkdirSync(dir,{recursive:true})
  writeFileSync(dir+'index.html',html)
 }
 const sitemap=origin&&!preview
 writeFileSync(out+'robots.txt',`User-agent: *\nAllow: /\n`+(sitemap?`Sitemap: ${origin}/sitemap.xml\n`:''))
 if(sitemap){
  const urls=Object.values(routes).map(({path})=>`  <url><loc>${origin}${path}</loc></url>`)
  writeFileSync(out+'sitemap.xml',`<?xml version="1.0" encoding="UTF-8"?>\n<urlset xmlns="http://www.sitemaps.org/schemas/sitemap/0.9">\n${urls.join('\n')}\n</urlset>\n`)
 }else rmSync(out+'sitemap.xml',{force:true})
 return routes
}
