package com.wvdpocket;
import org.json.JSONArray;
import org.junit.Test;
import static org.junit.Assert.*;

public class UpstreamRouteDestinationTest {
    private UpstreamRouteSchema route(String level,String destination) {
        return UpstreamRouteSchema.from(new UpstreamTaskDefinition.RouteStep(level,destination,new JSONArray()));
    }
    @Test public void classifiesTownAndWorldMapTransitions() {
        assertEquals(UpstreamRouteDestination.Kind.OPEN_WORLD_MAP,UpstreamRouteDestination.resolve(route("town","world")).kind);
        assertEquals(UpstreamRouteDestination.Kind.ENTER_EDGE_OF_TOWN,UpstreamRouteDestination.resolve(route("town","EOT")).kind);
        assertEquals(UpstreamRouteDestination.Kind.WORLD_MAP_DESTINATION,UpstreamRouteDestination.resolve(route("worldmap","DHI")).kind);
    }
    @Test public void keepsDungeonFloorDestinationsDistinctFromEntranceClaims() {
        assertEquals(UpstreamRouteDestination.Kind.LEVEL_DESTINATION,UpstreamRouteDestination.resolve(route("L1","TradeWaterway")).kind);
        assertEquals(UpstreamRouteDestination.Kind.LEVEL_DESTINATION,UpstreamRouteDestination.resolve(route("L2","shiphold")).kind);
        assertEquals(UpstreamRouteDestination.Kind.LEVEL_DESTINATION,UpstreamRouteDestination.resolve(route("L2","DH-R4")).kind);
    }
    @Test public void unknownAndNoDispatchRemainSafe() {
        assertEquals(UpstreamRouteDestination.Kind.UNKNOWN,UpstreamRouteDestination.resolve(route("odd","")).kind);
        assertFalse(UpstreamRouteDestination.resolve(route("town","world")).mayDispatch());
    }
}
