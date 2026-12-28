# La noche del horizonte · prueba jugable

Ejecutá `.\probar-eventos.ps1 -PhorizonFirst`. El laboratorio crea una partida nueva en supervivencia con armadura, espada, arco, bloques de cobertura, resistencia y regeneración. **K** inicia o repite el encuentro. **J** abre el selector y **O** abre los ajustes de imagen y sonido.

1. Mirá hacia el sur, por encima de los muros de piedra. Tras cinco segundos de presagio, el encuentro dura un minuto. El disco violeta crece hasta la mitad y se contrae al cierre.
2. Entrá en la galería detrás del punto inicial. El techo tapa el cielo. Seguí la fase por el pulso, el indicador y la ficha del bestiario.
3. Probá el arco mientras crece el campo de una Singularidad. Compará el tirón a campo abierto y detrás de un muro. Un techo te protege del pulso de cambio de fase.
4. Al cierre, abrí el bestiario con clic derecho. En **Fenómenos** podés retirar el cuadro, cobrar la victoria y pedir la Singularidad contenida. Ponela sobre un bloque firme. Cada reposición invalida la copia anterior.
5. En **Encantar**, seleccioná la pechera. Cada victoria suma una aplicación I gratuita. Probá otra pechera tras la segunda victoria y comprobá que el premio de niveles y lapislázuli sigue cobrado. Probá abrir un cofre a mayor distancia, recoger objetos y apagar el imán. Al arrojar un objeto propio, alejate del radio y volvé a entrar para atraerlo.

En el laboratorio de Horizonte se aíslan las oleadas de las apariciones naturales. En una partida normal rigen el cupo de criaturas y las [reglas de servidor](../PERSONALIZACION.md#la-noche-del-horizonte). Con los valores originales el evento puede aparecer desde el día 27 y ocupa la noche hasta el alba.

## Noche completa en supervivencia

Ejecutá `.\probar-eventos.ps1 -PhorizonSurvival` para crear una partida nueva con terreno normal, estructuras, dificultad Difícil y perfil Hardcore del mod. Empezás con 30 corazones, armadura de netherita con Protección IV, botas con Caída de pluma IV, espada con Filo V, arco con Poder V, 192 flechas, escudo, comida, bloques, agua y bestiario. Hay 16 perlas de Ender en la segunda casilla y otras 16 de reserva. Al morir conservás el inventario y la experiencia. Reaparecés con 30 corazones.

El sol espera antes del atardecer del día 27. Durante esa espera inicial el laboratorio pausa las apariciones naturales de monstruos para evitar que las cuevas consuman el cupo. **K** garantiza Horizonte y pone en marcha el día. Con el reloj a velocidad normal pasan 45 segundos de presagio y 9 minutos y 15 segundos de combate hasta el alba. Las apariciones naturales y los refuerzos del evento comparten el cupo de monstruos. **O** abre los ajustes de imagen y sonido. Al terminar, otra pulsación de **K** lleva al atardecer siguiente con el equipo que conservaste.

### Qué anuncia el reloj

El número indica la fase actual y el reloj cuenta hasta el próximo cambio. Las horas de la tabla se miden desde que pulsás K.

| Tiempo | Fase | Qué esperar |
|---|---|---|
| 0:00–0:45 | Presagio | La grieta se abre al sur. A los 15 y 30 segundos dos pulsos levantan pequeñas islas, objetos, criaturas y jugadores expuestos. |
| 0:45–5:00 | Expansión | Primera oleada. Los pozos empiezan al minuto y cinco segundos y se repiten en tandas cada 13 s. Los pulsos de 0:45 y 1:49 te suspenden 2 s. A las 2:52 hasta dos Singularidades visibles por jugador reciben escudo durante 12 s. A las 3:56 la suspensión dura **8 s**. |
| 5:00–9:00 | Contracción | Llegan refuerzos. Pulsos de 2,5 s a las 5:00 y 6:20. Desde las 5:10 las tandas de pozos llegan cada 10 s. A las 7:40 pasan dos ondas que te elevan 1,5 s cada una. Alrededor de las 8:20 se apagan las estrellas y las Singularidades visibles quedan marcadas. |
| 9:00–10:00 | Colapso | Última oleada. Escudos y pozos a las 9:02. Las tandas llegan cada 8 s hasta el tramo final. Pulsos de 3 s a las 9:00, 9:20, 9:35, 9:45 y 9:50. A las 9:55 la onda final empuja hacia afuera y vuelve el amanecer. |

**Pulso del cielo.** Un techo te protege al impactar. Los pulsos levantan jugadores, criaturas y objetos a cielo abierto. Podés moverte lateralmente mientras flotás. La subida y el descenso duran 0,7 s cada uno, además del tiempo de suspensión. Se levantan hasta seis islas de 5 a 9 bloques de altura por grupo y bloques sueltos hasta 32 bloques. Las islas tienen colisión por bloque y hacen 20 puntos de daño base si te caen encima. Cada bloque reserva su posición para volver al mismo lugar. Si se pierde la entidad, el servidor comprueba la recuperación en un máximo de 90 ticks de simulación.

**Pozos del suelo.** Cada tanda intenta abrir tres pozos separados por dos segundos, a 12 bloques o más de los otros y hasta un máximo local de siete. Tiran desde el inicio y crecen de 3 a 5 bloques de radio en 2 segundos. El núcleo se vuelve peligroso a los 5 segundos. A los 21,5 segundos empujan hacia afuera y desaparecen a los 23. Solo se abren cuando queda tiempo para completar su ciclo.

**Cómo salir.** Fuerza G impide saltar en el borde. Al llegar al centro, mirá hacia un espacio libre y saltá. El mismo pozo te ignora durante 1,5 s. Tras 1 s dentro del núcleo de un bloque recibís 3 corazones de daño mágico cada 0,75 s incluso con netherita y Protección IV. Resistencia, Absorción y Velo espectral siguen funcionando. Salir del núcleo reinicia la cuenta. También afecta a monstruos, salvo las Singularidades.

**Paso del vacío.** Una Singularidad con la mecha apagada puede atravesar el segundo pozo de la tanda. El creeper puede venir desde cualquier distancia en terreno cargado y cruza en 0,4 s. Golpealo mientras veas la estela para interrumpir el salto. Aunque interrumpas el salto, el pozo sigue atrayendo. Si se enciende la mecha, el destino queda obstruido o hay un jugador a 9 bloques o menos al llegar, el salto se cancela. Cada Singularidad debe esperar 30 s para intentarlo de nuevo.

**Singularidad.** La mecha se enciende por proximidad a 8 bloques con visión directa. El campo activo empieza en 16 y puede crecer hasta 24 durante Horizonte. Una vez activa, la atracción alcanza incluso a través de muros y a distinta altura. Las dos estelas que cruzan alrededor del creeper marcan el escudo, que reduce un 45 % el daño ordinario. Disparale una flecha al creeper para romperlo. Las oleadas respetan el terreno y los cupos. Si ya hay suficientes Singularidades, la fase cambia sin añadir otras.

## Prueba automática

`.\probar-eventos.ps1 -PhorizonCheck` abre un mundo aparte con cinco segundos de presagio y dieciséis de combate. Se cierra al terminar. Revisá las líneas `HORIZON CHECK` para comprobar la recuperación del terreno, las fases, el máximo de refuerzos presentes, la victoria, el sueño, la reliquia, el alcance y la recogida de una esmeralda. El cliente abre **Fenómenos → Logros de fenómenos → Más allá del horizonte**, pulsa **Cobrar premio** y comprueba ambas fichas. La salida esperada es `EVENT GOALS paid=true duplicate=false painting=true early=false carried=false replaced=true`. La prueba adelanta solo el vencimiento de ese cuadro en el mundo aislado y verifica que no se repone mientras se lleva encima. Las capturas `event-goals-link.png`, `event-goals.png`, `horizon-goal.png` y `horizon-paid.png` registran el acceso directo, la lista de doce logros públicos, el premio pendiente y la confirmación. En `event-goals-secrets.png` comprobá que los tres secretos de eventos conservan el candado. Las capturas `horizon-check.png` y `horizon-north.png` en `build/phase-four-client/screenshots/` muestran ambas mitades del cielo. Al final se inicia brevemente Tormenta para revisar los dos canales de música con los mensajes `EVENT SCORE`.

Con `.\probar-eventos.ps1 -PhorizonSpawnCheck` se crea un mundo temporal de terreno normal, se captura la apertura y se avanza a los segundos 117, 337 y 582 para revisar el primer pulso, una tanda de pozos y el cierre. Se otorga resistencia durante la prueba. Los registros `HORIZON POPULATION` distinguen otros monstruos, Singularidades naturales, refuerzos y ejemplares profundos.

Para comprobar el recorte de nubes en la prueba de población, revisá `horizon-branches.png`, `horizon-break.png` y `horizon-spread.png` en `build/phase-four-client/screenshots/`. El vacío debe ocultar solo la parte de cada nube que queda dentro de la grieta. Compará `horizon-first.png` con `horizon-lift.png` para verificar que el disco crezca. Las vistas `horizon-west.png` y `horizon-streams.png` permiten revisar el cielo al oeste y al norte.

### Grabación guiada

Usá `./probar-eventos.ps1 -PhorizonSurvival "-PfilmEncoder=C:/ruta/a/ffmpeg.exe"` con FFmpeg disponible. La cámara recorre una noche de diez minutos y cuatro segundos de amanecer a 30 cuadros por segundo. La salida sin audio queda en `build/horizon-film/footage/Horizonte.mkv`. No minimices la ventana ni cambies su tamaño.

La prueba usa el calendario del juego. Solo en la grabación se desactivan las apariciones espontáneas, se colocan criaturas de ejemplo, antorchas y objetos, se protege al jugador y se mantiene activa la sesión. Para evaluar la dificultad usá la partida de supervivencia normal.

Para repetir los planos de los pozos, agregá `-PwellShots` al comando de grabación. El cliente recorre tres tramos de 30 segundos desde los minutos 5:30, 6:50 y 8:20. La salida se guarda por separado en `build/horizon-film/footage/Pozos.mkv`.

Con `-PpulseShots` se filman el pulso de las 3:56 y una tanda de pozos en `build/horizon-film/footage/Pulso.mkv`. Las líneas `PULSE` registran alturas, cantidad de bloques, distancia y mecha.

Con `-PwellTrial` la cámara sigue una tanda desde las 5:38 y guarda `build/horizon-film/footage/Paso.mkv`. La prueba sitúa al jugador en el núcleo e intenta salir con un salto. Revisá las líneas `WELL TEST` para comparar las posiciones de los creepers, la salud y el desplazamiento del jugador. Al final, las líneas `IMPACT CHECK` verifican el daño de los pozos y las cinco fases de Tempestad con el equipo de prueba, además de Resistencia y Absorción.
