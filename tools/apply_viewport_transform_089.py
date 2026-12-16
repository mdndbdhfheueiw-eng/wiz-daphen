from pathlib import Path
root=Path("_build_source/android-app")
main=root/"app/src/main/java/com/wvdpocket"
tests=root/"app/src/test/java/com/wvdpocket"
tests.mkdir(parents=True,exist_ok=True)
(main/"UpstreamViewportTransform.java").write_text(Path("patches/0.089/UpstreamViewportTransform.java").read_text())
(tests/"UpstreamViewportTransformTest.java").write_text(Path("patches/0.089/UpstreamViewportTransformTest.java").read_text())
gradle=root/"app/build.gradle";g=gradle.read_text()
assert "versionCode 88" in g and "versionName '0.088'" in g
gradle.write_text(g.replace("versionCode 88","versionCode 89").replace("versionName '0.088'","versionName '0.089'"))
validator=Path("_build_source/tools/validate-project.sh");assert validator.is_file()
v=validator.read_text()
v+='\ntest -s "$APP/app/src/main/java/com/wvdpocket/UpstreamViewportTransform.java"\ntest -s "$APP/app/src/test/java/com/wvdpocket/UpstreamViewportTransformTest.java"\n'
validator.write_text(v)
print("Installed explicit 900x1600-to-Android viewport transform; no input dispatch enabled.")
