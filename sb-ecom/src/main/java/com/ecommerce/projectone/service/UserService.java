package com.ecommerce.projectone.service;

import com.ecommerce.projectone.dto.UserRequest;
import com.ecommerce.projectone.dto.UserResponse;
import java.util.List;
import java.util.UUID;

public interface UserService {
    List<UserResponse> findAll();
    UserResponse findById(UUID id);
    UserResponse create(UserRequest request);
    UserResponse update(UUID id, UserRequest request);
    void delete(UUID id);
}
