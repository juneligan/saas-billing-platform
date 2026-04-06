package com.saas.billing.shared.exception;

public class ExpiredJwtException extends RuntimeException {
    public ExpiredJwtException() {
        super("JWT has expired — please log in again");
    }
}