package com.wvdpocket;
public final class RelicBrewFarmEngine {
 public enum AuraStatus{UNKNOWN,CONFIRMED_AURA,CONFIRMED_NORMAL}
 public enum State{INVALID_TARGET,TARGET_REACHED,PAUSE_UNKNOWN_INVENTORY,PAUSE_UNVERIFIED_ROUTE,NEEDS_CHAPTER_UNLOCK,PAUSE_UNVERIFIED_MONSTER,WAIT_AURA_IDENTIFICATION,SEARCH_NEXT_ENCOUNTER,PROPOSE_FIGHT_CONFIRMED_AURA,VERIFY_DROP,PAUSE_DROP_UNCONFIRMED}
 public static final class Input{
  public final int targetTotal,currentTotal;public final boolean inventoryKnown,routeVerified,chapterUnlocked,monsterVerified,battleWon,dropEvidenceConfirmed;public final AuraStatus auraStatus;
  public Input(int targetTotal,int currentTotal,boolean inventoryKnown,boolean routeVerified,boolean chapterUnlocked,boolean monsterVerified,AuraStatus auraStatus,boolean battleWon,boolean dropEvidenceConfirmed){this.targetTotal=targetTotal;this.currentTotal=currentTotal;this.inventoryKnown=inventoryKnown;this.routeVerified=routeVerified;this.chapterUnlocked=chapterUnlocked;this.monsterVerified=monsterVerified;this.auraStatus=auraStatus;this.battleWon=battleWon;this.dropEvidenceConfirmed=dropEvidenceConfirmed;}
 }
 private RelicBrewFarmEngine(){}
 public static State evaluate(Input i){if(i==null||i.targetTotal<=0)return State.INVALID_TARGET;if(!i.inventoryKnown||i.currentTotal<0)return State.PAUSE_UNKNOWN_INVENTORY;if(i.currentTotal>=i.targetTotal)return State.TARGET_REACHED;if(!i.routeVerified)return State.PAUSE_UNVERIFIED_ROUTE;if(!i.chapterUnlocked)return State.NEEDS_CHAPTER_UNLOCK;if(!i.monsterVerified)return State.PAUSE_UNVERIFIED_MONSTER;if(i.battleWon)return i.dropEvidenceConfirmed?State.VERIFY_DROP:State.PAUSE_DROP_UNCONFIRMED;if(i.auraStatus==null||i.auraStatus==AuraStatus.UNKNOWN)return State.WAIT_AURA_IDENTIFICATION;if(i.auraStatus==AuraStatus.CONFIRMED_AURA)return State.PROPOSE_FIGHT_CONFIRMED_AURA;return State.SEARCH_NEXT_ENCOUNTER;}
}
