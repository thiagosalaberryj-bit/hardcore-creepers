# Compatibilidad y migraciones

| Componente | Contrato | Comprobación |
|---|---|---|
| Minecraft Java | 1.21.1 exacto | Rango cerrado en el TOML y carga de datapack en servidor. |
| NeoForge | Desde 21.1.265 hasta antes de 21.2 | Compilación y ensayos de referencia con 21.1.265. Otras revisiones del rango requieren prueba propia. |
| Java | JDK 21 para desarrollar y Java 21 para jugar | Toolchain, nivel de mixin y bytecode 65. |
| Hardcore Creepers | Misma versión en ambos lados | Comparar SHA-256 y probar conexión, libro, configuración y avisos. |
| Improved Mobs | Opcional, 1.21.1-1.16.1-neoforge | Con TenshiLib 1.21.1-2.4.0-neoforge para el ensayo. Repetir sin ambos. |
| AmbientSounds | Opcional, 6.4.1 con CreativeCore 2.13.59 | Comparar el ambiente de bioma con la música del evento activa y en cero. |
| Sound Physics Remastered | Opcional, 1.5.5 | Probar por separado y junto con AmbientSounds según la [guía de audio](TESTING.md#ambientsounds-y-música-de-eventos). |
| Otras plataformas | No verificadas | No se ofrece build específico para Fabric, Forge ni otras versiones del juego. |

## Daño y convivencia con otros mods

`ExplosionDamageMixin` adapta el daño de la explosión existente. `Core.managedExplosion` reconoce la fuente explosiva y las dos etiquetas obligatorias. El mixin opcional `ImprovedMobsDamageMixin` corta solo el multiplicador adicional de esa ruta. `Core.damage` aplica el valor de `hc5.base`. Mantener el nombre del método de integración y revisar la firma antes de cambiar de versión. Al faltar Improved Mobs, Mixin puede advertir que no encuentra la clase opcional EventCalls. Una excepción de inyección o un servidor que no termina de cargar requiere investigación.

En copias equivalentes medí pérdida de PV con y sin los dos JAR opcionales. Fijá día, perfil, variante, distancia, armadura y dificultad. Compará también una explosión ajena al mod y conservá el registro del ensayo. Una carga exitosa no prueba la equivalencia del daño.

## Partidas existentes

1. Cerrá el servidor y guardá una copia completa de partida y configuración. Registrá avance, perfil, inventario, logros cobrados, trofeos, calendario y participantes. Retirá de la copia el antiguo datapack independiente cuando corresponda.
2. Conservá `hc5core`, namespaces `hc4` y `hc5`, objetivos, etiquetas, orden de variantes, ID de logros y el hueco 51. Los relojes antiguos se convierten al iniciar el calendario. No borres `#daily_calendar`, `#progress_from_zero` ni `#progress_ticks`. Se conserva el mayor avance aplicable entre el reloj migrado y el tiempo del mundo.
3. Abrí la copia, consultá `/function hc5:diagnostico`, inspeccioná el diario y repetí tras guardar y reiniciar dos veces. Comprobá que el perfil siga elegido, los cobros no se dupliquen, los avisos desactivados se respeten y los datos de jugadores distintos permanezcan separados.
4. Si falla, cerrá la instancia, conservá evidencia depurada y restaurá juntos binarios y copia original. Evitá abrir el mundo ya migrado con una versión anterior.

La [especificación de migraciones](DESIGN_SPEC.md#migración-desde-versiones-anteriores) amplía los identificadores históricos. Para distinguir simulaciones de pruebas en mundo real consultá [TESTING.md](TESTING.md).
