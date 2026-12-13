package com.wvdpocket;
import java.util.ArrayList;import java.util.HashMap;import java.util.List;import java.util.Map;
/** Explainable frequency baseline for offline monster-pattern learning. Never auto-promotes a strategy. */
public final class OfflineLearningEngine{
 public enum Outcome{SUCCESS,FAILURE,DEATH,UNKNOWN}public enum Status{INSUFFICIENT_DATA,NO_SAFE_CANDIDATE,CANDIDATE_REQUIRES_REVIEW}
 public static final class Observation{public final String monsterId,actionId;public final Outcome outcome;public final double confidence;public Observation(String m,String a,Outcome o,double c){monsterId=m;actionId=a;outcome=o;confidence=c;}}
 public static final class Candidate{public final String monsterId,dominantActionId;public final int sampleCount,successes,deaths;public final double successRate,deathRate;public final Status status;Candidate(String m,String a,int n,int s,int d,double sr,double dr,Status st){monsterId=m;dominantActionId=a;sampleCount=n;successes=s;deaths=d;successRate=sr;deathRate=dr;status=st;}}
 private static final class Counts{int count,success,death;final Map<String,Integer> actions=new HashMap<>();}
 private OfflineLearningEngine(){}
 public static List<Candidate> analyze(List<Observation> observations,int minimumSamples,double minimumSuccessRate,double maximumDeathRate,double minimumConfidence){
  Map<String,Counts> grouped=new HashMap<>();if(observations!=null)for(Observation o:observations){if(o==null||o.monsterId==null||o.monsterId.trim().isEmpty()||o.actionId==null||o.actionId.trim().isEmpty()||o.outcome==null||o.outcome==Outcome.UNKNOWN||o.confidence<minimumConfidence)continue;Counts c=grouped.computeIfAbsent(o.monsterId,k->new Counts());c.count++;c.actions.put(o.actionId,c.actions.getOrDefault(o.actionId,0)+1);if(o.outcome==Outcome.SUCCESS)c.success++;if(o.outcome==Outcome.DEATH)c.death++;}
  List<Candidate> result=new ArrayList<>();for(Map.Entry<String,Counts> e:grouped.entrySet()){Counts c=e.getValue();String dominant=null;int max=0;for(Map.Entry<String,Integer>a:c.actions.entrySet())if(a.getValue()>max){dominant=a.getKey();max=a.getValue();}double sr=c.count==0?0:(double)c.success/c.count,dr=c.count==0?0:(double)c.death/c.count;Status st=c.count<Math.max(1,minimumSamples)?Status.INSUFFICIENT_DATA:(sr>=minimumSuccessRate&&dr<=maximumDeathRate?Status.CANDIDATE_REQUIRES_REVIEW:Status.NO_SAFE_CANDIDATE);result.add(new Candidate(e.getKey(),dominant,c.count,c.success,c.death,sr,dr,st));}return result;
 }
}
