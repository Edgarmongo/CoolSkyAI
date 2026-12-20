package io.coolskyai.phase01.web;

import io.coolskyai.phase01.chat.ApiKeyNotConfiguredException;
import io.coolskyai.phase01.chat.BasicChatService;
import io.coolskyai.phase01.chat.ChatModels.ChatResult;
import io.coolskyai.phase01.chat.ChatModels.TokenUsageSummary;
import io.coolskyai.phase01.token.TokenInspectorService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {LlmBasicsController.class, ApiExceptionHandler.class})
@Import(TokenInspectorService.class)
class LlmBasicsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BasicChatService basicChatService;

    @Test
    void inspectTokensEndpointWorksOffline() throws Exception {
        mockMvc.perform(post("/api/v1/tokens/inspect")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "text": "I love Java.",
                                  "encoding": "o200k_base"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.encoding").value("o200k_base"))
                .andExpect(jsonPath("$.tokenCount").isNumber())
                .andExpect(jsonPath("$.decodedRoundTrip").value("I love Java."));
    }

    @Test
    void compareEncodingsEndpointWorksOffline() throws Exception {
        mockMvc.perform(get("/api/v1/tokens/compare").param("text", "你好，Java"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.o200kBaseTokens").isNumber())
                .andExpect(jsonPath("$.cl100kBaseTokens").isNumber());
    }

    @Test
    void contextTrimEndpointReturnsTrimmedHistory() throws Exception {
        mockMvc.perform(post("/api/v1/tokens/context-trim")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "encoding": "o200k_base",
                                  "contextWindowLimit": 55,
                                  "reserveOutputTokens": 20,
                                  "messages": [
                                    {"role": "system", "content": "Answer concisely."},
                                    {"role": "user", "content": "Old message one with plenty of words to exceed the tiny window."},
                                    {"role": "assistant", "content": "Old reply one that should be evicted first."},
                                    {"role": "user", "content": "Latest question?"}
                                  ]
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.beforeTrim.exceedsLimit").value(true))
                .andExpect(jsonPath("$.afterTrim.exceedsLimit").value(false))
                .andExpect(jsonPath("$.droppedMessageCount").isNumber());
    }

    @Test
    void chatEndpointReturnsResultWhenConfigured() throws Exception {
        when(basicChatService.chat(any())).thenReturn(new ChatResult(
                "Mocked reply",
                "gpt-4o-mini",
                new TokenUsageSummary(18, 20, 12, 32)
        ));

        mockMvc.perform(post("/api/v1/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "message": "什么是 Token？",
                                  "temperature": 0.3
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reply").value("Mocked reply"))
                .andExpect(jsonPath("$.tokenUsage.apiTotalTokens").value(32));
    }

    @Test
    void chatEndpointReturns503WhenApiKeyMissing() throws Exception {
        when(basicChatService.chat(any()))
                .thenThrow(new ApiKeyNotConfiguredException("OPENAI_API_KEY is not configured."));

        mockMvc.perform(post("/api/v1/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "message": "Hello"
                                }
                                """))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.error").value("API_KEY_NOT_CONFIGURED"));
    }
}
