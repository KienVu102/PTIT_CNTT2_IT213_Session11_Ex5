package com.example.session11_ex5.exception;

public class RecoverableLlmException extends RuntimeException {
    private final String reason;

    public RecoverableLlmException(String reason) {
        super(reason);
        this.reason = reason;
    }

    public String reason() {
        return reason;
    }
}
