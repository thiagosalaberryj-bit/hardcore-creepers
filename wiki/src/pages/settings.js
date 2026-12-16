function settings(){
 return `<article class="wrap article reading">${title(t('Ajustes','Settings'),t('Usá /hc5_profile en tu mundo o como operador. Los corazones indican la vida del jugador para la que se diseñó el perfil. Tu salud y armadura se mantienen.','Use /hc5_profile in your world or as an operator. Hearts describe the intended player health for each preset. You keep your own health and armor.'),'goal4')}
 <section class="panel profiles">
 ${profileChoices()}
 <div id="profile" aria-live="polite"></div></section>
 ${commandGuide()}
 ${tuningGuide()}
 <details open><summary>${t('Archivos y permisos','Files and permissions')}</summary>
 <p>${t('En Mods → Hardcore Creepers → Configurar podés cambiar imagen y sonido. En multijugador, el administrador controla los ajustes del mundo. Cerrá el mundo antes de editar los archivos.','Open Mods → Hardcore Creepers → Config to change visuals and sounds. Server admins manage world settings. Close the world before editing files.')}</p>
 <ul><li>${t('Efectos y sonido local','Local effects and sound')}<br><code>config/hardcore-creepers-client.toml</code></li>
 <li>${t('Valores predeterminados del servidor','Server defaults')}<br><code>config/hardcore-creepers-server.toml</code></li>
 <li>${t('Copia propia dentro de la carpeta del mundo','World-specific copy inside the world directory')}<br><code>serverconfig/hardcore-creepers-server.toml</code></li></ul>
 </details><details open><summary>${t('Accesibilidad y ajustes de la 2.0.1','Accessibility and settings in 2.0.1')}</summary>
 <p>${t('En el archivo de cliente, buscá','In the client file, find')} <code>[flashbang]</code>. ${t('Usá','Use')} <code>darkFlash = true</code> ${t('para oscurecer la pantalla y atenuar las partículas. Para silenciar solo el pitido, usá','to darken the screen and dim particles. To mute only the ringing, set')} <code>ringingVolume = 0.0</code>. ${t('La duración se conserva.','The effect lasts just as long.')}</p>
 <p>${t('En el servidor, usá','On the server, set')} <code>terrainDamage = false</code> ${t('en las habilidades de una variante para proteger los bloques. El Flashbang siempre conserva el terreno.','in a variant’s abilities section to protect blocks. Flashbang always leaves blocks intact.')}</p>
 <p>${t('En','Under')} <code>[achievements]</code>, <code>adaptiveMastery = true</code> ${t('limita los requisitos de los logros 3 a 7 y del museo a las variantes habilitadas, incluso las de días futuros. Si desactivás todas, vuelven los requisitos originales.','limits goals 3–7 and the museum to enabled variants, including future unlocks. Disabling every variant restores the original requirements.')}</p>
 </details><details><summary>${t('Aparición, IA y recompensas','Spawning, AI and rewards')}</summary>
 <p>${t('Las variantes aparecen por defecto en el mundo normal. El bioma aumenta su peso. Fuera de sus biomas preferidos también pueden aparecer. Usá','Variants spawn in the Overworld by default. A preferred biome increases their weight, but they can also appear elsewhere. Use')} <code>unlockDay</code> ${t('para la fecha y','for the first day and')} <code>preferredBiomeWeight = 1</code> ${t('para quitar la preferencia.','to remove the preference.')}</p>
 <p><code>[ai] enhancedAI = false</code> ${t('recupera la persecución clásica. Para desactivar solo la táctica de una variante, usá','restores classic pursuit. To disable just one tactic, use')} <code>variantAI = false</code> ${t('en su sección de habilidades.','in that variant’s abilities section.')}</p>
 <p>${t('En','In')} <code>[achievements]</code>, <code>rewards</code>, <code>items</code> ${t('y','and')} <code>trophies</code> ${t('vienen activos. El cobro automático, creativo y laboratorio vienen desactivados.','are enabled by default. Automatic claiming, Creative and lab progress are off by default.')} <code>autoClaim</code> · <code>allowCreative</code> · <code>allowLab</code></p>
 <p>${t("El servidor fija la recompensa al completar cada logro. Podés editar los niveles en","The server saves the reward when a goal is completed. Edit levels in")} <code>[achievements.levels]</code> ${t("y las cantidades en","and targets in")} <code>[achievements.targets]</code>.</p>
 </details></article>`
}
function setupProfiles(){
 setupAccordions()
 setupCommands()
 setupTuning()
 setupChoices(i=>{
  const preset=guide.presets[i]
  let capDay=1
  while(capDay<150&&difficultyAt(capDay,preset)<preset.cap)capDay++
  const command='/hc5_profile '+preset.id
  $('#profile').innerHTML=`<div class="health">${i===3?t('Valores de tu mundo','Your world settings'):`<span>♥</span> ${(i+1)*10} ${t('corazones','hearts')}`}</div>
   <dl>${[[t('Ritmo de dificultad','Difficulty rate'),Math.round(preset.rate*100)+'%'],[t('Tope de dificultad','Difficulty cap'),preset.cap+' · '+day(capDay)],[t('Duración de efectos','Effect duration'),Math.round(preset.duration*100)+'%']].map(([label,value])=>`<div><dt>${label}</dt><dd>${value}</dd></div>`).join('')}</dl>
   <p class="note">${t('El tope se mide en puntos de dificultad. El día indicado corresponde al ritmo predeterminado. Los desbloqueos siguen el mismo calendario en todos los perfiles.','The cap is measured in difficulty points. The day shown assumes the default rate. All profiles share the same unlock calendar.')}</p>
   <h3>${t('Cambios máximos por progreso','Maximum changes over time')}</h3>
   ${growthSummary(i,true)}
   ${i===3?`<p class="note">${t('Valores de la simulación. Configurá cada porcentaje en [progression].','Simulation values. Set each percentage in [progression].')}</p>`:''}
   ${copyLine(command)}`
 })
}

function setupAccordions(){
 for(const details of document.querySelectorAll('details')){
  const summary=details.querySelector('summary')
  let animation,opening=details.open
  summary.onclick=e=>{
   if(!motion.matches)return
   e.preventDefault()
   const height=details.getBoundingClientRect().height
   opening=!opening
   animation?.cancel()
   details.open=false
   const closed=details.offsetHeight
   details.open=true
   const expanded=details.offsetHeight
   animation=details.animate([{height:height+'px'},{height:(opening?expanded:closed)+'px'}],{duration:270,easing:'cubic-bezier(.22,.72,.28,1)'})
   animation.onfinish=()=>{details.open=opening;animation=null}
  }
 }
}
