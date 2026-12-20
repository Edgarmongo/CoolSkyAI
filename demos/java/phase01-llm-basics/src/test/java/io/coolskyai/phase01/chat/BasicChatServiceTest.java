package io.coolskyai.phase01.chat;

import io.coolskyai.phase01.chat.ChatModels.ChatRequest;
import io.coolskyai.phase01.chat.ChatModels.ChatResult;
import io.coolskyai.phase01.config.LlmBasicsProperties;
import io.coolskyai.phase01.token.TokenInspectorService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.metadata.ChatResponseMetadata;
import org.springframework.ai.chat.metadata.DefaultUsage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class BasicChatServiceTest {

    private ChatModel chatModel;
    private TokenInspectorService tokenInspectorService;
    private LlmBasicsProperties properties;

    @BeforeEach
    void setUp() {
        chatModel = mock(ChatModel.class);
        properties = new LlmBasicsProperties(
                "You are a Java AI mentor.",
                "o200k_base",
                128_000,
                1024
        );
        tokenInspectorService = new TokenInspectorService(properties);
    }

    @Test
    void chatPropagatesPromptOptionsAndReturnsLocalAndApiTokenUsage() {
        ChatResponseMetadata metadata = ChatResponseMetadata.builder()
                .model("gpt-4o-mini")
                .usage(new DefaultUsage(24, 16, 40))
                .build();
        ChatResponse fakeResponse = new ChatResponse(
                List.of(new Generation(new AssistantMessage("Token 是模型处理文本的最小切分单位。"))),
                metadata
        );
        when(chatModel.call(any(Prompt.class))).thenReturn(fakeResponse);

        ChatClient chatClient = ChatClient.builder(chatModel).build();
        BasicChatService service = new BasicChatService(
                chatClient, tokenInspectorService, properties, "test-api-key", "gpt-4o-mini");

        ChatResult result = service.chat(new ChatRequest(
                "用一句话解释什么是 Token？",
                "你是一名 Java 架构师导师。",
                0.2,
                128
        ));

        assertThat(result.reply()).contains("Token");
        assertThat(result.model()).isEqualTo("gpt-4o-mini");
        assertThat(result.tokenUsage().localEstimatedPromptTokens()).isGreaterThan(0);
        assertThat(result.tokenUsage().apiPromptTokens()).isEqualTo(24);
        assertThat(result.tokenUsage().apiCompletionTokens()).isEqualTo(16);
        assertThat(result.tokenUsage().apiTotalTokens()).isEqualTo(40);

        ArgumentCaptor<Prompt> promptCaptor = ArgumentCaptor.forClass(Prompt.class);
        verify(chatModel).call(promptCaptor.capture());
        Prompt sentPrompt = promptCaptor.getValue();
        assertThat(sentPrompt.getOptions().getTemperature()).isEqualTo(0.2);
        assertThat(sentPrompt.getOptions().getMaxTokens()).isEqualTo(128);
    }

    @Test
    void chatFailsFastWhenApiKeyIsPlaceholder() {
        ChatClient chatClient = ChatClient.builder(chatModel).build();
        BasicChatService service = new BasicChatService(
                chatClient, tokenInspectorService, properties, "demo-not-set", "gpt-4o-mini");

        assertThat(service.isApiKeyConfigured()).isFalse();
        assertThatThrownBy(() -> service.chat(new ChatRequest("Hello", null, null, null)))
                .isInstanceOf(ApiKeyNotConfiguredException.class)
                .hasMessageContaining("OPENAI_API_KEY");
    }

    @Test
    void chatRejectsBlankMessage() {
        ChatClient chatClient = ChatClient.builder(chatModel).build();
        BasicChatService service = new BasicChatService(
                chatClient, tokenInspectorService, properties, "test-api-key", "gpt-4o-mini");

        assertThatThrownBy(() -> service.chat(new ChatRequest("   ", null, null, null)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("message");
    }
}
