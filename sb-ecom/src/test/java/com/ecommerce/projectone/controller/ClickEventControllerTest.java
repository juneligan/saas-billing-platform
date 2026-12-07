package com.ecommerce.projectone.controller;

import com.ecommerce.projectone.dto.ClickEventRequest;
import com.ecommerce.projectone.dto.ClickEventResponse;
import com.ecommerce.projectone.service.ClickEventService;
import jakarta.servlet.http.HttpServletRequest;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import java.util.List;
import com.ecommerce.projectone.domain.UrlMapping;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClickEventControllerTest {

    private static final Integer ID = 1;

    @Mock
    private ClickEventService service;


    @InjectMocks
    private ClickEventController controller;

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
        assertEquals("/api/v1/click-events/" + ID, result.getHeaders().getLocation().toString());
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

    private ClickEventRequest request() {
        return new ClickEventRequest(java.time.LocalDateTime.of(2026, 1, 1, 0, 0), 1);
    }

    private ClickEventResponse response() {
        return new ClickEventResponse(ID, java.time.LocalDateTime.of(2026, 1, 1, 0, 0), 1);
    }
}
