package com.example.session11_ex5.llm;

import com.example.session11_ex5.config.BankingAiProperties;
import com.example.session11_ex5.dto.BankingTransferRequest;
import com.example.session11_ex5.dto.LlmExtractionResponse;
import com.example.session11_ex5.dto.TokenUsage;
import com.example.session11_ex5.dto.TransactionDetails;
import org.springframework.stereotype.Component;

@Component
public class LocalOllamaLlmClient implements LlmProviderClient {
    private final BankingAiProperties properties;

    public LocalOllamaLlmClient(BankingAiProperties properties) {
        this.properties = properties;
    }

    @Override
    public LlmExtractionResponse extract(String systemPrompt, BankingTransferRequest request) {
        TransactionDetails details = RuleBasedTransferParser.parse(request);
        TokenUsage usage = new TokenUsage(118, 49);
        return new LlmExtractionResponse(details, usage, properties.getLocalModel());
    }
}
