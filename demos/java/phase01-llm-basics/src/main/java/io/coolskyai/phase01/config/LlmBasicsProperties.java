package io.coolskyai.phase01.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "coolskyai.llm")
public record LlmBasicsProperties(
        String defaultSystemPrompt,
        String defaultEncoding,
        int contextWindowLimit,
        int reserveOutputTokens
) {
    public LlmBasicsProperties {
        if (defaultSystemPrompt == null || defaultSystemPrompt.isBlank()) {
            defaultSystemPrompt = "You are a helpful Java and AI engineering assistant.";
        }
        if (defaultEncoding == null || defaultEncoding.isBlank()) {
            defaultEncoding = "o200k_base";
        }
        if (contextWindowLimit <= 0) {
            contextWindowLimit = 128_000;
        }
        if (reserveOutputTokens < 0) {
            reserveOutputTokens = 1024;
        }
    }
}
