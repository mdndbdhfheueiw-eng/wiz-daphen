from pathlib import Path
root=Path("_build_source/android-app")
main=root/"app/src/main/java/com/wvdpocket"
tests=root/"app/src/test/java/com/wvdpocket"
tests.mkdir(parents=True,exist_ok=True)
(main/"UpstreamTargetInfo.java").write_text(Path("patches/0.091/UpstreamTargetInfo.java").read_text())
(tests/"UpstreamTargetInfoTest.java").write_text(Path("patches/0.091/UpstreamTargetInfoTest.java").read_text())
(testResources:=root/"app/src/test/resources").mkdir(parents=True,exist_ok=True)
(testResources/"quest-target-info-test.json").write_text(Path("patches/0.071/quest.json").read_text())
gradle=root/"app/build.gradle";g=gradle.read_text()
assert "versionCode 90" in g and "versionName '0.090'" in g
gradle.write_text(g.replace("versionCode 90","versionCode 91").replace("versionName '0.090'","versionName '0.091'"))
validator=Path("_build_source/tools/validate-project.sh");assert validator.is_file()
v=validator.read_text()
v+='\ntest -s "$APP/app/src/main/java/com/wvdpocket/UpstreamTargetInfo.java"\ntest -s "$APP/app/src/test/java/com/wvdpocket/UpstreamTargetInfoTest.java"\n'
validator.write_text(v)
print("Installed typed desktop TargetInfo semantics; no gesture dispatch enabled.")
