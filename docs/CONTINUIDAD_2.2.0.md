# Hardcore Creepers 2.2.0 · Cómo retomar el desarrollo

**Próxima entrega — La noche del horizonte, Dominio gravitatorio y Singularidad contenida.** Es el evento 7 de 9. El autor aprobó el concepto. Implementar esta entrega, probarla en un mundo aparte y dejarle probar el resultado antes de pasar a La luna rota. Las cifras marcadas como ensayo siguen abiertas a balance.

## Punto de partida

- Minecraft 1.21.1, NeoForge, Java 21. Rama de trabajo `codex/world-events`. Revisar `git status -sb` y los archivos nuevos antes de continuar. Hay trabajo local sin confirmar, incluido contenido de la 2.2.0. Conservarlo y preservar el stash de respaldo.
- [Diseño completo y valores de referencia](EVENTOS_2.2.0.md) · [Laboratorio de eventos](pruebas/2.2.0-fase-4.md) · [Pruebas de Tormenta Eterna](pruebas/tormenta-eterna.md).
- Ya funcionan los avisos de estreno, las probabilidades del primer día, los contornos revisados, el calendario, el historial y las nueve fichas del bestiario. Los seis encuentros jugables son Tormenta de arena con Vendaval, Bosque de sombras con Zancada, Niebla tóxica con Estela tóxica, Visitantes con Velo espectral, Oscuridad profunda con Hilo de almas y La tormenta eterna con Cadena de tormenta. Incluirlos en las pruebas de regresión.
- El calendario y las ilustraciones incluyen los nueve fenómenos. El combate de Horizonte y Colapso ya tiene una base parcial. Verificar el código antes de añadir efectos para evitar multiplicarlos dos veces. Las simulaciones de calendario no dan premios.
- El autor decide el balance y la aprobación visual y sonora. Usar una sola instancia de Minecraft. Antes de abrir otra, cerrar la de prueba anterior guardando el mundo. Mantener las pruebas y el equipo de laboratorio fuera del JAR distribuible y de las partidas normales.

### Configuración común de la 2.2.0

Los nueve eventos ya tienen [reglas de servidor](PERSONALIZACION.md#configuración-de-fenómenos) en el TOML y en el menú de NeoForge. Para Horizonte, Luna y Colapso usá [EventSettings](../src/main/java/ar/hardcorecreepers/core/EventSettings.java). No dupliques el calendario, los costos ni el cálculo del cupo. Los interruptores de siempre quedan en `[events]` y cada tipo tiene `[events.eventRules.<id>]`. La simulación administrativa conserva sus propias reglas.

El calendario guarda las condiciones de cada encuentro al comenzar el presagio. Si una partida vieja carece de esos datos se usan las reglas originales. En Horizonte revisá específicamente el presagio de 120 segundos y el bloqueo del sueño al implementar la noche completa. Por ahora conserva los 15 segundos y el sueño permitido del combate parcial.

### Último ajuste de Tormenta Eterna

La fase V se llama **Furia eléctrica**. Continúan la lluvia y los rayos ordinarios hasta la aurora. Se quitaron la columna especial de cierre, los cinco pulsos y su daño extra. La carga posicional de cada marca sube de volumen durante 35 / 30 / 25 / 20 / 15 ticks, desde las chispas azules hasta su impacto. Mantener `storm.ground` y `storm.distant` con la grabación de Descarga. Los rayos del Tempestad conservan su apariencia vanilla y el trueno del tridente. El arco entre dos Tempestades usa su propio aviso.

El ×1,8 se aplica al cupo total de refuerzos de superficie, repartido entre participantes. En Hardcore los intervalos son 18 / 12 / 8 / 7 / 5 segundos. El suelo electrificado cubre el radio de daño de la explosión y se contrae durante cuatro segundos, con partículas vanilla y daño cada cuatro ticks. Se verificaron las cinco duraciones de carga en el cliente. El reparto para 30 jugadores se comprobó por cálculo, queda pendiente probar concurrencia real.

## 7 · La noche del horizonte

1. **Revisar la base.** En [GlobalCombat](../src/main/java/ar/hardcorecreepers/core/GlobalCombat.java) ya están la distribución exclusiva, el radio creciente y el factor de atracción. Seguir sus llamadas y revisar [EventHorizon](../src/main/java/ar/hardcorecreepers/core/client/EventHorizon.java) para conservar la estética de Singularidad. Revisar los requisitos en [WorldEvent](../src/main/java/ar/hardcorecreepers/core/WorldEvent.java) y el reloj en [EventCalendar](../src/main/java/ar/hardcorecreepers/core/EventCalendar.java).
2. **Noche global.** Desde tres días después de desbloquear Singularidad, día 27 con ajustes originales. Presagio de unos dos minutos al atardecer. Estrellas prematuras estirándose, luna oculta y nubes en rotación. El agujero negro, con centro negro y disco violeta inclinado, crece hasta medianoche y se contrae al alba. Usar el cuadro y la explosión de Singularidad como referencias. Mantener proporciones y píxeles vanilla, terreno legible y cámara libre. El cielo carece de atracción. En cuevas, comunicar la fase con sonidos graves y el diario.
3. **Combate y oleadas.** Solo Singularidades entre los creepers gestionados. Ensayar oleadas al anochecer, medianoche y antes del alba. El borrador propone hasta cuatro intentos a 32–64 bloques y ocho vivas en 96 bloques por grupo. Revisar el tope según participantes, con asignación que evite contar dos veces al mismo enemigo. Probar jugadores juntos y separados. Mantener frecuencia y cupo como parámetros independientes.
4. **Horizonte creciente.** El radio pasa de 16 a 24 y a 32 bloques con la mecha original. Mantener la distancia de encendido. El tirón aumenta con el tiempo y la distancia al centro. Probar pulso inicial, curvatura de proyectiles, cobertura sólida y una salida lateral. Aplicar por jugador y tick solo el tirón válido más fuerte. Permitir fijar reaparición e impedir saltar la noche. Liberar el sueño y limpiar efectos al amanecer o cancelar. Evaluar el límite de seguridad de 12 minutos sin premio por cierre forzado.
5. **Dominio gravitatorio, pechera I–III.** Sumar 1 / 2 / 3 bloques al alcance de interacción, construcción y minería. Mantener intacto el alcance de ataque. Imán de objetos y experiencia en 4 / 6 / 8 bloques, sin recarga, desactivable desde el bestiario sin perder alcance. Respetar paredes, permisos, inventario lleno, propiedad y demora de recogida. Los objetos que el jugador arroja deben salir del radio antes de volver. Probar junto a Velo espectral. Costes de I / II / III en niveles y lapis, 8 + 24 / 12 + 48 / 16 + 64.
6. **Premios.** Cuadro repetible por encuentro, conocimiento y primera aplicación I gratuita por la primera victoria. Reliquia única Singularidad contenida, miniatura de un bloque con disco lila y una estrella absorbida. Logro 50, Más allá del horizonte, con 6 niveles y 16 lapis en el plan de progresión.

**Prueba de entrega.** Verificar la noche completa, subterráneo, dos campos superpuestos, cobertura y final limpio. Probar interacción a alcance máximo y ataque ordinario en servidor. Revisar muerte, reconexión, recompensas, recarga del mundo y desactivación en plena noche. Agregar el escenario al selector con K y J y documentar cómo repetirlo. Preparar un recorrido en supervivencia con equipo. Guardar el video con audio en `build/muestras/` para evaluar ambiente y combate sin subirlo al repositorio.

## 8 · La luna rota

- Desde el día 30, luna llena y un participante con dos tipos distintos de victoria. Elegir de tres a cinco fragmentos sin repetir, o dos si solo hay dos disponibles. Anunciar el siguiente unos 15 segundos antes con grieta, forma y sonido. Cada fase sustituye a la anterior. Probar un 50 % de apariciones favorecidas. Señales equivalentes en cuevas. Resolver el sueño en multijugador antes de fijar la regla.
- Azul, descargas secundarias de Tempestad. Violeta, tres nubes de Corruptor. Rojo, Cazador acelera con la vida perdida de su objetivo. Blanco, dos imágenes falsas del Fantasma. Naranja, anillo de fuego saltable al aterrizar el Kamikaze. Retirar la mejora al cambiar de fase.
- **Filo lunar, espada I–II.** Media luna de 8 / 12 bloques, hasta 3 / 5 hostiles y 50 / 65 % de daño base. Recarga de 1,25 s solo para la onda. Las paredes la detienen. Evitar doble daño sobre el objetivo del golpe o barrido y doble desgaste. Costes 10 + 32 / 18 + 64.
- Reliquia **Fragmento lunar**, luna cuadrada de calcita partida sobre pizarra. Logro 51, Bajo la luna rota, 8 niveles y 24 lapis.

## 9 · El colapso

- Desde el día 50. Una misma persona presente debe haber sobrevivido a ambos legendarios. Atardecer y noche sin salto. Combinar nubes, relámpagos curvos y núcleo azul y violeta. Un único calendario de oleadas y cupo compartido, mitad Tempestad y mitad Singularidad.
- Contrastar lo ya implementado con los valores de ensayo. Radio de explosión de ambos +25 %, daño eléctrico +40 %, alcance eléctrico +35 %, frecuencia de carga +25 % a evaluar. Atracción de Singularidad +50 % de alcance, +25 % de fuerza y +75 % de tamaño visual. Con base 16 el campo llega a 24, independiente de los 32 de Horizonte.
- **Colapso electromagnético.** Un rayo real de Tempestad dentro del campo activo carga el núcleo una sola vez. Aviso azul y trueno antes del estallido. Debe ser la mayor explosión del mod y causar el triple del daño bruto normal de Singularidad. Revisar el cálculo del radio y aplicar protecciones una sola vez. Limpiar la carga si se interrumpe la mecha.
- **Impacto sísmico, botas I–II.** Sigilo durante el último cuarto de segundo de una caída de al menos 7 bloques. Con carga, absorber la caída y convertir 50 / 75 % del daño potencial anterior a Caída de pluma en una onda de hasta 8 / 12 puntos y 4 / 6 bloques. Recuperar al caminar 16 bloques o conectar tres golpes cargados contra hostiles. Probar mazo sin duplicar el golpe principal. Sin carga rigen las reglas normales. Costes 10 + 32 / 18 + 64.
- Reliquia **Núcleo del colapso**. Logro 52, Todavía en pie, 8 niveles y 24 lapis. El secreto **A contratiempo** pide activar la mecha con un Tempestad ya dentro del campo, escapar por distancia o cobertura y sobrevivir al evento. El Tempestad no necesita disparar. Premio único, disco **Después del trueno** y 10 niveles.

## Después de los nueve encuentros

- [ ] **Bestiario y premios.** Mantener las dos páginas por evento, paisaje original, historial y controles del libro. Cuadro por cada encuentro presenciado, incluso al morir. Solo los cuatro últimos dan una reliquia decorativa única por persona y mundo. Mantener la primera aplicación I gratis y el orden I → II → III cuando corresponda. Solo el bestiario permite aplicar y mejorar los poderes. Verificar mesa, yunque, aldeanos, botín y pesca. Probar combinaciones antes de imponer incompatibilidades.
- [x] **Imagen y sonido.** Los seis eventos jugables tienen [ajustes personales](PERSONALIZACION.md#imagen-y-sonido-de-los-fenómenos) en `hardcore-creepers-client.toml`. Se verificó la apertura del menú en el cliente. Para repetir la prueba, ejecutar `.\probar-eventos.ps1 -PstormFirst -PeventOptions` y usar O para volver al menú.
- [ ] **Personalización.** Comprobar la mezcla de sonido en partida e integrar los otros tres eventos en `EventPreferences` al implementar sus efectos. Quedan la protección de bloques por evento, las pruebas con varios jugadores y la decisión de activar el calendario por defecto para publicación.
- [ ] **Progresión.** Revisar qué premios ya acredita el servidor. Completar [el plan de 43 a 60 logros](EVENTOS_2.2.0.md#propuesta-de-progresión-de-43-a-60-logros), con nueve victorias, cuatro retos de dominio, Cronista del fin y tres secretos. Cronista concede 20 niveles, 64 lapis y un certificado personal. Revisar la pantalla L con textos breves, detalles en el libro y cobro único. Probar el disco nuevo sin reemplazar Punto de fuga.
- [ ] **Validación final.** Dejar los nueve eventos repetibles en el laboratorio. Probar calendario natural, perfiles, mundos actualizados, servidor dedicado, jugadores separados y juntos, reinicios, traducciones, rendimiento y limpieza de estados. El autor quiere jugar los nueve antes de decidir el cierre.

## Comandos desde la raíz en PowerShell

```powershell
git status -sb
.\gradlew.bat --offline --console=plain build
.\probar-eventos.ps1 -PstormFirst -PstormCheck
```

El último comando ejecuta la prueba aislada de Tormenta y cierra el cliente. Para el selector manual usar `.\probar-eventos.ps1`. Para comprobar el combate global existente consultar [la prueba de fase 4](pruebas/2.2.0-fase-4.md#prueba-de-combate-global). Los comandos de administración del calendario son `/hc5_events status`, `/hc5_events stop` y `/hc5_events test` con el identificador del evento. Una simulación comprueba el calendario. La prueba jugable requiere el laboratorio de combate o un mundo con eventos habilitados.
