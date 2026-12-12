# Diseño de Hardcore Creepers

Reglas vigentes de las variantes, progresión y configuración. Las referencias al prototipo identifican el origen de mecánicas y pruebas.

## 1. Alcance

El mod agrega nueve variantes especiales de creeper y progresión por mundo para jugadores experimentados que buscan más dificultad. Consultá el [registro de decisiones](DECISIONS.md) para cuestiones abiertas y la [guía de pruebas](TESTING.md) para resultados comprobables.

## 2. Identidad, plataforma y contexto de equilibrio

| Elemento | Estado o elección |
|---|---|
| Nombre de trabajo | Hardcore Creepers |
| Carpeta y repositorio sugeridos | `hardcore-creepers` |
| Publicación del nombre | Disponibilidad no comprobada |
| Minecraft | Java Edition 1.21.1 |
| Loader | NeoForge 21.1.265 |
| JDK de desarrollo | 21 |
| Distribución | Un JAR con código Java y datos de las variantes |
| Complemento recomendado y opcional | Improved Mobs 1.16.1 para 1.21.1 NeoForge |
| Balance | Explosiones ajustables por mundo |

Los nombres `hc4`, `hc5`, `hc5core`, las etiquetas de variantes, los scoreboards y los comandos heredados forman parte del estado que se conserva en la migración.

## 3. Reglas globales de diseño

- Nueve variantes especiales, además del creeper normal durante la etapa inicial.
- Ningún creeper, normal ni especial, debe recibir ni usar armas, armaduras, escudos, ender pearls, otros objetos o monturas por los sistemas de equipamiento.
- Los demás enemigos conservan las funcionalidades de Improved Mobs configuradas para el modpack.
- El daño configurable puede ser letal. No se fuerza un límite en función de la vida del jugador.
- Las defensas normales siguen teniendo valor. No implementar muerte instantánea programada ni daño que ignore indiscriminadamente armadura, encantamientos y escudos.
- Cada variante debe tener una identidad reconocible por tamaño, nombre, partículas, contorno y/o sonido. No todas necesitan un sonido nuevo.
- Las habilidades tienen propósito propio; no elevar todas las estadísticas de todas las variantes.
- La aparición reemplaza o clasifica creepers elegibles; no añade más creepers de combate al mundo.
- No superponer por accidente modificadores de Hardcore Creepers con los correspondientes de Improved Mobs.
- Separar pruebas de daño, pruebas de habilidades y pruebas de distribución para poder interpretar los resultados.
- Evitar tareas repetitivas innecesarias cada tick y arquitecturas excesivas. Migrar a Java las partes que lo necesiten de manera incremental.

## 4. Atributos físicos vigentes

La vida se expresa en corazones; en código, 1 corazón corresponde a 2 HP. La velocidad es el valor base del atributo, no bloques por segundo. El porcentaje usa 0,25 como referencia vanilla.

| Variante | Corazones | HP | Velocidad base | Velocidad relativa | Seguimiento | Tamaño | Resistencia al empuje |
|---|---:|---:|---:|---:|---:|---:|---:|
| Normal | 10, antes del escalado heredado | 20, antes del escalado | 0,25, antes del escalado | 100% base | 16 bloques | 1x | 0% base |
| Acechador | 15 | 30 | 0,5 | 200% | 96 bloques | 0,65x | 60% |
| Emboscador | 20 | 40 | 0,375 | 150% | 40 bloques | 0,85x | 0% |
| Demoledor | 60 | 120 | 0,3 | 120% | 128 bloques | 1,8x | 95% |
| Cazador | 40 | 80 | 0,4375 | 175% | 80 bloques | 1,2x | 0% |
| Kamikaze | 30 | 60 | 0,5 | 200% | 64 bloques | 1,1x | 50% |
| Fantasma | 12 | 24 | 0,4 | 160% | 48 bloques | 0,55x | 0% |
| Corruptor | 35 | 70 | 0,325 | 130% | 32 bloques | 1,3x | 25% |
| Tempestad | 50 | 100 | 0,3375 | 135% | 48 bloques | 1,5x | 50% |
| Flashbang | 0,5 | 1 | 0,75 | 300% | 128 bloques | 1x | 0% |

El Normal usa 1,5× de daño explosivo. Desde V5.4 conserva la curva heredada de vida y velocidad mediante modificadores propios al clasificarlo. A dificultad 25 empieza con 20,4 puntos de vida máxima y velocidad 0,26.

El usuario pidió explícitamente Cazador con empuje 0%, Acechador 60%, Kamikaze 50%, Tempestad 50% y seguimiento del Demoledor a 128 bloques. El valor 95% del Demoledor fue la cuantificación propuesta por el asistente al pedido de aumentar su resistencia, aceptada después en conjunto.

**Seguimiento no es detección garantizada.** Un `follow_range` de 128 no obliga por sí solo a la IA a localizar y alcanzar un jugador a 128 bloques. Hay que verificar objetivos, línea de visión, navegación, distancia de simulación y chunks cargados.

## 5. Potencia, multiplicadores y fuse

| Variante | Potencia efectiva | Multiplicador base | Fuse | Segundos a 20 TPS | Puede cancelar al alejarse |
|---|---:|---:|---:|---:|---|
| Normal | 3 | 1,5x | 30 ticks | 1,5 | No |
| Acechador | 4 | 1,8x | 40 ticks | 2 | No |
| Emboscador | 4 | 2,3x | 20 ticks | 1 | Sí |
| Demoledor | 12 | 4,5x | 60 ticks | 3 | No |
| Cazador | 5 | 2,4x | 15 ticks | 0,75 | Sí |
| Kamikaze | 6 | 1,7x | 10 ticks | 0,5 | No |
| Fantasma | 3 | 5x | 5 ticks | 0,25 | Sí |
| Corruptor | 5 | 2,3x | 40 ticks | 2 | No |
| Tempestad | 10 | 1,5x | 80 ticks | 4 | Sí |
| Flashbang | 1 | 0,25x | 5 ticks | 0,25 | Sí |

Los multiplicadores fueron elegidos expresamente por el usuario. La potencia del Demoledor pasó después de 9 a 12 en la revisión aceptada. No restaurar la potencia 9 por copiar una tabla antigua.

Tempestad usa `ExplosionRadius:5b` y `powered:1b`: su potencia efectiva es 10. No fijar 10 y volver a duplicarla por estar electrificado. El datapack mantiene a las demás variantes sin electrificar para conservar sus potencias; la conducta frente a rayos de otros mods debe verificarse.

### Detonación irreversible

Los creepers de mecha mayor a un segundo se comprometen con la explosión al activarla. Kamikaze también conserva esta propiedad pese a su mecha corta. Tempestad puede cancelar la detonación durante sus 80 ticks de carga predeterminados.

Una vez comprometido, alejarse no cancela la cuenta regresiva; matar al creeper antes de terminarla sí debe impedir la explosión. La distancia todavía reduce el daño recibido.

El fallback del datapack consulta el objetivo de IA a menos de 3 bloques y escribe `ignited`; no conoce de forma exacta el estado del fuse o la línea de visión. El Core intenta utilizar el estado real de la IA. No anunciar equivalencia entre ambos comportamientos sin una prueba.

### Alcance y destrucción

El Acechador conserva la explosión de potencia 4 para el daño a entidades. Solo puede romper bloques cuyo centro esté a 2,5 bloques o menos del punto de detonación. Flashbang conserva todos los bloques.

Minecraft puede generar una nube de poción cuando detona un creeper con efectos activos. En los creepers administrados, esa nube deja de mostrar los remolinos vanilla. El polvo morado del Corruptor se genera por separado y sigue marcando su área.

Como referencia teórica del cálculo vanilla, el alcance de daño a entidades se relaciona con el doble de la potencia efectiva. Para Demoledor potencia 12 esto sugiere hasta 24 bloques de alcance, **no un cráter de radio 24**. La destrucción depende de materiales, geometría y reglas del mundo. La potencia aumenta más que un aspecto del comportamiento; no confundirla con un simple multiplicador de daño.

No establecer aquí una tabla de “daño real garantizado”. Las simulaciones anteriores del chat fueron estimaciones, algunas con fórmulas y redondeos distintos, y no sustituyen mediciones. Para validar: misma dificultad, salud, armadura, encantamientos, exposición y distancia; controlar absorción, escudo, regeneración, otros efectos y modificadores del modpack. No tratar Protección IV como prueba de que toda configuración equivale a la misma reducción final.

## 6. Penetración explosiva

El usuario observó que un bloque delante del jugador o un desnivel pequeño reducía demasiado el daño. Se aceptó una exposición mínima para los especiales:

| Variante | Exposición mínima |
|---|---:|
| Normal | Comportamiento vanilla |
| Acechador | 25% |
| Emboscador | 40% |
| Demoledor | 80% |
| Cazador | 50% |
| Kamikaze | 65% |
| Fantasma | 90% |
| Corruptor | 50% |
| Tempestad | 80% |
| Flashbang | Comportamiento vanilla |

El objetivo es aplicar un suelo a la exposición utilizada para la explosión original. No crear un segundo impacto, no ejecutar `/damage` a ciegas y no convertirlo en daño que ignore armadura. El alcance, la distancia y las defensas deben seguir funcionando.

Hay código de Core preparado para elevar el daño bruto mínimo de la explosión a jugadores. Falta compilar y comprobar sus puntos de inyección, interacción con Improved Mobs, escudos, explosiones de otros mods y muertes. Con solo el datapack, la cobertura sigue siendo vanilla.

## 7. Habilidades por variante

### Acechador

- Persigue desde lejos, con alta velocidad y tamaño pequeño.
- Nombre amarillo y polvo amarillo.
- Resiste/elimina Lentitud para conservar su propósito de persecución.
- Mecha irreversible de 2 segundos y vida relativamente baja.
- El valor predeterminado es 40 ticks. En perfiles con una configuración previa, el valor de `[acechador].fuseTicks` conserva el ajuste escrito en el archivo TOML.
- El prototipo elimina Lentitud periódicamente; eso no constituye inmunidad absoluta a nivel de motor. Registrar qué semántica se conserva al migrar.

### Emboscador

- Nombre verde oscuro, tamaño compacto y partículas verdes discretas.
- Al acercarse a 4 bloques: Lentitud IV durante 4 segundos, Ceguera durante 3 segundos y Veneno II durante 12 segundos.
- Recarga de 15 segundos.
- Empuje normal; puede frenarse en combate.
- La función actual también reproduce un ambiente de araña al aplicar la habilidad; no fue una selección sonora explícita como la del Cazador o Fantasma.
- El comportamiento actual de proximidad puede atravesar paredes. La política de línea de visión debe resolverse, no suponerse implementada.

### Demoledor

- 60 corazones, Resistencia I y resistencia al fuego.
- Humo, nombre naranja, rugido grave.
- Fatiga minera III durante 10 segundos a jugadores que reciban daño de su explosión.
- Aura permanente de ralentización en 20 bloques, con intensidad según distancia.
- Latido continuo dentro del aura, más rápido al acercarse.

| Distancia al Demoledor más cercano | Efecto | Intervalo de latido |
|---|---|---:|
| Más de 20 bloques | Ninguno | Silencio |
| Más de 15 y hasta 20 | Lentitud I | 40 ticks / 2 s |
| Más de 10 y hasta 15 | Lentitud II | 30 ticks / 1,5 s |
| Más de 6 y hasta 10 | Lentitud III | 20 ticks / 1 s |
| Hasta 6 | Lentitud IV | 10 ticks / 0,5 s |

El usuario pidió la relación entre cercanía y ritmo; esos intervalos son la propuesta implementada en V5. El datapack refresca Lentitud con duración breve: al salir o alejarse puede tardar un poco en desaparecer o reducirse. Varias auras de Demoledor no deben multiplicar la intensidad entre sí. No eliminar indiscriminadamente Lentitud de otras fuentes para lograr este efecto.

### Cazador

- Nombre y contorno rojos, partículas de ira.
- Con IA por variante necesita ver al jugador para detectarlo (80 bloques de alcance base). Si lo pierde de vista, busca la última posición observada durante 5 segundos de base. Al recuperar el contacto visual, vuelve a perseguirlo.
- El jugador detectado ve una distorsión breve en el nombre del Cazador y el aviso **TE VIO** durante 26 ticks. Hay una pausa mínima de 3 segundos entre avisos para evitar repeticiones al asomarse o al aparecer varios cazadores.
- Velocidad base 0,4375.
- Aceleración adicional del 30% respecto a su velocidad habitual durante 3 segundos; recarga de 12 segundos.
- La implementación actual usa presencia de jugador en 32 bloques para iniciar la aceleración, no un evento exacto de inicio de persecución.
- Debilidad II durante 6 segundos a 4 bloques; recarga independiente de 12 segundos.
- **Resistencia al empuje 0%.** No recuperar 25% o 50% de revisiones previas.
- **Solo sonido de Zoglin** para su advertencia/aceleración. El usuario descartó Warden y Ravager para este enemigo.
- Verificar que el modificador de aceleración se retire al terminar, incluso tras guardar/cargar o descargar chunks.

### Kamikaze

- Nombre rojo oscuro, contorno y partículas de fuego.
- Resistencia al fuego.
- Lentitud III durante 3 segundos a 4 bloques; recarga de 15 segundos.
- Aviso anticipado, antes del medio segundo de detonación.
- Fuse irreversible de 10 ticks, resistencia al empuje 50%.
- Las partículas de fuego no implican por sí solas incendiar bloques.

### Fantasma

- Nombre celeste y partículas de almas visibles durante su invisibilidad.
- Invisibilidad intermitente: propuesta implementada de 5 segundos invisible y 3 visible.
- Dentro de 6 bloques aplica Oscuridad 12 s, Ceguera 4 s y Lentitud II 5 s.
- Recarga de 20 segundos.
- Susurro de Vex cada 4–7 segundos cuando hay un jugador dentro de 24 bloques.
- Poca vida, alcance explosivo corto y empuje normal.
- No restaurar las risas graves de bruja ni otros sonidos rechazados.

### Corruptor

- Nombre violeta y partículas de poción/corrupción.
- Resiste/elimina veneno periódicamente.
- Al explotar produce una nube de radio 6 bloques durante 15 segundos.
- No crear la nube si el jugador lo mata antes de la explosión.
- La nube renueva sus efectos mientras el jugador permanezca dentro.

| Efecto | Nivel | Duración por aplicación |
|---|---:|---:|
| Lentitud | IV | 8 s |
| Debilidad | III | 15 s |
| Hambre | III | 15 s |
| Náuseas | I | 8 s |
| Wither | II | 5 s |

El prototipo identifica la nube vanilla con un efecto marcador de suerte de amplificador 116. Otros especiales usan 117 y las pruebas aisladas 118. Este mecanismo debe auditarse: ningún jugador debería recibir el marcador como recompensa o efecto de juego. La migración puede sustituirlo por una detección directa de explosión si mantiene el comportamiento observable.

### Tempestad

- Electrificado, nombre azul, chispas y resistencia al fuego.
- 50% de resistencia al empuje.
- Su explosión aplica Lentitud III 6 s y Oscuridad 8 s a quien reciba el impacto.
- Rayos como entidades visuales auténticas de Minecraft, además de conservar las partículas que le gustaron al usuario.
- Durante la persecución, con un jugador como objetivo a 20 bloques o menos, cae un rayo sobre el Tempestad y cinco en un círculo de radio 3,5. Los seis salen en el mismo tick. Con la IA por variante, la primera carga llega tras 8 ticks y las siguientes cada 80 ticks por defecto (configurable de 60 a 100 en pasos de 20). Cada ráfaga permite un salto lateral de 5 bloques con desaparición breve. Al completar cinco cargas continúan las ráfagas y los intentos de salto, alternando el lado preferido sin sumar velocidad ni daño eléctrico. En modo clásico el intervalo baja de 48 a 13 ticks en tramos de 7 ticks y no hay saltos.
- El primer encendido usa la mecha configurada. Las cuatro reactivaciones siguientes del mismo Tempestad restan 10 ticks cada una hasta un mínimo de 40 ticks. Si el archivo define una mecha inferior, se respeta. Los 100 ticks sin perseguir a un jugador a 20 bloques o menos y con la mecha apagada reinician las activaciones.
- Al reactivar una mecha parcialmente descargada, se conserva el menor tiempo entre el que quedaba y la nueva duración máxima, dejando al menos 10 ticks de aviso si la configuración lo permite. La bocanada de humo indica progreso cero y no borra la penalización. La mecha se guarda sin recortes en el NBT.
- Un rayo anuncia cada activación. El tiempo que queda decide el intervalo hasta el siguiente rayo. Con más de 60 ticks son 10 ticks, por encima de 42 son 6, por encima de 22 son 4 y en el tramo final son 2. Con 40 ticks se oyen primero intervalos de 0,2 segundos y luego de 0,1.
- El cliente sincroniza el progreso y la duración al activarse la mecha o empezar a observar al creeper. En los últimos 10 ticks aparece un aro celeste y tres signos rojos junto al nombre. Los ejemplares de combate del laboratorio muestran también el tiempo restante en décimas.
- Al explotar, salen 12 rayos en un círculo de radio 4.
- Si se cancela su detonación, debe cancelarse la secuencia pendiente.
- Los rayos centrales y los de la mecha conservan los sonidos de tridente y trueno de Minecraft. Los rayos de los anillos son silenciosos y la detonación usa el sonido normal del creeper.
- Las pruebas aisladas de daño pueden suprimir rayos y debuffs para medir únicamente la explosión.

Cuando el rayo central de persecución agrega una carga de velocidad, se aplica una sola descarga de 1 punto de daño eléctrico base a cada jugador visible a 5 bloques o menos, salvo creativo y espectador. Los rayos siguen siendo visuales para evitar incendios, transformaciones de criaturas e interacciones con pararrayos o cobre. Los anillos, la mecha y los rayos posteriores al tope de velocidad no causan este daño.

El Core gestiona las descargas, la mecha real y la sobrecarga del Tempestad. El fallback del datapack usa partículas cuando el Core está ausente. Quedan por comprobar posibles reacciones a los rayos de otros mods del modpack.

### Flashbang

- Nombre blanco, 1 HP y velocidad base de 0,75. Su alcance de seguimiento es de 128 bloques.
- Con IA por variante detecta y sigue a los jugadores aunque estén ocultos. Conserva la preferencia por jugadores en combate y necesita ver al objetivo para encender la mecha.
- El aviso empieza al detectar a un jugador visible aunque el creeper todavía esté buscando una ruta. Puede continuar hasta 2 segundos si pierde la vista del jugador. Se repite cada 2 s a más de 60 bloques, cada segundo entre 41 y 60 bloques, cada 0,5 s a más de 20 y hasta 40 bloques y cada 0,2 s a 20 bloques o menos. El volumen sube de 0,25 a 60 bloques o más hasta 1,4 a quemarropa. La mezcla usa el control de criaturas hostiles.
- Mecha de 5 ticks y potencia 1. Al detonar, aplica pantalla blanca y un pitido continuo durante 5 segundos a jugadores en supervivencia expuestos hasta a 5 bloques del centro.
- El destello aparece de golpe sobre toda la pantalla, incluido el chat, y se desvanece en el último segundo. El pitido dura todo el efecto. Una nueva detonación que renueva el efecto extiende el mismo tono. El terreno queda intacto.

## 8. Sonidos seleccionados

| Variante/uso | Evento | Volumen | Pitch |
|---|---|---:|---:|
| Flashbang, aviso de persecución | `hc5core:flashbang.warning` | 0,25–1,4 | 1 |
| Flashbang, pitido del efecto | `hc5core:flashbang.ringing` | 0,7 | 1 |
| Flashbang, detonación | `hc5core:flashbang.explosion` | Volumen de explosión vanilla | Variación vanilla compensada en el recurso |

Las demás variantes usan la mecha y la explosión normales del creeper, junto con los sonidos de Minecraft que acompañan sus habilidades.

## 9. Sobrecarga eléctrica del Tempestad

El rayo central de cada ráfaga de persecución añade 0,02 a la velocidad base de 0,3375, hasta cinco cargas. El modificador se guarda con la entidad. Tras 100 ticks sin perseguir a un jugador a 20 bloques o menos se eliminan las cargas. Los bonos guardados superiores a 0,10 se reducen a ese máximo.

La carga está ligada al rayo central propio. Los rayos del anillo, la mecha, la detonación y los rayos naturales quedan fuera del conteo. La descarga y la velocidad son independientes del escalado de daño explosivo por dificultad.

El Tempestad emite 5 chispas cada 5 ticks más 4 por cada carga acumulada. La densidad va de 5 chispas sin carga a 25 con las cinco cargas.

| Cargas | Velocidad | Respecto a 0,25 vanilla |
|---|---:|---:|
| 0 | 0,3375 | 135% |
| 1 | 0,3575 | 143% |
| 2 | 0,3775 | 151% |
| 3 | 0,3975 | 159% |
| 4 | 0,4175 | 167% |
| 5 | 0,4375 | 175% |

## 10. Aparición de variantes

Cada porcentaje se refiere al conjunto de creepers elegibles. No se multiplica otra vez por un porcentaje separado de especiales.

La tabla muestra el reparto base. El Core reserva al Flashbang el 20 % del peso de las variantes especiales antes de aplicar las [afinidades de bioma y reglas de aparición](PERSONALIZACION.md#biomas-preferidos-y-pólvora). Los pesos se normalizan después de aplicar los ajustes. Las dimensiones distintas del Overworld requieren una regla explícita por variante.

Antes de aplicar la variante sorteada, se comprueba si su caja de colisión cabe en la posición actual. El Demoledor predeterminado mide aproximadamente 3,06 bloques de alto por 1,08 de ancho. Si la variante no cabe, un Normal existente conserva su estado y un creeper sin clasificar pasa a Normal si ese perfil cabe. Los ejemplares elegibles se vuelven a evaluar en recorridos posteriores. Las revisiones del perfil de un creeper existente esperan espacio para aplicar sus dimensiones configuradas. Las invocaciones del laboratorio avisan si el punto de prueba no tiene espacio para la variante solicitada.

| Variante | Aparición 0 | Aparición 25 | Aparición 40 | Aparición 100 | Aparición 175 | Aparición 250 | Aparición 500 |
|---|---:|---:|---:|---:|---:|---:|---:|
| Normal | 100% | 25% | 0% | 0% | 0% | 0% | 0% |
| Acechador | 0% | 23% | 28% | 22% | 18% | 14% | 10% |
| Emboscador | 0% | 20% | 25% | 20% | 17% | 14% | 9% |
| Demoledor | 0% | 12% | 17% | 17% | 17% | 17% | 17% |
| Cazador | 0% | 9% | 12% | 14% | 15% | 16% | 16% |
| Kamikaze | 0% | 7% | 10% | 12% | 14% | 15% | 15% |
| Fantasma | 0% | 0% | 1% | 5% | 6% | 8% | 12% |
| Corruptor | 0% | 4% | 7% | 8% | 9% | 9% | 9% |
| Tempestad | 0% | 0% | 0% | 2% | 4% | 7% | 12% |
| **Total** | **100%** | **100%** | **100%** | **100%** | **100%** | **100%** | **100%** |

- Interpolación gradual entre anclas, con redondeo que preserve suma y no genere pesos negativos.
- Cero nuevas selecciones normales desde dificultad 40.
- Durante la tormenta se duplica el peso base del Tempestad antes de reservar la parte del Flashbang y aplicar los ajustes locales. Pasa de 7 % a 14 % en 250 y de 12 % a 24 % en 500 en la tabla base.
- Las variantes especiales ya asignadas conservan su identidad al cambiar la dificultad.
- El prototipo también puede clasificar creepers antiguos que no tengan nombre y no hayan sido procesados; el origen natural, spawner o comando no está identificado perfectamente.
- Los creepers previamente nombrados y las variantes de prototipos antiguos tienen exclusiones que deben conservarse o migrarse de forma explícita.
- Los Normales administrados ya existentes se convierten desde 40 al quedar cargados a 128 bloques o menos de un jugador. Se pospone si la mecha está encendida y se excluyen nombres asignados y ejemplares del laboratorio. Se conserva el UUID.
- El nombre automático y las etiquetas internas de una variante permiten el despawn normal por distancia. Una etiqueta de nombre usada por un jugador activa la persistencia de Minecraft.

## 11. Dificultad del mundo y daño opcional

### Progresión propia

Desde 0.5.4 un mundo nuevo empieza en dificultad 0. El reloj acumula ticks del tiempo del Overworld con al menos un jugador conectado y el modo automático activo. Cada 24.000 ticks equivalen a un día de Minecraft y suman 0,45 puntos. Dormir adelanta el progreso. Retroceder la hora conserva el tiempo ya acumulado. La tabla indica el día aproximado en que se alcanza cada ancla en una partida nueva.

| Días acumulados | Dificultad de estadísticas | Índice de aparición |
|---:|---:|---:|
| 0 | 0 | 0 |
| 55,56 | 25 | 25 |
| 88,89 | 40 | 40 |
| 222,22 | 100 | 100 |
| 388,89 | 175 | 175 |
| 555,56 | 250 | 250 |
| 1111,11 | 250 | 500 |

### Configuración de variantes

Abrí el mundo una vez para generar `config/hardcore-creepers-server.toml` en el perfil de Minecraft. Con el mundo cerrado, editá la sección de la variante y volvé a entrar. Para cambiarlo solo en una partida, copiá el archivo a `saves/<mundo>/serverconfig/` y editá esa copia. En un servidor dedicado las rutas equivalentes son `config/` y `<mundo>/serverconfig/`. [Configuración de NeoForge](https://docs.neoforged.net/docs/1.21.1/misc/config/#configuration-types)

Además de `[progression]`, hay diez secciones de variante, de `[normal]` a `[flashbang]`. Cada una empieza con los valores base de las tablas de esta especificación. La [guía de personalización](PERSONALIZACION.md) detalla el menú, los límites de progresión, los pesos de aparición, las habilidades y las preferencias locales.

| Clave | Qué controla |
|---|---|
| `maxHealth` | Vida máxima base en puntos de salud. |
| `movementSpeed` | Velocidad base antes de efectos y cargas. |
| `followRange` | Alcance de seguimiento base en bloques. |
| `scale` | Tamaño relativo a un creeper vanilla. |
| `knockbackResistance` | Resistencia al empuje entre 0 y 1. |
| `damageMultiplier` | Multiplicador de daño explosivo de esa variante, redondeado a dos decimales. |
| `baseExplosionPower` | Potencia antes de la electrificación. El Tempestad cargado duplica este valor. |
| `fuseTicks` | Duración de la mecha en ticks. |

Ejemplo para bajar solo el daño del Demoledor de 4,5× a 3×. Cambiá la línea dentro de la sección existente.

```toml
[demoledor]
damageMultiplier = 3.0
```

Se conserva el daño original como valor de fábrica. El factor global de 0.5.4 dejó paso a los multiplicadores de cada variante. El daño se aplica después de armadura y combina el multiplicador de la variante con el escalado opcional por dificultad, cuando está activo. Los cambios de perfil se aplican al clasificar creepers nuevos y al actualizar los ya cargados cerca de jugadores, conservando la vida actual hasta el nuevo máximo.

### Migración desde versiones anteriores

Trabajá sobre una copia del perfil y del mundo. Reemplazá el JAR del mod. Si el mundo todavía usa un ZIP externo de Hardcore Creepers, retiralo de `saves/<mundo>/datapacks/` para cargar las funciones desde el JAR. El modo automático, los índices guardados, las variantes y el progreso acumulado se conservan. Al importar el reloj de 5.4.0-alpha se suma una sola vez el equivalente a los 25 puntos que esa versión daba al empezar. Si querés conservar una reducción de daño que usabas en 0.5.4, aplicá esa proporción a `damageMultiplier` en las variantes elegidas. [Contexto de la transición desde V5.1–V5.3](MILESTONE_4.md#migración-de-un-mundo-anterior)

### Configuración previa de Improved Mobs

La configuración histórica entregada usa dificultad inicial 25, máximo 250, progreso global y 500 días adicionales para llegar al máximo. Dormir cuenta; estar AFK no detiene el progreso; con al menos un jugador conectado. La fórmula entregada fue +0,045 cada 2400 ticks, equivalente a +0,45 por día completo de Minecraft.

| Dificultad | Días adicionales con la fórmula instalada |
|---|---:|
| 25 | 0 |
| 40 | 33,33 |
| 100 | 166,67 |
| 175 | 333,33 |
| 250 | 500 |

El índice de aparición de V5.3 coincide con la dificultad heredada hasta 250. A partir de la primera lectura automática válida de 250, el índice crece otros 0,45 por día del Overworld hasta 500. El contador persiste al guardar y la dificultad de Improved Mobs conserva su tope. En un mundo que ya esté en 250, el tramo nuevo empieza cuando se mide el tope con V5.3. [Tabla completa por días](V5_3.md)

### Escalado adicional de daño

El usuario pidió una opción que afecte **solo al daño**. Se dejó desactivada por defecto, persistente y reversible por comando.

| Dificultad | Factor adicional |
|---|---:|
| 0–25 | 1,00 |
| 40 | 1,10 |
| 100 | 1,25 |
| 175 | 1,40 |
| 250 | 1,60 |

Interpolar entre estas anclas y conservar 1,60 durante todo el tramo posterior a 250. El daño explosivo de una especial combina su multiplicador configurable y este factor opcional.

Los comandos heredados son `hc5:config/escalado_dano_on` y `hc5:config/escalado_dano_off`, que delegan en funciones `hc4`. El prototipo actualiza especiales V5 cargados cerca de jugadores; hay que decidir y probar la actualización de entidades tras guardar, recargar y visitar chunks.

### Daño del Normal

El Normal usa 1,5× de daño explosivo hasta convertirse en una variante especial. V5.4 reemplaza la sonda de dificultad por un reloj del Overworld que conserva la curva de V5.3, con progreso persistido por mundo. [Reglas de migración](MILESTONE_4.md)

## 12. Experiencia y loot

| Variante | XP total objetivo |
|---|---:|
| Normal | 5 |
| Acechador | 8 |
| Emboscador | 10 |
| Demoledor | 20 |
| Cazador | 25 |
| Kamikaze | 30 |
| Fantasma | 15 |
| Corruptor | 18 |
| Tempestad | 40 |
| Flashbang | 5 |

Recompensar muertes válidas a manos del jugador, no explosión, despawn o eliminación administrativa. Conservar el loot habitual; no hay objetos exclusivos aprobados. El prototipo entrega directamente `XP objetivo − 5`, además del XP vanilla. Otros mods pueden alterar el total; no presentarlo como exacto sin medirlo. Probar muertes con arco, melee, mascotas si corresponden, y evitar duplicaciones.

## 13. Compatibilidad y asignación de responsabilidades

El prototipo usa el multiplicador `IMFlags.Attributes.EXPLOSION_DAMAGE_MULTIPLIER`, elimina el modificador `improvedmobs:attribute_modifiers` de atributos especiales y usa un creeper temporal de calibración para inferir la dificultad. Son mecanismos específicos del prototipo, no una API estable garantizada.

Objetivos de integración:

- Consultar la dificultad correcta sin derivarla de una fórmula que el jugador pueda cambiar, si la API real lo permite.
- Controlar atributos y habilidades de los especiales con una sola autoridad.
- Aplicar una sola cadena coherente de cálculo de daño.
- Excluir solo los creepers del equipo y las habilidades ajenas; no desactivar globalmente a otros enemigos.
- Evitar limpiar repetidamente todo el equipo de todas las entidades si hay un evento o exclusión más precisa disponible.
- No sobrescribir configuraciones completas de otros jugadores para distribuir el mod.
- No empaquetar el JAR original de Improved Mobs ni dependencias de Minecraft dentro del repositorio propio.
- Verificar por separado versión, lado servidor/cliente y compatibilidad con otros mods.

La exclusión de referencia usada fue `minecraft:creeper|ARMOR|HELDITEMS|USEITEM|GUARDIAN|FLYING|LADDER|STEAL|BLOCKBREAK|TARGETVILLAGER|NEUTRALAGGRO`. Verificar que siga siendo válida en la versión inspeccionada antes de reutilizarla. El usuario quiere impedir objetos en creepers aunque otro mod también los equipe, pero no existe una garantía absoluta solo por borrar ranuras una vez por segundo.

Desde V5.4 se recomienda Improved Mobs 1.16.1 como complemento opcional. Hardcore Creepers usa la misma progresión propia con cualquiera de las dos instalaciones. La dificultad de Improved Mobs gobierna sus mecánicas para el resto del modpack.

## 14. Laboratorio y validación

El laboratorio es un mundo separado, creativo inicialmente, comandos habilitados, dificultad Difícil y un perfil de CurseForge de pruebas. El survival Hardcore no forma parte del entorno autorizado para experimentos automáticos.

El prototipo contiene:

- Menú de chat para invocar cada variante.
- Arena y marcas de distancia construidas por función.
- Kit netherite Protección IV, arco, espada, salud base 60 HP.
- Prueba de explosión fija sin habilidades adicionales.
- Prueba de combate con habilidades completas.
- Muestras de 1000 elecciones de variantes sin generar enemigos.
- Controles de aparición, dificultad manual/automática, destrucción de terreno y escalado.

La salud base 60 puede ser alterada por el mod de corazones. Medir el atributo final y el estado real del jugador. `Core NeoForge = 1` únicamente prueba que un listener escribió un estado; no valida la penetración, los rayos, la configuración ni todos los Mixins.

Pruebas que importan:

1. Compilación reproducible en JDK21 y dependencia NeoForge fijada a una versión disponible.
2. Arranque de Minecraft y servidor dedicado sin errores de registro, Mixins o carga de funciones.
3. Atributos exactos y ausencia de doble escalado.
4. Persistencia de identidad, recargas y modificadores tras guardar/cargar.
5. Daño a varias distancias, con exposición completa, un bloque delante y un bloque de desnivel.
6. Escudos, encantamientos, absorción, efectos y daño letal sin límite artificial.
7. Cazador realmente empujable y restauración de velocidad tras acelerar.
8. Aura y latido por jugador, sin duplicación con varios Demoledores.
9. Ignición real, alejamiento, bloqueo de visión y muerte previa a la explosión.
10. Tempestad cancelable con mecha inicial de 80 ticks. Probar cinco encendidos sucesivos con 80, 70, 60, 50 y 40 ticks máximos. Tras cinco segundos sin persecución cercana, comprobar que vuelve a 80. Los anillos son silenciosos y los rayos cosméticos no dañan, incendian ni transforman.
11. Nube del Corruptor solo por explosión y ausencia del marcador de suerte en jugadores.
12. Cero selecciones normales desde 40; interpolación y tormenta con suma 100%.
13. XP solo por muertes válidas.
14. Multijugador, distintas dimensiones, chunks descargados y rendimiento.

No repetir pruebas opcionales sin un riesgo concreto. Las pruebas automáticas de probabilidades, escalado y serialización sí aportan valor; no confundir una validación sintáctica de JSON con validación de comandos o integración en Minecraft.

## 15. Fuentes técnicas

| Evidencia | Qué respalda |
|---|---|
| [Registro de decisiones](DECISIONS.md) | Balance, cambios de sonido, empuje, detonación y objetivos pendientes |
| `data/hc4/function/variant/*.mcfunction` del datapack V5.1 | Atributos, fuse, potencia, multiplicadores escritos y tags |
| `data/hc4/function/skill/*.mcfunction` | Efectos, duraciones y sonidos de habilidades |
| `data/hc4/function/v5/aura_active.mcfunction` y `heartbeat.mcfunction` | Umbrales de aura y frecuencia de latido |
| `data/hc4/function/v5/scale*` y `config/escalado_dano_*` | Escalado opcional |
| `data/hc4/function/prob/` | Selección por dificultad y tormenta |
| `data/hc4/function/scan/` | Clasificación, equipo y calibración de dificultad |
| `data/hc4/function/cloud/` y advancements | Nubes y recompensas por eventos |
| Fuente Core V5.1 | Intención de Mixins para daño, fuse y rayos; debe auditarse y compilarse |

Un archivo del prototipo no debe considerarse automáticamente especificación correcta. Las diferencias entre código, pedidos y propuestas deben quedar visibles en el registro de decisiones.
