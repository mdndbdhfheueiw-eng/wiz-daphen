package com.wvdpocket;
import org.junit.Test;import static org.junit.Assert.*;
public class GameStateParserTest{
 @Test public void parsesUnambiguousResourcePairs(){GameStateParser.ParsedState s=GameStateParser.parse("HP 120/200 SP: 30/50 MP：10/20 战斗中");assertTrue(s.hp.known);assertEquals(Integer.valueOf(120),s.hp.current);assertTrue(s.sp.known);assertTrue(s.mp.known);assertTrue(s.battleKeywordSeen);assertFalse(s.actionEligible);assertEquals(0.0,s.confidence,0.0);}
 @Test public void conflictingValuesBecomeAmbiguous(){GameStateParser.ParsedState s=GameStateParser.parse("HP 120/200 HP 80/200");assertFalse(s.hp.known);assertTrue(s.hp.ambiguous);}
 @Test public void invalidCurrentAboveMaximumBecomesAmbiguous(){GameStateParser.ParsedState s=GameStateParser.parse("SP 80/50");assertFalse(s.sp.known);assertTrue(s.sp.ambiguous);}
 @Test public void missingFieldsRemainUnknown(){GameStateParser.ParsedState s=GameStateParser.parse("敌人出现");assertFalse(s.hp.known);assertFalse(s.sp.known);assertFalse(s.mp.known);}
 @Test public void simplifiedTraditionalTextIsNotNormalized(){GameStateParser.ParsedState s=GameStateParser.parse("生命值 100/100 生命值");assertFalse(s.hp.known);assertFalse(s.actionEligible);}
}
