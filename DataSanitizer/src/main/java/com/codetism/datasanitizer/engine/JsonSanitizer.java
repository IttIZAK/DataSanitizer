package com.codetism.datasanitizer.engine;

import com.codetism.datasanitizer.behavior.BehaviorRegistry;
import com.codetism.datasanitizer.behavior.SanitizeBehavior;
import com.codetism.datasanitizer.config.Rule;
import com.codetism.datasanitizer.config.SanitizerConfig;
import com.codetism.datasanitizer.exception.UnknownBehaviorException;
import com.codetism.datasanitizer.util.JsonPathUtil;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

public final class JsonSanitizer {

    private final BehaviorRegistry registry;

    public JsonSanitizer(BehaviorRegistry registry) {
        if (registry == null) throw new IllegalArgumentException("registry must not be null");
        this.registry = registry;
    }

    public JsonNode sanitize(JsonNode input, SanitizerConfig config) {
        if (input == null || config == null) return input;
        if (!(input instanceof ObjectNode)) return input;

        ObjectNode root = ((ObjectNode) input).deepCopy();

        for (Rule rule : config.getRules()) {
            boolean applyToArrays = rule.getApplyToArrays() != null
                    ? rule.getApplyToArrays()
                    : config.isApplyToArrays();

            JsonPathUtil.applyToSelector(root, rule.getSelector(), applyToArrays, current -> {
                SanitizeBehavior behavior = registry.find(rule.getType()).orElse(null);
                if (behavior == null) {
                    if (config.isFailOnUnknownType()) throw new UnknownBehaviorException(rule.getType());
                    return current;
                }
                return behavior.apply(current, rule.getParams());
            });
        }
        return root;
    }
}
