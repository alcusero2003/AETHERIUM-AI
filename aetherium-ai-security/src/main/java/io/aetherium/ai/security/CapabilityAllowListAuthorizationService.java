package io.aetherium.ai.security;

import io.aetherium.ai.api.AiCapability;
import java.util.Set;

/** Explicit allow-list for deployments/tests; never grants capabilities not listed at construction. */
public final class CapabilityAllowListAuthorizationService implements AuthorizationService {
    private final Set<AiCapability> granted;

    public CapabilityAllowListAuthorizationService(Set<AiCapability> granted) {
        this.granted = Set.copyOf(granted);
    }

    @Override
    public AuthorizationDecision authorize(String actorId, AiCapability capability, String resourceScope) {
        if (actorId == null || actorId.isBlank() || resourceScope == null || resourceScope.isBlank()) {
            return AuthorizationDecision.DENY;
        }
        return granted.contains(capability) ? AuthorizationDecision.ALLOW : AuthorizationDecision.DENY;
    }
}
