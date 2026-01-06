package com.codetism.datasanitizer.config;

import java.util.ArrayList;
import java.util.List;

public final class SanitizerConfig {
    private final List<Rule> rules;
    private final boolean failOnUnknownType;
    private final boolean applyToArrays;

    private SanitizerConfig(List<Rule> rules, boolean failOnUnknownType, boolean applyToArrays) {
        this.rules = List.copyOf(rules);
        this.failOnUnknownType = failOnUnknownType;
        this.applyToArrays = applyToArrays;
    }

    public static Builder builder() { return new Builder(); }

    public List<Rule> getRules() { return rules; }
    public boolean isFailOnUnknownType() { return failOnUnknownType; }
    public boolean isApplyToArrays() { return applyToArrays; }

    public static final class Builder {
        private final List<Rule> rules = new ArrayList<>();
        private boolean failOnUnknownType = false;
        private boolean applyToArrays = false;

        public Builder failOnUnknownType(boolean value) {
            this.failOnUnknownType = value;
            return this;
        }

        public Builder applyToArrays(boolean value) {
            this.applyToArrays = value;
            return this;
        }

        public Builder addRule(Rule rule) {
            if (rule != null) rules.add(rule);
            return this;
        }

        public SanitizerConfig build() {
            return new SanitizerConfig(rules, failOnUnknownType, applyToArrays);
        }
    }
}
