# Medir el servidor dedicado

La tarea opcional `runBenchmark` crea una instancia de desarrollo de NeoForge 21.1.265 sobre Minecraft 1.21.1. Carga un mod de instrumentación desde `src/benchmark` y, según el modo, el **JAR de producción** y los complementos locales. No modifica `run/` ni usa sus mundos. Nunca agregues el módulo de ensayo a un servidor de jugadores.

## Reproducción

Usá JDK 21. Hace falta un `run/eula.txt` previamente aceptado por el operador. La tarea rechaza la ejecución si falta. Los modos con integración requieren los archivos indicados en [compatibilidad](COMPATIBILITY.md) bajo `run/mods/`. Se copian por nombre exacto. No se descargan ni se distribuyen con el proyecto.

| Modo | Hardcore Creepers | Improved Mobs y TenshiLib |
|---|---|---|
| control | Ausente | Ausentes |
| mod | JAR de la rama | Ausentes |
| control-im | Ausente | Presentes |
| mod-im | JAR de la rama | Presentes |

En Windows con PowerShell, ejecutá de a un servidor por vez.

```powershell
foreach ($mode in 'control','mod','control-im','mod-im') {
    .\gradlew.bat "-Pbench=$mode" -PsampleTicks=40 runBenchmark
    if ($LASTEXITCODE) { throw "Falló $mode" }
}
```

En Linux, desde la raíz, usá el mismo tamaño de ventana.

```bash
for mode in control mod control-im mod-im; do
  ./gradlew "-Pbench=$mode" -PsampleTicks=40 runBenchmark || exit 1
done
```

Cada instancia imprime `Benchmark` y la ruta única bajo `build/oss-bench/`. Conservá las cuatro carpetas exitosas. Pasá sus rutas exactas, separadas por espacios, a `python tools/benchmarks.py` y redirigí la salida a un CSV nuevo. El analizador exige un modo por carpeta, ventanas de igual longitud, ticks consecutivos, los 30 casos, persecuciones activas y detonaciones simultáneas. Rechaza ejecuciones parciales y errores del servidor. No mezcles carpetas de distintas revisiones. Cada carpeta incluye `samples.csv`, `complete.txt`, configuración y registros locales. Compartí solo datos depurados.

## Protocolo

- Mundo plano nuevo de pradera, semilla 20261230, dificultad Normal, mediodía despejado, sin aparición natural tras la inicialización, cambios de clima, botín ni daño al terreno. Distancia de vista y simulación 5, área forzada de 6 × 6 chunks, acceso limitado a loopback, heap máximo 3 GiB. El perfil sin seleccionar conserva los valores Custom.
- Configuración al tick 20, primera tanda al tick 100. Se colocan 0, 10, 25, 50, 100 y 200 creepers persistentes en filas de hasta 20, separados 1,5 bloques. Veinte ticks de preparación por caso. La ventana de medición admite de 40 a 1200 ticks, 60 por defecto. Los casos de explosión y gas incluyen el pico inicial.
- **NORMAL** observa entidades con IA sin objetivo asignado. **MIXED** alterna en orden de red las once variantes. En los controles todos son creepers del juego base. Se aplican funciones de variante reales y se comprueban etiquetas, vida máxima, potencia y mecha contra los valores publicados.
- **CHASE** reparte cazadores entre dos jugadores simulados sin conexión. Se asigna el objetivo al empezar. El número solicitado es el inicial. Se cuentan objetivos activos por tick y puede haber pérdidas de objetivo o explosiones. En el control persiguen creepers normales.
- **BLAST** enciende todas las mechas de normales a la vez, sin IA y con invulnerabilidad para evitar que se maten entre sí. Se cuentan los eventos de detonación. **GAS** suma una nube por cada diez creepers o fracción, hasta 20. El control crea las mismas entidades de nube sin la lógica del Corruptor. La medición aísla la propagación, sin explosión previa.
- Se descartan entidades de la tanda y se usa una nueva JVM por modo. El orden de casos es fijo. La semilla no fija cada decisión de IA, el recolector ni el planificador del sistema.

TenshiLib consulta los canales de la conexión durante el ingreso. En las dos configuraciones que lo incluyen, el banco conecta el transporte compartido de FakePlayer a un canal Netty en memoria. No hay tráfico ni negociación con un cliente real. Esta adaptación se limita a las fuentes de ensayo. Para comprobar la ruta de daño y el alcance del gas por separado usá [las pruebas de servidor](TESTING.md#verificación-automática-en-servidor-dedicado).

## Perfilado por escenario

Para obtener muestras de CPU en una sesión de diagnóstico, ejecutá `./gradlew -Pbench=mod-im -PsampleTicks=60 -PbenchProfile runBenchmark`. También se admite `mod`, `control` y `control-im`. El indicador habilita Java Flight Recorder del JDK 21 y marca cada ventana desde el inicio del escenario hasta el último tick medido. El servidor guarda `benchmark.jfr` junto a `samples.csv` en la instancia nueva. Verificá `complete.txt` antes de analizarla.

Ejecutá `java tools/FlightReport.java RUTA/benchmark.jfr` y guardá la salida CSV. El informe pide 30 ventanas distintas y cuenta muestras de ejecución del hilo del servidor dentro de cada intervalo. Una pila puede contener navegación, explosión, creación del campo, mantenimiento del gas o código de Improved Mobs a la vez. Los conteos se superponen. Un cero indica que el muestreo no capturó esa pila. No equivale a coste cero ni a un tiempo medido en milisegundos. No combines estas ventanas con las series sin perfilado. Conservá los archivos JFR fuera de Git porque pueden contener rutas y propiedades de la JVM.

El 31 de diciembre se completaron las [30 ventanas de diagnóstico](benchmarks/2026-12-31-flight.csv) en este equipo con Improved Mobs, 60 ticks por caso y el [JAR de la prueba de accesibilidad](TESTING.md#accesibilidad-y-chat-alto). En BLAST con 200 entidades, 14 de 25 muestras pasaron por `Explosion`. En GAS con 200, de 11 muestras se encontró una en `CloudSpread` y una en `CorruptorGas`. El tamaño de la muestra de gas es insuficiente para recomendar un cambio de algoritmo. Windows informó de contadores PDH no disponibles, por lo que se usaron únicamente las pilas de Java y los marcadores de escenario para este diagnóstico.

## Interpretación

`mean_mspt`, `p95_mspt` por rango más cercano y `max_mspt` salen del arreglo de tiempos de tick del servidor, en milisegundos. El evento Post lee el índice del tick actual después de su registro. `tps` divide los ticks por el intervalo de reloj monotónico. Ventanas cortas pueden superar levemente 20 por temporización. `cpu_pct_one_core` compara tiempo de CPU del proceso con tiempo real y puede superar 100. `peak_heap_mib` es el máximo muestreado de heap usado antes o después de GC, sin memoria nativa ni GPU. El observador y el arranque en caliente influyen en la medición.

Compará **mod contra control** y **mod-im contra control-im** en la misma fila de escenario y cantidad. Usá la fila cero para distinguir el coste fijo. Una muestra por modo sirve de diagnóstico inicial. Para valorar una optimización repetí al menos tres pares alternando el orden, mantené hardware, JDK y carga de fondo, y publicá medianas y dispersión. Para IA a largo plazo usá ventanas mayores e informá cuántos siguen persiguiendo. Para picos compará el máximo y el tick en bruto.

## Resultados del 30 de diciembre de 2026

[CSV de los 120 casos](benchmarks/2026-12-30.csv) con tiempos, CPU del proceso, heap, detonaciones y objetivos activos. Se midieron 4800 ticks en cuatro JVM consecutivas en orden control, mod, control-im y mod-im. Cada fila recoge una sola ventana de **40 ticks**, unos dos segundos. El equipo también se usó para desarrollo. No se controlaron la frecuencia de CPU, las tareas de fondo ni los ciclos de GC.

Equipo local con AMD Ryzen 9 9900X3D de 12 núcleos y 24 procesadores lógicos, 31,1 GiB físicos visibles, Windows 11 amd64 compilación 26300, Temurin 21.0.13.1+2-LTS, Gradle 9.3.1, NeoForge 21.1.265, Minecraft 1.21.1, Improved Mobs 1.16.1 y TenshiLib 2.4.0 en los dos modos IM. No hubo clientes gráficos. El banco de la rama se puede reproducir desde `6627568`. El segundo par usa la adaptación de FakePlayer para TenshiLib descrita arriba.

Valores con 200 creepers iniciales. Cada celda muestra **media / máximo** en milisegundos por tick. GAS incluye 20 nubes.

| Escenario | Control | Mod | Control + IM | Mod + IM |
|---|---:|---:|---:|---:|
| NORMAL | 1,734 / 2,441 | 2,079 / 3,639 | 1,969 / 3,404 | 2,508 / 13,706 |
| MIXED | 1,770 / 2,707 | 2,260 / 5,127 | 1,671 / 2,319 | 2,156 / 3,511 |
| CHASE | 3,167 / 24,358 | 3,265 / 24,014 | 5,502 / 39,420 | 4,889 / 27,760 |
| BLAST | 6,007 / 221,444 | 6,065 / 224,116 | 7,360 / 274,226 | 6,981 / 257,936 |
| GAS | 3,085 / 4,540 | 3,747 / 29,382 | 3,207 / 7,053 | 3,676 / 26,073 |

Los promedios por ventana van de 19,88 a 20,12 TPS. A 100 y 200 detonaciones simultáneas los cuatro modos superaron los 50 ms en al menos un tick. Un p95 bajo puede omitir el único tick explosivo. En GAS con 200 entidades el pico pasó de 4,540 a 29,382 ms sin IM y de 7,053 a 26,073 ms con IM. Conviene perfilar la construcción inicial de campos antes de decidir cambios. Las diferencias entre modos requieren repeticiones, especialmente en persecución y CPU.

Se excluyeron un piloto con generador plano incompleto, un arranque de control que todavía incluía recursos de producción, una corrida con classpath anterior y un intento de control-im sin canal simulado. El JAR de la medición tenía SHA-256 `032995b10a120e24944761bb0f27a75947f7306ffac969f659fd4401c7a7e20a`. La corrección posterior de empaquetado quitó nueve directorios vacíos. Los archivos del JAR de Windows de `1f5332c` coincidían byte por byte con los del medido. Tras el [ajuste de shaders y partículas](AUDIT.md#controles-específicos-y-pendientes) se repitieron las pruebas de gas y daño. La matriz de rendimiento corresponde al binario original.

### Comprobación de multiplicadores

En [las pruebas de servidor](TESTING.md#verificación-automática-en-servidor-dedicado), un impacto de 10 PV sobre una vaca produjo las siguientes pérdidas, idénticas con y sin Improved Mobs. Se observaron 15 PV para Normal, 18 para Acechador, 23 para Emboscador, 45 para Demoledor, 24 para Cazador, 17 para Kamikaze, 50 para Fantasma, 23 para Corruptor, 15 para Tempestad, 2,5 para Flashbang y 28 para Singularidad. El efecto de Olor llegó al observador a 32 bloques y dejó fuera al de 33. Estos ensayos se ejecutaron aparte del cronometraje.

## Segunda ejecución de la matriz

El 30 de diciembre se repitieron los [120 casos](benchmarks/2026-12-30-repeat.csv) en el mismo equipo con JVM nuevas, 40 ticks por caso y orden inverso de los modos (mod-im, control-im, mod, control). Se usó el JAR de desarrollo del PR 2 con SHA-256 `902db2d94296f292301d3b4e641c7182707ceee2d7b730195edf7f36572340ba`. Se validaron los 4800 ticks con `tools/benchmarks.py`. Se mantienen separadas las dos series porque cambió el binario.

Con 200 detonaciones simultáneas, los cuatro máximos volvieron a superar 50 ms (entre 256,800 y 273,065 ms). Con 20 nubes y 200 creepers, los máximos de GAS fueron 5,885 y 31,360 ms sin IM, y 4,143 y 33,489 ms con IM, en orden control y mod. Hace falta una réplica en otro equipo con el mismo binario.

## Dos clientes conectados por TCP

Se utilizó el mismo equipo y JAR de la segunda ejecución, con [dos clientes de Minecraft](TESTING.md#dos-clientes-en-un-servidor-local) conectados por `127.0.0.1`. Se comparó Hardcore Creepers solo (A) con Hardcore Creepers más Improved Mobs 1.16.1 y TenshiLib 2.4.0 (B). No se midió un servidor sin Hardcore Creepers en esta serie.

1. Reiniciar servidor y clientes desde una copia idéntica del mundo migrado de 2.1.0. Perfil Avanzado, día 9, dificultad Normal, mediodía fijo, sin cambios de tiempo, aparición natural, botín ni daño al terreno. Servidor con vista y simulación 5, heap máximo de 2304 MiB y `ActiveProcessorCount=5`. Cada cliente con 2500 MiB, `ActiveProcessorCount=6`, 820 × 480, límite de 35 FPS, vista 4 y partículas mínimas.
2. Después de reconectar, colocar a los dos jugadores quietos sobre vidrio, separados nueve bloques y seis por encima de los creepers. Usar tandas consecutivas de 0, 50 y 200 normales persistentes e invulnerables, en filas de hasta 20 a 1,4 bloques. Aplicar `hc4:variant/normal`, asignar objetivos alternos al inicio y dejar la IA activa. Descartar la tanda al terminar. La columna `mean_targeted` cuenta cuántos conservaban un jugador como objetivo en promedio.
3. Descartar 100 ticks de calentamiento por tanda y medir 300. Comprobar que ambos jugadores y todos los creepers sigan vivos. Cada cinco ticks enviar a ambos clientes un identificador por un canal de NeoForge y devolverlo desde el hilo de red. Medir el intervalo con `System.nanoTime()` en el servidor. Exigir 60 respuestas de cada cliente por ventana. Este tiempo de ida y vuelta (RTT) incluye el procesamiento del mensaje. Quedan fuera el retardo de entrada, la presentación del fotograma y el transporte por LAN o Internet.

La sonda local de este ensayo se cargó aparte en los tres procesos. La tarea `runBenchmark` automatiza únicamente la matriz con jugadores simulados.

### Resultados locales del 30 de diciembre

Las [18 ventanas medidas](benchmarks/2026-12-30-network.csv) proceden de seis sesiones en orden A, B, B, A, A, B. Cada fila de la tabla reúne 900 ticks y 360 respuestas de ambos clientes. Los percentiles se calcularon por rango más cercano sobre las muestras individuales de las tres ventanas. Para TPS y CPU se sumaron los tiempos de las ventanas. CPU corresponde al proceso servidor en porcentaje de un núcleo lógico y el heap se expresa en MiB.

| Creepers | Improved Mobs | TPS | MSPT medio / p95 / máximo | Ticks > 50 ms | RTT p95 (ms) | CPU (%) | Heap máximo |
|---:|:---:|---:|---:|---:|---:|---:|---:|
| 0 | No | 20,003 | 0,730 / 1,270 / 2,053 | 0 | 0,842 | 5,0 | 326,4 |
| 0 | Sí | 20,011 | 0,828 / 1,381 / 2,219 | 0 | 0,827 | 4,9 | 371,0 |
| 50 | No | 19,999 | 1,913 / 3,419 / 8,473 | 0 | 0,836 | 19,3 | 374,0 |
| 50 | Sí | 20,004 | 3,386 / 5,822 / 119,250 | 6 | 0,819 | 31,8 | 458,9 |
| 200 | No | 19,992 | 4,314 / 6,714 / 26,832 | 0 | 1,320 | 20,4 | 379,0 |
| 200 | Sí | 20,002 | 8,615 / 12,102 / 185,780 | 6 | 1,269 | 33,1 | 465,7 |

Los 2160 mensajes tuvieron respuesta. Los 12 ticks de más de 50 ms se concentraron en los ticks 99 y 100 de cada ventana con creepers e Improved Mobs. Un promedio cercano a 20 TPS puede ocultar estas pausas. La creación simultánea y la geometría que impide alcanzar a los jugadores pueden sincronizar tareas de IA. Las siguientes series separan el efecto del escalonamiento y el de una ruta transitable.

En una sesión adicional con Improved Mobs se activó JFR con `settings=profile`. Se cruzaron las marcas de fin y duración de los cuatro ticks lentos con los eventos `jdk.ExecutionSample` del hilo del servidor. De 25 muestras coincidentes, 23 pasaron por `PathFinder` y 21 por `FlyRidingGoal.checkFlying` de Improved Mobs. La mayor pausa de GC registrada en esos intervalos fue de 6,12 ms. El muestreo orienta dónde investigar, sin repartir el coste exacto entre mods. Esta sesión se excluyó de los promedios.

En otra sesión exploratoria con Improved Mobs se dividió cada tanda en diez grupos iguales separados por cinco ticks. Se calentó durante 100 ticks tras el último grupo. Con 50 creepers se observaron 3,337 ms de media, 7,275 de p95 y 30,404 de máximo. Con 200 fueron **8,728 / 20,936 / 39,321 ms**. Desaparecieron los ticks por encima de 50 ms en esa pasada, pero el p95 subió. Hubo pruebas de la wiki en el mismo equipo durante parte de la sesión. Hace falta repetir ambas condiciones sin carga externa antes de concluir que escalonar apariciones sea beneficioso. No se cambió la mecánica.

### Apariciones simultáneas y escalonadas con Improved Mobs

Se repitió la comparación con el [JAR de la corrección visual](TESTING.md#revisión-visual-local), Improved Mobs y TenshiLib. Se mantuvieron la plataforma, el perfil y las dos conexiones TCP locales. Cada sesión empezó en una JVM nueva y otra copia del mismo mundo. Los dos jugadores volvieron a entrar a la vez antes de medir. Se dejó fuera a JFR y se evitó ejecutar la wiki y otras compilaciones durante las ventanas.

En cada sesión se compararon dos formas de crear 50 y 200 creepers. En A se crearon todos en el mismo tick. En B se crearon diez grupos iguales cada cinco ticks. En ambos casos la última aparición ocurrió en el tick 45 de preparación. Se descartaron otros 100 ticks antes de medir 300. Esto mide la actividad posterior a la aparición y excluye el coste de crear las entidades. El orden para 50 y 200 fue AB y BA en la primera sesión, BA y AB en la segunda, y AB y BA en la tercera.

Las [12 ventanas del 30 de diciembre](benchmarks/2026-12-30-pairs.csv) suman 3600 ticks y 1440 respuestas. Se verificó que todos los creepers conservaran un jugador como objetivo. Cada fila agrupa tres ventanas. Las medias, los p95 y los máximos se calcularon sobre las muestras individuales. La columna `peak_tick` del CSV identifica el tick más lento de cada ventana.

| Creepers | Grupos | MSPT medio | p95 (ms) | Máximo (ms) | Ticks > 50 ms | RTT p95 (ms) |
|---:|---:|---:|---:|---:|---:|---:|
| 50 | 1 | 3,277 | 5,045 | 144,992 | 5 | 0,979 |
| 50 | 10 | 2,843 | 5,827 | 23,960 | 0 | 0,900 |
| 200 | 1 | 8,370 | 11,688 | 215,055 | 6 | 1,353 |
| 200 | 10 | 8,555 | 20,598 | 40,611 | 0 | 1,359 |

Con 200 creepers simultáneos, el máximo cayó en el tick 100 las tres veces. Al escalonar las apariciones, ningún tick superó 50 ms, pero aumentaron el p95 y ligeramente la media. El resultado es compatible con un reparto del trabajo entre más ticks. No demuestra un ahorro total de CPU ni justifica cambiar el ritmo de aparición del juego. Falta repetir con objetivos accesibles y en otra máquina. La prueba sigue limitada a TCP local.

### Rutas transitables con dos clientes

El 31 de diciembre se usó el JAR de `49ca50e` (SHA-256 `2e576f864d6193e05248566e3a1ca5f67dd56c14978a0225606bd969b9980349`), el mismo equipo y la misma configuración de red local de las sesiones anteriores. El terreno era plano y ambos jugadores estaban en el suelo, en X −127,5 y 128,5, a 256 bloques entre sí. Se mantuvieron los mismos grupos y la espera de 100 ticks después de la última tanda. Las ventanas se ampliaron de 300 a 600 ticks. Las ventanas excluyen la creación de entidades y la reconexión.

Se dividieron los creepers normales por igual entre los jugadores. Cada grupo partió de una grilla de diez columnas con separación horizontal de 1,3 bloques, filas cada 1,2 bloques y Z inicial 10. Se devolvía al creeper a su columna en Z 14 al acercarse a menos de 6 bloques o alejarse más de 25. Se detenía su navegación al reubicarlo y se reponía el objetivo cada diez ticks si faltaba. Esta carga artificial permite mantener rutas transitables sin detonaciones. Incluye el coste de las reubicaciones, por lo que no representa una partida sin intervención.

La primera prueba exploratoria sin reposición perdió objetivos. Se descartó de la comparación. En la serie controlada se comprobó el número de objetivos por tick, 120 respuestas por cliente y ventana, y el regreso de ambos jugadores al punto de partida. Al revisar el guardado, se admitieron únicamente nuevos avistamientos del Normal, sus fechas y un contador inicial en cero. Se verificaron por separado el inventario, la experiencia, las bajas y los cobros. La primera sesión requirió volver a comparar el guardado fuera del juego porque el control original rechazaba incluso esos avistamientos.

El [CSV por ventana](benchmarks/2026-12-31-routes.csv) incluye CPU, memoria y latencia. Se alternó el orden de una y diez tandas para 50 y 200 entidades y se invirtió en la segunda sesión con Improved Mobs. La tabla agrupa los ticks individuales de las dos sesiones con Improved Mobs y de una sin él. Todos los tiempos están en ms.

| Improved Mobs | Creepers | Tandas | Ticks | Media | p95 | Máximo |
|---|---:|---:|---:|---:|---:|---:|
| Sin | 50 | 1 | 600 | 1,787 | 2,967 | 7,420 |
| Sin | 50 | 10 | 600 | 1,573 | 2,285 | 6,436 |
| Sin | 200 | 1 | 600 | 4,018 | 8,056 | 13,523 |
| Sin | 200 | 10 | 600 | 4,092 | 5,876 | 8,464 |
| Con | 50 | 1 | 1200 | 2,046 | 3,451 | 19,040 |
| Con | 50 | 10 | 1200 | 2,168 | 3,517 | 19,076 |
| Con | 200 | 1 | 1200 | 5,069 | 9,361 | 14,681 |
| Con | 200 | 10 | 1200 | 5,189 | 8,075 | 14,758 |

Los 2880 mensajes recibieron respuesta en loopback. Ninguno de los 7200 ticks superó 50 ms. Los picos de la plataforma inaccesible no se reprodujeron con estas rutas. También cambiaron la separación y la reposición de objetivos. Con un solo equipo y un único control sin Improved Mobs, los datos no permiten aislar una causa ni justifican cambiar la IA o el ritmo de aparición.

### Réplica en dos equipos físicos

Usá un dedicado privado con autenticación y lista de permitidos, dos cuentas y un cliente por equipo. Mantené el mismo JAR, versión de Java, mods y configuración por tanda. Registrá hardware, ubicación del servidor y conexión de cada cliente. Sincronizá los relojes para comparar intentos de entrada, guardá los tiempos del servidor por separado y repetí la [prueba de reconexión](TESTING.md#dos-clientes-en-un-servidor-local). No expongas el entorno local de ensayo a la red.

Repetí A y B alternando el orden sobre copias equivalentes. Después de la prueba estática, recorré una ruta común y luego separá a los jugadores en regiones distintas. Anotá por ventana el ping de cada cliente, pausas y FPS. Registrá `/tick query` y usá Java Flight Recorder (JFR) en una pasada aparte para localizar los picos. Identificá el método de medición de latencia y mantené las series de LAN y loopback separadas.
