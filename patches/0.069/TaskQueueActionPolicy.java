package com.wvdpocket;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
/** Explicit allow-list shared by task queue persistence and future dispatch adapters. */
public final class TaskQueueActionPolicy {
 private static final Set<String> ALLOWED=Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
  "MOVE","SELECT_TARGET","USE_SKILL","DEFEND","INTERACT","OPEN_MENU","START_BATTLE",
  "COLLECT_ITEM","RETURN_TO_GUILD","SWITCH_CONFIGURED_TEAM")));
 private TaskQueueActionPolicy(){}
 public static boolean isAllowed(String action){return action!=null && ALLOWED.contains(action);}
 public static boolean gateSatisfied(boolean uiVerified,String ashRisk,boolean preconditionsVerified){
  return uiVerified && "PROVEN_NONE".equals(ashRisk) && preconditionsVerified;
 }
}