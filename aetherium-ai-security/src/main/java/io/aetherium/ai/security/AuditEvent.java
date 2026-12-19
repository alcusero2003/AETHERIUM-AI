package io.aetherium.ai.security;

import io.aetherium.ai.api.AiCapability;
import io.aetherium.ai.api.PlanRisk;
import java.time.Instant;
import java.util.Objects;

/** Metadata-only security event. Do not put prompts, secrets, or player payloads here. */
public record AuditEvent(
        Instant occurredAt,
        String correlationId,
        String actorId,
        String resourceScope,
        String planId,
        String stepId,
        String toolId,
        AiCapability capability,
        PlanRisk risk,
        String outcome) {
    public AuditEvent {
        Objects.requireNonNull(occurredAt, "occurredAt");
        correlationId = bounded(correlationId, "correlationId");
        actorId = bounded(actorId, "actorId");
        resourceScope = bounded(resourceScope, "resourceScope");
        planId = bounded(planId, "planId");
        stepId = bounded(stepId, "stepId");
        toolId = bounded(toolId, "toolId");
        Objects.requireNonNull(capability, "capability");
        Objects.requireNonNull(risk, "risk");
        outcome = bounded(outcome, "outcome");
    }

    private static String bounded(String value, String name) {
        Objects.requireNonNull(value, name);
        if (value.length() > 256) throw new IllegalArgumentException(name + " exceeds 256 characters");
        return value;
    }
}
