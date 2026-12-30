# Seguimiento entre sesiones

Trabajar en `codex/oss-quality` desde `425200d`. Antes de retomar, leer [la auditoría](AUDIT.md), ejecutar `git status -sb` y `git log --oneline 425200d..HEAD`. Registrar aquí evidencia y tareas abiertas tras cada bloque. No subir ramas ni publicar nada sin autorización.

Mantener Java 21, Minecraft 1.21.1, NeoForge 21.1.265, MIT, perfiles, balance e identificadores. Hay material local de pruebas y mundos en build/ y run/. No ejecutar clean ni reutilizar esas partidas. Aislar los ensayos en directorios nuevos.

| Etapa | Estado y evidencia |
|---|---|
| 1. Auditoría | Hecha. Build inicial offline y generador wiki correctos. Ver AUDIT.md. |
| 2. CI | Build y Wiki en push y PR. Ejecutar también tools/verify.py después de build. Falta observar GitHub Actions en un remoto autorizado. |
| 3. Calidad | Acotadas búsquedas de vecinos y olor, aislado el reloj legado y eliminada repetición en JavaExec. Sin cambios de radios ni tiempos. |
| 4. Pruebas | ProfileCheck pasó antes y después de las optimizaciones. Incluye ahora reloj legado y rastreo. Pendientes pruebas con jugadores reales. |
| 5. Rendimiento | Banco aislado y analizador en BENCHMARKS.md. Descartar el piloto con error de capas de mundo plano. Solo incluir corridas completas y válidas. |
| 6. Documentación | Portadas, guías de desarrollo, pruebas, compatibilidad, arquitectura, políticas y changelog actualizados. El badge de Build depende de la primera ejecución remota de main. |
| 7. Comunidad | Cuatro plantillas de issues, PR, Dependabot y propuestas de etiquetas e hitos en ROADMAP.md. Sin cambios en plataformas externas. |
| 8. Versiones | Prepare release solo genera archivos. La vista previa de 3.0.0 funciona y preparar el tag repetido se rechaza. Ver RELEASING.md. |
| 9. Reutilización | Ver REUSE.md. Mantener los componentes internos mientras no haya un consumidor externo concreto. |
| 10. Verificación | Pendiente |
