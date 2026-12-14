package com.wvdpocket;
import org.junit.Test;import static org.junit.Assert.*;
public class GameStateParserTest{
 @Test public void parsesUnambiguousResourcePairs(){GameStateParser.ParsedState s=GameStateParser.parse("HP 120/200 SP: 30/50 MP：10/20 战斗中");assertTrue(s.hp.known);assertEquals(Integer.valueOf(120),s.hp.current);assertTrue(s.sp.known);assertTrue(s.mp.known);assertTrue(s.battleKeywordSeen);assertFalse(s.actionEligible);assertEquals(0.0,s.confidence,0.0);}
 @Test public void parsesSimplifiedChineseResourceLabels(){GameStateParser.ParsedState s=GameStateParser.parse("生命值：100/120 精神力：25/40 魔力值：8/15");assertTrue(s.hp.known);assertTrue(s.sp.known);assertTrue(s.mp.known);}
 @Test public void parsesTraditionalChineseResourceLabels(){GameStateParser.ParsedState s=GameStateParser.parse("體力：90／120 精神：20／30 法力值：5／10 戰鬥中");assertTrue(s.hp.known);assertTrue(s.sp.known);assertTrue(s.mp.known);assertTrue(s.battleKeywordSeen);}
 @Test public void convertsFullWidthDigitsOnlyForParsingAndPreservesOriginal(){String raw="生命值：１００／１２０";GameStateParser.ParsedState s=GameStateParser.parse(raw);assertTrue(s.hp.known);assertEquals(Integer.valueOf(100),s.hp.current);assertEquals(raw,s.rawText);assertTrue(s.toJson().contains(raw));}
 @Test public void conflictingValuesBecomeAmbiguous(){GameStateParser.ParsedState s=GameStateParser.parse("HP 120/200 HP 80/200");assertFalse(s.hp.known);assertTrue(s.hp.ambiguous);}
 @Test public void invalidCurrentAboveMaximumBecomesAmbiguous(){GameStateParser.ParsedState s=GameStateParser.parse("SP 80/50");assertFalse(s.sp.known);assertTrue(s.sp.ambiguous);}
 @Test public void missingFieldsRemainUnknown(){GameStateParser.ParsedState s=GameStateParser.parse("敌人出现");assertFalse(s.hp.known);assertFalse(s.sp.known);assertFalse(s.mp.known);}
 @Test public void parsedTextNeverAuthorizesGameActions(){GameStateParser.ParsedState s=GameStateParser.parse("生命值 100/100 战斗");assertFalse(s.actionEligible);assertEquals(0.0,s.confidence,0.0);}
}
