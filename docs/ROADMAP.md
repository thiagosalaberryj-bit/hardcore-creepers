# Hoja de ruta de mantenimiento

Estas propuestas se basan en [la auditoría](AUDIT.md). No representan issues, asignaciones, fechas ni versiones comprometidas.

## Hitos propuestos

| Hito | Criterio para cerrarlo |
|---|---|
| Verificación del repositorio | Probar Build y Wiki desde un fork sin secretos y comparar el SHA del artefacto de ese PR con una compilación local del mismo commit. Confirmar un canal privado para seguridad y moderación. |
| Regresión de mundos | Crear partidas mínimas sin datos personales para reproducir [las migraciones y los cobros](TESTING.md#migración-y-multijugador-del-pr-2). Cubrir la interrupción del calendario y repetir la [reconexión simultánea](TESTING.md#reconexión-simultánea) entre dos equipos físicos. |
| Interfaz de eventos | Corregir el [aviso recortado de El colapso](TESTING.md#revisión-visual-local) sin ocultar el reloj ni las instrucciones de seguridad. Verificar español e inglés a 820 × 480 con escalas 1 y 2 y en pantalla amplia. |
| Rendimiento comparable | Repetir la matriz en otro equipo con el mismo JAR. Comparar los [picos con Improved Mobs](BENCHMARKS.md#resultados-locales-del-30-de-diciembre) con apariciones escalonadas, objetivos accesibles y jugadores en regiones distintas. |
| Próxima publicación autorizada | Completar procedencia audiovisual, repetir compatibilidad y daño con Improved Mobs, validar notas y comprobar la ausencia de duplicados en cada destino. |

## Tareas aptas para empezar

Son candidatas a la etiqueta `good first issue` si el mantenedor decide abrirlas. Elegí una y comprobá que siga pendiente.

- **Extender pruebas de afinidad.** En SpawnWeights cubrir un bioma de un namespace externo y una regla explícita de peso cero que anule una afinidad nativa. Verificar que el libro y la distribución dejen de favorecerlo.
- **Cubrir el último escalón del gas.** En ProfileCheck construir dos terrenos sintéticos con una caída de tres y otra de cuatro bloques. Afirmar dónde se detiene la grilla y que cambiar el origen no atraviese el techo.
- **Verificar las traducciones regionales en la instalación.** Con el mismo JAR comparar una ficha y un aviso en es_mx y es_uy, documentar el procedimiento y cualquier texto que quede sin resolver. No duplicar manualmente los archivos generados.

La comparación automatizada de fórmulas entre wiki y JVM, una prueba GameTest de reconexión si el entorno lo permite y la separación de BestiaryScreen por páginas necesitan coordinación previa. Para la pantalla primero hacen falta capturas reproducibles de fichas ocultas, parciales y completas en varios tamaños.

## Etiquetas sugeridas

| Etiquetas | Cuándo aplicarlas |
|---|---|
| `bug`, `enhancement`, `documentation` | Naturaleza del cambio solicitado. |
| `compatibility`, `performance`, `datapack`, `wiki` | Área y evidencia necesaria. |
| `needs reproduction`, `regression` | Falta un caso mínimo o se conoce una versión anterior funcional. |
| `good first issue`, `help wanted` | Trabajo delimitado con criterio de aceptación o ayuda especializada. |

Para proponer nuevas tareas seguí [CONTRIBUTING.md](../CONTRIBUTING.md). No marques un problema de seguridad en público.
