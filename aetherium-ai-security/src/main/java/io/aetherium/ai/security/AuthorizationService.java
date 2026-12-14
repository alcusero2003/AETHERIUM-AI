package io.aetherium.ai.security;

import io.aetherium.ai.api.AiCapability;

/** Platform adapters supply the authenticated actor and resource scope. */
public interface AuthorizationService {
    AuthorizationDecision authorize(String actorId, AiCapability capability, String resourceScope);
}
