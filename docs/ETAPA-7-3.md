# 7.3 · Preparación del lanzamiento de Hardcore Creepers 2.0.0

El punto de retorno del mod es `9bc1810`. Las pruebas de [migración y multijugador](pruebas/etapa-7-1.md) y [carga y supervivencia](pruebas/etapa-7-2.md) cubren entornos aislados.

## Material de la 2.0.0

- [Descripción principal de CurseForge](CURSEFORGE.md) y [resumen y notas del archivo](CURSEFORGE-2.0.0.md).
- [Registro completo](../CHANGELOG.md) y [guía de la wiki](../wiki/README.md).
- JAR con el logo del libro, recompilado el 14 de diciembre de 2026. SHA-256 de `hardcore-creepers-2.0.0.jar` · `72082e6787c2206b51c141ef2f7c33040e4a6d2a8ac83b3ecf5f7a36665721ae`.
- Minecraft 1.21.1 y NeoForge 21.1.265 utilizaron las clases y recursos extraídos del JAR en copias aisladas de los mundos de prueba. En el cliente se fabricó y abrió el bestiario y se revisó la progresión de Tempestad. En el servidor dedicado pasaron 352 comparaciones entre las fichas y las entidades (11 variantes, 4 perfiles, 8 días), el ajuste personalizado y las pruebas con entidades cargadas y heridas. Queda pendiente la sesión con el modpack completo.

## Antes de publicar

- [ ] Probar una sesión larga con el modpack completo en una copia del mundo. Revisar FPS con el juego en primer plano, memoria tras varias cargas de mundo y destrucción simultánea de terreno. Comprobar el cobro de premios y la persistencia del diario tras volver a entrar.
- [ ] Confirmar el candidato final en un cliente limpio y un servidor dedicado con la misma versión. Repetir las pruebas afectadas si cambió el código desde la 7.2. Guardar el SHA-256 del archivo elegido. El candidato de la 7.2 es `79dc4350f20588d95be8ba268a3dadc3e246bac61e1d9c52d9f482eaf3aaae50`.
- [ ] Revisar la galería y las notas finales ES/EN sin revelar los tres secretos. Mantener las imágenes y los enlaces existentes de CurseForge que sigan vigentes. Hasta que salga el nuevo archivo, la [descripción bilingüe de la 1.5.0](CURSEFORGE-1.5.0.md) corresponde a la descarga actual.
- [x] Preparar y probar la [wiki bilingüe](../wiki/README.md) en escritorio y celular.
- [ ] Guardar los cambios editoriales y desplegar la wiki en Vercel. Comprobar el dominio público, los dos idiomas, el video y el audio.

## Lanzamiento

- [ ] Verificar la fecha de la entrada 2.0.0 de CHANGELOG.md, guardar el commit de lanzamiento, crear la etiqueta v2.0.0 y publicar en el remoto.
- [ ] Subir a CurseForge el JAR comprobado para Minecraft Java 1.21.1 y NeoForge. Marcar cliente y servidor. Improved Mobs sigue siendo opcional.
- [ ] Cuando se pueda descargar, actualizar la [descripción bilingüe 2.0.0](CURSEFORGE.md), el resumen corto, la galería y el enlace a la wiki. Retirar el aviso de versión en preparación de la wiki.
- [ ] Descargar desde CurseForge en un perfil nuevo, cotejar el archivo y verificar el crafteo del bestiario y el idioma.
