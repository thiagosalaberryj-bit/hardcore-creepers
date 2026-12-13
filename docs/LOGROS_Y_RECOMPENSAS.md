# Hardcore Creepers · 40 logros y recompensas

Borrador de diseño para discutir antes de programar. El catálogo incluye 37 logros públicos y 3 secretos. Los premios se expresan en niveles completos. Cada jugador cobra una sola vez por mundo.

[Ver los conceptos de la portada, las fichas y los trofeos](CONCEPTOS_BESTIARIO.md)

## Etapas de implementación

| Etapa | Alcance | Estado |
|---|---|---|
| 1 | Fichas con barras, comparación de daño en corazones, detalles y progreso de estudio en el Diario | Implementada en desarrollo. [Guía y capturas](BESTIARIO.md) |
| 2 | Portada en píxeles, marcadores del libro, estadísticas personales y navegación de logros | Implementada en desarrollo. [Guía y capturas](BESTIARIO.md#marcadores) |
| 3 | Guardado por jugador, cobro único, niveles completos, objetos e iconos propios | Implementada en desarrollo. Activos los logros 1 a 17. El certificado ya se entrega como libro firmado. |
| 4 | Supervivencia, desafíos de variante, temporizadores y condiciones alternativas según la configuración | Implementada en desarrollo. Se pueden cobrar los logros 18 a 37. La reserva del trofeo se guarda por separado. |
| 5 | Diez trofeos a escala, partículas y placas doradas con contador sincronizado | Pendiente |
| 6 | Los tres secretos, Tempestad dorado, disco original, cuadro y acabado visual del certificado | Pendiente |
| 7 | Pruebas completas en cliente y servidor, partidas existentes, traducciones y balance de premios | Pendiente |

En cada etapa se comprueban las traducciones y las funciones incorporadas. Ninguna etapa pendiente entrega premios en la versión de prueba actual.

## 1. Descubrimiento · 7

| Nº | Logro | Objetivo | Premio propuesto |
|---:|---|---|---|
| 01 | Primeras páginas | Fabricá el bestiario. | +1 nivel |
| 02 | ¿Qué fue eso? | Descubrí tu primera variante especial. | +2 niveles |
| 03 | Naturalista | Descubrí 5 variantes. | +5 niveles |
| 04 | Investigador | Estudiá 3 variantes. | +5 niveles |
| 05 | Especialista de campo | Estudiá 5 variantes. | +10 niveles y 5 esmeraldas |
| 06 | Los conozco a todos | Descubrí las 10 variantes. | +15 niveles y una cabeza de creeper |
| 07 | Experto en explosivos | Estudiá las 10 variantes. | +30 niveles y certificado de maestría |

El Normal cuenta entre las diez fichas. Estudiar exige tres bajas por defecto y respeta el requisito elegido en el servidor.

## 2. Combate · 10

| Nº | Logro | Objetivo | Premio propuesto |
|---:|---|---|---|
| 08 | Primera sangre | Derrotá a tu primer creeper. | +1 nivel |
| 09 | Exterminador | Derrotá a 50 creepers. | +5 niveles y 16 de pólvora |
| 10 | Control de plagas | Derrotá a 100 creepers. | +10 niveles y 32 de pólvora |
| 11 | Enemigo público | Derrotá a 250 creepers. | +15 niveles y 10 esmeraldas |
| 12 | Extinción verde | Derrotá a 500 creepers. | +20 niveles y 3 diamantes |
| 13 | Pesadilla de los creepers | Derrotá a 1.000 creepers. | +30 niveles, 5 diamantes y 64 de pólvora |
| 14 | Desde la otra punta | Derrotá a un creeper desde al menos 50 bloques. Medí la distancia al lanzar el proyectil. | +5 niveles |
| 15 | David contra Goliat | Derrotá a un Demoledor sin llevar armadura durante el combate. | +10 niveles y un libro de Protección contra explosiones IV |
| 16 | Intocable | Derrotá a 10 creepers consecutivos sin recibir daño de ninguna fuente. | +10 niveles y una manzana dorada |
| 17 | Contrarreloj | Derrotá a un creeper con la mecha encendida. | +3 niveles |

## 3. Supervivencia · 10

| Nº | Logro | Objetivo | Premio propuesto |
|---:|---|---|---|
| 18 | Por los pelos | Sobreviví a una explosión de creeper con medio corazón, sin activar un tótem. | +10 niveles y 2 manzanas doradas |
| 19 | ¡Mis oídos! | Sobreviví hasta que termine el efecto de un Flashbang. | +2 niveles |
| 20 | A oscuras | Derrotá a un Fantasma mientras sufrís oscuridad. | +8 niveles y 5 esmeraldas |
| 21 | Tierra contaminada | Pasá 10 segundos seguidos dentro de una nube de Corruptor y sobreviví. | +5 niveles y una manzana dorada |
| 22 | A corazón lleno | Recuperá toda tu vida después de perder corazones por la explosión de cualquier creeper, sin morir en el intento. | +5 niveles |
| 23 | Pararrayos | Sobreviví a cinco cargas que te alcancen del mismo Tempestad. | +10 niveles y 2 diamantes |
| 24 | Antibombas | Activá un tótem de inmortalidad por la explosión de un creeper. | +5 niveles y un tótem de inmortalidad |
| 25 | Una noche movida | Sobreviví a explosiones de tres variantes distintas durante una misma noche. | +8 niveles y un libro de Caída de pluma IV |
| 26 | ¿Otra vez vos? | Morí cinco veces por la misma variante. En mundos con muerte permanente, sobreviví cinco veces con dos corazones o menos frente a esa variante. | +3 niveles |
| 27 | Superviviente | Sobreviví a 100 explosiones de creepers. | +20 niveles y 15 esmeraldas |

Para acumular explosiones sobrevividas hay que recibir daño o empuje y seguir vivo cinco segundos después. Cada explosión cuenta una sola vez. El 22 tiene su propia condición. Se inicia cuando la explosión resta vida real y se completa al volver a la vida máxima por cualquier método. No hay límite de tiempo. Morir cancela el intento.

## 4. Desafíos de variante · 10

Cada uno entrega el trofeo de la variante indicada, además de los niveles. La idea es que se pueda ganar por habilidad aunque todavía falten bajas para completar la ficha.

| Nº | Variante | Logro | Objetivo | Niveles |
|---:|---|---|---|---:|
| 28 | Normal | Viejo conocido | Derrotá a 25 normales. | +5 |
| 29 | Acechador | Te vi venir | Derrotalo durante el flanqueo o hasta 3 segundos después. | +8 |
| 30 | Emboscador | Emboscada fallida | Derrotalo en los 10 segundos posteriores a que abandone su escondite entre las hojas. | +8 |
| 31 | Demoledor | Demolición controlada | Derrotalo mientras tiene la mecha encendida. | +12 |
| 32 | Cazador | El cazador cazado | Dejá que te detecte, cortá su línea de visión y derrotalo en los 10 segundos desde que inicia la búsqueda. | +10 |
| 33 | Kamikaze | Frenada de emergencia | Derrotalo durante su embestida o en los 2 segundos posteriores. | +10 |
| 34 | Fantasma | Cazafantasmas | Derrotalo mientras está invisible. | +12 |
| 35 | Corruptor | Antídoto | Recibí un efecto de su nube, salí y eliminá los efectos de esa nube tomando leche antes de 10 segundos. Sobreviví otros 5 segundos fuera. | +10 |
| 36 | Tempestad | Dios del trueno | Derrotalo con sus cinco cargas acumuladas. | +15 |
| 37 | Flashbang | A ciegas | Derrotá a otro creeper mientras seguís deslumbrado. | +12 |

### Reglas de los temporizadores

- El Emboscador deja de esperar cuando recibe un golpe, el jugador se acerca a 7 bloques o se agota la espera. El reloj del desafío empieza al salir de esa espera. El golpe que lo saca de su escondite también vale si es letal.
- El Cazador busca durante 5 segundos por defecto. La ventana de 10 segundos continúa si recupera la vista del jugador. El desafío no cambia su IA.
- Mostrar una cuenta regresiva discreta sobre la barra rápida. Guardar el par jugador y criatura, con 200 ticks para 10 segundos. El mismo encuentro no puede reiniciar el reloj.
- El Corruptor deja la nube después de explotar. El reloj de Antídoto comienza al recibir el primer efecto de esa nube. No hace falta un segundo Corruptor. Hay que comprobar que la leche quite al menos un efecto atribuible a esa nube.
- Si la configuración desactiva la táctica de los logros 29, 30, 32 o 33, el destello del 19 o 37, la oscuridad del 20 o todos los efectos de la nube del 35, el libro pide cinco bajas de la variante correspondiente. El 21 aplica la misma alternativa cuando la duración efectiva queda por debajo de 202 ticks.

## 5. Secretos aprobados · 3

Ocultar título, condición y premio hasta conseguirlos. Mostrar solamente tres casillas con interrogaciones en el libro. Las pistas siguientes son opcionales.

| Nº | Secreto | Objetivo | Premio propuesto | Pista |
|---:|---|---|---|---|
| 38 | Lado B | Conseguí que una flecha de esqueleto dé el golpe final a un creeper especial que te estaba persiguiendo. | +10 niveles y el disco original «Último siseo» | A veces el mejor músico del mundo tiene huesos. |
| 39 | Foto de familia | Con el bestiario en la mano, mantené a tres variantes especiales distintas a 12 bloques o menos durante 5 segundos y sobreviví. | +15 niveles y un cuadro exclusivo con las diez variantes | Para la foto tienen que salir todos juntos. |
| 40 | Museo de la pólvora | Reclamá tus diez trofeos, colocá uno de cada tipo a 8 bloques o menos de vos y abrí el bestiario en medio de la colección. | +20 niveles y un Tempestad dorado con detalles eléctricos | Diez pedestales y un libro abierto. |

El disco se suma al botín habitual. Para el secreto 38, gana el jugador perseguido al morir el creeper. El 40 exige los diez desafíos propios y diez trofeos distintos colocados. Mover un trofeo no elimina un logro ya obtenido.

## 6. Objetos y presentación

### Libro con portada fija

La portada de 16 × 16 píxeles muestra de frente la tapa verde bosque y la cara de creeper verde lima. Conserva el lomo de cuero marrón, el papel crema y la cinta lima. La portada se conserva del 0 al 100 %. Los iconos de logro usan modelos propios solo para la interfaz.

### Atributos y daño estimado

Conservar el libro abierto, el modelo de la izquierda y las cuatro pestañas. Desde la primera derrota, acompañar los valores de vida, velocidad, potencia y mecha inicial con barras de diez segmentos. Cada barra compara ese atributo con el valor más alto entre las diez variantes para el perfil y la dificultad actuales. Una mecha más larga representa más tiempo para reaccionar. Los números conservan su precisión. Un botón «Detalles» permite consultar tamaño, detección, multiplicador de daño, cancelación de la mecha y penetración.

En «Daño estimado», mostrar cuántos corazones perderías a 3, 5 y 8 bloques en terreno abierto. Ofrecer «Tu equipo» y «Sin armadura». Conservar la tabla «Distancia / Daño / Te quedan» para todas las variantes y cantidades de daño. Usar un solo icono junto a cada cifra y mostrar la vida actual.

Ejemplo ilustrativo con 20 corazones actuales y sin absorción.

| Distancia | Daño | Te quedan |
|---|---:|---:|
| 3 bloques | 32 ♥ | Letal |
| 5 bloques | 19,5 ♥ | 0,5 ♥ |
| 8 bloques | 6 ♥ | 14 ♥ |

Calcular «Letal» antes de redondear si el golpe agotaría tu vida y absorción actuales, sin contar un tótem. Si sobrevivís con menos de una décima, mostrar «< 0,1 ♥». Identificar la absorción adicional con corazones amarillos. En el Diario, acompañar el número de bajas con una barra hacia el requisito de estudio. Al completarla, el contador sigue subiendo.

La cuenta se haría con las reglas de daño del servidor, el perfil, la dificultad, los atributos de la variante, la distancia, la armadura, sus encantamientos y los efectos del jugador. Suponer una explosión directa sin escudo ni cobertura. Separar los rayos, nubes y otros efectos posteriores. Avisar si otra modificación puede alterar el resultado. Las cifras de las imágenes son ilustrativas.

### Trofeos colocables

- Registrar diez bloques decorativos y una edición dorada, cada uno con su objeto de inventario. Compartir la geometría del pedestal y el código de dibujo.
- Diez bases iguales de piedra oscura con placa de oro envejecido, remaches y letras oscuras. Las miniaturas conservan sus colores originales y se orientan al colocarlas. La única figura completamente dorada es el Tempestad de «Museo de la pólvora». El Tempestad común sigue verde con electricidad celeste.
- Usar el modelo que Minecraft ya tiene cargado, como en el bestiario. Dibujar la miniatura sobre el pedestal sin invocar una criatura. La figura queda quieta, sin IA, daño, sonidos de combate ni cuenta para el límite de criaturas.
- Partículas locales de baja frecuencia cerca del jugador. Por ejemplo, chispas amarillas para el Acechador, llamas de alma para el Fantasma, polvo violeta para el Corruptor y electricidad para el Tempestad. Respetar los ajustes gráficos.
- La placa muestra siempre el nombre traducido arriba y las bajas de esa variante abajo. Medir el texto con la fuente activa. Si no entra «1.234 bajas», quitar la palabra y conservar «1.234». Para cifras de cinco dígitos o más usar «12,3 mil», «1,2 M» o «1,2 mil M» según corresponda. Truncar a una decimal para evitar anticipar hitos. Al apuntar, mostrar el nombre, el dueño y la cifra exacta, por ejemplo «12.345 bajas». Respetar el idioma del jugador y el singular.
- Propuesta para multijugador. Vincular cada premio a quien lo ganó. El servidor actualiza las placas desde su diario con cada nueva baja, incluyendo las anteriores al premio. Los visitantes ven la misma cifra. Al mover el bloque, recargar la zona o desconectarse el dueño se conservan la identidad y el último total. Ambos Tempestad comparten contador.

Escalas propuestas para las figuras, relativas al trofeo Normal. El Flashbang comparte tamaño con el Normal en el mundo. Solo su miniatura se reduce para distinguirlos. El Tempestad dorado conserva la altura del común.

| Figura | Escala | Figura | Escala |
|---|---:|---|---:|
| Fantasma | 55 % | Kamikaze | 110 % |
| Acechador | 65 % | Cazador | 120 % |
| Emboscador | 85 % | Corruptor | 130 % |
| Flashbang | 95 % | Tempestad | 150 % |
| Normal | 100 % | Demoledor | 180 % |

### Disco original «Último siseo»

Componer una pista propia de unos 2 minutos. Empezar con percusión de madera y notas suaves, introducir un siseo rítmico grabado o sintetizado por nosotros y desarrollar una melodía de campanas con un final de tormenta. Evitar sonidos que se confundan con avisos reales durante el juego. Registrar el disco para la tocadiscos de Minecraft 1.21.1, con portada, título y créditos. Música pendiente de composición.

### Certificado y cuadro

El certificado muestra nombre del jugador, día, bajas, muertes y perfil activo al reconocer el estudio completo. El cuadro sería una ilustración original para la sala de trofeos. No otorgan ventajas de combate.

## 7. Libro, avances y cobro

- Tres marcadores laterales sobre el libro actual. Verde para Bestiario, dorado para Logros y rojo para Estadísticas.
- En Logros, mostrar total sobre 40, progreso por categoría, secretos ocultos y cantidad de premios pendientes. Cada ficha incluye requisito, avance, dificultad y premio. Integrar una pestaña propia en los avances de Minecraft.
- En Estadísticas, resumir bajas, muertes, variante más derrotada, encuentros y trofeos obtenidos. Mantener el detalle individual en cada ficha.
- Clasificar como avance los objetivos sencillos, desafío los de habilidad y legendario los hitos mayores. Usar principalmente niveles en los sencillos, niveles y objetos vanilla en los intermedios, y coleccionables exclusivos en los especiales.
- Cobro manual por defecto. El servidor valida el logro y entrega niveles completos conservando la fracción de barra. Si falta espacio, dejar todo el premio pendiente. Impedir el doble cobro al repetir clic, reconectar, morir o cambiar de libro.
- Guardar por jugador y mundo el avance, la fecha, el estado de cobro y la recompensa pendiente. Reconocer el historial del diario cuando demuestre un objetivo. Los desafíos que necesiten una secuencia de eventos empiezan a medirse desde la actualización.
- Configuración del servidor para activar premios, ajustar niveles y requisitos, habilitar objetos y trofeos, elegir cobro automático y excluir creativo y laboratorio por defecto. Si se desactivan trofeos, proponer que Museo de la pólvora se complete al reunir los diez desafíos y abrir el libro.
- Revisar la economía antes de programar. Los niveles completos valen más a niveles altos. Las cifras de esta lista son propuestas y se acumulan entre categorías. Los premios exclusivos se obtienen a través del libro, sin añadir drops especiales a los creepers.
