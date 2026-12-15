package com.wvdpocket;
import org.junit.Test;
import static org.junit.Assert.*;

public class RecoveryPolicyResourceTest {
 @Test public void temporaryDeathRequiresThirtyWillpower() {
  assertEquals(RecoveryPolicyEngine.Decision.BLOCK,
   RecoveryPolicyEngine.evaluate(RecoveryPolicyEngine.DeathPhase.TEMPORARY_DEATH,
    RecoveryPolicyEngine.RevivalMethod.IN_BATTLE,RecoveryPolicyEngine.AshRisk.PROVEN_SAFE,
    29,true,true,"battle-death-1"));
  assertEquals(RecoveryPolicyEngine.Decision.PROPOSE_SAFE_REVIVAL,
   RecoveryPolicyEngine.evaluate(RecoveryPolicyEngine.DeathPhase.TEMPORARY_DEATH,
    RecoveryPolicyEngine.RevivalMethod.IN_BATTLE,RecoveryPolicyEngine.AshRisk.PROVEN_SAFE,
    30,true,true,"battle-death-2"));
 }
 @Test public void uncertainDeathOrRiskStillBlocksDespiteEnoughWillpower() {
  assertEquals(RecoveryPolicyEngine.Decision.BLOCK,
   RecoveryPolicyEngine.evaluate(RecoveryPolicyEngine.DeathPhase.UNKNOWN,
    RecoveryPolicyEngine.RevivalMethod.IN_BATTLE,RecoveryPolicyEngine.AshRisk.PROVEN_SAFE,
    100,true,true,"x"));
  assertEquals(RecoveryPolicyEngine.Decision.BLOCK,
   RecoveryPolicyEngine.evaluate(RecoveryPolicyEngine.DeathPhase.TEMPORARY_DEATH,
    RecoveryPolicyEngine.RevivalMethod.IN_BATTLE,RecoveryPolicyEngine.AshRisk.UNKNOWN,
    100,true,true,"x"));
 }
}
