package com.tasktracker.dto.team;

import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateTeamRequest {
    @Size(max = 100)
    private String name;

    @Size(max = 500)
    private String description;
}
