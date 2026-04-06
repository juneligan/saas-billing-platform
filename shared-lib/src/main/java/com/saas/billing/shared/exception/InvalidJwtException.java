package com.saas.billing.shared.exception;

public class InvalidJwtException extends RuntimeException {
    public InvalidJwtException(String reason) {
        super("JWT invalid: " + reason);
    }
}