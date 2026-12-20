# WVD Pocket wireless ADB bootstrapper - ASCII-only for Windows PowerShell 5.1
$ErrorActionPreference = "Stop"
$Root = Join-Path $env:LOCALAPPDATA "WVDPocket\platform-tools"
$LogDir = Join-Path $env:LOCALAPPDATA "WVDPocket\logs"
New-Item -ItemType Directory -Force -Path $Root,$LogDir | Out-Null
$Log = Join-Path $LogDir ("wireless-adb-" + (Get-Date -Format "yyyyMMdd-HHmmss") + ".log")
Start-Transcript -Path $Log -Force | Out-Null

function Read-Endpoint([string]$Prompt) {
  while ($true) {
    $v = Read-Host $Prompt
    if ($v -match '^[A-Za-z0-9.\-]+:\d{1,5}$') { return $v }
    Write-Host "Enter an address in IP:PORT format, for example 192.168.1.20:37123" -ForegroundColor Yellow
  }
}

try {
  Write-Host ""
  Write-Host "WVD Pocket - Wireless ADB connection" -ForegroundColor Cyan
  Write-Host "Log file: $Log"
  $adb = Join-Path $Root "adb.exe"

  if (-not (Test-Path $adb)) {
    $zip = Join-Path $env:TEMP "platform-tools-latest-windows.zip"
    $extract = Join-Path $env:TEMP ("wvd-platform-tools-" + [guid]::NewGuid().ToString("N"))
    Write-Host "Downloading Android Platform Tools from Google..."
    Invoke-WebRequest -Uri "https://dl.google.com/android/repository/platform-tools-latest-windows.zip" -OutFile $zip -UseBasicParsing
    Expand-Archive -LiteralPath $zip -DestinationPath $extract -Force
    $downloaded = Join-Path $extract "platform-tools"
    if (-not (Test-Path (Join-Path $downloaded "adb.exe"))) { throw "The downloaded archive does not contain adb.exe." }
    Copy-Item -Path (Join-Path $downloaded "*") -Destination $Root -Recurse -Force
    Remove-Item $zip -Force -ErrorAction SilentlyContinue
    Remove-Item $extract -Recurse -Force -ErrorAction SilentlyContinue
  }

  Write-Host "Checking ADB version..."
  & $adb version
  if ($LASTEXITCODE -ne 0) { throw "ADB failed to start." }

  Write-Host ""
  Write-Host "On the phone, open Developer options > Wireless debugging > Pair device with pairing code."
  $pairEndpoint = Read-Endpoint "Enter the pairing IP address and port shown by the phone"
  $secure = Read-Host "Enter the current 6-digit pairing code (do not share it)" -AsSecureString
  $ptr = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($secure)
  try { $pairCode = [Runtime.InteropServices.Marshal]::PtrToStringBSTR($ptr) }
  finally { [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($ptr) }

  if ($pairCode -notmatch '^\d{6}$') { throw "The pairing code must contain exactly 6 digits." }
  Write-Host "Pairing..."
  $pairCode | & $adb pair $pairEndpoint
  $pairExit = $LASTEXITCODE
  $pairCode = $null
  $secure = $null
  if ($pairExit -ne 0) { throw "ADB pairing failed with exit code $pairExit. Check the current pairing window, address, port, and code." }

  Write-Host "Pairing succeeded. Return to the main Wireless debugging page."
  Write-Host "Use the separate IP address and port shown there (not the pairing port)."
  $connectEndpoint = Read-Endpoint "Enter the phone IP address and connection port"
  Write-Host "Connecting..."
  & $adb connect $connectEndpoint
  if ($LASTEXITCODE -ne 0) { throw "The adb connect command failed." }

  Write-Host "ADB device list:"
  & $adb devices -l
  if ($LASTEXITCODE -ne 0) { throw "Could not read the ADB device list." }
  $devices = & $adb devices
  $online = $devices | Select-String -Pattern '^\S+\s+device$'
  if (-not $online) { throw "No device state was reported. Keep Wireless debugging enabled and check that both devices are on the same network." }

  Write-Host "SUCCESS: ADB reports an online device." -ForegroundColor Green
  Write-Host "This verifies ADB connectivity only. It does not prove APK installation or game control."
}
catch {
  Write-Host ("ERROR: " + $_.Exception.Message) -ForegroundColor Red
  Write-Host "Diagnostic log: $Log"
}
finally {
  try { Stop-Transcript | Out-Null } catch {}
  Write-Host ""
  Write-Host "Helper finished. Press Enter to close this window."
  Read-Host | Out-Null
}
