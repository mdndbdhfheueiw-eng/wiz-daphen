import json
from collections import Counter
from pathlib import Path

catalog=json.loads(Path("mobile-port/catalog/quest.json").read_text(encoding="utf-8"))
counts=Counter()
unknown=[]
total=0
for task_id,item in catalog.items():
    for row in item.get("_TARGETINFOLIST",[]):
        total+=1
        if not isinstance(row,list) or not row or not isinstance(row[0],str) or not row[0].strip():
            unknown.append((task_id,repr(row),"malformed")); continue
        token=row[0].strip()
        lower=token.lower()
        basename=lower.rsplit("/",1)[-1]
        if lower=="position": kind="POSITION"
        elif lower in ("harken","bharken"): kind="HARKEN"
        elif basename.startswith("stair"): kind="STAIR"
        elif lower=="chest_auto": kind="AUTO_CHEST"
        elif lower=="mark_auto": kind="AUTO_MARK"
        elif lower=="leavedung": kind="LEAVE_DUNGEON"
        elif lower=="stay": kind="STAY"
        elif token: kind="TEMPLATE"
        else: kind="UNKNOWN"
        counts[kind]+=1
        if kind=="UNKNOWN": unknown.append((task_id,token,"unclassified"))
assert len(catalog)==62, f"Expected 62 tasks, got {len(catalog)}"
assert total==168, f"Expected 168 target rows, got {total}"
assert not unknown, "Unknown target rows: "+repr(unknown[:20])
report={"source":"mobile-port/catalog/quest.json","task_count":len(catalog),
        "target_point_count":total,"classification_counts":dict(sorted(counts.items())),
        "unknown_count":len(unknown),"execution_enabled":False}
Path("target-audit-0.103.json").write_text(json.dumps(report,ensure_ascii=False,indent=2)+"\n",encoding="utf-8")
print(json.dumps(report,ensure_ascii=False,indent=2))
