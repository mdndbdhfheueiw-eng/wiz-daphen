package com.wvdpocket;
public final class RelicBrewUsePolicy {
 public enum Intoxication{NONE,LOW,HIGH,UNKNOWN} public enum Decision{BLOCK_DEFAULT,BLOCK_UNKNOWN_RISK,BLOCK_OVERDOSE_RISK,PROPOSE_USER_APPROVED_USE}
 private RelicBrewUsePolicy(){}
 public static Decision evaluate(boolean explicitUseEnabled,boolean effectVerified,Intoxication state,int plannedUses,int safeMaxUses){if(!explicitUseEnabled)return Decision.BLOCK_DEFAULT;if(!effectVerified||state==null||state==Intoxication.UNKNOWN)return Decision.BLOCK_UNKNOWN_RISK;if(state==Intoxication.HIGH||plannedUses<1||safeMaxUses<1||plannedUses>safeMaxUses)return Decision.BLOCK_OVERDOSE_RISK;return Decision.PROPOSE_USER_APPROVED_USE;}
}
