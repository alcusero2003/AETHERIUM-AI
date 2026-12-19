package io.aetherium.ai.engine;
import io.aetherium.ai.api.ToolResult;
/** Minimal postcondition verifier. */
public final class PlanVerifier {
 public boolean verify(ToolResult result){return result!=null&&result.success()&&!result.output().isBlank();}
}
