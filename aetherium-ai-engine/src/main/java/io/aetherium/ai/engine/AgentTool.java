package io.aetherium.ai.engine;
import io.aetherium.ai.api.PlanStep;
import io.aetherium.ai.api.ToolResult;
/** Narrow tool implementation registered by trusted adapter bootstrap code. */
public interface AgentTool { String id(); ToolResult execute(PlanStep step) throws Exception; }
