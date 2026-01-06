package com.codetism.datasanitizer.behavior;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.Map;

public final class RemoveBehavior implements SanitizeBehavior {
    @Override
    public JsonNode apply(JsonNode originalValue, Map<String, Object> params) {
        return null; // remove field
    }
}
