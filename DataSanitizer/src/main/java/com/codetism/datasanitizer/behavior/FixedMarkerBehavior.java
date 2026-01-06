package com.codetism.datasanitizer.behavior;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.TextNode;

import java.util.Map;

public final class FixedMarkerBehavior implements SanitizeBehavior {
    @Override
    public JsonNode apply(JsonNode originalValue, Map<String, Object> params) {
        Object markerObj = params == null ? null : params.get("marker");
        String marker = markerObj == null ? "" : markerObj.toString();
        return new TextNode(marker);
    }
}
