@echo off
setlocal
title WVD Pocket - Wireless ADB Setup
echo.
echo ==========================================
echo   WVD Pocket - Wireless ADB Setup
echo ==========================================
echo.
echo Downloading the connection helper...
set "SCRIPT=%TEMP%\Connect-WVDPocket.ps1"
powershell.exe -NoProfile -ExecutionPolicy Bypass -NoExit -Command "& { try { Invoke-WebRequest -UseBasicParsing -Uri 'https://raw.githubusercontent.com/mdndbdhfheueiw-eng/wiz-daphen/codex/fix-emulator-tcg-smoke-0.093/tools/windows-adb/Connect-WVDPocket.ps1' -OutFile '%SCRIPT%'; if (!(Test-Path '%SCRIPT%')) { throw 'Helper download did not create the script.' }; & '%SCRIPT%' } catch { Write-Host ('Launcher failed: ' + $_.Exception.Message) -ForegroundColor Red; Read-Host 'Press Enter to close' } }"
endlocal
