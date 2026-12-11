# Hardcore Creepers — Registro de decisiones

Registro de diseño, compatibilidad y seguimiento de cambios.

## Resueltas o fijadas para conservar

| ID | Decisión | Evidencia y alcance |
|---|---|---|
| D01 | Minecraft Java 1.21.1, NeoForge; JDK21 para desarrollo | Usuario confirmó versión del juego y la salida de Java/Javac21. NeoForge21.1.265 es el objetivo de la entrega actual. |
| D02 | Ocho variantes especiales más Normal inicial | Diseño V4 confirmado y ampliado por correcciones posteriores. |
| D03 | Daño sin límite artificial | El daño configurado puede matar. La vida del jugador no fija un tope por explosión. |
| D04 | Ningún creeper usa objetos, armaduras, escudos, perlas ni monturas | Restricción explícita reiterada. No implica quitar equipamiento a los demás mobs. |
| D05 | Multiplicadores base especiales: 1,8 / 2,3 / 4,5 / 2,4 / 1,7 / 5 / 2,3 / 1,5 | Confirmados expresamente para Acechador, Emboscador, Demoledor, Cazador, Kamikaze, Fantasma, Corruptor y Tempestad, respectivamente. |
| D06 | Demoledor potencia12, velocidad0,3, seguimiento128, aura20 | Potencia/velocidad de propuesta V5 aceptada; seguimiento128 pedido explícito. No restaurar potencia9 ni velocidad0,2. |
| D07 | Demoledor empuje95% | El usuario pidió más resistencia; 95% fue el valor propuesto y aceptado en contexto. |
| D08 | Empuje Acechador60%, Kamikaze50%, Tempestad50% | Últimas cifras explícitas del usuario. |
| D09 | Cazador empuje0% | Corrección explícita posterior; supera valores50% y25% anteriores. Presente en V5.1. |
| D10 | Cazador solo Zoglin angry, volumen1,5 y pitch0,85 | Usuario eligió Zoglin y pidió conservarlo solo. No restaurar Warden/Ravager. |
| D11 | Fantasma usa Vex ambient, volumen1,5 y pitch1,2 | Selección explícita; risas de bruja descartadas. |
| D12 | Demoledor: rugido Ravager y latido continuo acelerado por distancia | Selección explícita. Intervalos2/1,5/1/0,5s son la concreción implementada de la propuesta. |
| D13 | Tempestad combina trueno y tridente simultáneamente | Pedido explícito. Conservar partículas además de rayos reales visuales. |
| D14 | Detonación irreversible: Normal, Acechador, Demoledor, Kamikaze y Corruptor | Regla >1s y excepción previa Kamikaze. Al morir antes de detonar no debe explotar. |
| D15 | Tempestad cancelable y fuse30 ticks | La última instrucción del usuario en el mensaje contradictorio prevalece; se explicó y aceptó esa interpretación. |
| D16 | Exposición mínima por variante | Tabla de propuesta V5 aceptada en conjunto; requiere validación de Core y de la cadena de daño original. |
| D17 | Aparición Normal 0% desde dificultad 40 | Aplicado a las nuevas asignaciones y a los Normales administrados elegibles ya existentes. Ver O04. |
| D18 | Escalado por dificultad opcional y únicamente sobre daño | Desactivado inicialmente; factores1/1,1/1,25/1,4/1,6. Persistir y permitir desactivar. No acumular multiplicaciones. |
| D19 | No añadir creepers de combate artificiales | Clasificar/reemplazar los elegibles; mantener población natural. La calibración temporal es un mecanismo heredado, no una función de combate. |
| D20 | Entorno de prueba separado del Hardcore principal | Usuario aprobó laboratorio; no usar el survival para pruebas automáticas. |
| D21 | Build reproducible y validación separada | Conservar originales y registrar resultados de compilación, carga y comportamiento. |
| D22 | Publicación en CurseForge no realizada | Es intención futura; preparar el repositorio no autoriza publicar una versión no comprobada. |

## Abiertas, ambiguas o pendientes de validación

| ID | Cuestión | Estado actual | Tratamiento recomendado |
|---|---|---|---|
| O01 | Multiplicador fijo del Normal | El Normal usa 1,5× desde V5.2. V5.4 aplica ese valor directamente, incluidos los Normales administrados de partidas anteriores. | Conservar 1,5× hasta que el Normal se convierta en especial. [Evidencia V5.2](V5_2.md) · [Migración V5.4](MILESTONE_4.md) |
| O02 | Eje de días y dificultad | Desde 250 solo sube el índice de aparición, +0,45 por día hasta 500. El daño opcional conserva su tope de 1,60. | El tramo nuevo sube Fantasma de 8% a 12% y Tempestad de 7% a 12% con tiempo despejado. Compensan Acechador y Emboscador. Las ocho especiales conservan peso positivo. La dificultad propia usada para las estadísticas queda en 250. Improved Mobs conserva su configuración independiente. [Tabla por días](V5_3.md) |
| O03 | Sobrecarga eléctrica del Tempestad | En V5.2, un rayo central y cinco alrededor en una misma ráfaga. Se adoptó +0,05 por rayo central propio, máximo cinco cargas persistentes. Mecha con descargas sucesivas y 12 rayos finales. | Los parámetros de velocidad y el número de rayos finales son valores de la alfa. Probar su percepción y balance en partidas avanzadas. [Evidencia](V5_2.md) |
| O04 | Normales existentes al llegar a 40 | Un Normal administrado vuelve a sortearse cuando está cargado a 128 bloques o menos de un jugador, vivo, sin encender y sin nombre asignado. La conversión requiere espacio para la caja de colisión del perfil sorteado. | Conserva su UUID. Los ejemplares de laboratorio y los nombrados por el jugador se excluyen. Las especiales que ya existen conservan su variante y siguen el despawn normal si carecen del indicador de persistencia. [Prueba de conversión y despawn](V5_3.md) |
| O05 | Habilidades de proximidad a través de paredes | Datapack usa distancia, sin comprobación general de visión. | Evaluar en laboratorio; no afirmar LOS correcto. Decidir por habilidad. |
| O06 | Ignición irreversible del fallback | Se activa por objetivo cercano, no por estado real del fuse. | Priorizar Core y validar visión/alejamiento; no presentar fallback como equivalente. |
| O07 | Penetración de explosiones | El Demoledor mantuvo daño detrás de una pared con el Core. La comparación de multiplicadores 1,0× y 4,5× dio una relación medida de 4,5 en ese caso, y netherite Protección IV redujo el daño. | Verificar desnivel, escudo, atribución y otros mods. [Prueba de cobertura](MILESTONE_2.md#daño-con-cobertura) |
| O08 | Rayos cosméticos y sonidos duplicados | El Tempestad produjo rayos visibles. En el servidor, el rayo marcado no causó fuego, daño, electrificación ni cambios de pararrayos o cobre en los controles probados. | Comprobar volumen y posibles efectos de terceros en el modpack. [Prueba de rayos](MILESTONE_2.md#efectos-laterales-de-los-rayos) |
| O09 | Nube con marcadores de suerte | Mecanismo actual no equivale a evento explícito fiable de explosión. | Probar carga NBT, retirada del marcador y ausencia de nube al matar; valorar migración a Java. |
| O10 | Fuente del progreso | 0.5.4 empieza en 0 en mundos nuevos, con 100% de Normales, y suma 0,45 por día del Overworld. Conserva 40 como umbral de conversión y 250 como tope de estadísticas. | Mantener los índices de partidas anteriores al migrar. El modo manual pausa el reloj automático. [Progresión y migración](DESIGN_SPEC.md#progresión-propia) |
| O11 | Compatibilidad con Improved Mobs | Improved Mobs 1.16.1 es un complemento recomendado y opcional. Hardcore Creepers mantiene su propio reloj en ambas instalaciones. | Improved Mobs sigue aplicando sus mecánicas al resto del modpack. La integración evita duplicar el multiplicador de explosión de los creepers administrados. [Instalación y migración](MILESTONE_4.md) |
| O12 | Distribución y configuración | 0.5.5 se instala con un único JAR y permite ajustar las estadísticas de cada variante por mundo. Los valores base originales quedan como predeterminados. | Mantener esos ajustes fuera de la configuración de otros mods. [Configuración de variantes](DESIGN_SPEC.md#configuración-de-variantes) |
| O13 | Detección efectiva a128 bloques | Solo atributo follow_range128 está presente. | Probar IA, LOS, chunk/simulación y pathfinding. Evitar prometer detección garantizada. |
| O14 | XP total exacto | Se añade objetivo−5 a XP vanilla; otros mods lo pueden cambiar. | Probar muertes válidas, explosión, eliminación y atribución multijugador. |
| O15 | Licencia del proyecto | MIT para el código y los datos propios, con el aviso en el repositorio y en el JAR. | Los materiales de terceros conservan sus condiciones de origen. [Licencia](../LICENSE) |
| O16 | Nombre público y repositorio remoto | `hardcore-creepers` es sugerencia; no hay disponibilidad verificada ni remoto creado. | Usar como nombre de trabajo. Crear/publicar remoto solo dentro del alcance autorizado. |
| O17 | Efectos/recargas tras guardar y descargar chunks | Cazador y Tempestad en reposo conservaron UUID, variante, atributos y multiplicador al guardar y reabrir. | Validar recarga con efectos temporales activos. [Prueba de persistencia](MILESTONE_2.md#persistencia) |
| O18 | Versiones Gradle/NeoForge y compilación | Resuelta el 2026-12-09. JDK 21, Wrapper 9.3.1, ModDevGradle 2.0.150 y NeoForge 21.1.265 produjeron el mismo JAR en dos compilaciones limpias. | Usar la combinación fijada y conservar la [evidencia del hito 1](MILESTONE_1.md). |

## Qué no debe retroceder por copiar mensajes viejos

- Cazador: 0% de resistencia al empuje, sonido Zoglin; no 25/50%, no Warden.
- Demoledor: potencia12 y seguimiento128; no potencia9 ni rango32/48 como versión final.
- Tempestad: fuse30 y cancelable; no fuse50 o compromiso irreversible.
- Fantasma: multiplicador5x y Vex ambient; no2,6x ni risa grave.
- Kamikaze: multiplicador1,7x y empuje50%; no3x o85%.
- Probabilidades: normales0% desde40; no límites70/85% de especiales de propuestas viejas.
- Sin cap de daño, sin equipo de creepers, sin doble multiplicación accidental.

## Cómo registrar nuevas decisiones

Añadir fecha, pedido que la origina, valor anterior, valor nuevo, archivos afectados y prueba que valida el resultado. Para una corrección técnica que no cambia balance, indicar explícitamente que no se alteró el diseño. No marcar una tarea “probada” por haber escrito código o por pasar una validación estática.
