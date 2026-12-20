from pathlib import Path
root=Path("_build_source/android-app")
main=root/"app/src/main/java/com/wvdpocket"
tests=root/"app/src/test/java/com/wvdpocket"
tests.mkdir(parents=True,exist_ok=True)
for name in ["ItemIdentityResolver.java","WikiCatalogStore.java","FarmPlanActivity.java","LocalLearningDbHelper.java"]:
    (main/name).write_text(Path("patches/0.093/"+name).read_text())
(tests/"ItemIdentityResolverTest.java").write_text(Path("patches/0.093/ItemIdentityResolverTest.java").read_text())
gradle=root/"app/build.gradle"
g=gradle.read_text()
assert "versionCode 92" in g and "versionName '0.092'" in g
gradle.write_text(g.replace("versionCode 92","versionCode 93").replace("versionName '0.092'","versionName '0.093'"))
validator=Path("_build_source/tools/validate-project.sh")
v=validator.read_text()
v+='\ntest -s "$APP/app/src/main/java/com/wvdpocket/ItemIdentityResolver.java"\ntest -s "$APP/app/src/test/java/com/wvdpocket/ItemIdentityResolverTest.java"\ngrep -q "DB_VERSION=7" "$APP/app/src/main/java/com/wvdpocket/LocalLearningDbHelper.java"\ngrep -q "wiki_item_aliases" "$APP/app/src/main/java/com/wvdpocket/LocalLearningDbHelper.java"\ngrep -q "识别名称并匹配图鉴" "$APP/app/src/main/java/com/wvdpocket/FarmPlanActivity.java"\n'
validator.write_text(v)
print("Installed name-first identity resolver, confirmed-alias migration and farm-target UI.")
