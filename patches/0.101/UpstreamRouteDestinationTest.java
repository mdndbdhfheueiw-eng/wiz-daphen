package com.wvdpocket;

import org.json.JSONArray;
import org.junit.Test;
import static org.junit.Assert.*;

public class UpstreamRouteDestinationTest {
    private UpstreamRouteSchema route(String level,String destination) throws Exception {
        UpstreamTaskDefinition.RouteStep step=new UpstreamTaskDefinition.RouteStep(level,destination,new JSONArray());
        return UpstreamRouteSchema.from(step);
    }

    @Test public void classifiesTownAndWorldMapTransitions() throws Exception {
        assertEquals(UpstreamRouteDestination.Kind.OPEN_WORLD_MAP,
            UpstreamRouteDestination.resolve(route("town","world")).kind);
        assertEquals(UpstreamRouteDestination.Kind.ENTER_EDGE_OF_TOWN,
            UpstreamRouteDestination.resolve(route("town","EOT")).kind);
        assertEquals(UpstreamRouteDestination.Kind.WORLD_MAP_DESTINATION,
            UpstreamRouteDestination.resolve(route("worldmap","DHI")).kind);
    }

    @Test public void classifiesDungeonEntranceAndNamedTemplates() throws Exception {
        UpstreamRouteDestination entrance=UpstreamRouteDestination.resolve(route("L1","DH_R4"));
        assertEquals(UpstreamRouteDestination.Kind.DUNGEON_ENTRANCE,entrance.kind);
        assertTrue(entrance.requiresGotoDungeonConfirmation);
        assertEquals(UpstreamRouteDestination.Kind.NAMED_TEMPLATE,
            UpstreamRouteDestination.resolve(route("dungeon","FFXI/stair_zone4")).kind);
    }

    @Test public void unknownAndNoDispatchRemainSafe() throws Exception {
        UpstreamRouteDestination unknown=UpstreamRouteDestination.resolve(route("odd",""));
        assertEquals(UpstreamRouteDestination.Kind.UNKNOWN,unknown.kind);
        assertFalse(UpstreamRouteDestination.resolve(route("town","world")).mayDispatch());
    }
}
