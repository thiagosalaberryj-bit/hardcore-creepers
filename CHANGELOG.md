# Registro de cambios

Cambios de Hardcore Creepers para **Minecraft Java 1.21.1 · NeoForge 21.1.265 · Java 21**. Las fechas corresponden al lanzamiento original en CurseForge, salvo que se indique otra plataforma.

Antes de actualizar, hacé una copia del mundo y reemplazá el JAR en el cliente y el servidor. Cada versión publicada incluye un resumen en inglés y su archivo de verificación SHA-256 en GitHub.

## 3.2.0 — Comandos de administración y ajustes de fenómenos

2027-01-02 · [GitHub Releases](https://github.com/thiagosalaberryj-bit/hardcore-creepers/releases/tag/v3.2.0) · [#15](https://github.com/thiagosalaberryj-bit/hardcore-creepers/pull/15) · [#16](https://github.com/thiagosalaberryj-bit/hardcore-creepers/pull/16)

### Administration Commands and Event Settings

**Minecraft Java 1.21.1 · NeoForge 21.1.265 · Java 21**

### English

A storm rolls in and the flashes make it hard to see. Press **O** to soften them without leaving your world or changing anyone else’s settings.

#### Event visuals and sound

Open the event settings during a singleplayer or multiplayer session. You can adjust the music, reduce sky motion and hide timers without operator permissions. To change or remove the shortcut, go to **Options → Controls → Key Binds → Hardcore Creepers**.

#### Administration commands

Use `/hc5` to manage your world. Existing administrative commands still work.

- **Profiles** — Open `/hc5 perfil` to choose a difficulty profile.
- **World status** — Check the day and difficulty with `/hc5 estado`. Use `/hc5 estado inspeccionar` to inspect the nearest creeper.
- **Events** — Check the calendar with `/hc5 eventos`. Use `/hc5 eventos detener` to end an event without awarding a victory.
- **Spawns and damage** — Control natural creeper conversion with `/hc5 aparicion` and damage scaling with `/hc5 dano`. Add `activar` or `desactivar` to either command.

Server operators need permission level 2. In singleplayer, you can choose a profile without cheats. Other administration commands require cheats.

#### Testing Tools

The event selector, kits, damage tests, AI comparisons and simulated warnings now belong to a separate development build. The public JAR includes the **O** shortcut and administration commands.

#### Official wiki

[Explore settings and commands](https://hardcore-creepers-wiki.vercel.app/en/config/)

#### Updating from 3.1.0

Back up your world and install the same 3.2.0 JAR on the client and server. AmbientSounds and Improved Mobs remain optional.

If you used the lab, remove automations that call its test functions and review your world rules, inventory and maximum health. If natural conversions were paused, run `/hc5 aparicion activar` to resume them.

---

### Español

Empieza la tormenta y los destellos te dificultan la vista. Pulsá **O** para suavizarlos sin salir del mundo ni cambiar los ajustes de los demás jugadores.

#### Imagen y sonido de los fenómenos

Abrí los ajustes durante una partida individual o multijugador. Podés ajustar la música, reducir el movimiento del cielo y ocultar los temporizadores sin permisos de operador. Para cambiar o quitar el atajo, entrá en **Opciones → Controles → Asignación de teclas → Hardcore Creepers**.

#### Comandos de administración

Usá `/hc5` para administrar tu mundo. Los comandos administrativos anteriores siguen funcionando.

- **Perfiles** — Abrí `/hc5 perfil` para elegir un perfil de dificultad.
- **Estado del mundo** — Consultá el día y la dificultad con `/hc5 estado`. Usá `/hc5 estado inspeccionar` para examinar al creeper más cercano.
- **Fenómenos** — Consultá el calendario con `/hc5 eventos`. Usá `/hc5 eventos detener` para terminar un evento sin otorgar una victoria.
- **Apariciones y daño** — Controlá la conversión natural de creepers con `/hc5 aparicion` y el daño progresivo con `/hc5 dano`. Agregá `activar` o `desactivar` al final de cada comando.

En servidores necesitás permisos de nivel 2. En una partida individual podés elegir el perfil sin trucos. Los demás comandos administrativos requieren trucos.

#### Testing Tools

El selector de eventos, los kits, las pruebas de daño, la comparación de IA y los avisos simulados pasan a una edición separada para desarrollo. El JAR público incluye el atajo **O** y los comandos de administración.

#### Wiki oficial

[Consultá los ajustes y comandos](https://hardcore-creepers-wiki.vercel.app/es/config/)

#### Actualización desde la 3.1.0

Hacé una copia de tu mundo e instalá el mismo JAR de la 3.2.0 en el cliente y el servidor. AmbientSounds e Improved Mobs siguen siendo opcionales.

Si usabas el laboratorio, quitá las automatizaciones que llamaban a sus funciones de prueba y revisá las reglas del mundo, el inventario y la vida máxima. Si las conversiones naturales quedaron en pausa, usá `/hc5 aparicion activar` para reanudarlas.

## 3.1.0 — Música de eventos y Tormenta de arena

2027-01-02 · [GitHub Releases](https://github.com/thiagosalaberryj-bit/hardcore-creepers/releases/tag/v3.1.0) · [CurseForge](https://www.curseforge.com/minecraft/mc-mods/hardcore-creepers/files/10819431) · [#7](https://github.com/thiagosalaberryj-bit/hardcore-creepers/issues/7)

### Event Music and Sandstorm

**Minecraft Java 1.21.1 · NeoForge 21.1.265 · Java 21**

### English

You hear the sky crack. The rift widens. Only when it opens fully do you hear the first notes of *El peso del cielo*.

#### Three new scores

- **The Event Horizon** — *El peso del cielo* begins 16 seconds into the event with default settings. The music follows each phase and gravity pulse.
- **Sandstorm** — A faint wind runs beneath *Mar de arena*.
- **Forest of Shadows** — Leaves rustle softly behind *Entre raíces*.

#### Kamikaze

During Sandstorm, watch where the Kamikaze jumps from. A whirlwind stays there for **4 seconds** and launches each player who crosses it into the air once.

#### Demolisher

During Sandstorm, look for the mushroom cloud. A wave of sand spreads from the blast, covering **36 blocks in 2.25 seconds**. Get behind a wall before it reaches you.

If you’re caught in the open, streaks of pixelated sand sweep across your view for **10 seconds**. Your crosshair and hotbar stay visible. The wave deals no extra damage.

#### AmbientSounds

While event music plays, biome sounds gradually fade to **20% of your chosen volume**. They return to their usual level when the music ends or you turn it off. Combat sounds and danger cues keep their usual volume.

#### Official wiki

[Explore the eight events](https://hardcore-creepers-wiki.vercel.app/en/fenomenos/)

#### Updating from 3.0.3

Back up your world and install the same 3.1.0 JAR on both client and server. AmbientSounds and Improved Mobs are optional.

---

### Español

Se escucha el crujido del cielo. La grieta se ensancha y recién cuando termina de abrirse suenan las primeras notas de *El peso del cielo*.

#### Tres nuevas composiciones

- **La noche del horizonte** — Con la configuración predeterminada, *El peso del cielo* empieza a los 16 segundos y acompaña cada fase y cada pulso de gravedad.
- **Tormenta de arena** — Una brisa suave acompaña a *Mar de arena*.
- **Bosque de sombras** — El roce de las hojas se escucha de fondo en *Entre raíces*.

#### Kamikaze

Durante la tormenta de arena, fijate desde dónde salta el Kamikaze. El remolino se queda ahí **4 segundos** y lanza al aire una sola vez a cada jugador que lo atraviesa.

#### Demoledor

Durante la tormenta de arena, prestá atención a la nube de hongo. Desde el centro de la explosión sale una ola de arena que recorre **36 bloques en 2,25 segundos**. Ponete detrás de una pared antes de que te alcance.

Si te encuentra al descubierto, ráfagas de arena pixelada cruzan la pantalla durante **10 segundos**. La mira y la barra de objetos siguen visibles. La ola no causa daño adicional.

#### AmbientSounds

Mientras suena la música del evento, los sonidos de bioma bajan gradualmente al **20 % del volumen que elegiste**. Recuperan su nivel cuando la música termina o la desactivás. Los sonidos de combate y los avisos de peligro mantienen su volumen.

#### Wiki oficial

[Explorá los ocho fenómenos](https://hardcore-creepers-wiki.vercel.app/es/fenomenos/)

#### Actualización desde la 3.0.3

Hacé una copia de tu mundo e instalá el mismo JAR de la 3.1.0 en el cliente y el servidor. AmbientSounds e Improved Mobs son opcionales.

## 3.0.3 — Compatibilidad de los creepers

2027-01-01 · [GitHub Releases](https://github.com/thiagosalaberryj-bit/hardcore-creepers/releases/tag/v3.0.3) · [CurseForge](https://www.curseforge.com/minecraft/mc-mods/hardcore-creepers/files/10809135) · [#6](https://github.com/thiagosalaberryj-bit/hardcore-creepers/issues/6)

- Los creepers normales y especiales ya no reciben mochilas de Sophisticated Backpacks al aparecer. Al recargar el mundo también se descartan las asignaciones pendientes.
- Los creepers dejan de buscar monturas aéreas y acuáticas de Improved Mobs. Ya no reciben caída lenta al intentar montar un phantom.
- El Kamikaze conserva su salto y los pulsos de gravedad de los eventos siguen afectando a los creepers. Los demás mobs conservan sus mochilas y monturas.

<details>
<summary>English · Creeper compatibility</summary>

- Sophisticated Backpacks no longer equips normal or special creepers when they spawn. Pending backpack assignments are also skipped when the world reloads.
- Creepers no longer seek flying or aquatic mounts from Improved Mobs. They no longer gain Slow Falling from trying to mount a phantom.
- Kamikazes retain their leap, and event gravity pulses still affect creepers. Other mobs keep their backpacks and mounts.

</details>

## 3.0.2 — Cielos y música de los eventos

2026-12-31 · [GitHub Releases](https://github.com/thiagosalaberryj-bit/hardcore-creepers/releases/tag/v3.0.2) · [CurseForge](https://www.curseforge.com/minecraft/mc-mods/hardcore-creepers/files/10780756) · [#5](https://github.com/thiagosalaberryj-bit/hardcore-creepers/issues/5)

- El cielo, las grietas y los rayos acompañan el balanceo de la cámara al caminar. El colapso conserva sus nubes y sus rayos originales.
- En La noche del horizonte, la grieta se abre con mayor fluidez y su sonido se reproduce una sola vez, incluso con avisos breves. Las nubes desaparecen durante el evento y vuelven al terminar, también con Sodium.
- La música de los ocho eventos tiene un volumen similar al de El colapso. Al pausar el mundo, la música se detiene y continúa desde el mismo punto al volver.
- En La tormenta eterna, la lluvia y los truenos bajan de volumen mientras suena la música. En La noche del horizonte, los pulsos la atenúan brevemente sin silenciarla.

<details>
<summary>English · Event skies and music</summary>

- Skies, rifts and lightning follow camera bobbing as you walk. The Collapse keeps its original clouds and lightning.
- In The Event Horizon, the rift opens more smoothly and its sound plays once, even with a short warning. Clouds disappear during the event and return when it ends, including with Sodium.
- Music across all eight events now matches the loudness of The Collapse. Pausing the world pauses the music, which resumes where it left off.
- Rain and thunder are quieter while music plays in The Eternal Storm. Pulses in The Event Horizon briefly lower the music without silencing it.

</details>

## 3.0.1 — Actualización de mantenimiento

2026-12-31 · [GitHub Releases](https://github.com/thiagosalaberryj-bit/hardcore-creepers/releases/tag/v3.0.1) · [Wiki](https://hardcore-creepers-wiki.vercel.app/)

### Cambios en el juego

- Los cinco fenómenos regionales comparten el mismo formato de cuenta regresiva en la barra de acción de Minecraft, centrada sobre la barra de acceso rápido.
- Los títulos de El colapso y La noche del horizonte se ajustan al ancho disponible en pantallas pequeñas.
- Los creepers dejan de buscar vecinos al encontrar el primero válido y evitan repetir cálculos de distancia al seguir el rastro de los jugadores. Se conservan los radios, los tiempos y el balance.
- Se actualizó el registro de la partícula del horizonte y se adaptaron consultas de encantamientos y llamadas de renderizado a las API de NeoForge 21.1.265.

### Verificación y mantenimiento

- Se aisló el cálculo del calendario de mundos anteriores y se ampliaron las pruebas de migración, perfiles, aparición, rastreo, mechas, daño, gas, eventos, bestiario y recompensas.
- Se incorporaron pruebas en servidor dedicado con y sin Improved Mobs, mundos mínimos de migración y un banco de rendimiento con análisis de picos mediante Java Flight Recorder.
- GitHub Actions comprueba el mod y la wiki en cada cambio. Valida traducciones, JSON, funciones, recursos, versiones y las fórmulas del simulador frente a Java. La wiki también prueba navegación y diseño en cinco anchos de pantalla.
- Se normalizó el empaquetado de los shaders para reproducir el mismo JAR en Windows y Linux. El proceso de versiones verifica duplicados, genera notas bilingües y adjunta una suma SHA-256.
- Se actualizaron las guías de desarrollo, compatibilidad, seguridad y contribución, las plantillas de GitHub y la documentación de las pruebas y mediciones.

**Actualización desde 3.0.0.** Hacé una copia del mundo y reemplazá el JAR en cliente y servidor. Conservá tus archivos TOML. Se mantienen Minecraft 1.21.1, Java 21 y los identificadores guardados.

<details>
<summary>English · Maintenance update</summary>

### Gameplay

- All five regional events use a consistent countdown format in the Minecraft action bar, centered above the hotbar.
- The Collapse and The Event Horizon announcements fit narrow screens.
- Creepers stop searching after finding the first valid neighbor and avoid repeated distance calculations when tracking players. Ranges, timing and balance are unchanged.
- The horizon particle registration, enchantment queries and block rendering now use updated NeoForge 21.1.265 APIs.

### Verification and maintenance

- Isolated legacy calendar calculations and expanded tests for migration, profiles, spawning, tracking, fuses, damage, gas, events, bestiary entries and rewards.
- Added dedicated server checks with and without Improved Mobs, minimal migration worlds and a benchmark suite with Java Flight Recorder support.
- GitHub Actions checks the mod and wiki on each change. It verifies translations, JSON, functions, assets, versions and simulator formulas against Java. Browser tests cover navigation and layout at five screen widths.
- Normalized shader packaging for reproducible Windows and Linux builds. Release tooling checks for duplicates and prepares bilingual notes and SHA-256 checksums.
- Updated development, compatibility, security and contribution guides, GitHub templates and testing and benchmark documentation.

**Upgrading from 3.0.0.** Back up your world and replace the JAR on both client and server. Keep your TOML files. Minecraft 1.21.1, Java 21 and existing save identifiers are unchanged.

</details>

## 3.0.0 — El último presagio

2026-12-30 · [GitHub Releases](https://github.com/thiagosalaberryj-bit/hardcore-creepers/releases/tag/v3.0.0) · [Wiki](https://hardcore-creepers-wiki.vercel.app/)

Cuando el suelo se levante, mirá dónde va a caer. Si un rayo de Tempestad alcanza a una Singularidad, su núcleo violeta se vuelve celeste. Es tu señal para buscar cobertura.

**Ocho fenómenos del mundo, ocho encantamientos y 16 logros nuevos.** El calendario natural viene activo en configuraciones nuevas. Si ya habías apagado el calendario, seguirá desactivado. Podés cambiarlo en la [configuración del mundo](docs/PERSONALIZACION.md#configuración-de-fenómenos).

### Cuándo puede empezar cada fenómeno

El calendario deja pasar entre 5 y 10 días del mundo y busca una oportunidad según la hora, los biomas, tu actividad y las variantes habilitadas. La tabla indica el primer día posible con los ajustes iniciales. Podés consultar las pistas en **Bestiario → Fenómenos**.

| Desde el día | Fenómeno y peligro | Encantamiento que desbloqueás |
|---:|---|---|
| 4 | **Bosque de sombras**. Acechadores y Emboscadores te rodean entre los árboles. | **Zancada** en pantalones. Subís escalones de un bloque y corrés más rápido. |
| 10 | **Tormenta de arena**. Esquivá remolinos, Kamikazes y Demoledores en desiertos, sabanas y badlands. | **Vendaval** en botas. Saltá otra vez en el aire para ganar altura o distancia. |
| 15 | **Niebla tóxica**. En pantanos, manglares y selvas, el gas del Corruptor facilita que el Cazador te siga. | **Estela tóxica** en espada o hacha. Un golpe cargado hace que el objetivo deje gas a su paso. |
| 18 | **Visitantes**. Los Fantasmas buscan entradas a tu vivienda de noche. | **Velo espectral** en pechera. Cada baja recupera un corazón extra hasta el límite del nivel. |
| 18 | **Oscuridad profunda**. En las cuevas, el destello de un Flashbang revela Fantasmas durante los apagones. | **Hilo de almas** en casco. Seguí las llamas para desandar el camino. |
| 24 | **La tormenta eterna**. Cinco fases diurnas con Tempestades, rayos anunciados y suelo electrificado. | **Cadena de tormenta** en arco o ballesta. Un disparo cargado alcanza a más enemigos. |
| 27 | **La noche del horizonte**. Cuatro fases nocturnas con Singularidades, pozos y pulsos de gravedad. | **Dominio gravitatorio** en pechera. Aumenta el alcance sobre bloques y permite atraer objetos y experiencia. Podés apagar el imán. |
| 50 | **El colapso**. Tempestad y Singularidad se combinan bajo un agujero negro azul. | **Impacto sísmico** en botas. Con carga, agachate durante los últimos 0,25 s de una caída de 7 bloques o más para absorberla y lanzar una onda. |

- Los cinco fenómenos regionales dan 15 segundos de aviso y duran hasta 3 minutos de combate. Cruzar un río normal o congelado mantiene la música y el encuentro de Arena, Bosque o Niebla.
- La tormenta eterna y La noche del horizonte tienen un 5 % de probabilidad cada una en su oportunidad correspondiente. **El colapso** tiene un 1 % y exige que al menos un participante presente haya sobrevivido a ambos. Horizonte avisa con 45 segundos y El colapso con 30. Podés fijar tu reaparición sin saltarte la noche.
- El mundo conserva el calendario, la participación y el tiempo hasta los refuerzos al recargar. El servidor puede ajustar la frecuencia, el radio, el descanso, el sueño, los refuerzos, los precios y los premios de cada encuentro.
- Durante Visitantes, las explosiones dejan tu casa intacta. Podés proteger las construcciones en cualquier otro fenómeno. Las islas de gravedad siguen levantándose y vuelven a su sitio.

### Cómo encantar tu equipo

Cada victoria te da **un uso gratis de nivel I** del encantamiento de ese fenómeno. Los usos se acumulan. Abrí el marcador violeta del bestiario, elegí el fenómeno, pulsá **Encantar** y seleccioná una pieza compatible. Con experiencia y lapislázuli podés mejorar **Impacto sísmico hasta el nivel II** y los otros siete hasta el **III**.

[Mirá los ocho encantamientos en acción](https://hardcore-creepers-wiki.vercel.app/es/libro/#powers)

### Gravedad y tormentas

- **Singularidad** atrae en remolino, se teletransporta más rápido y pierde el siseo de activación. Fuerza G impide saltar dentro de su remolino. La gravedad atraviesa paredes. Podés escapar con una perla. Cortar la línea de visión con cobertura sólida también cuenta para el desafío de escape.
- En Horizonte y El colapso, los pozos del suelo crecen de 3 a 5 bloques de radio. Sus centros quedan separados al menos 12 bloques. Solo hace daño el núcleo de un bloque tras el aviso inicial de 5 segundos. Desde el centro podés saltar hacia donde mirás si una Singularidad no te tiene atrapado.
- Los pulsos elevan criaturas, jugadores e islas con colisión por todos sus lados. En El colapso, las islas flotan unos 20 segundos y caen en distinto orden. Pueden aplastarte. El terreno recupera los bloques levantados. Para recargar Impacto sísmico, caminá 16 bloques o acertá tres golpes a plena carga contra enemigos.
- En El colapso, Tempestad puede avanzar hasta 3 bloques al teletransportarse y deja marcas de futuros rayos lejos de la explosión. Singularidad se mueve más rápido, se activa a 5 bloques y amplía su campo de 16 a 32. Una descarga directa de Tempestad carga el núcleo y cambia el estallido de violeta a celeste eléctrico.

### Daño y defensa

En la [wiki interactiva](https://hardcore-creepers-wiki.vercel.app/es/bestiario/) podés elegir un fenómeno, cambiar de equipo y comparar cuánto daño recibirías a 3, 5 y 8 bloques. Durante El colapso, activá la carga de Singularidad para ver qué cambia después de un rayo.

- Reajustamos las explosiones de las **11 variantes** en Vanilla, Avanzado y Hardcore según el día, la distancia y la cobertura. La progresión llega al día 150. El bestiario estima el daño habitual con tu equipo y muestra la probabilidad local de aparición durante los encuentros.
- Los ocho encuentros tienen [multiplicadores por perfil](docs/PERSONALIZACION.md#daño-directo-de-los-eventos). Para las variantes protagonistas, el multiplicador del encuentro reemplaza el adicional habitual de Hardcore. Los rayos, el gas y el daño al terreno tienen reglas propias.
- Al cambiar piezas de Protección IV por **Protección contra explosiones IV**, la reducción adicional es del **16 %, 32 %, 48 % o 64 %** con una, dos, tres o cuatro piezas. Se aplica igual a todas las variantes.
- De frente, el escudo deja pasar el 50 % del daño del Acechador y el 90 % del Demoledor. Con Baluarte V pasa el 25 % y el 65 %, respectivamente. Los perfiles predefinidos reconocen los antiguos valores por defecto. Personalizado conserva tus ajustes.

### Bestiario, logros y coleccionables

- El bestiario registra intentos, muertes y victorias. Los premios únicos respetan los cobros anteriores.
- Hay **59 logros** en total, antes 43. Se suman ocho victorias, cuatro retos de dominio, tres secretos y **Cronista del fin**. El libro y los avances comparten el progreso. Se corrigieron los requisitos de disparos, cruces de remolinos, rutas, destellos y golpes a varios objetivos.
- Ganá una vez cada fenómeno habilitado y posible para recibir 20 niveles, 64 lapislázulis y un certificado con tu nombre y las fechas de tus primeras victorias. El diario conserva el historial aunque cambie la configuración.
- Presenciar un fenómeno desbloquea su cuadro incluso si morís. Cada paisaje tiene su propio plazo de reposición de 7 días del mundo.
- La primera victoria en cada fenómeno global desbloquea una reliquia. Sobre la base de piedra de los trofeos flotan una nube con lluvia y rayos, el disco violeta de Horizonte o el núcleo azul de El colapso. La placa dorada conserva tu nombre y el día de la victoria.
- Uno de los nuevos logros secretos te da el disco **Después del trueno**. Sus 2 min 40 s combinan campanas, cuerdas y percusión con los pulsos y crujidos de El colapso.
- Las islas recuperan el terreno al llegar al borde de la simulación. Se corrigió un caso en que podía quedar una colisión invisible tras volver a cargar la zona.
- El día que se desbloquea una variante, recibís un aviso y se favorece su aparición donde sea posible. El libro señala el estreno y la probabilidad local. Podés configurar los contornos de Cazador y Kamikaze.

### Cielo y sonido

- Cada fenómeno tiene música propia. Los tres globales comparten el formato de fase y cuenta regresiva. Se sincronizaron la música, la apertura del cielo y los pulsos con el reloj del encuentro. La música se detiene al salir del mundo.
- La tormenta eterna cubre el cielo con tres capas de nubes móviles que cambian con las fases. En El colapso, las nubes pasan delante de la grieta y del agujero negro. Podés ajustar nubes, destellos, partículas y audio en el cliente.
- Se corrigió el balanceo lateral del cielo al caminar o correr en Arena, Niebla, Visitantes, Tormenta, Horizonte y El colapso. La cámara conserva su movimiento normal. La niebla densa del Corruptor también oculta los cielos especiales.

### La nueva guía de fenómenos

- [Consultá el calendario](https://hardcore-creepers-wiki.vercel.app/es/fenomenos/) para ver qué variantes participan en cada encuentro, cuánto dura el combate y qué cuesta mejorar cada poder. En los cuadros y emblemas de los dos encuentros de gravedad, buscá las islas bajo el disco violeta y el núcleo azul entre las nubes.
- [Compará las probabilidades de aparición](https://hardcore-creepers-wiki.vercel.app/es/dias/) según el día, el bioma y el clima. En las fichas de daño podés mover la distancia y ver el impacto en puntos de vida y corazones.
- [Abrí la guía del libro](https://hardcore-creepers-wiki.vercel.app/es/libro/) para ver los ocho encantamientos en acción y escuchar los dos discos. En [Logros](https://hardcore-creepers-wiki.vercel.app/es/logros/) podés marcar los que ya completaste en tu navegador y dejar los secretos para el final.

<details>
<summary>English · The Last Omen</summary>

When the ground rises, watch where it’s going to land. If a Tempest strikes a Singularity with lightning, its violet core turns cyan. That’s your cue to take cover.

**Eight world events, eight enchantments and 16 new achievements.** The natural calendar starts enabled in new configurations. If you turned the calendar off, it stays off. You can change this in [world settings](docs/PERSONALIZACION.md#configuración-de-fenómenos).

### World events

The calendar waits 5–10 in-game days, then looks for the right time, biomes, player activity and enabled variants. These are the earliest possible days with default settings.

| Day | Encounter | Enchantment |
|---:|---|---|
| 4 | **Forest of Shadows**. Stalkers and Ambushers flank you in the woods. | **Stride** on leggings. Step up full blocks and sprint faster. |
| 10 | **Sandstorm**. Dodge whirlwinds, Kamikazes and Demolishers in deserts, savannas and badlands. | **Gale** on boots. Jump again in midair for height or distance. |
| 15 | **Toxic Mist**. In swamps, mangroves and jungles, Corruptor gas helps Hunters track you. | **Toxic Trail** on swords or axes. Charged hits make targets leave a trail of gas. |
| 18 | **Visitors**. Phantom Creepers look for ways into your home at night. | **Spectral Veil** on chestplates. Each kill restores a bonus heart up to the level cap. |
| 18 | **Deep Darkness**. Flashbangs reveal Phantom Creepers during cave blackouts. | **Soul Thread** on helmets. Follow the flames to retrace your steps. |
| 24 | **The Eternal Storm**. Survive five daytime phases of Tempests, marked lightning strikes and electrified ground. | **Storm Chain** on bows or crossbows. Fully charged shots chain to other enemies. |
| 27 | **The Event Horizon**. Four nighttime phases bring Singularities, gravity wells and pulses. | **Gravity Well** on chestplates. Reach farther when interacting with blocks and toggle an item and XP magnet. |
| 50 | **The Collapse**. Tempests and Singularities fight together under a blue black hole. | **Seismic Impact** on boots. With a charge, crouch for the final 0.25 seconds of a fall of at least 7 blocks to absorb it and release a shockwave. |

- Regional events have a 15-second warning and up to 3 minutes of combat. Crossing rivers or frozen rivers keeps Sandstorm, Forest of Shadows and Toxic Mist active, including their soundtracks.
- The Eternal Storm and The Event Horizon each have a 5% chance per eligible window. The Collapse has a 1% chance and requires a player present who has survived both. The Event Horizon gives 45 seconds of warning and The Collapse gives 30. You can set a respawn point without skipping the night.
- The calendar, participation and reinforcement timers persist across reloads. Server settings cover frequency, radius, cooldowns, sleep, reinforcements, costs and rewards.
- During Visitors, blasts leave your home intact. You can protect buildings in any other event too. Gravity islands still rise and return to their original positions.

### How to enchant your gear

Every win gives you **one free level I use** of that event’s enchantment. Free uses stack. Open the purple bookmark in your bestiary, pick the event, select **Enchant** and choose a compatible item. Spend XP and lapis lazuli to upgrade **Seismic Impact to level II** and the other seven enchantments to **level III**.

[See the eight enchantments in action](https://hardcore-creepers-wiki.vercel.app/en/libro/#powers)

### Gravity and storms

- Singularities pull you into a vortex, teleport faster and no longer hiss on activation. G-Force prevents jumping inside the vortex. Gravity pulls through walls. Ender pearls still work. Breaking line of sight behind solid cover also counts toward the escape challenge.
- Ground wells in both gravity events grow from 3 to 5 blocks in radius and stay at least 12 blocks apart. Only the one-block core deals damage after the initial 5-second warning. Jump from the center to escape in the direction you face unless a Singularity is holding you.
- Pulses lift players, mobs and islands with collision on all sides. In The Collapse, islands hover for about 20 seconds and fall at different times. They can crush you. Lifted terrain is restored. Recharge Seismic Impact by walking 16 blocks or landing three fully charged hits on hostiles.
- In The Collapse, Tempests can blink up to 3 blocks forward and mark future strikes away from their blast. Faster Singularities trigger at 5 blocks and expand their field from 16 to 32. A direct Tempest strike charges the core, turning the violet burst electric cyan.

### Combat, bestiary and rewards

In the [interactive wiki](https://hardcore-creepers-wiki.vercel.app/en/bestiario/), choose an event, change your equipment and compare damage at 3, 5 and 8 blocks. During The Collapse, charge the Singularity to see what happens after a lightning strike.

- Blast damage for all 11 variants now accounts for day, range and cover across Vanilla, Advanced and Hardcore, with progression through day 150. The bestiary estimates ordinary blast damage with your current gear and shows local spawn odds during events. [Event multipliers](docs/PERSONALIZACION.md#daño-directo-de-los-eventos) replace the usual Hardcore bonus for featured variants. Lightning, gas and terrain damage have separate rules.
- Replacing Protection IV with **Blast Protection IV** reduces remaining blast damage by **16%, 32%, 48% or 64%** with one through four pieces, equally for all variants.
- Frontal shields let through 50% of Stalker damage and 90% of Demolisher damage. Bulwark V brings those numbers down to 25% and 65%. Presets recognize old defaults. Custom keeps your settings.
- The bestiary tracks attempts, deaths and wins. Previously claimed one-time rewards stay claimed.
- **59 achievements**, up from 43, include eight event victories, four mastery challenges, three new secrets and **End Chronicler**. The bestiary and advancements share progress. Fixed credit for shots, whirlwind crossings, cave routes, flashes and multi-target hits.
- Win each enabled and attainable event once to earn 20 levels, 64 lapis lazuli and a personal certificate with the dates of your first victories. Your journal keeps its history when the settings change.
- Witness each event to unlock its painting, even if you die. Each painting has a separate seven-day replacement timer.
- Your first victory in each global event unlocks a miniature rain cloud with lightning, the violet disk of The Event Horizon or the blue core of The Collapse. Each floats above a stone trophy base with a gold plaque recording your name and the day.
- One of the new secret achievements awards the original 2:40 record **After the Thunder**. Bells, strings and percussion weave in the pulses and cracks of The Collapse.
- Floating islands restore the terrain at the simulation boundary. Fixed an invisible collision that could persist after a chunk reloaded.
- Variants get an unlock notice and a debut-day spawn boost. The bestiary shows debuts and local odds. Hunter and Kamikaze outlines are configurable.

### Sky and sound

- Each event has its own music. Global events share a phase display and countdown. Music, sky openings and pulses follow the event clock. Music stops when you leave the world.
- The Eternal Storm covers the sky with three moving cloud layers that evolve with each phase. In The Collapse, clouds pass in front of the rift and black hole. Client options cover clouds, flashes, particles and audio.
- Fixed sideways sky sway when walking or sprinting in all six custom skies while preserving normal camera movement. Dense Corruptor fog also hides event skies.

### The new event guide

- [Check the calendar](https://hardcore-creepers-wiki.vercel.app/en/fenomenos/) for featured creepers, combat times and upgrade costs. Look for the floating islands beneath the violet disk and the blue core behind the clouds in the two gravity events’ artwork.
- [Compare spawn chances](https://hardcore-creepers-wiki.vercel.app/en/dias/) by day, biome and weather. Move the distance slider in a creeper’s damage tab to see the impact in health points and hearts.
- [Open the book guide](https://hardcore-creepers-wiki.vercel.app/en/libro/) to see all eight enchantments in action and listen to both records. [Track achievements](https://hardcore-creepers-wiki.vercel.app/en/logros/) in your browser with secrets listed last.

</details>

## 2.1.0 — Tras tu rastro

2026-12-19 · [GitHub Releases](https://github.com/thiagosalaberryj-bit/hardcore-creepers/releases/tag/v2.1.0) · [Wiki](https://hardcore-creepers-wiki.vercel.app/)

El Corruptor explotó y ya saliste de la nube. ¿Por qué te siguen buscando los zombis del otro lado de la pared? Ahora pueden seguir tu olor. Buscá agua.

### Combate

- **Corruptor.** La explosión forma una calavera de humo y una nube violeta que se expande en 0,7 segundos. El gas sigue el relieve, baja al cráter y dobla en las esquinas. Alcanza hasta 32 bloques en terreno abierto y hasta 64 de recorrido en pasos de hasta cinco bloques de ancho.
- **Dentro de la nube.** El gas ya no aplica Lentitud. El humo cruza la pantalla y el siseo se apaga al disiparse. El gas renueva Hambre IV y las demás penalizaciones en jugadores de supervivencia y criaturas pacíficas. Los enemigos son inmunes al gas.
- **Terreno.** El Corruptor conserva los bloques por defecto. Si tu configuración anterior permitía romperlos, poné `terrainDamage = false` en `[corruptor.abilities]` para protegerlos.
- **Olor.** Los enemigos pueden rastrearte hasta a 100 bloques, incluso sin verte. Metete en agua para borrar la marca. La leche no la quita. Si ya están cerca, todavía pueden detectarte por sus propios medios.
- **Antídoto y Tierra contaminada** cuentan el tiempo según el recorrido real del gas. El humo puede alcanzarte al fondo de un túnel y una pared cerrada puede protegerte aunque estés cerca de la explosión.
- **Cazador.** Si te pierde de vista, puede olfatear pisadas de los últimos tres segundos a 16 bloques o menos. Cada intento tiene un 35 % de probabilidad de seguir una pista. Alejate agachado para dejar de marcar el camino.
- **Tempestad.** Cada descarga inflige 3 corazones de daño antes de la protección. A 5 bloques o menos y sin cobertura, la descarga final se suma a la explosión. Con la IA por variante, sigue intentando saltos laterales incluso al alcanzar las cinco cargas.

### Bestiario y recompensas

- Atributos, Habilidades, Hábitat y Diario comparten una fila de iconos. La pestaña activa se amplía. Los marcadores, las barras de progreso y el historial de encuentros se leen mejor.
- Estadísticas separa bajas y muertes en dos columnas. Los nombres desconocidos siguen ocultos y las cifras por variante se revelan al estudiarla.
- **Cobrar premio** aparece en la página del logro. Podés reponer el diploma, el cuadro, el disco y cada trofeo después de **7 días del mundo** desde el último cobro o reposición de esa pieza. Necesitás espacio libre y no llevarla encima. La experiencia y los materiales se entregan una sola vez.
- Para conseguir el diploma, estudiá todas las variantes habilitadas y abrí **Logros → Descubrimiento → Experto en explosivos**.

### Wiki

- **Ajustes** se divide en cuatro pestañas. En **Perfiles** podés comparar la dificultad y copiar el comando. **En el juego** separa las opciones de imagen y sonido de las del mundo. **Comandos** permite buscar por acción o variante. **Archivos** reúne el generador TOML y la ubicación de cada archivo.
- El generador permite ajustar el radio del gas del Corruptor, su alcance en túneles y su duración. Al cambiar de pestaña se conservan la selección y los valores que estás probando.
- Las once variantes tienen videos en sus biomas preferidos. El Demoledor muestra el cráter en tierras baldías y Singularidad muestra su crecimiento, las ondas gravitacionales y el colapso en colinas de grava.
- La guía del libro incluye capturas nuevas de Progresión en español e inglés. La prueba de Baluarte compara dos escudos contra el Acechador a tres bloques.

### Actualización desde 2.0.x

Hacé una copia del mundo, conservá tus archivos TOML y reemplazá el JAR en cliente y servidor. En `[corruptor.abilities]`, los valores predeterminados son `abilityRange = 32`, `tunnelRange = 64` y `cloudTicks = 600`. Si tu archivo ya tenía `cloudTicks = 300`, cambialo a `600` para usar la nueva duración base. Con 600 ticks la nube dura **16,5 s en Vanilla, 23,4 s en Avanzado y 30 s en Hardcore y Personalizado**.

En Vanilla, Avanzado y Hardcore, las combinaciones anteriores de radio y Hambre (6 e III, 9 e IV o 16 e IV) pasan a 32 bloques y Hambre IV. Personalizado conserva los ajustes guardados.

<details>
<summary>English · On Your Trail</summary>

The Corruptor exploded and you made it out of the cloud. Why are the zombies behind that wall still coming for you? They can follow your scent. Find water.

### Combat

- **Corruptor.** The explosion forms a skull of smoke and a purple cloud that spreads in 0.7 seconds. Gas follows the terrain, sinks into craters and turns corners. It reaches up to 32 blocks in the open and travels up to 64 blocks through passages five blocks wide or narrower.
- **Inside the cloud.** The gas no longer applies Slowness. Smoke drifts across your screen and the hiss fades as the gas clears. The gas refreshes Hunger IV and other penalties on Survival players and passive mobs. Hostile mobs are immune to the gas.
- **Terrain.** The Corruptor now leaves blocks intact by default. If your existing configuration allows block damage, set `terrainDamage = false` under `[corruptor.abilities]` to protect them.
- **Corruptor’s Scent.** Enemies can track you from up to 100 blocks away, even without line of sight. Enter water to wash off the scent. Milk won’t remove it. Nearby enemies can still spot you normally.
- **Antidote and Tainted Ground** now track actual gas exposure, including the far end of a tunnel and shelter behind a sealed wall.
- **Hunter.** After losing sight of you, it can sniff out footprints left in the last three seconds within 16 blocks. Each attempt has a 35% chance of picking up a trail. Sneak away to stop leaving tracks.
- **Tempest.** Each strike deals 3 hearts of damage before protection. Within 5 blocks and without cover, the final strike adds to the explosion damage. With variant AI enabled, the Tempest keeps attempting sideways jumps even after reaching five charges.

### Bestiary and rewards

- Stats, Abilities, Habitat and Journal share a row of icons. The active tab expands. Bookmarks, progress bars and encounter history are easier to read.
- Statistics shows kills and deaths in separate columns. Undiscovered names stay hidden. Study a variant to reveal its counts.
- **Claim reward** is on the achievement page. You can replace your diploma, painting, disc and each trophy **7 in-game days** after you last claimed or replaced that item. Leave a free slot and make sure you aren’t carrying it. Experience and materials are awarded only once.
- To earn the diploma, study every enabled variant and open **Achievements → Discovery → Explosives Expert**.

### Wiki

- **Settings** now has four tabs. Use **Profiles** to compare difficulty and copy a command. **In game** separates local visuals and audio from world settings. **Commands** lets you search by action or variant. **Files** brings together the TOML generator and file locations.
- The generator now covers the Corruptor’s gas radius, tunnel range and duration. Switching tabs preserves your selection and the values you’re testing.
- All eleven variants have videos in their preferred biomes. See the Demolisher’s crater in the Badlands and watch the Singularity grow, emit gravity waves and collapse in the Windswept Gravelly Hills.
- The book guide includes new Growth screenshots in Spanish and English. The Bulwark test compares two shields against a Stalker at three blocks.

### Upgrading from 2.0.x

Back up your world, keep your TOML files and replace the JAR on both client and server. The defaults under `[corruptor.abilities]` are `abilityRange = 32`, `tunnelRange = 64` and `cloudTicks = 600`. If your file already contains `cloudTicks = 300`, change it to `600` to use the new base duration. At 600 ticks the cloud lasts **16.5 s on Vanilla, 23.4 s on Advanced and 30 s on Hardcore and Custom**.

On Vanilla, Advanced and Hardcore, previous radius and Hunger combinations (6 and III, 9 and IV or 16 and IV) become 32 blocks and Hunger IV. Custom keeps your saved settings.

</details>

## 2.0.2 — Bestiario adaptable

2026-12-17 · [GitHub Releases](https://github.com/thiagosalaberryj-bit/hardcore-creepers/releases/tag/v2.0.2) · [CurseForge](https://www.curseforge.com/minecraft/mc-mods/hardcore-creepers/files/10380394)

- Desactivar una variante oculta su ficha, su silueta y sus logros exclusivos. Las variantes de días futuros conservan su lugar.
- El descubrimiento, la maestría, los desafíos de grupo y el museo se adaptan al mundo. Se elimina el ajuste manual de maestría.
- Al reactivar una variante recuperás el historial y los premios pendientes. Los premios cobrados siguen registrados.
- La wiki incorpora un simulador de logros y explica cómo ajustar la accesibilidad desde el juego.

**Actualización.** Desde 2.0.0 o 2.0.1, conservá los archivos TOML. El progreso guardado se adapta al cargar el mundo.

<details>
<summary>English · Adaptive Bestiary</summary>

- Disabling a variant hides its entry, silhouette and exclusive achievements. Variants scheduled for later days keep their place.
- Discovery, mastery, group challenges and the museum adjust automatically. This replaces the manual mastery setting.
- Re-enabling a variant restores its history and pending rewards. Claimed rewards stay claimed.
- The wiki now previews achievement requirements for your world and explains the in-game accessibility controls.

**Upgrade.** Keep your TOML files when upgrading from 2.0.0 or 2.0.1. Saved progress adjusts when the world loads.

</details>

## 2.0.1 — Pulido y accesibilidad

2026-12-16 · [GitHub Releases](https://github.com/thiagosalaberryj-bit/hardcore-creepers/releases/tag/v2.0.1) · [CurseForge](https://www.curseforge.com/minecraft/mc-mods/hardcore-creepers/files/10367712)

- El Flashbang admite un destello oscuro con partículas atenuadas y un control de volumen independiente para el pitido. La duración del efecto se conserva.
- Podés evitar que una variante destruya bloques sin alterar el daño a jugadores ni el comportamiento de otros enemigos.
- La opción de maestría adaptada permite excluir variantes deshabilitadas de los logros de descubrimiento 3 a 7 y del museo.

**Actualización.** Los valores iniciales mantienen el comportamiento de 2.0.0. Se conservan los identificadores del mundo, las once variantes, los 43 logros y los protocolos de red.

<details>
<summary>English · Polish & Accessibility</summary>

- Flashbang has a dark overlay with reduced particles and an independent ringing volume control. Effect duration stays the same.
- Turn off block destruction per variant while keeping player damage and other mobs unchanged.
- Optional adaptive mastery excludes disabled variants from discovery goals 3–7 and the museum.

**Upgrade.** Defaults preserve 2.0.0 behavior. World identifiers, all eleven variants, 43 achievements and network protocols remain unchanged.

</details>

## 2.0.0 — El bestiario

2026-12-14 · [GitHub Releases](https://github.com/thiagosalaberryj-bit/hardcore-creepers/releases/tag/v2.0.0) · [CurseForge](https://www.curseforge.com/minecraft/mc-mods/hardcore-creepers/files/10316111)

- Fabricá el bestiario con un libro y una unidad de pólvora. Consultá encuentros, probabilidades locales y daño estimado con tu equipo.
- Singularidad se desbloquea el día 24. Cortá la línea de visión para escapar del campo gravitatorio. El Kamikaze ahora salta hacia tu posición.
- Baluarte I–V mejora la protección frontal del escudo. Completá 43 logros, reuní 11 trofeos y consultá la nueva wiki bilingüe.

**Actualización.** Conservá tu perfil y retirá el antiguo datapack independiente si todavía lo usás. Un mundo avanzado puede desbloquear varias variantes al cargar.

<details>
<summary>English · The Bestiary Update</summary>

- Craft the bestiary with one book and one gunpowder. Check encounter history, local spawn chances and estimated damage with your gear.
- Singularity unlocks on day 24. Break line of sight to escape its pull. The Kamikaze now leaps toward your position.
- Bulwark I–V improves frontal shield protection. Earn 43 achievements, collect 11 trophies and explore the bilingual wiki.

**Upgrade.** Keep your profile and remove the old standalone datapack if present. Older worlds may unlock several variants at once.

</details>

<details>
<summary>Notas detalladas de la versión 2.0.0</summary>

#### Escudos y Baluarte

- El escudo levantado de frente bloquea una parte del impacto antes de aplicar la armadura. Las habilidades especiales, como la nube del Corruptor, siguen activas.
- **Baluarte I–V** suma 5 puntos porcentuales por nivel, hasta el 100 %. Podés encantar un escudo o un libro en la mesa, comerciar con bibliotecarios y encontrar libros en mazmorras y bibliotecas de fortalezas. Combiná dos IV en el yunque para llegar a V. Es compatible con Irrompibilidad y Reparación.
- El libro calcula el daño según el escudo en mano. La wiki permite comparar el impacto con y sin bloqueo. El servidor puede ajustar `shieldBlock` en las habilidades de cada variante.

| Variante | Escudo normal | Baluarte V |
|---|---:|---:|
| Normal | 100 % | 100 % |
| Acechador | 65 % | 90 % |
| Emboscador | 50 % | 75 % |
| Demoledor | 5 % | 30 % |
| Flashbang | 100 % | 100 % |
| Kamikaze | 40 % | 65 % |
| Cazador | 35 % | 60 % |
| Corruptor | 30 % | 55 % |
| Fantasma | 50 % | 75 % |
| Tempestad | 10 % | 35 % |
| Singularidad | 15 % | 40 % |

#### Kamikaze

- Durante la persecución deja una estela que dura 3 segundos e inflige un corazón por segundo antes de defensas. Las llamas no se acumulan, no se propagan y no encienden bloques.
- Entre 7 y 10 bloques toma impulso durante 0,8 segundos. Salta hacia el lugar donde estabas al oír el aviso y explota al aterrizar. Puede elevarse hasta 5 bloques sobre el punto de partida. Si salta desde una altura, calcula una caída más larga.

#### Antes de actualizar

- Hacé una copia del mundo e instalá la misma versión en el cliente y el servidor. Si conservás el antiguo datapack por separado, retiralo antes de abrir la copia. Improved Mobs sigue siendo opcional.
- Se conservan el perfil y el tiempo acumulado. En mundos avanzados pueden desbloquearse varias variantes de inmediato. El diario registra los encuentros a partir de la actualización.
- Los ajustes ya guardados en el servidor se respetan. Si tu mundo tenía un mínimo del 15 % de normales, conservá ese valor o ajustá `progression.minimumNormal` a 9 para usar el nuevo mínimo.

#### Un libro para cada jugador

- Abrilo con clic derecho. La portada indica el día, la dificultad, el perfil y el próximo desbloqueo. El mundo sigue en marcha mientras leés.
- Avistá una variante para identificarla, derrotala para revelar sus atributos y consejos, y conseguí tres bajas para estudiarla y abrir su desafío. El progreso se conserva aunque pierdas el libro.
- Las once fichas incluyen modelos giratorios, habilidades y hábitats. Consultá la probabilidad de aparición en tu ubicación y cómo influyen el bioma y el clima.
- En **Atributos** podés comparar la vida, velocidad, potencia y mecha. Revisá el daño estimado a 3, 5 y 8 bloques con tu equipo o sin armadura ni escudo.
- El diario guarda bajas, muertes y las fechas del primer y último encuentro. El libro y el laboratorio están disponibles en español e inglés.

#### Singularidad

- La décima variante especial empieza al 40 % del tamaño normal. De forma predeterminada, activa la mecha a 12 bloques y crece hasta el 210 % en cinco segundos si tiene espacio.
- Durante la carga, atrae en espiral a los jugadores visibles en un radio de 16 bloques y aplica Lentitud III. Podés cortar la línea de visión o escapar con una perla de ender.
- Al terminar la mecha, el creeper se encoge hasta desaparecer. El agujero negro se abre, se comprime y provoca un único impacto con empuje hacia afuera. La secuencia completa dura 1,9 segundos. La onda de polvo violeta que queda sobre el cráter es visual.
- Tres logros ponen a prueba tu manejo de la espada, la perla y el arco.

#### Calendario y dificultad

Los dos primeros días solo aparecen creepers normales. Dormir adelanta el calendario. Cada fecha habilita una variante que gana peso durante sus dos primeros días. La aparición depende también del bioma, el clima y los ajustes del mundo.

| Día | 3 | 4 | 6 | 8 | 10 | 12 | 15 | 18 | 21 | 24 |
|---|---|---|---|---|---|---|---|---|---|---|
| Variante | Acechador | Emboscador | Demoledor | Flashbang | Kamikaze | Cazador | Corruptor | Fantasma | Tempestad | Singularidad |

En Avanzado, en llanuras despejadas, la probabilidad de especiales llega al 7 % el día 3, al 50 % el día 21 y al 91 % el día 50. Los normales siguen apareciendo.

Cada variante empieza a mejorar desde su desbloqueo. Con el ritmo predeterminado, estos son los cambios máximos sobre sus valores iniciales en cada perfil.

| Perfil | Día del tope | Puntos de dificultad | Vida | Daño | Velocidad | Mecha |
|---|---:|---:|---:|---:|---:|---:|
| Vanilla | 77 | 100 | +10 % | +5 % | Sin cambio | Sin cambio |
| Avanzado | 104 | 175 | +25 % | +15 % | +5 % | Sin cambio |
| Hardcore | 150 | 250 | +40 % | +25 % | +10 % | −5 % |

- Personalizado permite ajustar los cuatro cambios. Flashbang conserva su vida base y las mechas de un segundo o menos mantienen su duración.
- Desactivá el aumento del daño con `/function hc5:config/escalado_dano_off` o restauralo con `/function hc5:config/escalado_dano_on`. El ajuste se guarda por mundo.
- El Demoledor tiene un daño inicial menor en Vanilla. El aviso del Flashbang también se oye en creativo con visión directa a 12 bloques o menos si no tiene un objetivo de supervivencia.

#### 43 logros y 11 trofeos

- El marcador dorado reúne los objetivos por categoría. Los tres secretos empiezan con una pista. Cobrá los premios una vez por jugador con espacio en el inventario. La configuración predeterminada reparte 458 niveles en total, además de objetos.
- Cada variante tiene un trofeo con icono propio, pedestal dorado y contador de bajas. Apuntá a la figura o a la placa para ver el dueño y la cantidad exacta sin agacharte.
- «Experto en explosivos» entrega un diploma personal. Podés reponerlo desde el libro sin volver a cobrar los niveles. La pestaña de creativo reúne los 16 objetos del mod.
- «David contra Goliat» requiere el golpe final con espada. «Intocable» exige diez bajas seguidas, incluida una de un especial, sin recibir daño de creepers. Para «¿Otra vez vos?» recibí daño de cinco explosiones de una misma variante sin bloquear. En cada ocasión tenés que quedar con dos corazones o menos y sobrevivir cinco segundos.

#### Wiki y recursos

- El libro verde del bestiario es el nuevo logo del mod, el repositorio y la wiki. Cada sección tiene un paisaje animado y cada ficha tiene su propia dirección en español e inglés.
- En la [wiki bilingüe](wiki/README.md) podés ver las once explosiones y comparar dos variantes según el día, el perfil, la distancia y el escudo.
- En **El libro** hay ejemplos de trofeos y dos videos sincronizados del Corruptor a tres bloques. Compará cuánta vida te queda con un escudo normal y con Baluarte V.
- Consultá las probabilidades de aparición y usá la guía de comandos y el asistente de configuración. Las listas de logros e instalación se guardan en el navegador.
- El disco «Punto de fuga» es una de las tres recompensas secretas. En la wiki podés escucharlo mientras recorrés las secciones.
- Las funciones del datapack vienen incluidas en el mod.

</details>

## 1.5.0 — Perfiles de dificultad e idiomas

2026-12-12 · [GitHub Releases](https://github.com/thiagosalaberryj-bit/hardcore-creepers/releases/tag/v1.5.0) · [CurseForge](https://www.curseforge.com/minecraft/mc-mods/hardcore-creepers/files/10256062)

- Elegí Vanilla, Avanzado, Hardcore o Personalizado con `/hc5_profile`. Cada perfil ajusta el combate y el ritmo de progresión.
- El Tempestad acorta la mecha tras cada reactivación consecutiva. La explosión del Demoledor levanta escombros y una columna de humo.
- El laboratorio, los avisos y los nombres del mod siguen el idioma de cada jugador en español e inglés.

**Actualización.** Se conserva la configuración existente. Para usar la nueva mecha de cuatro segundos, fijá `fuseTicks = 80` en `[tempestad]`.

<details>
<summary>English · Difficulty profiles and languages</summary>

- Choose Vanilla, Advanced, Hardcore or Custom with `/hc5_profile`. Profiles tune combat and progression.
- Tempest shortens its fuse on successive activations. Demolisher blasts throw debris into a column of smoke.
- The lab, notifications and mod names follow each player’s language in English and Spanish.

**Upgrade.** Existing settings carry over. To use the new four-second fuse, set `fuseTicks = 80` under `[tempestad]`.

</details>

<details>
<summary>Notas detalladas de la versión 1.5.0</summary>

#### Balance por mundo

- Elegí Vanilla (10 corazones), Avanzado (20), Hardcore (30) o Personalizado al iniciar un mundo o con `/hc5_profile`. Los corazones indican para qué jugador está pensado el perfil. Tu vida y tu armadura se mantienen.
- Los perfiles ajustan el daño, la vida de los creepers, la potencia de explosión, la cobertura, los efectos, las apariciones y la progresión. Las partidas existentes conservan su configuración y su progreso en Personalizado.
- En los tres perfiles predefinidos, el Acechador tiene un alcance máximo de 48 bloques. El Emboscador deja de cegar y el Kamikaze y el Fantasma dejan de ralentizar con sus habilidades de proximidad.

#### Tempestad y Demoledor

- La mecha del Tempestad dura 4 segundos por defecto. Cada reactivación consecutiva resta medio segundo hasta un mínimo de 2. Recupera la duración inicial tras 5 segundos sin persecución cercana y con la mecha apagada.
- Los rayos siguen el tiempo restante incluso si interrumpís la mecha. Un aro celeste y tres signos rojos junto al nombre avisan del último medio segundo.
- Con la IA por variante, el Tempestad sigue intentando saltos laterales de 5 bloques después de alcanzar las cinco cargas. Las descargas posteriores no añaden velocidad ni daño eléctrico.
- El Demoledor genera una onda rápida de humo, fragmentos del terreno y una nube en forma de hongo. El polvo queda sobre el suelo hasta que se disipa la nube. La explosión suena más grave y el temblor de cámara es opcional.

#### Idiomas y laboratorio

- Nombres, avisos, descripción de NeoForge y laboratorio en español e inglés según el idioma de cada jugador. Se conservan los comandos existentes.
- El laboratorio incorpora el selector de balance, una cuenta regresiva para el Tempestad en combate y un kit de 10, 20 o 30 corazones con la misma armadura.

#### Al actualizar

- Instalá la misma versión en cliente y servidor. Improved Mobs sigue siendo opcional.
- Si tu configuración anterior conserva otra duración de mecha, usá `fuseTicks = 80` en `[tempestad]` para empezar con 4 segundos.

</details>

## 1.4.0 — Tácticas de persecución

2026-12-12 · [GitHub Releases](https://github.com/thiagosalaberryj-bit/hardcore-creepers/releases/tag/v1.4.0) · [CurseForge](https://www.curseforge.com/minecraft/mc-mods/hardcore-creepers/files/10250831)

- Cada creeper tiene una táctica propia. El Emboscador espera entre hojas y el Cazador investiga dónde te vio por última vez.
- El Tempestad puede cambiar de flanco al cargarse. El Corruptor intenta interceptarte si corrés de costado.
- Usá `/hc5_ia` en un mundo de prueba para comparar las persecuciones con las de la 1.3.0.

**Actualización.** Las tácticas vienen activadas. Podés recuperar la persecución anterior desde **Ajustes del mundo → Inteligencia artificial**.

<details>
<summary>English · Pursuit tactics</summary>

- Each creeper has its own tactics. Ambushers wait in foliage and Hunters search your last known position.
- Tempest can switch flanks when charging. Corruptor tries to intercept players running sideways.
- Use `/hc5_ia` in a test world to compare pursuit behavior with 1.3.0.

**Upgrade.** Tactics are enabled by default. Restore the previous pursuit behavior under **World settings → Artificial intelligence**.

</details>

<details>
<summary>Notas detalladas de la versión 1.4.0</summary>

#### Una táctica para cada creeper

- **Normal y Acechador.** Reaccionan más rápido al verte. Los normales se separan cuando persiguen juntos al mismo jugador. El Acechador se abre en diagonal y va directo al acercarse.
- **Emboscador.** Puede esperar hasta 3 segundos entre las hojas. Si te acercás o lo golpeás, sale de su escondite.
- **Demoledor.** Si te vio y queda bloqueado junto a un muro durante 1,5 segundos, puede encender la mecha. Requiere la mecha no cancelable.
- **Cazador.** Tiene que verte para iniciar la persecución. Su nombre se distorsiona y aparece el aviso rojo **TE VIO**. Si te escondés, busca el último lugar donde te vio durante 5 segundos por defecto. Si volvés a asomarte, retoma la persecución.
- **Kamikaze.** Entre 7 y 3 bloques de distancia puede acelerar un 45 % durante 0,6 segundos. Un sonido y una estela de llamas anuncian la embestida sin incendiar el terreno.
- **Fantasma y Corruptor.** El Fantasma alterna diagonales mientras está invisible. El Corruptor intenta interceptarte si corrés de costado.
- **Tempestad.** Al cargarse puede desaparecer brevemente y reaparecer 5 bloques a un costado. Si no hay un destino seguro, conserva la carga y sigue a pie. Las cargas se repiten cada 4 segundos por defecto, hasta un máximo de cinco.
- **Flashbang.** Puede detectarte detrás de obstáculos y rodearlos para seguirte. Al elegir entre jugadores cercanos, da prioridad a quien está en combate.

#### Configuración y laboratorio

- Las tácticas vienen activadas. En **Ajustes del mundo → Inteligencia artificial** podés volver a la persecución de la 1.3.0. También podés desactivar cada táctica por separado en las habilidades de la variante.
- Ajustá el tiempo de búsqueda del Cazador entre 1 y 30 segundos y el intervalo de carga del Tempestad entre 3 y 5 segundos.
- En un mundo de prueba con comandos, usá `/function hc5:lab/preparar`, luego `/function hc5:lab/supervivencia` y abrí `/hc5_ia`. Compará las diez variantes con la versión anterior y probá los escenarios con hojas, muro y pasillo. Los bloques colocados permanecen en el mundo.

Instalá la misma versión en cliente y servidor. Improved Mobs sigue siendo opcional.

[Guía de IA](docs/IA.md) · [Guía de ajustes](docs/PERSONALIZACION.md)

</details>

## 1.3.0 — Personalización y hábitats

2026-12-12 · [GitHub Releases](https://github.com/thiagosalaberryj-bit/hardcore-creepers/releases/tag/v1.3.0) · [CurseForge](https://www.curseforge.com/minecraft/mc-mods/hardcore-creepers/files/10238290)

- Configurá progresión, atributos y habilidades por variante desde el menú del juego. Cada jugador controla sus partículas y volumen.
- El clima, el bioma y la dimensión influyen en las apariciones. Las bajas pueden otorgar pólvora adicional.
- El Tempestad acumula hasta cinco cargas y el polvo violeta del Corruptor marca el área de su nube.

**Actualización.** Las variantes aparecen por defecto en el Overworld. El administrador controla las reglas compartidas en servidores.

<details>
<summary>English · Customization and habitats</summary>

- Tune progression, stats and abilities in the game menu. Players control their own particle and volume settings.
- Weather, biome and dimension influence spawns. Kills can grant extra gunpowder.
- Tempest builds up to five charges. Purple dust marks the area covered by a Corruptor cloud.

**Upgrade.** Variants default to the Overworld. Server administrators control shared settings.

</details>

<details>
<summary>Notas detalladas de la versión 1.3.0</summary>

#### Personalización

- Abrí **Esc → Mods → Hardcore Creepers → Configurar** en una partida individual. Podés ajustar el avance de la dificultad, sus límites y el momento en que aparecen nuevas variantes.
- Elegí qué variantes participan del sorteo y ajustá sus estadísticas, habilidades, mecha, empuje y daño a través de cobertura. En multijugador, el administrador controla los ajustes del mundo.
- Cada jugador puede cambiar la cantidad, tamaño, duración y color de las partículas de cada explosión, además de su volumen.

#### Biomas y recompensas

- Las variantes desbloqueadas tienen biomas preferidos. Un Emboscador es más probable en un bosque y un Kamikaze en el desierto. Ambos pueden aparecer en otros biomas. Los pesos se pueden ajustar por clima, bioma y dimensión.
- Por defecto se asignan variantes solo en el Overworld. Habilitar otra dimensión requiere que allí también haya creepers disponibles.
- Al matar a un creeper, el jugador puede recibir de 0 a 4 unidades de pólvora adicionales según la variante. El botín conserva la tirada de Saqueo. Las detonaciones no otorgan la bonificación.

#### Combate

- El Tempestad acumula hasta cinco cargas de velocidad y pierde la bonificación tras cinco segundos sin perseguir a un jugador cercano. Cada carga nueva causa 1 punto de daño base a jugadores visibles a cinco bloques o menos. Los rayos de la mecha son visuales y las descargas no generan fuego.
- El polvo violeta del Corruptor delimita la zona de efecto. Se ocultan los remolinos de poción de las nubes de los creepers administrados.

Usá la misma versión en cliente y servidor. Improved Mobs sigue siendo opcional. Consultá la [guía de ajustes](docs/PERSONALIZACION.md) y la [guía visual de variantes](docs/VARIANTES.md).

</details>

## 1.2.0 — Explosiones por variante

2026-12-11 · [GitHub Releases](https://github.com/thiagosalaberryj-bit/hardcore-creepers/releases/tag/v1.2.0) · [CurseForge](https://www.curseforge.com/minecraft/mc-mods/hardcore-creepers/files/10234359)

- Las diez variantes tienen efectos propios, desde la calavera de humo del Corruptor hasta el anillo de fuego del Kamikaze.
- El cliente ajusta la cantidad de partículas a las preferencias gráficas y la escala visual a la potencia de la explosión.

**Actualización.** Se conservan el daño, el empuje, la destrucción de bloques, los sonidos y las habilidades de la 1.1.0.

<details>
<summary>English · Distinct explosions</summary>

- Each of the ten variants has distinct effects, from the Corruptor’s smoke skull to the Kamikaze’s ring of fire.
- The client scales particle counts with graphics settings and visual size with explosion power.

**Upgrade.** Damage, knockback, block destruction, sounds and abilities carry over from 1.1.0.

</details>

<details>
<summary>Notas detalladas de la versión 1.2.0</summary>

#### Explosiones por variante

- **Normal.** El destello inicial aparece por encima del suelo y se expande en una nube gris. Se ve incluso con la destrucción de bloques desactivada o con las partículas al mínimo.
- **Corruptor.** Una calavera de humo violeta se forma sobre el cráter, flota durante un segundo y se disipa. El polvo a ras del suelo sigue marcando la zona de efecto.
- **Kamikaze.** Un anillo de fuego se expande cerca del suelo mientras las brasas suben en arco y dejan estelas de humo. El efecto no incendia bloques.
- **Acechador y Emboscador.** El Acechador deja trazos dorados bajos. El Emboscador levanta polvo verde y hojas que giran al caer.
- **Cazador y Fantasma.** El Cazador produce tres pares de barridos rojos. Las llamas de alma del Fantasma son un 65 % más grandes durante la explosión y se dispersan hacia afuera.
- **Demoledor y Tempestad.** El Demoledor levanta una columna central de humo. Tempestad deja una espiral de chispas que permanecen entre 1,2 y 1,7 segundos.
- **Flashbang.** La detonación muestra un destello blanco y chispas breves.

#### Rendimiento y compatibilidad

- El cliente genera las animaciones con partículas de Minecraft. El tamaño visual crece con la potencia efectiva hasta 16. Con las partículas reducidas se emiten menos efectos. Con las mínimas se conservan el centro y tres bocanadas, sin calavera ni anillo de fuego.
- Se mantienen el daño, el empuje, la destrucción de bloques, las habilidades y los sonidos de la versión 1.1.0. En multijugador usá la misma versión del mod en el cliente y en el servidor.

</details>

## 1.1.0 — Flashbang y ajustes de combate

2026-12-11 · [GitHub Releases](https://github.com/thiagosalaberryj-bit/hardcore-creepers/releases/tag/v1.1.0) · [CurseForge](https://www.curseforge.com/minecraft/mc-mods/hardcore-creepers/files/10223558)

- El Flashbang avisa desde la dirección en que se acerca y provoca un destello y un pitido al detonar.
- Cambian las mechas del Acechador y del Tempestad, los efectos del Emboscador y el Corruptor y el empuje de las explosiones.
- Las apariciones comprueban el espacio disponible para evitar que los creepers grandes queden atrapados.

**Actualización.** Las configuraciones anteriores conservan sus mechas. Los nuevos valores de `fuseTicks` son `40` para Acechador y `60` para Tempestad.

<details>
<summary>English · Flashbang and combat changes</summary>

- Flashbang gives a directional warning as it approaches, then blinds nearby players and leaves a ringing sound.
- Stalker and Tempest fuses, Ambusher and Corruptor effects, and explosion knockback have changed.
- Spawn checks use the full collision box to keep larger creepers from getting stuck.

**Upgrade.** Existing configurations keep their fuse times. New `fuseTicks` defaults are `40` for Stalker and `60` for Tempest.

</details>

<details>
<summary>Notas detalladas de la versión 1.1.0</summary>

#### Nueva variante

- **Flashbang.** Tiene 1 punto de vida, corre al triple de la velocidad de un Creeper normal y detona tras una mecha de 0,25 segundos. Hace poco daño y conserva el terreno. Le corresponde el 20 % de los sorteos de variantes especiales.
- Su aviso direccional empieza cuando detecta a un jugador, aunque siga buscando una ruta. Sube de volumen al acercarse y, a 20 bloques o menos, se repite cinco veces por segundo.
- Al detonar, deslumbra a los jugadores expuestos en un radio de 5 bloques y les deja un pitido continuo durante 5 segundos. El destello cubre la mira y el chat desde el primer instante y se desvanece durante el último segundo.

#### Cambios de combate

- **Tempestad.** A 20 bloques o menos de su objetivo, el intervalo entre ráfagas baja de 2,4 a 0,65 segundos. Con los valores predeterminados, tras 10 segundos de persecución cercana su mecha cancelable baja de 3 a 1 segundo. Los rayos también se aceleran durante la mecha. Cancelar la detonación conserva el tiempo acumulado, que se reinicia tras 5 segundos fuera de persecución cercana.
- El Tempestad desprende más chispas con cada carga de velocidad. Los rayos de los anillos son silenciosos.
- **Acechador.** Su mecha predeterminada baja de 3 a 2 segundos y la rotura de bloques se limita a 2,5 bloques alrededor de la explosión.
- **Emboscador y Corruptor.** El Emboscador ahora aplica Veneno II. La nube del Corruptor aplica Wither II y deja de infligir Veneno.
- **Demoledor, Tempestad y Kamikaze.** Sus explosiones empujan con más fuerza, principalmente en horizontal. El desnivel entre el jugador y la explosión determina cuánto lo levanta o lo empuja hacia abajo. Las detonaciones del laboratorio aplican el mismo empuje.

#### Correcciones y laboratorio

- Los Creepers buscan jugadores con más frecuencia y usan el alcance de detección actualizado de cada variante.
- Las apariciones naturales, las transformaciones y las invocaciones del laboratorio comprueban que entre la variante completa. Esto evita que el Demoledor quede encajado bajo techos o en pasillos estrechos. Los aumentos de tamaño por configuración también esperan a que haya espacio.
- Las detonaciones dejan de mostrar los remolinos de poción de los Creepers administrados. La nube morada del Corruptor sigue visible.
- El laboratorio incorpora al Flashbang en el menú de invocaciones, las pruebas de detonación y el recuento de probabilidades.

#### Compatibilidad

- Minecraft Java 1.21.1, NeoForge 21.1.265 y Java 21.
- Las configuraciones existentes conservan sus valores de mecha. Para usar los nuevos valores predeterminados, ajustá `fuseTicks` a `40` en `[acechador]` y a `60` en `[tempestad]` en `config/hardcore-creepers-server.toml`.

</details>

## 1.0.0 — Primer lanzamiento

2026-12-10 · [GitHub Releases](https://github.com/thiagosalaberryj-bit/hardcore-creepers/releases/tag/v1.0.0) · [CurseForge](https://www.curseforge.com/minecraft/mc-mods/hardcore-creepers/files/10181524)

- Ocho variantes especiales con habilidades propias se suman a las apariciones naturales de creepers.
- La dificultad progresa por mundo. Podés ajustar cada variante y probar sus habilidades en el laboratorio.
- La integración opcional con Improved Mobs evita que el daño de los creepers se multiplique dos veces.

**Instalación.** El laboratorio y los comandos de diagnóstico vienen en el JAR. La integración opcional usa Improved Mobs 1.16.1 y TenshiLib 2.4.0.

<details>
<summary>English · First release</summary>

- Eight special variants with distinct abilities join natural creeper spawns.
- Difficulty progresses per world. Tune each variant and test its abilities in the lab.
- Optional Improved Mobs integration prevents creeper damage from scaling twice.

**Installation.** The JAR includes the lab and diagnostics. Optional integration uses Improved Mobs 1.16.1 and TenshiLib 2.4.0.

</details>
