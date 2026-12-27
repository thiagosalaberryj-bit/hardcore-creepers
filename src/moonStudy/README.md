# La luna rota · Prototipo visual 5.1

El cliente de estudio crea un mundo plano nuevo en `build/moon-study`. Una cámara fija observa la luna llena desde un muelle. El reloj del mundo se detiene en el tick 14700. La luna se dibuja en la llamada original de Minecraft, con su atlas y su orientación. Cada fragmento tiene relieve y una inclinación propia. Los cinco siguen en su lugar durante las tres activaciones.

La primera y la última vista usan 70° de campo visual. El acercamiento usa 35°. El aumento de 2,8 veces se mantiene durante toda la muestra. Los tiempos de apertura y encendido solo sirven para comparar las piezas. El calendario, las apariciones, la atmósfera del evento y el sonido quedan fuera de esta prueba.

## Repetir desde la raíz en PowerShell

Para obtener solo las 20 capturas del cliente y la galería, ejecutar lo siguiente con Java 21 y Python 3.

```powershell
.\gradlew.bat --offline -I src/moonStudy/client.gradle runClient
python src/moonStudy/muestras.py
```

Para grabar también los dos MP4, usar FFmpeg con libx264 y libass.

```powershell
$encoder = (Get-Command ffmpeg.exe).Source
.\gradlew.bat --offline -I src/moonStudy/client.gradle "-PfilmEncoder=$encoder" runClient
python src/moonStudy/muestras.py $encoder
.\gradlew.bat --offline build
```

Las muestras se guardan en `build/muestras/luna-5.1`. La galería incluye las capturas originales y funciona sin conexión. Las cinco secuencias comparten las vistas entera y fracturada. Las otras 15 vistas muestran uno, dos y tres fragmentos activos por secuencia.

La prueba verifica el número de luces, el uso del shader y la fase lunar. El exportador comprueba que las cinco regiones sean conexas y que las 17 vistas sean distintas. El script de Gradle agrega las fuentes y el mixin solo al ejecutar el estudio. El build normal conserva los recursos de producción.
