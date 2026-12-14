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
        Set<AiCapability> requestedCapabilities
) {
    public AiRequest {
        Objects.requireNonNull(correlationId, "correlationId");
        Objects.requireNonNull(task, "task");
        input = Map.copyOf(Objects.requireNonNull(input, "input"));
        context = Map.copyOf(Objects.requireNonNull(context, "context"));
        requestedCapabilities = Set.copyOf(Objects.requireNonNull(requestedCapabilities, "requestedCapabilities"));
        if (correlationId.isBlank() || task.isBlank()) {
            throw new IllegalArgumentException("correlationId and task must not be blank");
        }
    }
}
