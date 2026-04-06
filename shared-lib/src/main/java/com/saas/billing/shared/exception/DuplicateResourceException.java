package com.saas.billing.shared.exception;

public class DuplicateResourceException extends RuntimeException {
    public DuplicateResourceException(String resource, String field, String value) {
        super(resource + " already exists with " + field + ": " + value);
    }
    public DuplicateResourceException(String message) {
        super(message);
    }
}