# Hardcore Creepers 2.2.0 · The Unpredictable Update

**Para retomar en otra sesión** · [Estado, decisiones y próximos pasos](CONTINUIDAD_2.2.0.md). La noche del horizonte está en prueba jugable.

**Diseño en revisión** · Título provisional · Base publicada 2.1.0 · Rama de trabajo `codex/world-events` · Minecraft 1.21.1 · NeoForge

El jugador debería poder reconocer un peligro por el entorno, aprender a sobrevivir y llevarse una habilidad inspirada en lo que acaba de superar. Se mantienen el creeper normal y las diez variantes especiales.

**Estado real.** El calendario de fase 2 registra encuentros. La [fase 3](pruebas/2.2.0-fase-3.md) agrega las nueve fichas ilustradas, el historial y la aplicación de encantamientos desde el libro. La [fase 4](pruebas/2.2.0-fase-4.md) incluye Tormenta de arena con Vendaval, [Bosque de sombras con Zancada](pruebas/bosque-de-sombras.md), [Niebla tóxica con Estela tóxica](pruebas/niebla-toxica.md), [Visitantes con Velo espectral](pruebas/visitantes.md), [Oscuridad profunda con Hilo de almas](pruebas/oscuridad-profunda.md) y [La tormenta eterna con Cadena de tormenta](pruebas/tormenta-eterna.md). [La noche del horizonte](pruebas/noche-del-horizonte.md) incorpora Dominio gravitatorio y la Singularidad contenida. Quedan pendientes La luna rota y completar El colapso, incluidos sus encantamientos y reliquias. Las simulaciones del calendario no habilitan premios.

**Fase 1 implementada en desarrollo.** Avisos, probabilidad de estreno, contornos y árbol de avances. Consultar la [prueba local](pruebas/2.2.0-fase-1.md). El gas del Corruptor y el rastro del Cazador ya estaban en 2.1.0.

## Resumen de la 2.2.0

- **Desbloqueos.** El chat anuncia «Nueva variante desbloqueada» en su color sin revelar el nombre. El día del estreno se favorece en los sorteos naturales, desde un 50 % para las primeras hasta un 10 % para Singularidad. El área de un evento usa su propio reparto.
- **Contornos.** Cazador y Kamikaze visibles en rojo a la vista hasta 32 bloques. Tras una pared, solo si hay amenaza inmediata para el jugador a un máximo de 6 bloques y 3 de desnivel. Evitar que la base muestre las cuevas de abajo.
- **Nueve fenómenos.** Cinco normales ligados al entorno, dos legendarios globales y dos excepcionales. Uno activo por vez. Ensayar intervalos de 5 a 10 días con condiciones de lugar, actividad y progresión. La supervivencia se acredita por participante, sin exigir bajas.
- **Bestiario → Fenómenos.** Registrar señales, encuentros, muertes y victorias. La primera supervivencia enseña el encantamiento y permite aplicarlo una vez gratis. Solo el bestiario aplica y mejora estos nueve poderes. Ver [costes por pieza](#cómo-conseguirlos-y-mejorarlos).
- **Cuatro reliquias.** Cada legendario y excepcional ofrecerá además una miniatura animada de un bloque. Cada encuentro presenciado da derecho a otra copia del cuadro del fenómeno en el bestiario.
- **Primera prueba completa.** Validar los cambios de variantes, el calendario y Tormenta de arena de principio a fin, incluida la aplicación de Vendaval. Probar aparte [Hilo de almas](#hilo-de-almas) en una cueva con varios pisos antes de cerrar sus controles.
| Cómo leer la guía | Qué implica al implementar |
| --- | --- |
| Decisión | Mantener la intención, las combinaciones de variantes y las restricciones indicadas. |
| Propuesta de prueba | Primer valor o comportamiento para evaluar en una copia. Incluye porcentajes, topes, tiempos, fases, textos, tamaños alternativos y nombres provisionales. Dejarlo ajustable. |
| Base actual | Comportamiento comprobable en los archivos del proyecto. Conservar los ajustes del mundo y el progreso. |
| Pendiente | Decisión que requiere ver la prueba o validar el balance antes de cerrar la versión. |

**Secciones** · [Calendario](#calendario) · [Apariciones](#apariciones) · [Cambios permanentes](#cambios-permanentes) · [Eventos normales](#eventos-normales) · [Legendarios](#legendarios) · [Excepcionales](#excepcionales) · [Diario y premios](#diario-y-premios) · [Encantamientos](#encantamientos-de-evento) · [Compatibilidad](#compatibilidad) · [Pruebas](#pruebas)

## Mapa de la actualización

| N.º | Evento · nombre en inglés propuesto | Tipo y contexto | Protagonistas | Primera oportunidad orientativa | Encantamiento y reliquia, si corresponde |
| --- | --- | --- | --- | --- | --- |
| 1 | Tormenta de arena · Sandstorm | Normal · zonas cálidas, día | Demoledor y Kamikaze | Día 10 | Vendaval |
| 2 | Bosque de sombras · Forest of Shadows | Normal · bosques y taigas | Acechador y Emboscador | Día 4, sujeto al primer sorteo | Zancada |
| 3 | Niebla tóxica · Toxic Mist | Normal · pantanos y selvas | Corruptor y Cazador | Día 15 | Estela tóxica |
| 4 | Visitantes · Visitors | Normal · casa, noche | Fantasma | Día 18 | Velo espectral |
| 5 | Oscuridad profunda · Deep Darkness | Normal · cuevas | Flashbang y Fantasma | Día 18 | Hilo de almas |
| 6 | La tormenta eterna · The Eternal Storm | Legendario · global, día | Solo Tempestad | Día 24 | Cadena de tormenta + Núcleo de tormenta |
| 7 | La noche del horizonte · The Event Horizon | Legendario · global, noche | Solo Singularidad | Día 27 | Dominio gravitatorio + Singularidad contenida |
| 8 | La luna rota · The Shattered Moon | Excepcional · global, luna llena | Una variante favorecida por fase | Día 30 y dos eventos distintos sobrevividos | Filo lunar + Fragmento lunar |
| 9 | El colapso · The Collapse | Excepcional · global, atardecer y noche | Solo Tempestad y Singularidad | Día 50 y ambos legendarios sobrevividos | Impacto sísmico + Núcleo del colapso |

Las fechas del 1 al 5 reflejan el último desbloqueo de sus protagonistas con los valores originales. El día de desbloqueo habilita una posibilidad. El lugar, la actividad y el calendario deciden cuándo ocurre. Si se cambia la progresión, calcular con las fechas reales del mundo. Los eventos 6 y 7 esperan tres días desde el desbloqueo real de su variante como punto de partida. Mantener los mínimos del 8 y del 9.

**Límites del diseño**

- Un solo evento activo por vez en la primera versión. Cada pareja tiene un único inicio, área, presupuesto de apariciones y final. El colapso se diseña por separado y se prueba después de los dos legendarios. La luna rota cambia de fase sin iniciar eventos secundarios.
- En los normales aumenta mucho la presencia de los protagonistas. Puede haber otras variantes elegibles. Los legendarios individuales son exclusivos. La única pareja exclusiva es la de El colapso.
- Sobrevivir alcanza. No exigir bajas, un bioma especial en los globales ni haber visto el cielo. Al terminar vuelve la normalidad, sin explosión final obligatoria ni oleada de castigo. Las bajas conservan la experiencia y la pólvora habituales.
- El cielo cobrizo intenso corresponde a Tormenta de arena. Quedan fuera el meteorito, el cráter, las mechas de fuego y la cuenta regresiva.

## Fase 2 · motor de eventos en pruebas

El [motor del servidor](../src/main/java/ar/hardcorecreepers/core/WorldEvents.java) integra el [calendario](../src/main/java/ar/hardcorecreepers/core/EventCalendar.java), la [actividad personal](../src/main/java/ar/hardcorecreepers/core/EventActivity.java) y las [condiciones de los nueve tipos](../src/main/java/ar/hardcorecreepers/core/WorldEvent.java). El calendario natural se habilita expresamente en una copia de prueba. En fase 4, ocho fenómenos modifican el combate. Los cinco eventos regionales y La tormenta eterna entregan créditos de encantamiento. Consultar las [pruebas de recompensas de Tormenta](pruebas/tormenta-eterna.md#recompensas).

La [prueba de fase 2](pruebas/2.2.0-fase-2.md) verificó la continuidad en dos ejecuciones del servidor dedicado con dos participantes simulados. Falta comprobar partidas con usuarios reales y ajustar el ritmo de los sorteos.

## Calendario

### Tres medidas de tiempo

1. **Progresión compartida.** Seguir el calendario del mod. El día 1 arranca en el tick 0 y un día son 24.000 ticks de Minecraft. Sirve para desbloqueos y para espaciar los eventos. Dormir puede adelantar el calendario. El tiempo real con el mundo cerrado no cuenta.
2. **Hora, luna y entorno.** El estado actual del Overworld determina si hay amanecer, atardecer, luna llena o tiempo suficiente para jugar la escena. Una noche salteada no dispara todas sus oportunidades al despertar.
3. **Actividad individual.** Contar ticks de juego y distancia realmente recorrida. Dormir, adelantar la hora, teletransportarse o estar desconectado no concede minutos de exploración. Los contadores se guardan por jugador y mundo.

### Casa, viaje y cuevas

| Contexto | Detección y propuesta inicial |
| --- | --- |
| Casa habitual | La cabecera de la primera cama que colocaste en el Overworld fija el centro. Radio horizontal de **128 bloques inclusive**. En un mundo anterior aceptar la cama de reaparición válida. Una cama ajena o de aldea cercana no te asigna casa. |
| Cambio de base | Otras camas sirven de campamento. Permitir elegir la habitual desde el libro y consultar cuál está vinculada. Una cama descargada queda pendiente de comprobación. Romper la habitual invalida solo la estancia de esa base. |
| Permanencia | Acumular **12.000 ticks activos, unos 10 minutos**, como primer ensayo para Visitantes. Construir, fabricar y usar cofres cuentan. Una salida corta pausa el contador. Volver conserva lo acumulado. |
| Borde | Probar una franja de pausa entre 129 y 144 bloques y exigir 30 segundos más allá antes de declarar viaje. Evitar oscilaciones y sorteos repetidos al cruzar el límite. |
| Viaje | **36.000 ticks activos, unos 30 minutos, o 1.000 bloques a pie**, lo primero que ocurra. Sumar caminar, correr y sigilo. Excluir saltos por portales y teletransportes. Sin cama también se puede explorar. |
| Bioma | Separar el avance de viaje de la familia donde está el jugador. Cambiar de bioma conserva la distancia. Para elegir la escena probar 2–5 minutos de presencia y varios sectores distintos en esa familia. Cruzar un río por menos de 45 segundos solo pausa la permanencia local. |
| Cueva | Probar 6.000 ticks activos bajo tierra, sin vista directa del cielo, con terreno natural encima. Distinguir una cueva de un techo construido. Una mina a más de 32 bloques por debajo de la cama tiene prioridad sobre casa. La actividad subterránea puede habilitar su propia oportunidad aunque se mine en poco espacio. |
| Inactividad | Probar una comprobación cada 20 ticks y pausa tras 90 segundos sin acciones o movimiento voluntario. Excluir tiempo muerto, creativo, espectador y desconexión. Evitar que una cinta de transporte o un circuito automático acumulen avance. |

**Ejemplo de continuidad.** Recorrés 500 bloques por la sabana, volvés, cerrás el mundo y otro día recorrés 500 en un bosque. Ya hay una oportunidad de viaje. Si seguís en el bosque y se cumplen sus condiciones, puede tocar Bosque de sombras. No hay que volver al primer bioma. Si todavía falta la fecha del sorteo, el avance queda disponible.

**Consumo propuesto.** Guardar como máximo una oportunidad por contexto. Consumir el tiempo y la distancia de viaje juntos al iniciar un evento de viaje. Visitantes consume la estancia de casa. Oscuridad profunda consume su estancia subterránea. Un global conserva los contadores locales. Un candidato descartado por horario, configuración o falta de espacio no gasta progreso. Evitar que una estancia en la mina sume a la vez como permanencia en casa.

### Cómo conservar la sorpresa

**Objetivo de balance** · En mundos con actividad variada, apuntar a un evento cada **5–10 días de juego en promedio**, con una referencia central de 7,5 días. Medir los intervalos reales entre comienzos. La espera puede ser mayor si faltan condiciones.

1. Al iniciar el seguimiento y después de cada comienzo natural, sortear una fecha compartida de 5 a 10 días más adelante. Guardarla. No tirar dados cada tick, jugador, cama o reconexión.
2. Llegada la fecha, formar candidatos realmente jugables. Revisar contexto, fase del día, tiempo restante, configuración, variantes disponibles, descanso y espacio. Agrupar jugadores que comparten zona. Los globales pueden entrar aunque nadie esté de viaje o en casa.
3. **Propuesta de prueba.** Dar a las ventanas especiales del día una oportunidad antes de ocupar la fecha con un normal. Evaluar al amanecer y al atardecer según corresponda. Si se reserva una noche, comprobar de nuevo sus condiciones al empezar. Evitar que elegir siempre el primer normal por la mañana vuelva imposibles las noches.
4. Para los normales elegir entre opciones válidas con más peso para las menos vistas y penalización a la última jugada. Probar un descanso de tres días por zona y tipo. Si no hay candidatos, conservar la fecha vencida y esperar la siguiente ventana válida. Evitar otra tirada de baja probabilidad sobre todos los normales después de esperar los 5–10 días.
5. Como ensayo, 5 % por ventana elegible para cada legendario y diez ciclos de descanso compartido entre ambos. Para La luna rota, el borrador anterior sugería 8 % por luna llena elegible. Comparar su frecuencia efectiva con la de los legendarios. El colapso debe ser el más raro. El primer ensayo usa un 1 % por ventana válida, pendiente de balance. Un fallo de un evento raro deja disponibles los demás candidatos.
6. Guardar la ventana ya evaluada, la elección y los descansos. Si nadie califica, reintentar en otra ventana. Un reinicio, varios jugadores juntos o mover la cama no multiplican las tiradas. Un evento forzado de prueba no altera el sorteo natural.

**Validación del ritmo.** Comparar mundos nuevos y avanzados, con y sin sueño, jugadores de base y exploradores, uno y varios participantes. Registrar intervalos, cuántos candidatos se descartaron y por qué, oportunidades de luna llena y frecuencia por tipo. Si abundan los intervalos largos, revisar primero las condiciones y el orden del sorteo. Si los legendarios son prácticamente inaccesibles, ensayar después de diez fallos elegibles un punto porcentual adicional por fallo hasta el 15 %. Excluir a los excepcionales de esa ayuda inicial.

## Apariciones

Cada fenómeno debe mejorar temporalmente las habilidades de sus protagonistas. La mejora debe ser reconocible en el combate y dar al jugador una forma de reaccionar. El reparto de apariciones y la ambientación acompañan a esas habilidades. En la primera prueba de arena, el salto levanta un tornado y la explosión genera humo desplazado por el viento.

### Quién aparece y en qué cantidad

Separar la **proporción** de cada variante de la **cantidad** de encuentros. Subir únicamente los pesos de una variante durante el día puede dejar un evento sin enemigos. Habilitar intentos controlados con luz natural desde el primer ensayo jugable.

| Caso | Distribución inicial para probar entre los nuevos creepers gestionados |
| --- | --- |
| Tormenta de arena | Dos tercios de Kamikazes y un tercio de Demoledores. |
| Bosque de sombras y Niebla tóxica | 35 % por protagonista y 30 % repartido entre los demás elegibles según sus pesos. |
| Visitantes | 70 % Fantasma cuando es elegible, respetando el mínimo de normales, y el resto según el mundo. Los intentos adicionales junto a la casa son exclusivamente Fantasmas protegidos contra daño a bloques. |
| Oscuridad profunda | 40 % Flashbang y 40 % Fantasma en cuevas cuando son elegibles. El resto se reparte proporcionalmente y se respeta el mínimo de normales. |
| Legendario individual | 100 % del protagonista durante la ventana. |
| La luna rota | Probar 50 % de la variante anunciada y repartir el resto. Reemplazar la bonificación al cambiar de fase. |
| El colapso | Aproximadamente mitad Tempestad y mitad Singularidad. No introducir una tercera variante. |

- **Perfil y filtros.** Las cuotas son objetivos estadísticos. En los eventos no exclusivos respetar el mínimo de Normal cuando corresponda y ajustar las cuotas en proporción. Mantener los pesos relativos restantes. En los exclusivos filtrar primero por protagonistas válidos y omitir un intento incompatible. Respetar desactivaciones, pesos explícitamente nulos, progresión, dificultad pacífica, reglas de aparición, protecciones de otros mods y límite de criaturas.
- **Día y noche.** Permitir apariciones en superficie iluminada por el sol durante los eventos que admiten día. Mantener la protección de viviendas e interiores, puntos de reaparición y zonas cuidadas por el jugador. Evitar colocar enemigos a la vista inmediata, dentro de bloques, en el aire o sin una ruta razonable. No cargar sectores lejanos para cumplir una cuota.
- **Globales.** Alcanzan a los jugadores en el Overworld, incluso en cuevas, montañas, bosques y praderas. Una preferencia natural de bioma no impide participar. Priorizar ubicaciones válidas cercanas a la altura real del jugador. En cuevas buscar suelo y espacio donde se pueda jugar el encuentro. Un veto explícito del servidor prevalece. Si un sitio es inseguro, omitir ese intento y conservar la participación.
- **Cantidad de prueba.** Empezar con grupos pequeños y medir vivos cercanos antes de agregar otros. Escalar solo los intentos adicionales según el perfil, por ejemplo Vanilla 70 %, Avanzado 100 %, Hardcore 130 % y Personalizado configurable. Compartir el límite entre jugadores cercanos. No acumular intentos fallidos para soltarlos juntos.
- **Identidad.** Conservar los creepers anteriores, otros monstruos y las invocaciones de otros mods o del laboratorio. Asociar cada refuerzo a su evento. Al final retirar bonificaciones temporales y detener los intentos adicionales. Resolver de forma segura saltos, mechas y peligros ya anunciados.
- **Propuesta para locales.** Delimitar la zona al empezar y mostrar cuándo se abandona. Probar una tolerancia de 15 segundos para cruces accidentales. Si sale el último participante y no vuelve, retirar el fenómeno local sin conceder victoria por escapar. Otro jugador que sigue dentro puede terminarlo. Durante una desconexión guardar la fase y comprobar la ventana antes de reanudar.

## Cambios permanentes

### Día de estreno

**Base.** [VariantProfiles.chances](../src/main/java/ar/hardcorecreepers/core/VariantProfiles.java) calcula el mismo reparto para Hábitat y las apariciones. En 2.1.0 duplicaba el peso relativo durante dos días. En 2.2.0 se usa la tabla siguiente por defecto. El 9 % de `minimumNormal` es el mínimo del creeper normal cuando es elegible. Cada especial tiene una probabilidad local distinta.

**Regla de estreno.** El día de desbloqueo del mundo, reservar a la nueva variante una proporción de todos los sorteos naturales de creeper elegibles. Un 9 % que pasa a 50 % equivale a 50 de cada 100 en promedio. No crear entidades extra ni convertir las que ya están en el mundo. Avisar por chat con el color de la variante y marcar «Estreno hoy» en Progresión sin revelar la ficha.

| Objetivo inicial | Variantes |
| --- | --- |
| 50 % | Acechador, Emboscador |
| 35 % | Flashbang, Kamikaze |
| 25 % | Demoledor, Cazador, Corruptor |
| 20 % | Fantasma |
| 15 % | Tempestad |
| 10 % | Singularidad |

- Probar estos objetivos como mínimos en Avanzado. Son agresivos al principio, cuando la curva de referencia del día 3 solo reserva un 7 % al conjunto de especiales. Comparar 35 % y 50 % en mundos nuevos. Permitir ajustar o apagar el estreno por perfil.
- Calcular primero el reparto habitual. Si ya supera el objetivo, conservarlo. Tomar la diferencia de los demás en proporción a su parte disponible, protegiendo el mínimo del normal. Nunca activar un peso local cero. En estrenos simultáneos limitar la suma de los incrementos al margen disponible hasta un 50 % conjunto y repartirla proporcionalmente a lo solicitado.
- Al cambiar de día vuelve el reparto habitual. En el TOML del servidor, `progression.debutDay = true` sustituye el multiplicador clásico. Usar false para recuperar el sistema anterior. `bonusDays = 0` o `newVariantWeight = 1` desactiva ambas bonificaciones. El control de avisos es `notifications`. El reloj del mundo determina el estreno. Al saltar fechas se anuncian los desbloqueos cruzados y se aplica solo el reparto de destino.
- En el área de un fenómeno prevalece su reparto. Fuera continúa el estreno. No acumular ambos ajustes. Hábitat debe mostrar el porcentaje efectivo y el motivo del cambio. No prometer un encuentro si faltan condiciones físicas para aparecer.

### Contornos del Cazador y del Kamikaze

**Base.** [Cazador](../src/main/resources/data/hc4/function/variant/cazador.mcfunction) y [Kamikaze](../src/main/resources/data/hc4/function/variant/kamikaze.mcfunction) en la 2.1.0 nacían con `Glowing:1b`. El brillo permanente revela cuevas bajo una casa.

**Fase 1.** Cada cliente calcula la visibilidad. El servidor sincroniza el objetivo en peligro. Se retira la marca de brillo permanente al cargar ejemplares antiguos sin borrar efectos temporales de brillo. Se conserva el color de equipo.

| Situación desde la cámara | Contorno propuesto |
| --- | --- |
| Se ve la cabeza o el torso sin obstáculos opacos | Visible hasta 32 bloques de distancia real. Probar vidrio, hojas y vallas. |
| Tras una esquina o pared | Solo si está a 6 bloques o menos, con desnivel máximo de 3 y amenaza inmediata para ese jugador. Exigir persecución activa del Cazador o salto o mecha del Kamikaze. |
| Cueva bajo la base, enemigo lejano u oculto sin atacar | Sin contorno. Los sonidos de peligro siguen funcionando. |

En `hardcore-creepers-client.toml`, usar `threatOutline` con NEARBY (peligro cercano, predeterminado), VISIBLE (solo a la vista) o ALWAYS (brillo permanente). El cliente reutiliza las consultas de visión de cada tick. Aplicar también durante futuros eventos. Pendiente de prueba con dos jugadores.

### Regresión de la 2.1.0

- **Corruptor.** Conservar [gas](../src/main/java/ar/hardcorecreepers/core/CorruptorGas.java), calavera, sonido, alcance y efectos configurables. Comparar una detonación ordinaria con Niebla tóxica. Verificar que el borde de la nube se distingue con partículas mínimas y que se mantienen Tierra contaminada y Antídoto.
- **Cazador.** Conservar el [rastro](../src/main/java/ar/hardcorecreepers/core/HunterTrail.java), el aviso y la posibilidad de escapar. En Niebla tóxica probar un alcance mayor sin seguimiento perfecto. Tres intentos al 85 % superan el 99 % de éxito acumulado con rastro válido. Empezar con dos al 50 % y medir cuántos jugadores logran despistarlo.

### Tempestad · daño base de los rayos

**Decisión.** Aumentar el daño de las descargas propias del Tempestad también fuera de eventos. En El colapso subirlo todavía más. Mantener el aviso, el tiempo para reaccionar, la atribución al Tempestad y la protección de construcciones. No cambiar los rayos naturales del mundo ni los de otros mods.

**Ensayo.** El golpe de persecución de [Bestiary.stormHit](../src/main/java/ar/hardcorecreepers/core/Bestiary.java) parte de 1 punto de daño antes de mitigación. Probar +20 % de base. Comparar sin armadura, con armadura y con el modpack. Separar el daño de una carga del efecto visual de un relámpago ambiental. Evitar que se cobre dos veces el mismo impacto.

## Eventos normales

En los cinco encuentros regionales, la primera victoria enseña el encantamiento y cada victoria da una aplicación inicial gratuita. Presenciar cualquier fenómeno basta para retirar su cuadro.

### 1. Tormenta de arena

> El viento levanta arena. Mirá dónde saltan los Kamikazes y salí del humo.

**Condiciones.** Viaje acumulado y estancia en desiertos, sabanas o tierras baldías, incluidas sus variantes cálidas compatibles. Día con tiempo suficiente para una escena de 3–5 minutos. Demoledor y Kamikaze disponibles. No exigir que haya arena justo bajo el jugador, para que el fenómeno funcione también en sabanas.

**Refuerzos.** En la zona activa solo se sortean Kamikazes y Demoledores. Los refuerzos siguen la secuencia Kamikaze, Kamikaze, Demoledor. Si solo se admite uno, sale ese. Se guarda el turno después de una aparición válida. Hay un intento cada 7, 5 o 4 segundos en Vanilla, Avanzado o Hardcore. Personalizado usa 5 segundos. Con siete creepers cerca se frenan los refuerzos. Se conservan los enemigos anteriores.

**Entorno.** Recuperar el cielo rojo cobrizo intenso de la prueba aprobada, con nubes teñidas en armonía, sol filtrado y cortinas de polvo que avanzan en una dirección reconocible. Evitar el aro violáceo y las líneas de partículas en el cielo. Con efectos reducidos, preservar el horizonte y la zona de aterrizaje.

- **Kamikaze.** Cada salto levanta un pequeño tornado de arena en el punto de despegue. Mantener la estela de fuego y el aviso del aterrizaje. El remolino levanta arena en espiral, se inclina con el viento y emite un silbido. Empuja una vez hacia el costado sin levantar al jugador ni arrancar bloques.
- **Demoledor.** Su explosión deja una nube espesa de humo negro y arena durante 8–12 segundos de prueba. El viento desplaza y disipa el humo. El latido y la silueta del siguiente enemigo deben seguir siendo identificables. Mantener las reglas de daño del mundo.

**Decisión y cierre.** Moverse de costado al salto y buscar el lado despejado por el viento. Al terminar se aclara el cielo, cesan los refuerzos y se disipan los remolinos. Respetar los saltos que ya empezaron.

**Paisaje del diario.** Un remolino levanta arena entre las dunas bajo un sol cobrizo.

![Un remolino levanta arena entre las dunas bajo un sol cobrizo.](../src/main/resources/assets/hc5core/textures/gui/events/sand.png)

### 2. Bosque de sombras

> Hay algo entre los árboles. Buscá un claro y vigilá los costados.

**Condiciones.** Viaje acumulado en bosques comunes, de abedules, oscuros y taigas. Día o noche. Probar tres minutos de duración. Acechador y Emboscador habilitados.

**Entorno.** Niebla ligera, claros de luz entre troncos, hojas que caen y sonidos de vegetación. El camino sigue siendo visible. Evitar una pantalla opaca o una iluminación que impida distinguir el movimiento.

**Encuentro.** El Acechador pequeño y veloz presiona a distancia, delatado por las chispas doradas. El Emboscador se confunde con el follaje y amenaza de cerca. Favorecer rutas laterales entre árboles y posiciones válidas detrás de vegetación. Conservar señales de proximidad. Con **Carrera salvaje**, el Acechador acelera durante dos segundos al perder contacto visual para rodearte y deja chispas doradas. Con **Depredador arbóreo**, el Emboscador se lanza desde la copa de un árbol. Las hojas tiemblan antes del salto.

**Decisión y cierre.** Los claros dan tiempo para identificar al Acechador. Rodear los troncos con cuidado evita entrar en el alcance del Emboscador. Al terminar se retiran niebla, hojas y cambios de aparición.

**Paisaje del diario.** Las chispas doradas entre los troncos delatan algo que acecha en el claro.

![Las chispas doradas entre los troncos delatan algo que acecha en el claro.](../src/main/resources/assets/hc5core/textures/gui/events/forest.png)

### 3. Niebla tóxica

> La niebla cubre el suelo. Evitá las burbujas y cambiá de rumbo si escuchás un olfateo.

**Condiciones.** Viaje acumulado en pantanos, manglares o selvas. Admitir día y noche. Probar tres minutos. Favorecer amanecer, atardecer o lluvia sin volverlos requisitos obligatorios.

**Entorno.** Bruma violeta suave sobre el agua y las raíces, reflejos apagados y gas localizado con un borde inequívoco. Una persona que entra en la niebla ambiental sin acercarse a una nube no recibe efectos.

**Encuentro.** Los refuerzos son Corruptores y Cazadores, incluso de día. Con **Fuga tóxica**, el Corruptor suelta gas de dos bloques de radio cada segundo de mecha. Dura 1,8 s y aplica Descomposición I si el perfil lo permite. Con **Presa contaminada**, el Cazador mejora el olfato y detecta a quien recibió daño de gas durante seis segundos hasta 128 bloques de distancia. El agua borra el rastro. El Cazador puede reencontrar tu camino mientras esquivás la nube. No necesita una segunda luna, huellas mágicas ni un evento adicional.

**Decisión y cierre.** Elegir un recorrido alternativo entre raíces, salir del área activa y romper el rastro. Al terminar, volver al olfato ordinario y retirar la niebla ambiental. Conservar las nubes legítimas hasta su vencimiento.

**Paisaje del diario.** El gas violeta se refleja en el agua entre las raíces del manglar.

![El gas violeta se refleja en el agua entre las raíces del manglar.](../src/main/resources/assets/hc5core/textures/gui/events/mist.png)

### 4. Visitantes

> Hay llamas azules alrededor de tu refugio. Los Fantasmas rondan afuera.

**Condiciones.** Requiere que Fantasma esté disponible y acumular diez minutos de actividad cerca de la cama. Si el calendario elige la visita por la noche, se avisa con 15 segundos de antelación. Dura tres minutos y las bases superpuestas comparten el encuentro.

**Entorno.** Noche azul con luces de alma, pasos en la grava y sombras que se disipan al mirarlas. El interior conserva su iluminación. Los golpes en una abertura y la espiral azul anuncian un cruce real.

**Encuentro.** Los Fantasmas pequeños aparecen afuera, también en el perímetro iluminado de la base si hay un espacio seguro al aire libre. Esta excepción solo vale para los refuerzos de Visitantes. Se respeta la distancia a camas y jugadores. **Los Fantasmas de este evento nunca destruyen bloques**, aunque el perfil admita daño al terreno. Conservan esa protección al terminar y sus llamas de alma delatan la invisibilidad. **Desfase espectral** permite al Fantasma cruzar puertas cerradas o ventanas de cristal después de anunciar el cruce con partículas azules. El aviso dura 2,3 s. El Fantasma se materializa durante 1,3 s antes de volver a atacar. Las paredes sólidas frenan el cruce.

**Decisión y cierre.** Podés defender el perímetro o vigilar los accesos. Dormir hasta el amanecer cancela la escena sin premio. Para superar el encuentro, participá al menos la mitad del tiempo, sobreviví y terminá dentro de la zona.

**Paisaje del diario.** Las llamas de alma rodean una casa con las ventanas encendidas.

![Las llamas de alma rodean una casa con las ventanas encendidas.](../src/main/resources/assets/hc5core/textures/gui/events/visitors.png)

### 5. Oscuridad profunda

> Un destello en la cueva revela lo que te sigue. Mirá las llamas de alma.

**Condiciones.** Desde el día 18 con los valores iniciales, de día o de noche. Requiere Flashbang y Fantasma habilitados y cinco minutos de actividad subterránea acumulada. El calendario decide cuándo se produce el encuentro de tres minutos. La cueva puede estar por encima de Y=0 si la roca o la tierra cubren al jugador.

**Entorno.** Niebla tenue cerca de la roca, reflejos puntuales y polvo suspendido. El cielo exterior permanece normal. Bajo tierra se oyen corrientes de aire, goteos irregulares y desprendimientos laterales. Al dejar de picar responden dos golpes detrás del jugador. Si la excavación continúa sin pausas, también hay una respuesta espaciada. El control de sonido ambiente regula estas capas.

**Encuentro.** Tras el latido doble del Flashbang, el apagón reduce la luz visual durante cuatro segundos. Mientras dura el destello, la pantalla queda blanca y los Fantasmas a la vista hasta 16 bloques del jugador tienen un contorno celeste. Las paredes lo ocultan. Se conserva el modo oscuro, la duración y el volumen elegidos. Sin Hilo de almas, los demás creepers quedan ocultos aunque tengan brillo. El Fantasma gana un 25 % de alcance de seguimiento y pasa de cinco a siete segundos y medio de invisibilidad. Cerca de la detonación gana un 30 % de velocidad durante cuatro segundos. Las llamas de alma vuelven a verse al recuperar la visión. El sonido del Flashbang cambia en todo el mod. El aviso se acelera al acercarse y reemplaza el siseo de la mecha. La explosión deja un zumbido grave y modulable desde la configuración.

**Decisión y cierre.** Elegir entre abatir al Flashbang antes de que llegue o aprovechar la breve revelación para ubicar al Fantasma. Al terminar restaurar visibilidad y audio. Verificar el mismo resultado si el jugador cambia de dimensión.

**Paisaje del diario.** Un destello azul revela las cornisas y un lago subterráneo.

![Un destello azul revela las cornisas y un lago subterráneo.](../src/main/resources/assets/hc5core/textures/gui/events/depths.png)

## Legendarios

Los fenómenos globales se anuncian también bajo tierra. El cielo muestra la fase en superficie. En interiores y cuevas, traducir la misma información mediante sonido, luz ambiental opcional, símbolos y el diario. La supervivencia se evalúa por jugador, independientemente de dónde esté dentro del Overworld.

### 6. La tormenta eterna · The Eternal Storm

> El cielo se está cargando. Alejate de las marcas eléctricas cuando dejen de seguirte.

**Condiciones.** Amanecer, Tempestad disponible desde hace tres días, día 24 con la progresión original. Una jornada diurna. No exigir lluvia previa, altura ni montaña. Probar con el ciclo de tiempo activo.

**Presagio y cielo.** Chispean los pararrayos y se ilumina el trofeo existente de Tempestad. Se oyen truenos a cielo despejado. Como en el cuadro, tres capas de nubes bajas azul grisáceo avanzan con el viento sobre el paisaje. Las descargas iluminan sectores de las nubes, se ramifican hacia el horizonte o cruzan el frente de tormenta. A medida que avanzan las fases crecen la frecuencia y el número de rayos. Las chispas decorativas no producen incendios ni activan mecanismos.

**Solo Tempestad** entre los nuevos creepers gestionados, con intentos de aparición a plena luz y encuentros subterráneos válidos. Los refuerzos respetan los lugares iluminados, los vetos de aparición y la regla de aparición de criaturas. El Tempestad suma 20 % de alcance eléctrico, 20 % de frecuencia de las descargas de persecución, 10 % de radio de explosión y 25 % de detección. Cada nueva carga de persecución inflige 10 puntos de daño base. Los pulsos secundarios infligen 6,9.

La precipitación usa las partículas y el sonido de lluvia de Minecraft, sin modificar el reloj meteorológico del servidor. El retumbo lejano, el aviso eléctrico y el impacto usan muestras propias. Los puntos de impacto se eligen en la superficie alrededor del jugador aunque esté corriendo o saltando. El daño base de los rayos del cielo va de 11,5 a 16 puntos.

Durante el evento cada rayo del Tempestad usa el aspecto de Minecraft y reproduce un trueno de tridente. Los rayos secundarios se separan un tick y no causan daño adicional. Las descargas ambientales y los impactos anunciados por estática comparten la grabación de Descarga a distinto volumen.

El cupo de refuerzos de superficie se calcula con una base de uno en fase I, dos en fase II y tres desde la III. Se multiplica por el número de participantes activos en superficie y por 1,8, se redondea y se reparte entre ellos. Cada Tempestad cercano ocupa un solo cupo. En Hardcore los intervalos por fase son 18, 12, 8, 7 y 5 segundos.

Al explotar con cinco cargas electrifica todo el radio de daño de la explosión. Chispas y partículas celestes marcan el área que se contrae hasta un bloque. Durante cuatro segundos hace dos puntos de daño base cada cuatro ticks.

Cada tanda intenta colocar una marca bajo el jugador quieto o tres bloques por delante en movimiento. Desde la fase III también se proyecta la trayectoria según la velocidad. El aviso azul se acorta de 1,75 a 0,75 segundos en pasos de 0,25 segundos. Desde ese aviso, cada marca emite una carga continua que crece en volumen y se corta al caer el rayo o cancelarse la marca.

| Fase | Qué sucede | Cómo responder |
| --- | --- | --- |
| I · Electricidad estática | Relámpagos horizontales. La primera marca en el suelo es inofensiva. | Reconocer la forma, el sonido y el momento en que se fija. |
| II · Ionización | Cada 4,6 segundos caen hasta dos rayos donde se concentran chispas eléctricas. Algunos anticipan el movimiento. | Alejarse más de 3 bloques del centro. Un techo sólido protege del daño. |
| III · Sobrecarga | Una descarga puede afectar a enemigos y cargar a un Tempestad hasta su máximo configurado. | Alejar a los Tempestades de las marcas. |
| IV · Resonancia | Cada 10 segundos se busca una pareja con visión directa a 12 bloques o menos entre sí. Un arco visible los conecta y descarga tras 2 segundos. | Salir de la línea antes del impacto o cortar la visión entre ambos. |
| V · Furia eléctrica | Tandas cada 2,5 segundos hasta el cierre. Cada marca conserva su aviso de 0,75 s. | Salir de las chispas o buscar techo. El servidor omite las marcas que no alcanzarían a descargar antes del cierre. |

**Bajo tierra.** El techo protege de los rayos del cielo. Los Tempestades siguen apareciendo en cuevas aptas y conservan sus cargas propias. El ritmo de los truenos y el diario comunican la fase.

**Cierre.** Antes del atardecer una aurora breve disipa la tormenta. Cancelar marcas y descargas pendientes. Impedir que el sueño permitido durante una tormenta saltee el evento. Restaurar las reglas y el clima que correspondan al mundo.

**Reliquia · Núcleo de tormenta.** Un rayo escalonado baja de una pequeña nube a la base de cobre, rodeado por cuatro conductores. Del punto de impacto saltan pequeñas chispas. El núcleo emite luz de nivel 7.

### 7. La noche del horizonte · The Event Horizon

> Las estrellas se están apagando. Esta noche no podés dormir. Buscá cobertura sólida.

**Condiciones.** Atardecer, Singularidad disponible desde hace tres días, día 27 con los valores originales. Ciclo de tiempo activo y al menos una persona en supervivencia. La noche dura hasta el amanecer y **no se puede saltear**.

**Presagio y cielo.** El aviso «Mirá el cielo» señala el sur. Los crujidos se alargan hasta que el cielo se rompe a los 13 segundos. Las nubes siguen visibles fuera de la grieta. Una banda tenue de polvo violeta atraviesa el cielo estrellado. El disco violeta crece hasta medianoche y se cierra al alba. En los cambios de fase, la música cede el lugar al pulso que eleva entidades a cielo abierto. Los pulsos elevan bloques del terreno y los devuelven a su posición original. Un techo evita la elevación.

A los 3 min 30 s, hasta dos Singularidades visibles por participante pueden recibir un escudo orbital de 12 segundos. Reduce el daño un 45 % y una flecha lo rompe. Puede repetirse en la última oleada. A los 5 min 40 s, 7 min y 8 min 30 s, los pozos marcan su ubicación con una columna violeta durante cinco segundos. Atraen durante diez y sueltan al cerrarse. Un muro interrumpe el tirón.

**Solo Singularidad** entre las nuevas apariciones gestionadas. Buscar una cantidad notoria sin sumar tirones inevitables. Probar oleadas al anochecer, a medianoche y antes del alba. Hasta cuatro intentos adicionales por grupo a 32–64 bloques, con un tope de ocho Singularidades vivas en 96 bloques. Si hay seis, solo caben dos. Ajustar a la geometría de la cueva y a los límites globales.

**Horizonte creciente.** El círculo de cada Singularidad crece con su propia mecha desde el radio configurado hasta 24 bloques (16 → 20 → 24 con el perfil original). El rango de encendido se conserva. El tirón aumenta con el tiempo y es más rápido en el borde que junto al centro. La primera atracción da un pulso y el campo curva los proyectiles en movimiento. Se respeta la línea de visión y se aplica un único empuje por jugador y tick. El radio especial de esta noche es independiente del de El colapso.

**Decisión.** Buscar paredes sólidas que corten la atracción y conservar una ruta lateral. Ensayar por jugador y tick solo el tirón más fuerte con visión válida. Las otras mechas siguen su curso. Conservar el control de la cámara. Los sonidos de gravedad y el estado del libro permiten seguir la fase bajo tierra.

**Cierre.** Al amanecer el núcleo se contrae y una onda devuelve la luz. Liberar el sueño incluso con un solo durmiente suficiente para adelantar el servidor. Permitir fijar reaparición. Si se desactiva el evento, se congela la hora o falla el ciclo, cancelar limpiamente. Probar un límite de seguridad de 12 minutos jugados. Los cierres de emergencia no conceden victoria.

**Reliquia · Singularidad contenida.** Replicar en miniatura el centro negro y disco inclinado del fenómeno con la paleta violeta y lila de EventHorizon. Una estrella se estira y desaparece al acercarse al centro. La referencia histórica sirve solo para la composición.

## Excepcionales

### 8. La luna rota · The Shattered Moon

> La luna se está desmoronando.

**Condiciones.** Día 30 en adelante, inicio de una noche de luna llena, probabilidad muy baja y al menos una persona presente que haya sobrevivido a **dos tipos de evento diferentes**. Dos victorias del mismo tipo cuentan una vez para este requisito. Exigir al menos dos colores jugables. Si faltan condiciones, conservar la oportunidad general.

**Secuencia.** Aparece una grieta. Probar que tome el color y la forma del siguiente fragmento 15 segundos antes de desprenderse. El fragmento cruza el cielo y al desvanecerse produce una onda que cambia la tonalidad del horizonte. En ese instante cambia la distribución de las apariciones. Los fragmentos son señales visuales y dejan el terreno intacto.

| Fragmento | Favorece a | Señal que se entiende sin color | Decisión |
| --- | --- | --- | --- |
| Azul | Tempestad | Grieta en forma de rayo y trueno | Dejar espacio a los costados. |
| Violeta | Corruptor | Anillos de humo y burbujeo | Evitar quedar encerrado cerca del gas. |
| Rojo | Cazador | Tres trazos de garra y olfateo | Elegir un camino con dos salidas. |
| Blanco | Fantasma | Llamas de alma | Buscar el rastro durante la invisibilidad. |
| Naranja | Kamikaze | Estela curva con brasas | Reservar una salida lateral. |

**Mejora exclusiva de cada fragmento.** La habilidad dura solo durante su fase.

| Fragmento | Efecto |
| --- | --- |
| Azul | El rayo de Tempestad produce descargas secundarias cerca del impacto. |
| Violeta | El gas del Corruptor se separa en tres nubes más pequeñas. |
| Rojo | El Cazador acelera según la vida perdida por su objetivo, hasta un límite. |
| Blanco | El Fantasma genera dos imágenes falsas que imitan sus movimientos y se desvanecen. |
| Naranja | Al aterrizar, el Kamikaze emite un anillo de fuego que se esquiva saltando. |

**Variedad.** Elegir de tres a cinco colores sin repetir, o dos si solo quedan dos válidos. Repartir la noche en tramos comparables. El siguiente fragmento sustituye al anterior. Por ejemplo, violeta, naranja y azul producen una noche de gas, saltos y cargas eléctricas. Una fase azul no inicia La tormenta eterna. Evitar anunciar la secuencia completa de antemano.

**En cuevas.** Anticipar la misma transición con un pulso ambiental suave, sonido, icono y mensaje. Si se deshabilita una variante, retirar su bonificación y saltar su fragmento. Si no se puede continuar, limpiar la secuencia sin borrar el historial.

**Cierre.** Al alba se desvanece la última onda. Propuesta inicial de sueño normal del servidor. Si se saltea la noche, cerrar sin victoria. Evaluar esta regla en multijugador antes de fijarla porque una persona podría terminar la noche para todos.

**Reliquia · Fragmento lunar.** Sobre pizarra, una luna cuadrada de calcita se abre por las grietas de sus fases. Una esquirla se separa un píxel y vuelve a reunirse con el resto.

### 9. El colapso · The Collapse

> Algo está alterando el equilibrio del mundo.

**Condiciones.** Desde el día 50. Tempestad y Singularidad habilitados y disponibles. Al menos una persona presente debe haber sobrevivido personalmente a los dos legendarios. No sumar el historial de dos jugadores diferentes. Probabilidad extremadamente baja. Debe ser el suceso más raro y peligroso de la versión.

**Entorno.** La tormenta empieza al atardecer. Entre las nubes se forma un agujero negro. Las nubes giran, los relámpagos se curvan al acercarse al centro y el disco de acreción se ilumina en azul y violeta. Las estrellas se absorben progresivamente. Las descargas iluminan brevemente el paisaje. En cuevas usar truenos, resonancia de gravedad e indicadores de fase. Mantener una alternativa sin destellos intensos.

**Encuentro.** Solo Tempestades y Singularidades, en proporciones similares. La atracción obliga a interrumpir la línea de visión mientras el Tempestad busca un flanco. Las descargas pueden cruzar el campo de atracción. Compartir el límite de enemigos, mantener rutas de escape y evitar sumar dos calendarios de oleadas. No se puede adelantar la noche. Se aplican las mismas garantías de sueño y recuperación que en La noche del horizonte.

**Decisión de potencia.** Ambos alcanzan más lejos y producen explosiones mayores. Las Singularidades generan agujeros negros de mayor tamaño y atraen desde más distancia. Los rayos de Tempestad hacen bastante más daño que tras la mejora base. Estos modificadores temporales se aplican juntos durante el evento.

| Parámetro | Primer ensayo durante El colapso |
| --- | --- |
| Radio de explosión de ambos | +25 % sobre el valor efectivo de cada uno. Comprobar cuánto cambia el daño con el radio antes de añadir daño directo. |
| Daño explosivo de ambos | Conservar el cálculo habitual salvo la descarga electromagnética. Respetar las protecciones del mundo. |
| Rayos del Tempestad | +40 % sobre la base revisada. La descarga actual pasa de 6 a 8,4 puntos antes de mitigación. |
| Alcance eléctrico y cargas | +35 % de alcance. Un 25 % más de frecuencia de carga durante la persecución (80 → 64 ticks). Mantener una ventana para esquivar. |
| Alcance de atracción | +50 % sobre el alcance configurado. Con 16 bloques, probar 24. Distinguir el alcance del campo de la distancia que enciende la mecha. |
| Fuerza y tamaño de Singularidad | Probar +25 % de fuerza y +75 % de tamaño visual del agujero. Conservar cobertura sólida y limitar la suma de tirones. |

**Colapso electromagnético.** Un impacto de Tempestad dentro de un campo activo carga esa Singularidad una sola vez. Se excluyen los rayos de adorno. Las chispas azules, el trueno y el aviso anuncian el estallido. Se conserva la espera de contracción del núcleo. La carga caduca al cancelarse la mecha o terminar el evento.

En Hardcore, la potencia explosiva de Singularidad pasa de 8 a 10 y, si absorbe un rayo, a 20. Supera al Demoledor (12) y a Tempestad durante el evento (12,5). En Avanzado pasa de 7 a 8,75 y llega a 20 con la carga. Como regla de prueba se duplica la potencia del evento, con mínimo 20 y máximo 64. La única onda inflige **tres veces el daño bruto normal de Singularidad** con la misma exposición y distancia proporcional al centro. Se corrige la contribución adicional del radio al daño antes de aplicar el triple. La armadura y el multiplicador del perfil se procesan una vez.

**Cierre.** El disco se contrae, las nubes se abren y vuelve el amanecer. Retirar todas las mejoras del evento, incluso en criaturas supervivientes o descargadas que reaparezcan después. El daño ordinario de Tempestad conserva su mejora base. Una victoria alcanza para la reliquia.

**Reliquia · Núcleo del colapso.** Una nube de Tempestad sobre el disco de Singularidad. Un rayo azul se curva hacia el núcleo violeta y se apaga cuando el disco se contrae, como en el cierre del evento.

## Diario y premios

### Cuadros de paisajes

Cada vez que presenciás un fenómeno, el bestiario suma una copia de su paisaje, incluso si morís. Abrí **Fenómenos**, elegí la ficha y usá **Retirar cuadro**. El contador incluye los encuentros anteriores registrados en ese mundo. Si falta espacio, el cuadro queda pendiente. Al agotar las copias, podés reponer ese paisaje cada 7 días del mundo desde el último retiro o reposición, siempre que no lo lleves encima. Cada nuevo encuentro suma una copia inmediata. Colgalo en una pared con 4 × 2 bloques libres. Al descolgarlo en supervivencia conserva el dibujo. Los cuadros comunes ya no sortean estos paisajes. Foto de familia conserva su obtención exclusiva.

### Avisos sin adelantar descubrimientos

**Variantes.** Mostrar únicamente **«Nueva variante desbloqueada»** o **«New variant unlocked»** con toda la línea del color del nombre del mob. Sin prefijo, nombre, día, habilidad ni pista escrita. Mantener la ficha sin descubrir. El creeper normal está disponible desde el inicio.

| Día original | Referencia interna | Color | Día original | Referencia interna | Color |
| --- | --- | --- | --- | --- | --- |
| 3 | Acechador | Amarillo | 12 | Cazador | Rojo |
| 4 | Emboscador | Verde oscuro | 15 | Corruptor | Violeta oscuro |
| 6 | Demoledor | Dorado | 18 | Fantasma | Aguamarina |
| 8 | Flashbang | Blanco | 21 | Tempestad | Azul |
| 10 | Kamikaze | Rojo oscuro | 24 | Singularidad | Violeta claro |

**Eventos.** Distinguir que algo se habilitó de que ya esté pasando. Propuesta de textos localizables para La luna rota.

| Momento | Español | Inglés |
| --- | --- | --- |
| Desbloqueo personal | Evento desbloqueado · La luna rota. Observá la próxima luna llena. | Event unlocked · The Shattered Moon. Watch the next full moon. |
| Presagio | Una grieta atraviesa la luna. | A crack runs across the moon. |
| Inicio | Comenzó La luna rota. La luna se está desmoronando. | The Shattered Moon has begun. The moon is crumbling. |
| Fase | Fragmento violeta · Evitá las nubes de gas. | Purple fragment · Avoid the gas clouds. |
| Cierre | Terminó La luna rota. Volvió la calma. | The Shattered Moon has ended. The world is quiet again. |

- Avisar una vez por desbloqueo y persona. Si se cruzan varios umbrales, ordenar por día y espaciar las líneas. Primero las variantes, después los eventos. Respetar notificaciones y configuración. Evitar una avalancha de mensajes históricos al cargar una partida anterior.
- Comunicar presagio, inicio, cambio importante y final a los participantes. Quien entra tarde recibe la fase actual y la acción inmediata una sola vez. Evitar nombres de variantes todavía desconocidas en pistas automáticas. Usar señal, sonido y una instrucción útil además del color cuando haya peligro.
- Entregar mensajes en el idioma de cada cliente. Mantener español e inglés en menús, fichas, ayudas, objetos, mensajes y opciones de accesibilidad. Separar avisos de progreso y peligro para poder reducir ruido sin perder información decisiva.

### Registro de fenómenos

La cinta violeta de luna partida abre la sección en el [diario actual](BESTIARIO.md). Consultá el [alcance de la prueba](pruebas/2.2.0-fase-3.md) para distinguir lo que ya se puede probar del diseño completo que sigue.

**Propuesta de navegación.** Añadir una cinta con una luna partida y el título **Fenómenos** al índice general. Mantener el Diario de cada variante. Desde la ficha del Kamikaze se podrá volver a Tormenta de arena si ya se presenció, sin perder la página anterior.

- **Índice independiente.** Cinco normales, dos legendarios y dos excepcionales. Conservar estados e indicador de premio. Al elegir una entrada, abrir dos páginas enfrentadas para ese fenómeno. Volver al índice en la misma posición.
- **Página izquierda · el fenómeno.** Nombre y categoría, ilustración grande del evento jugable y un texto breve que explique qué sucede, cómo reconocerlo y cómo sobrevivir. Mostrar una pista ambiental antes del descubrimiento. Si está activo, destacar la fase actual y la acción recomendada.
- **Página derecha · tu historial.** Día del primer encuentro, veces presenciado, victorias, muertes, última supervivencia y protagonistas descubiertos. Al pie, icono y nivel del encantamiento, botón para aplicar o mejorar y, en los cuatro finales, una vista previa de la reliquia y su cobro. Abrir los controles de equipo en un panel y volver a la misma doble página. Evitar un tercer folio obligatorio.

| Estado individual | Qué se guarda y muestra |
| --- | --- |
| Oculto por configuración | Omitir la ficha, su silueta, avisos y requisitos mientras sea imposible. Conservar datos para una futura reactivación. |
| Disponible pero desconocido | Propuesta de silueta para contenido habilitado todavía sin presenciar. Indicar condiciones conocidas sin revelar la tirada ni las variantes sin descubrir. |
| Desbloqueado | Registrar que se cumplieron los requisitos permanentes y se entregó el aviso. El fenómeno puede tardar en ocurrir. |
| Presenciado | Registrar el primer encuentro real, el día, la ilustración, las señales observadas y el contador de veces. Una muerte conserva este registro. |
| Sobrevivido | Registrar primera victoria, día, número de supervivencias, consejos y estado del premio. Conservar también muertes durante el fenómeno. |
| Recompensa disponible | Guardar por jugador, mundo y evento el conocimiento permanente, las aplicaciones gratuitas de nivel I pendientes y, cuando corresponda, el cobro independiente de la reliquia. |

**Participación y supervivencia**

- Acreditar por persona. Estar jugando en supervivencia dentro del área durante una parte significativa del evento y seguir con vida al cierre natural. En un global sirve cualquier ubicación del Overworld, incluida la casa o una cueva. No exigir matar, recibir daño, mirar al cielo ni equipar el libro.
- Probar como criterio inicial estar presente y activo al menos la mitad de la duración y llegar vivo al final. Registrar tiempo elegible para evitar acreditar a quien entró en el último segundo. Probarlo antes de fijarlo. La muerte invalida esa victoria aunque se reaparezca, sin pérdida de victorias anteriores.
- Mantener el mismo identificador de episodio tras reconectar. Una desconexión breve conserva el tiempo ya participado. El tiempo ausente no suma. Una cancelación administrativa, un final por cambio de configuración, saltear el tiempo o un cierre de emergencia no concede victoria.
- Para iniciar un global con requisito personal debe existir un jugador elegible. Los demás pueden presenciarlo. Propuesta de equidad para multijugador, acreditar la supervivencia y el premio a cada participante que cumpla el criterio, sin marcar como ganados los prerrequisitos que le falten. Confirmar esta regla antes de cerrar el balance.
- Registrar una sola vez cada resultado incluso tras muerte, cambio de dimensión, reinicio o reingreso. Los requisitos de variedad cuentan tipos distintos, nunca el número bruto de victorias.

### Colección de recompensas

**Primer triunfo.** Los nueve eventos conceden su [encantamiento](#encantamientos-de-evento). Solo La tormenta eterna, La noche del horizonte, La luna rota y El colapso permiten además reclamar una reliquia decorativa por persona y mundo. No se duplica al repetir el evento. Si falta espacio, dejarla pendiente sin afectar el encantamiento.

**Dirección artística.** Miniaturas de sobremesa con silueta reconocible a distancia. Cada una cabe en un solo bloque, incluido el movimiento. Usar una cuadrícula de 16 × 16 × 16, base de 10 a 12 píxeles de lado y 2 de alto, figura completa de 10 a 14 píxeles de alto. Texturas pixeladas y materiales reconocibles de Minecraft. Un solo detalle animado por pieza, sin haces, partículas continuas ni modelos realistas.

**Referencias.** Modelar las cuatro miniaturas a partir del cielo y los efectos que se vean en el juego. Comparar las cuatro juntas en un estante de un bloque y al lado de una captura del fenómeno correspondiente.

- Un objeto ocupa una casilla y se coloca sobre una superficie válida. Al retirar la miniatura recuperar una sola pieza. Si la colocación falla, conservar el objeto.
- Conservar autor, día y evento. Mostrar esos datos al interactuar. Verificar recarga de sectores y resistencia a explosiones.
- Limitar el efecto a la miniatura. No atraer entidades, lanzar rayos reales, cambiar el clima, producir daño ni afectar el calendario.
- Ofrecer un modo estático. Verificar que se distingan entre sí con la animación desactivada.

**Archivo de arte.** [Paisajes del diario](../src/main/resources/assets/hc5core/textures/gui/events). Mantener sin cambios los trofeos, el diploma, Foto de familia y el disco Punto de fuga de la versión anterior.

### Trofeos de evento y reposición por pérdida

La reposición de esta sección se aplica solo a las cuatro reliquias. Los once trofeos de variante de la 2.1.0 mantienen sus reglas.

Si el objeto se pierde en lava, al morir o al extraviarse un cofre, su dueño puede pedir **Reponer** en la ficha y confirmar. La reposición es gratuita. Conserva el autor y el día de la primera victoria, sin repetir el evento ni otorgar progreso adicional. Con el inventario lleno queda todo como estaba.

El servidor guarda una edición vigente. Si la pieza sigue colocada, la ficha indica dónde recuperarla y bloquea la reposición, incluso si la zona está descargada. Si está guardada en un cofre o la lleva otra persona, confirmar la reposición invalida la versión anterior. Si reaparece, ya no se puede colocar. El libro debe explicar esta consecuencia antes de confirmar. Solo el dueño puede reponerla. Otra persona puede colocar o retirar la pieza sin cambiar su autoría.

### Propuesta de progresión de 43 a 60 logros

Conservar los [43 logros existentes](LOGROS_Y_RECOMPENSAS.md), sus identificadores, progreso y cobros. Proponer 17 nuevos, con números provisionales 44–60. Con todo habilitado habría 54 objetivos públicos y 6 secretos. Ya funcionan 44–50, 53–55 y 58–59. Quedan 51, 52, 56, 57 y 60. Los contadores de eventos presenciados, muertes y repeticiones quedan como estadísticas del diario.

**Primera victoria · 44–52.** Sobrevivir una vez al fenómeno correspondiente según las reglas de participación. La recompensa principal ya es el conocimiento permanente y la primera aplicación I gratuita. Los últimos cuatro también entregan su reliquia. Vincular la ficha del evento y la de Logros al mismo registro para evitar un segundo cobro. La columna final es el premio adicional de una sola vez, expresado en niveles completos y unidades de lapislázuli.

| Nº | Logro | Sobrevivir a | Poder aprendido | Premio adicional |
| --- | --- | --- | --- | --- |
| 44 | Arena en los bolsillos | Tormenta de arena | Vendaval | 3 niveles + 8 lapis |
| 45 | Entre las ramas | Bosque de sombras | Zancada | 3 niveles + 8 lapis |
| 46 | Aire fresco | Niebla tóxica | Estela tóxica | 3 niveles + 8 lapis |
| 47 | Esta es mi casa | Visitantes | Velo espectral | 3 niveles + 8 lapis |
| 48 | Una luz al fondo | Oscuridad profunda | Hilo de almas | 3 niveles + 8 lapis |
| 49 | Después de la tormenta | La tormenta eterna | Cadena de tormenta | 6 niveles + 16 lapis |
| 50 | Más allá del horizonte | La noche del horizonte | Dominio gravitatorio | 6 niveles + 16 lapis |
| 51 | Bajo la luna rota | La luna rota | Filo lunar | 8 niveles + 24 lapis |
| 52 | Todavía en pie | El colapso | Impacto sísmico | 8 niveles + 24 lapis |

**Dominio · 53–56.** Cada reto admite el nivel I, requiere haber aprendido el poder y puede completarse en cualquier momento fuera del evento. Acreditar solo acciones del propio jugador contra hostiles válidos cuando corresponda. El premio de cada reto equivale a la mitad de su primera mejora. No exigir un nivel superior para ganar materiales destinados a subirlo.

| Nº | Logro | Requisito | Premio |
| --- | --- | --- | --- |
| 53 | Tiro en suspensión | Tras el segundo salto de Vendaval, disparar antes de aterrizar y acertar a un hostil a 10 bloques o más del punto de disparo. Cuenta aunque la flecha llegue tras aterrizar. | 4 niveles + 16 lapis |
| 54 | El hilo de vuelta | Registrar con Hilo de almas 256 bloques de ruta útil, activar la guía y volver a la marca a pie sin teletransportarse ni sustituir la entrada. | 4 niveles + 16 lapis |
| 55 | Tres de un tiro | Alcanzar a tres hostiles distintos con un disparo de Cadena de tormenta, contando el blanco inicial y dos saltos eléctricos. | 6 niveles + 24 lapis |
| 56 | Abran paso | Empujar a tres hostiles distintos con una única onda de Impacto sísmico. No exige mazo ni bajas. | 9 niveles + 32 lapis |

**57 · Cronista del fin.** Sobrevivir al menos una vez a cada uno de los nueve fenómenos habilitados y posibles. Mostrar el progreso por tipos distintos en la doble página del diario. No exigir secretos, retos de dominio, cobros ni repeticiones. Premio único de 20 niveles, 64 lapis y el certificado personal **Cronista del fin**. No otorgarlo con una lista vacía. Conservar el historial si cambia la configuración.

**Certificado de Cronista del fin.** Reconocimiento de la colección completa, independiente de las cuatro reliquias y del diploma de maestría de variantes. Colgable, con pergamino oscuro, marco de cobre y un sello de luna partida. En el centro, el nombre del jugador y «Sobrevivió a todos los fenómenos de este mundo». Alrededor, los emblemas de los fenómenos superados en el orden de sus primeras victorias. Los cuatro últimos tipos usan detalles de color del fenómeno. Al interactuar, mostrar la firma, el día de la primera y la última victoria, el recuento real (por ejemplo, 9/9) y la lista con sus fechas. Si hay eventos desactivados, conservar la lista exacta de la edición conseguida. Nunca simular un 9/9. Al completar la colección, una única animación reúne los emblemas sobre el sello en el diario. Permitir versión estática y reposición por pérdida sin repetir la experiencia ni los materiales.

**Lectura en L.** Los siete eventos jugables tienen una pestaña Fenómenos separada del árbol original. Agrupar las cinco victorias normales en paralelo. Enlazar cada reto de dominio solo a su poder de origen. Mostrar las dos victorias legendarias como requisitos de El colapso. La luna rota pide dos victorias distintas, no una pareja fija. Reservar una fila para los secretos conseguidos. Usar el mismo criterio de visibilidad que el diario y suprimir objetivos imposibles sin borrar victorias anteriores.

### Secretos actuales y disco Punto de fuga

Con todas las variantes y los siete fenómenos jugables habilitados hay 55 logros, de los cuales 50 son públicos y 5 secretos. La tecla L muestra los públicos al desbloquear Primeras páginas y añade los secretos conseguidos. Las filas agrupan actividades. La mayoría de las tareas se pueden completar en paralelo. Para los once desafíos de trofeo, primero estudiá la variante. El bestiario muestra el progreso y permite cobrar.

Con las opciones predeterminadas jugá en supervivencia, fuera del laboratorio. Abrí **Bestiario → Logros → Secretos** y cobrá el premio al lograrlo. Dejá espacio en el inventario.

| Logro existente | Cómo hacerlo | Premio predeterminado |
| --- | --- | --- |
| 38 · Lado B | Atraé un creeper especial y ponelo entre vos y un esqueleto. Mientras el creeper te tenga como objetivo, una flecha del esqueleto debe darle el golpe mortal. Seguí con vida. | Disco Punto de fuga y 10 niveles |
| 39 · Foto de familia | Sostené el bestiario con tres variantes especiales distintas a 12 bloques o menos durante cinco segundos seguidos. Deben mantenerse los mismos tres tipos. | Cuadro Foto de familia y 15 niveles |
| 40 · Museo de la pólvora | Completá los once desafíos de variante, cobrá tus trofeos y colocalos a 8 bloques o menos de vos. Abrí el bestiario entre ellos. | Tempestad dorado, estrella del Nether y 20 niveles |

### Propuesta para la 2.2.0 · tres secretos adicionales y otro disco

Probar un disco nuevo, **Después del trueno**, con un motivo de tres notas que se escucha distorsionado durante El colapso y se resuelve cuando vuelve el amanecer. Reservarlo para el secreto de ese evento, sin sustituir Punto de fuga ni exigirlo para desbloquear Impacto sísmico.

| Nº · Secreto | Condición durante una supervivencia válida | Premio propuesto |
| --- | --- | --- |
| 58 · Ojo del remolino | En Tormenta de arena, cruzar la estela de un tornado, esquivar el aterrizaje de ese mismo Kamikaze y sobrevivir al evento. | 6 niveles y 4 cargas de viento |
| 59 · Luz prestada | En Oscuridad profunda, derrotar un Fantasma mientras lo revela un Flashbang y sobrevivir al evento. | 6 niveles y 2 pociones de visión nocturna de 8 minutos |
| 60 · A contratiempo | Durante El colapso, activá la mecha de una Singularidad con un Tempestad dentro de su campo de atracción. Escapá del tirón y sobreviví hasta el final del evento. | Disco Después del trueno y 10 niveles |

**A contratiempo · cómo se acredita.** Al encenderse la mecha por proximidad, registrar al jugador que la activó si hay un Tempestad vivo dentro del radio efectivo de esa Singularidad. Usar el alcance de atracción del evento (24 bloques en el primer ensayo), no la distancia que enciende la mecha. Basta que el Tempestad esté dentro en ese momento. Puede alejarse después y no tiene que lanzar un rayo.

Para escapar, salir del radio o cortar la línea de visión con cobertura antes de la detonación. Ambas alternativas admiten cualquier herramienta. Recibir daño no invalida la maniobra. Registrar el escape para ese jugador y episodio, incluso si vuelve al combate. Si falla, puede intentarlo con otra Singularidad en el mismo evento. Morir antes del cierre invalida la victoria. Probar también con dos jugadores para comprobar que el mérito corresponde a quien activó la mecha y escapó.

El servidor registra la acción durante el episodio y concede el logro al confirmar la supervivencia. Cobrar el disco en **Bestiario → Logros → Secretos → A contratiempo**. Sobrevivir sin cumplir la maniobra permite conseguir Impacto sísmico y la reliquia, pero no el disco. No repetir el cobro por reconexión. Ocultar nombres y condiciones hasta conseguirlos. Los secretos 58 y 59 ya cuentan en los 55. El 60 queda reservado para El colapso.

## Encantamientos de evento

**Vendaval, Zancada, Estela tóxica, Velo espectral e Hilo de almas implementados. Los otros cuatro efectos siguen en diseño.** El premio debe servir en una salida normal de minería, exploración, construcción o combate. Una vez obtenido, funciona en cualquier bioma y sin un evento activo. El primer nivel ya ofrece la mecánica completa. Las mejoras amplían su alcance o rendimiento. Las cifras son valores de ensayo.

### Cómo conseguirlos y mejorarlos

**Exclusividad.** La primera supervivencia válida registra el conocimiento en el jugador de ese mundo y concede una aplicación gratuita de nivel I. No hay libro encantado físico ni que fabricar o consumir otro bestiario. Los nueve encantamientos quedan fuera de la mesa, aldeanos, cofres, pesca, botín de criaturas, equipo generado y cualquier otra fuente aleatoria. El yunque no los añade, transfiere ni sube de nivel. Puede reparar o renombrar la pieza base conservando su poder. Baluarte mantiene sus reglas anteriores.

1. Abrí el bestiario con clic derecho y entrá en **Fenómenos → evento sobrevivido → Encantar**. No hace falta llevar el objeto en la otra mano ni quitarte la armadura.
2. Elegí una pieza de la lista de equipo puesto, barra rápida e inventario. Mostrá su nombre, icono, durabilidad, encantamientos y ubicación para distinguir objetos iguales. Si no hay piezas válidas, indicá cuál hace falta.
3. Revisá el resultado y el precio. Confirmá **Aplicar I gratis**, **Aplicar I** o **Mejorar**. Cada operación avanza un nivel en esa pieza. Para llegar a III hay que aplicar I y confirmar y pagar II antes de poder pagar III. La pieza se modifica en su ranura y conserva nombre, durabilidad, demás mejoras compatibles y coste previo de yunque.
4. La primera aplicación gratuita queda pendiente hasta utilizarla. Cada nueva supervivencia del mismo evento añade otra aplicación gratuita de nivel I para una pieza distinta. Agotadas las gratuitas, aplicar el precio de la tabla. Las mejoras se pagan por pieza, incluso al reemplazar equipo perdido. Una sola victoria basta para alcanzar el máximo.
5. El servidor valida bestiario, conocimiento, pieza, ranura, compatibilidad, nivel y recursos antes de confirmar en una sola operación. Ante cambios, doble clic o falta de materiales, cancelar la operación inválida sin gastar nada. El equipo se puede prestar, pero su uso no enseña el poder ni permite mejorarlo sin haber sobrevivido.

**Costes de prueba por operación.** Cada celda indica niveles completos de experiencia que se descuentan + unidades de lapislázuli. Si tenés nivel 30 y gastás 8 niveles, quedás en 22. El coste en lapislázuli se retira del inventario. Solo se cobran las aplicaciones de nivel I cuando se agotan las gratuitas. La confirmación muestra ambos saldos antes y después. No se necesita mesa, yunque ni bibliotecas.

| Encantamiento | Pieza | Otra pieza I | I → II | II → III |
| --- | --- | ---: | ---: | ---: |
| Vendaval | Botas | 5 + 16 | 8 + 32 | 12 + 48 |
| Zancada | Pantalones | 5 + 16 | 8 + 32 | 12 + 48 |
| Estela tóxica | Espada o hacha | 5 + 16 | 8 + 32 | 12 + 48 |
| Velo espectral | Pechera | 5 + 16 | 8 + 32 | 12 + 48 |
| Hilo de almas | Casco | 5 + 16 | 8 + 32 | 12 + 48 |
| Cadena de tormenta | Arco o ballesta | 8 + 24 | 12 + 48 | 16 + 64 |
| Dominio gravitatorio | Pechera | 8 + 24 | 12 + 48 | 16 + 64 |
| Filo lunar | Espada | 10 + 32 | 18 + 64 | Máximo II |
| Impacto sísmico | Botas | 10 + 32 | 18 + 64 | Máximo II |

**Ejemplo.** Sobrevivís a Oscuridad profunda y aplicás Hilo de almas I gratis al casco. El nivel II cuesta 8 niveles y 32 lapislázulis. El III cuesta otros 12 niveles y 48 lapislázulis. En total gastás 20 niveles completos y 80 lapislázulis. Si perdés el casco, conservás el conocimiento. Podés empezar otro por 5 niveles y 16 lapislázulis o usar una aplicación gratuita ganada en otra victoria.

**Compatibilidad en prueba.** Quitar el límite general de un poder por pieza. Ensayar Velo espectral con Dominio gravitatorio y Estela tóxica con Filo lunar. Solo el impacto directo de la hoja aplica la marca, nunca cada enemigo alcanzado por la onda. Mantener las mejoras habituales de Minecraft. Ajustar interacciones antes de prohibir parejas enteras.

### Cinco fenómenos normales

| Fenómeno | Premio | Efecto desde el nivel I | Mejora |
| --- | --- | --- | --- |
| Tormenta de arena | **Vendaval** · botas | Segundo salto con un tornado. Al esprintar, un toque da el máximo avance. Sin dirección subís en vertical. | I / II / III · hasta 4 / 5 / 6 bloques de avance o 2 / 2,5 / 3 de elevación adicional. |
| Bosque de sombras | **Zancada** · pantalones | Subir escalones de un bloque al avanzar sin saltar. Agacharse desactiva la subida automática para construir en bordes. | I / II / III · además, +5 / 10 / 20 % de velocidad al esprintar en tierra. |
| Niebla tóxica | **Estela tóxica** · espada o hacha | Un golpe cargado marca al hostil. Al moverse deja una nube violeta que daña y ralentiza a quienes lo siguen. | I / II / III · la marca dura 2 / 3 / 4 s. Recarga de 6 s desde el impacto. |
| Visitantes | **Velo espectral** · pechera | Una capa de corazones espectrales recibe daño antes que la vida. Derrotar un hostil recupera un corazón de la capa. | I / II / III · capacidad de 2 / 3 / 5 corazones. |
| Oscuridad profunda | **Hilo de almas** · casco | Guardar una entrada y seguir las llamas de alma de regreso. | I / II / III · 2.048 / 4.096 / 8.192 bloques de camino útil. Sin recarga. |

**Vendaval.** Detectar una segunda pulsación después de saltar voluntariamente. El servidor aplica un único impulso. El impulso sigue la velocidad real en la dirección elegida. Caminar conserva la inercia, el sigilo la limita y esprintar habilita el impulso largo. Al aterrizar se descuenta la subida sobre el suelo de partida, limitada por el nivel. Un desnivel adicional conserva el daño habitual. Sin teclas de movimiento, el salto es vertical aunque estés mirando hacia delante. La gravedad dibuja el arco de subida. Soltar la tecla de salto antes de los 0,4 s acorta la subida sin frenar el avance. Rearmar al pisar suelo firme, una vez por salto. No permitir que caminar por un precipicio, nadar, planear o cambiarse las botas reinicie la caída. El tornado es visual.

**Estela tóxica.** Combina el gas del Corruptor con el rastro del Cazador. Golpeá al primero de la fila y retrocedé. A medida que te sigue, deja una franja de gas que frena a los demás. Si se queda quieto el gas se concentra a sus pies. La marca afecta también al portador, de modo que sirve en un duelo. Cada tramo permanece 1,5 s y tiene 1,5 bloques de radio. Aplicar 25 % de lentitud mientras haya contacto y 1 punto de daño por segundo de exposición, hasta 4 puntos por criatura y activación. Sin acumulación por solapamiento, propagación secundaria ni daño a jugadores, animales o aliados. Probar señal visual tenue para distinguirlo del gas peligroso del Corruptor.

**Velo espectral.** Empezar con la capa llena al obtenerla por primera vez. Recuperar un corazón por baja directa de un hostil, como máximo uno cada 3 s aunque un barrido elimine a varios. Excluir trampas, criaturas propias y bajas de efectos secundarios. Conservar el saldo por jugador al cambiar de pechera. El límite afecta solo a la recuperación. La protección disponible siempre funciona.

### Hilo de almas

**Destino.** Volver al punto que marcaste, aunque haya otra salida más cerca. El casco recuerda por dónde pasaste. No busca rutas por terreno desconocido ni promete una subida segura por un pozo.

| Acción con el casco puesto | Resultado |
| --- | --- |
| Tocar H sin ruta | Marcar el suelo bajo tus pies y comenzar. Mostrar «Entrada marcada · Registrando camino». |
| Tocar H mientras registra | Mostrar la guía a la entrada. El registro continúa si te desviás. |
| Tocar H con la guía visible | Ocultar las llamas y seguir registrando. |
| Mantener H un segundo | Abrir los controles de ruta. **Pausar** apaga la luz y conserva la ruta. **Reanudar** vuelve a registrar desde un tramo conocido. **Nueva entrada** y **Borrar** piden confirmación. |
| Volver al punto marcado | Apagar la guía, indicar «Llegaste a la entrada» y detener el registro. Conservar la marca para otra salida. |

H es la tecla inicial, reasignable. Los mismos controles están en **Fenómenos → Oscuridad profunda → Ruta**. Una vez encantado el casco se puede usar la tecla sin llevar el bestiario. Quitarlo apaga la luz y pausa el registro. Si se retoma lejos del camino, el casco indica las coordenadas del último tramo conocido.

**Luz.** Las llamas marcan hasta diez bloques del camino de regreso y se detienen ante un obstáculo. Se mide la longitud del recorrido, incluidos los giros y desniveles. Un brillo tenue ilumina visualmente el suelo de cada marca. Solo lo ve el dueño. El cálculo de apariciones y la iluminación del mundo se mantienen intactos. Desactivá `threadLight` en el cliente si preferís ver solo partículas.

**Visión durante el destello.** El destello oculta el mundo y la interfaz. Los Fantasmas siempre se distinguen en celeste. Desde el nivel I, el casco añade un contorno negro al resto de los creepers a la vista dentro de 16 bloques. En el último segundo vuelve la visión. Funciona fuera del evento, incluso sin ruta. Con destello oscuro, el Fantasma conserva el celeste y los demás contornos son blancos. En **A ciegas** seguís necesitando estudiar al Flashbang y derrotar a otro creeper bajo el efecto.

**Distancia útil.** La ruta registra los bloques recorridos con su altura y suma las distancias entre ellos. El límite mide longitud de camino, no tiempo, pasos ni cantidad de puntos. Al volver a un punto anterior por el mismo paso transitable, recortar el rodeo y devolver su distancia al contador. Un desvío de 300 bloques que vuelve al mismo cruce libera esos 300 bloques. No unir pasillos separados por roca ni pisos superpuestos. Mostrar distancia restante y avisar al 80 % y al 95 %. Al llegar al máximo conservar desde la entrada hasta la última posición válida, avisar y reanudar al volver sobre el tramo guardado. Nunca descartar el inicio en silencio.

Se guarda una ruta por jugador y dimensión. Volvé a un tramo conocido para reanudarla. El casco se pausa al quitarlo, al cambiar de dimensión, al usar un teletransporte incluso corto o al detectar saltos de posición de más de cuatro bloques en un tick. Si el paso se bloquea o hay un desnivel peligroso, el casco avisa. No registra ubicaciones de muerte.

### Legendarios

**La tormenta eterna · Cadena de tormenta · arco o ballesta · I–III**

Un disparo totalmente cargado que daña a un hostil encadena relámpagos entre enemigos cercanos, incluso bajo techo y con cielo despejado. Alcanza 2 / 3 / 4 objetivos adicionales, con hasta 6 bloques y visión directa entre saltos. Cada salto causa el 50 % del daño efectivo del impacto original tras la absorción, con tope de 6 puntos por enemigo. Si el blanco está solo, la descarga se concentra en él y añade 2 / 3 / 4 puntos al golpe en vez de encadenarse.

Recarga de 2,5 s desde la activación, incluida la descarga contra un blanco solo. Una cadena por disparo, incluso con Multidisparo o Perforación. No repetir objetivos, iniciar incendios, cargar creepers ni alcanzar aliados. Una flecha de 10 puntos contra un grupo en nivel III puede repartir 30 puntos en total. Comparar ese máximo con un arco normal y ajustar primero los saltos.

**La noche del horizonte · Dominio gravitatorio · pechera · I–III**

Extender el alcance para colocar y romper bloques e interactuar con cofres en 1 / 2 / 3 bloques. Atraer objetos recogibles y experiencia en un radio de 4 / 6 / 8 bloques. Una pieza para levantar un techo desde el suelo, trabajar sobre un barranco y recuperar el botín que cayó al fondo. Poder apagar el imán desde el bestiario sin perder el alcance.

Mantener el alcance de ataque normal. Exigir línea de visión, permisos y espacio en inventario para objetos. Respetar propiedad y demora de recogida. Ignorar objetos recién arrojados por el propio jugador hasta que salga del radio. No atravesar paredes ni competir con otro jugador que ya está recogiendo el objeto. Elegir esta utilidad o la resistencia de Velo espectral.

### Excepcionales

**La luna rota · Filo lunar · espada · I–II**

Con la onda disponible, un ataque completamente cargado lanza una media luna que atraviesa hasta 3 / 5 hostiles a lo largo de 8 / 12 bloques. Se puede lanzar al aire apuntando a un enemigo distante. Inflige el 50 / 65 % del daño base del golpe cargado, sin multiplicar críticos. Se detiene en bloques sólidos. Un objetivo alcanzado por la hoja o su barrido no recibe daño de la onda del mismo ataque. Cobrar una sola unidad de durabilidad por ataque que conecte. Recarga de 1,25 s tras lanzar la onda. El golpe de espada conserva su cadencia normal. Probar pasillos, grupos y enemigos voladores.

**El colapso · Impacto sísmico · botas · I–II**

Mantener sigilo durante los últimos 0,25 s de una caída de al menos 7 bloques para prepararla. Una grieta luminosa y un sonido confirman la carga. Al aterrizar sobre suelo firme absorber el daño de caída y emitir una onda que empuja a los enemigos. Sin rotura de bloques, fuego, mascotas ni daño a otros jugadores.

- La onda convierte el 50 / 75 % del daño de caída potencial antes de Caída de pluma, con un tope central de 8 / 12 puntos. Aumentar el radio con la altura hasta 4 / 6 bloques y reducir el daño hasta cero en el borde. El empuje también crece con la caída.
- La primera carga está disponible al obtenerlo. Recuperarla al recorrer 16 bloques a pie sobre suelo firme o al acertar tres golpes cuerpo a cuerpo completamente cargados contra hostiles. Mostrar el progreso en las botas y en la barra rápida. Guardar la carga por jugador. Sin carga, el aterrizaje aplica las reglas normales de caída. Caída de pluma sigue funcionando.
- Con un golpe descendente de mazo, conservar el golpe y emitir la onda contra los demás enemigos. Excluir al blanco principal y consumir la carga una sola vez. Probar primero sin rebote. Un eventual rebote nunca recarga el efecto.
- Ensayar ambas habilidades en las mismas botas. Mantener sigilo al caer elige Impacto sísmico. Si se usó Vendaval en ese salto, descontar del cálculo de potencia la altura aportada por el tornado. El rebote no rearma el salto ni genera otra onda. Guardar el estado en el jugador para evitar reinicios por cambio de equipo.

### Pruebas de equilibrio

**Recargas.** Solo se limita el efecto especial. El arma sigue funcionando normalmente. Un destello discreto en el icono de la barra rápida indica que volvió a estar disponible. Medir las recargas por jugador y encantamiento en el servidor para que cambiar de equipo no permita repetir el efecto. Mantener Vendaval, Zancada, Hilo de almas y Dominio gravitatorio sin esperas. Impacto sísmico conserva su recuperación por movimiento o combate.

Comparar equipo sin premio, con nivel I y con nivel máximo. Recorrer una cueva con cruces, un bucle, un pozo y una salida bloqueada. Volver después de reconectar y comprobar el límite de distancia. Probar Estela tóxica contra un enemigo inmóvil y una fila en movimiento, Velo espectral con bajas simultáneas y las armas legendarias y excepcionales en combates de 30 s contra uno y seis hostiles. Revisar disparos múltiples, cambios de equipo y dos jugadores disputando botín. Si un nivel I resulta irrelevante, mejorar su efecto inicial antes de añadir más niveles.

## Compatibilidad

### Adaptación a la configuración

**Regla heredada de la 2.1.0.** El contenido imposible desaparece de las páginas, siluetas, avisos, sorteos y requisitos. El progreso histórico permanece. Al reactivar una variante o evento se recupera su historial, con los premios ya cobrados identificados. Distinguir entre deshabilitado, pendiente de desbloqueo y temporalmente fuera de bioma.

| Cambio del servidor | Comportamiento de partida propuesto |
| --- | --- |
| Falta un protagonista de una pareja normal | Para el primer ensayo exigir ambos para mantener la identidad del encuentro. Ocultar la ficha si uno está deshabilitado. Queda por validar si alguna pareja admite una versión de un solo protagonista. |
| Se deshabilita Fantasma | Ocultar Visitantes y, con el criterio anterior, Oscuridad profunda. Eliminar el fragmento blanco de La luna rota. |
| Se deshabilita Tempestad o Singularidad | Ocultar su legendario y El colapso. Si falta Tempestad quitar también el fragmento azul. El otro legendario conserva su partida independiente. |
| Se apaga un legendario como evento | Si su prerrequisito para El colapso resulta imposible, excluir El colapso. No inventar una victoria ni exigir un evento inaccesible. |
| Quedan menos de dos tipos de fragmento o menos de dos eventos previos posibles | Excluir La luna rota cuando resulte imposible cumplir sus requisitos. Evaluar dependencias sin contarla como prerrequisito de sí misma. |
| Un evento activo pierde sus condiciones obligatorias | Cancelar de forma segura, quitar bonificaciones y restricciones temporales, avisar y conservar historial. En La luna rota recalcular antes las fases restantes. |
| Se apaga todo el sistema | Detener sorteos, apariciones especiales y efectos ambientales. Mantener el resto del mod y los cambios base de las variantes según su configuración propia. |

**Opciones del mundo.** La [configuración común](PERSONALIZACION.md#configuración-de-fenómenos) conserva los interruptores de los nueve fenómenos. El servidor controla la frecuencia, los requisitos de actividad, el presagio, la duración, los descansos, la selección, la participación, los refuerzos, las explosiones, el sueño y la economía del bestiario. Falta evaluar la protección de bloques por evento. Al completar El colapso, revisar el bloqueo del sueño previsto en el diseño.

**Opciones locales.** Los siete eventos jugables comparten el [menú de imagen y sonido](PERSONALIZACION.md#imagen-y-sonido-de-los-fenómenos). Al sumar eventos, integrar sus efectos en `EventPreferences`. Mantener el modo de destello oscuro y volumen del Flashbang. Ofrecer información por forma y texto si falta color, sonido o cielo visible. Probar nubes rápidas, detalladas, apagadas y shaders del modpack. Evitar capas que se corten al mirar hacia arriba.

### Estado que debe sobrevivir a una recarga

| Ámbito | Datos mínimos para retomar correctamente |
| --- | --- |
| Mundo | Próxima fecha, última ventana evaluada, historial de elecciones y descansos. Evento en curso, identificador único, hora de comienzo, fase, fin previsto, zona y secuencia ya elegida. |
| Jugador | Cama vinculada, contadores de casa, viaje y cueva, última medición de distancia, participación por episodio, muerte, avisos entregados, historial por tipo, desbloqueos, premios y números de edición. Añadir la ruta de Hilo de almas por dimensión, los conocimientos y aplicaciones gratuitas por evento, el saldo de Velo espectral, las recargas y la carga de Impacto sísmico. |
| Criatura y objetos | Procedencia de refuerzos, protección permanente del Fantasma de Visitantes, vencimiento de mejoras temporales y datos del dueño y triunfo en cada reliquia. |
| Cliente | Estado visual recibido al entrar o cambiar de dimensión. Descartar el estado al terminar, desconectar o salir del mundo. Conservar preferencias locales. |

El servidor decide las tiradas, fases, daño, progreso y cobros. El cliente presenta las señales y efectos. Reconciliar el estado al cargar para que un evento terminado no deje el sueño bloqueado, colores persistentes o mejoras huérfanas. No reiniciar el calendario ni los premios de una partida importada. Antes de guardar nuevos registros, revisar la migración desde un mundo real de la 2.1.0 en una copia.

### Referencias de implementación

| Área | Referencias y precauciones |
| --- | --- |
| Progresión | [WorldDays](../src/main/java/ar/hardcorecreepers/core/WorldDays.java), [Progression](../src/main/java/ar/hardcorecreepers/core/Progression.java) y [VariantProfiles](../src/main/java/ar/hardcorecreepers/core/VariantProfiles.java). Respetar el calendario y el aviso anónimo ya trabajado. |
| Calendario y pruebas | [EventPace](../src/fuseCheck/java/ar/hardcorecreepers/core/EventPace.java) es un ensayo aislado. Falta reconstruir la actividad, la selección y la persistencia en el servidor. |
| Registro y premios de evento | [EventBook](../src/main/java/ar/hardcorecreepers/core/EventBook.java) guarda aprendizaje, usos y cobros aparte del historial del calendario. [EventPages](../src/main/java/ar/hardcorecreepers/core/client/EventPages.java) presenta las fichas. Falta la entrega física de reliquias. |
| Apariciones e IA | [SpawnWeights](../src/main/java/ar/hardcorecreepers/core/SpawnWeights.java), [IA](IA.md), [CreeperTactics](../src/main/java/ar/hardcorecreepers/core/CreeperTactics.java), [Singularity](../src/main/java/ar/hardcorecreepers/core/Singularity.java) y [perfiles](PERSONALIZACION.md). Revisar también las funciones de datos existentes. |
| Explosión y nube | [BlastEmitter](../src/main/java/ar/hardcorecreepers/core/client/BlastEmitter.java), [SkullPuff](../src/main/java/ar/hardcorecreepers/core/client/SkullPuff.java), [BlastPreferences](../src/main/java/ar/hardcorecreepers/core/BlastPreferences.java) y [SurvivalChallenges](../src/main/java/ar/hardcorecreepers/core/SurvivalChallenges.java). Separar la calavera visual de la nube persistente. |
| Diario y cobros | [BestiaryRoster](../src/main/java/ar/hardcorecreepers/core/BestiaryRoster.java), [BestiaryScreen](../src/main/java/ar/hardcorecreepers/core/client/BestiaryScreen.java), [GoalRewards](../src/main/java/ar/hardcorecreepers/core/GoalRewards.java), [Collectibles](../src/main/java/ar/hardcorecreepers/core/Collectibles.java) y [Trophies](../src/main/java/ar/hardcorecreepers/core/Trophies.java). Revisar el filtrado dinámico y las recompensas ya retiradas. |
| Idiomas | [Español](../src/main/resources/assets/hc5core/lang/es_ar.json) e [inglés](../src/main/resources/assets/hc5core/lang/en_us.json). Mantener claves equivalentes y comprobar el resultado en ambos clientes. |

## Pruebas

**Disponible hoy.** Ejecutar `.\gradlew.bat --offline check` para las verificaciones del mod y del [calendario con participantes simulados](../src/fuseCheck/java/ar/hardcorecreepers/core/EventCalendarCheck.java). Para jugar [Tormenta de arena y probar Vendaval](pruebas/2.2.0-fase-4.md), ejecutar `.\probar-fase-4.ps1` y pulsar K en el desierto. El comando `/hc5_events test sand` conserva la simulación de 35 segundos sin premios.

**Selector de eventos.** Ejecutar `.\probar-eventos.ps1` para recorrer las pruebas disponibles en una sola partida. J abre el selector y K inicia el escenario elegido. Al terminar los nueve, probarlos todos en la misma partida y comprobar que las mejoras temporales del encuentro anterior desaparecen y las recompensas se conservan.

**Combate global.** `.\probar-fase-4.ps1 -PglobalSmoke` abre una única partida aislada que prueba las dos explosiones, la atracción y las cinco fases. Ver el [recorrido de prueba](pruebas/2.2.0-fase-4.md#prueba-de-combate-global).

**Pendiente.** Vincular el laboratorio a la ambientación, criaturas y mecánicas de cada fenómeno a medida que se implementen. Antes de publicar, separar los controles de simulación de las opciones definitivas.

### Orden de validación de la versión de desarrollo

1. **Base y regresión.** Registrar el estado de una copia de la 2.1.0, su configuración, libro, logros, recompensas y rendimiento. Revisar los cambios de desarrollo existentes.
2. **Variantes por separado.** Medir el reparto de estreno, cotejarlo con Hábitat y comprobar el aviso. Probar contornos en una montaña, una cueva y una casa con ventanas. Comparar el gas y el rastreo con la 2.1.0 antes de introducir cambios de evento.
3. **Calendario, contexto y avisos.** Confirmar acumulación y persistencia, elección global, participación y finalización antes de añadir más escenarios.
4. **Un evento normal completo.** Probar Tormenta de arena con cielo, nubes, apariciones de día, tornados por salto, humo por explosión y cierre. Obtener la evaluación del autor jugando antes de repetir el patrón en bosque, pantano, casa y cuevas.
5. **Legendarios de a uno.** Validar el día eléctrico y la noche gravitatoria por separado, también bajo tierra. Ajustar densidad, daño y cobertura antes de introducir las interacciones.
6. **Excepcionales.** Probar La luna rota con distintas selecciones de variantes. Dejar El colapso para cuando ambos legendarios funcionen bien. Comparar los aumentos de potencia por separado y luego juntos.
7. **Diario y premios.** Validar Vendaval en botas equipadas y en inventario. Después probar la primera reliquia, su reposición y las cuatro miniaturas juntas en un estante.
8. **Regresión final.** Ensayar el conjunto con el modpack completo, una copia del mundo y un servidor con varias personas. Probar el inicio natural sin intervención. Documentar resultados antes de preparar una publicación.

### Lista de aceptación

- [ ] Simular estrenos simultáneos, mínimos del normal, días salteados, pesos cero y zonas con evento. Probar los dos saltos de Vendaval y las caídas con y sin mazo, Caída de pluma, carga disponible y agotada, cambio de botas y reconexión.
- [ ] **Después de cada evento o cambio jugable**, dejar al autor una copia de prueba con **K** para iniciar el escenario completo, con criaturas y mecánicas reales. Repetir K para detenerlo y volver a probar. Mantener este acceso aislado del entorno normal. La tecla K del laboratorio permite probar el evento elegido.
- [ ] Distinguir claramente prueba forzada y evento natural. Los ensayos no consumen el calendario de la partida real ni conceden premios reales. Si se necesita probar el cobro, usar datos de la copia.
- [ ] Comprobar 127, 128, 129, 144 y 145 bloques, dos camas, una aldea, mudanza, base compartida, mina bajo la casa, viaje sin cama, 500 + 500 bloques, 30 minutos repartidos, inactividad, sueño y reconexión.
- [ ] Registrar varias secuencias naturales y comprobar la frecuencia de 5–10 días, la variedad de escenarios y la ausencia de tiradas duplicadas en multijugador. Revisar que las noches y los excepcionales tengan oportunidades reales.
- [ ] Verificar de día y de noche el número de apariciones y la proporción de variantes. Revisar especialmente interiores, perímetros iluminados, zonas protegidas, límites por grupo y biomas del modpack.
- [ ] Confirmar que el Corruptor se ve y suena distinto en cualquier encuentro sin romper los logros 21 y 35. Medir intentos y fallos del Cazador. Comparar rayos ordinarios y potenciados, incluso con otros mods de combate.
- [ ] Comprobar que los Fantasmas de Visitantes no rompan bloques durante ni después del evento. Revisar Flashbang con efectos mínimos. Probar globales desde una cueva, una pradera, una montaña y una base.
- [ ] Probar el día 29 y el 30, luna incorrecta, dos victorias iguales y dos diferentes. Para El colapso, comprobar los días 49 y 50, una sola victoria legendaria, victorias repartidas entre jugadores y ambas de una misma persona.
- [ ] Validar bloqueo y liberación del sueño, cambio de dimensión, servidor vacío, reinicio a mitad de fase, tiempo detenido, muerte y desactivación durante el evento. Confirmar la limpieza de clima, audio, niebla, marcas, pesos y mejoras.
- [ ] Desactivar y reactivar variantes y eventos. Verificar fichas, siluetas, requisitos adaptados, progreso y premios anteriores. Probar con solo Normal, sin especiales y con todas las variantes deshabilitadas.
- [ ] Comprobar un premio pendiente, una reposición, inventario lleno, doble clic y reconexión. Verificar que la edición anterior deja de poder colocarse. Confirmar los textos en español e inglés.
- [ ] Colocar y retirar las cuatro reliquias en un estante, con obstáculos y en un límite de sector. Verificar propiedad, una sola pieza recuperada y modo estático. Confirmar que los cinco normales no ofrecen decoración.
- [ ] Comprobar que los nueve encantamientos solo se aplican y mejoran en el bestiario. Probar mesa, comercio, pesca, botín, yunque, préstamo de equipo, dos piezas idénticas, doble clic, materiales insuficientes y pérdida del bestiario. Confirmar que Baluarte mantiene sus fuentes.
- [ ] Recorrer con Hilo de almas una ruta con bucles y dos pisos, agotar la distancia y volver. Verificar controles reasignados, pausa, reconexión y luz tenue sin modificar el nivel de luz del servidor.
- [ ] **Antes de publicar**, comprobar que las teclas del laboratorio, sus traducciones y los asistentes de prueba queden fuera del producto final. Inspeccionar el JAR y confirmar que los eventos funcionan naturalmente sin el laboratorio. Actualizar wiki bilingüe, registro de cambios y notas de versión solo cuando se haya validado lo implementado.

**Pendientes para decidir con las pruebas.** Frecuencias finales por categoría, duración y presupuesto de cada escena, reglas para parejas incompletas, participación mínima y sueño de La luna rota en servidor, potencia del olfato y de El colapso, posible extensión del gas, costes de mejora, alcance de la iluminación local y legibilidad de las cuatro miniaturas. La prioridad es que cada situación se entienda y valga la pena jugarla por sí misma.
