# Registro de cambios

## 1.1.0 — 11 de diciembre de 2026 (publicación prevista)

### Nueva variante

- **Flashbang.** Tiene 1 punto de vida, corre al triple de la velocidad de un Creeper normal y detona tras una mecha de 0,25 segundos. Hace poco daño y conserva el terreno. Le corresponde el 20 % de los sorteos de variantes especiales.
- Su aviso direccional empieza cuando detecta a un jugador, aunque siga buscando una ruta. Sube de volumen al acercarse y, a 20 bloques o menos, se repite cinco veces por segundo.
- Al detonar, deslumbra a los jugadores expuestos en un radio de 5 bloques y les deja un pitido continuo durante 5 segundos. El destello cubre la mira y el chat desde el primer instante y se desvanece durante el último segundo.

### Cambios de combate

- **Tempestad.** A 20 bloques o menos de su objetivo, el intervalo entre ráfagas baja de 2,4 a 0,65 segundos. Con los valores predeterminados, tras 10 segundos de persecución cercana su mecha cancelable baja de 3 a 1 segundo. Los rayos también se aceleran durante la mecha. Cancelar la detonación conserva el tiempo acumulado, que se reinicia tras 5 segundos fuera de persecución cercana.
- El Tempestad desprende más chispas con cada carga de velocidad. Los rayos de los anillos son silenciosos.
- **Acechador.** Su mecha predeterminada baja de 3 a 2 segundos y la rotura de bloques se limita a 2,5 bloques alrededor de la explosión.
- **Emboscador y Corruptor.** El Emboscador ahora aplica Veneno II. La nube del Corruptor aplica Wither II y deja de infligir Veneno.
- **Demoledor, Tempestad y Kamikaze.** Sus explosiones empujan con más fuerza, principalmente en horizontal. El desnivel entre el jugador y la explosión determina cuánto lo levanta o lo empuja hacia abajo. Las detonaciones del laboratorio aplican el mismo empuje.

### Correcciones y laboratorio

- Los Creepers buscan jugadores con más frecuencia y usan el alcance de detección actualizado de cada variante.
- Las apariciones naturales, las transformaciones y las invocaciones del laboratorio comprueban que entre la variante completa. Esto evita que el Demoledor quede encajado bajo techos o en pasillos estrechos. Los aumentos de tamaño por configuración también esperan a que haya espacio.
- Las detonaciones dejan de mostrar los remolinos de poción de los Creepers administrados. La nube morada del Corruptor sigue visible.
- El laboratorio incorpora al Flashbang en el menú de invocaciones, las pruebas de detonación y el recuento de probabilidades.

### Compatibilidad

- Minecraft Java 1.21.1, NeoForge 21.1.265 y Java 21.
- Las configuraciones existentes conservan sus valores de mecha. Para usar los nuevos valores predeterminados, ajustá `fuseTicks` a `40` en `[acechador]` y a `60` en `[tempestad]` en `config/hardcore-creepers-server.toml`.

## 1.0.0 — 10 de diciembre de 2026

- Ocho variantes especiales de creeper con habilidades propias y efectos de estética vanilla.
- Progresión por mundo desde cero. Los creepers normales elegibles pueden convertirse al avanzar. Tras el tope de estadísticas, el progreso modifica las probabilidades de aparición y conserva las ocho variantes.
- Configuración por mundo para ajustar cada variante, con el balance original como valor predeterminado y escalado adicional de daño explosivo opcional.
- Laboratorio y comandos de diagnóstico incluidos en el mismo JAR que las variantes.
- Compatibilidad opcional con Improved Mobs 1.16.1 para NeoForge y TenshiLib 2.4.0. Hardcore Creepers mantiene su progresión propia y evita que Improved Mobs vuelva a multiplicar el daño de sus creepers.
- Minecraft Java 1.21.1 con NeoForge 21.1.265.
