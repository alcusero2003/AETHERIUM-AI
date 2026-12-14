package io.aetherium.ai.provider;

import io.aetherium.ai.api.AiRequest;
import io.aetherium.ai.api.AiResponse;
import java.util.concurrent.CompletionStage;

/** Optional provider extension. Provider output is untrusted and must be validated. */
public interface AiProvider {
    String id();
    CompletionStage<AiResponse> generate(AiRequest request);
}
