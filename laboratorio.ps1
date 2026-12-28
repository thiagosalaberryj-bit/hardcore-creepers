# Standalone NeoForge client. No existing save or game options are reused.
param([switch]$Check, [switch]$Comparar)
$ErrorActionPreference = 'Stop'
Push-Location $PSScriptRoot
try {
    $dir = if ($Check) { 'build/blast-check' } elseif ($Comparar) { 'build/blast-comparison' } else { 'build/blast-lab' }
    New-Item -ItemType Directory -Force "$dir/config" | Out-Null
    if (!(Test-Path "$dir/options.txt")) {
        Set-Content "$dir/options.txt" -Encoding ascii -Value @('lang:es_ar','renderDistance:9','simulationDistance:5','guiScale:2','onboardAccessibility:false','fullscreen:false','tutorialStep:none',"pauseOnLostFocus:$((!$Check).ToString().ToLower())",'maxFps:90',$(if ($Check) {'soundCategory_master:0.0'} else {'soundCategory_master:0.70'}))
    }
    $flags = @()
    if ($Check) { $flags += '-PblastCheck' }
    elseif ($Comparar) { $flags += '-PblastComparison' }
    & .\gradlew.bat --offline --console=plain -I src/phaseFourTest/client.gradle -PblastLab @flags runClient
    exit $LASTEXITCODE
} finally {
    Pop-Location
}
