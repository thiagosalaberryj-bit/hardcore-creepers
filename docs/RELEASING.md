# Preparar una versión sin publicarla

Solo un mantenedor autorizado decide qué publicar y cuándo. Los workflows del repositorio tienen permiso de lectura de contenido. No crean tags, releases, incidencias ni archivos en plataformas de mods.

## Separación de Testing Tools

Para CurseForge usá únicamente el JAR verificado de `build/candidate/vX.Y.Z/`. El flujo **Prepare release** construye las dos ediciones y exige que el verificador rechace la privada incluso si se cambia el nombre. Solo se copia el JAR de `build/libs/` correspondiente a la versión solicitada. Se comprueba la suma de la copia y se vuelve a examinar su contenido. Si algún control falla, corregí el empaquetado antes de continuar. Nunca uses `build/biomas-local/` ni el archivo instalado en el perfil de juego como fuente de una publicación.

## Ensayo local

Tras [compilar](DEVELOPMENT.md), ejecutá desde la raíz con Python 3.11 o posterior.

```sh
python -m unittest discover -s tools
python tools/verify.py
python tools/release.py X.Y.Z --preview
```

Reemplazá `X.Y.Z` por la versión de `build.gradle`. Las notas deben tener una fecha ISO. Mientras digan «En pruebas», la preparación se detiene. La vista previa deja archivos identificados como ensayo en `build/preview/vX.Y.Z/`, sin adjuntar el binario. El comando sin `--preview` rechaza números que ya figuren en etiquetas o publicaciones.

## Candidato nuevo

1. Elegí una versión estable X.Y.Z posterior a la última, actualizá `build.gradle` y ambas portadas. Pasá las novedades pertinentes de «Sin publicar» al [changelog](../CHANGELOG.md) siguiendo la [plantilla bilingüe](../CONTRIBUTING.md). Incluí título, fecha ISO, requisitos y secciones equivalentes en inglés y español, en ese orden. Usá enlaces relativos a guías o enlaces absolutos comprobados. Actualizá la wiki y sus expectativas de título. La wiki toma la primera versión del changelog con fecha y enlace directo al archivo de CurseForge. Agregá ese enlace en la línea de la fecha cuando exista la publicación.
2. Pasá build, verificaciones del JAR y las [pruebas de juego](TESTING.md) sobre copias. Registrá el commit y las combinaciones verificadas. Cuando se habilite el workflow en GitHub, ejecutá **Prepare release** manualmente sobre ese commit e indicá la versión sin v. El workflow espera a Wiki, lee todas las etiquetas y releases visibles y rechaza versiones repetidas, antiguas o incoherentes. Si falla la consulta, se detiene. Las pruebas y la validación del JAR son obligatorias.
3. Descargá el artefacto candidato. Contiene JAR, `SHA256SUMS.txt`, `notes.md` y propuestas de metadatos. Comprobá el SHA con `sha256sum -c SHA256SUMS.txt` o `Get-FileHash`. Usá ese mismo binario para probar cliente y dedicado. Revisá la sección de actualización y las imágenes. `github.json` propone un borrador con tag y SHA del commit. No envía solicitudes.
4. Para un ensayo local de un número nuevo con historial completo, pasá a `tools/release.py X.Y.Z --releases archivo.txt` una lista actualizada de etiquetas de releases de GitHub, una por línea, obtenida como en el workflow. El directorio `build/candidate/vX.Y.Z` debe ser nuevo. El script local no consulta servicios remotos.

## Integraciones preparadas

| Destino | Campos y revisión |
|---|---|
| [CurseForge](https://support.curseforge.com/support/solutions/articles/9000197321-curseforge-upload-api) | La variable de repositorio opcional `CURSEFORGE_GAME_VERSIONS` acepta IDs numéricos de Minecraft 1.21.1 y NeoForge separados por coma. Confirmalos en el catálogo de la plataforma. Revisá el destino del proyecto, el campo multipart metadata y el archivo file. |
| [Modrinth](https://docs.modrinth.com/api/operations/createversion/) | `MODRINTH_PROJECT_ID` debe corresponder al proyecto bajo control del mantenedor. Revisá el campo data, loader neoforge, Minecraft 1.21.1, dependencias y parte primaria jar. |

Sin IDs, los JSON de esas plataformas llevan el sufijo `.template.json` y requieren completar sus campos. No se almacenan claves de publicación. Antes de cualquier envío autorizado, comprobar de nuevo tags, borradores y archivos en cada plataforma, incluidos números y hashes. La comprobación automática solo cubre las referencias y releases visibles de GitHub en el momento de la preparación. Si ya existe el número, detenerse y resolver la discrepancia. No sobrescribir una distribución pública.
