package com.wvdpocket;
/** Bounded fallback planner for the configured FFX mining team; never interrupts on transient/unknown UI. */
public final class FfxFallbackEngine {
 public enum State{WAIT_ORIGINAL_TASK,PAUSE_UNKNOWN_STATE,PAUSE_NOT_CONFIGURED,PAUSE_UNSAFE_INTERRUPT,PAUSE_CHECKPOINT_MISSING,PROPOSE_SWITCH_TO_FFX}
 public static final class Input{
  public final int retries,maxRetries;public final long noProgressMs,timeoutMs;public final boolean originalTaskKnownStuck,transientUi,teamConfigured,mineUnlocked,safeToInterrupt,checkpointSaved;
  public Input(int retries,int maxRetries,long noProgressMs,long timeoutMs,boolean originalTaskKnownStuck,boolean transientUi,boolean teamConfigured,boolean mineUnlocked,boolean safeToInterrupt,boolean checkpointSaved){this.retries=retries;this.maxRetries=maxRetries;this.noProgressMs=noProgressMs;this.timeoutMs=timeoutMs;this.originalTaskKnownStuck=originalTaskKnownStuck;this.transientUi=transientUi;this.teamConfigured=teamConfigured;this.mineUnlocked=mineUnlocked;this.safeToInterrupt=safeToInterrupt;this.checkpointSaved=checkpointSaved;}
 }
 private FfxFallbackEngine(){}
 public static State evaluate(Input i){
  if(i==null||i.transientUi)return State.PAUSE_UNKNOWN_STATE;
  if(!i.originalTaskKnownStuck||i.retries<Math.max(1,i.maxRetries)||i.noProgressMs<Math.max(1L,i.timeoutMs))return State.WAIT_ORIGINAL_TASK;
  if(!i.teamConfigured||!i.mineUnlocked)return State.PAUSE_NOT_CONFIGURED;
  if(!i.safeToInterrupt)return State.PAUSE_UNSAFE_INTERRUPT;
  if(!i.checkpointSaved)return State.PAUSE_CHECKPOINT_MISSING;
  return State.PROPOSE_SWITCH_TO_FFX;
 }
}
