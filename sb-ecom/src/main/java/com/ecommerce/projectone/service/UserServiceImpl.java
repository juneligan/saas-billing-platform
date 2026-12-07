package com.ecommerce.projectone.service;

import com.ecommerce.projectone.domain.User;
import com.ecommerce.projectone.dto.UserRequest;
import com.ecommerce.projectone.dto.UserResponse;
import com.ecommerce.projectone.repository.UserRepository;
import com.ecommerce.projectone.exception.UserNotFoundException;
import com.ecommerce.projectone.exception.UserDuplicateResourceException;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.UUID;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository repository;

    public UserServiceImpl(UserRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<UserResponse> findAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    public UserResponse findById(UUID id) {
        return toResponse(findEntity(id));
    }

    @Override
    public UserResponse create(UserRequest request) {
        if (request.username() != null
                && repository.existsByUsername(request.username())) {
            throw new UserDuplicateResourceException("username");
        }
        if (request.email() != null
                && repository.existsByEmail(request.email())) {
            throw new UserDuplicateResourceException("email");
        }
        User entity = new User();
        applyRequest(entity, request);
        return toResponse(repository.save(entity));
    }

    @Override
    public UserResponse update(UUID id, UserRequest request) {
        User entity = findEntity(id);
        if (request.username() != null
                && repository.existsByUsernameAndIdNot(request.username(), id)) {
            throw new UserDuplicateResourceException("username");
        }
        if (request.email() != null
                && repository.existsByEmailAndIdNot(request.email(), id)) {
            throw new UserDuplicateResourceException("email");
        }
        applyRequest(entity, request);
        return toResponse(repository.save(entity));
    }

    @Override
    public void delete(UUID id) {
        repository.delete(findEntity(id));
    }

    private User findEntity(UUID id) {
        return repository.findById(id).orElseThrow(() -> new UserNotFoundException(id));
    }

    private void applyRequest(User entity, UserRequest request) {
        entity.setUsername(request.username());
        entity.setEmail(request.email());
        entity.setFirstName(request.firstName());
        entity.setLastName(request.lastName());
        entity.setPassword(request.password());
        entity.setRole(request.role());
        entity.setPhoneNumber(request.phoneNumber());
        entity.setProfileImageUrl(request.profileImageUrl());
        entity.setEnabled(request.enabled());
        entity.setAccountNonExpired(request.accountNonExpired());
        entity.setAccountNonLocked(request.accountNonLocked());
        entity.setCredentialsNonExpired(request.credentialsNonExpired());
    }

    private UserResponse toResponse(User entity) {
        return new UserResponse(entity.getId(), entity.getUsername(), entity.getEmail(), entity.getFirstName(), entity.getLastName(), entity.getPassword(), entity.getRole(), entity.getPhoneNumber(), entity.getProfileImageUrl(), entity.getEnabled(), entity.getAccountNonExpired(), entity.getAccountNonLocked(), entity.getCredentialsNonExpired());
    }
}
