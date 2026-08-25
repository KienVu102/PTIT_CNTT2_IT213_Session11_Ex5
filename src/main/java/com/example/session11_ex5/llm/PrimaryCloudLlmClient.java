package com.example.session11_ex5.llm;

import com.example.session11_ex5.config.BankingAiProperties;
import com.example.session11_ex5.dto.BankingTransferRequest;
import com.example.session11_ex5.dto.LlmExtractionResponse;
import com.example.session11_ex5.dto.TokenUsage;
import com.example.session11_ex5.dto.TransactionDetails;
import com.example.session11_ex5.exception.RecoverableLlmException;
import org.springframework.stereotype.Component;

@Component
public class PrimaryCloudLlmClient implements LlmProviderClient {
    private final BankingAiProperties properties;
    private int simulatedFailureCount = 0;

    public PrimaryCloudLlmClient(BankingAiProperties properties) {
        this.properties = properties;
    }

    @Override
    public LlmExtractionResponse extract(String systemPrompt, BankingTransferRequest request) {
        if (properties.isForcePrimaryFailure()) {
            simulatedFailureCount++;
            throw new RecoverableLlmException("HTTP 503 Service Unavailable from OpenRouter, attempt=" + simulatedFailureCount);
        }

        TransactionDetails details = RuleBasedTransferParser.parse(request);
        TokenUsage usage = new TokenUsage(125, 54);
        return new LlmExtractionResponse(details, usage, properties.getPrimaryModel());
    }
}
