package com.ecommerce.projectone.controller;

import com.ecommerce.projectone.dto.UserRequest;
import com.ecommerce.projectone.dto.UserResponse;
import com.ecommerce.projectone.service.UserService;
import jakarta.servlet.http.HttpServletRequest;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import java.util.List;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    private static final UUID ID = UUID.fromString("00000000-0000-0000-0000-000000000001");

    @Mock
    private UserService service;


    @InjectMocks
    private UserController controller;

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
        assertEquals("/api/v1/users/" + ID, result.getHeaders().getLocation().toString());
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

    private UserRequest request() {
        return new UserRequest("username", "email", "firstName", "lastName", "password", "role", "phoneNumber", "profileImageUrl", true, true, true, true);
    }

    private UserResponse response() {
        return new UserResponse(ID, "username", "email", "firstName", "lastName", "password", "role", "phoneNumber", "profileImageUrl", true, true, true, true);
    }
}
