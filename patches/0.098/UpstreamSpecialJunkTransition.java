package com.wvdpocket;

import org.json.JSONObject;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Validates upstream special-junk task handoffs.
 * A handoff is metadata only until inventory OCR is trustworthy and a task switcher is verified.
 */
public final class UpstreamSpecialJunkTransition {
    public static final String STATUS_CONFIGURED_NOT_ARMED = "CONFIGURED_NOT_ARMED";

    public static final class Handoff {
        public final String sourceTaskId;
        public final String itemToken;
        public final String callbackTaskId;
        public final boolean callbackTaskExists;
        public final boolean valid;

        private Handoff(String source, String item, String callback, boolean exists, boolean valid) {
            this.sourceTaskId = source;
            this.itemToken = item;
            this.callbackTaskId = callback;
            this.callbackTaskExists = exists;
            this.valid = valid;
        }
    }

    private UpstreamSpecialJunkTransition() {}

    public static List<Handoff> inspectCatalog(JSONObject catalog) {
        if (catalog == null) throw new IllegalArgumentException("catalog is null");
        List<Handoff> result = new ArrayList<>();
        java.util.Iterator<String> keys = catalog.keys();
        while (keys.hasNext()) {
            String sourceId = keys.next();
            JSONObject task = catalog.optJSONObject(sourceId);
            if (task == null) continue;
            String item = task.optString("_SPECIALJUNK", "").trim();
            String callback = task.optString("_SPECIALJUNK_CALLBACK", "").trim();
            if (item.isEmpty() && callback.isEmpty()) continue;
            boolean exists = !callback.isEmpty() && catalog.optJSONObject(callback) != null;
            boolean valid = !item.isEmpty() && exists && !sourceId.equals(callback);
            result.add(new Handoff(sourceId, item, callback, exists, valid));
        }
        return Collections.unmodifiableList(result);
    }

    public static String status() { return STATUS_CONFIGURED_NOT_ARMED; }

    /** Never switch tasks based on metadata alone; OCR and a confirmed inventory change are required. */
    public static boolean maySwitch(Handoff handoff, boolean inventoryOcrConfirmed) {
        return false;
    }
}
