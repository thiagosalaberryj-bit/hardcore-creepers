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

## Multijugador real pendiente

Repetí con un servidor privado de pruebas independiente, dos clientes en equipos separados, misma versión y configuración, registrando latencia, distancias y posiciones. En copias equivalentes recorré la misma ruta, primero juntos y luego en regiones separadas. Medí con `/tick query` y una captura de JFR del dedicado, separá calentamiento y ventana estable, y anotá versiones y resultados de cada cliente. Los jugadores simulados no prueban la red, sincronización de pantalla, FPS ni coste de dos clientes conectados.
