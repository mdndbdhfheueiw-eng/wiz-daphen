$ErrorActionPreference = "Stop"
$Root = Join-Path $env:LOCALAPPDATA "WVDPocket\platform-tools"
$LogDir = Join-Path $env:LOCALAPPDATA "WVDPocket\logs"
New-Item -ItemType Directory -Force -Path $LogDir | Out-Null
$stamp = Get-Date -Format "yyyyMMdd-HHmmss"
$Report = Join-Path $LogDir ("readonly-device-check-" + $stamp + ".txt")
$adb = Join-Path $Root "adb.exe"
function Add-Report([string]$s) { $s | Tee-Object -FilePath $Report -Append }
try {
  if (-not (Test-Path $adb)) { throw "ADB was not found. Run the wireless ADB setup first." }
  "WVD Pocket READ-ONLY device check" | Set-Content -Path $Report
  ("Time: " + (Get-Date -Format "yyyy-MM-dd HH:mm:ss")) | Add-Report
  "No taps, swipes, installs, settings changes, or game launches are performed." | Add-Report
  "" | Add-Report
  $raw = & $adb devices -l 2>&1
  if ($LASTEXITCODE -ne 0) { throw "Could not query ADB devices." }
  "ADB DEVICES:" | Add-Report
  ($raw | Out-String) | Add-Report
  $simple = & $adb devices
  $online = @()
  foreach ($line in $simple) { if ($line -match '^(\S+)\s+device$') { $online += $Matches[1] } }
  if ($online.Count -eq 0) { "No online devices were found." | Add-Report }
  foreach ($serial in $online) {
    "" | Add-Report
    ("===== DEVICE " + $serial + " =====") | Add-Report
    $checks = @(
      @("Model", "shell", "getprop", "ro.product.model"),
      @("Device", "shell", "getprop", "ro.product.device"),
      @("Android", "shell", "getprop", "ro.build.version.release"),
      @("Screen size", "shell", "wm", "size"),
      @("Screen density", "shell", "wm", "density")
    )
    foreach ($item in $checks) {
      $v = & $adb -s $serial $item[1] $item[2] $item[3] 2>&1
      ($item[0] + ": " + ($v -join " ")) | Add-Report
    }
    $activity = & $adb -s $serial shell dumpsys activity activities 2>&1
    $top = $activity | Select-String -Pattern "mResumedActivity|topResumedActivity" | Select-Object -First 3
    "Foreground activity:" | Add-Report
    if ($top) { ($top | Out-String) | Add-Report } else { "Not reported by Android." | Add-Report }
    $pkgs = & $adb -s $serial shell pm list packages 2>&1
    $matches = $pkgs | Select-String -Pattern "wiz|daphne|wizardry"
    "Possible WIZ/Daphne package names:" | Add-Report
    if ($matches) { ($matches | Out-String) | Add-Report } else { "No matching package name found in package list." | Add-Report }
    try {
      $safe = ($serial -replace '[^A-Za-z0-9_.-]', '_')
      $shot = Join-Path $LogDir ("screen-" + $safe + "-" + $stamp + ".png")
      $proc = New-Object System.Diagnostics.Process
      $proc.StartInfo.FileName = $adb
      $proc.StartInfo.Arguments = "-s " + $serial + " exec-out screencap -p"
      $proc.StartInfo.UseShellExecute = $false
      $proc.StartInfo.RedirectStandardOutput = $true
      $proc.StartInfo.RedirectStandardError = $true
      $proc.StartInfo.CreateNoWindow = $true
      [void]$proc.Start()
      $fs = [System.IO.File]::Create($shot)
      try { $proc.StandardOutput.BaseStream.CopyTo($fs) } finally { $fs.Dispose() }
      $proc.WaitForExit()
      if ($proc.ExitCode -eq 0 -and (Get-Item $shot).Length -gt 1000) {
        ("Screenshot saved: " + $shot) | Add-Report
      } else {
        Remove-Item $shot -Force -ErrorAction SilentlyContinue
        "Screenshot capture was not available." | Add-Report
      }
      $proc.Dispose()
    } catch { ("Screenshot capture skipped: " + $_.Exception.Message) | Add-Report }
  }
  "" | Add-Report
  ("REPORT: " + $Report) | Add-Report
  "READ-ONLY CHECK COMPLETE. No game control or installation was attempted." | Add-Report
  Write-Host ""
  Write-Host "READ-ONLY CHECK COMPLETE" -ForegroundColor Green
  Write-Host ("Report: " + $Report)
  Write-Host ("Screenshots (if captured): " + $LogDir)
} catch { Write-Host ("ERROR: " + $_.Exception.Message) -ForegroundColor Red }
Write-Host ""
Write-Host "Press Enter to close."
Read-Host | Out-Null
