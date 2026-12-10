# Auditoría estática del prototipo V5.1

Fecha: 9 de diciembre de 2026.

Esta auditoría describe los archivos originales. La compilación y la segunda inspección del prototipo se documentan en el [registro del hito 1](MILESTONE_1.md).

## Estado y alcance

Se inspeccionaron los archivos de `Hardcore_Creepers_Core_V5.1_fuente.zip`, el datapack `Hardcore_Creepers_V5.1.zip`, la configuración y el datapack complementario recuperados de `Hardcore_Creepers_V5_Laboratorio.zip`, y los metadatos/configuración incluidos en `improvedmobs-1.21.1-1.16.1-neoforge.jar`. **No se compiló el Core, no se inició Minecraft y no se verificó su comportamiento en un servidor.** La experiencia anterior del usuario con el datapack no certifica el funcionamiento del Core Java.

Las rutas siguientes corresponden al repositorio de entrega: código Java y Gradle en la raíz; datapack heredado en `prototype/datapack/`. El JAR de Improved Mobs se usó como evidencia local de compatibilidad y no debe incorporarse al repositorio como código propio.

Severidades: **P0** impide considerar el prototipo una base reproducible o hace fallar una función central con los archivos disponibles; **P1** puede incumplir el diseño, modificar entidades inesperadas o alterar sustancialmente el juego; **P2** necesita aclaración o validación antes de distribuir. “Confirmado” significa visible en los archivos; no significa probado dentro del juego.

## Hallazgos prioritarios

| Prioridad | Estado | Hallazgo |
| --- | --- | --- |
| P0 | Confirmado | No hay Gradle Wrapper ni evidencia de una compilación del Core. |
| P1 | Confirmado | La sonda depende de una fórmula del datapack complementario V5 recuperado. Con los defaults del JAR de Improved Mobs lee mal o detiene la conversión. |
| P1 | Confirmado | El Core no empaqueta el datapack ni declara Improved Mobs; los multiplicadores y la lectura automática sí dependen de ese mod. |
| P1 | Confirmado | Los normales ya clasificados no se convierten al alcanzar dificultad 40; su multiplicador 1,5× tampoco se establece explícitamente. |
| P1 | Confirmado | Tempestad no aumenta su velocidad al recibir rayos. Los rayos actuales son deliberadamente cosméticos. |
| P1 | Pendiente de ejecución | Hay que validar mappings, aplicación de mixins, sincronización y orden real del daño con Improved Mobs. |
| P1 | Confirmado | La limpieza de equipo alcanza todos los creepers cercanos, incluidos los no administrados por Hardcore Creepers. |
| P1 | Confirmado | El laboratorio cambia reglas, dificultad, atributos y equipo; finalizarlo no restaura todo el estado anterior. |
| P2 | Confirmado | `#core=1` indica que corre un listener, no que las funciones del Core hayan superado una prueba. |

## 1. Compilación, arranque y dependencias

### Construcción reproducible

`build.gradle` fija ModDevGradle `2.0.150`, NeoForge `21.1.265`, Java 21 y versión propia `5.1.0-alpha`. `compilar.ps1` descarga Gradle `9.2.1`, compara el ZIP con el checksum descargado y ejecuta `build`. **No existen** `gradlew`, `gradlew.bat`, `gradle/wrapper/gradle-wrapper.properties` ni el JAR del wrapper en el ZIP original.

El script comprueba la presencia de `java` y `javac`, pero no confirma qué versión ejecutan. El checksum se obtiene durante la descarga; no está fijado en el repositorio. Tampoco se vuelve a comprobar una distribución ya existente en la caché. Esto no demuestra un fallo de compilación, pero impide afirmar que la compilación sea reproducible y validada.

Primera acción: comprobar la combinación real de Java/Gradle/ModDevGradle/NeoForge, añadir un wrapper con checksum fijo y ejecutar una compilación limpia. Conservar el error exacto si falla; no corregir versiones a ciegas. En el entorno de esta auditoría había Java, pero no `javac`, `javap` ni Gradle en el PATH; no se descargó un toolchain alternativo.

### Contrato de instalación incompleto

`src/main/resources/META-INF/neoforge.mods.toml` declara únicamente Minecraft `[1.21.1]` y NeoForge `[21.1.265,21.2)`, ambos con `side="BOTH"`. No declara Improved Mobs. Los recursos del Core contienen el TOML y `hc5core.mixins.json`, pero no el datapack.

El prototipo requería instalar el JAR y el datapack por separado. La [arquitectura del mod actual](ARCHITECTURE.md) documenta su integración y las dependencias.

El JAR de Improved Mobs inspeccionado declara NeoForge `[21.1.233,)` y **TenshiLib `[1.21.1-2.3.0,)`** como dependencias requeridas. La matriz de pruebas debe incluir TenshiLib. El metadato `license="MIT"` del Core no sustituye un archivo de licencia; el archivo original no trae uno. El JAR de Improved Mobs declara `All rights reserved`: no presentarlo como código del proyecto ni incorporarlo al paquete de fuentes propio.

### Mixins: compilación y ejecución son verificaciones distintas

`src/main/resources/hc5core.mixins.json` tiene `required: true` y `defaultRequire: 1`. Hay inyecciones en `ExplosionDamageCalculator.getEntityDamageAmount`, `Creeper.tick`, `Creeper.explodeCreeper` y `LightningBolt.tick`, además del shadow `Creeper.swell`.

Las firmas y los métodos usados —incluidos `Explosion.radius()`, `Explosion.center()` y `EntityType.LIGHTNING_BOLT.create(level)`— deben verificarse contra los mappings exactos de Minecraft 1.21.1. Esta auditoría **no demuestra que estén mal ni que compilen**. Tras compilar, iniciar cliente y servidor dedicado y revisar los logs de aplicación de mixins. Un JAR generado por Gradle no acredita por sí solo que las inyecciones se apliquen al arrancar.

## 2. Dificultad: dependencia oculta y lectura obsoleta

Evidencia: `prototype/datapack/data/hc4/function/scan/{natural,probe,probe_init,probe_read}.mcfunction`, `tick/second.mcfunction` y `load.mcfunction`.

La lectura automática no consulta una API de dificultad. Crea un creeper temporal dos bloques debajo del candidato, lee `IMFlags.Attributes.EXPLOSION_DAMAGE_MULTIPLIER` multiplicado por 500000 y acepta solo valores entre 500000 y 750001. Después calcula aproximadamente `(multiplicador - 1) × 500` y limita la dificultad a **25–250**. Marca la sonda, desactiva su IA, le asigna loot vacío, la teletransporta a Y=-1000 y la mata.

Esto supone una expresión de daño equivalente a `1 + difficulty / 500`. Sin embargo, el archivo `data/improvedmobs/improvedmobs/config/attributes.json` incluido en el JAR inspeccionado contiene:

```text
1 + min(difficulty * 2 / 250, 2)
```

Con esa configuración, una dificultad real de 25 produce aproximadamente **100** en la sonda. Por encima de aproximadamente 62,5, la lectura supera el rango aceptado y se considera inválida. `scan/natural` exige una lectura válida para convertir candidatos. **El datapack V5.1 por sí solo no incluye esa corrección.**

La dependencia se recuperó dentro del ZIP del laboratorio V5. En `prototype/improvedmobs-base/data/hardcore_im/improvedmobs/entity_configs/creeper.json`, la expresión `1 + min(difficulty * 0.5 / 250, 0.5)` sí coincide con la sonda entre 0 y 250. Tiene `replace_config: true`. Debe estar cargada efectivamente y no ser sustituida por otra configuración: conservar el archivo no demuestra que gane la prioridad de carga en el mundo del usuario. La fórmula general de `prototype/improvedmobs-base/data/improvedmobs/improvedmobs/config/attributes.json` es distinta; el override específico de creeper es el dato relevante.

`prototype/config/improvedmobs/common.toml` configura GLOBAL, incremento `min(difficulty + 0.045, 250)`, tiempo saltado al dormir incluido y temporizador AFK 0. Según el intervalo documentado en ese mismo archivo, el incremento equivale a 0,45 por día y tarda 500 días en pasar de 25 a 250. **500 días no son dificultad 500.** Verificar por separado el requisito posterior que menciona dificultad 500; no extender automáticamente la curva heredada.

La lectura se intenta cuando existe un creeper nuevo elegible. Si no aparecen candidatos, `#d` puede conservar una muestra antigua mientras `v5/scale_loaded` sigue utilizándola. El indicador “lectura válida” tampoco expresa la antigüedad de la muestra. Antes de usar dificultad para progresión continua, sustituir o formalizar esta integración y establecer una única fuente de verdad.

La sonda es una entidad real: los eventos de aparición de otros mods pueden ejecutarse antes de que la función la marque y elimine. No se verificó en ejecución si genera efectos secundarios, excepciones o trabajo costoso. Además, la implementación actual no cubre valores de dificultad superiores a 250, aunque el historial contiene una petición que menciona dificultad 500 y debe aclararse antes de modificar la curva. No equiparar automáticamente días con dificultad.

## 3. Daño y variantes

### Lo que modifica el Core

`src/main/java/ar/hardcorecreepers/core/mixin/ExplosionDamageMixin.java`, método `hc5$floor`, modifica el valor retornado por el cálculo de daño de la explosión original. Solo actúa si la víctima es un jugador y el creeper tiene `hc5_ready` y `hc4_special`. **No contiene una segunda llamada de daño.** Esa es una buena propiedad visible en el código, pero no demuestra ausencia de daños duplicados dentro de una instalación completa.

Impone mínimos de exposición según variante: 0,25 Acechador; 0,40 Emboscador; 0,80 Demoledor; 0,50 Cazador; 0,65 Kamikaze; 0,90 Fantasma; 0,50 Corruptor; 0,80 Tempestad. Conserva el daño original si es mayor. El mínimo depende de distancia y radio, pero no del bloqueo por paredes. Puede producir daño importante detrás de cobertura; comprobar que sea el comportamiento deseado. No elimina la caída por distancia ni garantiza un número concreto de corazones después de armadura, encantamientos y otros mods.

El comentario que dice que Improved Mobs aplica después su multiplicador es una intención, **no una verificación del orden real de eventos**. Hay que rastrear el pipeline con el JAR exacto, registrar daño original/final y comprobar una sola aplicación de multiplicadores. Otros mods que sustituyan el calculador de explosión también necesitan prueba.

### Normal y escalado opcional

`prototype/datapack/data/hc4/function/variant/normal.mcfunction` fija `Fuse:30s`, `ExplosionRadius:3b`, equipo vacío y etiquetas, pero **no asigna el multiplicador de daño 1,5×** confirmado por el usuario. Tampoco entra en `v5/scale_loaded`, que selecciona solo `hc4_special`. En la implementación actual puede conservar el multiplicador que Improved Mobs le hubiera asignado. Con el override complementario recuperado, la fórmula da 1,05× a dificultad 25 y llega a 1,5× solo en 250.

`v5/scale_entity` calcula el multiplicador deseado a partir de `hc5.base` y `#factor`; `v5/scale_write` lo escribe dentro de `IMFlags.Attributes`. Confirmar que esa modificación NBT actualiza el estado efectivo del mod de inmediato, persiste al guardar y no vuelve a ser sobrescrita. El interruptor de escalado adicional empieza apagado y modifica solo ese multiplicador de los especiales. No controla por sí solo las reglas de daño independientes de otros mods.

### Normales existentes y diferencias de balance

`variant/normal` añade `hc4_managed`. `scan/natural` excluye esa etiqueta. Por eso, aunque `prob/segment1` permita 0% de normales desde dificultad 40, **los normales ya administrados permanecen normales**. Acordar e implementar una migración si “no haya más normales” incluye también los existentes.

El prototipo usa `ExplosionRadius:12b` para Demoledor; es diferente del valor 9 confirmado en una fase anterior. Tempestad usa `ExplosionRadius:5b` y `powered:1b`, expresando su potencia mediante un creeper cargado. La revisión del diseño recogida en DESIGN_SPEC.md conserva Demoledor 12 y Tempestad efectiva 10; no restaurar una tabla antigua durante el arreglo de build.

`v5/hunter_migrate` deja la resistencia base al empuje del Cazador en cero y añade una etiqueta para no repetir. No elimina todos los posibles modificadores añadidos por terceros. Comprobar el atributo final, no solo su base.

## 4. Rayos, mecha y sonido

### Tempestad actual

En `CreeperMixin`, `hc5$tick` produce ráfagas de cinco rayos detrás de Tempestad mientras se mueve y persigue a un jugador situado a un máximo de 20 bloques. La recarga es de 80 ticks; cada rayo de la ráfaga está separado por cuatro ticks debido al contador con postdecremento. Durante la mecha se programan rayos en los umbrales 0, 6, 12, 18 y 24 de `swell`. `hc51$finalBurst` crea cinco al explotar.

`hc51$visualBolt` crea entidades vanilla de rayo, activa `setVisualOnly(true)` y añade `hc5_cosmetic_bolt`. `LightningMixin.hc5$onlyVisual` cancela su tick de servidor y las elimina a los ocho ticks. Se busca conservar la representación del rayo sin daño, fuego o interacciones normales.

**No hay contador de sobrecarga, aumento acumulativo de velocidad ni tratamiento de impactos de rayo sobre Tempestad.** La petición del usuario de acelerarlo con cada rayo sigue pendiente. El efecto visual actual no puede presentarse como esa mecánica ya implementada. Definir qué rayos cuentan y el tope antes de codificarla; las cantidades sugeridas en chats no son necesariamente valores aprobados.

Validar en servidor dedicado que los rayos se vean, no carguen creepers vecinos ni activen fuego, pararrayos o cobre, y que los eventos de otros mods al crear entidades no introduzcan efectos adicionales. El tick cancelado no puede evitar por sí solo cualquier reacción de terceros al evento de aparición.

### Cancelación y sincronización

El Core llama `ignite()` a creepers `hc5_irreversible` una vez que `getSwellDir()>0`. El fallback del datapack usa proximidad a tres bloques del objetivo y no comprueba la misma condición de IA ni línea de visión (`v5/target_close` y `v5/fallback_ignite`). Por tanto, ambas rutas no son semánticamente equivalentes.

Tempestad no recibe la etiqueta irreversible. Su contador `hc5$nextFlash` se reinicia cuando deja de cargar; reactivar una mecha parcialmente descendida puede repetir sonidos/rayos. Los contadores Java de rayos no se guardan en NBT. Verificar cancelar/reactivar y descargar/recargar el chunk.

Los creepers de laboratorio con `hc4_blast` se excluyen del Core de mecha y rayos. Una prueba de explosión controlada **no prueba** la persecución, advertencias ni ráfaga final de la variante completa.

### Sonidos

El sonido activo del Cazador es `minecraft:entity.zoglin.angry` (`skill/cazador_burst`); Fantasma usa `minecraft:entity.vex.ambient`; Demoledor combina rugido y latido. El Core reproduce explícitamente tridente y trueno por cada rayo. Revisar en ejecución si el sonido propio de las entidades de rayo se suma al sonido explícito. No se cotejó el registro completo de sonidos del cliente 1.21.1 en esta auditoría: el texto de un identificador en una función no certifica que produzca audio.

El latido del Demoledor está implementado por jugador en supervivencia, cada 40/30/20/10 ticks según las bandas de distancia 20/15/10/6 bloques; se recalcula cada cinco ticks. El aura no comprueba paredes. El efecto de lentitud dura un segundo, por lo que su salida/cambio de nivel puede no ser instantáneo.

## 5. Equipo, alcance y carga de trabajo

`prototype/datapack/data/hc4/function/scan/gear.mcfunction` selecciona **todos** los creepers vivos a 128 bloques de cada jugador, salvo sondas. No exige `hc4_managed`. `gear/check` puede borrar equipo, impedir recogida y desmontarlos aunque sean creepers nombrados o controlados por otros sistemas. La política del usuario abarca a todos los creepers; documentar ese alcance global y verificar su interacción con creepers nombrados o de otros mods, sin reducirlo silenciosamente.

La limpieza ocurre cada segundo cuando la conversión natural está activada o el laboratorio está activo. Puede haber un intervalo entre la aparición y la limpieza; borrar objetos periódicamente no garantiza que otro mod nunca llegue a usarlos. La configuración complementaria recuperada sí excluye al creeper de `ARMOR`, `HELDITEMS`, `USEITEM` y otras funciones de Improved Mobs mediante `features."Entity Configs"`. Esta es una segunda defensa, que debe verificarse efectiva en los logs y en el mundo. Las variantes solo eliminan ciertos modificadores de atributo con ID `improvedmobs:attribute_modifiers`; no todo modificador posible de terceros.

Los archivos `prototype/config/improvedmobs/` y `prototype/improvedmobs-base/` contienen ajustes para muchos otros mobs, jefes y namespaces de mods. No copiarlos automáticamente sobre la configuración actual del usuario: comparar y aplicar solo lo necesario. `equipment.json` conserva objetos de otros mods y entradas como `minecraft:copper_sword`; comprobar la disponibilidad real de sus IDs en la instalación objetivo antes de reutilizarlo. No se verificó aquí el registro completo de objetos ni el comportamiento del cargador ante entradas ausentes.

Cronograma observado:

| Frecuencia | Trabajo |
| --- | --- |
| Cada tick | Fallback si `#core` no vale 1; listener Java; mixins de entidades cargadas. |
| Cada 5 ticks | Habilidades, detección de nubes, aura del Demoledor y mediciones. |
| Cada 20 ticks | Conversión natural, posible sonda, equipo, escalado y migración de Cazador. |

Hay recorridos centrados en cada jugador. Las habilidades usan marcas para reducir duplicados; no todos los recorridos tienen esa deduplicación. Medir con varios jugadores y grupos numerosos antes de afirmar que rinde bien. Las funciones del datapack limitadas a jugadores cercanos no avanzan necesariamente igual que la lógica Java en chunks cargados por otros medios.

`Core.tick` escribe `#core=1` cada tick y `load` lo reinicia a cero. No comprueba los tres mixins ni la versión del datapack. `hc4:estado` debería distinguir presencia, versión y resultado de pruebas de integración.

## 6. Laboratorio y criterio de cierre

`lab/preparar` cambia dificultad, gamerules y dificultad de Improved Mobs; `lab/internal/build_here` coloca bloques; `lab/internal/kit` modifica vida base y reemplaza armadura. `lab/finalizar` advierte que no restaura las gamerules. **Usar un mundo nuevo y descartable**, no la partida de supervivencia del usuario. La limpieza de entidades no deshace los cambios del mundo ni el equipo.

La medición registra salud y estadística de daño, por lo que pueden interferir otros impactos. Las [pruebas del laboratorio](TESTING.md) registran los controles de explosión, habilidades, armadura, cobertura, rayos e integración con otros mods.
