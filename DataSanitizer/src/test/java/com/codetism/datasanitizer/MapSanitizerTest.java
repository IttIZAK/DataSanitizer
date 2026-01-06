package com.codetism.datasanitizer;

import com.codetism.datasanitizer.config.Rule;
import com.codetism.datasanitizer.config.SanitizerConfig;
import com.codetism.datasanitizer.map.MapSanitizer;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

public class MapSanitizerTest {

    @Test
    void shouldSanitizeMap_remove_fixedMarker_partialReveal_and_arrays() {
        Map<String, Object> input = new LinkedHashMap<>();
        input.put("email", "user@example.com");
        input.put("password", "secret123");
        input.put("phone", "0812345678");
        input.put("idCard", "1234567890123");

        List<Map<String, Object>> users = new ArrayList<>();
        users.add(new LinkedHashMap<>(Map.of("phone", "0999999999")));
        users.add(new LinkedHashMap<>(Map.of("phone", "0888888888")));
        input.put("users", users);

        SanitizerConfig config = SanitizerConfig.builder()
                .applyToArrays(true)
                .failOnUnknownType(false)
                .addRule(Rule.remove("password"))
                .addRule(Rule.fixedMarker("phone", "XXXXXXXXXX"))
                .addRule(Rule.partialReveal("idCard", 4, 0, 'X'))
                .addRule(Rule.fixedMarker("users.phone", "XXXXXXXXXX"))
                .build();

        MapSanitizer sanitizer = new MapSanitizer();
        Map<String, Object> out = sanitizer.sanitize(input, config);

        assertFalse(out.containsKey("password"));
        assertEquals("XXXXXXXXXX", out.get("phone"));
        assertEquals("1234XXXXXXXXX", out.get("idCard"));

        List<?> outUsers = (List<?>) out.get("users");
        assertEquals("XXXXXXXXXX", ((Map<?, ?>) outUsers.get(0)).get("phone"));
        assertEquals("XXXXXXXXXX", ((Map<?, ?>) outUsers.get(1)).get("phone"));

        assertTrue(input.containsKey("password"));
        assertEquals("0812345678", input.get("phone"));
    }
}
