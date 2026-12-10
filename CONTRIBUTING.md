# Contribuir a Hardcore Creepers

## Reportar un problema o proponer una mejora

En GitHub, abrí **Issues → New issue** y elegí la plantilla de problema o de propuesta. Buscá primero si hay un reporte similar. Si encontrás uno, agregá tu caso ahí.

- Para un problema, indicá las versiones de Hardcore Creepers, Minecraft y NeoForge, los pasos para reproducirlo y qué esperabas que pasara. Si usás Improved Mobs o cambiaste el TOML de alguna variante, incluí la versión o el ajuste relevante.
- Para una propuesta, describí qué te gustaría cambiar y qué aportaría al juego.

## Enviar un pull request

1. Hacé un **fork** del repositorio y creá una rama para tu cambio.
2. Probá el cambio en un mundo descartable. Para compilar usá JDK 21 y el Gradle Wrapper del proyecto. [Compilación en Windows](README.md#compilar-en-windows)
3. Subí tu rama al fork y abrí un **pull request** hacia la rama principal del proyecto. Contá qué cambiaste, cómo lo probaste y qué issue está relacionado, si hay uno.

El mantenedor puede revisar el PR, pedir cambios e incorporarlo al proyecto desde GitHub.

## Detalles técnicos

El proyecto usa Minecraft Java 1.21.1, NeoForge 21.1.265 y JDK 21. [Compilación en Windows](README.md#compilar-en-windows)

- `src/main/` contiene el mod Java y sus metadatos. `prototype/datapack/data/` contiene las variantes, habilidades, probabilidades y funciones del laboratorio que Gradle incluye en el JAR.
- Consultá el [diseño](docs/DESIGN_SPEC.md), las [decisiones técnicas](docs/DECISIONS.md) y la [arquitectura](docs/ARCHITECTURE.md) antes de cambiar el comportamiento. Conservá los ID persistidos y probá cualquier migración sobre una copia del mundo.
- Cada mecánica tiene una sola autoridad del lado servidor. Conservá las interacciones con armadura y otros mods cuando modifiques la cadena de daño.
- Verificá por separado compilación, arranque y comportamiento. Probá en un perfil y mundo descartables. [Guía de pruebas](docs/TESTING.md)
- Conservá los [originales del prototipo](archive/README.md) y el [registro de cambios](CHANGELOG.md).

## Versiones

Cada JAR que se distribuye con cambios lleva una versión nueva en `build.gradle`. Para correcciones compatibles se incrementa el último número, como de 1.0.0 a 1.0.1. El [historial alfa](docs/ALPHA_HISTORY.md) registra las versiones de desarrollo y el [registro público](CHANGELOG.md) comienza en 1.0.0.
