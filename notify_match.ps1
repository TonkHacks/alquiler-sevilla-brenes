param(
    [Parameter(Mandatory = $true)]
    [string]$Title,
    [Parameter(Mandatory = $true)]
    [string]$Message
)

$ErrorActionPreference = 'Stop'
$logPath = "C:\Users\tanke\.gemini\antigravity\scratch\alquiler-sevilla-brenes\notificaciones.log"
$timestamp = Get-Date -Format "yyyy-MM-dd HH:mm:ss"

try {
    $dir = Split-Path -Parent $logPath
    if (-not (Test-Path $dir)) {
        New-Item -ItemType Directory -Path $dir -Force | Out-Null
    }
    $entry = "[$timestamp] $Title | $Message"
    Add-Content -Path $logPath -Value $entry -Encoding UTF8
} catch {
    Write-Output "Warn: Could not write to log: $($_.Exception.Message)"
}

# Attempt native Windows Toast notification (non-fatal if running headless)
try {
    [Windows.UI.Notifications.ToastNotificationManager, Windows.UI.Notifications, ContentType = WindowsRuntime] | Out-Null
    [Windows.Data.Xml.Dom.XmlDocument, Windows.Data.Xml.Dom.XmlDocument, ContentType = WindowsRuntime] | Out-Null

    $safeTitle = [System.Security.SecurityElement]::Escape($Title)
    $safeMessage = [System.Security.SecurityElement]::Escape($Message)

    $xml = @"
<toast>
  <visual>
    <binding template="ToastText02">
      <text id="1">$safeTitle</text>
      <text id="2">$safeMessage</text>
    </binding>
  </visual>
</toast>
"@

    $doc = New-Object Windows.Data.Xml.Dom.XmlDocument
    $doc.LoadXml($xml)
    $toast = New-Object Windows.UI.Notifications.ToastNotification $doc
    $appId = '{1AC14E77-02E7-4E5D-B744-2EB1AE5198B7}\WindowsPowerShell\v1.0\powershell.exe'
    [Windows.UI.Notifications.ToastNotificationManager]::CreateToastNotifier($appId).Show($toast)
    Write-Output "Notification logged and toast sent."
} catch {
    # Fallback non-blocking log note
    Write-Output "Notification logged (toast unavailable in current session: $($_.Exception.Message))."
}

exit 0
