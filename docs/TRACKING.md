# Seguimiento entre sesiones

Trabajar en `codex/oss-quality` desde `425200d`. Antes de retomar, leer [la auditoría](AUDIT.md), ejecutar `git status -sb` y `git log --oneline 425200d..HEAD`. Registrar aquí evidencia y tareas abiertas tras cada bloque. No subir ramas ni publicar nada sin autorización.

Mantener Java 21, Minecraft 1.21.1, NeoForge 21.1.265, MIT, perfiles, balance e identificadores. Hay material local de pruebas y mundos en build/ y run/. No ejecutar clean ni reutilizar esas partidas. Aislar los ensayos en directorios nuevos.

| Etapa | Estado y evidencia |
|---|---|
| 1. Auditoría | Hecha. Build inicial offline y generador wiki correctos. Ver AUDIT.md. |
| 2. CI | [Build](https://github.com/thiagosalaberryj-bit/hardcore-creepers/actions/runs/52861045112) y [Wiki](https://github.com/thiagosalaberryj-bit/hardcore-creepers/actions/runs/52861045084) pasaron en Linux en el primer push de `1f5332c`. El [clon local](TESTING.md#ensayo-de-contribución-desde-un-clon-local) reveló shaders CRLF al cambiar de rama en Windows, corregido en `8840b21`. Falta un PR real desde un fork. |
| 3. Calidad | Acotadas búsquedas de vecinos y olor, aislado el reloj legado y eliminada repetición en JavaExec. Sin cambios de radios ni tiempos. Se sustituyeron 19 usos obsoletos, quedan 50 avisos [evaluados en la auditoría](AUDIT.md#controles-específicos-y-pendientes). |
| 4. Pruebas | ProfileCheck, daño y gas en dedicado, [51 cargas de 17 mundos](TESTING.md#migración-y-multijugador-del-pr-2) y [seis reconexiones simultáneas](TESTING.md#reconexión-simultánea) con dos clientes locales, con y sin Improved Mobs. Se corrigieron [los avisos de eventos](TESTING.md#revisión-visual-local) y se verificó el reloj de los [cinco encuentros regionales](TESTING.md#cinco-encuentros-regionales). EventTitleCheck cubre los textos y la geometría. |
| 5. Rendimiento | [Matriz inicial](benchmarks/2026-12-30.csv) y [segunda serie en orden inverso](benchmarks/2026-12-30-repeat.csv) de 120 casos cada una. [Dos clientes](BENCHMARKS.md#dos-clientes-conectados-por-tcp) durante 5400 ticks y 2160 respuestas. Perfilado aparte con JFR. [Tres sesiones adicionales con Improved Mobs](benchmarks/2026-12-30-pairs.csv), 3600 ticks y 1440 respuestas con el JAR de `72962df`. |
| 6. Documentación | Portadas, guías de desarrollo, pruebas, compatibilidad, arquitectura, políticas y changelog actualizados. El badge de Build depende de la primera ejecución remota de main. |
| 7. Comunidad | Cuatro plantillas de issues, PR, Dependabot y propuestas de etiquetas e hitos en ROADMAP.md. [PR de la rama](https://github.com/thiagosalaberryj-bit/hardcore-creepers/pull/2). |
| 8. Versiones | Prepare release solo genera archivos. La vista previa de 3.0.0 funciona y preparar el tag repetido se rechaza. Ver RELEASING.md. |
| 9. Reutilización | Ver REUSE.md. Mantener los componentes internos mientras no haya un consumidor externo concreto. |
| 10. Verificación | En `fad2dc4` coincidieron los JAR de Windows, del push y del [Build del PR](https://github.com/thiagosalaberryj-bit/hardcore-creepers/actions/runs/52870848026). Pasaron Gradle, Python, actionlint y [Wiki](https://github.com/thiagosalaberryj-bit/hardcore-creepers/actions/runs/52870847981). [Informe comparativo](AUDIT.md#comparación-con-la-rama-de-trabajo). |

## Última ronda local del PR 2

- **Regresiones y migración.** Se comprobaron la recarga del aviso, la cancelación sin pago, los biomas externos y los límites verticales de gas. Se generaron [tres mundos sintéticos](TESTING.md#mundos-mínimos-de-migración) y se verificaron dos arranques por mundo con el JAR de `49ca50e`. El ZIP local está en `build/pr2-network/migrate-b/mundos-minimos.zip`.
- **Rendimiento.** Con ese mismo JAR se midieron [rutas transitables](BENCHMARKS.md#rutas-transitables-con-dos-clientes) con dos clientes locales, 7200 ticks y 2880 respuestas. Los datos y la sonda están en `build/pr2-network/routes.zip`. Se añadieron [30 ventanas de perfilado JFR](BENCHMARKS.md#perfilado-por-escenario) con el binario posterior. Las muestras de gas son escasas.
- **Interfaz.** La [prueba con altura de chat personalizada](TESTING.md#accesibilidad-y-chat-alto) permitió comparar posiciones. En 3.0.1 los cinco contadores usan la barra de acción nativa, centrada sobre la barra de acceso rápido.
- **Mantenimiento.** Se contrastaron 6156 conjuntos de atributos y 4800 distribuciones de aparición entre Java y la wiki. Se revisaron las seis fichas históricas restantes de CurseForge y la [procedencia de 308 recursos](RESOURCES.md). El inventario por archivo se guardó en `build/pr2-network/recursos.csv`.
- **Verificación.** Con el JAR de desarrollo `205d7f2f8bf5ef18294c88c76a2d93bf36a70880f6305f40a0a04a24ec7c3fdf` (SHA-256) se repitieron las pruebas en servidor dedicado de gas y daño con y sin Improved Mobs. Para los resultados remotos de la revisión vigente consultar los [checks del PR 2](https://github.com/thiagosalaberryj-bit/hardcore-creepers/pull/2/checks).

## Retomar desde el 31 de diciembre de 2026

El JAR de desarrollo utilizado en las pruebas previas a 3.0.1 llevaba el nombre 3.0.0. Conservar los hashes históricos. Comparar el SHA-256 local de `build/libs/SHA256SUMS.txt` con el artefacto de Build del mismo commit. Se guardaron datos brutos locales en `build/oss-evidence.zip`, fuera de Git. El CSV resumido sí está versionado.

1. Seguir la [guía local](DEVELOPMENT.md) y repetir los controles pertinentes tras cualquier cambio. La primera compilación del checkout exportado ejecutó 15 tareas. Los ensayos de integración requieren el EULA ya aceptado y, para mod-im, ambos JAR opcionales.
2. **Recursos externos.** Faltan dos equipos físicos y una conexión por Internet para comprobar reconexiones, latencia y FPS fuera del mismo equipo. Seguir el [protocolo de dos equipos](BENCHMARKS.md#réplica-en-dos-equipos-físicos). Repetir las matrices y las rutas en otra CPU. Hacer una revisión perceptual de sonido y destellos y probar fuentes de terceros.
3. **Evidencia local.** Se guardan fuera de Git los resultados de migración en `build/pr2-qa/results.json` y las series iniciales, capturas regionales y pruebas de accesibilidad en `build/pr2-network/` (`evidence.zip`, `regionales.zip` y `accesibilidad.zip`). No publicar partidas, perfiles, registros o grabaciones sin revisar datos personales.
4. **Decisiones del mantenedor.** Se activaron los [reportes privados](../SECURITY.md) y se verificó la respuesta de GitHub. El mantenedor confirmó el origen de los recursos propios y autorizó integrar el PR 2 tras pasar los controles y publicar la actualización de mantenimiento 3.0.1.
5. Para una [contribución externa](../CONTRIBUTING.md#enviar-un-pull-request), usar la rama que se quiera probar como base. Verificar [los checks y el artefacto de ese aporte](TESTING.md#ensayo-de-contribución-desde-un-clon-local). Un fork vacío o un clon local no ejercitan los permisos de un PR externo.
