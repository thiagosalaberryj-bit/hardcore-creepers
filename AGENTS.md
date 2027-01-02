# Instrucciones para trabajar en Hardcore Creepers

## Herramientas de prueba

- Antes de implementar pruebas de juego o de color, leé [Testing Tools](docs/TESTING.md#testing-tools) y revisá el código existente. Ampliá esas herramientas. No crees otro selector, otro laboratorio, otro simulador ni otro instalador que haga lo mismo.
- Usá `src/testingTools/` para las herramientas de Minecraft. El panel J, la repetición K, los perfiles de prueba, los kits, el día, el daño y la IA se mantienen ahí. El atajo configurable O es público desde la 3.2.0. Reutilizá `ConfigMenu` y `EventSettingsScreen` en ambas ediciones. Para capturas usá `tools/monitor.html`. Las pruebas automatizadas de la edición privada van en `src/testingToolsCheck/`.
- Si el checkout actual todavía no contiene estas herramientas, buscá primero `dev/testing-tools` y `main` en el historial y los worktrees. Reutilizá la implementación existente.
- En el equipo del mantenedor, usá siempre el perfil existente de CurseForge **Hardcore - Biomas y eventos** para las pruebas interactivas. No abras otra instancia de Minecraft ni crees un modpack alternativo. Con el juego cerrado, usá `tools/probar-eventos.bat` para actualizar la edición privada.
- Conservá la separación de `src/main/` y `src/testingTools/`. No agregues el laboratorio al JAR público, tampoco detrás de un interruptor de configuración. Comprobá ambos paquetes con `./gradlew build biomasLocal`, `python tools/verify.py` y `python tools/check_biomas.py`.
- Nunca distribuyas el JAR de `build/biomas-local/`. Para preparar un lanzamiento seguí [RELEASING.md](docs/RELEASING.md).
