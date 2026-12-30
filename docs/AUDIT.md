# Auditoría de Hardcore Creepers

## Punto de partida

Base local `425200d`, etiqueta de producto v3.0.0, rama main limpia. Conteo con `git ls-files` sobre esa base, revisión estática del árbol, rutas críticas y configuración, y ejecución local en Windows. El alcance no incluye auditar cada línea de NeoForge ni certificar licencias de terceros.

| Área | Evidencia inicial | Prioridad y acción |
|---|---|---|
| Distribución | 1092 archivos versionados. Wrapper 9.3.1 con SHA de distribución y bit ejecutable, ModDevGradle 2.0.150, NeoForge 21.1.265, Java 21. MIT tanto en raíz como en el JAR. Sin workflows. | Alta. Validar entradas y binario en cada PR, eliminar la posibilidad de preparar dos veces una versión publicada. |
| Verificación | 152 fuentes Java de producto, 7 de pruebas. El build local offline pasó con ocho tareas específicas. Las cuatro JavaExec ejecutan aserciones, incluido EventCalendarCheck desde CompatibilityCheck. La tarea test no tiene fuentes. | Alta. Conservar las comprobaciones de calendario, TOML/NBT, 2048 máscaras del diario, mechas, escudos, gas e iconos. Faltan pruebas del cálculo local completo de aparición, migración del marcador y rastreo en condiciones límite. |
| Recursos | 228 JSON, 2 mcmeta, 167 PNG, 48 OGG, shaders y TOML en src. Gradle comprueba subconjuntos con JsonSlurper, paridad de dos idiomas y genera seis alias regionales. | Alta. Fallar por claves repetidas, JSON inválido incluso fuera del bestiario, referencias rotas, metadatos inconsistentes y errores de empaquetado. |
| Funciones | 234 funciones hc4 y 71 hc5. El tick alternativo depende de #core. Cada cinco ticks se recorren habilidades por jugador y cada segundo se revisan entidades cercanas. | Alta. Comprobar destinos de funciones y tags. Conservar alias, macros y fallback. El análisis estático no interpreta Brigadier. |
| Arquitectura | BestiaryScreen (1239 líneas), StormSky (770), CreeperMixin (549), EventCalendarCheck (1086). Core registra eventos, coordina el reloj y publica perfiles solo al cambiar. | Media. Separar cálculos puros de estado del servidor. No dividir renderizado ni inyecciones sin pruebas de cliente. Cuatro tareas JavaExec repiten configuración. |
| Rendimiento | ScentTargetGoal consulta el estado de presa antes de excluir jugadores sin olor y repite distancias. Cada nube construye una grilla y una cola de prioridad. CorruptorGas recorre jugadores y filtra criaturas en el volumen del campo. | Media. Filtrar antes de consultar eventos, evitar cálculos repetidos y medir por escenario. No recortar radios, cadencias ni entidades. Evitar cachés de terreno compartidas entre explosiones. |
| Duplicados | Los blobs idénticos incluyen estados de trofeo por ID, dos alias de sonido del laboratorio y metadatos de animación. Los valores de la wiki provienen en parte de expresiones regulares sobre fuentes y en parte de fórmulas JS. | Media. Mantener recursos con nombre contractual. Vigilar divergencia Java, funciones y wiki. Ningún alias se considera obsoleto solo por no tener llamadas internas. |
| Wiki | 60 archivos, generador Node sin paquetes, 38 rutas previstas. La generación local pasó. smoke y routes requieren Playwright, ausente en una instalación limpia. | Alta. Fijar dependencia solo para desarrollo y probar navegador y rutas en un trabajo independiente. Proteger los enlaces de las guías. |
| Procedencia | MIT del proyecto, Jersey 10 con OFL incluida. La wiki identifica sprites de Minecraft. Hay 69 archivos en assets y 18 scripts de diseño fuera del build normal. No hay inventario que acredite permisos de cada pista, imagen y video. | Alta antes de redistribuir recursos por separado. Registrar origen y permisos con el autor. No atribuir MIT a Minecraft, a sus dependencias o a recursos ajenos. |
| Comunidad | Dos plantillas de issues, plantilla de PR, guía de contribución, changelog bilingüe y nueve guías. Faltan políticas de seguridad y conducta, protocolo de rendimiento y plan de compatibilidad. | Media. Añadir canales, pasos reproducibles y tareas acotadas sin crear actividad externa. |

## Evidencia para mantenedores

El [programa](https://developers.openai.com/community/codex-for-oss) y sus [condiciones](https://learn.chatgpt.com/docs/codex-for-oss-terms) consideran el papel del mantenedor, el uso, la importancia en el ecosistema y el mantenimiento real. No hay garantía de selección. Para una eventual solicitud, enlazar versiones, pruebas reproducibles y usos externos demostrables, indicar quién mantiene el proyecto y describir un flujo concreto de revisión de cambios. No inferir usuarios activos de las descargas ni presentar planes como adopción.

El seguimiento de implementación y las limitaciones de la comprobación final se mantienen en [TRACKING.md](TRACKING.md).
