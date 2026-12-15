package com.wvdpocket;

import org.json.JSONObject;
import java.text.Normalizer;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Conservative multilingual OCR state parser.
 * It extracts resource pairs from simplified/traditional Chinese, Japanese,
 * and Latin labels. OCR confidence is deliberately uncalibrated, so output
 * is observational only and can never authorize an action.
 */
public final class GameStateParser {
    private static final Pattern HP = Pattern.compile(
            "(?i)(HP|生命值|生命|體力|体力|血量|ヒットポイント)\\s*[:：]?\\s*(\\d+)\\s*[/／]\\s*(\\d+)");
    private static final Pattern SP = Pattern.compile(
            "(?i)(SP|技能點|技能点|技能值|技力|スキルポイント)\\s*[:：]?\\s*(\\d+)\\s*[/／]\\s*(\\d+)");
    private static final Pattern MP = Pattern.compile(
            "(?i)(MP|魔力|魔法值|魔法力|魔法|マナ|魔法點|魔法点)\\s*[:：]?\\s*(\\d+)\\s*[/／]\\s*(\\d+)");

    public static final class Field {
        public final Integer current, max;
        public final boolean known, ambiguous;
        public final String label;
        Field(Integer current, Integer max, boolean known, boolean ambiguous, String label) {
            this.current=current; this.max=max; this.known=known;
            this.ambiguous=ambiguous; this.label=label;
        }
    }

    public static final class ParsedState {
        public final Field hp, sp, mp;
        public final boolean battleKeywordSeen, actionEligible;
        /** Zero means uncalibrated/unknown, not a measured low confidence. */
        public final double confidence;
        ParsedState(Field hp, Field sp, Field mp, boolean battle) {
            this.hp=hp; this.sp=sp; this.mp=mp; this.battleKeywordSeen=battle;
            this.confidence=0.0d; this.actionEligible=false;
        }
        public String toJson() {
            try {
                JSONObject out=new JSONObject();
                out.put("hp", fieldJson(hp)); out.put("sp", fieldJson(sp)); out.put("mp", fieldJson(mp));
                out.put("battleKeywordSeen", battleKeywordSeen);
                out.put("confidence", confidence); out.put("confidenceKnown", false);
                out.put("actionEligible", false);
                return out.toString();
            } catch (Exception ignored) { return "{}"; }
        }
        private JSONObject fieldJson(Field f) throws Exception {
            JSONObject out=new JSONObject();
            out.put("known",f.known); out.put("ambiguous",f.ambiguous);
            if (f.label != null) out.put("label",f.label);
            if (f.known) { out.put("current",f.current); out.put("max",f.max); }
            return out;
        }
    }

    private GameStateParser() {}

    public static ParsedState parse(String raw) {
        String normalized=Normalizer.normalize(raw==null?"":raw, Normalizer.Form.NFKC)
                .replace('\u3000',' ');
        String lower=normalized.toLowerCase(java.util.Locale.ROOT);
        boolean battle=lower.contains("战斗") || lower.contains("戰鬥")
                || lower.contains("戦闘") || lower.contains("battle");
        return new ParsedState(parseField(HP,normalized),parseField(SP,normalized),
                parseField(MP,normalized),battle);
    }

    private static Field parseField(Pattern pattern, String text) {
        Matcher matcher=pattern.matcher(text);
        Set<String> values=new HashSet<>();
        Integer current=null, maximum=null;
        String label=null;
        boolean invalid=false;
        while(matcher.find()) {
            try {
                int c=Integer.parseInt(matcher.group(2));
                int m=Integer.parseInt(matcher.group(3));
                if (m<=0 || c<0 || c>m) { invalid=true; continue; }
                values.add(c+"/"+m);
                current=c; maximum=m; label=matcher.group(1);
            } catch (RuntimeException ignored) { invalid=true; }
        }
        if (invalid || values.size()>1) return new Field(null,null,false,true,null);
        if (values.size()==1) return new Field(current,maximum,true,false,label);
        return new Field(null,null,false,false,null);
    }
}
