package io.coolskyai.phase01.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AiClientConfig {

    @Bean
    public ChatClient chatClient(ChatClient.Builder builder, LlmBasicsProperties properties) {
        return builder
                .defaultSystem(properties.defaultSystemPrompt())
                .build();
    }
}
