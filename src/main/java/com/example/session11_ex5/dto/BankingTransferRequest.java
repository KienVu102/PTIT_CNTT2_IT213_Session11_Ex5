package com.example.session11_ex5.dto;

public record BankingTransferRequest(
        String message,
        String userId,
        String department
) {
}
