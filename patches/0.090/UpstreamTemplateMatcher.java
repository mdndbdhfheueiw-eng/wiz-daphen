package com.wvdpocket;

import android.graphics.Bitmap;
import java.util.ArrayList;
import java.util.List;

/**
 * Android-side grayscale normalized cross-correlation matcher corresponding to
 * upstream WVD's cv2.TM_CCOEFF_NORMED + 0.80 acceptance threshold.
 *
 * Uses a coarse sampled pass followed by a full-resolution local refinement.
 * This class only reports visual evidence; it never sends input.
 */
public final class UpstreamTemplateMatcher {
 public static final double DEFAULT_THRESHOLD=0.80;
 private static final int COARSE_SEARCH_STEP=3, COARSE_PIXEL_STEP=3, REFINE_RADIUS=3;
 private UpstreamTemplateMatcher(){}

 public static final class Region {
  public final int left,top,width,height;
  public Region(int left,int top,int width,int height){
   if(left<0||top<0||width<=0||height<=0)throw new IllegalArgumentException("invalid ROI");
   this.left=left;this.top=top;this.width=width;this.height=height;
  }
 }
 public static final class Match {
  public final int left,top,centerX,centerY,width,height;
  public final double confidence;
  Match(int x,int y,int w,int h,double score){
   left=x;top=y;width=w;height=h;centerX=x+w/2;centerY=y+h/2;confidence=score;
  }
  public boolean accepted(){return confidence>=DEFAULT_THRESHOLD;}
 }

 public static Match match(Bitmap frame,Bitmap template,Region roi){
  if(frame==null||template==null)throw new IllegalArgumentException("frame/template is null");
  int fw=frame.getWidth(),fh=frame.getHeight(),tw=template.getWidth(),th=template.getHeight();
  int[] f=new int[fw*fh],t=new int[tw*th];
  frame.getPixels(f,0,fw,0,0,fw,fh);template.getPixels(t,0,tw,0,0,tw,th);
  return matchPixels(f,fw,fh,t,tw,th,roi);
 }

 public static Match matchPixels(int[] frameArgb,int frameWidth,int frameHeight,
   int[] templateArgb,int templateWidth,int templateHeight,Region roi){
  if(frameArgb==null||templateArgb==null||frameWidth<=0||frameHeight<=0||templateWidth<=0||templateHeight<=0
    ||frameArgb.length!=(long)frameWidth*frameHeight||templateArgb.length!=(long)templateWidth*templateHeight)
   throw new IllegalArgumentException("invalid pixel buffers or dimensions");
  Region area=roi==null?new Region(0,0,frameWidth,frameHeight):roi;
  if((long)area.left+area.width>frameWidth||(long)area.top+area.height>frameHeight)
   throw new IllegalArgumentException("ROI exceeds frame bounds");
  if(templateWidth>area.width||templateHeight>area.height)
   throw new IllegalArgumentException("template larger than ROI");
  byte[] frame=gray(frameArgb),templ=gray(templateArgb);
  if(globalVariance(frame)<1.0)return new Match(-1,-1,templateWidth,templateHeight,0.0);

  Samples coarse=Samples.create(templ,templateWidth,templateHeight,COARSE_PIXEL_STEP);
  if(coarse.variance<1e-6)return new Match(-1,-1,templateWidth,templateHeight,0.0);
  int lastX=area.left+area.width-templateWidth,lastY=area.top+area.height-templateHeight;
  double best=-2;int bestX=-1,bestY=-1;
  for(int y=area.top;y<=lastY;y+=COARSE_SEARCH_STEP){
   for(int x=area.left;x<=lastX;x+=COARSE_SEARCH_STEP){
    double score=score(frame,frameWidth,x,y,coarse);
    if(score>best){best=score;bestX=x;bestY=y;}
   }
  }
  if(bestX<0)return new Match(-1,-1,templateWidth,templateHeight,0.0);

  Samples full=Samples.create(templ,templateWidth,templateHeight,1);
  // Coarse and full-resolution correlation scores use different sample populations.
  // Reinitialize before refinement so only comparable full-resolution scores compete.
  best=-2;
  int minX=Math.max(area.left,bestX-REFINE_RADIUS),maxX=Math.min(lastX,bestX+REFINE_RADIUS);
  int minY=Math.max(area.top,bestY-REFINE_RADIUS),maxY=Math.min(lastY,bestY+REFINE_RADIUS);
  for(int y=minY;y<=maxY;y++)for(int x=minX;x<=maxX;x++){
   double score=score(frame,frameWidth,x,y,full);
   if(score>best){best=score;bestX=x;bestY=y;}
  }
  return new Match(bestX,bestY,templateWidth,templateHeight,Math.max(-1.0,Math.min(1.0,best)));
 }

 private static byte[] gray(int[] pixels){
  byte[] out=new byte[pixels.length];
  for(int i=0;i<pixels.length;i++){
   int c=pixels[i],r=(c>>>16)&255,g=(c>>>8)&255,b=c&255;
   out[i]=(byte)((299*r+587*g+114*b+500)/1000);
  }
  return out;
 }
 private static double globalVariance(byte[] data){
  long sum=0,sum2=0;int n=0;
  for(int i=0;i<data.length;i+=8){int v=data[i]&255;sum+=v;sum2+=(long)v*v;n++;}
  if(n==0)return 0;return (double)sum2-sum*(double)sum/n;
 }
 private static double score(byte[] frame,int frameWidth,int x,int y,Samples s){
  double sumI=0,sumI2=0,dot=0;
  for(int i=0;i<s.offsets.length;i++){
   int value=frame[(y+s.ys[i])*frameWidth+x+s.xs[i]]&255;
   sumI+=value;sumI2+=(double)value*value;dot+=(double)value*s.values[i];
  }
  double n=s.values.length;
  double varianceI=sumI2-sumI*sumI/n;
  if(varianceI<1e-6)return -1.0;
  double covariance=dot-s.sum*sumI/n;
  return covariance/Math.sqrt(s.variance*varianceI);
 }
 private static final class Samples {
  final int[] offsets,xs,ys,values;final double sum,variance;
  Samples(int[] offsets,int[] xs,int[] ys,int[] values,double sum,double variance){
   this.offsets=offsets;this.xs=xs;this.ys=ys;this.values=values;this.sum=sum;this.variance=variance;
  }
  static Samples create(byte[] image,int width,int height,int step){
   List<Integer> ox=new ArrayList<>(),xx=new ArrayList<>(),yy=new ArrayList<>(),vv=new ArrayList<>();
   long sum=0,sum2=0;
   for(int y=0;y<height;y+=step)for(int x=0;x<width;x+=step){
    int v=image[y*width+x]&255;ox.add(y*width+x);xx.add(x);yy.add(y);vv.add(v);sum+=v;sum2+=(long)v*v;
   }
   int n=vv.size();int[] a=new int[n],b=new int[n],c=new int[n],d=new int[n];
   for(int i=0;i<n;i++){a[i]=ox.get(i);b[i]=xx.get(i);c[i]=yy.get(i);d[i]=vv.get(i);}
   double variance=(double)sum2-sum*(double)sum/n;
   return new Samples(a,b,c,d,sum,variance);
  }
 }
}
