# Seguimiento entre sesiones

Trabajar en `codex/oss-quality` desde `425200d`. Antes de retomar, leer [la auditoría](AUDIT.md), ejecutar `git status -sb` y `git log --oneline 425200d..HEAD`. Registrar aquí evidencia y tareas abiertas tras cada bloque. No subir ramas ni publicar nada sin autorización.

Mantener Java 21, Minecraft 1.21.1, NeoForge 21.1.265, MIT, perfiles, balance e identificadores. Hay material local de pruebas y mundos en build/ y run/. No ejecutar clean ni reutilizar esas partidas. Aislar los ensayos en directorios nuevos.

| Etapa | Estado y evidencia |
|---|---|
| 1. Auditoría | Hecha. Build inicial offline y generador wiki correctos. Ver AUDIT.md. |
| 2. CI | Build y Wiki en push y PR. Ejecutar también tools/verify.py después de build. Falta observar GitHub Actions en un remoto autorizado. |
| 3. Calidad | Pendiente, empezar con pruebas de caracterización |
| 4. Pruebas | Pendiente |
| 5. Rendimiento | Pendiente, conservar datos reales y control sin mod |
| 6. Documentación | Pendiente |
| 7. Comunidad | Pendiente |
| 8. Versiones | Pendiente, solo preparación |
| 9. Reutilización | Pendiente |
| 10. Verificación | Pendiente |
