package com.example.session11_ex5.llm;

import com.example.session11_ex5.dto.BankingTransferRequest;
import com.example.session11_ex5.dto.TransactionDetails;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class RuleBasedTransferParser {
    private static final Pattern AMOUNT_PATTERN = Pattern.compile("(\\d[\\d.,]*)\\s*(vnd|dong|d)?", Pattern.CASE_INSENSITIVE);
    private static final Pattern RECEIVER_PATTERN = Pattern.compile("cho\\s+(.+?)\\s+tai\\s+", Pattern.CASE_INSENSITIVE);
    private static final Pattern BANK_PATTERN = Pattern.compile("tai\\s+(.+?)\\s+noi\\s+dung", Pattern.CASE_INSENSITIVE);
    private static final Pattern DESCRIPTION_PATTERN = Pattern.compile("noi\\s+dung\\s+(.+)$", Pattern.CASE_INSENSITIVE);

    private RuleBasedTransferParser() {
    }

    static TransactionDetails parse(BankingTransferRequest request) {
        String message = request.message() == null ? "" : request.message();
        long amount = parseAmount(message);
        String receiver = find(RECEIVER_PATTERN, message, "UNKNOWN_RECEIVER");
        String bankCode = toBankCode(find(BANK_PATTERN, message, "UNKNOWN_BANK"));
        String description = find(DESCRIPTION_PATTERN, message, "");
        return new TransactionDetails(request.userId(), receiver, bankCode, amount, description, "SUCCESS");
    }

    private static long parseAmount(String message) {
        Matcher matcher = AMOUNT_PATTERN.matcher(message);
        if (!matcher.find()) {
            return 0L;
        }
        String digits = matcher.group(1).replace(".", "").replace(",", "");
        return Long.parseLong(digits);
    }

    private static String find(Pattern pattern, String message, String fallback) {
        Matcher matcher = pattern.matcher(message);
        return matcher.find() ? matcher.group(1).trim() : fallback;
    }

    private static String toBankCode(String bankName) {
        String normalized = bankName.toLowerCase(Locale.ROOT).trim();
        return switch (normalized) {
            case "vietcombank", "vcb" -> "VCB";
            case "techcombank", "tcb" -> "TCB";
            case "bidv" -> "BIDV";
            case "mbbank", "mb" -> "MB";
            default -> bankName.toUpperCase(Locale.ROOT).replace(" ", "_");
        };
    }
}
