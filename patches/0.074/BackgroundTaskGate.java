package com.wvdpocket;

/**
 * Decides whether a background task may advance while the compact overlay is visible.
 * Overlay visibility is deliberately not a blocker. A minimized/background game is.
 * This gate does not dispatch input; the separately permissioned input adapter must do so.
 */
public final class BackgroundTaskGate {
    public enum Decision { OBSERVE_ONLY, ALLOW_VERIFIED_STEP, PAUSE }
    public static final class Snapshot {
        public final boolean captureActive;
        public final boolean gameIsForeground;
        public final boolean overlayVisible;
        public final boolean screenLocked;
        public final boolean projectionRevoked;
        public final boolean ocrCompleted;
        public final double ocrConfidence;
        public final long frameAgeMs;
        public final boolean gameStateRecognized;
        public Snapshot(boolean captureActive, boolean gameIsForeground, boolean overlayVisible,
                        boolean screenLocked, boolean projectionRevoked, boolean ocrCompleted,
                        double ocrConfidence, long frameAgeMs, boolean gameStateRecognized) {
            this.captureActive=captureActive; this.gameIsForeground=gameIsForeground;
            this.overlayVisible=overlayVisible; this.screenLocked=screenLocked;
            this.projectionRevoked=projectionRevoked; this.ocrCompleted=ocrCompleted;
            this.ocrConfidence=ocrConfidence; this.frameAgeMs=frameAgeMs;
            this.gameStateRecognized=gameStateRecognized;
        }
    }
    private static final long MAX_FRAME_AGE_MS = 2500L;
    private static final double MIN_CONFIDENCE = 0.90d;
    private BackgroundTaskGate() {}

    public static Decision evaluate(Snapshot s, boolean actionStep) {
        if (s == null || !s.captureActive || !s.gameIsForeground || s.screenLocked
                || s.projectionRevoked || s.frameAgeMs < 0 || s.frameAgeMs > MAX_FRAME_AGE_MS) {
            return Decision.PAUSE;
        }
        if (!s.ocrCompleted || !s.gameStateRecognized
                || Double.isNaN(s.ocrConfidence) || s.ocrConfidence < MIN_CONFIDENCE) {
            return Decision.OBSERVE_ONLY;
        }
        // A compact or hidden control panel must not interrupt an otherwise valid game session.
        return actionStep ? Decision.ALLOW_VERIFIED_STEP : Decision.OBSERVE_ONLY;
    }
}
