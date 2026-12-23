package com.wvdpocket;
import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class UpstreamTargetBehaviorTest {
    @Test public void recognizesNamespacedStairTemplatesByBasename() {
        assertEquals(UpstreamTargetBehavior.Kind.STAIR,UpstreamTargetBehavior.classify("FFXI/stair_zone4").kind);
        assertEquals(UpstreamTargetBehavior.Kind.STAIR,UpstreamTargetBehavior.classify("stair_DH_R4").kind);
    }
    @Test public void recognizesSlashQualifiedTemplatePaths() {
        assertEquals(UpstreamTargetBehavior.Kind.TEMPLATE,UpstreamTargetBehavior.classify("SSC/SSC_quit").kind);
        assertEquals(UpstreamTargetBehavior.Kind.TEMPLATE,UpstreamTargetBehavior.classify("FFXI/GCN").kind);
        assertEquals(UpstreamTargetBehavior.Kind.TEMPLATE,UpstreamTargetBehavior.classify("chest").kind);
    }
    @Test public void preservesSpecialAndPositionSemantics() {
        assertEquals(UpstreamTargetBehavior.Kind.POSITION,UpstreamTargetBehavior.classify("position").kind);
        assertEquals(UpstreamTargetBehavior.Kind.HARKEN,UpstreamTargetBehavior.classify("Bharken").kind);
        assertEquals(UpstreamTargetBehavior.Kind.AUTO_CHEST,UpstreamTargetBehavior.classify("chest_auto").kind);
        assertEquals(UpstreamTargetBehavior.Kind.AUTO_MARK,UpstreamTargetBehavior.classify("mark_auto").kind);
        assertEquals(UpstreamTargetBehavior.Kind.LEAVE_DUNGEON,UpstreamTargetBehavior.classify("leaveDung").kind);
        assertEquals(UpstreamTargetBehavior.Kind.STAY,UpstreamTargetBehavior.classify("stay").kind);
    }
    @Test public void noTargetCanDispatch() {
        for(String token:new String[]{"position","FFXI/stair_zone4","SSC/SSC_quit","chest_auto","mark_auto","leaveDung"})
            assertFalse(UpstreamTargetBehavior.mayDispatch(UpstreamTargetBehavior.classify(token)));
    }
    @Test public void parsedTaskKeepsTargetOrderAndMetadata() throws Exception {
        JSONObject raw=new JSONObject().put("_TYPE","dungeon").put("_TARGETINFOLIST",new JSONArray()
            .put(new JSONArray().put("FFXI/stair_zone4"))
            .put(new JSONArray().put("position").put("左上").put(new JSONArray().put(25).put(22)))
            .put(new JSONArray().put("chest")));
        UpstreamTaskDefinition task=UpstreamTaskDefinition.parseTask("fixture",raw);
        assertEquals(3,task.targets.size());
        assertEquals("左上",task.targets.get(1).swipeSpec);
        assertEquals(3,UpstreamTargetBehavior.classifyAll(task).size());
    }
}
