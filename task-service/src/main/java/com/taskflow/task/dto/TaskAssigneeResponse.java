package com.taskflow.task.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record TaskAssigneeResponse(
        UUID userId,
        UUID assignedBy,
        LocalDateTime assignedAt
) {}
