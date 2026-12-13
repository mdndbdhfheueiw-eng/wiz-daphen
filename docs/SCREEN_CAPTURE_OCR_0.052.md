# User-authorized live screen OCR 0.052

- Starts Android MediaProjection only after the user accepts the system screen-capture prompt.
- Runs as a foreground mediaProjection service with a persistent notification and an in-app stop control.
- Captures locally and performs throttled Chinese OCR; only changed raw text may be stored, and only when local collection is enabled.
- OCR confidence is uncalibrated and recorded as 0.0; no game action can be triggered.
- Android 14 permission and foreground-service behavior must be verified on a physical device.
