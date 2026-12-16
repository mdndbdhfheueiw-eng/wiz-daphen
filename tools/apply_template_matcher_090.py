from pathlib import Path
root=Path("_build_source/android-app")
main=root/"app/src/main/java/com/wvdpocket"
tests=root/"app/src/test/java/com/wvdpocket"
tests.mkdir(parents=True,exist_ok=True)
(main/"UpstreamTemplateMatcher.java").write_text(Path("patches/0.090/UpstreamTemplateMatcher.java").read_text())
(tests/"UpstreamTemplateMatcherTest.java").write_text(Path("patches/0.090/UpstreamTemplateMatcherTest.java").read_text())
gradle=root/"app/build.gradle";g=gradle.read_text()
assert "versionCode 89" in g and "versionName '0.089'" in g
gradle.write_text(g.replace("versionCode 89","versionCode 90").replace("versionName '0.089'","versionName '0.090'"))
validator=Path("_build_source/tools/validate-project.sh");assert validator.is_file()
v=validator.read_text()
v+='\ntest -s "$APP/app/src/main/java/com/wvdpocket/UpstreamTemplateMatcher.java"\ntest -s "$APP/app/src/test/java/com/wvdpocket/UpstreamTemplateMatcherTest.java"\n'
validator.write_text(v)
print("Installed upstream-compatible grayscale normalized cross-correlation matcher; no input dispatch enabled.")
