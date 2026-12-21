from pathlib import Path
import xml.etree.ElementTree as ET

root = Path("_build_source/android-app/app/src/main")
java = root / "java/com/wvdpocket"
(java / "AssistantBridgeActivity.java").write_text(
    Path("patches/0.094/AssistantBridgeActivity.java").read_text()
)
home = java / "PocketHomeActivity.java"
s = home.read_text()
anchor = '            addCard("旧版工具入口", "保留原有功能作为迁移过渡入口。", "打开旧版工具", () -> launch(MainActivity.class));'
replacement = anchor + '\n            addCard("GPT / Claude 免费账户通道", "通过手机官方应用或浏览器使用你自己的免费额度，不内置 API 密钥。", "打开 AI 协作通道", () -> launch(AssistantBridgeActivity.class));'
if "AssistantBridgeActivity.class" not in s:
    if anchor not in s:
        raise SystemExit("Could not find settings insertion point in PocketHomeActivity")
    home.write_text(s.replace(anchor, replacement))
manifest = root / "AndroidManifest.xml"
ET.register_namespace("android", "http://schemas.android.com/apk/res/android")
tree = ET.parse(manifest)
node = tree.getroot().find("application")
ns = "{http://schemas.android.com/apk/res/android}"
if not any(a.get(ns+"name") == ".AssistantBridgeActivity" for a in node.findall("activity")):
    activity = ET.Element("activity", {ns+"name": ".AssistantBridgeActivity", ns+"exported": "false"})
    node.append(activity)
tree.write(manifest, encoding="utf-8", xml_declaration=True)
gradle = Path("_build_source/android-app/app/build.gradle")
g = gradle.read_text()
g = g.replace("versionCode 93", "versionCode 94").replace("versionName '0.093'", "versionName '0.094'")
gradle.write_text(g)
