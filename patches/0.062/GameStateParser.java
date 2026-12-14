package com.wvdpocket;
import org.json.JSONObject;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
/** Conservative bilingual OCR parser. It preserves raw text and never authorizes actions. */
public final class GameStateParser {
 private static final Pattern HP=Pattern.compile("(?i)(?<![A-Za-z])(?:HP|生命(?:值|力)?|体力|體力)\\s*[:：]?\\s*(\\d+)\\s*[/／]\\s*(\\d+)");
 private static final Pattern SP=Pattern.compile("(?i)(?<![A-Za-z])(?:SP|精神(?:力)?|技能点|技能點)\\s*[:：]?\\s*(\\d+)\\s*[/／]\\s*(\\d+)");
 private static final Pattern MP=Pattern.compile("(?i)(?<![A-Za-z])(?:MP|魔力(?:值)?|法力(?:值)?|魔法值)\\s*[:：]?\\s*(\\d+)\\s*[/／]\\s*(\\d+)");
 public static final class Field{public final Integer current,max;public final boolean known,ambiguous;Field(Integer c,Integer m,boolean k,boolean a){current=c;max=m;known=k;ambiguous=a;}}
 public static final class ParsedState{
  public final Field hp,sp,mp;public final boolean battleKeywordSeen,actionEligible;public final double confidence;public final String rawText;
  ParsedState(String raw,Field hp,Field sp,Field mp,boolean battle){rawText=raw;this.hp=hp;this.sp=sp;this.mp=mp;battleKeywordSeen=battle;confidence=0.0;actionEligible=false;}
  public String toJson(){try{JSONObject o=new JSONObject();o.put("rawText",rawText);o.put("hp",fieldJson(hp));o.put("sp",fieldJson(sp));o.put("mp",fieldJson(mp));o.put("battleKeywordSeen",battleKeywordSeen);o.put("confidence",confidence);o.put("actionEligible",actionEligible);return o.toString();}catch(Exception e){return "{}";}}
  private JSONObject fieldJson(Field f)throws Exception{JSONObject o=new JSONObject();o.put("known",f.known);o.put("ambiguous",f.ambiguous);if(f.known){o.put("current",f.current);o.put("max",f.max);}return o;}
 }
 private GameStateParser(){}
 public static ParsedState parse(String raw){String original=raw==null?"":raw;String text=normalizeDigitsAndSeparators(original);boolean battle=text.contains("战斗")||text.contains("戰鬥")||text.contains("戦闘");return new ParsedState(original,parseField(HP,text),parseField(SP,text),parseField(MP,text),battle);}
 private static String normalizeDigitsAndSeparators(String input){StringBuilder b=new StringBuilder(input.length());for(int i=0;i<input.length();i++){char c=input.charAt(i);if(c>='０'&&c<='９')c=(char)('0'+(c-'０'));else if(c=='／')c='/';b.append(c);}return b.toString();}
 private static Field parseField(Pattern p,String text){Matcher m=p.matcher(text);Set<String> values=new HashSet<>();Integer current=null,max=null;boolean invalid=false;while(m.find()){try{int c=Integer.parseInt(m.group(1)),v=Integer.parseInt(m.group(2));if(v<=0||c<0||c>v){invalid=true;continue;}values.add(c+"/"+v);current=c;max=v;}catch(Exception e){invalid=true;}}if(invalid||values.size()>1)return new Field(null,null,false,true);if(values.size()==1)return new Field(current,max,true,false);return new Field(null,null,false,false);}
}
