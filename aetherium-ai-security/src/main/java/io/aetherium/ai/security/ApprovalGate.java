package io.aetherium.ai.security;

import io.aetherium.ai.api.AiPlan;
import io.aetherium.ai.api.AiRequest;
import io.aetherium.ai.api.PlanStep;

/**
 * Verifies an approval bound to the exact actor, resource scope, plan and step.
 * Implementations must enforce expiry and one-time use. The engine still keeps
 * mutation execution disabled until a separately reviewed release enables it.
 */
@FunctionalInterface
public interface ApprovalGate {
    boolean isApproved(AiRequest request, AiPlan plan, PlanStep step);
}
