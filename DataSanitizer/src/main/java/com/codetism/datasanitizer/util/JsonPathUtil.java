package com.codetism.datasanitizer.util;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.util.function.Function;

public final class JsonPathUtil {

    private JsonPathUtil() {}

    /**
     * Applies a transformation function to nodes matching the dot-notation selector.
     *
     * @param root the root ObjectNode to traverse
     * @param dotPath dot-separated path (e.g., "user.profile.email")
     * @param applyToArrays whether to apply transformation to array elements
     * @param transform function to transform matching nodes
     */
    public static void applyToSelector(ObjectNode root,
                                       String dotPath,
                                       boolean applyToArrays,
                                       Function<JsonNode, JsonNode> transform) {
        if (root == null || dotPath == null || dotPath.isBlank() || transform == null) {
            return;
        }
        String[] parts = dotPath.split("\\.", -1);

        for (String part : parts) {
            if (part.isEmpty()) {
                throw new IllegalArgumentException("Invalid selector: empty path segment in '" + dotPath + "'");
            }
        }

        applyRecursive(root, parts, 0, applyToArrays, transform);
    }

    private static void applyRecursive(JsonNode current,
                                       String[] parts,
                                       int idx,
                                       boolean applyToArrays,
                                       Function<JsonNode, JsonNode> transform) {

        if (current == null || idx >= parts.length) {
            return;
        }

        String key = parts[idx];
        boolean isLast = (idx == parts.length - 1);

        if (current instanceof ObjectNode obj) {
            if (!obj.has(key)) {
                return;
            }

            JsonNode next = obj.get(key);

            if (isLast) {
                handleLastSegment(obj, key, next, applyToArrays, transform);
            } else {
                handleIntermediateSegment(next, parts, idx, applyToArrays, transform);
            }
        } else if (current instanceof ArrayNode arr && applyToArrays) {
            // Traverse array elements
            for (JsonNode elem : arr) {
                applyRecursive(elem, parts, idx, true, transform);
            }
        }
    }

    private static void handleLastSegment(ObjectNode obj,
                                          String key,
                                          JsonNode next,
                                          boolean applyToArrays,
                                          Function<JsonNode, JsonNode> transform) {
        if (next instanceof ArrayNode arr && applyToArrays) {
            for (int i = arr.size() - 1; i >= 0; i--) {
                JsonNode elem = arr.get(i);
                JsonNode result = transform.apply(elem);
                if (result == null) {
                    arr.remove(i);
                } else if (result != elem) {
                    arr.set(i, result);
                }
            }
        } else {
            // Apply to single value
            JsonNode result = transform.apply(next);
            if (result == null) {
                obj.remove(key);
            } else if (result != next) {
                obj.set(key, result);
            }
        }
    }

    private static void handleIntermediateSegment(JsonNode next,
                                                  String[] parts,
                                                  int idx,
                                                  boolean applyToArrays,
                                                  Function<JsonNode, JsonNode> transform) {
        if (next instanceof ArrayNode arr) {
            if (!applyToArrays) {
                return;
            }
            for (JsonNode elem : arr) {
                applyRecursive(elem, parts, idx + 1, true, transform);
            }
        } else {
            applyRecursive(next, parts, idx + 1, applyToArrays, transform);
        }
    }
}