function settings(){
 return `<article class="wrap article reading">${title(t('Ajustes','Settings'),t('Usá /hc5_profile en tu mundo o como operador. Los corazones indican la vida del jugador para la que se diseñó el perfil. Tu salud y armadura se mantienen.','Use /hc5_profile in your world or as an operator. Hearts describe the intended player health for each preset. You keep your own health and armor.'),'goal4')}
 <section id="accessibility">
 <h2>${t('Accesibilidad desde el juego','Accessibility in game')}</h2>
 <p><strong>${t('Esc → Mods → Hardcore Creepers → Configurar','Esc → Mods → Hardcore Creepers → Config')}</strong></p>
 <p>${t('Entrá en Imagen y sonido locales → Flashbang. Activá «Destello oscuro del Flashbang» para oscurecer la pantalla y atenuar las partículas. En «Volumen del pitido», elegí 0 para silenciarlo o 1 para mantener el volumen original. Podés cambiar cada opción por separado.','Open Local visuals and audio → Flashbang. Turn on “Dark Flashbang overlay” to darken the screen and dim particles. Set “Ringing volume” to 0 for silence or 1 for the original volume. Each setting works independently.')}</p>
 <p>${t('Volvé con Aceptar para guardar. Estos cambios solo afectan a tu cliente. No hace falta editar archivos.','Confirm the changes as you return through the menus. These settings only affect your client. No file editing is needed.')}</p>
 <h2>${t('Cómo ocultar una variante','How to hide a variant')}</h2>
 <p>${t('En una partida individual sin abrir a LAN, entrá en Ajustes del mundo, elegí la variante y desactivá «Aparición natural». En multijugador, lo hace el administrador.','In a single-player world that is not open to LAN, open World settings, choose the variant and turn off “Natural appearances”. On a multiplayer server, the administrator controls this.')}</p>
 <p>${t('El bestiario oculta la ficha, la silueta y los logros exclusivos. El diario, la maestría y el museo se ajustan solos. Al reactivar la variante recuperás su historial y premios pendientes. Los premios cobrados siguen marcados. Las variantes de días futuros siguen en el índice.','The book hides the entry, silhouette and exclusive achievements. The journal, mastery and museum adjust automatically. Restore the variant to see its history and pending rewards again. Claimed rewards stay claimed. Future unlocks stay in the index.')}</p>
 <p>${t('Para proteger las construcciones sin quitar la variante, desactivá Habilidades → Romper bloques. El Flashbang siempre conserva el terreno.','To protect builds while keeping the variant, turn off Abilities → Break blocks. Flashbang always leaves terrain intact.')}</p>
 ${link('logros',t('Probar cómo cambian los logros','Preview achievement changes')+icon('arrow'),'plain')}
 </section>
 <section class="panel profiles">
 ${profileChoices()}
 <div id="profile" aria-live="polite"></div></section>
 ${commandGuide()}
 ${tuningGuide()}
 <details open><summary>${t('Archivos y permisos (opcional)','Files and permissions (optional)')}</summary>
 <p>${t('En Mods → Hardcore Creepers → Configurar podés cambiar imagen y sonido. En multijugador, el administrador controla los ajustes del mundo. Cerrá el mundo antes de editar los archivos.','Open Mods → Hardcore Creepers → Config to change visuals and sounds. Server admins manage world settings. Close the world before editing files.')}</p>
 <p>${t('Si preferís editar el archivo de cliente, en','If you prefer editing the client file, under')} <code>[flashbang]</code> ${t('podés usar','you can set')} <code>darkFlash = true</code> ${t('y','and')} <code>ringingVolume = 0.0</code>.</p>
 <ul><li>${t('Efectos y sonido local','Local effects and sound')}<br><code>config/hardcore-creepers-client.toml</code></li>
 <li>${t('Valores predeterminados del servidor','Server defaults')}<br><code>config/hardcore-creepers-server.toml</code></li>
 <li>${t('Copia propia dentro de la carpeta del mundo','World-specific copy inside the world directory')}<br><code>serverconfig/hardcore-creepers-server.toml</code></li></ul>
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
