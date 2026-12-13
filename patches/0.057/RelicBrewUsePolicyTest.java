package com.wvdpocket;
import org.junit.Test;import static org.junit.Assert.*;
public class RelicBrewUsePolicyTest{
 @Test public void autoDrinkBlockedByDefault(){assertEquals(RelicBrewUsePolicy.Decision.BLOCK_DEFAULT,RelicBrewUsePolicy.evaluate(false,true,RelicBrewUsePolicy.Intoxication.NONE,1,1));}
 @Test public void unknownStateBlocks(){assertEquals(RelicBrewUsePolicy.Decision.BLOCK_UNKNOWN_RISK,RelicBrewUsePolicy.evaluate(true,false,RelicBrewUsePolicy.Intoxication.UNKNOWN,1,1));}
 @Test public void overdoseRiskBlocks(){assertEquals(RelicBrewUsePolicy.Decision.BLOCK_OVERDOSE_RISK,RelicBrewUsePolicy.evaluate(true,true,RelicBrewUsePolicy.Intoxication.HIGH,1,1));assertEquals(RelicBrewUsePolicy.Decision.BLOCK_OVERDOSE_RISK,RelicBrewUsePolicy.evaluate(true,true,RelicBrewUsePolicy.Intoxication.NONE,2,1));}
 @Test public void safeConfiguredUseOnlyProposes(){assertEquals(RelicBrewUsePolicy.Decision.PROPOSE_USER_APPROVED_USE,RelicBrewUsePolicy.evaluate(true,true,RelicBrewUsePolicy.Intoxication.LOW,1,1));}
}
