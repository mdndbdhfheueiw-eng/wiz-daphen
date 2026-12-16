package com.wvdpocket;
import org.json.JSONObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class UpstreamTargetTemplateResolverTest {
 private UpstreamTemplatePack pack()throws Exception{
  java.io.InputStream in=getClass().getClassLoader().getResourceAsStream("upstream-template-manifest.json");assertNotNull(in);
  java.io.ByteArrayOutputStream out=new java.io.ByteArrayOutputStream();byte[] b=new byte[8192];int n;
  while((n=in.read(b))>0)out.write(b,0,n);in.close();
  return UpstreamTemplatePack.parse(new String(out.toByteArray(),java.nio.charset.StandardCharsets.UTF_8));
 }
 @Test public void resolvesCommonLocalizedAndNestedTargetKeys()throws Exception{
  UpstreamTemplatePack p=pack();
  assertEquals("common/chest.png",UpstreamTargetTemplateResolver.resolve(p,"chest","zh_CN"));
  assertEquals("zh_CN/stair_lounge.png",UpstreamTargetTemplateResolver.resolve(p,"stair_lounge","zh_CN"));
  assertEquals("en_US/stair_lounge.png",UpstreamTargetTemplateResolver.resolve(p,"stair_lounge","en_US"));
  assertEquals("common/SSC/SSC_quit.png",UpstreamTargetTemplateResolver.resolve(p,"SSC/SSC_quit","zh_CN"));
  assertEquals("common/leaveDung.png",UpstreamTargetTemplateResolver.resolve(p,"leaveDung","zh_CN"));
 }
 @Test public void resolvesPositionCursorsAndHarkenFallbacks()throws Exception{
  UpstreamTemplatePack p=pack();
  assertEquals(4,UpstreamTargetTemplateResolver.cursorTemplates(p).size());
  assertEquals("common/cursor_0.png",UpstreamTargetTemplateResolver.cursorTemplates(p).get(0));
  assertEquals(2,UpstreamTargetTemplateResolver.harkenFallbacks(p).size());
 }
 @Test public void rejectsUnknownAndTraversalKeys()throws Exception{
  UpstreamTemplatePack p=pack();
  assertNull(UpstreamTargetTemplateResolver.resolve(p,"../secret","zh_CN"));
  assertNull(UpstreamTargetTemplateResolver.resolve(p,"not-a-real-target","zh_CN"));
  assertNull(UpstreamTargetTemplateResolver.resolve(null,"chest","zh_CN"));
 }
 @Test public void resolvesEveryTemplateBackedTargetFromAll168QuestPoints()throws Exception{
  UpstreamTemplatePack p=pack();
  java.io.InputStream in=getClass().getClassLoader().getResourceAsStream("quest-target-info-test.json");assertNotNull(in);
  java.io.ByteArrayOutputStream out=new java.io.ByteArrayOutputStream();byte[] b=new byte[8192];int n;
  while((n=in.read(b))>0)out.write(b,0,n);in.close();
  JSONObject catalog=new JSONObject(new String(out.toByteArray(),java.nio.charset.StandardCharsets.UTF_8));
  int count=0;
  for(UpstreamTaskDefinition task:UpstreamTaskDefinition.parseCatalog(catalog)){
   for(UpstreamTaskDefinition.TargetPoint point:task.targets){
    UpstreamTargetInfo info=UpstreamTargetInfo.from(point);
    if(info.detector==UpstreamTargetInfo.Detector.POSITION_CURSOR){
     assertEquals(4,UpstreamTargetTemplateResolver.cursorTemplates(p).size());
    }else{
     assertNotNull("missing target template: "+info.target,
       UpstreamTargetTemplateResolver.resolve(p,info.target,"zh_CN"));
    }
    if(info.roiKind==UpstreamTargetInfo.RoiKind.FLOOR_TEMPLATE)
     assertNotNull("missing floor template: "+info.floorTemplate,
       UpstreamTargetTemplateResolver.resolve(p,info.floorTemplate,"zh_CN"));
    count++;
   }
  }
  assertEquals(168,count);
 }
}
