# Independent development client, never loads an existing save.
param([switch]$Pulsos)
$ErrorActionPreference = 'Stop'
Push-Location $PSScriptRoot
try {
    $dir = if ($Pulsos) { 'build/jugar-tres-eventos-pulsos' } else { 'build/jugar-tres-eventos' }
    New-Item -ItemType Directory -Force "$dir/config" | Out-Null
    if (!(Test-Path "$dir/options.txt")) {
        Set-Content "$dir/options.txt" -Encoding ascii -Value @('lang:es_ar','renderDistance:10','simulationDistance:6','guiScale:2','onboardAccessibility:false','fullscreen:false','tutorialStep:none','pauseOnLostFocus:true','maxFps:90','soundCategory_master:0.70','soundCategory_music:1.0')
    }
    # Use the current mod defaults for all three warnings, without inheriting old test worlds.
    if (!(Test-Path "$dir/config/hardcore-creepers-server.toml")) {
        Set-Content "$dir/config/hardcore-creepers-server.toml" -Encoding ascii -Value @('[events]','worldEvents = true')
    }
    & .\gradlew.bat --offline --console=plain -I src/phaseFourTest/client.gradle -PeventLab -PeventSurvival -PcollapseFirst "-PpracticePulses=$($Pulsos.IsPresent)" runClient
    exit $LASTEXITCODE
} finally {
    Pop-Location
}
