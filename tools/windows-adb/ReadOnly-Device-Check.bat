@echo off
setlocal EnableExtensions
title WVD Pocket - Read-only device check
color 0B
echo.
echo ==========================================
echo   WVD Pocket - READ-ONLY DEVICE CHECK
echo ==========================================
echo.
echo This tool only reads device information and captures screenshots.
echo It does NOT tap, swipe, install, launch games, or change settings.
echo.
set "WVD_SCRIPT=%TEMP%\WVDPocket-ReadOnly-Device-Check.ps1"
set "WVD_URL=https://raw.githubusercontent.com/mdndbdhfheueiw-eng/wiz-daphen/codex/fix-emulator-tcg-smoke-0.093/tools/windows-adb/ReadOnly-Device-Check.ps1"
where curl.exe >nul 2>nul
if errorlevel 1 (
  echo ERROR: Windows curl.exe was not found.
  goto :finish
)
echo Downloading read-only checker...
curl.exe --fail --location --silent --show-error "%WVD_URL%" --output "%WVD_SCRIPT%"
if errorlevel 1 (
  echo ERROR: Download failed. Check the internet connection.
  goto :finish
)
if not exist "%WVD_SCRIPT%" (
  echo ERROR: The checker file was not created.
  goto :finish
)
powershell.exe -NoProfile -ExecutionPolicy Bypass -File "%WVD_SCRIPT%"
:finish
echo.
echo Press any key to close this window.
pause >nul
