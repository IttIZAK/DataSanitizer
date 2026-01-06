package com.codetism.datasanitizer.behavior;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public final class BehaviorRegistry {

    private final Map<String, SanitizeBehavior> behaviors = new HashMap<>();

    public static BehaviorRegistry defaultRegistry() {
        BehaviorRegistry r = new BehaviorRegistry();
        r.register("remove", new RemoveBehavior());
        r.register("fixedMarker", new FixedMarkerBehavior());
        r.register("partialReveal", new PartialRevealBehavior());
        return r;
    }

    public BehaviorRegistry register(String type, SanitizeBehavior behavior) {
        if (type == null || type.isBlank()) throw new IllegalArgumentException("type must not be blank");
        if (behavior == null) throw new IllegalArgumentException("behavior must not be null");
        behaviors.put(type, behavior);
        return this;
    }

    public Optional<SanitizeBehavior> find(String type) {
        return Optional.ofNullable(behaviors.get(type));
    }
}
