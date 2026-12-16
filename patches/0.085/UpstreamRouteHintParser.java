package com.wvdpocket;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Parses legacy desktop swipe text into inert metadata; never dispatches input. */
public final class UpstreamRouteHintParser {
    public enum Kind { NO_HINT, SAFE_SWIPE_HINT, UNSUPPORTED_HINT, INVALID_HINT }
    private static final Pattern SWIPE = Pattern.compile(
        "^\\s*input\\s+swipe\\s+(-?\\d+)\\s+(-?\\d+)\\s+(-?\\d+)\\s+(-?\\d+)(?:\\s+(\\d+))?\\s*$");

    public static final class Result {
        public final Kind kind;
        public final int x1, y1, x2, y2, durationMs;
        public final String reason;
        private Result(Kind kind,int x1,int y1,int x2,int y2,int durationMs,String reason) {
            this.kind=kind; this.x1=x1; this.y1=y1; this.x2=x2; this.y2=y2;
            this.durationMs=durationMs; this.reason=reason;
        }
        public boolean isDispatchable() { return false; }
    }
    private UpstreamRouteHintParser() {}
    public static Result parse(Object raw) {
        if (raw == null) return result(Kind.NO_HINT,0,0,0,0,0,"no legacy input hint");
        if (!(raw instanceof String)) return result(Kind.INVALID_HINT,0,0,0,0,0,"hint is not text");
        String text=((String)raw).trim();
        if (text.isEmpty()) return result(Kind.NO_HINT,0,0,0,0,0,"empty hint");
        Matcher m=SWIPE.matcher(text);
        if (!m.matches()) return result(Kind.UNSUPPORTED_HINT,0,0,0,0,0,"not in allow-listed swipe grammar");
        try {
            int x1=Integer.parseInt(m.group(1)), y1=Integer.parseInt(m.group(2));
            int x2=Integer.parseInt(m.group(3)), y2=Integer.parseInt(m.group(4));
            int duration=m.group(5)==null ? 350 : Integer.parseInt(m.group(5));
            if (!inRange(x1)||!inRange(y1)||!inRange(x2)||!inRange(y2))
                return result(Kind.INVALID_HINT,0,0,0,0,0,"coordinates must be within 0..2000");
            if (duration<50||duration>5000)
                return result(Kind.INVALID_HINT,0,0,0,0,0,"duration must be within 50..5000 ms");
            return result(Kind.SAFE_SWIPE_HINT,x1,y1,x2,y2,duration,"parsed inert hint; not executable");
        } catch (NumberFormatException ex) {
            return result(Kind.INVALID_HINT,0,0,0,0,0,"numeric field overflow");
        }
    }
    private static boolean inRange(int v) { return v>=0 && v<=2000; }
    private static Result result(Kind k,int a,int b,int c,int d,int t,String why) {
        return new Result(k,a,b,c,d,t,why);
    }
}
