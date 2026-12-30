
package com.taskflow.task.dto;

import com.taskflow.task.enums.TaskPriority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.UUID;

public record CreateTaskRequest(

        @NotNull
        UUID projectId,

        @NotBlank
        @Size(max = 200)
        String title,

        String description,

        @NotNull
        TaskPriority priority,

        LocalDate dueDate
)
{}
