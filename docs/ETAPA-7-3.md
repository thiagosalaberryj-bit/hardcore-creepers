# 7.3 · Preparación del lanzamiento de Hardcore Creepers 2.0.0

El punto de retorno del mod es `9bc1810`. Las pruebas de [migración y multijugador](pruebas/etapa-7-1.md) y [carga y supervivencia](pruebas/etapa-7-2.md) cubren entornos aislados.

## Material de la 2.0.0

- [Descripción principal de CurseForge](CURSEFORGE.md) y [resumen y notas del archivo](CURSEFORGE-2.0.0.md).
- [Registro completo](../CHANGELOG.md) y [guía de la wiki](../wiki/README.md).
- JAR con Baluarte y el salto del Kamikaze, recompilado el 14 de diciembre de 2026. SHA-256 de `hardcore-creepers-2.0.0.jar` · `9d25383d5f2fead762daad7c2180edf32e2ba92295e795711256aef49261ab8a`.
- Minecraft 1.21.1 y NeoForge 21.1.265 utilizaron las clases y recursos extraídos del JAR en copias aisladas de los mundos de prueba. En el cliente se fabricó y abrió el bestiario y se revisó la progresión de Tempestad. En el servidor dedicado pasaron 352 comparaciones entre las fichas y las entidades (11 variantes, 4 perfiles, 8 días), el ajuste personalizado y las pruebas con entidades cargadas y heridas.
- En el servidor pasaron 46 comprobaciones adicionales. Se contrastaron las once variantes con escudo básico y Baluarte V, impactos por la espalda, libros y escudos en la mesa, la combinación IV + IV, la presencia del botín, la oferta del bibliotecario, la compatibilidad con Irrompibilidad y Reparación y el cálculo del libro. Se verificaron saltos a 10 bloques en llano y desde 8 bloques más arriba, el logro en vuelo, la estela sin resistencia al fuego, el techo bajo y la IA clásica. Queda pendiente la sesión con el modpack completo.

## Prueba del JAR empaquetado

El 14 de diciembre se comprobó el JAR 2.0.0 en Minecraft 1.21.1 con NeoForge 21.1.265 y Java 21. Se usaron copias aisladas de un mundo de prueba en un cliente limpio y en el perfil «hardcore - desarrollo creepers» con 103 JAR. En ambos se entregó el bestiario, se encantó un escudo con Baluarte V y se creó un Kamikaze. Al cerrar y volver a abrir se conservaron el escudo, el marcador de prueba y el Kamikaze. Se cargaron las once variantes mediante funciones y se comprobaron las etiquetas de cada una. El servidor dedicado local de NeoForge en modo de desarrollo cargó el JAR desde mods, ejecutó la función de Kamikaze, guardó y volvió a arrancar.

Las dos rondas fueron automáticas y breves. El modpack registró errores de Essential con la cuenta de prueba sin conexión, del índice de recursos, del transformador de acceso de pride y de dos avances de comerciantes. El primer arranque también registró un campo ausente de Better End Island en el mundo de prueba. Los controles completaron ambas rondas. Queda pendiente una sesión prolongada de jugabilidad y rendimiento con el modpack.

## Antes de publicar

- [ ] Probar una sesión larga con el modpack completo en una copia del mundo. Revisar FPS con el juego en primer plano, memoria tras varias cargas de mundo y destrucción simultánea de terreno. Comprobar el cobro de premios y la persistencia del diario tras volver a entrar.
- [x] Recompilar desde las fuentes, ejecutar las siete comprobaciones de Gradle y cotejar el SHA-256 con el de las pruebas de la 2.0.0. La huella coincide.
- [x] Comprobar el JAR empaquetado en cliente limpio, servidor local y una copia del perfil con 103 mods.
- [x] Preparar las capturas del índice, los trofeos, los atributos y la progresión, el logo y las notas ES/EN. La descripción revela solo el disco «Punto de fuga». Mantener la [descripción de la 1.5.0](CURSEFORGE-1.5.0.md) hasta que se pueda descargar la 2.0.0.
- [x] Probar la [wiki bilingüe](../wiki/README.md) en Chrome con anchos de 320, 390, 768, 1041 y 1360 píxeles. Verificar las 36 rutas, la indexación en producción simulada y la exclusión de las vistas previas. Compilar el paquete de Vercel desde una carpeta aislada.
- [x] Publicar la [wiki](https://hardcore-creepers-wiki.vercel.app/) en Vercel, verificar las portadas en español e inglés y enviar el mapa del sitio a Google Search Console. Google descubrió las 36 páginas.

## Lanzamiento

- [ ] Verificar la fecha de la entrada 2.0.0 de CHANGELOG.md, guardar el commit de lanzamiento, crear la etiqueta v2.0.0 y publicar en el remoto.
- [ ] Subir a CurseForge el JAR comprobado para Minecraft Java 1.21.1 y NeoForge. Marcar cliente y servidor. Improved Mobs sigue siendo opcional.
- [ ] Cuando se pueda descargar, actualizar la [descripción bilingüe 2.0.0](CURSEFORGE.md), el resumen corto, el logo, la galería y el enlace a la wiki con su dominio definitivo.
- [ ] Descargar desde CurseForge en un perfil nuevo, cotejar el archivo y verificar el crafteo del bestiario y el idioma.
