package com.wvdpocket;
import org.json.JSONObject;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
/** Conservative OCR parser. Parsed fields are observational only and never action-eligible. */
public final class GameStateParser {
 private static final Pattern HP=Pattern.compile("(?i)HP\\s*[:：]?\\s*(\\d+)\\s*/\\s*(\\d+)");
 private static final Pattern SP=Pattern.compile("(?i)SP\\s*[:：]?\\s*(\\d+)\\s*/\\s*(\\d+)");
 private static final Pattern MP=Pattern.compile("(?i)MP\\s*[:：]?\\s*(\\d+)\\s*/\\s*(\\d+)");
 public static final class Field{public final Integer current,max;public final boolean known,ambiguous;Field(Integer c,Integer m,boolean k,boolean a){current=c;max=m;known=k;ambiguous=a;}}
 public static final class ParsedState{
  public final Field hp,sp,mp;public final boolean battleKeywordSeen,actionEligible;public final double confidence;
  ParsedState(Field hp,Field sp,Field mp,boolean battle){this.hp=hp;this.sp=sp;this.mp=mp;this.battleKeywordSeen=battle;confidence=0.0;actionEligible=false;}
  public String toJson(){try{JSONObject o=new JSONObject();o.put("hp",fieldJson(hp));o.put("sp",fieldJson(sp));o.put("mp",fieldJson(mp));o.put("battleKeywordSeen",battleKeywordSeen);o.put("confidence",confidence);o.put("actionEligible",actionEligible);return o.toString();}catch(Exception e){return "{}";}}
  private JSONObject fieldJson(Field f)throws Exception{JSONObject o=new JSONObject();o.put("known",f.known);o.put("ambiguous",f.ambiguous);if(f.known){o.put("current",f.current);o.put("max",f.max);}return o;}
 }
 private GameStateParser(){}
 public static ParsedState parse(String raw){String text=raw==null?"":raw;boolean battle=text.contains("战斗")||text.contains("戰鬥")||text.contains("戦闘");return new ParsedState(parseField(HP,text),parseField(SP,text),parseField(MP,text),battle);}
 private static Field parseField(Pattern p,String text){Matcher m=p.matcher(text);Set<String> values=new HashSet<>();Integer current=null,max=null;boolean invalid=false;while(m.find()){try{int c=Integer.parseInt(m.group(1)),v=Integer.parseInt(m.group(2));if(v<=0||c<0||c>v){invalid=true;continue;}values.add(c+"/"+v);current=c;max=v;}catch(Exception e){invalid=true;}}if(invalid||values.size()>1)return new Field(null,null,false,true);if(values.size()==1)return new Field(current,max,true,false);return new Field(null,null,false,false);}
}
