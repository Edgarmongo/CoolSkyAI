package io.coolskyai.phase01.token;

import java.util.List;

public final class TokenModels {

    private TokenModels() {
    }

    public record TokenPiece(int id, String decodedText) {
    }

    public record TokenInspectionRequest(String text, String encoding) {
    }

    public record TokenInspectionResult(
            String text,
            String encoding,
            int characterCount,
            int tokenCount,
            double charsPerToken,
            List<Integer> tokenIds,
            List<TokenPiece> pieces,
            String decodedRoundTrip
    ) {
    }

    public record EncodingComparison(
            String text,
            int o200kBaseTokens,
            int cl100kBaseTokens,
            int tokenDifference
    ) {
    }

    public record ChatMessageInput(String role, String content) {
        public ChatMessageInput {
            if (role == null || role.isBlank()) {
                throw new IllegalArgumentException("Message role must not be blank");
            }
            if (content == null) {
                content = "";
            }
        }
    }

    public record ContextBudgetRequest(
            List<ChatMessageInput> messages,
            String encoding,
            Integer contextWindowLimit,
            Integer reserveOutputTokens
    ) {
    }

    public record ContextBudgetReport(
            String encoding,
            int contextWindowLimit,
            int reserveOutputTokens,
            int maxInputTokens,
            int estimatedInputTokens,
            int remainingInputTokens,
            double utilizationPercent,
            boolean exceedsLimit
    ) {
    }

    public record TrimmedContextResult(
            ContextBudgetReport beforeTrim,
            ContextBudgetReport afterTrim,
            List<ChatMessageInput> keptMessages,
            int droppedMessageCount
    ) {
    }
}
