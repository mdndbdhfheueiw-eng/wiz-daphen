package com.wvdpocket;
import org.junit.Test;import static org.junit.Assert.*;
public class FfxFallbackEngineTest{
 private FfxFallbackEngine.Input ready(){return new FfxFallbackEngine.Input(3,3,120000,120000,true,false,true,true,true,true);}
 @Test public void requiresRepeatedNoProgress(){assertEquals(FfxFallbackEngine.State.WAIT_ORIGINAL_TASK,FfxFallbackEngine.evaluate(new FfxFallbackEngine.Input(1,3,120000,120000,true,false,true,true,true,true)));}
 @Test public void transientUiNeverTriggersFallback(){assertEquals(FfxFallbackEngine.State.PAUSE_UNKNOWN_STATE,FfxFallbackEngine.evaluate(new FfxFallbackEngine.Input(9,3,999999,100,true,true,true,true,true,true)));}
 @Test public void requiresConfiguredTeamAndUnlockedMine(){assertEquals(FfxFallbackEngine.State.PAUSE_NOT_CONFIGURED,FfxFallbackEngine.evaluate(new FfxFallbackEngine.Input(3,3,120000,120000,true,false,false,true,true,true)));}
 @Test public void requiresSafeInterruptAndCheckpoint(){assertEquals(FfxFallbackEngine.State.PAUSE_UNSAFE_INTERRUPT,FfxFallbackEngine.evaluate(new FfxFallbackEngine.Input(3,3,120000,120000,true,false,true,true,false,true)));assertEquals(FfxFallbackEngine.State.PAUSE_CHECKPOINT_MISSING,FfxFallbackEngine.evaluate(new FfxFallbackEngine.Input(3,3,120000,120000,true,false,true,true,true,false)));}
 @Test public void proposesOnlyAfterAllGates(){assertEquals(FfxFallbackEngine.State.PROPOSE_SWITCH_TO_FFX,FfxFallbackEngine.evaluate(ready()));}
}
