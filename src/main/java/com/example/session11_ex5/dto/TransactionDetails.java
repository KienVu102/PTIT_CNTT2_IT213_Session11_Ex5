package com.example.session11_ex5.dto;

public record TransactionDetails(
        String sender,
        String receiver,
        String bankCode,
        long amount,
        String description,
        String status
) {
}
