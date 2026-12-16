# WVD Pocket 0.090 — Android template matching

Ports the upstream visual decision primitive: grayscale normalized cross-correlation equivalent in intent to OpenCV TM_CCOEFF_NORMED, with the upstream 0.80 acceptance threshold.

Implementation:
- Accepts Android Bitmap or raw ARGB buffers.
- Supports bounded ROIs and returns frame-coordinate match rectangle/center plus confidence.
- Uses coarse sampled search and full-resolution local refinement to control CPU cost.
- Rejects invalid buffers, out-of-bounds ROIs, oversized templates, low-variance frames and flat templates.
- No taps, swipes, task advancement or automatic game control are enabled by this class.

The matcher must next be benchmarked against the imported 743 real templates and recorded game frames on target Android hardware. Confidence threshold and sampling parameters may require tuning. It is not yet proof of reliable game-state recognition.
