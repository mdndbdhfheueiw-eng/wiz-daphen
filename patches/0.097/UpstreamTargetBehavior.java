package com.wvdpocket;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Maps upstream target tokens to the desktop behavior families documented in src/script.py.
 * This is a semantic port only: it does not perform screen input or mark a task executable.
 */
public final class UpstreamTargetBehavior {
    public enum Kind {
        POSITION, HARKEN, STAIR, TEMPLATE,
        AUTO_CHEST, AUTO_MARK, LEAVE_DUNGEON, UNKNOWN
    }

    public static final class Target {
        public final String token;
        public final Kind kind;
        public final boolean needsMapUi;
        public final boolean needsTemplateEvidence;
        public final boolean needsButtonAvailabilityCheck;

        private Target(String token, Kind kind, boolean map, boolean template, boolean button) {
            this.token = token;
            this.kind = kind;
            this.needsMapUi = map;
            this.needsTemplateEvidence = template;
            this.needsButtonAvailabilityCheck = button;
        }
    }

    private UpstreamTargetBehavior() {}

    public static Target classify(String raw) {
        String token = raw == null ? "" : raw.trim();
        String lower = token.toLowerCase(Locale.ROOT);
        if ("position".equals(lower))
            return new Target(token, Kind.POSITION, true, true, false);
        if ("harken".equals(lower) || "bharken".equals(lower))
            return new Target(token, Kind.HARKEN, false, true, false);
        if (lower.startsWith("stair_"))
            return new Target(token, Kind.STAIR, true, true, false);
        if ("chest_auto".equals(lower))
            return new Target(token, Kind.AUTO_CHEST, false, true, true);
        if ("mark_auto".equals(lower))
            return new Target(token, Kind.AUTO_MARK, true, true, true);
        if ("leavedung".equals(lower))
            return new Target(token, Kind.LEAVE_DUNGEON, false, true, true);
        if (!token.isEmpty() && !lower.contains("/") && !lower.contains("\\\\"))
            return new Target(token, Kind.TEMPLATE, false, true, false);
        return new Target(token, Kind.UNKNOWN, false, false, false);
    }

    public static List<Target> classifyAll(UpstreamTaskDefinition task) {
        if (task == null) throw new IllegalArgumentException("task is null");
        List<Target> result = new ArrayList<>();
        for (UpstreamTaskDefinition.TargetPoint point : task.targets) {
            result.add(classify(point.target));
        }
        return Collections.unmodifiableList(result);
    }

    /** No target may dispatch input until the missing Android executor is implemented and tested. */
    public static boolean mayDispatch(Target target) { return false; }
}
