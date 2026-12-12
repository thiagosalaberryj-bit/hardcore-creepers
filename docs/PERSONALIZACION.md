# Personalización de Hardcore Creepers

La versión 1.4.0 conserva los ajustes de la 1.3.0 y agrega [tácticas de persecución y escenarios de comparación](IA.md).

En **Ajustes del mundo → Inteligencia artificial**, desactivá **IA por variante** para recuperar la persecución de la 1.3.0. En el archivo del servidor corresponde a `enhancedAI = false` dentro de `[ai]`. Para desactivar solo una variante, entrá en sus **Habilidades** y apagá **Usar táctica propia**. Por ejemplo, usá `variantAI = false` en la sección existente `[demoledor.abilities]`. Ambos ajustes están activos por defecto.

En una partida individual, abrí **Esc → Mods → Hardcore Creepers → Configurar**. En cada sección, **Undo** deshace cambios y **Reset** restaura los valores originales. Volvé con **Aceptar** hasta salir de la configuración para guardar. Los campos decimales usan punto.

## Dónde se guardan los cambios

| Sección | Archivo del perfil | Alcance |
|---|---|---|
| Imagen y sonido locales | `config/hardcore-creepers-client.toml` | Solo tu cliente, también cuando jugás en un servidor. |
| Ajustes del mundo | `config/hardcore-creepers-server.toml` | Predeterminado del perfil para los mundos que no tienen una copia propia. |
| Ajustes de una partida | `saves/<mundo>/serverconfig/hardcore-creepers-server.toml` | Solo ese mundo. En un servidor dedicado usá `<mundo>/serverconfig/`. |

Para aislar los ajustes de una partida, cerrala y copiá el TOML de servidor a su carpeta `serverconfig` antes de editarlo. NeoForge habilita el menú de mundo en una partida individual cargada y sin abrir a LAN. En multijugador el administrador configura el servidor. Cliente y servidor deben tener la misma versión del mod.

## Progresión

La sección `[progression]` controla el modo automático. Los niveles manuales del laboratorio siguen disponibles.

| Campo | Predeterminado | Uso |
|---|---|---|
| `initialDifficulty` | 0 | Progreso inicial entre 0 y 500. Configuralo antes de iniciar el mundo por primera vez. No reinicia partidas existentes. |
| `difficultyCap` | 250 | Tope de las estadísticas entre 0 y 250. |
| `appearanceCap` | 500 | Tope del progreso automático entre 0 y 500. Limita qué tablas de aparición se alcanzan. Bajar el tope conserva el avance acumulado. |
| `progressionRate` | 1.0 | Velocidad entre 0 y 100, con precisión de milésimas. 0 pausa, 0.5 avanza a la mitad y 2 duplica la velocidad. Solo afecta al avance futuro. |

## Variantes y apariciones

Cada una de las diez variantes conserva sus [ocho estadísticas](DESIGN_SPEC.md#configuración-de-variantes). **Aparición natural** (`enabled`) decide si participa en sorteos y conversiones. Desactivarla conserva las entidades existentes y permite invocaciones directas del laboratorio. Si ninguna variante resulta elegible, el creeper queda sin convertir. Si solo queda disponible el Normal, actúa como alternativa aunque su peso original sea cero.

En **Pesos de aparición**, cada multiplicador va de 0 a 100. Se multiplica el peso de la tabla actual por el peso base, el del clima del mundo, el del bioma y el de la dimensión. Se reparte la probabilidad entre los resultados elegibles. Un peso de 2 duplica el peso relativo, sin garantizar un porcentaje fijo. No adelanta el desbloqueo de una variante especial.

### Biomas preferidos y pólvora

Por defecto, solo se asignan variantes en el Overworld. Todas las que ya desbloqueaste pueden salir en cualquier bioma donde haya creepers elegibles. El menú muestra los biomas de cada variante al pasar el cursor por **Biomas preferidos**. Cambiá `preferredBiomeWeight` a 1 para quitar la preferencia.

| Variante | Biomas preferidos | Peso | Pólvora extra |
|---|---|---:|---:|
| Normal | Llanuras, llanuras de girasoles y praderas | 1,25 | 0 |
| Acechador | Taigas, incluidas las nevadas y las de árboles gigantes | 1,75 | 1 |
| Emboscador | Bosques, abedulares, bosques floridos y oscuros | 1,75 | 1 |
| Demoledor | Tierras baldías y cuevas de espeleotemas | 1,5 | 3 |
| Cazador | Selvas, incluidas las de bambú y las dispersas | 1,75 | 3 |
| Kamikaze | Desiertos y sabanas | 1,5 | 3 |
| Fantasma | Oscuridad profunda, cuevas frondosas y arboledas nevadas | 1,75 | 2 |
| Corruptor | Pantanos y manglares | 1,75 | 2 |
| Tempestad | Picos escarpados, helados o rocosos y colinas ventosas | 1,5 | 4 |
| Flashbang | Llanuras nevadas, picos de hielo y laderas nevadas | 1,5 | 0 |

`gunpowderBonus` suma de 0 a 64 unidades a la tirada normal con Saqueo cuando el golpe final se atribuye a un jugador. Requiere `doMobLoot` y se omite en las detonaciones. El Flashbang conserva el botín base por tener solo 1 punto de vida.

Por ejemplo, para dar más peso al Emboscador en el bosque común, reducirlo bajo la lluvia y permitirlo en el Nether con la mitad de peso, editá su sección existente.

```toml
[emboscador.spawning]
spawnWeight = 1.0
clearWeight = 1.0
rainWeight = 0.5
thunderWeight = 1.0
biomeWeights = ["minecraft:forest=2"]
dimensionWeights = ["minecraft:the_nether=0.5"]
```

Las listas usan una regla por fila en el menú, con el formato `namespace:id=peso`. Si repetís una clave se aplica la última. Una regla explícita de bioma reemplaza su afinidad. Las dimensiones sin regla usan 1 para el Overworld y 0 para el resto. Estas reglas clasifican creepers que ya existen. Para que aparezcan en otras dimensiones también debe haber una fuente de creepers. La tormenta eléctrica tiene su propio valor, además de la bonificación original del Tempestad.

## Habilidades

Con **IA por variante** activa, el Cazador necesita verte para detectarte. Si te ocultás, busca tu última posición visible durante 5 segundos. Podés ajustar **Cazador → Habilidades → Segundos de búsqueda** entre 1 y 30 segundos con `searchSeconds` en `[cazador.abilities]`. El Flashbang te detecta y te sigue por distancia aunque haya obstáculos. Ambos usan el alcance de seguimiento de su variante (`followRange`, de base 80 y 128 bloques respectivamente).

El Tempestad inicia las cargas tras 8 ticks de persecución cercana con la IA activa. Ajustá **Segundos entre cargas** en sus habilidades, o `chargeIntervalSeconds` en `[tempestad.abilities]` del servidor. Admite 3, 4 o 5 segundos, con 4 como valor inicial. El salto lateral de 5 bloques se intenta al recibir una carga y no aplica daño al llegar. El modo clásico conserva el ritmo progresivo anterior sin saltos.

El Tempestad puede acumular cinco cargas de velocidad de 0,02 cada una. Tras cinco segundos sin perseguir a un jugador a 20 bloques o menos las pierde. Cada carga nueva causa 1 punto de daño eléctrico base a jugadores visibles a cinco bloques o menos. Los rayos de la mecha y de los anillos siguen siendo visuales y ninguna de estas descargas genera fuego.

- **Todas las variantes** admiten mecha cancelable por la IA (`cancelableFuse`), multiplicador de empuje de la explosión sobre jugadores (`blastKnockback`, de 0 a 5) y exposición mínima para el daño a través de cobertura (`coverPenetration`, de 0 a 1). Encender una mecha a la fuerza sigue siendo irreversible.
- **Emboscador, Cazador, Kamikaze y Fantasma** permiten ajustar el radio en bloques y la recarga de los efectos de proximidad, comprobada cada cinco ticks.
- **Corruptor** permite ajustar el radio, la duración de la nube y los efectos que aplica. **Flashbang** permite ajustar el radio y la duración del cegamiento con pitido. Poner su duración en 0 desactiva ambos.
- Cada efecto de proximidad o de la nube tiene su propio nivel y duración en segundos. Nivel 0 lo desactiva. Nivel 1 equivale al nivel I. Un segundo equivale a 20 ticks a velocidad normal.

Ejemplo para aplicar Veneno III durante nueve segundos, sin ceguera.

```toml
[emboscador.abilities]
abilityRange = 8
cooldownTicks = 185

[emboscador.abilities.poison]
effectLevel = 3
effectSeconds = 9

[emboscador.abilities.blindness]
effectLevel = 0
```

## Imagen y sonido locales

En el TOML de cliente, cada variante tiene controles para la explosión. Los avisos de combate, el pitido, los rayos y la zona persistente siguen siendo independientes.

| Campo | Rango | Uso |
|---|---|---|
| `particleAmount` | 0 a 2 | Densidad de la onda y las estelas. 0 oculta la animación. Se respeta el límite de partículas mínimas. |
| `particleSize` | 0.25 a 3 | Tamaño visual de las partículas. |
| `particleDuration` | 0.25 a 3 | Duración de las partículas de humo y estelas. |
| `particleColor` | `"default"` o RGB | Paleta original o seis dígitos hexadecimales sin numeral. Algunas texturas conservan parte de su tono. |
| `explosionVolume` | 0 a 1 | Multiplicador de volumen de la detonación. 0 la silencia. |

Los multiplicadores predeterminados valen 1. Para probar una calavera verde, usá `particleColor = "49FF70"` en `[corruptor]` del archivo de cliente. Volvé a `"default"` para restaurar el violeta.
