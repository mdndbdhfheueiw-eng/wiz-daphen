# WVD Pocket 0.072 — Observation persistence and accessibility removal

- Fix 0.071 task catalogue asset destination: Android assets must be copied to app/src/main/assets, not under the Java package.
- Persist every OCR observation during an explicitly user-authorized MediaProjection session; the optional strategy-learning toggle no longer suppresses raw observation logging.
- Add an observation dashboard for local SQLite count and latest OCR text.
- OCR confidence remains explicitly unknown (0.0); no observation is action-eligible.
- Strip AccessibilityService declarations/metadata and BIND_ACCESSIBILITY_SERVICE permission from the merged Android manifest at build time.
- Remove app UI code lines that launch Android Accessibility settings.
- Screen recognition uses MediaProjection only; no game memory reads.
- No game-input bridge is introduced in this patch.


Build note: workflow Python line filtering uses a newline join; final workflow fix committed after initial dispatch.
