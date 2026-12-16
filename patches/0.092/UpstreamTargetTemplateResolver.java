package com.wvdpocket;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/** Resolves desktop target identifiers to the pinned Android template manifest. */
public final class UpstreamTargetTemplateResolver {
 public static final String LANG_ZH_CN="zh_CN",LANG_EN_US="en_US";
 private UpstreamTargetTemplateResolver(){}
 public static String resolve(UpstreamTemplatePack pack,String target,String preferredLanguage){
  if(pack==null||target==null)return null;
  String key=target.trim();if(key.isEmpty()||!safeKey(key))return null;
  if(!key.toLowerCase(Locale.ROOT).endsWith(".png"))key += ".png";
  String preferred=LANG_EN_US.equals(preferredLanguage)?LANG_EN_US:LANG_ZH_CN;
  String alternate=LANG_EN_US.equals(preferred)?LANG_ZH_CN:LANG_EN_US;
  String[] candidates={"common/"+key,preferred+"/"+key,alternate+"/"+key};
  for(String path:candidates)if(pack.get(path)!=null)return path;
  return null;
 }
 public static List<String> cursorTemplates(UpstreamTemplatePack pack){
  List<String> out=new ArrayList<>();
  for(int i=0;i<4;i++){String p="common/cursor_"+i+".png";if(pack!=null&&pack.get(p)!=null)out.add(p);}
  return Collections.unmodifiableList(out);
 }
 public static List<String> harkenFallbacks(UpstreamTemplatePack pack){
  List<String> out=new ArrayList<>();
  for(String p:new String[]{"common/harken.png","common/Bharken.png"})if(pack!=null&&pack.get(p)!=null)out.add(p);
  return Collections.unmodifiableList(out);
 }
 private static boolean safeKey(String key){
  if(key.startsWith("/")||key.indexOf('\\')>=0)return false;
  for(String part:key.split("/"))if(part.isEmpty()||".".equals(part)||"..".equals(part))return false;
  return true;
 }
}
