package com.wvdpocket;

import org.junit.Test;
import static org.junit.Assert.*;

public class BackgroundTaskGateTest {
    private BackgroundTaskGate.Snapshot good(boolean overlay) {
        return new BackgroundTaskGate.Snapshot(true,true,overlay,false,false,true,0.95,500,true);
    }
    @Test public void overlayVisibilityDoesNotPauseGameSession() {
        assertEquals(BackgroundTaskGate.Decision.ALLOW_VERIFIED_STEP,
                BackgroundTaskGate.evaluate(good(true),true));
        assertEquals(BackgroundTaskGate.Decision.ALLOW_VERIFIED_STEP,
                BackgroundTaskGate.evaluate(good(false),true));
    }
    @Test public void backgroundGameMustPauseInput() {
        BackgroundTaskGate.Snapshot s = new BackgroundTaskGate.Snapshot(true,false,true,false,false,true,0.99,100,true);
        assertEquals(BackgroundTaskGate.Decision.PAUSE,BackgroundTaskGate.evaluate(s,true));
    }
    @Test public void staleOrRevokedCaptureMustPause() {
        BackgroundTaskGate.Snapshot stale = new BackgroundTaskGate.Snapshot(true,true,true,false,false,true,0.99,5000,true);
        BackgroundTaskGate.Snapshot revoked = new BackgroundTaskGate.Snapshot(true,true,true,false,true,true,0.99,100,true);
        assertEquals(BackgroundTaskGate.Decision.PAUSE,BackgroundTaskGate.evaluate(stale,true));
        assertEquals(BackgroundTaskGate.Decision.PAUSE,BackgroundTaskGate.evaluate(revoked,true));
    }
    @Test public void uncertainOcrAllowsObservationOnly() {
        BackgroundTaskGate.Snapshot s = new BackgroundTaskGate.Snapshot(true,true,true,false,false,true,0.55,200,true);
        assertEquals(BackgroundTaskGate.Decision.OBSERVE_ONLY,BackgroundTaskGate.evaluate(s,true));
    }
    @Test public void noRecognizedGameStateCannotTriggerActions() {
        BackgroundTaskGate.Snapshot s = new BackgroundTaskGate.Snapshot(true,true,true,false,false,true,0.99,200,false);
        assertEquals(BackgroundTaskGate.Decision.OBSERVE_ONLY,BackgroundTaskGate.evaluate(s,true));
    }
}
