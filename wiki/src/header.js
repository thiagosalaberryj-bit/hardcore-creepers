const site='https://www.curseforge.com/minecraft/mc-mods/hardcore-creepers'
const icon=name=>`<svg aria-hidden="true" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="${{
 globe:'M22 12A10 10 0 1 1 2 12a10 10 0 0 1 20 0M2 12h20M12 2Q3 12 12 22Q21 12 12 2',arrow:'M4 12h16m-7-7 7 7-7 7',exit:'M5 19 19 5M6 5h13v13',search:'M17 10a7 7 0 1 1-14 0 7 7 0 1 1 14 0m-2 5 6 6',
 back:'M20 12H4m7 7-7-7 7-7',book:'M12 6Q7 3 2 5v14q5-2 10 1 5-3 10-1V5q-5-2-10 1v14',
 lock:'M4 10h16v11H4zM7 10V7a5 5 0 0 1 10 0v3m-5 4v4',sun:'M16 12a4 4 0 1 1-8 0 4 4 0 1 1 8 0M12 1v4m0 14v4M1 12h4m14 0h4M4 4l3 3m10 10 3 3M4 20l3-3M17 7l3-3',
 pin:'M19 10c0 5-7 12-7 12S5 15 5 10a7 7 0 0 1 14 0M14 10a2 2 0 1 1-4 0 2 2 0 1 1 4 0'
}[name]}"/></svg>`

function headerMarkup(t,href,languageHref,active){
 const pages={'':t('Bestiario','Bestiary'),libro:t('El libro','The book'),dias:t('Progresión','Progression'),fenomenos:t('Fenómenos','Phenomena'),logros:t('Logros','Achievements'),config:t('Ajustes','Settings'),instalar:t('Instalación','Install')}
  const links=Object.entries(pages).map(([k,n])=>`<a href="${href(k||"bestiario")}"${k===active?' class="active" aria-current="page"':''}>${n}</a>`).join('')
  const external=`<a class="external" href="${site}">CurseForge ${icon('exit')}</a>`
  const langLink=`<a class="lang" href="${languageHref}" aria-label="${t('Read in English','Leer en español')}">${icon('globe')}${t('EN','ES')}</a>`
 return `<div class="shade" aria-hidden="true"></div><div class="wrap">
 <a class="brand" href="${href('')}" aria-label="${t('Hardcore Creepers · Inicio','Hardcore Creepers · Home')}"><img class="pixel" src="media/bestiary.png" alt="">HC Wiki</a>
 <div class="tools">${langLink}
 <button id="toggle" aria-controls="sections" aria-label="${t('Menú','Menu')}" aria-expanded="false"><span></span></button></div>
 <nav id="sections" aria-label="${t('Secciones','Sections')}">${links}${external}</nav></div>`
}
if(typeof module!=="undefined")module.exports=headerMarkup
