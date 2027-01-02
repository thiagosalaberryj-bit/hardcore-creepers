# Personalización de Hardcore Creepers

## Administración desde la 3.2.0

El dueño de una partida individual puede usar `/hc5 perfil`. En servidores, estos comandos requieren nivel 2. En partida individual los demás comandos requieren trucos. Los nombres se escriben sin tildes.

| Acción | Comando | Equivalente en 3.1.0 |
|---|---|---|
| Elegir perfil | `/hc5 perfil` | `/hc5_profile` |
| Consultar estado | `/hc5 estado` | `/function hc5:estado` |
| Recalcular y consultar | `/hc5 estado detallado` | `/function hc5:diagnostico` |
| Inspeccionar creeper | `/hc5 estado inspeccionar` | `/function hc5:inspeccionar` |
| Consultar calendario | `/hc5 eventos` | `/hc5_events status` |
| Cancelar evento | `/hc5 eventos detener` | `/hc5_events stop` |
| Conversión natural | `/hc5 aparicion activar` o `desactivar` | `/function hc5:activar` o `/function hc5:desactivar` |
| Daño progresivo | `/hc5 dano activar` o `desactivar` | `/function hc5:config/escalado_dano_on` o `/function hc5:config/escalado_dano_off` |
| Volver a automático | `/hc5 dificultad auto` | `/function hc5:auto` |

Se conservan los equivalentes administrativos. Las automatizaciones que invocaban pruebas de IA, avisos simulados o funciones de laboratorio deben retirarse del servidor público. Al cargar un mundo con el laboratorio activo se libera su dificultad manual. La conversión natural conserva su estado. Revisá la dificultad, la vida máxima, el inventario y las reglas del mundo previo porque las versiones anteriores no guardaban los valores originales.

## Configuración de fenómenos

En **Mods → Hardcore Creepers → Configuración**, abrí la configuración del servidor y elegí **Fenómenos**. En un servidor dedicado editá `hardcore-creepers-server.toml` con el servidor apagado. Si ya existe una sección, cambiá sus valores sin repetir el encabezado.

La 3.0.0 activa el calendario natural y los ocho fenómenos por defecto. Si tu archivo ya tenía `worldEvents = false`, se respeta ese valor. El colapso puede salir desde el día 50 si una misma persona presente sobrevivió a ambos legendarios. Deben estar habilitados ambos eventos y sus variantes. El bloqueo de sueño de El colapso viene activo en configuraciones nuevas. En archivos anteriores se respeta el valor guardado de `events.eventRules.collapse.blockSleep`. El ejemplo habilita el calendario, deja entre 6 y 9 días entre oportunidades y personaliza Bosque de sombras.

```toml
[events]
worldEvents = true
forest = true

[events.eventCalendar]
minDays = 6
maxDays = 9
legendaryRestDays = 10
emptySeconds = 15

[events.eventRules.forest]
eventWeight = 2
restDays = 4
warningSeconds = 20
durationSeconds = 180
eventRadius = 96
participationPercent = 60
blockSleep = false
protectBlocks = true
eventBlastDamage = 1.0

[events.eventRules.forest.reinforcementRules]
extraSpawns = true
intervalSeconds = 12
creeperLimit = 4

[events.eventRules.forest.eventRewards]
victoryLevels = 3
victoryLapis = 8
rank1Levels = 5
rank1Lapis = 16
rank2Levels = 8
rank2Lapis = 32
rank3Levels = 12
rank3Lapis = 48
```

### Calendario y actividad

- **Frecuencia y descansos** usa días de Minecraft. Cada nueva fecha se sortea entre `minDays` y `maxDays`, ambos incluidos. Si el máximo es menor, se usa el mínimo. El intervalo inicial es de 5 a 10 días. Una oportunidad puede quedar pendiente hasta que haya candidatos válidos. Se conserva la fecha ya sorteada y el descanso legendario en curso.
- **Casa, viaje y cuevas** corresponde a `[events.eventActivity]`. Los valores iniciales son 128 bloques desde la cama (`homeRadius`), 600 segundos en casa (`homeSeconds`) y 300 en cuevas (`caveSeconds`). Para viajar se requieren 1800 segundos (`travelSeconds`) o 1000 bloques a pie (`travelBlocks`), además de 120 segundos en el bioma (`biomeSeconds`) y dos sectores distintos.
- **Reglas por fenómeno** permite ajustar por separado los ocho encuentros en `sand`, `forest`, `mist`, `visitors`, `depths`, `storm`, `horizon` y `collapse`.

### Reglas por fenómeno

| Ajuste | Efecto |
| --- | --- |
| `eventWeight` y `eventRadius` | Solo regionales. Peso relativo en el sorteo y radio horizontal en bloques. El historial también influye. |
| `chancePercent` | Solo globales. Probabilidad en una ventana válida. De fábrica, 5 % por legendario y 1 % para El colapso. |
| `warningSeconds` y `durationSeconds` | Duración del presagio y del combate en segundos. En globales, 0 para el combate usa el resto de la franja solar. Un valor positivo la acorta como máximo a ese tiempo. Visitantes termina a más tardar al amanecer. |
| `restDays` | Descanso individual desde el inicio del combate. Los legendarios respetan además el descanso compartido. |
| `participationPercent` y `blockSleep` | Presencia mínima para ganar y bloqueo del sueño en la zona durante el presagio y el combate. Para ganar hay que seguir vivo y presente al cierre. |
| `eventBlastDamage` | Multiplica el daño de las explosiones de las variantes protagonistas dentro del encuentro. 1 conserva el perfil. Los rayos, el gas y el terreno mantienen sus propias reglas. |
| `protectBlocks` | Evita los cráteres de todos los creepers del mod que exploten dentro de la zona de combate. Viene activo en Visitantes y apagado en los otros siete fenómenos. |
| `reinforcementRules` | `extraSpawns` permite refuerzos. El intervalo entre intentos y el cupo se ajustan por separado. 0 conserva el cálculo original de cada uno. El cupo manual de Tormenta Eterna es por participante de superficie. |
| `eventRewards` | Premio único de victoria y costos por nivel en niveles de experiencia y lapislázuli. Los créditos gratuitos se usan antes de pagar I. El colapso tiene dos niveles. |

En Tormenta de arena, Bosque de sombras y Niebla tóxica, el radio acompaña a cada participante por biomas de la misma familia. La arena cubre desiertos, sabanas y badlands. El bosque incluye taigas, cerezos y bosques azotados por el viento. La niebla alcanza selvas, pantanos y manglares. Los ríos normales y congelados mantienen el encuentro activo al cruzarlos, incluida la música. Por sí solos no inician eventos. Al salir de la región se deja de acumular tiempo. Podés volver en menos de 30 segundos. Si nadie vuelve, el evento se cancela. Visitantes conserva el centro en la cama y Oscuridad profunda requiere permanecer en la cueva.

Los refuerzos regionales tienen un cupo local independiente de las cuevas profundas. Buscan suelo transitable a una altura próxima al jugador. Las apariciones naturales de otros monstruos se reducen durante el combate dentro de la región.

Al empezar el presagio quedan fijados el radio, la duración, la participación mínima y la regla de sueño. Al recargar una partida se conservan esos datos. Desactivar un encuentro cancela el episodio sin perder el historial. Los precios se consultan al servidor.

### La noche del horizonte

Con los valores iniciales, el presagio dura 45 segundos y se puede fijar la reaparición en una cama sin saltar la noche. En configuraciones existentes se respetan `warningSeconds` y `blockSleep` de `[events.eventRules.horizon]`. Usá 45 y `true` para adoptar estos valores en un mundo que ya tenía las reglas de prueba.

En `reinforcementRules`, un intervalo de 0 programa tres oleadas. Un intervalo positivo fija los segundos entre intentos. El límite automático es de ocho Singularidades cercanas por grupo. Cada oleada intenta incorporar hasta cuatro dentro del cupo disponible.

En esa misma sección, `ordinaryMonsterLimit` limita los demás monstruos desde el presagio. De forma predeterminada se aceptan hasta 10 cerca del jugador y se descarta el 75 % de sus intentos naturales. `singularityDepth` admite apariciones hasta 20 bloques por debajo de la superficie en cada columna. Las Singularidades más profundas no consumen cupo de refuerzos. Se mantienen las criaturas existentes y los generadores.

Con **Dominio gravitatorio** en la pechera, usá **Bestiario → Fenómenos → La noche del horizonte → Encantar** para apagar o activar el imán. El alcance adicional para bloques se mantiene.

## Daño directo de los eventos

Cada encuentro aplica el multiplicador de su fila a la explosión de sus variantes contra jugadores. El ajuste del servidor `eventBlastDamage` multiplica ese resultado. Los valores de la tabla dejan intactos los ataques secundarios, el terreno y la penetración del escudo.

| Evento | Variantes | Vanilla | Avanzado | Hardcore |
|---|---|---:|---:|---:|
| Tormenta de arena | Demoledor y Kamikaze | ×1,10 | ×1,15 | ×1,25 |
| Bosque de sombras | Acechador y Emboscador | ×1,05 | ×1,10 | ×1,20 |
| Niebla tóxica | Corruptor y Cazador | ×1,05 | ×1,10 | ×1,15 |
| Visitantes | Fantasma | ×1,05 | ×1,10 | ×1,15 |
| Oscuridad profunda | Flashbang y Fantasma | ×1,05 | ×1,10 | ×1,15 |
| La Tormenta Eterna | Tempestad | ×1,10 | ×1,15 | ×1,20 |
| La noche del horizonte | Singularidad | ×1,10 | ×1,20 | ×1,30 |
| El Colapso | Tempestad y Singularidad | ×1,10 | ×1,15 | ×1,20 |

Fuera de su evento, en Hardcore se aplica un 5 % extra a Emboscador, Kamikaze y Fantasma, un 10 % a Demoledor, Cazador y Tempestad y un 15 % a Singularidad. Cuando la variante protagoniza un evento, el factor de la tabla reemplaza ese extra. El perfil Personalizado conserva sus ajustes.

La Tormenta Eterna mantiene su aumento de potencia del 10 %, que también amplía el alcance. El Colapso tiene curvas propias por distancia y carga. Como referencia, con los ajustes predeterminados de Hardcore en Difícil, el Singularidad cargado a un bloque quita 26 corazones el día 50 y unos 29,47 el día 150 con netherita, cuatro piezas antiexplosiones IV y Baluarte V levantado. Es el daño de una explosión frontal sin cobertura.

### Protección contra explosiones

Para las explosiones de las once variantes, cada nivel de Protección contra explosiones aporta 4 puntos porcentuales de reducción adicional, con un máximo del 64 %. Si reemplazás piezas de Protección IV por piezas de Protección contra explosiones IV, el daño que recibís con el mismo escudo y la misma cobertura cambia así.

| Piezas antiexplosiones IV | 0 | 1 | 2 | 3 | 4 |
|---|---:|---:|---:|---:|---:|
| Reducción adicional | 0 % | 16 % | 32 % | 48 % | 64 % |
| Daño restante si antes perdías 10 corazones | 10 | 8,4 | 6,8 | 5,2 | 3,6 |

## Bloqueo frontal

Con los valores predeterminados, un escudo levantado de frente deja pasar el 50 % del daño del Acechador y el 90 % del Demoledor. Con Baluarte V pasa el 25 % y el 65 % del daño, respectivamente. Si el archivo conserva los antiguos valores de `shieldBlock` (65 para Acechador y 5 para Demoledor), los tres perfiles predefinidos usan 50 y 10 al jugar. Personalizado conserva los valores del archivo.

En `hardcore-creepers-server.toml`, cada variante admite `shieldBlock` entre 0 y 100 en su sección de habilidades. Se aplica en todos los perfiles. Por ejemplo, con el siguiente ajuste el Corruptor conserva un 70 % de daño antes de la armadura frente a un escudo normal y un 45 % frente a Baluarte V.

```toml
[corruptor.abilities]
shieldBlock = 30
```

Para desactivar el salto y la estela, cambiá `variantAI` a `false` en `[kamikaze.abilities]`. El desafío pasa a pedir cinco bajas tras el estudio.

## Perfiles por mundo

El dueño de una partida nueva o el primer operador que entra en un servidor nuevo recibe el selector. También podés abrirlo con `/hc5 perfil`. Elegí un perfil y pulsá **Aplicar al mundo**. Esc conserva el perfil actual. Al actualizar se mantiene el perfil guardado. Si el mundo ya tenía progreso y nunca tuvo un perfil, se usa **Personalizado**.

Los corazones son una referencia de diseño para jugadores con armadura. El perfil se aplica a todos en ese mundo. No altera la vida, el equipo ni la dificultad de Minecraft. En la [edición privada de pruebas](TESTING.md#selector-de-eventos-y-kits-de-supervivencia), elegir un perfil en **J** cambia la vida base y te cura. El kit se elige por separado.

| Perfil | Vida de referencia | Ritmo de la dificultad | Tope automático de estadísticas | Duración de efectos configurables | Comando de operador o consola |
|---|---:|---:|---:|---:|---|
| Vanilla | 10 ♥ | 65 % | 100 | 55 % | `/hc5 perfil vanilla` |
| Avanzado | 20 ♥ | 85 % | 175 | 78 % | `/hc5 perfil advanced` |
| Hardcore | 30 ♥ | 100 % | 250 | 100 % | `/hc5 perfil hardcore` |
| Personalizado | Según tu mundo | 100 % | 250 | 100 % | `/hc5 perfil custom` |

Los porcentajes multiplican los valores del TOML. Si configuraste un tope menor, se respeta. El progreso acumulado y los ajustes del archivo se conservan al cambiar. Los cuatro perfiles comparten el calendario. El ritmo de la dificultad ajusta únicamente los días aplicados a la curva de estadísticas. En la edición privada se pueden probar niveles por encima del tope automático.

En Vanilla y Avanzado cada variante tiene su propio ajuste de daño. El daño a través de cobertura se reduce al bajar la penetración mínima al 35 % o 68 % de la configurada. El peso de las variantes especiales se multiplica por 0,68 o 0,85. El Demoledor y el Tempestad reciben este ajuste dos veces. Los pesos se vuelven a repartir entre las variantes disponibles.

En los tres perfiles predefinidos, el Acechador tiene un alcance máximo de 48 bloques. El Emboscador conserva veneno y lentitud sin ceguera. El Kamikaze depende de su salto y la estela de fuego y el Fantasma de sus efectos visuales. Ninguno de estos dos aplica lentitud con su habilidad de proximidad. Para usar directamente todos los valores configurados, elegí Personalizado. El kit en ese perfil conserva los 30 corazones de la 1.4.

El Demoledor lanza una onda rápida de humo que atraviesa al jugador. Pequeñas nubes de polvo se quedan cerca del centro y más lejos sobre el terreno hasta que se disipa el hongo. Con la duración predeterminada, el hongo de humo permanece formado más de tres segundos antes de disiparse. El temblor se ajusta en **Imagen y sonido locales → Demoledor** con `cameraShake` entre 0 y 1. Empieza apagado y se omite con partículas mínimas. Los fragmentos son visuales, sin objetos nuevos.

## Inteligencia artificial

[Pruebas de persecución y escenarios de comparación](IA.md)

En **Ajustes del mundo → Inteligencia artificial**, desactivá **IA por variante** para recuperar la persecución de la 1.3.0. En el archivo del servidor corresponde a `enhancedAI = false` dentro de `[ai]`. Para desactivar solo una variante, entrá en sus **Habilidades** y apagá **Usar táctica propia**. Por ejemplo, usá `variantAI = false` en la sección existente `[demoledor.abilities]`. Ambos ajustes están activos por defecto.

En una partida individual, abrí **Esc → Mods → Hardcore Creepers → Configurar**. En cada sección, **Undo** deshace cambios y **Reset** restaura los valores originales. Volvé con **Aceptar** hasta salir de la configuración para guardar. Los campos decimales usan punto.

## Dónde se guardan los cambios

| Sección | Archivo del perfil | Alcance |
|---|---|---|
| Imagen y sonido locales | `config/hardcore-creepers-client.toml` | Solo tu cliente, también cuando jugás en un servidor. |
| Ajustes del mundo | `config/hardcore-creepers-server.toml` | Predeterminado del perfil para los mundos que no tienen una copia propia. |
| Ajustes de una partida | `saves/<mundo>/serverconfig/hardcore-creepers-server.toml` | Solo ese mundo. En un servidor dedicado usá `<mundo>/serverconfig/`. |

Para aislar los ajustes de una partida, cerrala y copiá el TOML de servidor a su carpeta `serverconfig` antes de editarlo. NeoForge habilita el menú de mundo en una partida individual cargada y sin abrir a LAN. En multijugador el administrador configura el servidor. Cliente y servidor deben tener la misma versión del mod.

## Progresión

El crecimiento empieza el día que se desbloquea cada variante. Al completar la mitad de los puntos que le quedan hasta el tope de su perfil, alcanza la mitad del cambio previsto.

| Perfil | Día del tope | Vida | Daño | Velocidad en terreno llano | Mecha |
|---|---:|---:|---:|---:|---:|
| Vanilla | 77 | +10 % | +5 % | Sin cambio | Sin cambio |
| Avanzado | 104 | +25 % | +15 % | +5 % | Sin cambio |
| Hardcore | 150 | +40 % | +25 % | +10 % | −5 % |
| Personalizado | 150 | Configurable | Configurable | Configurable | Configurable |

Flashbang conserva su vida base. Las mechas de un segundo o menos se mantienen y las demás nunca bajan de un segundo por progresión. El daño progresivo viene activo. Podés desactivarlo con `/function hc5:config/escalado_dano_off` y restaurarlo con `/function hc5:config/escalado_dano_on`. El interruptor se guarda por mundo.

La sección `[progression]` controla el modo automático. Los niveles manuales del laboratorio están disponibles en la edición privada.

| Campo | Predeterminado | Uso |
|---|---|---|
| `initialDifficulty` | 0 | Progreso inicial entre 0 y 500. Configuralo antes de iniciar el mundo por primera vez. No reinicia partidas existentes. |
| `healthGain` | 0.0 | Personalizado. Aumento máximo de vida del 0 al 200 %. |
| `damageGain` | 0.0 | Personalizado. Aumento máximo del daño del 0 al 200 %. |
| `speedGain` | 0.0 | Personalizado. Aumento máximo de velocidad del 0 al 100 %. |
| `fuseReduction` | 0.0 | Personalizado. Reducción de la mecha del 0 al 50 %. |
| `difficultyCap` | 250 | Tope de las estadísticas entre 0 y 250. |
| `appearanceCap` | 500 | Limita la frecuencia base de especiales según el día equivalente de la curva de dificultad. El calendario sigue avanzando. Una vez habilitadas las especiales, la curva de referencia comienza en el 7 %. |
| `progressionRate` | 1.0 | Velocidad entre 0 y 100, con precisión de milésimas. 0 pausa, 0.5 avanza a la mitad y 2 duplica la velocidad. Solo afecta al avance futuro. |
| `minimumNormal` | 9.0 | Porcentaje mínimo de normales donde sean elegibles. |
| `debutDay` | true | Favorece a las variantes el día del estreno. Con `false` se usa el multiplicador durante el plazo configurado. |
| `newVariantWeight` | 2.0 | Multiplicador del peso relativo en el modo anterior. 1 desactiva la bonificación en ambos modos. |
| `bonusDays` | 2 | Días de bonificación en el modo anterior, contando el desbloqueo. 0 la desactiva en ambos modos. |
| `studyKills` | 3 | Bajas totales para estudiar cada variante, de 2 a 1000. Se aplica a los contadores existentes. |
| `notifications` | true | Avisos de desbloqueo, descubrimiento y maestría. |

## Variantes y apariciones

La [curva de especiales](BESTIARIO.md#calendario-de-desbloqueos) toma como referencia el perfil Avanzado en llanuras despejadas. Para que pueda alcanzar el 91 % de especiales, el mínimo de normales por defecto es del 9 %. Si un servidor ya guardó 15 en `progression.minimumNormal`, conserva ese valor y el máximo de especiales será del 85 % donde sea elegible el Normal. Para adoptar la curva nueva en ese mundo, ajustá el mínimo a 9.

En Vanilla, el Demoledor quita unos 12 corazones a ocho bloques en dificultad Normal de Minecraft, sobre terreno abierto, a la misma altura y con equipo de hierro sin encantar. La potencia de la explosión se mantiene. En Avanzado, Hardcore y Personalizado el daño del Demoledor conserva sus valores anteriores.

Cada sección de variante admite `unlockDay` entre 1 y 10.000. Por ejemplo, para adelantar la llegada del Tempestad al día 12, cambiá `unlockDay = 12` dentro de `[tempestad]`. [Calendario predeterminado](BESTIARIO.md#calendario-de-desbloqueos)

Cada una de las once variantes conserva sus [ocho estadísticas](DESIGN_SPEC.md#configuración-de-variantes). **Aparición natural** (`enabled`) decide si participa en sorteos y conversiones. Desactivarla conserva las entidades existentes y permite invocaciones directas del laboratorio. Si ninguna variante resulta elegible, el creeper queda sin convertir. Si solo queda disponible el Normal, actúa como alternativa aunque su peso original sea cero.

En **Pesos de aparición**, cada multiplicador va de 0 a 100. Se multiplica el peso de la tabla actual por el peso base, el del clima del mundo, el del bioma y el de la dimensión. Se reparte la probabilidad entre los resultados elegibles. Un peso de 2 duplica el peso relativo, sin garantizar un porcentaje fijo. No adelanta el desbloqueo de una variante especial.

### Biomas preferidos y pólvora

Por defecto, solo se asignan variantes en el Overworld. Todas las que ya desbloqueaste pueden salir en cualquier bioma donde haya creepers elegibles. El menú muestra los biomas de cada variante al pasar el cursor por **Biomas preferidos**. Cambiá `preferredBiomeWeight` a 1 para quitar la preferencia.

| Variante | Biomas preferidos | Peso | Pólvora extra |
|---|---|---:|---:|
| Normal | Llanuras, llanuras de girasoles y praderas | 1,25 | 0 |
| Acechador | Taigas, incluidas las nevadas y las de árboles gigantes | 1,75 | 1 |
| Emboscador | Bosques, abedulares, bosques floridos y oscuros | 1,75 | 1 |
| Demoledor | Tierras baldías y cuevas de espeleotemas | 1,5 | 3 |
| Cazador | Selvas, incluidas las de bambú y las dispersas | 1,75 | 3 |
| Kamikaze | Desiertos y sabanas | 1,5 | 3 |
| Fantasma | Oscuridad profunda, cuevas frondosas y arboledas nevadas | 1,75 | 2 |
| Corruptor | Pantanos y manglares | 1,75 | 2 |
| Tempestad | Picos escarpados, helados o rocosos y colinas ventosas | 1,5 | 4 |
| Flashbang | Llanuras nevadas, picos de hielo y laderas nevadas | 1,5 | 0 |
| Singularidad | Cuevas de espeleotemas, picos rocosos y colinas de grava azotadas por el viento | 3 | 0 |

`gunpowderBonus` suma de 0 a 64 unidades a la tirada normal con Saqueo cuando el golpe final se atribuye a un jugador. Requiere `doMobLoot` y se omite en las detonaciones. El Flashbang conserva el botín base por tener solo 1 punto de vida.

Por ejemplo, para dar más peso al Emboscador en el bosque común, reducirlo bajo la lluvia y permitirlo en el Nether con la mitad de peso, editá su sección existente.

```toml
[emboscador.spawning]
spawnWeight = 1.0
clearWeight = 1.0
rainWeight = 0.5
thunderWeight = 1.0
biomeWeights = ["minecraft:forest=2"]
dimensionWeights = ["minecraft:the_nether=0.5"]
```

Las listas usan una regla por fila en el menú, con el formato `namespace:id=peso`. Si repetís una clave se aplica la última. Una regla explícita de bioma reemplaza su afinidad. Las dimensiones sin regla usan 1 para el Overworld y 0 para el resto. Estas reglas clasifican creepers que ya existen. Para que aparezcan en otras dimensiones también debe haber una fuente de creepers. La tormenta eléctrica tiene su propio valor, además de la bonificación original del Tempestad.

## Habilidades

Con **IA por variante** activa, el Cazador necesita verte para detectarte. Si te ocultás, busca tu última posición visible durante 5 segundos. Podés ajustar **Cazador → Habilidades → Segundos de búsqueda** entre 1 y 30 segundos con `searchSeconds` en `[cazador.abilities]`. El Flashbang te detecta y te sigue por distancia aunque haya obstáculos. Ambos usan el alcance de seguimiento de su variante (`followRange`, de base 80 y 128 bloques respectivamente).

El Tempestad inicia las cargas tras 8 ticks de persecución cercana con la IA activa. Ajustá **Segundos entre cargas** en sus habilidades, o `chargeIntervalSeconds` en `[tempestad.abilities]` del servidor. Admite 3, 4 o 5 segundos, con 4 como valor inicial. El Tempestad intenta un salto lateral de 5 bloques en cada descarga de persecución. Sigue saltando con cinco cargas, sin sumar más velocidad. El salto no aplica daño al llegar. El modo clásico conserva el ritmo progresivo anterior sin saltos.

**Mecha del Tempestad.** Con `fuseTicks = 80` en `[tempestad]`, los encendidos consecutivos del mismo ejemplar duran como máximo **4 → 3,5 → 3 → 2,5 → 2 segundos**. Las activaciones siguientes mantienen ese mínimo. Cinco segundos con la mecha apagada y sin perseguir a nadie a 20 bloques o menos restauran la duración inicial. El tiempo de persecución por sí solo no la acorta. Si usás un valor personalizado, se descuentan como máximo 40 ticks y se respetan las mechas inferiores a 40 ticks.

Al alejarte, el progreso retrocede. Una bocanada de humo indica que llegó a cero. Si volvés antes, el Tempestad retoma el tiempo que quedaba con el nuevo máximo y deja al menos medio segundo de aviso con la configuración predeterminada. Cada reactivación tiene un rayo inmediato. En una mecha de 2 segundos, el intervalo entre rayos pasa de 0,2 segundos en el primer segundo a 0,1 en el último.

Cuando falte medio segundo, buscá el aro celeste que se cierra y los **!!!** rojos junto al nombre. En el laboratorio, usá **Combate** o `/hc5_ia tempestad actual` para ver también la cuenta regresiva. La explosión fija omite estas señales.

El Tempestad puede acumular cinco cargas de velocidad de 0,02 cada una. Tras cinco segundos sin perseguir a un jugador a 20 bloques o menos las pierde. Cada descarga de persecución causa 6 PV de daño base a jugadores visibles a cinco bloques o menos, incluso con la velocidad al máximo. Los rayos de la mecha tienen el mismo daño a 1,5 bloques del impacto. Al explotar, el anillo suma una descarga a cinco bloques o menos. Los rayos no generan fuego.

- **Todas las variantes** admiten mecha cancelable por la IA (`cancelableFuse`), multiplicador de empuje de la explosión sobre jugadores (`blastKnockback`, de 0 a 5) y exposición mínima para el daño a través de cobertura (`coverPenetration`, de 0 a 1). Encender una mecha a la fuerza sigue siendo irreversible.
- **Emboscador, Cazador, Kamikaze y Fantasma** permiten ajustar el radio en bloques y la recarga de los efectos de proximidad, comprobada cada cinco ticks.
- **Corruptor** permite ajustar las dos distancias de la nube en `hardcore-creepers-server.toml`. Ambas se miden en bloques desde el centro de la explosión.

  ```toml
  [corruptor.abilities]
  terrainDamage = false
  abilityRange = 32
  tunnelRange = 64
  cloudTicks = 600
  ```

  Por defecto, el Corruptor conserva los bloques. Si el archivo anterior ya tenía `terrainDamage = true`, cambialo a `false` para proteger el terreno. La explosión sigue haciendo daño y la nube ya no aplica Lentitud.

  `cloudTicks` fija la duración base de la nube. Con 600 ticks dura 16,5 segundos en Vanilla, 23,4 en Avanzado y 30 en Hardcore y Personalizado. Cada aplicación de los efectos conserva su propia duración. Si tu archivo ya tenía un valor para `cloudTicks`, se conserva.

  Al actualizar, Vanilla, Avanzado y Hardcore reconocen los antiguos pares de radio y Hambre (6 e III, 9 e IV o 16 e IV) y aplican 32 bloques y Hambre IV. Personalizado mantiene los valores del archivo. Para usar los nuevos valores en ese perfil, revisá también `effectLevel = 4` en `[corruptor.abilities.hunger]`.

  `abilityRange` controla el radio en terreno abierto (1 a 64). `tunnelRange` controla el recorrido máximo entre paredes opuestas separadas por hasta cinco bloques libres (1 a 96). Si el segundo valor es menor, se usa el primero para ambos. Para desactivar la extensión en túneles, poné los dos valores iguales.

  El humo se expande en 0,7 segundos. Cuenta las curvas y combina los dos alcances según el terreno. Con los valores predeterminados, recorrer 32 bloques por un túnel consume la mitad del alcance. Si desemboca en una sala abierta, quedan hasta 16 bloques más. El olor se lava con agua y permite que los enemigos te detecten hasta a 100 bloques.

  Para usar exactamente los valores de un archivo anterior, elegí el perfil **Personalizado**. Los perfiles Vanilla, Avanzado y Hardcore actualizan las combinaciones antiguas de 6 bloques con Hambre III y 9 o 16 bloques con Hambre IV a 32 bloques con Hambre IV.
- **Flashbang** permite ajustar el radio y la duración del cegamiento con zumbido. Poner su duración en 0 desactiva ambos.
- Cada efecto de proximidad o de la nube tiene su propio nivel y duración en segundos. Nivel 0 lo desactiva. Nivel 1 equivale al nivel I. Un segundo equivale a 20 ticks a velocidad normal.

Ejemplo para aplicar Veneno III durante nueve segundos, sin ceguera.

```toml
[emboscador.abilities]
abilityRange = 8
cooldownTicks = 185

[emboscador.abilities.poison]
effectLevel = 3
effectSeconds = 9

[emboscador.abilities.blindness]
effectLevel = 0
```

## Protección de bloques y maestría

Abrí **Ajustes del mundo → Variante → Habilidades → Romper bloques**. Desactivá la opción para evitar que esa variante destruya bloques al explotar. El daño, el empuje y las habilidades siguen activos. Activarla respeta `mobGriefing` y el límite de 2,5 bloques del Acechador. El Flashbang siempre conserva el terreno y no tiene este interruptor.

Para cuidar el terreno en un encuentro específico, activá **Proteger bloques** en la regla de ese fenómeno. Con `protectBlocks = true` importa el centro de la explosión durante el combate. En los regionales debe estar dentro de la zona activa y en los globales se protege todo el Overworld. El presagio, otras dimensiones y la TNT conservan las reglas habituales. Los pulsos de Horizonte y El colapso siguen levantando terreno de forma temporal y lo devuelven al terminar.

Con `protectBlocks = false`, una explosión solo puede romper bloques si tanto `mobGriefing` como `terrainDamage` lo permiten. Los Fantasmas marcados por Visitantes siempre conservan el terreno, incluso tras salir de la zona o terminar el encuentro.

En **Ajustes del mundo → Variante**, desactivá **Aparición natural**. La ficha y los logros exclusivos se ocultan. Por ejemplo, quitar solo Tempestad con el calendario activo deja 10 fichas de variantes y 51 logros. También cuentan como desactivadas las variantes con peso base cero o con los tres pesos de clima en cero. La hora, el día, el bioma y la dimensión actuales no cambian la lista.

El descubrimiento, los objetivos de grupo y el museo se adaptan automáticamente. Volvé a habilitar la variante para recuperar su ficha y sus logros. El servidor conserva las bajas, los premios pendientes y las marcas de cobro. Ya no se usa el interruptor de maestría de la 2.0.1. NeoForge puede retirar esa clave al actualizar la configuración.

## Imagen y sonido locales

En `hardcore-creepers-client.toml`, con `stormClouds = true`, la opción `stormCloudDepth` permite comparar las tres capas de nubes de La Tormenta Eterna con el cielo anterior. Usá `true` para las nubes con volumen o `false` para las texturas planas. El Colapso conserva su propia apertura.

En **Esc → Mods → Hardcore Creepers → Configurar → Imagen y sonido locales → Flashbang**, activá **Destello oscuro del Flashbang** y ajustá **Volumen del zumbido** entre 0 y 1. Podés hacerlo sin editar archivos.

En el TOML de cliente, cada variante tiene controles para la explosión. Los avisos de combate, el zumbido, los rayos y la zona persistente siguen siendo independientes.

| Campo | Rango | Uso |
|---|---|---|
| `particleAmount` | 0 a 2 | Densidad de la onda y las estelas. 0 oculta la animación. Se respeta el límite de partículas mínimas. |
| `particleSize` | 0.25 a 3 | Tamaño visual de las partículas. |
| `particleDuration` | 0.25 a 3 | Duración de las partículas de humo y estelas. |
| `particleColor` | `"default"` o RGB | Paleta original o seis dígitos hexadecimales sin numeral. Algunas texturas conservan parte de su tono. |
| `cameraShake` | 0 a 1 | Solo en `[demoledor]`. Temblor local al explotar cerca, con valor inicial 0. |
| `explosionVolume` | 0 a 1 | Multiplicador de volumen de la detonación. 0 la silencia. |
| `darkFlash` | true o false | Solo en `[flashbang]`. Con `true`, la pantalla se oscurece y las partículas usan tonos oscuros en lugar del color personalizado. El valor inicial es `false`. |
| `ringingVolume` | 0 a 1 | Solo en `[flashbang]`. 0 silencia el zumbido posterior y 1 mantiene el volumen original. El latido doble del Flashbang se regula con el volumen de criaturas hostiles. |

Para evitar el destello blanco, activá **Imagen y sonido locales → Flashbang → Destello oscuro del Flashbang** antes de entrar al mundo. La pantalla se cubre durante el mismo tiempo y se desvanece en el último segundo. El ajuste solo afecta al Flashbang en tu cliente. Los relámpagos y otras fuentes de luz siguen activos.

Los multiplicadores predeterminados valen 1. Para probar una calavera verde, usá `particleColor = "49FF70"` en `[corruptor]` del archivo de cliente. Volvé a `"default"` para restaurar el violeta.

### Imagen y sonido de los fenómenos

Desde la **3.2.0**, pulsá **O** durante la partida para abrir esta sección directamente. Funciona también en multijugador, sin permisos de operador. Si otra acción ya usa la tecla, podés cambiarla o dejarla sin asignar en **Opciones → Controles → Asignación de teclas → Hardcore Creepers → Imagen y sonido de fenómenos**. En la 3.1.0 usá el menú de Mods.

Entrá en **Imagen y sonido locales → Fenómenos · Imagen y sonido**. Los cambios se guardan en `[eventPresentation]` de `config/hardcore-creepers-client.toml` y solo afectan a tu cliente. Podés ocultar los temporizadores, reducir el movimiento del cielo y suavizar los destellos de los eventos. Este último ajuste deja activos otros destellos del juego. El Flashbang tiene su propio control.

Cada uno de los ocho eventos muestra los controles que usa. Las intensidades y los volúmenes van de 0 a 100, con 100 como valor original. En **La tormenta eterna**, por ejemplo, podés ocultar las nubes, reducir la lluvia y bajar el ambiente sin perder los avisos sonoros. El volumen general de los fenómenos afecta tanto al ambiente como a los avisos. En 0 silencia ambos. Los cambios visuales mantienen las señales de peligro y las reglas del servidor siguen vigentes.

Los ocho fenómenos tienen pistas instrumentales propias. La de **El colapso** dura diez minutos y tiene cuatro movimientos. Para escucharlas, subí **Música** en Minecraft. En **Fenómenos · Imagen y sonido** ajustá el volumen general y **Música del evento** dentro de cada ficha. Cada pista regional tiene 15 segundos de aviso y tres minutos de combate. Si volvés a la región, la música retoma la posición del reloj del evento. Las pistas se desvanecen al terminar. Silenciarlas deja activos los avisos.
