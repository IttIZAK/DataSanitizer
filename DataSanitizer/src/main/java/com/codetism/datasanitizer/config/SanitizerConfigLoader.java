package com.codetism.datasanitizer.config;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

public final class SanitizerConfigLoader {

    private final ObjectMapper mapper;

    public SanitizerConfigLoader(ObjectMapper mapper) {
        this.mapper = mapper == null ? new ObjectMapper() : mapper;
    }

    public SanitizerConfig fromJsonString(String json) throws IOException {
        ConfigJson cfg = mapper.readValue(json, ConfigJson.class);
        return toConfig(cfg);
    }

    public SanitizerConfig fromFile(Path path) throws IOException {
        String json = Files.readString(path);
        return fromJsonString(json);
    }

    private static SanitizerConfig toConfig(ConfigJson cfg) {
        SanitizerConfig.Builder b = SanitizerConfig.builder()
                .failOnUnknownType(cfg.failOnUnknownType)
                .applyToArrays(cfg.applyToArrays);

        if (cfg.rules != null) {
            for (RuleJson r : cfg.rules) {
                b.addRule(new Rule(r.selector, r.type, r.params, r.applyToArrays));
            }
        }
        return b.build();
    }

    static final class ConfigJson {
        public boolean failOnUnknownType = false;
        public boolean applyToArrays = false;
        public List<RuleJson> rules;
    }

    static final class RuleJson {
        public String selector;
        public String type;
        public Map<String, Object> params;
        public Boolean applyToArrays;
    }
}
