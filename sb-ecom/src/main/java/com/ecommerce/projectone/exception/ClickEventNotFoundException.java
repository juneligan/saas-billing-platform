package com.ecommerce.projectone.exception;

import org.springframework.http.HttpStatus;


public class ClickEventNotFoundException extends BusinessException {

    public static final String CLICK_EVENT_NOT_FOUND = "CLICK_EVENT_NOT_FOUND";

    public ClickEventNotFoundException(Integer id) {
        super(CLICK_EVENT_NOT_FOUND, "ClickEvent with ID " + id + " not found.", HttpStatus.NOT_FOUND);
    }
}
