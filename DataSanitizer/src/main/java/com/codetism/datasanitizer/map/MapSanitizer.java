package com.codetism.datasanitizer.map;

import com.codetism.datasanitizer.behavior.BehaviorRegistry;
import com.codetism.datasanitizer.config.SanitizerConfig;
import com.codetism.datasanitizer.engine.JsonSanitizer;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.LinkedHashMap;
import java.util.Map;

public final class MapSanitizer {

    private final ObjectMapper mapper;
    private final JsonSanitizer jsonSanitizer;

    public MapSanitizer() {
        this(new ObjectMapper(), new JsonSanitizer(BehaviorRegistry.defaultRegistry()));
    }

    public MapSanitizer(ObjectMapper mapper) {
        this(mapper, new JsonSanitizer(BehaviorRegistry.defaultRegistry()));
    }

    public MapSanitizer(ObjectMapper mapper, JsonSanitizer jsonSanitizer) {
        if (mapper == null) throw new IllegalArgumentException("mapper must not be null");
        if (jsonSanitizer == null) throw new IllegalArgumentException("jsonSanitizer must not be null");
        this.mapper = mapper;
        this.jsonSanitizer = jsonSanitizer;
    }

    public Map<String, Object> sanitize(Map<String, Object> input, SanitizerConfig config) {
        if (input == null) return null;

        JsonNode node = mapper.valueToTree(input);

        JsonNode sanitized = jsonSanitizer.sanitize(node, config);

        Map<String, Object> out = mapper.convertValue(
                sanitized,
                new TypeReference<LinkedHashMap<String, Object>>() {}
        );

        return out;
    }
}
