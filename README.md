<p align="center">
  <img src="assets/hardcore-creepers-logo.png" alt="Logo de Hardcore Creepers" width="144" height="144">
</p>

<h1 align="center">Hardcore Creepers</h1>

Hardcore Creepers agrega nueve variantes de creeper. Cada una tiene su propia forma de perseguirte, atacar y explotar. El mundo empieza con creepers normales y desbloquea las variantes a medida que avanza la partida.

**Versión 1.5.0** · [Elegí un perfil de balance](docs/PERSONALIZACION.md#perfiles-por-mundo) · [Probá los diez escenarios de IA](docs/IA.md) · [Conocé las variantes](docs/VARIANTES.md) · [Personalizá tu mundo](docs/PERSONALIZACION.md)

**Compatible con** · Minecraft Java **1.21.1** · NeoForge **21.1.265** · Java **21**

[CurseForge](https://www.curseforge.com/minecraft/mc-mods/hardcore-creepers) · [Descargas en CurseForge](https://www.curseforge.com/minecraft/mc-mods/hardcore-creepers/files/all) · [Registro de cambios](CHANGELOG.md)

## Instalar

1. Creá un perfil de Minecraft Java **1.21.1** con **NeoForge 21.1.265**.
2. En la app de CurseForge, abrí el perfil y buscá **Hardcore Creepers** en **Add Content**. Para instalarlo manualmente, descargá el JAR de CurseForge y colocalo en `mods/`.
3. Para jugar en un servidor, instalá la misma versión del JAR en el cliente y en el servidor.

El JAR incluye variantes, progresión y laboratorio. **Improved Mobs es opcional.** Para agregar dificultad al resto de los enemigos, instalá Improved Mobs **1.16.1** para NeoForge con TenshiLib **2.4.0**.

Si actualizás una partida, hacé una copia y reemplazá el JAR anterior. Si usabas un ZIP separado de Hardcore Creepers, retirá también ese ZIP de la copia. El avance se conserva. [Detalles de migración](docs/DESIGN_SPEC.md#migración-desde-versiones-anteriores)

## Personalización

En la 1.5, usá `/hc5_profile` para elegir entre Vanilla (10 corazones), Avanzado (20), Hardcore (30) y Personalizado. Los corazones indican la vida para la que se diseñó cada perfil. Al actualizar una partida, se conserva el balance anterior en Personalizado.

Cada variante tiene una táctica de persecución propia. El Cazador busca donde te vio por última vez, el Tempestad cambia de flanco y el Flashbang puede seguirte detrás de un muro. Podés volver a la persecución de la 1.3.0 desde **Ajustes del mundo → Inteligencia artificial** o desactivar una sola táctica en las habilidades de esa variante.

En una partida individual, abrí **Esc → Mods → Hardcore Creepers → Configurar**. En **Ajustes del mundo** podés modificar la progresión, las estadísticas, los sorteos y las habilidades. En **Imagen y sonido locales** elegís cómo se ven y suenan las explosiones en tu equipo. [Guía de personalización](docs/PERSONALIZACION.md)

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

El Wrapper usa Gradle 9.3.1 con SHA-256 fijado. La primera compilación necesita acceso a las dependencias y las descargas de Minecraft. El JAR se genera en `build/libs/hardcore-creepers-1.5.0.jar`.

## Documentación

- [Diseño del mod](docs/DESIGN_SPEC.md) · variantes, estadísticas y habilidades.
- [Decisiones de diseño](docs/DECISIONS.md) · acuerdos y preguntas abiertas.
- [Cómo contribuir](CONTRIBUTING.md) · reportes, propuestas y pull requests en GitHub.
- [Archivos históricos](archive/README.md) · inventario y procedencia del prototipo.

## Licencia

El código y los datos propios de Hardcore Creepers se distribuyen bajo la [licencia MIT](LICENSE). Los archivos originales archivados, las herramientas y las dependencias de terceros conservan sus licencias y condiciones de origen.
