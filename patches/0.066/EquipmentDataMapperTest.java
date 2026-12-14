package com.wvdpocket;
import org.junit.Test;import java.util.HashMap;import java.util.List;import java.util.Map;import static org.junit.Assert.*;
public class EquipmentDataMapperTest{
 @Test public void equipmentTierIsNotStarRating(){Map<String,String> r=new HashMap<>();r.put("id","12");r.put("n","青铜短剑");r.put("njp","青銅の短剣");r.put("cate","武器");r.put("sub","短剑");r.put("t","2");Map<String,Object> j=EquipmentDataMapper.mapFields(r);assertEquals(2,j.get("equipmentTier"));assertNull(j.get("starRating"));}
 @Test public void missingImageIsNotInvented(){Map<String,String> r=new HashMap<>();r.put("n","装备");Map<String,Object> j=EquipmentDataMapper.mapFields(r);assertNull(j.get("imageUrl"));}
 @Test public void originalJapaneseAndRawFieldsArePreserved(){Map<String,String> r=new HashMap<>();r.put("n","影行之刃");r.put("njp","影走の刃");r.put("ba","共用强化模板");r.put("atk","67");Map<String,Object> j=EquipmentDataMapper.mapFields(r);assertEquals("影走の刃",j.get("nameOriginal"));assertEquals("共用强化模板",j.get("baseAlias"));assertEquals("67",((Map<?,?>)j.get("rawFields")).get("atk"));}
 @Test public void effectListsSplitWithoutLosingTerms(){Map<String,String> r=new HashMap<>();r.put("sk","防御贯穿;敏捷持续提升");Map<String,Object> j=EquipmentDataMapper.mapFields(r);assertEquals(2,((List<?>)j.get("skillEffects")).size());}
}
