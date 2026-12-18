package io.aetherium.ai.engine;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/** Thread-safe registry; only trusted bootstrap code should register tools. */
public final class ToolRegistry {
    private static final java.util.regex.Pattern ID =
            java.util.regex.Pattern.compile("[a-z][a-z0-9]*(?:[._-][a-z0-9]+)*(?::[a-z][a-z0-9]*(?:[._-][a-z0-9]+)*)?");
    private final Map<String, AgentTool> tools = new ConcurrentHashMap<>();

    public void register(AgentTool tool) {
        if (tool == null || tool.id() == null || tool.id().isBlank()
                || tool.id().length() > 128 || !ID.matcher(tool.id()).matches()) {
            throw new IllegalArgumentException("Tool ID must be a namespaced lowercase identifier");
        }
        if (tools.putIfAbsent(tool.id(), tool) != null) {
            throw new IllegalStateException("Duplicate tool: " + tool.id());
        }
    }

    public Optional<AgentTool> find(String id) {
        return Optional.ofNullable(tools.get(id));
    }

    public boolean contains(String id) {
        return tools.containsKey(id);
    }

    /** Immutable registry snapshot for diagnostics; tool implementations are not exposed. */
    public java.util.Set<String> registeredIds() {
        return java.util.Set.copyOf(tools.keySet());
    }
}
