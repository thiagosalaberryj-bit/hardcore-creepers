# Bosque de sombras y Zancada

Ejecutá `.\probar-eventos.ps1` desde la raíz. El laboratorio usa un mundo plano nuevo en `build/phase-four-client`. Cerrá cualquier cliente de prueba anterior para mantener una sola instancia. El selector y sus atajos quedan fuera del JAR.

## Recorrido

1. Pulsá **K** para iniciar el bosque. Hay cinco segundos de aviso y un minuto de evento. La versión natural avisa con 15 segundos de anticipación y dura tres minutos.
2. Mirá la rama baja que cruza el sendero. Las hojas se sacuden y crujen antes del salto del Emboscador. Movete a un costado una vez que apunte. No puede corregir el salto en el aire.
3. Un Acechador aparece al fondo del sendero. Se levanta un tronco de prueba para interrumpir la visión. Las chispas doradas señalan su carrera alrededor del obstáculo. Probá también esconderte detrás de otro árbol.
4. Sobreviví sin morir y quedate en la zona hasta el final. Para conseguir el premio tenés que participar durante al menos la mitad del encuentro. La partida de prueba proporciona resistencia, equipo y materiales. El daño de las explosiones al terreno está desactivado.
5. Abrí el bestiario con clic derecho. Desde la cinta violeta entrá en **Bosque de sombras → Encantar**. Elegí los pantalones equipados y confirmá Zancada I gratis. Zancada II cuesta 8 niveles y 32 lapislázulis. Zancada III cuesta otros 12 niveles y 48 lapislázulis.
6. Date vuelta en el punto de inicio. Recorré el sendero con los troncos sin saltar. Caminando subís un bloque a velocidad normal. Esprintá en llano para probar el aumento del 5 %, 10 % o 20 % según el nivel. El impulso solo se aplica mientras esprintás en el suelo. Agachate para desactivar ambas ventajas. También funcionan fuera del evento.

## Selector de encuentros

**J** abre los nueve escenarios y **K** inicia o repite el seleccionado. Cambiar de escenario durante el encuentro lo cancela sin entregar premios. El inventario y los poderes aprendidos se conservan.

Consultá los [escenarios jugables y sus recompensas](2.2.0-fase-4.md#calendario).

Los escenarios globales reutilizan el terreno abierto de la prueba y dan resistencia V. Al preparar cada escenario se reponen los niveles y el lapislázuli hasta un mínimo de 40 y 128 respectivamente. El selector adelanta el día y las condiciones de inicio en esta partida. El comando de operador `/hc5_events test forest` sigue siendo una simulación del calendario sin recompensas.

## Verificación automática

`.\probar-eventos.ps1 -PforestSmoke` abre un cliente temporal, hace una prueba corta, recorre el libro y cierra el juego. Buscá las líneas `FORESTLAB` para ver la actividad del salto y del flanqueo, el nivel aprendido, los recursos gastados, la altura de paso y la velocidad en tierra. Las capturas quedan en `build/phase-four-client/screenshots`.
