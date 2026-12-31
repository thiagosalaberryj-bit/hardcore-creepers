# Hoja de ruta de mantenimiento

Estas propuestas se basan en [la auditoría](AUDIT.md). No representan issues, asignaciones, fechas ni versiones comprometidas.

## Hitos propuestos

| Hito | Criterio para cerrarlo |
|---|---|
| Verificación del repositorio | Probar Build y Wiki desde un fork sin secretos y comparar el SHA del artefacto de ese PR con una compilación local del mismo commit. Los reportes privados estaban desactivados el 31 de diciembre. El mantenedor debe habilitarlos o designar un canal alternativo. |
| Regresión de mundos | Extender los [mundos mínimos](TESTING.md#mundos-mínimos-de-migración) con perfiles sintéticos de cobro y repetir la [reconexión simultánea](TESTING.md#reconexión-simultánea) entre dos equipos físicos. |
| Interfaz de eventos | Ampliar la [prueba con Unicode y chat alto](TESTING.md#accesibilidad-y-chat-alto) con fuentes de terceros y una revisión perceptual del audio y los destellos. |
| Rendimiento comparable | Repetir la matriz en otro equipo con el mismo JAR. Contrastar las [rutas transitables](BENCHMARKS.md#rutas-transitables-con-dos-clientes) con jugadores móviles sin reposición de objetivo. |
| Próxima publicación autorizada | Completar las [confirmaciones de procedencia](RESOURCES.md), repetir compatibilidad y daño con Improved Mobs, validar notas y comprobar la ausencia de duplicados en cada destino. |

## Tareas aptas para empezar

Son candidatas a la etiqueta `good first issue` si el mantenedor decide abrirlas. Elegí una y comprobá que siga pendiente.

- **Comprobar cambios de configuración.** Extender las pruebas de afinidad con dos recargas consecutivas de TOML. Eliminar una regla explícita y comprobar que vuelve a aplicarse el peso nativo en el libro y en el sorteo.
- **Probar el gas con un techo bajo.** Añadir una subida de un bloque bajo un techo de una sola celda y repetir con dos celdas libres. Verificar el límite en ambas direcciones.
- **Verificar las traducciones regionales en la instalación.** Con el mismo JAR comparar una ficha y un aviso en es_mx y es_uy, documentar el procedimiento y cualquier texto que quede sin resolver. No duplicar manualmente los archivos generados.

La [comparación de la wiki y la JVM](TESTING.md#contraste-del-simulador-con-el-servidor) ya cubre las fórmulas fuera de eventos. Extenderla a fenómenos y separar BestiaryScreen por páginas requiere más casos de prueba. Un GameTest puede comprobar el estado de un jugador simulado, pero la reconexión por TCP requiere clientes reales. Para la pantalla primero hacen falta capturas reproducibles de fichas ocultas, parciales y completas en varios tamaños.

## Etiquetas sugeridas

| Etiquetas | Cuándo aplicarlas |
|---|---|
| `bug`, `enhancement`, `documentation` | Naturaleza del cambio solicitado. |
| `compatibility`, `performance`, `datapack`, `wiki` | Área y evidencia necesaria. |
| `needs reproduction`, `regression` | Falta un caso mínimo o se conoce una versión anterior funcional. |
| `good first issue`, `help wanted` | Trabajo delimitado con criterio de aceptación o ayuda especializada. |

Para proponer nuevas tareas seguí [CONTRIBUTING.md](../CONTRIBUTING.md). No marques un problema de seguridad en público.
