package com.codetism.datasanitizer.config;

import java.util.Map;

public final class Rule {
    private final String selector;
    private final String type;
    private final Map<String, Object> params;
    private final Boolean applyToArrays; // null = use global

    public Rule(String selector, String type, Map<String, Object> params) {
        this(selector, type, params, null);
    }

    public Rule(String selector, String type, Map<String, Object> params, Boolean applyToArrays) {
        if (selector == null || selector.isBlank()) throw new IllegalArgumentException("selector must not be blank");
        if (type == null || type.isBlank()) throw new IllegalArgumentException("type must not be blank");
        this.selector = selector;
        this.type = type;
        this.params = params == null ? Map.of() : Map.copyOf(params);
        this.applyToArrays = applyToArrays; // can be null
    }

    public static Rule remove(String selector) {
        return new Rule(selector, "remove", Map.of(), null);
    }

    public static Rule fixedMarker(String selector, String marker) {
        return new Rule(selector, "fixedMarker", Map.of("marker", marker), null);
    }

    public static Rule partialReveal(String selector, int prefix, int suffix, char maskChar) {
        return new Rule(selector, "partialReveal", Map.of(
                "prefix", prefix,
                "suffix", suffix,
                "maskChar", String.valueOf(maskChar)
        ), null);
    }

    public String getSelector() { return selector; }
    public String getType() { return type; }
    public Map<String, Object> getParams() { return params; }
    public Boolean getApplyToArrays() { return applyToArrays; }
}
