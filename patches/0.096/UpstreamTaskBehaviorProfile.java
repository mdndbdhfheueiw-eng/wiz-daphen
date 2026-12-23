package com.wvdpocket;

import org.json.JSONArray;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

/**
 * Lossless behavior inventory for one upstream quest.json entry.
 * This layer closes parser omissions; it deliberately does not dispatch actions.
 */
public final class UpstreamTaskBehaviorProfile {
    public static final String STATUS_METADATA_COMPLETE_NOT_EXECUTABLE = "METADATA_COMPLETE_NOT_EXECUTABLE";
    public final String id, type, name, englishName, category, englishCategory;
    public final String specialJunk, specialJunkCallback;
    public final Object floorCheck, returnToTown, specialDialogOptions, forceStopSymbol;
    public final JSONArray rawTargets, rawRoute;
    public final JSONObject rawDefinition;
    public final List<String> sourceFields;
    public final List<String> unclassifiedFields;

    private UpstreamTaskBehaviorProfile(String id, JSONObject raw) {
        this.id = id;
        this.rawDefinition = raw; // retained as the source object; callers must treat it as read-only
        this.type = raw.optString("_TYPE", "unknown");
        this.name = raw.optString("questName", id);
        this.englishName = raw.optString("questName_en_US", "");
        this.category = raw.optString("questCategory", "其他");
        this.englishCategory = raw.optString("questCategory_en_US", "");
        this.specialJunk = raw.optString("_SPECIALJUNK", "");
        this.specialJunkCallback = raw.optString("_SPECIALJUNK_CALLBACK", "");
        this.floorCheck = copyValue(raw.opt("_FloorCheck"));
        this.returnToTown = copyValue(raw.opt("_RTT"));
        this.specialDialogOptions = copyValue(raw.opt("_SPECIALDIALOGOPTION"));
        this.forceStopSymbol = copyValue(raw.opt("_SPECIALFORCESTOPINGSYMBOL"));
        this.rawTargets = copyArray(raw.optJSONArray("_TARGETINFOLIST"));
        this.rawRoute = copyArray(raw.optJSONArray("_EOT"));
        List<String> fields = new ArrayList<>();
        List<String> unknown = new ArrayList<>();
        Iterator<String> keys = raw.keys();
        while (keys.hasNext()) {
            String key = keys.next();
            fields.add(key);
            if (!isKnownField(key)) unknown.add(key);
        }
        Collections.sort(fields);
        Collections.sort(unknown);
        this.sourceFields = Collections.unmodifiableList(fields);
        this.unclassifiedFields = Collections.unmodifiableList(unknown);
    }

    public static UpstreamTaskBehaviorProfile parse(String id, JSONObject raw) throws ParseException {
        if (id == null || id.trim().isEmpty()) throw new ParseException("task id is empty");
        if (raw == null) throw new ParseException("task definition is null: " + id);
        String type = raw.optString("_TYPE", "");
        if (!"dungeon".equals(type) && !"quest".equals(type))
            throw new ParseException("unsupported task type: " + id + "/" + type);
        return new UpstreamTaskBehaviorProfile(id, raw);
    }

    public boolean hasFloorCheck() { return present(floorCheck); }
    public boolean hasReturnToTownFlow() { return present(returnToTown); }
    public boolean hasSpecialDialog() { return present(specialDialogOptions); }
    public boolean hasForceStopSymbol() { return present(forceStopSymbol); }
    public boolean hasSpecialJunkCallback() {
        return !specialJunk.trim().isEmpty() && !specialJunkCallback.trim().isEmpty();
    }
    public boolean hasTargets() { return rawTargets.length() > 0; }
    public boolean hasRoute() { return rawRoute.length() > 0; }
    public String status() { return STATUS_METADATA_COMPLETE_NOT_EXECUTABLE; }
    public boolean isExecutable() { return false; }

    private static boolean isKnownField(String key) {
        return "_TYPE".equals(key) || "questName".equals(key) || "questName_en_US".equals(key)
            || "questCategory".equals(key) || "questCategory_en_US".equals(key)
            || "_TARGETINFOLIST".equals(key) || "_EOT".equals(key) || "_RTT".equals(key)
            || "_FloorCheck".equals(key) || "_TIPS".equals(key)
            || "_SPECIALDIALOGOPTION".equals(key) || "_SPECIALDIALOGOPTION_CALLBACK".equals(key)
            || "_SPECIALFORCESTOPINGSYMBOL".equals(key) || "_SPECIALJUNK".equals(key)
            || "_SPECIALJUNK_CALLBACK".equals(key) || "questId".equals(key)
            || "type".equals(key) || "questName".equals(key) || "questCategory".equals(key);
    }
    private static boolean present(Object value) {
        return value != null && value != JSONObject.NULL
            && (!(value instanceof String) || !((String)value).trim().isEmpty())
            && (!(value instanceof JSONArray) || ((JSONArray)value).length() > 0);
    }
    private static Object copyValue(Object value) {
        // Android org.json constructors may throw checked JSONException; preserve source values
        // without lossy string round-trips. These values are treated as read-only metadata.
        return value;
    }
    private static JSONArray copyArray(JSONArray value) {
        return value == null ? new JSONArray() : value;
    }
    public static final class ParseException extends Exception {
        public ParseException(String message) { super(message); }
    }
}
