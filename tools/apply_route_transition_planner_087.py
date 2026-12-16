from pathlib import Path
root=Path("_build_source/android-app")
main=root/"app/src/main/java/com/wvdpocket"
tests=root/"app/src/test/java/com/wvdpocket"
tests.mkdir(parents=True,exist_ok=True)
(main/"UpstreamRouteTransitionPlanner.java").write_text(Path("patches/0.087/UpstreamRouteTransitionPlanner.java").read_text())
(tests/"UpstreamRouteTransitionPlannerTest.java").write_text(Path("patches/0.087/UpstreamRouteTransitionPlannerTest.java").read_text())
gradle=root/"app/build.gradle";g=gradle.read_text()
assert "versionCode 86" in g and "versionName '0.086'" in g
gradle.write_text(g.replace("versionCode 86","versionCode 87").replace("versionName '0.086'","versionName '0.087'"))
validator=Path("_build_source/tools/validate-project.sh");assert validator.is_file()
v=validator.read_text();assert "versionCode 86" in v and "versionName '0.086'" in v
v=v.replace("versionCode 86","versionCode 87").replace("versionName '0.086'","versionName '0.087'")
v+='\ntest -s "$APP/app/src/main/java/com/wvdpocket/UpstreamRouteTransitionPlanner.java"\ntest -s "$APP/app/src/test/java/com/wvdpocket/UpstreamRouteTransitionPlannerTest.java"\n'
validator.write_text(v)
print("Installed verified-screen route transition planner; input dispatch remains disabled.")
