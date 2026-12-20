package io.coolskyai.phase01.web;

import io.coolskyai.phase01.chat.BasicChatService;
import io.coolskyai.phase01.chat.ChatModels.ChatRequest;
import io.coolskyai.phase01.chat.ChatModels.ChatResult;
import io.coolskyai.phase01.token.TokenInspectorService;
import io.coolskyai.phase01.token.TokenModels.ContextBudgetReport;
import io.coolskyai.phase01.token.TokenModels.ContextBudgetRequest;
import io.coolskyai.phase01.token.TokenModels.EncodingComparison;
import io.coolskyai.phase01.token.TokenModels.TokenInspectionRequest;
import io.coolskyai.phase01.token.TokenModels.TokenInspectionResult;
import io.coolskyai.phase01.token.TokenModels.TrimmedContextResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class LlmBasicsController {

    private final TokenInspectorService tokenInspectorService;
    private final BasicChatService basicChatService;

    public LlmBasicsController(
            TokenInspectorService tokenInspectorService,
            BasicChatService basicChatService
    ) {
        this.tokenInspectorService = tokenInspectorService;
        this.basicChatService = basicChatService;
    }

    @PostMapping("/tokens/inspect")
    public TokenInspectionResult inspectTokens(@RequestBody TokenInspectionRequest request) {
        return tokenInspectorService.inspect(request.text(), request.encoding());
    }

    @GetMapping("/tokens/compare")
    public EncodingComparison compareEncodings(@RequestParam("text") String text) {
        return tokenInspectorService.compareEncodings(text);
    }

    @PostMapping("/tokens/context-budget")
    public ContextBudgetReport evaluateContextBudget(@RequestBody ContextBudgetRequest request) {
        return tokenInspectorService.evaluateContextBudget(
                request.messages(),
                request.encoding(),
                request.contextWindowLimit(),
                request.reserveOutputTokens()
        );
    }

    @PostMapping("/tokens/context-trim")
    public TrimmedContextResult trimContextWindow(@RequestBody ContextBudgetRequest request) {
        return tokenInspectorService.trimToFitContextWindow(
                request.messages(),
                request.encoding(),
                request.contextWindowLimit(),
                request.reserveOutputTokens()
        );
    }

    @PostMapping("/chat")
    public ChatResult chat(@RequestBody ChatRequest request) {
        return basicChatService.chat(request);
    }
}
