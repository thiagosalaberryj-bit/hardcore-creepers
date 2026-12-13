# Pruebas de la revisión de la etapa 7

Minecraft 1.21.1 · NeoForge 21.1.265 · Java 21 · 13 de diciembre de 2026

El servidor de prueba, sin Improved Mobs, completó 26 comprobaciones. Se midieron 3.996 explosiones controladas en Fácil, Normal y Difícil. Se usaron cuatro perfiles, días 6, 24 y 50, tres equipos y las variantes desbloqueadas. Las lecturas a 3, 5 y 8 bloques coincidieron con el libro dentro de la tolerancia de 0,01 corazones. Se midió también cada bloque de distancia del 1 al 17 para Singularidad el día 24. [Tabla actual](../BESTIARIO.md#singularidad).

El cliente integrado con Improved Mobs y TenshiLib completó 8 comprobaciones. Se revisaron las capturas del inventario de creativo, de la pista y de los once desafíos. La prueba observó los eventos de sonido recibidos por el cliente. El volumen maestro del cliente de prueba estaba en cero, así que queda pendiente la comprobación auditiva con los dispositivos del jugador. Para el disco se adelantó el contador del tocadiscos hasta poco antes del cierre.

```text
SOUNDTEST 41 creative/hc5core:music.ultimo_siseo RECORDS
BOOKCHECK creative16 true
SOUNDTEST 51 creative/minecraft:entity.creeper.primed RECORDS
BOOKCHECK flashed true
SOUNDS {survival/hc5core:flashbang.ringing=1, creative/hc5core:flashbang.explosion=1, survival/minecraft:entity.creeper.primed=1, recordCue=1, survival/hc5core:flashbang.explosion=1, survival/hc5core:flashbang.warning=11, creative/minecraft:entity.creeper.primed=2, creative/hc5core:music.ultimo_siseo=1, creative/hc5core:flashbang.warning=8}
BOOKCHECK creative/hc5core:flashbang.warning true
BOOKCHECK survival/hc5core:flashbang.warning true
BOOKCHECK survival/hc5core:flashbang.ringing true
BOOKCHECK survival/hc5core:flashbang.explosion true
BOOKCHECK ending true
BOOKCHECK finished true
BOOKRESULT 8 passed 0 failed
```

## Grabación del tocadiscos y el Flashbang

[Video con sonido](../../assets/bestiario/tocadiscos-y-flashbang.mp4) de una partida de prueba con Improved Mobs. Tiene un destello blanco y un pitido agudo. Se capturaron los fotogramas del cliente y la salida estéreo de OpenAL a 48 kHz. Se recortaron las dos escenas y se aplicó la misma ganancia de 3 dB a ambas.

- El tocadiscos empezó en el tick 72. Se oyó el sonido de activación de Minecraft en el canal de discos en el tick 3323, cerca de 00:11 en el recorte.
- El Flashbang empezó a avisar a 17 bloques en Supervivencia. Hubo 16 avisos entre los ticks 3461 y 3521, separados por cuatro ticks. En el tick 3522 sonaron la explosión y el pitido posterior. En la grabación se distinguen los avisos desde 00:15 y el pitido sostenido desde 00:18.
- Se colocó el cuadro de 4 × 2 y se verificaron los once rótulos en [español](../../assets/bestiario/foto-familia-juego.png) y [inglés](../../assets/bestiario/foto-familia-juego-en.png) sobre la misma entidad.
