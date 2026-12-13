# Laboratorio y pruebas

Para la versión 2.0.0, usá `build/libs/hardcore-creepers-2.0.0.jar`. El [laboratorio de IA](IA.md) incluye las diez comparaciones y los controles para volver al comportamiento anterior.

## Etapa 7 · Balance y rendimiento

[Pruebas finales y alcance de las mediciones](pruebas/etapa-7-final.md). Para repetir la verificación de Intocable, derrotá diez normales seguidos sin sufrir daño de creepers. Comprobá que el logro sigue pendiente. Derrotá a un especial y cobrá el premio una vez. En otra partida, sufrí daño de creeper entre el especial y los diez normales para verificar que se pierde la racha. Los logros ya obtenidos conservan el premio registrado.

## Etapa 7.1 · Multijugador y migración

[Resultados, procedimiento y capturas](pruebas/etapa-7-1.md). Se verificaron dos migraciones de la 1.5.0 a la 2.0.0 y dos clientes locales simultáneos con y sin Improved Mobs. Los pendientes de pruebas anteriores se conservan como historial.

## Etapa 7.2 · Rendimiento y supervivencia

[Resultados y procedimiento](pruebas/etapa-7-2.md) · [Mediciones por fase](pruebas/etapa-7-2.csv). Se compararon dos versiones con hasta 132 creepers, dos clientes y detonaciones simultáneas. La prueba de Hardcore se hizo en un mundo aparte sin Improved Mobs.

## Bestiario de la 2.0.0

Pruebas locales de desarrollo en Minecraft 1.21.1 con NeoForge 21.1.265 y Java 21. Se verificó el aislamiento con jugadores simulados y después con dos clientes independientes.

1. Combiná libro y pólvora en las dos diagonales del inventario. Abrí el libro con clic derecho. Verificá que las once fichas empiezan ocultas y el porcentaje es cero. El Normal muestra interrogaciones y las otras diez fichas tienen candado.
2. Mirá hacia un creeper detrás de un muro. Retirá el muro y esperá medio segundo. Verificá que se revele la apariencia y que los atributos sigan bloqueados.
3. Con el botín desactivado, derrotá uno, dos y tres ejemplares de la misma variante. Comprobá el diario después de reaparecer y de volver a entrar. Prestá el libro a otro jugador y verificá que sus datos sean independientes.
4. Contrastá las fichas con los atributos de ejemplares recién invocados en cada perfil. Probá también valores personalizados de vida, velocidad, potencia, mecha, IA y biomas. Verificá la presencia de Improved Mobs con y sin el mod instalado.
5. En automático comprobá los días 1, 2, 3, 4, 6, 8, 10, 12, 15, 18, 21 y 24. La cantidad desbloqueada debe ser 1, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10 y 11. Probá editar el día de desbloqueo, el número de bajas y un peso cero. Verificá que el laboratorio mantenga normales incluso en el día 150.
6. Verificá que una muerte por explosión, una carga letal del Tempestad y la descomposición de la nube del Corruptor actualicen las fichas correctas. Un rayo natural debe dejar intacto el diario.

### Singularidad

[Resultados](pruebas/singularidad.txt) de 44 controles del cliente con Improved Mobs y 36 del servidor dedicado local sin Improved Mobs. JAR de desarrollo con SHA-256 `68df4a9b372805254a72f48acfb03e7c9eb24011de0d6cf7fc35320b0bcac500`.

En una partida aislada se verificaron el encendido, el aviso inicial, el crecimiento físico, el cambio de posición por atracción, Lentitud y la detonación. En la [prueba del tirón](../assets/bestiario/Singularidad-tiron.mp4), el jugador empezó quieto a 10 bloques. A los 60 ticks se había desviado 3,2 bloques de la línea de piedra y a los 83 estaba a 0,64 bloques del creeper, dentro del alcance de la espada. La orientación de la cámara se mantuvo. Las filas ARC registran ticks, X, Z, distancia y ángulo horizontal. Para las condiciones de los logros se usaron daño de prueba, avance controlado de la mecha y un evento de perla simulado con comprobación de posición posterior. También se probó que cobrar el trofeo dos veces falla. Se verificó que el objetivo seguía ileso durante el colapso y que hubo una única detonación al cabo de 38 ticks. En otra prueba con el perfil Avanzado y daño al terreno activado, se midió un [cráter](../assets/bestiario/crater-singularidad.png) de 11 × 11 bloques, 4 de profundidad y 286 bloques retirados sobre pasto, tierra y piedra. El resultado varía según los materiales y la potencia. El [video](../assets/bestiario/Singularidad-polvo-cosmico.mp4) combina capturas del cliente a 20 fotogramas por segundo con los tres sonidos del mod sincronizados en edición. La [repetición a media velocidad](../assets/bestiario/Singularidad-polvo-cosmico.gif) muestra el frente de la onda y cómo se dispersa el polvo cósmico desde el suelo y desde arriba. Con la duración predeterminada, el aro se abre en 13 ticks, permanece abierto 20 y se comprime en 5. El destello alcanza su máximo en 7 ticks y se desvanece durante los 39 siguientes.

En el día 24 se midió el daño a un jugador de prueba con 500 PV en dificultad Normal, sin equipo ni efectos. Se usaron explosiones de Singularidad con la potencia publicada por cada perfil. A 3, 5 y 8 bloques la pérdida de vida coincidió con la estimación sin equipo del bestiario. También se verificó que a un bloque más del radio de cada perfil no hubiera daño directo. [Tabla por distancia](BESTIARIO.md#singularidad).

En el servidor se probaron la selección en los días 23 y 24, la afinidad en cuevas de espeleotemas, los cuatro perfiles y el requisito de once desafíos para el museo. Queda pendiente evaluar el balance en combate libre y con dos jugadores reales.

### Etapa 6 · Secretos y coleccionables

La revisión del diploma pasó [110 controles en cliente y 27 en cada servidor de prueba](pruebas/bestiario-diploma.txt), en Supervivencia y Hardcore. Se comprobó el rechazo del bloqueo con escudo, las cinco explosiones de una misma variante y el tiempo de supervivencia. El [diploma](../assets/bestiario/diploma.png) conservó sus datos al romperlo y volver a colocarlo. Se revisaron la [reposición](../assets/bestiario/reponer-diploma.png) y el [cuadro](../assets/bestiario/foto-familia.png) en el cliente. SHA-256 del JAR de desarrollo `de0fbefec87ca4265e07ebee6822a7549a48e79c2a9e7a067fb9cd984823f6ef`.

El 13 de diciembre se revisaron los logros y el material del trofeo dorado. [Resultados de la revisión](pruebas/bestiario-revision-premios.txt) con 102 controles en cliente y 24 en servidor Hardcore, en entornos locales de prueba. El JAR de desarrollo de esta revisión tiene SHA-256 `1a80ebac4dd608229c487b28500165980ac2da8440c39fb143def98034584886`.

Se comprobaron las bajas por espada, hacha y proyectil, la detonación sin baja, el daño de otro mob, las diez condiciones de estudio, la entrega de la estrella y cinco impactos de explosión tras la protección inicial en Hardcore. Se revisaron [el candado de estudio](../assets/bestiario/desafio-bloqueado.png), [Antes del trueno](../assets/bestiario/antes-del-trueno.png), [el certificado](../assets/bestiario/certificado.png) y [el nombre del dueño](../assets/bestiario/propietario.png). La verificación con dos clientes reales sigue pendiente.

[Resultados de 77 controles en cliente y 14 en servidor](pruebas/bestiario-etapa-6.txt). Se repitieron tras el ajuste visual con los mismos resultados. JAR de desarrollo con SHA-256 `58f0c7c4d5ec7ea8f2b0ec336a064bab9499fa9df5504d5b8329761e4a6a8ed8`. Quedan pendientes las pruebas con dos clientes reales y el balance final.

Se revisaron las [figuras con partículas](../assets/bestiario/coleccion-etapa6.png) y el [aura de los dos Tempestad](../assets/bestiario/tempestad-dorado.png). Dos capturas del [cuadro](../assets/bestiario/foto-familia.png) separadas por diez ticks mostraron movimiento de las partículas sobre el paisaje fijo. El lienzo tiene 20 fotogramas de tres ticks cada uno.

El 12 de diciembre de 2026 se probaron las nuevas figuras en una copia de desarrollo con Improved Mobs y TenshiLib. Se prepararon los diez desafíos, una muerte por flecha de esqueleto con y sin persecución y varias combinaciones de criaturas cercanas. Se verificaron el reinicio de la foto al soltar el libro, la exclusión de trofeos ajenos, la entrega única, la conservación del cuadro al moverlo y el contador compartido entre ambos Tempestad.

El tocadiscos aceptó el disco y empezó la reproducción con señal de comparador 12. FFmpeg decodificó completos el MP3 estéreo y el OGG mono de 120 segundos. El servidor dedicado sin Improved Mobs se probó con objetos habilitados y trofeos desactivados, dos jugadores simulados y un inventario lleno. La tarea Gradle `checkCollectibles` comprueba los recursos del disco, del cuadro y de los avances secretos.

### Etapa 5 · Colección de trofeos

El 12 de diciembre de 2026 pasaron 57 controles en cliente con Improved Mobs y TenshiLib y 15 en servidor dedicado local sin ambos mods. [Resultados de la etapa 5](pruebas/bestiario-etapa-5.txt) y [captura del contador de colección](../assets/bestiario/coleccion.png).

Se prepararon diez desafíos completos, uno con los niveles ya cobrados. Se probaron el inventario lleno, el cobro único, la colocación, la actualización de la placa tras derrotar a un Fantasma y la lectura de datos guardados. Al romper el Fantasma por la base y el Demoledor por arriba se obtuvo un objeto por figura que retuvo los datos al colocarlo de nuevo. Se usaron contadores de prueba para comprobar las abreviaturas y el valor completo al apuntar.

Con dos jugadores simulados se verificaron el cobro automático, la independencia del progreso y la colocación por otro jugador con el dueño fuera de línea. Se comprobó que el trofeo y el registro de bajas se conservan al reiniciar el servidor. Queda pendiente una sesión con dos clientes reales.

La tarea `checkTrophies` valida recursos, orientación, iconos y componentes de las tablas de botín de los diez trofeos. SHA-256 del JAR de desarrollo sin las clases de prueba `ac1a64adb8d815e535e126294047298570fd5f990c602c6932bbc04edb900c46`.

### Etapa 4 · Supervivencia y desafíos

El 12 de diciembre de 2026 pasaron 47 controles en cliente con Improved Mobs y TenshiLib y 18 en servidor dedicado local sin esos mods. [Resultados de la etapa 4](pruebas/bestiario-etapa-4.txt). En el segundo caso Mixin avisó de la ausencia de la clase opcional de Improved Mobs y el servidor arrancó correctamente.

En el mundo de prueba se verificaron la explosión del Flashbang, la diferencia entre quitar el efecto y dejarlo terminar, el tótem, la recuperación, la nube del Corruptor, la leche dentro y fuera de plazo y los premios. Para cubrir los 20 objetivos se simularon las maniobras de IA desde los métodos de seguimiento, se aplicaron cargas y daño controlados y se prepararon contadores de muertes y explosiones. En el servidor se probaron jugadores simulados, objetivos alternativos, migración del diario, cobro automático, reservas y exclusión del laboratorio.

El JAR de desarrollo contiene 37 avances y 38 iconos, incluido el candado. Su SHA-256 es `16a9fcb2fcbb3fdb9b921810adb91f59a4931874c4abb00b693d7a97dd0e64e2`. Queda por probar el recorrido completo en supervivencia natural, un mundo con muerte permanente y una sesión con dos clientes reales.

### Etapa 3 · Logros, premios e iconos

El 12 de diciembre de 2026 pasaron 44 controles en cliente con servidor integrado, Improved Mobs y TenshiLib, y otros 9 en servidor dedicado local con jugadores simulados sin esos mods. [Resultados de la etapa 3](pruebas/bestiario-etapa-3.txt). Al faltar Improved Mobs aparece una advertencia de Mixin por su clase opcional y el servidor continúa el arranque.

Se registraron eventos de fabricación y combate, bajas a distancia, mecha, armadura y racha con daño después de la protección inicial de reaparición. Se usó un diario de prueba para los umbrales de 1000 bajas y el certificado. Se validaron el espacio de inventario, la entrega conjunta de objetos y niveles conservando la fracción, dos solicitudes seguidas, cambio de libro, copia de datos al reaparecer, reconexión y separación de jugadores. Se verificaron los 17 iconos de avances en el cliente. En el servidor dedicado se probó el objetivo 9 con dos bajas y siete niveles, cobro automático y reintento al liberar espacio.

El JAR de desarrollo sin las clases de prueba tiene SHA-256 `fed467ee6e4751ae0dc7c975863bfdfab0b1d97f2bc65fd1319d0a70c071245d`. La tarea Gradle `checkGoalIcons` comprueba los 38 modelos y texturas y la correspondencia de los 17 avances activos.

### Etapa 2 · Navegación, estadísticas y portada

El 12 de diciembre de 2026 se ejecutaron dos pruebas de desarrollo en copias del mundo con servidor integrado. En español con Improved Mobs 1.16.1 y TenshiLib 2.4.0 se aprobaron 69 controles. En inglés sin ambos mods se aprobaron los mismos 69 controles. [Resultados de ambos clientes](pruebas/bestiario-etapa-2.txt).

Se comprobaron las sumas del diario en los cuatro perfiles, la privacidad de fichas ocultas y la agrupación de dos bajas consecutivas en un encuentro. Se midió la altura de las 37 fichas públicas con 133 píxeles de ancho y se revisaron las capturas de los tres marcadores, la navegación, los secretos y la portada. El JAR de desarrollo 2.0.0 sin clases de prueba tiene SHA-256 `8caec5f34a64c6189f7209c6bdaa82198c58d206b7812ab2041ff4acddf9d8e7`.

### Etapa 1 · Atributos y estimación

El 12 de diciembre de 2026 pasaron las [26 comprobaciones locales](pruebas/bestiario-etapa-1.txt) del cliente de desarrollo 2.0.0 con servidor integrado, Improved Mobs 1.16.1 y TenshiLib 2.4.0. Se verificaron las distancias, las barras, la ocultación y el alcance en los cuatro perfiles. Para comprobar la mitigación, se probó netherita, Resistencia y Protección IV. Al quitar la armadura hay que dejar que el servidor actualice los atributos antes de comparar.

Se aplicó al jugador el daño calculado por Minecraft para un Tempestad a tres bloques en terreno abierto, dificultad normal, perfil Avanzado y armadura completa de netherita con Protección IV. La [ficha](../assets/bestiario/atributos-tempestad.png) estimó 30,230173 PV y se midió la misma pérdida al aplicar el golpe. El libro muestra 15,1 corazones de daño y 4,9 restantes. Se comprobó también la [ficha del Normal](../assets/bestiario/atributos-normal.png) y el [progreso de estudio](../assets/bestiario/diario-progreso.png).

El JAR compilado sin el entorno de prueba tiene SHA-256 `cc4b36b6c97f5fe0975ff4522bb967a1d7dbec43977d8b1f2f2ed72c7735a101`. El control `checkBestiaryStats` se ejecuta junto con los demás controles de Gradle.

## Verificación final de la 1.5.0

El 12 de diciembre de 2026 se verificó el mismo JAR en cinco entornos aislados con Minecraft 1.21.1 y NeoForge 21.1.265. Su SHA-256 es `8ef11312d62484f8fa0532df2a32f0f2653959a88be37ffc28fb66b3baa3143f`.

La compilación incluyó `checkLanguage` y `checkStormFuse`. Las 142 comprobaciones en Minecraft pasaron sin fallos.

| Escenario | Sin Improved Mobs | Con Improved Mobs 1.16.1 y TenshiLib 2.4.0 |
| --- | ---: | ---: |
| Perfiles, progreso, laboratorio y daño con armadura | 34 | 35 |
| Saltos laterales del Tempestad, obstáculos y límite de velocidad | 33 | — |
| Mecha del Tempestad, rayos, reactivación y avisos al jugador | — | 19 |
| Servidor dedicado, configuración, biomas y dimensiones | 21 | — |

En ambas pruebas de perfiles, la explosión a cinco bloques con armadura de diamante causó 7,44 PV en Vanilla, 24,15 PV en Avanzado y 163,49 PV en Hardcore. Estos valores corresponden al escenario de prueba.

## Pruebas previas de la 1.5.0

### Saltos del Tempestad con cinco cargas

El JAR con SHA-256 `fd8c90ca6087585a12bb8ea65e338afd97c3ef781a3d7b166d6cb0391fed4f01` superó 33 comprobaciones en un cliente aislado sin Improved Mobs. Se inmovilizó la marcha del Tempestad para medir cada salto y se comprobó la elección de flanco con paredes y huecos. Para las descargas quinta a octava se volvió a colocar al jugador a cinco bloques del Tempestad sobre suelo plano antes de cada descarga.

La quinta carga causó 1 PV de daño y completó la bonificación de velocidad de 0,10. La sexta, séptima y octava descarga produjeron saltos de cinco bloques cada 80 ticks, alternando lados, con la misma bonificación y sin daño adicional. Se verificó la desaparición y reaparición en el cliente.

### Mecha progresiva del Tempestad

El JAR de desarrollo con SHA-256 `14bd1ee8b0ad4d73778c732246572a1625dd3d63550ae682703730155abe4b77` pasó la prueba de encendidos controlados en Minecraft con Improved Mobs 1.16.1 y las 21 verificaciones del servidor local sin Improved Mobs. Se controló la dirección de la mecha por código con la IA de navegación inmovilizada para medir los ticks exactos.

- Duraciones máximas observadas en seis activaciones consecutivas del mismo ejemplar, con enfriamiento completo entre encendidos, de 80, 70, 60, 50, 40 y 40 ticks.
- Con 40 ticks se registró un rayo cada 4 ticks durante el primer segundo y cada 2 ticks durante el último. El reinicio tras 100 ticks sin persecución devolvió la duración a 80 ticks.
- Se verificaron la reactivación parcial cerca del final, el aviso rojo en el cliente y la cuenta regresiva en español en el laboratorio. Para repetirlo jugando, seguí [los escenarios de IA](IA.md).
- Gradle ejecuta `checkStormFuse` como parte de `check`. Cubre los intervalos de rayos, el enfriamiento, la persecución sostenida, la reactivación parcial y las mechas personalizadas cortas.

### Perfiles de balance

El 12 de diciembre de 2026 se probó `build/libs/hardcore-creepers-1.5.0-dev.jar` en Minecraft 1.21.1 con NeoForge 21.1.265 y Java 21. SHA-256 `a33130d0944a0508a84de06523a71ce750b2a02c7f62b55b409cd94af4546db6`.

1. En una partida de prueba, abrí `/hc5_profile`. Al entrar por primera vez en un mundo nuevo, comprobá que aparezca el selector. Al actualizar uno existente, comprobá que mantenga Personalizado.
2. Anotá el progreso con `/function hc5:diagnostico`. Cambiá de perfil y volvé a consultar el progreso. El contador debe conservar el avance anterior. Reiniciá el mundo y verificá el perfil activo.
3. En un mundo de pruebas plano, prepará el laboratorio, elegí el perfil y usá **Equipo**. Comprobá la vida máxima y la armadura. Cambiar el perfil por sí solo conserva tu vida. Volvé a usar **Equipo** en cada prueba.
4. Para medir el Demoledor, usá dificultad Normal de Minecraft, nivel manual 0 del laboratorio y una explosión fija a cinco bloques sobre piedra, sin cobertura, bloqueo ni curación. Usá netherita completa con Protección IV. En la prueba automatizada se subió la vida del jugador de ensayo a 1000 PV después de comprobar el kit para poder medir también impactos letales.

| Perfil | Vida del kit | Daño sin Improved Mobs | Daño con Improved Mobs 1.16.1 y TenshiLib 2.4.0 |
|---|---:|---:|---:|
| Vanilla | 10 ♥ | 7,44 PV | 7,44 PV |
| Avanzado | 20 ♥ | 24,15 PV | 24,15 PV |
| Hardcore | 30 ♥ | 163,49 PV | 163,49 PV |

Dos PV equivalen a un corazón. Es una medición puntual. La distancia, el equipo, la dificultad y la cobertura modifican el resultado. El impacto en Hardcore sigue siendo letal a esa distancia.

En cliente se verificaron los cuatro perfiles, los topes, los efectos del Emboscador, la vida del Demoledor y el daño con y sin Improved Mobs. En servidor dedicado local pasaron 21 comprobaciones de configuración, progresión, dimensiones, clima y apariciones. Se verificó aparte que un mundo nuevo guardara el perfil y el progreso al reiniciar. La tarea `checkLanguage` de Gradle comprueba la correspondencia de claves y argumentos entre inglés y español, además de las traducciones usadas en las funciones del juego.

## Verificación de la 1.4.0

El 12 de diciembre de 2026 se probó el mismo JAR en Minecraft 1.21.1 con NeoForge 21.1.265 y Java 21. SHA-256 `08139619cdc062d8847cbd78230ad9a30ca957637334488af898ce30fd6f6eb8`.

| Prueba en mundos aislados | Comprobaciones superadas |
|---|---:|
| Diez variantes con IA actual y clásica | 20 |
| Rastreo, cobertura y aviso del Cazador sin Improved Mobs | 40 |
| Mismos escenarios con Improved Mobs 1.16.1 y TenshiLib 2.4.0, con rotura de bloques desactivada | 40 |
| Cargas, salto lateral y reaparición del Tempestad | 17 |
| Servidor dedicado local, progresión, habilidades y reglas de aparición | 21 |

En la primera corrida, el Emboscador se desplazó 0,27 bloques desde el punto de aparición y superó el umbral de 0,2 de la prueba. Para distinguir el movimiento inicial de la espera efectiva, se midió la duración de la táctica y se comprobó que retomara la persecución. La segunda corrida registró 60 ticks de espera, sin desplazamiento durante la medición, y más de cuatro bloques de avance posterior.

### Rastreo detrás de obstáculos

1. En un mundo de prueba, prepará el laboratorio en supervivencia. En `/hc5_ia` elegí **Escenarios con bloques → Colocar muro** antes de invocar al Cazador y al Flashbang por separado.
2. El Cazador debe detectarte recién cuando te asomes. Verificá la distorsión del nombre y el aviso rojo **TE VIO**. Escondete y movete a un costado. Comprobá que la marca roja queda fija, que te pierde tras 5 segundos y que retoma la persecución si te volvés a mostrar antes.
3. El Flashbang debe detectarte sin haberte visto y rodear el muro sin encender la mecha mientras te cubre. Repetí a dos bloques de distancia con piedra en el medio. Dejalo inmóvil y movete sin salir de la cobertura. Debe actualizar su ruta y mantenerte como objetivo más de diez segundos. Al salir del alcance o pasar a creativo o espectador, debe perderte.
4. Repetí la aparición detrás del muro con **1.3** y con el Normal. No deberían detectarte mientras sigas oculto. Probá con y sin Improved Mobs.

En la prueba aislada con Improved Mobs 1.16.1 y `"Breaker Chance" = "0.3"`, un Normal detectó al jugador oculto. Con el valor del laboratorio (`"0"`) y sin Improved Mobs, el Normal esperó a tener visión. Para comparar los resultados, registrá también el valor de `"Breaker Sight Ignore"` en `config/improvedmobs/common.toml`.

Para probar la versión 1.3.0, usá el JAR local `build/libs/hardcore-creepers-1.3.0.jar` en el perfil de pruebas **hardcore - desarrollo creepers**. En un mundo nuevo con los valores predeterminados, `/function hc5:diagnostico` debe indicar progreso inicial 0 y Core activo. Comprobá también la [configuración de variantes](DESIGN_SPEC.md#configuración-de-variantes) y la [migración](DESIGN_SPEC.md#migración-desde-versiones-anteriores). Las rutas y los comandos de Improved Mobs de las secciones históricas reproducen **V5.3 + Core V5.2**.

La evidencia de compilación y carga está en el [registro del hito 1](MILESTONE_1.md). Las [pruebas del hito 2](MILESTONE_2.md) cubren mechas, daño, rayos y equipo. Las [pruebas de V5.3](V5_3.md) cubren la conversión de Normales, el tope de estadísticas y el despawn en CurseForge.

## Personalización

Usá un perfil aislado con una partida descartable y comandos habilitados. Restaurá cada ajuste de la [guía](PERSONALIZACION.md) después de la prueba.

1. Antes de crear el mundo, elegí progreso inicial 127 y tope de estadísticas 55. En automático, el diagnóstico debe mostrar esos dos valores por separado. Bajá el tope de progreso a 30 y volvé a 500. El progreso anterior debe recuperarse. Con el ciclo de día detenido y velocidad 0.5, avanzar 1000 ticks con `/time add 1000` debe sumar 500 a `#progress_ticks`.
2. Desde el menú del mundo, cambiá la vida del Normal a 39 y salí con Aceptar. Verificá el TOML y `/data get storage hc4:variant_profiles values.normal.maxHealth`. Restaurá el valor predeterminado.
3. A nivel 127 dejá solo el Flashbang activo. Probá `/function hc4:prob/draw` y `/scoreboard players get #chosen hc4.sys`. Esperá 9. Con peso 0 en el bioma actual esperá -1. Repetí con la dimensión y el clima. Si queda solo el Normal, esperá 0.
4. Aplicá el ejemplo del Emboscador. En supervivencia, a siete bloques, comprobá Veneno III durante nueve segundos, ausencia de ceguera y una recarga inicial de 185 ticks. Repetí fuera del radio.
5. En el cliente, cambiá solo el color del Corruptor a `49FF70`. Comprobá que la calavera se vea verde y que la zona persistente siga violeta. Probá el silencio de la detonación con volumen 0 y restaurá los ajustes.

## Biomas, recompensas y Tempestad

- En una partida de prueba, fijá la dificultad del laboratorio en 250 y tomá una muestra de 1000 elecciones en bosque y en desierto. El peso del Emboscador sube en el primero y el del Kamikaze en el segundo. Para comprobar el Normal, usá dificultad 25. Con las reglas predeterminadas, el sorteo en el Nether y el End debe dar `#chosen = -1`.
- Al matar cada variante como jugador, compará el extra con la [tabla de pólvora](PERSONALIZACION.md#biomas-preferidos-y-pólvora). Con `doMobLoot false` no debe caer pólvora.
- Esperá a que termine la protección de entrada al mundo. Con un Tempestad inmóvil que persiga a un jugador sin armadura a cuatro bloques, verificá que pierda 1 punto de salud por cada carga nueva, hasta cinco. Mantené al jugador en el lugar otras dos ráfagas. No debe seguir perdiendo salud ni aparecer fuego. Repetí a siete bloques y detrás de una pared.

## Animaciones de explosión

En un mundo de pruebas con comandos, usá `/function hc5:lab/preparar`, elegí la distancia con `/function hc5:lab/distancia/10` y, en supervivencia, ejecutá `/function hc5:lab/blast/normal`. Para comparar las variantes más grandes, usá un segundo jugador en espectador o alejate del punto de prueba. Las explosiones del laboratorio pueden ser letales.

- Repetí la prueba del Normal con `mobGriefing` activado y desactivado. En ambos casos se debe ver un centro blanco sobre el suelo seguido por una expansión gris. Con partículas mínimas deben quedar el centro y tres bocanadas.
- Probá `/particle hc5core:creeper_blast{variant:"demoledor",power:12.0f} ~ ~ ~8 0 0 0 0 1` para ver solo la animación a ocho bloques hacia el sur. Cambiá la variante y la potencia según la [tabla de potencias efectivas](DESIGN_SPEC.md#5-potencia-multiplicadores-y-fuse). Tempestad usa 10, con la carga ya incluida.
- Compará Acechador y Emboscador a igual potencia. El primero deja trazos amarillos bajos y el segundo levanta polvo verde y hojas que caen girando. Las almas del Fantasma se dispersan hacia afuera y ascienden a distinta velocidad. Cazador muestra tres pares de barridos rojos y Kamikaze expande un anillo bajo de fuego y lanza brasas en arco con humo, sin prender fuego a bloques. Sobre el polvo violeta del Corruptor se forma una calavera de humo durante aproximadamente un segundo. Con partículas mínimas se omiten el anillo y la calavera. Demoledor eleva una columna de humo, Tempestad dibuja una espiral de chispas y Flashbang produce un destello corto.
- Con partículas completas, compará las llamas de alma durante la detonación del Fantasma con las de su aura. Las de la detonación se amplían un 65 %. En Tempestad, cada chispa de la explosión dura de 24 a 34 ticks y se sigue viendo después de los rayos. Comprobá también el cegamiento de Flashbang. El comando de partículas no activa habilidades, daño ni sonido.

## Espacio para aparición y conversión

- **Compilación e instalación.** `gradlew.bat --offline build` terminó correctamente con Gradle 9.3.1 y Temurin 21.0.13.1. El JAR local `build/libs/hardcore-creepers-1.0.1.jar` y el instalado en el perfil de pruebas coinciden en SHA-256 `74f1dd0e9a6de7b0bca077675863216ec8d4cf7b06c442cf456fe443ce613e2f`.
- **Carga.** `runServer` abrió mundos descartables en Minecraft 1.21.1 y NeoForge 21.1.265. Las pruebas iniciales se ejecutaron con el mod solo y con Improved Mobs 1.16.1 más TenshiLib 2.4.0. La versión 1.0.1 repitió la prueba con ambos complementos del perfil, con 21 verificaciones satisfactorias. La apertura del cliente completo de CurseForge queda pendiente.
- **Comportamiento.** Se comprobaron los nueve perfiles de fábrica bajo un techo de dos bloques. Cupieron Normal, Acechador, Emboscador, Kamikaze y Fantasma. Con tres bloques de altura libre, un candidato a Demoledor se conservó como Normal sin recuperar salud. El Demoledor también quedó bloqueado en un pasillo de un bloque de ancho y se aplicó donde había cuatro bloques de altura y suficiente ancho. Al retirar el techo se pudo convertir al mismo ejemplar. Un cambio de escala por configuración quedó pendiente hasta retirar el techo. El laboratorio rechazó la invocación y la prueba de explosión en el punto obstruido.
- **Otros mobs.** En el recorrido de clasificación con Improved Mobs instalado, un zombi y un devastador conservaron su escala base y quedaron fuera de la clasificación. Los 42 ajustes de escala del datapack histórico de Improved Mobs tienen valor cero. Los registros locales están en `build/collision-qa-standalone.log` y `build/collision-qa.log`.

## Mecha del Acechador

La compilación local `1.0.2-dev` pasó `gradlew.bat --offline build` con Gradle 9.3.1 y Temurin 21.0.13.1. En un mundo descartable con NeoForge 21.1.265, Improved Mobs y TenshiLib, un Acechador nuevo tenía `Fuse:40s`. Un ejemplar preparado con `Fuse:60s` quedó en `Fuse:40s` al actualizar su perfil y conservó la mecha irreversible. También se ajustó `[acechador].fuseTicks` a 40 en la configuración del perfil de pruebas. El registro del servidor está en `build/collision-qa.log`.

## Pruebas pendientes de Flashbang y efectos de variantes

- En el mundo descartable, abrir `/function hc5:lab/preparar` y probar `/function hc5:lab/spawn/flashbang`. Comprobar que el aviso se oye desde su dirección al adquirirte como objetivo con línea de visión. Al acercarse, el volumen sube gradualmente y el intervalo cae a 3 s, 2 s, 1 s y 0,2 s. Con `/function hc5:lab/muestra`, comprobar que Flashbang ocupa en torno al 20% de los sorteos de especiales.
- En supervivencia, usar `/function hc5:lab/distancia/5` y `/function hc5:lab/blast/flashbang`. Comparar con una prueba fuera de alcance y otra con un muro sólido. Verificar pantalla blanca, tono continuo sin cortes durante 100 ticks, daño bajo y terreno intacto. Quitar el efecto antes del final y confirmar que el sonido se corta. Renovar el efecto con otra detonación y comprobar que el tono se prolonga sin duplicarse.
- Con Tempestad, observar las chispas antes y después de una y cinco cargas. Confirmar que los rayos alrededor son silenciosos y que siguen sin causar daño, prender fuego o aumentar la velocidad.
- Comprobar Veneno II del Emboscador y Wither II del Corruptor. Con `mobGriefing` activo, probar en terreno homogéneo que el Acechador conserva el daño a entidades y deja intactos los bloques cuyo centro esté a más de 2,5 bloques.
- Detonar un Normal administrado con una poción activa y comparar con un creeper vanilla en la misma condición. Verificar que el primero suprima el remolino de color y que la nube conserve su efecto. Repetir con el Corruptor y comprobar el polvo morado y Wither II.

## Verificación de distribución de 1.0.0

`gradlew.bat build --offline` terminó correctamente con Gradle 9.3.1 y Java 21. El JAR declara la versión 1.0.0 y conserva el identificador `hc5core`. Se normalizaron los finales de línea de los datos del mod para reproducir el JAR desde las fuentes de GitHub. SHA-256 de `hardcore-creepers-1.0.0.jar` `0a42ac0b5c14bf856415de7c8b2ba2fc9fa6978db8d51dcad6d37fb4666727be`.

| Prueba | Resultado |
|---|---|
| CurseForge con el JAR solo | El perfil aislado `Hardcore 1.0.0 - Release QA` abrió `QA Final solo` con Minecraft 1.21.1 y NeoForge 21.1.265. El Core quedó activo, el progreso inicial fue 0/0 y se cargaron `vanilla` y `mod_data` sin paquetes externos. El Cazador tuvo empuje 0 y mecha de 15 ticks. |
| CurseForge con Improved Mobs | El mismo perfil abrió `QA Final con Improved Mobs` con Improved Mobs 1.16.1 y TenshiLib 2.4.0. Se repitieron las lecturas del Cazador y del progreso inicial. El golpe de tipo explosión base 10 redujo la salud de 100 a 76 HP con el multiplicador externo forzado a 3×. |
| Servidor dedicado | Se ejecutó NeoForge 21.1.265 con el mismo JAR y un mundo nuevo en `127.0.0.1:25585`. El cliente de CurseForge entró con autenticación oficial y recibió `hc5:diagnostico` desde la consola del servidor. El servidor guardó el mundo al cerrar con `stop`. |

La conexión se probó en loopback con el mod instalado en ambos lados. Los registros locales de estas pruebas están en `logs/release100/`.

## Verificación de distribución de 0.5.5

JAR `hardcore-creepers-0.5.5.jar` con SHA-256 `fb9ecd1be4183f71181fd2c69965c324a5d1ce73954d5c8fbc7be9c8e0f8741e`. Se comprobó la misma copia en el repositorio, el perfil de CurseForge y el servidor.

| Prueba | Resultado |
|---|---|
| Instalación del servidor dedicado | NeoForge 21.1.265 se instaló con el instalador oficial y arrancó en Java 21.0.13.1. Escuchó en `127.0.0.1:25585`. |
| Comportamiento en el servidor dedicado | Solo estaban activos `vanilla` y `mod_data`. El Core marcó 1 y la dificultad inicial fue 0. La consola creó un Cazador con resistencia al empuje 0 y mecha de 15 ticks. |
| Perfil limpio de CurseForge, JAR solo | Minecraft 1.21.1 y NeoForge 21.1.265 abrieron `QA sin Improved Mobs` en el perfil `Hardcore 0.5.5 - Release QA`. Core activo, dificultad inicial 0/0, paquetes activos `vanilla` y `mod_data`, Cazador con empuje 0 y mecha de 15 ticks. |
| Mismo perfil con Improved Mobs | `QA con Improved Mobs` abrió con Improved Mobs 1.16.1 y TenshiLib 2.4.0. Core activo, dificultad inicial 0/0 y Cazador con empuje 0 y mecha de 15 ticks. Un golpe de explosión base 10 atribuido al Cazador redujo la salud del control de 100 a 76 HP incluso con el multiplicador de Improved Mobs forzado a 3×. |
| Conexión del cliente de CurseForge al servidor | Con el mismo JAR a ambos lados, el cliente entró a `127.0.0.1:25585` y recibió `hc5:diagnostico` del servidor. Se verificó la autenticación del jugador con `online-mode=true` y `enforce-secure-profile=true`. |

Los registros locales son `logs/release055/curseforge-solo.log`, `logs/release055/curseforge-con-improved-mobs.log` y `logs/release055/servidor-conexion-autenticada.log`. Se usó `java -jar neoforge-21.1.265-installer.jar --installServer` y se verificó la huella SHA-256 del instalador contra el repositorio oficial. El servidor se inició con los argumentos de producción de NeoForge y `nogui`, y se cerró con `stop`. [Instalación de servidor de NeoForge](https://docs.neoforged.net/user/docs/server/)

## Resultados de 0.5.5

`gradlew.bat build --offline` compiló el JAR con JDK 21. En las pruebas de desarrollo, se abrió el mismo artefacto en un perfil limpio y en una copia de 0.5.4 con Improved Mobs 1.16.1.

| Caso | Resultado |
|---|---|
| Valores predeterminados | El Cazador cargó con 80 HP, velocidad 0,4375, alcance base 80, tamaño 1,2, empuje 0, daño 2,4×, mecha 15 y potencia 5. El Tempestad mantuvo la carga, mecha 30 y potencia base 5. |
| Cazador personalizado | El TOML de la partida aplicó 64 HP, velocidad 0,31, alcance base 68, tamaño 1,05, empuje 0,15, daño 3,1×, mecha 20 y potencia 4. Las estadísticas probadas del Tempestad conservaron sus valores. |
| Daño y compatibilidad | Ante un golpe base 10, el Cazador original causó 24 HP y el configurado 31 HP, incluso con un factor externo de Improved Mobs forzado a 3×. |
| Creeper existente | El Demoledor de la copia conservó UUID y 120 HP actuales al subir su vida máxima a 140 HP. |

Registros en `logs/v055/`. SHA-256 de `build/libs/hardcore-creepers-0.5.5.jar` `fb9ecd1be4183f71181fd2c69965c324a5d1ce73954d5c8fbc7be9c8e0f8741e`.

## Resultados de 0.5.4

Se compiló con `gradlew.bat build --offline`. Se probaron dos perfiles de ModDevGradle con el JAR instalado y mundos descartables.

| Caso | Resultado |
|---|---|
| Mundo nuevo con ajuste predeterminado | Comenzó en 0/0 y con probabilidad Normal de 100%. Al alcanzar 40, el mismo Normal pasó a Demoledor y conservó su UUID. El reloj llegó a 250/375. |
| Daño con ajuste predeterminado | Un golpe de explosión base 10 atribuido a un Cazador con multiplicador 2,4× y ajuste 0,65 dejó al control de 100 HP con 84,4 HP. |
| Copia de 5.4.0-alpha con Improved Mobs 1.16.1 | Conservó estadísticas 250, aparición 500 y el modo automático. Con ajuste por mundo 1,25, el mismo golpe dejó 70 HP incluso al forzar un multiplicador 3× de Improved Mobs en el Cazador. |
| Pesos de aparición | Las 1002 distribuciones de los niveles 0–500 con y sin tormenta sumaron 100% y conservaron las reglas de aparición. |

Los registros están en `logs/v054/`. SHA-256 de `build/libs/hardcore-creepers-0.5.4.jar` `785eaf96ea89e52dc14abea6be3c823670d152c46aa92418d3260fc4cddf14a8`.

## 1. Evidencia de compilación histórica

Desde PowerShell en la raíz del repositorio, ejecutá `java -version`, `javac -version` y `.\gradlew.bat --version`. Las tres comprobaciones deben indicar Java 21. En el checkout histórico, ejecutá `.\gradlew.bat build` y comprobá su artefacto con `Get-FileHash .\build\libs\hardcore-creepers-core-5.2.0-alpha.jar -Algorithm SHA256`.

## 2. Instancia y mundo aislados

1. En CurseForge, usá un perfil de pruebas como **Hardcore V5.2 - Lab** con **Minecraft 1.21.1** y **NeoForge 21.1.265**. En el menú del perfil, usá **Open Folder** para confirmar su carpeta.
2. Copiá los tres JAR de la tabla a `mods\` del perfil nuevo. Iniciá el juego para generar la configuración de Improved Mobs. Creá un mundo de laboratorio nuevo, habilitá comandos y salí del juego.
3. En el perfil nuevo, abrí `saves\<carpeta-del-mundo-nuevo>\datapacks\` y copiá los dos ZIP de la tabla sin extraerlos. Editá la configuración generada solo en esa instancia si vas a comprobar exclusiones o progresión.
4. Volvé a entrar al mundo y seguí la comprobación de carga de la sección 3.

Las rutas de origen son relativas a la raíz del repositorio.

| Ubicación de la instancia de prueba | Archivo o recurso |
|---|---|
| `mods/` | `build/libs/hardcore-creepers-core-5.2.0-alpha.jar` |
| `mods/` | `improvedmobs-1.21.1-1.16.1-neoforge.jar`. [Archivo en CurseForge](https://www.curseforge.com/minecraft/mc-mods/improved-mobs/files/9703675) |
| `mods/` | `tenshilib-1.21.1-2.4.0-neoforge.jar`. Improved Mobs declara como mínimo `1.21.1-2.3.0`. [Archivo en CurseForge](https://www.curseforge.com/minecraft/mc-mods/tenshilib/files/9690639) |
| `saves/<mundo-de-pruebas>/datapacks/` | `build/distributions/Hardcore_Creepers_V5.3-alpha.zip`, generado desde el datapack editable. |
| `saves/<mundo-de-pruebas>/datapacks/` | `archive/Hardcore_ImprovedMobs_datapack.zip`, necesario para la fórmula heredada. |
| `config/improvedmobs/common.toml` | Configuración generada del laboratorio. Compará la sección `[general]` con `prototype/config/improvedmobs/common.toml` si vas a reproducir la progresión histórica. |

En la lista `"Entity Configs"` de `[features]`, agregá esta entrada para creeper y conservá las entradas de los demás mobs. Si ya existe una entrada específica para creeper, revisala para evitar duplicados.

```text
minecraft:creeper|ARMOR|HELDITEMS|USEITEM|GUARDIAN|FLYING|LADDER|STEAL|BLOCKBREAK|TARGETVILLAGER|NEUTRALAGGRO
```

El datapack base incluye otros perfiles históricos. Usalo en el laboratorio aislado y conservá el `equipment.json` generado, ya que el histórico incluye objetos del modpack anterior.

Este comando registra el empaquetado desde los archivos de la etapa V5.3. Para repetirlo necesitás una copia de ese árbol de fuentes. Los archivos activos en la rama actual pertenecen al JAR V5.4.

```powershell
New-Item -ItemType Directory -Force .\build\distributions | Out-Null
jar --create --file .\build\distributions\Hardcore_Creepers_V5.3-alpha.zip --no-manifest -C .\prototype\datapack .
```

Dejá activa una sola versión de Hardcore Creepers. `pack.mcmeta` debe estar en la raíz interna del ZIP. El original en `archive/Hardcore_Creepers_V5.1.zip` conserva el error de carga observado y sirve como referencia histórica.

## 3. Comprobación de carga

1. Iniciar el perfil aislado y revisar `logs/latest.log` y, si existe, `debug.log`: errores de Mixins, clases, dependencias y carga de funciones.
2. Entrar en el mundo de laboratorio y ejecutar `/datapack list enabled`.
3. Ejecutar `/reload` y revisar errores. Confirmar en los logs el override de creeper de Improved Mobs; su presencia en disco no asegura que gane la prioridad.
4. Si un ZIP figura como disponible, activalo con `/datapack enable "file/Hardcore_Creepers_V5.3-alpha.zip"` o `/datapack enable "file/Hardcore_ImprovedMobs_datapack.zip"` según corresponda. Repetí `/datapack list enabled`.
5. Ejecutar `/function hc5:estado`, `/function hc5:diagnostico` y `/scoreboard players get #core hc4.sys`. Registrar el resultado. `#core = 1` confirma la presencia del listener.
6. Abrir el menú con `/function hc5:lab/menu`. Para verificar la sonda, ejecutá `/function hc5:auto`, fijá la dificultad efectiva en 100 y volvé a ejecutar `/function hc5:diagnostico`. Con el modo `GLOBAL` del archivo histórico, usá `/improvedmobs difficulty set 100`. Con el modo `PLAYERMEAN` generado por defecto, usá `/improvedmobs difficulty player NOMBRE set 100` y probá con un solo jugador. Esperá dificultad muestreada 100, lectura válida 1, modo manual -1 y NBT bruto 600000.
7. Para pruebas de comportamiento, compará con la misma instalación sin Core cuando necesites aislar qué aporta. Usá nuevos creepers para cada prueba.

Las pruebas de servidor dedicado de 0.5.5 y 1.0.0 usaron el JAR en el cliente y en el servidor. La instalación únicamente del lado servidor queda sin verificar.

## 4. Comandos presentes en el prototipo

Estos comandos se ejecutan manualmente, después de revisar el laboratorio y en un mundo descartable:

| Comando | Uso |
|---|---|
| `/function hc5:lab/menu` | Menú de pruebas. |
| `/function hc5:lab/preparar` | Cambia dificultad y gamerules, desactiva conversión y fija dificultad de prueba 25. |
| `/function hc5:lab/construir` | Coloca la arena y sus marcas; modifica bloques. |
| `/function hc5:lab/kit` | Entrega equipo y modifica atributos del jugador. |
| `/function hc5:lab/creativo` | Modo creativo del laboratorio. |
| `/function hc5:lab/supervivencia` | Modo supervivencia del laboratorio. |
| `/function hc5:lab/spawn/demoledor` | Variante completa con habilidades. Reemplazar `demoledor` por otra variante válida. |
| `/function hc5:lab/blast/demoledor` | Explosión controlada; excluye habilidades/rayos que se prueban por separado. |
| `/function hc5:lab/distancia/10` | Posición de medición a la distancia definida por el laboratorio. Revisar origen antes de usar. |
| `/function hc5:lab/dificultad/250` | Fija dificultad de prueba; también existen 25, 40, 100 y 175. |
| `/function hc5:config/escalado_dano_on` | Activa el escalado adicional de daño de especiales. |
| `/function hc5:config/escalado_dano_off` | Lo desactiva. |
| `/function hc5:lab/terreno_on` | Permite destrucción de terreno en el laboratorio. |
| `/function hc5:lab/terreno_off` | Desactiva destrucción de terreno por la regla correspondiente. |
| `/function hc5:lab/limpiar` | Retira entidades de prueba; no restaura todo el mundo. |
| `/function hc5:lab/finalizar` | Termina el modo de pruebas; no revierte todas las gamerules ni el equipo. |

Para sonidos existen `/function hc5:lab/sonido/fantasma`, `cazador`, `demoledor`, `latido` y `tempestad`. Los nombres de la última columna se sustituyen al final de la ruta, no son comandos sueltos.

## 5. Matriz de comportamiento

Se verificaron la conversión a dificultad 100, la limpieza de equipo y montura y el empuje y aviso del Cazador. La segunda tanda comprobó las mechas de Acechador y Tempestad, el daño del Demoledor con pared y armadura, los rayos cosméticos y la persistencia en reposo tras reabrir el mundo. La tabla recoge el alcance completo de cada caso. [Resultados observados](MILESTONE_2.md)

| Prueba | Criterio de aceptación |
|---|---|
| Dificultad conocida | Comparar la dificultad real de Improved Mobs con la que lee el sistema en 25, 40, 100, 175 y 250, sin override de laboratorio que oculte la lectura natural. |
| Normal existente | Con un Normal administrado, pasar de 39 a 40 en modo automático. Comprobar mismo UUID y nueva etiqueta de especial. Comparar con un Normal persistente con nombre de jugador. |
| Progreso después de 250 | Con lectura automática 250, avanzar el tiempo del mundo. Leer el índice de aparición en `/function hc5:estado` y comparar vida, velocidad y factor adicional del mismo especial. |
| Despawn por distancia | Mantener cargado el chunk de un creeper vanilla, una variante con nombre automático y un control con nombre persistente. Alejar al único jugador más de 128 bloques en dificultad distinta de Pacífico. Comprobar que solo queda el control. |
| Clasificación | Una asignación por creeper elegible. Desde 40, ninguna asignación nueva a Normal. Registrar aparte los normales existentes y creepers nombrados hasta resolver su política. |
| Distribución | Revisar anclas y sumas; observar una muestra suficiente para detectar fallos de selección. No exigir que una muestra finita coincida exactamente con los porcentajes. |
| Equipo | Ningún creeper recibe o usa equipo, perlas ni monturas con Improved Mobs activo. Probar aparición y recarga; otros mobs mantienen su configuración. |
| Cazador | Atributo final de resistencia al empuje 0, sonido Zoglin, aceleración temporal y efectos previstos. |
| Mechas | Normal/Acechador/Demoledor/Corruptor/Kamikaze continúan la detonación tras iniciarse; matar al creeper la impide. Tempestad puede cancelar con mecha de 60 ticks. |
| Explosión | Un único evento de daño efectivo, atribución correcta, radio/potencia y multiplicador comprobados. Tempestad ya está cargado: no duplicar nuevamente la potencia. |
| Cobertura | Comparar exposición libre, un bloque de cobertura y desnivel manteniendo distancia/posición registradas. Confirmar exposición mínima sin anular armadura. |
| Escalado OFF/ON | A dificultad 250 Demoledor 4.5x/7.2x y Fantasma 5x/8x en el multiplicador previsto. No cambian vida, velocidad, radio, tamaño, efectos ni probabilidades por ese interruptor. |
| Demoledor | Aura y latido en cuatro bandas; acercarse acelera el latido. Dos Demoledores no suman niveles propios. Revisar transición de niveles y salida del aura. |
| Fantasma | Invisibilidad intermitente, partículas, sonido y efectos. Probar que se pueda reconocer antes de la detonación rápida. |
| Corruptor | Nube al explotar, no al morir por ataque. Radio/duración y renovación de efectos previstos; no dejar marcador de suerte como beneficio accidental. |
| Tempestad | Con IA activa, probar el intervalo predeterminado de 80 ticks y los otros ajustes de 60 y 100 ticks. Verificar el máximo de cinco cargas y los saltos de cinco bloques sobre piso firme, con un lado obstruido y con ambos lados cerrados. En modo clásico verificar la aceleración de 48 a 13 ticks sin saltos. En ambos casos, a los 10 s la mecha debe quedar en 20 ticks. Cortar y retomar la mecha antes de 5 s para comprobar que conserva la presión. Al explotar, doce rayos silenciosos alrededor y el sonido normal de detonación. |
| Rayos cosméticos | Se ven en cliente y no dañan, incendian, cargan otros creepers ni alteran pararrayos/cobre. Probar las reacciones relevantes del modpack. |
| Persistencia | Guardar/cargar y descargar/recargar chunks conserva variante/atributos y evita acumulación de modificadores, reaparición de equipo o estados rotos. |
| Sobrecarga eléctrica | Velocidad inicial 0,3375. El rayo central propio suma 0,02, hasta 0,4375. Tras cinco segundos sin persecución cercana se pierde el bono. Al cargar un mundo con un bono antiguo mayor de 0,10 se limita al nuevo máximo. |
| Multijugador/rendimiento | Dos jugadores no duplican habilidades o XP. Medir costo con varios creepers antes de prometer rendimiento. |

## 6. Mediciones de daño

Separar dos escenarios: jugador sin armadura para aislar cálculo y jugador con 60 HP/netherite Protección IV para reflejar la partida. Registrar armadura exacta y demás efectos. Para explosión pura, evitar escudo, absorción, regeneración, otras fuentes de daño y habilidades activas que contaminen el ensayo.

Anotar variante, dificultad, escalado ON/OFF, Core presente/ausente, posición/distancia tridimensional, cobertura, salud inicial/final y muerte si corresponde. Las mediciones de salud se saturan al morir; para cifras letales, usar instrumentación del daño cuando se necesite el valor completo. No presentar tablas teóricas antiguas como daños reales medidos.

La potencia no implica un cráter uniforme: la resistencia y disposición del terreno importan. Para medir destrucción, usar terreno comparable y la opción del laboratorio correspondiente, separada de la arena protegida.

## 7. Registro de resultados

Para cada ejecución completada, agregar fecha, versión/hash, entorno, caso, esperado, observado y enlace/ruta de log. Usar “pendiente” cuando no se ejecutó; “pasa” requiere evidencia. Guardar capturas o logs relevantes sin subir mundos completos ni datos privados al repositorio.
