package io.aetherium.ai.engine;

import io.aetherium.ai.api.*;
import io.aetherium.ai.security.CapabilityAllowListAuthorizationService;
import io.aetherium.ai.security.DenyByDefaultAuthorizationService;
import io.aetherium.ai.security.InMemoryAuditSink;
import io.aetherium.ai.security.DenyAllApprovalGate;
import org.junit.jupiter.api.Test;
import java.util.Map;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

class LocalAiServiceTest {
    private AiRequest request() {
        return new AiRequest("test-1", "check this server configuration", Map.of(),
                Map.of("server", "test"), Set.of(AiCapability.ANALYZE), "tester", "server:test");
    }

    @Test
    void executesAuthorizedReadOnlyPlanOffline() {
        LocalAiService service = new LocalAiService(new LocalPlanner(), new ToolRegistry(),
                new CapabilityAllowListAuthorizationService(Set.of(AiCapability.ANALYZE)),
                new PlanVerifier(), ExecutionBudget.conservativeDefault());

        AiResponse response = service.process(request()).toCompletableFuture().join();

        assertEquals(AiResponse.Status.SUCCESS, response.status());
        assertTrue(response.content().contains("Análisis local completado"));
        assertEquals("local-read-only", response.metadata().get("mode"));
    }

    @Test
    void deniesWhenNoAuthorizationAdapterIsConfigured() {
        LocalAiService service = new LocalAiService(new LocalPlanner(), new ToolRegistry(),
                new DenyByDefaultAuthorizationService(), new PlanVerifier(),
                ExecutionBudget.conservativeDefault());

        AiResponse response = service.process(request()).toCompletableFuture().join();

        assertEquals(AiResponse.Status.REFUSED, response.status());
        assertTrue(response.content().contains("Permission denied"));
    }

    @Test
    void refusesRequestsWithoutAnalyzeCapability() {
        LocalAiService service = new LocalAiService(new LocalPlanner(), new ToolRegistry(),
                new CapabilityAllowListAuthorizationService(Set.of(AiCapability.ANALYZE)),
                new PlanVerifier(), ExecutionBudget.conservativeDefault());
        AiRequest request = new AiRequest("test-2", "analyze", Map.of(), Map.of(),
                Set.of(), "tester", "server:test");

        AiResponse response = service.process(request).toCompletableFuture().join();

        assertEquals(AiResponse.Status.REFUSED, response.status());
    }
}
