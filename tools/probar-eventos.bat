@echo off
setlocal
pushd "%~dp0.." || exit /b 1
echo Hardcore Creepers - Pruebas de eventos
echo Usa un mundo descartable en supervivencia. J Eventos y kits / K Repetir / O Ajustes
call gradlew.bat -PtestingTools runClient
set "result=%errorlevel%"
popd
if not "%result%"=="0" pause
exit /b %result%
