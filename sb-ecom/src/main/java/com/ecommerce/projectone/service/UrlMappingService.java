package com.ecommerce.projectone.service;

import com.ecommerce.projectone.dto.UrlMappingRequest;
import com.ecommerce.projectone.dto.UrlMappingResponse;
import java.util.List;


public interface UrlMappingService {
    List<UrlMappingResponse> findAll();
    UrlMappingResponse findById(Integer id);
    UrlMappingResponse create(UrlMappingRequest request);
    UrlMappingResponse update(Integer id, UrlMappingRequest request);
    void delete(Integer id);
}
