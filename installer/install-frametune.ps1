# FrameTune installer: installs the app on your headset and grants its permission (only needed once).
# No global 'Stop': adb prints normal notices to stderr and PowerShell 5.1 would turn them into errors.
$ErrorActionPreference = 'Continue'
$here = Split-Path -Parent $MyInvocation.MyCommand.Path
$apk = Get-ChildItem $here -Filter 'FrameTune*.apk' | Select-Object -First 1
function Done($msg) { Write-Host "`n$msg"; Read-Host 'Press Enter to close'; exit }
if (-not $apk) { Done 'FrameTune.apk was not found next to this installer.' }

# 1. Find adb: the system one, SideQuest's, or one already downloaded here.
$adb = @((Get-Command adb -ErrorAction SilentlyContinue).Source, "$env:APPDATA\SideQuest\platform-tools\adb.exe", "$here\platform-tools\adb.exe") |
    Where-Object { $_ -and (Test-Path $_) } | Select-Object -First 1
if (-not $adb) {
    Write-Host 'Google''s official "platform-tools" are needed (about 7 MB).'
    if ((Read-Host 'Download them now from dl.google.com? (y/n)') -notin 'y', 's') { Done 'Cancelled.' }
    $zip = "$here\platform-tools.zip"
    try {
        Invoke-WebRequest 'https://dl.google.com/android/repository/platform-tools-latest-windows.zip' -OutFile $zip -ErrorAction Stop
        Expand-Archive $zip $here -Force -ErrorAction Stop; Remove-Item $zip
    } catch { Done "Download failed: $($_.Exception.Message)" }
    $adb = "$here\platform-tools\adb.exe"
}

# 2. Wait for the headset.
Write-Host 'Connect the headset over USB. If "Allow USB debugging?" appears, tick "Always allow" and accept.'
& $adb start-server 2>&1 | Out-Null
for ($i = 0; $i -lt 60; $i++) {
    $state = (& $adb get-state 2>&1) | Select-Object -Last 1
    if ($state -eq 'device') { break }
    Start-Sleep 2
}
if ($state -ne 'device') { Done 'Headset not found. Check the cable, developer mode and the prompt inside the headset, then try again.' }

# 3. Install, grant the permission and turn on wireless debugging.
Write-Host "Installing $($apk.Name)..."
& $adb install -r $apk.FullName
if ($LASTEXITCODE -ne 0) { Done 'Install failed. If you had a version signed differently, uninstall it first.' }
& $adb shell pm grant app.frametune android.permission.WRITE_SECURE_SETTINGS
if ($LASTEXITCODE -ne 0) { Done 'Installed, but the permission could not be granted. Run the installer again.' }
& $adb tcpip 5555 2>&1 | Out-Null
Start-Sleep 3
& $adb shell monkey -p app.frametune 1 2>&1 | Out-Null
Done 'Done. FrameTune is open on your headset: accept the debugging prompt that appears ("Always allow"). You can unplug the cable now.'
