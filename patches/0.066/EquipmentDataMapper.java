package com.wvdpocket;
import org.json.JSONArray;import org.json.JSONObject;import java.util.Map;
/** Exact field mapper for HuijiWiki Data:Equipment.tabx. Unknown fields stay raw; no image/star guesses. */
public final class EquipmentDataMapper{
 private EquipmentDataMapper(){}
 public static JSONObject map(Map<String,String> row)throws Exception{
  JSONObject out=new JSONObject();out.put("equipmentId",v(row,"id"));out.put("nameZh",v(row,"n"));out.put("nameOriginal",v(row,"njp"));out.put("baseAlias",v(row,"ba"));out.put("category",v(row,"cate"));out.put("subtype",v(row,"sub"));out.put("equipmentTier",integer(row.get("t")));
  out.put("starRating",JSONObject.NULL);out.put("imageUrl",JSONObject.NULL);
  JSONObject stats=new JSONObject();for(String k:new String[]{"atk","c","mag","div","def","mdef","spe","acc","sur","eva","res"})stats.put(k,integer(row.get(k)));out.put("baseStats",stats);
  out.put("skillEffects",list(row.get("sk")));out.put("typeEffects",list(row.get("csk")));out.put("description",v(row,"desc"));out.put("classRestrictions",v(row,"req"));out.put("fairyAllowed",integer(row.get("fa_can")));out.put("fairySetSkill",v(row,"fa_sk"));out.put("sourceCategory",integer(row.get("soucate")));out.put("sourceDescription",v(row,"sou"));out.put("rawFields",new JSONObject(row));return out;
 }
 private static String v(Map<String,String> m,String k){String s=m.get(k);return s==null||s.trim().isEmpty()?null:s;}
 private static Object integer(String s){if(s==null||s.trim().isEmpty())return JSONObject.NULL;try{return Integer.valueOf(s.trim());}catch(Exception e){return JSONObject.NULL;}}
 private static JSONArray list(String s){JSONArray a=new JSONArray();if(s!=null)for(String x:s.split("[;；]"))if(!x.trim().isEmpty())a.put(x.trim());return a;}
}
