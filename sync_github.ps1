$ErrorActionPreference = 'Stop'
$root = "C:\Users\tanke\.gemini\antigravity\scratch\alquiler-sevilla-brenes"
Set-Location $root

$src = Join-Path $root "candidatos.json"
$dstDir = Join-Path $root "data"
$dst = Join-Path $dstDir "candidatos.json"

if (-not (Test-Path $dstDir)) {
    New-Item -ItemType Directory -Path $dstDir -Force | Out-Null
}

Copy-Item -Path $src -Destination $dst -Force

$status = git status --porcelain data/candidatos.json candidatos.json candidatos.md
if (-not $status) {
    Write-Output "Sin cambios para sincronizar con GitHub."
    exit 0
}

git add data/candidatos.json candidatos.json candidatos.md
$stamp = Get-Date -Format "yyyy-MM-dd HH:mm"
git commit -m "Actualizar candidatos $stamp"
if ($LASTEXITCODE -ne 0) {
    Write-Error "Error al hacer commit."
    exit 1
}

git push origin main
if ($LASTEXITCODE -ne 0) {
    Write-Error "Error al hacer push a origin main."
    exit 1
}

Write-Output "Sincronización con GitHub completada ($stamp)."
exit 0
