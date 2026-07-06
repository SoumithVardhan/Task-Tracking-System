package com.tasktracker.service.impl;

import com.tasktracker.dto.task.CreateTaskRequest;
import com.tasktracker.dto.task.TaskResponse;
import com.tasktracker.dto.task.UpdateTaskRequest;
import com.tasktracker.dto.task.UpdateTaskStatusRequest;
import com.tasktracker.entity.Task;
import com.tasktracker.entity.Team;
import com.tasktracker.entity.User;
import com.tasktracker.enums.TaskStatus;
import com.tasktracker.exception.ResourceNotFoundException;
import com.tasktracker.exception.UnauthorizedException;
import com.tasktracker.repository.TaskRepository;
import com.tasktracker.repository.TeamRepository;
import com.tasktracker.repository.UserRepository;
import com.tasktracker.service.TaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TaskServiceImpl implements TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final TeamRepository teamRepository;
    private final UserServiceImpl userService;

    @Override
    @Transactional
    public TaskResponse create(CreateTaskRequest request, Long creatorId) {
        User creator = findUser(creatorId);

        Task.TaskBuilder builder = Task.builder()
            .title(request.getTitle())
            .description(request.getDescription())
            .priority(request.getPriority())
            .dueDate(request.getDueDate())
            .createdBy(creator);

        if (request.getAssigneeId() != null) {
            builder.assignee(findUser(request.getAssigneeId()));
        }

        if (request.getTeamId() != null) {
            Team team = findTeam(request.getTeamId());
            builder.team(team);
        }

        return toResponse(taskRepository.save(builder.build()));
    }

    @Override
    @Transactional(readOnly = true)
    public TaskResponse getById(Long id) {
        return toResponse(findTask(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaskResponse> getMyTasks(Long userId) {
        User user = findUser(userId);
        return taskRepository.findByAssignee(user).stream()
            .map(this::toResponse)
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaskResponse> getTasksByTeam(Long teamId, Long userId) {
        Team team = findTeam(teamId);
        return taskRepository.findByTeam(team).stream()
            .map(this::toResponse)
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaskResponse> searchTasks(String keyword, TaskStatus status, Long userId) {
        User user = findUser(userId);
        List<Task> tasks;

        if (status != null) {
            tasks = taskRepository.findByAssigneeAndStatus(user, status);
        } else {
            tasks = taskRepository.findByAssignee(user);
        }

        if (StringUtils.hasText(keyword)) {
            String lowerKeyword = keyword.toLowerCase();
            tasks = tasks.stream()
                .filter(t -> t.getTitle().toLowerCase().contains(lowerKeyword)
                    || (t.getDescription() != null && t.getDescription().toLowerCase().contains(lowerKeyword)))
                .toList();
        }

        return tasks.stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional
    public TaskResponse update(Long id, UpdateTaskRequest request, Long currentUserId) {
        Task task = findTask(id);
        assertCanModify(task, currentUserId);

        if (StringUtils.hasText(request.getTitle())) task.setTitle(request.getTitle());
        if (request.getDescription() != null) task.setDescription(request.getDescription());
        if (request.getPriority() != null) task.setPriority(request.getPriority());
        if (request.getDueDate() != null) task.setDueDate(request.getDueDate());

        if (request.getAssigneeId() != null) {
            task.setAssignee(findUser(request.getAssigneeId()));
        }

        return toResponse(taskRepository.save(task));
    }

    @Override
    @Transactional
    public TaskResponse updateStatus(Long id, UpdateTaskStatusRequest request, Long currentUserId) {
        Task task = findTask(id);
        // Both creator and assignee can update status
        boolean isCreator = task.getCreatedBy().getId().equals(currentUserId);
        boolean isAssignee = task.getAssignee() != null && task.getAssignee().getId().equals(currentUserId);
        if (!isCreator && !isAssignee) {
            throw new UnauthorizedException("You are not authorized to update this task's status");
        }
        task.setStatus(request.getStatus());
        return toResponse(taskRepository.save(task));
    }

    @Override
    @Transactional
    public void delete(Long id, Long currentUserId) {
        Task task = findTask(id);
        assertCanModify(task, currentUserId);
        taskRepository.delete(task);
    }

    private Task findTask(Long id) {
        return taskRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Task", id));
    }

    private User findUser(Long id) {
        return userRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("User", id));
    }

    private Team findTeam(Long id) {
        return teamRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Team", id));
    }

    private void assertCanModify(Task task, Long userId) {
        if (!task.getCreatedBy().getId().equals(userId)) {
            throw new UnauthorizedException("Only the task creator can perform this action");
        }
    }

    public TaskResponse toResponse(Task task) {
        return TaskResponse.builder()
            .id(task.getId())
            .title(task.getTitle())
            .description(task.getDescription())
            .status(task.getStatus())
            .priority(task.getPriority())
            .dueDate(task.getDueDate())
            .assignee(task.getAssignee() != null ? userService.toResponse(task.getAssignee()) : null)
            .createdBy(userService.toResponse(task.getCreatedBy()))
            .teamId(task.getTeam() != null ? task.getTeam().getId() : null)
            .teamName(task.getTeam() != null ? task.getTeam().getName() : null)
            .commentCount(task.getComments().size())
            .attachmentCount(task.getAttachments().size())
            .createdAt(task.getCreatedAt())
            .updatedAt(task.getUpdatedAt())
            .build();
    }
}
