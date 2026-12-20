package com.wvdpocket;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class WikiCatalogStore {
    private final LocalLearningDbHelper helper;
    public static final class Entry {
        public final String id,category,nameZh,nameOriginal,rawFields,sourceUrl,verified,sourceId;
        public final List<String> verifiedAliases;
        Entry(String id,String category,String zh,String original,String raw,String url,String verified,String sourceId,List<String> aliases){
            this.id=id;this.category=category;this.nameZh=zh;this.nameOriginal=original;this.rawFields=raw;this.sourceUrl=url;this.verified=verified;this.sourceId=sourceId;
            this.verifiedAliases=aliases==null?new ArrayList<String>():aliases;
        }
    }
    public WikiCatalogStore(Context context){helper=new LocalLearningDbHelper(context);}
    public void saveSource(String id,String title,String url,String attribution){
        ContentValues v=new ContentValues();v.put("source_id",id);v.put("title",title);v.put("url",url);v.put("retrieved_at",System.currentTimeMillis());v.put("attribution",attribution);v.put("verification_status","unverified");
        helper.getWritableDatabase().insertWithOnConflict("wiki_sources",null,v,SQLiteDatabase.CONFLICT_REPLACE);
    }
    public void upsertEntry(String id,String category,String zh,String original,String raw,String sourceId){
        ContentValues v=new ContentValues();v.put("entry_id",id);v.put("category",category);v.put("name_zh",zh);v.put("name_original",original);v.put("raw_fields",raw);v.put("source_id",sourceId);v.put("verified_status","unverified");v.put("updated_at",System.currentTimeMillis());
        helper.getWritableDatabase().insertWithOnConflict("wiki_entries",null,v,SQLiteDatabase.CONFLICT_REPLACE);
    }
    public List<Entry> search(String category,String query,int limit){
        List<Entry> out=new ArrayList<>();String q="%"+(query==null?"":query.trim())+"%";
        String selection=(category==null||category.equals("all"))?"(name_zh LIKE ? OR name_original LIKE ? OR raw_fields LIKE ?)":"category=? AND (name_zh LIKE ? OR name_original LIKE ? OR raw_fields LIKE ?)";
        String[] args=(category==null||category.equals("all"))?new String[]{q,q,q}:new String[]{category,q,q,q};
        String sql="SELECT e.entry_id,e.category,e.name_zh,e.name_original,e.raw_fields,s.url,e.verified_status,e.source_id FROM wiki_entries e JOIN wiki_sources s ON e.source_id=s.source_id WHERE "+selection+" ORDER BY e.name_zh LIMIT "+Math.max(1,Math.min(100,limit));
        try(Cursor c=helper.getReadableDatabase().rawQuery(sql,args)){while(c.moveToNext())out.add(entryFromCursor(c,new ArrayList<String>()));}
        return out;
    }
    public ItemIdentityResolver.Result resolveName(String query){
        List<ItemIdentityResolver.Candidate> candidates=new ArrayList<>();
        SQLiteDatabase db=helper.getReadableDatabase();
        String sql="SELECT e.entry_id,e.category,e.name_zh,e.name_original,e.source_id,e.verified_status FROM wiki_entries e ORDER BY e.name_zh LIMIT 5000";
        try(Cursor c=db.rawQuery(sql,null)){
            while(c.moveToNext()){
                String id=c.getString(0);List<String> aliases=new ArrayList<>();
                try(Cursor a=db.rawQuery("SELECT alias_text FROM wiki_item_aliases WHERE entry_id=? AND verification_status='verified'",new String[]{id})){
                    while(a.moveToNext())aliases.add(a.getString(0));
                }
                candidates.add(new ItemIdentityResolver.Candidate(id,c.getString(1),c.getString(2),c.getString(3),c.getString(4),c.getString(5),aliases));
            }
        }
        return ItemIdentityResolver.resolve(query,candidates);
    }
    public boolean addUserConfirmedAlias(String entryId,String alias,String language){
        if(entryId==null||entryId.trim().isEmpty()||alias==null||ItemIdentityResolver.normalize(alias).isEmpty())return false;
        ContentValues v=new ContentValues();v.put("entry_id",entryId);v.put("alias_text",alias.trim());v.put("normalized_alias",ItemIdentityResolver.normalize(alias));v.put("language",language==null?"unknown":language);v.put("source_type","user_confirmed");v.put("verification_status","verified");v.put("created_at",System.currentTimeMillis());
        return helper.getWritableDatabase().insertWithOnConflict("wiki_item_aliases",null,v,SQLiteDatabase.CONFLICT_REPLACE)>=0;
    }
    private Entry entryFromCursor(Cursor c,List<String> aliases){return new Entry(c.getString(0),c.getString(1),c.getString(2),c.getString(3),c.getString(4),c.getString(5),c.getString(6),c.getString(7),aliases);}
    public void setFavorite(String id,boolean favorite){if(favorite){ContentValues v=new ContentValues();v.put("entry_id",id);v.put("created_at",System.currentTimeMillis());helper.getWritableDatabase().insertWithOnConflict("wiki_favorites",null,v,SQLiteDatabase.CONFLICT_REPLACE);}else helper.getWritableDatabase().delete("wiki_favorites","entry_id=?",new String[]{id});}
    public int countEntries(){try(Cursor c=helper.getReadableDatabase().rawQuery("SELECT COUNT(*) FROM wiki_entries",null)){return c.moveToFirst()?c.getInt(0):0;}}
    public void close(){helper.close();}
}
