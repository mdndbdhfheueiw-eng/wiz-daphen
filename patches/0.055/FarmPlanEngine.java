package com.wvdpocket;
import java.util.ArrayList;import java.util.Collections;import java.util.List;
/** Deterministic target-quantity planner. It proposes a source; it never performs game actions. */
public final class FarmPlanEngine {
 public enum SourceType{MONSTER_DROP,CHEST,GATHERING,QUEST,PURCHASE,EXCHANGE,CRAFT,UNKNOWN}
 public enum State{READY,TARGET_REACHED,PAUSED_UNKNOWN_INVENTORY,PAUSED_BAG_FULL,NEEDS_UNLOCK,PAUSED_NO_VERIFIED_SOURCE,INVALID_TARGET}
 public static final class Source{
  public final String id;public final SourceType type;public final boolean unlocked,available,verified,storyChoice,purchaseAuthorized;
  public Source(String id,SourceType type,boolean unlocked,boolean available,boolean verified,boolean storyChoice,boolean purchaseAuthorized){this.id=id;this.type=type;this.unlocked=unlocked;this.available=available;this.verified=verified;this.storyChoice=storyChoice;this.purchaseAuthorized=purchaseAuthorized;}
 }
 public static final class Target{
  public final String itemId;public final int targetTotal,currentTotal,freeSlots;public final boolean inventoryKnown;public final List<Source> sources;
  public Target(String itemId,int targetTotal,int currentTotal,int freeSlots,boolean inventoryKnown,List<Source> sources){this.itemId=itemId;this.targetTotal=targetTotal;this.currentTotal=currentTotal;this.freeSlots=freeSlots;this.inventoryKnown=inventoryKnown;this.sources=sources==null?Collections.emptyList():new ArrayList<>(sources);}
 }
 public static final class Decision{
  public final State state;public final String sourceId,reason;public final int missing;
  Decision(State state,String sourceId,String reason,int missing){this.state=state;this.sourceId=sourceId;this.reason=reason;this.missing=missing;}
 }
 private FarmPlanEngine(){}
 public static Decision evaluate(Target t){
  if(t==null||t.itemId==null||t.itemId.trim().isEmpty()||t.targetTotal<=0)return new Decision(State.INVALID_TARGET,null,"item ID and positive target total are required",0);
  if(!t.inventoryKnown||t.currentTotal<0)return new Decision(State.PAUSED_UNKNOWN_INVENTORY,null,"inventory count is unknown; do not estimate",0);
  int missing=Math.max(0,t.targetTotal-t.currentTotal);
  if(missing==0)return new Decision(State.TARGET_REACHED,null,"final owned quantity reached",0);
  if(t.freeSlots<=0)return new Decision(State.PAUSED_BAG_FULL,null,"inventory is full",missing);
  boolean locked=false;
  for(Source s:t.sources){if(s==null||s.id==null||!s.verified||!s.available||s.storyChoice)continue;if(!s.unlocked){locked=true;continue;}if(s.type==SourceType.PURCHASE&&!s.purchaseAuthorized)continue;return new Decision(State.READY,s.id,"verified source selected; proposed only",missing);}
  if(locked)return new Decision(State.NEEDS_UNLOCK,null,"all matching verified sources are locked",missing);
  return new Decision(State.PAUSED_NO_VERIFIED_SOURCE,null,"no verified and authorized source is available",missing);
 }
}
