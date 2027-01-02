# Pruebas de IA · 2.1.0

Las pruebas de esta guía requieren la compilación privada `biomasLocal` desde la versión 3.2.0.

## Cómo comparar

Usá un mundo plano de pruebas con comandos. **Preparar** cambia reglas del mundo y dificultad. El modo de laboratorio desactiva el daño al terreno de las explosiones, pero las explosiones todavía pueden matarte. Los escenarios con bloques construyen estructuras permanentes. No uses tu partida principal.

1. Ejecutá `/function hc5:lab/preparar` y después `/function hc5:lab/supervivencia`.
2. Buscá una franja libre de 20 bloques hacia el este (+X) y abrí `/hc5_ia` o `/function hc5:lab/ia`. Mirá hacia el este.
3. Elegí **1.3** para ver la persecución anterior. Usá **Limpiar** para retirar los ejemplares de prueba cercanos. Volvé al mismo punto y elegí **Actual** con la misma variante. Ambos botones usan las mismas estadísticas y habilidades. Las explosiones fijas del laboratorio no ejercitan la IA.
4. El chat muestra si la táctica está habilitada. En la prueba actual, un aviso sobre la barra rápida indica la maniobra cuando se activa. Si no hay condiciones para usarla, el creeper puede seguir persiguiéndote normalmente.

Los botones **Actual** y **1.3** también se pueden usar por comando, por ejemplo `/hc5_ia acechador actual` y `/hc5_ia acechador clasica`. La selección solo afecta a los creepers que invocás. El laboratorio los coloca a 12 bloques hacia +X, independientemente del control de distancia de las explosiones fijas.

## Diez escenarios

| Variante | Qué hacer | Qué observar con la IA activa |
|---|---|---|
| Normal | Quedate quieto y mirá a los dos que aparecen. | Arrancan rápido. Uno se abre brevemente sin dejar de avanzar si el otro persigue al mismo jugador. Solo, va directo. |
| Acechador | Mirá al creeper de frente sin girar. | Avanza en diagonal durante un máximo de 0,6 segundos. Al llegar a 5 bloques deja de rodearte y va directo. |
| Emboscador | En **Escenarios con bloques**, elegí **Colocar hojas**. Invocalo sin cambiar de lugar. | Espera hasta 3 segundos junto a las hojas. Acercate a 7 bloques o golpealo para interrumpir la espera. |
| Demoledor | Usá el pasillo indicado abajo. | Si ya te vio, está a 6 bloques o menos y queda bloqueado frente al muro durante 1,5 s, enciende la mecha. Si puede rodear el muro, suele seguir caminando. Requiere mecha no cancelable. |
| Cazador | Asomate para que te vea. Cuando aparezca **TE VIO**, escondete y movete sin volver a asomarte. | Gruñe y busca el último lugar donde te vio durante 5 segundos de base. En el laboratorio aparecen una marca roja y una cuenta regresiva. Si te ve otra vez, retoma la persecución. |
| Kamikaze | Dejá que se acerque en campo abierto y corré de costado al oír el aviso. | A 7–10 bloques en horizontal fija el destino, espera 0,8 s y salta hasta 5 bloques por encima de su posición. Si arranca en alto tarda más en caer. Explota al aterrizar si sigue vivo. La estela de la persecución dura 3 s e inflige hasta un corazón por segundo sin encender bloques. |
| Fantasma | Mirá las llamas de alma mientras está invisible. | Avanza alternando diagonales. Al volver a ser visible retoma la persecución habitual. |
| Corruptor | Corré perpendicularmente a su avance, hacia +Z o −Z. | Apunta hasta 3 bloques por delante de tu recorrido. Si te quedás quieto, vuelve a apuntar hacia vos. |
| Tempestad | Empezá sobre suelo plano con 6 bloques libres a ambos lados. Alejate para mantenerlo entre 5 y 20 bloques. | Al cargar se oculta unas tres décimas de segundo y reaparece 5 bloques a un costado. Probá luego en un corredor estrecho. Mantiene la carga aunque no tenga espacio para saltar. |
| Singularidad | Probá `/hc5_ia singularidad actual` en el laboratorio, en terreno despejado. | Acercate a 8 bloques. Tras medio segundo se activa el campo de 16 bloques. Retrocedé hasta 10 bloques, quedate quieto y observá la curva del tirón. Comprobá que podés apuntar libremente y que el giro cede al acercarte. Probá cortar la visión, atacar o salir con una perla. En la prueba clásica conserva el tamaño inicial y la persecución normal. |
| Flashbang | Invocalo detrás del muro. Si juegan dos personas, que la más alejada golpee a otro mob en los 5 segundos anteriores. | Te detecta por distancia con un alcance base de 128 bloques. Prefiere al jugador en combate si está a 24 bloques o menos y el desvío no supera 8 bloques. |

## Muro para el Cazador y el Flashbang

Elegí **Escenarios con bloques → Colocar muro** en un lugar despejado. Se coloca una pared de piedra de 7 bloques de ancho y 4 de alto, a 6 bloques hacia +X. Dejá espacio para rodearla. Quedate en el mismo punto e invocá una variante por vez. Compará **1.3** con **Actual** y usá **Limpiar** entre pruebas.

Sin la marca de Olor, el Cazador necesita verte para iniciar la persecución. Al detectarte se distorsionan las letras de su nombre y aparece **TE VIO** en rojo durante 1,3 segundos. Solo el jugador perseguido ve el efecto. Rompé la línea de visión y seguí caminando. Puede olfatear una huella reciente y prolongar la búsqueda. Repetí la prueba varias veces porque cada intento tiene un 35 % de probabilidad de éxito. Volvé a probar agachado para evitar dejar huellas.

El Flashbang puede detectarte desde el principio y actualizar su ruta mientras te movés detrás del muro. La barra rápida indica a qué distancia te rastrea. Ninguno atraviesa el muro ni enciende la mecha por detectarte detrás de él.

## Pasillo para probar la pérdida de visión

Desde un punto fijo elegí **Escenarios con bloques → Construir pasillo**. Dejá una franja de 19 × 5 bloques y 6 de alto a cielo abierto hacia +X. Invocá al Demoledor o al Cazador desde el mismo punto. Esperá a que te vea y se acerque a unos 7 bloques. En el chat, pulsá **Cerrar pasillo con piedra a +4 X** antes de que llegue al hueco. No te desplaces hasta que el muro esté colocado.

Si querés repetirlo, usá otra franja vacía o retirá manualmente la pared frontal de 3 bloques de ancho. **Limpiar** retira entidades de prueba cercanas y conserva el terreno. El laboratorio no restaura automáticamente las reglas al salir.

## Desactivar las tácticas

En una partida individual, abrí **Esc → Mods → Hardcore Creepers → Configurar → Ajustes del mundo**.

- **Inteligencia artificial → IA por variante** controla las once variantes. Al apagarlo, todas recuperan la persecución de la 1.3.0.
- **Variante → Habilidades → Usar táctica propia** permite desactivar una sola sin afectar a las demás.

En un servidor se usan `enhancedAI` en `[ai]` y `variantAI` en `[nombre.abilities]` del [archivo de configuración](PERSONALIZACION.md). Ambos valen `true` por defecto. El interruptor general tiene prioridad. Apagar una táctica no revierte una mecha que ya se encendió. Los cambios de IA no alteran la distancia normal de inicio de mecha, el daño, el botín ni la progresión.

## Probar los intervalos del Tempestad

Con la IA activa, la primera carga llega tras 0,4 segundos de persecución cercana. El intervalo posterior es fijo y se puede ajustar en **Tempestad → Habilidades → Segundos entre cargas**. La opción predeterminada es 4 segundos. Probá 3 si querés un ritmo más rápido. Para probar la mecha, acercate hasta que caiga el primer rayo, alejate hasta que veas la bocanada de humo y volvé a acercarte mientras sigue persiguiéndote. Repetilo cuatro veces. Mirá el contador junto al nombre. El máximo baja de 4 a 2 segundos. El aro celeste y los tres signos rojos anuncian el último medio segundo.

El salto necesita línea de visión, terreno firme y espacio para todo el cuerpo. Si un lado está obstruido intenta el otro. No salta mientras la mecha está encendida ni si su objetivo está a menos de 5 bloques. Al llegar a cinco cargas, sigue intentando saltar a cada intervalo y alterna el lado preferido. El contador del laboratorio permanece en 5/5 y las siguientes descargas de persecución no suman velocidad ni daño.
