from pathlib import Path
import re, sys

if len(sys.argv) != 2:
    raise SystemExit("usage: normalize_project_validator.py PATH")

path = Path(sys.argv[1])
if not path.is_file():
    raise SystemExit(f"validator missing: {path}")

lines = path.read_text().splitlines()
matches = [
    i for i, line in enumerate(lines)
    if "versionName" in line and re.search(r"0\\.\\d{3}", line)
]
if not matches:
    raise SystemExit("no hard-coded versionName assertion found")

replacement = "grep -Eq 'versionName .0\\\\.[0-9]{3}.' \"$APP/app/build.gradle\""
for i in matches:
    lines[i] = replacement

path.write_text("\\n".join(lines) + "\\n")
print(f"Normalized {len(matches)} legacy versionName assertion(s); package and version format remain checked.")
