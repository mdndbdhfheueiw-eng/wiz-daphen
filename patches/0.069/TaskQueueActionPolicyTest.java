package com.wvdpocket;
import org.junit.Test;
import static org.junit.Assert.*;
public class TaskQueueActionPolicyTest {
 @Test public void allowsOnlyKnownOrdinaryActions(){
  assertTrue(TaskQueueActionPolicy.isAllowed("MOVE"));
  assertTrue(TaskQueueActionPolicy.isAllowed("USE_SKILL"));
  assertTrue(TaskQueueActionPolicy.isAllowed("COLLECT_ITEM"));
  assertFalse(TaskQueueActionPolicy.isAllowed("REVIVE"));
  assertFalse(TaskQueueActionPolicy.isAllowed("TEMPLE_REVIVE"));
  assertFalse(TaskQueueActionPolicy.isAllowed("FIRE_AFTER_DEATH"));
  assertFalse(TaskQueueActionPolicy.isAllowed("UNKNOWN"));
  assertFalse(TaskQueueActionPolicy.isAllowed(null));
 }
 @Test public void gateMustBeFullyProven(){
  assertTrue(TaskQueueActionPolicy.gateSatisfied(true,"PROVEN_NONE",true));
  assertFalse(TaskQueueActionPolicy.gateSatisfied(false,"PROVEN_NONE",true));
  assertFalse(TaskQueueActionPolicy.gateSatisfied(true,"UNKNOWN",true));
  assertFalse(TaskQueueActionPolicy.gateSatisfied(true,"POSSIBLE",true));
  assertFalse(TaskQueueActionPolicy.gateSatisfied(true,"PROVEN_NONE",false));
 }
}