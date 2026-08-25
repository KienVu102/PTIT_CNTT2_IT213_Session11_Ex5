package com.example.session11_ex5.service;

import com.example.session11_ex5.config.BankingAiProperties;
import com.example.session11_ex5.dto.TokenUsage;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class LlmCostCalculator {
    private final BankingAiProperties properties;

    public LlmCostCalculator(BankingAiProperties properties) {
        this.properties = properties;
    }

    public BigDecimal calculate(String modelUsed, TokenUsage usage) {
        boolean local = modelUsed.equalsIgnoreCase(properties.getLocalModel());
        BigDecimal inputRate = local ? properties.getLocalInputUsdPer1k() : properties.getPrimaryInputUsdPer1k();
        BigDecimal outputRate = local ? properties.getLocalOutputUsdPer1k() : properties.getPrimaryOutputUsdPer1k();

        BigDecimal inputCost = inputRate.multiply(BigDecimal.valueOf(usage.promptTokens()))
                .divide(BigDecimal.valueOf(1000), 8, RoundingMode.HALF_UP);
        BigDecimal outputCost = outputRate.multiply(BigDecimal.valueOf(usage.completionTokens()))
                .divide(BigDecimal.valueOf(1000), 8, RoundingMode.HALF_UP);
        return inputCost.add(outputCost).setScale(8, RoundingMode.HALF_UP);
    }
}
