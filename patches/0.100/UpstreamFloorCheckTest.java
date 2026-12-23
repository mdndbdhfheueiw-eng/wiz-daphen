package com.wvdpocket;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class UpstreamFloorCheckTest {
    @Test public void parsesSingleTemplate() {
        UpstreamFloorCheck check=UpstreamFloorCheck.parse("stair_DH_R4");
        assertTrue(check.isValid());
        assertEquals(1,check.templateAlternatives.size());
        assertTrue(check.acceptsObservedTemplate("stair_DH_R4"));
        assertFalse(check.acceptsObservedTemplate("stair_DH_R5"));
    }

    @Test public void parsesOrderedAlternativeTemplates() throws Exception {
        UpstreamFloorCheck check=UpstreamFloorCheck.parse(
            new JSONArray().put("FFXI/stair_zone4").put("FFXI/stair_zone3"));
        assertTrue(check.isValid());
        assertEquals(2,check.templateAlternatives.size());
        assertTrue(check.acceptsObservedTemplate("FFXI/stair_zone3"));
        assertFalse(check.acceptsObservedTemplate("stair_DH_R4"));
        assertFalse(check.mayDispatch());
    }

    @Test public void rejectsInvalidFloorCheckShapes() throws Exception {
        assertEquals(UpstreamFloorCheck.Status.MISSING,UpstreamFloorCheck.parse(null).status);
        assertEquals(UpstreamFloorCheck.Status.INVALID_TYPE,UpstreamFloorCheck.parse(7).status);
        assertEquals(UpstreamFloorCheck.Status.EMPTY_ALTERNATIVE,
            UpstreamFloorCheck.parse(new JSONArray().put("stair_A").put(JSONObject.NULL)).status);
        assertEquals(UpstreamFloorCheck.Status.EMPTY_ALTERNATIVE,
            UpstreamFloorCheck.parse("").status);
    }
}
