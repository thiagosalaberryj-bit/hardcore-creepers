function bulwarkDemo(){
 const labels=[t('Sin encantar','Plain'),'I','II','III','IV','V']
 return `<section class="bulwark" aria-labelledby="bulwark-title">
 <h2 id="bulwark-title" tabindex="-1">${img('enchanted_book')}${t('Baluarte','Bulwark')}</h2>
 <div class="panel shield-guide">
 <div>
 <h3>${t('Cómo bloquear una explosión','Blocking an explosion')}</h3>
 <p>${t('Levantá el escudo y mirá hacia el creeper antes de que explote. La protección depende de la variante. Cada nivel de Baluarte suma 5 puntos porcentuales de bloqueo, hasta un máximo del 100 %.','Raise your shield and face the creeper before it explodes. Protection varies by variant. Each Bulwark level adds 5 percentage points of blast protection, up to 100%.')}</p>
 <p>${t('El escudo reduce el daño de la explosión. Las nubes y las demás habilidades todavía pueden alcanzarte.','The shield reduces blast damage. Clouds and other abilities can still hit you.')}</p>
 </div>
 <div class="shield-test">
 <label for="shield-variant">${t('Variante','Variant')}</label>
 <select id="shield-variant">${monsters.map(m=>`<option value="${m.id}"${m.id==='acechador'?' selected':''}>${entries[m.id][0]}</option>`).join('')}</select>
 <div class="choices" role="group" aria-label="${t('Nivel de Baluarte','Bulwark level')}">
 ${labels.map((name,i)=>`<button data-rank="${i}">${name}</button>`).join('')}</div>
 <div aria-live="polite">${[t('Daño bloqueado','Damage blocked'),t('Daño restante','Damage taken')].map(label=>`<div class="shield-meter">
 <div class="row">${label}<strong></strong></div><div><span></span></div></div>`).join('')}</div>
 </div></div>
 <h3>${t('¿Dónde consigo el libro encantado?','Where can I find the enchanted book?')}</h3>
 <p>${t('Encantá un libro en la mesa de encantamientos o buscá la oferta de un bibliotecario de nivel 3. También puede aparecer en cofres de mazmorras y bibliotecas de fortalezas. Si tenés el escudo a mano, podés encantarlo directamente en la mesa.','Enchant a book at an enchanting table or check a journeyman librarian’s offers. Books may also appear in dungeon and stronghold library chests. You can enchant your shield directly at the table too.')}</p>
 <p>${t('Para llegar a Baluarte V, combiná dos libros de Baluarte IV en el yunque. Después colocá el escudo a la izquierda y el libro a la derecha.','Combine two Bulwark IV books at an anvil to get Bulwark V. Then put the shield on the left and the book on the right.')}</p>
 </section>`
}

function setupBulwark(){
 $('#find-bulwark').onclick=()=>{
  const heading=$('#bulwark-title')
  heading.focus({preventScroll:true})
  heading.scrollIntoView({behavior:motion.matches?'smooth':'instant'})
 }
 const variant=$('#shield-variant'),buttons=document.querySelectorAll('[data-rank]')
 let rank=5
 function update(){
  const blocked=shieldPercent(monsters.find(m=>m.id===variant.value),rank)
  buttons.forEach((button,i)=>pressed(button,i===rank))
  document.querySelectorAll('.shield-meter').forEach((meter,i)=>{
   const value=(i?100-blocked:blocked)+'%'
   meter.querySelector('strong').textContent=value
   meter.querySelector('span').style.width=value
  })
 }
 buttons.forEach((button,i)=>button.onclick=()=>{rank=i;update()})
 variant.onchange=update
 update()
}
