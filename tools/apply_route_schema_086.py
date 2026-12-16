from pathlib import Path
root=Path("_build_source/android-app")
main=root/"app/src/main/java/com/wvdpocket"
tests=root/"app/src/test/java/com/wvdpocket"
tests.mkdir(parents=True,exist_ok=True)
(main/"UpstreamRouteSchema.java").write_text(Path("patches/0.086/UpstreamRouteSchema.java").read_text())
(tests/"UpstreamRouteSchemaTest.java").write_text(Path("patches/0.086/UpstreamRouteSchemaTest.java").read_text())
gradle=root/"app/build.gradle";g=gradle.read_text()
assert "versionCode 85" in g and "versionName '0.085'" in g
gradle.write_text(g.replace("versionCode 85","versionCode 86").replace("versionName '0.085'","versionName '0.086'"))
validator=Path("_build_source/tools/validate-project.sh");assert validator.is_file()
v=validator.read_text();assert "versionCode 85" in v and "versionName '0.085'" in v
v=v.replace("versionCode 85","versionCode 86").replace("versionName '0.085'","versionName '0.086'")
v+='\ntest -s "$APP/app/src/main/java/com/wvdpocket/UpstreamRouteSchema.java"\ntest -s "$APP/app/src/test/java/com/wvdpocket/UpstreamRouteSchemaTest.java"\n'
validator.write_text(v)
print("Installed typed route-row schema; no route input dispatch enabled.")
