# Wiki de Hardcore Creepers

Desde la raíz del repositorio, ejecutá `node wiki/build.mjs` con Node 22 o posterior. Abrí `build/wiki/index.html`.

## Despliegue en Vercel

1. Importá el repositorio `thiagosalaberryj-bit/hardcore-creepers` y elegí `main` como rama de producción.
2. Dejá la raíz del proyecto en `./` y elegí **Other**. El generador lee también los archivos del mod, las traducciones y los videos que están fuera de `wiki/`.
3. Usá la configuración de [vercel.json](../vercel.json). Se ejecuta `node wiki/build.mjs` y se publica únicamente `build/wiki`. El generador usa módulos incluidos en Node. No requiere Java, Gradle, paquetes npm ni variables de entorno.
4. En la URL del despliegue, probá `/#es/bestiario`, `/#en/logros` y `/#es/libro`. Revisá un video y empezá a reproducir el disco antes de cambiar de sección. Las rutas usan fragmentos y comparten el mismo HTML.

## Dónde editar

| Archivo o carpeta | Responsabilidad |
| --- | --- |
| [index.html](index.html) | Estructura del documento, metadatos y carga de recursos |
| [src/router.js](src/router.js) | Página e idioma activos, renderizado y ciclo de vida de la portada |
| [src/shared.js](src/shared.js) | Traducciones, formatos, iconos y elementos compartidos |
| [src/stats.js](src/stats.js) | Perfil, día, distribución de apariciones, estadísticas y estimaciones de daño y velocidad |
| [src/record.js](src/record.js) | Reproducción persistente y controles del disco dentro del libro o al pie de la pantalla |
| [src/panoramas.js](src/panoramas.js) | Paisajes de cada sección |
| [src/navigation.js](src/navigation.js) | Barra de navegación, menú móvil, foco y teclado |
| [src/cover/title.js](src/cover/title.js) | Letras SVG, caras, grietas y corazón |
| [src/cover/valley.js](src/cover/valley.js) | Paisaje en canvas y movimiento del fondo |
| [src/pages/](src/pages/) | Una vista por archivo. El catálogo, el comparador, los biomas y las fichas están en `bestiary.js` |
| [src/pages/commands.js](src/pages/commands.js) | Buscador y descripciones de comandos del mod y funciones públicas de `hc5` |
| [src/pages/tuning.js](src/pages/tuning.js) | Generador de líneas de configuración y rangos admitidos en el archivo del servidor |
| [styles/](styles/) | Estilos generales, páginas, navegación y portada. `bestiary.css` contiene el catálogo y las fichas. Las animaciones del título están en `cover.css` |
| [fonts/](fonts/) | [Jersey 10](https://github.com/google/fonts/tree/main/ofl/jersey10) y su [licencia OFL](fonts/OFL.txt) |
| [build.mjs](build.mjs) | Orden de los archivos, extracción de datos del mod y copia de recursos |

Cada ficha carga su grabación y vista previa desde [explosiones](../assets/bestiario/explosiones/). Los dos ingredientes de la receta en `media/` provienen del cliente de Minecraft Java 1.21.1.

Las marcas de Logros e Instalación se guardan en `localStorage` cuando el navegador lo permite. Cada logro conserva su identificador al cambiar la posición que ocupa en el libro. Las marcas son independientes de la partida y se comparten entre los dos idiomas. Si el almacenamiento está bloqueado, se conservan solo durante la visita.

Al publicar el JAR, actualizá el aviso en [install.js](src/pages/install.js), volvé a compilar y verificá el enlace de descarga.

## Compilación y pruebas

La compilación reúne los scripts y estilos para que la carpeta de salida funcione también sin servidor. Extrae del mod los dos idiomas, el calendario, los atributos, los biomas preferidos, las funciones públicas, los iconos y el orden del libro. De los tres secretos solo incluye las pistas. Editá las fuentes dentro de `wiki/` porque cada compilación regenera los archivos de `build/wiki/`.

Con Playwright y Chrome instalados, ejecutá `node wiki/tests/smoke.cjs` después de compilar. La prueba admite una ruta alternativa al HTML como argumento y la variable `WIKI_BROWSER` para elegir el canal del navegador. Comprueba ambos idiomas, cinco anchos de pantalla, el título, la navegación, la búsqueda, la progresión, el comparador, las fichas, los marcadores del libro, los perfiles, las listas de instalación y logros, las pistas, la música y el video.
