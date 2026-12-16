package com.wvdpocket;

/**
 * Converts the desktop WVD 900x1600 coordinate space into an explicitly calibrated
 * Android game viewport. It never assumes the whole phone screen is the game viewport.
 */
public final class UpstreamViewportTransform {
 public static final float SOURCE_WIDTH=900f,SOURCE_HEIGHT=1600f;
 private static final float MAX_SCALE_DIVERGENCE=0.01f;
 public static final class Point {
  public final float x,y;Point(float x,float y){this.x=x;this.y=y;}
 }
 public static final class Rect {
  public final float left,top,right,bottom;
  Rect(float l,float t,float r,float b){left=l;top=t;right=r;bottom=b;}
 }
 public final int captureWidth,captureHeight,viewportLeft,viewportTop,viewportWidth,viewportHeight;
 public final float scale;
 private UpstreamViewportTransform(int cw,int ch,int l,int t,int w,int h,float s){
  captureWidth=cw;captureHeight=ch;viewportLeft=l;viewportTop=t;viewportWidth=w;viewportHeight=h;scale=s;
 }
 public static UpstreamViewportTransform calibrate(int captureWidth,int captureHeight,
   int viewportLeft,int viewportTop,int viewportWidth,int viewportHeight){
  if(captureWidth<=0||captureHeight<=0||viewportLeft<0||viewportTop<0||viewportWidth<=0||viewportHeight<=0)
   throw new IllegalArgumentException("invalid capture or viewport dimensions");
  if((long)viewportLeft+viewportWidth>captureWidth||(long)viewportTop+viewportHeight>captureHeight)
   throw new IllegalArgumentException("viewport exceeds captured frame");
  float sx=viewportWidth/SOURCE_WIDTH,sy=viewportHeight/SOURCE_HEIGHT;
  float divergence=Math.abs(sx-sy)/Math.max(sx,sy);
  if(divergence>MAX_SCALE_DIVERGENCE)
   throw new IllegalArgumentException("viewport aspect ratio differs from upstream 900x1600; recalibrate");
  return new UpstreamViewportTransform(captureWidth,captureHeight,viewportLeft,viewportTop,viewportWidth,viewportHeight,(sx+sy)/2f);
 }
 public Point mapPoint(float sourceX,float sourceY){
  if(!Float.isFinite(sourceX)||!Float.isFinite(sourceY)||sourceX<0||sourceX>SOURCE_WIDTH||sourceY<0||sourceY>SOURCE_HEIGHT)
   throw new IllegalArgumentException("source point outside 900x1600 space");
  return new Point(viewportLeft+sourceX*scale,viewportTop+sourceY*scale);
 }
 public Rect mapRect(float x,float y,float width,float height){
  if(!Float.isFinite(width)||!Float.isFinite(height)||width<0||height<0||x<0||y<0||x+width>SOURCE_WIDTH||y+height>SOURCE_HEIGHT)
   throw new IllegalArgumentException("source rectangle outside 900x1600 space");
  Point a=mapPoint(x,y),b=mapPoint(x+width,y+height);return new Rect(a.x,a.y,b.x,b.y);
 }
 public Point[] mapSwipe(float x1,float y1,float x2,float y2){
  return new Point[]{mapPoint(x1,y1),mapPoint(x2,y2)};
 }
 /** Calibration is coordinate metadata only; a separate verified executor is still required. */
 public boolean mayDispatch(){return false;}
}
