package com.tasktracker.dto.task;

import com.tasktracker.enums.TaskPriority;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

@Data
public class UpdateTaskRequest {
    @Size(max = 200)
    private String title;

    private String description;

    private TaskPriority priority;

    private LocalDate dueDate;

    private Long assigneeId;
}
