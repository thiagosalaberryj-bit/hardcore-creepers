# Visitantes y Velo espectral

## Probar en la cabaña

Ejecutá `.\probar-eventos.ps1 -PvisitorsFirst`. Con **J** también podés elegir Visitantes en el laboratorio ya abierto. La cabaña está en el día 18. La prueba adelanta el tiempo de actividad en casa y dura un minuto con cinco segundos de aviso.

1. Pulsá **K** y mirá el ventanal. Los pasos en la grava y los ojos que desaparecen al mirarlos pueden ser una falsa alarma.
2. Prestá atención a tres golpes y una espiral azul. El Fantasma intenta cruzar durante 2,3 segundos. Al entrar pierde la invisibilidad y queda expuesto 1,3 segundos. Probá interrumpir el cruce colocando piedra en la abertura. Una pared sólida lo frena.
3. Al terminar, abrí **Fenómenos → Visitantes → Encantar** en el bestiario. La primera aplicación de nivel I es gratis. Cada mejora se aplica a la misma pieza y se paga por separado.
4. Probá un golpe con la pechera puesta. Los corazones azules se consumen antes de la vida. Derrotá un hostil con un ataque directo o una flecha. Recuperás un corazón como máximo cada tres segundos. Cambiar de pechera no rellena la reserva. Una pieza de nivel inferior limita la reserva a su propia capacidad.

| Nivel | Corazones | Niveles de experiencia | Lapislázuli |
| --- | ---: | ---: | ---: |
| I | 2 | 5 sin crédito | 16 sin crédito |
| II | 3 | 8 | 32 |
| III | 5 | 12 | 48 |

## Prueba automática

Con `.\probar-eventos.ps1 -PgearSmoke` se comparan dos carreras en llano, primero sin Zancada y luego con nivel III. Las líneas `GEAR` deberían indicar una relación de 1,20. La misma prueba carga un saldo anterior de 8 puntos de Velo III, verifica el nuevo máximo de 10 y aplica un punto de daño. Las capturas `veil-full.png` y `veil-half.png` se guardan en `build/phase-four-client/screenshots`.

`.\probar-eventos.ps1 -PvisitorsSmoke` abre un cliente temporal y lo cierra al terminar. Buscá las líneas `VISITORLAB` para verificar el origen de los refuerzos, la interrupción del cruce, la cancelación al amanecer y el cristal intacto después de una explosión fuera del evento.

En una partida natural con el calendario habilitado, los diez minutos de actividad cerca de la cama habilitan la oportunidad. El calendario decide el encuentro. El aviso dura 15 segundos y el evento dura tres minutos.
