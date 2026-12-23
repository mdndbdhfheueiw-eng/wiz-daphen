# WVD Pocket task migration — 0.099: return-to-town flow

Upstream README documents `_RTT` as:
`[city template name, optional swipe instruction, optional fallback/key coordinate]`.

This patch adds a typed parser that:
- requires a non-empty city template;
- accepts the documented optional swipe only through the existing strict allow-listed swipe parser;
- validates the optional coordinate as exactly two integer source-space values in 0..2000;
- rejects malformed shapes, unsupported input commands, and out-of-range coordinates;
- preserves the parsed swipe as inert metadata and never dispatches it.

This is parser coverage, not a completed return-to-town action. The Android executor still needs template detection, calibrated coordinate transformation, state confirmation, and post-action verification. No task is made executable by this patch.
