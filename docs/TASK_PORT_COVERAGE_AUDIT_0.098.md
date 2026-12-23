# WVD Pocket upstream task coverage audit — 0.098

Source: `mobile-port/catalog/quest.json`, imported from the pinned upstream WVD quest catalogue.

## Catalogue integrity

- Task definitions: 62
- Task types: 47 dungeon, 15 quest
- Target rows: 168
- Route rows: 150
- Tasks with `_TARGETINFOLIST`: 47
- Tasks with `_EOT`: 48
- `_FloorCheck`: 9
- `_RTT`: 13
- `_SPECIALJUNK` + `_SPECIALJUNK_CALLBACK`: 2 paired callback definitions
- `_TIPS`: 14
- `_SPECIALDIALOGOPTION`: 0 in this pinned catalogue
- `_SPECIALFORCESTOPINGSYMBOL`: 0 in this pinned catalogue

## Target token inventory

| Token | Count | Android mapping |
|---|---:|---|
| `position` | 82 | 0.097 semantic map-position target; no dispatch |
| `chest` | 25 | template candidate; chest state machine still required |
| `harken` | 14 | Harken template/search target |
| `chest_auto` | 15 | automatic chest panel; button availability required |
| `mark_auto` | 3 | automatic marker navigation panel; button availability required |
| `leaveDung` | 5 | dungeon exit panel; applicability and result confirmation required |
| `stair_*` family | 13 | floor-transition template family |
| Other named/path targets | 11 | template or unsupported target until individually mapped |

The remaining named/path targets include `Bharken`, `Bharken2`, `FFXI/stair_zone4`, `SSC/SSC_quit`, `LBC/LBC_quit`, `GHB/GHB_quit`, `DOW_quit`, and `DOS_quit`. They are not to be treated as screen coordinates or shell commands.

## Special-junk callbacks

The two actual callback edges are:
- `shiphold-find` → item `fairy` → `shiphold-fairy`
- `fortress-B8F_entrance` → item `fairy` → `fortress-B8F_trap`

0.098 validates callback existence and rejects missing/self-referencing edges. It does not switch tasks; reliable inventory OCR and a persisted transition transaction are still missing.

## Route inventory

The 150 route rows are preserved by the typed route parser. Their destination names include town/world-map, floor/area names, and dungeon entry references. Optional legacy swipe strings remain inert hints and must be converted through calibrated Android viewport coordinates before any future dispatch.

## What “complete migration” means here

The JSON catalogue and its 168 target rows / 150 route rows are imported. Parser and semantic metadata layers exist. This does **not** mean all tasks are executable.

Outstanding implementation classes include:
- actual screenshot-driven template matching and target disambiguation for every target token;
- map open/close, floor detection, grid coordinate calibration, map panning and target confirmation;
- chest open/result screen handling and special-junk inventory OCR;
- task callback switching and persistence;
- route transitions for all area/dungeon destinations;
- combat, dialog, loot, return-to-town, and failure/recovery state machines;
- per-task fixtures proving expected post-action screen states.

No route or target in this audit is authorized to dispatch input.
