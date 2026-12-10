# Hito 2 — Pruebas funcionales en CurseForge

Las rutas de registros, capturas y artefactos corresponden al archivo local de pruebas.

Fecha 2026-12-09 · Windows 11 x64 · Perfil **Hardcore H2 - Laboratorio**

## Instalación probada

El perfil **Hardcore H2 - Laboratorio** se creó en CurseForge y se abrió con el launcher oficial de Minecraft. Se generó el mundo **Hardcore H2 - Conversion** en la carpeta `saves/` del perfil. Para reutilizar la semilla y habilitar comandos, se tomó únicamente el `level.dat` del mundo descartable del hito 1. Minecraft generó de nuevo los chunks, las entidades y los datos del jugador.

| Componente | Versión o archivo |
| --- | --- |
| Juego y loader | Minecraft Java 1.21.1 y NeoForge 21.1.265 |
| Core | `hardcore-creepers-core-5.1.0-alpha.jar` · SHA-256 `d7cf86b43fe47707c8bc5f7633c681302cde492a4475f9346a0d02057e37c284` |
| Dependencias | `improvedmobs-1.21.1-1.16.1-neoforge.jar` y `tenshilib-1.21.1-2.4.0-neoforge.jar` |
| Datapack de variantes | `Hardcore_Creepers_V5.1-h1.zip` · SHA-256 `1d3d2f91a1ce97bbf89db9302d2ec0fb8753026135aa93c56860d893a8829e97` |
| Datapack base | `Hardcore_ImprovedMobs_datapack.zip` · SHA-256 `8d7d83bbcfe1627bfe2803d0489dbf83384fe1ae03c6d43674a7d0228ff2106f` |

El perfil usó el modo `GLOBAL` de Improved Mobs y añadió la exclusión específica de creepers de la [guía de laboratorio](TESTING.md). La dificultad de Minecraft se puso en Difícil. Se fijó la dificultad de Improved Mobs en 100 y se pausó su progresión durante la medición.

## Carga y lectura de dificultad

El log registró la aplicación de `ExplosionDamageMixin`, `CreeperMixin` y `LightningMixin` y la carga del override `hardcore_im:creeper`. Después de retirar la instrumentación de la lista de packs activos, `/datapack list enabled` mostró los dos ZIP además de `vanilla` y `mod_data`. En la recarga se ejecutó `hc4:load`. `/function hc5:diagnostico` dio dificultad muestreada 100, lectura válida 1, NBT bruto 600000, modo automático `-1`, escalado adicional 0 y Core 1. El log de esa sesión quedó sin errores de carga de funciones o Mixins. `logs/milestone2/curseforge-evidencia.log` · `logs/milestone2/datapacks-activos.png`

## Resultados funcionales

| Caso | Procedimiento y resultado |
| --- | --- |
| Conversión natural a 100 | Con la conversión apagada, se esperó un creeper espontáneo cerca del jugador. La sonda de prueba etiquetó el ejemplar para seguir el mismo UUID y activó `hc5:activar`. Tres segundos después, el mismo UUID tenía `hc4_managed`, `hc4_acechador` y `hc5_ready`, con muestra 100, modo automático y lectura válida. |
| Equipo y montura en la conversión | Las manos, la armadura, la recogida y la relación con una montura dieron 0 antes y después de la conversión. |
| Equipo y montura forzados | En el mismo Acechador se equipó una perla en la mano y un casco de hierro, se habilitó la recogida y se lo montó en un cerdo. Se comprobó el estado inicial `1, 1, 1, 1`. Dos segundos después, el barrido original del datapack dio `0, 0, 0, 0`. |
| Resistencia del Cazador | Se creó un ejemplar de laboratorio por `hc4:lab/init/cazador`. El comando `/attribute @e[type=minecraft:creeper,tag=hc2_hunter,limit=1] minecraft:generic.knockback_resistance get` devolvió **0.0** para el atributo total. |
| Aviso de Zoglin | Se mantuvo al Cazador de prueba a 12 bloques con IA desactivada para controlar la distancia. Al pasar el jugador a supervivencia, se activó el aviso normal de la habilidad. El cliente mostró **Zoglin growls angrily**. La función de aviso usa `minecraft:entity.zoglin.angry`. |

La instrumentación local `milestone2-fixture` registró los resultados de las funciones del datapack. Se desactivó y se retiró del mundo al terminar. La sesión verificó el atributo del Cazador y el evento sonoro mediante subtítulos. El desplazamiento físico por un golpe y una grabación de audio quedan fuera de esta medición. La prueba de equipo cubrió un creeper natural y la limpieza de un ejemplar equipado y montado a propósito. Quedan por probar otros mods de equipo, más variantes y la persistencia tras recargar chunks.

`logs/milestone2/conversion-y-equipo.png` · `logs/milestone2/cazador-resistencia.png` · `logs/milestone2/cazador-zoglin.png`

## Mechas y rayos del Tempestad

La segunda tanda se ejecutó en el mismo perfil y con los mismos tres JAR y dos ZIP, en el mundo descartable **Hardcore H2 - Combate**. Se construyó una plataforma a `Y=200`, con dificultad de Minecraft Difícil y dificultad efectiva de Improved Mobs fijada en 100. La instrumentación temporal observó las entidades y dirigió los ensayos. Las variantes se crearon mediante sus funciones de laboratorio.

| Caso | Observación |
| --- | --- |
| Acechador, jugador se aleja | La IA inició la mecha de 60 ticks y el Core marcó `ignited:1b`. Se alejó al jugador a unos 100 bloques. El Acechador detonó y un cerdo testigo junto a él pasó de 600 a 532,049 HP. |
| Tempestad, jugador se aleja | Al aparecer el primer rayo del Core junto al Tempestad, tenía mecha de 30 ticks, `powered:1b` e `ignited:0b`. Tras alejar al jugador y esperar 50 ticks, el mismo ejemplar seguía vivo con 100 HP. |
| Tempestad, jugador vuelve | El jugador volvió a 2 bloques. El mismo Tempestad reactivó la mecha y detonó. Se contaron **cinco** rayos cosméticos en el anillo final. El cliente mostró el rayo y los subtítulos de trueno y tridente. |

`logs/milestone2-combat/curseforge-combate.log` · `logs/milestone2-combat/tempestad-rayo.png`

## Daño con cobertura

Se usó un Demoledor de laboratorio con potencia 12 y el escalado adicional apagado. El centro de la explosión fue `(0.5, 200, 16.5)` y los pies del jugador estaban en `(12.5, 200, 16.5)`. La pared era de obsidiana de un bloque de espesor, seis de altura y nueve de ancho. Se usaron 600 HP iniciales en cada intento para medir el daño completo, con regeneración natural desactivada y las manos vacías. La última fila llevó netherite completa con Protección IV.

| Caso | Multiplicador Improved Mobs | HP perdidos |
| --- | --- | ---: |
| Sin cobertura y sin armadura | 4,5× | 432 |
| Detrás de la pared y sin armadura | 4,5× | 324 |
| Detrás de la pared, sin armadura, con la exposición mínima del Core omitida para ese ejemplar | 4,5× | 6,75 |
| Detrás de la pared, sin armadura, con multiplicador ajustado para el control | 1,0× | 72 |
| Detrás de la pared con netherite Protección IV | 4,5× | 90,513 |

Con la pared, 324 ÷ 72 da 4,5, el multiplicador configurado. La cobertura redujo el daño respecto al espacio abierto y la armadura volvió a reducirlo. Los 600 HP corresponden a una condición de medición. Quedan pendientes casos de desnivel, escudo y atribución de muerte. `logs/milestone2-combat/curseforge-combate.log`

## Efectos laterales de los rayos

Se compararon rayos de prueba con el tag de producción `hc5_cosmetic_bolt` y rayos vanilla en pares de estaciones equivalentes. La estación de fuego tenía netherrack. La segunda tenía un pararrayos sobre cobre oxidado y un creeper testigo. Los rayos marcados se observaron en el servidor y habían desaparecido al terminar la ventana de 25 ticks.

| Efecto observado | Marcado como cosmético | Vanilla |
| --- | --- | --- |
| Fuego | 0 | 1 |
| Activación del pararrayos | 0 | 1 |
| Cambio en el cobre | 0 | 1 |
| Creeper testigo electrificado | 0 | 1 |
| Salud del creeper testigo | 20 → 20 HP | 20 → 10 HP |

El control verifica la cancelación de efectos en el servidor. La visibilidad del rayo se comprobó aparte con un Tempestad real en la prueba de mecha. `logs/milestone2-combat/curseforge-combate.log`

## Persistencia

Después de guardar, cerrar el servidor integrado y reabrir el mundo, se volvieron a leer los mismos UUID. Cada lectura coincidió con la anterior al guardado, incluidos los tags, multiplicador de daño, equipo vacío y ausencia de montura.

| Ejemplar | Salud máxima | Velocidad | Resistencia al empuje | Fuse | Potencia efectiva | Multiplicador |
| --- | ---: | ---: | ---: | ---: | ---: | ---: |
| Cazador | 80 | 0,4375 | 0 | 15 ticks | 5 | 2,4× |
| Tempestad electrificado | 100 | 0,3375 | 0,5 | 30 ticks | 10 | 1,5× |

Esta prueba cubrió atributos e identidad de ejemplares en reposo. Queda pendiente la recarga con habilidades temporales en curso. Se retiraron las funciones temporales y se guardó el mundo en creativo con los dos ZIP de juego. `logs/milestone2-combat/curseforge-combate.log` · `logs/milestone2-combat/persistencia.png`
