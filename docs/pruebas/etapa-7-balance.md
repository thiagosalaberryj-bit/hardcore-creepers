# Balance de Hardcore Creepers 2.0.0 · Etapa 7

13 de diciembre de 2026 · Revisión 52984a4 · Minecraft Java 1.21.1 · NeoForge 21.1.265

La comparación usa dos configuraciones en un servidor de prueba aislado. El mod y el modpack conservan los valores originales.

## El Demoledor al desbloquearse el día 6

Cada celda compara el valor actual con el ensayado. Un único valor indica que ambos coinciden. Daño en corazones con hierro completo, sin encantamientos, efectos, absorción, escudo ni cobertura. El último dato es la primera distancia entera medida a la que queda vida, con la salud inicial indicada. El perfil no cambia los corazones del jugador.

| Dificultad de Minecraft | Perfil | Vida | Daño a 5 bloques | Daño a 8 bloques | Primer bloque de supervivencia |
|---|---|---:|---:|---:|---:|
| Fácil | Vanilla | 10 | 7,59 | 3,79 | 3 |
| Fácil | Avanzado | 20 | 17,95 → 12,31 | 13,28 → 9,11 | 4 → 3 |
| Fácil | Hardcore | 30 | 120,92 → 18,27 | 95,37 → 14,41 | 17 → 3 |
| Normal | Vanilla | 10 | 14,62 | 8,59 | 8 |
| Normal | Avanzado | 20 | 35,14 → 24,11 | 25,81 → 17,70 | 11 → 7 |
| Normal | Hardcore | 30 | 237,89 → 35,95 | 186,78 → 28,22 | 20 → 8 |
| Difícil | Vanilla | 10 | 21,93 | 12,89 | 10 |
| Difícil | Avanzado | 20 | 52,72 → 36,17 | 38,71 → 26,56 | 13 → 11 |
| Difícil | Hardcore | 30 | 356,83 → 53,92 | 280,17 → 42,34 | 22 → 12 |

**Recomiendo probar en partida los valores de la derecha.** Al jugar en Normal con hierro, a cinco bloques los tres perfiles siguen recibiendo daño letal. A ocho, quedan 1,41 corazones en Vanilla, 2,30 en Avanzado y 1,78 en Hardcore. En Difícil, salir a ocho bloques sigue siendo insuficiente. Un modpack con 10 corazones debería tomar Vanilla como referencia.

En el ensayo cambié únicamente el multiplicador efectivo de daño del Demoledor en los perfiles Avanzado (0,86 → 0,59) y Hardcore (4,50 → 0,68). Conservé potencia, alcance, mecha y fecha de aparición. Para reproducirlo con los valores base de la 2.0.0, los factores de perfil serían 0,13 y 0,15 antes del redondeo. El perfil Personalizado conservó los valores de fábrica. Hay que respetar los valores propios de cada mundo.

## Premios y progresión

Las dos configuraciones pagaron los 43 premios una sola vez. El personaje pasó del nivel 30 al 500 y conservó el 37,5 % de su barra. No se modificaron los objetos. Los contadores se prepararon artificialmente y los cobros se hicieron mediante la lógica del servidor con el libro en mano. Esto verifica los pagos, sin medir el tiempo real necesario para lograr cada objetivo.

| Logro | Niveles actuales | Ensayo |
|---|---:|---:|
| 10 · Control de plagas | 10 | 8 |
| 11 · Enemigo público | 15 | 10 |
| 12 · Extinción verde | 20 | 15 |
| 26 · ¿Otra vez vos? | 3 | 15 |
| Total de los 43 | 470 | 470 |

- Con 1.000 bajas de normales y sin crédito por fabricación ni racha, se cobraron siete logros. El total bajó de 86 a 74 niveles. Ambos ensayos dieron cuatro lingotes de netherita, 112 de pólvora, 16 esmeraldas y el trofeo Normal.
- Con el libro fabricado y diez bajas de normales sin daño de creepers se cobraron 12 niveles y una manzana dorada encantada. El premio de Intocable representa 10 de esos niveles.
- Como paso adicional pendiente de probar, exigiría estudiar tres variantes para el premio de 500 bajas y cinco para el de 1.000, contando al Normal. Se conservarían las bajas acumuladas y se limitaría el requisito a las variantes habilitadas y accesibles del mundo. Esto vincula la netherita al bestiario sin reducirla.

## Apariciones en Avanzado

Porcentaje por selección de variante antes de comprobar espacio. Los contextos se suministraron al selector del servidor. La tabla muestra solo cuatro de las once variantes. No estima cuántos mobs aparecen por minuto.

| Día de juego | Bioma | Clima | Normal | Demoledor | Tempestad | Singularidad |
|---:|---|---|---:|---:|---:|---:|
| 3 | Llanura | Despejado | 92,98 % | 0,00 % | 0,00 % | 0,00 % |
| 6 | Llanura | Despejado | 86,41 % | 6,24 % | 0,00 % | 0,00 % |
| 21 | Llanura | Despejado | 60,63 % | 3,50 % | 7,01 % | 0,00 % |
| 23 | Llanura | Despejado | 58,19 % | 4,08 % | 4,08 % | 0,00 % |
| 24 | Llanura | Despejado | 59,71 % | 3,59 % | 3,59 % | 3,59 % |
| 26 | Llanura | Despejado | 56,32 % | 4,07 % | 4,07 % | 2,03 % |
| 30 | Llanura | Despejado | 51,79 % | 4,49 % | 4,49 % | 2,25 % |
| 50 | Llanura | Despejado | 34,95 % | 6,06 % | 6,06 % | 3,03 % |
| 24 | Picos rocosos | Despejado | 49,24 % | 3,70 % | 5,54 % | 11,09 % |
| 24 | Picos rocosos | Tormenta | 46,65 % | 3,50 % | 10,51 % | 10,51 % |

Mantendría el calendario actual. En los días 1 y 2 solo sale el Normal. El día 3 empieza el Acechador, el 4 el Emboscador, el 6 el Demoledor, el 8 el Flashbang, el 10 el Kamikaze, el 12 el Cazador, el 15 el Corruptor, el 18 el Fantasma, el 21 el Tempestad y el 24 Singularidad. Destacaría en el libro la ventaja de buscar al Tempestad en picos durante tormentas.

## Cobertura de las pruebas

- Cliente integrado con Improved Mobs y TenshiLib. Pasaron 44 comprobaciones de Singularidad, descubrimiento, trofeo, atracción, daño y tiempos.
- Servidor dedicado sin Improved Mobs. Pasaron 41 comprobaciones, incluidas las dos configuraciones. Se validaron 16.800 combinaciones de 4 perfiles, 100 días, 14 biomas y 3 climas. El reparto sumó 100 %, el Normal conservó al menos 15 % y se respetaron los desbloqueos.
- Se hicieron 6.984 mediciones de daño con el motor de explosiones, un jugador de prueba con vida ampliada y el poder de explosión publicado en el libro. Días 6, 24 y 50, variantes desbloqueadas, tres dificultades de Minecraft, cuatro perfiles y tres equipos (sin armadura, hierro y diamante). Las 5.616 lecturas a 3, 5 y 8 bloques coincidieron con el libro con un error inferior a 0,00004 corazones. Para el Demoledor del día 6 se midió además cada distancia entera entre 3 y 24. Ninguna otra variante cambió de daño.
- Son explosiones controladas a la misma altura. Quedan por evaluar la frecuencia real durante partidas compartidas, el combate con obstáculos, las protecciones encantadas y la economía de un servidor con jugadores. El ensayo del cráter y de la IA de todas las variantes queda fuera de esta comparación.

## Archivos de evidencia

En el ZIP, los CSV con sufijo damage contienen los valores actuales y los de sufijo trial contienen el ensayo. La columna difficulty indica los puntos de progresión del mod. La dificultad de Minecraft aparece en el nombre del archivo. La columna book queda vacía fuera de las distancias del libro. En chances.csv, 0 significa despejado, 1 lluvia y 2 tormenta. Las probabilidades se expresan de 0 a 1. Los registros de cliente solo comprueban la estimación a 3, 5 y 8 bloques. Se incluyen los programas de prueba como referencia para mundos desechables, ya que manipulan inventarios, configuración y progresión.
