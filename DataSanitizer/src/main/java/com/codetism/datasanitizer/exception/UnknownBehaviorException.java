package com.codetism.datasanitizer.exception;

public final class UnknownBehaviorException extends RuntimeException {

    private final String behaviorType;

    public UnknownBehaviorException(String type) {
        super("Unknown sanitize behavior type: " + type);
        this.behaviorType = type;
    }

    public String getBehaviorType() {
        return behaviorType;
    }
}