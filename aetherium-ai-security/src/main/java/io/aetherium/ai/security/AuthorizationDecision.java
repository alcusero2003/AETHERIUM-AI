package io.aetherium.ai.security;

/** Explicit authorization outcome; unknown or unavailable policy must deny. */
public enum AuthorizationDecision {
    ALLOW,
    DENY
}
