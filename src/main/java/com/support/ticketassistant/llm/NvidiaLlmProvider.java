package com.support.ticketassistant.llm;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "llm.provider", havingValue = "nvidia")
public class NvidiaLlmProvider extends AbstractOpenAiCompatibleProvider {

    public NvidiaLlmProvider(
            @Value("${llm.nvidia.base-url}") String baseUrl,
            @Value("${llm.nvidia.api-key}") String apiKey,
            @Value("${llm.nvidia.model}") String model,
            @Value("${llm.nvidia.json-mode:false}") boolean jsonMode,
            @Value("${llm.timeout-ms}") long timeoutMs,
            ObjectMapper objectMapper) {
        super(baseUrl, apiKey, model, timeoutMs, jsonMode, objectMapper);
    }
}
