package com.wvdpocket;

import java.util.Locale;

/** Conservative classification of legacy _EOT destinations. Never dispatches input. */
public final class UpstreamRouteDestination {
    public enum Kind {
        OPEN_WORLD_MAP, ENTER_EDGE_OF_TOWN, WORLD_MAP_DESTINATION,
        LEVEL_DESTINATION, NAMED_TEMPLATE, UNKNOWN
    }
    public final String sourceLevel;
    public final String destination;
    public final Kind kind;
    public final boolean requiresTemplateEvidence;
    private UpstreamRouteDestination(String level,String destination,Kind kind,boolean evidence) {
        this.sourceLevel=level; this.destination=destination; this.kind=kind;
        this.requiresTemplateEvidence=evidence;
    }
    public static UpstreamRouteDestination resolve(UpstreamRouteSchema route) {
        if(route==null) throw new IllegalArgumentException("route is null");
        String level=route.level==null?"":route.level.trim();
        String dest=route.destination==null?"":route.destination.trim();
        String l=level.toLowerCase(Locale.ROOT), d=dest.toLowerCase(Locale.ROOT);
        if(d.isEmpty()) return value(level,dest,Kind.UNKNOWN,false);
        if("town".equals(l) && "world".equals(d)) return value(level,dest,Kind.OPEN_WORLD_MAP,true);
        if("town".equals(l) && "eot".equals(d)) return value(level,dest,Kind.ENTER_EDGE_OF_TOWN,true);
        if("worldmap".equals(l)) return value(level,dest,Kind.WORLD_MAP_DESTINATION,true);
        // L1/L2 rows include both dungeon entry identifiers and intra-dungeon floor destinations.
        // Do not label every such row as a dungeon entrance or require GotoDung for all of them.
        if("l1".equals(l)||"l2".equals(l)) return value(level,dest,Kind.LEVEL_DESTINATION,true);
        if(dest.contains("/") || d.endsWith("_quit") || d.contains("entrance"))
            return value(level,dest,Kind.NAMED_TEMPLATE,true);
        return value(level,dest,Kind.UNKNOWN,false);
    }
    private static UpstreamRouteDestination value(String l,String d,Kind k,boolean evidence) {
        return new UpstreamRouteDestination(l,d,k,evidence);
    }
    public boolean isSupportedCandidate(){return kind!=Kind.UNKNOWN;}
    public boolean mayDispatch(){return false;}
}
