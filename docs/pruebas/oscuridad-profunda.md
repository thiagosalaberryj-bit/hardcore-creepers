# Oscuridad profunda e Hilo de almas

El volumen de ambiente controla las corrientes de aire, los desprendimientos y los golpes. El aviso direccional del Flashbang usa el control de criaturas hostiles. El zumbido tiene su propio ajuste en la configuración del mod.

Escuchá las piedras del techo y los dos golpes que contestan cuando parás de picar. El latido doble del Flashbang se acelera al acercarse y sustituye el siseo. El encuentro normal dura 3 minutos tras 15 segundos de aviso.

Abrí un único cliente desde la raíz con `.\probar-eventos.ps1 -PdepthsFirst`. El laboratorio prepara una caverna con luces normales y de alma, equipo, niveles y lapislázuli. Usá **K** para empezar o repetir y **J** para cambiar de escenario. La ronda de prueba dura 60 segundos.

## Encuentro

1. Esperá el aviso. En **Bestiario → Fenómenos → Oscuridad profunda**, retirás un cuadro por cada encuentro presenciado. Probá con la mochila llena, liberá un espacio y volvé a abrir la ficha. Descolgalo en supervivencia y comprobá que podés volver a colocar el mismo paisaje.
2. Dejá que un Flashbang detone cerca tuyo con un Fantasma a la vista. Sin Hilo de almas solo se ve el contorno celeste del Fantasma sobre fondo blanco, aunque otro creeper tenga brillo. Durante el apagón el Fantasma corre más rápido. Interponé una pared mientras esté marcado. El contorno celeste debe desaparecer detrás de la roca.
3. Quedate al menos la mitad del encuentro y seguí en la zona cuando termine. Sobrevivir enseña Hilo de almas y permite aplicarlo gratis en nivel I. La primera victoria también deja 3 niveles y 8 lapislázulis para cobrar en la ficha.

## Regreso

En **Encantar**, seleccioná el casco. Aplicá el nivel I y después mejoralo en orden. El nivel II cuesta 8 niveles y 32 lapislázulis. El III cuesta otros 12 niveles y 48 lapislázulis.

Con el casco puesto, tocá **H** en suelo firme, caminá por un corredor y volvé a tocar **H**. Seguí las llamas. Se ven hasta diez bloques del camino, siempre que el terreno lo permita. Al llegar, el registro se pausa. Mantené la tecla durante un segundo o elegí **Ruta** en la ficha para pausar, reanudar, empezar otra ruta o borrar la actual. La tecla se puede cambiar en los controles. La opción de cliente `threadLight` desactiva el brillo del suelo si preferís solo las partículas.

La capacidad es de 2048, 4096 y 8192 bloques por dimensión. Probá un rodeo que termine en el mismo cruce. El casco libera la distancia recorrida en el rodeo. Pasar por un piso superior conserva el tramo inferior. Si te quitás el casco, volvé a equiparlo sobre un tramo guardado para reanudar.

## A ciegas

Con Hilo de almas I o superior puesto, dejá que un Flashbang te deslumbre y mirá hacia otros creepers. Aun sin ruta ni evento, la pantalla se vuelve blanca y solo se ven los contornos de los creepers a la vista dentro de 16 bloques. El Fantasma se distingue en celeste y los demás en negro. Una pared debe ocultar el contorno. Al terminar el deslumbramiento vuelven los colores y las reglas habituales. En modo oscuro el Fantasma conserva el celeste y los demás contornos pasan a blanco. Para el desafío hay que estudiar primero al Flashbang y derrotar a otro creeper mientras sigue activo el efecto.

## Partida normal y pruebas automáticas

El calendario natural de esta versión de desarrollo requiere `worldEvents = true` en la sección `[events]` de `hardcore-creepers-server.toml`. Con los valores originales, el evento puede empezar desde el día 18 tras cinco minutos de actividad bajo tierra, sujeto al calendario. Dura tres minutos. La cueva debe tener al menos tres bloques de cobertura natural en los 32 bloques por encima del jugador y quedar lejos de la cama o más de 32 bloques por debajo.

La prueba abreviada `.\probar-eventos.ps1 -PdepthsSmoke` comprueba la entrega del cuadro, la visibilidad con y sin pared, la bonificación de velocidad, el casco y la tecla de ruta, además de la visión del casco antes, durante y después de un destello fuera del evento. Las capturas quedan en `build/phase-four-client/screenshots`. La prueba termina cerrando su cliente.
