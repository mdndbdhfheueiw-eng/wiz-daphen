package com.wvdpocket;

import org.json.JSONArray;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Parses upstream _FloorCheck as one template name or an ordered list of alternatives.
 * Template matching and any screen action are owned by later verified-evidence layers.
 */
public final class UpstreamFloorCheck {
    public enum Status { VALID, MISSING, INVALID_TYPE, EMPTY_ALTERNATIVE }
    public final Status status;
    public final List<String> templateAlternatives;

    private UpstreamFloorCheck(Status status,List<String> templates){
        this.status=status;
        this.templateAlternatives=Collections.unmodifiableList(new ArrayList<>(templates));
    }

    public static UpstreamFloorCheck parse(Object raw){
        if(raw==null || raw==org.json.JSONObject.NULL)
            return new UpstreamFloorCheck(Status.MISSING,Collections.<String>emptyList());
        List<String> values=new ArrayList<>();
        if(raw instanceof String){
            String value=((String)raw).trim();
            if(value.isEmpty()) return new UpstreamFloorCheck(Status.EMPTY_ALTERNATIVE,values);
            values.add(value);
        }else if(raw instanceof JSONArray){
            JSONArray array=(JSONArray)raw;
            if(array.length()==0) return new UpstreamFloorCheck(Status.EMPTY_ALTERNATIVE,values);
            for(int i=0;i<array.length();i++){
                Object item=array.opt(i);
                if(!(item instanceof String) || ((String)item).trim().isEmpty())
                    return new UpstreamFloorCheck(Status.EMPTY_ALTERNATIVE,Collections.<String>emptyList());
                values.add(((String)item).trim());
            }
        }else{
            return new UpstreamFloorCheck(Status.INVALID_TYPE,values);
        }
        return new UpstreamFloorCheck(Status.VALID,values);
    }

    public boolean isValid(){return status==Status.VALID;}
    public boolean acceptsObservedTemplate(String matchedTemplate){
        if(!isValid() || matchedTemplate==null) return false;
        for(String candidate:templateAlternatives) if(candidate.equals(matchedTemplate)) return true;
        return false;
    }
    /** A match is evidence only; it must never dispatch an input action. */
    public boolean mayDispatch(){return false;}
}
