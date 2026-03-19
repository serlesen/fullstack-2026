package com.sergio.fullstack.backend.services;

import com.sergio.fullstack.backend.dtos.UserRequest;
import com.sergio.fullstack.backend.dtos.UserResponse;

import java.util.List;

public interface UserService {

    UserResponse create(UserRequest request);

    UserResponse getById(Long id);

    List<UserResponse> getAll();

    UserResponse update(Long id, UserRequest request);

    void delete(Long id);
}
