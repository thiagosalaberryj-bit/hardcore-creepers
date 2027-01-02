# Arquitectura de Hardcore Creepers

El servidor decide qué aparece, a quién afecta y qué se conserva. El cliente muestra datos autorizados y aplica sus preferencias locales. El libro y la wiki tienen ciclos distintos de actualización.

```mermaid
flowchart TD
    Config[TOML y perfil del mundo] --> Profiles[VariantProfiles]
    Clock[Tiempo del Overworld] --> Progression
    Progression --> Profiles
    Progression --> WorldEvents
    Profiles --> Storage[hc4:variant_profiles]
    Profiles --> Roll[Distribución local]
    Roll --> Functions[Funciones hc4 y hc5]
    Storage --> Functions
    Functions --> Entities[Etiquetas, atributos y mecha]
    Entities --> AI[Metas de IA y mixins]
    AI --> Damage[Explosión y daño en servidor]
    Damage --> Book[Bestiario y objetivos]
    WorldEvents --> Book
    Book --> Client[Datos del jugador y pantalla]
    Book --> Rewards[Inventario, experiencia y trofeos]
```

El generador de la wiki lee fuentes Java y datos en tiempo de compilación. Ante cambios de nombres o de formato revisá `wiki/build.mjs` y `wiki/src/stats.js`. Las fórmulas mostradas en el navegador requieren comparación con el juego.

## Coste de cada tick

- `Core.tick` comprueba el marcador, actualiza el reloj y delega al calendario. `syncProfiles` reutiliza la revisión mientras no cambien los puntos, el ajuste de daño o la configuración.
- `hc4:tick` reserva la ruta de respaldo para la ausencia de la autoridad Java. Cada cinco ticks activa escaneos por jugador, cada veinte comprueba clasificación, equipo y revisión. Las marcas de época evitan repetir habilidades sobre un mismo individuo.
- `CreeperMixin` conecta mecha, explosión y avisos con las clases de variante. En `CreeperTactics`, el desvío del Normal usa solo el primer vecino válido del recorrido del motor. `ScentTargetGoal` busca cada 20 ticks y conserva la primera coincidencia en caso de empate. Solo entre 100 y 128 bloques necesita saber si Niebla amplía el alcance para admitir al objetivo.
- El coste inicial de `CloudSpread` se paga una vez por nube. El frente se actualiza durante 14 ticks. Después se revisa olor cada cinco y se aplican pulsos cada veinte. Compartir la grilla entre explosiones cambiaría el resultado cuando cambia el terreno.

Para evaluar componentes fuera de este mod consultá [reutilización](REUSE.md). El [protocolo de medición](BENCHMARKS.md) separa los escenarios de IA, explosiones y gas.

## Código y datos

Gradle reúne el código Java de `src/main/` y las funciones de `src/main/resources/data/` en el JAR. Java calcula y persiste la progresión, registra la configuración y aplica el daño original. Las funciones empaquetadas distribuyen las variantes, aplican sus atributos, ejecutan sus habilidades y mantienen los accesos administrativos anteriores. La tarea `biomasLocal` incorpora el código y las funciones de `src/testingTools/` en un paquete privado fuera de `build/libs/`. El ciclo de medición y el registro de IA se cargan solo en esa edición.

Al abrir el mundo, `VariantProfiles` publica las secciones del TOML en el almacenamiento de comandos. Cada cambio de valores incrementa una revisión persistida. La misma función de aplicación sirve para la clasificación inicial y para actualizar una entidad cercana con una revisión anterior. El daño base sigue disponible en `hc5.base` y se aplica una vez en el evento de daño.

## Identificadores que ya pueden estar guardados en mundos

Los mundos guardan el ID del mod `hc5core`, los objetivos `hc4` y las etiquetas `hc4_managed`, `hc4_special`, `hc5_ready`, `hc5_irreversible` y las de cada variante. Conservá los identificadores y los alias de funciones `hc5` al [migrar partidas](DESIGN_SPEC.md#migración-desde-versiones-anteriores).

## Integración con Improved Mobs

`Progression` usa el tiempo del Overworld y guarda el avance en `hc4.sys`. Los datos empaquetados conservan la asignación de variantes, habilidades y laboratorio. `LivingDamageEvent.Pre` aplica el multiplicador de cada creeper administrado. El mixin condicional sobre Improved Mobs 1.16.1 evita un segundo multiplicador para esa misma explosión.

## Laboratorio

Los comandos de spawn, ajuste de dificultad y medición deben ser accesibles solo con los permisos de comandos pertinentes. Preparar una arena o cambiar gamerules debe ser una acción explícita. El mod normal no debe construir el laboratorio al cargar, entregar equipo ni desactivar los spawns.

## Fenómenos y progreso personal

`WorldEvents` guarda el calendario del mundo normal en `data/hc5core_events.dat`. `EventActivity` mide el tiempo activo, los viajes, la permanencia en biomas y la cercanía a la cama. `EventCalendar` gestiona los avisos, la participación, los tiempos y las victorias. Los ajustes de `EventSettings` se aplican junto con las variantes disponibles.

`EventBook` valida los usos gratuitos, el inventario y los precios en el servidor. `EventGoal` conecta el historial con las fichas y avances. `Chronicler` fija la colección y fechas del certificado al completar el logro 57. Al migrar, mantené los identificadores propios de cada fenómeno y logro, incluido el hueco del 51.

`BlastCurves` calcula el daño directo según día y distancia en Vanilla, Avanzado y Hardcore. `GlobalCombat` gestiona los ajustes de los encuentros globales. Consultá la [configuración de fenómenos](PERSONALIZACION.md#configuración-de-fenómenos) y el [catálogo de premios](LOGROS_Y_RECOMPENSAS.md).
