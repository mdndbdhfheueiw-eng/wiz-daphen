package com.wvdpocket;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class UpstreamTaskBehaviorProfileTest {
    @Test public void preservesAllKnownBehaviorHooks() throws Exception {
        JSONObject raw = new JSONObject()
            .put("_TYPE", "dungeon")
            .put("questName", "测试")
            .put("_FloorCheck", "stair_DH_R4")
            .put("_RTT", new JSONArray().put("City_DHI"))
            .put("_SPECIALDIALOGOPTION", new JSONArray().put("buy_bone"))
            .put("_SPECIALFORCESTOPINGSYMBOL", "stop.png")
            .put("_SPECIALJUNK", "fairy")
            .put("_SPECIALJUNK_CALLBACK", "shiphold-fairy");
        UpstreamTaskBehaviorProfile p = UpstreamTaskBehaviorProfile.parse("sample", raw);
        assertTrue(p.hasFloorCheck());
        assertTrue(p.hasReturnToTownFlow());
        assertTrue(p.hasSpecialDialog());
        assertTrue(p.hasForceStopSymbol());
        assertTrue(p.hasSpecialJunkCallback());
        assertFalse(p.isExecutable());
    }

    @Test public void inventoriesEveryImportedTaskWithoutDroppingUnknownFields() throws Exception {
        java.io.InputStream in = getClass().getClassLoader().getResourceAsStream("quest.json");
        assertNotNull(in);
        java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        byte[] b = new byte[8192]; int n;
        while ((n = in.read(b)) > 0) out.write(b, 0, n);
        in.close();
        JSONObject catalog = new JSONObject(new String(out.toByteArray(), java.nio.charset.StandardCharsets.UTF_8));
        int count = 0, callbacks = 0, floorChecks = 0, returnFlows = 0, dialogHooks = 0, stopHooks = 0;
        for (java.util.Iterator<String> it = catalog.keys(); it.hasNext();) {
            String id = it.next();
            UpstreamTaskBehaviorProfile p = UpstreamTaskBehaviorProfile.parse(id, catalog.getJSONObject(id));
            count++;
            if (p.hasSpecialJunkCallback()) callbacks++;
            if (p.hasFloorCheck()) floorChecks++;
            if (p.hasReturnToTownFlow()) returnFlows++;
            if (p.hasSpecialDialog()) dialogHooks++;
            if (p.hasForceStopSymbol()) stopHooks++;
            assertFalse(p.isExecutable());
            assertEquals(catalog.getJSONObject(id).length(), p.sourceFields.size());
        }
        assertEquals(62, count);
        assertEquals(2, callbacks);
        assertTrue(floorChecks > 0);
        assertTrue(returnFlows > 0);
        assertEquals(0, dialogHooks);
        assertEquals(0, stopHooks);
    }
}
