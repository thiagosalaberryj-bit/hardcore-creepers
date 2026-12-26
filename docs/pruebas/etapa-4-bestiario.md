# Etapa 4 · Bestiario, economía y compatibilidad

Revisión del 26 de diciembre de 2026 en Minecraft 1.21.1 y NeoForge 21.1.265. Se usaron mundos aislados en `build/`, sin Improved Mobs.

## Regla de las victorias

Cada victoria válida suma una aplicación gratuita de nivel I del poder de ese evento. Esto incluye Horizonte. Podés guardarlas para usarlas después. La primera victoria habilita el premio de niveles y lapislázuli que comparten la ficha y Logros. Las siguientes victorias mantienen el estado de ese pago. Se conservaron los costes de las piezas adicionales y de las mejoras, la dificultad y las aplicaciones ya gastadas. No se recalcularon créditos a partir de registros viejos que pueden incluir encuentros sin combate.

## Pruebas repetibles

Desde la raíz en PowerShell, ejecutar de a una.

```powershell
.\gradlew.bat --offline -I src/phaseThreeTest/client.gradle -PeconomyCheck runClient
.\gradlew.bat --offline -I src/phaseThreeTest/client.gradle -PbookSmoke runClient
.\gradlew.bat --offline -I src/phaseThreeTest/client.gradle -PbookSmoke -PbookEnglish runClient
.\gradlew.bat --offline build
```

El cliente termina solo. Cada corrida comienza con un resultado incompleto para detectar cierres prematuros. Las capturas quedan en `build/phase-three-client/screenshots` y `build/phase-three-english/screenshots`. La galería contiene datos preparados para mostrar las nueve ilustraciones. Luna y Colapso siguen en vista previa.

### Economía · 130 comprobaciones en servidor integrado

- Se avanzó el calendario natural por segundos con un participante en supervivencia. Cada uno de los siete encuentros terminó dos veces con victoria. Se aplicó I gratis a dos piezas, una por victoria. Se rechazaron el doble envío, la pieza cambiada, el salto de rango, el equipo prestado sin conocimiento y la operación sin libro. Vendaval II y III consumieron 20 niveles y 80 lapislázulis en total. Se rechazó la confirmación con la revisión anterior después de cambiar el precio e invalidar las ofertas.
- Con 57 lapislázulis en una pila y el resto del inventario lleno se rechazaron las dos vías de cobro de Arena. Con 56 entraron los ocho y se acreditaron tres niveles una sola vez. Se ensayó el orden inverso con Tempestad, el pago automático, las recompensas desactivadas, dos pociones con una sola ranura libre y el pago antiguo de `chainMaster`. Al cerrar y volver a abrir el mundo se conservaron los saldos, las aplicaciones, los cuadros, las ediciones y los cobros.
- Un registro de victoria anterior al aprendizaje del poder aparecía como pendiente después de cobrarlo en Logros. Ahora las dos fichas consultan el mismo pago. El registro histórico por sí solo no enseña el poder ni entrega una reliquia. Las vistas previas no ofrecen ese pago.
- Se inspeccionaron las etiquetas efectivas de los nueve encantamientos para mesa, comercio, equipo y botín aleatorio. La pesca del juego base usa el mismo conjunto de botín. En el yunque se rechazaron las transferencias desde objetos y libros y se comprobó la reparación y cambio de nombre de las botas.
- La muerte durante Bosque dejó un cuadro y ninguna victoria. Se probaron el tick anterior al vencimiento y el tick 168000 desde el retiro, el cursor, la mano secundaria, otro paisaje y un nuevo encuentro. El libro ahora compara la variante del cuadro, por lo que renombrarlo no habilita otra copia. Las reliquias de Tempestad y Horizonte solo admitieron la edición vigente en la comprobación de colocación.
- Se probaron los cuatro perfiles, desactivar y recuperar Arena y Corruptor, visibilidad de secretos, avances, un trofeo pendiente con niveles ya cobrados y la migración de contornos de Cazador y Kamikaze. Fuera de eventos se comprobaron Tierra contaminada tras diez segundos en la nube y Antídoto con leche fuera de la nube y cinco segundos de espera. El trofeo persistió al volver a abrir la partida.

### Interfaz

La prueba pulsa los botones del libro. Arena parte de 200 niveles y 1024 lapislázulis. Tras cobrar y aplicar I y II quedan 195 y 1000, con la durabilidad y Caída de pluma IV intactas. Cobrar el logro 50 deja 201 y 1016, con ambas fichas pagadas. Se comprueban cinco secretos ocultos, los textos traducidos de los botones y los índices con historial completo y parcial.

## Comparación con 2.1.0

Se usó la referencia de la etapa 1 basada en `7f36839`. El script excluye el auxiliar de calendario `SeedMigration`. Elegir el mismo número libre en ambos comandos. El primero crea `Reference` y el segundo abre una copia llamada `Upgrade` en `build/book-migration/<número>/saves`.

```powershell
$scriptMigracion = (Resolve-Path src/phaseThreeTest/migration.gradle).Path
$idPrueba = [DateTimeOffset]::UtcNow.ToUnixTimeSeconds()
.\gradlew.bat --offline -I $scriptMigracion "-PmigrationId=$idPrueba" -p build/muestras/revision-2.2/base210 runClient
.\gradlew.bat --offline -I $scriptMigracion "-PmigrationId=$idPrueba" -PreadBookCopy runClient
```

En la prueba 410 coincidieron los datos guardados del diario, logros, inventario, niveles y perfil Avanzado. Se conservaron 58 bajas, dos muertes, seis niveles, un trofeo y las botas con 87 de daño y Caída de pluma IV, además de los avances 1, 8, 9 y 28. Los premios 1 y 28 siguieron cobrados. El 9 entregó una sola vez cinco niveles y 16 de pólvora.

## Alcance pendiente

El calendario acelerado verifica el resultado económico. Queda jugar sin ayudas con el modpack, comprobar el préstamo y los cobros con dos clientes reales y revisar visualmente los contornos y avisos de estreno en esas condiciones. La comprobación del cambio de precio usa la invalidación del servidor y no modifica el TOML de una partida del usuario.
