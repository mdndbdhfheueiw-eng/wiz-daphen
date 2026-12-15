from pathlib import Path

app = Path("_build_source/android-app/app/src/main")
java = app / "java/com/wvdpocket"
tests = Path("_build_source/android-app/app/src/test/java/com/wvdpocket")
tests.mkdir(parents=True, exist_ok=True)
(java / "UpstreamTaskDefinition.java").write_text(Path("patches/0.084/UpstreamTaskDefinition.java").read_text())
(java / "TaskCatalogActivity.java").write_text(Path("patches/0.084/TaskCatalogActivity.java").read_text())
(tests / "UpstreamTaskDefinitionTest.java").write_text(Path("patches/0.084/UpstreamTaskDefinitionTest.java").read_text())

gradle = Path("_build_source/android-app/app/build.gradle")
g = gradle.read_text()
assert "versionCode 83" in g and "versionName '0.083'" in g, "expected 0.083 base"
gradle.write_text(g.replace("versionCode 83", "versionCode 84").replace("versionName '0.083'", "versionName '0.084'"))

validator = Path("_build_source/tools/validate-project.sh")
v = validator.read_text().replace("versionCode 83", "versionCode 84").replace("versionName '0.083'", "versionName '0.084'")
validator.write_text(v)

assert (app / "assets/quest.json").is_file(), "upstream quest catalogue asset missing"
print("Upstream task definition parser 0.084 installed.")
