package io.aetherium.ai.engine;

import io.aetherium.ai.api.AiCapability;
import io.aetherium.ai.api.AiRequest;
import io.aetherium.ai.api.AiResponse;
import io.aetherium.ai.api.AiService;
import io.aetherium.ai.provider.AiProvider;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.TimeUnit;

/**
 * Optional provider router. A provider is called only when GENERATE_TEXT is explicitly
 * requested. On outage/timeout it falls back only when the request also permits local ANALYZE.
 */
public final class FallbackAiService implements AiService {
    private static final int MAX_PROVIDER_OUTPUT = 16_000;

    private final AiProvider provider;
    private final AiService localFallback;
    private final Duration timeout;

    public FallbackAiService(AiProvider provider, AiService localFallback, Duration timeout) {
        this.provider = provider;
        this.localFallback = Objects.requireNonNull(localFallback, "localFallback");
        this.timeout = Objects.requireNonNull(timeout, "timeout");
        if (timeout.isZero() || timeout.isNegative() || timeout.compareTo(Duration.ofSeconds(60)) > 0) {
            throw new IllegalArgumentException("Provider timeout must be between 0 and 60 seconds");
        }
    }

    @Override
    public CompletionStage<AiResponse> process(AiRequest request) {
        Objects.requireNonNull(request, "request");
        if (provider == null || !request.requestedCapabilities().contains(AiCapability.GENERATE_TEXT)) {
            return localFallback.process(request);
        }

        if (provider.id() == null || provider.id().isBlank()) {
            return fallbackOrUnavailable(request, "Provider has no valid ID");
        }

        try {
            CompletionStage<AiResponse> stage = provider.generate(request);
            if (stage == null) return fallbackOrUnavailable(request, "Provider returned no completion stage");

            return stage.toCompletableFuture()
                    .orTimeout(timeout.toMillis(), TimeUnit.MILLISECONDS)
                    .handle((response, failure) -> {
                        if (failure != null) return fallbackOrUnavailable(request, "Provider timed out or failed");
                        if (response == null) return fallbackOrUnavailable(request, "Provider returned no response");
                        if (response.status() == AiResponse.Status.REFUSED) {
                            return CompletableFuture.completedFuture(response);
                        }
                        if (response.status() != AiResponse.Status.SUCCESS) {
                            return fallbackOrUnavailable(request, "Provider did not complete the request");
                        }
                        if (response.content().isBlank() || response.content().length() > MAX_PROVIDER_OUTPUT) {
                            return fallbackOrUnavailable(request, "Provider output failed validation");
                        }
                        Map<String, String> metadata = new HashMap<>(response.metadata());
                        metadata.put("providerId", provider.id());
                        metadata.put("mode", "external-provider");
                        return CompletableFuture.completedFuture(
                                new AiResponse(AiResponse.Status.SUCCESS, response.content(), metadata));
                    }).thenCompose(result -> result);
        } catch (RuntimeException failure) {
            return fallbackOrUnavailable(request, "Provider invocation failed");
        }
    }

    private CompletionStage<AiResponse> fallbackOrUnavailable(AiRequest request, String reason) {
        if (request.requestedCapabilities().contains(AiCapability.ANALYZE)) {
            return localFallback.process(request).thenApply(response -> {
                Map<String, String> metadata = new HashMap<>(response.metadata());
                metadata.put("providerFallback", "local");
                metadata.put("providerFallbackReason", reason);
                return new AiResponse(response.status(), response.content(), metadata);
            });
        }
        return CompletableFuture.completedFuture(new AiResponse(
                AiResponse.Status.UNAVAILABLE,
                "Optional provider unavailable; no local ANALYZE fallback was authorized.",
                Map.of("providerFallbackReason", reason)));
    }
}
