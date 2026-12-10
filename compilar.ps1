$ErrorActionPreference = 'Stop'
Push-Location $PSScriptRoot
try {
    & .\gradlew.bat build @args
    exit $LASTEXITCODE
}
finally {
    Pop-Location
}
