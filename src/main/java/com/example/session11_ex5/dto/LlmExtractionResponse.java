package com.example.session11_ex5.dto;

public record LlmExtractionResponse(
        TransactionDetails transaction,
        TokenUsage usage,
        String modelUsed
) {
}
