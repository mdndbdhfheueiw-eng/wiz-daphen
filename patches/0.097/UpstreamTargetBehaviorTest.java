package com.wvdpocket;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class UpstreamTargetBehaviorTest {
    @Test public void classifiesDesktopSpecialTargets() {
        assertEquals(UpstreamTargetBehavior.Kind.AUTO_CHEST, UpstreamTargetBehavior.classify("chest_auto").kind);
        assertEquals(UpstreamTargetBehavior.Kind.AUTO_MARK, UpstreamTargetBehavior.classify("mark_auto").kind);
        assertEquals(UpstreamTargetBehavior.Kind.LEAVE_DUNGEON, UpstreamTargetBehavior.classify("leaveDung").kind);
        assertEquals(UpstreamTargetBehavior.Kind.STAIR, UpstreamTargetBehavior.classify("stair_DH_R4").kind);
        assertEquals(UpstreamTargetBehavior.Kind.HARKEN, UpstreamTargetBehavior.classify("Bharken2").kind == UpstreamTargetBehavior.Kind.HARKEN
            ? UpstreamTargetBehavior.Kind.HARKEN : UpstreamTargetBehavior.Kind.UNKNOWN);
    }

    @Test public void preservesSafetyBoundaryForEveryTarget() throws Exception {
        JSONObject raw = new JSONObject()
            .put("_TYPE", "dungeon")
            .put("_TARGETINFOLIST", new JSONArray()
                .put(new JSONArray().put("chest_auto"))
                .put(new JSONArray().put("position").put("左上").put(new JSONArray().put(25).put(22)))
                .put(new JSONArray().put("chest")))
            .put("_EOT", new JSONArray());
        UpstreamTaskDefinition task = UpstreamTaskDefinition.parseTask("fixture", raw);
        for (UpstreamTargetBehavior.Target target : UpstreamTargetBehavior.classifyAll(task)) {
            assertNotNull(target.kind);
            assertFalse(UpstreamTargetBehavior.mayDispatch(target));
        }
        assertEquals(3, UpstreamTargetBehavior.classifyAll(task).size());
    }

    @Test public void automaticButtonsRequireAvailabilityCheck() {
        assertTrue(UpstreamTargetBehavior.classify("chest_auto").needsButtonAvailabilityCheck);
        assertTrue(UpstreamTargetBehavior.classify("mark_auto").needsButtonAvailabilityCheck);
        assertFalse(UpstreamTargetBehavior.classify("position").needsButtonAvailabilityCheck);
    }
}
