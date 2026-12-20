from pathlib import Path
import xml.etree.ElementTree as ET

root = Path("_build_source/android-app")
main = root / "app/src/main"
java = main / "java/com/wvdpocket"
tests = root / "app/src/test/java/com/wvdpocket"
tests.mkdir(parents=True, exist_ok=True)

(java / "AiAssistantHandoffPayload.java").write_text(
    Path("patches/0.095/AiAssistantHandoffPayload.java").read_text(encoding="utf-8"), encoding="utf-8")
(java / "AiAssistantHandoffActivity.java").write_text(
    Path("patches/0.095/AiAssistantHandoffActivity.java").read_text(encoding="utf-8"), encoding="utf-8")
(tests / "AiAssistantHandoffPayloadTest.java").write_text(
    Path("patches/0.095/AiAssistantHandoffPayloadTest.java").read_text(encoding="utf-8"), encoding="utf-8")

home = java / "PocketHomeActivity.java"
h = home.read_text(encoding="utf-8")
needle = '            addCard("Wiki 图鉴", "查看游戏资料与装备词条数据库。", "打开图鉴", () -> launch(WikiCatalogActivity.class));'
assert needle in h, "PocketHomeActivity data tab insertion point missing"
h = h.replace(needle, needle + '\n            addCard("免费 AI 助手分析", "把已采集的 OCR 和运行状态分享给手机上的 ChatGPT / Claude 免费 App。", "打开免费 AI 通道", () -> launch(AiAssistantHandoffActivity.class));')
home.write_text(h, encoding="utf-8")

manifest = main / "AndroidManifest.xml"
ET.register_namespace("android", "http://schemas.android.com/apk/res/android")
tree = ET.parse(manifest)
app = tree.getroot().find("application")
ns = "{http://schemas.android.com/apk/res/android}"
if not any(x.get(ns + "name") == ".AiAssistantHandoffActivity" for x in app.findall("activity")):
    ET.SubElement(app, "activity", {
        ns + "name": ".AiAssistantHandoffActivity",
        ns + "exported": "true"
    })
    filt = ET.SubElement(app.find("activity[@%s='%%s']" % (ns + "name")) if False else app.findall("activity")[-1], "intent-filter")
    ET.SubElement(filt, "action", {ns + "name": "android.intent.action.SEND"})
    ET.SubElement(filt, "category", {ns + "name": "android.intent.category.DEFAULT"})
    ET.SubElement(filt, "data", {ns + "mimeType": "text/plain"})
tree.write(manifest, encoding="utf-8", xml_declaration=True)
ET.parse(manifest)

gradle = root / "app/build.gradle"
g = gradle.read_text(encoding="utf-8")
assert "versionCode 94" in g and "versionName '0.094'" in g, "expected 0.094 base version"
gradle.write_text(g.replace("versionCode 94", "versionCode 95").replace("versionName '0.094'", "versionName '0.095'"), encoding="utf-8")

validator = Path("_build_source/tools/validate-project.sh")
v = validator.read_text(encoding="utf-8")
v = v.replace("versionCode 94", "versionCode 95").replace("versionName '0.094'", "versionName '0.095'")
v += '\ntest -s "$APP/app/src/main/java/com/wvdpocket/AiAssistantHandoffActivity.java"\ntest -s "$APP/app/src/main/java/com/wvdpocket/AiAssistantHandoffPayload.java"\ngrep -q "AiAssistantHandoffActivity" "$APP/app/src/main/AndroidManifest.xml"\ngrep -q "免费 AI 助手分析" "$APP/app/src/main/java/com/wvdpocket/PocketHomeActivity.java"\n'
validator.write_text(v, encoding="utf-8")
print("Installed free-plan ChatGPT/Claude Sharesheet handoff; no API credential or paid API endpoint added.")
