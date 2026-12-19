package io.aetherium.ai.api;
import java.util.Map;
import java.util.Objects;
/** Typed instruction for a registered tool; never executable source code. */
public record PlanStep(String id, String toolId, AiCapability capability, PlanRisk risk,
                       Map<String,String> arguments, String expectedOutcome) {
 public PlanStep {
  id=require(id,"id"); toolId=require(toolId,"toolId");
  Objects.requireNonNull(capability); Objects.requireNonNull(risk);
  arguments=Map.copyOf(Objects.requireNonNull(arguments));
  expectedOutcome=Objects.requireNonNullElse(expectedOutcome,"");
  if(arguments.size()>32) throw new IllegalArgumentException("Too many arguments");
 }
 private static String require(String s,String n) {
  Objects.requireNonNull(s,n); if(s.isBlank()||s.length()>128) throw new IllegalArgumentException(n+" is invalid"); return s;
 }
}
