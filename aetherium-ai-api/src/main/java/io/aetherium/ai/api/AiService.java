package io.aetherium.ai.api;

import java.util.concurrent.CompletionStage;

/** Main asynchronous entry point exposed to ecosystem integrations. */
public interface AiService {
    CompletionStage<AiResponse> process(AiRequest request);
}
