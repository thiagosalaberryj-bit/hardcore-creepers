# Desarrollo local

Usá un **JDK 21** con `JAVA_HOME` apuntando al JDK y Git. El repositorio trae Gradle Wrapper 9.3.1 y declara ModDevGradle 2.0.152. El primer build necesita red para resolver dependencias y preparar Minecraft. Para comprobar el archivo distribuible como en CI se necesita Python 3.11 o posterior, sin paquetes. Node 22 o posterior y Chrome se usan solo para la wiki.

## Windows con PowerShell

```powershell
git clone https://github.com/thiagosalaberryj-bit/hardcore-creepers.git
Set-Location hardcore-creepers
java -version
.\gradlew.bat --version
.\gradlew.bat --console=plain build
python tools/verify.py
Get-Content build/libs/SHA256SUMS.txt
$jar = (Get-Content build/libs/SHA256SUMS.txt) -split '\s+'
Get-FileHash -LiteralPath (Join-Path build/libs $jar[1]) -Algorithm SHA256
```

También podés ejecutar `.\compilar.ps1` para el build. Si tu instalación usa el lanzador de Python para Windows, sustituí `python` por `py -3.12`.

## Linux

```bash
git clone https://github.com/thiagosalaberryj-bit/hardcore-creepers.git
cd hardcore-creepers
java -version
./gradlew --version
./gradlew --console=plain build
python3 tools/verify.py
(cd build/libs && sha256sum -c SHA256SUMS.txt)
```

El archivo de salida es `build/libs/hardcore-creepers-<versión>.jar`. Para probar sin red una vez poblada la caché, agregá `--offline`. Si falla por dependencias, repetí con acceso a los repositorios de Gradle y NeoForge. Ante errores de bytecode compará el JDK declarado por el Wrapper y el IDE. Una prueba desde cero se hace en un checkout descartable. La tarea `clean` borra todo `build/`, que puede contener grabaciones, mediciones e instancias locales.

Después de compilar, `python -m unittest discover -s tools` ejecuta las pruebas de los validadores. En Linux podés usar `python3`. Para preparar notas bilingües y comprobar duplicados consultá [RELEASING.md](RELEASING.md).

Build compara los recursos, la licencia y el logo con otra copia extraída con `core.autocrlf=true`. Si agregás un formato de texto al JAR, fijá `text eol=lf` en `.gitattributes`. En un checkout antiguo, `git ls-files --eol -- src/main/resources` permite detectar archivos de texto con `w/crlf`. Para comparar tu JAR con el de Actions, descargá el artefacto del mismo commit en otra carpeta y comprobá primero la suma publicada. El verificador `tools/verify.py --libs <carpeta>` regenera ese archivo de sumas.

## Herramientas de prueba

Para probar eventos, kits, perfiles, daño, IA, explosiones o color, seguí [Testing Tools](TESTING.md#testing-tools). La tarea `biomasLocal` genera una edición privada aparte. El cliente de desarrollo de Gradle carga solo `main`. En el equipo del mantenedor usá el perfil de CurseForge **Hardcore - Biomas y eventos**.

## Ciclo de desarrollo

1. Creá una rama de trabajo y reproducí el problema. Acotá el cambio al código y datos relacionados. Si cambia una fórmula compartida, compará el bestiario, la simulación de la wiki y los valores publicados en el servidor.
2. Usá `./gradlew runClient` o `./gradlew runServer --args="--nogui"`. En Windows usá `.\gradlew.bat`. Para un dedicado seguí las indicaciones del servidor sobre el EULA. Usá una instancia de prueba sin mundos personales. Los mods de `run/mods/` también pueden afectar al entorno de desarrollo.
3. Ejecutá [los controles pertinentes](TESTING.md). Para una propuesta de rendimiento adjuntá una [comparación reproducible](BENCHMARKS.md). Separá archivos de ensayo y fuentes de producto. Evitá agregar fuentes a main mediante init scripts.
4. Revisá `git diff --check` y `git status --short`. No incluyas mundos, cuentas, tokens, registros privados ni binarios generados en el PR.

## Wiki

Desde la raíz, ejecutá los mismos pasos que el workflow Wiki en un equipo con Chrome.

```sh
npm ci --prefix wiki/tests --ignore-scripts
node wiki/build.mjs
node wiki/tests/routes.cjs
node wiki/tests/smoke.cjs
```

El generador usa solo Node. Para comparar también con las fórmulas del mod, generá los datos con `./gradlew checkCompatibility` y ejecutá `node wiki/tests/parity.cjs` después de `node wiki/build.mjs`. Ver [casos y límites](TESTING.md#contraste-del-simulador-con-el-servidor). El lockfile fija Playwright para las pruebas de desarrollo. Si el navegador está instalado en otro canal, definí `WIKI_BROWSER` con el canal de Playwright. Consultá la [guía de edición](../wiki/README.md) para cambios de navegación y contenidos.

## Dependencias y material de terceros

El JAR incluye el [aviso MIT](../LICENSE). Minecraft y NeoForge se resuelven en el entorno del jugador. Improved Mobs y TenshiLib quedan fuera del JAR y del build estándar. No redistribuyas esas dependencias con el PR. La fuente Jersey 10 conserva su [OFL](../wiki/fonts/OFL.txt). La [wiki](../wiki/README.md) identifica imágenes de objetos del cliente del juego. Los scripts de `design/` son herramientas de autor, no pasos de compilación.

Para incorporar audio, texturas o ilustraciones, documentá autoría, procedencia, licencia y permiso de distribución en el PR. La licencia del código no acredita por sí sola los derechos sobre material de terceros. Queda pendiente completar la procedencia histórica del material audiovisual con el mantenedor.
