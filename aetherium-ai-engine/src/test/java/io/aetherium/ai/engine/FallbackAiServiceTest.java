package io.aetherium.ai.engine;

import io.aetherium.ai.api.*;
import io.aetherium.ai.provider.AiProvider;
import io.aetherium.ai.security.CapabilityAllowListAuthorizationService;
import org.junit.jupiter.api.Test;
import java.time.Duration;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import static org.junit.jupiter.api.Assertions.*;

class FallbackAiServiceTest {
    private LocalAiService local() {
        return new LocalAiService(new LocalPlanner(), new ToolRegistry(),
                new CapabilityAllowListAuthorizationService(Set.of(AiCapability.ANALYZE)),
                new PlanVerifier(), ExecutionBudget.conservativeDefault());
    }

    private AiRequest request(Set<AiCapability> capabilities) {
        return new AiRequest("provider-test", "summarize server state", Map.of(), Map.of(),
                capabilities, "tester", "server:test");
    }

    @Test
    void usesProviderOnlyWhenGenerativeCapabilityIsRequested() {
        AiProvider provider = new AiProvider() {
            public String id() { return "test-provider"; }
            public java.util.concurrent.CompletionStage<AiResponse> generate(AiRequest request) {
                return CompletableFuture.completedFuture(new AiResponse(AiResponse.Status.SUCCESS, "Generated answer", Map.of()));
            }
        };
        FallbackAiService service = new FallbackAiService(provider, local(), Duration.ofSeconds(2));

        AiResponse response = service.process(request(Set.of(AiCapability.GENERATE_TEXT)))
                .toCompletableFuture().join();

        assertEquals(AiResponse.Status.SUCCESS, response.status());
        assertEquals("test-provider", response.metadata().get("providerId"));
    }

    @Test
    void fallsBackToLocalWhenProviderFailsAndAnalyzeIsAuthorized() {
        AiProvider provider = new AiProvider() {
            public String id() { return "offline-test-provider"; }
            public java.util.concurrent.CompletionStage<AiResponse> generate(AiRequest request) {
                return CompletableFuture.failedFuture(new IllegalStateException("offline"));
            }
        };
        FallbackAiService service = new FallbackAiService(provider, local(), Duration.ofSeconds(2));

        AiResponse response = service.process(request(Set.of(AiCapability.GENERATE_TEXT, AiCapability.ANALYZE)))
                .toCompletableFuture().join();

        assertEquals(AiResponse.Status.SUCCESS, response.status());
        assertEquals("local", response.metadata().get("providerFallback"));
    }

    @Test
    void doesNotPretendLocalFallbackCanGenerateText() {
        AiProvider provider = new AiProvider() {
            public String id() { return "offline-test-provider"; }
            public java.util.concurrent.CompletionStage<AiResponse> generate(AiRequest request) {
                return CompletableFuture.failedFuture(new IllegalStateException("offline"));
            }
        };
        FallbackAiService service = new FallbackAiService(provider, local(), Duration.ofSeconds(2));

        AiResponse response = service.process(request(Set.of(AiCapability.GENERATE_TEXT)))
                .toCompletableFuture().join();

        assertEquals(AiResponse.Status.UNAVAILABLE, response.status());
    }
}
