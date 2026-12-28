# Hardcore Creepers 2.2.0 · Plan de revisión

Rama `codex/world-events` · Punto de partida `3fdc077` · Minecraft 1.21.1 · NeoForge 21.1.265 · Java 21

**Etapa 5.8 · El colapso.** El octavo encuentro entra en el calendario natural. Se verificaron la aparición, las victorias individuales, los pozos, el salto, las descargas y el cierre. Impacto sísmico y el Núcleo del colapso están habilitados en el bestiario. Los logros 52, 56 y 60 se suman a los 55 anteriores. El evento y el disco tienen música original. Las tres reliquias usan un sprite animado por pieza, soportes tridimensionales y una placa de supervivencia. Mantener las pruebas de calendario en cada compilación. La valoración en partida de los siete eventos sigue abierta.

[Continuidad](CONTINUIDAD_2.2.0.md) · [Diseño y decisiones pendientes](EVENTOS_2.2.0.md) · [Catálogo de premios](LOGROS_Y_RECOMPENSAS.md) · [Configuración](PERSONALIZACION.md)

## Seguimiento

| Orden | Revisión | Condición para cerrar | Estado |
|---|---|---|---|
| 0 | Base técnica | Compilación, controles y contenido básico del JAR comprobados | Hecha en `3fdc077` |
| 1 | Calendario y guardado | No se gana progreso por una simulación ni se pierde al reiniciar | Verificación técnica realizada. Falta contraste con clientes reales. |
| 2 | Maniobras de combate | 53, 58, 54, 59 y 55 pasan casos válidos e inválidos | Verificación técnica completa en cliente integrado. Pendientes el contraste en red y la valoración manual. |
| 3 | Siete encuentros y balance | Cada uno se puede iniciar, entender, terminar y repetir sin efectos residuales | [Pruebas en cliente integrado y balance](pruebas/etapa-3-encuentros.md). Pendientes la valoración manual y el multijugador. |
| 4 | Bestiario y economía | Un mismo premio se cobra una vez y el historial sobrevive a la actualización | [Verificación técnica y migración](pruebas/etapa-4-bestiario.md). Falta contraste manual en partida y en red. |
| 5 | El colapso | Interacción eléctrica y gravitatoria comprobada, logros 52, 56 y 60 verificados | Pruebas locales, música y reliquias integradas |
| 6 | Conjunto y distribución | Logro 57, ocho encuentros jugados por el autor, servidor, migración y JAR final revisados | Pendiente |

Si falla una prueba, registrar el caso y seguir con los independientes. Detener las pruebas sobre la copia afectada si hay pérdida de datos, duplicación de objetos o daño persistente al terreno. Retomar desde una copia intacta. Repetir las etapas afectadas por cada arreglo.

## 0. Qué quedó comprobado

**Revisión del 27 de diciembre · ocho fenómenos.** El selector de supervivencia pasó los 15 destinos con `-PeventLab -PselectorCheck`. El bestiario en español mostró El colapso en la página 8 de 8 con datos de prueba. `-PbookSmoke` verificó cobros y el pago compartido del logro 50. El envío antiguo de la ficha retirada se rechaza para preservar el identificador de El colapso. El JAR contiene ocho paisajes. Los resultados previos reflejan el catálogo anterior.

En la raíz del proyecto, con el árbol de trabajo limpio, se ejecutó lo siguiente.

```powershell
git status -sb
git log -1 --oneline
.\gradlew.bat build --offline --console=plain
```

**Gradle terminó con `BUILD SUCCESSFUL` y ejecutó ocho tareas de comprobación.** Compilación y JAR ya estaban al día. Pasaron idioma, iconos, coleccionables, trofeos, estadísticas, mecha, días y compatibilidad. Esta última incluye configuración, 12 logros de evento, persistencia y nueve simulaciones. La media de 10.000 intervalos entre fechas candidatas fue 7,5161 días. La espera real depende además de actividad, hora y lugar.

En el JAR de desarrollo se encontraron 13 sprites de la entrega, 13 archivos de avances de fenómenos incluida la raíz, 16 OGG de música y las clases `EventGoal` y `HorizonTimeline`. No se encontraron clases con los nombres de los 22 archivos Java de los laboratorios de fases. Falta revisar los recursos del JAR final. En esta revisión inicial no se abrió el juego ni se inició un servidor.

### Cómo repetir las pruebas

- Guardar las evidencias de cada ejecución en una carpeta nueva de `build/muestras/revision-2.2/` antes de repetir capturas con el mismo nombre. Conservar `build/`, los respaldos y el stash. No ejecutar `clean`.
- Preparar dos copias idénticas de una partida de 2.1.0. Conservar una como referencia y actualizar la otra. Registrar día, perfil, TOML, historial, avances, elementos decorativos, premios y equipo. Usar mundos nuevos para probar valores por defecto.
- Mantener una sola instancia local de Minecraft. Los controles de cliente de las tablas se lanzan de a uno desde la raíz. Guardar y cerrar antes de pasar a otra ejecución. Usar otro equipo o participante para las pruebas de red.
- Para **simular el calendario** con el sistema natural apagado, usar `/hc5_events test sand` y los demás identificadores. El aviso y el cierre duran en total 35 s. Comparar `/hc5_events status` antes y después. El ensayo no debe entregar nada.
- Para **probar el combate**, `.\probar-eventos.ps1 -PeventSurvival` abre el [selector](pruebas/2.2.0-fase-4.md) en supervivencia, Difícil, perfil Hardcore del mod, 30 corazones y extremo de Minecraft apagado. J elige destino, K repite y O abre ajustes. El equipo y los poderes precargados permiten probar maniobras. Para verificar la primera victoria usar otra copia sin ayudas.
- Para **probar la progresión natural**, usar el JAR en una copia sin laboratorio y habilitar `worldEvents = true` en `[events]`. Mantener `moon` y `collapse` activos para verificar que el sorteo excluya ambos mientras estén incompletos.

## 1. Calendario y guardado

| Caso | Ensayo | Resultado esperado |
|---|---|---|
| C1 | Habilitar El colapso en pruebas. Reproducir la selección con requisitos cumplidos en el motor, incluido un sorteo reservado para la noche. Comparar `wins`, `firstWin`, `learned_*`, cuadros y cobros al terminar. | El sorteo natural acredita historia y un crédito de nivel I por victoria. Los ensayos manuales de El colapso conservan su aislamiento. |
| C2 | Comparar mundo nuevo y migrado. Probar dos camas, distancias 127/128/129 y 144/145, viaje en dos tramos de 500, inactividad, teletransporte, sueño y reconexión. | La actividad útil persiste. La inactividad y los saltos de tiempo no cuentan como exploración. Solo hay un episodio activo. |
| C3 | En un regional de 180 s con participación al 50 %, comparar 89 y 90 s, presente al cierre. Repetir con muerte, salida, reingreso, cambio de dimensión y cancelación durante el aviso. | Con 90 s válidos y vivo al cierre se gana sin exigir bajas. Con 89 s, muerte o cancelación no hay victoria. Distinguir cuadro por encuentro de premio por ganar. |
| C4 | Ejecutar dos veces la [prueba de reinicio](pruebas/2.2.0-fase-2.md) con el mismo nombre de mundo nuevo. Repetir una interrupción en un legendario en una copia separada. | Misma próxima oportunidad y episodio restaurado. En el servidor de prueba buscar `PHASE_TWO RELOADED` y `winners=1 deaths=1 OK`. Sin pagos duplicados ni bloqueo de sueño al terminar. |

**Resultados del 26 de diciembre.** Las primeras pruebas reprodujeron nueve fallos de selección, persistencia y participación. Se corrigieron y se agregaron casos para camas, viajes, ríos, reingreso, tiempo de refuerzos y reservas. Consultar los [resultados del servidor y la migración](pruebas/2.2.0-fase-2.md#reinicios-y-migración-de-la-etapa-1). En las pruebas de red falta contrastar la inactividad, el cambio de dimensión y la reconexión con personas reales.

## 2. Los cinco logros de combate

Usar tres escenarios en este orden para reducir viajes. Hacer primero los intentos que deben fallar en un perfil sin el logro. Verificar en el libro y en los avances con L. Tras el acierto, cobrar, reconectar y repetir. El segundo intento no debe volver a pagar. Si ya estaba ganado, volver a una copia anterior a la maniobra.

| Orden | Prueba válida | Controles que deben fallar | Código a inspeccionar si falla |
|---|---|---|---|
| Arena · 53 | Doble salto de Vendaval, disparar en el aire y acertar a un hostil a 10 bloques o más del punto de disparo. Incluir impacto tras aterrizar. | Salto simple, disparo ya en tierra o distancia inferior a 10. | `Wind.afterGale`, `BestiaryGoals.shot/damage`. Medir desde el disparo, no desde la posición final del jugador. |
| Arena · 58 | Cruzar el remolino de A, esquivar su caída y sobrevivir al episodio. | Solo esquivar a B, recibir daño de A, morir o cancelar y ganar el siguiente episodio. | `Sandstorm`, `Kamikaze`, `CreeperMixin`. Comparar UUID, orden de daño y aterrizaje, caducidad del remolino y episodio. |
| Cueva · 54 | Registrar 256 bloques útiles, activar Hilo de almas y volver a pie a la marca. | Activar con 255, contar un bucle eliminado como distancia o volver por teletransporte. | `SoulThread.Path`, `control`, `teleport` y `tick`. Revisar ruta con dos pisos, pausa y reconexión. |
| Cueva · 59 | Durante Oscuridad profunda matar al Fantasma visible a 16 bloques o menos mientras dura el destello y sobrevivir. | Pared, fuera de alcance, efecto vencido o muerte posterior. | `Depths.killed`, `Flashbang`, `EventCalendar.markSecret`. Separar revelación al jugador de aceleración del Fantasma. |
| Tempestad · 55 | Con el arco cargado alcanzar a tres hostiles distintos con una sola cadena. | Dos objetivos, dos disparos separados, aliado como tercero o pared que impida el salto. | `StormChain.fired/impact`. Registrar disparo, objetivos únicos y daño efectivo. |

Los dominios 53–55 requieren el poder aprendido. Los secretos 58 y 59 se confirman al ganar el mismo episodio. Se usaron mundos aislados con el cliente integrado, perfil Avanzado, supervivencia normal y semilla 1234. Los cinco logros se comprobaron en los datos del libro y los avances de Minecraft. Después de reabrir cada mundo se rechazó otro cobro.

**Repetición completa.** Ejecutar por separado en este orden y terminar con `.\gradlew.bat --offline build`. Las tareas de cliente fallan si falta el resultado final o se registra algún error. Registro local en `build/muestras/revision-2.2/etapa-2-completa.txt`.

| Escenario | Comando | Comprobaciones aprobadas | Control adicional |
|---|---|---:|---|
| [Arena](pruebas/2.2.0-fase-4.md#combate-de-arena-y-guardado) | `.\probar-fase-4.ps1 -PsandGoals` | 65 | Acercarse o alejarse durante el vuelo de la flecha |
| [Oscuridad profunda](pruebas/oscuridad-profunda.md#logros-54-y-59) | `.\probar-eventos.ps1 -PdepthsGoals` | 41 | Quitarse el casco y reanudar fuera del recorrido |
| [Tempestad](pruebas/tormenta-eterna.md#prueba-del-logro-55) | `.\probar-eventos.ps1 -PstormGoals` | 67 | Absorción total y parcial, arco prestado, Multidisparo, recarga compartida y niveles I–III |

**Oscuridad profunda.** Ejecutar por separado `.\probar-eventos.ps1 -PdepthsSmoke` y `.\probar-eventos.ps1 -PdepthsGoals`. El segundo ensayo usa el día 18 y vuelve a abrir el mundo al completar la ida y después de los cobros. Registro local en `build/muestras/revision-2.2/etapa-2-cueva.txt`.

**Referencia de Vendaval III con `-PsandSmoke`.** Un toque corto avanzó 6,17 bloques al esprintar, 1,49 caminando y 0,44 agachado. Sin dirección, mantener el salto alcanzó 4,18 bloques y soltar antes alcanzó 3,14. La vida se mantuvo en 20 al caer al mismo nivel y bajó a 15 con 8 bloques extra de caída sin Caída de pluma. Se conservó el ajuste actual para valorarlo en la etapa 3. Registro local en `build/muestras/revision-2.2/etapa-2-arena.txt`.

## 3. Siete encuentros y balance

El [informe de la etapa 3](pruebas/etapa-3-encuentros.md) registra mediciones y correcciones. Después de las pruebas cortas ejecutá `.\probar-eventos.ps1 -PgasCheck` para la visibilidad del Corruptor y `.\probar-eventos.ps1 -PstageThree` para los ciclos completos y las interrupciones de Horizonte. Se mantuvo la dificultad de los siete encuentros.

Primero ejecutar `.\probar-eventos.ps1 -PselectorCheck` para los 15 destinos. Después ejecutar `.\probar-eventos.ps1 -PselectorCheck -PscoreCheck` para las cinco pistas regionales y los cruces de río. Buscar `RIVER OK` y `EVENT SCORE streaming`. El segundo recorrido usa una selección reducida.

Para cada fila, revisar el registro del ensayo corto y después jugar la duración original. Los argumentos solos se agregan a `.\probar-eventos.ps1`.

| Encuentro | Prueba corta | Qué observar jugando |
|---|---|---|
| [Arena](pruebas/2.2.0-fase-4.md) | `.\probar-fase-4.ps1 -PsandSmoke` | Remolino, humo y refuerzos alcanzables. Medir salto corto, vertical y largo de Vendaval en el mismo terreno. |
| [Bosque](pruebas/bosque-de-sombras.md) | `-PforestSmoke` | Salto, flanqueo, Zancada y continuidad al cruzar río normal y congelado. |
| [Niebla](pruebas/niebla-toxica.md) | `-PmistSmoke` | Gas al girar cámara, entrar y salir. Medir persecución del Cazador con y sin olor, luego al entrar al agua. |
| [Visitantes](pruebas/visitantes.md) | `-PvisitorsSmoke` y aparte `-PgearSmoke` | Ventanas intactas, amanecer, fin de mejoras y corazones de Velo espectral. |
| [Oscuridad](pruebas/oscuridad-profunda.md) | `-PdepthsSmoke` | Refuerzos en el mismo piso, destello con pared y sin ella, guía y retorno. |
| [Tempestad](pruebas/tormenta-eterna.md) | `-PstormFirst -PstormCheck` | Jugar con `-PstormSurvival`. Cinco fases, señales antes del daño, suelo eléctrico, cobertura, cupo compartido y truenos audibles sin tapar la pista. |
| [Horizonte](pruebas/noche-del-horizonte.md) | `-PhorizonCheck` | Jugar con `-PhorizonSurvival`. Cuatro fases, doce pulsos, tres oleadas, techo, pozos superpuestos, escudos, Paso del vacío e imán junto a Velo. |

**Prueba crítica de Horizonte.** En una copia, registrar coordenadas y materiales antes del pulso de 4:15. Durante la suspensión de ocho segundos ensayar por separado cancelación, descarga de sector, desaparición de la entidad y reinicio. Cargar el sector y esperar el ciclo de recuperación. Comparar posición por posición. Debe quedar un solo bloque original, sin objetos duplicados, huecos ni reservas invisibles. Revisar `RisingBlock.Source` y `HorizonField` si falla. Comparar también bloqueo de sueño durante el aviso y liberación tras cancelar.

**Balance con evidencia.** Para Vendaval, Cazador y Horizonte, propongo tres pasadas comparables por ajuste, con misma semilla, equipo y dificultad. Registrar distancia de salto, tiempo hasta el primer golpe, daño, enemigos alcanzables, causa de muerte y margen para reaccionar, según corresponda. Cambiar una variable por vez. Antes de conservar el ajuste, pedir al autor que pruebe la versión completa con K y valore claridad, dificultad y diversión.

## 4. Bestiario, economía y compatibilidad

- [ ] Ganar sin ayudas. Cobrar desde la ficha y luego desde Logros. Invertir el orden en otra copia. Probar inventario lleno, doble clic, reconexión y pago histórico de `chainMaster`. Verificar niveles, lapis, objetos y `claimed_*`.
- [x] Aplicar I gratis, mejorar en orden y repetir victoria con otra pieza. El autor confirmó una aplicación I por victoria para todos. Se probaron dos victorias de cada uno de los siete eventos, incluido Horizonte.
- [x] Comprobar los conjuntos de encantamientos de mesa, comercio, pesca y botín. Probar yunque, reparación, equipo sin conocimiento y cambio de precio entre consulta y confirmación.
- [x] Retirar un cuadro incluso tras morir. Probar el instante previo al séptimo día y su vencimiento exacto, llevarlo encima, otro paisaje y nuevo encuentro. Reponer reliquia y comprobar que la edición vieja queda invalidada.
- [ ] Comparar la copia de 2.1.0 con la actualizada. Desactivar y reactivar variantes y eventos, alternar perfiles e idiomas, comprobar filtros, títulos largos, secretos, avances, trofeos y progreso original. Revisar avisos de estreno, contornos, gas y logros 21 y 35 fuera de eventos.

El [informe de la etapa 4](pruebas/etapa-4-bestiario.md) detalla la cobertura de los dos puntos abiertos, incluida la migración de una partida creada con 2.1.0, y distingue las comprobaciones automáticas de las que faltan en partida.

## 5. El colapso como octavo y último encuentro

**Antes de añadir logros**, extender las pruebas de catálogo. Revisar en conjunto `EventGoal.victory/secret/sync`, la raíz `events/root`, las filas de `GoalTree`, iconos, traducciones, avances y `checkGoalIcons`. La fila 7 de secretos coincide con la futura fila de El colapso. Reservar sitio al 57 y mantener números, rutas y protocolo. Repetir la revisión del libro con eventos desactivados.

1. **Diseño del cierre.** Presentar una muestra a escala de juego antes de implementar la versión definitiva. Probar cómo los rayos de Tempestad se curvan hacia el núcleo de Singularidad y anticipan una descarga conjunta. Comprobar la lectura desde el suelo y desde una cueva. Conservar la dificultad hasta revisar el balance.
2. **Colapso.** Registrar primero el comportamiento parcial con `.\probar-fase-4.ps1 -PglobalSmoke` y `GLOBALLAB ... pass=true`. Probar día 49/50, victorias legendarias repartidas y ambas de una misma persona. Revisar `GlobalCombat`, `Singularity` y `CreeperMixin` antes de añadir multiplicadores. Medir radio, daño bruto y daño recibido por separado. Probar rayo dentro y fuera, carga única, mecha interrumpida y protecciones aplicadas una vez. Para el 60 basta la presencia del Tempestad en el campo al iniciar la mecha, sin exigir rayo. Probar Impacto sísmico con mazo, Caída de pluma, carga agotada, reliquia, 52 y 56.
3. **Integración.** Completar ajustes de imagen y audio, calendario, laboratorio, premios y pruebas de cancelación. Habilitar el sorteo natural de El colapso al validar su ciclo completo. Repetir los siete anteriores tras modificar lógica compartida.

## 6. Cierre de la versión

- [ ] Mantener el 51 libre y comprobar los demás identificadores sin renumerar. Probar 57 con ocho tipos, conjunto reducido y lista vacía. El certificado debe reflejar la colección real y conservar fechas sin repetir pagos.
- [ ] Jugar los ocho en una misma partida de laboratorio. Entre eventos revisar cielo, sonido, clima, IA, sueño, atributos, refuerzos y terreno. Probar aparte el ciclo natural sin selector ni equipo concedido.
- [ ] Servidor dedicado con jugadores juntos y separados. Ensayar muerte de uno, reconexión, premios independientes y cupos. Registrar la carga realmente probada. El cálculo para 30 jugadores sigue pendiente de validación real.
- [ ] Comparar con 2.1.0 en el mismo equipo y modpack. Registrar FPS, tiempo por tick del servidor, entidades y memoria antes, durante el pico y tras el cierre. Investigar caídas sostenidas o acumulación entre repeticiones. Revisar gráficos mínimos, nubes, shaders, audio y ambos idiomas.
- [ ] Resolver protección de bloques y activación predeterminada del calendario. Repetir el build sin scripts de laboratorio, inspeccionar el JAR y probarlo en cliente y servidor. Revisar que no incluya asistentes ni teclas o traducciones exclusivas de prueba. Actualizar documentación, wiki y notas tras la validación del autor.

## Revisión con el autor

Al cerrar cada etapa, actualizar la tabla de seguimiento y dejar un resumen corto con las pruebas ejecutadas, fallos pendientes, cambios de código y una forma de repetirlos. Para comparar una corrección jugable, conservar una captura o medición anterior y otra posterior con el mismo equipo.

| Momento | Qué mostrar | Qué decidir |
|---|---|---|
| Tras los cinco logros | Intento fallido y válido de cada maniobra, cobros e indicaciones del libro | Si el texto describe lo que realmente exige el juego |
| Tras los siete eventos | Saltos de Vendaval, persecución en pantano y una noche completa de Horizonte | Qué ajustes conservar y cómo tratar las victorias repetidas |
| Antes y después de El colapso | Primero la propuesta de mecánica y señales. Después una partida completa con K | Aprobar el diseño y comprobar si se entiende sin instrucciones externas |
| Antes de publicar | Ocho eventos, certificado, pruebas de migración y límites reales de multijugador | Si la versión está lista y con qué valores predeterminados |

## Registro de correcciones

Abrir una fila por fallo o decisión. Separar errores reproducibles de ajustes de dificultad y propuestas. Priorizar pérdida de progreso, duplicación, bloqueos y terreno. Después atender combate y cobros, y por último balance y presentación.

| Caso | Estado | Evidencia inicial | Próxima comprobación |
|---|---|---|---|
| C1 | Corregido | Sorteo, reserva y episodio antiguo de Luna y Colapso podían generar progreso incompleto. | Volver a habilitar cada tipo al completar su ciclo jugable y sus pruebas. |
| C2 | Corregido | Una cama rota podía impedir vincular otra antes del siguiente muestreo. | Repetir mudanza y cama descargada con clientes reales. |
| C3 | Corregido | Muerte previa al ingreso, segunda tirada nocturna y consumo de fecha sin jugadores durante el presagio. | Contrastar salidas de región y cambios de dimensión en red. |
| C4 | Corregido | El contador de refuerzos se reiniciaba y el reloj activo dejaba de muestrear un servidor vacío. | Repetir bajo carga con varios clientes. |
| Arena 53 | Corregido | Un tridente a 12 bloques contaba como flecha. | Mantener los casos del tridente rechazado y la flecha válida que llega después de aterrizar. |
| Arena 58 | Corregido | El remolino caducaba antes de la caída desde 30 bloques y se perdía el cruce válido. | Verificar el mismo salto con varios jugadores. Solo cuenta el cruce del mismo Kamikaze y episodio. |
| Vendaval | Corregido | Una perla de ender que dejaba al jugador en el aire conservaba el salto anterior y su protección de caída. | Probar la maniobra en terreno natural durante el balance. |
| Tempestad 55 | Corregido | Se activaba la cadena y se premiaban tres impactos aunque el primer blanco hubiera absorbido todo el daño. | Contrastar aliados y recarga con varios jugadores en red. |
| Cueva 54 | Corregido | Tras recortar un rodeo diagonal, 256 bloques quedaban en 255,99999999999997. Un teletransporte de 3 bloques se añadía a la ruta. | Comprobar la guía en una mina natural con desniveles. |
| Cueva 59 | Corregido | Se aceptaba el efecto sin explosión y se rechazaba un Fantasma visible bajo un arco fino. | Contrastar dos observadores a ambos lados del límite del evento. |
| Flashbang | Corregido | El libro ofrecía un secreto imposible con el radio o la duración en cero. El apagón de un jugador afectaba la renovación del destello de otros fuera del encuentro. | Mantener pruebas de configuración y contrastar el límite de zona en red. |
| Créditos de Horizonte | Regla por decidir | Diseño y prueba automática difieren sobre victorias repetidas. | Comparar saldo tras dos victorias y dos piezas. |
| Árbol de avances | Corregido | La fila de secretos se desplazó debajo de la octava victoria. | EconomyLab comprueba que las 15 posiciones sean únicas. |

Por cada arreglo, registrar commit, mundo, perfil, pasos, resultado esperado y observado, evidencia, archivos tocados y repetición posterior. Reproducir primero, añadir una prueba que detecte el fallo cuando sea posible, corregir la causa y repetir el caso válido, su control negativo y el build. Un ajuste jugable queda pendiente de revisión del autor hasta probarlo en supervivencia.
