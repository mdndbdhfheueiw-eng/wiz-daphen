package com.wvdpocket;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Converts the desktop CutRoI layout (first rectangle = crop, remaining
 * rectangles = masks) into calibrated Android viewport coordinates.
 * This is geometry only; it does not read or mutate screenshot pixels.
 */
public final class UpstreamRoiPlan {
 public final UpstreamViewportTransform.Rect crop;
 public final List<UpstreamViewportTransform.Rect> masks;

 private UpstreamRoiPlan(UpstreamViewportTransform.Rect crop,
   List<UpstreamViewportTransform.Rect> masks) {
  this.crop=crop;
  this.masks=Collections.unmodifiableList(new ArrayList<>(masks));
 }

 public static UpstreamRoiPlan map(UpstreamTargetInfo target,
   UpstreamViewportTransform transform) {
  if(target==null)throw new IllegalArgumentException("target is null");
  if(transform==null)throw new IllegalArgumentException("viewport transform is null");
  if(target.roiKind!=UpstreamTargetInfo.RoiKind.RECTANGLES||target.mainRectangle==null)
   throw new IllegalArgumentException("target has no rectangular ROI plan");
  UpstreamTargetInfo.Rect main=target.mainRectangle;
  UpstreamViewportTransform.Rect crop=transform.mapRect(main.x,main.y,main.width,main.height);
  List<UpstreamViewportTransform.Rect> masks=new ArrayList<>();
  for(UpstreamTargetInfo.Rect mask:target.excludedRectangles) {
   masks.add(transform.mapRect(mask.x,mask.y,mask.width,mask.height));
  }
  return new UpstreamRoiPlan(crop,masks);
 }
}
