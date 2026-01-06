package com.codetism.datasanitizer;

import com.codetism.datasanitizer.behavior.BehaviorRegistry;
import com.codetism.datasanitizer.config.SanitizerConfigLoader;
import com.codetism.datasanitizer.config.Rule;
import com.codetism.datasanitizer.config.SanitizerConfig;
import com.codetism.datasanitizer.engine.JsonSanitizer;
import com.codetism.datasanitizer.exception.UnknownBehaviorException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class MainJsonSanitizerTest {

    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    void example_shouldWork() throws Exception {
        JsonNode input = mapper.readTree("""
        {
          "email": "user@example.com",
          "password": "secret123",
          "phone": "0812345678",
          "idCard": "1234567890123"
        }
        """);

        BehaviorRegistry registry = BehaviorRegistry.defaultRegistry();

        SanitizerConfig config = SanitizerConfig.builder()
                .failOnUnknownType(false)
                .addRule(Rule.remove("password"))
                .addRule(Rule.fixedMarker("phone", "XXXXXXXXXX"))
                .addRule(Rule.partialReveal("idCard", 4, 0, 'X'))
                .build();

        JsonSanitizer sanitizer = new JsonSanitizer(registry);
        JsonNode output = sanitizer.sanitize(input, config);

        assertNull(output.get("password"));
        assertEquals("XXXXXXXXXX", output.get("phone").asText());
        assertEquals("1234XXXXXXXXX", output.get("idCard").asText());
        assertEquals("user@example.com", output.get("email").asText());
    }

    @Test
    void nestedField_shouldWork() throws Exception {
        JsonNode input = mapper.readTree("""
        { "user": { "contact": { "phone": "0999999999" } } }
        """);

        SanitizerConfig config = SanitizerConfig.builder()
                .addRule(Rule.fixedMarker("user.contact.phone", "XXXXXXXXXX"))
                .build();

        JsonNode output = new JsonSanitizer(BehaviorRegistry.defaultRegistry()).sanitize(input, config);
        assertEquals("XXXXXXXXXX", output.at("/user/contact/phone").asText());
    }

    @Test
    void unknownType_failFalse_shouldNoOp() throws Exception {
        JsonNode input = mapper.readTree("{ \"a\": \"b\" }");

        SanitizerConfig config = SanitizerConfig.builder()
                .failOnUnknownType(false)
                .addRule(new Rule("a", "unknownType", java.util.Map.of()))
                .build();

        JsonNode output = new JsonSanitizer(BehaviorRegistry.defaultRegistry()).sanitize(input, config);
        assertEquals("b", output.get("a").asText());
    }

    @Test
    void unknownType_failTrue_shouldThrow() throws Exception {
        JsonNode input = mapper.readTree("{ \"a\": \"b\" }");

        SanitizerConfig config = SanitizerConfig.builder()
                .failOnUnknownType(true)
                .addRule(new Rule("a", "unknownType", java.util.Map.of()))
                .build();

        assertThrows(UnknownBehaviorException.class,
                () -> new JsonSanitizer(BehaviorRegistry.defaultRegistry()).sanitize(input, config));
    }

    @Test
    void extensibility_registerNewBehavior_shouldWork() throws Exception {
        JsonNode input = mapper.readTree("{ \"id\": \"ABCDE12345\" }");

        BehaviorRegistry registry = BehaviorRegistry.defaultRegistry()
                .register("keepLast4", (value, params) -> {
                    String s = value.asText();
                    if (s.length() <= 4) return value;
                    return mapper.getNodeFactory().textNode("XXXX" + s.substring(s.length() - 4));
                });

        SanitizerConfig config = SanitizerConfig.builder()
                .addRule(new Rule("id", "keepLast4", java.util.Map.of()))
                .build();

        JsonNode output = new JsonSanitizer(registry).sanitize(input, config);
        assertEquals("XXXX2345", output.get("id").asText());
    }

    @Test
    void applyToArrays_shouldWork_withSelectorThroughArray() throws Exception {
        JsonNode input = mapper.readTree("""
    {
      "users": [
        { "phone": "0812345678" },
        { "phone": "0899999999" }
      ]
    }
    """);

        String configJson = """
    {
      "failOnUnknownType": false,
      "applyToArrays": true,
      "rules": [
        { "selector": "users.phone", "type": "fixedMarker", "params": { "marker": "XXXXXXXXXX" } }
      ]
    }
    """;

        SanitizerConfig config = new SanitizerConfigLoader(mapper)
                .fromJsonString(configJson);

        JsonNode output = new JsonSanitizer(BehaviorRegistry.defaultRegistry()).sanitize(input, config);

        assertEquals("XXXXXXXXXX", output.at("/users/0/phone").asText());
        assertEquals("XXXXXXXXXX", output.at("/users/1/phone").asText());
    }
    @Test
    void applyToArrays_shouldWork_whenTargetIsArray() throws Exception {
        JsonNode input = mapper.readTree("""
    { "phones": ["0812345678", "0899999999"] }
    """);

        String configJson = """
    {
      "applyToArrays": true,
      "rules": [
        { "selector": "phones", "type": "fixedMarker", "params": { "marker": "XXXXXXXXXX" } }
      ]
    }
    """;

        SanitizerConfig config = new SanitizerConfigLoader(mapper)
                .fromJsonString(configJson);

        JsonNode output = new JsonSanitizer(BehaviorRegistry.defaultRegistry()).sanitize(input, config);

        assertEquals("XXXXXXXXXX", output.at("/phones/0").asText());
        assertEquals("XXXXXXXXXX", output.at("/phones/1").asText());
    }
    @Test
    void partialReveal_shouldWork_whenTargetIsArray() throws Exception {
        JsonNode input = mapper.readTree("""
    { "idCards": ["1234567890123", "9999999999999"] }
    """);

        String configJson = """
    {
      "applyToArrays": true,
      "rules": [
        { "selector": "idCards", "type": "partialReveal", "params": { "prefix": 4, "suffix": 0, "maskChar": "X" } }
      ]
    }
    """;

        SanitizerConfig config = new SanitizerConfigLoader(mapper)
                .fromJsonString(configJson);

        JsonNode output = new JsonSanitizer(BehaviorRegistry.defaultRegistry()).sanitize(input, config);

        assertEquals("1234XXXXXXXXX", output.at("/idCards/0").asText());
        assertEquals("9999XXXXXXXXX", output.at("/idCards/1").asText());
    }
    @Test
    void remove_shouldWork_whenTargetIsArrayElements() throws Exception {
        JsonNode input = mapper.readTree("""
    { "secrets": ["a", "b", "c"] }
    """);

        String configJson = """
    {
      "applyToArrays": true,
      "rules": [
        { "selector": "secrets", "type": "remove" }
      ]
    }
    """;

        SanitizerConfig config = new SanitizerConfigLoader(mapper)
                .fromJsonString(configJson);

        JsonNode output = new JsonSanitizer(BehaviorRegistry.defaultRegistry()).sanitize(input, config);

        assertEquals(0, output.at("/secrets").size());
    }


}
