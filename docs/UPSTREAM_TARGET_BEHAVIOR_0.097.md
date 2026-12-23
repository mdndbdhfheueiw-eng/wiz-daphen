# WVD Pocket task migration — 0.097

## Desktop behavior mapping added
This patch classifies the target tokens used by upstream `src/script.py` and `quest.json` into:
- `position`: map-position cursor target;
- `harken` / `Bharken`: Harken search target;
- `stair_*`: floor-transition template target;
- `chest_auto`: automatic chest-search panel action;
- `mark_auto`: automatic marker-pathfinding panel action;
- `leaveDung`: direct dungeon-exit panel action;
- other named target tokens: template-based detector candidates.

The two automatic panel actions and direct exit require explicit button-availability evidence. This preserves the upstream distinction between ordinary image templates and UI automation controls.

## Safety boundary
This is a semantic classification layer only. `mayDispatch` remains false for every target. It does not tap the map, open chests, leave a dungeon, or claim that the target is executable. The next porting step must implement each detector against the imported image templates and prove post-action screen changes before enabling any input.
