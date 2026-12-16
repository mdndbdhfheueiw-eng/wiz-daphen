package com.wvdpocket;
import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Loads the pinned upstream WVD vision-template pack with path and checksum validation. */
public final class UpstreamTemplatePack {
 public static final class Entry {
  public final String path,sha256;public final long sizeBytes;
  Entry(String p,long s,String h){path=p;sizeBytes=s;sha256=h;}
 }
 private final String sourceCommit;
 private final Map<String,Entry> entries;
 private final long totalBytes;
 private UpstreamTemplatePack(String commit,Map<String,Entry> map,long bytes){
  sourceCommit=commit;entries=Collections.unmodifiableMap(new LinkedHashMap<>(map));totalBytes=bytes;
 }
 public static UpstreamTemplatePack parse(String json)throws IOException{
  try{
   JSONObject root=new JSONObject(json);String commit=root.getString("source_commit");
   if(commit.length()!=40)throw new IOException("invalid upstream source commit");
   JSONArray files=root.getJSONArray("files");Map<String,Entry> map=new LinkedHashMap<>();long bytes=0;
   for(int i=0;i<files.length();i++){
    JSONObject item=files.getJSONObject(i);String path=item.getString("path");
    long size=item.getLong("size_bytes");String hash=item.getString("sha256");
    if(!safePath(path)||size<0||!hash.matches("[0-9a-f]{64}"))throw new IOException("invalid template entry: "+path);
    if(map.containsKey(path))throw new IOException("duplicate template path: "+path);
    map.put(path,new Entry(path,size,hash));bytes+=size;
   }
   if(root.getInt("image_count")!=map.size()||root.getLong("total_bytes")!=bytes)
    throw new IOException("template manifest totals do not match entries");
   return new UpstreamTemplatePack(commit,map,bytes);
  }catch(org.json.JSONException ex){throw new IOException("invalid template manifest",ex);}
 }
 private static boolean safePath(String p){
  if(p==null||p.isEmpty()||p.startsWith("/")||p.indexOf('\\')>=0)return false;
  for(String part:p.split("/"))if(part.isEmpty()||".".equals(part)||"..".equals(part))return false;
  return p.toLowerCase(java.util.Locale.ROOT).endsWith(".png");
 }
 public String getSourceCommit(){return sourceCommit;}
 public int size(){return entries.size();}
 public long getTotalBytes(){return totalBytes;}
 public Entry get(String relativePath){return entries.get(relativePath);}
 public List<Entry> entries(){return Collections.unmodifiableList(new ArrayList<>(entries.values()));}
 /** Decodes only a manifest-listed asset and verifies its original size and SHA-256 first. */
 public Bitmap loadVerifiedBitmap(AssetManager assets,String relativePath)throws IOException{
  Entry entry=entries.get(relativePath);if(entry==null)throw new IOException("template not in manifest");
  ByteArrayOutputStream out=new ByteArrayOutputStream((int)Math.min(entry.sizeBytes,1024*1024));
  try(InputStream in=assets.open("upstream/images/"+entry.path)){
   byte[] buffer=new byte[8192];int n;while((n=in.read(buffer))!=-1)out.write(buffer,0,n);
  }
  byte[] data=out.toByteArray();
  if(data.length!=entry.sizeBytes)throw new IOException("template size mismatch: "+relativePath);
  if(!entry.sha256.equals(sha256(data)))throw new IOException("template checksum mismatch: "+relativePath);
  Bitmap bitmap=BitmapFactory.decodeByteArray(data,0,data.length);
  if(bitmap==null)throw new IOException("template image decode failed: "+relativePath);
  return bitmap;
 }
 private static String sha256(byte[] bytes)throws IOException{
  try{
   byte[] digest=MessageDigest.getInstance("SHA-256").digest(bytes);StringBuilder out=new StringBuilder();
   for(byte b:digest)out.append(String.format(java.util.Locale.ROOT,"%02x",b&0xff));
   return out.toString();
  }catch(NoSuchAlgorithmException ex){throw new IOException("SHA-256 unavailable",ex);}
 }
}
