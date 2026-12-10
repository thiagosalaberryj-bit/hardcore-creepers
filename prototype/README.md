# Datos del mod y archivos históricos

## Datos incluidos en el JAR

`datapack/data/` contiene las funciones del proyecto. Gradle incorpora esos recursos al JAR junto con el código Java de `src/main/`.

## Integración histórica

`improvedmobs-base/` contiene la base personalizada que modificaba datos de Improved Mobs. `config/improvedmobs/` conserva la configuración histórica del laboratorio. Estas dos carpetas se usan como referencia para migraciones.

El proceso anterior reconstruía la dificultad con la fórmula `1 + min(difficulty * 0.5 / 250, 0.5)`. La [arquitectura actual](../docs/ARCHITECTURE.md) usa un reloj propio. La [auditoría](../docs/PROTOTYPE_AUDIT.md) describe la sonda histórica.
