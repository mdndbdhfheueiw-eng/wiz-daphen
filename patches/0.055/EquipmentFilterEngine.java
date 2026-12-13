package com.wvdpocket;
import java.util.ArrayList;import java.util.List;
/** Daphne-specific equipment matching; unknown fields never count as a match. */
public final class EquipmentFilterEngine {
 public enum Match{MATCH,NO_MATCH,UNKNOWN} public enum AffixMode{ALL,ANY}
 public static final class Equipment{
  public final String color,fixedEffectId;public final Integer affixCount,starRating,enhancementLevel,capTier;public final List<String> affixes;public final boolean affixesKnown;
  public Equipment(String color,Integer affixCount,Integer starRating,Integer enhancementLevel,Integer capTier,String fixedEffectId,List<String> affixes,boolean affixesKnown){this.color=color;this.affixCount=affixCount;this.starRating=starRating;this.enhancementLevel=enhancementLevel;this.capTier=capTier;this.fixedEffectId=fixedEffectId;this.affixes=affixes==null?new ArrayList<>():new ArrayList<>(affixes);this.affixesKnown=affixesKnown;}
 }
 public static final class Criteria{
  public final Integer affixCount,starRating,enhancementLevel,capTier;public final String fixedEffectId;public final List<String> requiredAffixes;public final AffixMode affixMode;
  public Criteria(Integer affixCount,Integer starRating,Integer enhancementLevel,Integer capTier,String fixedEffectId,List<String> requiredAffixes,AffixMode mode){this.affixCount=affixCount;this.starRating=starRating;this.enhancementLevel=enhancementLevel;this.capTier=capTier;this.fixedEffectId=fixedEffectId;this.requiredAffixes=requiredAffixes==null?new ArrayList<>():new ArrayList<>(requiredAffixes);this.affixMode=mode==null?AffixMode.ALL:mode;}
 }
 private EquipmentFilterEngine(){}
 public static Integer affixCountForColor(String color){if(color==null)return null;switch(color.trim().toLowerCase()){case "white":case "白":return 0;case "green":case "绿":return 1;case "blue":case "蓝":return 2;case "purple":case "紫":return 3;case "red":case "红":return 4;default:return null;}}
 public static Match matches(Equipment e,Criteria c){
  if(e==null||c==null)return Match.UNKNOWN;Integer mapped=affixCountForColor(e.color);
  if(mapped!=null&&e.affixCount!=null&&!mapped.equals(e.affixCount))return Match.UNKNOWN;
  Integer actual=e.affixCount!=null?e.affixCount:mapped;
  if(c.affixCount!=null){if(actual==null)return Match.UNKNOWN;if(!c.affixCount.equals(actual))return Match.NO_MATCH;}
  Match m=integerMatch(c.starRating,e.starRating);if(m!=Match.MATCH)return m;
  m=integerMatch(c.enhancementLevel,e.enhancementLevel);if(m!=Match.MATCH)return m;
  m=integerMatch(c.capTier,e.capTier);if(m!=Match.MATCH)return m;
  if(c.fixedEffectId!=null){if(e.fixedEffectId==null)return Match.UNKNOWN;if(!c.fixedEffectId.equals(e.fixedEffectId))return Match.NO_MATCH;}
  if(!c.requiredAffixes.isEmpty()){if(!e.affixesKnown)return Match.UNKNOWN;if(c.affixMode==AffixMode.ALL){for(String a:c.requiredAffixes)if(!e.affixes.contains(a))return Match.NO_MATCH;}else{boolean found=false;for(String a:c.requiredAffixes)if(e.affixes.contains(a)){found=true;break;}if(!found)return Match.NO_MATCH;}}
  return Match.MATCH;
 }
 private static Match integerMatch(Integer required,Integer actual){if(required==null)return Match.MATCH;if(actual==null)return Match.UNKNOWN;return required.equals(actual)?Match.MATCH:Match.NO_MATCH;}
}
