# Etapa 7.2 · Rendimiento y supervivencia

13 de diciembre de 2026 · Minecraft 1.21.1 · NeoForge 21.1.265 · Java 21

## Qué cambió

Los selectores de creepers vivos ya filtran las entidades muertas mediante `@e`. Se eliminó la lectura redundante de `DeathTime` al buscar variantes, ejecutar habilidades, revisar el equipo y actualizar el aura del Demoledor. Las manos y la armadura se consultan por ranura. En la actualización de perfiles se comprueba primero la revisión y solo se consulta `ignited` si hay cambios pendientes. Se conserva la protección de la mecha encendida.

## Carga controlada

Dos procesos de Minecraft y un servidor dedicado local en la misma PC. Mundo plano de llanura con semilla 7482567, noche fija, perfil Avanzado y dificultad Normal, Improved Mobs 1.16.1 y TenshiLib 2.4.0. Servidor con distancia de vista 4 y simulación 3. Cada cliente a 1280 × 720, distancia 3, partículas al máximo, límite de 120 FPS y VSync desactivado. Cada JVM con cuatro procesadores lógicos visibles y máximos de memoria Java de 1800 MiB en el servidor y 2100 MiB por cliente.

Se midió desde el evento previo al tick hasta entrar al evento posterior. El tiempo incluye el trabajo del mundo, pero excluye la espera entre ticks y la preparación del escenario en el auxiliar de prueba. El p95 es el tiempo que alcanzó o mejoró el 95 % de las muestras. A 20 ticks por segundo hay 50 ms por tick.

| Creepers | Ticks por versión | Media antes → después (ms) | p95 antes → después (ms) | Máximo antes → después (ms) |
| --- | ---: | ---: | ---: | ---: |
| 0 | 240 | 0,75 → 0,73 | 1,07 → 1,12 | 1,57 → 1,48 |
| 22 | 290 | 1,75 → 1,65 | 4,03 → 3,51 | 12,71 → 34,60 |
| 66 | 290 | 1,96 → 1,82 | 5,72 → 4,04 | 9,86 → 7,66 |
| 132 | 300 | 3,03 → 2,53 | 10,11 → 5,38 | 18,07 → 10,36 |

Se descartó un ensayo preliminar porque el auxiliar dejaba entidades de la ronda anterior y fallaba al modificar la colección durante el recorrido. Tras corregirlo se verificó el recuento cada diez ticks. Con los clientes en espectador se colocaron 2, 6 y 12 ejemplares por variante con IA habilitada, se esperaron 50 ticks y se midió cada grupo. Hubo un pico aislado mayor en el grupo de 22. Con 132, el mayor de los veinte tiempos medianos agrupados por posición en el ciclo de un segundo bajó de 12,43 a 7,38 ms. Se observó una ejecución completa por versión, con variación de IA y recolección de memoria.

[Mediciones por fase y cliente](etapa-7-2.csv). `imtest` corresponde al JAR anterior y `imopt` al optimizado. Las fases `spawn` son las ventanas de preparación, `ai` las mediciones estables y `recovery` el escenario tras retirar los mobs. Los TPS de ventanas cortas se calculan entre las marcas de tiempo del primer y último tick de la fase, por lo que pueden desviarse levemente de 20.

## Gráficos y explosiones

En la primera ejecución Luna rondó los 30 FPS y Sol los 119. En la segunda se invirtieron. Con 132 creepers en la segunda ejecución, Luna promedió 119,04 FPS y Sol 30,01. El límite observado en una de las ventanas ya aparecía en el escenario vacío. No se pudo aislar la causa. La columna de actividad de ventana refleja el estado que informó Minecraft.

Se alternaron seis rondas de 200 ticks con una y cinco Singularidades, encendidas simultáneamente y con IA desactivada. Solo la última ronda permitió romper bloques. En el CSV, `cast`, `collapse` y `burst` son las ventanas consecutivas de carga, agujero negro e impacto. Las partículas se cuentan sobre todo el motor del cliente.

| Singularidades | Terreno | Pico servidor antes → después (ms) |
| --- | --- | ---: |
| 1, primer impacto | Protegido | 21,40 → 22,71 |
| 5, primer grupo | Protegido | 27,87 → 27,61 |
| 1, segunda vez | Protegido | 3,03 → 4,12 |
| 5, segundo grupo | Protegido | 9,15 → 12,02 |
| 1, tercera vez | Protegido | 2,27 → 2,22 |
| 5, tercer grupo | Destructible | 47,27 → 42,10 |

Las 18 detonaciones por versión se registraron en los ticks previstos. La última serie con el JAR optimizado mantuvo 118,53 y 30,01 FPS de media en la ventana de impacto. Los peores fotogramas duraron 31,68 y 63,39 ms respectivamente. Hubo un tirón puntual y quedó poco margen de servidor al romper terreno. Es una única muestra con destrucción por versión. La optimización se dirigió a las consultas periódicas y se mantuvieron los efectos de Singularidad.

Se repitió la última serie cinco veces en otro mundo con el JAR optimizado, un solo cliente y sin Improved Mobs. Se restauró el suelo entre rondas. Las cinco explosiones de cada ronda coincidieron en un tick. Los tiempos de esos ticks fueron 22,90, 17,36, 17,64, 15,52 y 15,55 ms. La cantidad de clientes y los mods cambiaron a la vez, por lo que esta serie se informa aparte.

## Supervivencia sin Improved Mobs

Se usaron dos servidores descartables, cada uno con un cliente. En ambos, el inicio registró un aviso de Mixin por la clase opcional `EventCalls` ausente. El mod inició y completó las pruebas.

- **Hardcore.** Se verificó la dificultad Difícil y el perfil Hardcore. Un normal con escudo en la mano secundaria y un Tempestad con casco perdieron el equipo. Se bloqueó la recogida de objetos y se corrigieron los estados eléctricos alterados. Al pasar al perfil Vanilla quedaron en 20 y 60 PV.
- **Progresión.** Se adelantó el reloj y se generaron diez creepers sin etiqueta por fecha, en los días 1, 2, 3, 4, 6, 8, 10, 12, 15, 18, 21 y 24. A los 52 ticks los 120 habían completado la asignación. Los recuentos de especiales por grupo fueron 0, 0, 0, 0, 3, 2, 3, 2, 4, 5, 4 y 5. Hubo una Singularidad en el último grupo. La muestra comprueba la conversión y el inicio protegido. Es demasiado pequeña para estimar probabilidades.
- **Muerte permanente.** Tras diez bajas de normales inmóviles con espada, el jugador desarmado murió por un Demoledor a unos cuatro bloques. Se comprobó el paso a espectador con una muerte registrada.
- **Libro y muerte en supervivencia.** Dos recetas en diagonales opuestas de la cuadrícula 2 × 2 consumieron los ingredientes y dieron un bestiario cada una. Con conservación de inventario desactivada, el jugador murió por un Demoledor y dejó caer ambos libros y la espada. Se acercaron los objetos al jugador reaparecido para comprobar la recogida. Se recuperaron los dos libros y la espada. Los datos persistentes conservaron la baja de un normal y la muerte por Demoledor.
- **Aura.** A 22, 18, 13, 8 y 5 bloques de un Demoledor inmóvil, el jugador tuvo respectivamente cero, I, II, III y IV de Lentitud. Se limpiaron los efectos entre distancias.
- **Cambio de perfil.** Con dos Tempestades, el paso de Hardcore a Vanilla dejó los 100 PV máximos del que ya tenía la mecha encendida y actualizó a 60 PV al que estaba en reposo.
- **Carga acelerada.** Con aparición natural, ciclo de día y noche y dificultad Difícil, se ejecutaron 24 000 ticks mediante `tick sprint`. El día del mod pasó del 25 al 26. Minecraft informó 0,44 ms por tick durante la aceleración. Se usó para forzar actualizaciones del servidor. El cliente no ataca al mismo ritmo acelerado y las muertes de este tramo se excluyen del análisis de combate.
- **Singularidad.** La ventana de siete segundos de los duelos con dos clientes termina antes del impacto si la variante inicia la mecha a distancia. Se realizó un duelo adicional sin ese límite, a velocidad normal. El jugador a siete bloques sin arma fue atraído hasta quedar a menos de medio bloque horizontal del punto de invocación. Se comprobó la mecha encendida y una sola explosión letal al final del colapso.

## Combate con Improved Mobs

Se activó supervivencia con conservación de inventario y reaparición inmediata. Día 25, perfil Avanzado, dificultad Normal, espada de diamante, armadura de hierro y reposición de salud y comida antes de cada ronda. Los clientes atacaron automáticamente al mob visible más cercano a su alcance con la espada recargada. Sin esquiva deliberada, escudo ni tácticas a distancia. Los resultados describen el escenario y no sirven para ajustar por sí solos la dificultad.

Cada cliente enfrentó un ejemplar de cada una de las once variantes a dos bloques y otro a siete. En cada versión se hicieron 22 rondas de 140 ticks con un enemigo por jugador, retirando supervivientes entre rondas. Después se observaron unos 65 segundos de noche con aparición natural, terreno destructible y dificultad Difícil. En parte de las rondas de combate se ejecutó también otro servidor de pruebas en la misma PC. La comparación principal de rendimiento terminó antes de ese solapamiento.

| Escenario | Bajas por jugadores | Explosiones de creepers | Muertes de jugadores |
| --- | ---: | ---: | ---: |
| Duelos previos | 7 | 35 | 31 |
| Duelos optimizados | 6 | 36 | 32 |
| Noche previa | 0 | 3 | 5 |
| Noche optimizada | 4 | 4 | 7 |

Al consultar los datos persistentes al terminar las rondas con el JAR optimizado, cada jugador tenía las once entradas, tres bajas (dos Flashbang y una Singularidad) y 16 muertes por variantes. Las explosiones propias de los creepers no sumaron bajas. Se observaron avisos de movimiento durante los teletransportes y reapariciones del escenario.

## Memoria y alcance

Se compararon 7111 ticks por ejecución desde el control vacío hasta el final de la ventana nocturna. Ninguno superó 50 ms en los intervalos medidos. Las fases estables de 22, 66 y 132 creepers mantuvieron 20 TPS.

| Proceso | Pico de memoria residente anterior → optimizado (MiB) | Pausa máxima del recolector anterior → optimizado (ms) |
| --- | ---: | ---: |
| Servidor | 812 → 1161 | 12,86 → 25,13 |
| Luna | 1241 → 1296 | 17,75 → 9,61 |
| Sol | 1192 → 1214 | 9,29 → 12,38 |

Se muestreó el conjunto de trabajo del proceso por separado del heap de Java. Para las pausas se descartaron los primeros 30 segundos de cada JVM. El pico residente del servidor aumentó, aunque el mínimo de heap tras recolección del último minuto completo se mantuvo cerca de 238 MiB frente a 232 MiB en el anterior. Ningún proceso registró una recolección completa. La reducción medida corresponde al tiempo de tick. Con unos seis minutos por ejecución no se puede descartar una fuga lenta.

En combate, parte de la prueba coincidió con ventanas de Minecraft en segundo plano, por lo que los FPS de ese tramo no sirven para atribuir cambios al mod. Las mediciones son locales, con clientes automatizados, mundos planos y una selección de mods. No cubren una partida humana de varias horas, latencia de internet, servidores grandes ni el modpack completo. Las partidas existentes quedaron fuera de los ensayos.

## Artefactos

La compilación y los siete chequeos de Gradle finalizaron correctamente. Se compararon los ocho archivos de funciones empaquetados con sus fuentes. Los auxiliares se ejecutaron en un JAR aparte.

- SHA-256 anterior `330d9dc556b54bff5d7f0c7a9c41fabc207c5e7e4448db922aec78457addb445`
- SHA-256 optimizado `79dc4350f20588d95be8ba268a3dadc3e246bac61e1d9c52d9f482eaf3aaae50`
