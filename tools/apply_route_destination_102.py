from pathlib import Path
root = Path("_build_source/android-app")
main = root / "app/src/main/java/com/wvdpocket"
tests = root / "app/src/test/java/com/wvdpocket"
tests.mkdir(parents=True, exist_ok=True)
(main / "UpstreamRouteDestination.java").write_text(Path("patches/0.102/UpstreamRouteDestination.java").read_text())
(tests / "UpstreamRouteDestinationTest.java").write_text(Path("patches/0.102/UpstreamRouteDestinationTest.java").read_text())
gradle = root / "app/build.gradle"
g = gradle.read_text()
assert "versionCode 101" in g and "versionName '0.101'" in g, "expected 0.101 base"
gradle.write_text(g.replace("versionCode 101", "versionCode 102").replace("versionName '0.101'", "versionName '0.102'"))
validator = Path("_build_source/tools/validate-project.sh")
v = validator.read_text().replace("versionCode 101", "versionCode 102").replace("versionName '0.101'", "versionName '0.102'")
validator.write_text(v)
print("Installed conservative route destination semantics 0.102.")
