package com.wvdpocket;
import org.json.JSONArray;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Full, lossless typed view of one legacy _EOT row. No field is an executable action. */
public final class UpstreamRouteSchema {
 public enum FieldKind { COMMAND_HINT, TEMPLATE_REFERENCE, COORDINATE_SPEC, OTHER }
 public static final class Field {
  public final int sourceIndex;
  public final FieldKind kind;
  public final Object rawValue;
  Field(int i,FieldKind k,Object v){sourceIndex=i;kind=k;rawValue=v;}
 }
 public final String level,destination;
 public final JSONArray optionalFields;
 public final List<Field> fields;
 private UpstreamRouteSchema(String l,String d,JSONArray raw,List<Field> f){
  level=l;destination=d;optionalFields=raw;fields=Collections.unmodifiableList(new ArrayList<>(f));
 }
 public static UpstreamRouteSchema from(UpstreamTaskDefinition.RouteStep step){
  if(step==null)throw new IllegalArgumentException("route step is null");
  JSONArray raw=new JSONArray();List<Field> typed=new ArrayList<>();
  for(int i=0;i<step.arguments.length();i++){
   Object value=step.arguments.opt(i);raw.put(value);FieldKind kind;
   if(value instanceof String){
    UpstreamRouteHintParser.Kind parsed=UpstreamRouteHintParser.parse(value).kind;
    kind=(parsed==UpstreamRouteHintParser.Kind.SAFE_SWIPE_HINT||parsed==UpstreamRouteHintParser.Kind.INVALID_HINT)
      ?FieldKind.COMMAND_HINT:FieldKind.TEMPLATE_REFERENCE;
   }else if(value instanceof JSONArray)kind=FieldKind.COORDINATE_SPEC;
   else kind=FieldKind.OTHER;
   typed.add(new Field(i+2,kind,value));
  }
  return new UpstreamRouteSchema(step.level,step.action,raw,typed);
 }
 public List<String> templateReferences(){
  List<String> out=new ArrayList<>();
  for(Field f:fields)if(f.kind==FieldKind.TEMPLATE_REFERENCE&&f.rawValue instanceof String)out.add((String)f.rawValue);
  return Collections.unmodifiableList(out);
 }
 public List<JSONArray> coordinateSpecs(){
  List<JSONArray> out=new ArrayList<>();
  for(Field f:fields)if(f.kind==FieldKind.COORDINATE_SPEC&&f.rawValue instanceof JSONArray)out.add((JSONArray)f.rawValue);
  return Collections.unmodifiableList(out);
 }
 public UpstreamRouteHintParser.Result swipeHint(){
  for(Field f:fields)if(f.kind==FieldKind.COMMAND_HINT)return UpstreamRouteHintParser.parse(f.rawValue);
  return UpstreamRouteHintParser.parse(null);
 }
 public boolean isExecutable(){return false;}
}
