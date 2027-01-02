# Only the private build goes into this existing CurseForge instance.
$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $PSScriptRoot
$instance = Join-Path $env:USERPROFILE "curseforge\minecraft\Instances\Hardcore - Biomas y eventos"
$mods = Join-Path $instance "mods"
$info = Get-Content -Raw -LiteralPath (Join-Path $instance "minecraftinstance.json") | ConvertFrom-Json
if ($info.name -ne "Hardcore - Biomas y eventos" -or $info.gameVersion -ne "1.21.1" -or
    $info.baseModLoader.name -ne "neoforge-21.1.265") { throw "Unexpected CurseForge profile or game version" }
if (Get-Process -Name java,javaw -ErrorAction SilentlyContinue | Where-Object { $_.MainWindowTitle -like '*Minecraft*' }) {
    throw "Close Minecraft before updating the profile."
}
$version = [regex]::Match((Get-Content -Raw -LiteralPath (Join-Path $root 'build.gradle')), "(?m)^version = '([0-9.]+)'").Groups[1].Value
if (!$version) { throw "Missing mod version" }
$name = "hardcore-creepers-$version-biomas-local.jar"
$source = Join-Path $root "build\biomas-local\$name"
$existing = @(Get-ChildItem -LiteralPath $mods -Filter 'hardcore-creepers-*.jar' -File)
if ($existing.Count -ne 1 -or $existing[0].Name -notlike '*-biomas-local.jar') { throw "Expected one private Hardcore Creepers jar" }
$old = $existing[0].FullName
$dest = Join-Path $mods $name
$hash = (Get-FileHash -LiteralPath $source).Hash
if ($old -eq $dest -and (Get-FileHash -LiteralPath $old).Hash -eq $hash) {
    Write-Output "Biomas already up to date."
    return
}
$backup = Join-Path $instance ($existing[0].Name + '.' + (Get-Date -Format 'yyyyMMdd-HHmmss-fff') + '.bak')
$staged = Join-Path $instance ($name + '.' + [guid]::NewGuid() + '.pending')
Copy-Item -LiteralPath $source -Destination $staged
if ((Get-FileHash -LiteralPath $staged).Hash -ne $hash) { throw "Staging failed" }
[IO.File]::Replace($staged, $old, $backup)
if ($old -ne $dest) {
    try { [IO.File]::Move($old, $dest) }
    catch { [IO.File]::Replace($backup, $old, $staged); throw }
}
Write-Output "Installed $dest"
Write-Output "Backup $backup"
