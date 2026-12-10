# Hito 4 · Hardcore Creepers en un JAR

Registro técnico de la transición a 5.4.0-alpha. Para instalar la versión actual, consultá el [README](../README.md#instalar) y el [diseño vigente](DESIGN_SPEC.md#progresión-propia).

## Instalar en Windows

1. Creá un perfil de Minecraft 1.21.1 con NeoForge 21.1.265 en CurseForge y abrí su carpeta desde el menú del perfil.
2. Copiá `build\libs\hardcore-creepers-5.4.0-alpha.jar` a `mods\`. El JAR aporta las funciones de las variantes y del laboratorio mediante los datos de mods de NeoForge. [Recursos de NeoForge 1.21.1](https://docs.neoforged.net/docs/1.21.1/resources/)
3. Abrí un mundo descartable con comandos habilitados. `/function hc5:diagnostico` muestra el Core activo, dificultad 25 e índice de aparición 25 en un mundo nuevo. `/function hc5:lab/menu` abre el laboratorio. La preparación del laboratorio cambia gamerules en ese mundo.

La instalación autónoma requiere Minecraft y NeoForge. Para sumar las mecánicas y la progresión de los demás enemigos, recomendamos instalar también Improved Mobs `1.21.1-1.16.1-neoforge` con TenshiLib 2.4.0, la combinación probada. Hardcore Creepers calcula su propia dificultad en ambos casos.

## Migración de un mundo anterior

1. Trabajá sobre una copia del perfil y del mundo. Sacá de `mods\` el Core anterior y de `saves\<mundo>\datapacks\` el ZIP externo de Hardcore Creepers. Instalá el JAR V5.4.
2. Si la copia pertenece a un modpack que usa Improved Mobs para otros mobs, conservá su instalación y configuración. El ZIP base histórico está en `archive/Hardcore_ImprovedMobs_datapack.zip`. Revisá sus efectos sobre el resto del modpack antes de quitarlo, ya que también incluye perfiles ajenos a los creepers.
3. Abrí la copia. Compará `/function hc5:diagnostico`, la opción de aparición, el escalado y las variantes existentes con el estado anterior. `/function hc5:auto` devuelve el laboratorio a progresión automática. Conservá la copia anterior para volver al conjunto de archivos original.

V5.4 conserva `hc5core`, los nombres de funciones públicas en `hc4` y `hc5`, las etiquetas y los objetivos persistidos. Al abrir por primera vez importa la última dificultad automática guardada y, en V5.3 si se alcanzó el tope, los ticks de aparición posteriores a 250. En una partida que quedó en modo manual antes de llegar al tope, el nivel manual sigue activo y el reloj automático arranca en 25 al recuperarlo. Esa versión no guardaba una lectura automática separada del nivel manual.

## Progresión y daño

- El reloj suma +0,45 por cada 24.000 ticks de tiempo del Overworld con jugadores conectados. Dormir adelanta la progresión y retroceder la hora deja el avance acumulado intacto. Los niveles manuales del laboratorio pausan el avance automático.
- La curva de aparición conserva las [probabilidades de V5.3](V5_3.md). El nivel de estadísticas se limita a 250. La aparición sigue hasta 500 y las ocho variantes especiales conservan peso positivo.
- El cálculo de exposición mínima sigue en la explosión original. El multiplicador se aplica en el evento de daño una vez pasada la armadura. Con Improved Mobs 1.16.1, la integración evita que su segundo multiplicador afecte a los creepers administrados. Las explosiones ajenas a estos creepers siguen por la vía de Improved Mobs.
- El reloj y los eventos están en `src/main/java/`. Las variantes, probabilidades, habilidades y comandos siguen en `prototype/datapack/data/`, incorporados a la raíz de datos del JAR.

## Compilar y verificar

```powershell
java -version
javac -version
.\gradlew.bat --version
.\gradlew.bat build --offline
jar --list --file .\build\libs\hardcore-creepers-5.4.0-alpha.jar
Get-FileHash -Algorithm SHA256 .\build\libs\hardcore-creepers-5.4.0-alpha.jar
```

Java Temurin 21.0.13.1, Gradle 9.3.1, ModDevGradle 2.0.150 y NeoForge 21.1.265. La compilación terminó con código 0 y el JAR contiene recursos de carga y tick. Para la primera compilación en otro equipo, ejecutá el Wrapper con acceso a la red para poblar su caché.

SHA-256 del JAR probado `a9afab8f78f3c73d46b9cc77af09122ca53258138a9cf8daba3528f58b53e393`.

SHA-256 del JAR con licencia MIT `ae141127ba1cca4ae8875a49ad2f65fd7ad2ec6826c9c900f6baa0b18edbdf7e`. El empaquetado con `gradlew.bat build --offline` verificó que los 299 archivos del JAR probado coinciden byte por byte. El único archivo nuevo es `META-INF/LICENSE`.

## Resultados del cliente aislado

Los perfiles de ModDevGradle cargaron el JAR empaquetado desde `mods/`. Las tandas de medición usaron un datapack temporal exclusivamente para preparar el mundo y registrar valores.

| Caso | Resultado |
|---|---|
| Instalación de un solo archivo | En el perfil con solo el JAR, `/datapack list enabled` mostró `vanilla` y `mod_data`. El diagnóstico dio Core 1 y dificultad 25/25. |
| Solo Hardcore Creepers | Arrancó en 25/25 con aparición activa. El Normal de control pasó a Acechador con el mismo UUID en dificultad 40 y perdió sus modificadores de Normal. El reloj llegó a 250/375. |
| Cazador, caso de daño base 10 | La salud del control pasó de 100 a 76 sin escalado opcional y a 61,6 con factor 1,60. Mismo resultado en ambos perfiles. La resistencia al empuje dio 0, las manos quedaron vacías y el intento de montar falló. |
| Migración V5.3 con Improved Mobs | V5.4 abrió la copia en 250/500, con 25.333.334 ticks y la aparición desactivada como en el laboratorio de origen. Conservó el valor al avanzar la hora. |
| Migración directa desde V5.1 | El scoreboard original tenía dificultad automática 100 y aparición desactivada. En la copia, el diagnóstico mostró 100/100, modo automático, aparición desactivada y Core activo. |
| Control contra daño doble | Con el multiplicador de Improved Mobs forzado a 3, el Cazador conservó los resultados 76 y 61,6. Un creeper de control ajeno a las variantes sí aplicó el 3× de Improved Mobs y dejó 70 de vida. |
| Explosión real del Demoledor | A 12 bloques, el daño fue 432 HP sin pared y 324 HP con pared. Con pared y Protección IV completa de netherite, se midieron 90,513 HP. Coinciden con la medición del hito 2. |

El control de explosión del hito 2 quitaba `hc5_ready` para desactivar la exposición mínima. Desde V5.4 esa etiqueta también controla el multiplicador propio. En ese control se observaron 1,5 HP de daño bruto a través de la pared. El caso que conserva la variante con multiplicador 1,0 midió 72 HP en las dos versiones.

Logs locales en `logs/milestone4/`. Las pruebas usaron un servidor integrado con la tarea `runClient` aislada de ModDevGradle. El arranque sin Improved Mobs emitió el aviso del objetivo ausente del mixin opcional y abrió el mundo. La publicación remota y la validación de un servidor dedicado quedan en el plan de publicación.
