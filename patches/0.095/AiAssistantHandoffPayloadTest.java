package com.wvdpocket;

import org.junit.Test;
import static org.junit.Assert.*;

public class AiAssistantHandoffPayloadTest {
    @Test public void includesRuntimeEvidenceAndFreePlanConstraint() {
        String prompt = AiAssistantHandoffPayload.build("0.095", true, 1234L,
                "地图 战斗 背包", "{\"screen\":\"dungeon\"}", "");
        assertTrue(prompt.contains("0.095"));
        assertTrue(prompt.contains("地图 战斗 背包"));
        assertTrue(prompt.contains("\"screen\":\"dungeon\""));
        assertTrue(prompt.contains("Do not suggest paid API integration"));
    }

    @Test public void redactsCredentialLikeText() {
        String prompt = AiAssistantHandoffPayload.build("0.095", false, 0L,
                "api_key=supersecretvalue sk-abcdefghijklmnopqrstuvwxyz1234",
                "Authorization: Bearer topsecretvalue", "");
        assertFalse(prompt.contains("supersecretvalue"));
        assertFalse(prompt.contains("sk-abcdefghijklmnopqrstuvwxyz1234"));
        assertFalse(prompt.contains("topsecretvalue"));
        assertTrue(prompt.contains("[REDACTED]"));
    }

    @Test public void boundsLargeDiagnosticFields() {
        String large = new String(new char[10000]).replace('\0', 'X');
        String prompt = AiAssistantHandoffPayload.build("0.095", false, 0L, large, large, large);
        assertTrue(prompt.length() < 13000);
        assertTrue(prompt.contains("[truncated]"));
    }
}
