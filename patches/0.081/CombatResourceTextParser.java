package com.wvdpocket;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Conservative multilingual combat-resource OCR parser. Values are observations, never verified state. */
public final class CombatResourceTextParser {
    private static final Pattern WILLPOWER = Pattern.compile(
        "(?:意志力|Willpower|いしりょく)\\s*[:：]?\\s*(\\d{1,3})\\s*[/／]\\s*(\\d{1,3})",
        Pattern.CASE_INSENSITIVE);
    private static final Pattern REIGNITE = Pattern.compile(
        "(?:再起之火|再起の火|再起之炎|Reignite)\\s*[:：]?\\s*(\\d{1,2})(?:\\s*[/／]\\s*3)?",
        Pattern.CASE_INSENSITIVE);
    private CombatResourceTextParser() {}
    public static Snapshot parse(String text) {
        if (text == null || text.trim().isEmpty()) return Snapshot.empty();
        String normalized = normalize(text);
        Integer current = null, max = null, flame = null;
        Matcher wp = WILLPOWER.matcher(normalized);
        if (wp.find()) {
            current = integer(wp.group(1)); max = integer(wp.group(2));
            if (current == null || max == null || max < 90 || max > 110 || current < 0 || current > max) {
                current = null; max = null;
            }
        }
        Matcher rg = REIGNITE.matcher(normalized);
        if (rg.find()) {
            flame = integer(rg.group(1));
            if (flame == null || flame < 0 || flame > 3) flame = null;
        }
        return new Snapshot(current, max, flame);
    }
    private static String normalize(String value) {
        StringBuilder out = new StringBuilder(value.length());
        for (int i=0;i<value.length();i++) {
            char c=value.charAt(i);
            if (c>='０' && c<='９') c=(char)('0'+(c-'０'));
            if (c=='／') c='/';
            if (c=='：') c=':';
            out.append(c);
        }
        return out.toString();
    }
    private static Integer integer(String value) {
        try { return Integer.valueOf(value); } catch (NumberFormatException e) { return null; }
    }
    public static final class Snapshot {
        public final Integer willpowerCurrent, willpowerMax, reigniteCurrent;
        private Snapshot(Integer c,Integer m,Integer r) { willpowerCurrent=c; willpowerMax=m; reigniteCurrent=r; }
        public boolean hasWillpower() { return willpowerCurrent!=null && willpowerMax!=null; }
        public boolean hasReignite() { return reigniteCurrent!=null; }
        public boolean isEmpty() { return !hasWillpower() && !hasReignite(); }
        public String toJson() {
            org.json.JSONObject j=new org.json.JSONObject();
            try {
                j.put("willpowerCurrent",willpowerCurrent==null?org.json.JSONObject.NULL:willpowerCurrent);
                j.put("willpowerMax",willpowerMax==null?org.json.JSONObject.NULL:willpowerMax);
                j.put("reigniteCurrent",reigniteCurrent==null?org.json.JSONObject.NULL:reigniteCurrent);
                j.put("source","OCR_UNVERIFIED"); j.put("actionEligible",false);
            } catch (org.json.JSONException ignored) {}
            return j.toString();
        }
        static Snapshot empty() { return new Snapshot(null,null,null); }
    }
}