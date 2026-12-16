package com.wvdpocket;

import org.json.JSONArray;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Translates the upstream WVD quest.json shape into typed Android task metadata.
 * This is a parser only: parsed route steps are NOT executable game commands.
 */
public final class UpstreamTaskDefinition {
    public static final String STATUS_PARSED_NOT_EXECUTABLE = "PARSED_NOT_EXECUTABLE";

    public static final class TargetPoint {
        public final String target;
        public final Object swipeSpec;
        public final Object roiSpec;
        TargetPoint(String target, Object swipeSpec, Object roiSpec) {
            this.target = target; this.swipeSpec = swipeSpec; this.roiSpec = roiSpec;
        }
    }

    public static final class RouteStep {
        public final String level;
        public final String action;
        public final JSONArray arguments;
        RouteStep(String level, String action, JSONArray arguments) {
            this.level = level; this.action = action; this.arguments = arguments;
        }
        /** Legacy command text is classified as inert metadata, never executed here. */
        public UpstreamRouteHintParser.Result getLegacyHint() {
            return UpstreamRouteHintParser.parse(arguments.length() > 0 ? arguments.opt(0) : null);
        }
    }

    public final String id, type, name, englishName, category, englishCategory;
    public final String tips, specialJunk, specialJunkCallback;
    public final Object floorCheck;
    public final List<TargetPoint> targets;
    public final List<RouteStep> route;
    public final String status = STATUS_PARSED_NOT_EXECUTABLE;

    private UpstreamTaskDefinition(String id, JSONObject item, List<TargetPoint> targets,
                                   List<RouteStep> route) {
        this.id = id;
        this.type = item.optString("_TYPE", "unknown");
        this.name = item.optString("questName", id);
        this.englishName = item.optString("questName_en_US", "");
        this.category = item.optString("questCategory", "其他");
        this.englishCategory = item.optString("questCategory_en_US", "");
        this.tips = item.optString("_TIPS", "");
        this.specialJunk = item.optString("_SPECIALJUNK", "");
        this.specialJunkCallback = item.optString("_SPECIALJUNK_CALLBACK", "");
        this.floorCheck = item.opt("_FloorCheck");
        this.targets = Collections.unmodifiableList(new ArrayList<>(targets));
        this.route = Collections.unmodifiableList(new ArrayList<>(route));
    }

    public static List<UpstreamTaskDefinition> parseCatalog(JSONObject catalog) throws ParseException {
        if (catalog == null) throw new ParseException("Task catalogue is null");
        List<UpstreamTaskDefinition> parsed = new ArrayList<>();
        java.util.Iterator<String> keys = catalog.keys();
        while (keys.hasNext()) {
            String id = keys.next();
            JSONObject item = catalog.optJSONObject(id);
            if (item == null) throw new ParseException("Task entry is not an object: " + id);
            parsed.add(parseTask(id, item));
        }
        return Collections.unmodifiableList(parsed);
    }

    public static UpstreamTaskDefinition parseTask(String id, JSONObject item) throws ParseException {
        if (id == null || id.trim().isEmpty()) throw new ParseException("Task ID is empty");
        if (item == null) throw new ParseException("Task definition is null: " + id);
        String type = item.optString("_TYPE", "");
        if (!("dungeon".equals(type) || "quest".equals(type)))
            throw new ParseException("Unsupported task type for " + id + ": " + type);

        List<TargetPoint> targets = new ArrayList<>();
        JSONArray rawTargets = item.optJSONArray("_TARGETINFOLIST");
        if (rawTargets != null) {
            for (int i = 0; i < rawTargets.length(); i++) {
                JSONArray row = rawTargets.optJSONArray(i);
                if (row == null || row.length() < 1)
                    throw new ParseException("Malformed target point " + id + "#" + i);
                String target = row.optString(0, "").trim();
                if (target.isEmpty()) throw new ParseException("Empty target point " + id + "#" + i);
                Object swipe = row.length() > 1 ? row.opt(1) : null;
                Object roi = row.length() > 2 ? row.opt(2) : null;
                targets.add(new TargetPoint(target, swipe, roi));
            }
        }

        List<RouteStep> route = new ArrayList<>();
        JSONArray rawRoute = item.optJSONArray("_EOT");
        if (rawRoute != null) {
            for (int i = 0; i < rawRoute.length(); i++) {
                JSONArray row = rawRoute.optJSONArray(i);
                if (row == null || row.length() < 2)
                    throw new ParseException("Malformed route step " + id + "#" + i);
                String level = row.optString(0, "").trim();
                String action = row.optString(1, "").trim();
                if (level.isEmpty() || action.isEmpty())
                    throw new ParseException("Empty route level/action " + id + "#" + i);
                JSONArray args = new JSONArray();
                for (int n = 2; n < row.length(); n++) args.put(row.opt(n));
                route.add(new RouteStep(level, action, args));
            }
        }
        return new UpstreamTaskDefinition(id, item, targets, route);
    }

    public boolean hasSpecialJunkCallback() {
        return !specialJunk.isEmpty() && !specialJunkCallback.isEmpty();
    }

    /** No source task is executable until its vision assets, route opcodes and action executor are verified. */
    public boolean isExecutable() { return false; }

    public static final class ParseException extends Exception {
        public ParseException(String message) { super(message); }
    }
}
