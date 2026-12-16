package com.wvdpocket;
import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;
import static org.junit.Assert.*;
public class UpstreamTemplatePackTest {
 @Test public void parsesPinnedFullUpstreamManifest()throws Exception{
  java.io.InputStream in=getClass().getClassLoader().getResourceAsStream("upstream-template-manifest.json");assertNotNull(in);
  java.io.ByteArrayOutputStream out=new java.io.ByteArrayOutputStream();byte[] b=new byte[8192];int n;
  while((n=in.read(b))>0)out.write(b,0,n);in.close();
  UpstreamTemplatePack pack=UpstreamTemplatePack.parse(new String(out.toByteArray(),java.nio.charset.StandardCharsets.UTF_8));
  assertEquals("2b4ac9e3472fa969788914af7f439b68aed54f9c",pack.getSourceCommit());
  assertEquals(743,pack.size());assertEquals(17642812L,pack.getTotalBytes());
  assertNotNull(pack.get("common/chest.png"));assertNotNull(pack.get("common/spellskill/char/0 面具.png"));
 }
 @Test public void rejectsPathTraversalAndDuplicateEntries()throws Exception{
  String hash="aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa";
  JSONObject root=new JSONObject().put("source_commit","2b4ac9e3472fa969788914af7f439b68aed54f9c")
   .put("image_count",1).put("total_bytes",1)
   .put("files",new JSONArray().put(new JSONObject().put("path","../secret.png").put("size_bytes",1).put("sha256",hash)));
  try{UpstreamTemplatePack.parse(root.toString());fail("path traversal must be rejected");}
  catch(java.io.IOException expected){assertTrue(expected.getMessage().contains("invalid template entry"));}
  JSONObject duplicate=new JSONObject().put("source_commit","2b4ac9e3472fa969788914af7f439b68aed54f9c")
   .put("image_count",2).put("total_bytes",2)
   .put("files",new JSONArray()
    .put(new JSONObject().put("path","common/chest.png").put("size_bytes",1).put("sha256",hash))
    .put(new JSONObject().put("path","common/chest.png").put("size_bytes",1).put("sha256",hash)));
  try{UpstreamTemplatePack.parse(duplicate.toString());fail("duplicate paths must be rejected");}
  catch(java.io.IOException expected){assertTrue(expected.getMessage().contains("duplicate template path"));}
 }
 @Test public void rejectsNonPngAndIncorrectManifestTotals()throws Exception{
  JSONObject root=new JSONObject().put("source_commit","2b4ac9e3472fa969788914af7f439b68aed54f9c")
   .put("image_count",2).put("total_bytes",1)
   .put("files",new JSONArray().put(new JSONObject().put("path","common/chest.jpg").put("size_bytes",1)
    .put("sha256","aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa")));
  try{UpstreamTemplatePack.parse(root.toString());fail("unsupported image extension must be rejected");}
  catch(java.io.IOException expected){assertTrue(expected.getMessage().contains("invalid template entry"));}
  JSONObject wrongTotals=new JSONObject().put("source_commit","2b4ac9e3472fa969788914af7f439b68aed54f9c")
   .put("image_count",2).put("total_bytes",2)
   .put("files",new JSONArray().put(new JSONObject().put("path","common/chest.png").put("size_bytes",1)
    .put("sha256","aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa")));
  try{UpstreamTemplatePack.parse(wrongTotals.toString());fail("incorrect manifest totals must be rejected");}
  catch(java.io.IOException expected){assertTrue(expected.getMessage().contains("totals do not match"));}
 }
}
