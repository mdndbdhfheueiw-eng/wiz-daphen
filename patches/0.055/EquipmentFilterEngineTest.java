package com.wvdpocket;
import org.junit.Test;import java.util.Arrays;import static org.junit.Assert.*;
public class EquipmentFilterEngineTest {
 @Test public void colorMeansAffixCount(){assertEquals(Integer.valueOf(0),EquipmentFilterEngine.affixCountForColor("白"));assertEquals(Integer.valueOf(4),EquipmentFilterEngine.affixCountForColor("红"));}
 @Test public void matchesStarAndAffixes(){EquipmentFilterEngine.Equipment e=new EquipmentFilterEngine.Equipment("紫",3,5,10,3,"fixed_a",Arrays.asList("affix_a","affix_b"),true);EquipmentFilterEngine.Criteria c=new EquipmentFilterEngine.Criteria(3,5,10,3,"fixed_a",Arrays.asList("affix_a","affix_b"),EquipmentFilterEngine.AffixMode.ALL);assertEquals(EquipmentFilterEngine.Match.MATCH,EquipmentFilterEngine.matches(e,c));}
 @Test public void colorAndCountConflictIsUnknown(){EquipmentFilterEngine.Equipment e=new EquipmentFilterEngine.Equipment("红",3,5,10,3,null,null,false);assertEquals(EquipmentFilterEngine.Match.UNKNOWN,EquipmentFilterEngine.matches(e,new EquipmentFilterEngine.Criteria(4,null,null,null,null,null,null)));}
 @Test public void unknownStarDoesNotMatch(){EquipmentFilterEngine.Equipment e=new EquipmentFilterEngine.Equipment("白",0,null,0,0,null,null,false);assertEquals(EquipmentFilterEngine.Match.UNKNOWN,EquipmentFilterEngine.matches(e,new EquipmentFilterEngine.Criteria(0,5,null,null,null,null,null)));}
 @Test public void anyAffixModeWorks(){EquipmentFilterEngine.Equipment e=new EquipmentFilterEngine.Equipment("绿",1,4,5,2,null,Arrays.asList("a"),true);EquipmentFilterEngine.Criteria c=new EquipmentFilterEngine.Criteria(null,null,null,null,null,Arrays.asList("b","a"),EquipmentFilterEngine.AffixMode.ANY);assertEquals(EquipmentFilterEngine.Match.MATCH,EquipmentFilterEngine.matches(e,c));}
}
