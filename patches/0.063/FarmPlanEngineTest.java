package com.wvdpocket;
import org.junit.Test;import static org.junit.Assert.*;
public class FarmPlanEngineTest{
 @Test public void targetMeansFinalOwnedTotal(){FarmPlanEngine.Decision d=FarmPlanEngine.evaluate(new FarmPlanEngine.Target("item",50,12,10,true,java.util.Arrays.asList(new FarmPlanEngine.Source("drop",FarmPlanEngine.SourceType.MONSTER_DROP,true,true,true,false,false))));assertEquals(38,d.missing);assertEquals(FarmPlanEngine.State.READY,d.state);}
 @Test public void storyChoiceNeverSelected(){FarmPlanEngine.Decision d=FarmPlanEngine.evaluate(new FarmPlanEngine.Target("item",10,2,4,true,java.util.Arrays.asList(new FarmPlanEngine.Source("quest",FarmPlanEngine.SourceType.QUEST,true,true,true,true,false))));assertEquals(FarmPlanEngine.State.PAUSED_NO_VERIFIED_SOURCE,d.state);}
 @Test public void unknownInventoryPauses(){assertEquals(FarmPlanEngine.State.PAUSED_UNKNOWN_INVENTORY,FarmPlanEngine.evaluate(new FarmPlanEngine.Target("item",10,0,4,false,null)).state);}
}
