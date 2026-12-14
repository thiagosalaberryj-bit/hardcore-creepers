const $=s=>document.querySelector(s)
const {monsters,curve}=guide
let lang,entries,goals
const t=(es,en)=>lang==='es'?es:en
const day=n=>`${t('Día','Day')} ${n}`
const number=n=>n.toLocaleString(lang==='es'?'es-AR':'en-US',{maximumFractionDigits:4})
const site='https://www.curseforge.com/minecraft/mc-mods/hardcore-creepers'
const online=location.protocol==='https:'||location.protocol==='http:'
if(online)document.querySelector('base').href='/'
const href=(page,language=lang)=>online?guide.routes[language+'/'+page].path:`#${language}/${page}`
const img=(id,alt='',cls='pixel')=>`<img class="${cls}" src="media/${id}.png" alt="${alt}">`
const icon=name=>`<svg aria-hidden="true" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="${{
 globe:'M22 12A10 10 0 1 1 2 12a10 10 0 0 1 20 0M2 12h20M12 2Q3 12 12 22Q21 12 12 2',arrow:'M4 12h16m-7-7 7 7-7 7',exit:'M5 19 19 5M6 5h13v13',search:'M17 10a7 7 0 1 1-14 0 7 7 0 1 1 14 0m-2 5 6 6',
 back:'M20 12H4m7 7-7-7 7-7',book:'M12 6Q7 3 2 5v14q5-2 10 1 5-3 10-1V5q-5-2-10 1v14',
 lock:'M4 10h16v11H4zM7 10V7a5 5 0 0 1 10 0v3m-5 4v4',sun:'M16 12a4 4 0 1 1-8 0 4 4 0 1 1 8 0M12 1v4m0 14v4M1 12h4m14 0h4M4 4l3 3m10 10 3 3M4 20l3-3M17 7l3-3',
 pin:'M19 10c0 5-7 12-7 12S5 15 5 10a7 7 0 0 1 14 0M14 10a2 2 0 1 1-4 0 2 2 0 1 1 4 0'
}[name]}"/></svg>`
const link=(page,text,cls='')=>`<a class="${cls}" href="${href(page)}">${text}</a>`
function title(name,copy,art='bestiary'){
 return `<section class="intro">
 <div class="banner"><canvas class="panorama" aria-hidden="true"></canvas>
 <div class="banner-text">${img(art)}<h1>${name}</h1></div></div>
 <p>${copy}</p></section>`
}
const search=label=>`<div class="search">${icon('search')}<input type="search" placeholder="${label}" aria-label="${label}" maxlength="80" autocomplete="off"><button class="clear-query" type="button" aria-label="${t('Borrar búsqueda','Clear search')}"><svg aria-hidden="true" viewBox="0 0 16 16"><path stroke="currentColor" stroke-width="3" d="M3 3l10 10M3 13L13 3"/></svg></button></div>`
document.addEventListener('click',event=>{
 const button=event.target.closest('.clear-query')
 if(!button)return
 const input=button.previousElementSibling
 input.value=''
 input.dispatchEvent(new Event('input',{bubbles:true}))
 input.focus({preventScroll:true})
})
const norm=s=>s.normalize('NFD').replace(/[\u0300-\u036f]/g,'').toLowerCase()
const motion=matchMedia('(prefers-reduced-motion: no-preference)')
const nothing=()=>`<p role="status">${t('Sin resultados. Probá con otra palabra.','No results. Try another word.')}</p>`
// Save only the IDs checked by this reader. Private or local-file contexts
// may deny storage, in which case the checklist still works for this visit.
function checklist(key){
 const storageKey='hc-wiki-v2.'+key
 let ids=new Set(),saved=false
 try{
  ids=new Set(JSON.parse(localStorage.getItem(storageKey)||'[]'))
  localStorage.setItem(storageKey,JSON.stringify([...ids]))
  saved=true
 }catch{}
 return {
  has:id=>ids.has(id),
  count:items=>items.filter(id=>ids.has(id)).length,
  note:()=>saved?t('Guardado en este navegador','Saved in this browser'):t('Solo durante esta visita','This visit only'),
  set(id,value){
   if(value)ids.add(id)
   else ids.delete(id)
   try{localStorage.setItem(storageKey,JSON.stringify([...ids]))}catch{saved=false}
  }
 }
}
const progressView=(count,total,caption,note)=>`<div class="row"><strong>${caption}</strong><span>${count} / ${total}</span></div>
 <progress value="${count}" max="${total}" aria-label="${caption}"></progress><small>${note}</small>`
