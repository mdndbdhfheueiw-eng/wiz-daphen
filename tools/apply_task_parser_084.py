from pathlib import Path

app = Path("_build_source/android-app/app/src/main")
java = app / "java/com/wvdpocket"
tests = Path("_build_source/android-app/app/src/test/java/com/wvdpocket")
tests.mkdir(parents=True, exist_ok=True)
test_resources = Path("_build_source/android-app/app/src/test/resources")
test_resources.mkdir(parents=True, exist_ok=True)
(test_resources / "quest.json").write_text(Path("patches/0.071/quest.json").read_text())
(java / "UpstreamTaskDefinition.java").write_text(Path("patches/0.084/UpstreamTaskDefinition.java").read_text())
(java / "TaskCatalogActivity.java").write_text(Path("patches/0.084/TaskCatalogActivity.java").read_text())
(tests / "UpstreamTaskDefinitionTest.java").write_text(Path("patches/0.084/UpstreamTaskDefinitionTest.java").read_text())

gradle = Path("_build_source/android-app/app/build.gradle")
g = gradle.read_text()
assert "versionCode 83" in g and "versionName '0.083'" in g, "expected 0.083 base"
g = g.replace("versionCode 83", "versionCode 84").replace("versionName '0.083'", "versionName '0.084'")
if "testImplementation 'org.json:json:20240303'" not in g:
    g += "\ndependencies { testImplementation 'org.json:json:20240303' }\n"
gradle.write_text(g)

validator = Path("_build_source/tools/validate-project.sh")
v = validator.read_text().replace("versionCode 83", "versionCode 84").replace("versionName '0.083'", "versionName '0.084'")
validator.write_text(v)

assert (app / "assets/quest.json").is_file(), "upstream quest catalogue asset missing"
import json
catalog = json.loads(Path("patches/0.071/quest.json").read_text())
target_count = sum(len(v.get("_TARGETINFOLIST", [])) for v in catalog.values())
route_count = sum(len(v.get("_EOT", [])) for v in catalog.values())
callback_count = sum(bool(v.get("_SPECIALJUNK") and v.get("_SPECIALJUNK_CALLBACK")) for v in catalog.values())
assert len(catalog) == 62 and target_count == 168 and route_count == 150 and callback_count == 2
print("Upstream task catalogue structure validated: 62 tasks, 168 targets, 150 route steps, 2 callbacks.")
