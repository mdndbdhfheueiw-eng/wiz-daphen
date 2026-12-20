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
where curl.exe >nul 2>nul
if errorlevel 1 (
  echo ERROR: Windows curl.exe was not found. Please send a photo of this window.
  goto :finish_error
)
curl.exe --fail --location --silent --show-error "%WVD_URL%" --output "%WVD_SCRIPT%"
if errorlevel 1 (
  echo ERROR: Could not download the helper script. Check the internet connection.
  goto :finish_error
)
if not exist "%WVD_SCRIPT%" (
  echo ERROR: The helper script file was not created.
  goto :finish_error
)
echo Helper downloaded. Starting it...
powershell.exe -NoProfile -ExecutionPolicy Bypass -File "%WVD_SCRIPT%"
set "WVD_RC=%ERRORLEVEL%"
echo.
if not "%WVD_RC%"=="0" echo The helper reported an error. Read the message above.
if "%WVD_RC%"=="0" echo The helper finished. Check the result above.
:finish
echo.
echo Press any key to close this window.
pause >nul
exit /b %WVD_RC%

:finish_error
set "WVD_RC=1"
goto :finish
