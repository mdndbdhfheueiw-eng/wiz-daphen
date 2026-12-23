package com.wvdpocket;

import org.json.JSONArray;
import org.junit.Test;
import static org.junit.Assert.*;

public class UpstreamRoiPlanTest {
 private UpstreamViewportTransform transform() {
  return UpstreamViewportTransform.calibrate(1080,2400,0,240,1080,1920);
 }
 private UpstreamTargetInfo chest(Object roi) throws Exception {
  return UpstreamTargetInfo.from(new UpstreamTaskDefinition.TargetPoint("chest",null,roi));
 }
 @Test public void mapsChestNullRoiToCropAndSixHudMasks() throws Exception {
  UpstreamRoiPlan p=UpstreamRoiPlan.map(chest(null),transform());
  assertEquals(0f,p.crop.left,0.01f);assertEquals(240f,p.crop.top,0.01f);
  assertEquals(1080f,p.crop.right,0.01f);assertEquals(2160f,p.crop.bottom,0.01f);
  assertEquals(6,p.masks.size());
  assertEquals(489.6f,p.masks.get(0).bottom,0.1f);
 }
 @Test public void mapsChestDefaultRoiAndPreservesDuplicateMasks() throws Exception {
  UpstreamRoiPlan p=UpstreamRoiPlan.map(chest("default"),transform());
  assertEquals(12,p.masks.size());
  assertEquals(p.masks.get(0).left,p.masks.get(6).left,0.001f);
  assertEquals(p.masks.get(0).top,p.masks.get(6).top,0.001f);
  assertEquals(p.masks.get(0).right,p.masks.get(6).right,0.001f);
  assertEquals(p.masks.get(0).bottom,p.masks.get(6).bottom,0.001f);
 }
 @Test public void mapsExplicitChestCropWithoutLosingHudMasks() throws Exception {
  JSONArray roi=new JSONArray().put(new JSONArray().put(0).put(305).put(900).put(965));
  UpstreamRoiPlan p=UpstreamRoiPlan.map(chest(roi),transform());
  assertEquals(606f,p.crop.top,0.01f);
  assertEquals(1764f,p.crop.bottom,0.01f);
  assertEquals(6,p.masks.size());
 }
 @Test public void rejectsTargetsWithoutRectangleRoi() throws Exception {
  UpstreamTargetInfo position=UpstreamTargetInfo.from(
    new UpstreamTaskDefinition.TargetPoint("position",null,new JSONArray().put(10).put(20)));
  try { UpstreamRoiPlan.map(position,transform()); fail("point ROI is not a rectangle crop plan"); }
  catch(IllegalArgumentException expected) {
   assertTrue(expected.getMessage().contains("no rectangular ROI plan"));
  }
 }
}
