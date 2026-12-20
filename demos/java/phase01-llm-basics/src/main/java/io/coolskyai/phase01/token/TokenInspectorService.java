package io.coolskyai.phase01.token;

import com.knuddels.jtokkit.Encodings;
import com.knuddels.jtokkit.api.Encoding;
import com.knuddels.jtokkit.api.EncodingRegistry;
import com.knuddels.jtokkit.api.EncodingType;
import com.knuddels.jtokkit.api.IntArrayList;
import io.coolskyai.phase01.config.LlmBasicsProperties;
import io.coolskyai.phase01.token.TokenModels.ChatMessageInput;
import io.coolskyai.phase01.token.TokenModels.ContextBudgetReport;
import io.coolskyai.phase01.token.TokenModels.EncodingComparison;
import io.coolskyai.phase01.token.TokenModels.TokenInspectionResult;
import io.coolskyai.phase01.token.TokenModels.TokenPiece;
import io.coolskyai.phase01.token.TokenModels.TrimmedContextResult;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

@Service
public class TokenInspectorService {

    /**
     * Approximate per-message framing overhead used by OpenAI chat completions
     * (role markers + message boundary tokens) and final assistant reply priming.
     */
    private static final int TOKENS_PER_MESSAGE_OVERHEAD = 4;
    private static final int REPLY_PRIMING_TOKENS = 3;

    private final EncodingRegistry registry;
    private final LlmBasicsProperties properties;

    public TokenInspectorService(LlmBasicsProperties properties) {
        this.registry = Encodings.newDefaultEncodingRegistry();
        this.properties = properties;
    }

    public TokenInspectionResult inspect(String text, String encodingName) {
        String safeText = text == null ? "" : text;
        EncodingType encodingType = resolveEncodingType(encodingName);
        Encoding encoding = registry.getEncoding(encodingType);

        IntArrayList encoded = encoding.encode(safeText);
        List<Integer> tokenIds = new ArrayList<>(encoded.size());
        List<TokenPiece> pieces = new ArrayList<>(encoded.size());

        for (int i = 0; i < encoded.size(); i++) {
            int tokenId = encoded.get(i);
            tokenIds.add(tokenId);
            IntArrayList singleToken = new IntArrayList(1);
            singleToken.add(tokenId);
            pieces.add(new TokenPiece(tokenId, encoding.decode(singleToken)));
        }

        int charCount = safeText.length();
        int tokenCount = tokenIds.size();
        double charsPerToken = tokenCount == 0 ? 0.0 : roundTwoDecimals((double) charCount / tokenCount);

        return new TokenInspectionResult(
                safeText,
                encodingType.getName(),
                charCount,
                tokenCount,
                charsPerToken,
                List.copyOf(tokenIds),
                List.copyOf(pieces),
                encoding.decode(encoded)
        );
    }

    public int countTokens(String text, String encodingName) {
        if (text == null || text.isEmpty()) {
            return 0;
        }
        EncodingType encodingType = resolveEncodingType(encodingName);
        return registry.getEncoding(encodingType).countTokens(text);
    }

    public EncodingComparison compareEncodings(String text) {
        String safeText = text == null ? "" : text;
        int o200k = registry.getEncoding(EncodingType.O200K_BASE).countTokens(safeText);
        int cl100k = registry.getEncoding(EncodingType.CL100K_BASE).countTokens(safeText);
        return new EncodingComparison(safeText, o200k, cl100k, cl100k - o200k);
    }

    public ContextBudgetReport evaluateContextBudget(
            List<ChatMessageInput> messages,
            String encodingName,
            Integer contextWindowLimit,
            Integer reserveOutputTokens
    ) {
        List<ChatMessageInput> safeMessages = messages == null ? List.of() : messages;
        EncodingType encodingType = resolveEncodingType(encodingName);
        Encoding encoding = registry.getEncoding(encodingType);

        int windowLimit = (contextWindowLimit != null && contextWindowLimit > 0)
                ? contextWindowLimit
                : properties.contextWindowLimit();
        int reservedOutput = (reserveOutputTokens != null && reserveOutputTokens >= 0)
                ? reserveOutputTokens
                : properties.reserveOutputTokens();

        int maxInputTokens = Math.max(0, windowLimit - reservedOutput);
        int estimatedInput = estimateMessagesTokens(safeMessages, encoding);
        int remaining = maxInputTokens - estimatedInput;
        double utilization = maxInputTokens == 0
                ? 100.0
                : roundTwoDecimals(((double) estimatedInput / maxInputTokens) * 100.0);

        return new ContextBudgetReport(
                encodingType.getName(),
                windowLimit,
                reservedOutput,
                maxInputTokens,
                estimatedInput,
                remaining,
                utilization,
                estimatedInput > maxInputTokens
        );
    }

    /**
     * Sliding-window context trimmer: always keeps system messages and retains the most
     * recent non-system messages that fit within the available input token budget.
     */
    public TrimmedContextResult trimToFitContextWindow(
            List<ChatMessageInput> messages,
            String encodingName,
            Integer contextWindowLimit,
            Integer reserveOutputTokens
    ) {
        List<ChatMessageInput> safeMessages = messages == null ? List.of() : messages;
        EncodingType encodingType = resolveEncodingType(encodingName);
        Encoding encoding = registry.getEncoding(encodingType);

        ContextBudgetReport beforeTrim = evaluateContextBudget(
                safeMessages, encodingType.getName(), contextWindowLimit, reserveOutputTokens);

        if (!beforeTrim.exceedsLimit()) {
            return new TrimmedContextResult(beforeTrim, beforeTrim, List.copyOf(safeMessages), 0);
        }

        List<ChatMessageInput> systemMessages = new ArrayList<>();
        List<ChatMessageInput> conversationMessages = new ArrayList<>();
        for (ChatMessageInput msg : safeMessages) {
            if ("system".equalsIgnoreCase(msg.role())) {
                systemMessages.add(msg);
            } else {
                conversationMessages.add(msg);
            }
        }

        int budget = beforeTrim.maxInputTokens();
        int usedTokens = REPLY_PRIMING_TOKENS;
        for (ChatMessageInput sys : systemMessages) {
            usedTokens += estimateSingleMessageTokens(sys, encoding);
        }

        List<ChatMessageInput> keptRecent = new ArrayList<>();
        for (int i = conversationMessages.size() - 1; i >= 0; i--) {
            ChatMessageInput candidate = conversationMessages.get(i);
            int msgTokens = estimateSingleMessageTokens(candidate, encoding);
            if (usedTokens + msgTokens <= budget) {
                keptRecent.add(candidate);
                usedTokens += msgTokens;
            } else {
                break;
            }
        }
        Collections.reverse(keptRecent);

        List<ChatMessageInput> finalMessages = new ArrayList<>(systemMessages.size() + keptRecent.size());
        finalMessages.addAll(systemMessages);
        finalMessages.addAll(keptRecent);

        ContextBudgetReport afterTrim = evaluateContextBudget(
                finalMessages, encodingType.getName(), contextWindowLimit, reserveOutputTokens);

        return new TrimmedContextResult(
                beforeTrim,
                afterTrim,
                List.copyOf(finalMessages),
                safeMessages.size() - finalMessages.size()
        );
    }

    private int estimateMessagesTokens(List<ChatMessageInput> messages, Encoding encoding) {
        if (messages.isEmpty()) {
            return 0;
        }
        int total = REPLY_PRIMING_TOKENS;
        for (ChatMessageInput message : messages) {
            total += estimateSingleMessageTokens(message, encoding);
        }
        return total;
    }

    private int estimateSingleMessageTokens(ChatMessageInput message, Encoding encoding) {
        return TOKENS_PER_MESSAGE_OVERHEAD
                + encoding.countTokens(message.role())
                + encoding.countTokens(message.content());
    }

    private EncodingType resolveEncodingType(String encodingName) {
        String target = (encodingName == null || encodingName.isBlank())
                ? properties.defaultEncoding()
                : encodingName.trim();
        return switch (target.toLowerCase(Locale.ROOT)) {
            case "o200k_base" -> EncodingType.O200K_BASE;
            case "cl100k_base" -> EncodingType.CL100K_BASE;
            case "p50k_base" -> EncodingType.P50K_BASE;
            case "r50k_base" -> EncodingType.R50K_BASE;
            default -> throw new IllegalArgumentException(
                    "Unsupported encoding '" + target + "'. Supported: o200k_base, cl100k_base, p50k_base, r50k_base");
        };
    }

    private static double roundTwoDecimals(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
