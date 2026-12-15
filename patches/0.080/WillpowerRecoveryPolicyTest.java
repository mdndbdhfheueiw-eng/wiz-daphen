package com.wvdpocket;

import org.junit.Test;
import static org.junit.Assert.*;

public class WillpowerRecoveryPolicyTest {
    private static final long MIN = 60_000L;
    @Test public void willpowerRecoversOnePerSixMinutesAndKeepsRemainder() {
        WillpowerRecoveryPolicy.Recovery r = WillpowerRecoveryPolicy.recoverWillpower(
                50, 100, 0, 13 * MIN);
        assertEquals(52, r.current);
    }
    @Test public void willpowerRecoveryUsesFullTicksOnly() {
        WillpowerRecoveryPolicy.Recovery r = WillpowerRecoveryPolicy.recoverWillpower(
                50, 100, 0, 13 * MIN);
        assertEquals(52, r.current);
        assertEquals(12 * MIN, r.updatedAt);
    }
    @Test public void willpowerNeverExceedsCharacterCap() {
        WillpowerRecoveryPolicy.Recovery r = WillpowerRecoveryPolicy.recoverWillpower(
                99, 100, 0, 30 * MIN);
        assertEquals(100, r.current);
        assertEquals(30 * MIN, r.updatedAt);
    }
    @Test public void capsMustBeInConfiguredRange() {
        try { WillpowerRecoveryPolicy.recoverWillpower(10, 89, 0, MIN); fail(); }
        catch (IllegalArgumentException expected) { }
        try { WillpowerRecoveryPolicy.recoverWillpower(10, 111, 0, MIN); fail(); }
        catch (IllegalArgumentException expected) { }
    }
    @Test public void revivalCostIsExactlyThirtyAndRequiresEnoughWillpower() {
        assertTrue(WillpowerRecoveryPolicy.canRevive(30));
        assertFalse(WillpowerRecoveryPolicy.canRevive(29));
        assertEquals(30, WillpowerRecoveryPolicy.REVIVAL_COST);
    }
    @Test public void reigniteRestoresOneEveryTwoHoursUpToThree() {
        WillpowerRecoveryPolicy.Recovery r = WillpowerRecoveryPolicy.recoverReignite(
                0, 0, 5L * 60L * MIN);
        assertEquals(2, r.current);
        assertEquals(4L * 60L * MIN, r.updatedAt);
    }
    @Test public void reigniteNeverExceedsThree() {
        WillpowerRecoveryPolicy.Recovery r = WillpowerRecoveryPolicy.recoverReignite(
                2, 0, 8L * 60L * MIN);
        assertEquals(3, r.current);
        assertEquals(8L * 60L * MIN, r.updatedAt);
    }
    @Test public void clockRollbackIsRejected() {
        try { WillpowerRecoveryPolicy.recoverWillpower(40, 100, 10 * MIN, 9 * MIN); fail(); }
        catch (IllegalArgumentException expected) { }
    }
}
