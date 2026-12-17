<p align="center">
  <img src="assets/hardcore-creepers-logo.png" alt="Logo de Hardcore Creepers" width="144" height="144">
</p>

<h1 align="center">Hardcore Creepers</h1>

Hardcore Creepers agrega diez variantes especiales al creeper normal. Cada una tiene su propia forma de perseguirte, atacar y explotar. El mundo empieza con creepers normales y desbloquea las variantes a medida que avanza la partida.

**2.0.2 — Bestiario adaptable** · [Ajustá el Flashbang](docs/PERSONALIZACION.md#imagen-y-sonido-locales) · [Abrí el bestiario](docs/BESTIARIO.md) · [Elegí un perfil de balance](docs/PERSONALIZACION.md#perfiles-por-mundo) · [Probá los once escenarios de IA](docs/IA.md) · [Conocé las variantes](docs/VARIANTES.md)

**Compatible con** · Minecraft Java **1.21.1** · NeoForge **21.1.265** · Java **21**

[CurseForge](https://www.curseforge.com/minecraft/mc-mods/hardcore-creepers) · [Descargas en CurseForge](https://www.curseforge.com/minecraft/mc-mods/hardcore-creepers/files/all) · [Registro de cambios](CHANGELOG.md)

## Wiki interactiva

Desde la raíz del repositorio, ejecutá `node wiki/build.mjs` y abrí `build/wiki/index.html`. Podés comparar variantes por día y perfil, ver el salto del Kamikaze y consultar los comandos en español o inglés. En **El libro**, dos videos sincronizados muestran el mismo impacto con un escudo normal y con Baluarte V. [Compilación, pruebas y despliegue en Vercel](wiki/README.md).

## Instalar

1. Creá un perfil de Minecraft Java **1.21.1** con **NeoForge 21.1.265**.
2. En la app de CurseForge, abrí el perfil y buscá **Hardcore Creepers** en **Add Content**. Para instalarlo manualmente, descargá el JAR de CurseForge y colocalo en `mods/`.
3. Para jugar en un servidor, instalá la misma versión del JAR en el cliente y en el servidor.

El JAR incluye variantes, progresión y laboratorio. **Improved Mobs es opcional.** Para agregar dificultad al resto de los enemigos, instalá Improved Mobs **1.16.1** para NeoForge con TenshiLib **2.4.0**.

Si venís de la 2.0.0 o la 2.0.1, hacé una copia del mundo y conservá tus archivos TOML. Entrá en **Esc → Mods → Hardcore Creepers → Configurar**. En **Imagen y sonido locales → Flashbang** podés oscurecer el destello y silenciar el pitido. Si [desactivás una variante](docs/PERSONALIZACION.md#protección-de-bloques-y-maestría), el libro y los logros se ajustan solos sin borrar el progreso.

Si actualizás una partida, hacé una copia y reemplazá el JAR anterior. Si usabas un ZIP separado de Hardcore Creepers, retirá también ese ZIP de la copia. El avance se conserva. [Detalles de migración](docs/DESIGN_SPEC.md#migración-desde-versiones-anteriores)

## Bestiario de creepers

Combiná **un libro y una pólvora** en cualquier orden, incluso en el inventario. Abrilo con clic derecho para consultar la progresión y las once fichas. Mirá hacia una variante para identificarla, derrotala una vez para consultar sus habilidades y tres veces en total para completar tu diario. Cada jugador conserva sus propios descubrimientos aunque pierda el libro. [Guía del bestiario](docs/BESTIARIO.md)

Los 43 logros reparten 458 niveles con la configuración inicial. Entre los coleccionables están el [cuadro animado](assets/bestiario/foto-familia-animada.gif) y el disco [Punto de fuga](assets/musica/Punto-de-fuga-final.mp3). [Logros y recompensas](docs/LOGROS_Y_RECOMPENSAS.md)

## Personalización

Usá `/hc5_profile` para elegir entre Vanilla (10 corazones), Avanzado (20), Hardcore (30) y Personalizado. Los corazones indican la vida para la que se diseñó cada perfil. Al actualizar desde la 1.5 se conserva el perfil elegido.

Cada variante tiene una táctica de persecución propia. El Cazador busca donde te vio por última vez, el Tempestad cambia de flanco y el Flashbang puede seguirte detrás de un muro. Podés volver a la persecución de la 1.3.0 desde **Ajustes del mundo → Inteligencia artificial** o desactivar una sola táctica en las habilidades de esa variante.

En una partida individual, abrí **Esc → Mods → Hardcore Creepers → Configurar**. En **Ajustes del mundo** podés modificar la progresión, las estadísticas, los sorteos y las habilidades. En **Imagen y sonido locales** elegís cómo se ven y suenan las explosiones en tu equipo. [Guía de personalización](docs/PERSONALIZACION.md)

## Progresión y laboratorio

Los días 1 y 2 solo aparecen normales. El día 3 entra el Acechador, el 4 el Emboscador y el 6 el Demoledor. El Tempestad se desbloquea el día 21 y Singularidad el 24. Las nuevas variantes tienen el doble de peso durante sus dos primeros días. Podés ajustar el calendario y el balance de cada variante. [Configuración de variantes](docs/DESIGN_SPEC.md#configuración-de-variantes)

Abrí el laboratorio con `/function hc5:lab/menu` en un mundo de pruebas con comandos habilitados. `/function hc5:diagnostico` muestra la dificultad y el día de progreso actuales. [Guía de pruebas del JAR](docs/TESTING.md)

## Compilar en Windows

Desde PowerShell en la raíz del repositorio, con JDK 21:

```powershell
java -version
javac -version
.\gradlew.bat --version
.\gradlew.bat build
```

El Wrapper usa Gradle 9.3.1 con SHA-256 fijado. La primera compilación necesita acceso a las dependencias y las descargas de Minecraft. El JAR se genera en `build/libs/hardcore-creepers-2.0.2.jar`.

## Documentación

- [Diseño del mod](docs/DESIGN_SPEC.md) · variantes, estadísticas y habilidades.
- [Cómo contribuir](CONTRIBUTING.md) · reportes, propuestas y pull requests en GitHub.

## Licencia

El código y los datos propios de Hardcore Creepers se distribuyen bajo la [licencia MIT](LICENSE). Las herramientas y las dependencias de terceros conservan sus licencias y condiciones de origen.
