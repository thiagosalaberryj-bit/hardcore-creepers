# Bestiario de creepers · 2.0.0

Poné **un libro y una pólvora** en dos casillas cualesquiera del inventario o de la mesa de trabajo. Con el bestiario en la mano, hacé clic derecho. Podés usar las flechas del teclado para pasar de página, Inicio para volver al índice y Esc para cerrar. El mundo sigue corriendo mientras leés.

![Resumen del mundo e índice del bestiario](../assets/bestiario/indice.png)

En esta prueba el día 15 ya se desbloquearon ocho variantes. El indicador de la esquina superior izquierda corresponde a Improved Mobs, que lleva su propio contador.

## Marcadores

- **Verde · Bestiario.** Vuelve a la ficha que estabas leyendo. La tecla Inicio y el botón inferior Bestiario vuelven al índice.
- **Dorado · Logros.** Elegí una categoría y pulsá un título para consultar su objetivo, avance y premio. Las flechas cambian de categoría o de ficha. Hay 37 logros activos, con 7 de Descubrimiento, 10 de Combate, 10 de Supervivencia y 10 Desafíos. Los 3 secretos conservan su candado.
- **Rojo · Estadísticas.** Muestra tus bajas, muertes, encuentros, la variante que más derrotaste y el progreso del libro. Los totales incluyen todo el diario. El desglose de bajas y muertes de cada variante se revela al estudiarla. Pulsá una fila para abrir su ficha.

En pantallas estrechas los marcadores pasan arriba. Una misma variante suma otro encuentro tras 30 segundos de juego sin avistamientos ni bajas o muertes registradas de ese tipo. El contador se inicia con esta versión. Las bajas, muertes y fechas que ya estaban en el diario se conservan.

![Estadísticas del jugador](../assets/bestiario/estadisticas.png)

![Catálogo de logros](../assets/bestiario/logros.png)

### Cómo cobrar

Cada logro público tiene un icono propio. Un regalo a la derecha significa que tenés un premio pendiente. Abrí la ficha y pulsá **Cobrar**. La marca verde confirma que ya lo recibiste. Si te falta espacio para los objetos, liberá lugar y repetí el intento. Los niveles completos conservan la fracción de tu barra. El certificado de «Experto en explosivos» es un libro firmado con los datos del estudio.

![Ficha con premio pendiente](../assets/bestiario/premio.png)

El progreso y el cobro se guardan en el servidor por jugador y mundo, incluso si perdés el libro. Se recuperan los descubrimientos y bajas del diario previo y la fabricación registrada por Minecraft. Ese historial antiguo no distinguía el modo de juego ni el laboratorio. El día que figura en un logro recuperado es el del reconocimiento. Las condiciones de combate especiales empiezan a medirse con esta versión.

Para «Desde la otra punta» cuenta la distancia desde donde lanzaste el proyectil hasta donde cayó el creeper. Para «David contra Goliat», un Demoledor recuerda si te vio equipado al perseguirte o si lo atacaste con armadura. «Intocable» pierde la racha al recibir daño. «Contrarreloj» exige que el creeper haya encendido la mecha y siga activándola.

![Avances del bestiario en Minecraft](../assets/bestiario/avances.png)

### Supervivencia y desafíos

Para sobrevivir a una explosión tenés que recibir daño o empuje y seguir vivo cinco segundos después. Cada explosión suma una sola vez, incluso si recibís ambos. Para «A corazón lleno» tenés que perder vida real y volver a tu vida máxima antes de morir. Para «Antibombas» tiene que activarse un tótem por una explosión de creeper.

![Supervivencia dentro del juego](../assets/bestiario/etapa4-supervivencia.png)

El contador sobre la barra rápida te indica cuánto tiempo queda. El Emboscador te da diez segundos desde que sale de su escondite y también vale el golpe que lo saca si es letal. El Cazador te da diez segundos desde que empieza a buscarte. Si vuelve a verte, el reloj sigue corriendo. El Acechador da tres segundos después de flanquear y el Kamikaze dos después de embestir.

Para «Antídoto» salí de la nube y tomá leche dentro de los diez segundos desde el primer efecto. La leche tiene que quitarte al menos un efecto de esa nube. Después, aguantá cinco segundos fuera. Si morís o te desconectás, se corta el intento.

![Antídoto cobrado y trofeo reservado](../assets/bestiario/etapa4-antidoto.png)

![Desafíos de variante](../assets/bestiario/etapa4-desafios.png)

Cada desafío de variante permite cobrar niveles ahora y reserva el trofeo para la etapa 5 si los objetos están habilitados. Cobrar los niveles conserva esa reserva. Cuando la configuración desactiva una táctica necesaria, el destello, la oscuridad o todos los efectos de la nube, el libro muestra una alternativa de cinco bajas de la variante correspondiente. También se aplica a «Tierra contaminada» si la nube dura menos de 202 ticks, como ocurre con los ajustes iniciales del perfil Vanilla.

### Opciones del servidor

En `hardcore-creepers-server.toml`, la sección `[achievements]` admite `rewards`, `items`, `autoClaim`, `allowCreative` y `allowLab`. El cobro automático, creativo y laboratorio vienen desactivados. Al desactivar los premios se conserva lo pendiente. El cobro automático se reintenta cada 40 ticks.

En `[achievements.levels]` se configuran los niveles de `goal1` a `goal37`. En `[achievements.targets]` se ajustan las cantidades de los logros 3 a 5, 9 a 14, 16 y 26 a 28. El 14 usa bloques de distancia. Los números corresponden al [catálogo](LOGROS_Y_RECOMPENSAS.md). El servidor fija el objetivo y el premio al desbloquear cada logro.

## Calendario de desbloqueos

El primer amanecer cuenta como día 1. Minecraft genera los creepers como siempre. Al llegar a la fecha indicada, la variante entra en el sorteo de nuevos ejemplares. Dormir también adelanta el calendario.

| Día | Variante |
| ---: | --- |
| 1 y 2 | Solo Normal |
| 3 | Acechador |
| 4 | Emboscador |
| 6 | Demoledor |
| 8 | Flashbang |
| 10 | Kamikaze |
| 12 | Cazador |
| 15 | Corruptor |
| 18 | Fantasma |
| 21 | Tempestad |

En todos los perfiles, cada especial nueva tiene el doble de peso relativo durante sus primeros dos días. El Tempestad recibe además un multiplicador de dos durante las tormentas. El resultado depende del bioma, el perfil y el resto de los candidatos. La fecha indica la primera oportunidad de encontrarlo.

## Tu diario

| Estado | Cómo se alcanza | Qué muestra |
| --- | --- | --- |
| Bloqueado | Antes del día de aparición o si está desactivado | Silueta giratoria, candado y fecha si corresponde |
| Desconocido | Ya puede aparecer en el mundo | Silueta con interrogaciones y pistas |
| Avistado | Mirá hacia el creeper a 32 bloques o menos, sin obstáculos y mientras sea visible | Nombre, modelo y comportamiento |
| Derrotado | Conseguí la primera baja | Atributos, habilidades, consejo, hábitat y progreso del estudio |
| Estudiado | Alcanzá tres bajas en total | Bajas y muertes, primer y último encuentro |

| Antes del desbloqueo | Después, hasta identificarlo |
| --- | --- |
| ![Ficha bloqueada](../assets/bestiario/bloqueado.png) | ![Ficha desconocida](../assets/bestiario/desconocido.png) |

El servidor comprueba la vista dos veces por segundo. Una baja a distancia también identifica al creeper. Si te mata antes de que lo veas, registra el encuentro. Las explosiones fijas de prueba quedan fuera del diario. Se cuentan los ataques letales atribuibles a la variante, incluidas las cargas del Tempestad y la descomposición de la nube del Corruptor. Una caída posterior a un empujón puede quedar registrada por Minecraft como caída.

Las fichas estudiadas reciben detalles dorados. Al completar las diez se reconoce la maestría en la portada y con un aviso. El porcentaje suma tres etapas por ficha, treinta en total. Cada etapa cuenta una vez. Las diez fichas incluyen al Normal y a las nueve variantes. Desactivar variantes o limitar la progresión puede impedir llegar al 100 % por vía natural.

El diario se guarda con tu personaje en ese mundo. Registra encuentros aunque todavía no tengas el libro. Si lo prestás, la otra persona ve su propio diario. El primer y el último encuentro usan tiempo de juego desde la creación del mundo, con días de 20 minutos. Los mundos actualizados conservan el balance y la progresión. Los encuentros anteriores a la 2.0 no se pueden reconstruir.

## Cómo leer la primera página

- **Dificultad** ajusta los atributos. El tope automático depende del perfil y de la configuración.
- **Día del mundo** usa el calendario de Minecraft a velocidad normal. Si el administrador modifica la velocidad o usa el laboratorio, el libro indica el día de progreso o el día simulado. Al pasar el cursor podés ver el día real del mundo.
- **Desbloqueadas** incluye todas las variantes habilitadas que ya alcanzaron su fecha, aunque en tu ubicación actual alguna tenga peso cero. Pasá el cursor para consultar la lista sin revelar los nombres desconocidos.
- **Próx. desbloqueo** y **Tiempo restante** indican el próximo día de desbloqueo y cuántos cambios de día faltan.

La información se consulta al abrir el libro y se actualiza cada dos segundos. **Atributos** muestra los valores de un ejemplar nuevo, antes de efectos temporales o cargas de velocidad. La potencia del Tempestad incluye su estado cargado. El multiplicador de daño incluye el escalado del mundo cuando corresponde. **Hábitat** muestra el día de aparición, la probabilidad del sorteo en tu ubicación antes de comprobar el espacio disponible, el bioma, el clima actual y el más favorable, y los biomas con un peso superior a uno después de aplicar las reglas explícitas del servidor.

### Cómo leer Atributos

Después de derrotar a una variante, sus barras comparan vida, velocidad, potencia y duración inicial de la mecha con el valor más alto de cada atributo entre las diez variantes del mundo. Una barra de mecha larga significa más tiempo para reaccionar. En **Detalles** siguen disponibles el tamaño, la detección, la cancelación de la mecha, el multiplicador de daño y la penetración. En **Diario** la barra de bajas refleja el requisito de estudio del servidor.

**Daño estimado** calcula la explosión directa a 3, 5 y 8 bloques, en terreno abierto y a la misma altura. Hacé clic en **Tu equipo** para comparar sin armadura ni protección de encantamientos. Conservás el efecto de Resistencia en ambos casos. Cambiar la vista deja tu equipo puesto.

Todas las fichas usan las columnas **Distancia**, **Daño** y **Te quedan**. En pantallas estrechas el primer encabezado indica la unidad en bloques. El daño se expresa en corazones, redondeado a una décima. **Te quedan** indica la vida roja restante tras consumir primero la absorción. **Letal** se calcula antes del redondeo. La estimación supone supervivencia sin escudo ni tótem y excluye rayos, nubes, caídas y cambios externos al cálculo del mod.

![Ficha del Tempestad con daño estimado y vida restante](../assets/bestiario/atributos-tempestad.png)

![Ficha del Normal con los mismos encabezados](../assets/bestiario/atributos-normal.png)

![Probabilidad local del Emboscador](../assets/bestiario/habitat.png)

## Revisión de las variantes

La revisión usa los [escenarios de IA](IA.md) y las diferencias introducidas por los perfiles de la 1.5. Se mantienen las diez fichas y los ajustes de combate existentes.

| Pareja | Diferencia que conviene reconocer |
| --- | --- |
| Normal y Acechador | El Normal se abre si ataca en pareja. El Acechador cambia su ángulo cuando lo mirás y se sacude la lentitud. |
| Emboscador y Corruptor | El primero espera junto a las hojas y actúa por proximidad. El segundo intenta interceptarte y deja una zona peligrosa después de explotar. |
| Cazador y Flashbang | El Cazador necesita verte para recordar tu posición. El Flashbang puede detectarte detrás de una pared y prioriza combates. |
| Kamikaze y Fantasma | El Kamikaze acelera al final de la carrera. El Fantasma se oculta y cambia de dirección. |
| Demoledor y Tempestad | El Demoledor puede encender la mecha frente a un muro. El Tempestad cambia de flanco y su mecha puede acortarse al reactivarse. |

Estas tácticas dependen de la IA activa y las habilidades del mundo. Los perfiles predefinidos ya separan los efectos del Emboscador, el Kamikaze y el Fantasma. Personalizado conserva los efectos elegidos por el administrador. No se agregó una variante ni se modificaron los drops.
