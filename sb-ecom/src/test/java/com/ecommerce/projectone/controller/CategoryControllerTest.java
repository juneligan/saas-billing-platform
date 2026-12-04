package com.ecommerce.projectone.controller;

import com.ecommerce.projectone.dto.CategoryRequest;
import com.ecommerce.projectone.dto.CategoryResponse;
import com.ecommerce.projectone.service.CategoryService;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoryControllerTest {

    private static final Long ID = 1L;

    @Mock
    private CategoryService service;

    @InjectMocks
    private CategoryController controller;

    @Test
    void findAllReturnsOk() {
        when(service.findAll()).thenReturn(List.of(response()));

        assertEquals(HttpStatus.OK, controller.findAll(mock(HttpServletRequest.class)).getStatusCode());
        assertEquals(1, controller.findAll(mock(HttpServletRequest.class)).getBody().data().size());
    }

    @Test
    void findByIdReturnsOk() {
        when(service.findById(ID)).thenReturn(response());

        assertEquals(response(), controller.findById(ID, mock(HttpServletRequest.class)).getBody().data());
    }

    @Test
    void createReturnsCreatedLocation() {
        when(service.create(request())).thenReturn(response());

        var result = controller.create(request(), mock(HttpServletRequest.class));

        assertEquals(HttpStatus.CREATED, result.getStatusCode());
        assertEquals("/api/v1/categories/" + ID, result.getHeaders().getLocation().toString());
        assertTrue(result.getBody().success());
        assertEquals(response(), result.getBody().data());
    }

    @Test
    void updateReturnsOk() {
        when(service.update(ID, request())).thenReturn(response());

        assertEquals(response(), controller.update(ID, request(), mock(HttpServletRequest.class))
                .getBody().data());
    }

    @Test
    void deleteReturnsSuccessEnvelope() {
        var result = controller.delete(ID, mock(HttpServletRequest.class));

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertTrue(result.getBody().success());
        verify(service).delete(ID);
    }

    private CategoryRequest request() {
        return new CategoryRequest("categoryName", "categoryDescription");
    }

    private CategoryResponse response() {
        return new CategoryResponse(ID, "categoryName", "categoryDescription");
    }
}
