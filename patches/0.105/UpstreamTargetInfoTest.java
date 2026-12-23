package com.wvdpocket;
import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class UpstreamTargetInfoTest {
 private UpstreamTaskDefinition.TargetPoint target(String name,Object swipe,Object roi){
  return new UpstreamTaskDefinition.TargetPoint(name,swipe,roi);
 }
 @Test public void expandsDesktopDefaultSwipeSequence() throws Exception{
  UpstreamTargetInfo x=UpstreamTargetInfo.from(target("chest",null,null));
  assertEquals(6,x.swipePatterns.size());assertNull(x.swipePatterns.get(0));
  assertEquals(100,x.swipePatterns.get(1).x1);assertEquals(1200,x.swipePatterns.get(1).y2);
  assertFalse(x.isExecutable());
 }
 @Test public void translatesAllFourLocalizedSwipeDirections() throws Exception{
  String[] labels={"左上","右上","右下","左下"};
  int[][] expected={{100,250,700,1200},{700,250,100,1200},{700,1200,100,250},{100,1200,700,250}};
  for(int i=0;i<labels.length;i++){
   UpstreamTargetInfo x=UpstreamTargetInfo.from(target("stair_lounge",labels[i],new JSONArray().put(292).put(394)));
   UpstreamTargetInfo.Swipe s=x.swipePatterns.get(0);
   assertEquals(expected[i][0],s.x1);assertEquals(expected[i][1],s.y1);
   assertEquals(expected[i][2],s.x2);assertEquals(expected[i][3],s.y2);
   assertEquals(UpstreamTargetInfo.Detector.STAIR,x.detector);
   assertEquals(UpstreamTargetInfo.RoiKind.POINT,x.roiKind);
  }
 }
 @Test public void preservesCustomSwipeAndChestRoiExclusions() throws Exception{
  JSONArray custom=new JSONArray().put(new JSONArray().put(1).put(2).put(3).put(4)).put(JSONObject.NULL);
  JSONArray roi=new JSONArray().put(new JSONArray().put(0).put(305).put(900).put(965));
  UpstreamTargetInfo x=UpstreamTargetInfo.from(target("chest",custom,roi));
  assertEquals(2,x.swipePatterns.size());assertNull(x.swipePatterns.get(1));
  assertEquals(7,x.rectangles.size());assertEquals(305,x.rectangles.get(0).y);
  assertEquals(900,x.rectangles.get(0).width);assertEquals(208,x.rectangles.get(1).height);
 }
 @Test public void chestNullRoiUsesFullFrameAndSixHudMasks() throws Exception{
  UpstreamTargetInfo chest=UpstreamTargetInfo.from(target("chest",null,null));
  assertEquals(UpstreamTargetInfo.RoiKind.RECTANGLES,chest.roiKind);
  assertEquals(7,chest.rectangles.size());
  assertNotNull(chest.mainRectangle);
  assertEquals(0,chest.mainRectangle.x);assertEquals(0,chest.mainRectangle.y);
  assertEquals(900,chest.mainRectangle.width);assertEquals(1600,chest.mainRectangle.height);
  assertEquals(6,chest.excludedRectangles.size());
  assertEquals(208,chest.excludedRectangles.get(0).height);
 }
 @Test public void chestDefaultRoiUsesDefaultMainRegionAndAppendsHudMasksTwice() throws Exception{
  UpstreamTargetInfo chest=UpstreamTargetInfo.from(target("chest",null,"default"));
  assertEquals(13,chest.rectangles.size());
  assertEquals(12,chest.excludedRectangles.size());
  assertEquals(900,chest.mainRectangle.width);assertEquals(1600,chest.mainRectangle.height);
 }
 @Test public void explicitChestRoiSeparatesCropFromHudMasks() throws Exception{
  JSONArray roi=new JSONArray().put(new JSONArray().put(0).put(305).put(900).put(965));
  UpstreamTargetInfo chest=UpstreamTargetInfo.from(target("chest",null,roi));
  assertEquals(7,chest.rectangles.size());
  assertEquals(305,chest.mainRectangle.y);
  assertEquals(6,chest.excludedRectangles.size());
 }
 @Test public void preservesDefaultRoiHudExclusionBands() throws Exception{
  UpstreamTargetInfo nonChest=UpstreamTargetInfo.from(target("SSC/SSC_quit",null,"default"));
  assertEquals(UpstreamTargetInfo.RoiKind.RECTANGLES,nonChest.roiKind);
  assertEquals(7,nonChest.rectangles.size());
  assertEquals(0,nonChest.rectangles.get(0).x);assertEquals(1600,nonChest.rectangles.get(0).height);
  UpstreamTargetInfo chest=UpstreamTargetInfo.from(target("chest",null,"default"));
  assertEquals(13,chest.rectangles.size()); // upstream appends the six HUD exclusions twice for chest/default
 }
 @Test public void distinguishesPositionHarkenAndTemplateTargets() throws Exception{
  UpstreamTargetInfo position=UpstreamTargetInfo.from(target("position",null,new JSONArray().put(82).put(556)));
  assertEquals(UpstreamTargetInfo.Detector.POSITION_CURSOR,position.detector);
  assertEquals(82,position.point.x);assertEquals(556,position.point.y);
  UpstreamTargetInfo harken=UpstreamTargetInfo.from(target("harken",null,"stair_shiphold"));
  assertEquals(UpstreamTargetInfo.Detector.HARKEN,harken.detector);
  assertEquals(UpstreamTargetInfo.RoiKind.FLOOR_TEMPLATE,harken.roiKind);
  assertEquals("stair_shiphold",harken.floorTemplate);
  UpstreamTargetInfo chest=UpstreamTargetInfo.from(target("chest",null,null));
  assertEquals(UpstreamTargetInfo.Detector.TEMPLATE,chest.detector);
 }
 @Test public void parsesAll168TargetPointsInTheImportedDesktopQuestCatalog()throws Exception{
  java.io.InputStream in=getClass().getClassLoader().getResourceAsStream("quest-target-info-test.json");assertNotNull(in);
  java.io.ByteArrayOutputStream out=new java.io.ByteArrayOutputStream();byte[] b=new byte[8192];int n;
  while((n=in.read(b))>0)out.write(b,0,n);in.close();
  JSONObject catalog=new JSONObject(new String(out.toByteArray(),java.nio.charset.StandardCharsets.UTF_8));
  java.util.List<UpstreamTaskDefinition> tasks=UpstreamTaskDefinition.parseCatalog(catalog);
  int count=0;
  for(UpstreamTaskDefinition task:tasks)for(UpstreamTaskDefinition.TargetPoint point:task.targets){
   UpstreamTargetInfo parsed=UpstreamTargetInfo.from(point);assertNotNull(parsed.detector);count++;
  }
  assertEquals(62,tasks.size());assertEquals(168,count);
 }
 @Test public void rejectsInvalidCoordinatesAndUnknownDirections() throws Exception{
  try{UpstreamTargetInfo.from(target("stair_lounge","左上",new JSONArray().put(901).put(394)));fail("invalid point");}
  catch(UpstreamTargetInfo.ParseException expected){assertTrue(expected.getMessage().contains("outside"));}
  try{UpstreamTargetInfo.from(target("chest","unknown",null));fail("unknown swipe");}
  catch(UpstreamTargetInfo.ParseException expected){assertTrue(expected.getMessage().contains("unknown"));}
  try{UpstreamTargetInfo.from(target("chest",null,new JSONArray().put(new JSONArray().put(0).put(0).put(901).put(10))));fail("invalid ROI");}
  catch(UpstreamTargetInfo.ParseException expected){assertTrue(expected.getMessage().contains("outside"));}
  try{UpstreamTargetInfo.from(target("position",null,null));fail("position without point");}
  catch(UpstreamTargetInfo.ParseException expected){assertTrue(expected.getMessage().contains("requires a coordinate point"));}
 }
}
