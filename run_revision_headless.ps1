param(
    [switch]$Force
)

$ErrorActionPreference = 'Stop'
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8

$root = "C:\Users\tanke\.gemini\antigravity\scratch\alquiler-sevilla-brenes"
$logsDir = Join-Path $root "logs"
$lockPath = Join-Path $root "revision.lock"
$candidatosPath = Join-Path $root "candidatos.json"
$settingsPath = Join-Path $root "agy_automation_settings.json"
$notifyScript = Join-Path $root "notify_match.ps1"
$syncScript = Join-Path $root "sync_github.ps1"
$agy = Join-Path $env:LOCALAPPDATA "agy\bin\agy.exe"

if (-not (Test-Path $logsDir)) {
    New-Item -ItemType Directory -Path $logsDir -Force | Out-Null
}

$runStamp = Get-Date -Format "yyyyMMdd_HHmmss"
$logFile = Join-Path $logsDir "revision_$runStamp.log"
$latestLog = Join-Path $logsDir "latest.log"
$stdoutFile = Join-Path $logsDir "stdout_$runStamp.tmp"
$stderrFile = Join-Path $logsDir "stderr_$runStamp.tmp"

function Write-Log {
    param([string]$Text)
    $ts = Get-Date -Format "yyyy-MM-dd HH:mm:ss"
    $line = "[$ts] $Text"
    Add-Content -Path $logFile -Value $line -Encoding UTF8
    Write-Output $line
}

$lockAcquired = $false
$exitCode = 0

try {
    Write-Log "=== Inicio de revision headless (Force=$Force) ==="

    # Purgar logs con mas de 30 dias
    $cutoff = (Get-Date).AddDays(-30)
    Get-ChildItem -Path $logsDir -Filter "revision_*.log" -ErrorAction SilentlyContinue |
        Where-Object { $_.LastWriteTime -lt $cutoff } |
        Remove-Item -Force -ErrorAction SilentlyContinue

    # Control de concurrencia mediante revision.lock
    if (Test-Path $lockPath) {
        $existingPidText = (Get-Content -Path $lockPath -Raw -ErrorAction SilentlyContinue).Trim()
        $existingPid = 0
        $isAlive = $false
        if ([int]::TryParse($existingPidText, [ref]$existingPid) -and $existingPid -gt 0) {
            $proc = Get-Process -Id $existingPid -ErrorAction SilentlyContinue
            if ($proc) {
                $isAlive = $true
            }
        }
        if ($isAlive) {
            Write-Log "Otra instancia (PID $existingPid) sigue ejecutandose. Saliendo limpiamente."
            $exitCode = 0
            return
        } else {
            Write-Log "Lock huerfano detectado (PID='$existingPidText'). Se reemplaza."
            Remove-Item -Path $lockPath -Force -ErrorAction SilentlyContinue
        }
    }

    Set-Content -Path $lockPath -Value "$PID" -Encoding ASCII
    $lockAcquired = $true

    Set-Location $root

    # Control de deduplicacion (salvo -Force)
    $prevIds = @{}
    if (Test-Path $candidatosPath) {
        $prevJsonRaw = Get-Content -Path $candidatosPath -Raw -Encoding UTF8
        $prevData = $prevJsonRaw | ConvertFrom-Json
        if (-not $Force -and $prevData.ultima_actualizacion) {
            try {
                $lastUpdate = [datetimeoffset]::Parse([string]$prevData.ultima_actualizacion)
                $age = (Get-Date).ToUniversalTime() - $lastUpdate.UtcDateTime
                if ($age.TotalHours -lt 3) {
                    Write-Log ("Ultima actualizacion hace {0:N2} horas ({1}). Omitiendo ejecucion duplicada (< 3h)." -f $age.TotalHours, $prevData.ultima_actualizacion)
                    $exitCode = 0
                    return
                }
            } catch {
                Write-Log "Aviso: no se pudo parsear ultima_actualizacion='$($prevData.ultima_actualizacion)': $($_.Exception.Message)"
            }
        }
        if ($prevData.candidatos) {
            foreach ($c in $prevData.candidatos) {
                if ($c.id) {
                    $prevIds[[string]$c.id] = $true
                }
            }
        }
    }
    Write-Log "Candidatos previos registrados: $($prevIds.Count)"

    # Comprobar existencia de agy.exe
    if (-not (Test-Path $agy)) {
        Write-Log "ERROR: No se encontro agy.exe en $agy"
        & powershell -NoProfile -ExecutionPolicy Bypass -File $notifyScript -Title "Revision de pisos: falta agy CLI" -Message "No se encontro agy.exe en $agy." | ForEach-Object { Write-Log "notify: $_" }
        $exitCode = 1
        return
    }

    # Comprobar sesion autenticada en agy
    $prevEap = $ErrorActionPreference
    $ErrorActionPreference = 'Continue'
    $loginOut = & $agy login --status 2>&1
    $loginExit = $LASTEXITCODE
    $ErrorActionPreference = $prevEap
    if ($loginOut) {
        Write-Log "agy login --status ($loginExit): $($loginOut -join ' | ')"
    } else {
        Write-Log "agy login --status exit=$loginExit"
    }
    if ($loginExit -ne 0) {
        Write-Log "AVISO: agy CLI no esta autenticado. Se envia notificacion para iniciar sesion una unica vez."
        & powershell -NoProfile -ExecutionPolicy Bypass -File $notifyScript -Title "Revisión de pisos: requiere login" -Message "Ejecuta 'agy login' una vez en PowerShell para activar las revisiones automáticas sin Antigravity abierto." | ForEach-Object { Write-Log "notify: $_" }
        $exitCode = 2
        return
    }

    # Ejecutar agy.exe en modo headless
    $shortPrompt = "Lee y ejecuta estrictamente todas las instrucciones del archivo C:\Users\tanke\.gemini\antigravity\scratch\alquiler-sevilla-brenes\revision_prompt_headless.txt. Usa la fecha y hora local actuales."
    $argString = "--no-server --mode accept-edits --settings `"$settingsPath`" --output-format json --print-timeout 15m -p `"$shortPrompt`""

    Write-Log "Lanzando agy.exe en modo headless..."
    $proc = Start-Process -FilePath $agy `
        -ArgumentList $argString `
        -WorkingDirectory $root `
        -NoNewWindow `
        -Wait `
        -PassThru `
        -RedirectStandardOutput $stdoutFile `
        -RedirectStandardError $stderrFile

    $agyExit = $proc.ExitCode
    Write-Log "agy.exe finalizado con exit code: $agyExit"

    $stdoutContent = if (Test-Path $stdoutFile) { Get-Content -Path $stdoutFile -Raw -Encoding UTF8 } else { "" }
    $stderrContent = if (Test-Path $stderrFile) { Get-Content -Path $stderrFile -Raw -Encoding UTF8 } else { "" }

    if ($stderrContent -and $stderrContent.Trim().Length -gt 0) {
        Write-Log "--- STDERR agy ---"
        Add-Content -Path $logFile -Value $stderrContent -Encoding UTF8
    }

    if ($stdoutContent -and $stdoutContent.Trim().Length -gt 0) {
        Write-Log "--- STDOUT agy ---"
        Add-Content -Path $logFile -Value $stdoutContent -Encoding UTF8
    }

    if ($agyExit -ne 0) {
        Write-Log "ERROR: agy.exe devolvio codigo de salida $agyExit."
        $exitCode = $agyExit
        return
    }

    # Parsear JSON de salida
    $resultObj = $null
    try {
        $resultObj = $stdoutContent | ConvertFrom-Json
    } catch {
        Write-Log "ERROR: No se pudo parsear JSON de stdout de agy: $($_.Exception.Message)"
        $exitCode = 1
        return
    }

    if ($resultObj.status -ne "SUCCESS") {
        Write-Log "ERROR: status=$($resultObj.status) error=$($resultObj.error)"
        $exitCode = 1
        return
    }

    Write-Log "Ejecucion de agy completada con status=SUCCESS (duracion=$($resultObj.duration_seconds)s, turnos=$($resultObj.num_turns))."

    # Detectar nuevos candidatos respecto al estado previo
    $newMatches = @()
    if (Test-Path $candidatosPath) {
        $newJsonRaw = Get-Content -Path $candidatosPath -Raw -Encoding UTF8
        $newData = $newJsonRaw | ConvertFrom-Json
        if ($newData.candidatos) {
            foreach ($c in $newData.candidatos) {
                $cid = [string]$c.id
                if (-not $prevIds.ContainsKey($cid)) {
                    $newMatches += $c
                }
            }
        }
    }

    if ($newMatches.Count -gt 0) {
        $parts = @()
        foreach ($m in ($newMatches | Select-Object -First 4)) {
            $loc = if ($m.barrio_o_calle) { $m.barrio_o_calle } elseif ($m.municipio) { $m.municipio } else { $m.ubicacion }
            $parts += "$loc $($m.precio_mensual_eur) EUR ($($m.habitaciones) hab, $($m.portal))"
        }
        $extra = if ($newMatches.Count -gt 4) { " (+$($newMatches.Count - 4) mas)" } else { "" }
        $msg = "$($newMatches.Count) nuevo(s): " + ($parts -join "; ") + $extra
        Write-Log "Nuevos matches detectados: $msg"
        & powershell -NoProfile -ExecutionPolicy Bypass -File $notifyScript -Title "Nuevo piso encontrado (Sevilla/Brenes)" -Message $msg | ForEach-Object { Write-Log "notify: $_" }
    } else {
        Write-Log "Sin nuevos matches respecto a la ejecucion previa."
    }

    # Sincronizar siempre con GitHub
    Write-Log "Ejecutando sync_github.ps1..."
    $prevEap = $ErrorActionPreference
    $ErrorActionPreference = 'Continue'
    $syncOut = & powershell -NoProfile -ExecutionPolicy Bypass -File $syncScript 2>&1
    $syncExit = $LASTEXITCODE
    $ErrorActionPreference = $prevEap
    foreach ($line in $syncOut) {
        Write-Log "sync: $line"
    }
    if ($syncExit -ne 0) {
        Write-Log "ERROR: sync_github.ps1 fallo con exit code $syncExit."
        $exitCode = $syncExit
        return
    }

    Write-Log "=== Revision headless finalizada correctamente ==="
    $exitCode = 0
} catch {
    Write-Log "EXCEPCION NO CONTROLADA: $($_.Exception.Message)"
    Write-Log "$($_.ScriptStackTrace)"
    $exitCode = 1
} finally {
    if ($stdoutFile -and (Test-Path $stdoutFile)) {
        Remove-Item -Path $stdoutFile -Force -ErrorAction SilentlyContinue
    }
    if ($stderrFile -and (Test-Path $stderrFile)) {
        Remove-Item -Path $stderrFile -Force -ErrorAction SilentlyContinue
    }
    if ($lockAcquired -and (Test-Path $lockPath)) {
        Remove-Item -Path $lockPath -Force -ErrorAction SilentlyContinue
    }
    if (Test-Path $logFile) {
        Copy-Item -Path $logFile -Destination $latestLog -Force -ErrorAction SilentlyContinue
    }
}

exit $exitCode
