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
        if (correlationId.isBlank() || task.isBlank()) {
            throw new IllegalArgumentException("correlationId and task must not be blank");
        }
        if (task.length() > 8_000 || input.size() > 64 || context.size() > 128) {
            throw new IllegalArgumentException("Request exceeds configured input limits");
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
