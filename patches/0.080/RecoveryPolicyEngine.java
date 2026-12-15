package com.wvdpocket;
/** Immutable fail-closed revival policy. It can approve a proposal, never execute it. */
public final class RecoveryPolicyEngine {
 public enum DeathPhase{ALIVE,TEMPORARY_DEATH,FINAL_DEATH,ASHEN,UNKNOWN}
 public enum RevivalMethod{IN_BATTLE,TEMPLE,REBIRTH_FIRE,ITEM,NONE,UNKNOWN}
 public enum AshRisk{PROVEN_SAFE,RISK,UNKNOWN}
 public enum Decision{NO_REVIVAL_NEEDED,PROPOSE_SAFE_REVIVAL,BLOCK}
 public static final int TEMPLE_WILLPOWER_MINIMUM=60;
 private RecoveryPolicyEngine(){}
 public static Decision evaluate(DeathPhase phase,RevivalMethod method,AshRisk risk,int willpower,boolean autoRevivalConfigured,boolean evidenceVerified,String evidenceId){
  if(phase==DeathPhase.ALIVE)return Decision.NO_REVIVAL_NEEDED;
  if(phase==DeathPhase.ASHEN||phase==DeathPhase.UNKNOWN)return Decision.BLOCK;
  if(method==null||method==RevivalMethod.NONE||method==RevivalMethod.UNKNOWN)return Decision.BLOCK;
  // Temporary death is recoverable only in battle; final death requires temple revival.
  if(phase==DeathPhase.TEMPORARY_DEATH&&method!=RevivalMethod.IN_BATTLE)return Decision.BLOCK;
  if(phase==DeathPhase.FINAL_DEATH&&method!=RevivalMethod.TEMPLE)return Decision.BLOCK;
  if(phase!=DeathPhase.TEMPORARY_DEATH&&phase!=DeathPhase.FINAL_DEATH)return Decision.BLOCK;
  if(risk!=AshRisk.PROVEN_SAFE||!evidenceVerified||evidenceId==null||evidenceId.trim().isEmpty())return Decision.BLOCK;
  if(method==RevivalMethod.TEMPLE&&willpower<TEMPLE_WILLPOWER_MINIMUM)return Decision.BLOCK;
  if(method==RevivalMethod.IN_BATTLE&&phase==DeathPhase.TEMPORARY_DEATH&&willpower<WillpowerRecoveryPolicy.REVIVAL_COST)return Decision.BLOCK;
  if(!autoRevivalConfigured)return Decision.BLOCK;
  return Decision.PROPOSE_SAFE_REVIVAL;
 }
}
