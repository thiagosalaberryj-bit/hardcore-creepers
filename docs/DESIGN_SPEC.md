# Diseño de Hardcore Creepers

Reglas vigentes de las variantes, progresión y configuración. Las referencias al prototipo identifican el origen de mecánicas y pruebas.

## 1. Alcance

El mod agrega diez variantes especiales de creeper y progresión por mundo para jugadores experimentados que buscan más dificultad. Consultá la [guía de pruebas](TESTING.md) para resultados comprobables.

## 2. Identidad, plataforma y contexto de equilibrio

| Elemento | Estado o elección |
|---|---|
| Nombre | Hardcore Creepers |
| Minecraft | Java Edition 1.21.1 |
| Loader | NeoForge 21.1.265 |
| JDK de desarrollo | 21 |
| Distribución | Un JAR con código Java y datos de las variantes |
| Complemento recomendado y opcional | Improved Mobs 1.16.1 para 1.21.1 NeoForge |
| Balance | Explosiones ajustables por mundo |

Los nombres `hc4`, `hc5`, `hc5core`, las etiquetas de variantes, los scoreboards y los comandos heredados forman parte del estado que se conserva en la migración.

## 3. Reglas globales de diseño

- Diez variantes especiales, además del creeper normal durante la etapa inicial.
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
| Singularidad | 27 | 54 | 0,29 | 116% | 40 bloques | 0,4x al inicio | 85% |

El Normal parte de un multiplicador de daño de 1,5× antes de aplicar el perfil y la progresión. Al actualizarlo se retiran sus antiguos modificadores de vida y velocidad.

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
| Singularidad | 8 | 2,80x | 100 ticks | 5 + 1,9 de colapso | No |

Tempestad usa `ExplosionRadius:5b` y `powered:1b`: su potencia efectiva es 10. No fijar 10 y volver a duplicarla por estar electrificado. El datapack mantiene a las demás variantes sin electrificar para conservar sus potencias; la conducta frente a rayos de otros mods debe verificarse.

### Detonación irreversible

Los creepers de mecha mayor a un segundo se comprometen con la explosión al activarla. Kamikaze también conserva esta propiedad pese a su mecha corta. Tempestad puede cancelar la detonación durante sus 80 ticks de carga predeterminados.

Una vez comprometido, alejarse no cancela la cuenta regresiva; matar al creeper antes de terminarla sí debe impedir la explosión. La distancia todavía reduce el daño recibido.

El fallback del datapack consulta el objetivo de IA a menos de 3 bloques y escribe `ignited`; no conoce de forma exacta el estado del fuse o la línea de visión. El Core intenta utilizar el estado real de la IA. No anunciar equivalencia entre ambos comportamientos sin una prueba.

### Alcance y destrucción

El Acechador conserva la explosión de potencia 4 para el daño a entidades. Solo puede romper bloques cuyo centro esté a 2,5 bloques o menos del punto de detonación. Flashbang conserva todos los bloques. El Corruptor los conserva por defecto y permite activar la rotura de bloques en su configuración.

Minecraft puede generar una nube de poción cuando detona un creeper con efectos activos. En los creepers administrados, esa nube deja de mostrar los remolinos vanilla. El polvo morado del Corruptor se genera por separado y sigue marcando su área.

Como referencia teórica del cálculo vanilla, el alcance de daño a entidades se relaciona con el doble de la potencia efectiva. Para Demoledor potencia 12 esto sugiere hasta 24 bloques de alcance, **no un cráter de radio 24**. La destrucción depende de materiales, geometría y reglas del mundo. La potencia aumenta más que un aspecto del comportamiento; no confundirla con un simple multiplicador de daño.

No establecer aquí una tabla de “daño real garantizado”. Las simulaciones anteriores del chat fueron estimaciones, algunas con fórmulas y redondeos distintos, y no sustituyen mediciones. Para validar: misma dificultad, salud, armadura, encantamientos, exposición y distancia; controlar absorción, escudo, regeneración, otros efectos y modificadores del modpack. No tratar Protección IV como prueba de que toda configuración equivale a la misma reducción final.

## 6. Penetración explosiva

La exposición mínima limita cuánto pueden reducir el daño los obstáculos y los desniveles.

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
| Singularidad | Comportamiento vanilla |

El objetivo es aplicar un suelo a la exposición utilizada para la explosión original. No crear un segundo impacto, no ejecutar `/damage` a ciegas y no convertirlo en daño que ignore armadura. El alcance, la distancia y las defensas deben seguir funcionando.

Hay código de Core preparado para elevar el daño bruto mínimo de la explosión a jugadores. Falta compilar y comprobar sus puntos de inyección, interacción con Improved Mobs, escudos, explosiones de otros mods y muertes. Con solo el datapack, la cobertura sigue siendo vanilla.

## 7. Habilidades por variante

### Acechador

- Persigue desde lejos, con alta velocidad y tamaño pequeño.
- Nombre amarillo y polvo amarillo.
- Resiste/elimina Lentitud para conservar su propósito de persecución.
- Mecha irreversible de 2 segundos y vida relativamente baja.
- El valor predeterminado es 40 ticks. En perfiles con una configuración previa, el valor de `[acechador].fuseTicks` conserva el ajuste escrito en el archivo TOML.
- El prototipo elimina Lentitud periódicamente; eso no constituye inmunidad absoluta a nivel de motor.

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

El datapack refresca Lentitud con duración breve: al salir o alejarse puede tardar un poco en desaparecer o reducirse. Varias auras de Demoledor no deben multiplicar la intensidad entre sí. No eliminar indiscriminadamente Lentitud de otras fuentes para lograr este efecto.

### Cazador

- Nombre y contorno rojos, partículas de ira.
- Con IA por variante y sin Olor, necesita ver al jugador para detectarlo (80 bloques de alcance base). Si lo pierde de vista, busca la última posición observada durante 5 segundos de base. Al recuperar el contacto visual, vuelve a perseguirlo.
- Puede olfatear hasta dos veces. Cada intento tiene un 35 % de probabilidad de seguir una huella alcanzable de los últimos 3 segundos en un radio de 16 bloques. Una pista puede prolongar la búsqueda hasta 5 segundos, sin superar el doble del tiempo base. Moverse agachado evita dejar huellas.
- El jugador detectado ve una distorsión breve en el nombre del Cazador y el aviso **TE VIO** durante 26 ticks. Hay una pausa mínima de 3 segundos entre avisos para evitar repeticiones al asomarse o al aparecer varios cazadores.
- Velocidad base 0,4375.
- Aceleración adicional del 30% respecto a su velocidad habitual durante 3 segundos; recarga de 12 segundos.
- La implementación actual usa presencia de jugador en 32 bloques para iniciar la aceleración, no un evento exacto de inicio de persecución.
- Debilidad II durante 6 segundos a 4 bloques; recarga independiente de 12 segundos.
- **Resistencia al empuje 0%.** No recuperar 25% o 50% de revisiones previas.
- El sonido de Zoglin avisa cuando el Cazador acelera.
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
- Alterna 5 segundos de invisibilidad con 3 segundos visible.
- Dentro de 6 bloques aplica Oscuridad 12 s, Ceguera 4 s y Lentitud II 5 s.
- Recarga de 20 segundos.
- Susurro de Vex cada 4–7 segundos cuando hay un jugador dentro de 24 bloques.
- Poca vida, alcance explosivo corto y empuje normal.
- No restaurar las risas graves de bruja ni otros sonidos rechazados.

### Corruptor

- Nombre violeta y partículas de poción/corrupción.
- Resiste/elimina veneno periódicamente.
- Al explotar, el humo se expande desde el centro durante 14 ticks (0,7 segundos). Recorre hasta 32 bloques al aire libre y hasta 64 en pasos de hasta cinco bloques de ancho entre paredes opuestas. El recorrido sigue el terreno y cuenta las curvas. El olor y las penalizaciones avanzan con el humo. La duración base de 30 segundos se ajusta según el perfil.
- No crear la nube si el jugador lo mata antes de la explosión.
- La nube renueva los efectos en jugadores de supervivencia y criaturas pacíficas. Los enemigos son inmunes al gas.
- El humo sigue el relieve y se levanta en estelas violetas. La nube conserva un centro opaco que tapa la vista desde afuera, incluso desde arriba. Desde el centro se ven el suelo y las criaturas cercanas. Al final las bocanadas se levantan y se disipan desde los bordes hacia adentro. El Corruptor conserva el siseo de la mecha. El siseo de la nube baja durante el último tercio. En primera persona el humo cubre el borde inferior y pequeñas bocanadas cruzan el centro y se desvanecen detrás de la interfaz.
- El olor marca al jugador hasta que entra en agua. La leche conserva la marca. Los enemigos con IA de objetivos pueden rastrearlo sin verlo hasta a 100 bloques. Al lavarse, el jugador deja de atraerlos por el olor, aunque pueden seguir atacando dentro de su alcance normal.

| Efecto | Nivel | Duración por aplicación |
|---|---:|---:|
| Debilidad | III | 15 s |
| Hambre | IV | 15 s |
| Náuseas | I | 8 s |
| Wither | II | 5 s |

El prototipo identifica la nube vanilla con un efecto marcador de suerte de amplificador 116. Otros especiales usan 117 y las pruebas aisladas 118.

### Tempestad

- Electrificado, nombre azul, chispas y resistencia al fuego.
- 50% de resistencia al empuje.
- Su explosión aplica Lentitud III 6 s y Oscuridad 8 s a quien reciba el impacto.
- Los rayos usan las entidades visuales de Minecraft junto con las partículas del Tempestad.
- Durante la persecución, con un jugador como objetivo a 20 bloques o menos, cae un rayo sobre el Tempestad y cinco en un círculo de radio 3,5. Los seis salen en el mismo tick. Con la IA por variante, la primera carga llega tras 8 ticks y las siguientes cada 80 ticks por defecto (configurable de 60 a 100 en pasos de 20). Cada ráfaga permite un salto lateral de 5 bloques con desaparición breve. Al completar cinco cargas continúan las ráfagas y los intentos de salto, alternando el lado preferido sin sumar más velocidad. En modo clásico el intervalo baja de 48 a 13 ticks en tramos de 7 ticks y no hay saltos.
- El primer encendido usa la mecha configurada. Las cuatro reactivaciones siguientes del mismo Tempestad restan 10 ticks cada una hasta un mínimo de 40 ticks. Si el archivo define una mecha inferior, se respeta. Los 100 ticks sin perseguir a un jugador a 20 bloques o menos y con la mecha apagada reinician las activaciones.
- Al reactivar una mecha parcialmente descargada, se conserva el menor tiempo entre el que quedaba y la nueva duración máxima, dejando al menos 10 ticks de aviso si la configuración lo permite. La bocanada de humo indica progreso cero y no borra la penalización. La mecha se guarda sin recortes en el NBT.
- Un rayo anuncia cada activación. El tiempo que queda decide el intervalo hasta el siguiente rayo. Con más de 60 ticks son 10 ticks, por encima de 42 son 6, por encima de 22 son 4 y en el tramo final son 2. Con 40 ticks se oyen primero intervalos de 0,2 segundos y luego de 0,1.
- El cliente sincroniza el progreso y la duración al activarse la mecha o empezar a observar al creeper. En los últimos 10 ticks aparece un aro celeste y tres signos rojos junto al nombre. Los ejemplares de combate del laboratorio muestran también el tiempo restante en décimas.
- Al explotar, salen 12 rayos en un círculo de radio 4.
- Si se cancela su detonación, debe cancelarse la secuencia pendiente.
- Los rayos centrales y los de la mecha conservan los sonidos de tridente y trueno de Minecraft. Los rayos de los anillos son silenciosos y la detonación usa el sonido normal del creeper.
- Las pruebas aisladas de daño pueden suprimir rayos y debuffs para medir únicamente la explosión.

Cada descarga de persecución causa 6 PV (3 corazones antes de la protección) a jugadores visibles a 5 bloques o menos, incluso después de alcanzar la velocidad máxima. Solo las nuevas cargas cuentan para Pararrayos. Cada rayo de la mecha alcanza a jugadores visibles a 1,5 bloques o menos de su impacto. El anillo final suma una descarga de 6 PV al daño de la explosión dentro de los 5 bloques. Se comprueba la cobertura antes del impacto. Los rayos no provocan incendios ni transformaciones y no dañan a jugadores en creativo o espectador.

El Core gestiona las descargas, la mecha real y la sobrecarga del Tempestad. El fallback del datapack usa partículas cuando el Core está ausente. Quedan por comprobar posibles reacciones a los rayos de otros mods del modpack.

### Flashbang

- Nombre blanco, 1 HP y velocidad base de 0,75. Su alcance de seguimiento es de 128 bloques.
- Con IA por variante detecta y sigue a los jugadores aunque estén ocultos. Conserva la preferencia por jugadores en combate y necesita ver al objetivo para encender la mecha.
- En creativo se puede oír el aviso a 12 bloques o menos con visión directa cuando el Flashbang no está siguiendo a un jugador de supervivencia. El creativo conserva la inmunidad al destello.
- Al detectar a un jugador visible, el Flashbang emite un latido doble direccional con tres variaciones. Este sonido reemplaza el siseo de su mecha. Puede seguir sonando hasta dos segundos después de perderlo de vista. El intervalo baja con la distancia. Por encima de 60 bloques son 42 ticks. A partir de 60, 40, 26, 14 y 6 bloques son 30, 22, 15, 10 y 6 ticks respectivamente. Suben el volumen y el tono conforme se acerca. Lo regula el control de criaturas hostiles.
- Mecha de 5 ticks y potencia 1. Al detonar, aplica pantalla blanca y un zumbido grave durante 5 segundos a jugadores en supervivencia expuestos hasta a 5 bloques del centro.
- El destello se desvanece en el último segundo. El zumbido dura todo el efecto. El terreno queda intacto. El destello oculta el mundo y la interfaz. Dentro y fuera de Oscuridad profunda, los Fantasmas a la vista hasta 16 bloques del jugador tienen un contorno celeste. Hilo de almas añade contornos negros al resto de los creepers visibles a esa distancia. Con destello oscuro, el Fantasma conserva el celeste y los demás usan blanco.

## 8. Sonidos seleccionados

| Variante/uso | Evento | Volumen | Pitch |
|---|---|---:|---:|
| Flashbang, aviso de persecución | `hc5core:flashbang.warning` | 0,32–0,88 | 0,80–1,07 |
| Flashbang, zumbido del efecto | `hc5core:flashbang.ringing` | 0,7 | 1 |
| Flashbang, detonación | `hc5core:flashbang.explosion` | Volumen de explosión vanilla | Variación vanilla compensada en el recurso |
| Oscuridad profunda, aire y goteos | `hc5core:depths.hollow` | 0,37 y 0,18 en el apagón | 1 |
| Oscuridad profunda, eco de la excavación | `hc5core:depths.answer` | 1 | 0,89–1,06 |
| Oscuridad profunda, desprendimiento | `hc5core:depths.rubble` | 0,82 | 0,89–1,06 |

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

Desde la 2.0.0 cada creeper elegible se clasifica una vez. Conserva su variante al subir la dificultad. Si no hay espacio para la variante elegida, el mod intenta asignar Normal cuando está habilitado y cabe. Los creepers nombrados y los ejemplares de laboratorio mantienen sus exclusiones.

El [calendario del bestiario](BESTIARIO.md#calendario-de-desbloqueos) determina cuándo entra cada variante. En Avanzado, con los valores de fábrica y cielo despejado en llanuras, la proporción de especiales se interpola entre estos valores.

| Día | 1–2 | 3 | 6 | 21 | 30 | 50+ |
| --- | --- | --- | --- | --- | --- | --- |
| Especiales | 0 % | 7 % | 20 % | 50 % | 72 % | 91 % |

La referencia incluye la afinidad del Normal por las llanuras, el peso de 0,5 de Singularidad, el perfil Avanzado y la bonificación de las nuevas variantes. Cada sorteo aplica el perfil real, la tormenta y los [multiplicadores locales](PERSONALIZACION.md#biomas-preferidos-y-pólvora). Se normaliza el resultado y se reserva por defecto un mínimo del 9 % de normales donde sean elegibles. El libro consulta la misma distribución sin realizar un sorteo. El resultado real puede cambiar si una criatura no cabe en el espacio disponible.

## 11. Dificultad del mundo y daño opcional

### Progresión propia

El día 1 comienza en el tick cero. Cada 24.000 ticks del Overworld con jugadores en modo automático avanzan un día a velocidad predeterminada. Dormir suma el tiempo adelantado. Retroceder la hora conserva lo acumulado. La dificultad se interpola entre los siguientes puntos con valores enteros.

| Día base | 1 | 5 | 10 | 15 | 20 | 30 | 50 | 75 | 100 | 150 |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| Dificultad | 0 | 10 | 25 | 40 | 55 | 75 | 100 | 150 | 200 | 250 |

Vanilla y Avanzado aplican el 65 % y el 85 % de los días transcurridos al cálculo de dificultad. Comparten con Hardcore y Personalizado las fechas de desbloqueo. Los niveles manuales del laboratorio simulan el primer día que alcanza la dificultad solicitada, hasta el día 150.

### Configuración de variantes

Abrí el mundo una vez para generar `config/hardcore-creepers-server.toml` en el perfil de Minecraft. Con el mundo cerrado, editá la sección de la variante y volvé a entrar. Para cambiarlo solo en una partida, copiá el archivo a `saves/<mundo>/serverconfig/` y editá esa copia. En un servidor dedicado las rutas equivalentes son `config/` y `<mundo>/serverconfig/`. [Configuración de NeoForge](https://docs.neoforged.net/docs/1.21.1/misc/config/#configuration-types)

Además de `[progression]`, hay once secciones de variante, de `[normal]` a `[singularidad]`. Cada una empieza con los valores base de las tablas de esta especificación. La [guía de personalización](PERSONALIZACION.md) detalla el menú, los límites de progresión, los pesos de aparición, las habilidades y las preferencias locales.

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

Se conserva el daño original como valor de fábrica. El factor global de 0.5.4 dejó paso a los multiplicadores de cada variante. El daño se aplica después de armadura y combina el multiplicador de la variante con el escalado opcional por dificultad, cuando está activo. Los cambios de perfil se aplican al clasificar creepers nuevos y al actualizar los ya cargados cerca de jugadores, manteniendo a los sanos con la vida completa y limitando la vida de los heridos al nuevo máximo.

### Migración desde versiones anteriores

Trabajá sobre una copia del perfil y del mundo. Reemplazá el JAR del mod. Si el mundo todavía usa un ZIP externo de Hardcore Creepers, retiralo de `saves/<mundo>/datapacks/` para cargar las funciones desde el JAR. La primera carga toma el mayor entre el tiempo del mundo y el progreso guardado para iniciar el calendario. Los mundos avanzados pueden desbloquear varias amenazas y cambiar de dificultad de inmediato. Se conservan el perfil, las variantes existentes y el diario. Al importar el reloj de 5.4.0-alpha se suma una sola vez el equivalente a los 25 puntos que esa versión daba al empezar. Si querés conservar una reducción de daño que usabas en 0.5.4, aplicá esa proporción a `damageMultiplier` en las variantes elegidas.

### Progresión de atributos

Los [límites de cada perfil](PERSONALIZACION.md#progresión) se aplican a partir del desbloqueo. La fracción de avance es la diferencia de puntos entre hoy y el desbloqueo, dividida por la diferencia entre el tope del perfil y el desbloqueo. Se acota entre cero y uno. Si la variante se desbloquea después del tope, conserva sus valores base.

El servidor calcula desde las bases del perfil y publica una nueva revisión cuando cambian las estadísticas. El daño se redondea a centésimas y la reducción de mecha a ticks enteros. El atributo de movimiento se multiplica por la raíz cuadrada del factor de velocidad para aproximar el aumento previsto en bloques por segundo.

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

La experiencia corresponde a bajas atribuidas al jugador. Las explosiones del propio creeper, la desaparición natural y la eliminación administrativa quedan fuera del conteo. Otros mods pueden alterar el total.

## 13. Compatibilidad y asignación de responsabilidades

Desde V5.4 se recomienda Improved Mobs 1.16.1 como complemento opcional. Hardcore Creepers usa la misma progresión propia con cualquiera de las dos instalaciones. La dificultad de Improved Mobs gobierna sus mecánicas para el resto del modpack.

## 14. Laboratorio y validación

Consultá la [guía de pruebas](TESTING.md) para preparar un mundo aislado y verificar la progresión, el bestiario y las variantes.
