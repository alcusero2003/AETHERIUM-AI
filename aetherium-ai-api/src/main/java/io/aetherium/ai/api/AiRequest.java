package io.aetherium.ai.api;

import java.util.Map;
import java.util.Objects;
import java.util.Set;

/** Immutable request. Context must contain only data explicitly exposed by the caller. */
public record AiRequest(
        String correlationId,
        String task,
        Map<String, String> input,
        Map<String, String> context,
        Set<AiCapability> requestedCapabilities,
        String actorId,
        String resourceScope
) {
    public static final int MAX_TASK_CHARS = 8_000;
    public static final int MAX_MAP_ENTRIES = 128;
    public static final int MAX_KEY_CHARS = 128;
    public static final int MAX_VALUE_CHARS = 4_096;
    public static final int MAX_TOTAL_CONTEXT_CHARS = 32_768;

    /** Backwards-compatible constructor for integrations that have not yet supplied identity. */
    public AiRequest(String correlationId, String task, Map<String, String> input,
                     Map<String, String> context, Set<AiCapability> requestedCapabilities) {
        this(correlationId, task, input, context, requestedCapabilities, "anonymous", "default");
    }

    public AiRequest {
        Objects.requireNonNull(correlationId, "correlationId");
        Objects.requireNonNull(task, "task");
        input = Map.copyOf(Objects.requireNonNull(input, "input"));
        context = Map.copyOf(Objects.requireNonNull(context, "context"));
        requestedCapabilities = Set.copyOf(Objects.requireNonNull(requestedCapabilities, "requestedCapabilities"));
        actorId = requireText(actorId, "actorId");
        resourceScope = requireText(resourceScope, "resourceScope");
        if (correlationId.isBlank() || correlationId.length() > 256 || task.isBlank()
                || task.length() > MAX_TASK_CHARS) {
            throw new IllegalArgumentException("correlationId or task exceeds configured limits");
        }
        if (input.size() > MAX_MAP_ENTRIES || context.size() > MAX_MAP_ENTRIES) {
            throw new IllegalArgumentException("Request contains too many input/context entries");
        }
        validateMap(input, "input");
        validateMap(context, "context");
    }

    private static void validateMap(Map<String, String> values, String name) {
        int total = 0;
        for (Map.Entry<String, String> entry : values.entrySet()) {
            String key = entry.getKey();
            String value = entry.getValue();
            if (key.isBlank() || key.length() > MAX_KEY_CHARS) {
                throw new IllegalArgumentException(name + " contains an invalid key");
            }
            if (value.length() > MAX_VALUE_CHARS) {
                throw new IllegalArgumentException(name + " contains an oversized value");
            }
            total = Math.addExact(total, key.length() + value.length());
            if (total > MAX_TOTAL_CONTEXT_CHARS) {
                throw new IllegalArgumentException(name + " exceeds total context size limit");
            }
        }
    }

    private static String requireText(String value, String name) {
        Objects.requireNonNull(value, name);
        if (value.isBlank() || value.length() > 256) {
            throw new IllegalArgumentException(name + " must be non-blank and at most 256 characters");
        }
        return value;
    }
}
