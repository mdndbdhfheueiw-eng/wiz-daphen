package com.wvdpocket;
import java.util.ArrayList;import java.util.HashMap;import java.util.List;import java.util.Map;
/** Explainable offline baseline grouped by monster AND action. Candidate-only; never promotes live rules. */
public final class OfflineLearningEngine{
 public enum Outcome{SUCCESS,FAILURE,DEATH,UNKNOWN}
 public enum Status{INSUFFICIENT_DATA,NO_SAFE_CANDIDATE,CANDIDATE_REQUIRES_REVIEW}
 public static final class Observation{public final String monsterId,actionId;public final Outcome outcome;public final double confidence;public Observation(String m,String a,Outcome o,double c){monsterId=m;actionId=a;outcome=o;confidence=c;}}
 public static final class Candidate{public final String monsterId,dominantActionId;public final int sampleCount,successes,deaths;public final double successRate,deathRate;public final Status status;Candidate(String m,String a,int n,int s,int d,double sr,double dr,Status st){monsterId=m;dominantActionId=a;sampleCount=n;successes=s;deaths=d;successRate=sr;deathRate=dr;status=st;}}
 private static final class Counts{int count,success,death;}
 private static final class Key{final String monster,action;Key(String m,String a){monster=m;action=a;}@Override public boolean equals(Object o){if(!(o instanceof Key))return false;Key k=(Key)o;return monster.equals(k.monster)&&action.equals(k.action);}@Override public int hashCode(){return 31*monster.hashCode()+action.hashCode();}}
 private OfflineLearningEngine(){}
 public static List<Candidate> analyze(List<Observation> observations,int minimumSamples,double minimumSuccessRate,double maximumDeathRate,double minimumConfidence){
  Map<Key,Counts> grouped=new HashMap<>();
  if(observations!=null)for(Observation o:observations){if(o==null||o.monsterId==null||o.monsterId.trim().isEmpty()||o.actionId==null||o.actionId.trim().isEmpty()||o.outcome==null||o.outcome==Outcome.UNKNOWN||Double.isNaN(o.confidence)||o.confidence<minimumConfidence)continue;Key key=new Key(o.monsterId,o.actionId);Counts c=grouped.get(key);if(c==null){c=new Counts();grouped.put(key,c);}c.count++;if(o.outcome==Outcome.SUCCESS)c.success++;if(o.outcome==Outcome.DEATH)c.death++;}
  List<Candidate> result=new ArrayList<>();
  for(Map.Entry<Key,Counts> e:grouped.entrySet()){Counts c=e.getValue();double sr=(double)c.success/c.count,dr=(double)c.death/c.count;Status st=c.count<Math.max(1,minimumSamples)?Status.INSUFFICIENT_DATA:(sr>=minimumSuccessRate&&dr<=maximumDeathRate?Status.CANDIDATE_REQUIRES_REVIEW:Status.NO_SAFE_CANDIDATE);result.add(new Candidate(e.getKey().monster,e.getKey().action,c.count,c.success,c.death,sr,dr,st));}
  return result;
 }
}
