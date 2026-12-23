# WVD Pocket task migration — 0.100: floor-check alternatives

The pinned upstream quest catalogue contains nine `_FloorCheck` fields:
- eight are single template names;
- one (`FFXI-4f`) is an ordered two-template alternative list: `FFXI/stair_zone4`, `FFXI/stair_zone3`.

This patch parses both documented forms, preserves the alternative order, and exposes exact template-name acceptance for a separately verified image matcher. It rejects non-string alternatives, empty lists, and malformed values.

This does not perform OCR/template matching, open a map, or trigger movement. A match is observation evidence only; `mayDispatch()` remains false.
