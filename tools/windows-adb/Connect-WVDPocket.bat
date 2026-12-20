@echo off
setlocal EnableExtensions
title WVD Pocket - Wireless ADB Setup
color 0B
echo.
echo ==========================================
echo   WVD Pocket - Wireless ADB Setup
echo ==========================================
echo.
echo This window will stay open. Do not close it.
echo.

set "WVD_SCRIPT=%TEMP%\Connect-WVDPocket.ps1"
set "WVD_URL=https://raw.githubusercontent.com/mdndbdhfheueiw-eng/wiz-daphen/codex/fix-emulator-tcg-smoke-0.093/tools/windows-adb/Connect-WVDPocket.ps1"

echo [1/2] Downloading helper script...
powershell.exe -NoProfile -ExecutionPolicy Bypass -Command "$ErrorActionPreference='Stop'; try { Invoke-WebRequest -UseBasicParsing -Uri '%WVD_URL%' -OutFile '%WVD_SCRIPT%'; if (!(Test-Path '%WVD_SCRIPT%')) { throw 'Download did not create the helper file.' }; Write-Host 'Helper downloaded.' -ForegroundColor Green; & '%WVD_SCRIPT%'; if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE } } catch { Write-Host ('ERROR: ' + $_.Exception.Message) -ForegroundColor Red; exit 1 }"
set "WVD_RC=%ERRORLEVEL%"

echo.
if not "%WVD_RC%"=="0" (
  echo The connection helper exited with code %WVD_RC%.
) else (
  echo The connection helper finished. Check the result above.
)
echo.
echo Keep this window open and take a photo of any error shown above.
pause
exit /b %WVD_RC%
