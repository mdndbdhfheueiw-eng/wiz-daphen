package com.wvdpocket;
import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;
import static org.junit.Assert.*;
public class UpstreamRouteTransitionPlannerTest {
 private UpstreamRouteSchema route(String level,String destination,Object...args)throws Exception{
  JSONArray row=new JSONArray().put(level).put(destination);for(Object a:args)row.put(a);
  return UpstreamRouteSchema.from(UpstreamTaskDefinition.parseTask("r",new JSONObject().put("_TYPE","dungeon").put("_EOT",new JSONArray().put(row))).route.get(0));
 }
 private UpstreamRouteTransitionPlanner.Evidence ev(UpstreamRouteTransitionPlanner.ObservedLevel l){
  return new UpstreamRouteTransitionPlanner.Evidence(l,0.97,250,true);
 }
 @Test public void mapsTownWorldAndEotToDistinctOperations()throws Exception{
  assertEquals(UpstreamRouteTransitionPlanner.Operation.OPEN_WORLD_MAP,
   UpstreamRouteTransitionPlanner.plan(route("town","world"),ev(UpstreamRouteTransitionPlanner.ObservedLevel.TOWN)).operation);
  assertEquals(UpstreamRouteTransitionPlanner.Operation.ENTER_EDGE_OF_TOWN,
   UpstreamRouteTransitionPlanner.plan(route("town","EOT"),ev(UpstreamRouteTransitionPlanner.ObservedLevel.TOWN)).operation);
 }
 @Test public void worldmapRequiresDestinationAndPreservesSwipeHint()throws Exception{
  UpstreamRouteTransitionPlanner.Plan p=UpstreamRouteTransitionPlanner.plan(
   route("worldmap","IWO/IWO","input swipe 800 1011 350 1017",new JSONArray().put(500).put(1100)),
   ev(UpstreamRouteTransitionPlanner.ObservedLevel.WORLD_MAP));
  assertEquals(UpstreamRouteTransitionPlanner.Operation.SELECT_WORLD_DESTINATION,p.operation);
  assertEquals("IWO/IWO",p.targetTemplate);assertEquals(UpstreamRouteHintParser.Kind.SAFE_SWIPE_HINT,p.swipeHint.kind);
  assertFalse(p.mayDispatch());
 }
 @Test public void dungeonFloorsRequireEntranceConfirmation()throws Exception{
  for(String floor:new String[]{"L1","L2"}){
   UpstreamRouteTransitionPlanner.Plan p=UpstreamRouteTransitionPlanner.plan(route(floor,"fortressb1f"),
    ev("L1".equals(floor)?UpstreamRouteTransitionPlanner.ObservedLevel.L1:UpstreamRouteTransitionPlanner.ObservedLevel.L2));
   assertEquals(UpstreamRouteTransitionPlanner.Operation.APPROACH_DUNGEON_ENTRANCE,p.operation);
   assertTrue(p.reason.contains("GotoDung"));
  }
 }
 @Test public void staleWeakOrWrongLevelEvidenceNeverAdvances()throws Exception{
  UpstreamRouteSchema r=route("L1","fortressb1f");
  assertEquals(UpstreamRouteTransitionPlanner.Operation.WAIT_FOR_VERIFIED_SCREEN,
   UpstreamRouteTransitionPlanner.plan(r,new UpstreamRouteTransitionPlanner.Evidence(UpstreamRouteTransitionPlanner.ObservedLevel.L1,0.5,200,true)).operation);
  assertEquals(UpstreamRouteTransitionPlanner.Operation.WAIT_FOR_VERIFIED_SCREEN,
   UpstreamRouteTransitionPlanner.plan(r,new UpstreamRouteTransitionPlanner.Evidence(UpstreamRouteTransitionPlanner.ObservedLevel.L1,0.99,4000,true)).operation);
  assertEquals(UpstreamRouteTransitionPlanner.Operation.WAIT_FOR_VERIFIED_SCREEN,
   UpstreamRouteTransitionPlanner.plan(r,ev(UpstreamRouteTransitionPlanner.ObservedLevel.TOWN)).operation);
 }
 @Test public void verifiedDungeonMarkerCompletesRoute()throws Exception{
  assertEquals(UpstreamRouteTransitionPlanner.Operation.ROUTE_COMPLETE,
   UpstreamRouteTransitionPlanner.plan(route("L2","shiphold"),ev(UpstreamRouteTransitionPlanner.ObservedLevel.DUNGEON)).operation);
 }
}
