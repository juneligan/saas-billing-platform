package com.ecommerce.projectone.exception;

import org.springframework.http.HttpStatus;

public class RelatedResourceNotFoundException extends BusinessException {

    public RelatedResourceNotFoundException(String resource, Object id) {
        super(
                "RELATED_RESOURCE_NOT_FOUND",
                resource + " with ID " + id + " not found.",
                HttpStatus.NOT_FOUND);
    }
}
