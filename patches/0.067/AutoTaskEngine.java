package com.wvdpocket;

import java.util.Objects;

/**
 * Deterministic, fail-closed task-step planner.
 * This class only returns a decision; it never performs game input.
 * Revival/temple/after-death actions are deliberately absent from the executable allow-list.
 */
public final class AutoTaskEngine {
    public enum Action {
        MOVE, SELECT_TARGET, USE_SKILL, DEFEND, INTERACT,
        OPEN_MENU, START_BATTLE, COLLECT_ITEM, RETURN_TO_GUILD,
        SWITCH_CONFIGURED_TEAM, REVIVE, TEMPLE_REVIVE, FIRE_AFTER_DEATH, UNKNOWN
    }
    public enum UiCertainty { VERIFIED, AMBIGUOUS, UNKNOWN }
    public enum AshRisk { PROVEN_NONE, POSSIBLE, UNKNOWN }
    public enum Decision { EXECUTE_STEP, WAIT_FOR_PROGRESS, PAUSE_AND_REVIEW, BLOCK_FORBIDDEN_ACTION }
    public static final class Input {
        public final Action action;
        public final UiCertainty certainty;
        public final AshRisk ashRisk;
        public final boolean targetConfigured;
        public final boolean preconditionsVerified;
        public final boolean duplicateInFlight;
        public final boolean progressObserved;
        public final int retries;
        public final int maxRetries;
        public final String stepId;
        public Input(Action action, UiCertainty certainty, AshRisk ashRisk,
                     boolean targetConfigured, boolean preconditionsVerified,
                     boolean duplicateInFlight, boolean progressObserved,
                     int retries, int maxRetries, String stepId) {
            this.action=action; this.certainty=certainty; this.ashRisk=ashRisk;
            this.targetConfigured=targetConfigured; this.preconditionsVerified=preconditionsVerified;
            this.duplicateInFlight=duplicateInFlight; this.progressObserved=progressObserved;
            this.retries=retries; this.maxRetries=maxRetries; this.stepId=stepId;
        }
    }
    private AutoTaskEngine() {}
    public static Decision evaluate(Input i) {
        if (i == null || i.action == null || i.certainty != UiCertainty.VERIFIED
                || i.ashRisk != AshRisk.PROVEN_NONE || !i.preconditionsVerified
                || i.stepId == null || i.stepId.trim().isEmpty()) return Decision.PAUSE_AND_REVIEW;
        if (i.action == Action.REVIVE || i.action == Action.TEMPLE_REVIVE
                || i.action == Action.FIRE_AFTER_DEATH || i.action == Action.UNKNOWN)
            return Decision.BLOCK_FORBIDDEN_ACTION;
        if (i.duplicateInFlight) return Decision.WAIT_FOR_PROGRESS;
        if (i.retries < 0 || i.maxRetries < 1 || i.retries >= i.maxRetries)
            return Decision.PAUSE_AND_REVIEW;
        if (!i.targetConfigured) return Decision.PAUSE_AND_REVIEW;
        if (!i.progressObserved && i.retries > 0) return Decision.WAIT_FOR_PROGRESS;
        return Decision.EXECUTE_STEP;
    }
    public static boolean isForbidden(Action action) {
        return action == Action.REVIVE || action == Action.TEMPLE_REVIVE
                || action == Action.FIRE_AFTER_DEATH || action == Action.UNKNOWN;
    }
}
