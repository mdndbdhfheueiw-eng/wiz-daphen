package com.wvdpocket;
import org.junit.Test;import static org.junit.Assert.*;
public class RelicBrewFarmEngineTest{
 private RelicBrewFarmEngine.Input ready(RelicBrewFarmEngine.AuraStatus a){return new RelicBrewFarmEngine.Input(10,2,true,true,true,true,a,false,false);}
 @Test public void unknownAuraNeverTriggersFight(){assertEquals(RelicBrewFarmEngine.State.WAIT_AURA_IDENTIFICATION,RelicBrewFarmEngine.evaluate(ready(RelicBrewFarmEngine.AuraStatus.UNKNOWN)));}
 @Test public void onlyConfirmedAuraProposesFight(){assertEquals(RelicBrewFarmEngine.State.PROPOSE_FIGHT_CONFIRMED_AURA,RelicBrewFarmEngine.evaluate(ready(RelicBrewFarmEngine.AuraStatus.CONFIRMED_AURA)));}
 @Test public void normalEncounterContinuesSearch(){assertEquals(RelicBrewFarmEngine.State.SEARCH_NEXT_ENCOUNTER,RelicBrewFarmEngine.evaluate(ready(RelicBrewFarmEngine.AuraStatus.CONFIRMED_NORMAL)));}
 @Test public void lockedChapterAndUnverifiedRoutePause(){assertEquals(RelicBrewFarmEngine.State.PAUSE_UNVERIFIED_ROUTE,RelicBrewFarmEngine.evaluate(new RelicBrewFarmEngine.Input(10,2,true,false,false,true,RelicBrewFarmEngine.AuraStatus.UNKNOWN,false,false)));assertEquals(RelicBrewFarmEngine.State.NEEDS_CHAPTER_UNLOCK,RelicBrewFarmEngine.evaluate(new RelicBrewFarmEngine.Input(10,2,true,true,false,true,RelicBrewFarmEngine.AuraStatus.UNKNOWN,false,false)));}
 @Test public void confirmedDropMustBeVerified(){assertEquals(RelicBrewFarmEngine.State.PAUSE_DROP_UNCONFIRMED,RelicBrewFarmEngine.evaluate(new RelicBrewFarmEngine.Input(10,2,true,true,true,true,RelicBrewFarmEngine.AuraStatus.CONFIRMED_AURA,true,false)));}
 @Test public void targetReachedStops(){assertEquals(RelicBrewFarmEngine.State.TARGET_REACHED,RelicBrewFarmEngine.evaluate(new RelicBrewFarmEngine.Input(10,10,true,true,true,true,RelicBrewFarmEngine.AuraStatus.UNKNOWN,false,false)));}
}
