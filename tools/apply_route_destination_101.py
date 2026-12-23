from pathlib import Path

root = Path("_build_source/android-app")
main = root / "app/src/main/java/com/wvdpocket"
tests = root / "app/src/test/java/com/wvdpocket"
tests.mkdir(parents=True, exist_ok=True)
(main / "UpstreamRouteDestination.java").write_text(
    Path("patches/0.101/UpstreamRouteDestination.java").read_text()
)
(tests / "UpstreamRouteDestinationTest.java").write_text(
    Path("patches/0.101/UpstreamRouteDestinationTest.java").read_text()
)
gradle = root / "app/build.gradle"
g = gradle.read_text()
assert "versionCode 100" in g and "versionName '0.100'" in g, "expected 0.100 base"
gradle.write_text(g.replace("versionCode 100", "versionCode 101").replace("versionName '0.100'", "versionName '0.101'"))
validator = Path("_build_source/tools/validate-project.sh")
v = validator.read_text().replace("versionCode 100", "versionCode 101").replace("versionName '0.100'", "versionName '0.101'")
validator.write_text(v)
print("Installed upstream route destination semantics 0.101.")
