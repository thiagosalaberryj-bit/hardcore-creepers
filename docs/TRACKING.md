# Seguimiento entre sesiones

Trabajar en `codex/oss-quality` desde `425200d`. Antes de retomar, leer [la auditoría](AUDIT.md), ejecutar `git status -sb` y `git log --oneline 425200d..HEAD`. Registrar aquí evidencia y tareas abiertas tras cada bloque. No subir ramas ni publicar nada sin autorización.

Mantener Java 21, Minecraft 1.21.1, NeoForge 21.1.265, MIT, perfiles, balance e identificadores. Hay material local de pruebas y mundos en build/ y run/. No ejecutar clean ni reutilizar esas partidas. Aislar los ensayos en directorios nuevos.

| Etapa | Estado y evidencia |
|---|---|
| 1. Auditoría | Hecha. Build inicial offline y generador wiki correctos. Ver AUDIT.md. |
| 2. CI | [Build](https://github.com/thiagosalaberryj-bit/hardcore-creepers/actions/runs/52861045112) y [Wiki](https://github.com/thiagosalaberryj-bit/hardcore-creepers/actions/runs/52861045084) pasaron en Linux en el primer push de `1f5332c`. El [clon local](TESTING.md#ensayo-de-contribución-desde-un-clon-local) reveló shaders CRLF al cambiar de rama en Windows, corregido en `8840b21`. Falta un PR real desde un fork. |
| 3. Calidad | Acotadas búsquedas de vecinos y olor, aislado el reloj legado y eliminada repetición en JavaExec. Sin cambios de radios ni tiempos. |
| 4. Pruebas | ProfileCheck, daño y gas en dedicado, [51 cargas de 17 mundos](TESTING.md#migración-y-multijugador-del-pr-2) y [seis reconexiones simultáneas](TESTING.md#reconexión-simultánea) con dos clientes locales, con y sin Improved Mobs. Revisión visual parcial. |
| 5. Rendimiento | [Matriz inicial](benchmarks/2026-12-30.csv) y [segunda serie en orden inverso](benchmarks/2026-12-30-repeat.csv) de 120 casos cada una. [Dos clientes](BENCHMARKS.md#dos-clientes-conectados-por-tcp) durante 5400 ticks y 2160 respuestas. Perfilado aparte con JFR. Falta réplica en otro equipo. |
| 6. Documentación | Portadas, guías de desarrollo, pruebas, compatibilidad, arquitectura, políticas y changelog actualizados. El badge de Build depende de la primera ejecución remota de main. |
| 7. Comunidad | Cuatro plantillas de issues, PR, Dependabot y propuestas de etiquetas e hitos en ROADMAP.md. [PR de la rama](https://github.com/thiagosalaberryj-bit/hardcore-creepers/pull/2). |
| 8. Versiones | Prepare release solo genera archivos. La vista previa de 3.0.0 funciona y preparar el tag repetido se rechaza. Ver RELEASING.md. |
| 9. Reutilización | Ver REUSE.md. Mantener los componentes internos mientras no haya un consumidor externo concreto. |
| 10. Verificación | En `fad2dc4` coincidieron los JAR de Windows, del push y del [Build del PR](https://github.com/thiagosalaberryj-bit/hardcore-creepers/actions/runs/52870848026). Pasaron Gradle, Python, actionlint y [Wiki](https://github.com/thiagosalaberryj-bit/hardcore-creepers/actions/runs/52870847981). [Informe comparativo](AUDIT.md#comparación-con-la-rama-de-trabajo). |

## Retomar desde el 30 de diciembre de 2026

El JAR de desarrollo conserva el nombre 3.0.0. No reemplazar la versión publicada. Comparar el SHA-256 local de `build/libs/SHA256SUMS.txt` con el artefacto de Build del mismo commit. Se guardaron datos brutos locales en `build/oss-evidence.zip`, fuera de Git. El CSV resumido sí está versionado.

1. Seguir la [guía local](DEVELOPMENT.md) y repetir los controles pertinentes tras cualquier cambio. La primera compilación del checkout exportado ejecutó 15 tareas. Los ensayos de integración requieren el EULA ya aceptado y, para mod-im, ambos JAR opcionales.
2. Crear partidas mínimas redistribuibles. Seguir el [protocolo de dos equipos](BENCHMARKS.md#réplica-en-dos-equipos-físicos). Revisar el [recorte del presagio de El colapso](TESTING.md#revisión-visual-local) a escala 2 y completar los casos visuales. Se conservaron fuera de Git `build/pr2-qa/results.json`, los datos de `build/pr2-network/evidence.zip` y las capturas de `build/pr2-network/scale/`.
3. Investigar las detonaciones, los campos de gas y la búsqueda de rutas con Improved Mobs. Repetir apariciones simultáneas y escalonadas con ventanas mayores, carga externa controlada y otra CPU.
4. Verificar la recepción privada de reportes y revisar la procedencia audiovisual con el mantenedor. Se autorizó subir `codex/oss-quality` y abrir el PR 2. La integración en `main`, las releases y las candidaturas requieren autorización aparte.
