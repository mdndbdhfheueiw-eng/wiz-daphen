# Android MVP 0.047: channel-aware foreground observation

Adds manual OurPlay and Google Play channel modes. Accessibility observes only TYPE_WINDOW_STATE_CHANGED package names. If local collection is explicitly enabled, package changes are recorded in the local SQLite database; collection remains off by default. OurPlay may expose only its container package. No OCR, screenshot capture, taps, gestures, revive actions, or gameplay mutation are implemented. Both channels still require physical-device verification.
