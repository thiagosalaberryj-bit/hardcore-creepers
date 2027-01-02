@echo off
setlocal
pushd "%~dp0.." || exit /b 1
echo Hardcore Creepers - Hardcore - Biomas y eventos
call gradlew.bat biomasLocal
if errorlevel 1 goto failed
powershell.exe -NoProfile -File "%~dp0install-biomas.ps1"
if errorlevel 1 goto failed
echo CurseForge: Hardcore - Biomas y eventos / Biomas. J Eventos y kits / K Repetir / Ajustes de eventos: O por defecto
start "" "%LOCALAPPDATA%\Programs\CurseForge Windows\CurseForge.exe"
popd
exit /b 0
:failed
popd
pause
exit /b 1
