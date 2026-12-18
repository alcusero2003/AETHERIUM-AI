package io.aetherium.ai.api;

import org.junit.jupiter.api.Test;
import java.util.Map;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

class AiRequestTest {
    @Test
    void acceptsBoundedContextAndCopiesCollections() {
        var input = new java.util.HashMap<String, String>();
        input.put("mode", "read-only");
        AiRequest request = new AiRequest("corr-1", "analyze", input, Map.of("server", "staging"),
                Set.of(AiCapability.ANALYZE), "tester", "server:staging");
        input.put("later", "mutation");
        assertFalse(request.input().containsKey("later"));
    }

    @Test
    void rejectsOversizedIndividualContextValues() {
        String oversized = "x".repeat(AiRequest.MAX_VALUE_CHARS + 1);
        assertThrows(IllegalArgumentException.class, () -> new AiRequest(
                "corr-2", "analyze", Map.of("payload", oversized), Map.of(),
                Set.of(AiCapability.ANALYZE), "tester", "server:staging"));
    }

    @Test
    void rejectsOversizedAggregateContext() {
        Map<String, String> context = Map.of(
                "first", "a".repeat(4_000),
                "second", "b".repeat(4_000),
                "third", "c".repeat(4_000),
                "fourth", "d".repeat(4_000),
                "fifth", "e".repeat(4_000),
                "sixth", "f".repeat(4_000),
                "seventh", "g".repeat(4_000),
                "eighth", "h".repeat(4_000),
                "ninth", "i".repeat(4_000));
        assertThrows(IllegalArgumentException.class, () -> new AiRequest(
                "corr-3", "analyze", Map.of(), context,
                Set.of(AiCapability.ANALYZE), "tester", "server:staging"));
    }

    @Test
    void rejectsOversizedCorrelationId() {
        assertThrows(IllegalArgumentException.class, () -> new AiRequest(
                "c".repeat(257), "analyze", Map.of(), Map.of(),
                Set.of(AiCapability.ANALYZE), "tester", "server:staging"));
    }
}
