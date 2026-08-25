package com.example.session11_ex5.llm;

import com.example.session11_ex5.dto.BankingTransferRequest;
import com.example.session11_ex5.dto.LlmExtractionResponse;

public interface LlmProviderClient {
    LlmExtractionResponse extract(String systemPrompt, BankingTransferRequest request);
}
