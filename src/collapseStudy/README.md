# El Colapso · Estudio visual 5.1

## Evolución del cielo y profundidad

`-PskyCycle` usa el reloj visual de una noche de 600 s con 30 s de presagio. Graba los primeros 18 segundos sin cortes y después siete tomas de seis segundos. Las cuatro fases usan la misma cámara. La toma lateral desplaza la cámara 48 bloques durante la tormenta para comprobar el movimiento relativo de las nubes frente al disco.

```powershell
.\gradlew.bat --offline -I src/collapseStudy/client.gradle runClient -PskyCycle "-PfilmEncoder=$encoder"
python src/collapseStudy/cielo.py $encoder
```

El exportador necesita FFmpeg con libx264 y drawtext. En `build/muestras/cielo-colapso` quedan la secuencia completa y una comparación simultánea de las cuatro fases. En la apertura, seguí los extremos de la grieta. El trazo debe atenuarse detrás de cada banco y las caras orientadas hacia la luz deben conservar un reflejo azul. La transparencia de las nubes se mantiene mientras la grieta se ensancha. Los datos periódicos de las columnas se regeneran con `node design/nubes-colapso.cjs` desde la raíz.

El cliente de NeoForge crea un mundo plano nuevo por ejecución y filma el cielo desde un muelle. El prototipo usa la grieta y los 160 cuadros del disco de Horizonte con una paleta azul y mantiene el centro al sur, a 0,60 radianes de elevación. La escala máxima del núcleo en el plano de proyección equivale a 1,75 veces la de Horizonte. El campo de visión es de 70°.

El aro usa la sombra de la textura original. Sus franjas exteriores alcanzan 35,3 unidades frente a 30,8 en la animación original. Al comparar las capturas `disco`, `escala` y `limite`, las curvas de ambos lados deben mostrar movimiento y conservar la silueta negra del núcleo.

Los 48 segundos resumen la evolución visual. El reloj del mundo queda fijo en 13400 y el cielo, la niebla y la luz exterior simulan el cambio de hora. El bosque ayuda a ver la luz del cielo junto a las linternas. Las descargas son geometría en el cielo. El estudio queda fuera del calendario, del combate y del JAR normal. La captura es silenciosa.

## Reproducción local

Desde la raíz, con Java 21 y los recursos de desarrollo de Minecraft disponibles, se pueden comprobar las 23 capturas sin grabar vídeo.

```powershell
.\gradlew.bat --offline -I src/collapseStudy/client.gradle runClient
```

Para generar los dos MP4, la galería autónoma y la captura de la descarga final se necesita FFmpeg con libx264 y Python con Pillow y NumPy. Ajustá la ruta al ejecutable de FFmpeg según tu equipo. Mantené la ventana a 1920 × 1080 durante ambas grabaciones.

```powershell
$encoder = (Get-Command ffmpeg).Source
.\gradlew.bat --offline -I src/collapseStudy/client.gradle runClient "-PfilmEncoder=$encoder"
.\gradlew.bat --offline -I src/collapseStudy/client.gradle runClient "-PfilmEncoder=$encoder" -PsoftSky
python src/collapseStudy/muestras.py $encoder
.\gradlew.bat --offline build
```

Los mundos y originales van a `build/collapse-ring` y `build/collapse-ring-soft`. El exportador comprueba resolución, imágenes distintas, apertura, cielo estrellado antes del disco, expansión, desplazamiento en pantalla, regreso del núcleo, predominio azul y desaparición. Las muestras se guardan en `build/muestras/colapso-5.1-aro`. Copiá esa carpeta fuera de `build` si querés conservarla al ejecutar `clean`.

En Windows, si están disponibles la fuente Segoe UI Bold y el vídeo anterior en `build/muestras/colapso-5.1-espacio/El-Colapso.mp4`, el exportador produce también `Antes-y-ahora.mp4`. El vídeo muestra ambas tomas sincronizadas con el mismo recorrido y encuadre.

## Puntos de observación

| Tiempo | Imagen |
| --- | --- |
| 0–3 s | Ocaso |
| 3–9 s | Una grieta se ramifica durante las primeras descargas a tierra |
| 9–10 s | La abertura descubre estrellas y la banda de polvo entre las nubes |
| 10–23 s | Crece el disco de Horizonte en azul |
| 23–33 s | Escala máxima, giro hacia el bosque y regreso al sur |
| 33–40 s | Rayos simultáneos que se curvan hacia el anillo |
| 40–48 s | Contracción, onda de luz y amanecer |

La variante suave conserva el mismo recorrido y reduce la intensidad de los rayos, la iluminación de las nubes y el destello final. Ambas contienen destellos.

## Pulsos e islas · 5.2

El parámetro `-Pislands` usa un valle de pruebas en `build/collapse-islands`. El servidor comprueba los cofres, los intentos superpuestos, la cancelación, la recuperación sin entidad y la búsqueda automática. Después filma un pulso sobre seis puntos elegidos para que entren en cámara. La semilla fija permite repetir el mismo orden de impacto. En una partida se usa el azar del mundo.

```powershell
$encoder = (Get-Command ffmpeg).Source
.\gradlew.bat --offline -I src/collapseStudy/client.gradle runClient -Pislands "-PfilmEncoder=$encoder"
python src/collapseStudy/islas.py $encoder
.\probar-eventos.ps1 -PhorizonCheck
.\gradlew.bat --offline build
```

Sin `-PfilmEncoder` se ejecutan las comprobaciones y se guardan las 18 capturas. El exportador requiere la grabación. Lee los instantes y tonos de `impacts.csv`, mezcla el sonido del mod y guarda ambos vídeos y la galería en `build/muestras/colapso-5.2`. El vídeo aísla el pulso y los impactos. La onda del cielo y el movimiento de cámara pertenecen al estudio.

El ensayo dirigido usa seis posiciones fijas. El encuentro admite hasta 18 islas por grupo. Cada isla extraída usa una entidad temporal, conserva el material en los bloques reservados y permanece dentro de un solo chunk. Sube en 42 ticks, flota entre 360 y 440 y baja en 19. Cada golpe devuelve los bloques al origen y emite polvo y sonido. El pulso suspende al jugador y a las entidades expuestas a cuatro bloques de altura durante cuatro segundos. Cada isla que cae inflige 20 puntos de daño base una sola vez por víctima. No hay copias sobre el agua o sobre vegetación que no se pueda retirar de manera segura. El intervalo entre pulsos es de 30 segundos. Esta prueba usa un encuentro aislado.

## Tempestad y viaje en primera persona · 5.3

La prueba usa un mundo nuevo en `build/collapse-tempest`. Habilita el calendario solo en su configuración de laboratorio e inicia un encuentro manual de El Colapso. El mundo de prueba usa su propio calendario.

```powershell
$encoder = (Get-Command ffmpeg).Source
.\gradlew.bat --offline -I src/collapseStudy/client.gradle runClient -Ptempest "-PfilmEncoder=$encoder"
.\gradlew.bat --offline -I src/collapseStudy/client.gradle runClient -Pislands "-PfilmEncoder=$encoder"
python -B src/collapseStudy/tempestad.py $encoder --wide
.\gradlew.bat --offline build
```

El laboratorio comprueba los destinos del salto antes de grabar. Durante la toma activa la IA de persecución y enciende la mecha en un instante fijo. La cámara sigue la escena desde una plataforma. El jugador tiene resistencia y las criaturas no destruyen el terreno de prueba. Tempestad conserva el efecto y el sonido del salto original. En El Colapso alterna avances de hasta tres bloques con saltos laterales.

Las partículas se vuelven azules antes del impacto. Un techo nuevo sobre el centro cancela la descarga. El campo de la explosión dura siete segundos y cada rayo deja una zona electrificada de cuatro segundos, con un radio inicial de 2,5 bloques. Si se superponen varios campos, cada jugador recibe como máximo un golpe residual por pulso.

La segunda toma usa un jugador en supervivencia sobre una isla al despegar. Se comprueban su altura durante el viaje, un salto, el regreso a la plataforma y la posición final en tierra. La colisión se calcula por bloque para jugadores y criaturas. El ensayo también comprueba los laterales, la punta y el daño al aterrizar. Se puede saltar al vacío y se aplican las reglas normales de caída.

Los vídeos de `build/muestras/colapso-5.3` usan el audio real de cada cliente aislado. OpenAL Soft escribe `game.wav` con la música silenciada. El exportador usa `sync.csv` para alinear la grabación y conserva el tono original. El cielo es el prototipo visual. La galería permite recorrer las capturas sin reproducir los destellos. Para omitir la vista exterior de las islas, salteá la segunda grabación y quitá `--wide`.

## Singularidad y distancia de las descargas · 5.4

La prueba del cliente mide la activación a 5 y 5,01 bloques, la restauración del atributo de velocidad al cancelar el episodio y la absorción de rayos en el límite y apenas fuera del campo. La IA persigue a un jugador en supervivencia. Tras el encendido la cámara retrocede en modo espectador para mostrar el núcleo. La toma aérea usa una segunda mecha y luces de referencia a 16, 24 y 32 bloques en cada eje. Las luces solo existen en el mundo de prueba.

La explosión de Tempestad se filma desde arriba. El servidor verifica la separación desde el borde de cada descarga hasta el límite de daño de la explosión. Las otras dos tomas muestran el vuelo de las seis islas desde tierra y desde una de las plataformas. Los tres ensayos se ejecutan en carpetas separadas.

```powershell
$encoder = (Get-Command ffmpeg).Source
.\gradlew.bat --offline -I src/collapseStudy/client.gradle runClient -Psingularity "-PfilmEncoder=$encoder"
.\gradlew.bat --offline -I src/collapseStudy/client.gradle runClient -Pislands "-PfilmEncoder=$encoder"
.\gradlew.bat --offline -I src/collapseStudy/client.gradle runClient -Ptempest "-PfilmEncoder=$encoder"
python -B src/collapseStudy/singularidad.py $encoder
.\gradlew.bat --offline build
```

Los cinco vídeos con audio del cliente y la galería se guardan en `build/muestras/colapso-5.4`. La activación natural se prueba por separado en 5.6.

## 5.5 · Remolino, daño y carga electromagnética

`VortexLab` usa una cámara cenital fija, perfil Avanzado y un jugador quieto al inicio a ocho bloques. Solo la cámara se desacopla. El jugador sigue en supervivencia y recibe el tirón del servidor. Las luces de referencia están a 16, 24 y 32 bloques. Los encuentros manuales reproducen las mechas en el mismo claro con el mismo ciclo de iluminación del estudio. No se comparan el cielo ni la generación natural de cada evento.

Se verifica el daño bruto de seis explosiones con su exposición real, la mitigación de una descarga con Resistencia I, la superposición de campos, la interrupción de la mecha y el cambio de episodio. Para filmar las explosiones se usa Resistencia V y se desactiva la destrucción de bloques. El archivo `build/collapse-vortex/vortex.csv` registra las posiciones, los ticks de impacto, las potencias y el momento de la carga.

```powershell
$encoder = (Get-Command ffmpeg).Source
.\gradlew.bat --offline -I src/collapseStudy/client.gradle runClient -Pvortex "-PfilmEncoder=$encoder"
python -B src/collapseStudy/vortice.py $encoder
.\gradlew.bat --offline build
```

El exportador para Windows usa Segoe UI y FFmpeg con drawtext. Guarda los cuatro vídeos en `build/muestras/colapso-5.5`. En las tomas dobles cada canal reproduce el audio de su lado. El acercamiento calcula el giro a partir de las posiciones horizontales registradas durante la mecha. La última toma conserva el audio estéreo original de los dos enemigos juntos.

## 5.6 · Activación natural

`DuskLab` inicia un mundo aparte en `build/collapse-dusk`. Prepara el día 50, ambas victorias en el mismo jugador y una fecha vencida. El calendario de juego realiza la selección, el aviso y el cierre. Solo la configuración de este ensayo fija un 100 % de probabilidad y limita el combate a 31 segundos. La cámara y los dos creepers de comparación se preparan para la toma. El cielo, la iluminación, los pozos, el salto, las descargas ambientales y los campos eléctricos se ejecutan desde el mod.

```powershell
$encoder = (Get-Command ffmpeg).Source
.\gradlew.bat --offline -I src/collapseStudy/client.gradle runClient -Pdusk "-PfilmEncoder=$encoder"
python -B src/collapseStudy/anochecer.py $encoder
.\gradlew.bat --offline build
```

Los cuatro vídeos quedan en `build/muestras/colapso-5.6`. El servidor debe registrar `wells=true channel=true blink=true ambient=true hits=2 end=true`. El cierre comprueba la victoria, el crédito, la liberación del sueño y la limpieza de los campos. Las pruebas de calendario del build cubren la noche completa y el sorteo del 1 %.

## 5.7 · Impacto sísmico

Usá el mismo ejecutable local de FFmpeg de la etapa 5.6. Desde la raíz del proyecto, en PowerShell, ejecutá en orden

```powershell
$encoder = 'build/music-tools/imageio_ffmpeg/binaries/ffmpeg-win-x86_64-v9.0.2.exe'
.\gradlew.bat --offline -I src/phaseThreeTest/client.gradle -PeconomyCheck runClient
.\gradlew.bat --offline -I src/collapseStudy/client.gradle runClient "-PfilmEncoder=$encoder" -Pdusk
.\gradlew.bat --offline -I src/collapseStudy/client.gradle runClient "-PfilmEncoder=$encoder" -Pseismic
python -B src/collapseStudy/sismo.py $encoder
.\gradlew.bat --offline build
```

El primer cliente valida los créditos, el coste de ambos niveles, el límite II y la recarga tras reabrir el mundo. El segundo prueba el calendario y registra dos explosiones, violeta sin carga y celeste con Tempestad. El tercero usa un mundo plano independiente en supervivencia. Compara las dos ondas desde 19 bloques, el límite de 7, el cambio de botas, Caída de pluma, el mazo y los tres pedestales. Para probar la frontera de 16 bloques inyecta centímetros en las estadísticas de desplazamiento de Minecraft. Los golpes se ejecutan en el servidor. El resultado queda en `build/muestras/colapso-5.7-revision` con audio del cliente y sin música. Las clases de prueba se excluyen del JAR.

La revisión muestra Tormenta, Horizonte y El colapso por separado y juntos en los últimos 23 s de la captura. Para regenerar las bases y los modelos de inventario usá `node design/reliquias.cjs`. El disco usa los mismos cuadros que la explosión. Las grietas y los fragmentos de la onda son locales al cliente y no reemplazan bloques.

## 5.8 · Logros de El colapso

Usá los clientes de 5.7 para la economía, el amanecer y el impacto. Agregá la prueba del libro y generá las muestras desde la raíz con el mismo FFmpeg de las otras etapas.

```powershell
.\gradlew.bat --offline -I src/phaseThreeTest/client.gradle -PbookSmoke runClient
python -B src/collapseStudy/logros.py build/music-tools/imageio_ffmpeg/binaries/ffmpeg-win-x86_64-v9.0.2.exe
.\gradlew.bat --offline build
```

El índice y las tres fichas son capturas del cliente con historial preparado. DuskLab usa una noche abreviada, activa por proximidad, retira al Tempestad y desplaza al jugador fuera del campo antes de la detonación. Confirma el 52 y el 60 al final. EconomyLab prueba la cobertura, las distancias 16 y 16,01, el encendido manual, los cobros y la reapertura. El calendario simula dos personas con historiales distintos. SeismicLab compara el impacto con y sin el poder aprendido, sobre pasto y sobre cuatro materiales. La arena requiere soporte. Las muestras de `build/muestras/colapso-5.8` conservan la imagen del efecto actual y el audio de las partidas.

### Música y reliquias

El mod trae los dos OGG terminados. El Colapso dura 600 segundos y Después del trueno dura 160. La captura larga usa el calendario con las victorias previas y la probabilidad preparadas, resistencia para el jugador y un mundo de prueba. El reloj avanza desde el primer aviso hasta después del amanecer. Para verificar las pistas y las reliquias desde la raíz del proyecto con Python, NumPy y el codificador del estudio, ejecutá lo siguiente.

```powershell
$encoder = 'build/music-tools/imageio_ffmpeg/binaries/ffmpeg-win-x86_64-v9.0.2.exe'
node design/reliquias.cjs
node design/fenomenos.cjs collapse
.\gradlew.bat --offline -I src/collapseStudy/client.gradle runClient "-PfilmEncoder=$encoder" -Pdusk -PfullNight -Pscore
python -B src/collapseStudy/noche.py $encoder
.\gradlew.bat --offline -I src/collapseStudy/client.gradle runClient "-PfilmEncoder=$encoder" -Pdusk -Pscore
python -B src/collapseStudy/noche.py $encoder --short
python -B src/collapseStudy/check_music.py $encoder
.\gradlew.bat --offline -I src/collapseStudy/client.gradle runClient "-PfilmEncoder=$encoder" -Pseismic
```

La galería local requiere los originales de Sound en `build/colapso-ost`. Con ellos se puede repetir la mezcla mediante `python -B design/mezcla_colapso.py build/colapso-ost` y exportar con `python -B src/collapseStudy/musica.py $encoder`. Los bocetos antiguos solo se escriben en `build/borradores`.

Para jugar en un mundo de práctica separado ejecutá `.\jugar-colapso.ps1`. Elegí Tormenta, Horizonte o El Colapso. J abre el selector y K repite el evento cuando termina. La práctica no da recompensas. El pantalón equipado tiene Protección contra explosiones IV y el escudo lleva Baluarte V. En el inventario hay un pantalón con Protección IV y un escudo sin Baluarte para comparar el daño. Todas esas piezas tienen Irrompibilidad III.

### Pulsos y daño por distancia

Usá el mismo codificador que en la prueba de música. El ensayo de 94 segundos abarca 30 de presagio, dos pulsos separados por 30 segundos y el cierre. Comprueba dos alturas del jugador y una criatura durante la suspensión, cuenta islas reales y mide el desplazamiento de dos objetos a 4,75 y 5,1 bloques del primer pozo al alcanzar su radio máximo. Los primeros dos segundos de `horizon/pulse3.ogg` forman `collapse/pulse_lead.ogg`. El resto forma `collapse/pulse.ogg`, disparado al recibir la onda. Se miden ambos impactos contra la imagen y la pista continua de música. La grabación y las mediciones de audio se exportan a `build/muestras/colapso-pulsos`.

```powershell
.\gradlew.bat --offline -I src/collapseStudy/client.gradle runClient "-PfilmEncoder=$encoder" -Pdusk -PpulseStudy -Pscore
python -B src/collapseStudy/noche.py $encoder --pulses
.\gradlew.bat --offline -I src/collapseStudy/client.gradle runClient -PblastRange
```

El segundo cliente guarda `build/collapse-range/damage.csv`. Se mide una explosión por distancia y variante en Difícil con perfil Hardcore, sin obstáculos, con netherita, Protección IV e Irrompibilidad III. El jugador tiene vida adicional para registrar golpes letales. Se restablecen vida, durabilidad y tiempo de invulnerabilidad entre muestras. El resultado excluye daño secundario, caídas y descargas.
