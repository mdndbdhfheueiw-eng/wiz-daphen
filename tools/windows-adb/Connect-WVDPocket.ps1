# WVD Pocket one-click wireless ADB bootstrapper (Windows PowerShell 5.1+)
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
    Write-Host "格式应为 IP:端口，例如 192.168.1.20:37123" -ForegroundColor Yellow
  }
}
try {
  Write-Host "`nWVD Pocket - 手机无线 ADB 一键接入`n" -ForegroundColor Cyan
  $adb = Join-Path $Root "adb.exe"
  if (-not (Test-Path $adb)) {
    $zip = Join-Path $env:TEMP "platform-tools-latest-windows.zip"
    $extract = Join-Path $env:TEMP ("wvd-platform-tools-" + [guid]::NewGuid().ToString("N"))
    Write-Host "正在从 Google 官方地址下载 Android Platform Tools..."
    Invoke-WebRequest -Uri "https://dl.google.com/android/repository/platform-tools-latest-windows.zip" -OutFile $zip -UseBasicParsing
    Expand-Archive -LiteralPath $zip -DestinationPath $extract -Force
    $downloaded = Join-Path $extract "platform-tools"
    if (-not (Test-Path (Join-Path $downloaded "adb.exe"))) { throw "下载包中没有 adb.exe，停止执行。" }
    Copy-Item -Path (Join-Path $downloaded "*") -Destination $Root -Recurse -Force
    Remove-Item $zip -Force -ErrorAction SilentlyContinue
    Remove-Item $extract -Recurse -Force -ErrorAction SilentlyContinue
  }
  Write-Host "`nADB 版本：" -ForegroundColor Green
  & $adb version
  if ($LASTEXITCODE -ne 0) { throw "ADB 启动失败。" }
  Write-Host "`n请在手机「开发者选项 > 无线调试 > 使用配对码配对设备」页面查看配对 IP 和端口。"
  $pairEndpoint = Read-Endpoint "输入手机显示的配对地址和端口"
  $secure = Read-Host "输入手机当前显示的 6 位配对码（不会写入日志）" -AsSecureString
  $ptr = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($secure)
  try { $pairCode = [Runtime.InteropServices.Marshal]::PtrToStringBSTR($ptr) }
  finally { [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($ptr) }
  if ($pairCode -notmatch '^\d{6}$') { throw "配对码格式不正确；请重新运行程序并输入手机当前显示的 6 位码。" }
  Write-Host "`n正在执行无线配对..."
  $pairCode | & $adb pair $pairEndpoint
  $pairExit = $LASTEXITCODE
  $pairCode = $null
  $secure = $null
  if ($pairExit -ne 0) { throw "ADB 配对未成功（退出码 $pairExit）。请确认手机配对窗口仍打开、配对端口和配对码为当前值。" }
  Write-Host "`n配对成功。现在回到无线调试主页面，查看「IP 地址和端口」（不是刚才的配对端口）。"
  $connectEndpoint = Read-Endpoint "输入手机当前的 IP 地址和端口"
  Write-Host "`n正在连接手机..."
  & $adb connect $connectEndpoint
  if ($LASTEXITCODE -ne 0) { throw "ADB connect 命令失败。" }
  Write-Host "`n设备列表：" -ForegroundColor Cyan
  & $adb devices -l
  if ($LASTEXITCODE -ne 0) { throw "读取设备列表失败。" }
  $devices = & $adb devices
  $online = $devices | Select-String -Pattern '^\S+\s+device$'
  if (-not $online) {
    Write-Host "`n尚未检测到 device 状态。请检查手机是否保持无线调试开启，并确认电脑与手机在同一局域网。" -ForegroundColor Yellow
    throw "未获得 ADB device 状态；不能开始安装或实机测试。"
  }
  Write-Host "`n连接验证通过：ADB 已报告 device 状态。" -ForegroundColor Green
  Write-Host "设备信息已显示在上方。日志位置：$Log"
  Write-Host "此步骤只确认 ADB 连接，不代表 WVD Pocket APK 已安装或游戏控制已验证。"
}
catch {
  Write-Host "`n接入未完成：$($_.Exception.Message)" -ForegroundColor Red
  Write-Host "日志位置：$Log"
}
finally {
  try { Stop-Transcript | Out-Null } catch {}
  Write-Host "`n按任意键关闭窗口..."
  $null = $Host.UI.RawUI.ReadKey("NoEcho,IncludeKeyDown")
}
