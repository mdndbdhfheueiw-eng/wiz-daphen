package com.wvdpocket;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class UpstreamTaskDefinitionTest {
    @Test public void parsesTargetPointsAndDungeonRoute() throws Exception {
        JSONObject item = new JSONObject();
        item.put("_TYPE", "dungeon");
        item.put("questName", "测试任务");
        item.put("questCategory", "主线");
        item.put("_TARGETINFOLIST", new JSONArray()
                .put(new JSONArray().put("chest"))
                .put(new JSONArray().put("position").put("左上").put(new JSONArray().put(10).put(20))));
        item.put("_EOT", new JSONArray()
                .put(new JSONArray().put("town").put("EOT"))
                .put(new JSONArray().put("L1").put("TradeWaterway").put("input swipe 1 2 3 4")));
        UpstreamTaskDefinition d = UpstreamTaskDefinition.parseTask("sample", item);
        assertEquals("sample", d.id);
        assertEquals(2, d.targets.size());
        assertEquals("chest", d.targets.get(0).target);
        assertEquals(2, d.route.size());
        assertEquals("L1", d.route.get(1).level);
        assertEquals("TradeWaterway", d.route.get(1).action);
        assertEquals(1, d.route.get(1).arguments.length());
        assertFalse(d.isExecutable());
        assertEquals(UpstreamTaskDefinition.STATUS_PARSED_NOT_EXECUTABLE, d.status);
    }

    @Test public void preservesSpecialJunkCallbackMetadata() throws Exception {
        JSONObject item = new JSONObject();
        item.put("_TYPE", "dungeon");
        item.put("_SPECIALJUNK", "fairy");
        item.put("_SPECIALJUNK_CALLBACK", "shiphold-fairy");
        UpstreamTaskDefinition d = UpstreamTaskDefinition.parseTask("fairy", item);
        assertTrue(d.hasSpecialJunkCallback());
        assertEquals("fairy", d.specialJunk);
        assertEquals("shiphold-fairy", d.specialJunkCallback);
    }

    @Test public void parsesWholeCatalogue() throws Exception {
        JSONObject catalog = new JSONObject();
        catalog.put("a", new JSONObject().put("_TYPE", "dungeon"));
        catalog.put("b", new JSONObject().put("_TYPE", "quest"));
        assertEquals(2, UpstreamTaskDefinition.parseCatalog(catalog).size());
    }

    @Test public void parsesEveryImportedUpstreamTaskDefinition() throws Exception {
        java.io.InputStream in = getClass().getClassLoader().getResourceAsStream("quest.json");
        assertNotNull("upstream quest.json test fixture missing", in);
        java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        byte[] buffer = new byte[8192]; int n;
        while ((n = in.read(buffer)) > 0) out.write(buffer, 0, n);
        in.close();
        JSONObject catalog = new JSONObject(new String(out.toByteArray(), java.nio.charset.StandardCharsets.UTF_8));
        java.util.List<UpstreamTaskDefinition> parsed = UpstreamTaskDefinition.parseCatalog(catalog);
        int targetCount = 0, routeCount = 0, callbackCount = 0;
        for (UpstreamTaskDefinition d : parsed) {
            targetCount += d.targets.size(); routeCount += d.route.size();
            if (d.hasSpecialJunkCallback()) callbackCount++;
            assertFalse("source task must not be executable from parsing alone", d.isExecutable());
        }
        assertEquals(62, parsed.size());
        assertEquals(168, targetCount);
        assertEquals(150, routeCount);
        assertEquals(2, callbackCount);
    }
    @Test public void rejectsUnsupportedTaskType() throws Exception {
        try {
            UpstreamTaskDefinition.parseTask("bad", new JSONObject().put("_TYPE", "unknown"));
            fail("unsupported task type must be rejected");
        } catch (UpstreamTaskDefinition.ParseException expected) {
            assertTrue(expected.getMessage().contains("Unsupported task type"));
        }
    }

    @Test public void rejectsMalformedTargetRow() throws Exception {
        JSONObject item = new JSONObject().put("_TYPE", "dungeon")
                .put("_TARGETINFOLIST", new JSONArray().put(JSONObject.NULL));
        try {
            UpstreamTaskDefinition.parseTask("bad", item);
            fail("malformed target must be rejected");
        } catch (UpstreamTaskDefinition.ParseException expected) {
            assertTrue(expected.getMessage().contains("Malformed target"));
        }
    }

    @Test public void rejectsMalformedRouteRow() throws Exception {
        JSONObject item = new JSONObject().put("_TYPE", "quest")
                .put("_EOT", new JSONArray().put(new JSONArray().put("town")));
        try {
            UpstreamTaskDefinition.parseTask("bad", item);
            fail("malformed route must be rejected");
        } catch (UpstreamTaskDefinition.ParseException expected) {
            assertTrue(expected.getMessage().contains("Malformed route"));
        }
    }
}
