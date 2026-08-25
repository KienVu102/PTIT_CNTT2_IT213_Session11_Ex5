package com.example.session11_ex5.dto;

public record TokenUsage(
        int promptTokens,
        int completionTokens
) {
    public int totalTokens() {
        return promptTokens + completionTokens;
    }
}
