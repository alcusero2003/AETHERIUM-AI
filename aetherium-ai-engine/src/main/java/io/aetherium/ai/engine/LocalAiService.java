package io.aetherium.ai.engine;

import io.aetherium.ai.api.*;
import io.aetherium.ai.security.*;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;

/**
 * Offline-first bounded agent runtime. Mutation execution remains disabled.
 * Audit failures fail closed before a tool is invoked.
 */
public final class LocalAiService implements AiService {
    private final LocalPlanner planner;
    private final ToolRegistry tools;
    private final AuthorizationService authorization;
    private final PlanVerifier verifier;
    private final ExecutionBudget budget;
    private final AuditSink audit;
    private final ApprovalGate approvals;

    public LocalAiService(LocalPlanner planner, ToolRegistry tools, AuthorizationService authorization,
                          PlanVerifier verifier, ExecutionBudget budget) {
        this(planner, tools, authorization, verifier, budget, new InMemoryAuditSink(),
                new DenyAllApprovalGate());
    }

    public LocalAiService(LocalPlanner planner, ToolRegistry tools, AuthorizationService authorization,
                          PlanVerifier verifier, ExecutionBudget budget, AuditSink audit,
                          ApprovalGate approvals) {
        this.planner = Objects.requireNonNull(planner);
        this.tools = Objects.requireNonNull(tools);
        this.authorization = Objects.requireNonNull(authorization);
        this.verifier = Objects.requireNonNull(verifier);
        this.budget = Objects.requireNonNull(budget);
        this.audit = Objects.requireNonNull(audit);
        this.approvals = Objects.requireNonNull(approvals);
        registerBuiltInTool();
    }

    @Override
    public CompletionStage<AiResponse> process(AiRequest request) {
        Objects.requireNonNull(request);
        return CompletableFuture.supplyAsync(() -> execute(request));
    }

    private AiResponse execute(AiRequest request) {
        long deadline = System.nanoTime() + budget.timeout().toNanos();
        try {
            if (!request.requestedCapabilities().contains(AiCapability.ANALYZE)) {
                return response(AiResponse.Status.REFUSED, "ANALYZE capability was not requested", Map.of());
            }
            AiPlan plan = planner.plan(request);
            if (plan.steps().size() > budget.maxSteps()) {
                return response(AiResponse.Status.REFUSED, "Step budget exceeded", Map.of());
            }

            Map<String, String> results = new LinkedHashMap<>();
            for (PlanStep step : plan.steps()) {
                if (System.nanoTime() > deadline) {
                    audit(request, plan, step, "TIMEOUT");
                    return response(AiResponse.Status.ERROR, "Execution deadline exceeded", results);
                }
                if (!audit(request, plan, step, "STEP_PROPOSED")) {
                    return response(AiResponse.Status.ERROR, "Audit storage unavailable; execution stopped", results);
                }

                if (step.risk() != PlanRisk.READ_ONLY) {
                    boolean approved = approvals.isApproved(request, plan, step);
                    if (!audit(request, plan, step, approved ? "APPROVAL_PRESENT_BUT_MUTATIONS_DISABLED"
                            : "APPROVAL_REQUIRED")) {
                        return response(AiResponse.Status.ERROR, "Audit storage unavailable; execution stopped", results);
                    }
                    return response(AiResponse.Status.REFUSED,
                            approved ? "Mutation execution is disabled in this release"
                                    : "Explicit approval required; mutation execution is disabled",
                            results);
                }

                AuthorizationDecision decision = authorization.authorize(
                        request.actorId(), step.capability(), request.resourceScope());
                if (!audit(request, plan, step, decision == AuthorizationDecision.ALLOW
                        ? "AUTHORIZED" : "DENIED")) {
                    return response(AiResponse.Status.ERROR, "Audit storage unavailable; execution stopped", results);
                }
                if (decision != AuthorizationDecision.ALLOW) {
                    return response(AiResponse.Status.REFUSED,
                            "Permission denied for " + step.capability(), results);
                }

                AgentTool tool = tools.find(step.toolId()).orElse(null);
                if (tool == null) {
                    if (!audit(request, plan, step, "TOOL_UNAVAILABLE")) {
                        return response(AiResponse.Status.ERROR, "Audit storage unavailable; execution stopped", results);
                    }
                    return response(AiResponse.Status.UNAVAILABLE, "Tool unavailable: " + step.toolId(), results);
                }
                ToolResult result = tool.execute(step);
                if (!verifier.verify(result)) {
                    if (!audit(request, plan, step, "RESULT_REJECTED")) {
                        return response(AiResponse.Status.ERROR, "Audit storage unavailable; execution stopped", results);
                    }
                    return response(AiResponse.Status.ERROR, "Tool result failed verification", results);
                }
                results.put(step.id(), result.output());
                if (!audit(request, plan, step, "COMPLETED")) {
                    return response(AiResponse.Status.ERROR,
                            "Audit storage unavailable after read-only operation", results);
                }
            }
            return response(AiResponse.Status.SUCCESS, String.join("\n", results.values()),
                    Map.of("planId", plan.id(), "stepsExecuted", Integer.toString(results.size()),
                            "mode", "local-read-only"));
        } catch (Exception ex) {
            return response(AiResponse.Status.ERROR,
                    "Local execution failed: " + ex.getClass().getSimpleName(), Map.of());
        }
    }

    private boolean audit(AiRequest request, AiPlan plan, PlanStep step, String outcome) {
        try {
            audit.append(new AuditEvent(Instant.now(), request.correlationId(), request.actorId(),
                    request.resourceScope(), plan.id(), step.id(), step.toolId(),
                    step.capability(), step.risk(), outcome));
            return true;
        } catch (RuntimeException failure) {
            return false;
        }
    }

    private void registerBuiltInTool() {
        if (!tools.contains("local.context-summary")) {
            tools.register(new AgentTool() {
                public String id() { return "local.context-summary"; }
                public ToolResult execute(PlanStep step) {
                    String task = step.arguments().getOrDefault("task", "");
                    return ToolResult.success("Análisis local completado. Solicitud: " + task
                            + ". No se consultó Internet ni se modificó el servidor o el mundo.");
                }
            });
        }
    }

    private static AiResponse response(AiResponse.Status status, String content,
                                       Map<String, String> metadata) {
        return new AiResponse(status, content, metadata);
    }
}
