package com.wvdpocket;

import org.junit.Test;
import org.json.JSONObject;
import static org.junit.Assert.*;

public class GameStateParserTest {
    @Test public void parsesLatinResourcePairs() {
        GameStateParser.ParsedState s=GameStateParser.parse("HP 120/200 SP: 30/50 MP：10/20 战斗中");
        assertTrue(s.hp.known); assertEquals(Integer.valueOf(120),s.hp.current);
        assertTrue(s.sp.known); assertTrue(s.mp.known); assertTrue(s.battleKeywordSeen);
        assertFalse(s.actionEligible); assertEquals(0.0,s.confidence,0.0);
    }
    @Test public void parsesSimplifiedChineseAliases() {
        GameStateParser.ParsedState s=GameStateParser.parse("生命值：120／200 技能点 30/50 魔力：10/20 战斗");
        assertTrue(s.hp.known); assertEquals(Integer.valueOf(200),s.hp.max);
        assertTrue(s.sp.known); assertTrue(s.mp.known);
    }
    @Test public void parsesTraditionalChineseAliasesAndFullWidthDigits() {
        GameStateParser.ParsedState s=GameStateParser.parse("體力：１２／２０ 技能點：３／５ 魔法值：４／８ 戰鬥");
        assertTrue(s.hp.known); assertEquals(Integer.valueOf(12),s.hp.current);
        assertTrue(s.sp.known); assertTrue(s.mp.known); assertTrue(s.battleKeywordSeen);
    }
    @Test public void parsesJapaneseAliases() {
        GameStateParser.ParsedState s=GameStateParser.parse("ヒットポイント 80/100 スキルポイント 2/8 マナ 3/9 戦闘");
        assertTrue(s.hp.known); assertTrue(s.sp.known); assertTrue(s.mp.known);
    }
    @Test public void conflictingValuesBecomeAmbiguous() {
        GameStateParser.ParsedState s=GameStateParser.parse("HP 120/200 HP 80/200");
        assertFalse(s.hp.known); assertTrue(s.hp.ambiguous);
    }
    @Test public void invalidCurrentAboveMaximumBecomesAmbiguous() {
        GameStateParser.ParsedState s=GameStateParser.parse("SP 80/50");
        assertFalse(s.sp.known); assertTrue(s.sp.ambiguous);
    }
    @Test public void missingFieldsRemainUnknown() {
        GameStateParser.ParsedState s=GameStateParser.parse("敌人出现");
        assertFalse(s.hp.known); assertFalse(s.sp.known); assertFalse(s.mp.known);
    }
    @Test public void confidenceAndActionEligibilityStayFailClosed() throws Exception {
        GameStateParser.ParsedState s=GameStateParser.parse("HP 100/100");
        assertEquals(0.0,s.confidence,0.0); assertFalse(s.actionEligible);
        JSONObject json = new JSONObject(s.toJson());
        assertFalse(json.getBoolean("confidenceKnown"));
        assertFalse(json.getBoolean("actionEligible"));
    }
}
