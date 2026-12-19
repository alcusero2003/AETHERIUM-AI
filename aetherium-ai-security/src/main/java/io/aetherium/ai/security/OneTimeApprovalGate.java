package io.aetherium.ai.security;

import io.aetherium.ai.api.AiPlan;
import io.aetherium.ai.api.AiRequest;
import io.aetherium.ai.api.PlanStep;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * In-memory, expiring, one-time approval grants bound to the complete request,
 * plan and step identity. Only a trusted platform adapter may call
 * grantAfterAuthentication, and only after authenticating an administrator
 * and validating that administrator's permission for the exact target.
 *
 * This class does not authenticate users, persist grants, or enable mutations.
 */
public final class OneTimeApprovalGate implements ApprovalGate {
    private static final Duration MAX_TTL = Duration.ofMinutes(10);
    private final ConcurrentMap<ApprovalKey, Instant> grants = new ConcurrentHashMap<>();
    private final Clock clock;

    public OneTimeApprovalGate() {
        this(Clock.systemUTC());
    }

    OneTimeApprovalGate(Clock clock) {
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    /**
     * Called exclusively by a trusted adapter after successful administrator
     * authentication and exact-target authorization. Never expose this method
     * directly to an untrusted player, client, command sender, or network API.
     */
    public void grantAfterAuthentication(AiRequest request, AiPlan plan,
                                         PlanStep step, Duration ttl) {
        Objects.requireNonNull(ttl, "ttl");
        if (ttl.isZero() || ttl.isNegative() || ttl.compareTo(MAX_TTL) > 0) {
            throw new IllegalArgumentException("Approval TTL must be between 0 and 10 minutes");
        }
        ApprovalKey key = ApprovalKey.from(request, plan, step);
        grants.put(key, clock.instant().plus(ttl));
    }

    @Override
    public boolean isApproved(AiRequest request, AiPlan plan, PlanStep step) {
        ApprovalKey key = ApprovalKey.from(request, plan, step);
        Instant expiresAt = grants.remove(key); // atomic one-time consumption
        return expiresAt != null && clock.instant().isBefore(expiresAt);
    }

    private record ApprovalKey(String actorId, String resourceScope,
                               String correlationId, String planId, String objective,
                               String stepId, String toolId, String capability,
                               String risk, String arguments, String expectedOutcome) {
        static ApprovalKey from(AiRequest request, AiPlan plan, PlanStep step) {
            Objects.requireNonNull(request, "request");
            Objects.requireNonNull(plan, "plan");
            Objects.requireNonNull(step, "step");
            return new ApprovalKey(request.actorId(), request.resourceScope(),
                    request.correlationId(), plan.id(), plan.objective(),
                    step.id(), step.toolId(), step.capability().name(), step.risk().name(),
                    new java.util.TreeMap<>(step.arguments()).toString(),
                    step.expectedOutcome());
        }
    }
}
