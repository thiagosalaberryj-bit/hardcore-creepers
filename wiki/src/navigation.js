const compact=matchMedia('(max-width:1040px)')
function navigation(key,page,id){
 const header=$('header')
 const languageHref=href(page+(id?'/'+id:''),t('en','es'))
 // Keep the same controls during navigation so closing and focus survive a route change.
 if(header.dataset.language!==lang){
  header.dataset.language=lang
  header.innerHTML=headerMarkup(t,href,languageHref,key)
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
