package com.example.session11_ex5.dto;

import java.math.BigDecimal;

public record BankingApiResponse(
        TransactionDetails transaction,
        String traceId,
        long latencyMs,
        BigDecimal cost,
        String modelUsed
) {
}
