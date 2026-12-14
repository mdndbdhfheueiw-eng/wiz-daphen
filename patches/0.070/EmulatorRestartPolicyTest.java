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

    @Test public void doesNotRestartWhenUnsafeOrLoopOnPendingRequest() {
        EmulatorRestartPolicy p = new EmulatorRestartPolicy();
        for (int i=0;i<10;i++) p.observeCommand(false, false, true, i*1000L);
        assertEquals(EmulatorRestartPolicy.Decision.RESTART_ALLOWED,
                p.observeCommand(false, false, true, 11000L));
        assertEquals(EmulatorRestartPolicy.Decision.COOLDOWN,
                p.observeCommand(false, false, true, 12000L));
        assertTrue(p.confirmRestartStarted(13000L));
        assertEquals(EmulatorRestartPolicy.Decision.WAIT_FOR_RECOVERY,
                p.observeCommand(false, false, true, 14000L));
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
        for (int i=0;i<10;i++) p.observeCommand(false, false, true, i*1000L);
        assertEquals(EmulatorRestartPolicy.Decision.PAUSE_FOR_REVIEW,
                p.observeCommand(false, false, false, 11000L));
    }

    @Test public void limitsRestartsToTwoPerThirtyMinutes() {
        EmulatorRestartPolicy p = new EmulatorRestartPolicy();
        for (int round=0; round<2; round++) {
            for (int i=0;i<10;i++) p.observeCommand(false, false, true, round*600000L+i);
            assertEquals(EmulatorRestartPolicy.Decision.RESTART_ALLOWED,
                    p.observeCommand(false, false, true, round*600000L+100));
            assertTrue(p.confirmRestartStarted(round*600000L+101));
            p.observeCommand(true, true, true, round*600000L+102);
        }
        for (int i=0;i<10;i++) p.observeCommand(false, false, true, 1200100L+i);
        assertEquals(EmulatorRestartPolicy.Decision.PAUSE_FOR_REVIEW,
                p.observeCommand(false, false, true, 1200200L));
    }
}
