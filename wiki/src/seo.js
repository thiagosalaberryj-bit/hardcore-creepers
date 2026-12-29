// Build-time HTML and client navigation use the same hierarchy and canonical URLs.
function wikiSeo(routes,key,origin,offline=false){
 const [lang,page]=key.split('/')
 const es=lang==='es',siteName='Hardcore Creepers'
 const current=routes[key]
 const section=slug=>routes[lang+'/'+slug]
 const escape=s=>s.replaceAll('&','&amp;').replaceAll('<','&lt;').replaceAll('>','&gt;').replaceAll('"','&quot;')
 const anchor=(slug,label=section(slug).name)=>
  `<a href="${offline?'#'+lang+'/'+slug:section(slug).path}">${escape(label)}</a>`
 const trail=[{slug:'',label:es?'Inicio':'Home'}]
 if(page==='mob')trail.push({slug:'bestiario',label:section('bestiario').name})
 if(page)trail.push({slug:key.slice(3),label:current.name})
 const crumbs=page?`<div class="crumbs" role="navigation" aria-label="${es?'Ruta de navegación':'Breadcrumbs'}"><ol>${
  trail.map(({slug,label},i)=>`<li>${i===trail.length-1?`<span aria-current="page">${escape(label)}</span>`:anchor(slug,label)}</li>`).join('')
 }</ol></div>`:''
 const related={
  '':['instalar','libro','bestiario','dias','fenomenos','logros','config'],
  instalar:['libro','config'],libro:['bestiario','fenomenos','logros'],bestiario:['libro','dias','logros'],
  mob:['dias','config','logros'],dias:['bestiario','fenomenos','config'],fenomenos:['dias','logros','config'],config:['dias','fenomenos','instalar'],logros:['libro','fenomenos','config']
 }[page]
 const label=page?(es?'Seguí explorando':'Explore further'):(es?'Wiki oficial de Hardcore Creepers':'Official Hardcore Creepers Wiki')
 const links=`<section class="wrap guide-links"><h2>${label}</h2><ul>${related.map(slug=>`<li>${anchor(slug)}</li>`).join('')}</ul></section>`
 if(!origin)return {crumbs,links}
 const home=origin+'/',website=home+'#website',url=origin+current.path
 const graph=[]
 if(current.path==='/')graph.push({
  '@type':'WebSite','@id':website,url:home,name:siteName,alternateName:'Hardcore Creepers Wiki',inLanguage:['es','en']
 })
 const webPage={'@type':'WebPage','@id':url+'#webpage',url,name:current.title,
  description:current.description,inLanguage:lang,isPartOf:{'@id':website}}
 graph.push(webPage)
 if(page){
  webPage.breadcrumb={'@id':url+'#breadcrumb'}
  graph.push({'@type':'BreadcrumbList','@id':webPage.breadcrumb['@id'],
   itemListElement:trail.map(({slug,label},i)=>({
    '@type':'ListItem',position:i+1,name:label,item:origin+section(slug).path
   }))})
 }
 const json=JSON.stringify({'@context':'https://schema.org','@graph':graph}).replaceAll('<','\\u003c')
 return {crumbs,links,json}
}
if(typeof module!=='undefined')module.exports=wikiSeo
