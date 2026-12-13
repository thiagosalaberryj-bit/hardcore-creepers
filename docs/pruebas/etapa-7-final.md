# Etapa 7 · Balance, traducciones y rendimiento

13 de diciembre de 2026 · Hardcore Creepers 2.0.0 en desarrollo · Minecraft Java 1.21.1 · NeoForge 21.1.265 · Java 21

## Balance comprobado

- **Demoledor.** En el día 6, dificultad Normal de Minecraft, a la misma altura, sin cobertura y con hierro completo sin encantamientos, el daño a 8 bloques fue de 12,00 corazones en Vanilla, 25,81 en Avanzado y 186,78 en Hardcore. Solo cambió el multiplicador de Vanilla. A 9 bloques hizo 9,58 corazones en Vanilla y a 10 hizo 6,52.
- **Frecuencia.** En Avanzado, en llanuras despejadas, se verificó toda la curva de los días 1 a 100. Los días 1 y 2 dan 0 % de especiales. El 3 da 7 %, el 6 da 20 %, el 21 da 50 %, el 30 da 72 % y desde el 50 da 91 %. La tabla corresponde al sorteo previo a la comprobación de espacio, con los pesos por defecto y mínimo de normales del 9 %. El número de encuentros depende también de la generación de Minecraft.
- **Premios.** Los 43 cobros de prueba sumaron 458 niveles. Se respetó la fracción de barra y se rechazó cobrar dos veces. Los objetivos de 100, 250 y 500 bajas entregan 8, 10 y 15 niveles. No cambiaron los objetos ni los requisitos de cantidad. Con 1.000 bajas de normales, sin fabricación ni racha, se obtuvieron 74 niveles, cuatro lingotes de netherita, 112 de pólvora, 16 esmeraldas y el trofeo Normal.
- **Intocable.** Diez normales seguidos no desbloquearon el premio. Un especial posterior en la misma racha lo desbloqueó. También funcionó una racha con un especial en el cuarto lugar. Se comprobó que una muerte por creeper elimina el crédito del especial. Los jugadores que ya lo ganaron conservan el logro. Para los cobros globales se prepararon contadores en el servidor, sin jugar manualmente las 1.000 bajas.

## Pruebas en el juego

- Servidor dedicado sin Improved Mobs, 27 comprobaciones aprobadas. La matriz abarcó 16.800 contextos de selección de variante, con 4 perfiles, 14 biomas, 3 climas y 100 días. En 3.492 mediciones de daño se cubrieron Fácil, Normal y Difícil, días 6, 24 y 50, sin armadura, con hierro y con diamante. Las 2.808 comparaciones con la ficha a 3, 5 y 8 bloques tuvieron un error inferior a 0,00004 corazones. Se usaron explosiones controladas con la potencia de la ficha y un jugador con vida ampliada.
- Cliente integrado con Improved Mobs y TenshiLib, 47 comprobaciones aprobadas. Incluyen colocación del cuadro, reproducción en tocadiscos con señal de comparador 12 y pruebas de Singularidad.
- En una pasada adicional el contador de estrés seguía solo al ejemplar de la prueba individual. La repetición identificó los cinco ejemplares por UUID y verificó cinco impactos en el mismo tick, el 255.
- Se verificaron 721 claves por idioma en inglés y español, sus parámetros y los importes de los 43 premios. El JAR incluye la traducción argentina y seis copias regionales en español. Se comprobaron también el OGG mono de 164,5 segundos a 48 kHz, el lienzo animado de 24 fotogramas y los recursos del JAR. [Captura en Minecraft](../../assets/bestiario/foto-familia-juego.png) · [Animación](../../assets/bestiario/foto-familia-animada.gif) · [Disco](../../assets/musica/Punto-de-fuga-final.mp3)

## Rendimiento

Mediciones locales en mundos de prueba. Se midió el tiempo entre los eventos de inicio y fin de tick del servidor después del calentamiento. Se excluyeron la preparación masiva de las pruebas de daño y la creación de entidades. La primera produjo un aviso de retraso al ejecutar las mediciones en un solo tick.

| Servidor | Muestras | Media | Percentil 95 | Máximo | Más de 50 ms |
|---|---:|---:|---:|---:|---:|
| Control con espectador | 200 | 0,47 ms | 0,68 ms | 2,88 ms | 0 |
| 66 creepers activos con IA, 6 por variante | 200 | 1,25 ms | 1,78 ms | 2,43 ms | 0 |

Cliente a 1440 × 810 con todas las partículas. La primera serie compara pared, cuadro y una Singularidad. La segunda compara terreno libre y cinco detonaciones. El percentil 95 indica el tiempo por debajo del cual estuvo aproximadamente el 95 % de los fotogramas.

| Escena | Fotogramas | FPS medios | Percentil 95 |
|---|---:|---:|---:|
| Pared sin cuadro | 150 | 30,0 | 33,76 ms |
| Cuadro y disco en reproducción | 150 | 30,0 | 33,75 ms |
| Singularidad | 141 | 30,0 | 33,84 ms |
| Terreno libre | 98 | 30,0 | 33,74 ms |
| Cinco Singularidades | 128 | 30,0 | 33,96 ms |

El cliente se mantuvo alrededor de 30 FPS incluso en los controles, con un límite configurado de 60. Queda sin medir el margen a 60 FPS, el combate con muchos jugadores y el comportamiento en sesiones largas. Las pruebas no sustituyen una partida multijugador con dos clientes reales ni la migración completa de un servidor anterior.

JAR de desarrollo verificado con SHA-256 `23404ae504955a9ffcc426a27ed727c9154b2d5b505424613b36401f7e81d195`.
