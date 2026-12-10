# Hito 1 — Auditoría y compilación reproducible

Las rutas de registros, capturas y artefactos corresponden al archivo local de pruebas.

Fecha 2026-12-09 · Windows 11 x64

## Base recibida

El Core V5.1 ya traía el listener `hc5core` y tres Mixins para exposición explosiva, mechas y rayos cosméticos. El datapack contenía las ocho variantes, la selección por dificultad y el laboratorio. El traspaso había verificado integridad de los ZIP, referencias de funciones y sintaxis de archivos estructurados. El registro de origen está en [HANDOFF_VALIDATION.md](HANDOFF_VALIDATION.md).

Se ejecutó `git init -b main` y se guardó la importación como `1b4f3f8` con la identidad que Git ya tenía configurada. Los SHA-256 de los cuatro ZIP de `archive/` coinciden con el manifiesto de origen.

## Compilación

| Comando o verificación | Resultado |
| --- | --- |
| `java -version` y `javac -version` | Eclipse Adoptium Temurin 21.0.13.1. Runtime `21.0.13.1+2-LTS`. |
| `.\gradlew.bat --version` | Gradle 9.3.1. Launcher y daemon en Java 21.0.13.1. El daemon usó `C:\Program Files\Eclipse Adoptium\jdk-21.0.13.10002-hotspot`. |
| `gradle.bat -p .gradle\wrapper-bootstrap --offline --no-daemon wrapper --gradle-version 9.3.1 --distribution-type bin --gradle-distribution-sha256-sum b266d5ff6b90eada6dc3b20cb090e3731302e553a27c5d3e4df1f0d76beaff06` | Tarea oficial ejecutada desde Gradle 9.3.1 en un proyecto temporal. SHA-256 de `gradle-wrapper.jar` verificado contra Gradle. |
| `.\gradlew.bat --version` con `GRADLE_USER_HOME` nuevo | Descargó y validó `gradle-9.3.1-bin.zip` con el hash fijado. `logs/milestone1/wrapper-fresh.log` |
| `.\gradlew.bat clean build --console=plain` | Código 0. Minecraft 1.21.1, NeoForge 21.1.265 y ModDevGradle 2.0.150. `compileJava` se ejecutó con los fuentes recuperados. `logs/milestone1/build-original.log` |
| `gradlew.bat -p <copia-limpia> clean build --console=plain` | Código 0. La copia de fuentes en `runs/milestone1-rebuild/` usó la caché de dependencias de Gradle y produjo el mismo SHA-256. `logs/milestone1/build-clean-copy.log` |
| `.\compilar.ps1 --console=plain` | Código 0. Gradle confirmó los artefactos actualizados a través del Wrapper. `logs/milestone1/compilar.log` |
| `jar tf <JAR>` y `javap -verbose -classpath <JAR> ar.hardcorecreepers.core.Core` | Metadata `META-INF/neoforge.mods.toml`, `hc5core.mixins.json`, clase `Core` y tres clases de Mixin. Versión de bytecode 65 (Java 21). |

Se eligió Gradle 9.3.1 porque estaba disponible localmente y se pudo verificar con las versiones de NeoForge y ModDevGradle que ya usaba el proyecto. El script heredado descargaba Gradle 9.2.1, comprobaba la presencia de Java y Javac y obtenía el checksum en el momento. Ahora ejecuta el Wrapper y devuelve el código de salida de Gradle. En el sandbox, el acceso inicial a la caché habitual falló al cargar `native-platform.dll` y el daemon tampoco pudo conectarse por loopback. La ejecución autorizada con acceso a red y loopback resolvió ambas condiciones. La primera captura del build también bloqueó `clean` al escribir su log en `build/`; se movió el registro a `logs/` y se repitió el comando.

El ZIP de distribución de Gradle tiene SHA-256 `b266d5ff6b90eada6dc3b20cb090e3731302e553a27c5d3e4df1f0d76beaff06` y el JAR del Wrapper `b3a875ddc1f044746e1b1a55f645584505f4a10438c1afea9f15e92a7c42ec13`. [Checksums oficiales](https://gradle.org/release-checksums/#9.3.1) · [Gradle Wrapper](https://docs.gradle.org/current/userguide/gradle_wrapper.html) · [NeoForge 21.1.265](https://maven.neoforged.net/releases/net/neoforged/neoforge/21.1.265/) · [ModDevGradle 2.0.150](https://plugins.gradle.org/plugin/net.neoforged.moddev/2.0.150)

## Artefactos locales

| Archivo | SHA-256 |
| --- | --- |
| `build/libs/hardcore-creepers-core-5.1.0-alpha.jar` | `d7cf86b43fe47707c8bc5f7633c681302cde492a4475f9346a0d02057e37c284` |
| `build/distributions/Hardcore_Creepers_V5.1-h1.zip` | `1d3d2f91a1ce97bbf89db9302d2ec0fb8753026135aa93c56860d893a8829e97` |

El ZIP de prueba se generó con `jar --create --file build\distributions\Hardcore_Creepers_V5.1-h1.zip --no-manifest -C prototype\datapack .`. La comparación de sus 293 archivos con el ZIP original encontró una sola diferencia, en la función del Acechador. El SHA-256 identifica la copia probada y puede cambiar al regenerar los metadatos ZIP. El JAR del Core y el ZIP del datapack se instalan por separado.

## Carga aislada

Se usó el cliente de desarrollo de ModDevGradle con un servidor integrado y el mundo descartable `runs/milestone1-client/saves/New World/`. El perfil de prueba cargó Minecraft 1.21.1, NeoForge 21.1.265, `improvedmobs-1.21.1-1.16.1-neoforge.jar` y `tenshilib-1.21.1-2.4.0-neoforge.jar`. El hash de Improved Mobs coincidió con el del módulo auditado en el traspaso. [Improved Mobs](https://www.curseforge.com/minecraft/mc-mods/improved-mobs/files/9703675) · [TenshiLib](https://www.curseforge.com/minecraft/mc-mods/tenshilib/files/9690639)

| Prueba | Observación |
| --- | --- |
| `.\gradlew.bat -I .gradle\milestone1-client.init.gradle runClient --console=plain` con el datapack V5.1 original | El mundo abrió y Improved Mobs listó `hardcore_im:creeper`. Minecraft rechazó `hc4:ability/acechador` con `Can't insert TAG_Double into list of TAG_Int`. Se corrigió el primer valor de color de `1` a `1.0` en el datapack editable. `logs/milestone1/run-client.log` |
| `.\gradlew.bat -I .gradle\milestone1-client-jar.init.gradle runClient --console=plain` | La configuración temporal vació `loadedMods` del proyecto y puso el JAR compilado en `mods/`. El cliente abrió el mundo con el datapack corregido. El log detallado registró `ExplosionDamageMixin`, `CreeperMixin` y `LightningMixin` aplicados a sus tres clases objetivo. `logs/milestone1/run-client-jar.log` |
| `/datapack list enabled` y `/reload` | Ambos ZIP activos. Terminó la recarga, se ejecutó `hc4:load` y no reapareció el error de carga de funciones. |
| `/scoreboard players get #core hc4.sys` | `#core has 1 [hc4.sys]`. Confirma que el listener corrió en el servidor integrado. |
| `/improvedmobs difficulty set 100` seguido de `/function hc5:diagnostico` | Con `PLAYERMEAN`, ajustar el valor global dejó la dificultad efectiva del jugador en 0. La sonda devolvió 500000 y lo acotó a 25. |
| `/improvedmobs difficulty player Dev set 100` seguido de `/function hc5:diagnostico` | HUD 100.0, muestra 100, lectura válida 1, override -1, NBT bruto 600000 y escalado adicional 0. El resultado coincide con el multiplicador 1,2 del override de creeper. |

Mixin emitió una advertencia de nivel efectivo `JAVA_13` al leer una configuración `JAVA_21`. El log registró el ajuste a `JAVA_21` y la aplicación de los tres Mixins. La prueba fue en un cliente de desarrollo con el JAR empaquetado. Quedan pendientes el arranque desde CurseForge y el servidor dedicado.

## Archivos cambiados

- Build — `gradlew`, `gradlew.bat`, `gradle/wrapper/gradle-wrapper.jar`, `gradle/wrapper/gradle-wrapper.properties` y `compilar.ps1`.
- Datapack editable — `prototype/datapack/data/hc4/function/ability/acechador.mcfunction`.
- Documentación — `README.md`, `CHANGELOG.md`, `docs/ARCHITECTURE.md`, `docs/DECISIONS.md`, `docs/PROTOTYPE_AUDIT.md`, `docs/TESTING.md` y este registro.

## Dependencias y siguiente prueba

El Core compila contra Minecraft y NeoForge. El datapack V5.1 define variantes y laboratorio, y usa los datos de Improved Mobs para medir dificultad y aplicar multiplicadores. TenshiLib es una dependencia de Improved Mobs. El ZIP `archive/Hardcore_ImprovedMobs_datapack.zip` aporta `hardcore_im:creeper` y su fórmula `1 + min(difficulty * 0.5 / 250, 0.5)`. En el cliente aislado se añadió únicamente la exclusión de creeper a `features."Entity Configs"` del TOML generado. El perfil y el mundo principales quedaron fuera de la prueba.

La inspección del datapack confirma el empuje base 0 y el sonido activo `minecraft:entity.zoglin.angry` del Cazador, el escalado adicional apagado y dirigido a los multiplicadores de daño de especiales, y la potencia efectiva 10 del Tempestad cargado. Falta comprobar el atributo final, el audio, el equipamiento, las monturas, la conversión natural, los fuses, el daño con cobertura, los rayos cosméticos y la persistencia. La aceleración eléctrica del Tempestad sigue pendiente de diseño. Empezá el hito 2 por una conversión natural a dificultad efectiva 100 en el [perfil de CurseForge aislado](TESTING.md).
