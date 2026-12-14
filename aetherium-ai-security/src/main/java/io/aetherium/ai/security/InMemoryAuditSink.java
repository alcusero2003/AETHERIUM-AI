package io.aetherium.ai.security;

import java.util.List;
import java.util.concurrent.ConcurrentLinkedDeque;

/** Bounded process-local audit prototype; production adapters must use durable protected storage. */
public final class InMemoryAuditSink implements AuditSink {
    private static final int MAX_EVENTS = 2_000;
    private final ConcurrentLinkedDeque<AuditEvent> events = new ConcurrentLinkedDeque<>();

    @Override
    public void append(AuditEvent event) {
        if (event == null) throw new IllegalArgumentException("event is required");
        events.addLast(event);
        while (events.size() > MAX_EVENTS) events.pollFirst();
    }

    public List<AuditEvent> snapshot() {
        return List.copyOf(events);
    }
}
