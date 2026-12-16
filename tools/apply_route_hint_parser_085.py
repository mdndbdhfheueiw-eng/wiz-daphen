from pathlib import Path
root = Path("_build_source/android-app")
main = root / "app/src/main/java/com/wvdpocket"
tests = root / "app/src/test/java/com/wvdpocket"
tests.mkdir(parents=True, exist_ok=True)
(main / "UpstreamTaskDefinition.java").write_text(Path("patches/0.085/UpstreamTaskDefinition.java").read_text())
(main / "UpstreamRouteHintParser.java").write_text(Path("patches/0.085/UpstreamRouteHintParser.java").read_text())
(tests / "UpstreamRouteHintParserTest.java").write_text(Path("patches/0.085/UpstreamRouteHintParserTest.java").read_text())
gradle = root / "app/build.gradle"
g = gradle.read_text()
assert "versionCode 84" in g and "versionName '0.084'" in g, "expected 0.084 base"
gradle.write_text(g.replace("versionCode 84", "versionCode 85").replace("versionName '0.084'", "versionName '0.085'"))
validator = Path("_build_source/tools/validate-project.sh")
assert validator.is_file(), f"project validator missing: {validator}"
v = validator.read_text()
assert "versionCode 84" in v and "versionName '0.084'" in v, "expected 0.084 validator baseline"
v = v.replace("versionCode 84", "versionCode 85").replace("versionName '0.084'", "versionName '0.085'")
v += '\ntest -s "$APP/app/src/main/java/com/wvdpocket/UpstreamRouteHintParser.java"\ntest -s "$APP/app/src/test/java/com/wvdpocket/UpstreamRouteHintParserTest.java"\n'
validator.write_text(v)
print("Installed inert route-hint parser; no input dispatch is enabled.")
