# La tormenta eterna y Cadena de tormenta

El laboratorio se abre con `.\probar-eventos.ps1 -PstormFirst`. Usá **K** para iniciar o repetir una ronda de 60 segundos y **J** para cambiar de escenario. La opción `-PstormCheck` junto con `-PstormFirst` recorre las fases, guarda capturas y cierra el cliente.

## Prueba completa en supervivencia

Ejecutá `.\probar-eventos.ps1 -PstormSurvival` para abrir un mundo nuevo de supervivencia con terreno natural, dificultad Difícil de Minecraft y perfil Hardcore del mod. Arrancás con 30 corazones, armadura de netherita con Protección IV, botas con Caída de pluma IV, espada de netherita con Filo V, arco con Poder V, 32 perlas de ender, escudo, víveres, bestiario y materiales para las mejoras. Al morir conservás el inventario y la experiencia. Reaparecés con 30 corazones.

El amanecer queda en pausa hasta que presiones **K**. La tecla garantiza la elección de La tormenta eterna y reanuda el ciclo solar. El aviso, los refuerzos, las cinco fases y las recompensas siguen el calendario de la partida. Después de terminar podés usar **K** para pasar al amanecer siguiente y repetir el evento con lo que te quede de equipo.

Para comprobar el clima automáticamente, usá `-PstormSurvival -PstormCheck` juntos. Solo en ese modo se acelera el reloj del evento, se otorga resistencia, se simulan saltos y desplazamientos, se coloca un techo de prueba y se cierra el cliente. Los registros `STORMTEST` y `STORMSOUND` permiten comprobar los refuerzos y las señales de audio.

## Música de Tempestad

La versión eléctrica dura diez minutos. Desde el amanecer se escuchan 15 segundos de presagio y 584 de combate. El evento finaliza un segundo antes del atardecer y la pista deja ese segundo para la cola del trueno. Cada tramo sigue la fase y el tiempo que indica el servidor, incluso después de volver a entrar. Si el evento empieza más tarde o se configura una duración menor, la siguiente fase adelanta el cambio de pista.

| Desde | Etapa |
|---|---|
| 0:00 | Presagio |
| 0:15 | Electricidad estática |
| 2:12 | Ionización |
| 4:09 | Sobrecarga |
| 6:06 | Resonancia |
| 8:03 | Furia eléctrica |

Para escuchar la música, revisá el canal **Música** de Minecraft y **Música del evento** en los ajustes de La tormenta eterna.

## Sonidos de las descargas

El presagio usa `storm.roll`. Cada marca reproduce `storm.static` desde que aparecen las chispas azules. La estática sube de volumen hasta el impacto. Al cancelar la marca o caer el rayo, solo se corta su propia carga. El arco entre Tempestades conserva `storm.tension`. Durante el combate, `storm.distant` y `storm.ground` reproducen la misma grabación de Descarga a tono original, con menos volumen a distancia. El Tempestad usa `storm.tempest` con las dos muestras de trueno del tridente de Minecraft y alcance de 48 bloques. Los rayos de la corona se separan un tick y suenan más bajo. Cadena de tormenta conserva `storm.strike`.

En el laboratorio, las líneas `STORM IMPACT` deben mostrar `stopped=true` cuando se dispara el impacto correspondiente. Esperar aproximadamente 35, 30, 25, 20 y 15 ticks de carga según la fase. Comprobar también un techo colocado sobre la marca, varias marcas simultáneas y el fin del evento con una carga activa.

Con `-PstormFirst -PstormCheck`, revisá las líneas `BOLT SOURCE` y `FIELD pulse`. La prueba coloca un campo eléctrico bajo el jugador, que tiene resistencia. Deberían aparecer veinte pulsos separados por cuatro ticks. También enciende un Tempestad con cinco cargas.

## En una partida

Con `worldEvents = true` y el ciclo solar activo, la primera oportunidad aparece el día 24 con la configuración original. La probabilidad es del 5 % por ventana elegible. El aviso dura 15 segundos. Desde el comienzo exacto del día quedan 584 segundos de combate. Si el calendario arranca más tarde, conserva el final justo antes del atardecer. Para ganar tenés que participar al menos la mitad del encuentro, seguir en el Overworld al final y no morir.

Sobre la barra rápida aparecen el nombre de la fase y el tiempo para la siguiente. En la quinta fase se muestra lo que falta para el cierre. Desde el inicio del combate, las fases comienzan a los 0 s, 117 s, 234 s, 351 s y 468 s si la tormenta se inició justo al amanecer.

Los rayos directos del cielo y de los Tempestad durante el evento quitan como mínimo **2 corazones en las fases I y II** y **3 en las fases III a V** después de la armadura y los encantamientos. Con equipo más débil pueden causar más daño. Resistencia, Absorción y Velo espectral conservan su efecto. Los impactos eléctricos directos comparten una pausa de 0,5 s por jugador. El suelo electrificado y los rayos naturales de Minecraft conservan su daño habitual.

1. El primer impacto es inofensivo. El primer intento de refuerzo llega tras 12 segundos. En Hardcore los intervalos siguientes son 18, 12, 8, 7 y 5 segundos según la fase. El cupo base de uno, dos o tres se multiplica por los participantes activos de superficie y por 1,8. Se redondea una vez y se reparte entre los jugadores. En las fases III a V hay hasta 5 plazas para una persona, 11 para dos y 162 para treinta. Un mismo creeper cuenta una sola vez. Cada intento puede sumar un refuerzo por jugador si el terreno lo permite.
2. La primera marca de cada tanda intenta caer en tu posición si estás quieto o tres bloques por delante si te movés. Desde la tercera fase alterna con una predicción según tu velocidad de hasta nueve bloques. La marca queda fija. Desde el aviso azul tenés 1,75 / 1,50 / 1,25 / 1 / 0,75 segundos según la fase para salir del radio de tres bloques. Un techo sólido te protege. La lluvia usa el sistema de Minecraft y se escucha amortiguada bajo techo.
3. Si un Tempestad explota con cinco cargas, el suelo queda electrificado cuatro segundos. Las chispas y las motas celestes siguen los bloques del terreno y del cráter. El primer pulso alcanza todo el radio de daño de la explosión y el último alcanza un bloque. Cada 0,2 segundos puede quitar un corazón antes de la armadura si estás en el suelo y sin cobertura.
4. En Resonancia, cada 10 segundos se busca una pareja de Tempestades cercanos con visión directa y a 12 bloques o menos entre sí. Una línea de chispas los conecta durante 2 segundos. Si te cruza al descargar, recibís 6,9 puntos de daño antes de la armadura. Salí de la línea o interrumpí su visión. Si uno muere o se separan más de 12 bloques, el arco se cancela.
5. En Furia eléctrica siguen la lluvia y las tandas cada 2,5 segundos hasta el cierre. Comprobar que el último rayo usa el mismo radio de tres bloques, daño y aviso que los demás de la fase. La tormenta se disipa con la aurora, sin columna especial ni secuencia de cinco pulsos.

Para revisar las cinco fases en otro mundo, usá `-PstormSurvival -PstormPhases`. La prueba automática guarda capturas en `build/phase-four-client/screenshots`. Para reabrir un mundo de esta prueba manual, combiná `-PstormSurvival` con `-PresumeStorm=` seguido del número de 13 cifras que figura en su carpeta. Se abre en pausa sin volver a entregar equipo ni reiniciar el calendario.

## Recompensas

- Presenciar el evento suma un cuadro, incluso si morís. Retiralo en el bestiario.
- La primera victoria desbloquea **Después de la tormenta**, 6 niveles y 16 lapislázulis. El núcleo se retira por separado. Al colocarlo, la ficha guarda la ubicación. Si perdés la pieza sin colocar, confirmá la reposición para invalidar la copia anterior.
- Cada victoria da una aplicación gratuita del nivel I en arco o ballesta. Agotadas las gratuitas cuesta 8 niveles y 24 lapislázulis. El II cuesta 12 y 48. El III cuesta 16 y 64.
- Una flecha completamente cargada permite 2, 3 o 4 saltos adicionales con 6 bloques de alcance y línea de visión por salto. Cada uno aplica la mitad del daño efectivo del impacto inicial, hasta 6 puntos. Contra un único blanco añade 2, 3 o 4 puntos. Hay 2,5 segundos de recarga por jugador.
- Dañar a tres hostiles distintos con una sola cadena después de aprender el poder concede **Tres de un tiro**, 6 niveles y 24 lapislázulis una sola vez. Cuenta el blanco inicial. El daño absorbido por completo no suma un blanco.

## Prueba del logro 55

Con el cliente anterior cerrado, ejecutá `.\probar-eventos.ps1 -PstormGoals`. El laboratorio usa el perfil Avanzado, día 61 y una tormenta abreviada. Prepara objetivos inmóviles y fija la dirección de las flechas que dispara el arco o la ballesta. La colisión, la absorción, los saltos y los cobros se resuelven dentro del juego. Buscá `CHAIN FINISHED errors=0`. Un ensayo incompleto o con errores hace fallar la tarea.

1. Antes de la victoria, un arco prestado puede encadenar daño pero no concede el logro. Comprobar también una flecha que sigue en vuelo al aprender el poder.
2. Después de la victoria, encantar arco y ballesta desde el libro. Probar carga parcial, dos disparos a parejas distintas, un blanco solo, una pared entre dos enemigos, separación mayor de 6 bloques y un aliado en tercera posición.
3. Con absorción total en el primer blanco, verificar que no salte la cadena ni empiece la recarga. Con absorción total en el tercero, comprobar que el logro permanezca pendiente. Con absorción parcial, calcular los saltos con el daño restante.
4. Activar el logro con tres enemigos separados por 6 bloques entre sí. Verificar el alcance de los tres niveles, el tope de 6 puntos por salto y la recarga compartida. En Multidisparo se demora otra flecha de la misma descarga hasta después de los 50 ticks. No debe iniciar una segunda cadena.
5. Cobrar en el libro, intentar otra vez, reabrir el mundo y comprobar el avance, el día y el rechazo del segundo cobro.
