from pathlib import Path
import json

SOURCE_COMMIT = "10788dd0ed2c78e4d2df4931df7cdb4cbfaf30d8"
CATALOG = Path("patches/0.094/quest.json")
assert CATALOG.is_file(), "latest upstream quest.json missing"
catalog = json.loads(CATALOG.read_text(encoding="utf-8"))
task_count = len(catalog)
target_count = sum(len(v.get("_TARGETINFOLIST", [])) for v in catalog.values())
route_count = sum(len(v.get("_EOT", [])) for v in catalog.values())
callback_count = sum(bool(v.get("_SPECIALJUNK") and v.get("_SPECIALJUNK_CALLBACK")) for v in catalog.values())
assert (task_count, target_count, route_count, callback_count) == (63, 170, 153, 2), (
    task_count, target_count, route_count, callback_count
)

root = Path("_build_source/android-app/app")
asset = root / "src/main/assets/quest.json"
asset.parent.mkdir(parents=True, exist_ok=True)
asset.write_text(CATALOG.read_text(encoding="utf-8"), encoding="utf-8")
resources = root / "src/test/resources"
resources.mkdir(parents=True, exist_ok=True)
for name in ("quest.json", "quest-target-info-test.json"):
    (resources / name).write_text(CATALOG.read_text(encoding="utf-8"), encoding="utf-8")

# Update the count assertions against the pinned, refreshed upstream snapshot.
test_dir = root / "src/test/java/com/wvdpocket"
replacements = {
    "UpstreamTaskDefinitionTest.java": {
        "assertEquals(62, parsed.size());": "assertEquals(63, parsed.size());",
        "assertEquals(168, targetCount);": "assertEquals(170, targetCount);",
        "assertEquals(150, routeCount);": "assertEquals(153, routeCount);",
    },
    "UpstreamTargetInfoTest.java": {
        "assertEquals(62,tasks.size());assertEquals(168,count);": "assertEquals(63,tasks.size());assertEquals(170,count);",
    },
    "UpstreamTargetTemplateResolverTest.java": {
        "assertEquals(168,count);": "assertEquals(170,count);",
    },
    "UpstreamTemplatePackTest.java": {
        "2b4ac9e3472fa969788914af7f439b68aed54f9c": SOURCE_COMMIT,
        "assertEquals(743,pack.size());assertEquals(17642812L,pack.getTotalBytes());":
            "assertEquals(748,pack.size());assertEquals(17737094L,pack.getTotalBytes());",
    },
}
for filename, mapping in replacements.items():
    path = test_dir / filename
    if not path.is_file():
        raise SystemExit(f"missing expected test: {path}")
    content = path.read_text(encoding="utf-8")
    for old, new in mapping.items():
        if old not in content:
            raise SystemExit(f"expected assertion not found in {filename}: {old}")
        content = content.replace(old, new)
    path.write_text(content, encoding="utf-8")

gradle = root / "build.gradle"
g = gradle.read_text(encoding="utf-8")
assert "versionCode 93" in g and "versionName '0.093'" in g, "expected 0.093 base version"
gradle.write_text(g.replace("versionCode 93", "versionCode 94").replace("versionName '0.093'", "versionName '0.094'"), encoding="utf-8")

validator = Path("_build_source/tools/validate-project.sh")
v = validator.read_text(encoding="utf-8")
v = v.replace("versionCode 93", "versionCode 94").replace("versionName '0.093'", "versionName '0.094'")
validator.write_text(v, encoding="utf-8")

print(f"Refreshed upstream snapshot {SOURCE_COMMIT}: {task_count} tasks, {target_count} target points, {route_count} routes, {callback_count} callbacks.")
