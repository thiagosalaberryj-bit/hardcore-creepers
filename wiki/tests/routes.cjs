// Run after node wiki/build.mjs. Serve a simulated deployment through Playwright.
const assert=require('node:assert/strict')
const {readFileSync,existsSync,mkdtempSync,readdirSync}=require('node:fs')
const {dirname,resolve}=require('node:path')
const {chromium}=require('playwright')
const read=file=>readFileSync(file,'utf8')
const guide=JSON.parse(read('build/wiki/data.js').slice('const guide = '.length).trim().slice(0,-1))
const origin='https://wiki.example.org'
const out=mkdtempSync('build/test-pages-')+'/'
// Resolve public links against the local release, including media linked from CurseForge.
function checkGuides(paths){
 const raw='https://raw.githubusercontent.com/thiagosalaberryj-bit/hardcore-creepers/main/'
 const guides=dir=>readdirSync(dir).filter(name=>name.endsWith('.md')).map(name=>resolve(dir,name))
 const anchors=new Map()
 for(const file of [...guides('.'),...guides('docs'),'wiki/README.md']){
  const prose=read(file).replace(/^(~~~|```)[^\n]*\n[\s\S]*?^\1\s*$/gm,'')
  for(const [,url,anchor] of prose.matchAll(/(?:href="|src="|\]\()([^"\s)#]+)(?:#([^"\s)]+))?/g)){
   if(url.startsWith('https://hardcore-creepers-wiki.vercel.app/')){
    const pathname=new URL(url).pathname
    assert.ok(paths.has(pathname)||existsSync('build/wiki'+pathname),file+' → '+url)
   }else if(url.startsWith(raw))assert.ok(existsSync(url.slice(raw.length)),file+' → '+url)
   else if(!url.includes('://')){
    const target=resolve(dirname(file),decodeURIComponent(url))
    assert.ok(existsSync(target),file+' → '+url)
    if(anchor&&target.endsWith('.md')){
     if(!anchors.has(target))anchors.set(target,new Set([...read(target).matchAll(/^#+ (.+)$/gm)]
      .map(([,title])=>title.trim().toLowerCase().replace(/[^\p{L}\p{N} _-]/gu,'').replaceAll(' ','-'))))
     assert.ok(anchors.get(target).has(decodeURIComponent(anchor)),file+' → '+url+'#'+anchor)
    }
   }
  }
 }
}
async function checkDownloadBadges(){
 const {default:badge}=await import('../../api/github-downloads.mjs')
 const endpoint='https://hardcore-creepers-wiki.vercel.app/api/github-downloads/'
 for(const file of ['README.md','README.en.md']){
  const badges=[...read(file).matchAll(/src="(https:\/\/img\.shields\.io\/[^"]+)"/g)]
   .map(([,url])=>new URL(url.replaceAll('&amp;','&')))
  assert.ok(badges.some(b=>b.pathname==='/endpoint'&&b.searchParams.get('url')===endpoint))
  assert.ok(badges.some(b=>b.pathname==='/curseforge/dt/1864734'))
 }
 const {mock}=require('node:test')
 const request=mock.method(globalThis,'fetch',async url=>{
  const page=new URL(url).searchParams.get('page')
  if(page==='1')return Response.json([{assets:[
   {name:'hardcore-creepers-3.0.2.jar',download_count:4},
   {name:'SHA256SUMS.txt',download_count:11}
  ]}],{headers:{link:'<https://api.github.com/example?page=2>; rel="next"'}})
  assert.equal(page,'2')
  return Response.json([{assets:[{name:'hardcore-creepers-3.0.1.jar',download_count:7}]}])
 })
 try{
  const result=await (await badge.fetch()).json()
  assert.equal(result.schemaVersion,1)
  assert.equal(result.message,'11')
  assert.equal(request.mock.callCount(),2)
 }finally{request.mock.restore()}
}
async function test(){
 await checkDownloadBadges()
 const {publishPages}=await import('../pages.mjs')
 const template=read('wiki/index.html')
 delete process.env.SITE_URL
 process.env.VERCEL_PROJECT_PRODUCTION_URL=new URL(origin).host
 process.env.VERCEL_ENV='preview'
 publishPages(guide,template,out)
 assert.match(read(out+'index.html'),/content="noindex"/)
 assert.ok(!existsSync(out+'sitemap.xml'))
 process.env.VERCEL_ENV='production'
 const routes=publishPages(guide,template,out)
 const {redirects}=JSON.parse(read('vercel.json'))
 assert.equal(redirects.find(rule=>rule.source==='/es/')?.destination,routes['es/'].path)
 assert.equal(Object.keys(routes).length,38)
 const sitemap=read(out+'sitemap.xml')
 assert.ok(read(out+'robots.txt').includes(origin+'/sitemap.xml'))
 assert.equal(new Set(Object.values(routes).map(r=>r.title)).size,38)
 assert.equal(new Set(Object.values(routes).map(r=>r.description)).size,38)
 const logo=readFileSync('build/wiki/media/bestiary-512.png')
 assert.deepEqual(logo,readFileSync('build/wiki/media/logo.png'))
 for(const file of ['README.md','README.en.md'])assert.ok(read(file).includes('src="assets/bestiary-512.png"'))
 assert.deepEqual([logo.readUInt32BE(16),logo.readUInt32BE(20)],[512,512])
 const paths=new Set(Object.values(routes).map(r=>r.path))
 checkGuides(paths)
 for(const [key,{path,title}] of Object.entries(routes)){
  const html=read(out+path.slice(1)+'index.html')
  assert.ok(html.includes('rel="icon" href="media/bestiary-512.png" type="image/png" sizes="512x512"'))
  assert.ok(html.includes('rel="apple-touch-icon" href="media/bestiary-512.png"'))
  assert.ok(html.includes('property="og:image" content="'+origin+'/media/bestiary-512.png"'))
  assert.ok(html.includes('property="og:site_name" content="Hardcore Creepers"'))
  const graph=JSON.parse(html.match(/<script id="wiki-schema" type="application\/ld\+json">(.*?)<\/script>/)[1])['@graph']
  const site=graph.find(v=>v['@type']==='WebSite'),web=graph.find(v=>v['@type']==='WebPage')
  assert.equal(!!site,path==='/')
  if(site)assert.deepEqual([site.url,site.name],[origin+'/','Hardcore Creepers'])
  assert.equal(web.url,origin+path)
  assert.equal(web.inLanguage,key.slice(0,2))
  assert.equal(web.description,routes[key].description)
  const crumbs=graph.find(v=>v['@type']==='BreadcrumbList')
  assert.equal(!!crumbs,!!key.slice(3))
  if(crumbs){
   const elements=crumbs.itemListElement
   assert.equal(elements.length,key.includes('/mob/')?3:2)
   assert.equal(elements.at(-1).item,web.url)
   assert.equal(elements[0].item,origin+routes[key.slice(0,3)].path)
   assert.ok(elements.every((v,i)=>v.position===i+1&&paths.has(new URL(v.item).pathname)))
   assert.ok(html.includes('class="crumbs"'))
   if(key.endsWith('/fenomenos'))assert.equal((html.match(/data-encounter=/g)||[]).length,8)
   if(key.endsWith('/instalar'))assert.match(html,key.startsWith('es/')?/El último presagio/:/The Last Omen/)
  }
  const links=html.match(/<section class="wrap guide-links">(.*?)<\/section>/)?.[1]||''
  const targets=[...links.matchAll(/href="([^"]+)"/g)].map(m=>m[1])
  if(!key.slice(3)||key.endsWith('/bestiario'))assert.equal(links,'')
  else assert.ok(targets.length>=2)
  assert.ok(targets.every(p=>p.startsWith('/'+key.slice(0,2)+'/')&&paths.has(p)&&p!==path))
  assert.ok(sitemap.includes('<loc>'+origin+path+'</loc>'))
  assert.ok(html.includes('<title>'+title+'</title>'))
  assert.ok(html.includes('rel="canonical" href="'+origin+path+'"'))
  assert.ok(html.includes('lang="'+key.slice(0,2)+'"'))
  assert.ok(/<h1[ >]/.test(html)&&!html.includes('noindex'))
  for(const lang of ['es','en']){
   assert.ok(html.includes('hreflang="'+lang+'" href="'+origin+routes[lang+key.slice(2)].path+'"'))
  }
 }
 const browser=await chromium.launch({channel:process.env.WIKI_BROWSER||'chrome'})
 try{
  const page=await browser.newPage({reducedMotion:'reduce'})
  page.setDefaultTimeout(5000)
  const errors=[]
  page.on('pageerror',e=>errors.push(e.message))
  await page.route('**/*',r=>{
   const url=new URL(r.request().url())
   const file=url.pathname.endsWith('/')?out+url.pathname.slice(1)+'index.html':'build/wiki'+url.pathname
   if(url.origin!==origin||!existsSync(file)){errors.push(url.href);return r.abort()}
   return r.fulfill({path:file})
  })
  for(const prefix of ['/','/en/']){
   let resume
   const waiting=new Promise(resolve=>{resume=resolve})
   await page.route('**/data.js*',async r=>{await waiting;await r.fallback()})
   const loaded=page.goto(origin+prefix,{waitUntil:'load'})
   await page.locator('#valley').waitFor()
   await page.waitForFunction(()=>document.querySelector('#valley').getContext('2d').getImageData(0,0,1,1).data[3]===255)
   const hero=await page.locator('.hero').elementHandle()
   assert.equal(await page.locator('.glyph').count(),16)
   assert.equal(await page.locator('.lead .button').innerText(),prefix==='/'?'Cómo empezar':'Getting started')
   assert.ok((await page.locator('main article').boundingBox()).y>=page.viewportSize().height)
   resume()
   await loaded
   // The favicon must reproduce the transparent item sprite, including its silhouette.
   assert.equal(await page.evaluate(async()=>{
    const icon=new Image(),sprite=document.querySelector('.brand img')
    icon.src=document.querySelector('link[rel="icon"]').href
    await Promise.all([icon.decode(),sprite.decode()])
    const canvas=document.createElement('canvas')
    canvas.width=canvas.height=512
    const ctx=canvas.getContext('2d')
    ctx.imageSmoothingEnabled=false
    ctx.drawImage(sprite,0,0,512,512)
    const expected=ctx.getImageData(0,0,512,512).data
    ctx.clearRect(0,0,512,512)
    ctx.drawImage(icon,0,0)
    const actual=ctx.getImageData(0,0,512,512).data
    return actual[3]===0 && actual.every((value,i)=>value===expected[i])
   }),true,'Transparent bestiary icon')
   assert.ok(await hero.evaluate(el=>el.isConnected))
   assert.equal(await page.locator('.card').count(),11)
   await page.unroute('**/data.js*')
  }
  await page.goto(origin+'/#es/mob/tempestad')
  await page.waitForURL(origin+'/es/mob/tempestad/')
  await page.locator('.lang').click()
  await page.waitForURL(origin+'/en/mob/tempestad/')
  const schema=()=>page.locator('#wiki-schema').evaluate(el=>JSON.parse(el.textContent)['@graph'])
  assert.deepEqual(await page.locator('.crumbs li').allTextContents(),['Home','Bestiary','Tempest'])
  assert.equal((await schema()).find(v=>v['@type']==='BreadcrumbList').itemListElement[2].item,page.url())
  assert.equal(await page.locator('meta[property="og:locale"]').getAttribute('content'),'en_US')
  assert.equal(await page.locator('h1').innerText(),'Tempest')
  await page.reload()
  assert.equal(await page.locator('h1').innerText(),'Tempest')
  await page.locator('nav a[href="/en/libro/"]').click()
  await page.locator('audio').evaluate(el=>{el.muted=true;return el.play()})
  const audio=await page.locator('audio').elementHandle()
  await page.locator('nav a[href="/en/logros/"]').click()
  assert.ok(await audio.evaluate(el=>el.isConnected&&!el.paused))
  await page.goBack()
  assert.equal(await page.locator('link[rel="canonical"]').getAttribute('href'),origin+'/en/libro/')
  await page.goForward()
  assert.equal(await page.locator('.goal').count(),59)
  await page.locator('nav a[href="/en/fenomenos/"]').click()
  await page.reload()
  assert.equal(await page.locator('.encounter').count(),8)
  await page.locator('.lang').click()
  await page.waitForURL(origin+'/es/fenomenos/')
  assert.equal(await page.locator('h1').innerText(),'Fenómenos')
  await page.locator('.lang').click()
  await page.waitForURL(origin+'/en/fenomenos/')
  await page.locator('.brand').click()
  assert.equal(await page.locator('.crumbs').count(),0)
  assert.equal(await page.locator('.guide-links a').count(),0)
  await page.locator('.explore').click()
  await page.waitForURL(origin+'/en/bestiario/')
  assert.deepEqual(await page.locator('.crumbs li').allTextContents(),['Home','Bestiary'])
  assert.equal(await page.locator('.guide-links').count(),0)
  await page.locator('.card').first().click()
  await page.waitForURL(origin+'/en/mob/normal/')
  assert.deepEqual(errors,[])
  console.log('38 static pages, production sitemap, preview, legacy links, deep links, history and audio OK')
 }finally{await browser.close()}
}
test().catch(error=>{console.error(error);process.exitCode=1})
