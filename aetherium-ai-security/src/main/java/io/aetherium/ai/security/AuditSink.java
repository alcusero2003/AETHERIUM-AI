package io.aetherium.ai.security;

/** Append-only audit destination. Implementations must not silently discard failures. */
@FunctionalInterface
public interface AuditSink {
    void append(AuditEvent event);
}
