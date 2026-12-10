# Historial de versiones alfa

## 0.5.5 (alfa)

- Restaurados como predeterminados los valores de daño anteriores al multiplicador global de 0.5.4.
- Cada variante tiene su propia sección de configuración para vida, velocidad, seguimiento, tamaño, resistencia al empuje, daño, potencia y mecha.
- Adoptado el creeper de cuerpo entero como logo definitivo y documentada la pauta de versiones.
- Verificado el JAR en CurseForge con y sin Improved Mobs 1.16.1. El cliente de CurseForge entró al servidor dedicado local con autenticación oficial. [Resultados de distribución de 0.5.5](TESTING.md#verificación-de-distribución-de-055)

## 0.5.4 (alfa)

- Adoptado el número de versión alfa 0.5.4.
- Los mundos nuevos comienzan con progreso cero y todas las selecciones iniciales corresponden a Normales. Se conserva el avance de partidas anteriores.
- El daño de las explosiones se puede ajustar por mundo. El valor inicial es 0,65 y 1,0 recupera el balance anterior.
- El README se orienta a jugadores. Las reglas técnicas y la evidencia de versiones anteriores siguen en la documentación del proyecto.

## 2026-12-09 — Logo y guía de instalación

- Incorporado un logo original en PNG de 400 × 400 px para el README y CurseForge.
- Reorganizado el README para abrir con la instalación, la progresión y el laboratorio. Las guías de desarrollo e historial quedan enlazadas al final.

## 2026-12-09 — V5.4 alfa y cierre del hito 4

- Adoptada la licencia MIT para el código y los datos propios. El JAR incluye el aviso en `META-INF/LICENSE`.
- Improved Mobs 1.16.1 queda como complemento recomendado y opcional, con progresión independiente.
- El JAR contiene las funciones de las variantes y del laboratorio.
- La dificultad de Hardcore Creepers avanza con el tiempo del mundo. Se conservan la conversión desde 40, el tope de estadísticas en 250 y el índice de aparición hasta 500.
- El mod aplica el daño explosivo una sola vez con y sin Improved Mobs 1.16.1. Se añadió bloqueo de monturas y uso de objetos para creepers.
- Verificadas la instalación aislada y la migración de una copia V5.3. [Guía y evidencia](MILESTONE_4.md)

## 2026-12-09 — V5.3 alfa y cierre del hito 3

- Los Normales administrados elegibles que ya existen se convierten desde dificultad 40 conservando su UUID.
- Desde dificultad 250 solo avanza el índice de aparición, hasta 500. Fantasma y Tempestad ganan probabilidad y las ocho variantes especiales mantienen peso positivo.
- En el laboratorio de CurseForge se verificaron el tope de estadísticas y el despawn de creepers con nombre automático. [Probabilidades por día, artefactos y resultados](V5_3.md)

## 2026-12-09 — V5.2 alfa

- El Tempestad lanza un rayo central y cinco alrededor en el mismo tick durante la persecución. El rayo central añade 0,05 de velocidad, hasta cinco cargas que se guardan con la entidad.
- La mecha conserva los rayos sucesivos. La explosión genera doce rayos cosméticos alrededor.
- El Normal usa 1,5× de daño explosivo. Los ejemplares administrados de V5.1 reciben el ajuste conservando su variante y sus atributos físicos.
- Compilación y mediciones del perfil aislado de CurseForge registradas en [V5.2](V5_2.md).

## 2026-12-09 — Cierre de los criterios mínimos del hito 2

- Confirmadas la detonación comprometida del Acechador, la cancelación del Tempestad y sus cinco rayos al volver a detonar.
- Medido el daño del Demoledor con y sin pared, con y sin exposición mínima, con dos multiplicadores y con netherite Protección IV.
- Comprobados los rayos cosméticos frente a un control vanilla de fuego, pararrayos, cobre, electrificación y daño.
- Comparados el Cazador y el Tempestad antes y después de guardar y reabrir el mundo. [Mediciones y capturas de CurseForge](MILESTONE_2.md)

## 2026-12-09 — Primera prueba funcional del hito 2

- Cargado el Core V5.1 alfa con los dos datapacks, Improved Mobs y TenshiLib en el perfil aislado de CurseForge `Hardcore H2 - Laboratorio`.
- Verificada una conversión natural a Acechador a dificultad 100 y la limpieza de perla, casco, recogida y montura forzados.
- Medida resistencia total al empuje de 0.0 para el Cazador de laboratorio. El cliente mostró el subtítulo del aviso de Zoglin. [Resultados y capturas](MILESTONE_2.md)

## 2026-12-09 — Hito 1

- Inicializado el repositorio Git local y registrada la importación original.
- Incorporado el Wrapper oficial de Gradle 9.3.1 con SHA-256 fijo. `compilar.ps1` delega al Wrapper.
- Compilado el Core V5.1 con Temurin 21, NeoForge 21.1.265 y ModDevGradle 2.0.150. Dos compilaciones limpias dieron el mismo SHA-256.
- Corregida la sintaxis del color de la partícula del Acechador en el datapack editable. La lista SNBT usa tres decimales con los mismos valores originales.
- Probada la carga del JAR y los dos datapacks en un mundo descartable con Improved Mobs 1.16.1 y TenshiLib 2.4.0. Se aplicaron los tres Mixins y la sonda leyó correctamente la dificultad efectiva 100.
- Documentada la instalación en CurseForge y las pruebas de comportamiento pendientes. [Evidencia del hito 1](MILESTONE_1.md).

## 2026-12-09 — Importación del prototipo

- Recuperados los ZIP del Core V5.1, datapack V5.1 y laboratorio V5.
- Copiados sin cambios los archivos del Core a la raíz y el datapack V5.1 a `prototype/datapack/`.
- Recuperados el datapack base de Improved Mobs y las configuraciones históricas desde el laboratorio.
- Incorporadas instrucciones del proyecto, diseño consolidado, auditoría, decisiones pendientes y plan de pruebas.
- Creado `design/profiles.json` como referencia documental actualizada: Cazador con resistencia al empuje 0 y sonido Zoglin; sobrecarga Tempestad identificada como pendiente.
- Preparados `.gitignore` y `.gitattributes`.
- Conservados los ZIP originales y registrada su huella SHA-256.

La [validación de originales](HANDOFF_VALIDATION.md) registra las comprobaciones de integridad de esta etapa.
