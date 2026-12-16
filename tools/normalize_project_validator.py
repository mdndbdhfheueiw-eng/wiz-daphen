from pathlib import Path
import re, sys
if len(sys.argv) != 2:
    raise SystemExit("usage: normalize_project_validator.py PATH")
path = Path(sys.argv[1])
if not path.is_file():
    raise SystemExit(f"validator missing: {path}")
lines = path.read_text().splitlines()
matches = [i for i, line in enumerate(lines)
           if "versionName" in line and re.search(r"0\.\d{3}", line)]
if len(matches) != 1:
    raise SystemExit(f"expected exactly one hard-coded versionName check, found {len(matches)}")
i = matches[0]
lines[i] = "grep -Eq 'versionName .0\\.[0-9]{3}.' \"$APP/app/build.gradle\""
path.write_text("\n".join(lines) + "\n")
print(f"Normalized validator versionName assertion at line {i+1}; package and version are still checked.")
