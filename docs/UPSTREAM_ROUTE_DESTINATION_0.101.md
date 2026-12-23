# WVD Pocket task migration — 0.101: route destination semantics

This patch classifies imported route rows by their upstream level and destination:
- `town → world`: open world map;
- `town → EOT`: enter Edge of Town;
- `worldmap → named destination`: world-map destination selection;
- `L1/L2 → named destination`: dungeon entrance approach requiring GotoDung confirmation;
- path-like or *_quit destination: named template candidate;
- empty/unknown destination: unsupported.

The resolver consumes the existing typed `UpstreamRouteSchema`; it does not reinterpret raw source coordinates or shell strings as Android actions. Every result remains non-dispatchable. Fresh screen evidence, calibrated viewport mapping, and post-transition verification remain required.
