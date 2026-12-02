# Reconstruir ClinFlow en MPS 2026.2 en modo headless (equivalente a Build -> Rebuild,
# sin GUI). Verificado: BUILD SUCCESSFUL.
$ErrorActionPreference = "Stop"

$MPS = "C:\Program Files\JetBrains\MPS 2026.2"
$repo = Split-Path -Parent $PSScriptRoot
$project = Join-Path $repo "mps\ClinFlow"
$build = Join-Path $project "build.mps.xml"

if (-not (Test-Path $build)) { throw "No se encuentra $build" }
if (-not (Test-Path "$MPS\lib\ant\lib\ant.jar")) { throw "MPS no encontrado en $MPS" }

# Directorio de sistema gravable (no se escribe en 'Program Files').
$sys = Join-Path $env:TEMP "mps-system"
New-Item -ItemType Directory -Force (Join-Path $sys "log") | Out-Null

$antcp = "$MPS\lib\ant\lib\*;$MPS\lib\util-8.jar"
Write-Host "MPS: $MPS"
Write-Host "Proyecto: $project"

java -cp $antcp org.apache.tools.ant.Main -f $build generate 2>&1 |
    Select-String -NotMatch "Trying to override old definition"
if ($LASTEXITCODE -ne 0) { throw "Rebuild MPS fallido (exit $LASTEXITCODE)" }

# Asegurar compatibilidad con la propiedad de sistema usada en build.mps.xml
Write-Host "OK: BUILD SUCCESSFUL. `git status` no debe mostrar classes_gen/source_gen/test_gen."
