# Etapa 3 · Los siete encuentros de la 2.2.0

Cliente integrado de Minecraft 1.21.1 con NeoForge 21.1.265 y Java 21. Rama `codex/world-events`. La revisión conserva la dificultad de los siete eventos.

## Cómo repetirla

1. Ejecutá `.\probar-eventos.ps1 -PselectorCheck` y después `.\probar-eventos.ps1 -PselectorCheck -PscoreCheck`. La primera pasada debe registrar 16 entradas. Incluye las dos vistas previas del selector. La segunda comprueba las cinco pistas regionales y el cruce de ríos en Bosque.
2. Ejecutá las [pruebas cortas del plan](../PLAN_REVISION_2.2.0.md#3-siete-encuentros-y-balance) de a una. Los registros de esta revisión están en `build/muestras/revision-2.2/etapa3/` en la máquina de prueba. Las capturas se generan en `build/phase-four-client/screenshots/`.
3. Ejecutá `.\probar-eventos.ps1 -PstageThree`. Se crea un mundo plano de semilla 1234 en supervivencia, dificultad Normal y perfil Avanzado. El servidor procesa todos los ticks a velocidad acelerada. La prueba inicia cada encuentro en su escenario, con los tiempos predeterminados, y sigue el calendario hasta el cierre. Los encuentros se fuerzan para aislarlos del sorteo. La prueba de calendario se ejecuta aparte con `.\gradlew.bat --offline build`.
4. Comprobá que termine con `STAGE3 errors=0`. Gradle falla si falta el resultado. Los ensayos de interrupciones reutilizan el mundo descartable y uno de ellos lo cierra y vuelve a abrir.

## Lectura de las mediciones

El recorrido automático mantiene al jugador en la zona, usa resistencia para observar el final del evento y aísla los refuerzos de las apariciones naturales. El contador de ingresos registra entidades etiquetadas al entrar al mundo. El pico cercano es una muestra por segundo en un radio de 64 bloques por eje. Esas cifras dependen de las rutas y de la semilla aleatoria del servidor. El cupo de cada encuentro usa otra zona de recuento.

| Evento | Evidencia de la prueba corta | Interpretación |
|---|---|---|
| Tormenta de arena | Vendaval III avanzó 0,44 bloques agachado, 1,49 caminando y 6,17 al correr. Alcanzó 3,14 de altura con toque vertical y 4,18 manteniendo la tecla. | Aterrizó con 20 puntos de vida en llano y 15 al sumar una caída de ocho bloques. Es el encuentro regional con más refuerzos permitidos, un cupo de siete en la zona de recuento y un intento ordinario cada 5 s en Avanzado. |
| Bosque de sombras | Hubo salto y flanqueo. Zancada III pasó de 5,61 a 6,73 bloques/s en llano. Subió un bloque de frente y conservó el paso de 0,6 al agacharse. | La ganancia medida fue del 20 %. Entrar en río normal, río congelado y volver al cerezal mantuvo el episodio. |
| Niebla tóxica | Dos fugas, olor activo y un refuerzo en la muestra corta. Estela III hizo cuatro puntos de daño a ambos objetivos después del impacto y retiró la ralentización. | El daño del gas habilita el rastreo reforzado. El agua limpia el olor. El Cazador de la escena corta murió por la explosión del Corruptor, por eso se mide por separado. |
| Visitantes | Hubo refuerzo y aviso. Una pared interrumpió el cruce. El amanecer canceló la visita sin crédito y una explosión posterior dejó el cristal intacto. | El cruce tiene 46 ticks de aviso. Velo III migró de 8 a 10 puntos, absorbió uno sin perder vida y dejó de mostrar corazones al reaparecer sin pechera. |
| Oscuridad profunda | Ocho casos de visión correctos, incluidos pared y línea abierta. Hilo registró 13 puntos y volvió a uno. | El Fantasma pasó a velocidad ×1,30 y a alcance 60. Al terminar recuperó la velocidad base. En los dos recorridos por cuevas naturales hubo refuerzos a −2 y 0 bloques de altura relativa. |
| La tormenta eterna | Las cinco fases y sus seis segmentos de audio se iniciaron. Los 22 avisos se apagaron al impactar. El primer campo produjo 20 pulsos entre los ticks 126 y 202. | La carga azul deja 1,75 / 1,50 / 1,25 / 1,00 / 0,75 s a 20 ticks/s. En Avanzado los intentos de refuerzo se separan 21 / 15 / 11 / 10 / 8 s. El cálculo del cupo compartido se comprueba con grupos de hasta 30 jugadores simulados. |
| La noche del horizonte | Dominio III y Velo III juntos dieron +3 de alcance de bloques, +0 de ataque, imán operativo y 10 puntos de Velo. La mecha se activó a 8 bloques y quedó inactiva a 8,1. | Hay 5 s de aviso de pozo. El primer golpe del núcleo requiere 1 s de contacto y los siguientes llegan cada 0,75 s. El último minuto concentra seis pulsos, incluidos el cambio de fase y la liberación. |

## Ciclos completos y balance

En la última pasada cada encuentro entregó una victoria y cerró el episodio. El sueño quedó libre en los siete casos. El resultado en `validacion.txt` fue `STAGE3 errors=0`. El control de Paso del vacío confirmó que un golpe interrumpe la canalización. La compilación posterior pasó los controles de Gradle y ninguna de las 27 clases de laboratorio revisadas se incluyó en el JAR.

| Encuentro | Segundos con aviso | Ingresos etiquetados | Pico cercano |
|---|---:|---:|---:|
| Arena | 195 | 36 | 2 |
| Bosque | 195 | 17 | 1 |
| Niebla | 195 | 17 | 2 |
| Visitantes | 195 | 17 | 3 |
| Oscuridad | 195 | 17 | 1 |
| Tempestad | 599 | 50 | 2 |
| Horizonte | 600 | 12 | 4 |

Tempestad termina un segundo antes del cambio solar según la regla del calendario. Horizonte llegó al amanecer con cuatro fases, doce pulsos y tres oleadas. Hubo hasta cuatro pozos activos a la vez. Un golpe de dos puntos contra un escudo orbital pasó a 1,1 antes de otras mitigaciones. Un objeto expuesto se elevó 1,94 bloques por encima de su par bajo techo.

**Cazador.** Se midió desde 18 bloques hasta entrar a 8, sobre la misma pista recta. Sin olor tardó 21, 20 y 20 ticks. Con contaminación tardó 21, 20 y 21. En cada pareja, a 110 bloques, la IA de rastreo solo aceptó al objetivo contaminado y lo descartó después de entrar al agua. Es una comprobación de adquisición de objetivo a distancia. El tiempo hasta el primer golpe y las muertes en combate abierto siguen pendientes.

**Lectura de balance.** Arena generó algo más del doble de ingresos por minuto que cada uno de los demás regionales. En Visitantes se llegaron a concentrar tres enemigos cerca del refugio. En Tempestad la última señal azul deja menos de un segundo y en Horizonte la mitad de los pulsos cae en el último minuto. Esos son los momentos que conviene observar con jugadores. Los recuentos de un jugador protegido e inmóvil no permiten ordenar los eventos por letalidad.

## Correcciones y controles

- **Terreno en Horizonte.** Antes del arreglo, a los 300 ticks quedaba una reserva invisible de andesita en el sector contiguo a uno forzado. Se actualizaban los bloques y la entidad llevaba cero ticks. `RisingBlock` calcula ahora el regreso con el tiempo de juego del mundo. El bloque también descarta la entidad vencida. Al repetir la prueba se encontró andesita y cero entidades. El pulso largo conserva 14 ticks de subida, 160 suspendido y 14 de bajada.
- **Interrupciones a las 4:15.** Se reprodujo la suspensión larga en tres posiciones por caso. Se comprobaron piedra en (−501, −61, 1), grava en (−498, −61, 1) y andesita en (−495, −61, 1). Se probó cancelación, descarte de la entidad, descarga y recarga efectiva del sector y reapertura del mundo. Se revisaron el material, el espacio superior, los objetos sueltos y las entidades suspendidas. Se comprobó el bloqueo del sueño durante el aviso y su liberación al cancelar.
- **Música al cambiar de dimensión.** La descarga del nivel del cliente libera la referencia a la pista del mundo anterior aunque el canal ya haya dejado de recibir actualizaciones. En el primer recorrido se iniciaron las cinco pistas. En la repetición se verificó que no quedara una referencia al entrar al Nether desde Oscuridad profunda. El volumen general del cliente estaba en cero al final de esa pasada, por lo que ese último control por sí solo no demuestra el corte de una pista audible.
- **Nube del Corruptor.** La prueba `.\probar-eventos.ps1 -PgasCheck` registra la distancia de niebla aplicada al terreno, la exposición que reconoce el servidor y capturas a 0°, 90°, 180° y 270°. También ensaya salida, reingreso, tercera persona y las fugas de la mecha. La nube principal usa la conversión habitual del Corruptor y se mantiene 320 ticks para tomar las muestras. La escena de mecha usa la fuga real de 36 ticks.

**Visibilidad comprobada.** El terreno ya quedaba oculto a 4,8 bloques en las cuatro orientaciones. En la captura a 270° se veían el sol y las nubes por encima del gas. Las capas del cielo ahora respetan el mismo umbral de opacidad que el cielo regional. En la segunda pasada, las 13 muestras coincidieron con la exposición del servidor. En el centro se midieron 4,8 bloques en las cuatro direcciones y en tercera persona. Fuera de la nube se volvió a los 34 de la bruma regional. Con una fuga de radio dos a tres bloques de distancia se veía el entorno. Debajo del jugador, la misma fuga tapó el fondo y al disiparse devolvió la vista. Las capturas `gas-140.png`, `gas-294.png`, `gas-339.png` y `gas-370.png` muestran esos casos.

**Aislamiento del ensayo.** El primer montaje medía el reloj después de la actualización solar y un Cazador mató al jugador de prueba. Se sincronizó el inicio con el calendario y se separó la medición de persecución del combate. Una pasada con teletransportes acelerados quedó bloqueada en la cola de descarga de sectores de Minecraft y se cerró solo ese proceso. Se volvió a crear el mundo. La descarga y el regreso se hacen a velocidad normal. El ensayo de Paso del vacío usa una zona abierta para que una pared no interrumpa el trayecto antes del golpe.

## Límites

Los tiempos del servidor acelerado permiten revisar la secuencia, las victorias y la limpieza de efectos. El audio se evalúa en las pasadas cortas a velocidad normal. La primera pasada acelerada saturó los canales del cliente, por lo que esa prueba omite la reproducción de sonido. Para evaluar la mezcla, la legibilidad de los avisos, las muertes y el margen real para reaccionar faltan partidas sin protección en terreno natural y una prueba con varias personas. El plan de revisión incluye los comandos de supervivencia.
