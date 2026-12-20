package io.coolskyai.phase01.token;

import io.coolskyai.phase01.config.LlmBasicsProperties;
import io.coolskyai.phase01.token.TokenModels.ChatMessageInput;
import io.coolskyai.phase01.token.TokenModels.ContextBudgetReport;
import io.coolskyai.phase01.token.TokenModels.EncodingComparison;
import io.coolskyai.phase01.token.TokenModels.TokenInspectionResult;
import io.coolskyai.phase01.token.TokenModels.TrimmedContextResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TokenInspectorServiceTest {

    private TokenInspectorService service;

    @BeforeEach
    void setUp() {
        LlmBasicsProperties properties = new LlmBasicsProperties(
                "You are a Java AI mentor.",
                "o200k_base",
                128_000,
                1024
        );
        service = new TokenInspectorService(properties);
    }

    @Test
    void inspectEnglishAndChineseTextsRoundTripCleanly() {
        TokenInspectionResult english = service.inspect("I love Java.", "o200k_base");
        assertThat(english.encoding()).isEqualTo("o200k_base");
        assertThat(english.tokenCount()).isGreaterThan(0);
        assertThat(english.tokenIds()).hasSize(english.tokenCount());
        assertThat(english.pieces()).hasSize(english.tokenCount());
        assertThat(english.decodedRoundTrip()).isEqualTo("I love Java.");

        String chineseText = "你好，我是一名Java程序员";
        TokenInspectionResult chinese = service.inspect(chineseText, "o200k_base");
        assertThat(chinese.tokenCount()).isGreaterThan(0);
        assertThat(chinese.decodedRoundTrip()).isEqualTo(chineseText);
    }

    @Test
    void compareEncodingsShowsO200kIsMoreCompactForChineseThanCl100k() {
        String sample = "你好，我是一名拥有6年经验的Java后端工程师，正在学习Spring AI。";
        EncodingComparison comparison = service.compareEncodings(sample);

        assertThat(comparison.o200kBaseTokens()).isGreaterThan(0);
        assertThat(comparison.cl100kBaseTokens()).isGreaterThan(0);
        assertThat(comparison.o200kBaseTokens()).isLessThanOrEqualTo(comparison.cl100kBaseTokens());
        assertThat(comparison.tokenDifference())
                .isEqualTo(comparison.cl100kBaseTokens() - comparison.o200kBaseTokens());
    }

    @Test
    void evaluateContextBudgetDetectsOverflow() {
        List<ChatMessageInput> messages = List.of(
                new ChatMessageInput("system", "You are a concise Java mentor."),
                new ChatMessageInput("user", "Explain Token and Context Window in detail with examples.")
        );

        ContextBudgetReport withinLimit = service.evaluateContextBudget(messages, "o200k_base", 500, 100);
        assertThat(withinLimit.maxInputTokens()).isEqualTo(400);
        assertThat(withinLimit.exceedsLimit()).isFalse();
        assertThat(withinLimit.remainingInputTokens()).isGreaterThan(0);

        ContextBudgetReport overflow = service.evaluateContextBudget(messages, "o200k_base", 30, 10);
        assertThat(overflow.maxInputTokens()).isEqualTo(20);
        assertThat(overflow.exceedsLimit()).isTrue();
        assertThat(overflow.remainingInputTokens()).isNegative();
    }

    @Test
    void trimToFitContextWindowKeepsSystemPromptAndMostRecentMessages() {
        List<ChatMessageInput> history = List.of(
                new ChatMessageInput("system", "Always answer in Chinese."),
                new ChatMessageInput("user", "Turn 1: What is JVM memory model and garbage collection?"),
                new ChatMessageInput("assistant", "Turn 1 answer: JVM divides memory into heap, metaspace, and stacks."),
                new ChatMessageInput("user", "Turn 2: What is Spring IoC container and bean lifecycle?"),
                new ChatMessageInput("assistant", "Turn 2 answer: Spring manages bean instantiation and dependency injection."),
                new ChatMessageInput("user", "Turn 3: Now explain Token briefly.")
        );

        TrimmedContextResult result = service.trimToFitContextWindow(history, "o200k_base", 65, 20);

        assertThat(result.beforeTrim().exceedsLimit()).isTrue();
        assertThat(result.afterTrim().exceedsLimit()).isFalse();
        assertThat(result.droppedMessageCount()).isGreaterThan(0);
        assertThat(result.keptMessages()).isNotEmpty();
        assertThat(result.keptMessages().getFirst().role()).isEqualTo("system");
        assertThat(result.keptMessages().getLast().content()).contains("Turn 3");
    }

    @Test
    void rejectsUnsupportedEncodingName() {
        assertThatThrownBy(() -> service.inspect("hello", "unknown_encoding"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Unsupported encoding");
    }
}
