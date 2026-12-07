package com.ecommerce.projectone.exception;

import org.springframework.http.HttpStatus;
import java.util.UUID;

public class UserNotFoundException extends BusinessException {

    public static final String USER_NOT_FOUND = "USER_NOT_FOUND";

    public UserNotFoundException(UUID id) {
        super(USER_NOT_FOUND, "User with ID " + id + " not found.", HttpStatus.NOT_FOUND);
    }
}
