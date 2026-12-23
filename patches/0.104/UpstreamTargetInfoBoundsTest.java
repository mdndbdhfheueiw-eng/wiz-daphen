package com.wvdpocket;
import org.json.JSONArray;
import org.junit.Test;
import static org.junit.Assert.*;

public class UpstreamTargetInfoBoundsTest {
 private UpstreamTaskDefinition.TargetPoint target(Object swipe) {
  return new UpstreamTaskDefinition.TargetPoint("chest", swipe, null);
 }
 private void rejects(Object swipe) throws Exception {
  try { UpstreamTargetInfo.from(target(swipe)); fail("out-of-frame swipe must be rejected"); }
  catch (UpstreamTargetInfo.ParseException expected) {
   assertTrue(expected.getMessage().contains("outside desktop frame"));
  }
 }
 @Test public void rejectsNegativeSwipeCoordinates() throws Exception {
  rejects(new JSONArray().put(-1).put(100).put(700).put(1200));
 }
 @Test public void rejectsSwipeCoordinatesPastDesktopWidth() throws Exception {
  rejects(new JSONArray().put(100).put(100).put(901).put(1200));
 }
 @Test public void rejectsSwipeCoordinatesPastDesktopHeight() throws Exception {
  rejects(new JSONArray().put(100).put(100).put(700).put(1601));
 }
 @Test public void validatesEveryVectorInCustomSwipeSequence() throws Exception {
  JSONArray sequence=new JSONArray()
    .put(new JSONArray().put(100).put(100).put(700).put(1200))
    .put(new JSONArray().put(100).put(100).put(901).put(1200));
  rejects(sequence);
 }
 @Test public void acceptsCoordinatesOnDeclaredFrameBoundary() throws Exception {
  JSONArray swipe=new JSONArray().put(0).put(0).put(900).put(1600);
  UpstreamTargetInfo parsed=UpstreamTargetInfo.from(target(swipe));
  assertEquals(1,parsed.swipePatterns.size());
  assertEquals(900,parsed.swipePatterns.get(0).x2);
  assertEquals(1600,parsed.swipePatterns.get(0).y2);
 }
}
