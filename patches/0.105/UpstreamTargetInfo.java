package com.wvdpocket;

import org.json.JSONArray;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Lossless Android interpretation of desktop TargetInfo swipe/ROI conventions. No actions are dispatched. */
public final class UpstreamTargetInfo {
 public enum Detector { POSITION_CURSOR, HARKEN, STAIR, TEMPLATE }
 public enum RoiKind { NONE, POINT, RECTANGLES, FLOOR_TEMPLATE }
 public static final class Point { public final int x,y; Point(int x,int y){this.x=x;this.y=y;} }
 public static final class Rect { public final int x,y,width,height; Rect(int x,int y,int w,int h){this.x=x;this.y=y;this.width=w;this.height=h;} }
 public static final class Swipe {
  public final int x1,y1,x2,y2; Swipe(int a,int b,int c,int d){x1=a;y1=b;x2=c;y2=d;}
  public UpstreamViewportTransform.Point[] map(UpstreamViewportTransform transform){
   return transform.mapSwipe(x1,y1,x2,y2);
  }
 }
 public final String target,floorTemplate;
 public final Detector detector;
 public final RoiKind roiKind;
 public final Point point;
 public final List<Rect> rectangles;
 public final Rect mainRectangle;
 public final List<Rect> excludedRectangles;
 public final List<Swipe> swipePatterns; // null entries preserve the desktop "no swipe" first attempt
 private UpstreamTargetInfo(String t,Detector d,RoiKind k,String floor,Point p,List<Rect> r,List<Swipe> sw){
  target=t;detector=d;roiKind=k;floorTemplate=floor;point=p;
  rectangles=Collections.unmodifiableList(new ArrayList<>(r));
  mainRectangle=(k==RoiKind.RECTANGLES&&!r.isEmpty())?r.get(0):null;
  List<Rect> masks=new ArrayList<>();
  if(k==RoiKind.RECTANGLES&&r.size()>1)masks.addAll(r.subList(1,r.size()));
  excludedRectangles=Collections.unmodifiableList(masks);
  swipePatterns=Collections.unmodifiableList(new ArrayList<>(sw));
 }
 public static UpstreamTargetInfo from(UpstreamTaskDefinition.TargetPoint source)throws ParseException{
  if(source==null||source.target==null||source.target.trim().isEmpty())throw new ParseException("target is empty");
  String target=source.target.trim();
  Detector detector;
  if("position".equals(target))detector=Detector.POSITION_CURSOR;
  else if("harken".equalsIgnoreCase(target)||"Bharken".equalsIgnoreCase(target))detector=Detector.HARKEN;
  else if(baseName(target).startsWith("stair"))detector=Detector.STAIR;
  else detector=Detector.TEMPLATE;

  List<Swipe> swipes=parseSwipes(source.swipeSpec);
  Object rawRoi=source.roiSpec;
  if(isNull(rawRoi)&&"chest".equals(target)){
   return new UpstreamTargetInfo(target,detector,RoiKind.RECTANGLES,null,null,chestDefaultRects(),swipes);
  }
  if(rawRoi instanceof String){
   String value=((String)rawRoi).trim();
   if("default".equals(value))return new UpstreamTargetInfo(target,detector,RoiKind.RECTANGLES,null,null,defaultRects(target),swipes);
   if(detector==Detector.HARKEN&&value.startsWith("stair_"))
    return new UpstreamTargetInfo(target,detector,RoiKind.FLOOR_TEMPLATE,value,null,new ArrayList<>(),swipes);
   throw new ParseException("unsupported ROI string for "+target+": "+value);
  }
  if(isNull(rawRoi)){
   if(detector==Detector.POSITION_CURSOR||detector==Detector.STAIR)
    throw new ParseException("position/stair target requires a coordinate point: "+target);
   return new UpstreamTargetInfo(target,detector,RoiKind.NONE,null,null,new ArrayList<>(),swipes);
  }
  if(!(rawRoi instanceof JSONArray))throw new ParseException("unsupported ROI type for "+target);
  JSONArray array=(JSONArray)rawRoi;
  if(array.length()==2&&isNumber(array.opt(0))&&isNumber(array.opt(1))){
   if(detector!=Detector.POSITION_CURSOR&&detector!=Detector.STAIR)
    throw new ParseException("point ROI is only valid for position/stair targets: "+target);
   int x=coordinate(array.opt(0)),y=coordinate(array.opt(1));
   if(x<0||x>900||y<0||y>1600)throw new ParseException("point ROI outside desktop frame");
   return new UpstreamTargetInfo(target,detector,RoiKind.POINT,null,new Point(x,y),new ArrayList<>(),swipes);
  }
  List<Rect> rects=parseRects(array,target);
  if("chest".equals(target))rects.addAll(chestExclusions());
  return new UpstreamTargetInfo(target,detector,RoiKind.RECTANGLES,null,null,rects,swipes);
 }
 private static String baseName(String s){int p=s.lastIndexOf('/');return p>=0?s.substring(p+1):s;}
 private static boolean isNull(Object o){return o==null||o==JSONObject.NULL;}
 private static boolean isNumber(Object o){return o instanceof Number;}
 private static int coordinate(Object o)throws ParseException{
  if(!(o instanceof Number))throw new ParseException("coordinate is not numeric");
  double v=((Number)o).doubleValue();if(v!=Math.rint(v))throw new ParseException("coordinate is not an integer");return (int)v;
 }
 private static List<Swipe> parseSwipes(Object raw)throws ParseException{
  List<Swipe> out=new ArrayList<>();
  if(isNull(raw)){
   out.add(null);
   out.add(new Swipe(100,100,700,1200));
   out.add(new Swipe(400,1200,400,100));
   out.add(new Swipe(700,800,100,800));
   out.add(new Swipe(400,100,400,1200));
   out.add(new Swipe(100,800,700,800));
   return out;
  }
  if(raw instanceof String){
   String d=((String)raw).trim();
   if("左上".equals(d))out.add(new Swipe(100,250,700,1200));
   else if("右上".equals(d))out.add(new Swipe(700,250,100,1200));
   else if("右下".equals(d))out.add(new Swipe(700,1200,100,250));
   else if("左下".equals(d))out.add(new Swipe(100,1200,700,250));
   else throw new ParseException("unknown desktop swipe direction: "+d);
   return out;
  }
  if(!(raw instanceof JSONArray))throw new ParseException("unsupported swipe specification");
  JSONArray a=(JSONArray)raw;
  if(a.length()==4&&allNumbers(a)){out.add(vector(a));return out;}
  for(int i=0;i<a.length();i++){
   Object item=a.opt(i);
   if(isNull(item)){out.add(null);continue;}
   if(!(item instanceof JSONArray)||((JSONArray)item).length()!=4||!allNumbers((JSONArray)item))
    throw new ParseException("malformed custom swipe at index "+i);
   out.add(vector((JSONArray)item));
  }
  if(out.isEmpty())throw new ParseException("empty custom swipe list");
  return out;
 }
 private static boolean allNumbers(JSONArray a){for(int i=0;i<a.length();i++)if(!isNumber(a.opt(i)))return false;return true;}
 private static Swipe vector(JSONArray a)throws ParseException{
  int x1=coordinate(a.opt(0)),y1=coordinate(a.opt(1));
  int x2=coordinate(a.opt(2)),y2=coordinate(a.opt(3));
  if(!insideDesktopFrame(x1,y1)||!insideDesktopFrame(x2,y2))
   throw new ParseException("swipe coordinate outside desktop frame");
  return new Swipe(x1,y1,x2,y2);
 }
 private static boolean insideDesktopFrame(int x,int y){
  return x>=0&&x<=900&&y>=0&&y<=1600;
 }
 private static List<Rect> parseRects(JSONArray a,String target)throws ParseException{
  List<Rect> out=new ArrayList<>();
  for(int i=0;i<a.length();i++){
   JSONArray row=a.optJSONArray(i);
   if(row==null||row.length()!=4||!allNumbers(row))throw new ParseException("ROI must contain [x,y,w,h] rectangles");
   int x=coordinate(row.opt(0)),y=coordinate(row.opt(1)),w=coordinate(row.opt(2)),h=coordinate(row.opt(3));
   if(x<0||y<0||w<=0||h<=0||(long)x+w>900||(long)y+h>1600)throw new ParseException("ROI rectangle outside desktop frame");
   out.add(new Rect(x,y,w,h));
  }
  if(out.isEmpty())throw new ParseException("empty ROI rectangle list for "+target);
  return out;
 }
 private static List<Rect> defaultRects(String target){
  // Desktop TargetInfo("default") always excludes fixed HUD bands. For chest,
  // the upstream setter appends those exclusions a second time; preserve that shape.
  List<Rect> out=new ArrayList<>();out.add(new Rect(0,0,900,1600));
  out.addAll(chestExclusions());
  if("chest".equals(target))out.addAll(chestExclusions());
  return out;
 }
 private static List<Rect> chestDefaultRects(){
  // Upstream TargetInfo(None) first sets a full-frame main ROI, then appends
  // the six HUD exclusions exactly once. "default" is a distinct branch.
  List<Rect> out=new ArrayList<>();out.add(new Rect(0,0,900,1600));
  out.addAll(chestExclusions());
  return out;
 }
 private static List<Rect> chestExclusions(){
  List<Rect> out=new ArrayList<>();
  out.add(new Rect(0,0,900,208));out.add(new Rect(0,1265,900,335));
  out.add(new Rect(0,636,137,222));out.add(new Rect(763,636,137,222));
  out.add(new Rect(336,208,228,77));out.add(new Rect(336,1168,228,97));
  return out;
 }
 public boolean isExecutable(){return false;}
 public static final class ParseException extends Exception { public ParseException(String m){super(m);} }
}
