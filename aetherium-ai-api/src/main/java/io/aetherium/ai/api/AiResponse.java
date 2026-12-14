package io.aetherium.ai.api;

import java.util.Map;
import java.util.Objects;

/** A result or a safe failure state returned by an AI service. */
public record AiResponse(Status status, String content, Map<String, String> metadata) {
    public AiResponse {
        Objects.requireNonNull(status, "status");
        content = Objects.requireNonNullElse(content, "");
        metadata = Map.copyOf(Objects.requireNonNull(metadata, "metadata"));
    }

    public enum Status {
        SUCCESS,
        REFUSED,
        UNAVAILABLE,
        ERROR
    }
}
