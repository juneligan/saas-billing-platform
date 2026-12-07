package com.ecommerce.projectone.exception;

import org.springframework.http.HttpStatus;

public class UrlMappingDuplicateResourceException extends BusinessException {

    public UrlMappingDuplicateResourceException(String fields) {
        super(
                "URL_MAPPING_DUPLICATE_RESOURCE",
                "A resource with duplicate value for field(s): " + fields + " already exists.",
                HttpStatus.CONFLICT);
    }
}
