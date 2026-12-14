package com.wvdpocket;

/** Fail-closed policy for the optional accessibility input bridge. */
public final class AccessibilityInputPolicy {
    private AccessibilityInputPolicy() {}
    public static boolean mayDispatch(boolean serviceEnabled, boolean sessionActive, boolean targetInForeground, boolean gestureInProgress, boolean validCoordinates, long nowMs, long lastGestureAtMs) {
        if (!serviceEnabled || !sessionActive || !targetInForeground || gestureInProgress || !validCoordinates) return false;
        return lastGestureAtMs == Long.MIN_VALUE || nowMs - lastGestureAtMs >= 350L;
    }
    public static boolean shouldStopSession(String currentPackage, String targetPackage) {
        return currentPackage == null || targetPackage == null || !targetPackage.equals(currentPackage);
    }
}
