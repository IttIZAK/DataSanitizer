package com.codetism.datasanitizer.behavior;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.Map;

public interface SanitizeBehavior {

    JsonNode apply(JsonNode originalValue, Map<String, Object> params);
}
