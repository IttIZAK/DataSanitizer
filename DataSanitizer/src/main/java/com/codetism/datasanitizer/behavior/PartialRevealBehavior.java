package com.codetism.datasanitizer.behavior;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.TextNode;

import java.util.Map;

public final class PartialRevealBehavior implements SanitizeBehavior {

    @Override
    public JsonNode apply(JsonNode originalValue, Map<String, Object> params) {
        if (originalValue == null || originalValue.isNull()) return originalValue;
        String value = originalValue.asText();

        int prefix = toInt(params, "prefix", 0);
        int suffix = toInt(params, "suffix", 0);
        char maskChar = toChar(params, "maskChar", 'X');

        if (prefix < 0 || suffix < 0) return new TextNode(value);

        int len = value.length();
        prefix = Math.min(prefix, len);
        suffix = Math.min(suffix, len - prefix);

        int maskLen = len - prefix - suffix;
        if (maskLen <= 0) return new TextNode(value);

        String masked = String.valueOf(maskChar).repeat(maskLen);
        String result = value.substring(0, prefix) + masked + value.substring(len - suffix);

        return new TextNode(result);
    }

    private static int toInt(Map<String, Object> params, String key, int def) {
        if (params == null) return def;
        Object v = params.get(key);
        if (v == null) return def;
        if (v instanceof Number n) return n.intValue();
        try { return Integer.parseInt(v.toString()); } catch (Exception e) { return def; }
    }

    private static char toChar(Map<String, Object> params, String key, char def) {
        if (params == null) return def;
        Object v = params.get(key);
        if (v == null) return def;
        String s = v.toString();
        return s.isEmpty() ? def : s.charAt(0);
    }
}
