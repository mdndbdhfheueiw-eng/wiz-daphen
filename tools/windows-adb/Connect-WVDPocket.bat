@echo off
setlocal
title WVD Pocket - One-click Wireless ADB
powershell.exe -NoProfile -ExecutionPolicy Bypass -Command "$ErrorActionPreference='Stop'; try { $p=Join-Path $env:TEMP 'Connect-WVDPocket.ps1'; Invoke-WebRequest -UseBasicParsing -Uri 'https://raw.githubusercontent.com/mdndbdhfheueiw-eng/wiz-daphen/codex/fix-emulator-tcg-smoke-0.093/tools/windows-adb/Connect-WVDPocket.ps1' -OutFile $p; & $p } catch { Write-Host ('启动失败：' + $_.Exception.Message) -ForegroundColor Red; Read-Host '按回车退出' }"
endlocal
