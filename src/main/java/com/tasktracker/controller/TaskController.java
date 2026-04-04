package com.tasktracker.controller;

import com.tasktracker.dto.task.CreateTaskRequest;
import com.tasktracker.dto.task.TaskResponse;
import com.tasktracker.dto.task.UpdateTaskRequest;
import com.tasktracker.dto.task.UpdateTaskStatusRequest;
import com.tasktracker.enums.TaskStatus;
import com.tasktracker.security.UserPrincipal;
import com.tasktracker.service.TaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
@Tag(name = "Tasks", description = "Task management operations")
@SecurityRequirement(name = "Bearer Authentication")
public class TaskController {

    private final TaskService taskService;

    @PostMapping
    @Operation(summary = "Create a new task")
    public ResponseEntity<TaskResponse> createTask(
            @Valid @RequestBody CreateTaskRequest request,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(taskService.create(request, currentUser.getId()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get task by ID")
    public ResponseEntity<TaskResponse> getTask(@PathVariable Long id) {
        return ResponseEntity.ok(taskService.getById(id));
    }

    @GetMapping("/my")
    @Operation(summary = "Get all tasks assigned to the current user")
    public ResponseEntity<List<TaskResponse>> getMyTasks(@AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.ok(taskService.getMyTasks(currentUser.getId()));
    }

    @GetMapping("/team/{teamId}")
    @Operation(summary = "Get all tasks for a team")
    public ResponseEntity<List<TaskResponse>> getTeamTasks(
            @PathVariable Long teamId,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.ok(taskService.getTasksByTeam(teamId, currentUser.getId()));
    }

    @GetMapping("/search")
    @Operation(summary = "Search tasks by keyword and/or filter by status")
    public ResponseEntity<List<TaskResponse>> searchTasks(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) TaskStatus status,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.ok(taskService.searchTasks(keyword, status, currentUser.getId()));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update task details")
    public ResponseEntity<TaskResponse> updateTask(
            @PathVariable Long id,
            @Valid @RequestBody UpdateTaskRequest request,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.ok(taskService.update(id, request, currentUser.getId()));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Update task status (OPEN, IN_PROGRESS, COMPLETED)")
    public ResponseEntity<TaskResponse> updateTaskStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateTaskStatusRequest request,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.ok(taskService.updateStatus(id, request, currentUser.getId()));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a task")
    public ResponseEntity<Void> deleteTask(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        taskService.delete(id, currentUser.getId());
        return ResponseEntity.noContent().build();
    }
}
