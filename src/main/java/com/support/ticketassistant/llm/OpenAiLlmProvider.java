package com.support.ticketassistant.llm;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "llm.provider", havingValue = "openai")
public class OpenAiLlmProvider extends AbstractOpenAiCompatibleProvider {

    public OpenAiLlmProvider(
            @Value("${llm.openai.base-url}") String baseUrl,
            @Value("${llm.openai.api-key}") String apiKey,
            @Value("${llm.openai.model}") String model,
            @Value("${llm.timeout-ms}") long timeoutMs,
            ObjectMapper objectMapper) {
        super(baseUrl, apiKey, model, timeoutMs, true, objectMapper);
    }
}
