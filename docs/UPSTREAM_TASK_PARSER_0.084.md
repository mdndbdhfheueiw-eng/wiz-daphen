# WVD Pocket 0.084 — Upstream Task Definition Parser

## Scope
The original `resources/quest/quest.json` was imported unchanged in 0.071. It contains 62 task definitions, 168 target points, 48 route arrays (`_EOT`), and two special-junk callback definitions. The imported JSON is byte-for-byte identical to the upstream file at the checked revision.

0.084 adds a typed Android parser for:
- task ID, type, Chinese/English names and categories;
- `_TARGETINFOLIST` target names, swipe specifications and ROI metadata;
- `_EOT` route level, action token and extra arguments;
- floor-check and tips metadata;
- special-junk detection and callback metadata.

The task catalogue now reports parsed target/route counts and stores those counts when a task is selected.

## Hard boundary
This is a definition parser, not an executor. It does not:
- interpret arbitrary source Python callbacks or execute shell command strings;
- perform map matching, floor recognition, route movement, chest handling or dialogue selection;
- port the upstream OpenCV template assets;
- dispatch taps/swipes or verify game-side state transitions.

Every parsed task remains `PARSED_NOT_EXECUTABLE`. Unknown task types and malformed target/route rows fail parsing rather than being guessed.

## Validation
JUnit tests cover target and route extraction, callback metadata, catalogue parsing, unsupported task types and malformed rows. CI must run the parser tests and build/sign/verify the 0.084 APK before it is considered delivered.
