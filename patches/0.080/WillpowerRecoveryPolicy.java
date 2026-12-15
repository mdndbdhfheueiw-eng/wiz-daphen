package com.wvdpocket;

/** Deterministic, wall-clock based recovery rules for per-character combat resources. */
public final class WillpowerRecoveryPolicy {
    public static final long WILLPOWER_INTERVAL_MS = 6L * 60L * 1000L;
    public static final long REIGNITE_INTERVAL_MS = 2L * 60L * 60L * 1000L;
    public static final int REVIVAL_COST = 30;
    public static final int REIGNITE_CAP = 3;
    public static final int MIN_WILLPOWER_CAP = 90;
    public static final int MAX_WILLPOWER_CAP = 110;

    private WillpowerRecoveryPolicy() {}

    public static Recovery recover(int current, int cap, long updatedAt, long now, long interval) {
        if (cap < 1 || current < 0 || current > cap || interval <= 0 || updatedAt < 0 || now < updatedAt)
            throw new IllegalArgumentException("Invalid resource recovery state");
        long ticks = (now - updatedAt) / interval;
        if (ticks <= 0 || current == cap) return new Recovery(current, current == cap ? now : updatedAt, 0);
        int gained = (int) Math.min((long) cap - current, ticks);
        int next = current + gained;
        long nextAnchor = next == cap ? now : updatedAt + gained * interval;
        return new Recovery(next, nextAnchor, gained);
    }

    public static Recovery recoverWillpower(int current, int cap, long updatedAt, long now) {
        if (cap < MIN_WILLPOWER_CAP || cap > MAX_WILLPOWER_CAP)
            throw new IllegalArgumentException("Willpower cap must be between 90 and 110");
        return recover(current, cap, updatedAt, now, WILLPOWER_INTERVAL_MS);
    }

    public static Recovery recoverReignite(int current, long updatedAt, long now) {
        return recover(current, REIGNITE_CAP, updatedAt, now, REIGNITE_INTERVAL_MS);
    }

    public static boolean canRevive(int willpower) { return willpower >= REVIVAL_COST; }

    public static final class Recovery {
        public final int current;
        public final long updatedAt;
        public final int gained;
        Recovery(int current, long updatedAt, int gained) {
            this.current = current; this.updatedAt = updatedAt; this.gained = gained;
        }
    }
}
