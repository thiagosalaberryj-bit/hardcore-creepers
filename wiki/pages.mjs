import {mkdirSync,writeFileSync,rmSync,readFileSync} from 'node:fs'
import headerMarkup from './src/header.js'
import hero from './src/cover/title.js'

const valley=readFileSync(new URL('./src/cover/valley.js',import.meta.url),'utf8')

const escape=value=>String(value).replaceAll('&','&amp;').replaceAll('<','&lt;').replaceAll('>','&gt;').replaceAll('"','&quot;')
const sections={
 '':[['Hardcore Creepers · Wiki en español','Guía de supervivencia para Minecraft 1.21.1 con NeoForge. Conocé las once variantes, fabricá el bestiario y preparate para cada explosión.'],
     ['Hardcore Creepers · English Wiki','Survival guide for Minecraft 1.21.1 with NeoForge. Learn the eleven creeper variants, craft the bestiary and prepare for each explosion.']],
 bestiario:[['Bestiario','Compará a los once creepers por vida, velocidad, potencia y mecha. Cada ficha incluye un video, hábitats y consejos.'],
            ['Bestiary','Compare all eleven creepers by health, speed, power and fuse. Each entry includes a video, habitats and survival tips.']],
 libro:[['Cómo fabricar el bestiario','Combiná un libro y una pólvora en dos casillas cualesquiera. Abrilo con clic derecho para consultar las fichas, el diario y los premios.'],
        ['How to craft the bestiary','Combine a book and one gunpowder in any two crafting slots. Right-click to check entries, journal and rewards.']],
 dias:[['Progresión y apariciones','Consultá el día de desbloqueo de cada variante y cómo influyen el perfil, el bioma y el clima en la probabilidad de encontrarla.'],
       ['Progression and spawns','Find the unlock day for each variant and see how profile, biome and weather affect your chances of encountering it.']],
 logros:[['Logros y recompensas','Consultá los 43 logros y las pistas de los tres secretos. Abrí el marcador dorado del libro para cobrar tus premios.'],
         ['Achievements and rewards','Browse 43 achievements and hints for three secrets. Open the gold bookmark in the book to claim rewards.']],
 config:[['Ajustes y comandos','Usá /hc5_profile para elegir Vanilla, Avanzado, Hardcore o Personalizado. Ajustá la dificultad, las apariciones y las recompensas de tu mundo.'],
         ['Settings and commands','Use /hc5_profile to select Vanilla, Advanced, Hardcore or Custom. Set difficulty, spawns and rewards for your world.']],
 instalar:[['Instalación y actualización','Instalá Hardcore Creepers para Minecraft Java 1.21.1 con NeoForge 21.1.265 y Java 21. Al actualizar, guardá una copia del mundo.'],
           ['Installation and upgrades','Install Hardcore Creepers for Minecraft Java 1.21.1 with NeoForge 21.1.265 and Java 21. Back up your world before updating.']]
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
   const heading=page.startsWith('mob/')?name+(language==='es'?' · Bestiario':' · Bestiary'):name
   routes[language+'/'+page]={path,name,title:page?heading+' · Hardcore Creepers':name,description}
  }
  for(const [key,text] of Object.entries(sections))add(key,...text[index])
  for(const [id,[name,desc]] of Object.entries(data[language].entries))add('mob/'+id,name,desc)
 }
 for(const [key,{name,title,path,description}] of Object.entries(routes)){
  const [language,page,id]=key.split('/')
  const other=language==='es'?'en':'es'
  const t=(es,en)=>language==='es'?es:en
  const pathFor=lang=>routes[lang+'/'+key.slice(3)].path
  const meta=[
   `<title>${escape(title)}</title>`,
   `<meta name="description" content="${escape(description)}">`,
   `<meta property="og:title" content="${escape(title)}">`,
   `<meta property="og:description" content="${escape(description)}">`,
   '<meta property="og:type" content="website">',
   '<meta name="twitter:card" content="summary">',
   `<meta property="og:image" content="${origin}/media/logo.png">`
  ]
  if(preview)meta.push('<meta name="robots" content="noindex">')
  if(origin){
   if(!preview&&path==='/'&&origin==='https://hardcore-creepers-wiki.vercel.app'){
    meta.push('<meta name="google-site-verification" content="PkrhRhX9NAgsD6W6H4VH_5OxLen8B3JisHAhm2ddKo4">')
   }
   meta.push('<link rel="preload" href="Jersey10-Regular.ttf" as="font" type="font/ttf" crossorigin>')
   meta.push(`<link rel="canonical" href="${origin}${path}">`,`<meta property="og:url" content="${origin}${path}">`)
   for(const locale of ['es','en','x-default'])meta.push(`<link rel="alternate" hreflang="${locale}" href="${origin}${pathFor(locale==='en'?'en':'es')}">`)
  }
  const {entries,goals}=data[language]
  const link=slug=>`<a href="${routes[language+'/'+slug].path}">${escape(routes[language+'/'+slug].name)}</a>`
  const links=Object.keys(sections).map(link).join(' · ')
  let content=''
  if(id){
   const [, ,skill,tip]=entries[id]
   const mob=data.monsters.find(m=>m.id===id)
   content=`<p>${t('Día','Day')} ${mob.day} · ${escape(skill)}</p><p>${escape(tip)}</p><video controls preload="none" poster="media/${id}.webp" src="media/${id}.mp4"></video>`
  }else if(page==='logros'){
   content=goals.toSorted((a,b)=>a.position-b.position).map(g=>g.hint?`<p>${escape(g.hint)}</p>`:`<h2>${escape(g.name)}</h2><p>${escape(g.task)}</p>`).join('')
  }else if(page==='libro')content=`<p>${t('Derrotá tres veces a una variante para estudiarla y abrir su desafío. Si perdés el libro, conservás el progreso.','Defeat a variant three times to study it and unlock its challenge. Losing the book does not erase your progress.')}</p>`
  else if(page==='instalar')content=`<p>Hardcore Creepers ${data.version} · ${t('Hacé una copia del mundo e instalá el mismo JAR en cliente y servidor. Conservá tus archivos TOML de la 2.0.0 o 2.0.1.','Back up your world and install the same JAR on client and server. Keep your TOML files from 2.0.0 or 2.0.1.')}</p>`
  else if(page==='config')content='<ul>'+data.functions.map(f=>`<li><code>/function hc5:${escape(f)}</code></li>`).join('')+'</ul>'
  else content=data.monsters.map(m=>`<h2>${link('mob/'+m.id)}</h2><p>${t('Día','Day')} ${m.day} · ${escape(entries[m.id][1])}</p>`).join('')
  const heading=page?`<h1>${escape(name)}</h1>`:''
  const article=`<article class="wrap article"><a href="${pathFor(other)}" hreflang="${other}">${t('English','Español')}</a>${heading}<p>${escape(description)}</p><p>${links}</p>${content}</article>`
  // Paint the valley before the deferred catalog scripts arrive. Keep the
  // static guide below the fold for readers without JavaScript.
  const intro=page?'':hero(t,routes[language+'/libro'].path,'enter')+
   `<script>const initialValley=animateValley(document.getElementById('valley'))</script>`
  const header=headerMarkup(t,slug=>routes[language+'/'+slug].path,pathFor(other),
   page==='bestiario'||page==='mob'?'':page)
  const depth=path.split('/').filter(Boolean).length
  const html=template.replace('{{language}}',language).replace('{{base}}','../'.repeat(depth)||'index.html')
   .replace('{{metadata}}',()=>meta.join('\n')).replace('{{header}}',()=>header)
   .replace('{{landscape}}',()=>page?'<script defer src="valley.js"></script>':`<script>${valley}</script>`)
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
