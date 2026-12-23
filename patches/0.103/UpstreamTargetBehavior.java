package com.wvdpocket;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/** Maps legacy WVD target tokens to behavior families. Metadata only; never dispatches input. */
public final class UpstreamTargetBehavior {
    public enum Kind {
        POSITION, HARKEN, STAIR, TEMPLATE,
        AUTO_CHEST, AUTO_MARK, LEAVE_DUNGEON, STAY, UNKNOWN
    }
    public static final class Target {
        public final String token;
        public final Kind kind;
        public final boolean needsMapUi;
        public final boolean needsTemplateEvidence;
        public final boolean needsButtonAvailabilityCheck;
        private Target(String token, Kind kind, boolean map, boolean template, boolean button) {
            this.token=token; this.kind=kind; this.needsMapUi=map;
            this.needsTemplateEvidence=template; this.needsButtonAvailabilityCheck=button;
        }
    }
    private UpstreamTargetBehavior() {}
    public static Target classify(String raw) {
        String token=raw==null?"":raw.trim();
        String lower=token.toLowerCase(Locale.ROOT);
        String basename=lower;
        int slash=basename.lastIndexOf('/');
        if(slash>=0) basename=basename.substring(slash+1);
        if("position".equals(lower)) return new Target(token,Kind.POSITION,true,true,false);
        if("harken".equals(lower)||"bharken".equals(lower)) return new Target(token,Kind.HARKEN,false,true,false);
        // Desktop checks os.path.basename(target).startswith("stair"), so namespaced
        // targets such as FFXI/stair_zone4 must be recognized as stairs too.
        if(basename.startsWith("stair")) return new Target(token,Kind.STAIR,true,true,false);
        if("chest_auto".equals(lower)) return new Target(token,Kind.AUTO_CHEST,false,true,true);
        if("mark_auto".equals(lower)) return new Target(token,Kind.AUTO_MARK,true,true,true);
        if("leavedung".equals(lower)) return new Target(token,Kind.LEAVE_DUNGEON,false,true,true);
        if("stay".equals(lower)) return new Target(token,Kind.STAY,false,false,false);
        // Slash-qualified names are real template paths in the desktop catalogue,
        // not unsupported tokens. "chest" also stays a template: desktop adds a
        // chest-specific ROI mask when constructing TargetInfo.
        if(!token.isEmpty()) return new Target(token,Kind.TEMPLATE,false,true,false);
        return new Target(token,Kind.UNKNOWN,false,false,false);
    }
    public static List<Target> classifyAll(UpstreamTaskDefinition task) {
        if(task==null) throw new IllegalArgumentException("task is null");
        List<Target> result=new ArrayList<>();
        for(UpstreamTaskDefinition.TargetPoint point:task.targets) result.add(classify(point.target));
        return Collections.unmodifiableList(result);
    }
    public static boolean mayDispatch(Target target) { return false; }
}
