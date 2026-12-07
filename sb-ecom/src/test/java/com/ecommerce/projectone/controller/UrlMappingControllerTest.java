package com.ecommerce.projectone.controller;

import com.ecommerce.projectone.dto.UrlMappingRequest;
import com.ecommerce.projectone.dto.UrlMappingResponse;
import com.ecommerce.projectone.service.UrlMappingService;
import jakarta.servlet.http.HttpServletRequest;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import java.util.List;
import com.ecommerce.projectone.domain.ClickEvent;
import com.ecommerce.projectone.domain.User;
import java.time.LocalDateTime;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UrlMappingControllerTest {

    private static final Integer ID = 1;

    @Mock
    private UrlMappingService service;


    @InjectMocks
    private UrlMappingController controller;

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
        assertEquals("/api/v1/url-mappings/" + ID, result.getHeaders().getLocation().toString());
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

    private UrlMappingRequest request() {
        return new UrlMappingRequest("originalUrl", "shortUrl", 1, java.time.LocalDateTime.of(2026, 1, 1, 0, 0), java.time.LocalDateTime.of(2026, 1, 1, 0, 0), UUID.fromString("00000000-0000-0000-0000-000000000002"));
    }

    private UrlMappingResponse response() {
        return new UrlMappingResponse(ID, "originalUrl", "shortUrl", 1, java.time.LocalDateTime.of(2026, 1, 1, 0, 0), java.time.LocalDateTime.of(2026, 1, 1, 0, 0), UUID.fromString("00000000-0000-0000-0000-000000000002"), List.of());
    }
}
