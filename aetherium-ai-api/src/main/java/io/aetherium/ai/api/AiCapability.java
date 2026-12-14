package io.aetherium.ai.api;

/** Capabilities are requests, never grants. Adapters must authorize them independently. */
public enum AiCapability {
    ANALYZE,
    GENERATE_TEXT,
    READ_EXPOSED_CONTEXT,
    RECOMMEND,
    PROPOSE_ACTION,
    EXECUTE_ACTION,
    MANAGE_SERVER
}
