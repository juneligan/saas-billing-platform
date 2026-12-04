package com.ecommerce.projectone.service;

import com.ecommerce.projectone.domain.Category;
import com.ecommerce.projectone.dto.CategoryRequest;
import com.ecommerce.projectone.dto.CategoryResponse;
import com.ecommerce.projectone.repository.CategoryRepository;
import com.ecommerce.projectone.exception.CategoryNotFoundException;
import org.springframework.stereotype.Service;
import java.util.List;


@Service
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository repository;

    public CategoryServiceImpl(CategoryRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<CategoryResponse> findAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    public CategoryResponse findById(Long id) {
        return toResponse(findEntity(id));
    }

    @Override
    public CategoryResponse create(CategoryRequest request) {
        Category entity = new Category();
        applyRequest(entity, request);
        return toResponse(repository.save(entity));
    }

    @Override
    public CategoryResponse update(Long id, CategoryRequest request) {
        Category entity = findEntity(id);
        applyRequest(entity, request);
        return toResponse(repository.save(entity));
    }

    @Override
    public void delete(Long id) {
        repository.delete(findEntity(id));
    }

    private Category findEntity(Long id) {
        return repository.findById(id).orElseThrow(() -> new CategoryNotFoundException(id));
    }

    private void applyRequest(Category entity, CategoryRequest request) {
        entity.setCategoryName(request.categoryName());
        entity.setCategoryDescription(request.categoryDescription());
    }

    private CategoryResponse toResponse(Category entity) {
        return new CategoryResponse(entity.getId(), entity.getCategoryName(), entity.getCategoryDescription());
    }
}
