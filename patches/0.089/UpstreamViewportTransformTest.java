package com.wvdpocket;
import org.junit.Test;
import static org.junit.Assert.*;
public class UpstreamViewportTransformTest {
 @Test public void mapsDesktopCoordinatesIntoLetterboxedPhoneViewport(){
  UpstreamViewportTransform t=UpstreamViewportTransform.calibrate(1080,2400,0,240,1080,1920);
  UpstreamViewportTransform.Point p=t.mapPoint(450,800);
  assertEquals(540f,p.x,0.01f);assertEquals(1200f,p.y,0.01f);
  assertEquals(1.2f,t.scale,0.001f);assertFalse(t.mayDispatch());
 }
 @Test public void mapsSwipeAndRoiUsingSameUniformScale(){
  UpstreamViewportTransform t=UpstreamViewportTransform.calibrate(1440,2560,0,0,1440,2560);
  UpstreamViewportTransform.Point[] swipe=t.mapSwipe(100,250,700,1200);
  assertEquals(160f,swipe[0].x,0.01f);assertEquals(400f,swipe[0].y,0.01f);
  assertEquals(1120f,swipe[1].x,0.01f);assertEquals(1920f,swipe[1].y,0.01f);
  UpstreamViewportTransform.Rect r=t.mapRect(0,0,900,1600);
  assertEquals(1440f,r.right,0.01f);assertEquals(2560f,r.bottom,0.01f);
 }
 @Test public void rejectsNonUniformScalingAndOutOfBoundsViewport(){
  try{UpstreamViewportTransform.calibrate(1080,2400,0,0,1080,2400);fail("wrong aspect must not be stretched");}
  catch(IllegalArgumentException expected){assertTrue(expected.getMessage().contains("aspect ratio"));}
  try{UpstreamViewportTransform.calibrate(1080,2400,20,100,1080,1920);fail("overflow must be rejected");}
  catch(IllegalArgumentException expected){assertTrue(expected.getMessage().contains("exceeds"));}
 }
 @Test public void rejectsUncalibratedOrOutOfRangeCoordinates(){
  UpstreamViewportTransform t=UpstreamViewportTransform.calibrate(1080,2400,0,240,1080,1920);
  try{t.mapPoint(901,10);fail("out of range source coordinate");}
  catch(IllegalArgumentException expected){assertTrue(expected.getMessage().contains("outside"));}
  try{t.mapRect(800,1500,200,200);fail("out of range ROI");}
  catch(IllegalArgumentException expected){assertTrue(expected.getMessage().contains("rectangle"));}
 }
}
