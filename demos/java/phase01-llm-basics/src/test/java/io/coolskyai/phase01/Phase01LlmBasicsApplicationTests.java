package io.coolskyai.phase01;

import io.coolskyai.phase01.chat.BasicChatService;
import io.coolskyai.phase01.token.TokenInspectorService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class Phase01LlmBasicsApplicationTests {

    @Autowired
    private TokenInspectorService tokenInspectorService;

    @Autowired
    private BasicChatService basicChatService;

    @Test
    void contextLoadsOfflineWithoutRealApiKey() {
        assertThat(tokenInspectorService).isNotNull();
        assertThat(basicChatService).isNotNull();
        assertThat(basicChatService.isApiKeyConfigured()).isFalse();
    }
}
