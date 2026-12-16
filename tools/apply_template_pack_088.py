from pathlib import Path
root=Path("_build_source/android-app")
main=root/"app/src/main/java/com/wvdpocket"
tests=root/"app/src/test/java/com/wvdpocket"
tests.mkdir(parents=True,exist_ok=True)
(main/"UpstreamTemplatePack.java").write_text(Path("patches/0.088/UpstreamTemplatePack.java").read_text())
(tests/"UpstreamTemplatePackTest.java").write_text(Path("patches/0.088/UpstreamTemplatePackTest.java").read_text())
gradle=root/"app/build.gradle";g=gradle.read_text()
assert "versionCode 87" in g and "versionName '0.087'" in g
gradle.write_text(g.replace("versionCode 87","versionCode 88").replace("versionName '0.087'","versionName '0.088'"))
validator=Path("_build_source/tools/validate-project.sh");assert validator.is_file()
v=validator.read_text();assert "versionCode 87" in v and "versionName '0.087'" in v
v=v.replace("versionCode 87","versionCode 88").replace("versionName '0.087'","versionName '0.088'")
v+='\ntest -s "$APP/app/src/main/java/com/wvdpocket/UpstreamTemplatePack.java"\ntest -s "$APP/app/src/main/assets/upstream/template-manifest.json"\ntest -s "$APP/app/src/main/assets/upstream/LICENSE-GPL-3.0.txt"\n'
validator.write_text(v)
print("Installed verified upstream template pack loader.")
