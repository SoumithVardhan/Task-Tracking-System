package com.tasktracker.dto.task;

import com.tasktracker.enums.TaskPriority;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

@Data
public class CreateTaskRequest {
    @NotBlank(message = "Title is required")
    @Size(max = 200)
    private String title;

    private String description;

    private TaskPriority priority = TaskPriority.MEDIUM;

    @FutureOrPresent(message = "Due date must be today or in the future")
    private LocalDate dueDate;

    private Long assigneeId;

    private Long teamId;
}
