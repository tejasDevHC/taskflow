package com.taskflow.task.dto;

import com.taskflow.task.enums.TaskStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateTaskStatusRequest(
        @NotNull TaskStatus status
)
{}
