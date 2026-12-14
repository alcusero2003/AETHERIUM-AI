package io.aetherium.ai.security;

import io.aetherium.ai.api.AiPlan;
import io.aetherium.ai.api.AiRequest;
import io.aetherium.ai.api.PlanStep;

/** Safe default: no approval is accepted until a trusted platform adapter is configured. */
public final class DenyAllApprovalGate implements ApprovalGate {
    @Override
    public boolean isApproved(AiRequest request, AiPlan plan, PlanStep step) {
        return false;
    }
}
