package com.wvdpocket;

import org.junit.Test;
import static org.junit.Assert.*;

public class EmulatorRestartPolicyTest {
    @Test public void waitsUntilTenConsecutiveFailures() {
        EmulatorRestartPolicy p = new EmulatorRestartPolicy();
        for (int i=0;i<9;i++)
            assertEquals(EmulatorRestartPolicy.Decision.WAIT_FOR_RECOVERY,
                    p.observeCommand(false, false, true, i*1000L));
        assertEquals(EmulatorRestartPolicy.Decision.RESTART_ALLOWED,
                p.observeCommand(false, false, true, 9000L));
    }

    @Test public void doesNotLoopOnPendingRequest() {
        EmulatorRestartPolicy p = new EmulatorRestartPolicy();
        for (int i=0;i<9;i++)
            assertEquals(EmulatorRestartPolicy.Decision.WAIT_FOR_RECOVERY,
                    p.observeCommand(false, false, true, i*1000L));
        assertEquals(EmulatorRestartPolicy.Decision.RESTART_ALLOWED,
                p.observeCommand(false, false, true, 9000L));
        assertEquals(EmulatorRestartPolicy.Decision.COOLDOWN,
                p.observeCommand(false, false, true, 10000L));
        assertTrue(p.confirmRestartStarted(11000L));
        assertEquals(EmulatorRestartPolicy.Decision.WAIT_FOR_RECOVERY,
                p.observeCommand(false, false, true, 12000L));
    }

    @Test public void successfulCommandResetsFailureStreak() {
        EmulatorRestartPolicy p = new EmulatorRestartPolicy();
        for (int i=0;i<9;i++) p.observeCommand(false, false, true, i*1000L);
        assertEquals(EmulatorRestartPolicy.Decision.CONTINUE,
                p.observeCommand(true, true, true, 10000L));
        assertEquals(0, p.getConsecutiveFailures());
    }

    @Test public void requiresSafeRestartWindow() {
        EmulatorRestartPolicy p = new EmulatorRestartPolicy();
        for (int i=0;i<9;i++) p.observeCommand(false, false, true, i*1000L);
        assertEquals(EmulatorRestartPolicy.Decision.PAUSE_FOR_REVIEW,
                p.observeCommand(false, false, false, 9000L));
    }

    @Test public void limitsRestartsToTwoPerThirtyMinutes() {
        EmulatorRestartPolicy p = new EmulatorRestartPolicy();
        for (int round=0; round<2; round++) {
            long base = round*600000L;
            for (int i=0;i<9;i++) p.observeCommand(false, false, true, base+i);
            assertEquals(EmulatorRestartPolicy.Decision.RESTART_ALLOWED,
                    p.observeCommand(false, false, true, base+9));
            assertTrue(p.confirmRestartStarted(base+10));
            p.observeCommand(true, true, true, base+11);
        }
        for (int i=0;i<9;i++) p.observeCommand(false, false, true, 1200100L+i);
        assertEquals(EmulatorRestartPolicy.Decision.PAUSE_FOR_REVIEW,
                p.observeCommand(false, false, true, 1200109L));
    }
}
