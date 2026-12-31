# Procedencia de recursos y dependencias

Revisión del 31 de diciembre de 2026 sobre el inventario de `49ca50e`. La [licencia MIT](../LICENSE) del proyecto se conserva. El mantenedor confirmó que las pistas, los efectos, las texturas, los iconos, el logo y los videos propios se prepararon para Hardcore Creepers. Los elementos externos, como los recursos de Minecraft y la tipografía de la wiki, conservan sus condiciones de uso.

| Grupo | Evidencia en el repositorio | Qué falta comprobar |
|---|---|---|
| 167 PNG del mod | En [design](../design), `collectibles.cjs` y `fenomenos.cjs` identifican como originales las ilustraciones de sus respectivas series. Hay otros generadores y scripts para partículas y entornos. | Asociar los archivos restantes a sus autores y fuentes. Los fotogramas 28 y 29 de `singularity_flash` tienen el mismo contenido. Se conservan ambos para mantener la secuencia. |
| 48 OGG del mod | 18 en `sounds/music` y 30 en otras carpetas. Los scripts de audio de [design](../design) documentan parte del proceso. | Identificar origen y permisos por pista, efecto y muestra de entrada, incluida su utilización en la wiki y en videos. |
| 69 archivos de [assets](../assets) | 45 PNG, 11 MP4, 11 WebP, un GIF y un MP3. Incluyen las demostraciones del bestiario y el logo empaquetado. | Confirmar autoría de grabaciones, pistas, logo y otros elementos incorporados. |
| 23 archivos de [wiki/media](../wiki/media) | 10 MP4 y 10 WebP de demostraciones. La [wiki](../wiki/README.md) documenta la procedencia de los tres PNG de Minecraft Java 1.21.1. | Revisar las condiciones de reutilización de las imágenes del juego y los permisos de las grabaciones. |
| Una fuente | Jersey 10, Soft Type Project Authors. La [SIL OFL 1.1](../wiki/fonts/OFL.txt) se copia junto con la fuente al construir la wiki. | Conservar el aviso y el archivo de licencia al distribuir la fuente. |

Se contaron 308 rutas y 307 objetos Git distintos. Para listar las rutas y sus identificadores exactos, usá `git ls-files --stage -- '*.png' '*.webp' '*.mp4' '*.gif' '*.mp3' '*.ogg' '*.ttf'`. Para rastrear una entrada, usá `git log --follow -- ruta`. Un commit identifica quién incorporó el archivo, no necesariamente a su autor.

Antes de una publicación, el mantenedor debe completar por archivo o serie los campos de esta tabla. Conservá en privado los comprobantes con datos personales. Si se trata de material encargado o editado, incluí los posibles límites de redistribución y las fuentes de entrada.

| Ruta o serie y revisión | Autor o titular | Fuente | Permiso o licencia | Atribución requerida | Evidencia y fecha |
|---|---|---|---|---|---|
| `wiki/fonts/Jersey10-Regular.ttf` | The Soft Type Project Authors | [Proyecto de la fuente](https://github.com/scfried/soft-type-jersey) | SIL OFL 1.1 | Mantener copyright y licencia | [Aviso incluido](../wiki/fonts/OFL.txt), revisión 2026-12-31 |

## Dependencias

El [build](../build.gradle) usa Java 21, el Wrapper de Gradle 9.3.1 y ModDevGradle 2.0.150 para NeoForge 21.1.265 y Minecraft 1.21.1. No se añadió una biblioteca de ejecución para las pruebas, los reportes JFR o la comparación de fórmulas. El [lockfile de la wiki](../wiki/tests/package-lock.json) identifica Playwright y Playwright Core 1.66.1 con Apache-2.0 como herramientas de desarrollo. Improved Mobs y TenshiLib se suministran localmente para la [prueba opcional](COMPATIBILITY.md). No se incluyen sus JAR en el mod.

Para una revisión de distribución inspeccioná `./gradlew dependencies --configuration runtimeClasspath`, el contenido real de `build/libs/hardcore-creepers-3.0.1.jar` y los archivos publicados de la wiki. Un informe de dependencias por sí solo no determina qué se redistribuye.
