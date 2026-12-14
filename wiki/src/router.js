let stopLandscape,firstVisit=true
function render(){
 let [,page='',id='']=location.hash.slice(1).split('/')
 lang=location.hash.startsWith('#en/')?'en':'es'
 const pages={'':t('Bestiario','Bestiary'),libro:t('El libro','The book'),dias:t('Progresión','Progression'),logros:t('Logros','Achievements'),config:t('Ajustes','Settings'),instalar:t('Instalación','Install')}
 const mob=monsters.find(m=>m.id===id)
 const catalog=page==='bestiario'
 if(page!=='mob'||!mob){id='';if(!catalog&&!Object.hasOwn(pages,page))page=''}
 const key=(page==='mob'||catalog)?'':page
 ;({entries,goals}=guide[lang])
 document.documentElement.lang=lang
 document.title=(id?entries[id][0]:pages[key])+' · Hardcore Creepers Wiki'
 const fromHome=!!$('#valley')
 navigation(pages,key,page,id)
 if(catalog&&fromHome&&$('main').lang===lang){showCatalog();return}
 $('main').lang=lang
 $('main').dataset.page=page||'home'
 stopLandscape?.()
 stopLandscape=null
 $('main').innerHTML=page==='mob'?detail(mob):({'':home,bestiario:home,libro:book,logros:achievements,config:settings,dias:calendar,instalar:install})[page]()
 $('footer').innerHTML=`<div class="wrap">
 <div><a class="footer-brand" href="${href('')}">${img('bestiary')}Hardcore Creepers</a>
 <p>© 2026 · ${t('Creado por','Created by')} <a href="https://github.com/thiagosalaberryj-bit">@thiagosalaberryj-bit</a></p></div>
 <div class="actions">${link('instalar',t('Instalación','Installation'))}
 <a href="${site}">CurseForge ${icon('exit')}</a><a href="https://github.com/thiagosalaberryj-bit/hardcore-creepers">GitHub ${icon('exit')}</a></div></div>`
 $('.footer-brand').onclick=()=>{if(!page)window.scrollTo({top:0,behavior:motion.matches?'smooth':'instant'})}
 if(!page||catalog){
  setupCatalog()
  $('.lead').classList.add(firstVisit?'enter':'return')
  firstVisit=false
  stopLandscape=animateValley($('#valley'))
  $('.explore').onclick=()=>{if(location.hash===href('bestiario'))showCatalog();else location.hash=href('bestiario')}
 }
 routeRecord()
 if(page==='dias')setupSpawnPreview(updateDay)
 if(page==='mob'){setupSpawnPreview(()=>updateDetail(mob));setupAccordions()}
 if(page==='logros')setupGoals()
 if(page==='config')setupProfiles()
 if(page==='libro')setupBook()
 if(page==='instalar')setupInstall()
 if($('.panorama')){
  const canvas=$('.panorama')
  paintBanner(canvas,page)
 }
 if(catalog){showCatalog(false);return}
 window.scrollTo(0,0)
}
window.addEventListener('hashchange',render)
render()
