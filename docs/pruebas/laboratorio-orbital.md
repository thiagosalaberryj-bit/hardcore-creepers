# Laboratorio orbital

Ejecutá `.\laboratorio.ps1` desde la raíz. Crea un mundo aparte en `build/blast-lab`. Para volver a jugar los eventos completos usá `.\jugar-colapso.ps1`.

Si mantenés abierta otra compilación, `.\laboratorio.ps1 -Comparar` inicia la actual en `build/blast-comparison` para que las dos ventanas no compartan mundos, registros ni opciones.

## Cómo comparar dos equipos

1. Con **J** elegí el perfil, el día, la explosión, la armadura, el escudo y una distancia de 1 a 50 bloques. Podés cambiar entre las once variantes fuera de evento y las combinaciones de los ocho eventos. Las piezas antiexplosiones se agregan en orden de pantalón, pechera, casco y botas.
2. Pulsá **Preparar**. Para medir el bloqueo, mirá hacia la diana y mantené clic derecho hasta que el escudo esté levantado. Usá **K** para detonar. También podés elegir la cuenta atrás de tres segundos.
3. Leé el daño en corazones en el chat. La distancia se mide al explotar. Si caminaste, puede diferir de la marca seleccionada. La penetración indica la fracción que atraviesa un bloqueo frontal antes de la armadura.
4. Usá **R** para recuperar el equipo y la vida y volver a la marca. Si el impacto es letal reaparecés en esa marca con 30 corazones. Tras reaparecer esperá tres segundos para que termine la protección inicial.

El laboratorio usa dificultad Difícil, netherita e Irrompibilidad III. Permite elegir Vanilla, Avanzado o Hardcore y los días 50, 75, 100, 125 y 150. La explosión directa usa la variante del mod y sus modificadores. El suelo queda intacto. Se excluyen el remolino, los rayos, la electricidad residual y las apariciones adicionales. La referencia de vida perdida está limitada a la vida disponible. El daño calculado puede superar ese límite.

En los tres perfiles, cada nivel de Protección contra explosiones cuenta como un nivel de Protección general frente a las explosiones directas de las 11 variantes y reduce un 4 % adicional del daño restante. Se suman hasta cuatro niveles por pieza. Con el resto en Protección IV, cambiar una, dos, tres o cuatro piezas a antiexplosiones IV reduce el daño un 16, 32, 48 o 64 %. Esta regla también se aplica dentro de los eventos. El escudo conserva su bloqueo frontal previo a la armadura.

El panel abre con **Singularidad cargado · El Colapso** a un bloque, Hardcore, día 50, cuatro piezas antiexplosiones IV y Baluarte V. Para comparar los escudos, mantené la misma distancia y armadura en cada detonación.

| Penetración frontal antes de la armadura | Escudo común | Baluarte V |
|---|---:|---:|
| Acechador | 50 % | 25 % |
| Demoledor | 90 % | 65 % |

Vanilla, Avanzado y Hardcore interpretan los antiguos valores de bloqueo de 65 para Acechador y 5 para Demoledor como los nuevos valores de 50 y 10. El perfil Personalizado conserva los valores explícitos del archivo.

## Control automático

`.\laboratorio.ps1 -Check` usa otro mundo en `build/blast-check`. Verifica los pozos, el bloqueo, la armadura, el alcance, los ocho encuentros y una muerte con reaparición. Algunas mediciones automáticas aumentan la vida para registrar golpes letales. El control de supervivencia del Singularidad cargado con cuatro piezas antiexplosiones y Baluarte V usa 30 corazones a un bloque los días 50 y 150. Buscá `BLAST PASS` al final.

Al detonar, el laboratorio comprueba que el calendario, el perfil y los puntos de dificultad coincidan con la selección.
