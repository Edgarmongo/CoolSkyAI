package io.coolskyai.phase01.chat;

import io.coolskyai.phase01.chat.ChatModels.ChatRequest;
import io.coolskyai.phase01.chat.ChatModels.ChatResult;
import io.coolskyai.phase01.chat.ChatModels.TokenUsageSummary;
import io.coolskyai.phase01.config.LlmBasicsProperties;
import io.coolskyai.phase01.token.TokenInspectorService;
import io.coolskyai.phase01.token.TokenModels.ChatMessageInput;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.metadata.ChatResponseMetadata;
import org.springframework.ai.chat.metadata.Usage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BasicChatService {

    private static final String PLACEHOLDER_API_KEY = "demo-not-set";

    private final ChatClient chatClient;
    private final TokenInspectorService tokenInspectorService;
    private final LlmBasicsProperties properties;
    private final String configuredApiKey;
    private final String configuredModel;

    public BasicChatService(
            ChatClient chatClient,
            TokenInspectorService tokenInspectorService,
            LlmBasicsProperties properties,
            @Value("${spring.ai.openai.api-key:demo-not-set}") String configuredApiKey,
            @Value("${spring.ai.openai.chat.options.model:gpt-4o-mini}") String configuredModel
    ) {
        this.chatClient = chatClient;
        this.tokenInspectorService = tokenInspectorService;
        this.properties = properties;
        this.configuredApiKey = configuredApiKey;
        this.configuredModel = configuredModel;
    }

    public ChatResult chat(ChatRequest request) {
        if (request == null || request.message() == null || request.message().isBlank()) {
            throw new IllegalArgumentException("Chat request 'message' must not be blank");
        }
        if (!isApiKeyConfigured()) {
            throw new ApiKeyNotConfiguredException(
                    "OPENAI_API_KEY is not configured. Copy .env.example to .env and export OPENAI_API_KEY "
                            + "(or run offline token endpoints under /api/v1/tokens/*).");
        }

        String effectiveSystemPrompt = (request.systemPrompt() != null && !request.systemPrompt().isBlank())
                ? request.systemPrompt()
                : properties.defaultSystemPrompt();

        int localPromptTokens = tokenInspectorService.evaluateContextBudget(
                List.of(
                        new ChatMessageInput("system", effectiveSystemPrompt),
                        new ChatMessageInput("user", request.message())
                ),
                properties.defaultEncoding(),
                properties.contextWindowLimit(),
                properties.reserveOutputTokens()
        ).estimatedInputTokens();

        ChatClient.ChatClientRequestSpec promptSpec = chatClient.prompt()
                .system(effectiveSystemPrompt)
                .user(request.message());

        if (request.temperature() != null || request.maxTokens() != null) {
            ChatOptions.Builder optionsBuilder = ChatOptions.builder();
            if (request.temperature() != null) {
                optionsBuilder.temperature(request.temperature());
            }
            if (request.maxTokens() != null) {
                optionsBuilder.maxTokens(request.maxTokens());
            }
            promptSpec = promptSpec.options(optionsBuilder.build());
        }

        ChatResponse response = promptSpec.call().chatResponse();
        String reply = (response != null && response.getResult() != null && response.getResult().getOutput() != null)
                ? response.getResult().getOutput().getText()
                : "";

        ChatResponseMetadata metadata = response != null ? response.getMetadata() : null;
        Usage usage = metadata != null ? metadata.getUsage() : null;
        String resolvedModel = (metadata != null && metadata.getModel() != null && !metadata.getModel().isBlank())
                ? metadata.getModel()
                : configuredModel;

        TokenUsageSummary usageSummary = new TokenUsageSummary(
                localPromptTokens,
                usage != null ? usage.getPromptTokens() : null,
                usage != null ? usage.getCompletionTokens() : null,
                usage != null ? usage.getTotalTokens() : null
        );

        return new ChatResult(reply, resolvedModel, usageSummary);
    }

    public boolean isApiKeyConfigured() {
        return configuredApiKey != null
                && !configuredApiKey.isBlank()
                && !PLACEHOLDER_API_KEY.equals(configuredApiKey.trim())
                && !"your-api-key-here".equals(configuredApiKey.trim());
    }
}
