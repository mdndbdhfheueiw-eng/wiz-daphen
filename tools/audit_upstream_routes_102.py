import json
from collections import Counter
from pathlib import Path

catalog = json.loads(Path("patches/0.071/quest.json").read_text(encoding="utf-8"))
task_count = len(catalog)
rows = [(task_id, row) for task_id, item in catalog.items() for row in (item.get("_EOT") or [])]
counts = Counter()
unknown = []
for task_id, row in rows:
    if not isinstance(row, list) or len(row) < 2:
        unknown.append((task_id, repr(row), "malformed"))
        continue
    level, destination = str(row[0]).strip(), str(row[1]).strip()
    l, d = level.lower(), destination.lower()
    if not d:
        kind = "UNKNOWN"
    elif l == "town" and d == "world":
        kind = "OPEN_WORLD_MAP"
    elif l == "town" and d == "eot":
        kind = "ENTER_EDGE_OF_TOWN"
    elif l == "worldmap":
        kind = "WORLD_MAP_DESTINATION"
    elif l in ("l1", "l2"):
        kind = "LEVEL_DESTINATION"
    elif "/" in destination or d.endswith("_quit") or "entrance" in d:
        kind = "NAMED_TEMPLATE"
    else:
        kind = "UNKNOWN"
    counts[kind] += 1
    if kind == "UNKNOWN":
        unknown.append((task_id, f"{level} -> {destination}", "unclassified"))
assert task_count == 62, f"Expected 62 imported tasks, got {task_count}"
assert len(rows) == 150, f"Expected 150 route rows, got {len(rows)}"
assert not unknown, "Unclassified route rows: " + repr(unknown[:20])
assert counts["LEVEL_DESTINATION"] > 0, "Expected L1/L2 destinations to be represented separately"
report = {
    "source": "patches/0.071/quest.json",
    "task_count": task_count,
    "route_row_count": len(rows),
    "classification_counts": dict(sorted(counts.items())),
    "unknown_count": len(unknown),
    "execution_enabled": False
}
out = Path("route-audit-0.102.json")
out.write_text(json.dumps(report, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
print(json.dumps(report, ensure_ascii=False, indent=2))
