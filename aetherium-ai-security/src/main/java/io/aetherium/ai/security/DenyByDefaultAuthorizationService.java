package io.aetherium.ai.security;
import io.aetherium.ai.api.AiCapability;
/** Safe default until a platform adapter supplies authenticated permission checks. */
public final class DenyByDefaultAuthorizationService implements AuthorizationService {
 @Override public AuthorizationDecision authorize(String actorId,AiCapability capability,String resourceScope){return AuthorizationDecision.DENY;}
}
