package io.aetherium.ai.engine;

import io.aetherium.ai.api.PlanStep;
import io.aetherium.ai.api.ToolResult;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ToolRegistryTest {
    @Test
    void acceptsStableToolIdsAndReturnsImmutableSnapshot() {
        ToolRegistry registry = new ToolRegistry();
        registry.register(tool("local.context-summary"));
        var ids = registry.registeredIds();
        assertTrue(ids.contains("local.context-summary"));
        assertThrows(UnsupportedOperationException.class, () -> ids.add("another.tool"));
    }

    @Test
    void acceptsNamespacedToolIds() {
        ToolRegistry registry = new ToolRegistry();
        registry.register(tool("aetherium:world.inspect"));
        assertTrue(registry.contains("aetherium:world.inspect"));
    }

    @Test
    void rejectsMalformedToolIds() {
        ToolRegistry registry = new ToolRegistry();
        assertThrows(IllegalArgumentException.class, () -> registry.register(tool("Local Tool")));
        assertThrows(IllegalArgumentException.class, () -> registry.register(tool("tool..name")));
    }

    @Test
    void rejectsDuplicateToolIds() {
        ToolRegistry registry = new ToolRegistry();
        registry.register(tool("world.inspect"));
        assertThrows(IllegalStateException.class, () -> registry.register(tool("world.inspect")));
    }

    private static AgentTool tool(String id) {
        return new AgentTool() {
            @Override public String id() { return id; }
            @Override public ToolResult execute(PlanStep step) { return ToolResult.success("ok"); }
        };
    }
}
