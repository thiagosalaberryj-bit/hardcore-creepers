const compact=matchMedia('(max-width:1040px)')
function navigation(pages,key,page,id){
 const header=$('header')
 const languageHref=`#${t('en','es')}/${page}${id?'/'+id:''}`
 // Keep the same controls during navigation so closing and focus survive a route change.
 if(header.dataset.language!==lang){
  header.dataset.language=lang
  const links=Object.entries(pages).map(([k,n])=>link(k||"bestiario",n)).join('')
  const external=`<a class="external" href="${site}">CurseForge ${icon('exit')}</a>`
  const langLink=`<a class="lang" href="${languageHref}" aria-label="${t('Read in English','Leer en español')}">${icon('globe')}${t('EN','ES')}</a>`
  header.innerHTML=`<div class="shade" aria-hidden="true"></div><div class="wrap">
 ${link('',img('bestiary')+'HC Wiki','brand')}
 <div class="tools">${langLink}
 <button id="toggle" aria-controls="sections" aria-label="${t('Menú','Menu')}" aria-expanded="false"><span></span></button></div>
 <nav id="sections" aria-label="${t('Secciones','Sections')}">${links}${external}</nav></div>`
 }
 $('.lang').href=languageHref
 const toggle=$('#toggle'),menu=$('#sections')
 const active=menu.querySelector(`a[href="${href(key||'bestiario')}"]`)
 for(const item of menu.querySelectorAll('a')){
  item.classList.toggle('active',item===active)
  if(item===active)item.setAttribute('aria-current','page')
  else item.removeAttribute('aria-current')
 }
 const open=()=>toggle.getAttribute('aria-expanded')==='true'
 function setOpen(value){
  toggle.setAttribute('aria-expanded',String(value))
  header.classList.toggle('menu-open',value)
  menu.inert=compact.matches&&!value
  if(value)menu.scrollTop=0
  else if(compact.matches&&menu.contains(document.activeElement))toggle.focus({preventScroll:true})
 }
 setOpen(false)
 compact.onchange=()=>{
  header.classList.remove('menu-motion')
  setOpen(false)
 }
 $('.shade').onclick=()=>setOpen(false)
 toggle.onclick=()=>{
  header.classList.add('menu-motion')
  setOpen(!open())
 }
 menu.querySelector('a').onclick=page==='bestiario'?e=>{e.preventDefault();setOpen(false);showCatalog()}:null
 menu.onclick=()=>setOpen(false)
 $('.brand').onclick=()=>{setOpen(false);if(!page)window.scrollTo({top:0,behavior:motion.matches?'smooth':'instant'})}
 document.onkeydown=e=>{
  if(e.key==='Escape'&&open()){
   setOpen(false)
   toggle.focus()
  }
 }
 document.onclick=e=>{if(open()&&!e.target.closest('header'))setOpen(false)}
 header.onfocusout=e=>{if(e.relatedTarget&&!e.currentTarget.contains(e.relatedTarget))setOpen(false)}
}
