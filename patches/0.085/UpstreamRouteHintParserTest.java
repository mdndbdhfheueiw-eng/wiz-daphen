package com.wvdpocket;
import org.junit.Test;
import static org.junit.Assert.*;
public class UpstreamRouteHintParserTest {
 @Test public void parsesSwipeAsInertHint() {
  UpstreamRouteHintParser.Result r=UpstreamRouteHintParser.parse("input swipe 650 250 650 900");
  assertEquals(UpstreamRouteHintParser.Kind.SAFE_SWIPE_HINT,r.kind);
  assertEquals(650,r.x1); assertEquals(250,r.y1); assertEquals(650,r.x2); assertEquals(900,r.y2);
  assertEquals(350,r.durationMs); assertFalse(r.isDispatchable());
 }
 @Test public void parsesExplicitDuration() {
  assertEquals(800,UpstreamRouteHintParser.parse("input swipe 10 20 30 40 800").durationMs);
 }
 @Test public void rejectsUnknownAndShellCommands() {
  assertEquals(UpstreamRouteHintParser.Kind.UNSUPPORTED_HINT,UpstreamRouteHintParser.parse("input tap 100 200").kind);
  assertEquals(UpstreamRouteHintParser.Kind.UNSUPPORTED_HINT,UpstreamRouteHintParser.parse("input swipe 1 2 3 4 && reboot").kind);
  assertEquals(UpstreamRouteHintParser.Kind.UNSUPPORTED_HINT,UpstreamRouteHintParser.parse("python callback()").kind);
 }
 @Test public void rejectsUnsafeBounds() {
  assertEquals(UpstreamRouteHintParser.Kind.INVALID_HINT,UpstreamRouteHintParser.parse("input swipe -1 2 3 4").kind);
  assertEquals(UpstreamRouteHintParser.Kind.INVALID_HINT,UpstreamRouteHintParser.parse("input swipe 1 2 3 4 20").kind);
  assertEquals(UpstreamRouteHintParser.Kind.INVALID_HINT,UpstreamRouteHintParser.parse("input swipe 1 2 3 4 6000").kind);
 }
 @Test public void taskRouteStepExposesOnlyParsedInertHint() throws Exception {
  org.json.JSONObject item=new org.json.JSONObject().put("_TYPE","dungeon")
   .put("_EOT",new org.json.JSONArray().put(new org.json.JSONArray().put("L2").put("zone").put("input swipe 5 6 7 8")));
  UpstreamTaskDefinition d=UpstreamTaskDefinition.parseTask("route",item);
  UpstreamRouteHintParser.Result hint=d.route.get(0).getLegacyHint();
  assertEquals(UpstreamRouteHintParser.Kind.SAFE_SWIPE_HINT,hint.kind);
  assertFalse(hint.isDispatchable());
 }
 @Test public void handlesAbsentAndNonTextHints() {
  assertEquals(UpstreamRouteHintParser.Kind.NO_HINT,UpstreamRouteHintParser.parse(null).kind);
  assertEquals(UpstreamRouteHintParser.Kind.INVALID_HINT,UpstreamRouteHintParser.parse(12).kind);
 }
}
