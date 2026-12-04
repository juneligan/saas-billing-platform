package com.ecommerce.projectone.service;

import com.ecommerce.projectone.dto.CategoryRequest;
import com.ecommerce.projectone.dto.CategoryResponse;
import java.util.List;


public interface CategoryService {
    List<CategoryResponse> findAll();
    CategoryResponse findById(Long id);
    CategoryResponse create(CategoryRequest request);
    CategoryResponse update(Long id, CategoryRequest request);
    void delete(Long id);
}
