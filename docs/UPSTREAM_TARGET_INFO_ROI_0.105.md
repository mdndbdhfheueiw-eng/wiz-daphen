# TargetInfo ROI parity — 0.105

## Upstream behavior confirmed
The pinned desktop source `src/script.py` defines `TargetInfo.roi` and `CutRoI`:
- The first rectangle is the crop/main rectangle.
- Remaining rectangles are masked (painted black) before the crop.
- For a chest target with null ROI, desktop creates a full-frame main rectangle and appends six HUD exclusions once.
- For a chest target with the literal `default`, desktop creates the seven default rectangles and then appends six more HUD exclusions. This yields 13 rectangles (one main + twelve exclusions).
- For an explicit chest ROI rectangle list, desktop appends the six HUD exclusions to that list.

## 0.105 correction
The Android parser previously routed chest/null through the chest/default helper and incorrectly created 13 rectangles. It now produces seven rectangles for chest/null, and keeps 13 only for chest/"default". The parsed structure exposes `mainRectangle` and `excludedRectangles` explicitly so downstream image processing cannot confuse the crop with masks.

## Tests
Added checks for chest/null, chest/"default", and explicit chest ROI, while preserving the full-catalogue 62-task/168-target parse test and the 0.104 swipe-bound tests.

## Safety boundary
This is data interpretation only. It does not crop live screenshots, run template matching, or dispatch input. The Android image-processing adapter remains to be connected and verified against recorded frames.
