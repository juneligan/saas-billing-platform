package com.ecommerce.projectone.exception;

import org.springframework.http.HttpStatus;


public class UrlMappingNotFoundException extends BusinessException {

    public static final String URL_MAPPING_NOT_FOUND = "URL_MAPPING_NOT_FOUND";

    public UrlMappingNotFoundException(Integer id) {
        super(URL_MAPPING_NOT_FOUND, "UrlMapping with ID " + id + " not found.", HttpStatus.NOT_FOUND);
    }
}
