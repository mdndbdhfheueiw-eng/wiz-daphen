package com.wvdpocket;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Rate-limited recovery policy for an unresponsive emulator.
 * This is a decision module only; it never clicks UI buttons or restarts a process.
 */
public final class EmulatorRestartPolicy {
    public enum Decision { CONTINUE, WAIT_FOR_RECOVERY, RESTART_ALLOWED, PAUSE_FOR_REVIEW, COOLDOWN }
    public static final int FAILURE_THRESHOLD = 10;
    public static final long MIN_RESTART_INTERVAL_MS = 5 * 60 * 1000L;
    public static final long WINDOW_MS = 30 * 60 * 1000L;
    public static final int MAX_RESTARTS_PER_WINDOW = 2;

    private int consecutiveFailures;
    private long lastRestartAt = Long.MIN_VALUE;
    private long lastRestartAttemptAt = Long.MIN_VALUE;
    private boolean restartPending;
    private final Deque<Long> restartHistory = new ArrayDeque<>();

    public synchronized Decision observeCommand(boolean commandCompleted,
            boolean emulatorResponsive, boolean safeToRestart, long nowMs) {
        prune(nowMs);
        if (commandCompleted && emulatorResponsive) {
            consecutiveFailures = 0;
            restartPending = false;
            return Decision.CONTINUE;
        }
        if (!emulatorResponsive) consecutiveFailures++;
        else if (!commandCompleted) consecutiveFailures++;

        if (consecutiveFailures < FAILURE_THRESHOLD) return Decision.WAIT_FOR_RECOVERY;
        if (!safeToRestart) return Decision.PAUSE_FOR_REVIEW;
        if (restartPending) return Decision.COOLDOWN;
        if (restartHistory.size() >= MAX_RESTARTS_PER_WINDOW) return Decision.PAUSE_FOR_REVIEW;
        if (lastRestartAttemptAt != Long.MIN_VALUE && nowMs - lastRestartAttemptAt < MIN_RESTART_INTERVAL_MS)
            return Decision.COOLDOWN;
        // Start cooldown when requesting, not only after confirmation, to prevent retry-click loops.
        lastRestartAttemptAt = nowMs;
        restartPending = true;
        return Decision.RESTART_ALLOWED;
    }

    /** Call only after the host confirms that a restart was actually initiated. */
    public synchronized boolean confirmRestartStarted(long nowMs) {
        if (!restartPending) return false;
        restartPending = false;
        lastRestartAt = nowMs;
        restartHistory.addLast(nowMs);
        consecutiveFailures = 0;
        return true;
    }

    /** If the host rejects the restart request, keep the failure count but prevent a click loop. */
    public synchronized void restartRequestFailed() {
        restartPending = false;
    }

    public synchronized int getConsecutiveFailures() { return consecutiveFailures; }
    public synchronized int getRestartCountInWindow(long nowMs) { prune(nowMs); return restartHistory.size(); }

    private void prune(long nowMs) {
        while (!restartHistory.isEmpty() && nowMs - restartHistory.peekFirst() >= WINDOW_MS)
            restartHistory.removeFirst();
    }
}
