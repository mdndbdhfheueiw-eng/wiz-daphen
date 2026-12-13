package com.wvdpocket;
import android.content.ContentValues;import android.content.Context;import android.database.Cursor;import android.database.sqlite.SQLiteDatabase;
import org.json.JSONObject;import java.util.ArrayList;import java.util.List;
/** Reads opt-in labeled observations and persists review-only candidates; never edits active rules. */
public final class OfflineLearningStore{
 public static final class Result{public final int samples,candidates;public Result(int s,int c){samples=s;candidates=c;}}
 public static final class CandidateRow{public final long id;public final String json,status;CandidateRow(long i,String j,String s){id=i;json=j;status=s;}}
 private final LocalLearningDbHelper helper;public OfflineLearningStore(Context context){helper=new LocalLearningDbHelper(context);}
 public Result analyzeAndSave(){
  List<OfflineLearningEngine.Observation> observations=new ArrayList<>();int usable=0;
  try(Cursor c=helper.getReadableDatabase().query("observations",new String[]{"normalized_id","raw_text","context_json","confidence"},"event_type=?",new String[]{"monster_action_outcome"},null,null,"observed_at ASC")){
   while(c.moveToNext())try{JSONObject ctx=new JSONObject(c.getString(2)==null?"{}":c.getString(2));String action=ctx.optString("actionId",c.getString(1));String outcome=ctx.optString("outcome","UNKNOWN");double confidence=c.getDouble(3);OfflineLearningEngine.Outcome parsed=OfflineLearningEngine.Outcome.valueOf(outcome);if(c.getString(0)!=null&&action!=null&&!action.trim().isEmpty()&&parsed!=OfflineLearningEngine.Outcome.UNKNOWN&&confidence>=0.90)usable++;observations.add(new OfflineLearningEngine.Observation(c.getString(0),action,parsed,confidence));}catch(Exception ignored){}
  }
  List<OfflineLearningEngine.Candidate> result=OfflineLearningEngine.analyze(observations,20,0.75,0.05,0.90);int saved=0;SQLiteDatabase db=helper.getWritableDatabase();
  for(OfflineLearningEngine.Candidate c:result)if(c.status==OfflineLearningEngine.Status.CANDIDATE_REQUIRES_REVIEW)try{
   JSONObject j=new JSONObject();j.put("monsterId",c.monsterId);j.put("dominantActionId",c.dominantActionId);j.put("sampleCount",c.sampleCount);j.put("successRate",c.successRate);j.put("deathRate",c.deathRate);j.put("status","candidate_requires_review");
   try(Cursor existing=db.rawQuery("SELECT COUNT(*) FROM strategy_candidates WHERE rule_json=? AND status='candidate'",new String[]{j.toString()})){if(existing.moveToFirst()&&existing.getInt(0)>0)continue;}
   ContentValues v=new ContentValues();v.put("created_at",System.currentTimeMillis());v.put("rule_json",j.toString());v.put("sample_count",c.sampleCount);v.put("success_rate",c.successRate);v.put("death_rate",c.deathRate);v.put("status","candidate");v.put("review_note","Requires human review; not applied to active rules");db.insert("strategy_candidates",null,v);saved++;
  }catch(Exception ignored){}
  return new Result(usable,saved);
 }
 public List<CandidateRow> candidates(){List<CandidateRow> rows=new ArrayList<>();try(Cursor c=helper.getReadableDatabase().query("strategy_candidates",new String[]{"id","rule_json","status"},"status=?",new String[]{"candidate"},null,null,"created_at DESC")){while(c.moveToNext())rows.add(new CandidateRow(c.getLong(0),c.getString(1),c.getString(2)));}return rows;}
 public void review(long id,boolean approve){ContentValues v=new ContentValues();v.put("status",approve?"approved_pending_manual_export":"rejected");v.put("review_note",approve?"User reviewed; manual export only; not activated":"User rejected candidate");helper.getWritableDatabase().update("strategy_candidates",v,"id=?",new String[]{String.valueOf(id)});}
 public void close(){helper.close();}
}
