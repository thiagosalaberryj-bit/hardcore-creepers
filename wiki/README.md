# Wiki de Hardcore Creepers

Desde la raíz del repositorio, ejecutá `node wiki/build.mjs` con Node 22 o posterior. Abrí `build/wiki/index.html`.

## Despliegue en Vercel

1. Importá el repositorio `thiagosalaberryj-bit/hardcore-creepers` y elegí `main` como rama de producción.
2. Dejá la raíz del proyecto en `./` y elegí **Other**. El generador lee también los archivos del mod, las traducciones y los videos que están fuera de `wiki/`.
3. Usá la configuración de [vercel.json](../vercel.json). Se ejecuta `node wiki/build.mjs` y se publica únicamente `build/wiki`. El generador usa módulos incluidos en Node. No requiere Java, Gradle ni paquetes npm.
4. Mantené habilitadas las variables de sistema de Vercel. La compilación toma el dominio de `VERCEL_PROJECT_PRODUCTION_URL`. Para elegir otro dominio canónico, definí `SITE_URL` con el origen HTTPS, sin ruta ni barra final, y volvé a desplegar.
5. Probá `/es/bestiario/`, `/en/logros/` y `/es/libro/`. Revisá un video y empezá a reproducir el disco antes de cambiar de sección. Las direcciones antiguas con `#` siguen funcionando y se convierten a rutas públicas. Al abrir el archivo local se siguen usando fragmentos.

## Buscadores

El favicon, las vistas previas y ambos README usan el libro **sin fondo** de `assets/bestiary-512.png`. Es el sprite de 16 × 16 del bestiario ampliado a 512 × 512 sin suavizado. La wiki lo publica en `/media/bestiary-512.png` y conserva `/media/logo.png` para enlaces anteriores.

En producción, la portada declara el nombre Hardcore Creepers con `WebSite`. Cada página incluye `WebPage`, y las secciones y fichas tienen una ruta visible y un `BreadcrumbList` equivalente. `src/seo.js` genera estos datos y los enlaces relacionados tanto en el HTML inicial como al navegar o cambiar de idioma. Las dos portadas pertenecen al mismo sitio.

La portada en español se sirve en `/` y la inglesa en `/en/`. Las 38 páginas incluyen contenido HTML sin depender de JavaScript, títulos, descripciones y enlaces entre idiomas. Con el dominio de producción se generan las URL canónicas, los enlaces alternativos, `sitemap.xml` y su referencia en `robots.txt`. Las vistas previas de Vercel llevan `noindex`.

Después de publicar, comprobá que el dominio público sirva `/robots.txt` y `/sitemap.xml`. En Google Search Console, verificá la propiedad del dominio, enviá el mapa e inspeccioná una ficha en cada idioma. Si cambiás de dominio, redirigí el anterior al elegido y revisá las URL canónicas.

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
| [src/pages/phenomena.js](src/pages/phenomena.js) | Ocho fenómenos, calendario, equipo y recompensas. El generador reutiliza la guía para el HTML estático |
| [src/pages/commands.js](src/pages/commands.js) | Buscador y descripciones de comandos del mod y funciones públicas de `hc5` |
| [src/pages/tuning.js](src/pages/tuning.js) | Generador de líneas de configuración y rangos admitidos en el archivo del servidor |
| [styles/](styles/) | Estilos generales, páginas, navegación y portada. `bestiary.css` contiene el catálogo y las fichas. Las animaciones del título están en `cover.css` |
| [fonts/](fonts/) | [Jersey 10](https://github.com/google/fonts/tree/main/ofl/jersey10) y su [licencia OFL](fonts/OFL.txt) |
| [build.mjs](build.mjs) | Orden de los archivos, extracción de datos del mod y copia de recursos |
| [pages.mjs](pages.mjs) | Páginas estáticas, rutas, metadatos y mapa del sitio |

Cada ficha carga su grabación y vista previa desde [explosiones](../assets/bestiario/explosiones/). Los ingredientes de la receta y el libro encantado en `media/` provienen del cliente de Minecraft Java 1.21.1. Los videos `shield.mp4` y `bulwark.mp4` muestran el mismo ensayo de la 2.1 con el Acechador en el día 3 del perfil Vanilla. Los PV de la ficha se midieron al recibir el impacto, antes de los efectos de la nube.

Las marcas de Logros e Instalación se guardan en `localStorage` cuando el navegador lo permite. Cada logro conserva su identificador al cambiar la posición que ocupa en el libro. Las marcas son independientes de la partida y se comparten entre los dos idiomas. Si el almacenamiento está bloqueado, se conservan solo durante la visita.

Al publicar el JAR, actualizá el aviso en [install.js](src/pages/install.js), volvé a compilar y verificá el enlace de descarga.

## Compilación y pruebas

Para instalar solo las herramientas de prueba usá `npm ci --prefix wiki/tests --ignore-scripts`. Ejecutá los comandos desde la raíz con Chrome instalado. La [guía de desarrollo](../docs/DEVELOPMENT.md#wiki) indica el orden de ejecución de CI.

La compilación reúne los scripts y estilos para que la carpeta de salida funcione también sin servidor. Extrae del mod los dos idiomas, el calendario, los atributos, los biomas preferidos, las funciones públicas, los iconos y el orden del libro. El listado de 59 logros muestra solo las pistas de los seis secretos. La sección del libro presenta los discos «Punto de fuga» y «Después del trueno» sin revelar cómo conseguirlos. Los interruptores de variantes y eventos simulan una partida nueva. La extracción de datos lee también las curvas de daño, las bonificaciones de estreno y los poderes de los ocho fenómenos. Editá las fuentes dentro de `wiki/` porque cada compilación regenera los archivos de `build/wiki/`.

Con Playwright y Chrome instalados, ejecutá `node wiki/tests/smoke.cjs` después de compilar. La prueba admite una ruta alternativa al HTML como argumento y la variable `WIKI_BROWSER` para elegir el canal del navegador. Comprueba ambos idiomas, cinco anchos de pantalla, el título, la navegación, la búsqueda, la progresión, el comparador, las fichas, los marcadores del libro, los perfiles, las listas de instalación y logros, las pistas, la música y el video.

Ejecutá `node wiki/tests/routes.cjs` para simular Vercel y verificar las rutas, la recarga directa, el historial, el cambio de idioma y la continuidad del audio.
