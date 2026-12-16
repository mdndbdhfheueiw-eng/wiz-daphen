package com.wvdpocket;
import org.junit.Test;
import static org.junit.Assert.*;

public class UpstreamTemplateMatcherTest {
 private static int[] pixels(int w,int h,int color){int[] a=new int[w*h];java.util.Arrays.fill(a,color);return a;}
 private static int rgb(int r,int g,int b){return 0xff000000|(r<<16)|(g<<8)|b;}
 @Test public void findsExactTemplateAndReturnsCenter(){
  int fw=72,fh=64,tw=17,th=15;int[] frame=pixels(fw,fh,rgb(18,18,18)),templ=new int[tw*th];
  for(int y=0;y<th;y++)for(int x=0;x<tw;x++){
   int v=((x*37+y*53+x*y*11)^(x*7+y*19))&255;
   templ[y*tw+x]=rgb(v,v,v);
  }
  int left=29,top=22;
  for(int y=0;y<th;y++)System.arraycopy(templ,y*tw,frame,(top+y)*fw+left,tw);
  UpstreamTemplateMatcher.Match m=UpstreamTemplateMatcher.matchPixels(frame,fw,fh,templ,tw,th,null);
  assertTrue("confidence="+m.confidence,m.accepted());
  assertEquals(left,m.left);assertEquals(top,m.top);assertEquals(left+tw/2,m.centerX);assertEquals(top+th/2,m.centerY);
 }
 @Test public void roiConstrainsSearchAndReportsFrameCoordinates(){
  int fw=80,fh=70,tw=12,th=12;int[] frame=pixels(fw,fh,rgb(10,10,10)),templ=new int[tw*th];
  for(int i=0;i<templ.length;i++){int v=(i*73+i/3*29)&255;templ[i]=rgb(v,v,v);}
  int x=43,y=37;for(int j=0;j<th;j++)System.arraycopy(templ,j*tw,frame,(y+j)*fw+x,tw);
  UpstreamTemplateMatcher.Match m=UpstreamTemplateMatcher.matchPixels(frame,fw,fh,templ,tw,th,new UpstreamTemplateMatcher.Region(35,30,40,35));
  assertTrue(m.accepted());assertEquals(x,m.left);assertEquals(y,m.top);
 }
 @Test public void rejectsFlatFrameAndFlatTemplate(){
  int[] flat=pixels(40,40,rgb(100,100,100));
  UpstreamTemplateMatcher.Match a=UpstreamTemplateMatcher.matchPixels(flat,40,40,flat,40,40,null);
  assertFalse(a.accepted());assertEquals(-1,a.left);
  int[] frame=pixels(40,40,rgb(0,0,0)),templ=pixels(8,8,rgb(80,80,80));
  assertFalse(UpstreamTemplateMatcher.matchPixels(frame,40,40,templ,8,8,null).accepted());
 }
 @Test public void rejectsInvalidRoiAndTemplateSize(){
  int[] f=pixels(10,10,rgb(1,1,1)),t=pixels(12,12,rgb(2,2,2));
  try{UpstreamTemplateMatcher.matchPixels(f,10,10,t,12,12,null);fail("oversized template");}
  catch(IllegalArgumentException expected){assertTrue(expected.getMessage().contains("larger"));}
  try{UpstreamTemplateMatcher.matchPixels(f,10,10,pixels(2,2,rgb(1,2,3)),2,2,new UpstreamTemplateMatcher.Region(9,9,2,2));fail("ROI overflow");}
  catch(IllegalArgumentException expected){assertTrue(expected.getMessage().contains("ROI exceeds"));}
 }
}
