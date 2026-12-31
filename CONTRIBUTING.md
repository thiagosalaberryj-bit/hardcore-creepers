# Contribuir a Hardcore Creepers

Podés colaborar en español o inglés. Leé el [código de conducta](CODE_OF_CONDUCT.md), la [hoja de ruta](docs/ROADMAP.md) y la [guía de desarrollo](docs/DEVELOPMENT.md). Para posibles vulnerabilidades usá el [canal privado](SECURITY.md).

**English.** Bug reports and pull requests in English are welcome. Use JDK 21, the Gradle Wrapper and a disposable world. Include reproduction steps, results and anything left untested. Keep saved identifiers stable and credit third-party assets.

## Reportar un problema o proponer una mejora

En GitHub, abrí **Issues → New issue** y elegí la plantilla de error, incompatibilidad, rendimiento o propuesta. Buscá primero si hay un reporte similar. Si encontrás uno, agregá tu caso ahí.

- Para un problema, indicá las versiones de Hardcore Creepers, Minecraft y NeoForge, los pasos para reproducirlo y qué esperabas que pasara. Si usás Improved Mobs o cambiaste el TOML de alguna variante, incluí la versión o el ajuste relevante.
- Para una propuesta, describí qué te gustaría cambiar y qué aportaría al juego.

## Enviar un pull request

1. Elegí un cambio concreto. Puede ser una corrección, una prueba de regresión o un procedimiento de prueba que falte en la documentación. Si solo tenés una observación, podés compartirla en el reporte o PR correspondiente.
2. Hacé un **fork** desde [Hardcore Creepers](https://github.com/thiagosalaberryj-bit/hardcore-creepers). El remoto `origin` será tu copia y `upstream` será el repositorio original. Reemplazá `TU_USUARIO` por tu nombre de GitHub.

```sh
git clone https://github.com/TU_USUARIO/hardcore-creepers.git
cd hardcore-creepers
git remote add upstream https://github.com/thiagosalaberryj-bit/hardcore-creepers.git
git fetch upstream
git switch --no-track -c mi-aporte upstream/main
```

Si colaborás en una rama en revisión, usá la rama acordada en el último comando. Por ejemplo, para trabajar sobre el PR 2 mientras siga abierto, reemplazá esa línea por `git switch --no-track -c mi-aporte upstream/codex/oss-quality`. Funciona aunque tu fork solo haya copiado `main`.

3. Hacé el cambio y seguí los [controles pertinentes](docs/DEVELOPMENT.md). Para pruebas de juego usá un mundo descartable. Documentá versiones, pasos, resultado esperado, resultado observado y limitaciones. No incluyas partidas, datos de cuentas ni tokens.
4. Comprobá `git status --short` y `git diff --check`. Agregá con `git add` solo los archivos del aporte, revisá `git diff --cached`, creá un commit descriptivo y ejecutá `git push -u origin mi-aporte`.
5. En GitHub elegí **Compare across forks**. Como destino seleccioná el repositorio original y la misma rama de la que partiste. Como origen seleccioná tu fork y `mi-aporte`. Revisá **Files changed** antes de abrir el PR. Si aparecen cambios ajenos, comprobá primero la rama de destino.

El mantenedor puede revisar el cambio y, si GitHub lo solicita, aprobar la ejecución de los workflows. Consultá [cómo comprobar la CI de un fork](docs/TESTING.md#ensayo-de-contribución-desde-un-clon-local).

## Detalles técnicos

El proyecto usa Minecraft Java 1.21.1, NeoForge 21.1.265 y JDK 21. Mantené los commits centrados en un cambio verificable. No reformatees archivos ajenos al cambio. Revisá los avisos de licencia y la procedencia de recursos antes de incluirlos.

- `src/main/` contiene el mod Java y sus metadatos. `src/main/resources/data/` contiene las variantes, habilidades, probabilidades y funciones del laboratorio que Gradle incluye en el JAR.
- Consultá el [diseño](docs/DESIGN_SPEC.md) y la [arquitectura](docs/ARCHITECTURE.md) antes de cambiar el comportamiento. Conservá los ID persistidos y probá cualquier migración sobre una copia del mundo.
- Cada mecánica tiene una sola autoridad del lado servidor. Conservá las interacciones con armadura y otros mods cuando modifiques la cadena de daño.
- Verificá por separado compilación, arranque y comportamiento. Probá en un perfil y mundo descartables. [Guía de pruebas](docs/TESTING.md)
- Conservá el [registro de cambios](CHANGELOG.md).

## Versiones

La [guía de preparación](docs/RELEASING.md) describe la validación del candidato, los controles de duplicados y las notas para cada destino. Publicar corresponde al mantenedor autorizado.

Cada JAR que se distribuye con cambios lleva una versión nueva en `build.gradle`. Para correcciones compatibles se incrementa el último número. El [registro público](CHANGELOG.md) comienza en 1.0.0 y ordena las versiones estables desde la más reciente.

### Formato del changelog y de GitHub Releases

Usá la entrada del changelog como fuente para las notas de GitHub y CurseForge. Escribí entre dos y cuatro cambios concretos que el jugador pueda reconocer en el juego. Si cambian los requisitos, el progreso o la configuración, explicá qué hacer al actualizar. Conservá las tablas de balance y los detalles técnicos en un desplegable aparte.

~~~markdown
## X.Y.Z — Nombre de la versión

AAAA-MM-DD · [GitHub Releases](URL_DE_LA_RELEASE) · [CurseForge](URL_DEL_ARCHIVO)

- Cambio que afecta al jugador.
- Segundo cambio y su efecto.

**Actualización.** Qué conservar, reemplazar o configurar.

<details>
<summary>English · Release name</summary>

- First player-facing change.
- Second change and its effect.

**Upgrade.** What to keep, replace or configure.

</details>
~~~

En GitHub usá el título **Hardcore Creepers X.Y.Z — Nombre de la versión** y la etiqueta `vX.Y.Z`. Encabezá las notas con las versiones de Minecraft, NeoForge y Java, la fecha original y los enlaces a CurseForge y al changelog. Mostrá ambos idiomas sin desplegables, bajo **Español** y **English**. Cerrá con el nombre del JAR, el archivo de verificación y la indicación de instalar la misma versión en cliente y servidor.

### Verificación de una publicación

1. Comprobá que la versión en `build.gradle`, los metadatos del JAR y las dos portadas del repositorio coincidan. Probá el JAR final en una copia del mundo.
2. Etiquetá el commit que contiene el código de esa versión y subí esa etiqueta explícitamente. Creá también la release en GitHub para que el JAR aparezca en **Releases**.
3. Adjuntá `hardcore-creepers-X.Y.Z.jar` y `SHA256SUMS.txt`. Usá el mismo binario en CurseForge y GitHub. El archivo de verificación lleva el SHA-256 hexadecimal, dos espacios y el nombre del JAR.
4. Comprobá las dos descargas, la suma de verificación y los enlaces de las notas. Solo la versión estable más reciente debe figurar como **Latest**.
