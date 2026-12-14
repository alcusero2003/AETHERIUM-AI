package io.aetherium.ai.api;
import java.util.List;
import java.util.Objects;
/** Bounded plan proposed by a planner; every step is independently authorized. */
public record AiPlan(String id,String objective,List<PlanStep> steps) {
 public AiPlan {
  Objects.requireNonNull(id); Objects.requireNonNull(objective);
  steps=List.copyOf(Objects.requireNonNull(steps));
  if(id.isBlank()||objective.isBlank()||steps.isEmpty()||steps.size()>16) throw new IllegalArgumentException("Plan must contain 1..16 steps");
 }
}
