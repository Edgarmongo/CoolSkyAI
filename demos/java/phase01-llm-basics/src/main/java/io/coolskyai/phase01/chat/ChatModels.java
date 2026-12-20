package io.coolskyai.phase01.chat;

public final class ChatModels {

    private ChatModels() {
    }

    public record ChatRequest(
            String message,
            String systemPrompt,
            Double temperature,
            Integer maxTokens
    ) {
    }

    public record TokenUsageSummary(
            int localEstimatedPromptTokens,
            Integer apiPromptTokens,
            Integer apiCompletionTokens,
            Integer apiTotalTokens
    ) {
    }

    public record ChatResult(
            String reply,
            String model,
            TokenUsageSummary tokenUsage
    ) {
    }
}
