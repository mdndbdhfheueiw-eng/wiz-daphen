package com.wvdpocket;

import java.util.regex.Pattern;

/** Builds a privacy-filtered, user-reviewed diagnostic prompt for free ChatGPT/Claude app handoff. */
public final class AiAssistantHandoffPayload {
    private static final int MAX_OCR = 5000;
    private static final int MAX_STATE = 5000;
    private static final int MAX_ERROR = 1200;
    private static final Pattern ASSIGNED_SECRET = Pattern.compile(
            "(?i)(api[_-]?key|authorization|bearer|access[_-]?token|refresh[_-]?token|password|secret)(\\s*[:=]\\s*)[^\\s,;]+");
    private static final Pattern OPENAI_STYLE_KEY = Pattern.compile("\\bsk-[A-Za-z0-9_-]{12,}\\b");
    private static final Pattern BEARER_TOKEN = Pattern.compile("(?i)\\bbearer\\s+[A-Za-z0-9._~+/=-]+");

    private AiAssistantHandoffPayload() {}

    public static String build(String appVersion, boolean liveOcrRunning, long lastOcrAt,
                               String ocrText, String gameStateJson, String lastError) {
        StringBuilder out = new StringBuilder(2048);
        out.append("WVD Pocket — user-requested diagnostic handoff\n")
           .append("App version: ").append(safe(appVersion, 80)).append("\n")
           .append("Live screen OCR running: ").append(liveOcrRunning).append("\n")
           .append("Last OCR timestamp (epoch ms): ").append(Math.max(0L, lastOcrAt)).append("\n\n")
           .append("Please analyze only the evidence below. Do not claim that a game action, route, build, installation, or test succeeded unless the evidence explicitly proves it. Separate confirmed facts, hypotheses, and missing evidence. Recommend the next smallest safe test. Do not suggest paid API integration; the user requires free ChatGPT/Claude app quotas.\n\n")
           .append("[Latest OCR text]\n").append(safe(ocrText, MAX_OCR)).append("\n\n")
           .append("[Parsed game state JSON]\n").append(safe(gameStateJson, MAX_STATE)).append("\n\n")
           .append("[Last OCR error]\n").append(safe(lastError, MAX_ERROR)).append("\n\n")
           .append("[User question]\n")
           .append("根据以上真实记录，判断 WVD Pocket 当前卡在哪里，并给出不需要付费 API、不会自动执行未验证游戏动作的下一步方案。");
        return out.toString();
    }

    private static String safe(String value, int limit) {
        if (value == null || value.trim().isEmpty()) return "(none)";
        String filtered = BEARER_TOKEN.matcher(value).replaceAll("Bearer [REDACTED]");
        filtered = ASSIGNED_SECRET.matcher(filtered).replaceAll("$1$2[REDACTED]");
        filtered = OPENAI_STYLE_KEY.matcher(filtered).replaceAll("[REDACTED_KEY]");
        if (filtered.length() > limit) filtered = filtered.substring(0, limit) + "\n[truncated]";
        return filtered;
    }
}
