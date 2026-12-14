package io.aetherium.ai.engine;
import io.aetherium.ai.api.*;
import java.util.List;
import java.util.Map;
import java.util.UUID;
/** Conservative deterministic planner. Initial version emits read-only plans only. */
public final class LocalPlanner {
 public AiPlan plan(AiRequest request){
  if(!request.requestedCapabilities().contains(AiCapability.ANALYZE)) throw new IllegalArgumentException("ANALYZE must be requested");
  PlanStep step=new PlanStep("step-"+UUID.randomUUID(),"local.context-summary",AiCapability.ANALYZE,
   PlanRisk.READ_ONLY,Map.of("task",request.task()),"Summary of supplied task and exposed context");
  return new AiPlan("plan-"+UUID.randomUUID(),request.task(),List.of(step));
 }
}
