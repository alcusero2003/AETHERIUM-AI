package io.aetherium.ai.api;
import java.time.Duration;
import java.util.Objects;
/** Hard limits for one agent run. */
public record ExecutionBudget(int maxSteps,Duration timeout) {
 public ExecutionBudget {
  Objects.requireNonNull(timeout);
  if(maxSteps<1||maxSteps>16) throw new IllegalArgumentException("maxSteps must be 1..16");
  if(timeout.isZero()||timeout.isNegative()||timeout.compareTo(Duration.ofSeconds(30))>0) throw new IllegalArgumentException("timeout must be <=30 seconds");
 }
 public static ExecutionBudget conservativeDefault(){ return new ExecutionBudget(4,Duration.ofSeconds(5)); }
}
