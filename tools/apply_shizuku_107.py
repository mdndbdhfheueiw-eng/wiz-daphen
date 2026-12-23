from pathlib import Path
import re
import xml.etree.ElementTree as ET

root = Path("_build_source/android-app")
main = root / "app/src/main"
java = main / "java/com/wvdpocket"
activity = java / "ShizukuDiagnosticsActivity.java"
activity.write_text(Path("patches/0.107/ShizukuDiagnosticsActivity.java").read_text())

gradle = root / "app/build.gradle"
g = gradle.read_text()
assert "versionCode 106" in g and "versionName '0.106'" in g, "expected 0.106 base"
if "dev.rikka.shizuku:api:13.1.5" not in g:
    match = re.search(r"dependencies\s*\{", g)
    if not match:
        raise SystemExit("Could not locate app dependencies block")
    insert = match.end()
    g = g[:insert] + '\n    implementation "dev.rikka.shizuku:api:13.1.5"\n    implementation "dev.rikka.shizuku:provider:13.1.5"\n' + g[insert:]
g = g.replace("versionCode 106", "versionCode 107").replace("versionName '0.106'", "versionName '0.107'")
gradle.write_text(g)

manifest = main / "AndroidManifest.xml"
ET.register_namespace("android", "http://schemas.android.com/apk/res/android")
tree = ET.parse(manifest)
application = tree.getroot().find("application")
ns = "{http://schemas.android.com/apk/res/android}"
if not any(x.get(ns + "name") == ".ShizukuDiagnosticsActivity" for x in application.findall("activity")):
    application.append(ET.Element("activity", {
        ns + "name": ".ShizukuDiagnosticsActivity",
        ns + "exported": "false"
    }))
if not any(x.get(ns + "name") == "rikka.shizuku.ShizukuProvider" for x in application.findall("provider")):
    application.append(ET.Element("provider", {
        ns + "name": "rikka.shizuku.ShizukuProvider",
        ns + "authorities": "${applicationId}.shizuku",
        ns + "multiprocess": "false",
        ns + "enabled": "true",
        ns + "exported": "true",
        ns + "permission": "android.permission.INTERACT_ACROSS_USERS_FULL"
    }))
tree.write(manifest, encoding="utf-8", xml_declaration=True)

home = java / "PocketHomeActivity.java"
s = home.read_text()
anchor = '            addCard("GPT / Claude 免费账户通道", "通过手机官方应用或浏览器使用你自己的免费额度，不内置 API 密钥。", "打开 AI 协作通道", () -> launch(AssistantBridgeActivity.class));'
replacement = anchor + '\n            addCard("Shizuku 实机连接检查", "只读验证 Binder、授权和 Shell 身份；不会操作游戏。", "运行只读检查", () -> launch(ShizukuDiagnosticsActivity.class));'
if "ShizukuDiagnosticsActivity.class" not in s:
    if anchor not in s:
        raise SystemExit("Could not find PocketHomeActivity insertion point")
    home.write_text(s.replace(anchor, replacement))

validator = Path("_build_source/tools/validate-project.sh")
v = validator.read_text()
v = v.replace("versionCode 106", "versionCode 107").replace("versionName '0.106'", "versionName '0.107'")
validator.write_text(v)
print("Installed Shizuku 13.1.5 read-only diagnostics; no game input is enabled.")
