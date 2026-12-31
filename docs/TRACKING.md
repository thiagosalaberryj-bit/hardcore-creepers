# Seguimiento entre sesiones

Trabajar en `codex/oss-quality` desde `425200d`. Antes de retomar, leer [la auditoría](AUDIT.md), ejecutar `git status -sb` y `git log --oneline 425200d..HEAD`. Registrar aquí evidencia y tareas abiertas tras cada bloque. No subir ramas ni publicar nada sin autorización.

Mantener Java 21, Minecraft 1.21.1, NeoForge 21.1.265, MIT, perfiles, balance e identificadores. Hay material local de pruebas y mundos en build/ y run/. No ejecutar clean ni reutilizar esas partidas. Aislar los ensayos en directorios nuevos.

| Etapa | Estado y evidencia |
|---|---|
| 1. Auditoría | Hecha. Build inicial offline y generador wiki correctos. Ver AUDIT.md. |
| 2. CI | [Build](https://github.com/thiagosalaberryj-bit/hardcore-creepers/actions/runs/52861045112) y [Wiki](https://github.com/thiagosalaberryj-bit/hardcore-creepers/actions/runs/52861045084) pasaron en Linux en el primer push de `1f5332c`. La comparación con Windows motivó el control de finales de línea en Build. Falta un PR desde un fork. |
| 3. Calidad | Acotadas búsquedas de vecinos y olor, aislado el reloj legado y eliminada repetición en JavaExec. Sin cambios de radios ni tiempos. |
| 4. Pruebas | ProfileCheck pasó antes y después de las optimizaciones. Incluye reloj legado y rastreo. Verificados daño y gas en dedicado con y sin Improved Mobs. Pendientes jugadores reales y mundos históricos. |
| 5. Rendimiento | Completadas cuatro configuraciones de 30 casos y 40 ticks medidos por caso. Ver [CSV](benchmarks/2026-12-30.csv) y [metodología](BENCHMARKS.md). Falta repetición independiente. |
| 6. Documentación | Portadas, guías de desarrollo, pruebas, compatibilidad, arquitectura, políticas y changelog actualizados. El badge de Build depende de la primera ejecución remota de main. |
| 7. Comunidad | Cuatro plantillas de issues, PR, Dependabot y propuestas de etiquetas e hitos en ROADMAP.md. Sin cambios en plataformas externas. |
| 8. Versiones | Prepare release solo genera archivos. La vista previa de 3.0.0 funciona y preparar el tag repetido se rechaza. Ver RELEASING.md. |
| 9. Reutilización | Ver REUSE.md. Mantener los componentes internos mientras no haya un consumidor externo concreto. |
| 10. Verificación | Build local y exportación de Git en Windows con SHA idéntico, verificaciones Gradle, Python, actionlint, wiki y pruebas dedicadas. [Informe comparativo](AUDIT.md#comparación-con-la-rama-de-trabajo). |

## Retomar desde el 30 de diciembre de 2026

El JAR de desarrollo conserva el nombre 3.0.0. No reemplazar la versión publicada. Comparar el SHA-256 local de `build/libs/SHA256SUMS.txt` con el artefacto de Build del mismo commit. Se guardaron datos brutos locales en `build/oss-evidence.zip`, fuera de Git. El CSV resumido sí está versionado.

1. Seguir la [guía local](DEVELOPMENT.md) y repetir los controles pertinentes tras cualquier cambio. La primera compilación del checkout exportado ejecutó 15 tareas. Los ensayos de integración requieren el EULA ya aceptado y, para mod-im, ambos JAR opcionales.
2. Priorizar una copia de un mundo 2.1.0 y otra anterior al calendario. Guardar y reabrir dos veces. Revisar premios, trofeos, dificultad y cobros en inventario lleno con dos clientes reales.
3. Investigar los picos de detonaciones y construcción de campos de gas. Repetir pares con orden alternado y ventanas mayores antes de optimizar. Documentar la carga externa y considerar otra CPU.
4. Verificar la recepción privada de reportes y revisar la procedencia audiovisual con el mantenedor. La autorización de subida se limitó a `codex/oss-quality`. No se modificó `main` ni se crearon PR, releases o candidaturas.
