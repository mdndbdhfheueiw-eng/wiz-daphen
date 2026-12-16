package com.wvdpocket;
import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;
import static org.junit.Assert.*;
public class UpstreamRouteSchemaTest {
 @Test public void classifiesIwoRouteRowWithoutTreatingTemplateAsCommand()throws Exception{
  JSONObject item=new JSONObject().put("_TYPE","dungeon").put("_EOT",new JSONArray()
   .put(new JSONArray().put("worldmap").put("IWO/IWO").put("input swipe 800 1011 350 1017").put(new JSONArray().put(500).put(1100)))
   .put(new JSONArray().put("L1").put("IWO/IWOB1F").put("IWO/IWO"))
   .put(new JSONArray().put("L2").put("IWO/IWOB1F").put("IWO/IWO")));
  UpstreamTaskDefinition task=UpstreamTaskDefinition.parseTask("IWO",item);
  UpstreamRouteSchema first=UpstreamRouteSchema.from(task.route.get(0));
  assertEquals("worldmap",first.level);assertEquals("IWO/IWO",first.destination);
  assertEquals(UpstreamRouteSchema.FieldKind.COMMAND_HINT,first.fields.get(0).kind);
  assertEquals(UpstreamRouteSchema.FieldKind.COORDINATE_SPEC,first.fields.get(1).kind);
  assertEquals(1,first.coordinateSpecs().size());
  assertEquals(UpstreamRouteHintParser.Kind.SAFE_SWIPE_HINT,first.swipeHint().kind);
  UpstreamRouteSchema second=UpstreamRouteSchema.from(task.route.get(1));
  assertEquals(UpstreamRouteSchema.FieldKind.TEMPLATE_REFERENCE,second.fields.get(0).kind);
  assertEquals("IWO/IWO",second.templateReferences().get(0));
  assertEquals(UpstreamRouteHintParser.Kind.NO_HINT,second.swipeHint().kind);
  assertFalse(first.isExecutable());
 }
 @Test public void preservesUnknownOptionalValuesAndTheirPositions()throws Exception{
  JSONObject item=new JSONObject().put("_TYPE","quest").put("_EOT",new JSONArray()
   .put(new JSONArray().put("L2").put("zone").put("template/key").put(new JSONArray().put(1).put(2)).put(7)));
  UpstreamRouteSchema route=UpstreamRouteSchema.from(UpstreamTaskDefinition.parseTask("r",item).route.get(0));
  assertEquals(3,route.fields.size());assertEquals(2,route.fields.get(0).sourceIndex);
  assertEquals(UpstreamRouteSchema.FieldKind.TEMPLATE_REFERENCE,route.fields.get(0).kind);
  assertEquals(UpstreamRouteSchema.FieldKind.COORDINATE_SPEC,route.fields.get(1).kind);
  assertEquals(UpstreamRouteSchema.FieldKind.OTHER,route.fields.get(2).kind);
  assertEquals(7,route.optionalFields.optInt(2));
 }
 @Test public void allImportedRoutesAreClassifiedAndRemainNonExecutable()throws Exception{
  java.io.InputStream in=getClass().getClassLoader().getResourceAsStream("quest.json");assertNotNull(in);
  java.io.ByteArrayOutputStream out=new java.io.ByteArrayOutputStream();byte[] b=new byte[8192];int n;
  while((n=in.read(b))>0)out.write(b,0,n);in.close();
  JSONObject catalog=new JSONObject(new String(out.toByteArray(),java.nio.charset.StandardCharsets.UTF_8));
  int count=0,templates=0,coords=0,swipes=0;
  for(UpstreamTaskDefinition task:UpstreamTaskDefinition.parseCatalog(catalog))for(UpstreamTaskDefinition.RouteStep step:task.route){
   UpstreamRouteSchema typed=UpstreamRouteSchema.from(step);count+=1;
   templates+=typed.templateReferences().size();coords+=typed.coordinateSpecs().size();
   if(typed.swipeHint().kind==UpstreamRouteHintParser.Kind.SAFE_SWIPE_HINT)swipes++;
   assertEquals(step.arguments.length(),typed.fields.size());assertFalse(typed.isExecutable());
  }
  assertEquals(150,count);assertTrue(templates>0);assertTrue(coords>0);assertTrue(swipes>0);
 }
}
