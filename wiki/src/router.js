let stopLandscape=typeof initialValley==='function'?initialValley:null,firstVisit=true
const routeByPath=new Map(Object.entries(guide.routes).map(([key,r])=>[r.path,key]))
function navigate(path){
 if(!online){location.hash=path;return}
 if(location.pathname!==path)history.pushState(null,'',path)
 render()
}
function updateMetadata(route,slug,seo){
 document.title=route.title
 $('meta[name="description"]').content=route.description
 $('meta[property="og:title"]').content=route.title
 $('meta[property="og:description"]').content=route.description
 $('meta[property="og:locale"]').content=t('es_AR','en_US')
 if($('#wiki-schema'))$('#wiki-schema').textContent=seo.json
 const canonical=$('link[rel="canonical"]')
 if(!canonical)return
 const origin=new URL(canonical.href).origin
 canonical.href=origin+route.path
 $('meta[property="og:url"]').content=canonical.href
 for(const link of document.querySelectorAll('link[hreflang]')){
  link.href=origin+guide.routes[(link.hreflang==='en'?'en':'es')+'/'+slug].path
 }
}
function placeGuideLinks(seo){
 const main=$('main')
 main.querySelector('.crumbs')?.remove()
 main.querySelector('.guide-links')?.remove()
 if(seo.crumbs){
  const target=main.querySelector('.catalog,article')
  const banner=target.querySelector('.banner')
  if(banner)banner.insertAdjacentHTML('afterend',seo.crumbs)
  else target.insertAdjacentHTML('afterbegin',seo.crumbs)
 }
 main.insertAdjacentHTML('beforeend',seo.links)
}
function render(){
 const legacy=location.hash.slice(1)
 const keyFromPath=routeByPath.get(location.pathname.replace(/index\.html$/,''))
 const current=Object.hasOwn(guide.routes,legacy)?legacy:keyFromPath||'es/'
 const [language,page,id='']=current.split('/')
 const route=guide.routes[current]
 if(online&&legacy===current)history.replaceState(null,'',route.path)
 lang=language
 const mob=monsters.find(m=>m.id===id)
 const catalog=page==='bestiario'
 const key=(page==='mob'||catalog)?'':page
 ;({entries,goals}=guide[lang])
 const reuseCover=firstVisit&&!page&&!!$('#valley')&&document.documentElement.lang===lang
 document.documentElement.lang=lang
 const canonical=$('link[rel="canonical"]')
 const seo=wikiSeo(guide.routes,current,canonical?new URL(canonical.href).origin:'',!online)
 updateMetadata(route,current.slice(3),seo)
 const fromHome=!!$('#valley')
 navigation(key,page,id)
 const reuseCatalog=catalog&&fromHome&&$('main').lang===lang
 $('main').lang=lang
 $('main').dataset.page=page||'home'
 if(reuseCatalog){placeGuideLinks(seo);showCatalog();return}
 if(reuseCover){
  $('main article').outerHTML=catalogMarkup()
  $('.lead .button').href=href('libro')
 }else{
  stopLandscape?.()
  stopLandscape=null
  $('main').innerHTML=!page||catalog?hero(t,href('libro'),firstVisit?'enter':'return')+catalogMarkup()
   :page==='mob'?detail(mob):({libro:book,fenomenos:phenomenaPage,logros:achievements,config:settings,dias:calendar,instalar:install})[page]()
 }
 placeGuideLinks(seo)
 $('footer').innerHTML=`<div class="wrap">
 <div><a class="footer-brand" href="${href('')}">${img('bestiary')}Hardcore Creepers</a>
 <p>© 2026 · ${t('Creado por','Created by')} <a href="https://github.com/thiagosalaberryj-bit">@thiagosalaberryj-bit</a></p></div>
 <div class="actions">${link('instalar',t('Instalación','Installation'))}
 <a href="${site}">CurseForge ${icon('exit')}</a><a href="https://github.com/thiagosalaberryj-bit/hardcore-creepers">GitHub ${icon('exit')}</a></div></div>`
 $('.footer-brand').onclick=()=>{if(!page)window.scrollTo({top:0,behavior:motion.matches?'smooth':'instant'})}
 if(!page||catalog){
  setupCatalog()
  firstVisit=false
  stopLandscape??=animateValley($('#valley'))
  $('.explore').onclick=()=>navigate(href('bestiario'))
 }
 routeRecord()
 if(page==='dias')setupSpawnPreview(updateDay)
 if(page==='mob'){setupDossier();setupSpawnPreview(()=>updateDetail(mob));setupAccordions()}
 if(page==='logros')setupGoals()
 if(page==='config')setupSettings()
 if(page==='libro')setupBook()
 if(page==='instalar')setupInstall()
 if(page==='fenomenos')stopLandscape=setupPhenomena()
 else if($('.panorama'))stopLandscape=animateBanner($('.panorama'),page)
 if(catalog){showCatalog(false);return}
 window.scrollTo(0,0)
}
if(online){
 window.addEventListener('popstate',render)
 document.addEventListener('click',event=>{
  if(event.defaultPrevented||event.button!==0||event.ctrlKey||event.metaKey||event.altKey||event.shiftKey)return
  const a=event.target.closest('a[href]')
  if(!a||a.target||a.hasAttribute('download')||a.origin!==location.origin||!routeByPath.has(a.pathname))return
  event.preventDefault()
  navigate(a.pathname)
 })
}else window.addEventListener('hashchange',render)
render()
