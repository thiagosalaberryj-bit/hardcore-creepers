function settings(){
 const sections=[
  ['profiles',t('Perfiles','Profiles'),'M1 9h3v5H1zM6 6h3v8H6zM11 2h3v12h-3z',profilesGuide()],
  ['accessibility',t('En el juego','In game'),'M1 3h3V1h3v2h8v2H7v2H4V5H1zM1 10h8V8h3v2h3v2h-3v2H9v-2H1z',gameSettings()],
  ['commands',t('Comandos','Commands'),'M1 2h2v2h2v2h2v3H5v2H3v2H1v-3h2V8h2V7H3V5H1zM8 11h7v2H8z',commandGuide()],
  ['files',t('Archivos','Files'),'M1 2h6v2h8v10H1zM3 6v6h10V6z',fileSettings()]
 ]
 return `<article class="wrap article reading settings">
 ${title(t('Ajustes','Settings'),'goal4')}
 <div class="settings-tabs" role="tablist" aria-label="${t('Ajustes','Settings')}">
 ${sections.map(([id,label,path],i)=>`<button role="tab" id="tab-${id}" aria-controls="${id}" aria-selected="${i===0}" tabindex="${i===0?0:-1}">
 <svg aria-hidden="true" viewBox="0 0 16 16" fill="currentColor" fill-rule="evenodd"><path d="${path}"/></svg>${label}</button>`).join('')}
 </div>
 ${sections.map(([id,,,body],i)=>`<section role="tabpanel" tabindex="0" id="${id}" aria-labelledby="tab-${id}" ${i?'hidden':''}>${body}</section>`).join('')}
 </article>`
}
function setupSettings(){
 const tabs=[...document.querySelectorAll('.settings-tabs button')]
 function selectTab(current){
  for(const tab of tabs){
   const active=tab===current
   tab.tabIndex=active?0:-1
   tab.setAttribute('aria-selected',String(active))
   document.getElementById(tab.getAttribute('aria-controls')).hidden=!active
  }
 }
 tabs.forEach((tab,i)=>{
  tab.onclick=()=>selectTab(tab)
  tab.onkeydown=e=>{
   const next={ArrowLeft:i-1,ArrowRight:i+1,Home:0,End:tabs.length-1}[e.key]
   if(next===undefined)return
   e.preventDefault()
   const target=tabs[(next+tabs.length)%tabs.length]
   selectTab(target)
   target.focus()
  }
 })
 setupAccordions()
 setupCommands()
 setupTuning()
 setupProfiles()
}

function profilesGuide(){
 return `<h2>${t('Perfil de dificultad','Difficulty profile')}</h2>
 <section class="panel profiles">
 ${profileChoices()}
 <div id="profile" aria-live="polite"></div>
 </section>
 <details><summary>${t('Cómo leer los valores','Understanding the numbers')}</summary>
 <p>${t('Los corazones indican la vida para la que se diseñó el perfil. Cambiarlo conserva tu vida y tu armadura.','Hearts indicate the health each profile is designed for. Switching profiles keeps your health and armor unchanged.')}</p>
 <p>${t('El tope se mide en puntos de dificultad. El día estimado usa el ritmo predeterminado. Todas las variantes mantienen sus días de desbloqueo.','The cap is measured in difficulty points. The estimated day uses the default rate. Variant unlock days stay the same across profiles.')}</p>
 </details>`
}

function gameSettings(){
 return `<h2>${t('Menú del mod','Mod menu')}</h2>
 <aside><strong>${t('Esc → Mods → Hardcore Creepers → Configurar','Esc → Mods → Hardcore Creepers → Config')}</strong></aside>
 <div class="game-options">
 <section class="panel">
 <h3>${img('goal2')}${t('Imagen y sonido locales','Local visuals and audio')}</h3>
 <p>${t('Estos cambios solo afectan a tu cliente, incluso en multijugador.','These settings affect only your client, even in multiplayer.')}</p>
 <h4>${t('Destello oscuro del Flashbang','Dark Flashbang overlay')}</h4>
 <p>${t('Activalo para oscurecer la pantalla y atenuar las partículas.','Turn it on to darken the screen and dim particles.')}</p>
 <h4>${t('Volumen del pitido','Ringing volume')}</h4>
 <p>${t('Elegí 0 para silenciarlo o 1 para mantener el volumen original. El destello se ajusta por separado.','Choose 0 for silence or 1 for the original volume. The overlay works independently.')}</p>
 <h4>${t('Fenómenos · Imagen y sonido','Events · Visuals and sound')}</h4>
 <div class="event-shortcut">
 <p><strong>3.2.0${guide.commandVersion==='previous'?t(' en pruebas',' in testing'):''}</strong> · ${t('Durante la partida, pulsá','While playing, press')} <kbd>${guide[lang].settingsKey}</kbd> ${t('para abrir directamente los ajustes de fenómenos.','to open event settings directly.')}</p>
 <p>${t('Para cambiar o quitar el atajo, entrá en','To change or unbind the shortcut, go to')} ${guide[lang].shortcutPath}.</p>
 <p>${t('En la 3.1.0, usá el menú del mod indicado arriba.','On 3.1.0, use the mod menu shown above.')}</p>
 </div>
 <p>${t('Reducí los destellos del evento, detené el movimiento del cielo o bajá las partículas. Para conservar los avisos sonoros, bajá solo la música o el ambiente.','Reduce event flashes, stop sky drift or lower particles. To keep warning sounds, lower just the event music or ambience.')}</p>
 <p class="note">${t('Volvé con Aceptar para guardar.','Confirm as you leave each menu to save.')}</p>
 </section>
 <section class="panel">
 <h3>${img('goal3')}${t('Ajustes del mundo','World settings')}</h3>
 <p>${t('Elegí una variante en tu partida individual sin abrir a LAN. En servidores lo hace el administrador.','Choose a variant in a single-player world closed to LAN. On a server, the administrator does this.')}</p>
 <h4>${t('Aparición natural','Natural appearances')}</h4>
 <p>${t('Desactivala para retirar la variante de las apariciones naturales y ocultar su ficha en el libro.','Turn it off to stop natural spawns and hide the entry in the book.')}</p>
 <h4>${t('Habilidades → Romper bloques','Abilities → Break blocks')}</h4>
 <p>${t('Desactivalo para proteger las construcciones. El Flashbang siempre conserva los bloques. El Corruptor los conserva por defecto, salvo que tu archivo ya permita romperlos.','Turn it off to protect builds. Flashbang always leaves blocks intact. The Corruptor does too by default, unless your file already enables block damage.')}</p>
 <h4>${t('Fenómenos','Phenomena')}</h4>
 <p>${t('El calendario viene activo. Podés apagar cada fenómeno por separado. Activá la protección de bloques para evitar cráteres en la zona del combate. Visitantes ya la incluye.','The calendar starts enabled. Toggle events individually. Enable block protection to prevent craters in the combat area. Visitors includes this protection by default.')}</p>
 </section></div>
 <details><summary>${t('¿Qué pasa con el progreso al ocultar una variante?','What happens to progress when I hide a variant?')}</summary>
 <p>${t('Se ocultan la silueta y los logros exclusivos. El diario, la maestría y el museo se ajustan solos. Las variantes de días futuros siguen en el índice. Al reactivar la variante recuperás su historial y premios pendientes. Los premios cobrados siguen marcados.','Its silhouette and exclusive achievements disappear. The journal, mastery and museum adjust automatically. Future unlocks remain in the index. Re-enable the variant to restore its history and pending rewards. Claimed rewards stay claimed.')}</p>
 ${link('logros',t('Probar cómo cambian los logros','Preview achievement changes')+icon('arrow'),'plain')}
 </details>`
}

function fileSettings(){
 return `${tuningGuide()}
 <details><summary>${t('Dónde está cada archivo','Where to find each file')}</summary>
 <ul><li>${t('Efectos y sonido local','Local effects and sound')}<br><code>config/hardcore-creepers-client.toml</code>
 <p>${t('En','Under')} <code>[flashbang]</code> ${t('podés usar','you can set')} <code>darkFlash = true</code> ${t('y','and')} <code>ringingVolume = 0.0</code>.</p></li>
 <li>${t('Valores predeterminados del servidor','Server defaults')}<br><code>config/hardcore-creepers-server.toml</code></li>
 <li>${t('Copia propia dentro de la carpeta del mundo','World-specific copy inside the world directory')}<br><code>serverconfig/hardcore-creepers-server.toml</code></li></ul>
 </details>
 <details><summary>${t('Calendario de fenómenos','Event calendar')}</summary>
 <p>${t('En','Under')} <code>[events]</code>, <code>worldEvents = false</code> ${t('pausa el calendario y conserva el historial. Ajustá el intervalo de 5 a 10 días en','pauses the calendar and preserves history. Adjust the 5–10 day interval under')} <code>[events.eventCalendar]</code>.</p>
 <p>${t('En','Under')} <code>[events.eventRules.storm]</code>, <code>protectBlocks = true</code> ${t('protege el terreno de las explosiones de creepers del mod durante La tormenta eterna. Se mantienen las restricciones de cada variante y de','protects terrain from modded creeper blasts during The Eternal Storm. Variant restrictions still apply, as does')} <code>mobGriefing</code>.</p>
 ${link('fenomenos',t('Ver los ocho encuentros','Explore all eight encounters')+icon('arrow'),'plain')}
 </details>
 <details><summary>${t('Gas del Corruptor','Corruptor gas')}</summary>
 <p>${t('Elegí Corruptor en el generador. Los ajustes del gas se guardan en','Select the Corruptor in the generator. Gas settings are stored under')} <code>[corruptor.abilities]</code>.</p>
 <ul>
 <li><code>abilityRange = 32</code> · ${t('Radio en terreno abierto, de 1 a 64 bloques.','Open ground radius, from 1 to 64 blocks.')}</li>
 <li><code>tunnelRange = 64</code> · ${t('Recorrido en pasos de hasta cinco bloques de ancho, de 1 a 96 bloques. Cuenta las curvas. Si el valor es igual o menor al radio abierto, el gas conserva ese radio en túneles.','Path length through passages up to five blocks wide, from 1 to 96 blocks. Turns count. Set it at or below the open radius to use that radius everywhere.')}</li>
 <li><code>cloudTicks = 600</code> · ${t('Duración base de 20 a 2400 ticks. Con 600 dura 16,5 s en Vanilla, 23,4 s en Avanzado y 30 s en Hardcore y Personalizado. Se conserva el valor de mundos anteriores.','Base duration from 20 to 2400 ticks. At 600 the cloud lasts 16.5 s on Vanilla, 23.4 s on Advanced and 30 s on Hardcore and Custom. Existing worlds keep their saved duration.')}</li>
 </ul>
 </details>
 <details><summary>${t('Aparición e inteligencia artificial','Spawning and AI')}</summary>
 <p>${t('Las variantes aparecen por defecto en el mundo normal. El bioma aumenta su peso. Fuera de sus biomas preferidos también pueden aparecer. Usá','Variants spawn in the Overworld by default. A preferred biome increases their weight, but they can also appear elsewhere. Use')} <code>unlockDay</code> ${t('para la fecha y','for the first day and')} <code>preferredBiomeWeight = 1</code> ${t('para quitar la preferencia.','to remove the preference.')}</p>
 <p><code>[ai] enhancedAI = false</code> ${t('recupera la persecución clásica. Para desactivar solo la táctica de una variante, usá','restores classic pursuit. To disable just one tactic, use')} <code>variantAI = false</code> ${t('en su sección de habilidades.','in that variant’s abilities section.')}</p>
 </details>
 <details><summary>${t('Logros y recompensas','Achievements and rewards')}</summary>
 <p>${t('Valores predeterminados de','Defaults for')} <code>[achievements]</code></p>
 <ul>
 <li>${t('Activos','On')} · <code>rewards</code>, <code>items</code>, <code>trophies</code></li>
 <li>${t('Desactivados','Off')} · <code>autoClaim</code> (${t('cobro automático','auto-claim')}), <code>allowCreative</code> (${t('progreso en Creativo','Creative progress')}), <code>allowLab</code> (${t('progreso en el laboratorio','lab progress')})</li>
 </ul>
 <p>${t("El servidor fija la recompensa al completar cada logro. Podés editar los niveles en","The server saves the reward when a goal is completed. Edit levels in")} <code>[achievements.levels]</code> ${t("y las cantidades en","and targets in")} <code>[achievements.targets]</code>.</p>
 </details>`
}
function setupProfiles(){
 setupChoices(i=>{
  const preset=guide.presets[i]
  let capDay=1
  while(capDay<150&&difficultyAt(capDay,preset)<preset.cap)capDay++
  const command=guide.commands[0][$('#command-version').value]+' '+preset.id
  $('#profile').innerHTML=`<div class="profile-overview"><div class="health">${i===3?t('Valores de tu mundo','Your world settings'):`<span>♥</span> ${t('Vida recomendada','Suggested health')} ${(i+1)*10} ${t('corazones','hearts')}`}</div>
   ${copyLine(command)}</div>
   <p class="note">${t('El perfil ajusta a los creepers. Tu vida y tu armadura se mantienen. Para cambiarlo, usá el comando en tu mundo o como operador del servidor.','Profiles adjust creepers and leave your health and armor unchanged. Run the command in your world or as a server operator.')}</p>
   <dl>${[[t('Ritmo de dificultad','Difficulty rate'),Math.round(preset.rate*100)+'%'],[t('Tope de dificultad','Difficulty cap'),preset.cap+' · '+day(capDay)],[t('Duración de efectos','Effect duration'),Math.round(preset.duration*100)+'%']].map(([label,value])=>`<div><dt>${label}</dt><dd>${value}</dd></div>`).join('')}</dl>
   <h3>${t('Crecimiento máximo de los creepers','Maximum creeper growth')}</h3>
   ${growthSummary(i,true)}
   <p class="note">${t('Cada variante crece desde el día de su estreno hasta el tope del perfil. Flashbang conserva 1 PV. Las mechas de un segundo o menos mantienen su duración. El daño indicado corresponde al crecimiento progresivo.','Each variant grows from its debut until the profile cap. Flashbang stays at 1 HP. Fuses of one second or less keep their length. Damage here refers to progressive growth.')}</p>
   <details><summary>${t('Daño extra durante los fenómenos','Extra damage during events')}</summary>
   <p>${t('El porcentaje se aplica a la explosión de las variantes protagonistas y reemplaza su bonificación habitual de Hardcore.','These percentages apply to featured variants’ blasts and replace their usual Hardcore bonus.')}</p>
   <dl class="event-stats">${guide.events.map(e=>`<dt>${guide[lang].phenomena[e.id].name}</dt><dd>+${e.blast[i]}%</dd>`).join('')}</dl>
   </details>
   ${i===3?`<p class="note">${t('Valores de la simulación. Configurá cada porcentaje en [progression].','Simulation values. Set each percentage in [progression].')}</p>`:''}
`
 })
}

function setupAccordions(){
 for(const details of document.querySelectorAll('details:not(.world-options)')){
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
