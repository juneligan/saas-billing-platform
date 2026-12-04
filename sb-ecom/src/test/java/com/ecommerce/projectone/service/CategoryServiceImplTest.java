package com.ecommerce.projectone.service;

import com.ecommerce.projectone.domain.Category;
import com.ecommerce.projectone.dto.CategoryRequest;
import com.ecommerce.projectone.dto.CategoryResponse;
import com.ecommerce.projectone.repository.CategoryRepository;
import com.ecommerce.projectone.exception.CategoryNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoryServiceImplTest {

    private static final Long ID = 1L;

    @Mock
    private CategoryRepository repository;

    @InjectMocks
    private CategoryServiceImpl service;

    @Test
    void findAllMapsEntitiesToResponses() {
        Category entity = entity();
        when(repository.findAll()).thenReturn(List.of(entity));

        List<CategoryResponse> result = service.findAll();

        assertEquals(1, result.size());
        assertEquals(ID, result.getFirst().id());
        verify(repository).findAll();
    }

    @Test
    void findByIdReturnsResponse() {
        when(repository.findById(ID)).thenReturn(Optional.of(entity()));

        assertEquals(ID, service.findById(ID).id());
    }

    @Test
    void findByIdThrowsWhenMissing() {
        when(repository.findById(ID)).thenReturn(Optional.empty());

        CategoryNotFoundException exception =
                assertThrows(CategoryNotFoundException.class, () -> service.findById(ID));

        assertEquals("CATEGORY_NOT_FOUND", exception.getCode());
        assertEquals(HttpStatus.NOT_FOUND, exception.getHttpStatus());
    }

    @Test
    void createSavesRequestFields() {
        CategoryRequest request = request();
        when(repository.save(any(Category.class))).thenAnswer(invocation -> {
            Category saved = invocation.getArgument(0);
            saved.setId(ID);
            return saved;
        });

        CategoryResponse result = service.create(request);

        assertEquals(ID, result.id());
        assertEquals(request.categoryName(), result.categoryName());
        assertEquals(request.categoryDescription(), result.categoryDescription());
        verify(repository).save(any(Category.class));
    }

    @Test
    void updateChangesExistingEntity() {
        when(repository.findById(ID)).thenReturn(Optional.of(entity()));
        when(repository.save(any(Category.class))).thenAnswer(invocation -> invocation.getArgument(0));
        CategoryRequest request = request();

        CategoryResponse result = service.update(ID, request);

        assertEquals(ID, result.id());
        assertEquals(request.categoryName(), result.categoryName());
        assertEquals(request.categoryDescription(), result.categoryDescription());
        verify(repository).save(any(Category.class));
    }

    @Test
    void deleteRemovesExistingEntity() {
        when(repository.findById(ID)).thenReturn(Optional.of(entity()));

        service.delete(ID);

        verify(repository).delete(any(Category.class));
    }

    private CategoryRequest request() {
        return new CategoryRequest("categoryName", "categoryDescription");
    }

    private Category entity() {
        Category entity = new Category();
        entity.setId(ID);
        entity.setCategoryName(request().categoryName());
        entity.setCategoryDescription(request().categoryDescription());
        return entity;
    }
}
