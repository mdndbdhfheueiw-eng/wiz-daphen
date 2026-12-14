package com.wvdpocket;
import org.junit.Test;
import static org.junit.Assert.*;

public class TaskExecutionCoordinatorTest {
 private AutoTaskEngine.Input safe(String id) {
  return new AutoTaskEngine.Input(AutoTaskEngine.Action.MOVE,
   AutoTaskEngine.UiCertainty.VERIFIED,AutoTaskEngine.AshRisk.PROVEN_NONE,
   true,true,false,true,0,2,id);
 }
 private AutoTaskEngine.Input unsafe() {
  return new AutoTaskEngine.Input(AutoTaskEngine.Action.TEMPLE_REVIVE,
   AutoTaskEngine.UiCertainty.VERIFIED,AutoTaskEngine.AshRisk.PROVEN_NONE,
   true,true,false,true,0,2,"revive");
 }
 @Test public void enqueueRejectsDuplicatesAndBlankIds() {
  TaskExecutionCoordinator q=new TaskExecutionCoordinator();
  assertFalse(q.enqueue(" ",safe("s")));
  assertTrue(q.enqueue("a",safe("a")));
  assertFalse(q.enqueue("a",safe("a")));
 }
 @Test public void prepareDoesNotDispatchAndRequiresExplicitHandoff() {
  TaskExecutionCoordinator q=new TaskExecutionCoordinator();
  q.enqueue("a",safe("a"));
  TaskExecutionCoordinator.Task t=q.prepareNext();
  assertEquals(TaskExecutionCoordinator.State.READY,t.getState());
  assertEquals(0,t.getAttempts());
  assertFalse(q.verify("a",true,false));
  assertTrue(q.markDispatched("a"));
  assertEquals(TaskExecutionCoordinator.State.VERIFYING,t.getState());
 }
 @Test public void onlyPositiveEvidenceCompletesTask() {
  TaskExecutionCoordinator q=new TaskExecutionCoordinator();
  q.enqueue("a",safe("a")); q.prepareNext(); q.markDispatched("a");
  assertTrue(q.verify("a",false,false));
  assertEquals(TaskExecutionCoordinator.State.PAUSED,q.snapshot().get(0).getState());
 }
 @Test public void retryIsBoundedAndRequiresNewPreparation() {
  TaskExecutionCoordinator q=new TaskExecutionCoordinator();
  q.enqueue("a",safe("a")); q.prepareNext(); q.markDispatched("a");
  q.verify("a",false,true);
  assertEquals(TaskExecutionCoordinator.State.RETRY_WAIT,q.snapshot().get(0).getState());
 }
 @Test public void forbiddenRevivalIsBlockedInQueue() {
  TaskExecutionCoordinator q=new TaskExecutionCoordinator();
  q.enqueue("danger",unsafe());
  TaskExecutionCoordinator.Task t=q.prepareNext();
  assertEquals(TaskExecutionCoordinator.State.BLOCKED,t.getState());
  assertFalse(q.markDispatched("danger"));
 }
 @Test public void pauseAllPreventsPreparationUntilResumed() {
  TaskExecutionCoordinator q=new TaskExecutionCoordinator();
  q.enqueue("a",safe("a")); q.pauseAll("安全暂停");
  assertNull(q.prepareNext());
  q.resumeQueue();
  assertEquals(TaskExecutionCoordinator.State.READY,q.prepareNext().getState());
 }
}
