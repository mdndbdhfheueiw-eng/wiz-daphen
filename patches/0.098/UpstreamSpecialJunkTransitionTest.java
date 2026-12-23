package com.wvdpocket;

import org.json.JSONObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class UpstreamSpecialJunkTransitionTest {
    @Test public void validatesBothPinnedUpstreamCallbacks() throws Exception {
        JSONObject catalog = new JSONObject()
            .put("shiphold-find", new JSONObject()
                .put("_TYPE", "dungeon").put("_SPECIALJUNK", "fairy")
                .put("_SPECIALJUNK_CALLBACK", "shiphold-fairy"))
            .put("shiphold-fairy", new JSONObject().put("_TYPE", "dungeon"))
            .put("fortress-B8F_entrance", new JSONObject()
                .put("_TYPE", "dungeon").put("_SPECIALJUNK", "fairy")
                .put("_SPECIALJUNK_CALLBACK", "fortress-B8F_trap"))
            .put("fortress-B8F_trap", new JSONObject().put("_TYPE", "dungeon"));
        java.util.List<UpstreamSpecialJunkTransition.Handoff> handoffs =
            UpstreamSpecialJunkTransition.inspectCatalog(catalog);
        assertEquals(2, handoffs.size());
        for (UpstreamSpecialJunkTransition.Handoff handoff : handoffs) {
            assertTrue(handoff.valid);
            assertTrue(handoff.callbackTaskExists);
            assertEquals("fairy", handoff.itemToken);
            assertFalse(UpstreamSpecialJunkTransition.maySwitch(handoff, true));
        }
    }

    @Test public void rejectsMissingOrSelfReferencingCallback() throws Exception {
        JSONObject catalog = new JSONObject()
            .put("missing", new JSONObject().put("_TYPE", "quest")
                .put("_SPECIALJUNK", "fairy").put("_SPECIALJUNK_CALLBACK", "absent"))
            .put("self", new JSONObject().put("_TYPE", "quest")
                .put("_SPECIALJUNK", "fairy").put("_SPECIALJUNK_CALLBACK", "self"));
        java.util.List<UpstreamSpecialJunkTransition.Handoff> handoffs =
            UpstreamSpecialJunkTransition.inspectCatalog(catalog);
        assertEquals(2, handoffs.size());
        for (UpstreamSpecialJunkTransition.Handoff handoff : handoffs) assertFalse(handoff.valid);
    }

    @Test public void metadataNeverArmsAutomaticSwitch() throws Exception {
        JSONObject catalog = new JSONObject().put("a", new JSONObject().put("_TYPE", "quest")
            .put("_SPECIALJUNK", "fairy").put("_SPECIALJUNK_CALLBACK", "b"))
            .put("b", new JSONObject().put("_TYPE", "quest"));
        UpstreamSpecialJunkTransition.Handoff handoff =
            UpstreamSpecialJunkTransition.inspectCatalog(catalog).get(0);
        assertFalse(UpstreamSpecialJunkTransition.maySwitch(handoff, false));
        assertFalse(UpstreamSpecialJunkTransition.maySwitch(handoff, true));
    }
}
