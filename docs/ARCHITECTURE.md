# Arquitectura de Hardcore Creepers

## Código y datos

Gradle reúne el código Java de `src/main/` y las funciones de `prototype/datapack/data/` en el JAR. Java calcula y persiste la progresión, registra la configuración y aplica el daño original. Las funciones empaquetadas distribuyen las variantes, aplican sus atributos, ejecutan sus habilidades y ofrecen el laboratorio.

Al abrir el mundo, `VariantProfiles` publica las secciones del TOML en el almacenamiento de comandos. Cada cambio de valores incrementa una revisión persistida. La misma función de aplicación sirve para la clasificación inicial y para actualizar una entidad cercana con una revisión anterior. El daño base sigue disponible en `hc5.base` y se aplica una vez en el evento de daño.

## Identificadores que ya pueden estar guardados en mundos

Los mundos guardan el ID del mod `hc5core`, los objetivos `hc4` y las etiquetas `hc4_managed`, `hc4_special`, `hc5_ready`, `hc5_irreversible` y las de cada variante. Conservá los identificadores y los alias de funciones `hc5` al [migrar partidas](DESIGN_SPEC.md#migración-desde-versiones-anteriores).

## Integración con Improved Mobs

`Progression` usa el tiempo del Overworld y guarda el avance en `hc4.sys`. Los datos empaquetados conservan la asignación de variantes, habilidades y laboratorio. `LivingDamageEvent.Pre` aplica el multiplicador de cada creeper administrado. El mixin condicional sobre Improved Mobs 1.16.1 evita un segundo multiplicador para esa misma explosión.

## Laboratorio

Los comandos de spawn, ajuste de dificultad y medición deben ser accesibles solo con los permisos de comandos pertinentes. Preparar una arena o cambiar gamerules debe ser una acción explícita. El mod normal no debe construir el laboratorio al cargar, entregar equipo ni desactivar los spawns.
