# Hardcore Creepers 2.2.0-dev · Continuidad de la rama

**Corte del 27 de diciembre de 2026, etapa 5.8.** Rama `codex/world-events`. Minecraft Java 1.21.1, NeoForge 21.1.265 y Java 21. Hay **8 fenómenos jugables, 58 logros implementados y una compilación de desarrollo verificada**. La versión sigue en pruebas. Este resumen documenta el trabajo local y las decisiones del autor. Si el código cambia después de este corte, actualizá primero el diagnóstico con Git.

[Última entrega](#bestiario-logros-y-cuadros) · [Errores y prevención](#errores-y-cómo-evitar-repetirlos) · [Pruebas pendientes](#pruebas-realizadas-y-trabajo-pendiente) · [Comandos](#cómo-probar-sin-afectar-la-partida-del-autor) · [Próximo evento](#antes-de-completar-el-evento-8)

**Cambio de alcance del 27 de diciembre.** La 2.2 queda en ocho fenómenos. La luna rota sale de esta versión por decisión del autor. El colapso cierra la progresión. El logro 51 queda libre, sin desplazar los demás números. Las simulaciones anteriores de nueve eventos son registros históricos.

Para continuar la validación, seguí el [plan de revisión de la 2.2.0](PLAN_REVISION_2.2.0.md). Incluye el estado de las pruebas, los casos de combate y el registro de correcciones.

**Actualización posterior a `3fdc077` · Etapa 1.** En esa etapa, el sorteo natural se limitó a los siete jugables. La etapa 5.6 incorporó El colapso. Se ajustaron la reserva de noche, la vinculación de camas, la participación, el regreso al bioma, el servidor vacío y el guardado del tiempo hasta los refuerzos. Ver [pruebas de reinicio y migración](pruebas/2.2.0-fase-2.md#reinicios-y-migración-de-la-etapa-1).

**Etapa 2 · Tormenta de arena.** Se corrigieron el tridente que contaba para el 53 y la pérdida del cruce del 58 cuando el Kamikaze tarda más de 45 ticks en caer. El teletransporte con perla corta el salto de Vendaval aunque el jugador siga en el aire. La [prueba de combate y guardado](pruebas/2.2.0-fase-4.md#combate-de-arena-y-guardado) se repite con `.\probar-fase-4.ps1 -PsandGoals`. Las medidas de Vendaval quedaron en el plan para evaluar el balance.

**Etapa 2 · Oscuridad profunda.** [Pruebas de Hilo de almas y Flashbang](pruebas/oscuridad-profunda.md#logros-54-y-59). El 54 recupera la longitud exacta al recortar rodeos y los teletransportes cortos pausan la ruta. Para el 59 se exige un destello del mismo episodio y un Fantasma visible a 16 bloques o menos del jugador. Se verificaron el regreso con la guía y la persistencia de avances y cobros.

**Etapa 2 · Tempestad y repaso de los cinco logros.** La [prueba de Tres de un tiro](pruebas/tormenta-eterna.md#prueba-del-logro-55) verifica daño efectivo, carga, alcance, recarga y cobro. La cadena calcula el daño tras la absorción y solo acredita el logro al tirador que ya conocía el poder al disparar. En el plan quedaron los tres comandos y los resultados.

**Etapa 3 · Siete encuentros.** Ver [mediciones y controles](pruebas/etapa-3-encuentros.md). La recuperación de terreno de Horizonte usa el tiempo del mundo aunque la entidad quede en pausa. La música se libera al descargar el nivel y el gas denso del Corruptor oculta las capas de cielo que atravesaban la niebla. Se mantuvieron los parámetros de dificultad. Queda valorar el balance en una partida normal y con varias personas.

**Etapa 4 · Bestiario y economía.** Ver [pruebas y migración](pruebas/etapa-4-bestiario.md). Cada victoria otorga una aplicación de nivel I, incluido Horizonte. El premio adicional se cobra una sola vez. Las fichas reconocen cobros antiguos y la reposición distingue el paisaje aunque se renombre.

## Leé esto antes de tocar la rama

1. Trabajá en `C:\Programacion\hardcore-creepers`, rama `codex/world-events`. Ejecutá los comandos de inspección de abajo. El commit `3fdc077` incluye `EventGoal.java`, `HorizonTimeline.java`, los sprites y los OGG de los siete eventos. Si faltan, verificá la rama y el historial local antes de reconstruir nada.
2. Las etapas 1 a 4 tienen verificación técnica. La etapa 5 llegó a los logros de El colapso en 5.8. Quedan el contraste manual de los siete encuentros, el balance final de Horizonte y los cobros en red.
3. Conservá los cambios posteriores y los respaldos. En `build/` también hay mundos, capturas y muestras locales. Evitá limpiar esa carpeta al compilar o restaurar los prototipos del stash sobre el trabajo actual.

```powershell
git status -sb
git log --oneline main..HEAD
git diff --stat
git diff --cached --stat
git ls-files --others --exclude-standard
git stash list
```

### Qué quedó guardado en la rama

- **Base local** · `main` en `7f36839`. El primer commit de la rama, `b8efd15`, guarda los seis primeros eventos, avisos y probabilidades de estreno de variantes, contornos, calendario, historial, nueve fichas ilustradas, configuración, laboratorio y limpieza. Se retiraron prototipos, muestras pesadas, documentación y pruebas viejas. Se separaron del repositorio los mundos y las previsualizaciones. Los recursos que usa la wiki siguen siendo necesarios.
- **Segundo commit de la rama** · `Integrar Horizonte, música y logros de los siete fenómenos` incluye Horizonte, ajustes de apariciones y combate, selector de supervivencia, bandas sonoras, reposición de cuadros, logros, sprites aprobados, pruebas y esta guía. Para identificarlo ejecutá `git log -1 --oneline -- docs/CONTINUIDAD_2.2.0.md` o buscá el título en el historial. El cierre se guardó en Git local, sin hacer push.
- **Recursos** · Se incluyen `design/horizonte.cjs`, `design/logros-fenomenos.cjs`, los shaders, modelos, avances y los PNG y OGG finales de `src/main/resources`. Los WAV de comparación, videos, capturas, cachés y partidas se quedan fuera. Preservá el stash de eventos anterior al rediseño del libro y el respaldo de `main`.

## Qué funciona hoy

El código común está en [core](../src/main/java/ar/hardcorecreepers/core/), el renderizado y el audio en [client](../src/main/java/ar/hardcorecreepers/core/client/), las pruebas automáticas en [fuseCheck](../src/fuseCheck/java/ar/hardcorecreepers/core/) y las partidas de laboratorio en [phaseFourTest](../src/phaseFourTest/java/ar/hardcorecreepers/core/). Las guías de [variantes](pruebas/2.2.0-fase-1.md), [calendario](pruebas/2.2.0-fase-2.md) y [bestiario](pruebas/2.2.0-fase-3.md) cubren las primeras etapas.

### Base compartida

- `WorldEvent` define los identificadores. `EventSettings` concentra los interruptores en `[events]` y las reglas en `[events.eventRules.<id>]`. `EventActivity` mide actividad y biomas, `EventCalendar` conserva episodios y participantes, `WorldEvents` coordina el servidor y `EventReinforcements` reparte refuerzos. El presagio fija las condiciones del encuentro. Los mundos antiguos pueden conservar ajustes anteriores. Para una partida nueva, Horizonte tiene 45 s de aviso y bloqueo de sueño. Verificá que se levante al terminar o cancelar.
- El calendario natural viene desactivado por defecto en desarrollo. En una partida normal revisá `worldEvents = true` dentro de `[events]` en la configuración de ese mundo. El laboratorio lo habilita en su instancia. `EventPreferences` y `hardcore-creepers-client.toml` manejan los ajustes personales de imagen y sonido.
- El bestiario muestra los ocho paisajes e historial. Una ficha, un comando de calendario o un destino del selector no garantizan combate terminado. El colapso ya participa en el calendario y acredita victorias. Consultá el [diseño general](EVENTOS_2.2.0.md) y la [configuración](PERSONALIZACION.md#configuración-de-fenómenos).

### Estabilidad del cielo al caminar

`EventSkyView` compensa el balanceo de los pasos solo al dibujar los cielos de los fenómenos. En Horizonte, el recorte de las nubes usa la misma corrección que la grieta. Bosque de sombras y Oscuridad profunda usan efectos locales y no dibujan una cúpula propia.

Para repetir la prueba en el cliente de laboratorio, ejecutá desde la raíz del proyecto lo siguiente.

```powershell
.\gradlew.bat --offline --console=plain -I src/phaseFourTest/client.gradle -PcloudStudy -PcloudWalk runClient
```

El cliente activa por turnos los seis cielos en `build/cloud-study`. Guarda capturas en `screenshots/pasos-*.png` y termina con `EVENT SKIES PASS`. La prueba compara la proyección de tres puntos de referencia con y sin compensación en los mismos fotogramas, conservando el campo visual del esprint. También verifica la matriz de vista del mundo y la opción de balanceo desactivada. No mide la deriva natural del viento ni simula las noches completas.

| Cielo | Fotogramas caminando | Corriendo | Sin balanceo | Desvío máximo sin compensar | Con compensación |
|---|---:|---:|---:|---:|---:|
| Tormenta de arena | 149 | 161 | 94 | 3,482 px | < 0,001 px |
| Niebla tóxica | 148 | 162 | 95 | 3,482 px | < 0,001 px |
| Visitantes | 148 | 162 | 94 | 3,481 px | < 0,001 px |
| La noche del horizonte | 148 | 162 | 94 | 3,482 px | < 0,001 px |
| El colapso | 149 | 161 | 94 | 3,481 px | < 0,001 px |
| La tormenta eterna | 148 | 162 | 95 | 3,481 px | < 0,001 px |

### 1 a 5 · Regionales

| Fenómeno | Dónde probarlo | Poder y dirección sonora |
|---|---|---|
| [Tormenta de arena](pruebas/2.2.0-fase-4.md) | Desierto, sabanas y badlands | Vendaval. Ambiente de desierto con guitarra eléctrica ocasional. |
| [Bosque de sombras](pruebas/bosque-de-sombras.md) | Bosques, taigas, cerezos y bosque ventoso | Zancada. Hojas y naturaleza con menos capas musicales. |
| [Niebla tóxica](pruebas/niebla-toxica.md) | Pantanos, manglares y selvas | Estela tóxica. Tensión de cacería. |
| [Visitantes](pruebas/visitantes.md) | Vivienda con cama, de noche | Velo espectral. Ambiente contenido. |
| [Oscuridad profunda](pruebas/oscuridad-profunda.md) | Cueva cercana a la altura del jugador | Hilo de almas. Ambiente subterráneo. |

Cada pista regional dura **195 s** con 15 s de aviso y 180 s de encuentro por defecto. El selector de supervivencia permite cambiar de destino dentro de cada familia. Arena, Bosque y Niebla conservan el episodio al cruzar ríos normales o congelados. Un río por sí solo no inicia el fenómeno. Se corrigió también la cobertura visual de la nube del Corruptor en `GasMist` y `CloudSpread`.

### 6 · La tormenta eterna

- **Cadena de tormenta** para el arco. La reliquia de Tempestad se gestiona en `StormCore`. El sonido electrónico crece con el cielo. `EventMusic` usa un aviso de 15 s y cinco segmentos de 117 s. El reloj normal cambia a 0:15, 2:12, 4:09, 6:06 y 8:03. La pista suma 600 s con la cola final. El servidor manda la fase y el tiempo transcurrido.
- La última fase es **Furia eléctrica**. Continúan la lluvia y las descargas hasta el atardecer. Se descartaron la columna de cierre y los cinco pulsos extra. La carga posicional de cada marca dura 35 / 30 / 25 / 20 / 15 ticks. El suelo electrificado se contrae durante cuatro segundos y daña cada cuatro ticks.
- El factor ×1,8 corresponde al cupo total de refuerzos de superficie, repartido entre participantes. En Hardcore los intervalos son 18 / 12 / 8 / 7 / 5 s. Las descargas ambientales marcadas usan `StormRules.strikeFloor` y `EventImpact` para que, incluso con armadura y Protección IV, quiten al menos 2 corazones en fases I–II y 3 en III–V antes de otros efectos. Resistencia y absorción siguen funcionando. Revisá la [guía de Tempestad](pruebas/tormenta-eterna.md) antes de cambiar audio o daño.

### 7 · La noche del horizonte

- Desde el día 27 con valores originales. La grieta al sur termina de romperse a los 13 s. El cielo negro con detalles violetas, el disco, las estrellas y las nubes evolucionan durante la noche. `HorizonTimeline` coordina las cuatro fases y catorce pulsos con la música de 600 s. Presagio 0:00, Expansión 0:45, Contracción 5:00 y Colapso 9:00. Esta última fase es distinta del evento 8. El aviso de pulso comienza dos segundos antes del impacto.
- Tres oleadas y escudos. Entre los creepers gestionados solo aparecen Singularidades. Por defecto se limita la profundidad de las nuevas a 20 bloques y se controla la población cercana de monstruos comunes con un límite de 10. **Mecha de Singularidad de hasta 8 bloques dentro y fuera del evento**. El radio del campo parte de 16 por defecto y crece progresivamente hasta 24 en Horizonte. Son distancias distintas.
- `HorizonField`, `RisingBlock` y `GravityWells` controlan las elevaciones y los pozos. A cielo abierto se levantan entidades, objetos y bloques reales en franjas hasta 32 bloques. Los pulsos de los segundos 15 y 30 ya levantan islas pequeñas. A las 3:56 la suspensión dura 8 s. El techo protege del pulso. Los pozos crecen de 3 a 5 bloques en dos segundos y se separan al menos 12 bloques entre centros, atraen desde el inicio y se cierran en 23 s. Las tandas pasan de cada 13 a 10 y 8 s. Tras los primeros 5 s de vida del pozo, el núcleo de un bloque quita 3 corazones cada 0,75 s tras 1 s de contacto. Fuerza G bloquea los saltos en el borde del pozo y en el remolino del creeper. En el núcleo del pozo se puede saltar hacia donde se mira, salvo si el remolino del creeper sigue activo. Las perlas siguen funcionando. **Paso del vacío** tarda 0,4 s y mantiene las comprobaciones de llegada.
- **Dominio gravitatorio I–III** en pechera suma 1 / 2 / 3 bloques de interacción y minería. El alcance de ataque queda intacto. Imán de objetos y experiencia a 4 / 6 / 8 bloques, desactivable en el libro. Reliquia **Singularidad contenida**. Ver [cronología, señales y pruebas](pruebas/noche-del-horizonte.md).

## Bestiario, logros y cuadros

- **43 originales + 8 victorias + 4 dominios + 3 secretos = 58** con todo habilitado. `EventGoal` es la lista de los 15 nuevos. `BestiaryGoals` arma el progreso, `EventBook` comparte el cobro de la victoria, `GoalRewards` entrega materiales y `GoalTree` organiza los avances. `BestiaryScreen` usa `eventMask` para que el índice respete la configuración. Conservá los identificadores aunque haya saltos.
- En **Logros → Fenómenos** aparecen 44–50, 52 y 53–56. El índice de **Fenómenos** tiene el acceso directo **Logros de fenómenos**. En **Logros → Secretos**, 58, 59 y 60 muestran solo candado y pista hasta cumplirlos. La tecla **L** abre los avances de Minecraft. [Catálogo y premios](LOGROS_Y_RECOMPENSAS.md) · [Guía del bestiario](BESTIARIO.md).
- Los sprites planos de 16 × 16 se regeneran con `node design/logros-fenomenos.cjs`. Los dibujos aprobados ya están en el generador. La selección fue tornado, árbol, humo morado con ojos rojos (46C), casa simétrica sin chimenea (47C), cueva, nube con **un rayo azul central de dos píxeles** (49B final), agujero negro, arco, bandera azul (54C), flecha ramificada (55B), ojo y lámpara. La categoría Fenómenos del bestiario va sin icono, igual que las demás. El 100 se reserva para la pestaña de avances de Minecraft. El disco y el logro 60 comparten el vinilo con el reflejo de un rayo y el amanecer en la etiqueta. Compartir el mismo `custom_model_data` en libro y avances. Evitar caras de creeper, objetos 3D y números como «×3».
- Cada encuentro presenciado suma un cuadro aunque el jugador muera. Agotadas las copias, cada paisaje tiene su propio plazo de **7 días del mundo** desde el último retiro o reposición. Hace falta espacio y no llevar ese paisaje encima. Un encuentro nuevo concede otra copia inmediata. La victoria se cobra una sola vez entre ambas fichas. Se respetan las victorias previas y el antiguo pago automático de `chainMaster`.

## Errores y cómo evitar repetirlos

| Qué pasó | Qué controlar en el próximo cambio |
|---|---|
| Muchos creepers quedaban en cuevas inaccesibles o el evento se cortaba al cruzar una variante o un río. | Revisar tanto las apariciones naturales como los refuerzos. En regionales comprobar superficie, diferencia vertical de hasta 6 bloques y visión o ruta. En Oscuridad profunda buscar suelo de cueva. Compartir `EventActivity.family` y `continues` entre selección y permanencia. Probar ida y vuelta por río sin reiniciar la música. |
| Desde dentro de la nube del Corruptor se podía recuperar la orientación girando la cámara. | Comprobar ojos y pies dentro de la nube, mirar al horizonte, al cielo y en tercera persona. Verificar la transición al salir. |
| El cielo de Horizonte aparecía de golpe, dejaba ver nubes, tenía un borde claro y una mitad vacía. El disco parecía pegado a la cámara y avanzaba a saltos. | Usar la misma máscara angular en cielo y ambas pasadas de nubes, `HorizonRift` y `shaders/include/horizon_rift.glsl`. Revisar apertura y cierre al sur y al norte. Mantener interpolación entre ticks y crecimiento gradual. El atlas de 160 cuadros se genera con `node design/horizonte.cjs`. |
| Los pozos parecían círculos perfectos con rayos y bloques decorativos. Las elevaciones no coincidían con el tiempo anunciado. | Mantener espirales de partículas y el centro parecido a la explosión de Singularidad. Usar la misma curva de subida, suspensión y caída. Reservar el bloque original, probar pérdida de entidad y recarga, y confirmar que vuelve sin duplicarse. |
| Los truenos tapaban la música. Hubo cortes bruscos cerca de 0:55 y 2:11, bucles molestos y una carga de Singularidad que competía con el pulso. | Revisar música de Minecraft, volumen del evento y mezcla en combate. Mantener una pista por cliente, transiciones por reloj y reducción momentánea durante los pulsos. Separar la carga del mob de la fractura y del pulso global. Probar también reconexión, cancelación y cambio de fase. |
| Se insistió con música medieval, arcade, demasiado melódica o repetitiva. En Arena molestaban el banjo y los bombos. | Para Tempestad conservar electrónica, rayos y variaciones de intensidad. En Horizonte la apertura es una rotura progresiva con estruendo final, sin rugidos ni viento. Para propuestas nuevas pasar primero muestras cuando el autor pida escuchar o elegir. Mostrar solo las variantes que pidió retocar. |
| Los sprites provisionales eran muy detallados o repetidos. «Después de la tormenta» se cortaba en el libro. | Comparar el PNG final con el aprobado, revisar el tamaño real en Minecraft y reservar ancho para el contador. La corrección está en `BestiaryScreen.Link`. Probar título largo, premio pendiente, cobrado y secreto bloqueado. |
| El equipo del laboratorio puede confundirse con progreso real y hay dos caminos para cobrar. | Otorgar poderes de prueba no equivale a ganar. Comprobar `wins`, `firstWin` y `claimed_<id>`. Probar cobro desde ambas páginas y después de recargar. No añadir un segundo premio al JSON del avance. |

## Pruebas realizadas y trabajo pendiente

**Verificación anterior a El colapso.** Compilación y verificaciones de Gradle correctas. Se compararon los 12 PNG con las selecciones y se verificaron los 13 sprites, incluida la categoría, dentro de `build/libs/hardcore-creepers-2.2.0-dev.jar`. Las pruebas cubren el catálogo, el filtrado, los datos guardados, los secretos y los cobros. En el cliente aislado se abrió el acceso directo, se vieron los diez títulos públicos completos y cinco candados, se desbloqueó el 50 y se cobraron 6 niveles y 16 lapislázulis una sola vez. La reposición se probó adelantando el vencimiento del cuadro. El cliente se cerró solo.

**Evidencia local.** En `build/phase-four-client/screenshots/` quedaron `event-goals-link.png`, `event-goals.png`, `event-goals-secrets.png`, `horizon-goal.png` y `horizon-paid.png`. En consola se obtuvo `EVENT GOALS paid=true duplicate=false painting=true early=false carried=false replaced=true`. También se observaron las cuatro fases, ocho refuerzos simultáneos, recuperación de terreno, rechazo de una reliquia duplicada, alcance +3 y ataque +0 con Dominio III. El calendario simulado cubrió una muerte, una victoria y el límite de 720 s sin premio. La ronda acelerada no valida por sí sola la noche completa.

**Pruebas en supervivencia.** El cliente integrado recorrió los cinco casos con posiciones controladas. Quedan el contraste manual en terreno natural y las partidas en red.

| ID | Prueba positiva | Caso que debe fallar |
|---|---|---|
| 53 · Tiro en suspensión | Tras el doble salto de Vendaval, disparar antes de tocar el suelo y acertar a un hostil a 10 bloques o más del disparo. | Disparar después de aterrizar o a menos de 10 bloques. |
| 54 · El hilo de vuelta | Registrar 256 bloques útiles con Hilo de almas, activar la guía y volver a pie al origen. | Volver con teletransporte o activar la guía antes de tiempo. |
| 55 · Tres de un tiro | Alcanzar tres hostiles distintos con un disparo de Cadena de tormenta. | Alcanzar solo dos o sumarlos entre disparos. |
| 58 · Ojo del remolino | Cruzar un remolino, esquivar la caída del mismo Kamikaze y sobrevivir a Tormenta de arena. | Morir o cambiar de episodio antes de ganar. |
| 59 · Luz prestada | Derrotar al Fantasma mientras lo revela un Flashbang y sobrevivir a Oscuridad profunda. | Matarlo fuera de la revelación o no sobrevivir al episodio. |

Quedan por evaluar el impulso horizontal del salto corto de Vendaval y la propuesta de hacer más amenazantes a los Cazadores del pantano. En Horizonte faltan balance con apariciones naturales, campos superpuestos, techo, muerte, reconexión, recuperación de terreno tras recarga, imán junto a Velo espectral y mezcla de audio en combate. En Tempestad el reparto para 30 jugadores se comprobó por cálculo. Falta concurrencia real.

## Cómo probar sin afectar la partida del autor

- Usar una sola instancia de Minecraft. Si ya hay una partida abierta y el autor quiere intervenir en ella, usar esa misma. Si corresponde reiniciar, guardar antes de cerrar. Mantener el laboratorio en `src/phaseFourTest` y fuera del JAR distribuible.
- Para que el autor juegue, usar **supervivencia, dificultad Difícil y perfil Hardcore del mod**. El modo extremo de Minecraft queda apagado. Usar 30 corazones, netherita Protección IV, Caída de pluma IV, espada Filo V, arco Poder V, 192 flechas, escudo, comida, bloques, agua, bestiario y 32 perlas. El selector da 500 niveles, 512 lapislázulis y acceso a mejoras. Mantiene equipo y experiencia al morir. Estas ayudas solo corresponden al laboratorio.
- Ejecutar desde la raíz en PowerShell. Elegir **una prueba de cliente por vez**. El wrapper usa la caché de Gradle del usuario. Si falla el acceso a `.gradle/...zip.lck`, volver a ejecutar el mismo comando con el permiso necesario para esa caché. Evitar borrar la caché o el mundo.

| Comando | Uso |
|---|---|
| `.\gradlew.bat build --offline --console=plain` | Compilar y ejecutar las comprobaciones. |
| `.\probar-eventos.ps1 -PeventSurvival` | Selector manual con terreno natural. **J** abre el menú, **›** cambia el bioma, el nombre del evento inicia el viaje y el aviso, **K** repite y **O** abre ajustes. |
| `.\probar-eventos.ps1 -PhorizonSurvival` | Noche completa desde el día 27. K activa el presagio y las apariciones. |
| `.\probar-eventos.ps1 -PstormSurvival` | Tempestad completa desde el amanecer. |
| `.\probar-eventos.ps1 -PhorizonFirst` | Laboratorio corto, 5 s de aviso y 60 s de combate. |
| `.\probar-eventos.ps1 -PhorizonCheck` | Prueba automática de Horizonte, acceso a logros, premios y capturas. Se cierra sola. |
| `.\probar-eventos.ps1 -PstormFirst -PstormCheck` | Prueba automática corta de Tempestad. |
| `.\probar-eventos.ps1 -PselectorCheck -PscoreCheck` | Verificar destinos, música regional y cruces de río. Buscar `RIVER OK` y `EVENT SCORE streaming`. |

`/hc5_events status` consulta el calendario y `/hc5_events stop` cancela el episodio. `/hc5_events test <id>` requiere el calendario natural desactivado y simula 35 s sin premios. Para jugar usá el [selector](pruebas/2.2.0-fase-4.md#selector-de-supervivencia). Para revisar combate global consultá la [prueba de fase 4](pruebas/2.2.0-fase-4.md#prueba-de-combate-global).

## Registro de logros

La fila de secretos se ubica debajo de las ocho victorias. El índice y los pagos usan los identificadores históricos. El 51 está libre y el 57 sigue pendiente.

## 8 · El colapso

- **Etapa 5.6.** Desde el día 50, una persona presente debe tener las dos victorias legendarias. Sorteo del 1 % por oportunidad nocturna válida. Se revisa la condición al comenzar el combate. El aviso predeterminado dura 30 s y el encuentro llega al amanecer por defecto. `worldEvents` sigue desactivado de fábrica. El selector manual de El colapso mantiene su aislamiento sin premios.
- El cielo y la luz azul ya están en el cliente normal. Los pozos permiten el salto de Singularidad. El combate arranca con un pulso de hasta 18 islas en una noche completa. Se repite cada 30 s hasta el último medio minuto. Extrae solo terreno recuperable, con colisión por bloque y 20 puntos de daño base al aplastar. Jugadores y criaturas expuestos se suspenden 4 s a 4 bloques. Como en Horizonte, los pozos atraen desde el inicio, crecen de 3 a 5 bloques de radio y se separan al menos 12 bloques. Solo daña el núcleo de un bloque tras el margen inicial de 5 s y 1 s de contacto. El indicador de fase comparte el formato de Horizonte y Tempestad. La tormenta anuncia descargas independientes que electrifican el suelo. Solo los impactos de Tempestad pueden cargar un núcleo. En 5.7 la carga cambia el violeta a celeste eléctrico y agrega arcos al estallido. Los pozos y el salto mantienen el celeste del cielo. Si Singularidad enciende la mecha dentro de un pozo, ese pozo toma el color de la carga mientras dure la explosión.
- Singularidad se activa a 5 bloques, gana 6 % de velocidad y extiende la atracción de 16 a 32. El tirón describe una espiral en todas las variantes del encuentro. En Avanzado la potencia de la explosión pasa de 7 a 10,5 o 24 con carga. En El Colapso, las descargas directas del creeper infligen ×1,5 y las explosiones contra jugadores usan curvas por distancia, perfil y carga. Los peligros ambientales conservan ×3. Horizonte conserva el violeta.
- Balance por distancia en Vanilla, Avanzado y Hardcore. Las curvas se calibran en Difícil con hierro, diamante, netherita y netherita Protección IV según el día, sin consultar la vida del jugador. Flashbang conserva su impacto mínimo. Cada nivel de Protección contra explosiones aporta un punto de protección general y reduce otro 4 % del daño restante en las explosiones directas de las 11 variantes, hasta el 64 %. El escudo actúa antes de la armadura.
- El bestiario registra intentos, muertes, victorias y cobros. **Etapa 5.7.** El libro permite gastar un crédito de nivel I por victoria, incluidos los acumulados antes de 5.7. La primera victoria habilita una reliquia con edición y ubicación propias. Las tres reliquias usan `CollapseCoreRenderer` y los sprites de `design/reliquias.cjs`. Ver [pruebas de impacto y reliquia](../src/collapseStudy/README.md#57--impacto-sísmico). Ver [prueba de activación](../src/collapseStudy/README.md#56--activación-natural).
- **Impacto sísmico, botas I–II.** Sigilo durante el último cuarto de segundo de una caída de al menos 7 bloques. Con carga, absorber la caída y convertir 50 / 75 % del daño potencial anterior a Caída de pluma en una onda de hasta 8 / 12 puntos y 4 / 6 bloques. Recuperar al caminar 16 bloques o conectar tres golpes cargados contra hostiles. El mazo excluye al objetivo principal. Vendaval descuenta su altura adicional. El radio alcanza el máximo a los 16 bloques. La recarga queda en `seismicRecovery` por persona y mundo. `SeismicWave` dibuja grietas sobre el terreno y levanta copias visuales de los bloques. Sin carga rigen las reglas normales. Costes 10 + 32 / 18 + 64.
- **Etapa 5.8.** El 52 comparte el pago único de la victoria. El 56 requiere tres empujes efectivos en una misma onda con el poder aprendido. El 60 registra al jugador que activa la mecha por proximidad con un Tempestad vivo a 16 bloques o menos. Solo se concede al escapar por distancia o cobertura y sobrevivir. La prueba manual no concede progreso.
- **Música.** El Colapso usa una sola pista original de 10 minutos en cuatro movimientos, desde el primer aviso. El cliente sigue el reloj del servidor y el volumen de fenómenos. La recompensa del logro 60 es Después del trueno, un vals acústico independiente de 2 min 40 s para tocadiscos. [Generación y pruebas](../src/collapseStudy/README.md#música-y-reliquias).
- **Reliquias.** Los sprites de inventario y sus animaciones al colocarlos muestran el disco violeta de Horizonte, el disco celeste atravesado por un rayo de El Colapso y el rayo entre dos puntas de cobre de Tempestad. Las figuras combinan un emblema animado con soportes tridimensionales, una base escalonada y una placa de cobre. El bloque conserva la orientación al colocarlo. Solo se sincronizan la orientación, el nombre y el día de la primera victoria. La onda toma el material de los fragmentos, pero el polvo de `SeismicWave` tiene un tinte beige fijo.

## Después de los ocho encuentros

- [ ] **Bestiario y premios.** Mantener las dos páginas por evento, paisaje original, historial y controles del libro. Cuadro por cada encuentro presenciado, incluso al morir. Solo los tres últimos dan una reliquia decorativa única por persona y mundo. Mantener una aplicación I gratis por victoria y el orden I → II → III cuando corresponda. Solo el bestiario permite aplicar y mejorar los poderes. Verificar mesa, yunque, aldeanos, botín y pesca. Probar combinaciones antes de imponer incompatibilidades.
- [ ] **Personalización.** Comprobar la mezcla de sonido en partida y evaluar el cielo con los ajustes de accesibilidad. Quedan la protección de bloques por evento, las pruebas con varios jugadores y la decisión de activar el calendario por defecto para publicación.
- [ ] **Completar los logros.** Queda el 57, Cronista del fin, con el certificado de los ocho fenómenos. [Plan completo](EVENTOS_2.2.0.md#progresión-de-logros).
- [ ] **Validación final.** Dejar los ocho eventos repetibles en el laboratorio. Probar calendario natural, perfiles, mundos actualizados, servidor dedicado, jugadores separados y juntos, reinicios, traducciones, rendimiento y limpieza de estados. El autor quiere jugar los ocho antes de decidir el cierre.
