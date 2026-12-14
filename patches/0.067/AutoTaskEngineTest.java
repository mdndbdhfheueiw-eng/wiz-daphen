package com.wvdpocket;
import org.junit.Test;
import static org.junit.Assert.*;
public class AutoTaskEngineTest {
 private AutoTaskEngine.Input input(AutoTaskEngine.Action a) {
  return new AutoTaskEngine.Input(a,AutoTaskEngine.UiCertainty.VERIFIED,
   AutoTaskEngine.AshRisk.PROVEN_NONE,true,true,false,true,0,3,"step-001");
 }
 @Test public void allowsOnlyVerifiedConfiguredOrdinaryStep() {
  assertEquals(AutoTaskEngine.Decision.EXECUTE_STEP,AutoTaskEngine.evaluate(input(AutoTaskEngine.Action.USE_SKILL)));
 }
 @Test public void allRevivalVariantsAreBlocked() {
  for(AutoTaskEngine.Action a:new AutoTaskEngine.Action[]{AutoTaskEngine.Action.REVIVE,
   AutoTaskEngine.Action.TEMPLE_REVIVE,AutoTaskEngine.Action.FIRE_AFTER_DEATH})
   assertEquals(AutoTaskEngine.Decision.BLOCK_FORBIDDEN_ACTION,AutoTaskEngine.evaluate(input(a)));
 }
 @Test public void unknownActionIsBlocked() {
  assertEquals(AutoTaskEngine.Decision.BLOCK_FORBIDDEN_ACTION,AutoTaskEngine.evaluate(input(AutoTaskEngine.Action.UNKNOWN)));
 }
 @Test public void uncertainUiOrAshRiskPauses() {
  AutoTaskEngine.Input base=input(AutoTaskEngine.Action.MOVE);
  assertEquals(AutoTaskEngine.Decision.PAUSE_AND_REVIEW,AutoTaskEngine.evaluate(
   new AutoTaskEngine.Input(base.action,AutoTaskEngine.UiCertainty.AMBIGUOUS,base.ashRisk,true,true,false,true,0,3,"s")));
  assertEquals(AutoTaskEngine.Decision.PAUSE_AND_REVIEW,AutoTaskEngine.evaluate(
   new AutoTaskEngine.Input(base.action,base.certainty,AutoTaskEngine.AshRisk.UNKNOWN,true,true,false,true,0,3,"s")));
 }
 @Test public void duplicateAndRetryLimitAreBounded() {
  AutoTaskEngine.Input b=input(AutoTaskEngine.Action.MOVE);
  assertEquals(AutoTaskEngine.Decision.WAIT_FOR_PROGRESS,AutoTaskEngine.evaluate(
   new AutoTaskEngine.Input(b.action,b.certainty,b.ashRisk,true,true,true,true,0,3,"s")));
  assertEquals(AutoTaskEngine.Decision.PAUSE_AND_REVIEW,AutoTaskEngine.evaluate(
   new AutoTaskEngine.Input(b.action,b.certainty,b.ashRisk,true,true,false,true,3,3,"s")));
 }
 @Test public void noUnconfiguredTargetsOrMissingStepId() {
  AutoTaskEngine.Input b=input(AutoTaskEngine.Action.MOVE);
  assertEquals(AutoTaskEngine.Decision.PAUSE_AND_REVIEW,AutoTaskEngine.evaluate(
   new AutoTaskEngine.Input(b.action,b.certainty,b.ashRisk,false,true,false,true,0,3,"s")));
  assertEquals(AutoTaskEngine.Decision.PAUSE_AND_REVIEW,AutoTaskEngine.evaluate(
   new AutoTaskEngine.Input(b.action,b.certainty,b.ashRisk,true,true,false,true,0,3," ")));
 }
}
