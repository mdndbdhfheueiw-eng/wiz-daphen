package com.wvdpocket;
import org.junit.Test;import java.util.Arrays;import static org.junit.Assert.*;
public class FarmPlanEngineTest {
 @Test public void targetMeansFinalOwnedTotal(){FarmPlanEngine.Decision d=FarmPlanEngine.evaluate(new FarmPlanEngine.Target("item",50,12,10,true,Arrays.asList(new FarmPlanEngine.Source("drop",FarmPlanEngine.SourceType.MONSTER_DROP,true,true,true,false,false))));assertEquals(38,d.missing);assertEquals(FarmPlanEngine.State.READY,d.state);}
 @Test public void reachedStops(){assertEquals(FarmPlanEngine.State.TARGET_REACHED,FarmPlanEngine.evaluate(new FarmPlanEngine.Target("item",10,10,4,true,null)).state);}
 @Test public void unknownInventoryPauses(){assertEquals(FarmPlanEngine.State.PAUSED_UNKNOWN_INVENTORY,FarmPlanEngine.evaluate(new FarmPlanEngine.Target("item",10,0,4,false,null)).state);}
 @Test public void fullBagPauses(){assertEquals(FarmPlanEngine.State.PAUSED_BAG_FULL,FarmPlanEngine.evaluate(new FarmPlanEngine.Target("item",10,2,0,true,null)).state);}
 @Test public void unverifiedOrStoryChoiceNeverSelected(){FarmPlanEngine.Decision d=FarmPlanEngine.evaluate(new FarmPlanEngine.Target("item",10,2,4,true,Arrays.asList(new FarmPlanEngine.Source("bad",FarmPlanEngine.SourceType.QUEST,true,true,true,true,false),new FarmPlanEngine.Source("unknown",FarmPlanEngine.SourceType.MONSTER_DROP,true,true,false,false,false))));assertEquals(FarmPlanEngine.State.PAUSED_NO_VERIFIED_SOURCE,d.state);}
 @Test public void purchaseNeedsExplicitAuthorization(){FarmPlanEngine.Decision d=FarmPlanEngine.evaluate(new FarmPlanEngine.Target("item",10,2,4,true,Arrays.asList(new FarmPlanEngine.Source("shop",FarmPlanEngine.SourceType.PURCHASE,true,true,true,false,false))));assertEquals(FarmPlanEngine.State.PAUSED_NO_VERIFIED_SOURCE,d.state);}
}
