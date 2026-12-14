package com.wvdpocket;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import java.util.ArrayList;
import java.util.List;
/** Persistent local task queue. It records plans and verification; it never sends game input. */
public final class TaskQueueStore {
 public static final class Record {
  public final String taskId,actionType,targetId,state,note;
  public final int attempts,maxAttempts;
  Record(String id,String action,String target,String state,int attempts,int max,String note){
   this.taskId=id;this.actionType=action;this.targetId=target;this.state=state;this.attempts=attempts;this.maxAttempts=max;this.note=note;
  }
 }
 private final LocalLearningDbHelper helper;
 public TaskQueueStore(LocalLearningDbHelper helper){this.helper=helper;}
 public boolean enqueue(String id,String action,String target,String payloadJson,int maxAttempts,
                       boolean uiVerified,String ashRisk,boolean preconditionsVerified){
  if(id==null||id.trim().isEmpty()||target==null||target.trim().isEmpty()||maxAttempts<1||maxAttempts>10)return false;
  if(!TaskQueueActionPolicy.isAllowed(action)){
   helper.recordSafetyBlock(action,"FORBIDDEN_ACTION","Task queue rejected action outside ordinary-action allow-list");return false;
  }
  if(!TaskQueueActionPolicy.gateSatisfied(uiVerified,ashRisk,preconditionsVerified)){
   helper.recordSafetyBlock(action,ashRisk,"Task queue gate not fully verified; fail closed");return false;
  }
  ContentValues v=new ContentValues();v.put("task_id",id);v.put("action_type",action);v.put("target_id",target);
  v.put("payload_json",payloadJson==null?"{}":payloadJson);v.put("state","PENDING");v.put("attempts",0);
  v.put("max_attempts",maxAttempts);v.put("created_at",System.currentTimeMillis());v.put("updated_at",System.currentTimeMillis());
  v.put("ui_verified",1);v.put("ash_risk","PROVEN_NONE");v.put("preconditions_verified",1);
  v.put("note","已保存到本地任务队列，尚未执行");
  return helper.getWritableDatabase().insertWithOnConflict("task_queue",null,v,SQLiteDatabase.CONFLICT_IGNORE)!=-1;
 }
 public boolean markReady(String id){
  ContentValues v=new ContentValues();v.put("state","READY");v.put("updated_at",System.currentTimeMillis());v.put("note","安全门通过；等待独立执行器接管");
  return helper.getWritableDatabase().update("task_queue",v,"task_id=? AND state IN ('PENDING','RETRY_WAIT') AND ui_verified=1 AND ash_risk='PROVEN_NONE' AND preconditions_verified=1",new String[]{id})==1;
 }
 public boolean markDispatched(String id){
  SQLiteDatabase db=helper.getWritableDatabase();ContentValues v=new ContentValues();v.put("state","VERIFYING");v.put("updated_at",System.currentTimeMillis());v.put("note","外部执行器报告发送；等待正向结果核验");
  db.beginTransaction();
  try {
   int changed=db.update("task_queue",v,"task_id=? AND state='READY'",new String[]{id});
   if(changed!=1)return false;
   db.execSQL("UPDATE task_queue SET attempts=attempts+1 WHERE task_id=?",new Object[]{id});
   db.setTransactionSuccessful();
   return true;
  } finally { db.endTransaction(); }
 }
 public boolean verify(String id,boolean positiveEvidence,boolean retryAllowed){
  SQLiteDatabase db=helper.getWritableDatabase();int attempts=0,max=0;
  try(Cursor c=db.rawQuery("SELECT attempts,max_attempts,state FROM task_queue WHERE task_id=?",new String[]{id})){
   if(!c.moveToFirst()||!"VERIFYING".equals(c.getString(2)))return false;attempts=c.getInt(0);max=c.getInt(1);
  }
  String state=positiveEvidence?"SUCCEEDED":(retryAllowed&&attempts<max?"RETRY_WAIT":"PAUSED");
  String note=positiveEvidence?"已取得正向画面/库存证据":("RETRY_WAIT".equals(state)?"未取得正向证据；等待状态刷新后有限重试":"无法确认结果；暂停并保留现场");
  ContentValues v=new ContentValues();v.put("state",state);v.put("note",note);v.put("updated_at",System.currentTimeMillis());
  return db.update("task_queue",v,"task_id=? AND state='VERIFYING'",new String[]{id})==1;
 }
 public void pauseAll(String reason){
  ContentValues v=new ContentValues();v.put("state","PAUSED");v.put("paused_by_queue",1);v.put("note",reason==null?"全局暂停":reason);v.put("updated_at",System.currentTimeMillis());
  helper.getWritableDatabase().update("task_queue",v,"state IN ('PENDING','READY','RETRY_WAIT')",null);
 }
 public void resumeQueue(){
  ContentValues v=new ContentValues();v.put("state","PENDING");v.put("paused_by_queue",0);v.put("note","队列恢复；重新检查安全条件");v.put("updated_at",System.currentTimeMillis());
  helper.getWritableDatabase().update("task_queue",v,"state='PAUSED' AND paused_by_queue=1",null);
 }
 public List<Record> loadAll(){
  List<Record> out=new ArrayList<>();try(Cursor c=helper.getReadableDatabase().rawQuery(
   "SELECT task_id,action_type,target_id,state,attempts,max_attempts,note FROM task_queue ORDER BY created_at",null)){
   while(c.moveToNext())out.add(new Record(c.getString(0),c.getString(1),c.getString(2),c.getString(3),c.getInt(4),c.getInt(5),c.getString(6)));
  }return out;
 }
}