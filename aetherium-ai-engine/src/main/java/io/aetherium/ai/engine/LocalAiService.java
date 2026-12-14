package io.aetherium.ai.engine;
import io.aetherium.ai.api.*;
import io.aetherium.ai.security.AuthorizationDecision;
import io.aetherium.ai.security.AuthorizationService;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
/**
 * Offline-first bounded agent runtime. Initial release is read-only; no world mutation,
 * shell execution, generated code execution or implicit provider calls are permitted.
 */
public final class LocalAiService implements AiService {
 private final LocalPlanner planner; private final ToolRegistry tools;
 private final AuthorizationService authorization; private final PlanVerifier verifier;
 private final ExecutionBudget budget;
 public LocalAiService(LocalPlanner planner,ToolRegistry tools,AuthorizationService authorization,
                       PlanVerifier verifier,ExecutionBudget budget){
  this.planner=Objects.requireNonNull(planner); this.tools=Objects.requireNonNull(tools);
  this.authorization=Objects.requireNonNull(authorization); this.verifier=Objects.requireNonNull(verifier);
  this.budget=Objects.requireNonNull(budget); registerBuiltInTool();
 }
 @Override public CompletionStage<AiResponse> process(AiRequest request){
  Objects.requireNonNull(request); return CompletableFuture.supplyAsync(()->execute(request));
 }
 private AiResponse execute(AiRequest request){
  long deadline=System.nanoTime()+budget.timeout().toNanos();
  try {
   if(!request.requestedCapabilities().contains(AiCapability.ANALYZE))
    return response(AiResponse.Status.REFUSED,"ANALYZE capability was not requested",Map.of());
   AiPlan plan=planner.plan(request);
   if(plan.steps().size()>budget.maxSteps()) return response(AiResponse.Status.REFUSED,"Step budget exceeded",Map.of());
   Map<String,String> results=new LinkedHashMap<>();
   for(PlanStep step:plan.steps()){
    if(System.nanoTime()>deadline) return response(AiResponse.Status.ERROR,"Execution deadline exceeded",results);
    if(step.risk()!=PlanRisk.READ_ONLY) return response(AiResponse.Status.REFUSED,"Only read-only steps are enabled",results);
    if(authorization.authorize(request.actorId(),step.capability(),request.resourceScope())!=AuthorizationDecision.ALLOW)
     return response(AiResponse.Status.REFUSED,"Permission denied for "+step.capability(),results);
    AgentTool tool=tools.find(step.toolId()).orElse(null);
    if(tool==null) return response(AiResponse.Status.UNAVAILABLE,"Tool unavailable: "+step.toolId(),results);
    ToolResult result=tool.execute(step);
    if(!verifier.verify(result)) return response(AiResponse.Status.ERROR,"Tool result failed verification",results);
    results.put(step.id(),result.output());
   }
   return response(AiResponse.Status.SUCCESS,String.join("\n",results.values()),
    Map.of("planId",plan.id(),"stepsExecuted",Integer.toString(results.size()),"mode","local-read-only"));
  } catch(Exception ex){return response(AiResponse.Status.ERROR,"Local execution failed: "+ex.getClass().getSimpleName(),Map.of());}
 }
 private void registerBuiltInTool(){
  if(!tools.contains("local.context-summary")) tools.register(new AgentTool(){
   public String id(){return "local.context-summary";}
   public ToolResult execute(PlanStep step){
    String task=step.arguments().getOrDefault("task","");
    return ToolResult.success("Análisis local completado. Solicitud: "+task+". No se consultó Internet ni se modificó el servidor o el mundo.");
   }
  });
 }
 private static AiResponse response(AiResponse.Status status,String content,Map<String,String> metadata){
  return new AiResponse(status,content,metadata);
 }
}
