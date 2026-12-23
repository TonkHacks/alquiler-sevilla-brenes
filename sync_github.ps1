$ErrorActionPreference = 'Stop'
$root = "C:\Users\tanke\.gemini\antigravity\scratch\alquiler-sevilla-brenes"
Set-Location $root

$src = Join-Path $root "candidatos.json"
$dstDir = Join-Path $root "data"
$dst = Join-Path $dstDir "candidatos.json"

if (-not (Test-Path $dstDir)) {
    New-Item -ItemType Directory -Path $dstDir -Force | Out-Null
}

# Validacion estricta de candidatos.json antes de copiar y subir a GitHub
if (-not (Test-Path $src)) {
    Write-Error "No existe $src."
    exit 1
}

try {
    $data = Get-Content -Path $src -Raw -Encoding UTF8 | ConvertFrom-Json
} catch {
    Write-Error "candidatos.json no es JSON valido: $($_.Exception.Message)"
    exit 1
}

$blockedHosts = @(
    "waa2.es",
    "rentumo.es",
    "trovit.es",
    "mitula.com",
    "nuroa.es",
    "nestoria.es",
    "m2bomber.com",
    "1001portales.com",
    "livix.es",
    "live4life.com",
    "spotahome.com",
    "housinganywhere.com"
)

$blockedUrlPatterns = @(
    "sevilla/pedro-salvador",
    "con-precio-hasta_800,dos-habitaciones",
    "alquilerseguro.es/alquiler-pisos-sevilla",
    "sorteinmobiliaria.es/alquiler.php"
)

$retiredIds = @{}
if ($data.retirados) {
    foreach ($r in $data.retirados) {
        $rid = [string]$r.id
        if (-not [string]::IsNullOrWhiteSpace($rid)) {
            $retiredIds[$rid] = $true
        }
    }
}

$seenCandidateIds = @{}
$errors = @()
if ($data.candidatos) {
    foreach ($c in $data.candidatos) {
        $cid = [string]$c.id
        if ([string]::IsNullOrWhiteSpace($cid)) {
            $errors += "Candidato sin id."
            continue
        }
        if ($seenCandidateIds.ContainsKey($cid)) {
            $errors += "[$cid] ID duplicado en candidatos."
        } else {
            $seenCandidateIds[$cid] = $true
        }
        if ($retiredIds.ContainsKey($cid)) {
            $errors += "[$cid] ID presente simultaneamente en candidatos y retirados."
        }
        if ([string]::IsNullOrWhiteSpace([string]$c.portal)) {
            $errors += "[$cid] Campo 'portal' vacio."
        }
        if ([string]::IsNullOrWhiteSpace([string]$c.verificacion_fuente)) {
            $errors += "[$cid] Campo 'verificacion_fuente' vacio."
        }
        if ($null -eq $c.precio_mensual_eur -or [double]$c.precio_mensual_eur -ge 800) {
            $errors += "[$cid] Precio invalido ($($c.precio_mensual_eur) >= 800)."
        }
        if ($null -eq $c.habitaciones -or [int]$c.habitaciones -lt 2) {
            $errors += "[$cid] Habitaciones invalidas ($($c.habitaciones) < 2)."
        }
        if ([string]$c.enlace_tipo -eq "portal_raiz") {
            $errors += "[$cid] enlace_tipo 'portal_raiz' no permitido."
        }
        $enlace = [string]$c.enlace
        if ([string]::IsNullOrWhiteSpace($enlace)) {
            $errors += "[$cid] Campo 'enlace' vacio."
            continue
        }
        if (-not $enlace.StartsWith("https://")) {
            $errors += "[$cid] Enlace no empieza por https:// ($enlace)."
            continue
        }
        if ($enlace -match "vertexaisearch") {
            $errors += "[$cid] Enlace contiene redireccion temporal vertexaisearch ($enlace)."
            continue
        }
        $enlaceLower = $enlace.ToLowerInvariant()
        foreach ($pattern in $blockedUrlPatterns) {
            if ($enlaceLower.Contains($pattern)) {
                $errors += "[$cid] URL 404 conocida bloqueada ($pattern): $enlace"
            }
        }
        try {
            $uri = [System.Uri]$enlace
            $hostLower = $uri.Host.ToLowerInvariant()
            if ($hostLower.StartsWith("www.")) {
                $hostLower = $hostLower.Substring(4)
            }
            foreach ($blocked in $blockedHosts) {
                if ($hostLower -eq $blocked -or $hostLower.EndsWith(".$blocked")) {
                    $errors += "[$cid] Host bloqueado en enlace ($hostLower)."
                    break
                }
            }
        } catch {
            $errors += "[$cid] URL de enlace invalida ($enlace)."
        }
    }
}

if ($errors.Count -gt 0) {
    Write-Error ("Validacion de candidatos.json fallida:`n - " + ($errors -join "`n - "))
    exit 1
}

Write-Output "Validacion estricta de candidatos.json OK ($($data.candidatos.Count) candidatos activos)."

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
