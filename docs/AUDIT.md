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

## Comparación con la rama de trabajo

| Antes | Después | Límite de la evidencia |
|---|---|---|
| Build local con ocho controles específicos. | Se conservan los ocho. Build y Wiki se ejecutan en cada push y PR. Las acciones se fijaron a commits y usan lectura de contenido. | Workflows validados localmente con actionlint 1.7.12. Falta ejecución en runners de GitHub. |
| Pruebas parciales del catálogo, reloj, calendario y gas. | ProfileCheck añade 7200 distribuciones, once perfiles de variante, cambios de TOML y pruebas de límites. El servidor instrumentado prueba el producto empaquetado. | Sin prueba completa de migración de una partida histórica, ni de dos clientes conectados. |
| Validaciones por subconjuntos de recursos. | El verificador recorre las 305 funciones y 236 JSON y mcmeta del JAR, incluidas seis traducciones regionales generadas. Compara clases, bytecode, TOML, licencia, logo y referencias. | Una firma de imagen o de sonido válida no garantiza calidad perceptual. La validación estática complementa la carga del servidor. |
| Cuatro tareas Java con configuración repetida. Búsquedas que reunían todos los vecinos válidos o repetían consultas de distancia. | Un registro común de tareas, primer vecino, filtro de olor y migración de reloj aislada. | No se midió la revisión anterior de Hardcore Creepers. El control sin mod no permite atribuir una mejora porcentual a estos cambios. |
| Mediciones manuales y material local fuera de Git. | Banco reproducible, [metodología y resultados](BENCHMARKS.md), medición de picos, CSV y control equivalente. | Una corrida por combinación no alcanza para establecer un presupuesto de rendimiento. |
| Plantillas básicas y guías con referencias rotas a la compilación. | Cuatro plantillas, políticas, desarrollo en dos sistemas, enlaces locales ampliados y roadmap con tareas concretas. | Confirmar la disponibilidad de informes privados y la procedencia de recursos históricos con el mantenedor. |
| Publicación manual. | Preparación sin escrituras externas, comprobación de tags y releases visibles, notas en ambos idiomas, metadatos de destino y SHA-256. | Los proyectos e IDs de plataformas externas deben verificarse antes de publicar. No se probó ni se incluye una subida. |

### Controles específicos y pendientes

El Wrapper local coincide con la [suma oficial del JAR de Gradle 9.3.1](https://services.gradle.org/distributions/gradle-9.3.1-wrapper.jar.sha256). No cambiaron las versiones de juego, el TOML, los recursos de producción, la MIT ni los identificadores. La dependencia de navegador se limita a `wiki/tests`. Una compilación con `-Xlint:deprecation` mostró 69 avisos de Java, incluidos 36 de `hasChunkAt(BlockPos)` y 13 de `getEnchantments()`. Antes de reemplazarlos hay que probar que no se carguen chunks adicionales ni cambie la lectura de encantamientos de otros mods.

La comparación de un build incremental con una exportación de Git detectó nueve entradas de directorios vacíos ausentes en Git. Tras excluirlas, ambas compilaciones Windows produjeron el mismo SHA-256. Se verificaron los 1041 archivos internos contra el JAR utilizado en la matriz. Todos eran idénticos. Se repitieron las dos pruebas de servidor de daño y gas con el empaquetado final. Los cuatro CSV de daño, antes y después del ajuste y con y sin Improved Mobs, coincidieron.

En la primera revisión de enlaces públicos de las guías se consultaron 82 destinos únicos sin fragmento. Respondieron 70 con estado 200. Las dos direcciones nuevas de Build dependen de publicar el workflow en main. CurseForge devolvió 403 a las diez solicitudes HEAD. Se pudo consultar la [ficha pública](https://www.curseforge.com/minecraft/mc-mods/hardcore-creepers), el [catálogo](https://www.curseforge.com/minecraft/mc-mods/hardcore-creepers/files/all) y las páginas individuales de 1.0.0, 1.3.0 y 2.0.2. Queda por confirmar cada enlace directo de 1.1.0, 1.2.0, 1.4.0, 1.5.0, 2.0.0 y 2.0.1. Un estado HTTP correcto no garantiza que el visitante tenga permisos sobre el destino.

El riesgo principal sigue concentrado en las conexiones entre Java, las funciones y el estado persistido, además de la parte gráfica y las fórmulas duplicadas en la wiki. Una contribución pequeña con caso de regresión reproducible es preferible a extraer una biblioteca sin consumidores conocidos. Las [prioridades siguientes](ROADMAP.md) recogen estos límites.
