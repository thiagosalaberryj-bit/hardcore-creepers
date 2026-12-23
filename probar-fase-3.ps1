$ErrorActionPreference = 'Stop'
Push-Location $PSScriptRoot
try {
    $dir = 'build/phase-three-client'
    if ($args -contains '-PbookPreview') { $dir = 'build/phase-three-gallery' }
    New-Item -ItemType Directory -Force $dir | Out-Null
    if (!(Test-Path "$dir/options.txt")) {
        Set-Content "$dir/options.txt" -Value @('lang:es_ar','renderDistance:6','simulationDistance:5','guiScale:2','onboardAccessibility:false','tutorialStep:none','pauseOnLostFocus:false','maxFps:60','soundCategory_music:0.0')
    }
    & .\gradlew.bat --offline --console=plain -I src/phaseThreeTest/client.gradle @args runClient
    exit $LASTEXITCODE
} finally {
    Pop-Location
}
