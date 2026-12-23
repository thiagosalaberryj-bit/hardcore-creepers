# Niebla tóxica y Estela tóxica

Ejecutá `.\probar-eventos.ps1 -PmistFirst` para abrir el manglar de prueba en el día 15. J permite alternar los escenarios en la misma partida. El mundo temporal tiene equipo, resistencia, regeneración y materiales de prueba.

1. Pulsá **K**. Después de cinco segundos de aviso tenés un minuto de niebla. En supervivencia normal dura tres minutos y se puede activar viajando por pantanos, manglares o selvas.
2. Mirá cómo se oscurecen el cielo y el suelo. La luz de las antorchas se conserva. La bruma a ras del agua es inofensiva. Cuando prende la mecha del Corruptor, aparecen nubes de gas violeta con burbujas. Si recibís daño de gas, los Cazadores te huelen más lejos durante seis segundos desde el último daño. Entrá en el agua a los lados del camino para borrar el olor y alejate de la nube.
3. Participá al menos medio minuto sin morir y terminá dentro de la zona. Abrí el bestiario con clic derecho y buscá la cinta violeta de Fenómenos. En Niebla tóxica elegí **Encantar** y seleccioná la espada o el hacha. La primera aplicación de I es gratis. II cuesta 8 niveles y 32 lapislázulis. III cuesta 12 niveles y 48 lapislázulis.
4. Repetí con K o cambiá de evento con J. Esperá a tener cargado el ataque, golpeá a un hostil y retrocedé para que te siga. La marca dura 2, 3 o 4 segundos. El rastro persiste 1,5 segundos en cada lugar, frena un 25 % y hace un punto de daño por segundo hasta cuatro por objetivo. La recarga empieza con el golpe y dura seis segundos, incluso al cambiar de arma.
5. Verificá que un barrido no marque a todo el grupo, que la estela no se acumule en un punto y que un animal o compañero pueda atravesarla. El arma sigue funcionando fuera de la niebla.

La prueba automática `.\probar-eventos.ps1 -PmistSmoke` abre un cliente temporal y lo cierra al terminar. Las líneas `MISTLAB` registran fugas, supervivencia, niveles, ralentización y daño a dos criaturas. Solo la prueba automática aumenta la vida para sobrevivir inmóvil.
