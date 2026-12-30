package com.taskflow.task.dto;

import com.taskflow.task.enums.TaskPriority;
import com.taskflow.task.enums.TaskStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record TaskResponse(
        UUID id,
        UUID projectId,
        String title,
        String description,
        TaskStatus status,
        TaskPriority priority,
        UUID createdBy,
        LocalDate dueDate,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        List<TaskAssigneeResponse> assignees
) {}
