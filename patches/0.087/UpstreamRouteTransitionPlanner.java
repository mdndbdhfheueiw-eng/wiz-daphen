package com.wvdpocket;
import org.json.JSONArray;

/**
 * Ports the upstream StateEoT level dispatch into a deterministic Android-side plan.
 * It only describes a candidate transition; it never dispatches taps or shell commands.
 */
public final class UpstreamRouteTransitionPlanner {
 public enum ObservedLevel { TOWN, WORLD_MAP, L1, L2, DUNGEON, UNKNOWN }
 public enum Operation { WAIT_FOR_VERIFIED_SCREEN, OPEN_WORLD_MAP, ENTER_EDGE_OF_TOWN,
  SELECT_WORLD_DESTINATION, APPROACH_DUNGEON_ENTRANCE, ROUTE_COMPLETE, UNSUPPORTED_ROUTE }
 public static final class Evidence {
  public final ObservedLevel level;public final double confidence;public final long frameAgeMs;public final boolean markerVerified;
  public Evidence(ObservedLevel l,double c,long age,boolean verified){level=l;confidence=c;frameAgeMs=age;markerVerified=verified;}
 }
 public static final class Plan {
  public final Operation operation;public final String targetTemplate,reason;
  public final JSONArray legacyArguments;public final UpstreamRouteHintParser.Result swipeHint;
  private Plan(Operation op,String target,String why,JSONArray args,UpstreamRouteHintParser.Result hint){
   operation=op;targetTemplate=target;reason=why;legacyArguments=args;swipeHint=hint;
  }
  public boolean mayDispatch(){return false;}
 }
 private static final double MIN_CONFIDENCE=0.90d;
 private static final long MAX_FRAME_AGE_MS=2500L;
 private UpstreamRouteTransitionPlanner(){}
 public static Plan plan(UpstreamRouteSchema route,Evidence evidence){
  if(route==null||evidence==null||evidence.level==null||!evidence.markerVerified
    ||Double.isNaN(evidence.confidence)||evidence.confidence<MIN_CONFIDENCE
    ||evidence.frameAgeMs<0||evidence.frameAgeMs>MAX_FRAME_AGE_MS)
   return result(Operation.WAIT_FOR_VERIFIED_SCREEN,null,"screen evidence missing, weak or stale",null,null);
  if(evidence.level==ObservedLevel.DUNGEON)
   return result(Operation.ROUTE_COMPLETE,null,"verified dungeon marker matches upstream terminal condition",route.optionalFields,null);
  String expected=route.level==null?"":route.level.toLowerCase(java.util.Locale.ROOT);
  if(!matches(expected,evidence.level))
   return result(Operation.WAIT_FOR_VERIFIED_SCREEN,null,"observed level does not match this route row",route.optionalFields,null);
  String destination=route.destination;
  if(evidence.level==ObservedLevel.TOWN){
   if("world".equals(destination))return result(Operation.OPEN_WORLD_MAP,"intoWorldMap","upstream town/world transition",route.optionalFields,null);
   if("EOT".equals(destination))return result(Operation.ENTER_EDGE_OF_TOWN,"EdgeOfTown","upstream town/EOT transition",route.optionalFields,null);
   return result(Operation.UNSUPPORTED_ROUTE,destination,"unknown town destination",route.optionalFields,null);
  }
  if(evidence.level==ObservedLevel.WORLD_MAP)
   return result(Operation.SELECT_WORLD_DESTINATION,destination,"requires verified destination-template match",route.optionalFields,route.swipeHint());
  if(evidence.level==ObservedLevel.L1||evidence.level==ObservedLevel.L2)
   return result(Operation.APPROACH_DUNGEON_ENTRANCE,destination,"requires verified entrance-template and GotoDung confirmation",route.optionalFields,null);
  return result(Operation.UNSUPPORTED_ROUTE,destination,"unsupported observed route level",route.optionalFields,null);
 }
 private static boolean matches(String routeLevel,ObservedLevel observed){
  switch(observed){
   case TOWN:return "town".equals(routeLevel);
   case WORLD_MAP:return "worldmap".equals(routeLevel);
   case L1:return "l1".equals(routeLevel);
   case L2:return "l2".equals(routeLevel);
   default:return false;
  }
 }
 private static Plan result(Operation op,String target,String reason,JSONArray args,UpstreamRouteHintParser.Result hint){
  return new Plan(op,target,reason,args,hint);
 }
}
