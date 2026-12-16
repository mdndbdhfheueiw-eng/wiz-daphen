# WVD Pocket 0.089 — Android viewport calibration

Upstream ScreenShot normalizes the desktop emulator frame to 900x1600 (and transposes a landscape capture when it detects 900x1600 before normalization). This patch introduces an explicit transform from that canonical space into a measured Android game viewport.

The transform requires capture dimensions and a caller-supplied viewport rectangle. It enforces bounds and near-uniform scale, rejects aspect-ratio stretching, maps points/ROIs/swipe endpoints, and never assumes the whole phone screen is the game viewport. mayDispatch remains false.

This is a coordinate-normalization primitive only. The app still needs a real frame-based viewport detector/calibration flow, the upstream template matcher, an authorized input adapter and post-action verification before it can control the game.
