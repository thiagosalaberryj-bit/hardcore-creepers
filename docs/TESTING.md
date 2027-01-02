# Laboratorio y pruebas

Para una primera compilación seguí [Desarrollo](DEVELOPMENT.md). El JAR queda en `build/libs/`. Ejecutá `./gradlew check` para las pruebas del mod o `./gradlew build` para incluir el empaquetado. En Windows reemplazá `./gradlew` por `.\gradlew.bat`.

## Testing Tools

Las herramientas están en el repositorio. Para usarlas en Minecraft, compilá la edición local. El [comparador de capturas](#comparar-capturas-del-bestiario-y-los-eventos) funciona directamente en el navegador.

| Quiero probar | Cómo empezar |
|---|---|
| Eventos, perfiles, días, daño y kits | [Panel de supervivencia](#selector-de-eventos-y-kits-de-supervivencia) con **J**. **K** repite. El atajo de ajustes visuales y de sonido (**O** por defecto) también está disponible en la edición pública desde la 3.2.0. |
| Explosiones a distancia fija | [Laboratorio](#laboratorio) con `/function hc5:lab/menu` y trucos habilitados. |
| IA actual y clásica | [Escenarios de IA](IA.md) con `/hc5_ia` y trucos habilitados. |
| Color del libro o de los eventos | Abrí [monitor.html](../tools/monitor.html) desde la copia local del repositorio. |

### Compilar e instalar

Necesitás el [repositorio completo y JDK 21](DEVELOPMENT.md), Minecraft Java 1.21.1 y NeoForge 21.1.265. Desde la raíz ejecutá lo siguiente con Python 3.11 o posterior para verificar ambos paquetes.

```sh
./gradlew build biomasLocal
python tools/verify.py
python tools/check_biomas.py
```

En Windows usá `.\gradlew.bat build biomasLocal`. La compilación por sí sola deja los archivos en `build/`.

| Archivo | Uso |
|---|---|
| `build/libs/hardcore-creepers-<versión>.jar` | Mod distribuible. La tarea `build` compila y ejecuta los controles, pero deja el laboratorio afuera de este JAR. |
| `build/biomas-local/hardcore-creepers-<versión>-biomas-local.jar` | Edición privada que incluye el mod y las herramientas. Nunca la subas a CurseForge ni a GitHub Releases. |

1. Cerrá Minecraft. Usá un perfil de pruebas y hacé una copia del mundo. Guardá cualquier JAR anterior de Hardcore Creepers fuera de `mods/`.
2. Copiá únicamente el JAR terminado en `-biomas-local.jar` a `mods/` del perfil. Las dos ediciones tienen el mismo identificador. Si las instalás juntas, el juego puede rechazar el arranque.
3. Abrí un mundo descartable de un jugador, sin abrir a LAN. Entrá en supervivencia en el mundo normal, mantené activo el calendario automático y elegí dificultad normal o difícil para ver refuerzos. El aviso de **J** y **K** confirma que está cargada la edición local.
4. Para volver a la edición pública, detené la prueba, cerrá el juego y reemplazá el JAR local por el que guardaste. Restaurá la copia del mundo si necesitás revertir todos los cambios.

**Actualización en el equipo del mantenedor.** Usá siempre el perfil existente de CurseForge **Hardcore - Biomas y eventos**. Con Minecraft cerrado, [probar-eventos.bat](../tools/probar-eventos.bat) compila, respalda el JAR privado en la carpeta del perfil y abre CurseForge. Pulsá **Jugar** en ese perfil. El instalador exige una única copia privada ya instalada y comprueba la versión de Minecraft y NeoForge. Para la primera instalación seguí los pasos manuales de arriba.

### Primera comparación

Abrí **J**, elegí **Hardcore** y el kit **Protección IV**. Escribí **30** en Día e iniciá **Tormenta de arena**. Anotá la variante, la distancia y el daño recibido. Volvé a **J**, cambiá el día a **150** y pulsá de nuevo el evento. Mantené el mismo perfil, kit y distancia para comparar. **Detener** recupera el calendario anterior. La vida, el inventario, la posición, el perfil y la hora del mundo pueden haber cambiado.

Si un evento está bloqueado, revisá el día que indica el botón. Si el calendario está desactivado después de usar el laboratorio de explosiones, con trucos ejecutá `/function hc5:lab/finalizar` y después `/hc5 aparicion activar`. Para salir de una dificultad manual usá `/hc5 dificultad auto`.

## Selector de eventos y kits de supervivencia

- **J** abre el selector. Los cuatro botones superiores marcan el perfil activo en verde. Al pulsar uno, se guarda el perfil del mundo, se fija la vida base y se cura al jugador sin cerrar el panel. Vanilla da 10 corazones, Avanzado 20 y Hardcore y Personalizado 30. La fila siguiente alterna los kits. Las flechas cambian de página y los botones al lado de los eventos permiten elegir bioma. Al pulsar el nombre del evento, busca terreno, repone el kit, cancela el anterior y te teletransporta. La primera búsqueda puede demorar mientras se generan chunks.
- **Día** acepta un número entero desde 1 hasta 89 478. También podés avanzar o retroceder de a 1 o de a 10. El valor inicial admite todos los eventos habilitados y es como mínimo 50. La dificultad muestra los puntos efectivos del perfil y su tope. El asterisco indica que el daño progresivo está desactivado. Los eventos bloqueados muestran el primer día disponible según la configuración del servidor. Una cruz indica que el evento o un requisito está desactivado.
- **K** repite el último evento iniciado con su día y bioma, usando el perfil y el kit seleccionados. **Reponer kit** sirve sin cambiar de evento. Iniciar, repetir y reponer también rellenan la vida según el perfil activo. Se conservan los modificadores de otros mods. **Detener** cancela el episodio.
- **O** abre los [ajustes de imagen y sonido de los fenómenos](PERSONALIZACION.md#imagen-y-sonido-de-los-fenómenos) en ambas ediciones. Si reasignás la tecla, el aviso de pruebas muestra la asignación actual al entrar al mundo.

El día elegido se aplica al iniciar el evento y queda fijo mientras dure la prueba. Al detenerla, terminar el evento o cerrar el mundo normalmente se recuperan el día y la fracción de progreso del mod anteriores a la prueba. El selector modifica la hora y activa el ciclo solar. El día de Minecraft que muestra F3 es independiente del calendario del mod. Respeta los eventos deshabilitados en el TOML y los tiempos configurados. Hay combate y daño reales. Los episodios manuales no anotan victorias ni reparten premios del calendario. Otros cambios del mundo, inventario y progreso normal del juego sí se guardan.

Durante la prueba, la barra de acción indica el día, el origen del golpe y el daño final recibido en corazones. Para comparar, probá la misma variante a la misma distancia con el mismo equipo y perfil. Por ejemplo, en Hardcore con los valores predeterminados, Tormenta de arena está disponible desde el día 10. Compará el día 30 (75 puntos) con el 150 (250 puntos). Revisá que el Colapso quede bloqueado hasta el día 50 y que al detener la prueba el bestiario vuelva al día anterior.

| Kit de netherita | Casco, pechera y botas | Pantalones |
|---|---|---|
| Protección | Protección IV | Protección IV |
| Mixto | Protección IV | Protección contra explosiones IV |
| Explosiones | Protección contra explosiones IV | Protección contra explosiones IV |

Los tres incluyen escudo con Baluarte V en la otra mano, arco con Poder V y espada de netherita con Filo V. Todo el equipo tiene Irrompibilidad III. La reposición cuenta lo que llevás y completa hasta 64 zanahorias doradas, 32 manzanas doradas, 192 flechas y 16 perlas de ender. Nunca recorta excedentes. Reemplaza las piezas marcadas del kit, incluso si las moviste. Guarda la armadura y el objeto de mano secundaria personales en la mochila. Si no hay lugar o falta el destino, conserva el inventario y el episodio anterior.

Para probarlo, alterná los cuatro perfiles en J, compará el perfil del bestiario y la vida al volver al juego. Volvé de Hardcore a Vanilla y comprobá que queden 10 corazones de base. Después gastá flechas, dañá el escudo y pulsá **K**. Revisá las cantidades, la durabilidad y que no se acumulen arcos. Cambiá de kit y verificá los encantamientos. Llená la mochila con objetos ajenos, agotá las perlas y ocupá ese hueco. El próximo intento debe fallar sin tirar objetos al suelo.

### Ampliar las herramientas existentes

Reutilizá el [selector](../src/testingTools/java/ar/hardcorecreepers/core/EventLabMenu.java). El menú recorre `WorldEvent.values()` y consulta las reglas de disponibilidad del mod. Si un fenómeno necesita terreno especial, extendé `EventLabSite`. Para otras mejoras usá `EventLab` para el inicio, `EventLabDay` para calendario y daño, `EventLabKit` para inventario, `AiLab` para comparar IA y la pantalla compartida [EventSettingsScreen](../src/main/java/ar/hardcorecreepers/core/client/EventSettingsScreen.java) para los ajustes locales. Las funciones de explosiones están en [los recursos privados](../src/testingTools/resources/data/). Para cambios de color extendé el comparador existente. Mantené las pruebas de estas herramientas en `src/testingToolsCheck/` y ejecutá `./gradlew checkTestingTools`.

## Verificar el atajo de fenómenos

1. En la edición pública 3.2.0, pulsá **O** durante la partida y comprobá que se abre solo la sección de imagen y sonido de fenómenos. Repetí en un servidor sin permisos de operador.
2. Cambiá el volumen de un evento, aceptá y comprobá el valor en el menú de Mods y después de volver a entrar. Restaurá el valor inicial.
3. Reasigná el atajo en Controles. Verificá que la tecla anterior quede libre, que la nueva abra la pantalla y que escribir en el chat no la abra. Quitá la asignación y comprobá que sigue disponible desde Mods.
4. En la edición privada verificá que se respeta la misma asignación y que **J** y **K** conservan sus funciones. No asignes J o K al atajo en esa edición.

## Comparar capturas del bestiario y los eventos

Abrí [Prueba de pantalla](../tools/monitor.html) desde una copia local del repo con un navegador moderno. Funciona sin servidor ni Gradle y queda fuera del JAR. Podés usar los ejemplos del libro, pegar una captura con Ctrl + V o arrastrar varias imágenes SDR (PNG, JPEG o WebP). Se procesan localmente.

1. Empezá con **LCD de escritorio**. Mové el divisor sobre el mismo texto o detalle para comparar el original de la izquierda con la simulación de la derecha.
2. Probá **Portátil económico** para revisar los colores del libro y **LCD con luz ambiente** para detectar detalles que se pierden en las sombras de un evento. Con zoom al 100 % podés alternar entre **Original** y **Simulación** sin mover la vista.
3. Elegí **Antes y después del color** para aplicar el mismo monitor a ambos lados. La derecha ajusta la saturación de toda la captura antes de simular la pantalla. Probá con 120 % y volvé al 100 % para verificar la referencia. El ajuste solo afecta la vista previa.
4. Para compartir un resultado, anotá el perfil, los ajustes, la escala de interfaz y el brillo del juego. Al comparar versiones mantené iguales esos parámetros y la escena.

Los perfiles son ejemplos de prueba. El filtro ajusta la saturación en RGB lineal y aplica por canal `negro + (blanco − negro) × valor^gamma`, con negro y blanco expresados como fracciones. Una gamma relativa de 1 conserva la curva. La vista depende de tu pantalla y no reproduce un modelo concreto, reflejos reales ni la conversión de HDR a SDR.

## Qué demuestra cada prueba

| Nivel | Cómo ejecutarla | Alcance y límite |
|---|---|---|
| Unitarias | `./gradlew checkStormFuse checkWorldDays checkBestiaryStats` | Reinicios y cadencia de Tempestad, progresión, ventanas de reposición, probabilidades y cálculos del libro sin arrancar Minecraft. |
| Integración de código | `./gradlew checkCompatibility` | ConfigSpec y TOML, NBT del calendario, 2048 máscaras de variantes, logros y premios. ProfileCheck evalúa once fichas, 7200 distribuciones combinando cuatro perfiles, cuatro biomas, tres estados del clima y 150 días, pistas, reloj antiguo y terreno sintético. No se conecta a un servidor. |
| Datos y paquete | `./gradlew build` y `python tools/verify.py` | Idiomas, trofeos, iconos y coleccionables, claves JSON únicas, funciones literales y macros de variante, sonido, modelos, mixins, versiones, clases de producción, licencia y SHA-256. La sintaxis completa de comandos depende del motor. |
| Navegador | [Comandos de wiki](DEVELOPMENT.md#wiki) | Playwright en Chrome. Rutas, SEO, navegación, medios, comparador y controles con cinco anchos. No ejecuta Java. |
| Herramientas | `python -m unittest discover -s tools` después del build | Rechazo de datos corruptos, funciones ausentes, versiones incompatibles, traducciones incompletas, notas sin ambos idiomas y releases duplicadas. |
| Dentro del juego, automatizada | [Servidor de ensayos](BENCHMARKS.md) | Carga NeoForge, verifica mods, etiquetas, PV máximos, mecha y potencia publicados, presencia de ticks y número de explosiones. Jugadores simulados sin clientes de red. |
| Manual | Secciones siguientes y [compatibilidad](COMPATIBILITY.md) | Sesión de cliente, efectos visuales, exposición y daño real, dos conexiones, migración de mundos históricos, reconexiones e inventarios. Registrar versión, entorno, pasos, observado y pendiente. |

Gradle ejecuta programas Java en `src/fuseCheck` que lanzan `AssertionError` al fallar. La tarea estándar `test` sola queda sin fuentes. Se mantiene este mecanismo para evitar dos infraestructuras paralelas. JUnit sería útil al necesitar selección por caso, parámetros e informes XML. GameTest es apropiado para estructuras pequeñas y repetibles, por ejemplo un túnel en ángulo o una pared con dos pisos. Falta implementar esas estructuras. El banco dedicado aporta el ciclo real de servidor, sin instalar clases de prueba en el JAR.

Los protocolos siguientes incluyen observaciones de versiones previas. Para la evidencia de esta rama consultá [seguimiento](TRACKING.md). Diferenciá un cálculo de daño del impacto medido. Repetí el cobro de un premio con inventario lleno, luego con espacio y al reconectar. Comprobá el saldo de XP y que la primera operación fallida no consuma el premio.

## Contraste del simulador con el servidor

Ejecutá desde la raíz con Java 21 y Node 24. El workflow Build repite el contraste, mientras que Wiki conserva sus controles de navegador independientes.

```sh
./gradlew checkCompatibility
node wiki/build.mjs
node wiki/tests/parity.cjs
```

El primer comando escribe `build/verification/wiki.tsv` con el mismo perfil y las mismas funciones que usa el mod. El último ejecuta las fórmulas de la wiki con los datos generados. Compara dificultad, vida, velocidad, mecha, multiplicador de daño y potencia para las once variantes desde sus desbloqueos hasta el día 150. Se revisan 6156 conjuntos de atributos y 4800 distribuciones completas en cuatro perfiles, cuatro biomas, tiempo despejado y tormenta. La tolerancia absoluta es inferior a 10⁻⁸. Se usa el escalado de daño, sin fenómenos activos ni ajustes del usuario. La prueba no sustituye las mediciones de impactos ni cubre los modificadores de cada evento.

Los casos de integración también comprueban el peso cero en un bioma nativo, identificadores de otro namespace, caídas de tres y cuatro bloques, un techo desde ambos pisos, la recarga en el último segundo del aviso y la cancelación persistente sin premios.

## Mundos mínimos de migración

Ejecutá `./gradlew migrationWorlds` (Windows, `.\gradlew.bat migrationWorlds`). Cada ejecución crea un directorio nuevo `build/migration-…`. Sus tres subcarpetas contienen únicamente un `world/data/scoreboard.dat` sintético por escenario. No hay datos de jugadores, terreno, mods, licencia del servidor ni credenciales.

1. En tres instalaciones descartables de NeoForge 21.1.265 con el mismo JAR y configuración inicial, copiá el directorio `world` correspondiente antes del primer inicio. Nunca lo superpongas a una partida existente. Usá un servidor privado en loopback, nivel llamado `world` y sin jugadores conectados. El servidor generará el resto del mundo.
2. Una vez iniciado, consultá desde la consola `scoreboard players get #progress_ticks hc4.sys` y repetí para `#calendar_day`, `#daily_calendar` y `#progress_from_zero`. Guardá con `save-all flush` y cerrá con `stop`.
3. Volvé a iniciar cada instalación conservando su mundo. Los dos últimos marcadores deben valer 1 y los dos primeros deben coincidir con la tabla en ambos arranques.

| Escenario | Entrada sintética | Ticks | Día |
|---|---|---:|---:|
| `offset` | 100 ticks del reloj anterior, sin marca de origen | 1333434 | 56 |
| `cap` | Límite anterior activo y 700 ticks adicionales | 13334034 | 556 |
| `current` | Calendario ya convertido con 1333434 ticks | 1333434 | 56 |

Se verificaron los seis arranques en copias de los tres escenarios con el JAR de `49ca50e`. Se comparó el NBT de cada guardado y se comprobó que las entradas originales permanecieran intactas. Estos casos separan la migración del reloj de las [51 cargas de copias históricas](#migración-y-multijugador-del-pr-2), que también incluyen datos de jugadores.

## Cielos y música de los eventos

Para [#5](https://github.com/thiagosalaberryj-bit/hardcore-creepers/issues/5), usá un fenómeno real en una copia del mundo. Activá las nubes, el balanceo y el volumen ambiente. Caminá frente a un punto fijo del terreno y girá la vista durante el presagio, el combate y el cierre. Repetí sin balanceo y con el cielo estático. El movimiento propio del fenómeno puede detenerse, pero la cámara debe seguir afectando a todas las capas por igual.

- En El colapso, comprobá que se conserven sus propias nubes, rayos y sonido.
- Con la noche completa y 45 segundos de presagio, comprobá el sonido de la grieta desde 0:04, el silencio de la música hasta la apertura completa en 0:16, los cambios de fase en 0:45, 5:00 y 9:00, la suspensión de 3:56 a 4:04 y el cierre desde 9:55. Revisá el audio en 4:20 y al volver de pausa.
- En Tormenta de arena, cruzá el punto de despegue en supervivencia. El remolino dura cuatro segundos y lanza una sola vez por jugador. Probá detrás de una pared y en creativo. Con partículas completas, comprobá que se forme el hongo del Demoledor sin la nube negra adicional. A 28 bloques, la ola debe llegar a los 35 ticks de la explosión y las ráfagas pixeladas deben cruzar toda la vista, incluido el centro, durante diez segundos. La mira y la barra de objetos deben seguir visibles. Repetí con una pared de por medio y a más de 36 bloques. En ambos casos la vista debe quedar despejada. Fuera de la tormenta se conserva la explosión normal.
- En La noche del horizonte, probá avisos de 7 y 120 segundos. Con el aviso breve la apertura se acelera y el cambio de fase debe permitir que termine el sonido. Con y sin Sodium, comprobá que las nubes desaparezcan durante el fenómeno y vuelvan al cerrar.
- Repetí con volumen ambiente a cero y conectate con el evento avanzado. La apertura no debe volver a sonar al entrar tarde.
- En el selector local, verificá que se respeten los avisos predeterminados. La noche del horizonte tiene 45 segundos de presagio, con la grieta en el segundo 4 y la apertura completa en el 16. El colapso tiene 30 segundos y los otros seis fenómenos, 15.
- En cada uno de los ocho eventos, pausá el mundo en partida individual desde el selector local y desde Esc. Verificá que la música se detenga y retome desde el mismo punto, sin reiniciarse ni superponerse. Si el mundo sigue corriendo, la música debe seguir también.
- En La tormenta eterna, escuchá la introducción completa antes del cambio de fase. Compará el primer trueno con los siguientes y comprobá que la lluvia deje oír la música. Repetí con música a cero para verificar que se conserven los avisos.
- Con todos los controles al 100 %, compará los ocho eventos con El colapso. Cada pista debe alcanzar la misma ganancia base de 0,84. Durante los pulsos de Horizonte la música debe seguir audible. Repetí con el volumen musical de un solo evento a cero y verificá que los demás conserven el suyo.
- Ejecutá `python tools/check_event_music.py` con FFmpeg en el PATH o con la variable `FFMPEG` apuntando al ejecutable. Compara las 16 pistas con El colapso (−13,1 LUFS integrados), admite una diferencia de 0,5 LU y verifica el pico real máximo de −0,8 dBTP, el formato estéreo a 48 kHz y la duración exacta de cada fase.

### AmbientSounds y música de eventos

Para [#7](https://github.com/thiagosalaberryj-bit/hardcore-creepers/issues/7), usá copias de un mismo mundo con los mismos niveles de volumen. Compará el cliente base, AmbientSounds 6.4.1 con CreativeCore 2.13.59, Sound Physics Remastered 1.5.5 por separado y la combinación de ambos. Repetí con la música del evento en cero.

1. En un bosque, escuchá el ambiente antes de iniciar Bosque de sombras. Comprobá que baje gradualmente al empezar la música, que sigan oyéndose el aviso de ataque y el combate y que vuelva al nivel inicial al cancelar.
2. En La tormenta eterna, cruzá del bosque al desierto dentro de la misma fase. La música debe continuar sin reiniciarse y cambiar de pista una sola vez al pasar a la fase siguiente. Comprobá también el cierre natural.
3. Cambiá de dimensión durante el evento y después probá desconectarte y volver a entrar. Verificá que el ambiente recupere su nivel fuera del evento y que los controles de volumen conserven sus valores.
4. Si medís los canales de OpenAL, compará la ganancia de cada capa de AmbientSounds con su volumen en ese mismo instante, aplicando el control de categoría de Minecraft. Con la música estable, el factor esperado es 0,20. Sin música es 1. Usá el mismo aviso y la misma distancia al objetivo para comparar sonidos de combate.

## Verificación automática en servidor dedicado

Con los [requisitos del banco](BENCHMARKS.md#reproducción), ejecutá cada comando en una instancia nueva. El primero usa el JAR de producción y el segundo añade Improved Mobs y TenshiLib locales. Para las dos últimas combinaciones, colocá también `sophisticatedbackpacks-1.21.1-3.26.27.2292.jar` y `sophisticatedcore-1.21.1-1.5.52.2544.jar` en `run/mods/`.

```sh
./gradlew -Pbench=mod -PserverChecks runBenchmark
./gradlew -Pbench=mod-im -PserverChecks runBenchmark
./gradlew -Pbench=mod -PserverChecks -PbenchBackpacks runBenchmark
./gradlew -Pbench=mod-im -PserverChecks -PbenchBackpacks runBenchmark
```

Para [#6](https://github.com/thiagosalaberryj-bit/hardcore-creepers/issues/6), cada servidor de prueba fija al 100 % las probabilidades de mochila y montura de los mods presentes. Un zombi sirve de control. El ensayo comprueba la aparición antes de asignar la variante, recarga un Cazador desde NBT y simula una mochila pendiente cuando está instalado Sophisticated Backpacks. Durante 360 ticks el Cazador persigue a un objetivo diez bloques más alto sin volar. También se verifica que el Kamikaze salte.

En una copia del mundo, comprobá la vista del cliente antes y después de reconectar. Compará un creeper normal, un Cazador y un zombi. Probá primero sin fenómenos y después durante un pulso de gravedad de La noche del horizonte. Si una criatura se eleva, anotá la variante, si tiene montura, los efectos activos y cuánto dura el movimiento.

Se prueban las once funciones de variante. Una vaca con 200 PV recibe un impacto fijo de tipo explosión de 10 PV por variante. Se contrasta la pérdida real con el porcentaje publicado en el perfil. Esto aísla los multiplicadores posteriores a la armadura. No mide la curva de exposición ni el daño final a un jugador equipado. El ensayo de gas crea una nube marcada en un mundo plano. A los cinco ticks el observador a 32 bloques debe seguir sin Olor. A los veinte debe tenerlo y el de 33 debe seguir fuera.

El comando falla si hay errores del servidor o falta `checks.csv` en la carpeta del ensayo. Compará la columna de pérdida de PV de ambas corridas. El modo de verificación no genera muestras de rendimiento. CI compila las clases del banco sin arrancar un mundo ni aceptar el EULA.

## Migración y multijugador del PR 2

El 30 de diciembre de 2026 se probó el [JAR de Actions](https://github.com/thiagosalaberryj-bit/hardcore-creepers/actions/runs/52870848026) de la revisión `fad2dc4` en Windows 11, Minecraft 1.21.1, NeoForge 21.1.265 y Java 21. SHA-256 del JAR de desarrollo `902db2d94296f292301d3b4e641c7182707ceee2d7b730195edf7f36572340ba`. Estos ensayos con clientes instrumentados se ejecutaron localmente, fuera de CI. Los mundos y los datos de jugadores son privados.

### Protocolo de migración

1. Con el juego cerrado, identificá la versión de `hc5core` en `fml.LoadingModList` de `level.dat`. Anotá versiones de dependencias y calculá hashes de los archivos originales. Copiá el mundo y la configuración a una instancia aislada. Comprobá la copia antes de abrirla.
2. Usá la misma versión en ambos lados y verificá los [datos persistentes](COMPATIBILITY.md#partidas-existentes). Registrá tiempo del mundo, `#progress_ticks`, `#progress_from_zero`, `#daily_calendar`, `#calendar_day`, `#override` y perfil. Compará el inventario, nivel de XP, diario, logros y trofeos disponibles.
3. Guardá, cerrá y reabrí dos veces. Confirmá en cada carga el guardado de todas las dimensiones y el cierre del proceso. En automático con jugadores conectados, descontá el tiempo jugado al comparar. El ajuste inicial del reloj debe ocurrir una sola vez. Ante una diferencia, probá el JAR de referencia sobre otra copia del original.

En dedicado se probaron nueve partidas de ensayo de 1.0.0, 1.0.1, 1.0.2-dev, 2.1.0, 2.2.0 y 2.2.0-dev, sin jugadores conectados. Cuatro incluían Improved Mobs. En las 27 cargas se conservaron los archivos de jugadores. Los marcadores comprobados quedaron estables tras la primera carga. Las copias 2.1.0 y 2.2.0 conservaron el perfil avanzado y los días 9 y 55.

**Caso especial.** Un guardado de desarrollo 2.2.0-dev tenía 768 000 ticks y día 33, sin las dos marcas del reloj actual. La conversión histórica añadió 1 333 334 ticks y dejó el calendario en el día 88. El JAR de referencia 3.0.0 produjo el mismo resultado y el PR mantuvo el día 88 en las dos reaperturas. También coincidieron las comparaciones con la referencia en una copia de 1.0.0 y otra de 2.1.0. No extrapolar este caso a todas las partidas de esa versión.

En un ensayo de 1.0.0 con cero ticks de progreso y el modo automático activo, ambas compilaciones recalcularon la dificultad `#d` de 40 a 0 al convertir el reloj al día 1. El día, el perfil y el modo de dificultad deben compararse junto con el contador de ticks antes de diagnosticar una pérdida de progreso.

### Partidas con servidor integrado

Se encontraron nueve guardados locales de CurseForge con Hardcore Creepers. Dos eran idénticos por hash de todos los archivos. Se probaron las ocho partidas distintas con Improved Mobs y el conjunto de mods instalado en su instancia. En 24 cargas se conservaron el inventario, el nivel de XP, el diario y los logros persistidos del jugador local. Los perfiles ya elegidos y el modo manual o automático se mantuvieron. Los hashes de los originales de ambos grupos se comprobaron al finalizar.

| Versión guardada | Copias distintas | Día del calendario tras migrar y tras ambos reinicios |
|---|---:|---|
| 1.0.0 | 2 | 2 y 24 |
| 1.0.2-dev | 2 | 1 en ambas |
| 1.5.0-dev | 1 | 1 |
| 2.0.0 | 2 | 2 y 24 |
| 2.1.0 | 1 | 21, perfil Hardcore |

Se conservaron todos los IDs de mods registrados en esas partidas. En cuatro de ellas también habían cambiado versiones de otros mods desde el último guardado. Hubo errores de recursos de Pride, Dreams Menu y Essential, de sesión de Essential con perfiles de prueba y de carga de dos avances del espacio `minecraft`. No se certifica la compatibilidad de todo el paquete. Se descartaron los intentos sin cierre confirmado del cliente o detenidos por un aviso de actualización. Para el recuento se exigió guardado explícito, cierre del servidor integrado y salida normal del cliente.

### Dos clientes en un servidor local

Se ejecutó el siguiente escenario en dos copias independientes de un servidor 2.1.0, primero sin mods opcionales y luego con Improved Mobs 1.16.1 y TenshiLib 2.4.0. Dos procesos de Minecraft, uno en español y otro en inglés, se conectaron por TCP a `127.0.0.1` con identidades de prueba. Se usaron los paquetes normales del bestiario y se contrastaron las respuestas con los datos guardados.

1. Reuní a ambos jugadores con un libro cada uno. El primero tenía 58 bajas de Normal, dos muertes registradas, cuatro logros, un trofeo y seis niveles. El segundo tenía un diario nuevo. Ambos recibieron el perfil avanzado, día 9 y requisito de siete bajas para estudiar. Los dos diarios permanecieron separados.
2. Con todas las ranuras ocupadas y sin espacio para apilar pólvora, intentá cobrar el logro 9. El servidor lo rechazó y mantuvo el premio pendiente y los seis niveles. Al liberar una ranura entregó 16 unidades de pólvora y cinco niveles una sola vez. Rechazó tanto la repetición como la solicitud del segundo jugador sin el logro.
3. Separá a los jugadores 256 bloques y volvé a reunirlos. Se comprobó que cada cliente dejara de ver al otro y volviera a verlo. Reconectá al primero mientras el segundo sigue conectado. Repetí el cobro y verificá el estado en disco tras reiniciar el servidor.
4. Volvé a conectar al primer jugador. En ambos modos, los premios 1 y 28 cobrados en 2.1.0 y el 9 cobrado tras migrar siguieron bloqueados. Al morir y reaparecer con `keepInventory=true` conservó el diario, el trofeo, 11 niveles y 16 unidades de pólvora.

### Reconexión simultánea

Se hicieron [seis ensayos](benchmarks/2026-12-30-sync.csv), tres por configuración. En cada copia del mundo migrado ambos clientes salieron al menú, esperaron a que el servidor registrara ambas bajas e iniciaron la conexión en el primer tick de cliente a partir de una hora común. Se exigió que los dos intentos comenzaran con un máximo de 100 ms de diferencia y antes del primer ingreso registrado por NeoForge.

Pasaron los seis. Los intentos comenzaron con **3 a 37 ms de diferencia**. Los eventos `PlayerLoggedInEvent` se separaron entre 140 y 205 ms (3 o 4 ticks). Desde que el cliente inició la reconexión hasta su evento transcurrieron entre 358 y 612 ms. Las columnas `send_gap_ms` y `server_gap_ms` usan el reloj común del equipo y distinguen inicio de la acción y recepción del evento. La [medición de latencia durante la partida](BENCHMARKS.md#dos-clientes-conectados-por-tcp) se hizo por separado.

Ambos clientes volvieron a verse. Antes y después de reconectar se compararon perfil, día, bajas de Normal (58 y 0), niveles (11 y 0), pólvora (16 y 0) y trofeos (1 y 0). Se rechazó el intento de cobrar de nuevo el logro 9 y la solicitud del segundo jugador. Se contrastaron inventarios, niveles, diarios y logros guardados con los de la copia de partida inicial.

### Revisión visual local

En capturas a 820 × 480 y escala de interfaz 2, la portada del bestiario en español mostró 9 % de progreso y la inglesa 0 %. Se comprobó que el indicador de Improved Mobs cambiara según la instalación. Se revisaron los avisos del laboratorio en los dos idiomas. Para observar los efectos del calendario hay que salir del modo de pruebas.

En otra copia, sin Improved Mobs y con partículas completas, se usó el [comando de partículas](#animaciones-de-explosión) para revisar la calavera violeta del Corruptor, la columna de humo del Demoledor, las chispas de Tempestad y las almas del Fantasma. El comando no prueba el daño ni las habilidades.

Se aceleró el calendario exclusivamente en esa copia. Se ajustó la probabilidad de los tres eventos globales al 100 % y se redujeron a 6 s el aviso y a 25 s el combate de los dos primeros. Los dos jugadores estaban en supervivencia con resistencia. Se observaron la lluvia y las fases de La tormenta eterna, el horizonte y los cambios de fase de La noche del horizonte, el presagio y la primera fase de El colapso. Se confirmó el tipo de cada episodio en el guardado. No se evaluaron las probabilidades predeterminadas, el audio ni el final de El colapso en esa sesión. Los [cinco encuentros regionales](#cinco-encuentros-regionales) se probaron por separado.

**Avisos de eventos.** A 820 × 480 con escala 2 se recortaban el título y la instrucción de evacuación de El colapso. El reloj tapaba parte del texto. La primera corrección dejó visible el título, pero al iniciar La noche del horizonte una notificación de logro lo cubría parcialmente. `EventTitle` ajusta cada línea al ancho de la interfaz y deja espacio para el logro. El reloj se desplaza en las pantallas bajas y cuando coincide con la columna del chat. El cambio se limita al cliente.

Para reproducir la comprobación, usá una copia descartable con el calendario activo y los requisitos de los fenómenos cumplidos.

1. Dejá visibles el chat y el temporizador. Usá un cliente en español y otro en inglés. Compará 820 × 480 y 1366 × 768 con escala 1 y 2.
2. Observá el presagio de El colapso y el inicio y cierre de La noche del horizonte. Capturá cada título mientras hay mensajes en el chat y volvé a mirar cuando se desvanezca. En las copias locales se acortaron los avisos a 7 segundos y los combates a 12 para ver el logro de un evento al comenzar el siguiente.
3. Comprobá que se lean las instrucciones completas y que ni el reloj ni el aviso de logro tapen los textos. Con los temporizadores desactivados, verificá por separado que las indicaciones de peligro se mantengan.

`checkCompatibility` incluye `EventTitleCheck`. Comprueba los márgenes con cinco anchos de texto, seis anchos de interfaz y alturas de 240 a 720 píxeles de interfaz. La prueba de geometría se complementa con las capturas de los clientes.

Se comprobó el ajuste de los títulos en español e inglés, en ambas resoluciones y escalas. La prueba en pantalla amplia también mostró que los fondos del reloj y el chat podían tocarse. Se probó desplazar el reloj según el chat. En 3.0.1 se conserva la posición original de las fases globales a 112 píxeles de interfaz del borde inferior.

El JAR posterior a la corrección tiene SHA-256 `59250c975c32fad47649dff9b3d9d2d77605cdb825c31f30d7e827d74071ab6c`. Frente al usado en las migraciones cambiaron seis entradas de clases del cliente, incluidas las clases internas de `EventTitle`. No cambiaron las funciones, las traducciones ni el código de persistencia. Las 51 cargas históricas corresponden al JAR anterior.

### Cinco encuentros regionales

El 31 de diciembre de 2026 se reprodujo un problema en los cinco encuentros. Al iniciar el combate, el chat ocultaba el tiempo restante de la barra de acción. El prototipo de `a96ede6` dibujaba una sola línea en un panel propio. La versión 3.0.1 utiliza la barra de acción nativa para los cinco contadores, como en 3.0.0. Comprobá que el texto quede centrado sobre la barra de acceso rápido y no salte hacia arriba al cambiar la altura del chat. Los mensajes del juego pueden ocupar temporalmente esa misma zona. `EventTitleCheck` comprueba las cinco señales, la clave de traducción y el formato de minutos y segundos. También descarta señales de música, oscurecimiento y otros efectos.

Para repetir la prueba, usá un mundo plano descartable con dos clientes en supervivencia, uno en `es_ar` y otro en `en_us`. Se usaron un servidor dedicado en el mismo equipo, 820 × 480, escala 2, chat predeterminado, partículas completas y el mod sin Improved Mobs. Una herramienta local de prueba alternó la opción del temporizador y tomó capturas.

1. Activá el calendario normal, desactivá los tres eventos globales y dejá habilitadas las variantes regionales. En la copia se redujeron a 2 s los tiempos de casa, viaje, bioma y cueva, a 6 s el aviso y a 22 s el combate. Para aislar la parte visual se usaron resistencia, aparición natural de criaturas desactivada y `mobGriefing=false`.
2. Prepará cada entorno con los dos jugadores presentes. En la prueba se cambiaron los biomas con `/fillbiome`, los jugadores pasaron de X negativa a positiva dentro del mismo bioma y se avanzó el día con `/time set` para superar el descanso.
3. Compará el entorno previo con el aviso, el inicio con mensajes de chat, la cuenta regresiva y el cierre. Durante el combate ocultá el reloj unos segundos y volvé a activarlo. Comprobá que se mantengan los efectos y que el reloj vuelva con el tiempo restante.

| Día del calendario | Entorno | Observación durante el encuentro |
|---|---|---|
| 35 | Desierto con cactus | Tormenta de arena tiñó de naranja el cielo y levantó polvo. |
| 50 | Bosque con copas bajas | Bosque de sombras oscureció el fondo y se vieron hojas y destellos. |
| 65 | Pantano con agua | Niebla tóxica redujo la visibilidad con una bruma violeta. |
| 80 | Cueva cubierta con pilares y antorchas | Oscuridad profunda atenuó la iluminación y dejó un fondo azulado. |
| 95 | Refugio de noche con cama, punto de reaparición y ventanal | En Visitantes se vieron partículas celestes tras el vidrio. |

En las dos pasadas se verificó el aviso en el calendario guardado, dos participantes en dos muestras de combate y el cierre de cada episodio sin reloj residual. Con la corrección, en los cinco casos se leía el tiempo con el chat visible en ambos idiomas. Al desactivar el reloj se conservó el ambiente y al reactivarlo apareció el tiempo actualizado. Se observaron los avisos finales de supervivencia y logro. Este ensayo no midió la frecuencia natural, el audio ni todas las interacciones con enemigos, fuentes alternativas o ajustes de accesibilidad.

El JAR corregido tiene SHA-256 `2e576f864d6193e05248566e3a1ca5f67dd56c14978a0225606bd969b9980349`. Frente al anterior (`59250c97…`) solo cambiaron doce entradas de clases del cliente. Se repitieron las comprobaciones de daño y gas en servidor con y sin Improved Mobs. El ensayo visual usó dos clientes en un equipo y no cubre una conexión por Internet.

### Accesibilidad y chat alto

El 31 de diciembre se repitió el protocolo regional en 820 × 480 con fuente Unicode y contraste alto. Se usaron `es_mx` y `es_uy`, escalas solicitadas 2 y 1 y escala efectiva 2 en ambos clientes. Se fijaron el ancho y la escala del chat al máximo y la altura sin enfocar al 100 % y al 75 %. Se activaron los destellos suaves y el cielo estático y se desactivaron las siluetas y los ojos de la cueva. Los efectos de campo de visión, oscuridad e inclinación por daño se ajustaron a cero.

Para reproducirlo, enviá veinte líneas cortas consecutivas desde la consola durante el combate. En el JAR de `49ca50e` el reloj de Tormenta de arena quedó oculto en los dos clientes. Al disiparse los mensajes volvió a verse. Una revisión experimental reservaba la altura del chat multiplicada por su escala. En pantallas pequeñas desplazaba el contador a la esquina superior aunque el chat estuviera vacío. Esta disposición se descartó antes de publicar 3.0.1.

Con el JAR experimental (SHA-256 `205d7f2f8bf5ef18294c88c76a2d93bf36a70880f6305f40a0a04a24ec7c3fdf`) se leyó el reloj por encima de los mensajes en los cinco encuentros en ambos clientes. Con el chat al máximo apareció a la izquierda y con el 75 % quedó centrado. Al reactivarlo se vio el tiempo actualizado. El calendario registró a ambos jugadores durante las cinco peleas y el cierre de cada episodio. Se conservaron en local 16 capturas del caso inicial y 80 de la repetición. Las imágenes no permiten evaluar la percepción del audio o de los destellos. Faltan fuentes de terceros y una réplica independiente.

### Ensayo de contribución desde un clon local

Se clonó `main` en un repositorio local separado y luego en otro directorio de trabajo sin objetos compartidos. Desde ahí se obtuvo la rama del PR como `upstream/codex/oss-quality`. Se comprobó la base común, sin copiar mundos, archivos de trabajo ni tokens de GitHub. Se usaron el caché local de Gradle y `npm ci --offline --prefix wiki/tests --ignore-scripts` antes de las pruebas de navegador. Sin instalar primero Playwright, `routes.cjs` falla por dependencia ausente.

Pasaron la compilación, las pruebas de Python, el verificador del JAR y las 38 rutas de la wiki con navegación a cinco anchos. Se detectó y corrigió una [diferencia del JAR al cambiar de rama](AUDIT.md#controles-específicos-y-pendientes). El ensayo local no comprueba el tratamiento de permisos de GitHub para PR externos.

Para completar la prueba con un fork, usá una contribución real sobre una rama que ya incluya los workflows. El cambio puede limitarse a documentación o pruebas.

1. El colaborador sigue la [guía de contribución](../CONTRIBUTING.md#enviar-un-pull-request). Antes de abrir el PR comprueba el repositorio de destino, la rama base y los archivos incluidos. No necesita acceso de escritura al repositorio original.
2. El mantenedor revisa el diff completo, incluidos scripts de compilación y workflows. Si GitHub pide aprobación, [autoriza la ejecución](https://docs.github.com/en/actions/how-tos/manage-workflow-runs/approve-runs-from-forks) solo después de revisar el código y los permisos solicitados.
3. En **Checks** verificá que Build y Wiki correspondan al evento `pull_request` del repositorio original. En los registros de inicio comprobá los permisos de lectura de contenido. No agregues secretos ni uses `pull_request_target` para ejecutar el código externo.
4. Descargá el artefacto de Build y verificá `SHA256SUMS.txt` antes de regenerarlo. Para comparar con una compilación local usá la revisión del checkout de Actions, que puede ser el commit de prueba que combina la rama base y el aporte. Registrá el enlace al PR, las dos ejecuciones, la revisión y la suma. No hace falta fusionar el PR para observar los checks.

## Verificación antes de publicar

- Guardá capturas, videos y mezclas de prueba en `build/muestras/`. Los archivos de `assets/` se usan en la distribución, la wiki y la documentación pública.
- Antes de actualizar un mundo, hacé una copia. Compará el progreso, el perfil, el diario, los trofeos y los premios cobrados antes y después de la migración. Usá la misma versión en cliente y servidor y verificá que los premios no se dupliquen al reconectar.

## Laboratorio

Disponible únicamente en la edición privada. El selector J requiere que el laboratorio de explosiones esté apagado. Después de finalizar, ejecutá `/hc5 aparicion activar` y revisá las reglas del mundo.

Usá un mundo descartable con comandos habilitados. Preparar el laboratorio cambia las reglas del mundo y construir la arena modifica bloques. Revisá `logs/latest.log` después de cargar el mundo y de ejecutar `/reload`. Consultá el progreso con `/function hc5:diagnostico`.

| Comando | Uso |
|---|---|
| `/function hc5:lab/menu` | Menú de pruebas. |
| `/function hc5:lab/preparar` | Cambia dificultad y gamerules, desactiva conversión y fija el nivel de prueba en 0. |
| `/function hc5:lab/construir` | Coloca la arena y sus marcas; modifica bloques. |
| `/function hc5:lab/kit` | Entrega equipo y modifica atributos del jugador. |
| `/function hc5:lab/creativo` | Modo creativo del laboratorio. |
| `/function hc5:lab/supervivencia` | Modo supervivencia del laboratorio. |
| `/function hc5:lab/spawn/demoledor` | Variante completa con habilidades. Reemplazar `demoledor` por otra variante válida. |
| `/function hc5:lab/blast/demoledor` | Explosión controlada; excluye habilidades/rayos que se prueban por separado. |
| `/function hc5:lab/distancia/10` | Posición de medición a la distancia definida por el laboratorio. Revisar origen antes de usar. |
| `/function hc5:lab/dificultad/250` | Fija dificultad de prueba; también existen 25, 40, 100 y 175. |
| `/function hc5:config/escalado_dano_on` | Activa el daño progresivo del perfil para todas las variantes. |
| `/function hc5:config/escalado_dano_off` | Lo desactiva. |
| `/function hc5:lab/terreno_on` | Permite destrucción de terreno en el laboratorio. |
| `/function hc5:lab/terreno_off` | Desactiva destrucción de terreno por la regla correspondiente. |
| `/function hc5:lab/limpiar` | Retira entidades de prueba; no restaura todo el mundo. |
| `/function hc5:lab/finalizar` | Termina el modo de pruebas; no revierte todas las gamerules ni el equipo. |

Para sonidos existen `/function hc5:lab/sonido/fantasma`, `cazador`, `demoledor`, `latido` y `tempestad`.

## Perfiles de balance

1. En una partida de prueba, abrí `/hc5 perfil`. Al entrar por primera vez en un mundo nuevo, comprobá que aparezca el selector. Al actualizar uno existente, comprobá que conserve el perfil anterior.
2. Anotá el progreso con `/function hc5:diagnostico`. Cambiá de perfil y volvé a consultar el progreso. El contador debe conservar el avance anterior. Reiniciá el mundo y verificá el perfil activo.
3. En un mundo de pruebas plano, prepará el laboratorio, elegí el perfil y usá **Equipo**. Comprobá la vida máxima y la armadura. Cambiar el perfil con `/hc5 perfil` conserva tu vida. El panel privado **J** también repone los corazones al elegir perfil. Volvé a usar **Equipo** en cada prueba del laboratorio de explosiones.

## Bestiario

Pruebas locales de desarrollo en Minecraft 1.21.1 con NeoForge 21.1.265 y Java 21. Se verificó el aislamiento con jugadores simulados y después con dos clientes independientes.

1. Combiná libro y pólvora en las dos diagonales del inventario. Abrí el libro con clic derecho. Verificá que las once fichas empiezan ocultas y el porcentaje es cero. El Normal muestra interrogaciones y las otras diez fichas tienen candado.
2. Mirá hacia un creeper detrás de un muro. Retirá el muro y esperá medio segundo. Verificá que se revele la apariencia y que los atributos sigan bloqueados.
3. Con el botín desactivado, derrotá uno, dos y tres ejemplares de la misma variante. Comprobá el diario después de reaparecer y de volver a entrar. Prestá el libro a otro jugador y verificá que sus datos sean independientes.
4. Contrastá las fichas con los atributos de ejemplares recién invocados en cada perfil. Probá también valores personalizados de vida, velocidad, potencia, mecha, IA y biomas. Verificá la presencia de Improved Mobs con y sin el mod instalado.
5. En automático comprobá los días 1, 2, 3, 4, 6, 8, 10, 12, 15, 18, 21 y 24. La cantidad desbloqueada debe ser 1, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10 y 11. Probá editar el día de desbloqueo, el número de bajas y un peso cero. Verificá que el laboratorio mantenga normales incluso en el día 150.
6. Verificá que una muerte por explosión, una carga letal del Tempestad y la descomposición de la nube del Corruptor actualicen las fichas correctas. Un rayo natural debe dejar intacto el diario.

### Singularidad

En el día 24 se midió el daño a un jugador de prueba con 500 PV en dificultad Normal, sin equipo ni efectos. Se usaron explosiones de Singularidad con la potencia publicada por cada perfil. A 3, 5 y 8 bloques la pérdida de vida coincidió con la estimación sin equipo del bestiario. También se verificó que a un bloque más del radio de cada perfil no hubiera daño directo. [Tabla por distancia](BESTIARIO.md#singularidad).

## Personalización

Usá un perfil aislado con una partida descartable y comandos habilitados. Restaurá cada ajuste de la [guía](PERSONALIZACION.md) después de la prueba.

1. Antes de crear el mundo, elegí progreso inicial 127 y tope de estadísticas 55. En automático, el diagnóstico debe mostrar esos dos valores por separado. Bajá el tope de progreso a 30 y volvé a 500. El progreso anterior debe recuperarse. Con el ciclo de día detenido y velocidad 0.5, avanzar 1000 ticks con `/time add 1000` debe sumar 500 a `#progress_ticks`.
2. Desde el menú del mundo, cambiá la vida del Normal a 39 y salí con Aceptar. Verificá el TOML y `/data get storage hc4:variant_profiles values.normal.maxHealth`. Restaurá el valor predeterminado.
3. A nivel 127 dejá solo el Flashbang activo. Probá `/function hc4:prob/draw` y `/scoreboard players get #chosen hc4.sys`. Esperá 9. Con peso 0 en el bioma actual esperá -1. Repetí con la dimensión y el clima. Si queda solo el Normal, esperá 0.
4. Aplicá el ejemplo del Emboscador. En supervivencia, a siete bloques, comprobá Veneno III durante nueve segundos, ausencia de ceguera y una recarga inicial de 185 ticks. Repetí fuera del radio.

## Animaciones de explosión

En un mundo de pruebas con comandos, usá `/function hc5:lab/preparar`, elegí la distancia con `/function hc5:lab/distancia/10` y, en supervivencia, ejecutá `/function hc5:lab/blast/normal`. Para comparar las variantes más grandes, usá un segundo jugador en espectador o alejate del punto de prueba. Las explosiones del laboratorio pueden ser letales.

- Repetí la prueba del Normal con `mobGriefing` activado y desactivado. En ambos casos se debe ver un centro blanco sobre el suelo seguido por una expansión gris. Con partículas mínimas deben quedar el centro y tres bocanadas.
- Probá `/particle hc5core:creeper_blast{variant:"demoledor",power:12.0f} ~ ~ ~8 0 0 0 0 1` para ver solo la animación a ocho bloques hacia el sur. Cambiá la variante y la potencia según la [tabla de potencias efectivas](DESIGN_SPEC.md#5-potencia-multiplicadores-y-fuse). Tempestad usa 10, con la carga ya incluida.
- Compará Acechador y Emboscador a igual potencia. El primero deja trazos amarillos bajos y el segundo levanta polvo verde y hojas que caen girando. Las almas del Fantasma se dispersan hacia afuera y ascienden a distinta velocidad. Cazador muestra tres pares de barridos rojos y Kamikaze expande un anillo bajo de fuego y lanza brasas en arco con humo, sin prender fuego a bloques. La calavera del Corruptor debe elevarse por encima de la nube, dejar ver las cuencas y los dientes y deshacerse en humo al cabo de unos tres segundos. Con partículas mínimas se omiten el anillo y la calavera. Demoledor eleva una columna de humo, Tempestad dibuja una espiral de chispas y Flashbang produce un destello corto.
- Con partículas completas, compará las llamas de alma durante la detonación del Fantasma con las de su aura. Las de la detonación se amplían un 65 %. En Tempestad, cada chispa de la explosión dura de 24 a 34 ticks y se sigue viendo después de los rayos. Comprobá también el cegamiento de Flashbang. El comando de partículas no activa habilidades, daño ni sonido.

## Gas y olor del Corruptor

**Antídoto y Tierra contaminada.** En supervivencia y con el Corruptor estudiado, usá un túnel de tres bloques de ancho con una pared continua. A 58 bloques de la detonación, esperá a que llegue el frente. La leche dentro del gas no debe iniciar los cinco segundos fuera. Permanecer diez segundos seguidos dentro debe dar Tierra contaminada. Una posición al otro lado de la pared, sin acceso para el gas, debe quedar fuera incluso si está a menos de 32 bloques del centro.

En otra explosión, salí y tomá leche antes de diez segundos desde el primer efecto. Volvé a entrar antes de cinco segundos y comprobá que Antídoto se cancele. Repetí sin volver a entrar. El logro se completa aunque todavía tengas Olor. Entrá en agua para quitarlo.

Observá la expansión desde el centro durante 14 ticks. Con los valores predeterminados, poné vacas a 32 y 33 bloques en terreno plano y a 64 y 65 en un pasillo recto de tres bloques de ancho. Solo la primera de cada pareja debe recibir Hambre IV. Repetí con un giro de 90 grados, con una pared que separe al jugador del pasillo y con los límites reducidos a 12 y 24. Comprobá que las penalizaciones, el olor y la niebla respeten el recorrido.

1. Detoná un Corruptor junto a una pendiente, un desnivel y una orilla. Mirá desde el suelo, en diagonal y en vertical sobre el centro. Durante la fase densa, las criaturas del centro tienen que quedar ocultas desde los tres ángulos. Comprobá que las estelas nazcan sobre las superficies sin formar un anillo y que el humo se disipe al final.
2. Comprobá que se escuche la mecha antes de la explosión y el escape de gas después. En supervivencia, entrá en primera persona y salí del gas. En el centro, girá y mirá hacia arriba. Tiene que haber humo en todo el borde inferior y bocanadas que suban y se desvanezcan sin tapar la mira ni los objetos. Con ajustes nuevos y `mobGriefing` activo, verificá que no se rompan bloques. Con daño al terreno activo para el Corruptor, comprobá que el humo llegue al fondo del cráter dentro del radio del gas. La nube deja ver las siluetas cercanas y oculta el exterior y el cielo hasta que se disipa. La vista se despeja al salir. Olor conserva su ícono de calavera clara entre llamas violetas hasta entrar en el agua.
3. Poné una vaca y un zombi momificado dentro de la nube después de la explosión. En Hardcore, la vaca y el jugador reciben Hambre IV, Debilidad III, Náusea I y Descomposición II. Comprobá que ninguno reciba Lentitud. El enemigo queda sin penalizaciones. El efecto de descomposición puede matar a la vaca.
4. Mantené cargado el terreno hasta los 110 bloques. Usá dos zombis momificados sin otro objetivo, uno a 99 bloques del jugador con olor y otro a 101. Solo el primero debería rastrearlo. Fuera del gas, tomá leche y comprobá que persiste el olor. Entrá en agua y verificá que desaparezcan la marca y el alcance extra del enemigo.
5. Repetí la explosión bajo techo. La calavera de humo debe distinguirse contra la piedra, con la mandíbula unida a los pómulos hasta que se disperse. Con enemigos fuera de su alcance habitual, comprobá que te elijan como objetivo al adquirir Olor y lo pierdan al meterte en agua. Si ya están cerca, pueden volver a detectarte por sus propios medios.
6. Separá al jugador y a los enemigos con dos muros de tres bloques de altura. Dejá pasos en extremos opuestos. Confirmá que no haya línea de visión al adquirir Olor. Verificá por separado que los enemigos elijan al jugador como objetivo antes de verlo y que encuentren el paso para rodear cada muro.

## Mediciones de daño

Separar dos escenarios: jugador sin armadura para aislar cálculo y jugador con 60 HP/netherite Protección IV para reflejar la partida. Registrar armadura exacta y demás efectos. Para explosión pura, evitar escudo, absorción, regeneración, otras fuentes de daño y habilidades activas que contaminen el ensayo.

Anotar variante, dificultad, escalado ON/OFF, Core presente/ausente, posición/distancia tridimensional, cobertura, salud inicial/final y muerte si corresponde. Las mediciones de salud se saturan al morir; para cifras letales, usar instrumentación del daño cuando se necesite el valor completo. No presentar tablas teóricas antiguas como daños reales medidos.

La potencia no implica un cráter uniforme: la resistencia y disposición del terreno importan. Para medir destrucción, usar terreno comparable y la opción del laboratorio correspondiente, separada de la arena protegida.

## Intocable

Para comprobar la racha, derrotá diez normales seguidos sin sufrir daño de creepers. Comprobá que el logro sigue pendiente. Derrotá a un especial y cobrá el premio una vez. En otra partida, sufrí daño de creeper entre el especial y los diez normales para verificar que se pierde la racha. Los logros ya obtenidos conservan el premio registrado.
