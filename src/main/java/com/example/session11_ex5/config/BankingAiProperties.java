package com.example.session11_ex5.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.math.BigDecimal;

@ConfigurationProperties(prefix = "banking.ai")
public class BankingAiProperties {
    private String primaryModel = "gemini-2.5-flash";
    private String localModel = "qwen2.5";
    private int maxRetries = 3;
    private boolean forcePrimaryFailure = false;
    private BigDecimal primaryInputUsdPer1k = new BigDecimal("0.00015");
    private BigDecimal primaryOutputUsdPer1k = new BigDecimal("0.00060");
    private BigDecimal localInputUsdPer1k = BigDecimal.ZERO;
    private BigDecimal localOutputUsdPer1k = BigDecimal.ZERO;

    public String getPrimaryModel() {
        return primaryModel;
    }

    public void setPrimaryModel(String primaryModel) {
        this.primaryModel = primaryModel;
    }

    public String getLocalModel() {
        return localModel;
    }

    public void setLocalModel(String localModel) {
        this.localModel = localModel;
    }

    public int getMaxRetries() {
        return maxRetries;
    }

    public void setMaxRetries(int maxRetries) {
        this.maxRetries = maxRetries;
    }

    public boolean isForcePrimaryFailure() {
        return forcePrimaryFailure;
    }

    public void setForcePrimaryFailure(boolean forcePrimaryFailure) {
        this.forcePrimaryFailure = forcePrimaryFailure;
    }

    public BigDecimal getPrimaryInputUsdPer1k() {
        return primaryInputUsdPer1k;
    }

    public void setPrimaryInputUsdPer1k(BigDecimal primaryInputUsdPer1k) {
        this.primaryInputUsdPer1k = primaryInputUsdPer1k;
    }

    public BigDecimal getPrimaryOutputUsdPer1k() {
        return primaryOutputUsdPer1k;
    }

    public void setPrimaryOutputUsdPer1k(BigDecimal primaryOutputUsdPer1k) {
        this.primaryOutputUsdPer1k = primaryOutputUsdPer1k;
    }

    public BigDecimal getLocalInputUsdPer1k() {
        return localInputUsdPer1k;
    }

    public void setLocalInputUsdPer1k(BigDecimal localInputUsdPer1k) {
        this.localInputUsdPer1k = localInputUsdPer1k;
    }

    public BigDecimal getLocalOutputUsdPer1k() {
        return localOutputUsdPer1k;
    }

    public void setLocalOutputUsdPer1k(BigDecimal localOutputUsdPer1k) {
        this.localOutputUsdPer1k = localOutputUsdPer1k;
    }
}
