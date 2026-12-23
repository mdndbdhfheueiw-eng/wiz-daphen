package com.wvdpocket;

import org.json.JSONArray;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Typed parser for the upstream _RTT (return-to-town) tuple:
 * [city template, optional swipe hint, optional fallback/key coordinate].
 * Legacy coordinates remain source-space metadata and are never dispatched directly.
 */
public final class UpstreamReturnTownFlow {
    public enum Status { VALID, MISSING_TEMPLATE, INVALID_SHAPE, INVALID_SWIPE, INVALID_COORDINATE }
    public final Status status;
    public final String cityTemplate;
    public final UpstreamRouteHintParser.Result swipeHint;
    public final List<Integer> fallbackCoordinate;
    public final int sourceFieldCount;

    private UpstreamReturnTownFlow(Status status, String city, UpstreamRouteHintParser.Result swipe,
                                   List<Integer> coordinate, int count) {
        this.status=status; this.cityTemplate=city; this.swipeHint=swipe;
        this.fallbackCoordinate=Collections.unmodifiableList(new ArrayList<>(coordinate));
        this.sourceFieldCount=count;
    }

    public static UpstreamReturnTownFlow parse(JSONArray raw) {
        if (raw == null || raw.length() == 0)
            return result(Status.MISSING_TEMPLATE, "", UpstreamRouteHintParser.parse(null), null, 0);
        if (raw.length() > 3)
            return result(Status.INVALID_SHAPE, "", UpstreamRouteHintParser.parse(null), null, raw.length());
        Object first=raw.opt(0);
        if (!(first instanceof String) || ((String)first).trim().isEmpty())
            return result(Status.MISSING_TEMPLATE, "", UpstreamRouteHintParser.parse(null), null, raw.length());
        String city=((String)first).trim();
        UpstreamRouteHintParser.Result swipe=UpstreamRouteHintParser.parse(null);
        if (raw.length() >= 2) {
            Object second=raw.opt(1);
            if (second != null && second != org.json.JSONObject.NULL) {
                swipe=UpstreamRouteHintParser.parse(second);
                if (swipe.kind != UpstreamRouteHintParser.Kind.SAFE_SWIPE_HINT)
                    return result(Status.INVALID_SWIPE, city, swipe, null, raw.length());
            }
        }
        List<Integer> coordinate=new ArrayList<>();
        if (raw.length() == 3) {
            Object third=raw.opt(2);
            if (!(third instanceof JSONArray) || ((JSONArray)third).length()!=2)
                return result(Status.INVALID_COORDINATE, city, swipe, null, raw.length());
            JSONArray xy=(JSONArray)third;
            for(int i=0;i<2;i++) {
                Object n=xy.opt(i);
                if (!(n instanceof Number)) return result(Status.INVALID_COORDINATE, city, swipe, null, raw.length());
                double d=((Number)n).doubleValue();
                if (d != Math.rint(d) || d < 0 || d > 2000)
                    return result(Status.INVALID_COORDINATE, city, swipe, null, raw.length());
                coordinate.add((int)d);
            }
        }
        return result(Status.VALID, city, swipe, coordinate, raw.length());
    }

    public boolean isValid() { return status == Status.VALID; }
    /** Requires a separately implemented and verified Android return-flow executor. */
    public boolean mayDispatch() { return false; }

    private static UpstreamReturnTownFlow result(Status s,String city,UpstreamRouteHintParser.Result swipe,
                                                   List<Integer> xy,int count) {
        return new UpstreamReturnTownFlow(s,city,swipe,xy==null?Collections.<Integer>emptyList():xy,count);
    }
}
