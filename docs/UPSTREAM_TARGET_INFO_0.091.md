# WVD Pocket 0.091 — TargetInfo semantics

Ports the desktop TargetInfo behavior used by _TARGETINFOLIST:
- Default swipe sequence and all four localized directions (左上/右上/右下/左下).
- Custom swipe arrays, including explicit null/no-swipe entries.
- ROI rectangles and chest-specific excluded screen bands.
- Two-number point ROIs for position/stair checks.
- Special detector classification for position, harken/Bharken, stair_* and ordinary image templates.
- Harken floor-template references are preserved.

This is a data/decision adapter only. It does not click, swipe, advance a route, or claim successful target recognition. Swipe coordinates remain in upstream 900x1600 space and must pass through a calibrated viewport transform and post-action verification before any future execution.
