package com.tasktracker.service;

import com.tasktracker.dto.task.CreateTaskRequest;
import com.tasktracker.dto.task.TaskResponse;
import com.tasktracker.dto.task.UpdateTaskRequest;
import com.tasktracker.dto.task.UpdateTaskStatusRequest;
import com.tasktracker.enums.TaskStatus;

import java.util.List;

public interface TaskService {
    TaskResponse create(CreateTaskRequest request, Long creatorId);
    TaskResponse getById(Long id);
    List<TaskResponse> getMyTasks(Long userId);
    List<TaskResponse> getTasksByTeam(Long teamId, Long userId);
    List<TaskResponse> searchTasks(String keyword, TaskStatus status, Long userId);
    TaskResponse update(Long id, UpdateTaskRequest request, Long currentUserId);
    TaskResponse updateStatus(Long id, UpdateTaskStatusRequest request, Long currentUserId);
    void delete(Long id, Long currentUserId);
}
