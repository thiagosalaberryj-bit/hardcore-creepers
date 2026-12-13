# Etapa 7.1 · Dos clientes y migración desde 1.5.0

13 de diciembre de 2026 · Minecraft Java 1.21.1 · NeoForge 21.1.265 · Java 21

**Resultado.** Pasaron [76 comprobaciones sobre los registros de las partidas](etapa-7-1.txt). Incluyen verificaciones repetidas en configuraciones diferentes. No se observaron pérdidas de datos, cobros duplicados ni filtraciones de progreso entre los jugadores.

## Entorno

Servidor dedicado y dos procesos independientes del cliente, en la misma PC y conectados por la interfaz local. Se usaron dos identidades de prueba sin autenticación externa, español argentino para Luna71 e inglés para Sol71. Los clientes cargaron los JAR del mod y un auxiliar de pruebas separado para usar el libro, enviar las solicitudes habituales de cobro, colocar el trofeo y leer las respuestas. El servidor se ejecutó sin ese auxiliar. Los avances de tiempo, el inventario y las bajas se prepararon con comandos en mundos descartables. No se modificaron los mundos del modpack.

| Artefacto | SHA-256 |
|---|---|
| Versión 1.5.0 | `8ef11312d62484f8fa0532df2a32f0f2653959a88be37ffc28fb66b3baa3143f` |
| 2.0.0 para la primera migración, reinicios y pruebas de trofeos | `cacca6f7103ba5aab658782385e6efe5277fb4f87ad8bf0acad5a4b4a9ef501b` |
| 2.0.0 con las nuevas pistas, segunda migración y pruebas de secretos | `330d9dc556b54bff5d7f0c7a9c41fabc207c5e7e4448db922aec78457addb445` |

## Migración

1. Crear una partida en 1.5.0 con progresión a 0,5, límite de dificultad 132, límite de aparición 175, Flashbang de 37 PV y Tempestad con 87 ticks de mecha. Guardar los dos ejemplares, un cofre con 17 esmeraldas y un jugador con 7 diamantes y 11 niveles. Congelar el ciclo y añadir 720 001 ticks a los 1 000 iniciales con el jugador conectado.
2. Guardar, apagar y copiar mundo y configuración. Cargar la copia en 2.0.0 con el mismo perfil. Comparar las claves del TOML por sección y valor, los UUID y etiquetas de las entidades, los atributos, el cofre y los datos del jugador.
3. Para el segundo caso, abrir otra copia de 1.5.0 con Improved Mobs 1.16.1 y TenshiLib 2.4.0. Elegir Vanilla y atrasar el reloj del mundo a 1 000 ticks sin borrar los 360 000 ticks de progreso. Repetir la actualización con ambos complementos.

| Escenario | Reloj del mundo | Progreso anterior | Progreso importado | Día del mod | Dificultad nueva |
|---|---:|---:|---:|---:|---:|
| Personalizado, sin Improved Mobs | 721 001 | 360 000 | 721 001 | 31 | 76 |
| Vanilla, con Improved Mobs | 1 000 | 360 000 | 360 000 | 16 | 25 |

En ambos casos se conservaron los 255 valores previos y se incorporaron 104 opciones. Los dos ejemplares conservaron identidad, variante y ajustes. En la primera partida se verificaron además los diamantes y niveles al reconectar. El reloj importa una sola vez el mayor de los dos valores. La dificultad anterior de 6 pasó a 76 en la primera copia por el cambio al calendario diario. Conviene avisarlo antes de actualizar un mundo avanzado.

## Multijugador

- Solo Luna vio al Acechador. Su libro contó tres variantes y el de Sol dos. Tras morir con conservación de inventario, reconectarse y reiniciar el servidor, Luna conservó el diario y los cobros.
- Se cambiaron el perfil a Avanzado y la vida del Flashbang de 37 a 43 PV con los libros abiertos. Los dos recibieron el cambio. Al sumar 48 000 ticks, el progreso avanzó 24 000. Después del reinicio siguió en 745 001 ticks, día 32, con una fracción de 500 milésimas.
- Sol colocó el trofeo de Luna estando ella desconectada. La placa conservó la propietaria y 28 bajas. Subió a 29 al volver Luna y derrotar a otro normal. Las bajas de Sol no alteraron el contador.
- Con el inventario lleno, Sol conservó pendiente su propio trofeo y no recibió niveles parciales. Al vaciarlo, obtuvo un trofeo con su nombre y cinco niveles una sola vez. Se repitieron los cobros de los logros 8 y 28.
- Otra copia del servidor actualizado arrancó con Improved Mobs y TenshiLib. Ambos clientes detectaron el complemento, conservaron el progreso y mostraron el perfil Hardcore al cambiarlo. La placa llegó a 30 bajas en ambos.

## Secretos

Se revisaron las tres pistas en español e inglés. El paquete inicial del libro excluyó los datos de los secretos 38, 39 y 40. En la segunda migración se activó el 39 solamente para Luna. Tras dos solicitudes de cobro por cliente, Luna pasó de 11 a 26 niveles y recibió un cuadro. Sol siguió con cero niveles y sin cuadro.

[Antes de descubrirlo](../../assets/bestiario/pista-ok.png) · [Luna después de descubrirlo](../../assets/bestiario/7-1-secreto-obtenido.png) · [Sol en ese mismo momento](../../assets/bestiario/7-1-pista-segundo-jugador.png)

## Alcance

Un cliente intentó entrar antes de que el servidor estuviera listo en el reinicio. Se repitió la conexión con el servidor escuchando y se completó la prueba. Los siguientes arranques esperaron la señal de disponibilidad. Quedan fuera de esta prueba la latencia de internet, la autenticación externa, el combate libre prolongado y el rendimiento con muchos jugadores.
