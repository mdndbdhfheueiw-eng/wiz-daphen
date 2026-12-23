package com.wvdpocket;

import java.util.Locale;

/**
 * Resolves the destination semantics of one imported upstream _EOT route row.
 * This is a planning aid only; no screen input or task execution is performed.
 */
public final class UpstreamRouteDestination {
    public enum Kind {
        OPEN_WORLD_MAP, ENTER_EDGE_OF_TOWN, WORLD_MAP_DESTINATION,
        DUNGEON_ENTRANCE, NAMED_TEMPLATE, UNKNOWN
    }
    public final String sourceLevel;
    public final String destination;
    public final Kind kind;
    public final boolean requiresTemplateEvidence;
    public final boolean requiresGotoDungeonConfirmation;

    private UpstreamRouteDestination(String level,String destination,Kind kind,
                                     boolean template,boolean gotoDungeon) {
        this.sourceLevel=level;
        this.destination=destination;
        this.kind=kind;
        this.requiresTemplateEvidence=template;
        this.requiresGotoDungeonConfirmation=gotoDungeon;
    }

    public static UpstreamRouteDestination resolve(UpstreamRouteSchema route) {
        if(route==null) throw new IllegalArgumentException("route is null");
        String level=route.level==null?"":route.level.trim();
        String dest=route.destination==null?"":route.destination.trim();
        String l=level.toLowerCase(Locale.ROOT);
        String d=dest.toLowerCase(Locale.ROOT);
        if(dest.isEmpty()) return value(level,dest,Kind.UNKNOWN,false,false);
        if("town".equals(l) && "world".equals(d))
            return value(level,dest,Kind.OPEN_WORLD_MAP,true,false);
        if("town".equals(l) && "eot".equals(d))
            return value(level,dest,Kind.ENTER_EDGE_OF_TOWN,true,false);
        if("worldmap".equals(l))
            return value(level,dest,Kind.WORLD_MAP_DESTINATION,true,false);
        if("l1".equals(l)||"l2".equals(l))
            return value(level,dest,Kind.DUNGEON_ENTRANCE,true,true);
        if(dest.contains("/") || dest.endsWith("_quit"))
            return value(level,dest,Kind.NAMED_TEMPLATE,true,false);
        return value(level,dest,Kind.UNKNOWN,false,false);
    }

    public boolean isSupportedCandidate(){return kind!=Kind.UNKNOWN;}
    /** A semantic destination is not permission to dispatch an input action. */
    public boolean mayDispatch(){return false;}

    private static UpstreamRouteDestination value(String l,String d,Kind k,boolean t,boolean g) {
        return new UpstreamRouteDestination(l,d,k,t,g);
    }
}
