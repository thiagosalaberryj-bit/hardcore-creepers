# Use the existing development launcher. The event selector only exists in test worlds.
& "$PSScriptRoot\probar-fase-4.ps1" -PeventLab @args
exit $LASTEXITCODE
