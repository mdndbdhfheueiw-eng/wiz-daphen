# WVD Pocket 0.086 — Typed legacy route schema

Adds a typed, lossless view over each imported _EOT route row. Field 0 remains the route level; field 1 remains a destination/map/template key, not an input opcode. Every optional field is retained in order and classified as COMMAND_HINT, TEMPLATE_REFERENCE, COORDINATE_SPEC or OTHER.

The parser preserves unknown values, exposes template references and coordinate arrays, and recognizes allow-listed swipe text only as inert metadata. It does not translate desktop coordinates to Android coordinates or execute any route.

Tests cover IWO-style worldmap/L1/L2 rows and all 150 imported route rows. This is a parser milestone, not completed game automation: template assets, Android viewport calibration, visual state recognition, opcode-to-action mapping, executor connection and post-action verification remain outstanding.
