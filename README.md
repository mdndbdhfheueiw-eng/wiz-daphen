# WVD Pocket — Android + Steam desktop

This repository is the Android implementation workspace for a broader cross-platform WVD project. The product target includes Android WIZ Daphne (OurPlay and Google Play) and native desktop WIZ Daphne launched through Steam (Windows first). The upstream desktop/emulator WVD repository remains a compatibility reference.

## Platform architecture

- Shared core: task/route parsing, state machine, target semantics, combat/resource policies, safety gates and post-action verification contracts.
- Android adapter: screen capture, viewport calibration, overlay UI and authorized input.
- Steam desktop adapter: Steam game-window binding, client-area capture, DPI-aware calibration and guarded mouse/keyboard input.
- Emulator adapter: preserves upstream ADB/emulator workflows as a separate runtime.

See docs/CROSS_PLATFORM_ARCHITECTURE_0.093.md.

## Android build

The Android package is com.wvdpocket. GitHub Actions builds a debug APK from the pinned Android source archive and sequential migration patches. Do not treat a successful source commit or unit test as proof of a deliverable APK: the workflow must pass the full build, APK package/version/signature/alignment checks, and artifact contents must be inspected.

The 0.092 build workflow has had validator and artifact-path defects. Fixes have been committed, but a new successful CI run and verified 0.092 APK artifact are not yet confirmed.

## Current implementation boundary

The Android branch contains task parsing, route schema/planning, upstream template pack loading, viewport transforms, template matching and TargetInfo/template resolution modules. These are foundations, not a complete live game automation chain. Visual matches do not dispatch actions; proposed actions require platform adapters and post-action screenshot verification.

Native Steam support is a required product target but is not yet verified as implemented. No Windows Steam adapter build, Steam-window capture/input test, phone installation, or real-game end-to-end test is claimed.

## Data and project records

The app includes SQLite migrations for runtime memory, character combat resources and a development journal. The presence of migrations in source/APK does not prove that a phone-local database has been initialized, populated, backed up, or synchronized to GitHub; that requires separate device readback and sync verification.
