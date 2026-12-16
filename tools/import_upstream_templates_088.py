from pathlib import Path
import hashlib, json, shutil, sys, subprocess
SOURCE_COMMIT = "2b4ac9e3472fa969788914af7f439b68aed54f9c"
source = Path(sys.argv[1]).resolve() if len(sys.argv) > 1 else Path("_upstream_wvd").resolve()
actual_commit = subprocess.check_output(["git", "-C", str(source), "rev-parse", "HEAD"], text=True).strip()
assert actual_commit == SOURCE_COMMIT, f"unexpected upstream commit: {actual_commit}"
image_root = source / "resources/images"
assert image_root.is_dir(), "upstream image directory missing"
files = sorted(p for p in image_root.rglob("*.png") if p.is_file())
total = sum(p.stat().st_size for p in files)
assert len(files) == 743, f"expected 743 upstream PNGs, got {len(files)}"
assert total == 17642812, f"unexpected upstream image byte count: {total}"
app = Path("_build_source/android-app/app/src/main")
asset_root = app / "assets/upstream"
if asset_root.exists():
    shutil.rmtree(asset_root)
(asset_root / "images").mkdir(parents=True, exist_ok=True)
shutil.copytree(image_root, asset_root / "images", dirs_exist_ok=True)
license_path = source / "LICENSE"
assert license_path.is_file(), "upstream GPL license missing"
shutil.copy2(license_path, asset_root / "LICENSE-GPL-3.0.txt")
entries = []
for path in files:
    data = path.read_bytes()
    rel = path.relative_to(image_root).as_posix()
    entries.append({"path": rel, "size_bytes": len(data), "sha256": hashlib.sha256(data).hexdigest()})
manifest = {
    "schema_version": 1,
    "source_repository": "https://github.com/arnold2957/wvd",
    "source_commit": SOURCE_COMMIT,
    "license": "GPL-3.0",
    "image_count": len(entries),
    "total_bytes": total,
    "files": entries
}
payload = json.dumps(manifest, ensure_ascii=False, separators=(",", ":")) + "\n"
(asset_root / "template-manifest.json").write_text(payload, encoding="utf-8")
# app points to app/src/main; Gradle test resources belong beside main, not inside it.
test_resources = app.parent / "test/resources"
test_resources.mkdir(parents=True, exist_ok=True)
(test_resources / "upstream-template-manifest.json").write_text(payload, encoding="utf-8")
# Verify every copied image against the generated manifest before the APK build.
for entry in entries:
    copied = asset_root / "images" / entry["path"]
    assert copied.is_file() and copied.stat().st_size == entry["size_bytes"]
print(f"Imported {len(entries)} pinned GPL-3.0 upstream PNG templates ({total} bytes), commit {SOURCE_COMMIT}.")
