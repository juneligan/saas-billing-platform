package com.ecommerce.projectone.service;

import com.ecommerce.projectone.domain.User;
import com.ecommerce.projectone.dto.UserRequest;
import com.ecommerce.projectone.dto.UserResponse;
import com.ecommerce.projectone.repository.UserRepository;
import com.ecommerce.projectone.exception.UserNotFoundException;
import com.ecommerce.projectone.exception.UserDuplicateResourceException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    private static final UUID ID = UUID.fromString("00000000-0000-0000-0000-000000000001");

    @Mock
    private UserRepository repository;

    @InjectMocks
    private UserServiceImpl service;

    @Test
    void findAllMapsEntitiesToResponses() {
        User entity = entity();
        when(repository.findAll()).thenReturn(List.of(entity));

        List<UserResponse> result = service.findAll();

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

        UserNotFoundException exception =
                assertThrows(UserNotFoundException.class, () -> service.findById(ID));

        assertEquals("USER_NOT_FOUND", exception.getCode());
        assertEquals(HttpStatus.NOT_FOUND, exception.getHttpStatus());
    }

    @Test
    void createSavesRequestFields() {
        UserRequest request = request();
        when(repository.save(any(User.class))).thenAnswer(invocation -> {
            User saved = invocation.getArgument(0);
            saved.setId(ID);
            return saved;
        });

        UserResponse result = service.create(request);

        assertEquals(ID, result.id());
        assertEquals(request.username(), result.username());
        assertEquals(request.email(), result.email());
        assertEquals(request.firstName(), result.firstName());
        assertEquals(request.lastName(), result.lastName());
        assertEquals(request.password(), result.password());
        assertEquals(request.role(), result.role());
        assertEquals(request.phoneNumber(), result.phoneNumber());
        assertEquals(request.profileImageUrl(), result.profileImageUrl());
        assertEquals(request.enabled(), result.enabled());
        assertEquals(request.accountNonExpired(), result.accountNonExpired());
        assertEquals(request.accountNonLocked(), result.accountNonLocked());
        assertEquals(request.credentialsNonExpired(), result.credentialsNonExpired());
        verify(repository).save(any(User.class));
    }

    @Test
    void createRejectsDuplicateUsername() {
        UserRequest request = request();
        when(repository.existsByUsername(request.username())).thenReturn(true);

        UserDuplicateResourceException exception =
                assertThrows(UserDuplicateResourceException.class, () -> service.create(request));

        assertEquals("USER_DUPLICATE_RESOURCE", exception.getCode());
        assertEquals(HttpStatus.CONFLICT, exception.getHttpStatus());
        verify(repository, never()).save(any(User.class));
    }

    @Test
    void updateRejectsDuplicateUsernameOnAnotherEntity() {
        UserRequest request = request();
        when(repository.findById(ID)).thenReturn(Optional.of(entity()));
        when(repository.existsByUsernameAndIdNot(request.username(), ID))
                .thenReturn(true);

        assertThrows(UserDuplicateResourceException.class, () -> service.update(ID, request));

        verify(repository, never()).save(any(User.class));
    }

    @Test
    void createRejectsDuplicateEmail() {
        UserRequest request = request();
        when(repository.existsByEmail(request.email())).thenReturn(true);

        UserDuplicateResourceException exception =
                assertThrows(UserDuplicateResourceException.class, () -> service.create(request));

        assertEquals("USER_DUPLICATE_RESOURCE", exception.getCode());
        assertEquals(HttpStatus.CONFLICT, exception.getHttpStatus());
        verify(repository, never()).save(any(User.class));
    }

    @Test
    void updateRejectsDuplicateEmailOnAnotherEntity() {
        UserRequest request = request();
        when(repository.findById(ID)).thenReturn(Optional.of(entity()));
        when(repository.existsByEmailAndIdNot(request.email(), ID))
                .thenReturn(true);

        assertThrows(UserDuplicateResourceException.class, () -> service.update(ID, request));

        verify(repository, never()).save(any(User.class));
    }

    @Test
    void updateChangesExistingEntity() {
        when(repository.findById(ID)).thenReturn(Optional.of(entity()));
        when(repository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
        UserRequest request = request();

        UserResponse result = service.update(ID, request);

        assertEquals(ID, result.id());
        assertEquals(request.username(), result.username());
        assertEquals(request.email(), result.email());
        assertEquals(request.firstName(), result.firstName());
        assertEquals(request.lastName(), result.lastName());
        assertEquals(request.password(), result.password());
        assertEquals(request.role(), result.role());
        assertEquals(request.phoneNumber(), result.phoneNumber());
        assertEquals(request.profileImageUrl(), result.profileImageUrl());
        assertEquals(request.enabled(), result.enabled());
        assertEquals(request.accountNonExpired(), result.accountNonExpired());
        assertEquals(request.accountNonLocked(), result.accountNonLocked());
        assertEquals(request.credentialsNonExpired(), result.credentialsNonExpired());
        verify(repository).save(any(User.class));
    }

    @Test
    void deleteRemovesExistingEntity() {
        when(repository.findById(ID)).thenReturn(Optional.of(entity()));

        service.delete(ID);

        verify(repository).delete(any(User.class));
    }

    private UserRequest request() {
        return new UserRequest("username", "email", "firstName", "lastName", "password", "role", "phoneNumber", "profileImageUrl", true, true, true, true);
    }

    private User entity() {
        User entity = new User();
        entity.setId(ID);
        entity.setUsername(request().username());
        entity.setEmail(request().email());
        entity.setFirstName(request().firstName());
        entity.setLastName(request().lastName());
        entity.setPassword(request().password());
        entity.setRole(request().role());
        entity.setPhoneNumber(request().phoneNumber());
        entity.setProfileImageUrl(request().profileImageUrl());
        entity.setEnabled(request().enabled());
        entity.setAccountNonExpired(request().accountNonExpired());
        entity.setAccountNonLocked(request().accountNonLocked());
        entity.setCredentialsNonExpired(request().credentialsNonExpired());
        return entity;
    }
}
