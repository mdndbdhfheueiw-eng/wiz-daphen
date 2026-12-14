package com.wvdpocket;
import org.json.JSONObject;import org.junit.Test;import java.util.HashMap;import java.util.Map;import static org.junit.Assert.*;
public class EquipmentDataMapperTest{
 @Test public void equipmentTierIsNotStarRating()throws Exception{Map<String,String> r=new HashMap<>();r.put("id","12");r.put("n","青铜短剑");r.put("njp","青銅の短剣");r.put("cate","武器");r.put("sub","短剑");r.put("t","2");JSONObject j=EquipmentDataMapper.map(r);assertEquals(2,j.getInt("equipmentTier"));assertTrue(j.isNull("starRating"));}
 @Test public void missingImageIsNotInvented()throws Exception{Map<String,String> r=new HashMap<>();r.put("n","装备");JSONObject j=EquipmentDataMapper.map(r);assertTrue(j.isNull("imageUrl"));}
 @Test public void originalJapaneseAndRawFieldsArePreserved()throws Exception{Map<String,String> r=new HashMap<>();r.put("n","影行之刃");r.put("njp","影走の刃");r.put("ba","共用强化模板");r.put("atk","67");JSONObject j=EquipmentDataMapper.map(r);assertEquals("影走の刃",j.getString("nameOriginal"));assertEquals("共用强化模板",j.getString("baseAlias"));assertEquals("67",j.getJSONObject("rawFields").getString("atk"));}
 @Test public void effectListsSplitWithoutLosingTerms()throws Exception{Map<String,String> r=new HashMap<>();r.put("sk","防御贯穿;敏捷持续提升");JSONObject j=EquipmentDataMapper.map(r);assertEquals(2,j.getJSONArray("skillEffects").length());}
}
