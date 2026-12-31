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

## Medición multijugador pendiente

La [prueba funcional con dos clientes locales](TESTING.md#dos-clientes-en-un-servidor-local) comprobó sincronización, cobros y reconexión fuera de la matriz. No se cronometró esa sesión.

Repetí con un servidor privado de pruebas independiente, dos clientes en equipos separados, misma versión y configuración, registrando latencia, distancias y posiciones. En copias equivalentes recorré la misma ruta, primero juntos y luego en regiones separadas. Medí con `/tick query` y una captura de JFR del dedicado, separá calentamiento y ventana estable, y anotá versiones y resultados de cada cliente. Los jugadores simulados no prueban la red, sincronización de pantalla, FPS ni coste de dos clientes conectados.
