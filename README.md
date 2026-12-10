<p align="center">
  <img src="assets/hardcore-creepers-logo.png" alt="Logo de Hardcore Creepers" width="144" height="144">
</p>

<h1 align="center">Hardcore Creepers</h1>

Hardcore Creepers incorpora ocho variantes especiales de creeper con habilidades propias a **Minecraft Java 1.21.1 con NeoForge**. Está pensado para jugadores experimentados que quieren sumar dificultad a su partida. Mantiene la estética vanilla de Minecraft, con efectos visuales puntuales para las habilidades especiales.

**Versión** · 1.0.0

## Instalar

1. Creá un perfil de Minecraft Java **1.21.1** con **NeoForge 21.1.265**.
2. Colocá `hardcore-creepers-1.0.0.jar` en `mods/` del perfil. El JAR incluye las variantes, la progresión y el laboratorio. Para jugar en un servidor con el mod, instalá el mismo JAR en el cliente y en el servidor.
3. Si querés sumar dificultad y mecánicas al resto de los enemigos, instalá también **Improved Mobs 1.16.1** para NeoForge con **TenshiLib 2.4.0**. Es un complemento recomendado y opcional.

Si actualizás una partida, hacé una copia y reemplazá el JAR anterior. Si usabas un ZIP separado de Hardcore Creepers, retirá también ese ZIP de la copia. El avance se conserva. [Detalles de migración](docs/DESIGN_SPEC.md#migración-desde-versiones-anteriores)

## Progresión y laboratorio

Un mundo nuevo arranca con creepers normales. Con los días aparecen variantes especiales y se vuelven más frecuentes. En las etapas avanzadas sigue cambiando qué variantes aparecen, con las estadísticas ya en su tope. Podés ajustar las estadísticas de cada variante para adaptar el desafío a tu partida. [Configuración de variantes](docs/DESIGN_SPEC.md#configuración-de-variantes)

Abrí el laboratorio con `/function hc5:lab/menu` en un mundo de pruebas con comandos habilitados. `/function hc5:diagnostico` muestra la dificultad y el índice de aparición actuales. [Guía de pruebas del JAR](docs/TESTING.md)

## Compilar en Windows

Desde PowerShell en la raíz del repositorio, con JDK 21:

```powershell
java -version
javac -version
.\gradlew.bat --version
.\gradlew.bat build
```

El Wrapper usa Gradle 9.3.1 con SHA-256 fijado. La primera compilación necesita acceso a las dependencias y las descargas de Minecraft. El artefacto se genera en `build/libs/hardcore-creepers-1.0.0.jar`.

## Documentación

- [Diseño del mod](docs/DESIGN_SPEC.md) · variantes, estadísticas y habilidades.
- [Decisiones de diseño](docs/DECISIONS.md) · acuerdos y preguntas abiertas.
- [Cómo contribuir](CONTRIBUTING.md) · reportes, propuestas y pull requests en GitHub.
- [Registro de cambios](CHANGELOG.md).
- [Archivos históricos](archive/README.md) · inventario y procedencia del prototipo.

## Licencia

El código y los datos propios de Hardcore Creepers se distribuyen bajo la [licencia MIT](LICENSE). Los archivos originales archivados, las herramientas y las dependencias de terceros conservan sus licencias y condiciones de origen.
