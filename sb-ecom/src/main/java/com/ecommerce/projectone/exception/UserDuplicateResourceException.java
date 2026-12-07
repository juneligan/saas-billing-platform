package com.ecommerce.projectone.exception;

import org.springframework.http.HttpStatus;

public class UserDuplicateResourceException extends BusinessException {

    public UserDuplicateResourceException(String fields) {
        super(
                "USER_DUPLICATE_RESOURCE",
                "A resource with duplicate value for field(s): " + fields + " already exists.",
                HttpStatus.CONFLICT);
    }
}
