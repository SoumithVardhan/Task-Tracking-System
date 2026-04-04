package com.tasktracker.service;

import com.tasktracker.dto.user.UpdateUserRequest;
import com.tasktracker.dto.user.UserResponse;

import java.util.List;

public interface UserService {
    UserResponse getById(Long id);
    List<UserResponse> getAll();
    UserResponse update(Long id, UpdateUserRequest request, Long currentUserId);
    void delete(Long id, Long currentUserId);
}
