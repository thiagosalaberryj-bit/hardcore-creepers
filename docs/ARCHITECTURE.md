# Arquitectura de Hardcore Creepers

## Reparto de 1.0.0

Gradle reúne el código Java de `src/main/` y las funciones de `prototype/datapack/data/` en el JAR. Java calcula y persiste la progresión, registra la configuración y aplica el daño original. Las funciones empaquetadas distribuyen las variantes, aplican sus atributos, ejecutan sus habilidades y ofrecen el laboratorio.

Al abrir el mundo, `VariantProfiles` publica las secciones del TOML en el almacenamiento de comandos. Cada cambio de valores incrementa una revisión persistida. La misma función de aplicación sirve para la clasificación inicial y para actualizar una entidad cercana con una revisión anterior. El daño base sigue disponible en `hc5.base` y se aplica una vez en el evento de daño.

## Reparto histórico de V5.1

| Pieza | Responsabilidad visible en el código | Limitación |
|---|---|---|
| Datapack V5.1 | Clasificación de creepers, atributos, probabilidades, habilidades, sonidos, efectos, XP, escalado opcional, comandos de laboratorio. | Es una instalación separada. Algunas tareas se ejecutan mediante búsquedas periódicas de entidades. |
| Datapack base de Improved Mobs | Modifica atributos/configuraciones del mod, incluyendo el override de creeper usado por la sonda. | Abarca otros mobs y depende de prioridad de recursos. |
| Configuración histórica de Improved Mobs | Progresión GLOBAL, AFK, sueño, equipo, monturas y exclusiones de creepers. | No debe convertirse en un reemplazo automático de la configuración de cada modpack. |
| Core Java V5.1 | Exposición mínima en explosión original, ignición irreversible por estado de IA y entidades de rayos visuales. | No compilado/ejecutado en esta entrega; interfaces y Mixins pendientes de comprobar. |
| Improved Mobs y TenshiLib | Dificultad y modificación de atributos/daño; integración externa. | Dependencias de terceros que no se incluyen en el paquete de fuentes. |

El Core no se comporta por sí solo como el producto completo. La ausencia de una dependencia obligatoria de Improved Mobs en su metadata no demuestra que el sistema sea independiente de Improved Mobs.

## Identificadores que ya pueden estar guardados en mundos

Mod ID `hc5core`; funciones y scoreboards `hc4`; aliases de funciones `hc5`; tags como `hc4_managed`, `hc4_special`, `hc5_ready`, `hc5_irreversible` y los de cada variante. Conservarlos durante el primer hito. Cambiar el nombre del repositorio no exige cambiar estos IDs.

## Auditoría de V5.1

1. **Build:** Wrapper oficial y compilación verificados en el [hito 1](MILESTONE_1.md).
2. **Fuente de dificultad:** el prototipo infiere dificultad desde un creeper temporal. La fórmula del override recuperado coincide; la predeterminada del mod no. La muestra también puede quedar antigua.
3. **Autoridad del daño:** Improved Mobs almacena/aplica multiplicadores y el Core modifica un cálculo de daño. Se necesita conocer el orden real y verificar una sola aplicación.
4. **Estado de habilidades:** parte del estado vive en scoreboards/NBT y parte en campos Java. Guardado/carga y cambio entre fallback/Core requieren pruebas.
5. **Presencia del Core:** `#core=1` comunica presencia, sin versión ni verificación de las inyecciones.
6. **Capa de pruebas:** comandos del laboratorio alteran gamerules, inventario, vida y bloques; deben permanecer explícitos y aislados.

## Dirección propuesta después de validar la base

La meta es distribuir un único JAR. Eso admite recursos de datos dentro del mod y código Java para comportamiento; no obliga a reescribir cada función al mismo tiempo. Evaluar cada sistema según claridad, eventos disponibles, costo y compatibilidad.

Una estructura futura razonable separa definición de variantes, asignación, dificultad, cálculo de daño, habilidades, persistencia, integración externa y comandos de prueba. No crear clases vacías o un framework antes de necesitarlos. `design/profiles.json` sirve para contrastar valores; una configuración de runtime requerirá validación y carga explícitas.

Al migrar un sistema, desactivar su ejecución anterior para no convertir dos veces, aplicar dos golpes o reproducir varias veces una advertencia. Probar instalaciones nuevas y actualización desde V5.1. No retirar aliases/IDs persistidos sin migración.

### Integración con Improved Mobs

Desde V5.4, `Progression` usa el tiempo del Overworld y guarda el avance en `hc4.sys`. Los datos empaquetados conservan la asignación de variantes, habilidades y laboratorio. `LivingDamageEvent.Pre` aplica el multiplicador de cada creeper administrado. El mixin condicional sobre Improved Mobs 1.16.1 evita un segundo multiplicador para esa misma explosión. [Pruebas y migración](MILESTONE_4.md)

La dificultad propia funciona también con Improved Mobs instalado. La lectura exclusiva de su dificultad sería otra modalidad y sigue fuera de V5.4.

Las exclusiones de equipo/uso/monturas deben impedir la asignación al creeper, además de evaluar una limpieza correctiva si otro mod modifica su equipo. La política del usuario abarca a todos los creepers; comprobar sus consecuencias en mobs nombrados y de terceros. Conservar el comportamiento de otros tipos de mobs.

### Integración de laboratorio

Los comandos de spawn, ajuste de dificultad y medición deben ser accesibles solo con los permisos de comandos pertinentes. Preparar una arena o cambiar gamerules debe ser una acción explícita. El mod normal no debe construir el laboratorio al cargar, entregar equipo ni desactivar los spawns.

## Evidencia

Este documento resume los archivos preservados en `archive/` y la inspección detallada en `PROTOTYPE_AUDIT.md`. Es una propuesta de organización del trabajo, no una afirmación de que esa arquitectura futura ya esté implementada.
