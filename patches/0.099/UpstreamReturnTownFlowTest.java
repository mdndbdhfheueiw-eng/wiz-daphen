package com.wvdpocket;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class UpstreamReturnTownFlowTest {
    @Test public void parsesFullUpstreamRttTuple() throws Exception {
        JSONArray raw=new JSONArray().put("City_DHI")
            .put("input swipe 54 1346 302 1571").put(new JSONArray().put(500).put(1100));
        UpstreamReturnTownFlow flow=UpstreamReturnTownFlow.parse(raw);
        assertTrue(flow.isValid());
        assertEquals("City_DHI",flow.cityTemplate);
        assertEquals(UpstreamRouteHintParser.Kind.SAFE_SWIPE_HINT,flow.swipeHint.kind);
        assertEquals(54,flow.swipeHint.x1);
        assertEquals(1571,flow.swipeHint.y2);
        assertEquals(Integer.valueOf(500),flow.fallbackCoordinate.get(0));
        assertEquals(Integer.valueOf(1100),flow.fallbackCoordinate.get(1));
        assertFalse(flow.mayDispatch());
    }

    @Test public void acceptsTemplateOnlyAndTemplateWithNullSwipe() throws Exception {
        assertTrue(UpstreamReturnTownFlow.parse(new JSONArray().put("City_DHI")).isValid());
        assertTrue(UpstreamReturnTownFlow.parse(new JSONArray().put("City_DHI").put(JSONObject.NULL)).isValid());
    }

    @Test public void rejectsUnsafeOrMalformedRttData() throws Exception {
        assertEquals(UpstreamReturnTownFlow.Status.MISSING_TEMPLATE,
            UpstreamReturnTownFlow.parse(new JSONArray()).status);
        assertEquals(UpstreamReturnTownFlow.Status.INVALID_SWIPE,
            UpstreamReturnTownFlow.parse(new JSONArray().put("City").put("input tap 2 3")).status);
        assertEquals(UpstreamReturnTownFlow.Status.INVALID_COORDINATE,
            UpstreamReturnTownFlow.parse(new JSONArray().put("City").put(JSONObject.NULL)
                .put(new JSONArray().put(-1).put(5))).status);
        assertEquals(UpstreamReturnTownFlow.Status.INVALID_SHAPE,
            UpstreamReturnTownFlow.parse(new JSONArray().put("City").put(JSONObject.NULL)
                .put(new JSONArray().put(1).put(2)).put("extra")).status);
    }
}
