$ErrorActionPreference = 'Stop'
Push-Location $PSScriptRoot
try {
    & .\gradlew.bat --offline --console=plain -I src/phaseOneTest/client.gradle runClient
    exit $LASTEXITCODE
} finally {
    Pop-Location
}
