from pathlib import Path
root=Path("_build_source/android-app")
main=root/"app/src/main/java/com/wvdpocket"
tests=root/"app/src/test/java/com/wvdpocket"
tests.mkdir(parents=True,exist_ok=True)
(main/"UpstreamTargetTemplateResolver.java").write_text(Path("patches/0.092/UpstreamTargetTemplateResolver.java").read_text())
(tests/"UpstreamTargetTemplateResolverTest.java").write_text(Path("patches/0.092/UpstreamTargetTemplateResolverTest.java").read_text())
gradle=root/"app/build.gradle";g=gradle.read_text()
assert "versionCode 91" in g and "versionName '0.091'" in g
gradle.write_text(g.replace("versionCode 91","versionCode 92").replace("versionName '0.091'","versionName '0.092'"))
validator=Path("_build_source/tools/validate-project.sh");assert validator.is_file()
v=validator.read_text()
v+='\ntest -s "$APP/app/src/main/java/com/wvdpocket/UpstreamTargetTemplateResolver.java"\ntest -s "$APP/app/src/test/java/com/wvdpocket/UpstreamTargetTemplateResolverTest.java"\n'
validator.write_text(v)
print("Installed manifest-backed target-template resolver; no input dispatch enabled.")
