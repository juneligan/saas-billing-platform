package com.ecommerce.projectone.exception;

import org.springframework.http.HttpStatus;


public class CategoryNotFoundException extends BusinessException {

    public static final String CATEGORY_NOT_FOUND = "CATEGORY_NOT_FOUND";

    public CategoryNotFoundException(Long id) {
        super(CATEGORY_NOT_FOUND, "Category with ID " + id + " not found.", HttpStatus.NOT_FOUND);
    }
}
