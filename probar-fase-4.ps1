$ErrorActionPreference = 'Stop'
Push-Location $PSScriptRoot
try {
    $dir = 'build/phase-four-client'
    New-Item -ItemType Directory -Force "$dir/defaultconfigs" | Out-Null
    if (!(Test-Path "$dir/options.txt")) {
        Set-Content "$dir/options.txt" -Value @('lang:es_ar','renderDistance:7','simulationDistance:6','guiScale:2','onboardAccessibility:false','tutorialStep:none','pauseOnLostFocus:false','maxFps:60','soundCategory_music:0.65')
    }
    Set-Content "$dir/defaultconfigs/hardcore-creepers-server.toml" -Value @('[events]', 'worldEvents = true')
    & .\gradlew.bat --offline --console=plain -I src/phaseFourTest/client.gradle @args runClient
    exit $LASTEXITCODE
} finally {
    Pop-Location
}
